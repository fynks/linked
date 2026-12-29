package com.fynks.linked.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fynks.linked.core.SavedLink
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal fun linkedCountLabel(count: Int): String =
    if (count == 1) "1 saved link" else "$count saved links"

@Composable
fun LinkedTopBar(
    title: String,
    subtitle: String,
    showLinkActions: Boolean,
    searchVisible: Boolean,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Surface(color = colors.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkedMark(background = colors.onBackground, foreground = colors.background)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp, end = 8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (showLinkActions) {
                    IconButton(onClick = onSearchClick) {
                        AppIcon(
                            kind = if (searchVisible) AppIconKind.CLOSE else AppIconKind.SEARCH,
                            tint = colors.onBackground,
                            size = 22.dp,
                            contentDescription = if (searchVisible) "Close search" else "Search links"
                        )
                    }
                    IconButton(onClick = onAddClick) {
                        AppIcon(
                            kind = AppIconKind.ADD,
                            tint = colors.onBackground,
                            size = 22.dp,
                            contentDescription = "Add link"
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = colors.outline, thickness = 1.dp)
    }
}

@Composable
fun LinkSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LinkedDesign.screenPadding, vertical = LinkedDesign.space8),
        placeholder = { Text("Search links") },
        leadingIcon = {
            AppIcon(AppIconKind.SEARCH, tint = colors.onSurfaceVariant, size = 20.dp)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    AppIcon(
                        AppIconKind.CLOSE,
                        tint = colors.onSurfaceVariant,
                        size = 19.dp,
                        contentDescription = "Clear search"
                    )
                }
            } else {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    AppIcon(
                        AppIconKind.CLOSE,
                        tint = colors.onSurfaceVariant,
                        size = 19.dp,
                        contentDescription = "Close search"
                    )
                }
            }
        },
        singleLine = true,
        shape = LinkedDesign.controlShape,
        textStyle = MaterialTheme.typography.bodyMedium,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = ImeAction.Search,
            keyboardType = KeyboardType.Text
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.outline,
            unfocusedBorderColor = colors.outline,
            cursorColor = colors.onBackground
        )
    )
}

