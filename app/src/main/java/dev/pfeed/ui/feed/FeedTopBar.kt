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

@Composable
internal fun TopBar(
    title: String?,
    showModes: Boolean,
    mode: FeedMode,
    /** Posts waiting in Following since your last visit (a number on its tab). */
    followingNew: Int = 0,
    onMode: (FeedMode) -> Unit,
    mood: FeedViewModel.Mood = FeedViewModel.Mood.BALANCED,
    onMood: ((FeedViewModel.Mood) -> Unit)? = null,
    showing: FeedViewModel.Showing? = null,
    onShowing: ((FeedViewModel.Showing) -> Unit)? = null,
    /** Main feed: tell For You what you want in words. */
    onAskSteer: (() -> Unit)? = null,
    /** Main feed: quick this-or-that choices that teach For You. */
    onThisOrThat: (() -> Unit)? = null,
    onBack: (() -> Unit)?,
    followTag: Pair<String, Boolean>?,
    onFollowTag: () -> Unit,
    /** Tag and creator pages: see everything loaded as a grid. */
    onGrid: (() -> Unit)? = null,
    /** Main feed: a search button at the top right, as in other short-video apps. */
    onSearch: (() -> Unit)? = null,
    /** Main feed: open the Wall (four clips at once). */
    onWall: (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 52.dp)) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
        } else if (onWall != null) {
            IconButton(onClick = onWall, modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) {
                Icon(Icons.Filled.ViewModule, "Wall: four clips at once", tint = Color.White)
            }
        }
        if (showModes) {
            // One white bar under the feed you're on, sliding (and resizing) to the next one you pick.
            val centers = remember { androidx.compose.runtime.mutableStateMapOf<FeedMode, Float>() }
            var moodOpen by remember { mutableStateOf(false) }
            val target = centers[mode]
            val bar = remember { androidx.compose.animation.core.Animatable(Float.NaN) }
            LaunchedEffect(target) {
                val t = target ?: return@LaunchedEffect
                // First placement: straight there; after that, slide.
                if (bar.value.isNaN()) bar.snapTo(t) else bar.animateTo(t, androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = 500f))
            }
            val barX = bar.value
            // Kept clear of the icons at either end; on a narrow phone the tabs scroll instead of
            // sliding under them.
            Box(Modifier.align(Alignment.Center).padding(horizontal = 48.dp).horizontalScroll(rememberScrollState())) {
                // Tight enough that all four fit beside the icons on a 360dp phone.
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(FeedMode.FOLLOWING to "Following", FeedMode.FOR_YOU to "For You", FeedMode.LIVE to "Live", FeedMode.LATEST to "Latest").forEach { (m, label) ->
                        // Measured on this wrapper, whose parent is the row the bar slides along (the
                        // tab itself sits at 0 inside it, which put every tab's centre in the same place).
                        Box(Modifier.onGloballyPositioned { c -> centers[m] = c.positionInParent().x + c.size.width / 2f }) {
                            ModeTab(
                                label,
                                selected = m == mode,
                                badge = if (m == FeedMode.FOLLOWING && m != mode) followingNew else 0,
                                // Hold For You: choose its mood.
                                onLongClick = if (m == FeedMode.FOR_YOU && onMood != null) ({ moodOpen = true }) else null,
                            ) { onMode(m) }
                            if (m == FeedMode.FOR_YOU && onMood != null) {
                                androidx.compose.material3.DropdownMenu(expanded = moodOpen, onDismissRequest = { moodOpen = false }) {
                                    Text(
                                        "FOR YOU FEELS…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    )
                                    if (onAskSteer != null) {
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text("Tell it what you want…", fontWeight = FontWeight.Bold)
                                                    Text("\"more redheads, less cosplay\"", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                                                }
                                            },
                                            leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Accent) },
                                            onClick = { moodOpen = false; onAskSteer() },
                                        )
                                    }
                                    if (onThisOrThat != null) {
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text("This or that", fontWeight = FontWeight.Bold)
                                                    Text("Ten quick picks that teach it a lot", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                                                }
                                            },
                                            leadingIcon = { Icon(Icons.Filled.ThumbsUpDown, contentDescription = null, tint = Accent) },
                                            onClick = { moodOpen = false; onThisOrThat() },
                                        )
                                    }
                                    FeedViewModel.Mood.entries.forEach { md ->
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(md.label, fontWeight = if (md == mood) FontWeight.Bold else FontWeight.Normal)
                                                    Text(md.note, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                                                }
                                            },
                                            leadingIcon = { if (md == mood) Icon(Icons.Filled.Check, contentDescription = null, tint = Accent) else Spacer(Modifier.size(24.dp)) },
                                            onClick = { moodOpen = false; onMood(md) },
                                        )
                                    }
                                    if (onShowing != null) {
                                        androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 4.dp))
                                        Text(
                                            "SHOWING",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                        )
                                        FeedViewModel.Showing.entries.forEach { w ->
                                            androidx.compose.material3.DropdownMenuItem(
                                                text = { Text(w.label, fontWeight = if (w == showing) FontWeight.Bold else FontWeight.Normal) },
                                                leadingIcon = { if (w == showing) Icon(Icons.Filled.Check, contentDescription = null, tint = Accent) else Spacer(Modifier.size(24.dp)) },
                                                onClick = { moodOpen = false; onShowing(w) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (!barX.isNaN()) Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 7.dp)
                        .graphicsLayer { translationX = bar.value - 11.dp.toPx() }
                        .width(22.dp)
                        .height(3.dp)
                        .background(Color.White, dev.pfeed.ui.theme.BarShape),
                )
            }
        } else if (title != null) {
            Text(
                title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.shadowed(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = if (onGrid != null) 120.dp else 64.dp),
            )
        }
        Row(Modifier.align(Alignment.CenterEnd).padding(end = if (onSearch != null) 4.dp else 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onSearch != null) {
                IconButton(onClick = onSearch) { Icon(Icons.Filled.Search, "Search", tint = Color.White) }
            }
            if (onGrid != null) {
                IconButton(onClick = onGrid) { Icon(Icons.Filled.GridView, "Show as a grid", tint = Color.White) }
            }
            if (followTag != null) FollowPill(following = followTag.second, onClick = onFollowTag)
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun ModeTab(label: String, selected: Boolean, modifier: Modifier = Modifier, badge: Int = 0, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val tint by androidx.compose.animation.animateColorAsState(if (selected) Color.White else Color.White.copy(alpha = 0.6f), label = "modeTint")
    Column(
        modifier.clip(RoundedCornerShape(Radius.S)).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 17.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Live gets a beating red dot, as everywhere else people stream.
            if (label == "Live") {
                val pulse by androidx.compose.animation.core.rememberInfiniteTransition(label = "live").animateFloat(
                    0.45f, 1f, androidx.compose.animation.core.infiniteRepeatable(tween(700), androidx.compose.animation.core.RepeatMode.Reverse), label = "dot",
                )
                Box(Modifier.size(7.dp).graphicsLayer { alpha = pulse }.clip(CircleShape).background(Color(0xFFFF3B4E)))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                label,
                color = tint,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                style = MaterialTheme.typography.titleSmall.shadowed(),
            )
            // New posts waiting there since your last visit.
            if (badge > 0) {
                Spacer(Modifier.width(4.dp))
                Text(
                    if (badge >= 99) "99+" else "$badge",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Accent).padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
internal fun FollowPill(following: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    // Following: a quick pop and a tick, then it settles into the quiet outlined style.
    val pop = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(following) }
    LaunchedEffect(following) {
        if (following && !previous) {
            pop.animateTo(1.12f, tween(100))
            pop.animateTo(1f, spring(dampingRatio = 0.45f))
        }
        previous = following
    }
    Row(
        modifier
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .clip(shape)
            .then(if (following) Modifier.border(1.dp, Color.White.copy(alpha = 0.5f), shape) else Modifier.background(dev.pfeed.ui.theme.BrandGradient))
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (following) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            if (following) "Following" else "Follow",
            color = Color.White.copy(alpha = if (following) 0.85f else 1f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
