package com.example.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

data class LearnerStats(
    val xp: Int = 0,
    val streakDays: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val lastCompletedDate: String = "",
) {
    val accuracyPercent: Int
        get() = if (totalAnswered <= 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
}

enum class ToneGoal(@StringRes val labelRes: Int) {
    FORMAL(R.string.tone_formal),
    NATURAL(R.string.tone_natural),
    FIRM(R.string.tone_firm),
    POLITE(R.string.tone_polite),
}

enum class ScenarioPack(val id: String) {
    FREE("free"),
    VIP("vip"),
}

data class ScenarioOption(
    val id: String,
    val textEn: String,
    val isCorrect: Boolean,
    val toneTag: String,
    val feedbackAr: String,
)

data class ScenarioItem(
    val id: String,
    val category: DrillCategory,
    val titleEn: String,
    val titleAr: String,
    val situationEn: String,
    val toneGoal: ToneGoal,
    val options: List<ScenarioOption>,
    val packId: ScenarioPack = ScenarioPack.FREE,
) {
    val isVip: Boolean get() = packId == ScenarioPack.VIP
    val correctOption: ScenarioOption get() = options.first { it.isCorrect }
}

data class MistakeRecord(
    val scenarioId: String,
    val chosenOptionId: String,
    val chosenToneTag: String,
    val timestampMillis: Long,
    val isResolved: Boolean = false,
)

enum class DrillCategory(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val arabicLabelRes: Int,
    @StringRes val hintRes: Int,
    val icon: ImageVector,
    val isFeaturedWide: Boolean = false,
) {
    COMPLAINTS(
        id = "complaints",
        titleRes = R.string.cat_complaints,
        arabicLabelRes = R.string.cat_complaints_ar,
        hintRes = R.string.cat_complaints_hint,
        icon = Icons.Rounded.ReportProblem,
    ),
    INTERVIEWS(
        id = "interviews",
        titleRes = R.string.cat_interviews,
        arabicLabelRes = R.string.cat_interviews_ar,
        hintRes = R.string.cat_interviews_hint,
        icon = Icons.Rounded.WorkOutline,
    ),
    REQUESTS(
        id = "requests",
        titleRes = R.string.cat_requests,
        arabicLabelRes = R.string.cat_requests_ar,
        hintRes = R.string.cat_requests_hint,
        icon = Icons.Rounded.RecordVoiceOver,
    ),
    APOLOGIES(
        id = "apologies",
        titleRes = R.string.cat_apologies,
        arabicLabelRes = R.string.cat_apologies_ar,
        hintRes = R.string.cat_apologies_hint,
        icon = Icons.Rounded.Handshake,
    ),
    DEBATES(
        id = "debates",
        titleRes = R.string.cat_debates,
        arabicLabelRes = R.string.cat_debates_ar,
        hintRes = R.string.cat_debates_hint,
        icon = Icons.Rounded.Forum,
        isFeaturedWide = true,
    );

    companion object {
        fun fromId(id: String?): DrillCategory? = entries.firstOrNull { it.id == id }
    }
}

enum class BottomTab(
    val route: String,
    @StringRes val labelRes: Int,
    @StringRes val arabicLabelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(
        route = Routes.HOME,
        labelRes = R.string.nav_home,
        arabicLabelRes = R.string.nav_home_ar,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home",
    ),
    CATEGORIES(
        route = Routes.CATEGORIES,
        labelRes = R.string.nav_categories,
        arabicLabelRes = R.string.nav_categories_ar,
        selectedIcon = Icons.Rounded.Category,
        unselectedIcon = Icons.Outlined.Category,
        testTag = "nav_tab_categories",
    ),
    MISTAKES(
        route = Routes.MISTAKES,
        labelRes = R.string.nav_mistakes,
        arabicLabelRes = R.string.nav_mistakes_ar,
        selectedIcon = Icons.Rounded.ErrorOutline,
        unselectedIcon = Icons.Outlined.ErrorOutline,
        testTag = "nav_tab_mistakes",
    ),
    SETTINGS(
        route = Routes.SETTINGS,
        labelRes = R.string.nav_settings,
        arabicLabelRes = R.string.nav_settings_ar,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings",
    ),
}

object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val MISTAKES = "mistakes"
    const val SETTINGS = "settings"

    const val DRILL_ARG_MODE = "mode"
    const val DRILL_ARG_TARGET = "targetId"
    const val DRILL_ROUTE = "drill/{$DRILL_ARG_MODE}/{$DRILL_ARG_TARGET}"

    const val MODE_MIXED = "mixed"
    const val MODE_CATEGORY = "category"
    const val MODE_SINGLE = "single"

    fun mixedDrillRoute(): String = "drill/$MODE_MIXED/all"
    fun categoryDrillRoute(categoryId: String): String = "drill/$MODE_CATEGORY/$categoryId"
    fun singleScenarioRoute(scenarioId: String): String = "drill/$MODE_SINGLE/$scenarioId"
}
