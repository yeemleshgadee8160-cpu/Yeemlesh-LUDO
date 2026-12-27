package com.example.game

import androidx.annotation.StringRes
import com.example.R

enum class LudoColor(
  val startTrackIndex: Int,
  @param:StringRes val nameRes: Int,
) {
  RED(startTrackIndex = 0, nameRes = R.string.color_red),
  GREEN(startTrackIndex = 13, nameRes = R.string.color_green),
  YELLOW(startTrackIndex = 26, nameRes = R.string.color_yellow),
  BLUE(startTrackIndex = 39, nameRes = R.string.color_blue);

  companion object {
    fun activeColorsForCount(count: Int): List<LudoColor> = when (count) {
      2 -> listOf(RED, YELLOW)
      3 -> listOf(RED, GREEN, YELLOW)
      else -> listOf(RED, GREEN, YELLOW, BLUE)
    }
  }
}

enum class GameMode {
  PASS_AND_PLAY,
  VS_BOT,
}

enum class AppScreen {
  SETUP,
  GAME,
}

enum class GamePhase {
  WAITING_TO_ROLL,
  ROLLING,
  CHOOSING_TOKEN,
  MOVING_TOKEN,
  NO_MOVES,
  GAME_OVER,
}

data class BoardCoord(
  val row: Float,
  val col: Float,
)

data class Token(
  val id: Int, // 0..3 within player
  val color: LudoColor,
  val progress: Int = -1, // -1 = yard, 0..50 = outer track, 51..55 = home col, 56 = finished home
) {
  val isInYard: Boolean get() = progress == -1
  val isHome: Boolean get() = progress == HOME_PROGRESS
  val isOnTrack: Boolean get() = progress in 0..50
  val isInHomeColumn: Boolean get() = progress in 51..55

  val trackIndex: Int?
    get() = if (isOnTrack) (color.startTrackIndex + progress) % TRACK_LENGTH else null

  companion object {
    const val TRACK_LENGTH = 52
    const val HOME_PROGRESS = 56
  }
}

data class Player(
  val color: LudoColor,
  val isBot: Boolean,
  val tokens: List<Token> = List(4) { Token(id = it, color = color) },
  val finishRank: Int? = null, // 1..4 when finished
) {
  val homeCount: Int get() = tokens.count { it.isHome }
  val hasFinished: Boolean get() = finishRank != null
}

data class StatusMessage(
  @param:StringRes val textRes: Int,
  val formatArgs: List<Any> = emptyList(),
  val accentColor: LudoColor? = null,
)

data class SeatConfig(
  val color: LudoColor,
  val isBot: Boolean,
)

data class GameUiState(
  val screen: AppScreen = AppScreen.SETUP,
  val gameMode: GameMode = GameMode.VS_BOT,
  val playerCount: Int = 4,
  val seatBots: Map<LudoColor, Boolean> = defaultSeatBots(GameMode.VS_BOT),
  val players: List<Player> = emptyList(),
  val currentPlayerIndex: Int = 0,
  val diceValue: Int = 6,
  val displayDiceFace: Int = 6,
  val phase: GamePhase = GamePhase.WAITING_TO_ROLL,
  val consecutiveSixes: Int = 0,
  val movableTokenIds: Set<Int> = emptySet(),
  val lastStatus: StatusMessage? = null,
  val soundAndHapticsEnabled: Boolean = true,
  val showWinnerDialog: Boolean = false,
  val showRulesDialog: Boolean = false,
  val activeMovingTokenKey: Pair<LudoColor, Int>? = null,
  val activeMovingCoord: BoardCoord? = null,
  val moveCount: Int = 0,
) {
  val currentPlayer: Player?
    get() = players.getOrNull(currentPlayerIndex)

  val activeColors: List<LudoColor>
    get() = LudoColor.activeColorsForCount(playerCount)

  val finishedPlayersCount: Int
    get() = players.count { it.hasFinished }

  val unfinishedPlayersCount: Int
    get() = players.count { !it.hasFinished }

  val winner: Player?
    get() = players.minByOrNull { it.finishRank ?: Int.MAX_VALUE }?.takeIf { it.finishRank != null }

  companion object {
    fun defaultSeatBots(mode: GameMode): Map<LudoColor, Boolean> = when (mode) {
      GameMode.PASS_AND_PLAY -> LudoColor.entries.associateWith { false }
      GameMode.VS_BOT -> mapOf(
        LudoColor.RED to false,
        LudoColor.GREEN to true,
        LudoColor.YELLOW to true,
        LudoColor.BLUE to true,
      )
    }
  }
}
