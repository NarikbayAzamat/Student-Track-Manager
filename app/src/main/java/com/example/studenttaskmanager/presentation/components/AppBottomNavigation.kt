package com.example.studenttaskmanager.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.studenttaskmanager.presentation.navigation.MainTab
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme

// Bottom navigation of the 4 main screens (Home, Tasks, Calendar, Progress)
@Composable
fun AppBottomNavigation(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { if (tab != selectedTab) onTabSelected(tab) },
                icon = { Icon(painter = painterResource(tab.iconRes), contentDescription = null) },
                label = { Text(text = stringResource(tab.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview
@Composable
private fun AppBottomNavigationPreview() {
    StudentTaskManagerTheme { AppBottomNavigation(selectedTab = MainTab.HOME, onTabSelected = {}) }
}

@Preview(name = "Dark")
@Composable
private fun AppBottomNavigationDarkPreview() {
    StudentTaskManagerTheme(darkTheme = true) { AppBottomNavigation(selectedTab = MainTab.TASKS, onTabSelected = {}) }
}
