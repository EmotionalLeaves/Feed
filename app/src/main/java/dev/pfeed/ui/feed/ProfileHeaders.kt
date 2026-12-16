package dev.pfeed.ui.feed

import dev.pfeed.ui.theme.Radius

import dev.pfeed.ui.openTag
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.SwipeUp
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwipeLeft
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import dev.pfeed.domain.model.FeedMode
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ThumbsUpDown
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import dev.pfeed.ui.Routes
import dev.pfeed.ui.common.findActivity
import dev.pfeed.ui.theme.Accent
import dev.pfeed.ui.theme.HeartRed
import kotlinx.coroutines.flow.distinctUntilChanged

/** Save with the same little pop as Like when it turns on. */
/** The tags that show up most alongside [pageTag] in [items], to hop sideways to. */
internal fun relatedTags(items: List<MediaItem>, pageTag: String): List<Pair<String, String>> {
    val self = dev.pfeed.domain.reco.Features.normalizeTag(pageTag)
    return items.take(60).flatMap { Display.tags(it, max = 12) }
        .groupBy { dev.pfeed.domain.reco.Features.normalizeTag(it.second) }
        .filterKeys { it != self }
        .entries.sortedByDescending { it.value.size }
        .take(8)
        .map { it.value.first() }
}

/** The top of a tag's page: the tag big, how much there is, follow it, and where to go next. */
@Composable
internal fun TagHeader(
    tag: String,
    items: List<MediaItem>,
    loading: Boolean,
    following: Boolean,
    related: List<Pair<String, String>>,
    onFollow: () -> Unit,
    onOpenTag: (String) -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    orderBy: String = "",
    onOrder: (String) -> Unit = {},
    unwatched: Boolean = false,
    onUnwatched: () -> Unit = {},
) {
    val sites = remember(items.size) { items.map { Display.source(it, it.sourceId) }.distinct().size }
    val videos = remember(items.size) { items.count { it.type == MediaType.VIDEO } }
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            // A big gradient tile with the hash in it, where a creator has their avatar.
            Box(
                Modifier.size(84.dp).clip(RoundedCornerShape(Radius.L)).background(dev.pfeed.ui.theme.BrandGradient),
                contentAlignment = Alignment.Center,
            ) {
                Text("#", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    tag.replace('_', ' '),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (items.isEmpty()) (if (loading) "Looking on every site…" else "Nothing here right now")
                    else "${items.size}${if (loading) "+" else ""} posts · $videos videos · $sites ${if (sites == 1) "site" else "sites"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (following) {
                androidx.compose.material3.OutlinedButton(onClick = onFollow, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Following")
                }
            } else dev.pfeed.ui.common.BrandButton("Follow", onClick = onFollow, icon = Icons.Filled.Add, compact = true)
            if (items.isNotEmpty()) {
                androidx.compose.material3.FilledTonalButton(onClick = onPlay, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play all")
                }
                IconButton(onClick = onShuffle) { Icon(Icons.Filled.Shuffle, "Shuffle", tint = Color.White.copy(alpha = 0.8f)) }
            }
        }
        if (related.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                related.forEach { (label, raw) ->
                    Text(
                        "#$label",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.08f))
                            .clickable { onOpenTag(raw) }.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
        // Put in order, or only what you haven't seen.
        if (items.size >= 6) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TasteChip("Newest", selected = orderBy == "newest") { onOrder("newest") }
                TasteChip("Longest", selected = orderBy == "longest") { onOrder("longest") }
                TasteChip("Not watched", selected = unwatched) { onUnwatched() }
            }
        }
        if (items.isEmpty() && loading) {
            Spacer(Modifier.height(48.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { dev.pfeed.ui.common.BrandSpinner() }
        }
    }
}

