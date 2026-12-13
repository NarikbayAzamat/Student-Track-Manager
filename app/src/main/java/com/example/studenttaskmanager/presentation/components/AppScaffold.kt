package com.example.studenttaskmanager.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.presentation.common.LocalSnackbarController
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Top bar used by every screen. onBackClick = null -> no back arrow (main screens).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                AppIconButton(
                    iconRes = R.drawable.ic_arrow_back,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = onBackClick
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

// An icon button with a content description (TalkBack) and the default 48 dp touch target
@Composable
fun AppIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    IconButton(onClick = onClick, modifier = modifier) {
        if (tint != null) {
            Icon(painter = painterResource(iconRes), contentDescription = contentDescription, tint = tint)
        } else {
            Icon(painter = painterResource(iconRes), contentDescription = contentDescription)
        }
    }
}

// Scaffold + AppTopBar + the app-wide Snackbar host. Every screen of the app is built with it.
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = LocalSnackbarController.current?.hostState ?: remember { SnackbarHostState() }
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = title, subtitle = subtitle, onBackClick = onBackClick, actions = actions) },
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        content = content
    )
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarPreview() {
    StudentTaskManagerTheme {
        AppTopBar(title = "Task details", subtitle = "University", onBackClick = {})
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun AppTopBarDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) {
        AppTopBar(title = "Tasks", actions = {
            AppIconButton(R.drawable.ic_settings, "Settings", {})
        })
    }
}
