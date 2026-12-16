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
internal fun FeedPage(
    item: MediaItem,
    playing: Boolean,
    /** The post after this one, for the "Up next" card at the end of a full scene. */
    upNext: MediaItem? = null,
    muted: Boolean,
    liked: Boolean,
    saved: Boolean,
    followingCreator: Boolean,
    vm: FeedViewModel,
    onOpenTag: (String) -> Unit,
    onMenu: () -> Unit,
    landscape: Boolean,
    onLandscape: (Boolean) -> Unit,
    onEnded: () -> Unit = {},
) {
    var paused by remember(item.key) { mutableStateOf(!vm.autoplayAllowed()) }
    // Sideways, a tap shows the player's controls instead of pausing (they hide again by themselves).
    var controls by remember(item.key) { mutableStateOf(false) }
    var controlsTouched by remember(item.key) { mutableStateOf(0L) }
    LaunchedEffect(controls, paused, controlsTouched, landscape) {
        if (!landscape) { controls = false; return@LaunchedEffect }
        if (controls && !paused) { kotlinx.coroutines.delay(CONTROLS_HIDE_MS); controls = false }
    }
    val haptic = LocalHapticFeedback.current
    var heartAt by remember { mutableStateOf<Offset?>(null) }
    var loveTick by remember(item.key) { mutableIntStateOf(0) }
    var heartTick by remember { mutableIntStateOf(0) }
    var player by remember(item.key) { mutableStateOf<androidx.media3.exoplayer.ExoPlayer?>(null) }
    // Loop a part: A is set from the hold menu (where you are), B with a tap on the pill; then it
    // plays A→B over and over until you clear it.
    var loopA by remember(item.key) { mutableStateOf<Long?>(null) }
    var loopB by remember(item.key) { mutableStateOf<Long?>(null) }
    val loopRequest by LoopPart.request.collectAsStateWithLifecycle()
    LaunchedEffect(loopRequest, player) {
        if (loopRequest == item.key && player != null) {
            loopA = player?.currentPosition
            loopB = null
            LoopPart.request.value = null
        }
    }
    val loopRange by LoopPart.range.collectAsStateWithLifecycle()
    LaunchedEffect(loopRange, player) {
        val (key, a, b) = loopRange ?: return@LaunchedEffect
        if (key != item.key || player == null) return@LaunchedEffect
        LoopPart.range.value = null
        loopA = a
        loopB = b
        player?.seekTo(a)
    }
    LaunchedEffect(loopA, loopB, player) {
        val a = loopA ?: return@LaunchedEffect
        val b = loopB ?: return@LaunchedEffect
        val p = player ?: return@LaunchedEffect
        while (true) {
            val at = p.currentPosition
            if (at >= b || at < a - LOOP_SLACK_MS) p.seekTo(a)
            kotlinx.coroutines.delay(LOOP_TICK_MS)
        }
    }
    var speeding by remember(item.key) { mutableStateOf(false) }
    var galleryTurn by remember(item.key) { mutableStateOf<Pair<Int, Long>?>(null) }
    // Sideways swipe in progress (for the hints at the edges), and saves made by swiping right.
    var swipeDx by remember(item.key) { mutableFloatStateOf(0f) }
    var saveFlash by remember(item.key) { mutableIntStateOf(0) }
    // Brightness or volume being slid at an edge (full screen): which, and how much (0..1).
    var edgeSlide by remember(item.key) { mutableStateOf<Pair<Int, Float>?>(null) }
    val context = LocalContext.current
    val savedNow by androidx.compose.runtime.rememberUpdatedState(saved)
    /** Which edge was just double-tapped to skip (−1 back, 1 ahead), and when: shows a brief "10 s" badge. */
    var seekFlash by remember(item.key) { mutableStateOf<Pair<Int, Long>?>(null) }
    // Seconds skipped by double-taps in a row on the same edge (10, 20, 30…), as in video players.
    var seekRun by remember(item.key) { mutableIntStateOf(0) }
    // What the post really is once its file is known: a board/Reddit post listed as an image can turn
    // out to be an MP4/WebM, which must play as a video (drawn as an image it froze on one frame).
    val stream by produceState<dev.pfeed.domain.model.StreamInfo?>(initialValue = null, item.key) { value = vm.resolve(item) }
    val type = remember(item.key, stream) { Display.effectiveType(item, stream) }
    val isVideo = type == MediaType.VIDEO

    // Hold the right side of a video to play at 2×; release to go back to 1×.
    // Holding the right side doubles whatever speed is picked in the menu (1× → 2×, 1.5× → 3×).
    val chosenSpeed by PlaybackSpeed.value.collectAsStateWithLifecycle()
    LaunchedEffect(player, speeding, chosenSpeed) { player?.setPlaybackSpeed(if (speeding) (chosenSpeed * 2f).coerceAtMost(3f) else chosenSpeed) }

    // Hands-free: a picture stays up a few seconds, then the feed moves on (tap pauses the countdown).
    val handsFree by HandsFree.on.collectAsStateWithLifecycle()
    val imageCountdown = handsFree && playing && !paused && !item.isGallery && (type == MediaType.IMAGE || type == MediaType.GIF)
    val countdown = remember(item.key) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(imageCountdown) {
        if (!imageCountdown) { countdown.snapTo(0f); return@LaunchedEffect }
        countdown.snapTo(0f)
        countdown.animateTo(1f, androidx.compose.animation.core.tween(HandsFree.IMAGE_MS.toInt(), easing = androidx.compose.animation.core.LinearEasing))
        onEnded()
    }

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(item.key, landscape, isVideo) {
                detectTapGestures(
                    // A comic: tap the left or right edge to turn the page (as in a reader app).
                    onTap = { offset ->
                        val edge = when {
                            offset.x < size.width * EDGE_TAP -> -1
                            offset.x > size.width * (1 - EDGE_TAP) -> 1
                            else -> 0
                        }
                        // Straight after a double-tap skip, more taps on that side keep skipping.
                        val run = seekFlash
                        val p = player
                        val side = if (offset.x < size.width * 0.3f) -1 else if (offset.x > size.width * 0.7f) 1 else 0
                        if (run != null && p != null && side == run.first && System.currentTimeMillis() - run.second < SEEK_RUN_MS) {
                            p.seekTo((p.currentPosition + side * SEEK_STEP_MS).coerceIn(0L, (p.duration.takeIf { it > 0 } ?: Long.MAX_VALUE)))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            seekRun += (SEEK_STEP_MS / 1000).toInt()
                            seekFlash = side to System.currentTimeMillis()
                            return@detectTapGestures
                        }
                        if (item.isGallery && edge != 0 && !landscape) galleryTurn = edge to System.nanoTime()
                        else if (landscape && isVideo) { controls = !controls; controlsTouched = System.currentTimeMillis() }
                        else paused = !paused
                    },
                    onDoubleTap = { offset ->
                        // A long video (or any video sideways): double-tap the left or right edge to skip
                        // 10 s, as in video players; again and again to skip further. The middle is a like.
                        val p = player
                        val edge = when {
                            offset.x < size.width * 0.3f -> -1
                            offset.x > size.width * 0.7f -> 1
                            else -> 0
                        }
                        val long = (p?.duration ?: 0L) >= LONG_VIDEO_MS || (item.durationSec ?: 0) * 1000L >= LONG_VIDEO_MS
                        if ((landscape || long) && isVideo && p != null && edge != 0) {
                            val to = (p.currentPosition + edge * SEEK_STEP_MS).coerceIn(0L, (p.duration.takeIf { it > 0 } ?: Long.MAX_VALUE))
                            p.seekTo(to)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val now = System.currentTimeMillis()
                            val last = seekFlash
                            seekRun = if (last != null && last.first == edge && now - last.second < SEEK_RUN_MS) seekRun + (SEEK_STEP_MS / 1000).toInt() else (SEEK_STEP_MS / 1000).toInt()
                            seekFlash = edge to now
                            return@detectTapGestures
                        }
                        heartAt = offset
                        heartTick++
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.like(item)
                    },
                )
            }
            // Sideways (full screen), as in video players: slide up or down along the left edge for
            // brightness, along the right edge for volume. The middle still moves between posts.
            .pointerInput(item.key, landscape) {
                if (!landscape) return@pointerInput
                val activity = context.findActivity()
                val audio = context.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    val edge = when {
                        down.position.x < size.width * EDGE_SLIDE -> -1
                        down.position.x > size.width * (1 - EDGE_SLIDE) -> 1
                        else -> 0
                    }
                    if (edge == 0) return@awaitEachGesture
                    val maxVol = audio?.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC) ?: 15
                    var value = if (edge < 0) {
                        activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: 0.5f
                    } else (audio?.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) ?: 0).toFloat() / maxVol
                    while (true) {
                        val e = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        val c = e.changes.firstOrNull { it.id == down.id } ?: break
                        if (!c.pressed) break
                        val dy = c.position.y - c.previousPosition.y
                        if (dy != 0f) {
                            value = (value - dy / (size.height * 0.8f)).coerceIn(0f, 1f)
                            if (edge < 0) activity?.window?.let { w -> w.attributes = w.attributes.apply { screenBrightness = value.coerceAtLeast(0.01f) } }
                            else audio?.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, (value * maxVol).roundToInt(), 0)
                            edgeSlide = edge to value
                            c.consume()
                        }
                    }
                    edgeSlide = null
                }
            }
            // Sideways swipes (not on a comic, which turns pages that way):
            //  · left: their page, everything by them across every source, as in other short-video apps;
            //  · right: save it, with a bookmark that flies in.
            // Child gestures that use the drag (zoomed pan, the scrub bar) consume it first.
            .pointerInput(item.key, landscape, type) {
                if (landscape || item.isGallery || type == MediaType.EMBED) return@pointerInput
                val creator = Display.creator(item)
                var dx = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dx = 0f },
                    onDragEnd = {
                        val far = SWIPE_TO_CREATOR_DP.dp.toPx()
                        when {
                            dx < -far && creator != null -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenTag("@$creator")
                            }
                            dx > far -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (!savedNow) vm.toggleSave(item)
                                saveFlash++
                            }
                        }
                        swipeDx = 0f
                    },
                    onDragCancel = { swipeDx = 0f },
                ) { change, amount -> dx += amount; swipeDx = dx; change.consume() }
            }
            // Press-and-hold: on a video's right third → 2× speed; elsewhere → the menu.
            // awaitLongPressOrCancellation ignores quick taps and swipes (movement cancels it), so
            // taps, double-taps and the pager's vertical swipe all keep working.
            .pointerInput(item.key, isVideo) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                    val rightThird = longPress.position.x > size.width * 0.6f
                    if (isVideo && rightThird) {
                        speeding = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        waitForUpOrCancellation()
                        speeding = false
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onMenu()
                    }
                }
            },
    ) {
        if (!landscape && type != MediaType.EMBED && !item.isGallery) AmbientBackdrop(item)
        when (type) {
            MediaType.VIDEO -> VideoPage(item, play = playing && !paused, muted = muted, vm = vm, onPlayer = { player = it }, onEnded = onEnded, upNext = upNext)
            MediaType.IMAGE, MediaType.GIF ->
                if (item.isGallery) GalleryPage(item, vm, active = playing, autoFlip = handsFree && playing && !paused, onEnded = onEnded, turn = galleryTurn)
                else ImagePage(item, vm)
            // A site's own player keeps its controls clear of the tab bar.
            MediaType.EMBED -> Box(Modifier.fillMaxSize().padding(bottom = if (landscape) 0.dp else dev.pfeed.ui.LocalBottomBarInset.current)) { EmbedPage(item, active = playing, vm = vm) }
        }
        dev.pfeed.ui.common.MediaMask()

        // Scrims: darken just the edges so the top bar, caption and buttons read on any image.
        val clean by CleanScreen.on.collectAsStateWithLifecycle()
        val pipNow by Pip.active.collectAsStateWithLifecycle()
        val bare = landscape || clean || pipNow
        val barInset = if (bare) 0.dp else dev.pfeed.ui.LocalBottomBarInset.current
        if (!bare) Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().height(140.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))),
        )
        if (!bare) Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(320.dp + barInset)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))),
        )
        // Everything drawn on the post sits above the tab bar, which the post itself runs under.
        Box(Modifier.fillMaxSize().padding(bottom = barInset)) {
        if (imageCountdown) Box(
            Modifier.align(Alignment.BottomStart).fillMaxWidth(countdown.value).height(2.dp)
                .background(Color.White.copy(alpha = 0.7f)),
        )

        if (paused && isVideo && !speeding) {
            Box(
                Modifier.align(Alignment.Center).size(84.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Paused", tint = Color.White, modifier = Modifier.size(56.dp))
            }
            // Paused on a longer video: where you are in it, under the play button.
            val p = player
            if (p != null && p.duration >= 60_000) {
                Text(
                    "${formatTime(p.currentPosition)} / ${formatTime(p.duration)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.align(Alignment.Center).padding(top = 132.dp)
                        .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
        seekFlash?.let { (edge, at) ->
            LaunchedEffect(at) { kotlinx.coroutines.delay(SEEK_RUN_MS); if (seekFlash?.second == at) seekFlash = null }
            // A soft half-moon swells from that edge, with the running total in it.
            val swell = remember(at) { Animatable(0f) }
            LaunchedEffect(at) { swell.snapTo(0f); swell.animateTo(1f, tween(380, easing = androidx.compose.animation.core.FastOutSlowInEasing)) }
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val r = size.height * (0.55f + 0.1f * swell.value)
                val cx = if (edge < 0) -r * 0.55f else size.width + r * 0.55f
                drawCircle(Color.White.copy(alpha = 0.10f + 0.06f * (1f - swell.value)), radius = r, center = androidx.compose.ui.geometry.Offset(cx, size.height / 2))
            }
            Column(
                Modifier.align(if (edge < 0) Alignment.CenterStart else Alignment.CenterEnd).padding(horizontal = 30.dp)
                    .graphicsLayer { val k = 0.85f + 0.15f * swell.value; scaleX = k; scaleY = k },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    if (edge < 0) Icons.Filled.FastRewind else Icons.Filled.FastForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
                Text("$seekRun s", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
        if (speeding) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 60.dp),
            ) {
                Text("${PlaybackSpeed.label((chosenSpeed * 2f).coerceAtMost(3f))}  ▶▶", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }
        }
        // A speed other than 1× is picked: a small reminder on videos.
        if (isVideo && chosenSpeed != 1f && !speeding && !landscape) {
            Text(
                PlaybackSpeed.label(chosenSpeed),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 60.dp, end = 14.dp)
                    .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
        HeartBurst(heartAt, heartTick)
        if (loveTick > 0) Box(Modifier.align(Alignment.Center)) { LoveBurst(loveTick) }
        edgeSlide?.let { (edge, v) ->
            Row(
                Modifier.align(Alignment.TopCenter).padding(top = 24.dp).clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (edge < 0) Icons.Filled.Brightness6 else Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.width(120.dp).height(4.dp).clip(dev.pfeed.ui.theme.BarShape).background(Color.White.copy(alpha = 0.25f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(v).background(Color.White))
                }
            }
        }
        // The loop being marked, or playing.
        val a = loopA
        if (a != null && !landscape) {
            val b = loopB
            fun t(ms: Long) = dev.pfeed.ui.common.formatDuration((ms / 1000).toInt())
            Row(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 100.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (b == null) dev.pfeed.ui.theme.BrandGradient else androidx.compose.ui.graphics.SolidColor(Color.Black.copy(alpha = 0.55f)))
                    .clickable {
                        if (b == null) {
                            val now = player?.currentPosition ?: return@clickable
                            if (now > a + LOOP_MIN_MS) { loopB = now; haptic.performHapticFeedback(HapticFeedbackType.LongPress); player?.seekTo(a) }
                            else vm.offer("Let it play a little further, then tap", "Cancel") { loopA = null }
                        } else { loopA = null; loopB = null }
                    }
                    .padding(start = 12.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Repeat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (b == null) "From ${t(a)} · tap to end the loop here" else "Looping ${t(a)}–${t(b)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (b != null) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Close, contentDescription = "Stop looping", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                }
            }
        }
        // While swiping sideways: what letting go will do, growing at the edge you're pulling toward.
        if (swipeDx != 0f && !landscape) {
            val far = with(androidx.compose.ui.platform.LocalDensity.current) { SWIPE_TO_CREATOR_DP.dp.toPx() }
            val pull = (kotlin.math.abs(swipeDx) / far).coerceIn(0f, 1f)
            val right = swipeDx > 0
            Row(
                Modifier.align(if (right) Alignment.CenterStart else Alignment.CenterEnd).padding(horizontal = 18.dp)
                    .graphicsLayer { alpha = pull; scaleX = 0.7f + 0.3f * pull; scaleY = 0.7f + 0.3f * pull }
                    .clip(RoundedCornerShape(50)).background(if (pull >= 1f) Accent else Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (right) Icons.Filled.Bookmark else Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (right) (if (saved) "Saved" else "Save") else "Their page", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
        // Saved by swiping right: a big bookmark pops in the middle and fades.
        if (saveFlash > 0) {
            val pop = remember { Animatable(0f) }
            LaunchedEffect(saveFlash) { pop.snapTo(0f); pop.animateTo(1f, tween(650)) }
            val v = pop.value
            Icon(
                Icons.Filled.Bookmark,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.align(Alignment.Center).size(96.dp)
                    .graphicsLayer {
                        val grow = if (v < 0.35f) v / 0.35f else 1f
                        scaleX = 0.6f + 0.5f * grow; scaleY = 0.6f + 0.5f * grow
                        alpha = if (v < 0.6f) 1f else (1f - v) / 0.4f
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        drawRect(dev.pfeed.ui.theme.BrandGradient, blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop)
                    },
            )
        }
        if (landscape) {
            if (isVideo) LandscapeControls(
                visible = controls,
                item = item,
                player = player,
                paused = paused,
                onPause = { paused = !paused; controlsTouched = System.currentTimeMillis() },
                onTouched = { controlsTouched = System.currentTimeMillis() },
                onMoment = { MomentGrab.request.value = item.key },
                onNext = onEnded,
                scenes = run {
                    val v by dev.pfeed.domain.reco.Scenes.changes.collectAsStateWithLifecycle()
                    remember(item.key, v, player) { vm.sceneCuts(item) }
                },
            )
            IconButton(
                onClick = { onLandscape(false) },
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)),
            ) {
                Icon(Icons.Filled.FullscreenExit, contentDescription = "Exit landscape", tint = Color.White)
            }
        } else if (!clean && !pipNow) Overlay(
            item = item,
            sourceLabel = Display.source(item, vm.sourceName(item.sourceId)),
            creator = remember(item.key) { Display.creator(item) },
            tags = remember(item.key) { Display.tags(item) },
            likedTags = vm.likedTags.collectAsStateWithLifecycle().value,
            liked = liked,
            saved = saved,
            muted = muted,
            followingCreator = followingCreator,
            followedPeople = vm.follows.collectAsStateWithLifecycle().value.creators,
            isVideo = isVideo,
            // Turning sideways is for video; a still or a comic page reads fine upright.
            canFullscreen = isVideo || type == MediaType.EMBED,
            onLike = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); vm.toggleLike(item) },
            onSuperLike = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                vm.love(item)
                loveTick++
            },
            onSave = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); vm.toggleSave(item) },
            onMute = vm::toggleMute,
            onFollow = { vm.toggleFollowCreator(item) },
            onFullscreen = { onLandscape(true) },
            onTag = onOpenTag,
            onFollowPerson = { name -> haptic.performHapticFeedback(HapticFeedbackType.LongPress); vm.toggleFollowTag("@$name") },
            onMenu = onMenu,
        )
        if (isVideo && !clean && !pipNow) {
            ScrubBar(
                player = player,
                modifier = Modifier.align(Alignment.BottomCenter),
                // Scrubbing back to see something again is a rewatch: a strong signal for For You.
                onScrubbedBack = { at -> vm.scrubbedBack(item, at) },
                extras = remember(item.key, player) { dev.pfeed.domain.reco.VideoExtras.of(item.key) },
                moments = run {
                    val v by dev.pfeed.player.Moments.changes.collectAsStateWithLifecycle()
                    remember(item.key, v) { dev.pfeed.player.Moments.of(item.key) }
                },
                scenes = run {
                    val v by dev.pfeed.domain.reco.Scenes.changes.collectAsStateWithLifecycle()
                    remember(item.key, v, player) { vm.sceneCuts(item) }
                },
            )
        }
        }
    }
}

