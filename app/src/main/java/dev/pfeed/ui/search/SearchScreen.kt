package dev.pfeed.ui.search

import dev.pfeed.ui.theme.Radius

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.material.icons.automirrored.filled.MenuBook
import dev.pfeed.ui.feed.Display
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.pfeed.data.repo.RecentSearches
import dev.pfeed.data.repo.SearchRepository
import dev.pfeed.data.repo.SignalRepository
import dev.pfeed.data.repo.TransientFeedHolder
import dev.pfeed.domain.model.MediaItem
import dev.pfeed.domain.model.MediaType
import dev.pfeed.source.SourceRegistry
import dev.pfeed.ui.Routes
import dev.pfeed.ui.common.MediaGrid
import dev.pfeed.ui.theme.Accent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import dev.pfeed.ui.openTag
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DurationFilter(val label: String, val range: IntRange?) {
    ANY("Any length", null),
    SHORT("Under 1 min", 0 until 60),
    MEDIUM("1–5 min", 60..300),
    LONG("Over 5 min", 301..Int.MAX_VALUE),
    SCENE("5–20 min", 301..1200),
    /** Full scenes and films, not clips or short cuts. */
    FULL("Over 20 min", 1201..Int.MAX_VALUE),
}

/** Order of results: best match (mixed across sites), for you, newest, or by length. */
enum class SortOrder(val label: String) { BEST("Best match"), FOR_YOU("For you"), NEWEST("Newest first"), LONGEST("Longest first"), SHORTEST("Shortest first") }

/** One of the main "what kind of thing" choices; null type = everything. */
enum class TypeFilter(val label: String, val types: Set<MediaType>) {
    ALL("All", emptySet()),
    VIDEOS("Videos", setOf(MediaType.VIDEO, MediaType.EMBED)),
    IMAGES("Images", setOf(MediaType.IMAGE)),
    GIFS("GIFs", setOf(MediaType.GIF)),
    /** Multi-page posts: comics, doujinshi, photo sets. */
    COMICS("Comics", setOf(MediaType.IMAGE)),
}

/** The tube site a result is from (its host), or null if it isn't a tube video. */
fun tubeSite(item: MediaItem): String? =
    item.id.substringBefore('/').takeIf { item.sourceId == dev.pfeed.source.tube.TubeAdapter.SOURCE_ID && it.contains('.') }

data class SearchFilters(
    val sources: Set<String> = emptySet(), // empty = all
    val type: TypeFilter = TypeFilter.ALL,
    val duration: DurationFilter = DurationFilter.ANY,
    val sort: SortOrder = SortOrder.BEST,
    /** Tube sites to keep (by host); empty = every site. */
    val sites: Set<String> = emptySet(),
    /** Leave out what you've watched before. */
    val hideWatched: Boolean = false,
    /** Only videos their site lists as HD or better. */
    val hdOnly: Boolean = false,
) {
    /** How many of the filters hidden in the sheet are active (shown as a badge). */
    val sheetCount: Int get() = (if (sources.isNotEmpty()) 1 else 0) + (if (duration != DurationFilter.ANY) 1 else 0) + (if (sort != SortOrder.BEST) 1 else 0) + (if (sites.isNotEmpty()) 1 else 0) + (if (hideWatched) 1 else 0) + (if (hdOnly) 1 else 0)

    /** Any filter on: the endless continuation can't honour them, so it isn't offered. */
    val active: Boolean get() = sheetCount > 0 || type != TypeFilter.ALL

    fun matches(item: MediaItem): Boolean {
        if (sources.isNotEmpty() && item.sourceId !in sources) return false
        if (sites.isNotEmpty() && (item.sourceId != dev.pfeed.source.tube.TubeAdapter.SOURCE_ID || tubeSite(item) !in sites)) return false
        if (type.types.isNotEmpty() && item.type !in type.types) return false
        // Images means single pictures; Comics means the multi-page ones.
        if (type == TypeFilter.COMICS && !item.isGallery) return false
        if (type == TypeFilter.IMAGES && item.isGallery) return false
        if (hdOnly && (item.extras[dev.pfeed.source.tube.HEIGHT]?.toIntOrNull() ?: 0) < 720) return false
        val range = duration.range ?: return true
        val d = item.durationSec ?: return false
        return d in range
    }
}