@Composable
fun LinksScreen(
    state: LinkedUiState,
    onOpenLink: (SavedLink) -> Unit,
    onDeleteLink: (SavedLink) -> Unit,
    onSearchVisible: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        LinkedTopBar(
            title = "linked",
            subtitle = linkedCountLabel(state.links.size),
            showLinkActions = true,
            searchVisible = state.searchVisible,
            onSearchClick = { onSearchVisible(!state.searchVisible) },
            onAddClick = onAddClick
        )
        if (state.searchVisible) {
            LinkSearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                onClose = { onSearchVisible(false) }
            )
        }
        if (state.links.isNotEmpty()) {
            Text(
                text = "Tap to open. Long press to delete.",
                modifier = Modifier.padding(
                    horizontal = LinkedDesign.screenPadding,
                    top = LinkedDesign.space4
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val visibleLinks = remember(state.links, state.query) { state.visibleLinks }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = LinkedDesign.screenPadding,
                end = LinkedDesign.screenPadding,
                top = LinkedDesign.space12,
                bottom = LinkedDesign.space24
            ),
            verticalArrangement = Arrangement.spacedBy(LinkedDesign.space12)
        ) {
            if (state.links.isEmpty()) {
                item {
                    EmptyLibrary(onAddClick = onAddClick)
                }
            } else if (visibleLinks.isEmpty()) {
                item {
                    NoSearchResults()
                }
            } else {
                items(visibleLinks, key = { it.id }) { link ->
                    LinkCard(
                        link = link,
                        onOpen = { onOpenLink(link) },
                        onDelete = { onDeleteLink(link) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLibrary(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No saved links", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Share a link to linked, or tap + to add one.",
            modifier = Modifier.padding(top = LinkedDesign.space8),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onAddClick) {
            Text("Add a link")
        }
    }
}

@Composable
private fun NoSearchResults() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No matching links", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Try a different word.",
            modifier = Modifier.padding(top = LinkedDesign.space8),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LinkCard(
    link: SavedLink,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val site = remember(link.siteName, link.url) {
        link.siteName.ifBlank { domainFromUrl(link.url) }
    }
    val date = remember(link.createdAt) { formatLinkDate(link.createdAt) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClickLabel = "Open link",
                onLongClickLabel = "Delete link",
                onClick = onOpen,
                onLongClick = onDelete
            ),
        shape = LinkedDesign.cardShape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(LinkedDesign.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (site.isNotEmpty()) {
                    Text(
                        text = site,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                AppIcon(
                    AppIconKind.OPEN,
                    tint = colors.onSurfaceVariant,
                    size = 18.dp,
                    contentDescription = "Open link"
                )
            }
            Text(
                text = link.title,
                modifier = Modifier.padding(top = LinkedDesign.space4),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (link.description.isNotBlank()) {
                Text(
                    text = link.description,
                    modifier = Modifier.padding(top = LinkedDesign.space4),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = link.url,
                modifier = Modifier.padding(top = LinkedDesign.space8),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (date.isNotEmpty()) {
                Text(
                    text = date,
                    modifier = Modifier.padding(top = LinkedDesign.space12),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

private fun domainFromUrl(url: String): String = try {
    URI(url).host?.removePrefix("www.").orEmpty()
} catch (_: Exception) {
    ""
}

private fun formatLinkDate(millis: Long): String {
    if (millis <= 0L) return ""
    val date = Calendar.getInstance().apply { timeInMillis = millis }
    val today = Calendar.getInstance()
    val sameDay = date.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        date.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return "Today"
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))
}

@Composable
fun ToolsScreen(
    state: LinkedUiState,
    onExport: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize()) {
        LinkedTopBar(
            title = "Tools",
            subtitle = linkedCountLabel(state.links.size),
            showLinkActions = false,
            searchVisible = false,
            onSearchClick = {},
            onAddClick = {}
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = LinkedDesign.screenPadding,
                end = LinkedDesign.screenPadding,
                top = LinkedDesign.space24,
                bottom = LinkedDesign.space24
            )
        ) {
            item {
                Text("Link tools", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Keep a copy or clear this device.",
                    modifier = Modifier.padding(top = LinkedDesign.space8),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = LinkedDesign.space24),
                    shape = LinkedDesign.cardShape,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outline),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column {
                        ToolActionRow(
                            icon = AppIconKind.EXPORT,
                            title = "Export HTML",
                            subtitle = if (state.exportInProgress) {
                                "Saving HTML file"
                            } else {
                                "Save all links as one HTML file"
                            },
                            enabled = state.links.isNotEmpty() && !state.exportInProgress,
                            onClick = onExport
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = colors.outline,
                            thickness = 1.dp
                        )
                        ToolActionRow(
                            icon = AppIconKind.LINK,
                            title = "Copy all links",
                            subtitle = "Copy URLs, one per line",
                            enabled = state.links.isNotEmpty(),
                            onClick = onCopy
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 56.dp),
                            color = colors.outline,
                            thickness = 1.dp
                        )
                        ToolActionRow(
                            icon = AppIconKind.DELETE,
                            title = "Delete all links",
                            subtitle = "Remove every saved link",
                            enabled = state.links.isNotEmpty(),
                            destructive = true,
                            onClick = onDelete
                        )
                    }
                }
            }
            item {
                Text(
                    text = "Files stay on this device. Exporting does not upload them.",
                    modifier = Modifier.padding(top = LinkedDesign.space16),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ToolActionRow(
    icon: AppIconKind,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
    destructive: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = LinkedDesign.cardPadding, vertical = LinkedDesign.space16),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(
            kind = icon,
            tint = if (destructive) colors.error else colors.onBackground,
            size = 22.dp
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = LinkedDesign.space16)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (destructive) colors.error else colors.onBackground,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = LinkedDesign.space4),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
