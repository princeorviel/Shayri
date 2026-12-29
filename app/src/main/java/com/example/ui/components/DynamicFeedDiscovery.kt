package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ShayariCategory
import com.example.data.model.ShayariEntity
import com.example.data.model.ShayariTagMatcher
import com.example.ui.theme.LocalShayariReadingStyle
import kotlin.random.Random
import kotlinx.coroutines.delay

enum class FeedSortMode(
    val labelHi: String,
    val emoji: String,
    val icon: ImageVector
) {
    ALL("मिक्स", "🔀", Icons.Rounded.AutoAwesome),
    TRENDING("ट्रेंडिंग", "🔥", Icons.Rounded.LocalFireDepartment),
    NEW("नई शायरी", "✨", Icons.Rounded.NewReleases),
    POPULAR("लोकप्रिय", "⭐", Icons.Rounded.Star)
}

/**
 * Compact dynamic feed mode bar with live pulsing dot, All/Trending/New/Popular chips,
 * and an animated Reshuffle button.
 */
@Composable
fun DynamicFeedModeBar(
    selectedMode: FeedSortMode,
    shuffleTick: Int,
    onSelectMode: (FeedSortMode) -> Unit,
    onReshuffle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spinTarget = shuffleTick * 180f
    val spinAngle by animateFloatAsState(
        targetValue = spinTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "feed_shuffle_spin"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dynamic_feed_mode_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(FeedSortMode.entries, key = { it.name }) { mode ->
                val isSelected = selectedMode == mode
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = BorderStroke(
                        width = if (isSelected) 0.dp else 1.dp,
                        color = if (isSelected) {
                            Color.Transparent
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        }
                    ),
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectMode(mode) }
                        .testTag("feed_mode_${mode.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = mode.icon,
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = mode.labelHi,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Animated Reshuffle Button
        Box(
            modifier = Modifier
                .padding(end = 12.dp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onReshuffle)
                .testTag("feed_reshuffle_button"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "नई शायरियाँ रिशफल करें",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(spinAngle)
                    )
                }
            }
        }
    }
}

/**
 * Dynamic horizontal strip of trending bilingual tags with tiny icons.
 */