data class SearchUi(
    val query: String = "",
    /** The query the results are for (the field may have been edited since). */
    val searched: String? = null,
    val loading: Boolean = false,
    val pending: Int = 0,
    /** Sources asked (the first update reports them all pending). */
    val total: Int = 0,
    val results: List<MediaItem> = emptyList(),
    val errors: List<String> = emptyList(),
    val elapsedMs: Long? = null,
    val sourcesWithResults: Int = 0,
    /** Tags that mean nearly the same as the search, on your map (see TasteEngine.neighbours). */
    val alsoTry: List<String> = emptyList(),
    /** You've searched this before (it's among your recent searches): following it is offered more plainly. */
    val again: Boolean = false,
    /** A name like the one searched that the app knows ("lena pual" → Lena Paul), when results are few. */
    val didYouMean: String? = null,
    /** Catalog feeds that match the search (up to 1,000), for the "feeds" row above the results. */
    val feeds: Int = 0,
    /** The results were widened with this search (the same idea in more common words). */
    val widenedTo: String? = null,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repo: SearchRepository,
    private val holder: TransientFeedHolder,
    private val recent: RecentSearches,
    private val signals: SignalRepository,
    private val settingsRepo: dev.pfeed.data.settings.SettingsRepository,
    private val registry: SourceRegistry,
    private val library: dev.pfeed.data.repo.LibraryRepository,
    private val blocks: dev.pfeed.data.repo.BlockRepository,
    val livePreviews: dev.pfeed.ui.common.LivePreviews,
    private val clipLibrary: dev.pfeed.data.repo.ClipLibrary,
    private val catalog: dev.pfeed.data.catalog.CatalogRepository,
) : ViewModel() {
    private val _topicRows = MutableStateFlow<List<Pair<String, List<MediaItem>>>>(emptyList())
    /**
     * Picture rows for your top interests, from the video sites (the same searches For You runs, so
     * usually already cached): something to tap before typing anything.
     */
    val topicRows: StateFlow<List<Pair<String, List<MediaItem>>>> = _topicRows
    /** Long videos and comics you left partway, most recent first: they carry on from where you stopped. */
    /** Posts you've watched before (from history): marked in the results so you can skip them. */
    val watched: StateFlow<Set<String>> = library.keys(dev.pfeed.data.repo.LibraryKind.HISTORY)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Clipping all your moments: (done, of) while it runs, else null. */
    val clippingMoments = MutableStateFlow<Pair<Int, Int>?>(null)

    /** "Clip them all": a 30-second clip from each video's first moment, one after another, into Saved → Clips. */
    fun clipAllMoments() {
        if (clippingMoments.value != null) return
        val list = yourMoments.value.filter { it.type == dev.pfeed.domain.model.MediaType.VIDEO }
        if (list.isEmpty()) return
        viewModelScope.launch {
            clippingMoments.value = 0 to list.size
            val made = ArrayList<MediaItem>()
            list.forEachIndexed { i, item ->
                val at = dev.pfeed.player.Moments.of(item.key).firstOrNull()
                val stream = runCatching { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { registry.byId(item.sourceId)?.resolveStream(item) } }.getOrNull() as? dev.pfeed.domain.model.StreamInfo.Direct
                if (at != null && stream != null) runCatching { clipLibrary.save(item, stream, (at - 6_000L).coerceAtLeast(0L)) }.getOrNull()?.let { made += it }
                clippingMoments.value = (i + 1) to list.size
            }
            // And all of them as one reel: your moments, back to back.
            if (made.size >= 2) runCatching { clipLibrary.reel(made) }
            clippingMoments.value = null
        }
    }

    fun toggleWatchLater(item: MediaItem) {
        viewModelScope.launch {
            if (watchLater.value.any { it.key == item.key }) library.removeFromCollection(dev.pfeed.ui.feed.FeedViewModel.WATCH_LATER, item)
            else library.addToCollectionOnly(dev.pfeed.ui.feed.FeedViewModel.WATCH_LATER, item)
        }
    }

    /** Saved posts you haven't been back to in a while (or ever since saving): worth another look. */
    val rediscover: StateFlow<List<MediaItem>> = combine(
        library.items(dev.pfeed.data.repo.LibraryKind.SAVED),
        library.times(dev.pfeed.data.repo.LibraryKind.HISTORY),
        library.times(dev.pfeed.data.repo.LibraryKind.SAVED),
    ) { saved, watched, savedAt ->
        val cutoff = System.currentTimeMillis() - REDISCOVER_AFTER_MS
        saved.filter { (watched[it.key] ?: savedAt[it.key] ?: 0L) < cutoff && !it.id.startsWith("clip/") && !it.id.startsWith("frame/") }
            .shuffled(kotlin.random.Random(System.currentTimeMillis() / 86_400_000L)) // a different few each day
            .take(12)
    }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** What you put on Watch later. */
    val watchLater: StateFlow<List<MediaItem>> = library.collectionItems(dev.pfeed.ui.feed.FeedViewModel.WATCH_LATER)
        .map { it.take(16) }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Your clips and reels (Saved → Clips), newest first. */
    val yourClips: StateFlow<List<MediaItem>> = library.collectionItems(dev.pfeed.data.repo.ClipLibrary.CLIPS)
        .map { it.take(16) }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Videos you marked moments in (saved or auto), newest watched first: they play from the moment. */
    val yourMoments: StateFlow<List<MediaItem>> = combine(library.items(dev.pfeed.data.repo.LibraryKind.HISTORY), dev.pfeed.player.Moments.changes) { history, _ ->
        val keys = dev.pfeed.player.Moments.keys()
        history.filter { it.key in keys }.take(12)
    }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    val continueWatching: StateFlow<List<MediaItem>> = library.items(dev.pfeed.data.repo.LibraryKind.HISTORY)
        .map { list ->
            list.filter { dev.pfeed.player.ResumePoints.get(it.key) != null || (it.isGallery && dev.pfeed.player.ComicPages.get(it.key) != null) }.take(12)
        }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    fun openList(items: List<MediaItem>, index: Int, title: String): String = holder.put(items, index, title = title)

    /**
     * Creators for you: the ones whose posts you keep staying for but don't follow yet, best first,
     * each pictured by their latest post you saw.
     */
    val creatorsForYou: StateFlow<List<Pair<String, MediaItem>>> = combine(library.items(dev.pfeed.data.repo.LibraryKind.HISTORY), library.follows) { history, follows ->
        val aff = runCatching { signals.affinities().creators }.getOrDefault(emptyMap())
        val followedNow = follows.creators.map { dev.pfeed.domain.filter.Blocklist.normalize(it) }.toSet()
        val latest = HashMap<String, MediaItem>()
        history.forEach { item -> item.creator?.let { c -> latest.putIfAbsent(dev.pfeed.domain.filter.Blocklist.normalize(c), item) } }
        val fromTaste = aff.entries.filter { it.value >= CREATOR_FOR_YOU_MIN && it.key !in followedNow && latest.containsKey(it.key) }
            .sortedByDescending { it.value }
            .map { (key, _) -> val item = latest.getValue(key); (item.creator ?: key) to item }
        // Performers you keep watching, whoever uploaded them: named in the titles of several videos you watched.
        val count = HashMap<String, Int>()
        val firstSeen = HashMap<String, Pair<String, MediaItem>>()
        history.forEach { item ->
            dev.pfeed.domain.reco.Mentions.inTitle(item).forEach { name ->
                val k = dev.pfeed.domain.filter.Blocklist.normalize(name)
                count[k] = (count[k] ?: 0) + 1
                firstSeen.putIfAbsent(k, name to item)
            }
        }
        val performers = count.entries.filter { it.value >= PERFORMER_FOR_YOU_MIN && it.key !in followedNow }
            .sortedByDescending { it.value }.map { firstSeen.getValue(it.key) }
        // Taste first, then performers, alternating so both kinds show in a short row.
        val mixed = ArrayList<Pair<String, MediaItem>>()
        val a = fromTaste.iterator(); val b = performers.iterator()
        while (a.hasNext() || b.hasNext()) { if (a.hasNext()) mixed += a.next(); if (b.hasNext()) mixed += b.next() }
        mixed.distinctBy { dev.pfeed.domain.filter.Blocklist.normalize(it.first) }.take(CREATORS_FOR_YOU)
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Performers named in what you've watched, most-watched first, for typeahead. */
    val people: StateFlow<List<String>> = library.items(dev.pfeed.data.repo.LibraryKind.HISTORY)
        .map { history ->
            val count = HashMap<String, Int>(); val shown = HashMap<String, String>()
            history.forEach { item -> dev.pfeed.domain.reco.Mentions.inTitle(item).forEach { n -> val k = n.lowercase(); count[k] = (count[k] ?: 0) + 1; shown.putIfAbsent(k, n) } }
            count.entries.sortedByDescending { it.value }.take(PEOPLE_TYPEAHEAD).map { shown.getValue(it.key) }
                // Named again elsewhere, in any form of title, they're recognised (see Mentions.inTitle).
                .also { dev.pfeed.domain.reco.Mentions.learn(it) }
        }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * People often in videos with the ones you watch and follow, whom you don't follow or watch much
     * yet: the more of yours she's with, and the more often, the sooner she comes.
     */
    val oftenWithYours: StateFlow<List<String>> = combine(people, library.follows) { watched, follows ->
        val seeds = (follows.creators.filter { dev.pfeed.domain.reco.Mentions.personName(it) != null } + watched).distinctBy { it.lowercase() }.take(OFTEN_WITH_SEEDS)
        val known = (follows.creators + watched.take(OFTEN_WITH_SEEDS)).map { it.substringBefore('@').lowercase() }.toSet()
        val score = HashMap<String, Double>(); val shown = HashMap<String, String>()
        seeds.forEachIndexed { rank, seed ->
            dev.pfeed.domain.reco.CoStars.with(seed, max = 6).forEachIndexed { i, p ->
                val k = p.lowercase()
                if (k in known) return@forEachIndexed
                score[k] = (score[k] ?: 0.0) + 1.0 / (1 + rank) + 0.5 / (1 + i)
                shown.putIfAbsent(k, p)
            }
        }
        score.entries.sortedByDescending { it.value }.take(OFTEN_WITH_ROW).map { shown.getValue(it.key) }
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** The tube sites you watch most (host to name), for Discover's row of sites; a few big ones before you have any. */
    val yourSites: StateFlow<List<Pair<String, String>>> = library.items(dev.pfeed.data.repo.LibraryKind.HISTORY)
        .map { history ->
            val watched = history.filter { it.sourceId == dev.pfeed.source.tube.TubeAdapter.SOURCE_ID }.groupingBy { it.id.substringBefore('/') }.eachCount()
                .entries.sortedByDescending { it.value }.map { it.key }
            (watched + DEFAULT_SITES).distinct().mapNotNull { h -> dev.pfeed.source.tube.TubeSite.byHost(h)?.takeIf { it in dev.pfeed.source.tube.TubeSite.ACTIVE }?.let { h to it.label } }.take(12)
        }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Normalised names of the creators you follow (for the person card on results). */
    val followedCreators: StateFlow<Set<String>> = library.follows.map { it.creators }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleFollowPerson(name: String) {
        viewModelScope.launch {
            val key = dev.pfeed.domain.filter.Blocklist.normalize(name)
            if (key in followedCreators.value) library.unfollow(dev.pfeed.data.repo.FollowKind.CREATOR, name)
            else library.follow(dev.pfeed.data.repo.FollowKind.CREATOR, name)
        }
    }

    /** Searches you follow (as typed, normalised): their posts come to Following. */
    val followedSearches: StateFlow<Set<String>> = library.follows
        .map { f -> f.tags.filter(dev.pfeed.domain.reco.FollowedSearch::isOne).mapTo(HashSet(), dev.pfeed.domain.reco.FollowedSearch::query) }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleFollowSearch(query: String) {
        val q = dev.pfeed.domain.filter.Blocklist.normalize(query)
        if (q.length < 2) return
        viewModelScope.launch {
            val tag = dev.pfeed.domain.reco.FollowedSearch.PREFIX + q
            if (q in followedSearches.value) library.unfollow(dev.pfeed.data.repo.FollowKind.TAG, tag)
            else library.follow(dev.pfeed.data.repo.FollowKind.TAG, tag)
        }
    }

    /** Creators and tags you follow, for typeahead. */
    val followed: StateFlow<List<String>> = library.follows
        .map { f -> (f.creators.map { it.substringBefore('@') } + f.tags.map { if (dev.pfeed.domain.reco.FollowedSearch.isOne(it)) dev.pfeed.domain.reco.FollowedSearch.query(it) else it.replace('_', ' ') }).distinct() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _ui = MutableStateFlow(SearchUi())
    val ui: StateFlow<SearchUi> = _ui
    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters

    val recentSearches: StateFlow<List<String>> = recent.items

    private val _interests = MutableStateFlow<List<String>>(emptyList())
    /** Search terms built from what For You has learned you like. */
    val interests: StateFlow<List<String>> = _interests

    val sources: StateFlow<List<Pair<String, String>>> = registry.observe()
        .map { list -> list.filter { it.enabled }.map { it.adapter.id to it.adapter.displayName } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val visible: StateFlow<List<MediaItem>> = combine(_ui, _filters, watched) { ui, f, seen ->
        val kept = ui.results.filter { f.matches(it) && !(f.hideWatched && it.key in seen) }
        // Unknown lengths go last either way.
        when (f.sort) {
            SortOrder.BEST -> kept
            // What you'd most likely enjoy first, by everything For You knows about you.
            SortOrder.FOR_YOU -> forYouOrder(kept)
            // Undated posts after the dated ones, in the order the sites gave them.
            SortOrder.NEWEST -> kept.sortedByDescending { it.publishedAt?.toEpochMilli() ?: Long.MIN_VALUE }
            SortOrder.LONGEST -> kept.sortedByDescending { it.durationSec ?: -1 }
            SortOrder.SHORTEST -> kept.sortedBy { it.durationSec ?: Int.MAX_VALUE }
        }
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val personal = HashMap<String, Double>()

    private suspend fun forYouOrder(list: List<MediaItem>): List<MediaItem> {
        val missing = list.filter { it.key !in personal }
        if (missing.isNotEmpty()) runCatching {
            val aff = signals.affinities()
            val ranker = dev.pfeed.domain.reco.Ranker(dev.pfeed.domain.reco.RankWeights())
            val now = java.time.Instant.now()
            signals.engine.use { e ->
                for (item in missing) {
                    val v = e.vectorOf(item)
                    personal[item.key] = ranker.baseScore(item, aff.tags, aff.creators, now) +
                        (v?.let { 0.9 * e.interestScore(it) - 0.8 * e.aversion(it) } ?: 0.0) + 0.3 * e.visualScore(item)
                }
            }
        }
        return list.sortedByDescending { personal[it.key] ?: 0.0 }
    }

    private var job: Job? = null

    init {
        viewModelScope.launch { recent.load() }
        viewModelScope.launch {
            _interests.value = runCatching { signals.topInterests(limit = 30).first }.getOrDefault(emptyList())
                .map { it.first }
                .filterNot { it.startsWith("@") || it.startsWith("creator:") || dev.pfeed.domain.reco.Features.isMeta(it) }
                .map { it.removePrefix("w:").replace('_', ' ').trim() }
                .filter { it.length in 2..24 }
                // The acts you sit through most (from the sites' own act names), too.
                .let { dev.pfeed.player.ActPrefs.top(3) + it }
                .distinct()
                .take(12)
            // One row per taste For You knows (named from the map, so two rows aren't the same
            // taste twice), then your strongest tags. Nothing learned yet: popular topics instead,
            // so a new install still has pictures to tap.
            val tastes = runCatching {
                val aff = signals.affinities().tags
                signals.engine.use { it.searchTags(aff, TOPIC_ROWS) }
            }.getOrDefault(emptyList()).map { it.replace('_', ' ') }
            loadTopicRows((tastes + _interests.value).distinct().ifEmpty { POPULAR.take(TOPIC_ROWS) }.take(TOPIC_ROWS))
            loadLiveRow()
            loadTopRow()
            loadPeopleRow()
            loadFollowedSearchRows()
            loadPhotoRow()
            // Because you liked …: what the site showed beside videos you enjoyed lately.
            // Watched with your favourites: beside two or more of the videos you enjoyed, on their sites.
            dev.pfeed.domain.reco.Related.cowatched().takeIf { it.size >= 4 }?.let { list ->
                _topicRows.update { rows -> rows.filter { it.first != COWATCHED_ROW } + (COWATCHED_ROW to list) }
            }
            dev.pfeed.domain.reco.Related.recentlyEnjoyed().take(2).forEach { (title, list) ->
                val name = "Because you liked “" + title.take(36).trim() + (if (title.length > 36) "…" else "") + "”"
                _topicRows.update { rows -> rows.filter { it.first != name } + (name to list) }
            }
        }
    }

    /**
     * Top on the sites: what's at the top of the sites' own "top rated" lists, from the sites you
     * watch most plus a few others (a different few each day), best for you first.
     */
    private fun loadTopRow() {
        val tube = registry.byId(dev.pfeed.source.tube.TubeAdapter.SOURCE_ID) as? dev.pfeed.source.tube.TubeAdapter ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val history = runCatching { library.items(dev.pfeed.data.repo.LibraryKind.HISTORY).first() }.getOrDefault(emptyList())
            val yours = history.filter { it.sourceId == tube.id }.groupingBy { it.id.substringBefore('/') }.eachCount()
                .entries.sortedByDescending { it.value }.map { it.key }.take(TOP_ROW_SITES / 2)
            val others = dev.pfeed.source.tube.TubeSite.ACTIVE.filter { !it.startsOff }.map { it.host }.filter { it !in yours }
                .shuffled(kotlin.random.Random(System.currentTimeMillis() / 86_400_000L))
            val hosts = (yours + others).take(TOP_ROW_SITES)
            val blocklist = runCatching { blocks.current() }.getOrNull()
            val seen = runCatching { library.keys(dev.pfeed.data.repo.LibraryKind.HISTORY).first() }.getOrDefault(emptySet())
            val found = runCatching { tube.topOf(hosts) }.getOrDefault(emptyList())
                .filter { it.thumbnailUrl != null && it.key !in seen && blocklist?.allows(it) != false }
                .distinctBy { dev.pfeed.domain.reco.SameVideo.query(it) ?: it.key }
            if (found.size < 4) return@launch
            val ranked = forYouOrder(found).take(12)
            _topicRows.update { rows ->
                val rest = rows.filter { it.first != TOP_ROW }
                val live = rest.filter { it.first == LIVE_ROW }
                live + (TOP_ROW to ranked) + rest.filter { it.first != LIVE_ROW }
            }
        }
    }

    /**
     * New with people you watch: the latest videos naming the performers you watch most (and don't
     * necessarily follow), from every site, that you haven't seen.
     */
    private fun loadPeopleRow() {
        val tube = registry.byId(dev.pfeed.source.tube.TubeAdapter.SOURCE_ID) ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val names = kotlinx.coroutines.withTimeoutOrNull(10_000) { people.first { it.isNotEmpty() } }?.take(PEOPLE_ROW_NAMES) ?: return@launch
            val seen = runCatching { library.keys(dev.pfeed.data.repo.LibraryKind.HISTORY).first() }.getOrDefault(emptySet())
            val blocklist = runCatching { blocks.current() }.getOrNull()
            val perName = names.map { name ->
                async {
                    val q = dev.pfeed.domain.reco.Mentions.personName(name) ?: return@async emptyList()
                    // Her videos, and her photo sets too.
                    val photos = registry.byId(dev.pfeed.source.photos.PhotoSetsAdapter.SOURCE_ID)
                    (runCatching { tube.search(name, null).items }.getOrDefault(emptyList()) +
                        (photos?.let { runCatching { it.search(name, null).items }.getOrDefault(emptyList()) }.orEmpty()))
                        .filter { it.key !in seen && it.thumbnailUrl != null && blocklist?.allows(it) != false && dev.pfeed.domain.reco.Mentions.named(it, listOf(q)).isNotEmpty() }
                        .sortedByDescending { it.publishedAt?.toEpochMilli() ?: 0L }
                }
            }.awaitAll()
            // Taking turns, so one person doesn't fill the row.
            val row = ArrayList<MediaItem>()
            var i = 0
            while (row.size < 12 && perName.any { it.size > i }) { perName.forEach { l -> l.getOrNull(i)?.let { if (row.none { r -> r.key == it.key }) row += it } }; i++ }
            if (row.size >= 4) _topicRows.update { rows -> rows.filter { it.first != PEOPLE_ROW } + (PEOPLE_ROW to row.take(12)) }
        }
    }

    /** New photo sets: the studios' latest sets, best for you first. */
    private fun loadPhotoRow() {
        val photos = registry.byId(dev.pfeed.source.photos.PhotoSetsAdapter.SOURCE_ID) as? dev.pfeed.source.photos.PhotoSetsAdapter ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            if (registry.enabledAdapters().none { it.id == photos.id }) return@launch
            val blocklist = runCatching { blocks.current() }.getOrNull()
            val sets = photos.newest().filter { blocklist?.allows(it) != false }
            if (sets.size < 4) return@launch
            val ranked = forYouOrder(sets).take(12)
            _topicRows.update { rows -> rows.filter { it.first != PHOTO_ROW } + (PHOTO_ROW to ranked) }
        }
    }

    /** Live now: the rooms you'd most enjoy, first among Discover's rows. */
    private fun loadLiveRow() {
        val live = registry.byId(dev.pfeed.source.live.LiveCamsAdapter.SOURCE_ID) ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            if (registry.enabledAdapters().none { it.id == live.id }) return@launch
            val rooms = runCatching { live.fetchFeed(null, dev.pfeed.domain.model.FeedPrefs(dev.pfeed.domain.model.FeedMode.LIVE)).items }.getOrDefault(emptyList())
            val ranked = runCatching {
                signals.engine.use { e ->
                    rooms.sortedByDescending { r ->
                        val v = e.vectorOf(r)
                        (v?.let { 0.9 * e.interestScore(it) - 0.8 * e.aversion(it) } ?: 0.0) + 0.5 * e.visualScore(r) +
                            0.12 * kotlin.math.ln(1.0 + (r.extras["viewers"]?.toDoubleOrNull() ?: 0.0))
                    }
                }
            }.getOrDefault(rooms).let { list ->
                // People you follow who are on right now come first.
                val mine = runCatching { library.follows.first().creators.map { it.lowercase() }.toSet() }.getOrDefault(emptySet())
                list.sortedByDescending { it.creator?.lowercase() in mine }
            }.take(12)
            if (ranked.size >= 4) _topicRows.update { rows -> listOf(LIVE_ROW to ranked) + rows.filter { it.first != LIVE_ROW } }
        }
    }

    /** A row per search you follow (a few): its newest finds you haven't seen. */
    private fun loadFollowedSearchRows() {
        val tube = registry.byId(dev.pfeed.source.tube.TubeAdapter.SOURCE_ID) ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val searches = runCatching { library.follows.first().tags.filter(dev.pfeed.domain.reco.FollowedSearch::isOne) }.getOrDefault(emptyList()).take(FOLLOWED_SEARCH_ROWS)
            if (searches.isEmpty()) return@launch
            val seen = runCatching { library.keys(dev.pfeed.data.repo.LibraryKind.HISTORY).first() }.getOrDefault(emptySet())
            val blocklist = runCatching { blocks.current() }.getOrNull()
            searches.forEach { tag ->
                launch {
                    val q = dev.pfeed.domain.reco.FollowedSearch.query(tag)
                    val row = runCatching { tube.search(q, null).items }.getOrDefault(emptyList())
                        .filter { it.key !in seen && it.thumbnailUrl != null && blocklist?.allows(it) != false && dev.pfeed.domain.reco.FollowedSearch.matches(it, tag) }
                        .distinctBy { it.title?.lowercase() ?: it.key }
                        .sortedByDescending { it.publishedAt?.toEpochMilli() ?: 0L }.take(12)
                    val name = "“$q”"
                    if (row.size >= 4) _topicRows.update { rows -> rows.filter { it.first != name } + (name to row) }
                }
            }
        }
    }

    private fun loadTopicRows(topics: List<String>) {
        val tube = registry.byId("tube") ?: return
        topics.forEach { topic ->
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                val blocklist = runCatching { blocks.current() }.getOrNull()
                val found = runCatching { tube.search(topic, null).items }.getOrDefault(emptyList())
                    .filter { it.thumbnailUrl != null && (blocklist?.allows(it) != false) }
                    .distinctBy { it.title?.lowercase() ?: it.key }
                // Best for you first: what you like, near your tastes, nothing like what you turned down.
                val items = runCatching {
                    val aff = signals.affinities()
                    val ranker = dev.pfeed.domain.reco.Ranker(dev.pfeed.domain.reco.RankWeights())
                    val now = java.time.Instant.now()
                    signals.engine.use { e ->
                        found.sortedByDescending { item ->
                            val v = e.vectorOf(item)
                            ranker.baseScore(item, aff.tags, aff.creators, now) +
                                (v?.let { 0.9 * e.interestScore(it) - 0.8 * e.aversion(it) } ?: 0.0) + 0.3 * e.visualScore(item)
                        }
                    }
                }.getOrDefault(found).take(12)
                if (items.size >= 4) _topicRows.update { rows -> (rows + (topic to items)).sortedBy { if (it.first == LIVE_ROW) -1 else topics.indexOf(it.first) } }
            }
        }
    }

    fun setQuery(q: String) {
        _ui.update { it.copy(query = q) }
        // What others search for, starting the same: after a short pause in typing.
        suggestJob?.cancel()
        val p = q.trim()
        if (p.length < 2 || '+' in p || p.startsWith("-")) { siteSuggestions.value = emptyList(); return }
        suggestJob = viewModelScope.launch {
            kotlinx.coroutines.delay(SUGGEST_DEBOUNCE_MS)
            val tube = registry.byId(dev.pfeed.source.tube.TubeAdapter.SOURCE_ID) as? dev.pfeed.source.tube.TubeAdapter ?: return@launch
            siteSuggestions.value = runCatching { tube.suggest(p) }.getOrDefault(emptyList())
        }
    }
    private var suggestJob: kotlinx.coroutines.Job? = null
    /** Popular searches on the sites that start like what's typed. */
    val siteSuggestions = MutableStateFlow<List<String>>(emptyList())

    fun clearQuery() {
        job?.cancel()
        _ui.value = SearchUi()
    }

    /** Run [q] (or the current text). */
    fun search(q: String = _ui.value.query) {
        val query = q.trim()
        if (query.isEmpty()) return
        job?.cancel()
        val again = recent.items.value.any { it.equals(query, ignoreCase = true) }
        _ui.update {
            it.copy(query = query, searched = query, loading = true, total = 0, results = emptyList(), errors = emptyList(), elapsedMs = null, sourcesWithResults = 0, alsoTry = emptyList(), again = again, didYouMean = null, feeds = 0, widenedTo = null)
        }
        // Feeds in the catalog for the same words: a row above the results leads to them.
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val n = runCatching {
                if (dev.pfeed.domain.filter.HardRules.queryScope(query) == dev.pfeed.domain.filter.HardRules.Scope.NONE) 0
                else dev.pfeed.domain.catalog.CatalogFeeds.ftsQuery(query)?.let { catalog.dao().countMatching(it, 1000) } ?: 0
            }.getOrDefault(0)
            _ui.update { if (it.searched == query) it.copy(feeds = n) else it }
        }
        // Simple searches get "also try": what means nearly the same on your map.
        if (query.split(' ').size <= 3 && '+' !in query && '-' !in query) viewModelScope.launch {
            val near = runCatching { signals.engine.use { it.neighbours(query, 6) } }.getOrDefault(emptyList())
            _ui.update { if (it.searched == query) it.copy(alsoTry = near.map { t -> t.replace('_', ' ') }) else it }
        }
        // What you search for is what you want more of: For You learns it too (not in private mode).
        viewModelScope.launch {
            if (settingsRepo.get().privateMode) return@launch
            recent.add(query)
            runCatching { signals.recordSearch(query) }
        }
        // Combos: "anal + pov" needs every part; "-toys" leaves a word out. The sites are asked for
        // the first part, and the rest is checked against each post's tags and title.
        val combo = Combo.parse(query)
        job = viewModelScope.launch {
            repo.search(combo.ask).collect { r ->
                _ui.update {
                    it.copy(
                        loading = !r.done,
                        pending = r.pending,
                        total = maxOf(it.total, r.pending),
                        results = if (combo.isPlain) r.items else r.items.filter(combo::matches),
                        errors = r.errors,
                        elapsedMs = r.elapsedMs,
                        sourcesWithResults = r.sourcesWithResults,
                    )
                }
            }
            _ui.update { it.copy(loading = false, pending = 0) }
            // Thin results: ask again in the words sites and tags use most ("two girls on a couch" →
            // "lesbian couch"), then with the least specific part dropped, and add what that finds.
            if (combo.isPlain && _ui.value.results.size < WIDEN_BELOW) {
                val plan = dev.pfeed.domain.search.QueryPlan.of(query)
                val tries = listOfNotNull(plan.expandedQuery, plan.relaxed()?.siteQuery?.takeIf { it.isNotBlank() && it != plan.siteQuery })
                for (wider in tries.distinct()) {
                    if (_ui.value.results.size >= WIDEN_BELOW) break
                    _ui.update { it.copy(loading = true, widenedTo = wider) }
                    var last: List<MediaItem> = emptyList()
                    repo.search(wider).collect { r -> last = r.items }
                    val have = _ui.value.results.mapTo(HashSet()) { it.key }
                    _ui.update { if (it.searched == query) it.copy(results = it.results + last.filter { i -> i.key !in have }, loading = false) else it }
                }
                _ui.update { it.copy(loading = false) }
            }
            if (combo.isPlain && _ui.value.results.size < GAP_BELOW) {
                val n = _ui.value.results.size
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { dev.pfeed.domain.search.SearchGaps.note(query, n) }
            }
            // Few results for what looks like a name: perhaps it's spelled a little differently.
            if (combo.isPlain && _ui.value.results.size < DID_YOU_MEAN_BELOW) {
                val names = (people.value + dev.pfeed.domain.reco.Mentions.knownNames() + dev.pfeed.domain.reco.CoStars.names()).distinctBy { it.lowercase() }
                val guess = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { dev.pfeed.domain.reco.Mentions.closest(query, names) }
                if (guess != null) _ui.update { if (it.searched == query) it.copy(didYouMean = guess) else it }
            }
        }
    }

    fun removeRecent(q: String) = viewModelScope.launch { recent.remove(q) }
    fun clearRecent() = viewModelScope.launch { recent.clear() }

    fun toggleSource(id: String) = _filters.update { f -> f.copy(sources = if (id in f.sources) f.sources - id else f.sources + id) }
    fun setType(t: TypeFilter) = _filters.update { it.copy(type = t) }
    fun setDuration(d: DurationFilter) = _filters.update { it.copy(duration = d) }
    fun setSort(o: SortOrder) = _filters.update { it.copy(sort = o) }
    fun resetSheetFilters() = _filters.update { it.copy(sources = emptySet(), duration = DurationFilter.ANY, sort = SortOrder.BEST, sites = emptySet(), hideWatched = false, hdOnly = false) }
    fun setHdOnly(on: Boolean) = _filters.update { it.copy(hdOnly = on) }
    fun setHideWatched(on: Boolean) = _filters.update { it.copy(hideWatched = on) }
    fun toggleSite(host: String) = _filters.update { f -> f.copy(sites = if (host in f.sites) f.sites - host else f.sites + host) }

    private companion object {
        const val TOPIC_ROWS = 3
        /** Fewer results than this: the search is asked again in wider words. */
        const val WIDEN_BELOW = 12
        /** Fewer results than this after widening: kept as a search that found little. */
        const val GAP_BELOW = 5
        private const val CREATORS_FOR_YOU = 12
        /** How much a creator's posts must suit you to be suggested. */
        private const val CREATOR_FOR_YOU_MIN = 0.3
    }

    /** Opens the results at [index]; past the last one it keeps going as an endless feed of the search. */
    val savedKeys: StateFlow<Set<String>> = library.keys(dev.pfeed.data.repo.LibraryKind.SAVED)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Save (or unsave) a result straight from the grid; saving teaches For You, as it does in the feed. */
    fun toggleSave(item: MediaItem) = viewModelScope.launch {
        if (item.key in savedKeys.value) library.remove(dev.pfeed.data.repo.LibraryKind.SAVED, item)
        else {
            library.add(dev.pfeed.data.repo.LibraryKind.SAVED, item)
            runCatching { signals.record(item, dev.pfeed.domain.reco.Signal(dev.pfeed.domain.reco.SignalType.SAVE)) }
        }
    }

    fun open(index: Int): String = holder.put(
        visible.value,
        index,
        continueWith = _ui.value.searched?.takeIf { !_filters.value.active },
        title = _ui.value.searched?.let { "“$it”" },
    )
}

