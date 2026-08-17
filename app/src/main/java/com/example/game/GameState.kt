package com.example.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.model.AttackType
import com.example.model.Fighter
import com.example.model.RosterData
import com.example.model.Stage
import com.example.model.StageData

/**
 * Encapsulated Game Level definition with progressive scaling and objectives.
 */
data class GameLevel(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val opponent: Fighter,
    val stage: Stage,
    val difficulty: CpuDifficulty,
    val hpScale: Float = 1.0f,
    val atkScale: Float = 1.0f,
    val bonusObjective: String = "Complete the match",
    val bonusScore: Int = 1000
)

object CampaignLevels {
    val levels: List<GameLevel> = listOf(
        GameLevel(
            levelNumber = 1,
            title = "Persepolis Gates",
            subtitle = "Persian Vanguard Trial",
            opponent = RosterData.fighters[0], // Xerxes
            stage = StageData.stages[0],
            difficulty = CpuDifficulty.EASY,
            hpScale = 1.0f,
            atkScale = 1.0f,
            bonusObjective = "Land a 3+ Hit Combo",
            bonusScore = 1500
        ),
        GameLevel(
            levelNumber = 2,
            title = "Nordic Glacial Pass",
            subtitle = "Northern Sentinel Battle",
            opponent = RosterData.fighters[1], // Tapio
            stage = StageData.stages[1],
            difficulty = CpuDifficulty.EASY,
            hpScale = 1.05f,
            atkScale = 1.05f,
            bonusObjective = "Finish with >50% Health",
            bonusScore = 2000
        ),
        GameLevel(
            levelNumber = 3,
            title = "Highland Standing Stones",
            subtitle = "Scottish Clan Duel",
            opponent = RosterData.fighters[2], // Angus
            stage = StageData.stages[2],
            difficulty = CpuDifficulty.MEDIUM,
            hpScale = 1.10f,
            atkScale = 1.08f,
            bonusObjective = "Block 3 Enemy Attacks",
            bonusScore = 2200
        ),
        GameLevel(
            levelNumber = 4,
            title = "Joseon Imperial Palace",
            subtitle = "Royal Master Confrontation",
            opponent = RosterData.fighters[3], // Joon
            stage = StageData.stages[3],
            difficulty = CpuDifficulty.MEDIUM,
            hpScale = 1.12f,
            atkScale = 1.12f,
            bonusObjective = "Execute a Super Special Attack",
            bonusScore = 2500
        ),
        GameLevel(
            levelNumber = 5,
            title = "Savanna Sunset Ridge",
            subtitle = "Maasai Swift Strike",
            opponent = RosterData.fighters[4], // Otieno
            stage = StageData.stages[4],
            difficulty = CpuDifficulty.MEDIUM,
            hpScale = 1.15f,
            atkScale = 1.15f,
            bonusObjective = "Win in under 50 Seconds",
            bonusScore = 3000
        ),
        GameLevel(
            levelNumber = 6,
            title = "Astral Celestial Spire",
            subtitle = "Arcane Dimension Breach",
            opponent = RosterData.fighters[5], // Aldric
            stage = StageData.stages[5],
            difficulty = CpuDifficulty.HARD,
            hpScale = 1.20f,
            atkScale = 1.20f,
            bonusObjective = "Land a 5+ Hit Combo",
            bonusScore = 3500
        ),
        GameLevel(
            levelNumber = 7,
            title = "Temple of the Sun God",
            subtitle = "Pharaoh's High Guardian",
            opponent = RosterData.fighters[6], // Seneb
            stage = StageData.stages[6],
            difficulty = CpuDifficulty.HARD,
            hpScale = 1.22f,
            atkScale = 1.22f,
            bonusObjective = "Score a Flawless Round",
            bonusScore = 4000
        ),
        GameLevel(
            levelNumber = 8,
            title = "Noir Metropolis 1942",
            subtitle = "Temporal Shadow Assassin",
            opponent = RosterData.fighters[7], // Kade
            stage = StageData.stages[7],
            difficulty = CpuDifficulty.HARD,
            hpScale = 1.25f,
            atkScale = 1.28f,
            bonusObjective = "Finish opponent with Special Move",
            bonusScore = 4500
        ),
        GameLevel(
            levelNumber = 9,
            title = "Brazilian Octagon",
            subtitle = "Modern Combat Apex",
            opponent = RosterData.fighters[9], // Renzo
            stage = StageData.stages[8],
            difficulty = CpuDifficulty.MASTER,
            hpScale = 1.30f,
            atkScale = 1.32f,
            bonusObjective = "Win with >70% Health",
            bonusScore = 5000
        ),
        GameLevel(
            levelNumber = 10,
            title = "Coliseum of the Abyss",
            subtitle = "Grand Champion Berserker",
            opponent = RosterData.fighters[8], // Gorm
            stage = StageData.stages[8],
            difficulty = CpuDifficulty.MASTER,
            hpScale = 1.40f,
            atkScale = 1.40f,
            bonusObjective = "Grand Victory - Defeat the Champion",
            bonusScore = 10000
        )
    )
}