/** The top of a creator's profile: who, how much, from where, and the two things to do. */
@Composable
internal fun CreatorHeader(
    name: String,
    items: List<MediaItem>,
    loading: Boolean,
    following: Boolean,
    onFollow: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    similar: List<String> = emptyList(),
    onOpenCreator: (String) -> Unit = {},
    tags: List<String> = emptyList(),
    narrowTo: String? = null,
    onNarrow: (String?) -> Unit = {},
    /** Hold a face in its rows: follow them. */
    onFollowCreator: (String) -> Unit = {},
    orderBy: String = "",
    onOrder: (String) -> Unit = {},
    unwatched: Boolean = false,
    onUnwatched: () -> Unit = {},
) {
    // A performer: who she's most often in videos with (learned from every listing that names two).
    val oftenWith = remember(name, items.size / 10) { dev.pfeed.domain.reco.CoStars.with(name, max = 10) }
    val sites = remember(items.size) { items.map { Display.source(it, it.sourceId) }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key } }
    val videos = remember(items.size) { items.count { it.type == MediaType.VIDEO } }
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        // A gradient ring around their initial, like a story ring.
        Box(
            Modifier.size(96.dp).clip(androidx.compose.foundation.shape.CircleShape).background(dev.pfeed.ui.theme.BrandGradient).padding(3.dp)
                .clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.background).padding(3.dp),
            contentAlignment = Alignment.Center,
        ) {
            dev.pfeed.ui.common.InitialAvatar(name, 84.dp)
        }
        Spacer(Modifier.height(12.dp))
        Text("@$name", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(10.dp))
        // Counts, as on any profile.
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            listOf(
                (if (loading && items.isEmpty()) "…" else "${items.size}${if (loading) "+" else ""}") to "posts",
                "$videos" to "videos",
                "${sites.size}" to if (sites.size == 1) "site" else "sites",
            ).forEach { (n, what) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(n, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(what, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.55f))
                }
            }
        }
        if (sites.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "On " + sites.take(3).joinToString(", ") + if (sites.size > 3) " and ${sites.size - 3} more" else "",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (following) {
                androidx.compose.material3.OutlinedButton(onClick = onFollow, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Following")
                }
            } else dev.pfeed.ui.common.BrandButton("Follow", onClick = onFollow, icon = Icons.Filled.Add, compact = true)
            if (items.isNotEmpty()) {
                androidx.compose.material3.FilledTonalButton(onClick = onPlay, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play all")
                }
                IconButton(onClick = onShuffle) { Icon(Icons.Filled.Shuffle, "Shuffle", tint = Color.White.copy(alpha = 0.8f)) }
            }
        }
        if (oftenWith.isNotEmpty()) PeopleRow("OFTEN WITH", oftenWith, onOpenCreator, onFollowCreator)
        // What they make most: tap to see only that (again for everything).
        if (items.size >= 6) {
            Spacer(Modifier.height(16.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                item(key = "newest") { TasteChip("Newest", selected = orderBy == "newest") { onOrder("newest") } }
                item(key = "longest") { TasteChip("Longest", selected = orderBy == "longest") { onOrder("longest") } }
                item(key = "unwatched") { TasteChip("Not watched", selected = unwatched) { onUnwatched() } }
                if (tags.size >= 2) item(key = "all") { TasteChip("All", selected = narrowTo == null) { onNarrow(null) } }
                if (tags.size >= 2) for (t in tags) item(key = "t:$t") { TasteChip(t, selected = narrowTo == t) { onNarrow(if (narrowTo == t) null else t) } }
            }
        }
        // Who else makes this kind of thing (by where their posts sit on your map), tap to open.
        val more = remember(similar, oftenWith) { similar.filter { s -> oftenWith.none { it.equals(s.substringBefore('@'), true) } } }
        if (more.isNotEmpty()) PeopleRow("SIMILAR CREATORS", more, onOpenCreator, onFollowCreator)
        if (items.isEmpty()) {
            Spacer(Modifier.height(48.dp))
            if (loading) dev.pfeed.ui.common.BrandSpinner()
            else Text("Nothing by them right now", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
        }
    }
}

/** The tags most common on [name]'s page (on at least 3 posts, not her own name), most first. */
internal fun profileTags(name: String, items: List<MediaItem>, max: Int = 8): List<String> {
    val own = dev.pfeed.domain.reco.Mentions.padded(name).trim().split(' ').toSet()
    return items.asSequence().flatMap { it.tags.map { t -> t.lowercase().replace('_', ' ').trim() }.distinct() }
        .filter { t -> t.length > 2 && t.split(' ').none { it in own } && t !in PROFILE_TAG_NOISE }
        .groupingBy { it }.eachCount().entries.filter { it.value >= 3 }
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).take(max).map { it.key }
}

internal val PROFILE_TAG_NOISE = setOf("hd", "porn", "pornstar", "sex", "xxx", "in english", "4k", "verified", "exclusive", "straight", "top", "new")

/** Does [item] have [tag] (as a tag, or in its title)? */
internal fun hasTag(item: MediaItem, tag: String): Boolean =
    item.tags.any { it.lowercase().replace('_', ' ').trim() == tag } || dev.pfeed.domain.reco.Mentions.padded(item.title).contains(" $tag ")

/** A titled row of people as avatars with their names; tap one to open their page. */
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun PeopleRow(title: String, people: List<String>, onOpen: (String) -> Unit, onFollow: (String) -> Unit = {}) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Spacer(Modifier.height(18.dp))
    Text(
        title,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    )
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        for (c in people) item(key = c) {
            Column(
                Modifier.width(64.dp).clip(RoundedCornerShape(Radius.S)).combinedClickable(onClick = { onOpen(c) }, onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onFollow(c.substringBefore('@')) }),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                dev.pfeed.ui.common.InitialAvatar(c.substringBefore('@'), 52.dp)
                Spacer(Modifier.height(4.dp))
                Text(c.substringBefore('@'), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