/** Shown before the first search when nothing has been learned yet. */
/** A search with "+" (all of these) and "-word" (none of this), checked against tags and titles. */
internal data class Combo(val ask: String, val need: List<String>, val without: List<String>) {
    val isPlain: Boolean get() = need.isEmpty() && without.isEmpty()

    fun matches(item: MediaItem): Boolean {
        val credited = item.extras[dev.pfeed.domain.reco.Mentions.PERFORMERS]?.split(',').orEmpty() + dev.pfeed.domain.reco.PagePeople.of(item.key)
        val text = (item.tags + listOfNotNull(item.title, item.creator) + credited).joinToString(" ").lowercase().replace('_', ' ')
        return need.all { it in text } && without.none { it in text }
    }

    companion object {
        fun parse(query: String): Combo {
            val words = query.split(Regex("\\s+")).filter { it.isNotBlank() }
            val without = words.filter { it.length > 1 && it.startsWith("-") }.map { it.drop(1).lowercase() }
            val rest = words.filterNot { it.length > 1 && it.startsWith("-") }.joinToString(" ")
            val parts = rest.split('+').map { it.trim().lowercase().replace('_', ' ') }.filter { it.isNotEmpty() }
            val ask = parts.firstOrNull() ?: rest.ifBlank { query }
            return Combo(ask, parts.drop(1), without)
        }
    }
}

