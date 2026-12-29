package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.ReadingAmbientTrack
import com.example.data.local.ShayariRepository
import com.example.data.local.ShayariSeedData
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.CardStyle
import com.example.data.model.CommunityShayari
import com.example.data.model.FontScaleOption
import com.example.data.model.ShayariCategory
import com.example.data.model.ShayariEntity
import com.example.data.model.ShayariFontStyle
import com.example.data.model.ShayariTagMatcher
import com.example.data.model.ThemeModeOption
import com.example.ui.components.FeedSortMode
import com.example.util.HinglishTransliterator
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShayariUiState(
    val isLoading: Boolean = true,
    val allShayari: List<ShayariEntity> = emptyList(),
    val filteredShayari: List<ShayariEntity> = emptyList(),
    val favoriteShayari: List<ShayariEntity> = emptyList(),
    val featuredShayari: ShayariEntity? = null,
    val popularShayari: List<ShayariEntity> = emptyList(),
    val trendingShayari: List<ShayariEntity> = emptyList(),
    val newShayari: List<ShayariEntity> = emptyList(),
    val selectedFeedMode: FeedSortMode = FeedSortMode.ALL,
    val refreshSeed: Long = 0L,
    val feedShuffleTick: Int = 0,
    val categoryCounts: Map<String, Int> = emptyMap(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val preferences: UserPreferences = UserPreferences()
)

class ShayariViewModel(
    private val repository: ShayariRepository,
    private val preferencesRepository: UserPreferencesRepository,
    autoSeed: Boolean = true
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow<String?>(null)
    private val feedModeFlow = MutableStateFlow(FeedSortMode.ALL)
    private val initialLaunchSeed = System.currentTimeMillis()
    private val refreshSeedFlow = MutableStateFlow(initialLaunchSeed)
    private val shuffleTickFlow = MutableStateFlow(0)
    private val onlineCommunityPostsFlow = MutableStateFlow<List<ShayariEntity>>(emptyList())

    // Instant (<1ms) in-memory starter catalog for immediate Frame-1 rendering with zero blank screen
    private val quickStartCatalog: List<ShayariEntity> = ShayariSeedData.quickStartShayari
    private val initialPreferences: UserPreferences = preferencesRepository.readCachedPreferencesSync()
    private val initialQuickCounts: Map<String, Int> = buildMap {
        for (item in quickStartCatalog) {
            this[item.categoryId] = (this[item.categoryId] ?: 0) + 1
        }
    }
    private val initialQuickPopular: List<ShayariEntity> =
        quickStartCatalog.shuffled(Random(initialLaunchSeed)).take(40)
    private val initialQuickTrending: List<ShayariEntity> =
        quickStartCatalog.shuffled(Random(initialLaunchSeed xor 0x3A3A3AL)).take(40)
    private val initialQuickNew: List<ShayariEntity> =
        quickStartCatalog.sortedByDescending { it.id }.take(40)

    init {
        if (autoSeed) {
            viewModelScope.launch(Dispatchers.IO) {
                // Let Frame 1 render & settle completely before running 30k-row Room seed check in background
                delay(550L)
                repository.ensureSeeded()
            }
        }
    }

    private val allShayariSharedFlow = combine(
        repository.allShayari.onStart {
            // Emit instant in-memory starter catalog before Room finishes its first query
            emit(quickStartCatalog)
        },
        onlineCommunityPostsFlow
    ) { localCatalog, onlinePosts ->
        // While Room is still seeding on fresh install, keep showing instant starter catalog
        val effectiveLocal = if (localCatalog.isEmpty()) quickStartCatalog else localCatalog
        if (onlinePosts.isEmpty()) {
            effectiveLocal
        } else {
            val onlineKeys = HashSet<String>(onlinePosts.size * 2)
            for (post in onlinePosts) {
                onlineKeys.add(dedupeKey(post.couplet, post.poet))
            }
            val merged = ArrayList<ShayariEntity>(onlinePosts.size + effectiveLocal.size)
            merged.addAll(onlinePosts)
            for (item in effectiveLocal) {
                // Skip local user-post copy if the exact same post is already live from Firestore
                if (item.id >= ShayariRepository.USER_POST_ID_BASE &&
                    dedupeKey(item.couplet, item.poet) in onlineKeys
                ) {
                    continue
                }
                merged.add(item)
            }
            merged
        }
    }
        .flowOn(Dispatchers.Default)
        .shareIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            replay = 1
        )

    private data class IndexedShayari(
        val entity: ShayariEntity,
        val normCouplet: String,
        val normPoet: String,
        val normMoodTag: String,
        val multiCategoryIds: Set<String>?
    )

    @Volatile
    private var cachedIndexSource: List<ShayariEntity>? = null
    @Volatile
    private var cachedIndexList: List<IndexedShayari> = emptyList()

    private suspend fun getOrBuildSearchIndex(source: List<ShayariEntity>): List<IndexedShayari> {
        if (cachedIndexSource === source && cachedIndexList.size == source.size) {
            return cachedIndexList
        }
        val ctx = currentCoroutineContext()
        val built = ArrayList<IndexedShayari>(source.size)
        for (i in source.indices) {
            if ((i and 511) == 0) ctx.ensureActive()
            val item = source[i]
            val multiCats = if (ShayariTagMatcher.hasMultiTagMetadata(item)) {
                ShayariTagMatcher.matchingCategoryIds(item.categoryId, item.moodTag)
            } else {
                null
            }
            built.add(
                IndexedShayari(
                    entity = item,
                    normCouplet = ShayariTagMatcher.normalizeForSearch(item.couplet),
                    normPoet = ShayariTagMatcher.normalizeForSearch(item.poet),
                    normMoodTag = ShayariTagMatcher.normalizeForSearch(item.moodTag),
                    multiCategoryIds = multiCats
                )
            )
        }
        cachedIndexSource = source
        cachedIndexList = built
        return built
    }

    private data class CatalogDerivedState(
        val isLoaded: Boolean = false,
        val allShayari: List<ShayariEntity> = emptyList(),
        val categoryCounts: Map<String, Int> = emptyMap(),
        val popularShayari: List<ShayariEntity> = emptyList(),
        val trendingShayari: List<ShayariEntity> = emptyList(),
        val newShayari: List<ShayariEntity> = emptyList(),
        val featuredShayari: ShayariEntity? = null,
        val refreshSeed: Long = 0L
    )

    private data class FilterResult(
        val filtered: List<ShayariEntity> = emptyList(),
        val selectedCategoryId: String? = null,
        val searchQuery: String = "",
        val feedMode: FeedSortMode = FeedSortMode.ALL
    )

    private data class FilterInputs(
        val query: String,
        val selectedCategoryId: String?,
        val refreshSeed: Long,
        val feedMode: FeedSortMode
    )

    private val catalogDerivedFlow: StateFlow<CatalogDerivedState> = combine(
        allShayariSharedFlow,
        refreshSeedFlow
    ) { all, refreshSeed ->
        val counts = HashMap<String, Int>(ShayariCategory.entries.size * 2)
        val featuredPool = ArrayList<ShayariEntity>(64)
        val renownedPoetPool = ArrayList<ShayariEntity>(256)
        val communityAndUserPool = ArrayList<ShayariEntity>(64)

        for (item in all) {
            if (ShayariTagMatcher.hasMultiTagMetadata(item)) {
                val matchedCats = ShayariTagMatcher.matchingCategoryIds(item.categoryId, item.moodTag)
                for (catId in matchedCats) {
                    counts[catId] = (counts[catId] ?: 0) + 1
                }
            } else {
                counts[item.categoryId] = (counts[item.categoryId] ?: 0) + 1
            }
            if (item.id >= ONLINE_COMMUNITY_ID_BASE || item.id >= ShayariRepository.USER_POST_ID_BASE) {
                communityAndUserPool.add(item)
            }
            if (item.isFeatured) {
                featuredPool.add(item)
            } else if (item.poet in POPULAR_POETS) {
                renownedPoetPool.add(item)
            }
        }

        val combinedPopular = when {
            featuredPool.isNotEmpty() || renownedPoetPool.isNotEmpty() -> {
                ArrayList<ShayariEntity>(featuredPool.size + renownedPoetPool.size).apply {
                    addAll(featuredPool)
                    addAll(renownedPoetPool)
                }
            }
            else -> all
        }
        val popularList = if (combinedPopular.size > 1) {
            combinedPopular.shuffled(Random(refreshSeed)).take(60)
        } else {
            combinedPopular
        }

        // Trending blends featured + community + fresh category-diverse shayaris shuffled per launch/refresh
        val trendingSeed = refreshSeed xor 0x5F3759DFL
        val trendingBase = ArrayList<ShayariEntity>(96).apply {
            addAll(featuredPool.shuffled(Random(trendingSeed)).take(30))
            addAll(communityAndUserPool.take(20))
            if (all.size > 40) {
                val step = (all.size / 40).coerceAtLeast(1)
                var idx = ((refreshSeed and 0x7FFFFFFFL) % step).toInt()
                while (idx < all.size && size < 80) {
                    add(all[idx])
                    idx += step
                }
            }
        }
        val trendingList = trendingBase.distinctBy { it.id }.shuffled(Random(trendingSeed xor 19L)).take(50)

        // New shows online community & user posts first, then fresh high-id catalog entries shuffled slightly
        val catalogFresh = all.filter {
            it.id < ONLINE_COMMUNITY_ID_BASE && it.id < ShayariRepository.USER_POST_ID_BASE
        }.sortedByDescending { it.id }.take(120).shuffled(Random(refreshSeed xor 0x123456L)).take(45)
        val newList = (communityAndUserPool + catalogFresh).distinctBy { it.id }.take(55)

        CatalogDerivedState(
            isLoaded = all.isNotEmpty(),
            allShayari = all,
            categoryCounts = counts,
            popularShayari = popularList,
            trendingShayari = trendingList.ifEmpty { popularList },
            newShayari = newList.ifEmpty { popularList },
            featuredShayari = popularList.firstOrNull(),
            refreshSeed = refreshSeed
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CatalogDerivedState(
                isLoaded = quickStartCatalog.isNotEmpty(),
                allShayari = quickStartCatalog,
                categoryCounts = initialQuickCounts,
                popularShayari = initialQuickPopular,
                trendingShayari = initialQuickTrending,
                newShayari = initialQuickNew,
                featuredShayari = initialQuickPopular.firstOrNull(),
                refreshSeed = initialLaunchSeed
            )
        )

    private val filterInputsFlow = combine(
        searchQueryFlow,
        selectedCategoryFlow,
        refreshSeedFlow,
        feedModeFlow
    ) { query, selectedCat, refreshSeed, feedMode ->
        FilterInputs(query, selectedCat, refreshSeed, feedMode)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredFlow: StateFlow<FilterResult> = combine(
        allShayariSharedFlow,
        filterInputsFlow
    ) { allItems, inputs ->
        allItems to inputs
    }
        .mapLatest { (allItems, inputs) ->
            val (query, selectedCat, refreshSeed, feedMode) = inputs
            val trimmed = query.trim()
            val baseFiltered = when {
                // Fast-path: Home screen & category filter NEVER wait for heavy search normalization!
                trimmed.isEmpty() && selectedCat == null -> allItems
                trimmed.isEmpty() -> allItems.filter { item ->
                    item.categoryId == selectedCat ||
                        (ShayariTagMatcher.hasMultiTagMetadata(item) &&
                            selectedCat in ShayariTagMatcher.matchingCategoryIds(item.categoryId, item.moodTag))
                }
                else -> {
                    val spec = ShayariTagMatcher.buildSearchSpec(trimmed)
                    if (spec.matchAllFallback && selectedCat == null) {
                        allItems
                    } else {
                        val indexedAll = getOrBuildSearchIndex(allItems)
                        val scored = ArrayList<Pair<Int, ShayariEntity>>()
                        var firstScore = -1
                        var hasDistinctScores = false
                        val ctx = currentCoroutineContext()
                        for (idx in indexedAll.indices) {
                            if ((idx and 511) == 0) {
                                ctx.ensureActive()
                            }
                            val entry = indexedAll[idx]
                            val item = entry.entity
                            if (selectedCat != null) {
                                val inSelectedCat = item.categoryId == selectedCat ||
                                    (entry.multiCategoryIds != null && selectedCat in entry.multiCategoryIds)
                                if (!inSelectedCat) continue
                            }
                            val score = ShayariTagMatcher.scoreMatch(
                                spec = spec,
                                primaryCategoryId = item.categoryId,
                                multiCategoryIds = entry.multiCategoryIds,
                                normCouplet = entry.normCouplet,
                                normPoet = entry.normPoet,
                                normMoodTag = entry.normMoodTag
                            )
                            if (score > 0) {
                                if (firstScore < 0) {
                                    firstScore = score
                                } else if (score != firstScore) {
                                    hasDistinctScores = true
                                }
                                scored.add(score to item)
                            }
                        }
                        if (hasDistinctScores && scored.size > 1) {
                            ctx.ensureActive()
                            scored.sortByDescending { it.first }
                        }
                        scored.map { it.second }
                    }
                }
            }
            val filtered = if (trimmed.isEmpty()) {
                when (feedMode) {
                    FeedSortMode.ALL -> {
                        val onlineAndUser = baseFiltered.filter {
                            it.id >= ONLINE_COMMUNITY_ID_BASE || it.id >= ShayariRepository.USER_POST_ID_BASE
                        }
                        val rest = if (onlineAndUser.isEmpty()) {
                            baseFiltered
                        } else {
                            baseFiltered.filter {
                                it.id < ONLINE_COMMUNITY_ID_BASE && it.id < ShayariRepository.USER_POST_ID_BASE
                            }
                        }
                        onlineAndUser + rest.shuffled(Random(refreshSeed))
                    }
                    FeedSortMode.TRENDING -> {
                        val hot = baseFiltered.filter {
                            it.isFeatured || it.poet in POPULAR_POETS ||
                                it.id >= ONLINE_COMMUNITY_ID_BASE || it.id >= ShayariRepository.USER_POST_ID_BASE
                        }
                        val pool = if (hot.size >= 15) hot else baseFiltered
                        pool.shuffled(Random(refreshSeed xor 0x3333L))
                    }
                    FeedSortMode.NEW -> {
                        val onlineAndUser = baseFiltered.filter {
                            it.id >= ONLINE_COMMUNITY_ID_BASE || it.id >= ShayariRepository.USER_POST_ID_BASE
                        }
                        val restNewest = baseFiltered.filter {
                            it.id < ONLINE_COMMUNITY_ID_BASE && it.id < ShayariRepository.USER_POST_ID_BASE
                        }.sortedByDescending { it.id }
                        val freshTop = restNewest.take(180).shuffled(Random(refreshSeed xor 0x7777L))
                        val freshTail = if (restNewest.size > 180) {
                            restNewest.drop(180).shuffled(Random(refreshSeed xor 0x8888L))
                        } else {
                            emptyList()
                        }
                        onlineAndUser + freshTop + freshTail
                    }
                    FeedSortMode.POPULAR -> {
                        val popular = baseFiltered.filter { it.isFeatured || it.poet in POPULAR_POETS }
                        val pool = if (popular.size >= 10) popular else baseFiltered
                        pool.shuffled(Random(refreshSeed xor 0xAAAAAL))
                    }
                }
            } else {
                baseFiltered
            }
            FilterResult(
                filtered = filtered,
                selectedCategoryId = selectedCat,
                searchQuery = query,
                feedMode = feedMode
            )
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = FilterResult(
                filtered = quickStartCatalog.shuffled(Random(initialLaunchSeed))
            )
        )

    private val favoritesFlow: StateFlow<List<ShayariEntity>> = repository.favoriteShayari.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    private val preferencesFlow: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = initialPreferences
    )

    val uiState: StateFlow<ShayariUiState> = combine(
        catalogDerivedFlow,
        filteredFlow,
        favoritesFlow,
        preferencesFlow,
        combine(searchQueryFlow, shuffleTickFlow) { q, tick -> q to tick }
    ) { catalog, filterResult, favorites, prefs, (liveSearchQuery, shuffleTick) ->
        ShayariUiState(
            isLoading = !catalog.isLoaded,
            allShayari = catalog.allShayari,
            filteredShayari = filterResult.filtered,
            favoriteShayari = favorites,
            featuredShayari = catalog.featuredShayari,
            popularShayari = catalog.popularShayari,
            trendingShayari = catalog.trendingShayari,
            newShayari = catalog.newShayari,
            selectedFeedMode = filterResult.feedMode,
            refreshSeed = catalog.refreshSeed,
            feedShuffleTick = shuffleTick,
            categoryCounts = catalog.categoryCounts,
            selectedCategoryId = filterResult.selectedCategoryId,
            searchQuery = liveSearchQuery,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ShayariUiState(
            isLoading = false,
            allShayari = quickStartCatalog,
            filteredShayari = quickStartCatalog.shuffled(Random(initialLaunchSeed)),
            featuredShayari = initialQuickPopular.firstOrNull(),
            popularShayari = initialQuickPopular,
            trendingShayari = initialQuickTrending,
            newShayari = initialQuickNew,
            refreshSeed = initialLaunchSeed,
            categoryCounts = initialQuickCounts,
            preferences = initialPreferences
        )
    )

    fun refreshFeed() {
        searchQueryFlow.value = ""
        selectedCategoryFlow.value = null
        refreshSeedFlow.value = System.currentTimeMillis()
        shuffleTickFlow.value += 1
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun reshuffleFeed() {
        refreshSeedFlow.value = System.currentTimeMillis()
        shuffleTickFlow.value += 1
    }

    fun setFeedMode(mode: FeedSortMode) {
        feedModeFlow.value = mode
        refreshSeedFlow.value = System.currentTimeMillis()
        shuffleTickFlow.value += 1
    }

    fun onSearchQueryChanged(query: String) {
        if (query.isNotBlank() && selectedCategoryFlow.value != null) {
            selectedCategoryFlow.value = null
        }
        searchQueryFlow.value = query
    }

    fun onCategorySelected(categoryId: String?) {
        selectedCategoryFlow.value = categoryId
        refreshSeedFlow.value = System.currentTimeMillis()
    }

    fun toggleFavorite(shayari: ShayariEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(shayari.id, shayari.isFavorite)
        }
    }

    fun cycleThemeMode(currentlyDarkSystem: Boolean) {
        viewModelScope.launch {
            val current = uiState.value.preferences.themeMode
            val next = when (current) {
                ThemeModeOption.SYSTEM -> if (currentlyDarkSystem) ThemeModeOption.LIGHT else ThemeModeOption.DARK
                ThemeModeOption.LIGHT -> ThemeModeOption.DARK
                ThemeModeOption.DARK -> ThemeModeOption.LIGHT
            }
            preferencesRepository.setThemeMode(next)
        }
    }

    fun setThemeMode(mode: ThemeModeOption) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setFontScale(scale: FontScaleOption) {
        viewModelScope.launch {
            preferencesRepository.setFontScale(scale)
        }
    }

    fun setFontStyle(style: ShayariFontStyle) {
        viewModelScope.launch {
            preferencesRepository.setFontStyle(style)
        }
    }

    fun resetReadingTypography() {
        viewModelScope.launch {
            preferencesRepository.setFontScale(FontScaleOption.MEDIUM)
            preferencesRepository.setFontStyle(ShayariFontStyle.CLASSIC_SERIF)
        }
    }

    fun setCardStyle(style: CardStyle) {
        viewModelScope.launch {
            preferencesRepository.setCardStyle(style)
        }
    }

    fun setAuthorPenName(name: String) {
        viewModelScope.launch {
            preferencesRepository.setAuthorPenName(name)
        }
    }

    fun setReadingBgmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReadingBgmEnabled(enabled)
        }
    }

    fun setReadingBgmTrack(track: ReadingAmbientTrack, enablePlayback: Boolean = true) {
        viewModelScope.launch {
            preferencesRepository.setReadingBgmTrackId(track.id)
            if (enablePlayback) {
                preferencesRepository.setReadingBgmAutoMood(false)
                preferencesRepository.setReadingBgmEnabled(true)
            }
        }
    }

    fun setReadingBgmVolume(volume: Float) {
        viewModelScope.launch {
            preferencesRepository.setReadingBgmVolume(volume)
        }
    }

    fun setReadingBgmAutoMood(autoMood: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReadingBgmAutoMood(autoMood)
        }
    }

    fun toggleOwnerStatsEnabled(onToggled: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val enabled = preferencesRepository.toggleOwnerStatsEnabled()
            onToggled(enabled)
        }
    }

    fun registerLocalAccount(
        fullName: String,
        username: String,
        contact: String,
        password: String,
        bio: String,
        socialLinks: com.example.data.model.SocialLinks,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            preferencesRepository.registerLocalAccount(
                fullName = fullName,
                username = username,
                contact = contact,
                password = password,
                bio = bio,
                socialLinks = socialLinks
            )
            onComplete()
        }
    }

    fun loginLocalAccount(
        identifier: String,
        password: String,
        onResult: (com.example.data.local.LoginLocalResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = preferencesRepository.loginLocalAccount(identifier, password)
            onResult(result)
        }
    }

    fun resetLocalPasswordAndLogin(
        newPassword: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val ok = preferencesRepository.resetLocalPasswordAndLogin(newPassword)
            onResult(ok)
        }
    }

    fun logoutLocalAccount(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            preferencesRepository.logoutLocalAccount()
            onComplete()
        }
    }

    fun updateLocalProfileAndSocialLinks(
        penName: String,
        bio: String,
        socialLinks: com.example.data.model.SocialLinks,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            preferencesRepository.updateLocalProfileAndSocialLinks(
                penName = penName,
                bio = bio,
                socialLinks = socialLinks
            )
            onComplete()
        }
    }

    fun updateEasyProfile(
        penName: String,
        bio: String,
        profilePhotoUri: String,
        socialLinks: com.example.data.model.SocialLinks? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            preferencesRepository.updateEasyProfile(
                penName = penName,
                bio = bio,
                profilePhotoUri = profilePhotoUri,
                socialLinks = socialLinks
            )
            onComplete()
        }
    }

    fun quickCreateNameAccount(
        fullName: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            preferencesRepository.quickCreateNameAccount(fullName)
            onComplete()
        }
    }

    fun updateOnlineCommunityPosts(posts: List<CommunityShayari>) {
        val mapped = posts.mapNotNull { post ->
            val cleanCouplet = post.couplet.trim()
            if (cleanCouplet.isEmpty()) return@mapNotNull null
            val cat = ShayariCategory.fromId(post.categoryId)
            val displayMood = post.promptTitle.trim().ifBlank { cat.titleHi }
            ShayariEntity(
                id = onlineCommunityCatalogId(post.id),
                couplet = cleanCouplet,
                poet = post.penName.trim().ifBlank { "शायर दोस्त" },
                categoryId = cat.id,
                moodTag = displayMood,
                isFavorite = false,
                isFeatured = false
            )
        }
        onlineCommunityPostsFlow.value = mapped
    }

    fun upsertUserPostToCatalog(
        personalId: String,
        couplet: String,
        authorName: String,
        title: String = "",
        themeTag: String = "",
        primaryCategoryId: String? = null
    ) {
        viewModelScope.launch {
            repository.upsertUserPostToCatalog(
                personalId = personalId,
                couplet = couplet,
                authorName = authorName,
                title = title,
                themeTag = themeTag,
                primaryCategoryId = primaryCategoryId
            )
        }
    }

    fun removeUserPostFromCatalog(personalId: String) {
        viewModelScope.launch {
            repository.removeUserPostFromCatalog(personalId)
        }
    }

    fun setDailyNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setDailyNotificationSettings(enabled, hour, minute)
        }
    }

    companion object {
        const val ONLINE_COMMUNITY_ID_BASE = 2_000_000

        fun onlineCommunityCatalogId(communityDocId: String): Int {
            val positiveHash = (communityDocId.hashCode() and 0x3FFFFFFF) % 900_000_000
            return ONLINE_COMMUNITY_ID_BASE + positiveHash
        }

        private fun dedupeKey(couplet: String, poet: String): String {
            return "${couplet.trim().replace(Regex("\\s+"), " ").lowercase()}|${poet.trim().lowercase()}"
        }

        private val POPULAR_POETS = setOf(
            "मिर्ज़ा ग़ालिब",
            "गुलज़ार",
            "अल्लामा इक़बाल",
            "अहमद फ़राज़",
            "दुष्यंत कुमार",
            "बशीर बद्र",
            "निदा फ़ाज़ली",
            "फ़ैज़ अहमद फ़ैज़",
            "मुनव्वर राना",
            "बिस्मिल अज़ीमाबादी",
            "राहत इंदौरी",
            "जौन एलिया",
            "परवीन शाकिर",
            "कुमार विश्वास",
            "वसीम बरेलवी",
            "मीर तक़ी मीर"
        )
    }

    class Factory(
        private val repository: ShayariRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShayariViewModel(repository, preferencesRepository) as T
        }
    }
}
