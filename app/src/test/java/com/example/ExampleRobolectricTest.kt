package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.CampaignLevels
import com.example.game.GameEngine
import com.example.game.GameState
import com.example.model.AttackType
import com.example.model.RosterData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("World Mobile", appName)
  }

  @Test
  fun `gameState tracks scores combos and level progression correctly`() {
    val state = GameState(RosterData.fighters[0])
    assertEquals(0, state.totalScore)
    assertEquals(1, state.currentLevel.levelNumber)

    // Land hit
    state.recordHit(damage = 20, combo = 3, isSuper = false)
    assertTrue(state.totalScore > 0)
    assertEquals(3, state.currentCombo)

    // Win round
    state.recordRoundVictory(remainingHp = 90, maxHp = 100, remainingTimeSec = 45f)
    assertTrue(state.totalScore > 1000)

    // Win match and advance level
    val hasNext = state.recordMatchVictory()
    assertTrue(hasNext)
    assertEquals(2, state.currentLevel.levelNumber)
  }

  @Test
  fun `campaign has 10 tiers`() {
    assertEquals(10, CampaignLevels.levels.size)
    assertEquals("Persepolis Gates", CampaignLevels.levels[0].title)
    assertEquals("Coliseum of the Abyss", CampaignLevels.levels[9].title)
  }

  @Test
  fun `win streak and fight victories tracking in GameState`() {
    val state = GameState(RosterData.fighters[0])
    assertEquals(0, state.currentWinStreak)
    assertEquals(0, state.bestWinStreak)
    assertEquals(0, state.totalFightVictories)
    assertEquals(0, state.totalFightsPlayed)

    // Win 3 fights in a row
    state.recordFightOutcome(won = true)
    state.recordFightOutcome(won = true)
    state.recordFightOutcome(won = true)

    assertEquals(3, state.currentWinStreak)
    assertEquals(3, state.bestWinStreak)
    assertEquals(3, state.totalFightVictories)
    assertEquals(3, state.totalFightsPlayed)

    // Lose 1 fight
    state.recordFightOutcome(won = false)
    assertEquals(0, state.currentWinStreak)
    assertEquals(3, state.bestWinStreak)
    assertEquals(3, state.totalFightVictories)
    assertEquals(4, state.totalFightsPlayed)

    // Win 1 fight
    state.recordFightOutcome(won = true)
    assertEquals(1, state.currentWinStreak)
    assertEquals(3, state.bestWinStreak)
    assertEquals(4, state.totalFightVictories)
    assertEquals(5, state.totalFightsPlayed)
  }

  @Test
  fun `leaderboard entry serialization and deserialization`() {
    val entry = com.example.model.LeaderboardEntry(
      userId = "user_test123",
      displayName = "ChampionX",
      fighterName = "Xerxes",
      highScore = 25000,
      currentWinStreak = 5,
      bestWinStreak = 8,
      totalVictories = 14,
      totalFights = 16,
      highestCampaignTier = 7
    )

    val map = entry.toMap()
    assertEquals("user_test123", map["userId"])
    assertEquals("ChampionX", map["displayName"])
    assertEquals(25000, map["highScore"])
    assertEquals(5, map["currentWinStreak"])
    assertEquals(8, map["bestWinStreak"])
    assertEquals(14, map["totalVictories"])

    val parsed = com.example.model.LeaderboardEntry.fromMap("user_test123", map)
    assertEquals(entry.userId, parsed.userId)
    assertEquals(entry.displayName, parsed.displayName)
    assertEquals(entry.highScore, parsed.highScore)
    assertEquals(entry.bestWinStreak, parsed.bestWinStreak)
    assertEquals(entry.totalVictories, parsed.totalVictories)
  }
}
