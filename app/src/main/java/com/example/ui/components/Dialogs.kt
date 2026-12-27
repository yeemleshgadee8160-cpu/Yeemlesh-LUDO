package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.Player
import com.example.ui.theme.BrassGold
import com.example.ui.theme.PureWhite

@Composable
fun RulesDialog(onDismiss: () -> Unit) {
  val rules = listOf(
    R.string.rules_point_1,
    R.string.rules_point_2,
    R.string.rules_point_3,
    R.string.rules_point_4,
    R.string.rules_point_5,
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.Casino,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.rules_title),
        style = MaterialTheme.typography.headlineMedium,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rules.forEachIndexed { idx, resId ->
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${idx + 1}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            Text(
              text = stringResource(resId),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.testTag("rules_got_it_button"),
      ) {
        Text(stringResource(R.string.action_got_it))
      }
    },
  )
}

@Composable
fun ConfirmActionDialog(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(text = title, style = MaterialTheme.typography.headlineMedium)
    },
    text = {
      Text(text = message, style = MaterialTheme.typography.bodyLarge)
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        modifier = Modifier.testTag("dialog_confirm_button"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("dialog_cancel_button"),
      ) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@Composable
fun WinnerDialog(
  winner: Player,
  players: List<Player>,
  canKeepPlaying: Boolean,
  onPlayAgain: () -> Unit,
  onKeepPlaying: () -> Unit,
  onHome: () -> Unit,
) {
  val winnerPalette = winner.color.palette()
  val winnerName = stringResource(winner.color.nameRes)

  Dialog(
    onDismissRequest = {},
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 14.dp,
      ) {
        Box {
          ConfettiOverlay(modifier = Modifier.matchParentSize())
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(winnerPalette.main),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = stringResource(R.string.cd_trophy),
                tint = PureWhite,
                modifier = Modifier.size(40.dp),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.winner_title, winnerName),
              style = MaterialTheme.typography.displaySmall,
              color = winnerPalette.main,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.winner_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.winner_standings),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 4.dp),
                )
                val sorted = players.sortedWith(
                  compareBy<Player> { it.finishRank ?: Int.MAX_VALUE }
                    .thenByDescending { it.homeCount },
                )
                sorted.forEach { player ->
                  val pPalette = player.color.palette()
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                      .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(pPalette.main),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = stringResource(player.color.nameRes),
                      style = MaterialTheme.typography.titleSmall,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text = stringResource(R.string.tokens_home_progress, player.homeCount),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    if (player.finishRank != null) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        if (player.finishRank == 1) {
                          Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(16.dp),
                          )
                          Spacer(modifier = Modifier.width(2.dp))
                        }
                        Text(
                          text = stringResource(R.string.rank_label, player.finishRank),
                          style = MaterialTheme.typography.labelLarge,
                          color = if (player.finishRank == 1) BrassGold else MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    } else {
                      Text(
                        text = stringResource(R.string.still_playing),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
              onClick = onPlayAgain,
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("play_again_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = winnerPalette.main),
            ) {
              Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.action_play_again))
            }

            if (canKeepPlaying) {
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedButton(
                onClick = onKeepPlaying,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("keep_playing_button"),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(stringResource(R.string.action_keep_playing))
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = onHome,
              modifier = Modifier.testTag("winner_home_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.action_home))
            }
          }
        }
      }
    }
  }
}
