package com.mpaitier.parcoeur.features.settings.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.presentation.components.AccountTab
import com.mpaitier.parcoeur.features.account.presentation.components.ProfileTab
import com.mpaitier.parcoeur.features.backup.presentation.components.BackupSection
import com.mpaitier.parcoeur.features.changelog.presentation.components.ChangelogTab
import com.mpaitier.parcoeur.features.feedback.presentation.components.HelpTab
import com.mpaitier.parcoeur.features.moderation.presentation.components.PrivacyTab
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.presentation.components.AppearanceTab
import com.mpaitier.parcoeur.features.settings.presentation.components.NotificationsTab
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsGroup
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsPartTitle
import com.mpaitier.parcoeur.features.settings.presentation.viewmodels.SettingsViewModel
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.rememberNotificationPermissionRequest
import kotlinx.coroutines.launch

// Three tabs, each grouping parts that keep their own title
private enum class SettingsTab(@StringRes val title: Int) {
    // Appearance, notifications and vibrations
    PREFERENCES(R.string.settings_preferences),

    // Profile, account
    ACCOUNT(R.string.settings_account),

    // Help and feedback, privacy
    HELP(R.string.settings_help),

    // What each version of the app changed
    NEWS(R.string.settings_news)
}

@Composable
fun SettingsScreen(
    openNews: Boolean,
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onTermsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    SettingsContent(
        settings = settings,
        openNews = openNews,
        onCoursesClick = onCoursesClick,
        onCalendarClick = onCalendarClick,
        onLibraryClick = onLibraryClick,
        onTermsClick = onTermsClick,
        floatingButtons = floatingButtons,
        onThemeModeChange = viewModel::setThemeMode,
        onNotificationsChange = { enabled ->
            viewModel.setNotificationsEnabled(enabled)
            // Turning reminders on is useless without the Android permission
            if (enabled) requestNotificationPermission()
        },
        onVibrationsChange = viewModel::setVibrationsEnabled
    )
}

// The tabs can be chosen above or swiped
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    settings: AppSettings,
    openNews: Boolean,
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onTermsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onVibrationsChange: (Boolean) -> Unit
) {
    val tabs = SettingsTab.entries
    val pagerState = rememberPagerState(initialPage = if (openNews) SettingsTab.NEWS.ordinal else 0) { tabs.size }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.settings_title)) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                PrimaryScrollableTabRow(selectedTabIndex = pagerState.currentPage, edgePadding = 16.dp) {
                    tabs.forEachIndexed { index, tab ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = { Text(text = stringResource(tab.title)) }
                        )
                    }
                }
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    val pageModifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                    when (tabs[page]) {
                        SettingsTab.PREFERENCES -> SettingsGroup(modifier = pageModifier) {
                            SettingsPartTitle(title = stringResource(R.string.settings_appearance), first = true)
                            AppearanceTab(themeMode = settings.themeMode, onThemeModeChange = onThemeModeChange)
                            SettingsPartTitle(title = stringResource(R.string.settings_notifications))
                            NotificationsTab(
                                notificationsEnabled = settings.notificationsEnabled,
                                onNotificationsChange = onNotificationsChange,
                                vibrationsEnabled = settings.vibrationsEnabled,
                                onVibrationsChange = onVibrationsChange
                            )
                        }

                        SettingsTab.ACCOUNT -> SettingsGroup(modifier = pageModifier) {
                            SettingsPartTitle(title = stringResource(R.string.settings_profile), first = true)
                            ProfileTab()
                            SettingsPartTitle(title = stringResource(R.string.settings_backup))
                            BackupSection()
                            SettingsPartTitle(title = stringResource(R.string.settings_account))
                            AccountTab()
                        }

                        SettingsTab.HELP -> SettingsGroup(modifier = pageModifier) {
                            SettingsPartTitle(title = stringResource(R.string.settings_help), first = true)
                            HelpTab()
                            SettingsPartTitle(title = stringResource(R.string.settings_privacy))
                            PrivacyTab(onTermsClick = onTermsClick)
                        }

                        SettingsTab.NEWS -> SettingsGroup(modifier = pageModifier) {
                            SettingsPartTitle(title = stringResource(R.string.settings_news), first = true)
                            ChangelogTab()
                        }
                    }
                }
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.SETTINGS,
                    onCoursesClick = onCoursesClick,
                    onCalendarClick = onCalendarClick,
                    onLibraryClick = onLibraryClick,
                    onSettingsClick = {}
                )
            )
        }
    }
}
