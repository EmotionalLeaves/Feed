package dev.pfeed.ui.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.pfeed.data.catalog.CatalogRepository
import dev.pfeed.data.catalog.CatalogRow
import dev.pfeed.data.catalog.FeedPref
import dev.pfeed.domain.catalog.CatalogFeeds
import dev.pfeed.domain.catalog.Taxonomy
import dev.pfeed.ui.common.EmptyState
import dev.pfeed.ui.common.ScreenHeader
import dev.pfeed.ui.openTag
import dev.pfeed.ui.theme.Accent
import dev.pfeed.ui.theme.Radius
import java.text.NumberFormat

/** Every feed in the catalog: browse category → subcategory → feed, or search them all. */
@Composable
fun CatalogScreen(nav: NavController, vm: CatalogViewModel = hiltViewModel()) {
    val count by vm.count.collectAsStateWithLifecycle()
    val sync by vm.sync.collectAsStateWithLifecycle()
    val category by vm.category.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val sort by vm.sort.collectAsStateWithLifecycle()
    val tops by vm.tops.collectAsStateWithLifecycle()
    val subs by vm.subs.collectAsStateWithLifecycle()
    val rows by vm.rows.collectAsStateWithLifecycle()
    val relaxed by vm.relaxed.collectAsStateWithLifecycle()
    val noMatch by vm.noMatch.collectAsStateWithLifecycle()
    val corrected by vm.corrected.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val followed by vm.followed.collectAsStateWithLifecycle()
    val fmt = remember { NumberFormat.getIntegerInstance() }

    // Back steps up the tree before leaving the screen.
    BackHandler(enabled = category != null || query.isNotEmpty()) {
        when {
            query.isNotEmpty() -> vm.setQuery("")
            category?.contains('/') == true -> vm.open(category!!.substringBefore('/'))
            else -> vm.open(null)
        }
    }

    val title = when {
        query.isNotEmpty() -> "Search feeds"
        category != null -> Taxonomy.byId(category!!)?.name ?: category!!
        else -> "All feeds"
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = title,
            subtitle = if (count > 0) "${fmt.format(count)} working feeds, checked in the last 30 days" else null,
            onBack = { if (category != null || query.isNotEmpty()) { vm.setQuery(""); vm.open(category?.takeIf { it.contains('/') }?.substringBefore('/')) } else nav.popBackStack() },
        )
        SyncBanner(sync, count, onRetry = vm::retryDownload)
        OutlinedTextField(
            value = query,
            onValueChange = vm::setQuery,
            singleLine = true,
            placeholder = { Text("Search every feed") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { vm.setQuery("") }) { Icon(Icons.Filled.Close, contentDescription = "Clear") } },
            shape = RoundedCornerShape(Radius.L),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("catalog_search"),
        )
        if (category != null || query.isNotEmpty()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (query.isEmpty()) CatalogViewModel.Sort.entries.forEach { s -> Chip(s.label, s == sort) { vm.setSort(s) } }
            }
        }
        val listState = rememberLazyListState()
        LaunchedEffect(listState, rows.size) {
            snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
                .collect { last -> if (last >= listState.layoutInfo.totalItemsCount - 12) vm.loadMore() }
        }
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().testTag("catalog_list")) {
            if (query.isEmpty() && category == null) {
                if (count == 0 && sync !is CatalogRepository.Sync.Downloading && sync !is CatalogRepository.Sync.Installing) {
                    item { EmptyState(Icons.Outlined.Explore, "No feeds yet", "The feed catalog downloads the first time you're online.") }
                }
                if (followed.isNotEmpty()) {
                    item { Text("Following", style = MaterialTheme.typography.labelLarge, color = dev.pfeed.ui.theme.TextMid, modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 2.dp)) }
                    items(followed.take(20), key = { "f:" + it.id }) { f ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { nav.openTag(CatalogFeeds.tag(f.id, f.name)) }.padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(f.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(f.host, style = MaterialTheme.typography.bodySmall, color = dev.pfeed.ui.theme.TextMid, maxLines = 1)
                            }
                        }
                    }
                    item { Text("Categories", style = MaterialTheme.typography.labelLarge, color = dev.pfeed.ui.theme.TextMid, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 2.dp)) }
                }
                items(tops.filter { it.feeds > 0 }, key = { it.id }) { c ->
                    CategoryRow(c.name, c.feeds, fmt) { vm.open(c.id) }
                }
            } else if (query.isEmpty() && category != null && !category!!.contains('/')) {
                // A top category: its subcategories first, then all of its feeds.
                item { FlowRow(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    subs.forEach { s -> Chip("${s.name} · ${fmt.format(s.feeds)}", false) { vm.open(s.id) } }
                } }
            }
            if (query.isNotEmpty() && rows.isNotEmpty()) item { SearchUnderstanding(corrected ?: query, relaxed, noMatch, corrected != null) }
            items(rows, key = { it.id }) { row ->
                FeedRow(
                    row = row,
                    fmt = fmt,
                    onOpen = { nav.openTag(CatalogFeeds.tag(row.id, row.name)) },
                    onPref = { vm.setFeedPref(row, it) },
                    onHideSource = { vm.hideSource(row) },
                    onMoreLike = { vm.setQuery(vm.moreLike(row)) },
                )
            }
            if (loading) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { dev.pfeed.ui.common.BrandSpinner(size = 28.dp) } }
            if (!loading && rows.isEmpty() && query.isNotEmpty()) item { EmptyState(Icons.Filled.Search, "No feeds match", "Try a shorter word, or browse the categories.") }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SyncBanner(sync: CatalogRepository.Sync, count: Int, onRetry: () -> Unit) {
    when (sync) {
        is CatalogRepository.Sync.Downloading -> Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
            val pct = if (sync.total > 0) (sync.bytes * 100 / sync.total).toInt() else null
            Text(if (pct != null) "Getting the feed catalog… $pct%" else "Getting the feed catalog…", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            if (sync.total > 0) LinearProgressIndicator(progress = { sync.bytes.toFloat() / sync.total }, modifier = Modifier.fillMaxWidth())
            else LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        is CatalogRepository.Sync.Installing -> Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
            Text("Setting up the feeds…", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        is CatalogRepository.Sync.Failed -> if (count == 0) Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Couldn't get the catalog: ${sync.reason}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Try again") }
        }
        else -> Unit
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (selected) Accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun CategoryRow(name: String, feeds: Int, fmt: NumberFormat, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text("${fmt.format(feeds)} feeds", style = MaterialTheme.typography.bodySmall, color = dev.pfeed.ui.theme.TextMid)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null)
    }
}

@Composable
private fun FeedRow(row: CatalogRow, fmt: NumberFormat, onOpen: () -> Unit, onPref: (FeedPref?) -> Unit, onHideSource: () -> Unit, onMoreLike: () -> Unit = {}) {
    var menu by remember { mutableStateOf(false) }
    val pref = row.pref?.let(FeedPref::of)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(onClick = onOpen).padding(start = 20.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(row.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (pref == FeedPref.FOLLOW) { Spacer(Modifier.width(6.dp)); Icon(Icons.Filled.Bookmark, contentDescription = "Following", tint = Accent, modifier = Modifier.size(16.dp)) }
                if (pref == FeedPref.MUTE) { Spacer(Modifier.width(6.dp)); Icon(Icons.Filled.VolumeOff, contentDescription = "Muted", modifier = Modifier.size(16.dp)) }
            }
            Text(
                listOfNotNull(row.host, kindLabel(row.kind), if (row.siteCount > 0) "${fmt.format(row.siteCount)} posts" else null, freshLabel(row.newest), if (!row.verified) "not checked yet" else null).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = dev.pfeed.ui.theme.TextMid,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Options for ${row.name}") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(if (pref == FeedPref.FOLLOW) "Unfollow" else "Follow") }, onClick = { menu = false; onPref(if (pref == FeedPref.FOLLOW) null else FeedPref.FOLLOW) })
                DropdownMenuItem(text = { Text(if (pref == FeedPref.MUTE) "Unmute" else "Mute (keep out of For You)") }, onClick = { menu = false; onPref(if (pref == FeedPref.MUTE) null else FeedPref.MUTE) })
                DropdownMenuItem(text = { Text("More like this") }, onClick = { menu = false; onMoreLike() })
                DropdownMenuItem(text = { Text("Hide this feed") }, onClick = { menu = false; onPref(FeedPref.HIDE) })
                DropdownMenuItem(text = { Text("Hide everything from ${row.host}") }, onClick = { menu = false; onHideSource() })
            }
        }
    }
}

