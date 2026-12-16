package dev.pfeed.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pfeed.ui.common.SettingsIndex
import dev.pfeed.ui.theme.TextLow
import dev.pfeed.ui.theme.TextMid

/** One match for a settings search: the row's title, what it says, and the section it's in. */
internal data class SettingHit(val title: String, val subtitle: String?, val section: String?)

/**
 * Rows whose title or description contain every word typed, best first: titles that start with the
 * query, then titles containing it, then descriptions. Duplicates by title are dropped.
 */
internal fun searchSettings(rows: Collection<SettingsIndex.Row>, query: String, sectionOf: (SettingsIndex.Row) -> String?, limit: Int = 8): List<SettingHit> =
    rankSettings(rows, query, { it.title }, { it.subtitle }, limit).map { SettingHit(it.title, it.subtitle, sectionOf(it)) }

/** The ranking behind [searchSettings], on anything with a title and a description. */
internal fun <T> rankSettings(rows: Collection<T>, query: String, title: (T) -> String, subtitle: (T) -> String?, limit: Int = 8): List<T> {
    val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return rows.asSequence()
        .filter { r -> val text = (title(r) + " " + subtitle(r).orEmpty()).lowercase(); words.all { it in text } }
        .sortedBy { r ->
            val t = title(r).lowercase()
            when {
                t.startsWith(words.first()) -> 0
                words.all { it in t } -> 1
                else -> 2
            }
        }
        .distinctBy(title)
        .take(limit)
        .toList()
}

/** The search field that takes the section chips' place while searching. */
@Composable
internal fun SettingsSearchField(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        placeholder = { Text("Search settings") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = { IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close search") } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp).focusRequester(focus),
    )
}

/** The matches, on a card over the page; tapping one jumps to it. */
@Composable
internal fun SettingsSearchResults(hits: List<SettingHit>, query: String, onPick: (SettingHit) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.large)
            .padding(vertical = 4.dp),
    ) {
        if (hits.isEmpty()) {
            Text(
                "No setting matches “${query.trim()}”",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMid,
                modifier = Modifier.padding(16.dp),
            )
        }
        hits.forEach { h ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { onPick(h) }.padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(h.title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    h.subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextMid, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
                h.section?.let {
                    Spacer(Modifier.width(12.dp))
                    Text(it, style = MaterialTheme.typography.labelMedium, color = TextLow, maxLines = 1)
                }
            }
        }
    }
}
