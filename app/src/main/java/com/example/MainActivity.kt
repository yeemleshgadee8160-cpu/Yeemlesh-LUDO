package com.example

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.ui.FeedbackEvent
import com.example.ui.LudoViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.LudoTheme

class MainActivity : ComponentActivity() {

  private val viewModel: LudoViewModel by viewModels()
  private var toneGenerator: ToneGenerator? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    toneGenerator = try {
      ToneGenerator(AudioManager.STREAM_MUSIC, 35)
    } catch (_: RuntimeException) {
      null
    }

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val view = LocalView.current

      LaunchedEffect(Unit) {
        viewModel.feedbackEvents.collect { event ->
          handleFeedback(event, view)
        }
      }

      LudoTheme {
        Crossfade(targetState = state.screen, label = "screen_switch") { screen ->
          when (screen) {
            AppScreen.SETUP -> SetupScreen(
              state = state,
              onModeSelected = viewModel::setGameMode,
              onPlayerCountSelected = viewModel::setPlayerCount,
              onToggleSeatBot = viewModel::toggleSeatBot,
              onToggleSound = viewModel::toggleSoundAndHaptics,
              onShowRules = viewModel::setShowRulesDialog,
              onStartGame = viewModel::startGame,
            )
            AppScreen.GAME -> GameScreen(
              state = state,
              onDiceTapped = viewModel::onDiceTapped,
              onTokenTapped = viewModel::onTokenTapped,
              onToggleSound = viewModel::toggleSoundAndHaptics,
              onRestart = viewModel::restartGame,
              onBackToSetup = viewModel::returnToSetup,
              onKeepPlaying = viewModel::keepPlayingForRemainingRanks,
            )
          }
        }
      }
    }
  }

  private fun handleFeedback(event: FeedbackEvent, view: android.view.View) {
    try {
      when (event) {
        FeedbackEvent.DICE_ROLL -> {
          view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
          toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
        }
        FeedbackEvent.TOKEN_STEP -> {
          view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
        FeedbackEvent.CAPTURE -> {
          view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
          toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
        }
        FeedbackEvent.HOME_REACHED -> {
          view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
          toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 140)
        }
        FeedbackEvent.WIN -> {
          view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
          toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
        }
        FeedbackEvent.SKIP -> {
          view.performHapticFeedback(HapticFeedbackConstants.REJECT)
          toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 130)
        }
      }
    } catch (_: RuntimeException) {
      // Ignore audio/haptic unavailability in constrained environments
    }
  }

  override fun onDestroy() {
    toneGenerator?.release()
    toneGenerator = null
    super.onDestroy()
  }
}
