package com.findit.campus.ui.home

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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.findit.campus.R
import com.findit.campus.data.CampusCatalog
import com.findit.campus.model.ItemType
import com.findit.campus.ui.components.*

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
    onScan: () -> Unit = {}, onMap: () -> Unit = {}, onMessages: () -> Unit = {},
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Brand(Modifier.weight(1f), campusName.ifBlank { "Campus lost & found" })
                IconButton(onClick = onInbox) {
                    BadgedBox(badge = { if (unreadCount > 0) Badge { Text(if (unreadCount > 99) "99+" else unreadCount.toString()) } }) {
                        Icon(Icons.Outlined.Notifications, "Notifications")
                    }
                }
                IconButton(onClick = onProfile, modifier = Modifier.semantics { contentDescription = "Open your profile" }) { Avatar(displayName) }
            }
        }
        syncMessage?.takeIf { it.isNotBlank() }?.let { message -> item(span = { GridItemSpan(maxLineSpan) }) {
            if (onConnect != null) {
                OfflineBanner(message, actionLabel = "Connect account", onAction = onConnect)
            } else {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CloudSync, null, Modifier.size(20.dp))
                        Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        } }
        item(span = { GridItemSpan(maxLineSpan) }) {
            IllustratedHeading("A little help. A happy return.", "Find what you lost, or help someone get their day back.", R.drawable.cutout_9_392e3d4c8b06, action = {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val reportLost = { onPostLost?.invoke() ?: onType(ItemType.LOST) }
                    if (maxWidth < 320.dp * LocalDensity.current.fontScale) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeReportAction(false, reportLost, Modifier.fillMaxWidth())
                            HomeReportAction(true, onPostFound, Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HomeReportAction(false, reportLost, Modifier.weight(1f))
                            HomeReportAction(true, onPostFound, Modifier.weight(1f))
                        }
                    }
                }
            })
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val shortcuts = listOf(
                    Triple(Icons.Outlined.DocumentScanner, "Scan an item", onScan),
                    Triple(Icons.Outlined.Map, "Campus map", onMap),
                    Triple(Icons.Outlined.ChatBubbleOutline, "Messages", onMessages)
                )
                if (maxWidth < 320.dp * LocalDensity.current.fontScale) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        shortcuts.forEach { (icon, label, action) ->
                            HomeShortcut(icon, label, action, Modifier.fillMaxWidth(), compact = true)
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        shortcuts.forEach { (icon, label, action) ->
                            HomeShortcut(icon, label, action, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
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
private fun HomeShortcut(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val content: @Composable () -> Unit = {
        Icon(icon, null, Modifier.size(23.dp), tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium,
            textAlign = if (compact) androidx.compose.ui.text.style.TextAlign.Start else androidx.compose.ui.text.style.TextAlign.Center)
    }
    Surface(onClick = onClick, modifier = modifier.heightIn(min = if (compact) 56.dp else 82.dp), shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp, shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = .4f))) {
        if (compact) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) { content() }
        } else {
            Column(Modifier.padding(horizontal = 6.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        }
    }
}

@Composable
private fun HomeReportAction(found: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = rememberFindItHaptics()
    val content: @Composable RowScope.() -> Unit = {
        Icon(if (found) Icons.Outlined.Add else Icons.Outlined.Search, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (found) "I found something" else "I lost something")
    }
    val go = { haptics.tick(); onClick() }
    if (found) OutlinedButton(go, modifier.heightIn(min = 48.dp), content = content)
    else Button(go, modifier.heightIn(min = 48.dp), content = content)
}
