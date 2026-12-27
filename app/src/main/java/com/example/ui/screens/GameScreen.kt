package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.StatusMessage
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DiceView
import com.example.ui.components.LudoBoard
import com.example.ui.components.WinnerDialog
import com.example.ui.components.palette
import com.example.ui.theme.BrassGold
import com.example.ui.theme.PureWhite

@Composable
fun GameScreen(
  state: GameUiState,
  onDiceTapped: () -> Unit,
  onTokenTapped: (Int) -> Unit,
  onToggleSound: () -> Unit,
  onRestart: () -> Unit,
  onBackToSetup: () -> Unit,
  onKeepPlaying: () -> Unit,
) {
  var showExitDialog by remember { mutableStateOf(false) }
  var showRestartDialog by remember { mutableStateOf(false) }

  BackHandler {
    if (state.showWinnerDialog) {
      onBackToSetup()
    } else {
      showExitDialog = true
    }
  }

  if (showExitDialog) {
    ConfirmActionDialog(
      title = stringResource(R.string.exit_dialog_title),
      message = stringResource(R.string.exit_dialog_message),
      confirmLabel = stringResource(R.string.action_leave),
      onConfirm = {
        showExitDialog = false
        onBackToSetup()
      },
      onDismiss = { showExitDialog = false },
    )
  }

  if (showRestartDialog) {
    ConfirmActionDialog(
      title = stringResource(R.string.restart_dialog_title),
      message = stringResource(R.string.restart_dialog_message),
      confirmLabel = stringResource(R.string.action_restart),
      onConfirm = {
        showRestartDialog = false
        onRestart()
      },
      onDismiss = { showRestartDialog = false },
    )
  }

  val winner = state.winner
  if (state.showWinnerDialog && winner != null) {
    WinnerDialog(
      winner = winner,
      players = state.players,
      canKeepPlaying = state.unfinishedPlayersCount > 1,
      onPlayAgain = onRestart,
      onKeepPlaying = onKeepPlaying,
      onHome = onBackToSetup,
    )
  }

  val currentPlayer = state.currentPlayer
  val activePalette = currentPlayer?.color?.palette()
  val accentColor = activePalette?.main ?: MaterialTheme.colorScheme.primary
  val isDiceInteractive = currentPlayer != null &&
    !currentPlayer.isBot &&
    !currentPlayer.hasFinished &&
    state.phase == GamePhase.WAITING_TO_ROLL &&
    !state.showWinnerDialog

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = { showExitDialog = true },
          modifier = Modifier.testTag("game_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }

        // Compact Status Pill
        Surface(
          shape = RoundedCornerShape(50),
          color = activePalette?.soft ?: MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
          modifier = Modifier.weight(1f, fill = false),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accentColor),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = resolveStatusText(state.lastStatus, currentPlayer),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleSound,
            modifier = Modifier.testTag("game_sound_toggle"),
          ) {
            Icon(
              imageVector = if (state.soundAndHapticsEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
              contentDescription = stringResource(
                if (state.soundAndHapticsEnabled) R.string.cd_sound_on else R.string.cd_sound_off,
              ),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = { showRestartDialog = true },
            modifier = Modifier.testTag("game_restart_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_restart),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Adaptive Body: Side-by-side on wide/landscape, stacked cleanly on portrait phone
      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        val isWide = maxWidth >= 680.dp && maxWidth > maxHeight * 1.1f

        if (isWide) {
          Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
              contentAlignment = Alignment.Center,
            ) {
              LudoBoard(
                players = state.players,
                currentPlayer = currentPlayer,
                phase = state.phase,
                movableTokenIds = state.movableTokenIds,
                activeMovingTokenKey = state.activeMovingTokenKey,
                activeMovingCoord = state.activeMovingCoord,
                onTokenTapped = onTokenTapped,
                modifier = Modifier.fillMaxHeight(0.96f),
              )
            }
            Column(
              modifier = Modifier
                .width(280.dp)
                .fillMaxHeight(),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              PlayersGrid(
                players = state.players,
                currentPlayer = currentPlayer,
                columns = 1,
              )
              Spacer(modifier = Modifier.height(22.dp))
              DiceDock(
                state = state,
                currentPlayer = currentPlayer,
                accentColor = accentColor,
                isInteractive = isDiceInteractive,
                onDiceTapped = onDiceTapped,
              )
            }
          }
        } else {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            // Top pair of player badges
            val topPlayers = state.players.take(2)
            PlayerRow(players = topPlayers, currentPlayer = currentPlayer)

            // Center Ludo Board
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              LudoBoard(
                players = state.players,
                currentPlayer = currentPlayer,
                phase = state.phase,
                movableTokenIds = state.movableTokenIds,
                activeMovingTokenKey = state.activeMovingTokenKey,
                activeMovingCoord = state.activeMovingCoord,
                onTokenTapped = onTokenTapped,
                modifier = Modifier.fillMaxWidth(),
              )
            }

            // Bottom pair (if 3-4 players)
            val bottomPlayers = state.players.drop(2)
            if (bottomPlayers.isNotEmpty()) {
              PlayerRow(players = bottomPlayers, currentPlayer = currentPlayer)
              Spacer(modifier = Modifier.height(10.dp))
            }

            // Tactile Dice Dock
            DiceDock(
              state = state,
              currentPlayer = currentPlayer,
              accentColor = accentColor,
              isInteractive = isDiceInteractive,
              onDiceTapped = onDiceTapped,
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PlayerRow(
  players: List<Player>,
  currentPlayer: Player?,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    players.forEach { player ->
      PlayerBadge(
        player = player,
        isActive = currentPlayer?.color == player.color && !player.hasFinished,
        modifier = Modifier.weight(1f),
      )
    }
    if (players.size == 1) {
      Spacer(modifier = Modifier.weight(1f))
    }
  }
}

@Composable
private fun PlayersGrid(
  players: List<Player>,
  currentPlayer: Player?,
  columns: Int,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    players.chunked(columns).forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        row.forEach { player ->
          PlayerBadge(
            player = player,
            isActive = currentPlayer?.color == player.color && !player.hasFinished,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun PlayerBadge(
  player: Player,
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val palette = player.color.palette()
  val bg by animateColorAsState(
    targetValue = if (isActive) palette.soft else MaterialTheme.colorScheme.surfaceContainerLow,
    label = "badge_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (isActive) palette.main else MaterialTheme.colorScheme.outlineVariant,
    label = "badge_border",
  )

  Surface(
    modifier = modifier.height(54.dp),
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border = BorderStroke(if (isActive) 2.dp else 1.dp, borderColor),
    shadowElevation = if (isActive) 3.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(palette.main)
            .border(2.dp, PureWhite, CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = stringResource(player.color.nameRes),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            if (player.isBot) {
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Rounded.SmartToy,
                contentDescription = stringResource(R.string.role_bot),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
              )
            }
          }
          // 4 mini token progress pips
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            repeat(4) { idx ->
              val filled = idx < player.homeCount
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(
                    if (filled) palette.main else MaterialTheme.colorScheme.outlineVariant,
                  ),
              )
            }
          }
        }
      }

      if (player.finishRank != null) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (player.finishRank == 1) BrassGold else MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (player.finishRank == 1) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(2.dp))
            }
            Text(
              text = stringResource(R.string.rank_label, player.finishRank),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (player.finishRank == 1) PureWhite else MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      } else if (isActive) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(palette.main),
        )
      }
    }
  }
}

