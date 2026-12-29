package com.fynks.linked.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fynks.linked.core.HtmlExporter
import com.fynks.linked.core.LinkCanonicalizer
import com.fynks.linked.core.SavedLink
import kotlinx.coroutines.flow.collect

@Composable
fun LinkedApp(viewModel: LinkedViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val result = snackbarHostState.showSnackbar(
                message = message.text,
                actionLabel = message.actionLabel,
                duration = if (message.actionLabel == null) {
                    SnackbarDuration.Short
                } else {
                    SnackbarDuration.Long
                }
            )
            if (result == SnackbarResult.ActionPerformed) message.action?.invoke()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) viewModel.exportTo(uri)
    }

    val openLink: (SavedLink) -> Unit = { link ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
        } catch (_: Exception) {
            viewModel.showMessage("No app can open this link")
        }
    }

    LinkedTheme {
        BackHandler(
            enabled = state.searchVisible && !state.addDialogVisible &&
                !state.deleteDialogVisible && state.linkPendingDeletion == null
        ) {
            viewModel.setSearchVisible(false)
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                LinkedBottomBar(
                    selected = state.screen,
                    onSelect = viewModel::setScreen
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.screen) {
                    LinkedScreen.LINKS -> LinksScreen(
                        state = state,
                        onOpenLink = openLink,
                        onDeleteLink = viewModel::requestDeleteLink,
                        onSearchVisible = viewModel::setSearchVisible,
                        onQueryChange = viewModel::setQuery,
                        onAddClick = { viewModel.setAddDialogVisible(true) }
                    )
                    LinkedScreen.TOOLS -> ToolsScreen(
                        state = state,
                        onExport = { exportLauncher.launch(HtmlExporter.fileName()) },
                        onDelete = { viewModel.setDeleteDialogVisible(true) }
                    )
                }
            }
        }

        if (state.addDialogVisible) {
            AddLinkDialog(
                onDismiss = { viewModel.setAddDialogVisible(false) },
                onAdd = viewModel::addLink
            )
        }
        if (state.deleteDialogVisible) {
            DeleteAllDialog(
                onDismiss = { viewModel.setDeleteDialogVisible(false) },
                onConfirm = viewModel::deleteAll
            )
        }
        state.linkPendingDeletion?.let { link ->
            DeleteLinkDialog(
                link = link,
                onDismiss = viewModel::dismissDeleteLink,
                onConfirm = { viewModel.removeLink(link.id) }
            )
        }
    }
}

@Composable
private fun LinkedBottomBar(
    selected: LinkedScreen,
    onSelect: (LinkedScreen) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column {
        HorizontalDivider(color = colors.outline, thickness = 1.dp)
        NavigationBar(
            containerColor = colors.surface,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = selected == LinkedScreen.LINKS,
                onClick = { onSelect(LinkedScreen.LINKS) },
                icon = {
                    AppIcon(
                        AppIconKind.LIST,
                        tint = if (selected == LinkedScreen.LINKS) {
                            colors.onBackground
                        } else {
                            colors.onSurfaceVariant
                        },
                        size = 22.dp
                    )
                },
                label = { Text("Links") },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onBackground,
                    selectedTextColor = colors.onBackground,
                    indicatorColor = colors.surfaceVariant,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
            NavigationBarItem(
                selected = selected == LinkedScreen.TOOLS,
                onClick = { onSelect(LinkedScreen.TOOLS) },
                icon = {
                    AppIcon(
                        AppIconKind.TOOLS,
                        tint = if (selected == LinkedScreen.TOOLS) {
                            colors.onBackground
                        } else {
                            colors.onSurfaceVariant
                        },
                        size = 22.dp
                    )
                },
                label = { Text("Tools") },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onBackground,
                    selectedTextColor = colors.onBackground,
                    indicatorColor = colors.surfaceVariant,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun AddLinkDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var url by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val titleFocus = remember { FocusRequester() }
    val saveLink = {
        if (LinkCanonicalizer.normalize(url) == null) {
            showError = true
        } else {
            onAdd(url, title)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a link") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { newValue ->
                        url = newValue
                        showError = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("URL") },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    shape = LinkedDesign.controlShape,
                    isError = showError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { titleFocus.requestFocus() }
                    )
                )
                if (showError) {
                    Text(
                        text = "Enter a valid http or https link",
                        modifier = Modifier.padding(top = LinkedDesign.space8),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(titleFocus)
                        .padding(top = LinkedDesign.space12),
                    label = { Text("Title") },
                    placeholder = { Text("Optional") },
                    singleLine = true,
                    shape = LinkedDesign.controlShape,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { saveLink() })
                )
            }
        },
        confirmButton = {
            TextButton(onClick = saveLink) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DeleteLinkDialog(
    link: SavedLink,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete this link?") },
        text = {
            Column {
                Text(link.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = link.url,
                    modifier = Modifier.padding(top = LinkedDesign.space8),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "This removes the link from this device.",
                    modifier = Modifier.padding(top = LinkedDesign.space12),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = colors.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DeleteAllDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete all links?") },
        text = { Text("This removes every saved link from this device.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete all", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
