package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ShayariSeedData
import com.example.data.model.ShayariCategory
import com.example.data.model.ShayariEntity
import com.example.data.model.ShayariTagMatcher
import com.example.data.model.shayariCommentKey
import com.example.ui.components.DynamicFeedModeBar
import com.example.ui.components.FeedSortMode
import com.example.ui.components.FloatingScrollButtons
import com.example.ui.components.InFeedDynamicDiscoveryBlock
import com.example.ui.components.OptimizedDrawableImage
import com.example.ui.components.ReaderDiscoveryEngine
import com.example.ui.components.ShayariCardItem
import kotlin.random.Random

private val CATEGORY_CARD_SHAPE = RoundedCornerShape(12.dp)

@Composable
fun CategoriesScreen(
    categoryCounts: Map<String, Int>,
    onCategoryClick: (ShayariCategory) -> Unit,
    onBack: () -> Unit = {},
    isOwner: Boolean = false,
    showCounts: Boolean = isOwner,
    onTripleTapOwnerToggle: (() -> Unit)? = null,
    onOpenAdminDashboard: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val totalShayariCount = categoryCounts.values.sum().takeIf { it > 0 }
        ?: ShayariSeedData.EXPECTED_CATALOG_SIZE

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("categories_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                val catLastTapMs = remember { longArrayOf(0L) }
                val catTapCount = remember { intArrayOf(0) }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = onTripleTapOwnerToggle != null) {
                            val now = System.currentTimeMillis()
                            if (now - catLastTapMs[0] <= 900L) {
                                catTapCount[0] += 1
                            } else {
                                catTapCount[0] = 1
                            }
                            catLastTapMs[0] = now
                            if (catTapCount[0] >= 3) {
                                catTapCount[0] = 0
                                onTripleTapOwnerToggle?.invoke()
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("categories_header_title")
                ) {
                    Text(
                        text = stringResource(R.string.action_categories),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (showCounts) {
                            "${ShayariCategory.entries.size} कैटेगरी में $totalShayariCount शायरी"
                        } else {
                            "${ShayariCategory.entries.size} दिलकश कैटेगरी"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isOwner && onOpenAdminDashboard != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAdminDashboard)
                            .testTag("categories_open_admin_dashboard_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = stringResource(R.string.admin_dashboard_title),
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Dashboard",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 108.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ShayariCategory.entries, key = { it.id }) { category ->
                    val count = categoryCounts[category.id] ?: 0
                    CategoryImageGridCard(
                        category = category,
                        count = count,
                        showCount = showCounts,
                        onClick = { onCategoryClick(category) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryImageGridCard(
    category: ShayariCategory,
    count: Int,
    showCount: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CATEGORY_CARD_SHAPE,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(CATEGORY_CARD_SHAPE)
            .clickable(onClick = onClick)
            .testTag("category_grid_card_${category.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            OptimizedDrawableImage(
                resId = category.backgroundResId,
                contentDescription = null,
                widthPx = 320,
                heightPx = 220,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                category.lightAccent.copy(alpha = 0.30f),
                                Color(0xDC101018)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = category.emoji,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (showCount) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC120A10),
                            border = BorderStroke(0.9.dp, Color(0xFFE6BE78).copy(alpha = 0.72f)),
                            modifier = Modifier.testTag("category_count_badge_${category.id}")
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFFF8F0),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = category.titleHi,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = category.taglineHi,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp
                        ),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryDetailScreen(
    category: ShayariCategory,
    shayariList: List<ShayariEntity>,
    onBack: () -> Unit,
    onOpenReader: (ShayariEntity) -> Unit,
    onToggleFavorite: (ShayariEntity) -> Unit,
    onComment: (ShayariEntity) -> Unit,
    onShare: (ShayariEntity) -> Unit,
    commentCounts: Map<String, Int> = emptyMap(),
    isOwner: Boolean = false,
    showCounts: Boolean = isOwner,
    allShayari: List<ShayariEntity> = emptyList(),
    popularShayari: List<ShayariEntity> = emptyList(),
    onOpenCategory: ((ShayariCategory) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.4f
    val accent = if (isDarkTheme) category.darkAccent else category.lightAccent
    val listState = rememberLazyListState()

    var selectedMode by remember(category.id) { mutableStateOf(FeedSortMode.ALL) }
    var shuffleTick by remember(category.id) { mutableIntStateOf(0) }
    var shuffleSeed by remember(category.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var activeTag by remember(category.id) { mutableStateOf<String?>(null) }

    val relatedCategories = remember(category.id) {
        ReaderDiscoveryEngine.relatedCategoriesFor(category.id)
            .filter { it.id != category.id }
    }

    val categoryTags = remember(category.id, shuffleSeed) {
        ShayariTagMatcher.suggestedTagsForCategory(category.id)
            .distinct()
            .shuffled(Random(shuffleSeed xor category.id.hashCode().toLong()))
            .take(12)
    }

    val displayedList = remember(shayariList, selectedMode, shuffleSeed, activeTag) {
        val tagFiltered = if (activeTag.isNullOrBlank()) {
            shayariList
        } else {
            val queryNorm = ShayariTagMatcher.normalizeForSearch(activeTag.orEmpty())
            shayariList.filter { item ->
                ShayariTagMatcher.normalizeForSearch(item.moodTag).contains(queryNorm) ||
                    ShayariTagMatcher.normalizeForSearch(item.couplet).contains(queryNorm) ||
                    ShayariTagMatcher.normalizeForSearch(item.poet).contains(queryNorm)
            }
        }
        when (selectedMode) {
            FeedSortMode.ALL -> if (tagFiltered.size <= 1) tagFiltered else tagFiltered.shuffled(Random(shuffleSeed))
            FeedSortMode.TRENDING -> tagFiltered.sortedByDescending { item ->
                (if (item.isFeatured) 30 else 0) + Random(shuffleSeed + item.id * 31L).nextInt(0, 35)
            }
            FeedSortMode.NEW -> tagFiltered.sortedByDescending { item ->
                item.id + Random(shuffleSeed + item.id * 17L).nextInt(0, 8)
            }
            FeedSortMode.POPULAR -> tagFiltered.sortedByDescending { item ->
                (if (item.isFeatured) 50 else 0) +
                    (if (item.isFavorite) 25 else 0) +
                    Random(shuffleSeed + item.id * 53L).nextInt(0, 28)
            }
        }
    }

    val discoveryPool = remember(allShayari, shayariList) {
        allShayari.ifEmpty { shayariList }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Top Header with Back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("category_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = category.emoji)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${category.titleHi} ${category.emoji}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (showCounts) {
                            "${category.taglineHi} • ${displayedList.size} शायरी"
                        } else {
                            category.taglineHi
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("category_detail_subtitle")
                    )
                }
            }

            // Dynamic Mode Bar (Mix / Trending / New / Popular + Reshuffle)
            DynamicFeedModeBar(
                selectedMode = selectedMode,
                shuffleTick = shuffleTick,
                onSelectMode = { mode ->
                    selectedMode = mode
                    shuffleTick += 1
                    shuffleSeed = System.currentTimeMillis() + shuffleTick * 97L
                },
                onReshuffle = {
                    shuffleTick += 1
                    shuffleSeed = System.currentTimeMillis() + shuffleTick * 131L
                },
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Related Categories & Category Tags Strip
            if (relatedCategories.isNotEmpty() || categoryTags.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .testTag("category_dynamic_strip"),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activeTag != null) {
                        item(key = "clear_active_tag") {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { activeTag = null }
                                    .testTag("category_clear_tag_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "टैग हटाएँ",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "#$activeTag",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (onOpenCategory != null) {
                        items(relatedCategories, key = { "rel_cat_${it.id}" }) { relCat ->
                            val relAccent = if (isDarkTheme) relCat.darkAccent else relCat.lightAccent
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = relAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, relAccent.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenCategory(relCat) }
                                    .testTag("related_category_chip_${relCat.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = relCat.icon,
                                        contentDescription = relCat.titleHi,
                                        tint = relAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = relCat.titleHi,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    items(categoryTags, key = { "cat_tag_$it" }) { tag ->
                        val isSelected = activeTag.equals(tag, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                }
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    activeTag = if (isSelected) null else tag
                                }
                                .testTag("category_tag_chip_$tag")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                    },
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (displayedList.isEmpty() && activeTag != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "\"#$activeTag\" टैग के लिए यहाँ कोई शायरी नहीं मिली",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { activeTag = null },
                            modifier = Modifier.testTag("category_reset_tag_button")
                        ) {
                            Text("सभी शायरियाँ दिखाएँ")
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(
                        items = displayedList,
                        key = { _, shayari -> shayari.id },
                        contentType = { _, _ -> if (category.isJokeCategory) "joke_card" else "shayari_card" }
                    ) { index, shayari ->
                        ShayariCardItem(
                            shayari = shayari,
                            commentCount = commentCounts[shayariCommentKey(shayari.id)] ?: 0,
                            onOpenReader = { onOpenReader(shayari) },
                            onToggleFavorite = { onToggleFavorite(shayari) },
                            onComment = { onComment(shayari) },
                            onShare = { onShare(shayari) }
                        )

                        // Inject dynamic Popular / Trending / Related discovery block every 6th card
                        val shouldShowBlock = displayedList.size >= 8 &&
                            (index + 1) % 6 == 0 &&
                            (index + 1) / 6 <= 4 &&
                            index < displayedList.lastIndex
                        if (shouldShowBlock) {
                            val blockNumber = (index + 1) / 6
                            val blockMeta = remember(blockNumber, category.id, shuffleSeed, discoveryPool, popularShayari) {
                                val relatedIds = relatedCategories.mapTo(HashSet()) { it.id }
                                val relatedPool = discoveryPool.filter { it.categoryId in relatedIds && it.id != shayari.id }
                                val popPool = popularShayari.ifEmpty { discoveryPool.filter { it.isFeatured } }
                                val seed = shuffleSeed + blockNumber * 193L
                                when ((blockNumber - 1) % 4) {
                                    0 -> Triple(
                                        "इस मूड से जुड़ी ख़ास शायरियाँ",
                                        Icons.Rounded.AutoAwesome,
                                        relatedPool.ifEmpty { discoveryPool }.shuffled(Random(seed)).take(8)
                                    )
                                    1 -> Triple(
                                        "ट्रेंडिंग महफ़िल",
                                        Icons.Rounded.LocalFireDepartment,
                                        discoveryPool.sortedByDescending {
                                            (if (it.isFeatured) 30 else 0) + Random(seed + it.id).nextInt(0, 40)
                                        }.take(8)
                                    )
                                    2 -> Triple(
                                        "लोकप्रिय व दिलकश शायरियाँ",
                                        Icons.Rounded.Star,
                                        popPool.ifEmpty { discoveryPool }.shuffled(Random(seed)).take(8)
                                    )
                                    else -> Triple(
                                        "ताज़ा व नई शायरियाँ",
                                        Icons.Rounded.NewReleases,
                                        discoveryPool.sortedByDescending { it.id }.take(40).shuffled(Random(seed)).take(8)
                                    )
                                }
                            }
                            val blockCats = remember(blockNumber, relatedCategories, shuffleSeed) {
                                relatedCategories.shuffled(Random(shuffleSeed + blockNumber * 41L)).take(4)
                            }
                            val blockTags = remember(blockNumber, categoryTags, shuffleSeed) {
                                categoryTags.shuffled(Random(shuffleSeed + blockNumber * 73L)).take(5)
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            InFeedDynamicDiscoveryBlock(
                                blockIndex = blockNumber,
                                titleHi = blockMeta.first,
                                icon = blockMeta.second,
                                items = blockMeta.third,
                                suggestedCategories = if (onOpenCategory != null) blockCats else emptyList(),
                                suggestedTags = blockTags,
                                onOpenShayari = { picked, _ -> onOpenReader(picked) },
                                onCategoryClick = { pickedCat -> onOpenCategory?.invoke(pickedCat) },
                                onTagClick = { pickedTag ->
                                    activeTag = if (activeTag.equals(pickedTag, ignoreCase = true)) null else pickedTag
                                }
                            )
                        }
                    }
                }
            }
        }

        if (displayedList.isNotEmpty()) {
            FloatingScrollButtons(
                listState = listState,
                modifier = Modifier
                    .align(BiasAlignment(horizontalBias = 1f, verticalBias = 0.36f))
                    .padding(end = 12.dp)
            )
        }
    }
}
