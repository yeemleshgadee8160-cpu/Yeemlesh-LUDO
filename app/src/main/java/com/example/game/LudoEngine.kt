package com.example.game

import com.example.R

data class MoveOutcome(
  val updatedPlayers: List<Player>,
  val movedToken: Token,
  val capturedTokens: List<Pair<LudoColor, Int>>,
  val reachedHome: Boolean,
  val playerJustFinishedRank: Int?,
  val earnedBonusRoll: Boolean,
  val pathCoords: List<BoardCoord>,
  val statusMessage: StatusMessage?,
)

object LudoEngine {

  fun createPlayers(playerCount: Int, seatBots: Map<LudoColor, Boolean>): List<Player> {
    val activeColors = LudoColor.activeColorsForCount(playerCount)
    return activeColors.map { color ->
      Player(
        color = color,
        isBot = seatBots[color] ?: false,
      )
    }
  }

  fun getMovableTokenIds(player: Player, diceValue: Int): Set<Int> {
    if (player.hasFinished) return emptySet()
    return player.tokens
      .filter { canTokenMove(it, diceValue) }
      .map { it.id }
      .toSet()
  }

  fun canTokenMove(token: Token, diceValue: Int): Boolean {
    if (diceValue !in 1..6) return false
    return when {
      token.isInYard -> diceValue == 6
      token.isHome -> false
      else -> token.progress + diceValue <= Token.HOME_PROGRESS
    }
  }

  fun nextProgress(token: Token, diceValue: Int): Int {
    return if (token.isInYard) 0 else token.progress + diceValue
  }

  fun buildPathCoords(token: Token, diceValue: Int): List<BoardCoord> {
    if (token.isInYard) {
      return listOf(LudoBoardGeometry.cellCenterForProgress(token.color, token.id, 0))
    }
    val target = token.progress + diceValue
    return ((token.progress + 1)..target).map { step ->
      LudoBoardGeometry.cellCenterForProgress(token.color, token.id, step)
    }
  }

  fun applyMove(
    players: List<Player>,
    playerIndex: Int,
    tokenId: Int,
    diceValue: Int,
  ): MoveOutcome {
    val activePlayer = players[playerIndex]
    val movingToken = activePlayer.tokens.first { it.id == tokenId }
    val targetProgress = nextProgress(movingToken, diceValue)
    val updatedMovingToken = movingToken.copy(progress = targetProgress)
    val pathCoords = buildPathCoords(movingToken, diceValue)

    val captured = mutableListOf<Pair<LudoColor, Int>>()
    val targetTrackIndex = updatedMovingToken.trackIndex
    val isSafeDestination = targetTrackIndex != null && targetTrackIndex in LudoBoardGeometry.safeTrackIndices

    val afterCapturePlayers = players.map { player ->
      if (player.color == activePlayer.color) {
        player.copy(
          tokens = player.tokens.map { if (it.id == tokenId) updatedMovingToken else it },
        )
      } else if (targetTrackIndex != null && !isSafeDestination) {
        val updatedOpponentTokens = player.tokens.map { oppToken ->
          if (oppToken.trackIndex == targetTrackIndex) {
            captured.add(player.color to oppToken.id)
            oppToken.copy(progress = -1)
          } else {
            oppToken
          }
        }
        player.copy(tokens = updatedOpponentTokens)
      } else {
        player
      }
    }

    val reachedHome = targetProgress == Token.HOME_PROGRESS
    val updatedActive = afterCapturePlayers[playerIndex]
    val existingFinishedCount = players.count { it.hasFinished }
    val playerJustFinishedRank = if (!activePlayer.hasFinished && updatedActive.homeCount == 4) {
      existingFinishedCount + 1
    } else {
      null
    }

    val finalPlayers = if (playerJustFinishedRank != null) {
      afterCapturePlayers.mapIndexed { index, p ->
        if (index == playerIndex) p.copy(finishRank = playerJustFinishedRank) else p
      }
    } else {
      afterCapturePlayers
    }

    val bonusFromCapture = captured.isNotEmpty()
    val bonusFromSix = diceValue == 6
    val earnedBonusRoll = playerJustFinishedRank == null && (bonusFromCapture || reachedHome || bonusFromSix)

    val statusMessage = when {
      playerJustFinishedRank != null -> StatusMessage(
        textRes = R.string.status_player_finished,
        formatArgs = listOf(activePlayer.color.nameRes, playerJustFinishedRank),
        accentColor = activePlayer.color,
      )
      bonusFromCapture -> StatusMessage(
        textRes = R.string.status_captured,
        accentColor = activePlayer.color,
      )
      reachedHome -> StatusMessage(
        textRes = R.string.status_reached_home,
        accentColor = activePlayer.color,
      )
      bonusFromSix -> StatusMessage(
        textRes = R.string.status_bonus_six,
        accentColor = activePlayer.color,
      )
      else -> null
    }

    return MoveOutcome(
      updatedPlayers = finalPlayers,
      movedToken = updatedMovingToken,
      capturedTokens = captured,
      reachedHome = reachedHome,
      playerJustFinishedRank = playerJustFinishedRank,
      earnedBonusRoll = earnedBonusRoll,
      pathCoords = pathCoords,
      statusMessage = statusMessage,
    )
  }

