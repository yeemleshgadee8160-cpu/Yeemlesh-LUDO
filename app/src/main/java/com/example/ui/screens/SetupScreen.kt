package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.LudoColor
import com.example.ui.components.RulesDialog
import com.example.ui.components.palette
import com.example.ui.theme.PureWhite

@Composable
fun SetupScreen(
  state: GameUiState,
  onModeSelected: (GameMode) -> Unit,
  onPlayerCountSelected: (Int) -> Unit,
  onToggleSeatBot: (LudoColor) -> Unit,
  onToggleSound: () -> Unit,
  onShowRules: (Boolean) -> Unit,
  onStartGame: () -> Unit,
) {
  if (state.showRulesDialog) {
    RulesDialog(onDismiss = { onShowRules(false) })
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Minimal top utility row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.tertiaryContainer,
          ) {
            Text(
              text = stringResource(R.string.setup_tagline).uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onToggleSound,
              modifier = Modifier.testTag("setup_sound_toggle"),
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
              onClick = { onShowRules(true) },
              modifier = Modifier.testTag("setup_rules_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.HelpOutline,
                contentDescription = stringResource(R.string.cd_rules),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hero Banner Card with generated tabletop Ludo artwork
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
          shape = RoundedCornerShape(24.dp),
          shadowElevation = 8.dp,
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
          Box {
            val previewPainter = if (LocalInspectionMode.current) {
              painterResource(R.drawable.img_ludo_hero_1798381849396)
            } else {
              null
            }
            AsyncImage(
              model = R.drawable.img_ludo_hero_1798381849396,
              contentDescription = stringResource(R.string.cd_hero_banner),
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Transparent,
                      Color.Black.copy(alpha = 0.62f),
                    ),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp),
            ) {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = PureWhite,
                maxLines = 2,
              )
              Text(
                text = stringResource(R.string.setup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.90f),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Configuration Card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            // Game Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = stringResource(R.string.setup_mode_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ModeCard(
                  label = stringResource(R.string.mode_vs_bot),
                  icon = Icons.Rounded.SmartToy,
                  selected = state.gameMode == GameMode.VS_BOT,
                  onClick = { onModeSelected(GameMode.VS_BOT) },
                  testTag = "mode_vs_bot_button",
                  modifier = Modifier.weight(1f),
                )
                ModeCard(
                  label = stringResource(R.string.mode_pass_play),
                  icon = Icons.Rounded.Group,
                  selected = state.gameMode == GameMode.PASS_AND_PLAY,
                  onClick = { onModeSelected(GameMode.PASS_AND_PLAY) },
                  testTag = "mode_pass_play_button",
                  modifier = Modifier.weight(1f),
                )
              }
            }

            // Player Count Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = stringResource(R.string.setup_players_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                listOf(2, 3, 4).forEach { count ->
                  val selected = state.playerCount == count
                  val bg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainer,
                    label = "count_bg",
                  )
                  val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                    label = "count_fg",
                  )
                  Surface(
                    onClick = { onPlayerCountSelected(count) },
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("player_count_${count}_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = "$count",
                        style = MaterialTheme.typography.titleLarge,
                        color = fg,
                      )
                    }
                  }
                }
              }
            }

            // Seat Toggle Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = stringResource(R.string.setup_seats_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              val activeColors = state.activeColors
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeColors.chunked(2).forEach { pair ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    pair.forEach { color ->
                      val isBot = state.seatBots[color] ?: false
                      SeatChip(
                        color = color,
                        isBot = isBot,
                        onClick = { onToggleSeatBot(color) },
                        modifier = Modifier.weight(1f),
                      )
                    }
                    if (pair.size == 1) {
                      Spacer(modifier = Modifier.weight(1f))
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Play CTA
        Button(
          onClick = onStartGame,
          modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("start_game_button"),
          shape = RoundedCornerShape(18.dp),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_play),
            style = MaterialTheme.typography.titleLarge,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun ModeCard(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
    label = "mode_bg",
  )
  val borderCol by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    label = "mode_border",
  )
  val contentCol by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    label = "mode_fg",
  )

  Surface(
    onClick = onClick,
    modifier = modifier
      .height(56.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentCol,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = contentCol,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SeatChip(
  color: LudoColor,
  isBot: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = color.palette()
  Surface(
    modifier = modifier
      .height(50.dp)
      .clip(RoundedCornerShape(14.dp))
      .border(1.5.dp, palette.main.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag("seat_toggle_${color.name.lowercase()}"),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(14.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(palette.main)
            .border(2.dp, PureWhite, CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(color.nameRes),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = if (isBot) Icons.Rounded.SmartToy else Icons.Rounded.Person,
          contentDescription = null,
          tint = if (isBot) MaterialTheme.colorScheme.onSurfaceVariant else palette.main,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(if (isBot) R.string.role_bot else R.string.role_human),
          style = MaterialTheme.typography.labelSmall,
          color = if (isBot) MaterialTheme.colorScheme.onSurfaceVariant else palette.main,
        )
      }
    }
  }
}
