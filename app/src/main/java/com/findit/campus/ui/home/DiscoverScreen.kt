package com.findit.campus.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.findit.campus.data.CampusCatalog
import com.findit.campus.model.ItemType
import com.findit.campus.ui.components.*
import com.findit.campus.ui.theme.FindItPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    state: HomeUiState, expanded: Boolean,
    onQuery: (String) -> Unit, onType: (ItemType?) -> Unit,
    onOpenOnly: (Boolean) -> Unit, onCategory: (String?) -> Unit, onClear: () -> Unit,
    onOpenItem: (Long) -> Unit, onSelect: (Long) -> Unit, onReunite: (Long) -> Unit, onDelete: (Long) -> Unit,
    displayName: String = "", campusName: String = "", viewerId: Long = 0,
    onFound: (Long) -> Unit = {}, onInbox: () -> Unit = {}, onProfile: () -> Unit = {},
    onPostFound: () -> Unit = {}, modifier: Modifier = Modifier, unreadCount: Int = 0,
    syncMessage: String? = null, onConnect: (() -> Unit)? = null, scrollRequest: Int = 0,
    onPostLost: (() -> Unit)? = null,
) {
    val gridState = rememberLazyGridState()
    LaunchedEffect(scrollRequest) { if (scrollRequest > 0) gridState.animateScrollToItem(0) }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    // A null business filter means the default Lost board. The Found tab remains independently searchable.
    val boardType = state.type ?: ItemType.LOST
    val visible = remember(state.items, boardType) { state.items.filter { it.type == boardType } }
    val gutter = if (expanded) 32.dp else 20.dp
    LazyVerticalGrid(state = gridState, columns = GridCells.Adaptive(158.dp), modifier = modifier.fillMaxSize().testTag("campus-board"),
        contentPadding = PaddingValues(start = gutter, end = gutter, top = 12.dp, bottom = 100.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            val palette = FindItPalette.colors
            HeroBanner {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = palette.onHero.copy(alpha = .14f)) {
                        BrandMark(Modifier.padding(7.dp).size(30.dp), "FindIt")
                    }
                    Column(Modifier.weight(1f)) {
                        Text("FindIt", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.onHero)
                        Text(
                            campusName.ifBlank { "Campus lost & found" },
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onHero.copy(alpha = .78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onInbox) {
                        BadgedBox(badge = { if (unreadCount > 0) Badge { Text(if (unreadCount > 99) "99+" else unreadCount.toString()) } }) {
                            Icon(Icons.Outlined.Notifications, "Notifications", tint = palette.onHero)
                        }
                    }
                    IconButton(onClick = onProfile, modifier = Modifier.semantics { contentDescription = "Open your profile" }) { Avatar(displayName) }
                }
                Text(
                    "A little help. A happy return.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.onHero,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Find what you lost, or help someone get their day back.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.onHero.copy(alpha = .86f),
                )
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val reportLost = { onPostLost?.invoke() ?: onType(ItemType.LOST) }
                    if (maxWidth < 320.dp * LocalDensity.current.fontScale) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeReportAction(false, reportLost, Modifier.fillMaxWidth(), onHero = true)
                            HomeReportAction(true, onPostFound, Modifier.fillMaxWidth(), onHero = true)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeReportAction(false, reportLost, Modifier.weight(1f), onHero = true)
                            HomeReportAction(true, onPostFound, Modifier.weight(1f), onHero = true)
                        }
                    }
                }
            }
        }
        syncMessage?.takeIf { it.isNotBlank() }?.let { message -> item(span = { GridItemSpan(maxLineSpan) }) {
            OfflineBanner(
                message,
                actionLabel = if (onConnect != null) "Connect account" else null,
                onAction = onConnect,
            )
        } }
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(state.query, onQuery, Modifier.fillMaxWidth(),
                placeholder = { Text("Search items or campus places", style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = { Row {
                    if (state.query.isNotBlank()) IconButton({ onQuery("") }) { Icon(Icons.Outlined.Close, "Clear search") }
                    IconButton(onClick = { filtersOpen = true }) { Icon(Icons.Outlined.Tune, "Filters") }
                } },
                singleLine = true, shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search))
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(state.category == null, { onCategory(null) }, shape = CircleShape, label = { Text("All items") }) }
                items((state.categories + CampusCatalog.categoryNames).distinct()) { category ->
                    FilterChip(state.category == category, { onCategory(if (state.category == category) null else category) },
                        shape = CircleShape, label = { Text(category) }, leadingIcon = { Icon(categoryIcon(category), null, Modifier.size(16.dp)) })
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                listOf(ItemType.LOST to "Lost board", ItemType.FOUND to "Found board").forEachIndexed { index, (type, name) ->
                    SegmentedButton(boardType == type, { onType(type) }, modifier = Modifier.fillMaxHeight(), shape = SegmentedButtonDefaults.itemShape(index, 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                            inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            activeBorderColor = MaterialTheme.colorScheme.outlineVariant)) { Text(name) }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (boardType == ItemType.LOST) "Help bring it home" else "Looking for its owner", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("${visible.size} ${if (visible.size == 1) "report" else "reports"}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (boardType == ItemType.FOUND) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                FilledTonalButton(onClick = onPostFound, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Post an item you found")
                }
            }
        }
        state.error?.let { message -> item(span = { GridItemSpan(maxLineSpan) }) { Notice(message, error = true) } }
        if (state.loading) item(span = { GridItemSpan(maxLineSpan) }) { BoardSkeleton() }
        if (!state.loading && visible.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EmptyBoard(if (state.query.isNotBlank() || state.category != null) "No matching reports" else "A fresh start for your campus",
                    if (boardType == ItemType.LOST) "Lost reports appear here. Add yours to help someone find it." else "Found something? Post it here so its owner can reach you.")
                if (boardType == ItemType.LOST) onPostLost?.let { post ->
                    FilledTonalButton(post, Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Report a lost item")
                    }
                }
                if (state.query.isNotBlank() || state.category != null) TextButton(onClick = onClear, Modifier.fillMaxWidth()) { Text("Clear search & filters") }
                }
            }
        }
        items(visible, key = { it.id }, span = { GridItemSpan(if (visible.size == 1) maxLineSpan else 1) }, contentType = { "report" }) { report ->
            BoardItemCard(report, { onOpenItem(report.id) },
                if (viewerId > 0 && report.ownerId != viewerId) ({ onFound(report.id) }) else null,
                Modifier.animateItem())
        }
    }
    if (filtersOpen) ModalBottomSheet(onDismissRequest = { filtersOpen = false }) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Make it easier to find", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("Open reports only"); Text("Hide items already returned", style = MaterialTheme.typography.bodySmall) }
                Switch(state.openOnly, onOpenOnly)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onClear, Modifier.weight(1f)) { Text("Reset") }
                Button(onClick = { filtersOpen = false }, Modifier.weight(1f)) { Text("Show reports") }
            }
        }
    }
}

@Composable
private fun HomeReportAction(found: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, onHero: Boolean = false) {
    val palette = FindItPalette.colors
    val content: @Composable RowScope.() -> Unit = {
        Icon(if (found) Icons.Outlined.Add else Icons.Outlined.Search, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (found) "I found something" else "I lost something")
    }
    if (found) {
        OutlinedButton(
            onClick,
            modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (onHero) palette.onHero else MaterialTheme.colorScheme.primary),
            border = BorderStroke(1.dp, if (onHero) palette.onHero.copy(alpha = .72f) else MaterialTheme.colorScheme.outline),
            content = content,
        )
    } else {
        Button(
            onClick,
            modifier.heightIn(min = 48.dp),
            colors = if (onHero) ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = palette.heroStart) else ButtonDefaults.buttonColors(),
            content = content,
        )
    }
}