/**
 * Robust, centralized Game State container that tracks score, levels,
 * stats, health, and match progression.
 */
class GameState(
    initialPlayerFighter: Fighter = RosterData.fighters[0]
) {
    // Player Fighter selection
    var playerFighter by mutableStateOf(initialPlayerFighter)

    // Level progression
    var currentLevelIndex by mutableIntStateOf(0)
    val currentLevel: GameLevel
        get() = CampaignLevels.levels[currentLevelIndex.coerceIn(0, CampaignLevels.levels.size - 1)]

    var highestLevelUnlocked by mutableIntStateOf(1)
    var isCampaignCompleted by mutableStateOf(false)

    // Scoring & Statistics
    var totalScore by mutableIntStateOf(0)
    var highScore by mutableIntStateOf(0)
    var currentLevelScore by mutableIntStateOf(0)
    var lastRoundBonus by mutableIntStateOf(0)

    var currentCombo by mutableIntStateOf(0)
    var maxComboRecord by mutableIntStateOf(0)
    var totalHitsLanded by mutableIntStateOf(0)
    var totalDamageDealt by mutableIntStateOf(0)
    var totalKOs by mutableIntStateOf(0)
    var flawlessRounds by mutableIntStateOf(0)
    var specialsExecuted by mutableIntStateOf(0)

    // Win streaks and fight victories
    var currentWinStreak by mutableIntStateOf(0)
    var bestWinStreak by mutableIntStateOf(0)
    var totalFightVictories by mutableIntStateOf(0)
    var totalFightsPlayed by mutableIntStateOf(0)

    // Audio options
    var isBgmEnabled by mutableStateOf(true)
    var isSfxEnabled by mutableStateOf(true)

    fun recordHit(damage: Int, combo: Int, isSuper: Boolean) {
        currentCombo = combo
        if (combo > maxComboRecord) {
            maxComboRecord = combo
        }
        totalHitsLanded++
        totalDamageDealt += damage
        if (isSuper) specialsExecuted++

        val hitPoints = (damage * 10) + (combo * 25) + if (isSuper) 300 else 0
        currentLevelScore += hitPoints
        totalScore += hitPoints
    }

    fun recordRoundVictory(remainingHp: Int, maxHp: Int, remainingTimeSec: Float): Int {
        val hpPercent = (remainingHp.toFloat() / maxHp.toFloat())
        val isFlawless = hpPercent >= 0.99f
        if (isFlawless) flawlessRounds++

        val hpBonus = (hpPercent * 1000).toInt()
        val timeBonus = (remainingTimeSec * 30).toInt()
        val flawlessBonus = if (isFlawless) 2500 else 0

        val roundPoints = 1500 + hpBonus + timeBonus + flawlessBonus
        lastRoundBonus = roundPoints
        currentLevelScore += roundPoints
        totalScore += roundPoints

        if (totalScore > highScore) {
            highScore = totalScore
        }
        return roundPoints
    }

    fun recordMatchVictory(): Boolean {
        totalKOs++
        val levelBonus = currentLevel.bonusScore
        currentLevelScore += levelBonus
        totalScore += levelBonus

        if (totalScore > highScore) {
            highScore = totalScore
        }

        if (currentLevelIndex + 1 < CampaignLevels.levels.size) {
            currentLevelIndex++
            if (currentLevelIndex + 1 > highestLevelUnlocked) {
                highestLevelUnlocked = currentLevelIndex + 1
            }
            return true
        } else {
            isCampaignCompleted = true
            return false
        }
    }

    fun recordFightOutcome(won: Boolean) {
        totalFightsPlayed++
        if (won) {
            totalFightVictories++
            currentWinStreak++
            if (currentWinStreak > bestWinStreak) {
                bestWinStreak = currentWinStreak
            }
        } else {
            currentWinStreak = 0
        }
    }

    fun resetCampaign() {
        currentLevelIndex = 0
        totalScore = 0
        currentLevelScore = 0
        currentCombo = 0
    }

    fun setLevel(levelNum: Int) {
        currentLevelIndex = (levelNum - 1).coerceIn(0, CampaignLevels.levels.size - 1)
        currentLevelScore = 0
    }
}
