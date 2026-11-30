package com.findit.campus.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.findit.campus.data.CampusCatalog
import com.findit.campus.model.ItemType
import com.findit.campus.ui.components.*
import com.findit.campus.ui.theme.FindItMotion
import com.findit.campus.ui.theme.FindItSpace
import com.findit.campus.ui.theme.findItTween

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
    val boardType = state.type ?: ItemType.LOST
    val visible = remember(state.items, boardType) { state.items.filter { it.type == boardType } }
    val gutter = if (expanded) FindItSpace.screenWide else FindItSpace.screen
    val haptics = rememberFindItHaptics()
    val headlineEnter = fadeIn(findItTween())
    val headlineExit = fadeOut(findItTween(FindItMotion.Fast))
    val categories = remember(state.categories) { (state.categories + CampusCatalog.categoryNames).distinct() }
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(168.dp),
        modifier = modifier.fillMaxSize().testTag("campus-board"),
        contentPadding = PaddingValues(start = gutter, end = gutter, top = FindItSpace.sm, bottom = FindItSpace.xl),
        horizontalArrangement = Arrangement.spacedBy(FindItSpace.sm),
        verticalArrangement = Arrangement.spacedBy(FindItSpace.sm),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(FindItSpace.lg)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Wordmark(Modifier.weight(1f), campusName.ifBlank { "Campus lost & found" })
                    IconButton(onClick = onInbox) {
                        BadgedBox(badge = { if (unreadCount > 0) Badge { Text(if (unreadCount > 99) "99+" else unreadCount.toString()) } }) {
                            Icon(Icons.Outlined.Notifications, "Notifications")
                        }
                    }
                    IconButton(onClick = onProfile, modifier = Modifier.semantics { contentDescription = "Open your profile" }) {
                        Avatar(displayName)
                    }
                }
                AnimatedContent(
                    targetState = boardType,
                    transitionSpec = { headlineEnter togetherWith headlineExit },
                    label = "board headline",
                ) { type ->
                    Column(verticalArrangement = Arrangement.spacedBy(FindItSpace.xs)) {
                        Text(
                            if (type == ItemType.LOST) "Lost something\non campus?" else "Found something\non campus?",
                            style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            if (type == ItemType.LOST) "Search the lost board, or post a report so someone can help."
                            else "Search what people have found, or post an item so its owner can reach you.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        syncMessage?.takeIf { it.isNotBlank() }?.let { message ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                if (onConnect != null) {
                    OfflineBanner(message, actionLabel = "Connect account", onAction = onConnect)
                } else {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(Modifier.padding(FindItSpace.md), horizontalArrangement = Arrangement.spacedBy(FindItSpace.sm), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(20.dp))
                            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                state.query,
                onQuery,
                Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search items or campus places",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    Row {
                        if (state.query.isNotBlank()) IconButton({ onQuery("") }) { Icon(Icons.Outlined.Close, "Clear search") }
                        IconButton(onClick = { filtersOpen = true }) { Icon(Icons.Outlined.Tune, "Filters") }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    FilterChip(
                        selected = state.category == null,
                        onClick = { onCategory(null) },
                        shape = RoundedCornerShape(8.dp),
                        label = { Text("All items") },
                    )
                }
                items(categories, key = { it }) { category ->
                    FilterChip(
                        selected = state.category == category,
                        onClick = { onCategory(if (state.category == category) null else category) },
                        shape = RoundedCornerShape(8.dp),
                        label = { Text(category) },
                        leadingIcon = { Icon(categoryIcon(category), contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                listOf(ItemType.LOST to "Lost board", ItemType.FOUND to "Found board").forEachIndexed { index, (type, name) ->
                    SegmentedButton(
                        selected = boardType == type,
                        onClick = { haptics.tick(); onType(type) },
                        modifier = Modifier.fillMaxHeight(),
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                            inactiveBorderColor = MaterialTheme.colorScheme.outline,
                            activeBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    ) { Text(name, style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (boardType == ItemType.LOST) "Help bring it home" else "Looking for its owner",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                Text(
                    "${visible.size} ${if (visible.size == 1) "report" else "reports"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (boardType == ItemType.FOUND || onPostLost != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                val post = if (boardType == ItemType.LOST) onPostLost ?: onPostFound else onPostFound
                Button(
                    onClick = { haptics.confirm(); post() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = FindItSpace.touchLg),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (boardType == ItemType.LOST) "Report a lost item" else "Post an item you found")
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            HomeTools(onScan, onMap, onMessages)
        }
        state.error?.let { message -> item(span = { GridItemSpan(maxLineSpan) }) { Notice(message, error = true) } }
        if (state.loading) item(span = { GridItemSpan(maxLineSpan) }) { BoardSkeleton() }
        if (!state.loading && visible.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    EmptyBoard(
                        title = if (state.query.isNotBlank() || state.category != null) "No matching reports" else "Nothing on this board yet",
                        body = if (boardType == ItemType.LOST) "Lost reports appear here. A clear name and place make them easier to return."
                        else "Found reports appear here so the owner can reach the person who has the item.",
                        icon = if (boardType == ItemType.LOST) Icons.Outlined.SearchOff else Icons.Outlined.Inventory2,
                    )
                    if (state.query.isNotBlank() || state.category != null) {
                        TextButton(onClick = onClear, modifier = Modifier.fillMaxWidth().heightIn(min = FindItSpace.touch)) {
                            Text("Clear search & filters")
                        }
                    }
                }
            }
        }
        items(visible, key = { it.id }, span = { GridItemSpan(if (visible.size == 1) maxLineSpan else 1) }, contentType = { "report" }) { report ->
            BoardItemCard(
                report,
                { onOpenItem(report.id) },
                if (viewerId > 0 && report.ownerId != viewerId) ({ onFound(report.id) }) else null,
                Modifier.animateItem(),
            )
        }
    }
    if (filtersOpen) {
        ModalBottomSheet(onDismissRequest = { filtersOpen = false }) {
            Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Make it easier to find", style = MaterialTheme.typography.titleLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Open reports only")
                        Text("Hide items already returned", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(state.openOnly, onOpenOnly)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f).heightIn(min = FindItSpace.touch)) { Text("Reset") }
                    Button(onClick = { filtersOpen = false }, modifier = Modifier.weight(1f).heightIn(min = FindItSpace.touch)) { Text("Show reports") }
                }
            }
        }
    }
}

@Composable
private fun HomeTools(onScan: () -> Unit, onMap: () -> Unit, onMessages: () -> Unit) {
    val haptics = rememberFindItHaptics()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        HomeTool(Icons.Outlined.DocumentScanner, "Scan an item", { haptics.tick(); onScan() }, Modifier.weight(1f))
        HomeTool(Icons.Outlined.Map, "Campus map", { haptics.tick(); onMap() }, Modifier.weight(1f))
        HomeTool(Icons.AutoMirrored.Outlined.Chat, "Messages", { haptics.tick(); onMessages() }, Modifier.weight(1f))
    }
}

@Composable
private fun HomeTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = FindItSpace.touch),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