private val POPULAR = listOf(
    "amateur", "bondage", "rough", "pov", "blowjob", "anal", "bdsm", "cosplay",
    "milf", "deepthroat", "gangbang", "hentai", "femdom", "lingerie", "creampie", "redhead",
)

@Composable
fun SearchScreen(nav: NavController, vm: SearchViewModel = hiltViewModel()) {
    // Grids on this screen come alive: the video nearest the middle plays in its tile.
    androidx.compose.runtime.CompositionLocalProvider(
        dev.pfeed.ui.common.LocalLivePreview provides dev.pfeed.ui.common.rememberLivePreview(vm.livePreviews),
    ) { SearchScreenContent(nav, vm) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchScreenContent(nav: NavController, vm: SearchViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val filters by vm.filters.collectAsStateWithLifecycle()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val visible by vm.visible.collectAsStateWithLifecycle()
    val recent by vm.recentSearches.collectAsStateWithLifecycle()
    val interests by vm.interests.collectAsStateWithLifecycle()
    val continueWatching by vm.continueWatching.collectAsStateWithLifecycle()
    val topicRows by vm.topicRows.collectAsStateWithLifecycle()
    val followed by vm.followed.collectAsStateWithLifecycle()
    val people by vm.people.collectAsStateWithLifecycle()
    val yourSites by vm.yourSites.collectAsStateWithLifecycle()
    val creatorsForYou by vm.creatorsForYou.collectAsStateWithLifecycle()
    val oftenWithYours by vm.oftenWithYours.collectAsStateWithLifecycle()
    val yourMoments by vm.yourMoments.collectAsStateWithLifecycle()
    val clipping by vm.clippingMoments.collectAsStateWithLifecycle()
    val yourClips by vm.yourClips.collectAsStateWithLifecycle()
    val watchLater by vm.watchLater.collectAsStateWithLifecycle()
    val rediscover by vm.rediscover.collectAsStateWithLifecycle()
    val watchedKeys by vm.watched.collectAsStateWithLifecycle()
    val savedKeys by vm.savedKeys.collectAsStateWithLifecycle()
    // Press and hold a result: save it, or open it on its site, without leaving the results.
    var holding by remember { mutableStateOf<MediaItem?>(null) }
    holding?.let { item ->
        val context = androidx.compose.ui.platform.LocalContext.current
        val saved = item.key in savedKeys
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { holding = null },
            properties = androidx.compose.material3.ModalBottomSheetProperties(securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(Modifier.padding(bottom = 24.dp)) {
                Text(
                    item.title?.takeIf { it.isNotBlank() } ?: Display.source(item, ""),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                dev.pfeed.ui.common.SettingRow(
                    if (saved) "Remove from Saved" else "Save",
                    icon = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    onClick = { vm.toggleSave(item); holding = null },
                )
                val later = item.key in watchLater.map { it.key }
                dev.pfeed.ui.common.SettingRow(
                    if (later) "Remove from Watch later" else "Watch later",
                    icon = Icons.Filled.WatchLater,
                    onClick = { vm.toggleWatchLater(item); holding = null },
                )
                if (item.pageUrl.isNotBlank()) dev.pfeed.ui.common.SettingRow(
                    "Open on the site",
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    iconTint = dev.pfeed.ui.theme.TextLow,
                    onClick = { dev.pfeed.ui.common.openExternal(context, item.pageUrl); holding = null },
                )
                if (item.pageUrl.isNotBlank()) dev.pfeed.ui.common.SettingRow(
                    "Copy link",
                    icon = Icons.Filled.Link,
                    iconTint = dev.pfeed.ui.theme.TextLow,
                    onClick = { dev.pfeed.ui.common.copySensitive(context, "Link", item.pageUrl); holding = null },
                )
            }
        }
    }
    val focus = LocalFocusManager.current
    var showFilters by remember { mutableStateOf(false) }

    val run: (String) -> Unit = { q -> focus.clearFocus(); vm.search(q) }
    // Search tapped again in the tab bar: straight into the search box.
    val searchBox = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) {
        dev.pfeed.ui.BottomBar.reselected.collect { route -> if (route == dev.pfeed.ui.Routes.SEARCH) runCatching { searchBox.requestFocus() } }
    }

    val voiceContext = androidx.compose.ui.platform.LocalContext.current
    val voiceAvailable = remember {
        android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).resolveActivity(voiceContext.packageManager) != null
    }
    val voice = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { r ->
        val said = r.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
        if (!said.isNullOrEmpty()) { vm.setQuery(said); run(said) }
    }
    Column(Modifier.fillMaxSize()) {
        // The big title steps aside once you're searching, so results get the room.
        androidx.compose.animation.AnimatedVisibility(
            visible = ui.query.isBlank(),
            enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut(),
        ) {
            dev.pfeed.ui.common.ScreenHeader("Search")
        }
        if (ui.query.isNotBlank()) Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = ui.query,
                onValueChange = vm::setQuery,
                placeholder = { Text("Search every site", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (ui.query.isNotEmpty()) {
                        IconButton(onClick = vm::clearQuery) { Icon(Icons.Filled.Close, "Clear") }
                    } else if (voiceAvailable) {
                        // Say it instead of typing it (the phone's own speech recogniser).
                        IconButton(onClick = {
                            runCatching {
                                voice.launch(
                                    android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                                        .putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        .putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                                        .putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Search every site"),
                                )
                            }
                        }) { Icon(Icons.Filled.Mic, "Search by voice") }
                    }
                },
                shape = RoundedCornerShape(Radius.XL),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    cursorColor = Accent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { run(ui.query) }),
                modifier = Modifier.weight(1f).focusRequester(searchBox),
            )
            IconButton(onClick = { showFilters = true }) {
                BadgedBox(badge = { if (filters.sheetCount > 0) Badge(containerColor = Accent) { Text("${filters.sheetCount}") } }) {
                    Icon(Icons.Filled.Tune, contentDescription = "Filters")
                }
            }
        }

        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TypeFilter.entries.forEach { t ->
                FilterChip(
                    selected = filters.type == t,
                    onClick = { vm.setType(t) },
                    label = { Text(t.label) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Accent,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        if (ui.searched == null) {
            SuggestionsPane(
                continueWatching = continueWatching,
                topicRows = topicRows,
                onMix = { name, list -> nav.navigate(Routes.viewer(vm.openList(list, 0, "Mix · $name"))) },
                onTopicItem = { topic, index -> nav.navigate(Routes.viewer(vm.openList(topicRows.first { it.first == topic }.second, index, topic))) },
                onContinue = { index -> nav.navigate(Routes.viewer(vm.openList(continueWatching, index, "Continue"))) },
                yourMoments = yourMoments,
                clipping = clipping,
                onClipAll = vm::clipAllMoments,
                yourClips = yourClips,
                watchLater = watchLater,
                rediscover = rediscover,
                onRediscover = { index -> nav.navigate(Routes.viewer(vm.openList(rediscover, index, "From your Saved"))) },
                onWatchLater = { index -> nav.navigate(Routes.viewer(vm.openList(watchLater, index, dev.pfeed.ui.feed.FeedViewModel.WATCH_LATER))) },
                onClip = { index -> nav.navigate(Routes.viewer(vm.openList(yourClips, index, dev.pfeed.data.repo.ClipLibrary.CLIPS))) },
                // Titled "Moments", the viewer starts each one at its first moment.
                onMoment = { index -> nav.navigate(Routes.viewer(vm.openList(yourMoments, index, dev.pfeed.ui.feed.FeedViewModel.MOMENTS))) },
                typed = ui.query,
                popular = vm.siteSuggestions.collectAsStateWithLifecycle().value,
                followed = followed,
                people = people,
                sites = yourSites,
                onSite = { nav.openTag(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX + it) },
                onCatalog = { nav.navigate(dev.pfeed.ui.Routes.CATALOG) },
                creatorsForYou = creatorsForYou,
                oftenWith = oftenWithYours,
                onCreator = { nav.openTag("@$it") },
                onFollowCreator = vm::toggleFollowPerson,
                recent = recent,
                interests = interests,
                onPick = run,
                onRemoveRecent = vm::removeRecent,
                onClearRecent = vm::clearRecent,
                onLive = {
                    dev.pfeed.ui.feed.OpenFeedMode.request.value = dev.pfeed.domain.model.FeedMode.LIVE
                    nav.navigate(Routes.FEED) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        } else {
            val followedNow by vm.followedCreators.collectAsStateWithLifecycle()
            val searchesNow by vm.followedSearches.collectAsStateWithLifecycle()
            ResultsPane(
                followedCreators = followedNow,
                onFollowPerson = vm::toggleFollowPerson,
                followedSearches = searchesNow,
                onFollowSearch = vm::toggleFollowSearch,
                onOpenPerson = { nav.openTag("@$it") },
                onFeeds = { nav.navigate(Routes.catalogFor(it)) },
                watched = watchedKeys,
                onLongPress = { holding = it },
                ui = ui,
                visible = visible,
                filtered = visible.size < ui.results.size,
                onOpen = { index -> nav.navigate(Routes.viewer(vm.open(index))) },
                onResetFilters = { vm.setType(TypeFilter.ALL); vm.resetSheetFilters() },
                onSearch = { vm.setQuery(it); vm.search(it) },
            )
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            properties = ModalBottomSheetProperties(securePolicy = SecureFlagPolicy.SecureOn),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            FiltersSheet(
                filters = filters,
                sources = sources,
                onToggleSource = vm::toggleSource,
                // The tube sites these results came from, most results first.
                sites = remember(ui.results) {
                    ui.results.mapNotNull(::tubeSite).groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
                        .map { (host, n) -> host to "${dev.pfeed.source.tube.TubeSite.byHost(host)?.label ?: host} · $n" }
                },
                onToggleSite = vm::toggleSite,
                onHideWatched = vm::setHideWatched,
                onHdOnly = vm::setHdOnly,
                onDuration = vm::setDuration,
                onSort = vm::setSort,
                onReset = vm::resetSheetFilters,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SuggestionsPane(
    continueWatching: List<MediaItem>,
    topicRows: List<Pair<String, List<MediaItem>>>,
    onMix: (String, List<MediaItem>) -> Unit = { _, _ -> },
    onTopicItem: (String, Int) -> Unit,
    onContinue: (Int) -> Unit,
    yourMoments: List<MediaItem> = emptyList(),
    onMoment: (Int) -> Unit = {},
    clipping: Pair<Int, Int>? = null,
    onClipAll: () -> Unit = {},
    yourClips: List<MediaItem> = emptyList(),
    onClip: (Int) -> Unit = {},
    watchLater: List<MediaItem> = emptyList(),
    onWatchLater: (Int) -> Unit = {},
    rediscover: List<MediaItem> = emptyList(),
    onRediscover: (Int) -> Unit = {},
    typed: String,
    /** What people search for on the sites, starting like [typed]. */
    popular: List<String> = emptyList(),
    followed: List<String>,
    people: List<String> = emptyList(),
    sites: List<Pair<String, String>> = emptyList(),
    onSite: (String) -> Unit = {},
    /** Every feed in the catalog, by category. */
    onCatalog: () -> Unit = {},
    creatorsForYou: List<Pair<String, MediaItem>> = emptyList(),
    oftenWith: List<String> = emptyList(),
    onCreator: (String) -> Unit = {},
    /** Hold a face: follow them. */
    onFollowCreator: (String) -> Unit = {},
    recent: List<String>,
    interests: List<String>,
    onPick: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onLive: () -> Unit = {},
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        // As you type: matching searches you've made, things you like and common tags.
        val t = typed.trim().lowercase()
        if (t.length >= 2) {
            val vocab = remember(recent, interests, followed, people) {
                (recent + followed + people + interests + POPULAR + dev.pfeed.data.settings.SourceCatalog.tubeSections.drop(2) +
                    dev.pfeed.data.settings.SourceCatalog.comicTags.map { it.replace('-', ' ') }).distinctBy { it.lowercase() }
            }
            val mine = (vocab.filter { it.lowercase().startsWith(t) } + vocab.filter { it.lowercase().contains(t) })
                .distinct().filter { it.lowercase() != t }.take(6)
            // Then what people search for on the sites (most searched first).
            val matches = (mine + popular.filter { p -> p.lowercase() != t && mine.none { it.equals(p, true) } }).take(10)
            matches.forEach { q ->
                // What kind of suggestion it is, at a glance: one you searched before, one you follow,
                // or a topic; and the part you've typed in bold.
                val kind = when {
                    recent.any { it.equals(q, true) } -> Icons.Filled.History
                    followed.any { it.equals(q, true) } -> Icons.Filled.Favorite
                    q !in mine -> Icons.AutoMirrored.Filled.TrendingUp
                    else -> Icons.Filled.Search
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.S)).clickable { onPick(q) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(kind, contentDescription = null, tint = if (kind == Icons.Filled.Favorite) Accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 8.dp).size(20.dp))
                    val at = q.lowercase().indexOf(t)
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            if (at < 0) append(q) else {
                                append(q.substring(0, at))
                                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color.White))
                                append(q.substring(at, at + t.length))
                                pop()
                                append(q.substring(at + t.length))
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Filled.NorthWest, contentDescription = null, tint = Color.White.copy(alpha = 0.35f), modifier = Modifier.padding(horizontal = 8.dp).size(18.dp))
                }
            }
            if (matches.isNotEmpty()) Spacer(Modifier.height(12.dp))
        }
        if (t.isEmpty() && topicRows.isNotEmpty()) {
            Hero(topicRows, onTopicItem)
            Spacer(Modifier.height(22.dp))
        }
        if (t.isEmpty() && continueWatching.isNotEmpty()) {
            SectionTitle("Continue")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(continueWatching.size, key = { continueWatching[it].key }) { i -> ContinueCard(continueWatching[i]) { onContinue(i) } }
            }
            Spacer(Modifier.height(20.dp))
        }
        // Your mixes: two of your interests woven together, as playlists you can start in one tap.
        val mixes = remember(topicRows) {
            val rows = topicRows.filter { it.second.size >= 4 && it.first != LIVE_ROW }
            val pairs = listOf(0 to 1, 2 to 3, 0 to 2, 1 to 3).filter { (a, b) -> a < rows.size && b < rows.size }.take(3)
            pairs.map { (a, b) ->
                val first = rows[a].second; val second = rows[b].second
                val woven = (0 until maxOf(first.size, second.size)).flatMap { i -> listOfNotNull(first.getOrNull(i), second.getOrNull(i)) }
                    .distinctBy { it.key }
                "${rows[a].first} + ${rows[b].first}" to woven
            }
        }
        // Watch later: what you meant to come back to.
        if (t.isEmpty() && watchLater.isNotEmpty()) {
            SectionTitle("Watch later")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(watchLater.size, key = { "later:" + watchLater[it].key }) { i -> TopicTile(watchLater[i]) { onWatchLater(i) } }
            }
            Spacer(Modifier.height(20.dp))
        }
        // Your moments: the bits you marked, one tap from playing again.
        if (t.isEmpty() && yourMoments.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Your moments", Modifier.weight(1f))
                // Each moment as a clip kept on the phone (Saved → Clips).
                TextButton(onClick = onClipAll, enabled = clipping == null) {
                    Text(clipping?.let { (d, n) -> "Clipping $d of $n…" } ?: "Clip them all + reel")
                }
            }
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(yourMoments.size, key = { "moment:" + yourMoments[it].key }) { i ->
                    ContinueCard(yourMoments[i], momentMs = remember(yourMoments[i].key) { dev.pfeed.player.Moments.of(yourMoments[i].key).firstOrNull() }) { onMoment(i) }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        // From your Saved: things you kept and haven't been back to in a while.
        if (t.isEmpty() && rediscover.size >= 3) {
            SectionTitle("From your Saved, a while back")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rediscover.size, key = { "re:" + rediscover[it].key }) { i -> TopicTile(rediscover[i]) { onRediscover(i) } }
            }
            Spacer(Modifier.height(20.dp))
        }
        // Your clips: the bits you cut, kept on the phone.
        if (t.isEmpty() && yourClips.isNotEmpty()) {
            SectionTitle("Your clips")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(yourClips.size, key = { "clip:" + yourClips[it].key }) { i -> TopicTile(yourClips[i]) { onClip(i) } }
            }
            Spacer(Modifier.height(20.dp))
        }
        // Every feed in the catalog, by category.
        if (t.isEmpty()) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(dev.pfeed.ui.theme.Radius.M))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                    .clickable(onClick = onCatalog).padding(horizontal = 16.dp, vertical = 14.dp)
                    .then(androidx.compose.ui.Modifier.testTag("open_catalog")),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("All feeds", style = MaterialTheme.typography.titleMedium)
                    Text("Every working feed, by category, or search them", style = MaterialTheme.typography.bodySmall, color = dev.pfeed.ui.theme.TextMid)
                }
                Icon(androidx.compose.material.icons.Icons.Filled.ChevronRight, contentDescription = null)
            }
            Spacer(Modifier.height(20.dp))
        }
        // The sites themselves: each one's own newest videos, the ones you watch most first.
        var allSites by remember { mutableStateOf(false) }
        if (t.isEmpty() && sites.size >= 3) {
            SectionTitle("Browse a site")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sites.size, key = { "site:" + sites[it].first }) { i ->
                    Text(
                        sites[i].second,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .clickable { onSite(sites[i].first) }.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
                // Every site, A to Z.
                item(key = "site:all") {
                    Text(
                        "All ${dev.pfeed.source.tube.TubeSite.ACTIVE.size} →",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
                            .clickable { allSites = true }.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            if (allSites) ModalBottomSheet(onDismissRequest = { allSites = false }) {
                val all = remember { dev.pfeed.source.tube.TubeSite.ACTIVE.sortedBy { it.label.lowercase() } }
                androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding()) {
                    items(all.size, key = { all[it].host }) { i ->
                        Text(
                            all[i].label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth().clickable { allSites = false; onSite(all[i].host) }.padding(horizontal = 24.dp, vertical = 14.dp),
                        )
                    }
                }
            }
        }
        // Creators for you: people whose posts you keep staying for, not followed yet.
        if (t.isEmpty() && creatorsForYou.size >= 3) {
            SectionTitle("Creators for you")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(creatorsForYou.size, key = { "creator:" + creatorsForYou[it].first }) { i ->
                    val (name, item) = creatorsForYou[i]
                    Column(
                        Modifier.width(76.dp).clip(RoundedCornerShape(Radius.M)).combinedClickable(onClick = { onCreator(name) }, onLongClick = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onFollowCreator(name) }),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.size(64.dp).clip(androidx.compose.foundation.shape.CircleShape).border(2.dp, dev.pfeed.ui.theme.BrandGradient, androidx.compose.foundation.shape.CircleShape).padding(3.dp).clip(androidx.compose.foundation.shape.CircleShape)) {
                            dev.pfeed.ui.common.InitialAvatar(name, size = 64.dp)
                            coil.compose.AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        // People often with the ones you watch: new faces, one step from yours.
        if (t.isEmpty() && oftenWith.size >= 3) {
            SectionTitle("Often with people you watch")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(oftenWith.size, key = { "with:" + oftenWith[it] }) { i ->
                    val name = oftenWith[i]
                    Column(
                        Modifier.width(76.dp).clip(RoundedCornerShape(Radius.M)).combinedClickable(onClick = { onCreator(name) }, onLongClick = { haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onFollowCreator(name) }),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        dev.pfeed.ui.common.InitialAvatar(name, size = 64.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        if (t.isEmpty() && mixes.isNotEmpty()) {
            SectionTitle("Your mixes")
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(mixes.size, key = { mixes[it].first }) { i ->
                    val (name, list) = mixes[i]
                    MixCard(i + 1, name, list) { onMix(name, list) }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        if (t.isEmpty()) topicRows.forEach { (topic, items) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (topic == LIVE_ROW) {
                    Box(Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFFFF3B4E)))
                    Spacer(Modifier.width(8.dp))
                }
                SectionTitle(topic.replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
                TextButton(onClick = {
                    when {
                        topic == LIVE_ROW -> onLive()
                        topic.startsWith("Because you liked") || topic == COWATCHED_ROW || topic == TOP_ROW || topic == PEOPLE_ROW || topic == PHOTO_ROW -> onTopicItem(topic, 0)
                        else -> onPick(topic)
                    }
                }) { Text(if (topic.startsWith("Because you liked") || topic == COWATCHED_ROW || topic == TOP_ROW || topic == PEOPLE_ROW || topic == PHOTO_ROW) "Play" else "See all") }
            }
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items.size, key = { items[it].key }) { i -> TopicTile(items[i]) { onTopicItem(topic, i) } }
            }
            Spacer(Modifier.height(18.dp))
        }
        if (recent.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Recent", Modifier.weight(1f))
                TextButton(onClick = onClearRecent) { Text("Clear") }
            }
            recent.forEach { q ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.S)).clickable { onPick(q) }.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 8.dp))
                    Text(q, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    IconButton(onClick = { onRemoveRecent(q) }) {
                        Icon(Icons.Filled.Close, "Remove", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (interests.isNotEmpty()) {
            SectionTitle("Based on what you like")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                interests.forEach { q -> TopicChip(q, highlighted = true) { onPick(q) } }
            }
            Spacer(Modifier.height(16.dp))
        }
        // Surprise me: somewhere you haven't been. A random topic that isn't one of yours yet.
        SurpriseCard {
            val mine = interests.map { it.lowercase() }.toSet()
            val pool = (dev.pfeed.data.settings.SourceCatalog.redgifsCategories + POPULAR).map { it.lowercase() }.distinct().filter { it !in mine }
            pool.randomOrNull()?.let(onPick)
        }
        Text(
            "Tip: + needs both, - leaves out. Try “pov + redhead -toys”",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.45f),
            modifier = Modifier.padding(top = 10.dp).clickable { onPick("pov + redhead -toys") },
        )
        Spacer(Modifier.height(18.dp))
        SectionTitle("Popular")
        // Browse cards, two by two, each in a colour of its own (the same colour every time).
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            POPULAR.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { q -> BrowseCard(q, Modifier.weight(1f)) { onPick(q) } }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** A wide card with a die on it: a random topic you haven't explored. */
@Composable
private fun SurpriseCard(onClick: () -> Unit) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val spin = remember { androidx.compose.animation.core.Animatable(0f) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.L))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFF7C3AED), Color(0xFFDB2777))))
            .clickable {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                scope.launch {
                    spin.animateTo(spin.value + 360f, androidx.compose.animation.core.tween(420))
                    onClick()
                }
            }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.Casino,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(34.dp).graphicsLayer { rotationZ = spin.value },
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Surprise me", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold, color = Color.White)
            Text("Something you haven't explored yet", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
    }
}

