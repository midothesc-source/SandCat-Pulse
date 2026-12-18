package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedAppData
import com.example.data.ScenarioDataset
import com.example.data.ThemeRepository
import com.example.model.DrillCategory
import com.example.model.LearnerStats
import com.example.model.MistakeRecord
import com.example.model.Routes
import com.example.model.ScenarioItem
import com.example.model.ScenarioOption
import com.example.model.ThemePreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val DRILL_DURATION_SECONDS = 60
const val XP_CORRECT_ANSWER = 25
const val XP_ATTEMPT_ANSWER = 5
const val VIP_UNLOCK_CODE = "SANDCAT-VIP"

data class DrillQuestion(
    val scenario: ScenarioItem,
    val shuffledOptions: List<ScenarioOption>,
)

data class DrillSessionState(
    val mode: String = Routes.MODE_MIXED,
    val targetId: String = "all",
    val categoryFilter: DrillCategory? = null,
    val questions: List<DrillQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionId: String? = null,
    val remainingSeconds: Int = DRILL_DURATION_SECONDS,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val endedByTimer: Boolean = false,
    val answeredCount: Int = 0,
    val correctCount: Int = 0,
    val sessionXp: Int = 0,
    val weakToneTags: List<String> = emptyList(),
) {
    val currentQuestion: DrillQuestion?
        get() = questions.getOrNull(currentIndex)

    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && currentIndex >= questions.lastIndex

    val sessionAccuracyPercent: Int
        get() = if (answeredCount <= 0) 0 else ((correctCount * 100f) / answeredCount).toInt()

    val isUrgent: Boolean
        get() = !isFinished && !isPaused && remainingSeconds in 1..10
}

data class MainUiState(
    val selectedTheme: ThemePreset = ThemePreset.BLACK_GOLD,
    val stats: LearnerStats = LearnerStats(),
    val mistakes: List<MistakeRecord> = emptyList(),
    val isVipUnlocked: Boolean = false,
    val autoPronounceEnabled: Boolean = false,
    val categories: List<DrillCategory> = DrillCategory.entries,
    val allScenarios: List<ScenarioItem> = ScenarioDataset.allScenarios,
    val isThemeSheetOpen: Boolean = false,
    val isVipModalOpen: Boolean = false,
    val vipCodeError: Boolean = false,
    val drillSession: DrillSessionState = DrillSessionState(),
)

private data class ModalUiFlags(
    val isThemeSheetOpen: Boolean = false,
    val isVipModalOpen: Boolean = false,
    val vipCodeError: Boolean = false,
)