/**
 * Landscape mode for the whole feed: the screen turns sideways and the system bars hide, and it
 * stays that way while you swipe from post to post, until you exit (button or Back) or leave the
 * feed. Before, fullscreen was a separate window for one video that ended on every swipe.
 */
@Composable
internal fun LandscapeMode(enabled: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(enabled) {
        val activity = context.findActivity()
        if (!enabled || activity == null) return@DisposableEffect onDispose { }
        val previous = activity.requestedOrientation
        activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = WindowCompat.getInsetsController(activity.window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = if (previous == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED else previous
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun Overlay(
    item: MediaItem,
    sourceLabel: String,
    creator: String?,
    tags: List<Pair<String, String>>,
    /** Tags you like (normalised): lit pink on the post, so you see why it's here at a glance. */
    likedTags: Set<String> = emptySet(),
    liked: Boolean,
    saved: Boolean,
    muted: Boolean,
    followingCreator: Boolean,
    /** People you follow (normalised names): their chips are lit. */
    followedPeople: Set<String> = emptySet(),
    isVideo: Boolean,
    canFullscreen: Boolean,
    onLike: () -> Unit,
    /** Hold the heart: love it (like, save to Favourites, a strong "more of this"). */
    onSuperLike: (() -> Unit)? = null,
    onSave: () -> Unit,
    onMute: () -> Unit,
    onFollow: () -> Unit,
    onFullscreen: () -> Unit,
    onTag: (String) -> Unit,
    /** Hold a performer's chip: follow her (or stop). */
    onFollowPerson: (String) -> Unit = {},
    onMenu: () -> Unit,
) {
    // One row: the caption takes whatever width the button rail leaves, so they can never overlap.
    Row(
        Modifier.fillMaxSize().padding(start = 14.dp, end = 8.dp, bottom = 34.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // The site's name: tap it for that site's own newest videos.
            val siteHost = remember(item.key) { item.id.substringBefore('/').takeIf { item.sourceId == dev.pfeed.source.tube.TubeAdapter.SOURCE_ID && dev.pfeed.source.tube.TubeSite.byHost(it) != null } }
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .then(if (siteHost != null) Modifier.clickable { onTag(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX + siteHost) } else Modifier)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val live = item.extras[dev.pfeed.source.live.LiveCamsAdapter.LIVE] == "1"
                Box(Modifier.size(6.dp).background(if (live) Color(0xFFFF3B4E) else Accent, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (live) "LIVE" else sourceLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                if (live) {
                    // How many are watching, as the site counts them.
                    item.extras["viewers"]?.toIntOrNull()?.takeIf { it > 0 }?.let { n ->
                        val shown = if (n >= 1000) "%.1fK".format(n / 1000.0) else n.toString()
                        Text(" · $shown watching", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                } else {
                    // When it was posted, if the source said (useful in Latest).
                    remember(item.key) { Display.age(item) }?.let { age ->
                        Text(" · $age", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
            if (creator != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    dev.pfeed.ui.common.InitialAvatar(creator, size = 30.dp, modifier = Modifier.clickable { onTag("@" + (item.creator ?: creator)) })
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "@$creator",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.shadowed(),
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        // Tap the name for everything by them, from every source.
                        modifier = Modifier.weight(1f, fill = false).clip(RoundedCornerShape(Radius.XS)).clickable { onTag("@" + (item.creator ?: creator)) },
                    )
                    Spacer(Modifier.width(10.dp))
                    FollowPill(following = followingCreator, onClick = onFollow)
                }
            }
            item.title?.takeIf { it.isNotBlank() }?.let {
                // Two lines; tap for the rest (and again to fold it away).
                var expanded by remember(item.key) { mutableStateOf(false) }
                var cut by remember(item.key) { mutableStateOf(false) }
                Text(
                    it,
                    color = Color.White,
                    maxLines = if (expanded) 10 else 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.shadowed(),
                    onTextLayout = { r -> if (!expanded) cut = r.hasVisualOverflow },
                    modifier = Modifier
                        .animateContentSize()
                        .then(if (cut || expanded) Modifier.clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { expanded = !expanded } else Modifier),
                )
            }
            // Performers the title names: tap one for everything with her, from every site.
            // Recounted when the video's page credits more people than its title names.
            val pageVersion by dev.pfeed.domain.reco.PagePeople.version.collectAsStateWithLifecycle()
            val people = remember(item.key, pageVersion) { dev.pfeed.domain.reco.Mentions.inTitle(item).filter { !it.equals(creator, true) }.take(4) }
            if (tags.isNotEmpty() || people.isNotEmpty()) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    people.forEach { name ->
                        Row(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(if (dev.pfeed.domain.filter.Blocklist.normalize(name) in followedPeople) Accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.22f))
                                .combinedClickable(onClick = { onTag("@$name") }, onLongClick = { onFollowPerson(name) })
                                .padding(start = 3.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Her face, when the app has a still of her; else her initial.
                            dev.pfeed.ui.common.InitialAvatar(name, 20.dp)
                            Spacer(Modifier.width(5.dp))
                            Text(name, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    // Tags you like first, lit in the brand colour.
                    val ordered = remember(tags, likedTags) { tags.sortedByDescending { dev.pfeed.domain.reco.Features.normalizeTag(it.second) in likedTags } }
                    ordered.forEach { (label, raw) ->
                        val yours = dev.pfeed.domain.reco.Features.normalizeTag(raw) in likedTags
                        Text(
                            "#$label",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (yours) Accent.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.4f))
                                .clickable { onTag(raw) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LikeButton(liked = liked, onLike = onLike, onSuperLike = onSuperLike)
            SaveButton(saved = saved, onSave = onSave)
            if (isVideo) {
                RailButton(if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, if (muted) "Muted" else "Sound", onMute)
            }
            if (canFullscreen) RailButton(Icons.Filled.Fullscreen, "Rotate", onFullscreen)
            RailButton(Icons.Filled.MoreHoriz, "More", onMenu)
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun RailButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = Color.White,
    iconScale: Float = 1f,
    /** On: the icon is painted in the brand gradient (a liked heart, a saved bookmark). */
    branded: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    // A little give when pressed, like a physical button.
    val press = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val squeeze by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.88f else 1f, androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 900f), label = "railPress")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer { scaleX = squeeze; scaleY = squeeze }
            .clip(RoundedCornerShape(Radius.M))
            .combinedClickable(interactionSource = press, indication = null, onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp),
    ) {
        Box(
            Modifier.size(46.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(28.dp)
                    .graphicsLayer {
                        scaleX = iconScale; scaleY = iconScale
                        // Offscreen so the gradient below only paints where the icon is.
                        if (branded) compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    }
                    .then(
                        if (branded) Modifier.drawWithContent {
                            drawContent()
                            drawRect(dev.pfeed.ui.theme.BrandGradient, blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop)
                        } else Modifier,
                    ),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(label, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall.shadowed())
    }
}

@Composable
internal fun SaveButton(saved: Boolean, onSave: () -> Unit) {
    val pop = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(saved) }
    LaunchedEffect(saved) {
        if (saved && !previous) {
            pop.animateTo(1.3f, tween(110))
            pop.animateTo(1f, spring(dampingRatio = 0.45f))
        }
        previous = saved
    }
    RailButton(if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, if (saved) "Saved" else "Save", onSave, iconScale = pop.value, branded = saved)
}

/** Like with a little pop when it turns on (not when the page appears already liked). */
@Composable
internal fun LikeButton(liked: Boolean, onLike: () -> Unit, onSuperLike: (() -> Unit)? = null) {
    val pop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var previous by remember { mutableStateOf(liked) }
    LaunchedEffect(liked) {
        if (liked && !previous) {
            pop.animateTo(1.35f, tween(110))
            pop.animateTo(1f, spring(dampingRatio = 0.4f))
        }
        previous = liked
    }
    RailButton(
        icon = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
        label = if (liked) "Liked" else "Like",
        onClick = onLike,
        tint = Color.White,
        iconScale = pop.value,
        branded = liked,
        onLongClick = onSuperLike?.let { act -> { act(); scope.launch { pop.animateTo(1.8f, tween(140)); pop.animateTo(1f, spring(dampingRatio = 0.35f)) } } },
    )
}

/**
 * A video player's controls, sideways: tap to show them. Play/pause and 10-second skips in the
 * middle; the title along the top; along the bottom the time, the video's acts (tap one to go
 * there), speed, and "save this moment". They fade after a few seconds of playing.
 */
@Composable
internal fun androidx.compose.foundation.layout.BoxScope.LandscapeControls(
    visible: Boolean,
    item: MediaItem,
    player: androidx.media3.exoplayer.ExoPlayer?,
    paused: Boolean,
    onPause: () -> Unit,
    onTouched: () -> Unit,
    onMoment: () -> Unit,
    onNext: () -> Unit = {},
    scenes: List<Long> = emptyList(),
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible && player != null,
        enter = androidx.compose.animation.fadeIn(),
        exit = androidx.compose.animation.fadeOut(),
        modifier = Modifier.matchParentSize(),
    ) {
        val p = player ?: return@AnimatedVisibility
        var position by remember { mutableStateOf(p.currentPosition) }
        var duration by remember { mutableStateOf(p.duration) }
        LaunchedEffect(p) {
            while (true) {
                position = p.currentPosition.coerceAtLeast(0L)
                duration = p.duration.takeIf { it > 0 } ?: 0L
                kotlinx.coroutines.delay(250)
            }
        }
        val acts = remember(item.key) { dev.pfeed.domain.reco.VideoExtras.of(item.key)?.chapters.orEmpty() }
        val speed by PlaybackSpeed.value.collectAsStateWithLifecycle()
        Box(Modifier.fillMaxSize()) {
            // Shade top and bottom so white text reads over any picture.
            Box(Modifier.fillMaxWidth().height(110.dp).align(Alignment.TopCenter).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent))))
            Box(Modifier.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))))
            Text(
                item.title.orEmpty(),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 72.dp, end = 150.dp, top = 22.dp),
            )
            // On to the next post without turning back upright.
            Row(
                Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 20.dp).clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onNext() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Next video", color = Color.White, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                IconButton(onClick = { p.seekTo((p.currentPosition - SKIP_MS).coerceAtLeast(0L)); onTouched() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.FastRewind, contentDescription = "Back 10 seconds", tint = Color.White, modifier = Modifier.size(36.dp))
                }
                IconButton(
                    onClick = onPause,
                    modifier = Modifier.size(76.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)),
                ) {
                    Icon(if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause, contentDescription = if (paused) "Play" else "Pause", tint = Color.White, modifier = Modifier.size(48.dp))
                }
                IconButton(onClick = { p.seekTo((p.currentPosition + SKIP_MS).coerceAtMost(p.duration.takeIf { it > 0 } ?: Long.MAX_VALUE)); onTouched() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.FastForward, contentDescription = "Forward 10 seconds", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
            // Next scene: on the right, where your thumb is.
            if (scenes.isNotEmpty()) Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 28.dp).clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { dev.pfeed.domain.reco.Scenes.next(scenes, p.currentPosition)?.let { p.seekTo(it) }; onTouched() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Next scene", color = Color.White, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 34.dp)) {
                val timeline = remember(item.key) { dev.pfeed.domain.reco.VideoExtras.of(item.key)?.timeline }
                if (acts.size < 2 && timeline != null && scenes.size >= 2) {
                    SceneStrip(timeline, scenes, current = position, modifier = Modifier.padding(bottom = 10.dp)) { at -> p.seekTo(at); onTouched() }
                }
                if (acts.size >= 2) androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    items(acts.size) { i ->
                        val (name, ms) = acts[i]
                        val now = dev.pfeed.domain.reco.VideoExtras.chapterAt(acts, position) == name && (acts.getOrNull(i + 1)?.second ?: Long.MAX_VALUE) > position && ms <= position
                        Text(
                            name + " · " + dev.pfeed.ui.common.formatDuration((ms / 1000).toInt()),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clip(RoundedCornerShape(50))
                                .background(if (now) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.45f))
                                .clickable { p.seekTo(ms); onTouched() }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatTime(position) + " / " + formatTime(duration),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        PlaybackSpeed.label(speed),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                            .clickable { PlaybackSpeed.next(); onTouched() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                            .clickable { onMoment(); onTouched() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Color(0xFFFFB547), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save moment", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                            .clickable { ClipGrab.request.value = item.key; onTouched() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clip 30 s", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

internal const val CONTROLS_HIDE_MS = 3_500L
internal const val SKIP_MS = 10_000L