private val BROWSE_HUES = listOf(338f, 352f, 12f, 24f, 290f, 268f, 248f, 205f, 318f, 190f)

/** A mix: a big card with three of its posts fanned out, its name, and how many it holds. */
/**
 * The top of Search: one big card per thing you like, playing silently, sliding to the next on
 * its own every few seconds. Tap to watch it among the rest of that topic.
 */
@Composable
private fun Hero(topicRows: List<Pair<String, List<MediaItem>>>, onTopicItem: (String, Int) -> Unit) {
    val picks = remember(topicRows) {
        topicRows.take(HERO_MAX).mapNotNull { (topic, items) ->
            val i = items.indexOfFirst { it.type == MediaType.VIDEO || it.type == MediaType.GIF }.takeIf { it >= 0 } ?: 0
            items.getOrNull(i)?.let { Triple(topic, i, it) }
        }
    }
    if (picks.isEmpty()) return
    val pager = androidx.compose.foundation.pager.rememberPagerState { picks.size }
    // Moves on by itself, unless you're holding or swiping it.
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(pager, picks.size, dragged) {
        if (dragged || picks.size < 2) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(HERO_DWELL_MS)
            pager.animateScrollToPage((pager.currentPage + 1) % picks.size, animationSpec = androidx.compose.animation.core.tween(650))
        }
    }
    val live = dev.pfeed.ui.common.LocalLivePreview.current
    Column {
        androidx.compose.foundation.pager.HorizontalPager(
            state = pager,
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val (topic, index, item) = picks[page]
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(RoundedCornerShape(Radius.L))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onTopicItem(topic, index) },
            ) {
                coil.compose.AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (live != null && page == pager.settledPage) live(item)
                dev.pfeed.ui.common.MediaMask()
                Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.75f))))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        topic.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    val by = Display.creator(item)?.let { "@$it" } ?: Display.source(item, item.sourceId)
                    Text(by, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
                }
                Row(
                    Modifier.align(Alignment.BottomEnd).padding(14.dp).clip(RoundedCornerShape(50)).background(dev.pfeed.ui.theme.BrandGradient)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Watch", style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color.White)
                }
            }
        }
        // Where you are: a dash for the current card, dots for the rest.
        if (picks.size > 1) Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(picks.size) { i ->
                val on = i == pager.currentPage
                val w by androidx.compose.animation.core.animateDpAsState(if (on) 18.dp else 6.dp, label = "heroDot")
                Box(
                    Modifier.padding(horizontal = 3.dp).height(6.dp).width(w).clip(RoundedCornerShape(50))
                        .background(if (on) Accent else Color.White.copy(alpha = 0.25f)),
                )
            }
        }
    }
}