@Composable
private fun DiceDock(
  state: GameUiState,
  currentPlayer: Player?,
  accentColor: androidx.compose.ui.graphics.Color,
  isInteractive: Boolean,
  onDiceTapped: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val promptText = when {
    currentPlayer == null -> ""
    state.phase == GamePhase.ROLLING -> stringResource(R.string.rolling)
    currentPlayer.isBot -> stringResource(R.string.bot_thinking)
    state.phase == GamePhase.CHOOSING_TOKEN -> stringResource(R.string.choose_token)
    state.phase == GamePhase.WAITING_TO_ROLL -> stringResource(R.string.tap_to_roll)
    else -> stringResource(currentPlayer.color.nameRes)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
    shadowElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = currentPlayer?.let { stringResource(it.color.nameRes) } ?: "",
          style = MaterialTheme.typography.titleLarge,
          color = accentColor,
        )
        Text(
          text = promptText,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.consecutiveSixes in 1..2 && currentPlayer != null && !currentPlayer.hasFinished) {
          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(state.consecutiveSixes) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = accentColor.copy(alpha = 0.16f),
              ) {
                Text(
                  text = "6",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = accentColor,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
        }
      }

      DiceView(
        value = state.displayDiceFace,
        accentColor = accentColor,
        isRolling = state.phase == GamePhase.ROLLING,
        isInteractive = isInteractive,
        onClick = onDiceTapped,
        size = 72.dp,
      )
    }
  }
}

@Composable
private fun resolveStatusText(message: StatusMessage?, currentPlayer: Player?): String {
  if (message == null) {
    return currentPlayer?.let { stringResource(it.color.nameRes) } ?: stringResource(R.string.app_name)
  }
  if (message.textRes == R.string.status_player_finished && message.formatArgs.size >= 2) {
    val nameRes = message.formatArgs[0] as? Int ?: return stringResource(message.textRes)
    val rank = message.formatArgs[1]
    return stringResource(message.textRes, stringResource(nameRes), rank)
  }
  return if (message.formatArgs.isEmpty()) {
    stringResource(message.textRes)
  } else {
    stringResource(message.textRes, *message.formatArgs.toTypedArray())
  }
}