private fun kindLabel(kind: String): String? = when (kind) {
    "artist" -> "artist"
    "character" -> "character"
    "franchise" -> "series"
    "performer" -> "performer"
    "channel" -> "channel"
    "community" -> "community"
    else -> null
}

private fun freshLabel(newest: Long): String? {
    if (newest <= 0) return null
    val days = (System.currentTimeMillis() / 1000 - newest) / 86_400
    return when {
        days < 1 -> "new today"
        days < 2 -> "new yesterday"
        days < 30 -> "new ${days}d ago"
        else -> null
    }
}


/**
 * What the search was taken to mean (slang and typos expanded), and whether the list had to loosen
 * it: one quiet line above the results.
 */
@Composable
private fun SearchUnderstanding(query: String, relaxed: Boolean, noMatch: Boolean, corrected: Boolean) {
    val plan = remember(query) { dev.pfeed.domain.search.QueryPlan.of(query) }
    val also = remember(plan) {
        plan.concepts.flatMap { c -> c.alternatives.drop(1).take(if (c.corrected) 1 else 3) }.filter { it.any(Char::isLetterOrDigit) }.distinct().take(6)
    }
    val lead = if (corrected) "Showing results for \"$query\". " else ""
    val text = lead + when {
        noMatch -> "Nothing in the catalog has those words. The most popular feeds:"
        relaxed && also.isNotEmpty() -> "No feed has all of it, so close matches are included. Also looking for: ${also.joinToString(", ")}"
        relaxed -> "No feed has all of it, so close matches are included."
        also.isNotEmpty() -> "Also looking for: ${also.joinToString(", ")}"
        else -> if (corrected) "" else return
    }
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
    )
}