private const val HERO_MAX = 6
private const val HERO_DWELL_MS = 6_500L

@Composable
private fun MixCard(number: Int, name: String, items: List<MediaItem>, onClick: () -> Unit) {
    val hue = remember(name) { BROWSE_HUES[(name.hashCode() and 0x7fffffff) % BROWSE_HUES.size] }
    Box(
        Modifier
            .width(168.dp)
            .height(214.dp)
            .clip(RoundedCornerShape(Radius.L))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color.hsl(hue, 0.6f, 0.42f), Color.hsl((hue + 40f) % 360f, 0.65f, 0.16f))))
            .clickable(onClick = onClick),
    ) {
        // Three covers, fanned like a hand of cards.
        items.take(3).forEachIndexed { i, item ->
            val angle = listOf(-9f, 0f, 9f)[i]
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
                    .graphicsLayer { rotationZ = angle; translationX = (i - 1) * 26.dp.toPx(); translationY = if (i == 1) 0f else 8.dp.toPx() }
                    .width(80.dp)
                    .height(108.dp)
                    .clip(RoundedCornerShape(Radius.S))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                coil.compose.AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().then(if (dev.pfeed.ui.common.LocalBlurPreviews.current) Modifier.blur(16.dp) else Modifier),
                )
                dev.pfeed.ui.common.MediaMask()
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("Mix $number", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
            Text(name, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text("${items.size} posts", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(12.dp).size(38.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(24.dp)) }
    }
}

/** A topic to browse, as a colour card with its name. */
@Composable
private fun BrowseCard(topic: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Hues picked to sit well beside the app's pink and orange (no swampy greens).
    val hue = remember(topic) { BROWSE_HUES[(topic.hashCode() and 0x7fffffff) % BROWSE_HUES.size] }
    Box(
        modifier
            .height(62.dp)
            .clip(RoundedCornerShape(Radius.M))
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(Color.hsl(hue, 0.55f, 0.36f), Color.hsl((hue + 35f) % 360f, 0.6f, 0.2f)),
                ),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            topic,
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

/** A post in a topic row: its picture, how long, and where it's from. */
@Composable
private fun TopicTile(item: MediaItem, onClick: () -> Unit) {
    Box(Modifier.width(112.dp).aspectRatio(3f / 4f).clip(RoundedCornerShape(Radius.S)).background(MaterialTheme.colorScheme.surfaceContainerHigh).clickable(onClick = onClick)) {
        coil.compose.AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = item.title,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize().then(if (dev.pfeed.ui.common.LocalBlurPreviews.current) Modifier.blur(24.dp) else Modifier),
        )
        dev.pfeed.ui.common.MediaMask()
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.4f).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))))
        // Same quiet line as the result grid: where it's from, then how long.
        Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(Display.source(item, ""), color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            item.durationSec?.let { Text(dev.pfeed.ui.common.formatDuration(it), color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
        }
    }
}

