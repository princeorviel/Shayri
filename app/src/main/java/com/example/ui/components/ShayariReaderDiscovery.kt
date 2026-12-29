package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CardStyle
import com.example.data.model.ShayariCategory
import com.example.data.model.ShayariEntity
import com.example.data.model.ShayariFontStyle
import com.example.data.model.ShayariTagMatcher
import kotlin.random.Random

enum class ReaderDiscoveryMode(val labelHi: String) {
    RELATED("संबंधित"),
    POPULAR("लोकप्रिय")
}

object ReaderDiscoveryEngine {

    private val RELATED_CATEGORY_MAP: Map<String, List<ShayariCategory>> = mapOf(
        ShayariCategory.MOHABBAT.id to listOf(
            ShayariCategory.ROMANTIC, ShayariCategory.TAREEF, ShayariCategory.YAADEIN,
            ShayariCategory.SECRET_LOVE, ShayariCategory.BEWAFAI
        ),
        ShayariCategory.ROMANTIC.id to listOf(
            ShayariCategory.MOHABBAT, ShayariCategory.TAREEF, ShayariCategory.GEN_Z,
            ShayariCategory.YAADEIN, ShayariCategory.PRAKRITI
        ),
        ShayariCategory.BEWAFAI.id to listOf(
            ShayariCategory.DARD, ShayariCategory.AANSU, ShayariCategory.TANHAI,
            ShayariCategory.YAADEIN, ShayariCategory.SHARABI
        ),
        ShayariCategory.DARD.id to listOf(
            ShayariCategory.BEWAFAI, ShayariCategory.AANSU, ShayariCategory.TANHAI,
            ShayariCategory.YAADEIN, ShayariCategory.MAUT_JANAZA
        ),
        ShayariCategory.AANSU.id to listOf(
            ShayariCategory.DARD, ShayariCategory.BEWAFAI, ShayariCategory.TANHAI,
            ShayariCategory.YAADEIN, ShayariCategory.ZINDAGI
        ),
        ShayariCategory.TANHAI.id to listOf(
            ShayariCategory.YAADEIN, ShayariCategory.DARD, ShayariCategory.AANSU,
            ShayariCategory.PRAKRITI, ShayariCategory.SHARABI
        ),
        ShayariCategory.YAADEIN.id to listOf(
            ShayariCategory.TANHAI, ShayariCategory.MOHABBAT, ShayariCategory.DARD,
            ShayariCategory.WAQT, ShayariCategory.ZINDAGI
        ),
        ShayariCategory.ZINDAGI.id to listOf(
            ShayariCategory.HAUSLA, ShayariCategory.WAQT, ShayariCategory.MUSAFIR,
            ShayariCategory.AAINA, ShayariCategory.KHUSHI
        ),
        ShayariCategory.HAUSLA.id to listOf(
            ShayariCategory.ZINDAGI, ShayariCategory.ATTITUDE, ShayariCategory.MUSAFIR,
            ShayariCategory.KHUSHI, ShayariCategory.DESHPREM
        ),
        ShayariCategory.DOSTI.id to listOf(
            ShayariCategory.KHUSHI, ShayariCategory.ZINDAGI, ShayariCategory.YAADEIN,
            ShayariCategory.ATTITUDE, ShayariCategory.PARIVAR
        ),
        ShayariCategory.ATTITUDE.id to listOf(
            ShayariCategory.HAUSLA, ShayariCategory.GEN_Z, ShayariCategory.ZINDAGI,
            ShayariCategory.DOSTI, ShayariCategory.TAREEF
        ),
        ShayariCategory.SHARABI.id to listOf(
            ShayariCategory.BEWAFAI, ShayariCategory.DARD, ShayariCategory.TANHAI,
            ShayariCategory.YAADEIN, ShayariCategory.ZINDAGI
        ),
        ShayariCategory.KHUDA_RAB.id to listOf(
            ShayariCategory.ZINDAGI, ShayariCategory.HAUSLA, ShayariCategory.WAQT,
            ShayariCategory.PARIVAR, ShayariCategory.MAUT_JANAZA
        ),
        ShayariCategory.MAUT_JANAZA.id to listOf(
            ShayariCategory.DARD, ShayariCategory.KHUDA_RAB, ShayariCategory.ZINDAGI,
            ShayariCategory.WAQT, ShayariCategory.AANSU
        )
    )

    private val FALLBACK_RELATED_CATS = listOf(
        ShayariCategory.MOHABBAT,
        ShayariCategory.DARD,
        ShayariCategory.ZINDAGI,
        ShayariCategory.HAUSLA,
        ShayariCategory.DOSTI
    )