class MainViewModel(
    private val themeRepository: ThemeRepository,
) : ViewModel() {

    private val modalFlags = MutableStateFlow(ModalUiFlags())
    private val drillSessionFlow = MutableStateFlow(DrillSessionState())
    private var latestPersisted = PersistedAppData()
    private var timerJob: Job? = null

    val uiState: StateFlow<MainUiState> = combine(
        themeRepository.appData,
        modalFlags,
        drillSessionFlow,
    ) { persisted, modals, drill ->
        latestPersisted = persisted
        MainUiState(
            selectedTheme = persisted.themePreset,
            stats = persisted.stats,
            mistakes = persisted.mistakes,
            isVipUnlocked = persisted.isVipUnlocked,
            autoPronounceEnabled = persisted.autoPronounceEnabled,
            categories = DrillCategory.entries,
            allScenarios = ScenarioDataset.allScenarios,
            isThemeSheetOpen = modals.isThemeSheetOpen,
            isVipModalOpen = modals.isVipModalOpen,
            vipCodeError = modals.vipCodeError,
            drillSession = drill,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    // --- Theme, Audio & Modals ---
    fun selectTheme(preset: ThemePreset) {
        viewModelScope.launch {
            themeRepository.saveTheme(preset)
        }
    }

    fun setAutoPronounce(enabled: Boolean) {
        viewModelScope.launch {
            themeRepository.setAutoPronounce(enabled)
        }
    }

    fun openThemeSheet() {
        modalFlags.update { it.copy(isThemeSheetOpen = true) }
    }

    fun dismissThemeSheet() {
        modalFlags.update { it.copy(isThemeSheetOpen = false) }
    }

    fun openVipModal() {
        modalFlags.update { it.copy(isVipModalOpen = true, vipCodeError = false) }
    }

    fun dismissVipModal() {
        modalFlags.update { it.copy(isVipModalOpen = false, vipCodeError = false) }
    }

    fun clearVipError() {
        modalFlags.update { it.copy(vipCodeError = false) }
    }

    fun submitVipCode(rawCode: String) {
        if (rawCode.trim().equals(VIP_UNLOCK_CODE, ignoreCase = true)) {
            viewModelScope.launch {
                themeRepository.setVipUnlocked(true)
            }
            // Keep modal open to display VIP confirmation state with test-reset option
            modalFlags.update { it.copy(vipCodeError = false) }
        } else {
            modalFlags.update { it.copy(vipCodeError = true) }
        }
    }

    fun lockVipForTesting() {
        viewModelScope.launch {
            themeRepository.setVipUnlocked(false)
        }
        modalFlags.update { it.copy(vipCodeError = false) }
    }

    fun clearResolvedMistakes() {
        viewModelScope.launch {
            themeRepository.clearResolvedMistakes()
        }
    }

    fun recordFocusedMistakeAttempt(
        scenarioId: String,
        option: ScenarioOption,
    ) {
        val xpAwarded = if (option.isCorrect) XP_CORRECT_ANSWER else XP_ATTEMPT_ANSWER
        viewModelScope.launch {
            themeRepository.recordAnswer(
                scenarioId = scenarioId,
                chosenOptionId = option.id,
                chosenToneTag = option.toneTag,
                isCorrect = option.isCorrect,
                xpAwarded = xpAwarded,
            )
            themeRepository.recordDrillCompletion()
        }
    }

    fun buildBackupJson(): String {
        val current = uiState.value
        return com.example.data.ProgressBackupCodec.encodeToJson(
            PersistedAppData(
                themePreset = current.selectedTheme,
                stats = current.stats,
                mistakes = current.mistakes,
                isVipUnlocked = current.isVipUnlocked,
                autoPronounceEnabled = current.autoPronounceEnabled,
            )
        )
    }

    fun importBackupJson(rawJson: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = themeRepository.importBackupJson(rawJson)
            onResult(result.isSuccess)
        }
    }

    fun resetAllData(alsoResetTheme: Boolean) {
        viewModelScope.launch {
            themeRepository.resetAllData(alsoResetTheme)
        }
    }

    // --- 60-Second Drill Engine ---
    fun startDrill(mode: String, targetId: String) {
        timerJob?.cancel()
        val isVip = uiState.value.isVipUnlocked || latestPersisted.isVipUnlocked

        val categoryFilter = if (mode == Routes.MODE_CATEGORY) {
            DrillCategory.fromId(targetId)
        } else {
            null
        }

        val scenarioPool: List<ScenarioItem> = when (mode) {
            Routes.MODE_SINGLE -> {
                val target = ScenarioDataset.byId(targetId)
                if (target != null && (!target.isVip || isVip)) {
                    listOf(target)
                } else {
                    ScenarioDataset.unlockedScenarios(isVip).shuffled()
                }
            }
            Routes.MODE_CATEGORY -> {
                ScenarioDataset.unlockedScenarios(isVip, category = categoryFilter).shuffled()
            }
            else -> {
                ScenarioDataset.unlockedScenarios(isVip).shuffled()
            }
        }

        val questions = scenarioPool.map { item ->
            DrillQuestion(
                scenario = item,
                shuffledOptions = item.options.shuffled(),
            )
        }

        drillSessionFlow.value = DrillSessionState(
            mode = mode,
            targetId = targetId,
            categoryFilter = categoryFilter,
            questions = questions,
            currentIndex = 0,
            selectedOptionId = null,
            remainingSeconds = DRILL_DURATION_SECONDS,
            isPaused = false,
            isFinished = questions.isEmpty(),
            endedByTimer = false,
        )

        if (questions.isNotEmpty()) {
            startTimerLoop()
        }
    }

    fun togglePauseDrill() {
        val current = drillSessionFlow.value
        if (current.isFinished) return
        val nextPaused = !current.isPaused
        drillSessionFlow.update { it.copy(isPaused = nextPaused) }
    }

    fun selectDrillOption(option: ScenarioOption) {
        val session = drillSessionFlow.value
        val question = session.currentQuestion ?: return
        if (session.isFinished || session.isPaused || session.selectedOptionId != null) return

        val xpAwarded = if (option.isCorrect) XP_CORRECT_ANSWER else XP_ATTEMPT_ANSWER
        val updatedWeakTones = if (option.isCorrect) {
            session.weakToneTags
        } else {
            session.weakToneTags + option.toneTag
        }

        drillSessionFlow.update {
            it.copy(
                selectedOptionId = option.id,
                answeredCount = it.answeredCount + 1,
                correctCount = it.correctCount + if (option.isCorrect) 1 else 0,
                sessionXp = it.sessionXp + xpAwarded,
                weakToneTags = updatedWeakTones,
            )
        }

        viewModelScope.launch {
            themeRepository.recordAnswer(
                scenarioId = question.scenario.id,
                chosenOptionId = option.id,
                chosenToneTag = option.toneTag,
                isCorrect = option.isCorrect,
                xpAwarded = xpAwarded,
            )
        }
    }

    fun nextSituation() {
        val session = drillSessionFlow.value
        if (session.isFinished) return
        if (session.currentIndex + 1 < session.questions.size) {
            drillSessionFlow.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionId = null,
                )
            }
        } else {
            finishDrill(endedByTimer = false)
        }
    }

    fun replayCurrentDrill() {
        val current = drillSessionFlow.value
        startDrill(mode = current.mode, targetId = current.targetId)
    }

    fun exitDrill() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = drillSessionFlow.value
                if (current.isFinished) break
                if (current.isPaused) continue

                val nextSeconds = (current.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSeconds <= 0) {
                    drillSessionFlow.update { it.copy(remainingSeconds = 0) }
                    finishDrill(endedByTimer = true)
                    break
                } else {
                    drillSessionFlow.update { it.copy(remainingSeconds = nextSeconds) }
                }
            }
        }
    }

    private fun finishDrill(endedByTimer: Boolean) {
        timerJob?.cancel()
        timerJob = null
        val session = drillSessionFlow.value
        if (session.isFinished) return

        drillSessionFlow.update {
            it.copy(
                isFinished = true,
                isPaused = false,
                endedByTimer = endedByTimer,
            )
        }

        if (session.answeredCount > 0 || endedByTimer) {
            viewModelScope.launch {
                themeRepository.recordDrillCompletion()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val themeRepository: ThemeRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(themeRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
