package com.example

import com.example.data.ScenarioDataset
import com.example.model.DrillCategory
import com.example.model.LearnerStats
import com.example.model.ScenarioPack
import com.example.model.ThemePreset
import com.example.viewmodel.VIP_UNLOCK_CODE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SandcatPulseSanityTest {

    @Test
    fun datasetHas15ValidBilingualScenariosWith10FreeAnd5Vip() {
        val all = ScenarioDataset.allScenarios
        assertEquals(15, all.size)
        assertEquals(10, all.count { it.packId == ScenarioPack.FREE })
        assertEquals(5, all.count { it.packId == ScenarioPack.VIP })

        DrillCategory.entries.forEach { category ->
            val catItems = all.filter { it.category == category }
            assertEquals("Category ${category.id} must have 3 scenarios", 3, catItems.size)
            assertEquals(2, catItems.count { it.packId == ScenarioPack.FREE })
            assertEquals(1, catItems.count { it.packId == ScenarioPack.VIP })
        }

        all.forEach { scenario ->
            assertTrue(scenario.titleEn.isNotBlank())
            assertTrue(scenario.titleAr.isNotBlank())
            assertTrue(scenario.situationEn.isNotBlank())
            assertEquals(3, scenario.options.size)
            assertEquals(1, scenario.options.count { it.isCorrect })
            scenario.options.forEach { opt ->
                assertTrue(opt.textEn.isNotBlank())
                assertTrue(opt.toneTag.isNotBlank())
                assertTrue(opt.feedbackAr.isNotBlank())
            }
        }
    }

    @Test
    fun themePresetsAndLearnerStatsCalculateCleanly() {
        ThemePreset.entries.forEach { preset ->
            assertEquals(preset, ThemePreset.fromStorageKey(preset.storageKey))
        }
        assertEquals(ThemePreset.BLACK_GOLD, ThemePreset.fromStorageKey("unknown"))

        val emptyStats = LearnerStats()
        assertEquals(0, emptyStats.accuracyPercent)

        val activeStats = LearnerStats(xp = 105, streakDays = 2, totalAnswered = 5, totalCorrect = 4)
        assertEquals(80, activeStats.accuracyPercent)
        assertEquals("SANDCAT-VIP", VIP_UNLOCK_CODE)
    }
}
