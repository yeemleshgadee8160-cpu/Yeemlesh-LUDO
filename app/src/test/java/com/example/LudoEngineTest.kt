package com.example

import com.example.game.LudoBoardGeometry
import com.example.game.LudoColor
import com.example.game.LudoEngine
import com.example.game.Player
import com.example.game.Token
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

  @Test
  fun boardTrackHas52UniqueCellsAndProperStartIndices() {
    assertEquals(52, LudoBoardGeometry.mainTrack.size)
    assertEquals(52, LudoBoardGeometry.mainTrack.toSet().size)
    LudoColor.entries.forEach { color ->
      assertTrue(color.startTrackIndex in LudoBoardGeometry.safeTrackIndices)
      val turnInIdx = (color.startTrackIndex + 50) % 52
      val turnIn = LudoBoardGeometry.mainTrack[turnInIdx]
      val firstHomeCol = LudoBoardGeometry.homeColumns.getValue(color).first()
      val manhattan = kotlin.math.abs(turnIn.row - firstHomeCol.row) + kotlin.math.abs(turnIn.col - firstHomeCol.col)
      assertEquals("Home column entry for $color must be adjacent to turn-in cell", 1f, manhattan, 0.01f)
    }
  }

  @Test
  fun tokenOnlyExitsYardOnSix() {
    val player = Player(color = LudoColor.RED, isBot = false)
    assertTrue(LudoEngine.getMovableTokenIds(player, 1).isEmpty())
    assertTrue(LudoEngine.getMovableTokenIds(player, 5).isEmpty())
    assertEquals(setOf(0, 1, 2, 3), LudoEngine.getMovableTokenIds(player, 6))
  }

  @Test
  fun exactRollRequiredToEnterHome() {
    val tokenAt54 = Token(id = 0, color = LudoColor.RED, progress = 54)
    assertTrue(LudoEngine.canTokenMove(tokenAt54, 2))
    assertFalse(LudoEngine.canTokenMove(tokenAt54, 3))
    assertFalse(LudoEngine.canTokenMove(tokenAt54, 6))
  }

  @Test
  fun captureSendsOpponentToYardAndGrantsBonusRoll() {
    val red = Player(
      color = LudoColor.RED,
      isBot = false,
      tokens = listOf(
        Token(0, LudoColor.RED, progress = 2), // track index 2
        Token(1, LudoColor.RED),
        Token(2, LudoColor.RED),
        Token(3, LudoColor.RED),
      ),
    )
    // Green starts at 13, so progress 43 -> (13 + 43) % 52 = 4 (non-safe!)
    val green = Player(
      color = LudoColor.GREEN,
      isBot = true,
      tokens = listOf(
        Token(0, LudoColor.GREEN, progress = 43),
        Token(1, LudoColor.GREEN),
        Token(2, LudoColor.GREEN),
        Token(3, LudoColor.GREEN),
      ),
    )
    val outcome = LudoEngine.applyMove(listOf(red, green), playerIndex = 0, tokenId = 0, diceValue = 2)
    assertEquals(listOf(LudoColor.GREEN to 0), outcome.capturedTokens)
    assertTrue(outcome.earnedBonusRoll)
    assertTrue(outcome.updatedPlayers[1].tokens[0].isInYard)
  }

  @Test
  fun safeStarSquarePreventsCapture() {
    val red = Player(
      color = LudoColor.RED,
      isBot = false,
      tokens = listOf(Token(0, LudoColor.RED, progress = 6)), // moves to 8 (star safe!)
    )
    val green = Player(
      color = LudoColor.GREEN,
      isBot = true,
      tokens = listOf(Token(0, LudoColor.GREEN, progress = 47)), // (13 + 47) % 52 = 8
    )
    val outcome = LudoEngine.applyMove(listOf(red, green), playerIndex = 0, tokenId = 0, diceValue = 2)
    assertTrue(outcome.capturedTokens.isEmpty())
    assertFalse(outcome.earnedBonusRoll)
    assertEquals(47, outcome.updatedPlayers[1].tokens[0].progress)
  }

  @Test
  fun finishingFourthTokenDeclaresRankOne() {
    val red = Player(
      color = LudoColor.RED,
      isBot = false,
      tokens = listOf(
        Token(0, LudoColor.RED, progress = 56),
        Token(1, LudoColor.RED, progress = 56),
        Token(2, LudoColor.RED, progress = 56),
        Token(3, LudoColor.RED, progress = 53),
      ),
    )
    val yellow = Player(color = LudoColor.YELLOW, isBot = true)
    val outcome = LudoEngine.applyMove(listOf(red, yellow), playerIndex = 0, tokenId = 3, diceValue = 3)
    assertTrue(outcome.reachedHome)
    assertEquals(1, outcome.playerJustFinishedRank)
    assertEquals(1, outcome.updatedPlayers[0].finishRank)
    assertFalse(outcome.earnedBonusRoll)
  }
}
