package dev.pfeed.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.pfeed.data.catalog.CatalogCategoryEntity
import dev.pfeed.data.catalog.CatalogRepository
import dev.pfeed.data.catalog.CatalogRow
import dev.pfeed.data.catalog.FeedPref
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Browse: category → subcategory → feeds, or search across every feed. Everything comes a page at a
 * time from the catalog database; nothing loads the whole catalog.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repo: CatalogRepository,
    savedState: androidx.lifecycle.SavedStateHandle,
) : ViewModel() {
    /** Opened from Search's "feeds for …" row: start on that search. */
    private val startQuery: String? = savedState.get<String>("q")?.takeIf { it.isNotBlank() }

    enum class Sort(val label: String) { POPULAR("Popular"), FRESH("Fresh"), RELIABLE("Reliable") }

    val sync: StateFlow<CatalogRepository.Sync> = repo.sync

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count

    /** Where you are: null top level, "kink" a top category, "kink/bdsm" a subcategory. */
    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _sort = MutableStateFlow(Sort.POPULAR)
    val sort: StateFlow<Sort> = _sort

    val tops: StateFlow<List<CatalogCategoryEntity>> = repo.generation
        .flatMapLatest { runCatching { repo.dao().tops() }.getOrElse { flowOf(emptyList()) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subs: StateFlow<List<CatalogCategoryEntity>> = _category
        .flatMapLatest { c ->
            val top = c?.substringBefore('/')
            if (top == null) flowOf(emptyList()) else runCatching { repo.dao().subs(top) }.getOrElse { flowOf(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Feeds you follow, at the top of Browse. */
    val followed: StateFlow<List<dev.pfeed.data.catalog.CatalogFeedEntity>> = repo.generation
        .flatMapLatest { runCatching { repo.dao().followed() }.getOrElse { flowOf(emptyList()) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _rows = MutableStateFlow<List<CatalogRow>>(emptyList())
    val rows: StateFlow<List<CatalogRow>> = _rows

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    /** How long the last page took (ms), for the emulator's speed check. */
    @Volatile var lastQueryMs: Long = 0
        private set

    private var end = false
    /** The current search's ranked first results (see loadMore), and whether more lie beyond them. */
    private var searchPool: List<CatalogRow> = emptyList()
    private var searchPoolFull = false
    private var job: Job? = null

    init {
        startQuery?.let { setQuery(it) }
        viewModelScope.launch {
            repo.generation.collect {
                _count.value = repo.feedCount()
                reload()
            }
        }
    }

    fun open(category: String?) {
        _category.value = category
        reload()
    }

    fun setSort(s: Sort) {
        _sort.value = s
        reload()
    }

    fun setQuery(q: String) {
        _query.value = q
        job?.cancel()
        job = viewModelScope.launch {
            delay(180) // typing
            reset()
            loadMore()
        }
    }

    fun retryDownload() {
        viewModelScope.launch(Dispatchers.IO) { repo.downloadFull() }
    }

    private fun reload() {
        job?.cancel()
        job = viewModelScope.launch {
            reset()
            loadMore()
        }
    }

    private fun reset() {
        _rows.value = emptyList()
        end = false
    }

    /** The next page of the current list (category or search). */
    fun loadMore() {
        if (end || _loading.value) return
        val q = _query.value.trim()
        val cat = _category.value
        if (q.isEmpty() && cat == null) return
        _loading.value = true
        viewModelScope.launch {
            val offset = _rows.value.size
            val started = System.nanoTime()
            val page = withContext(Dispatchers.IO) {
                runCatching {
                    val dao = repo.dao()
                    if (q.isNotEmpty()) {
                        val scope = dev.pfeed.domain.filter.HardRules.queryScope(q)
                        val match = ftsQuery(q)
                        if (match == null || scope == dev.pfeed.domain.filter.HardRules.Scope.NONE) return@runCatching emptyList()
                        // The first page comes at once: the first matches in catalog order, ranked by how
                        // well each name answers the search. A wider pool is then ranked the same way in the
                        // background (rankPool) and replaces the first page if you haven't scrolled yet;
                        // a query with few matches can take a second to collect, so nothing waits on it.
                        val found = when {
                            offset == 0 -> { searchPool = emptyList(); rank(dao.search(match, PAGE, 0), q) }
                            offset < searchPool.size -> searchPool.subList(offset, minOf(searchPool.size, offset + PAGE)).let { p ->
                                if (p.size < PAGE && searchPoolFull) p + dao.search(match, PAGE - p.size, searchPool.size) else p
                            }
                            searchPool.isNotEmpty() && !searchPoolFull -> emptyList()
                            else -> dao.search(match, PAGE, offset)
                        }
                        // Asked for something blocked only on real-people content: drawn feeds only.
                        if (scope == dev.pfeed.domain.filter.HardRules.Scope.DRAWN_ONLY) found.filterNot { dev.pfeed.domain.filter.HardRules.isRealSource(it.source, it.host) } else found
                    } else when (_sort.value) {
                        Sort.POPULAR -> dao.page(dev.pfeed.data.catalog.CategoryPages.popular(cat!!, PAGE, offset))
                        Sort.FRESH -> dao.page(dev.pfeed.data.catalog.CategoryPages.fresh(cat!!, PAGE, offset))
                        Sort.RELIABLE -> dao.page(dev.pfeed.data.catalog.CategoryPages.reliable(cat!!, PAGE, offset))
                    }
                }.getOrDefault(emptyList())
            }
            lastQueryMs = (System.nanoTime() - started) / 1_000_000
            if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog page ${page.size} rows in $lastQueryMs ms (${if (q.isNotEmpty()) "search" else "category"})")
            if (page.size < PAGE) end = true
            _rows.value = _rows.value + page.filter(::reachable)
            if (q.isNotEmpty() && offset == 0 && page.size == PAGE) rankPool(q)
            _loading.value = false
        }
    }

    /** Feeds from a site that's blocked where you are (and no proxy is set) stay out of sight. */
    private fun reachable(row: CatalogRow): Boolean =
        dev.pfeed.source.net.AppProxy.config.active || !dev.pfeed.source.net.GeoBlock.isBlocked(row.host)

    private fun rank(rows: List<CatalogRow>, q: String): List<CatalogRow> = rows.withIndex()
        .sortedWith(compareBy({ dev.pfeed.domain.catalog.CatalogFeeds.nameTier(it.value.name, q) }, { it.index }))
        .map { it.value }

    /** Ranks the first [RANK_POOL] matches by name and shows the best of them, unless you've moved on. */
    private fun rankPool(q: String) {
        viewModelScope.launch {
            val started = System.nanoTime()
            val pool = withContext(Dispatchers.IO) {
                runCatching {
                    val match = ftsQuery(q) ?: return@runCatching emptyList()
                    val rows = repo.dao().search(match, RANK_POOL, 0)
                    val scope = dev.pfeed.domain.filter.HardRules.queryScope(q)
                    if (scope == dev.pfeed.domain.filter.HardRules.Scope.DRAWN_ONLY) rows.filterNot { dev.pfeed.domain.filter.HardRules.isRealSource(it.source, it.host) } else rows
                }.getOrDefault(emptyList())
            }
            if (dev.pfeed.data.repo.ON_EMULATOR) android.util.Log.i("PFHEALTH", "catalog search pool ${pool.size} rows in ${(System.nanoTime() - started) / 1_000_000} ms")
            // Only while the same search is showing just its first page.
            if (_query.value.trim() != q || _rows.value.size > PAGE || pool.size <= PAGE) return@launch
            val ranked = rank(pool, q)
            searchPool = ranked
            searchPoolFull = pool.size == RANK_POOL
            _rows.value = ranked.filter(::reachable).take(PAGE)
            end = false
        }
    }

    /** Follow, mute or hide a feed (null clears it). */
    fun setFeedPref(row: CatalogRow, pref: FeedPref?) {
        viewModelScope.launch {
            repo.setPref(row.id, pref)
            if (pref == FeedPref.HIDE) _rows.value = _rows.value.filterNot { it.id == row.id }
            else _rows.value = _rows.value.map { if (it.id == row.id) it.copy(pref = pref?.code) else it }
        }
    }

    /** Hide everything from a feed's site (it stays hidden through catalog updates). */
    fun hideSource(row: CatalogRow) {
        viewModelScope.launch {
            repo.setPref(FeedPref.sourceTarget(row.source, row.host), FeedPref.HIDE)
            _rows.value = _rows.value.filterNot { it.source == row.source && it.host == row.host }
        }
    }

    companion object {
        const val PAGE = 60
        /** How many search matches are ranked by name before the first page is shown. */
        const val RANK_POOL = 400

        fun ftsQuery(q: String): String? = dev.pfeed.domain.catalog.CatalogFeeds.ftsQuery(q)
    }
}
