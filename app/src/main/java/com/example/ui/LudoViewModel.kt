package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.game.AppScreen
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.LudoColor
import com.example.game.LudoEngine
import com.example.game.StatusMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class FeedbackEvent {
  DICE_ROLL,
  TOKEN_STEP,
  CAPTURE,
  HOME_REACHED,
  WIN,
  SKIP,
}

class LudoViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private val _feedbackEvents = MutableSharedFlow<FeedbackEvent>(extraBufferCapacity = 8)
  val feedbackEvents: SharedFlow<FeedbackEvent> = _feedbackEvents.asSharedFlow()

  private var turnJob: Job? = null
  private val rng = Random.Default

  fun setGameMode(mode: GameMode) {
    _uiState.update { state ->
      state.copy(
        gameMode = mode,
        seatBots = GameUiState.defaultSeatBots(mode),
      )
    }
  }

  fun setPlayerCount(count: Int) {
    val clamped = count.coerceIn(2, 4)
    _uiState.update { state ->
      state.copy(playerCount = clamped)
    }
  }

  fun toggleSeatBot(color: LudoColor) {
    _uiState.update { state ->
      val updated = state.seatBots.toMutableMap()
      val current = updated[color] ?: false
      updated[color] = !current
      // Keep at least one human player so the user can always play
      val activeColors = LudoColor.activeColorsForCount(state.playerCount)
      if (activeColors.all { updated[it] == true }) {
        return@update state
      }
      state.copy(seatBots = updated)
    }
  }

  fun toggleSoundAndHaptics() {
    _uiState.update { it.copy(soundAndHapticsEnabled = !it.soundAndHapticsEnabled) }
  }

  fun setShowRulesDialog(show: Boolean) {
    _uiState.update { it.copy(showRulesDialog = show) }
  }

  fun startGame() {
    turnJob?.cancel()
    val state = _uiState.value
    val players = LudoEngine.createPlayers(state.playerCount, state.seatBots)
    _uiState.value = state.copy(
      screen = AppScreen.GAME,
      players = players,
      currentPlayerIndex = 0,
      diceValue = 6,
      displayDiceFace = 6,
      phase = GamePhase.WAITING_TO_ROLL,
      consecutiveSixes = 0,
      movableTokenIds = emptySet(),
      lastStatus = StatusMessage(R.string.status_roll_prompt, accentColor = players.firstOrNull()?.color),
      showWinnerDialog = false,
      activeMovingTokenKey = null,
      activeMovingCoord = null,
      moveCount = 0,
    )
    maybeTriggerBotTurn()
  }

  fun restartGame() {
    startGame()
  }

  fun returnToSetup() {
    turnJob?.cancel()
    _uiState.update {
      it.copy(
        screen = AppScreen.SETUP,
        phase = GamePhase.WAITING_TO_ROLL,
        showWinnerDialog = false,
        activeMovingTokenKey = null,
        activeMovingCoord = null,
        movableTokenIds = emptySet(),
      )
    }
  }

  fun keepPlayingForRemainingRanks() {
    _uiState.update { state ->
      if (state.unfinishedPlayersCount <= 1) {
        return@update state.copy(showWinnerDialog = false)
      }
      val nextIdx = LudoEngine.nextActivePlayerIndex(state.players, state.currentPlayerIndex)
      state.copy(
        showWinnerDialog = false,
        currentPlayerIndex = nextIdx,
        phase = GamePhase.WAITING_TO_ROLL,
        consecutiveSixes = 0,
        movableTokenIds = emptySet(),
        lastStatus = StatusMessage(
          textRes = R.string.status_roll_prompt,
          accentColor = state.players.getOrNull(nextIdx)?.color,
        ),
      )
    }
    maybeTriggerBotTurn()
  }

  fun onDiceTapped() {
    val state = _uiState.value
    if (state.screen != AppScreen.GAME) return
    if (state.phase != GamePhase.WAITING_TO_ROLL) return
    val current = state.currentPlayer ?: return
    if (current.isBot || current.hasFinished) return
    performRoll()
  }

  fun onTokenTapped(tokenId: Int) {
    val state = _uiState.value
    if (state.screen != AppScreen.GAME) return
    if (state.phase != GamePhase.CHOOSING_TOKEN) return
    val current = state.currentPlayer ?: return
    if (current.isBot) return
    if (tokenId !in state.movableTokenIds) return
    executeMove(tokenId)
  }

  private fun maybeTriggerBotTurn() {
    val state = _uiState.value
    if (state.screen != AppScreen.GAME || state.phase != GamePhase.WAITING_TO_ROLL || state.showWinnerDialog) return
    val current = state.currentPlayer ?: return
    if (!current.isBot || current.hasFinished) return

    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      delay(520L)
      performRollInternal()
    }
  }

  private fun performRoll() {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      performRollInternal()
    }
  }

  private suspend fun performRollInternal() {
    val startState = _uiState.value
    val activePlayer = startState.currentPlayer ?: return
    emitFeedback(FeedbackEvent.DICE_ROLL)

    _uiState.update {
      it.copy(
        phase = GamePhase.ROLLING,
        movableTokenIds = emptySet(),
      )
    }

    // Smooth dice tumble cycle
    val tumbleSteps = 6
    repeat(tumbleSteps) {
      val randomFace = rng.nextInt(1, 7)
      _uiState.update { it.copy(displayDiceFace = randomFace) }
      delay(65L)
    }

    val rolled = rng.nextInt(1, 7)
    val newSixStreak = if (rolled == 6) startState.consecutiveSixes + 1 else 0

    // Classic rule: three consecutive 6s skips the turn
    if (newSixStreak >= 3) {
      emitFeedback(FeedbackEvent.SKIP)
      _uiState.update {
        it.copy(
          diceValue = rolled,
          displayDiceFace = rolled,
          consecutiveSixes = 0,
          phase = GamePhase.NO_MOVES,
          lastStatus = StatusMessage(R.string.status_three_sixes, accentColor = activePlayer.color),
        )
      }
      delay(1050L)
      advanceToNextPlayer()
      return
    }

    val movable = LudoEngine.getMovableTokenIds(activePlayer, rolled)
    if (movable.isEmpty()) {
      _uiState.update {
        it.copy(
          diceValue = rolled,
          displayDiceFace = rolled,
          consecutiveSixes = newSixStreak,
          phase = GamePhase.NO_MOVES,
          lastStatus = StatusMessage(R.string.status_no_moves, accentColor = activePlayer.color),
        )
      }
      delay(760L)
      advanceToNextPlayer()
      return
    }

    _uiState.update {
      it.copy(
        diceValue = rolled,
        displayDiceFace = rolled,
        consecutiveSixes = newSixStreak,
        phase = GamePhase.CHOOSING_TOKEN,
        movableTokenIds = movable,
        lastStatus = StatusMessage(
          textRes = R.string.status_choose_token,
          formatArgs = listOf(rolled),
          accentColor = activePlayer.color,
        ),
      )
    }

    if (activePlayer.isBot) {
      delay(420L)
      val chosen = LudoEngine.chooseBotToken(_uiState.value.players, _uiState.value.currentPlayerIndex, rolled)
      executeMoveInternal(chosen)
    } else if (LudoEngine.hasSingleDistinctMove(activePlayer, movable)) {
      // Snappy UX: auto-move when there is only one distinct choice
      delay(340L)
      executeMoveInternal(movable.first())
    }
  }

  private fun executeMove(tokenId: Int) {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      executeMoveInternal(tokenId)
    }
  }

  private suspend fun executeMoveInternal(tokenId: Int) {
    val state = _uiState.value
    val playerIdx = state.currentPlayerIndex
    val activePlayer = state.players.getOrNull(playerIdx) ?: return
    val dice = state.diceValue

    val outcome = LudoEngine.applyMove(
      players = state.players,
      playerIndex = playerIdx,
      tokenId = tokenId,
      diceValue = dice,
    )

    _uiState.update {
      it.copy(
        phase = GamePhase.MOVING_TOKEN,
        movableTokenIds = emptySet(),
        activeMovingTokenKey = activePlayer.color to tokenId,
        activeMovingCoord = outcome.pathCoords.firstOrNull(),
      )
    }

    // Step-by-step animated hop along the track
    val stepDelay = if (outcome.pathCoords.size > 4) 115L else 145L
    outcome.pathCoords.forEach { coord ->
      _uiState.update { it.copy(activeMovingCoord = coord) }
      emitFeedback(FeedbackEvent.TOKEN_STEP)
      delay(stepDelay)
    }

    if (outcome.capturedTokens.isNotEmpty()) {
      emitFeedback(FeedbackEvent.CAPTURE)
    } else if (outcome.reachedHome) {
      emitFeedback(FeedbackEvent.HOME_REACHED)
    }

    val isFirstWinnerCelebration = outcome.playerJustFinishedRank == 1
    val allDone = outcome.updatedPlayers.count { !it.hasFinished } <= 1

    if (isFirstWinnerCelebration || allDone) {
      emitFeedback(FeedbackEvent.WIN)
    }

    _uiState.update {
      it.copy(
        players = outcome.updatedPlayers,
        activeMovingTokenKey = null,
        activeMovingCoord = null,
        moveCount = it.moveCount + 1,
        lastStatus = outcome.statusMessage ?: it.lastStatus,
      )
    }

    if (outcome.playerJustFinishedRank != null && (isFirstWinnerCelebration || allDone)) {
      delay(280L)
      _uiState.update {
        it.copy(
          phase = GamePhase.GAME_OVER,
          showWinnerDialog = true,
        )
      }
      return
    }

    if (outcome.earnedBonusRoll) {
      _uiState.update {
        it.copy(
          phase = GamePhase.WAITING_TO_ROLL,
          // Reset six-streak if bonus came from capture/home rather than six
          consecutiveSixes = if (dice == 6) it.consecutiveSixes else 0,
        )
      }
      delay(240L)
      maybeTriggerBotTurn()
    } else {
      delay(220L)
      advanceToNextPlayer()
    }
  }

  private fun advanceToNextPlayer() {
    _uiState.update { state ->
      val nextIdx = LudoEngine.nextActivePlayerIndex(state.players, state.currentPlayerIndex)
      val nextPlayer = state.players.getOrNull(nextIdx)
      state.copy(
        currentPlayerIndex = nextIdx,
        consecutiveSixes = 0,
        movableTokenIds = emptySet(),
        phase = GamePhase.WAITING_TO_ROLL,
        lastStatus = StatusMessage(
          textRes = R.string.status_roll_prompt,
          accentColor = nextPlayer?.color,
        ),
      )
    }
    maybeTriggerBotTurn()
  }

  private fun emitFeedback(event: FeedbackEvent) {
    if (_uiState.value.soundAndHapticsEnabled) {
      _feedbackEvents.tryEmit(event)
    }
  }

  override fun onCleared() {
    super.onCleared()
    turnJob?.cancel()
  }
}