    fun relatedCategoriesFor(categoryId: String): List<ShayariCategory> {
        val primary = ShayariCategory.fromId(categoryId)
        val mapped = RELATED_CATEGORY_MAP[categoryId]
            ?: FALLBACK_RELATED_CATS.filter { it.id != primary.id }
        val result = LinkedHashSet<ShayariCategory>()
        result.add(primary)
        result.addAll(mapped)
        return result.take(5)
    }

    fun dynamicTagsFor(shayari: ShayariEntity): List<String> {
        val ordered = LinkedHashSet<String>()
        ShayariTagMatcher.parseTags(shayari.moodTag).forEach { tag ->
            if (tag.isNotBlank() && tag.length <= 22) ordered.add(tag)
        }
        ShayariTagMatcher.suggestedTagsForCategory(shayari.categoryId).forEach { tag ->
            if (ordered.size >= 7) return@forEach
            val clean = tag.trim()
            if (clean.isNotEmpty() && clean.length <= 20) {
                ordered.add(clean)
            }
        }
        return ordered.take(7)
    }

    fun findRelated(
        current: ShayariEntity,
        catalog: List<ShayariEntity>,
        filterCategoryId: String?,
        filterTag: String?,
        shuffleSeed: Long,
        limit: Int = 14
    ): List<ShayariEntity> {
        if (catalog.isEmpty()) return emptyList()
        val currentTagsNorm = ShayariTagMatcher.parseTags(current.moodTag)
            .map { ShayariTagMatcher.normalizeForSearch(it) }
            .filter { it.length >= 2 }
            .toSet()
        val normFilterTag = filterTag?.let { ShayariTagMatcher.normalizeForSearch(it) }.orEmpty()
        val hasTagFilter = normFilterTag.isNotEmpty()
        val siblingIds = relatedCategoriesFor(current.categoryId).map { it.id }.toSet()

        // Fast sampled scan for huge 30k catalogs while keeping quality very high
        val candidates = if (catalog.size > 1200) {
            val picked = ArrayList<ShayariEntity>(1200)
            val targetCat = filterCategoryId ?: current.categoryId
            // Prioritize same/sibling category + featured items first
            for (item in catalog) {
                if (item.id == current.id) continue
                if (item.categoryId == targetCat ||
                    (filterCategoryId == null && item.categoryId in siblingIds) ||
                    (filterCategoryId == null && item.poet == current.poet) ||
                    item.isFeatured
                ) {
                    picked.add(item)
                    if (picked.size >= 900) break
                }
            }
            if (picked.size < 400) {
                val step = (catalog.size / 400).coerceAtLeast(1)
                var i = 0
                while (i < catalog.size && picked.size < 1100) {
                    val item = catalog[i]
                    if (item.id != current.id) picked.add(item)
                    i += step
                }
            }
            picked
        } else {
            catalog
        }

        val scored = ArrayList<Pair<Int, ShayariEntity>>(candidates.size.coerceAtMost(256))
        val rng = Random(shuffleSeed xor (current.id.toLong() * 31L))
        for (item in candidates) {
            if (item.id == current.id) continue
            var score = 0

            if (filterCategoryId != null && item.categoryId == filterCategoryId) {
                score += 90
            } else if (filterCategoryId == null && item.categoryId == current.categoryId) {
                score += 50
            } else if (item.categoryId in siblingIds) {
                score += 22
            }

            if (hasTagFilter) {
                val normMood = ShayariTagMatcher.normalizeForSearch(item.moodTag)
                val normCouplet = ShayariTagMatcher.normalizeForSearch(item.couplet)
                if (normMood.contains(normFilterTag)) score += 110
                if (normCouplet.contains(normFilterTag)) score += 65
                if (score == 0) continue
            } else if (currentTagsNorm.isNotEmpty() && item.moodTag.isNotBlank()) {
                val normMood = ShayariTagMatcher.normalizeForSearch(item.moodTag)
                for (t in currentTagsNorm) {
                    if (normMood.contains(t)) {
                        score += 28
                        break
                    }
                }
            }

            if (item.poet == current.poet && current.poet.isNotBlank()) {
                score += 32
            }
            if (item.isFeatured) {
                score += 18
            }

            if (score > 0 || filterCategoryId == null) {
                // Small jitter for dynamic rotation feeling on every shuffle/auto-tick
                score += rng.nextInt(0, 19)
                scored.add(score to item)
            }
        }

        if (scored.isEmpty()) {
            return catalog.filter { it.id != current.id }.shuffled(rng).take(limit)
        }
        scored.sortByDescending { it.first }
        return scored.distinctBy { it.second.id }.take(limit).map { it.second }
    }