/** A video you left partway: its picture with how far you got, and how much is left. */
@Composable
private fun ContinueCard(item: MediaItem, momentMs: Long? = null, onClick: () -> Unit) {
    // A video: time watched of its length. A comic: the page you're on of its pages. A moment: where it is.
    val page = remember(item.key) { if (item.isGallery && momentMs == null) dev.pfeed.player.ComicPages.get(item.key) else null }
    val resume = remember(item.key) { dev.pfeed.player.ResumePoints.get(item.key) ?: 0L }
    val at = if (page != null) page + 1L else momentMs ?: resume
    val total = if (page != null) item.pages.size.toLong() else (item.durationSec ?: 0) * 1000L
    Column(Modifier.width(176.dp).clip(RoundedCornerShape(Radius.M)).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(RoundedCornerShape(Radius.M)).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
            coil.compose.AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(if (dev.pfeed.ui.common.LocalBlurPreviews.current) Modifier.blur(24.dp) else Modifier),
            )
            dev.pfeed.ui.common.MediaMask()
            Box(Modifier.align(Alignment.Center).size(38.dp).background(Color.Black.copy(alpha = 0.5f), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                Icon(if (page != null) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            if (total > 0) {
                Text(
                    when {
                        page != null -> "Page ${page + 1} of ${item.pages.size}"
                        momentMs != null -> "at " + dev.pfeed.ui.common.formatDuration((momentMs / 1000).toInt())
                        else -> dev.pfeed.ui.common.formatDuration(((total - at) / 1000).toInt().coerceAtLeast(0)) + " left"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(Radius.XS)).padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.25f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth((at.toFloat() / total).coerceIn(0.02f, 1f)).background(dev.pfeed.ui.theme.BrandGradient))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(item.title ?: Display.source(item, ""), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = Color.White.copy(alpha = 0.9f))
    }
}

/** A filled pill (no outline): reads as a tappable topic, the way current apps draw them. Your own interests are tinted. */
@Composable
private fun TopicChip(text: String, highlighted: Boolean = false, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (highlighted) Color.White else Color.White.copy(alpha = 0.88f),
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlighted) Accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    )
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(vertical = 10.dp),
    )
}

