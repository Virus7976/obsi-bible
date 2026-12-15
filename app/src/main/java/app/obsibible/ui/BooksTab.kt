package app.obsibible.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.obsi.core.ui.SearchField
import app.obsibible.bible.Book
import app.obsibible.bible.Books
import app.obsibible.bible.Ref
import app.obsibible.bible.Testament

/** Every book of the Bible. Tap a book to see its chapters, tap a chapter to read it. */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun BooksTab(openRef: (Ref) -> Unit) {
    val app = LocalApp.current
    val s by app.prefs.state.collectAsState()
    val here = Ref.fromKey(s.lastRef)
    var q by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf(here?.book ?: "") }
    val scheme = MaterialTheme.colorScheme
    val shown = remember(q) {
        val t = q.trim().lowercase()
        if (t.isEmpty()) Books.all
        else Books.all.filter { b -> b.name.lowercase().contains(t) || b.name.lowercase().replace(" ", "").contains(t.replace(" ", "")) || b.aliases.any { it.startsWith(t) } || b.id.lowercase() == t }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text("Bible", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp))
        SearchField(q, { q = it }, "Find a book")
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 120.dp)) {
            for (t in Testament.entries) {
                val books = shown.filter { it.testament == t }
                if (books.isEmpty()) continue
                stickyHeader(key = t.name) {
                    Text(if (t == Testament.Old) "Old Testament" else "New Testament",
                        style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().background(scheme.background).padding(start = 20.dp, top = 14.dp, bottom = 6.dp))
                }
                items(books, key = { it.id }) { b ->
                    val expanded = open == b.id || (q.isNotBlank() && shown.size == 1)
                    BookRow(b, expanded, current = here?.book == b.id, onTap = { open = if (open == b.id) "" else b.id })
                    AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        FlowRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (c in 1..b.chapters) {
                                val now = here?.book == b.id && here.chapter == c
                                Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                                    .background(if (now) scheme.primary else scheme.surfaceContainerHigh)
                                    .clickable { openRef(Ref(b.id, c)) }, contentAlignment = Alignment.Center) {
                                    Text("$c", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium,
                                        color = if (now) scheme.onPrimary else scheme.onSurface)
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
private fun BookRow(b: Book, expanded: Boolean, current: Boolean, onTap: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clickable(onClick = onTap).padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(b.name, style = MaterialTheme.typography.titleMedium, fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
            color = if (current) scheme.primary else scheme.onSurface, modifier = Modifier.weight(1f))
        Text("${b.chapters}", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
        Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, if (expanded) "Hide chapters" else "Show chapters", tint = scheme.onSurfaceVariant)
    }
}