    fun findPopular(
        current: ShayariEntity,
        popularPool: List<ShayariEntity>,
        catalog: List<ShayariEntity>,
        shuffleSeed: Long,
        limit: Int = 14
    ): List<ShayariEntity> {
        val base = if (popularPool.isNotEmpty()) popularPool else catalog
        if (base.isEmpty()) return emptyList()
        val rng = Random(shuffleSeed xor 0x5A5A5AL xor current.id.toLong())
        val filtered = base.filter { it.id != current.id }
        if (filtered.isEmpty()) return emptyList()
        return filtered.shuffled(rng).distinctBy { it.id }.take(limit)
    }
}

/**
 * Compact dynamic Category & Tag pills placed smoothly below the poet attribution
 * while reading a shayari.
 */
@Composable
fun ReaderDynamicTagStrip(
    currentCategory: ShayariCategory,
    tags: List<String>,
    selectedFilterTag: String?,
    accentColor: Color,
    textColor: Color,
    onTagClick: (String) -> Unit,
    onCategoryClick: (ShayariCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("reader_dynamic_tag_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        item(key = "cat_${currentCategory.id}") {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.62f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onCategoryClick(currentCategory) }
                    .testTag("reader_active_category_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = currentCategory.icon,
                        contentDescription = currentCategory.titleHi,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = currentCategory.titleHi,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }

        items(tags, key = { "tag_$it" }) { tag ->
            val isSelected = selectedFilterTag.equals(tag, ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) {
                    accentColor.copy(alpha = 0.34f)
                } else {
                    Color.Black.copy(alpha = 0.28f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) accentColor else Color.White.copy(alpha = 0.24f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onTagClick(tag) }
                    .testTag("reader_tag_chip_$tag")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tag,
                        contentDescription = null,
                        tint = if (isSelected) accentColor else accentColor.copy(alpha = 0.78f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = textColor.copy(alpha = if (isSelected) 1f else 0.88f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Floating compact side rail of related category icons (with optional label expand toggle).
 * Mirrors the right-edge Reels indicator for balanced, attractive spatial feel.
 */
@Composable
fun ReaderCategoryIconRail(
    relatedCategories: List<ShayariCategory>,
    selectedCategoryId: String?,
    showLabels: Boolean,
    accentColor: Color,
    textColor: Color,
    onToggleLabels: () -> Unit,
    onCategorySelected: (ShayariCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.testTag("reader_category_icon_rail"),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Toggle compact icon-only vs icon+text labels
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onToggleLabels)
                .testTag("reader_icon_rail_toggle_labels"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = if (showLabels) accentColor.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.30f),
                border = BorderStroke(
                    1.dp,
                    if (showLabels) accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.22f)
                ),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.UnfoldMore,
                        contentDescription = "कैटेगरी नाम दिखाएँ या छुपाएँ",
                        tint = if (showLabels) accentColor else textColor.copy(alpha = 0.82f),
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(90f)
                    )
                }
            }
        }

        relatedCategories.forEach { cat ->
            val isSelected = selectedCategoryId == cat.id
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.08f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "cat_rail_scale"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .scale(scale)
                    .clip(RoundedCornerShape(50))
                    .clickable { onCategorySelected(cat) }
                    .testTag("reader_rail_cat_${cat.id}"),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) {
                        accentColor.copy(alpha = 0.34f)
                    } else {
                        Color.Black.copy(alpha = 0.34f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = if (isSelected) accentColor else Color.White.copy(alpha = 0.22f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (showLabels) 9.dp else 7.dp,
                            vertical = 7.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = cat.titleHi,
                            tint = if (isSelected) accentColor else cat.darkAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        AnimatedVisibility(
                            visible = showLabels,
                            enter = fadeIn(tween(180)) + slideInHorizontally { -it / 3 },
                            exit = fadeOut(tween(140)) + slideOutHorizontally { -it / 3 }
                        ) {
                            Text(
                                text = cat.titleHi,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.5.sp
                                ),
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dynamic bottom discovery dock for compact screens showing Related & Popular shayaris
 * with live auto-refresh indicator, mode toggle, shuffle, active filter pill, and collapse button.
 */
@Composable
fun ReaderDynamicDiscoveryDock(
    mode: ReaderDiscoveryMode,
    isExpanded: Boolean,
    items: List<ShayariEntity>,
    activeFilterLabel: String?,
    accentColor: Color,
    textColor: Color,
    selectedFontStyle: ShayariFontStyle,
    shuffleTick: Int,
    onModeSelected: (ReaderDiscoveryMode) -> Unit,
    onToggleExpanded: () -> Unit,
    onShuffle: () -> Unit,
    onClearFilter: () -> Unit,
    onItemClick: (ShayariEntity) -> Unit,
    onOpenCategory: ((ShayariCategory) -> Unit)? = null,
    activeCategory: ShayariCategory? = null,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "dynamic_live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot_alpha"
    )

    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
        color = Color(0xC90E0A14),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reader_discovery_dock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = if (isExpanded) 10.dp else 6.dp)
        ) {
            // Compact Header Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Subtle live dynamic dot
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .scale(pulseScale)
                            .background(accentColor.copy(alpha = pulseAlpha), CircleShape)
                    )

                    DiscoveryModePill(
                        selected = mode == ReaderDiscoveryMode.RELATED,
                        label = ReaderDiscoveryMode.RELATED.labelHi,
                        icon = Icons.Rounded.AutoAwesome,
                        accentColor = accentColor,
                        textColor = textColor,
                        testTag = "reader_discovery_tab_related",
                        onClick = { onModeSelected(ReaderDiscoveryMode.RELATED) }
                    )

                    DiscoveryModePill(
                        selected = mode == ReaderDiscoveryMode.POPULAR,
                        label = ReaderDiscoveryMode.POPULAR.labelHi,
                        icon = Icons.Rounded.TrendingUp,
                        accentColor = accentColor,
                        textColor = textColor,
                        testTag = "reader_discovery_tab_popular",
                        onClick = { onModeSelected(ReaderDiscoveryMode.POPULAR) }
                    )

                    if (activeFilterLabel != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentColor.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onClearFilter)
                                .testTag("reader_discovery_clear_filter")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = activeFilterLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "फ़िल्टर हटाएँ",
                                    tint = textColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onShuffle)
                            .testTag("reader_discovery_shuffle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "नई शायरियाँ दिखाएँ",
                            tint = accentColor.copy(alpha = 0.92f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onToggleExpanded)
                            .testTag("reader_discovery_expand_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isExpanded) {
                                Icons.Rounded.KeyboardArrowDown
                            } else {
                                Icons.Rounded.KeyboardArrowUp
                            },
                            contentDescription = if (isExpanded) "छुपाएँ" else "खोलें",
                            tint = textColor.copy(alpha = 0.88f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Dynamic animated horizontal strip of mini shayari cards
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                AnimatedContent(
                    targetState = Triple(mode, shuffleTick, activeFilterLabel),
                    transitionSpec = {
                        (fadeIn(tween(260)) + slideInHorizontally { it / 12 }) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "discovery_carousel_transition"
                ) { _ ->
                    if (items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "अभी इस टैग से जुड़ी और शायरियाँ खोज रहे हैं…",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reader_discovery_carousel")
                        ) {
                            items(items, key = { "${mode.name}_${it.id}" }) { shayari ->
                                DynamicMiniShayariCard(
                                    shayari = shayari,
                                    isPopularBadge = mode == ReaderDiscoveryMode.POPULAR || shayari.isFeatured,
                                    accentColor = accentColor,
                                    textColor = textColor,
                                    fontStyle = selectedFontStyle,
                                    onClick = { onItemClick(shayari) },
                                    modifier = Modifier.width(208.dp)
                                )
                            }

                            if (onOpenCategory != null && activeCategory != null) {
                                item(key = "open_cat_${activeCategory.id}") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = accentColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.48f)),
                                        modifier = Modifier
                                            .width(116.dp)
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onOpenCategory(activeCategory) }
                                            .testTag("reader_discovery_open_category")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.OpenInNew,
                                                contentDescription = activeCategory.titleHi,
                                                tint = accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.height(5.dp))
                                            Text(
                                                text = activeCategory.titleHi,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = textColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "सभी पढ़ें →",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = accentColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Side-by-side supporting pane shown on wide screens/tablets (>= 840.dp)
 * displaying Related & Popular shayaris and interactive category/tag badges.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderSideDiscoveryPane(
    currentCategory: ShayariCategory,
    relatedCategories: List<ShayariCategory>,
    tags: List<String>,
    selectedCategoryId: String?,
    selectedTag: String?,
    mode: ReaderDiscoveryMode,
    items: List<ShayariEntity>,
    cardStyle: CardStyle,
    fontStyle: ShayariFontStyle,
    shuffleTick: Int,
    onModeSelected: (ReaderDiscoveryMode) -> Unit,
    onCategorySelected: (ShayariCategory) -> Unit,
    onTagSelected: (String) -> Unit,
    onShuffle: () -> Unit,
    onClearFilter: () -> Unit,
    onItemClick: (ShayariEntity) -> Unit,
    onOpenCategory: ((ShayariCategory) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = cardStyle.accentColor
    val textColor = cardStyle.textColor

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xCC0D0914),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
            .widthIn(min = 270.dp, max = 330.dp)
            .fillMaxHeight()
            .testTag("reader_side_discovery_pane")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DiscoveryModePill(
                        selected = mode == ReaderDiscoveryMode.RELATED,
                        label = ReaderDiscoveryMode.RELATED.labelHi,
                        icon = Icons.Rounded.AutoAwesome,
                        accentColor = accent,
                        textColor = textColor,
                        testTag = "reader_side_tab_related",
                        onClick = { onModeSelected(ReaderDiscoveryMode.RELATED) }
                    )
                    DiscoveryModePill(
                        selected = mode == ReaderDiscoveryMode.POPULAR,
                        label = ReaderDiscoveryMode.POPULAR.labelHi,
                        icon = Icons.Rounded.TrendingUp,
                        accentColor = accent,
                        textColor = textColor,
                        testTag = "reader_side_tab_popular",
                        onClick = { onModeSelected(ReaderDiscoveryMode.POPULAR) }
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onShuffle)
                        .testTag("reader_side_shuffle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "नई शायरियाँ दिखाएँ",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Related categories icons + labels
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                relatedCategories.forEach { cat ->
                    val isSelected = selectedCategoryId == cat.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accent else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onCategorySelected(cat) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = cat.titleHi,
                                tint = if (isSelected) accent else cat.darkAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = cat.titleHi,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Compact tags row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(tags, key = { "side_tag_$it" }) { tag ->
                    val isSelected = selectedTag.equals(tag, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) accent.copy(alpha = 0.3f) else Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accent else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onTagSelected(tag) }
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = if (isSelected) accent else textColor.copy(alpha = 0.8f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (selectedCategoryId != null || selectedTag != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.18f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onClearFilter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "फ़िल्टर हटाएँ",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent
                        )
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "फ़िल्टर हटाएँ",
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = Triple(mode, shuffleTick, Pair(selectedCategoryId, selectedTag)),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "side_discovery_transition",
                modifier = Modifier.weight(1f)
            ) { _ ->
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items, key = { "side_${mode.name}_${it.id}" }) { shayari ->
                        DynamicMiniShayariCard(
                            shayari = shayari,
                            isPopularBadge = mode == ReaderDiscoveryMode.POPULAR || shayari.isFeatured,
                            accentColor = accent,
                            textColor = textColor,
                            fontStyle = fontStyle,
                            onClick = { onItemClick(shayari) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (onOpenCategory != null) {
                        item(key = "side_open_cat") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenCategory(currentCategory) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${currentCategory.titleHi} की सभी शायरियाँ देखें",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveryModePill(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    textColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else textColor.copy(alpha = 0.78f),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = if (selected) textColor else textColor.copy(alpha = 0.82f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DynamicMiniShayariCard(
    shayari: ShayariEntity,
    isPopularBadge: Boolean,
    accentColor: Color,
    textColor: Color,
    fontStyle: ShayariFontStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = remember(shayari.categoryId) { ShayariCategory.fromId(shayari.categoryId) }
    val firstTag = remember(shayari.moodTag) {
        ShayariTagMatcher.parseTags(shayari.moodTag).firstOrNull()?.take(14)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, category.darkAccent.copy(alpha = 0.34f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        category.darkAccent.copy(alpha = 0.16f),
                        Color(0xD8151020)
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("reader_discovery_card_${shayari.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.titleHi,
                        tint = category.darkAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = category.titleHi,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = category.darkAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!firstTag.isNullOrBlank() && firstTag != category.titleHi) {
                        Text(
                            text = "• #$firstTag",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = textColor.copy(alpha = 0.62f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isPopularBadge) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "लोकप्रिय",
                        tint = Color(0xFFFFB74D),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Text(
                text = shayari.couplet.replace("\n", " / "),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = fontStyle.fontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.5.sp
                ),
                color = textColor.copy(alpha = 0.94f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "— ${shayari.poet}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = fontStyle.fontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = accentColor.copy(alpha = 0.90f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