@Composable
fun DynamicTrendingTagsStrip(
    tags: List<String>,
    activeTag: String?,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tags.isEmpty()) return
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dynamic_trending_tags_strip"),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(tags, key = { "tr_tag_$it" }) { tag ->
            val isActive = activeTag.equals(tag, ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isActive) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isActive) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    }
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onTagClick(tag) }
                    .testTag("trending_tag_chip_$tag")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tag,
                        contentDescription = null,
                        tint = if (isActive) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        },
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isActive) {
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

/**
 * Dynamic auto-rotating spotlight shelf on Home showcasing New, Trending, and Popular shayaris
 * with category icons, tag pills, live pulsing indicator, and manual shuffle.
 */
@Composable
fun DynamicSpotlightShelf(
    trendingPool: List<ShayariEntity>,
    newPool: List<ShayariEntity>,
    popularPool: List<ShayariEntity>,
    refreshSeed: Long,
    onOpenShayari: (ShayariEntity, List<ShayariEntity>) -> Unit,
    onTagClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    excludeIds: Set<Int> = emptySet(),
    modifier: Modifier = Modifier
) {
    var activeShelfMode by remember { mutableStateOf(FeedSortMode.TRENDING) }
    var autoRotationTick by remember { mutableIntStateOf(0) }

    // Smooth auto-reshuffle inside the spotlight shelf every 11s
    LaunchedEffect(activeShelfMode, refreshSeed) {
        while (true) {
            delay(11_000L)
            autoRotationTick += 1
        }
    }

    val activeSource = remember(
        activeShelfMode,
        trendingPool,
        newPool,
        popularPool,
        refreshSeed,
        autoRotationTick,
        excludeIds
    ) {
        val raw = when (activeShelfMode) {
            FeedSortMode.TRENDING -> trendingPool.ifEmpty { popularPool }
            FeedSortMode.NEW -> newPool.ifEmpty { trendingPool }
            FeedSortMode.POPULAR, FeedSortMode.ALL -> popularPool.ifEmpty { trendingPool }
        }
        val base = if (excludeIds.isEmpty()) {
            raw
        } else {
            raw.filterNot { it.id in excludeIds }.ifEmpty { raw }
        }
        if (base.size <= 1) base
        else base.shuffled(Random(refreshSeed + autoRotationTick * 37L + activeShelfMode.ordinal * 97L)).take(12)
    }

    if (activeSource.isEmpty()) return

    val pulseTransition = rememberInfiniteTransition(label = "spotlight_live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlight_pulse_scale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("dynamic_spotlight_shelf")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(pulseScale)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Text(
                        text = when (activeShelfMode) {
                            FeedSortMode.TRENDING -> "ट्रेंडिंग महफ़िल"
                            FeedSortMode.NEW -> "ताज़ा व नई शायरियाँ"
                            else -> "लोकप्रिय ख़ास शायरियाँ"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { autoRotationTick += 1 }
                        .testTag("spotlight_shuffle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "नई शायरियाँ दिखाएँ",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Shelf mini mode tabs (Trending / New / Popular)
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(FeedSortMode.TRENDING, FeedSortMode.NEW, FeedSortMode.POPULAR).forEach { mode ->
                    val selected = activeShelfMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                activeShelfMode = mode
                                autoRotationTick += 1
                            }
                            .testTag("spotlight_tab_${mode.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = mode.icon,
                                contentDescription = null,
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = mode.labelHi,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = Pair(activeShelfMode, autoRotationTick),
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally { it / 14 }) togetherWith
                        fadeOut(tween(180))
                },
                label = "spotlight_carousel_content"
            ) { _ ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeSource, key = { "spot_${activeShelfMode.name}_${it.id}" }) { shayari ->
                        SpotlightMiniCard(
                            shayari = shayari,
                            badgeLabel = when (activeShelfMode) {
                                FeedSortMode.TRENDING -> "ट्रेंडिंग"
                                FeedSortMode.NEW -> "नई"
                                else -> "लोकप्रिय"
                            },
                            badgeIcon = activeShelfMode.icon,
                            onClick = { onOpenShayari(shayari, activeSource) },
                            onCategoryClick = { onCategoryClick(shayari.categoryId) },
                            onTagClick = onTagClick,
                            modifier = Modifier.width(238.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * In-feed dynamic discovery strip injected periodically inside Home & Category lists so
 * scrolling continuously surfaces fresh Related, Trending, Popular, and New shayaris + tags/categories.
 */
@Composable
fun InFeedDynamicDiscoveryBlock(
    blockIndex: Int,
    titleHi: String,
    icon: ImageVector,
    items: List<ShayariEntity>,
    suggestedCategories: List<ShayariCategory>,
    suggestedTags: List<String>,
    onOpenShayari: (ShayariEntity, List<ShayariEntity>) -> Unit,
    onCategoryClick: (ShayariCategory) -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("in_feed_discovery_block_$blockIndex")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = titleHi,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    modifier = Modifier.size(15.dp)
                )
            }

            if (suggestedCategories.isNotEmpty() || suggestedTags.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(suggestedCategories, key = { "blk_${blockIndex}_cat_${it.id}" }) { cat ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = cat.lightAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, cat.lightAccent.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onCategoryClick(cat) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.titleHi,
                                    tint = cat.lightAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = cat.titleHi,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    items(suggestedTags, key = { "blk_${blockIndex}_tag_$it" }) { tag ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onTagClick(tag) }
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { "blk_${blockIndex}_${it.id}" }) { shayari ->
                    SpotlightMiniCard(
                        shayari = shayari,
                        badgeLabel = if (shayari.isFeatured) "पॉपुलर" else null,
                        badgeIcon = Icons.Rounded.Star,
                        onClick = { onOpenShayari(shayari, items) },
                        onCategoryClick = { onCategoryClick(ShayariCategory.fromId(shayari.categoryId)) },
                        onTagClick = onTagClick,
                        modifier = Modifier.width(214.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotlightMiniCard(
    shayari: ShayariEntity,
    badgeLabel: String?,
    badgeIcon: ImageVector,
    onClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val category = remember(shayari.categoryId) { ShayariCategory.fromId(shayari.categoryId) }
    val readingStyle = LocalShayariReadingStyle.current
    val firstTag = remember(shayari.moodTag) {
        ShayariTagMatcher.parseTags(shayari.moodTag).firstOrNull()?.take(16)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, category.darkAccent.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        category.lightAccent.copy(alpha = 0.88f),
                        Color(0xFF19121E)
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("spotlight_card_${shayari.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.34f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onCategoryClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = category.titleHi,
                            tint = category.darkAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = category.titleHi,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                if (badgeLabel != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = Color(0xFFFFD580),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFFFD580)
                        )
                    }
                }
            }

            Text(
                text = shayari.couplet.replace("\n", " / "),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = readingStyle.fontStyle.fontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "— ${shayari.poet}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = readingStyle.fontStyle.fontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = category.darkAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (!firstTag.isNullOrBlank() && firstTag != category.titleHi) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "#$firstTag",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onTagClick(firstTag) }
                    )
                }
            }
        }
    }
}