  fun nextActivePlayerIndex(players: List<Player>, currentIndex: Int): Int {
    if (players.isEmpty()) return 0
    for (offset in 1..players.size) {
      val candidate = (currentIndex + offset) % players.size
      if (!players[candidate].hasFinished) return candidate
    }
    return currentIndex
  }

  /**
   * Smart tactical scoring for bot moves so solo matches feel engaging and fair.
   */
  fun chooseBotToken(players: List<Player>, playerIndex: Int, diceValue: Int): Int {
    val player = players[playerIndex]
    val movable = getMovableTokenIds(player, diceValue)
    if (movable.size == 1) return movable.first()

    val opponentTrackIndices = players
      .filter { it.color != player.color }
      .flatMap { opp -> opp.tokens.mapNotNull { it.trackIndex } }

    return movable.maxBy { tokenId ->
      val token = player.tokens.first { it.id == tokenId }
      val targetProgress = nextProgress(token, diceValue)
      var score = 0

      // 1. Finishing a token home is highest priority
      if (targetProgress == Token.HOME_PROGRESS) score += 1000

      // 2. Capturing an opponent token
      val targetTrack = if (targetProgress in 0..50) {
        (player.color.startTrackIndex + targetProgress) % Token.TRACK_LENGTH
      } else {
        null
      }
      val isSafeTarget = targetTrack != null && targetTrack in LudoBoardGeometry.safeTrackIndices
      if (targetTrack != null && !isSafeTarget) {
        val captures = opponentTrackIndices.count { it == targetTrack }
        score += captures * 650
      }

      // 3. Bring a token out of yard when rolling 6
      if (token.isInYard && diceValue == 6) {
        score += 420
      }

      // 4. Entering the protected home column
      if (!token.isInHomeColumn && targetProgress in 51..55) {
        score += 320
      }

      // 5. Landing on a safe star/start square
      if (isSafeTarget) {
        score += 220
      }

      // 6. Escaping nearby danger (opponent 1..6 steps behind)
      val currentTrack = token.trackIndex
      if (currentTrack != null && currentTrack !in LudoBoardGeometry.safeTrackIndices) {
        val inDanger = opponentTrackIndices.any { oppIdx ->
          val dist = (currentTrack - oppIdx + Token.TRACK_LENGTH) % Token.TRACK_LENGTH
          dist in 1..6
        }
        if (inDanger) score += 180
      }

      // 7. Avoid stepping directly in front of an opponent unless safe
      if (targetTrack != null && !isSafeTarget) {
        val futureDanger = opponentTrackIndices.any { oppIdx ->
          val dist = (targetTrack - oppIdx + Token.TRACK_LENGTH) % Token.TRACK_LENGTH
          dist in 1..6
        }
        if (futureDanger) score -= 120
      }

      // 8. Slight preference to advance further-along tokens
      score += targetProgress * 2

      // 9. Avoid breaking a safe stack on own square unless beneficial
      if (currentTrack != null && player.tokens.count { it.trackIndex == currentTrack } > 1 && isSafeTarget) {
        score += 10
      }

      score
    }
  }

  /**
   * Returns true if all movable tokens are indistinguishable (same cell position),
   * so we can smoothly auto-move instead of making the player tap unnecessarily.
   */
  fun hasSingleDistinctMove(player: Player, movableIds: Set<Int>): Boolean {
    if (movableIds.size <= 1) return movableIds.size == 1
    val distinctPositions = movableIds
      .map { id -> player.tokens.first { it.id == id } }
      .map { token ->
        when {
          token.isInYard -> "yard"
          token.isHome -> "home"
          else -> "progress:${token.progress}"
        }
      }
      .toSet()
    return distinctPositions.size == 1
  }
}