@Composable
private fun ResultsPane(
    ui: SearchUi,
    visible: List<MediaItem>,
    filtered: Boolean,
    watched: Set<String> = emptySet(),
    onLongPress: ((MediaItem) -> Unit)? = null,
    onOpen: (Int) -> Unit,
    onResetFilters: () -> Unit,
    onSearch: (String) -> Unit = {},
    followedCreators: Set<String> = emptySet(),
    onFollowPerson: (String) -> Unit = {},
    onOpenPerson: (String) -> Unit = {},
    followedSearches: Set<String> = emptySet(),
    onFollowSearch: (String) -> Unit = {},
    onFeeds: (String) -> Unit = {},
) {
    Column(Modifier.fillMaxSize()) {
        // Searched a person: who it is, how many of the results name her, follow in one tap.
        val person = remember(ui.searched, ui.results.size / 20) { ui.searched?.let { personFor(it, ui.results) } }
        if (person != null) {
            val (name, count) = person
            val on = dev.pfeed.domain.filter.Blocklist.normalize(name) in followedCreators
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(Radius.M))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)).clickable { onOpenPerson(name) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dev.pfeed.ui.common.InitialAvatar(name, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("Named in $count of these · every site", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                if (on) androidx.compose.material3.OutlinedButton(onClick = { onFollowPerson(name) }) { Text("Following") }
                else dev.pfeed.ui.common.BrandButton("Follow", onClick = { onFollowPerson(name) }, compact = true)
            }
            // Who she's most often in videos with: one tap finds the videos with both of them.
            val costars = remember(name, ui.results.size / 20) { dev.pfeed.domain.reco.CoStars.with(name) }
            if (costars.isNotEmpty()) androidx.compose.foundation.lazy.LazyRow(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item { Text("Often with", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), modifier = Modifier.padding(end = 4.dp)) }
                for (p in costars) item(key = "with:$p") {
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .clickable { onSearch("$name + ${p.lowercase()}") }.padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dev.pfeed.ui.common.InitialAvatar(p, size = 22.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(p, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            // What she's in most here: one tap narrows to her in that.
            val hers = remember(name, ui.results.size / 20) { personTags(name, ui.results) }
            if (hers.isNotEmpty()) androidx.compose.foundation.lazy.LazyRow(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item { Text("Her most", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), modifier = Modifier.padding(end = 4.dp)) }
                for (t in hers) item(key = "her:$t") {
                    Text(
                        t,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .clickable { onSearch("$name + $t") }.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
        // Whole feeds for the same words, from the catalog.
        val searched = ui.searched
        if (ui.feeds > 0 && searched != null) {
            Row(
                Modifier.fillMaxWidth().clickable { onFeeds(searched) }.padding(horizontal = 16.dp, vertical = 10.dp)
                    .then(Modifier.testTag("search_feeds_row")),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${if (ui.feeds >= 1000) "1,000+" else java.text.NumberFormat.getIntegerInstance().format(ui.feeds)} feeds for \"$searched\"",
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Accent, modifier = Modifier.weight(1f),
                )
                Text("Browse", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        ui.widenedTo?.let { wider ->
            Text(
                "Few results, so this includes results for \"$wider\" too",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        ui.didYouMean?.let { name ->
            Row(
                Modifier.fillMaxWidth().clickable { onSearch(name) }.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Did you mean ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Accent)
                Text("?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
        }
        if (ui.alsoTry.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item { Text("Also try", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), modifier = Modifier.padding(end = 4.dp)) }
                for (t in ui.alsoTry) item(key = t) {
                    Text(
                        t,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .clickable { onSearch(t) }.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
        // How many sites have answered, filling in the brand gradient as they do.
        if (ui.loading) {
            val answered by androidx.compose.animation.core.animateFloatAsState(
                if (ui.total > 0) 1f - ui.pending.toFloat() / ui.total else 0f,
                label = "searchProgress",
            )
            Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.08f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(answered.coerceIn(0.04f, 1f)).background(dev.pfeed.ui.theme.BrandGradient))
            }
        }
        if (visible.isNotEmpty()) {
            // Wraps at large text sizes: the buttons go to their own line instead of being cut off.
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            FlowRow(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    // The bar above shows the search still going; this stays one short line beside the buttons.
                    if (ui.loading && ui.pending > 0) "${visible.size} so far" else "${visible.size} results",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                // Follow the search itself (not a person): what it finds comes to Following.
                val asked = ui.searched?.let(dev.pfeed.domain.filter.Blocklist::normalize)
                if (asked != null && person == null && asked.length >= 2 && !asked.startsWith(dev.pfeed.source.tube.TubeAdapter.SITE_PREFIX) && Combo.parse(asked).isPlain) {
                    val on = asked in followedSearches
                    // Searched again: you keep coming back to it, so following it is offered in colour.
                    if (!on && ui.again) dev.pfeed.ui.common.BrandButton("Follow search", onClick = { onFollowSearch(asked) }, compact = true)
                    else androidx.compose.material3.TextButton(onClick = { onFollowSearch(asked) }) {
                        Text(if (on) "Following" else "Follow search", fontWeight = if (on) FontWeight.Normal else FontWeight.Bold)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                dev.pfeed.ui.common.BrandButton("Play all", onClick = { onOpen(0) }, icon = Icons.Filled.PlayArrow, compact = true)
            }
        }
        Box(Modifier.fillMaxSize()) {
            when {
                // Results come from every site at once: each tile says which.
                visible.isNotEmpty() -> MediaGrid(visible, onOpen = onOpen, label = { Display.source(it, it.sourceId) }, seen = { it.key in watched }, onLongPress = onLongPress)
                ui.loading -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    dev.pfeed.ui.common.BrandSpinner(size = 40.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("Searching every source…", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
                else -> Column(
                    Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.SearchOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (filtered) "Nothing matches these filters" else "No results for “${ui.searched}”",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (filtered) "${ui.results.size} results are hidden by your filters."
                        else "Try a single word, or a different spelling.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                    )
                    if (filtered) {
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = onResetFilters) { Text("Clear filters") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltersSheet(
    filters: SearchFilters,
    sources: List<Pair<String, String>>,
    onToggleSource: (String) -> Unit,
    sites: List<Pair<String, String>> = emptyList(),
    onToggleSite: (String) -> Unit = {},
    onHideWatched: (Boolean) -> Unit = {},
    onHdOnly: (Boolean) -> Unit = {},
    onDuration: (DurationFilter) -> Unit,
    onSort: (SortOrder) -> Unit,
    onReset: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Filters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (filters.sheetCount > 0) TextButton(onClick = onReset) { Text("Reset") }
        }
        SectionTitle("Order")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortOrder.entries.forEach { o ->
                FilterChip(
                    selected = filters.sort == o, onClick = { onSort(o) }, label = { Text(o.label) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Hide what I've watched", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(checked = filters.hideWatched, onCheckedChange = onHideWatched)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("HD only", style = MaterialTheme.typography.bodyLarge)
                Text("Videos their site lists as HD or 4K", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            androidx.compose.material3.Switch(checked = filters.hdOnly, onCheckedChange = onHdOnly)
        }
        SectionTitle("Length")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DurationFilter.entries.forEach { d ->
                FilterChip(
                    selected = filters.duration == d, onClick = { onDuration(d) }, label = { Text(d.label) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White),
                )
            }
        }
        SectionTitle("Sources")
        Text(
            if (filters.sources.isEmpty()) "Searching all sources. Pick some to search only those." else "Only the selected sources.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sources.forEach { (id, name) ->
                FilterChip(
                    selected = id in filters.sources, onClick = { onToggleSource(id) }, label = { Text(name) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White),
                )
            }
        }
        // Which tube sites, when the results come from several.
        if (sites.size >= 2 || filters.sites.isNotEmpty()) {
            SectionTitle("Tube sites")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                (sites + filters.sites.filter { h -> sites.none { it.first == h } }.map { it to it }).forEach { (host, name) ->
                    FilterChip(
                        selected = host in filters.sites, onClick = { onToggleSite(host) }, label = { Text(name) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White),
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * The person a search is for, if it's a name: when the query is two or three words and at least three
 * results' titles say it, with how many do.
 */
internal fun personFor(query: String, results: List<MediaItem>): Pair<String, Int>? {
    // A plain search only (not "name + tag"), and only a name of two or three words can be a person.
    val combo = Combo.parse(query)
    if (!combo.isPlain) return null
    val q = dev.pfeed.domain.reco.Mentions.personName(combo.ask) ?: return null
    if (q.count { it == ' ' } > 2) return null
    var count = 0
    var shown: String? = null
    for (item in results) {
        if (!names(item, q)) continue
        count++
        if (shown == null) shown = dev.pfeed.domain.reco.Mentions.inTitle(item).firstOrNull { it.lowercase() == q }
    }
    if (count < 3) return null
    // As the titles write it; else the query in title case.
    return (shown ?: q.split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }) to count
}

/** Does [item] name the person [q] (as from Mentions.personName): in its title, or among the performers its site credits? */
private fun names(item: MediaItem, q: String): Boolean =
    dev.pfeed.domain.reco.Mentions.padded(item.title).contains(" $q ") ||
        item.extras[dev.pfeed.domain.reco.Mentions.PERFORMERS]?.split(',')?.any { dev.pfeed.domain.reco.Mentions.personName(it) == q } == true

/**
 * The tags most common among the results that name [name], most first (up to [max], each on at
 * least two of them): what she's in most, to narrow her search by.
 */
internal fun personTags(name: String, results: List<MediaItem>, max: Int = 6): List<String> {
    val q = dev.pfeed.domain.reco.Mentions.personName(name) ?: return emptyList()
    val own = q.split(' ').toSet()
    return results.asSequence().filter { names(it, q) }
        .flatMap { item -> item.tags.map { it.lowercase().replace('_', ' ').trim() }.distinct() }
        .filter { t -> t.length > 2 && t !in PERSON_TAG_NOISE && t.split(' ').none { it in own } }
        .groupingBy { it }.eachCount().entries.filter { it.value >= 2 }
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).take(max).map { it.key }
}

private val PERSON_TAG_NOISE = setOf("hd", "hd porn", "pornstar", "pornstars", "porn", "sex", "xxx", "babe", "in english", "4k", "full hd", "high definition", "straight", "female", "exclusive", "verified")

/** Discover's row of people live right now. */
private const val LIVE_ROW = "Live now"
private const val COWATCHED_ROW = "Watched with your favourites"
/** Discover's row of the sites' own top-rated videos. */
private const val TOP_ROW = "Top on the sites"
/** How many sites' top lists that row draws from. */
private const val TOP_ROW_SITES = 8
/** Discover's row of new videos with the performers you watch most. */
private const val PEOPLE_ROW = "New with people you watch"
private const val PEOPLE_ROW_NAMES = 3
/** Discover's row of the newest photo sets. */
private const val PHOTO_ROW = "New photo sets"
/** Not watched for this long: a saved post comes back round on Discover. */
/** Named in this many videos you watched: suggested on Discover's "Creators for you". */
private const val PERFORMER_FOR_YOU_MIN = 3
/** Performers from your history offered as you type. */
private const val PEOPLE_TYPEAHEAD = 60
/** Discover's "Often with people you watch": from this many of yours, this many new faces. */
private const val OFTEN_WITH_SEEDS = 8
/** Fewer results than this for a name: look for a name like it ("did you mean"). */
private const val DID_YOU_MEAN_BELOW = 12
/** A pause in typing this long before the sites' suggestions are asked for. */
private const val SUGGEST_DEBOUNCE_MS = 250L
/** Discover rows for searches you follow, at most. */
private const val FOLLOWED_SEARCH_ROWS = 3
private const val OFTEN_WITH_ROW = 12
/** Sites offered before you've watched any. */
private val DEFAULT_SITES = listOf("pornhub.com", "xvideos.com", "txxx.com", "eporner.com", "xhamster.com", "hclips.com", "drtuber.com", "tnaflix.com")
private const val REDISCOVER_AFTER_MS = 14L * 86_400_000L
