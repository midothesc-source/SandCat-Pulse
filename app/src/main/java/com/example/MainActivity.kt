package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeRepository
import com.example.ui.SandcatApp
import com.example.ui.theme.SandcatTrainerTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory(ThemeRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.selectedTheme.isDark) {
                val style = if (uiState.selectedTheme.isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = style,
                    navigationBarStyle = style,
                )
            }

            SandcatTrainerTheme(themePreset = uiState.selectedTheme) {
                SandcatApp(
                    uiState = uiState,
                    onSelectTheme = viewModel::selectTheme,
                    onSetAutoPronounce = viewModel::setAutoPronounce,
                    onOpenThemeSheet = viewModel::openThemeSheet,
                    onDismissThemeSheet = viewModel::dismissThemeSheet,
                    onOpenVipModal = viewModel::openVipModal,
                    onDismissVipModal = viewModel::dismissVipModal,
                    onClearVipError = viewModel::clearVipError,
                    onSubmitVipCode = viewModel::submitVipCode,
                    onLockVipForTesting = viewModel::lockVipForTesting,
                    onClearResolvedMistakes = viewModel::clearResolvedMistakes,
                    onFocusedMistakeAttempt = viewModel::recordFocusedMistakeAttempt,
                    onBuildBackupJson = viewModel::buildBackupJson,
                    onImportBackupJson = viewModel::importBackupJson,
                    onResetAllData = viewModel::resetAllData,
                    onStartDrill = viewModel::startDrill,
                    onTogglePauseDrill = viewModel::togglePauseDrill,
                    onSelectDrillOption = viewModel::selectDrillOption,
                    onNextSituation = viewModel::nextSituation,
                    onReplayDrill = viewModel::replayCurrentDrill,
                    onExitDrill = viewModel::exitDrill,
                )
            }
        }
    }
}
