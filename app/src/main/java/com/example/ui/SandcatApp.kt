package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.BottomTab
import com.example.model.Routes
import com.example.model.ScenarioOption
import com.example.model.ThemePreset
import com.example.ui.components.ArabicSubtitle
import com.example.ui.components.SandcatSplashOverlay
import com.example.ui.components.ThemePickerBottomSheet
import com.example.ui.components.VipUnlockDialog
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.DrillScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MistakesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.SandcatTheme
import com.example.viewmodel.MainUiState

@Composable
fun SandcatApp(
    uiState: MainUiState,
    onSelectTheme: (ThemePreset) -> Unit,
    onSetAutoPronounce: (Boolean) -> Unit,
    onOpenThemeSheet: () -> Unit,
    onDismissThemeSheet: () -> Unit,
    onOpenVipModal: () -> Unit,
    onDismissVipModal: () -> Unit,
    onClearVipError: () -> Unit,
    onSubmitVipCode: (String) -> Unit,
    onLockVipForTesting: () -> Unit,
    onClearResolvedMistakes: () -> Unit,
    onFocusedMistakeAttempt: (scenarioId: String, option: ScenarioOption) -> Unit,
    onBuildBackupJson: () -> String,
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit,
    onResetAllData: (alsoResetTheme: Boolean) -> Unit,
    onStartDrill: (mode: String, targetId: String) -> Unit,
    onTogglePauseDrill: () -> Unit,
    onSelectDrillOption: (ScenarioOption) -> Unit,
    onNextSituation: () -> Unit,
    onReplayDrill: () -> Unit,
    onExitDrill: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTopLevelTab = BottomTab.entries.any { it.route == currentRoute }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(650L)
            showSplash = false
        }
    }

    fun launchDrill(mode: String, targetId: String, route: String) {
        onStartDrill(mode, targetId)
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail && isTopLevelTab) {
                    SandcatBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = { tab -> navigateToTab(navController, tab) },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail && isTopLevelTab) {
                    SandcatNavigationRail(
                        currentRoute = currentRoute,
                        onSelectTab = { tab -> navigateToTab(navController, tab) },
                    )
                    VerticalDivider(color = SandcatTheme.extended.cardBorder)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 620.dp)
                            .fillMaxWidth(),
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                selectedTheme = uiState.selectedTheme,
                                stats = uiState.stats,
                                categories = uiState.categories,
                                isVipUnlocked = uiState.isVipUnlocked,
                                onThemeToggleClick = onOpenThemeSheet,
                                onOpenVipModal = onOpenVipModal,
                                onStartDrillClick = {
                                    launchDrill(
                                        mode = Routes.MODE_MIXED,
                                        targetId = "all",
                                        route = Routes.mixedDrillRoute(),
                                    )
                                },
                                onCategoryClick = { category ->
                                    launchDrill(
                                        mode = Routes.MODE_CATEGORY,
                                        targetId = category.id,
                                        route = Routes.categoryDrillRoute(category.id),
                                    )
                                },
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoriesScreen(
                                categories = uiState.categories,
                                allScenarios = uiState.allScenarios,
                                isVipUnlocked = uiState.isVipUnlocked,
                                onCategoryDrillClick = { category ->
                                    launchDrill(
                                        mode = Routes.MODE_CATEGORY,
                                        targetId = category.id,
                                        route = Routes.categoryDrillRoute(category.id),
                                    )
                                },
                                onScenarioClick = { scenario ->
                                    launchDrill(
                                        mode = Routes.MODE_SINGLE,
                                        targetId = scenario.id,
                                        route = Routes.singleScenarioRoute(scenario.id),
                                    )
                                },
                                onOpenVipModal = onOpenVipModal,
                            )
                        }

                        composable(Routes.MISTAKES) {
                            MistakesScreen(
                                mistakes = uiState.mistakes,
                                autoPronounceEnabled = uiState.autoPronounceEnabled,
                                onFocusedMistakeAttempt = onFocusedMistakeAttempt,
                                onClearResolved = onClearResolvedMistakes,
                                onStartMixedDrill = {
                                    launchDrill(
                                        mode = Routes.MODE_MIXED,
                                        targetId = "all",
                                        route = Routes.mixedDrillRoute(),
                                    )
                                },
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                selectedTheme = uiState.selectedTheme,
                                isVipUnlocked = uiState.isVipUnlocked,
                                autoPronounceEnabled = uiState.autoPronounceEnabled,
                                onSelectTheme = onSelectTheme,
                                onSetAutoPronounce = onSetAutoPronounce,
                                onOpenVipModal = onOpenVipModal,
                                onBuildBackupJson = onBuildBackupJson,
                                onImportBackupJson = onImportBackupJson,
                                onResetAllData = onResetAllData,
                            )
                        }

                        composable(
                            route = Routes.DRILL_ROUTE,
                            arguments = listOf(
                                navArgument(Routes.DRILL_ARG_MODE) {
                                    type = NavType.StringType
                                    defaultValue = Routes.MODE_MIXED
                                },
                                navArgument(Routes.DRILL_ARG_TARGET) {
                                    type = NavType.StringType
                                    defaultValue = "all"
                                },
                            ),
                        ) {
                            DrillScreen(
                                session = uiState.drillSession,
                                autoPronounceEnabled = uiState.autoPronounceEnabled,
                                onTogglePause = onTogglePauseDrill,
                                onSelectOption = onSelectDrillOption,
                                onNextSituation = onNextSituation,
                                onPlayAgain = onReplayDrill,
                                onBackToHome = {
                                    onExitDrill()
                                    navController.popBackStack()
                                },
                                onExitCleanup = onExitDrill,
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isThemeSheetOpen) {
            ThemePickerBottomSheet(
                selectedTheme = uiState.selectedTheme,
                onSelectTheme = onSelectTheme,
                onDismiss = onDismissThemeSheet,
            )
        }

        if (uiState.isVipModalOpen) {
            VipUnlockDialog(
                isVipUnlocked = uiState.isVipUnlocked,
                isError = uiState.vipCodeError,
                onCodeChanged = onClearVipError,
                onSubmitCode = onSubmitVipCode,
                onLockVipReset = onLockVipForTesting,
                onDismiss = onDismissVipModal,
            )
        }

        SandcatSplashOverlay(
            visible = showSplash,
            onDismiss = { showSplash = false },
        )
    }
}

private fun navigateToTab(
    navController: NavHostController,
    tab: BottomTab,
) {
    navController.navigate(tab.route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun SandcatBottomBar(
    currentRoute: String,
    onSelectTab: (BottomTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = 1.dp,
            color = SandcatTheme.extended.cardBorder,
        )
        NavigationBar(
            containerColor = SandcatTheme.extended.navBarBackground,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
        ) {
            BottomTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                            ArabicSubtitle(
                                text = stringResource(tab.arabicLabelRes),
                                style = ArabicMicroStyle.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                },
                                maxLines = 1,
                            )
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SandcatNavigationRail(
    currentRoute: String,
    onSelectTab: (BottomTab) -> Unit,
) {
    NavigationRail(
        containerColor = SandcatTheme.extended.navBarBackground,
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(tab.labelRes),
                        modifier = Modifier.size(22.dp),
                    )
                },
                label = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        ArabicSubtitle(
                            text = stringResource(tab.arabicLabelRes),
                            style = ArabicMicroStyle.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
