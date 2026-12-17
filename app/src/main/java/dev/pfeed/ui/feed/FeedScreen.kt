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
import androidx.compose.material.icons.filled.CloudDownload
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

/** Soft shadow so white text stays readable on any image. */
internal val TextShadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(0f, 1.5f), blurRadius = 6f)
internal fun TextStyle.shadowed() = merge(TextStyle(shadow = TextShadow))

@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
fun FeedScreen(nav: NavController, locked: Boolean, vm: FeedViewModel = hiltViewModel()) {
    val items by vm.items.collectAsStateWithLifecycle()
    val mode by vm.mode.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val hint by vm.hint.collectAsStateWithLifecycle()
    val muted by vm.muted.collectAsStateWithLifecycle()
    val liked by vm.liked.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val follows by vm.follows.collectAsStateWithLifecycle()
    val landscape by vm.landscape.collectAsStateWithLifecycle()

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    // In picture-in-picture the app is paused but still on screen: keep playing there.
    val inPip by Pip.active.collectAsStateWithLifecycle()
    val sleepUp by SleepTimer.upNow.collectAsStateWithLifecycle()
    val sleepEnds by SleepTimer.endsAt.collectAsStateWithLifecycle()
    // The sleep timer runs out: stop, wherever you are in the app's feeds.
    LaunchedEffect(sleepEnds) {
        val end = sleepEnds ?: return@LaunchedEffect
        kotlinx.coroutines.delay((end - System.currentTimeMillis()).coerceAtLeast(0))
        if (SleepTimer.endsAt.value == end) SleepTimer.runOut()
    }
    val active = (lifecycleState.isAtLeast(Lifecycle.State.RESUMED) || (inPip && lifecycleState.isAtLeast(Lifecycle.State.STARTED))) && !locked && !sleepUp
    // Break reminder: count the minutes watched in one go; at the chosen mark, a quiet offer.
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(60_000)
            val now = System.currentTimeMillis()
            if (now - WatchStretch.lastTick > STRETCH_RESET_MS) { WatchStretch.minutes = 0; WatchStretch.reminded = false }
            WatchStretch.lastTick = now
            WatchStretch.minutes++
            val mark = vm.breakReminderMin
            if (mark > 0 && WatchStretch.minutes >= mark && !WatchStretch.reminded) {
                WatchStretch.reminded = true
                vm.offer("You've been watching for ${WatchStretch.minutes} min. Time for a break?", "Stop in 15 min") { SleepTimer.start(15) }
            }
        }
    }
    // Feel the sound: pulse the vibrator with the loudness of whatever is playing.
    val feel by FeelTheSound.on.collectAsStateWithLifecycle()
    val feelContext = LocalContext.current
    LaunchedEffect(feel, active) {
        if (!feel || !active) return@LaunchedEffect
        val vibrator = if (android.os.Build.VERSION.SDK_INT >= 31) {
            (feelContext.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION") feelContext.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        } ?: return@LaunchedEffect
        if (!vibrator.hasVibrator()) return@LaunchedEffect
        try {
            while (true) {
                val fresh = android.os.SystemClock.elapsedRealtime() - dev.pfeed.player.SmartVolume.envelopeAt < 200
                val amp = if (fresh) FeelTheSound.amplitude(dev.pfeed.player.SmartVolume.envelope) else 0
                if (amp > 0) {
                    vibrator.vibrate(
                        if (vibrator.hasAmplitudeControl()) android.os.VibrationEffect.createOneShot(FEEL_PULSE_MS, amp)
                        else android.os.VibrationEffect.createOneShot(if (amp > 120) FEEL_PULSE_MS else 1, android.os.VibrationEffect.DEFAULT_AMPLITUDE),
                    )
                }
                kotlinx.coroutines.delay(FEEL_PULSE_MS)
            }
        } finally {
            vibrator.cancel()
        }
    }

    // A catalog feed page: its name from the catalog (the in-memory name is lost if the app restarts).
    val catalogName by androidx.compose.runtime.produceState<String?>(null, vm.tag) { value = vm.catalogName() }
    val pagerState = rememberPagerState(initialPage = vm.startIndex) { items.size }
    val pagerScope = rememberCoroutineScope()
    // Rebuilt after Android killed the app in the background: back to the post you were on.
    val restoredIndex by vm.restoredIndex.collectAsStateWithLifecycle()
    LaunchedEffect(restoredIndex, items.size) {
        val at = restoredIndex ?: return@LaunchedEffect
        if (at < items.size) { pagerState.scrollToPage(at); vm.restoredShown() }
    }
    val snackbar = remember { SnackbarHostState() }
    var menuFor by remember { mutableStateOf<MediaItem?>(null) }
    var comingUp by remember { mutableStateOf(false) }
    // A creator's or a tag's page opens as a profile: a header and a grid of everything in it.
    val creatorPage = vm.tag?.startsWith("@") == true
    val profilePage = vm.tag != null
    var gridView by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(profilePage) }
    var steerOpen by remember { mutableStateOf(false) }
    var thisOrThat by remember { mutableStateOf(false) }
    var chipsOpen by remember { mutableStateOf(false) }
    var wallMode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val pinchHaptic = LocalHapticFeedback.current
    LaunchedEffect(Unit) { HeadphonesOnly.openSettings.collect { nav.navigate(dev.pfeed.ui.Routes.SETTINGS) } }
    // Volume keys turn pages here while this feed is on screen (if that's switched on).
    val turnable = active && !gridView && !wallMode && items.isNotEmpty()
    DisposableEffect(turnable, pagerState) {
        val turn: (Int) -> Unit = { d ->
            pagerScope.launch {
                val to = (pagerState.currentPage + d).coerceIn(0, (pagerState.pageCount - 1).coerceAtLeast(0))
                pagerState.animateScrollToPage(to)
            }
        }
        if (turnable) VolumeKeys.turner = turn
        onDispose { if (VolumeKeys.turner === turn) VolumeKeys.turner = null }
    }

    LaunchedEffect(active) { vm.onVisibilityChanged(active) }
    // Keep the screen awake while the feed is on screen (long videos, long comics).
    val hostView = LocalView.current
    DisposableEffect(active) {
        hostView.keepScreenOn = active
        onDispose { hostView.keepScreenOn = false }
    }
    LaunchedEffect(pagerState) {
        // Also fires when a different item slides into the settled slot (a broken item was dropped),
        // so dwell and "seen" tracking always follow what's actually on screen.
        snapshotFlow { pagerState.settledPage to items.getOrNull(pagerState.settledPage)?.key }
            .distinctUntilChanged()
            .collect { (page, key) -> if (key != null) vm.onPageSettled(page) }
    }
    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(Unit) {
        vm.offers.collect { (text, action, run) ->
            // With an action, a snackbar defaults to staying until tapped: these go by themselves.
            if (snackbar.showSnackbar(text, actionLabel = action, withDismissAction = false, duration = androidx.compose.material3.SnackbarDuration.Long) == androidx.compose.material3.SnackbarResult.ActionPerformed) run()
        }
    }
    LaunchedEffect(Unit) {
        vm.undoables.collect { (text, undo) ->
            if (snackbar.showSnackbar(text, actionLabel = "Undo", duration = androidx.compose.material3.SnackbarDuration.Long) == androidx.compose.material3.SnackbarResult.ActionPerformed) undo()
        }
    }
    LaunchedEffect(Unit) {
        vm.followHints.collect { item ->
            val name = Display.creator(item) ?: return@collect
            val r = snackbar.showSnackbar("You keep liking @$name", actionLabel = "Follow", duration = androidx.compose.material3.SnackbarDuration.Long)
            if (r == androidx.compose.material3.SnackbarResult.ActionPerformed) vm.toggleFollowCreator(item)
        }
    }
    LaunchedEffect(pagerState.settledPage) { vm.refreshLikedTags() }
    // Swiped on to another post: whatever note was up is about the one before; let it go.
    var notePage by remember { mutableStateOf(-1) }
    LaunchedEffect(snackbar.currentSnackbarData) { notePage = pagerState.settledPage }
    LaunchedEffect(pagerState.settledPage) {
        if (snackbar.currentSnackbarData != null && pagerState.settledPage != notePage) {
            kotlinx.coroutines.delay(1_500)
            if (pagerState.settledPage != notePage) snackbar.currentSnackbarData?.dismiss()
        }
    }
    // Chameleon colour: the app takes the hue of the post you settle on.
    val chameleonContext = LocalContext.current
    LaunchedEffect(pagerState.settledPage, items.size) {
        if (dev.pfeed.ui.theme.Palette.current != dev.pfeed.ui.theme.Palette.CHAMELEON) return@LaunchedEffect
        val thumb = items.getOrNull(pagerState.settledPage)?.thumbnailUrl ?: return@LaunchedEffect
        dominantHue(chameleonContext, thumb)?.let { dev.pfeed.ui.theme.Palette.follow(it) }
    }
    // Just updated: say so once, with the notes a tap away.
    if (vm.isMainFeed) {
        val ctx = LocalContext.current
        LaunchedEffect(Unit) {
            val prefs = ctx.getSharedPreferences("ui_hints", android.content.Context.MODE_PRIVATE)
            val seen = prefs.getString("version_seen", null)
            val now = dev.pfeed.BuildConfig.VERSION_NAME
            if (seen != now) {
                prefs.edit().putString("version_seen", now).apply()
                // Not on a fresh install: there's nothing "new" to someone who just arrived.
                if (seen != null) {
                    kotlinx.coroutines.delay(2_500)
                    vm.offer("Updated to $now", "What's new") { dev.pfeed.ui.common.WhatsNew.showing = true }
                }
            }
        }
    }
    // The app crashed last time: offer the report once, quietly, a tap from the clipboard.
    if (vm.isMainFeed) {
        val ctx = LocalContext.current
        LaunchedEffect(Unit) {
            if (dev.pfeed.CrashLog.takeCrashOffer(ctx)) {
                kotlinx.coroutines.delay(1_800)
                vm.offer("Feed closed unexpectedly last time", "Copy report") {
                    dev.pfeed.ui.common.copySensitive(ctx, "Feed diagnostics", dev.pfeed.CrashLog.report(ctx))
                }
            }
        }
    }
    // Back after leaving a long video partway: offer to carry on from there.
    if (vm.isMainFeed) LaunchedEffect(Unit) {
        val (item, at, route) = vm.carryOn() ?: return@LaunchedEffect
        kotlinx.coroutines.delay(1_200)
        val what = item.title?.take(32)?.let { "“$it”" } ?: "your last video"
        vm.offer("Carry on with $what from ${dev.pfeed.ui.common.formatDuration((at / 1000).toInt())}?", "Carry on") {
            nav.navigate(dev.pfeed.ui.Routes.viewer(route))
        }
    }
    // Feed tapped again in the tab bar: back to the top, or a fresh batch if you're already there.
    if (vm.isMainFeed) LaunchedEffect(Unit) {
        dev.pfeed.ui.BottomBar.reselected.collect { route ->
            if (route != dev.pfeed.ui.Routes.FEED) return@collect
            if (pagerState.currentPage > 0) pagerState.animateScrollToPage(0) else vm.refresh()
        }
    }
    // A site turned out to be blocked where you are: say so once, with the way around it.
    if (vm.isMainFeed) LaunchedEffect(Unit) {
        var known = dev.pfeed.source.net.GeoBlock.sites.value
        dev.pfeed.source.net.GeoBlock.sites.collect { now ->
            val fresh = now - known
            known = now
            if (fresh.isNotEmpty() && !dev.pfeed.source.net.AppProxy.config.active) {
                val names = fresh.map { dev.pfeed.ui.settings.siteLabel(it) }.joinToString(", ")
                vm.offer("$names ${if (fresh.size == 1) "is" else "are"} blocked where you are", "Get it back") { nav.navigate(dev.pfeed.ui.Routes.NETWORK) }
            }
        }
    }
    LandscapeMode(enabled = landscape)
    // Clean screen hides the tab bar too (only on the feed; leaving it brings everything back).
    val cleanScreen by CleanScreen.on.collectAsStateWithLifecycle()
    DisposableEffect(cleanScreen, landscape) {
        if (cleanScreen && !landscape) dev.pfeed.ui.BottomBar.hidden = true
        onDispose { if (cleanScreen && !landscape) dev.pfeed.ui.BottomBar.hidden = false }
    }
    // Sideways, the tab bar steps aside for the video.
    DisposableEffect(landscape) {
        dev.pfeed.ui.BottomBar.hidden = landscape
        onDispose { if (landscape) dev.pfeed.ui.BottomBar.hidden = false }
    }
    BackHandler(enabled = landscape) { vm.setLandscape(false) }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (items.isNotEmpty()) {
            // Main feed: pull down on the first post for a fresh batch, as in any feed app.
            val pull = androidx.compose.material3.pulltorefresh.rememberPullToRefreshState()
            val canPull = vm.isMainFeed && !landscape
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                isRefreshing = false,
                onRefresh = { if (canPull) vm.refresh() },
                state = pull,
                modifier = Modifier.fillMaxSize(),
                indicator = {
                    if (canPull) androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator(
                        state = pull,
                        isRefreshing = false,
                        containerColor = Color(0xFF1C1C21),
                        color = Accent,
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 52.dp),
                    )
                },
            ) {
            // Wall mode: the pager steps aside (its pages would hold the players the wall needs).
            if (!wallMode) {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                key = { index -> items.getOrNull(index)?.key ?: index },
                // Pinch in (two fingers together) on the main feed: zoom out to the Wall, as in a photo app.
                // On a tag's or creator's page: back to its grid. A quick two-finger tap anywhere: sound
                // on or off. Watched without taking the touch.
                modifier = Modifier.fillMaxSize().pointerInput(vm.isMainFeed, profilePage) {
                    val canPinch = vm.isMainFeed || profilePage
                    awaitPointerEventScope {
                        var start = 0f
                        var twoAt = 0L
                        var moved = false
                        var maxDown = 0
                        val origin = HashMap<androidx.compose.ui.input.pointer.PointerId, androidx.compose.ui.geometry.Offset>()
                        while (true) {
                            val e = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            val down = e.changes.filter { it.pressed }
                            down.forEach { c -> origin.getOrPut(c.id) { c.position }.let { o -> if ((c.position - o).getDistance() > TWO_TAP_SLOP) moved = true } }
                            maxDown = maxOf(maxDown, down.size)
                            // A two-finger tap's lifts aren't single taps on the post (no pause, no like).
                            if (maxDown == 2 && down.size < 2 && !moved && twoAt != 0L && e.changes.first().uptimeMillis - twoAt < TWO_TAP_MS) {
                                e.changes.forEach { if (it.changedToUp()) it.consume() }
                            }
                            if (down.size == 2) {
                                if (twoAt == 0L) twoAt = e.changes.first().uptimeMillis
                                val d = (down[0].position - down[1].position).getDistance()
                                if (start == 0f) start = if (Zoom.active || !canPinch) -1f else d // zoomed in: that pinch is zooming out
                                else if (start > 0f && d < start * PINCH_TO_WALL) {
                                    start = -1f // once per pinch
                                    pinchHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (vm.isMainFeed) wallMode = true else gridView = true
                                }
                            } else if (down.isEmpty()) {
                                val quick = twoAt != 0L && e.changes.first().uptimeMillis - twoAt < TWO_TAP_MS
                                if (maxDown == 2 && quick && !moved) {
                                    pinchHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.toggleMute()
                                }
                                start = 0f; twoAt = 0L; moved = false; maxDown = 0; origin.clear()
                            }
                        }
                    }
                },
            ) { page ->
                val item = items.getOrNull(page) ?: return@VerticalPager
                FeedPage(
                    item = item,
                    upNext = items.getOrNull(page + 1),
                    playing = active && !gridView && page == pagerState.settledPage,
                    muted = muted,
                    liked = item.key in liked,
                    saved = item.key in saved,
                    followingCreator = vm.isFollowingCreator(item, follows),
                    vm = vm,
                    onOpenTag = { tag -> nav.openTag(tag) },
                    onMenu = { menuFor = item },
                    landscape = landscape,
                    onLandscape = vm::setLandscape,
                    // A full scene finished: on to the next post.
                    onEnded = {
                        if (page == pagerState.settledPage && page + 1 < items.size) {
                            if (HandsFree.on.value) vm.statsFor(item.key).autoAdvanced = true
                            pagerScope.launch { pagerState.animateScrollToPage(page + 1) }
                        }
                    },
                )
            }
            }
            }
            // "Loading more" only when you're actually waiting at the end, not as a constant badge.
            if (loading && pagerState.settledPage >= items.size - 2) {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        dev.pfeed.ui.common.BrandSpinner(size = 16.dp, stroke = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Loading more…", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else if (loading || hint == null) {
            LoadingPost(Modifier.fillMaxSize().padding(bottom = dev.pfeed.ui.LocalBottomBarInset.current))
        } else {
            FeedEmptyState(
                loading = loading,
                hint = hint,
                canRefresh = !vm.isViewer,
                onRefresh = vm::refresh,
                onSources = { nav.navigate(Routes.SOURCES) },
                // An empty Following feed needs something to follow, not a retry.
                onBrowse = if (mode == FeedMode.FOLLOWING && vm.isMainFeed) ({ vm.setMode(FeedMode.FOR_YOU) }) else null,
                // Nothing loading (often: no connection) but saved posts are on the phone: offer them.
                onSaved = if (saved.isNotEmpty() && !vm.isViewer) ({ nav.navigate(Routes.LIBRARY) }) else null,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        val isPrivate by vm.privateMode.collectAsStateWithLifecycle()
        val online by vm.online.collectAsStateWithLifecycle()
        val catalogSync by vm.catalogSync.collectAsStateWithLifecycle()
        val gettingFeeds = when (val s = catalogSync) {
            is dev.pfeed.data.catalog.CatalogRepository.Sync.Downloading -> if (s.total > 0) "Getting feeds ${s.bytes * 100 / s.total}%" else "Getting feeds…"
            is dev.pfeed.data.catalog.CatalogRepository.Sync.Installing -> "Setting up feeds…"
            else -> null
        }
        val showGetting = gettingFeeds != null && vm.isMainFeed
        if ((isPrivate || !online || showGetting) && !landscape) {
            Row(
                Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 6.dp + dev.pfeed.ui.LocalBottomBarInset.current),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!online) QuietMark(Icons.Filled.CloudOff, "Offline")
                if (isPrivate) QuietMark(Icons.Filled.VisibilityOff, "Private")
                if (showGetting) QuietMark(Icons.Filled.CloudDownload, gettingFeeds!!)
            }
        }

        // First run: show the gestures once, out of the way, until the first swipe.
        if (items.isNotEmpty() && !landscape && !wallMode && vm.isMainFeed) {
            GestureTips(page = pagerState.settledPage, modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 60.dp, start = 16.dp, end = 16.dp))
        }

        val cleanOn by CleanScreen.on.collectAsStateWithLifecycle()
        if (!landscape && !wallMode && !cleanOn && !Pip.active.collectAsStateWithLifecycle().value) TopBar(
            title = vm.tag?.let {
                when {
                    it.startsWith("@") -> it
                    // A catalog feed opened from Browse: its name.
                    it.startsWith(dev.pfeed.domain.catalog.CatalogFeeds.PREFIX) -> catalogName ?: dev.pfeed.domain.catalog.CatalogFeeds.titleOf(it) ?: it
                    // A site's page: its name.
                    it.startsWith(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX) -> dev.pfeed.source.tube.TubeSite.byHost(it.removePrefix(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX))?.label ?: it
                    else -> "#" + it.replace('_', ' ')
                }
            } ?: vm.viewerTitle,
            showModes = vm.isMainFeed,
            mode = mode,
            followingNew = dev.pfeed.data.repo.FollowingNews.count.collectAsStateWithLifecycle().value,
            onMode = { m ->
                // For You tapped while on it: your tastes as chips, to pick one (tap again to hide).
                // Live tapped while on it: who's on cam.
                // Following tapped while on it: everyone and everything you follow, to open one.
                if (m == mode && (m == FeedMode.FOR_YOU || m == FeedMode.LIVE || m == FeedMode.FOLLOWING) && vm.isMainFeed) { chipsOpen = !chipsOpen; if (chipsOpen && m == FeedMode.FOR_YOU) vm.loadTasteChips() }
                else { chipsOpen = false; vm.setMode(m) }
            },
            mood = vm.mood.collectAsStateWithLifecycle().value,
            onMood = if (vm.isMainFeed) vm::setMood else null,
            showing = vm.showing.collectAsStateWithLifecycle().value,
            onShowing = if (vm.isMainFeed) vm::setShowing else null,
            onAskSteer = if (vm.isMainFeed) ({ steerOpen = true }) else null,
            onThisOrThat = if (vm.isMainFeed) ({ thisOrThat = true }) else null,
            onBack = if (!vm.isMainFeed) ({ nav.popBackStack(); Unit }) else null,
            followTag = vm.tag?.let { t -> (t to vm.isFollowingPage(t, follows)) },
            onFollowTag = { vm.tag?.let(vm::toggleFollowTag) },
            onGrid = if (vm.tag != null && items.size >= 4) ({ gridView = true }) else null,
            onWall = if (vm.isMainFeed) ({ wallMode = true }) else null,
            // Only where there's room beside the three feed tabs.
            // Search is in the tab bar anyway; up here only on phones wide enough for it beside the four tabs.
            onSearch = if (vm.isMainFeed && androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 412) ({
                nav.navigate(Routes.SEARCH) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }) else null,
        )

        // Your tastes as chips under the tabs (tap For You again): All, then each taste.
        val chips by vm.tasteChips.collectAsStateWithLifecycle()
        val steeringNow by vm.steering.collectAsStateWithLifecycle()
        if (chipsOpen && vm.isMainFeed && mode == FeedMode.FOR_YOU && !landscape && !wallMode && !cleanOn) {
            LaunchedEffect(Unit) { kotlinx.coroutines.delay(8_000); chipsOpen = false }
            androidx.compose.foundation.lazy.LazyRow(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 54.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "all") { TasteChip("All", selected = steeringNow.isEmpty()) { vm.playTaste(null); chipsOpen = false } }
                for (c in chips) item(key = c.index) {
                    val label = c.tags.take(2).joinToString(" · ") { it.replace('_', ' ') }
                    val on = steeringNow.isNotEmpty() && steeringNow.map { it.tag } == c.tags.take(3)
                    TasteChip(label, selected = on) { vm.playTaste(c); chipsOpen = false }
                }
            }
        }
        if (chipsOpen && vm.isMainFeed && mode == FeedMode.FOLLOWING && !landscape && !wallMode && !cleanOn) {
            LaunchedEffect(Unit) { kotlinx.coroutines.delay(10_000); chipsOpen = false }
            // People first (each to her page), then searches, tags and sites (each to its own feed).
            val entries = remember(follows) {
                follows.creators.sorted().map { c ->
                    val name = c.substringBefore('@')
                    // People's names as names ("lena paul" → "Lena Paul"); handles as they are.
                    (if (dev.pfeed.domain.reco.Mentions.personName(name) != null) name.split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } } else name) to "@$c"
                } +
                    follows.tags.sorted().map { t ->
                        when {
                            dev.pfeed.domain.reco.FollowedSearch.isOne(t) -> "“${dev.pfeed.domain.reco.FollowedSearch.query(t)}”"
                            t.startsWith(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX) -> dev.pfeed.source.tube.TubeSite.byHost(t.removePrefix(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX))?.label ?: t
                            else -> "#" + t.replace('_', ' ')
                        } to t
                    }
            }
            if (entries.isNotEmpty()) androidx.compose.foundation.lazy.LazyRow(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 54.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for ((label, open) in entries) item(key = "f:$open") { TasteChip(label, selected = false) { chipsOpen = false; nav.openTag(open) } }
            }
        }
        if (chipsOpen && vm.isMainFeed && mode == FeedMode.LIVE && !landscape && !wallMode && !cleanOn) {
            LaunchedEffect(Unit) { kotlinx.coroutines.delay(8_000); chipsOpen = false }
            val who by dev.pfeed.data.repo.LiveFilter.who.collectAsStateWithLifecycle()
            androidx.compose.foundation.lazy.LazyRow(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 54.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "everyone") { TasteChip("Everyone", selected = who == null) { dev.pfeed.data.repo.LiveFilter.who.value = null; chipsOpen = false; vm.refresh() } }
                if (follows.creators.isNotEmpty()) item(key = "following") {
                    TasteChip("Following", selected = who == dev.pfeed.data.repo.LiveFilter.FOLLOWING) { dev.pfeed.data.repo.LiveFilter.who.value = dev.pfeed.data.repo.LiveFilter.FOLLOWING; chipsOpen = false; vm.refresh() }
                }
                for ((tag, label) in dev.pfeed.source.live.LiveCamsAdapter.WHO) item(key = tag) {
                    TasteChip(label, selected = who == tag) { dev.pfeed.data.repo.LiveFilter.who.value = tag; chipsOpen = false; vm.refresh() }
                }
            }
        }
        // For You being steered in words: say so under the tabs, with a way out.
        val steering by vm.steering.collectAsStateWithLifecycle()
        if (!chipsOpen && vm.isMainFeed && mode == FeedMode.FOR_YOU && steering.isNotEmpty() && !landscape && !wallMode && !cleanOn) {
            SteerChip(
                steering, onEdit = { steerOpen = true }, onClear = vm::clearSteer,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 54.dp, start = 48.dp, end = 48.dp),
            )
        }
        val jumpAsked by vm.jumpRequest.collectAsStateWithLifecycle()
        LaunchedEffect(jumpAsked) {
            val key = jumpAsked ?: return@LaunchedEffect
            vm.jumpRequest.value = null
            val at = items.indexOfFirst { it.key == key }
            if (at >= 0) pagerState.scrollToPage(at)
        }
        val pageAsked by vm.openPageRequest.collectAsStateWithLifecycle()
        LaunchedEffect(pageAsked) { pageAsked?.let { vm.openPageRequest.value = null; nav.openTag(it) } }
        val viewerAsked by vm.openViewerRequest.collectAsStateWithLifecycle()
        LaunchedEffect(viewerAsked) { viewerAsked?.let { vm.openViewerRequest.value = null; nav.navigate(Routes.viewer(it)) } }
        val asked by vm.thisOrThatRequest.collectAsStateWithLifecycle()
        LaunchedEffect(asked) { if (asked) { vm.thisOrThatRequest.value = false; thisOrThat = true } }
        if (thisOrThat) ThisOrThat(vm) { n ->
            thisOrThat = false
            if (n > 0) { vm.setMode(FeedMode.FOR_YOU); vm.refresh() }
        }
        if (steerOpen) SteerDialog(steering, onSteer = { vm.steer(it); vm.setMode(FeedMode.FOR_YOU) }, onClear = vm::clearSteer, onDismiss = { steerOpen = false })

        // The page as a grid: everything loaded so far (and more as you scroll); tap one to watch from there.
        if (gridView && !landscape) {
            // On a creator's profile the grid is the page itself, so back leaves it.
            BackHandler(enabled = !profilePage) { gridView = false }
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(bottom = dev.pfeed.ui.LocalBottomBarInset.current)) {
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (profilePage) IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    else IconButton(onClick = { gridView = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to the feed") }
                    Text(
                        "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (profilePage) {
                        if (items.isNotEmpty()) IconButton(onClick = { gridView = false }) { Icon(Icons.Filled.ViewDay, "Watch as a feed") }
                    } else Text(
                        "${items.size} posts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
                val tag = vm.tag.orEmpty()
                // A creator's page: narrow the grid to one of what they make most.
                var narrowTo by androidx.compose.runtime.saveable.rememberSaveable(tag) { mutableStateOf<String?>(null) }
                val topTags = remember(tag, items.size / 10) { if (creatorPage) profileTags(tag.removePrefix("@"), items) else emptyList() }
                // And put in order: as the sites list them, newest first or longest first.
                var orderBy by androidx.compose.runtime.saveable.rememberSaveable(tag) { mutableStateOf("") }
                var unwatched by androidx.compose.runtime.saveable.rememberSaveable(tag) { mutableStateOf(false) }
                val watched by vm.watchedKeys.collectAsStateWithLifecycle()
                val gridItems = remember(items, narrowTo, orderBy, unwatched, watched) {
                    val kept = (narrowTo?.let { t -> items.filter { hasTag(it, t) } } ?: items)
                        .let { l -> if (unwatched) l.filter { it.key !in watched } else l }
                    when (orderBy) {
                        "newest" -> kept.sortedByDescending { it.publishedAt?.toEpochMilli() ?: Long.MIN_VALUE }
                        "longest" -> kept.sortedByDescending { it.durationSec ?: -1 }
                        else -> kept
                    }
                }
                val profile: (@Composable () -> Unit)? = if (creatorPage) ({
                    CreatorHeader(
                        name = tag.removePrefix("@"),
                        items = items,
                        tags = topTags,
                        narrowTo = narrowTo,
                        onNarrow = { narrowTo = it },
                        orderBy = orderBy,
                        onOrder = { orderBy = if (orderBy == it) "" else it },
                        unwatched = unwatched,
                        onUnwatched = { unwatched = !unwatched },
                        loading = loading,
                        following = vm.isFollowingPage(tag, follows),
                        onFollow = { vm.toggleFollowTag(tag) },
                        onPlay = { gridView = false; pagerScope.launch { pagerState.scrollToPage(0) } },
                        onShuffle = { gridView = false; pagerScope.launch { pagerState.scrollToPage(items.indices.random()) } },
                        similar = androidx.compose.runtime.produceState(emptyList<String>(), tag, items.size / 10) {
                            value = vm.similarCreators(tag.removePrefix("@"), items)
                        }.value,
                        onOpenCreator = { nav.openTag("@$it") },
                        onFollowCreator = { vm.toggleFollowTag("@$it") },
                    )
                }) else if (profilePage) ({
                    TagHeader(
                        tag = tag,
                        items = items,
                        loading = loading,
                        following = vm.isFollowingPage(tag, follows),
                        related = run {
                            // On the map first (what means the same), then what turns up alongside it here.
                            val near = androidx.compose.runtime.produceState(emptyList<String>(), tag) { value = vm.neighbours(tag) }.value
                            val seen = remember(items.size, tag) { relatedTags(items, tag) }
                            remember(near, seen) {
                                (near.map { it.replace('_', ' ') to it } + seen)
                                    .distinctBy { dev.pfeed.domain.reco.Features.normalizeTag(it.second) }.take(10)
                            }
                        },
                        onFollow = { vm.toggleFollowTag(tag) },
                        onOpenTag = { nav.openTag(it) },
                        onPlay = { gridView = false; pagerScope.launch { pagerState.scrollToPage(0) } },
                        onShuffle = { gridView = false; pagerScope.launch { pagerState.scrollToPage(items.indices.random()) } },
                        orderBy = orderBy,
                        onOrder = { orderBy = if (orderBy == it) "" else it },
                        unwatched = unwatched,
                        onUnwatched = { unwatched = !unwatched },
                    )
                }) else null
                dev.pfeed.ui.common.MediaGrid(
                    items = gridItems,
                    onOpen = { index ->
                        val at = items.indexOf(gridItems.getOrNull(index)).coerceAtLeast(0)
                        gridView = false; pagerScope.launch { pagerState.scrollToPage(at) }
                    },
                    onNearEnd = vm::loadMore,
                    livePreview = dev.pfeed.ui.common.rememberLivePreview(vm.livePreviews, playing = active),
                    header = profile,
                )
            }
        }

        // Time's up: a dim screen over everything, nothing playing, until you choose.
        if (sleepUp) {
            BackHandler { SleepTimer.keepWatching() }
            Column(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f)).clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(16.dp))
                Text("Time's up", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Your sleep timer stopped playback", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                Spacer(Modifier.height(24.dp))
                dev.pfeed.ui.common.BrandButton("Keep watching", onClick = { SleepTimer.keepWatching() })
            }
        }

        if (wallMode && !landscape && items.isNotEmpty()) {
            BackHandler { wallMode = false }
            Box(Modifier.fillMaxSize().padding(bottom = dev.pfeed.ui.LocalBottomBarInset.current)) {
                Wall(
                    items = items,
                    vm = vm,
                    active = active,
                    onPick = { index -> wallMode = false; pagerScope.launch { pagerState.scrollToPage(index) } },
                    onClose = { wallMode = false },
                )
            }
        }

        // Clean screen: after a touch, a small way back for a couple of seconds.
        if (cleanOn && !landscape) {
            var showExit by remember { mutableStateOf(true) }
            LaunchedEffect(dev.pfeed.ui.BottomBar.lastTouch) { showExit = true; kotlinx.coroutines.delay(2_500); showExit = false }
            androidx.compose.animation.AnimatedVisibility(
                visible = showExit,
                enter = androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.fadeOut(),
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp),
            ) {
                Text(
                    "Show everything",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f))
                        .clickable { CleanScreen.set(false) }.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        // Following: the people you follow as a row of round avatars under the tabs, one tap from their page.
        val handsFreeNow by HandsFree.on.collectAsStateWithLifecycle()
        val liveFollowedNow by vm.liveFollowed.collectAsStateWithLifecycle()
        if (mode == FeedMode.FOLLOWING && vm.isMainFeed && !landscape && !wallMode && !handsFreeNow && follows.creators.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                Modifier.align(Alignment.TopStart).statusBarsPadding().padding(top = 54.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live ones first, ringed in red: one tap into their room. Then those with posts in this
                // feed (their newest as the picture, in a brand ring), then the rest.
                val liveNow = liveFollowedNow
                val newest = items.groupBy { it.creator?.lowercase() }.mapValues { (_, l) -> l.first() }
                items(follows.creators.sortedWith(compareBy<String> { it.lowercase() !in liveNow }.thenBy { it.lowercase() !in newest }.thenBy { it }), key = { it }) { name ->
                    val room = liveNow[name.lowercase()]
                    val latest = newest[name.lowercase()]
                    val picture = (room ?: latest)?.thumbnailUrl
                    Column(
                        Modifier.width(52.dp).clip(RoundedCornerShape(Radius.S)).clickable {
                            if (room != null) nav.navigate(Routes.viewer(vm.openLive(room))) else nav.openTag("@$name")
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val ring = when {
                            room != null -> Modifier.border(2.5.dp, Color(0xFFFF3B4E), CircleShape)
                            latest != null -> Modifier.border(2.dp, dev.pfeed.ui.theme.BrandGradient, CircleShape)
                            else -> Modifier.border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        }
                        if (picture != null) Box(Modifier.size(40.dp).then(ring).padding(2.5.dp).clip(CircleShape)) {
                            dev.pfeed.ui.common.InitialAvatar(name, size = 40.dp)
                            coil.compose.AsyncImage(
                                model = picture,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.matchParentSize(),
                            )
                        } else dev.pfeed.ui.common.InitialAvatar(name, size = 40.dp, modifier = ring)
                        Spacer(Modifier.height(3.dp))
                        Text(if (room != null) "LIVE" else name, color = if (room != null) Color(0xFFFF3B4E) else Color.White, style = MaterialTheme.typography.labelSmall.shadowed(), fontWeight = if (room != null) FontWeight.Bold else null, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Hands-free is on: say so, with a quick way to stop it.
        val handsFreeOn by HandsFree.on.collectAsStateWithLifecycle()
        if (handsFreeOn && !landscape && !gridView && !wallMode && items.isNotEmpty()) {
            Row(
                Modifier.align(Alignment.TopStart).statusBarsPadding()
                    .padding(start = 12.dp, top = if (vm.tag?.startsWith("@") == false) 92.dp else 56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { HandsFree.set(false); vm.offer("Hands-free off", "Turn back on") { HandsFree.set(true) } }
                    .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Autorenew, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Hands-free", color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.Close, contentDescription = "Stop hands-free", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
            }
        }

        // Highlights is on: say so (below hands-free), with a quick way to stop it.
        val highlightsOn by Highlights.on.collectAsStateWithLifecycle()
        val showHighlights = highlightsOn && !landscape && !gridView && !wallMode && items.isNotEmpty() && !CleanScreen.on.collectAsStateWithLifecycle().value
        if (showHighlights) {
            Row(
                Modifier.align(Alignment.TopStart).statusBarsPadding()
                    .padding(start = 12.dp, top = (if (vm.tag?.startsWith("@") == false) 92.dp else 56.dp) + if (handsFreeOn) 32.dp else 0.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE5395B).copy(alpha = 0.75f))
                    .clickable { Highlights.set(false); vm.offer("Highlights off: long videos play in full", "Turn back on") { Highlights.set(true) } }
                    .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Highlights", color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.Close, contentDescription = "Stop highlights", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
            }
        }

        // Incognito: say so for as long as it's on (below the hands-free pill if that's showing too).
        val incognito by dev.pfeed.domain.privacy.Incognito.on.collectAsStateWithLifecycle()
        if (incognito && !landscape && !gridView && !wallMode && !CleanScreen.on.collectAsStateWithLifecycle().value) {
            Row(
                Modifier.align(Alignment.TopStart).statusBarsPadding()
                    .padding(start = 12.dp, top = (if (vm.tag?.startsWith("@") == false) 92.dp else 56.dp) + (if (handsFreeOn) 32.dp else 0.dp) + (if (showHighlights) 32.dp else 0.dp))
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2A2A35).copy(alpha = 0.85f))
                    .clickable { dev.pfeed.domain.privacy.Incognito.set(false); vm.offer("Incognito off: watching is remembered again", "Undo") { dev.pfeed.domain.privacy.Incognito.set(true) } }
                    .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Incognito", color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.Close, contentDescription = "Turn incognito off", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
            }
        }

        // The sleep timer, counting down (minutes), under the other pills.
        if (sleepEnds != null && !landscape && !gridView && !wallMode && !CleanScreen.on.collectAsStateWithLifecycle().value) {
            var left by remember { mutableIntStateOf(SleepTimer.minutesLeft() ?: 0) }
            LaunchedEffect(sleepEnds) { while (true) { left = SleepTimer.minutesLeft() ?: 0; kotlinx.coroutines.delay(15_000) } }
            Row(
                Modifier.align(Alignment.TopStart).statusBarsPadding()
                    .padding(start = 12.dp, top = (if (vm.tag?.startsWith("@") == false) 92.dp else 56.dp) + (if (handsFreeOn) 32.dp else 0.dp) + (if (incognito) 32.dp else 0.dp))
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { val was = left; SleepTimer.cancel(); vm.offer("Sleep timer off", "Undo") { SleepTimer.start(was.coerceAtLeast(1)) } }
                    .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Bedtime, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Stops in $left min", color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Filled.Close, contentDescription = "Turn the sleep timer off", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
            }
        }

        // A tag page: the tags that show up most alongside it, to hop sideways to.
        val pageTag = vm.tag
        if (pageTag != null && !pageTag.startsWith("@") && !landscape && !gridView && items.size >= 6) {
            val related = remember(items.size, pageTag) { relatedTags(items, pageTag) }
            if (related.isNotEmpty()) Row(
                Modifier.align(Alignment.TopStart).statusBarsPadding().padding(top = 54.dp)
                    .horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                related.forEach { (label, raw) ->
                    Text(
                        "#$label",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f))
                            .clickable { nav.openTag(raw) }.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Confirmations appear under the top bar, clear of the caption and buttons.
        dev.pfeed.ui.common.AppSnackbarHost(
            snackbar,
            Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 56.dp, start = 16.dp, end = 16.dp),
        )

        // Very first run: what are you into? (skippable; shapes For You from the first screen). On top of everything.
        val newUser by vm.isNewUser.collectAsStateWithLifecycle()
        if (vm.isMainFeed && !landscape && (newUser == true || FirstRun.forceInterests)) Box(Modifier.fillMaxSize().padding(bottom = dev.pfeed.ui.LocalBottomBarInset.current)) { InterestPicker(onDone = vm::pickInterests) }
    }

    menuFor?.let { item ->
        ItemMenuSheet(
            item = item,
            vm = vm,
            onDismiss = { menuFor = null },
            onMoreLikeThis = { nav.openTag(vm.similarRoute(item)) },
            onOpenPage = { nav.openTag(it) },
            onForTheRoad = { vm.takeForTheRoad(items.indexOfFirst { it.key == item.key }.coerceAtLeast(0)) },
            onComingUp = if (vm.isMainFeed) ({ comingUp = true }) else null,
        )
    }
    if (comingUp) ComingUpSheet(vm, onDismiss = { comingUp = false })
}

/** How far left a swipe must go to open the creator's page. */
internal const val FEEL_PULSE_MS = 45L
internal const val EDGE_SLIDE = 0.18f
internal const val STRETCH_RESET_MS = 10 * 60_000L
internal const val PINCH_TO_WALL = 0.6f
internal const val TWO_TAP_MS = 260L
internal const val TWO_TAP_SLOP = 24f
internal const val LOOP_SLACK_MS = 1_500L
internal const val LOOP_TICK_MS = 80L
internal const val LOOP_MIN_MS = 1_000L
internal const val LONG_VIDEO_MS = 90_000L
internal const val SEEK_RUN_MS = 800L
internal const val SWIPE_TO_CREATOR_DP = 90
/** How much of each side of a comic page turns the page when tapped. */
internal const val EDGE_TAP = 0.22f
internal const val SEEK_STEP_MS = 10_000L

/**
 * The main hue of a picture (for the Chameleon colour): a tiny copy, each pixel's hue weighted by
 * how colourful and bright it is, so skin and backgrounds pull more than grey. Null if it's all grey.
 */
internal suspend fun dominantHue(context: android.content.Context, url: String): Float? {
    val result = coil.Coil.imageLoader(context).execute(
        coil.request.ImageRequest.Builder(context).data(url).size(24, 24).allowHardware(false).build(),
    )
    val bmp = (result.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap ?: return null
    var x = 0.0; var y = 0.0; var weight = 0.0
    val hsv = FloatArray(3)
    for (i in 0 until bmp.width) for (j in 0 until bmp.height) {
        android.graphics.Color.colorToHSV(bmp.getPixel(i, j), hsv)
        val w = (hsv[1] * hsv[2]).toDouble()
        if (w < 0.08) continue
        val rad = Math.toRadians(hsv[0].toDouble())
        x += kotlin.math.cos(rad) * w; y += kotlin.math.sin(rad) * w; weight += w
    }
    if (weight < 1.0) return null
    return ((Math.toDegrees(kotlin.math.atan2(y, x)) + 360) % 360).toFloat()
}

/** A small, low-contrast pill at the edge of the feed: a state worth knowing, never in the way. */
@Composable
private fun QuietMark(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        Modifier.background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
    }
}
