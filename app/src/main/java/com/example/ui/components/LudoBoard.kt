package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BoardCoord
import com.example.game.GamePhase
import com.example.game.LudoBoardGeometry
import com.example.game.LudoColor
import com.example.game.Player
import com.example.game.Token
import com.example.ui.theme.BoardFrameDark
import com.example.ui.theme.BoardFrameLight
import com.example.ui.theme.BrassGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeStarTint
import com.example.ui.theme.TileBorder
import com.example.ui.theme.TileIvory
import com.example.ui.theme.WarmParchment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class RenderedToken(
  val token: Token,
  val baseCoord: BoardCoord,
  val drawCenter: Offset,
  val radius: Float,
  val isSelectable: Boolean,
)

@Composable
fun LudoBoard(
  players: List<Player>,
  currentPlayer: Player?,
  phase: GamePhase,
  movableTokenIds: Set<Int>,
  activeMovingTokenKey: Pair<LudoColor, Int>?,
  activeMovingCoord: BoardCoord?,
  onTokenTapped: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val boardDescription = stringResource(R.string.cd_ludo_board)
  val infiniteTransition = rememberInfiniteTransition(label = "board_pulse")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "token_pulse",
  )

  var canvasSidePx by remember { mutableFloatStateOf(1f) }
  val canHumanSelect = phase == GamePhase.CHOOSING_TOKEN && currentPlayer != null && !currentPlayer.isBot

  Surface(
    modifier = modifier
      .aspectRatio(1f)
      .testTag("ludo_board"),
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 10.dp,
    color = BoardFrameDark,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(7.dp),
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .semantics { contentDescription = boardDescription }
          .onSizeChanged { size ->
            canvasSidePx = minOf(size.width, size.height).toFloat().coerceAtLeast(1f)
          }
          .pointerInput(players, currentPlayer, phase, movableTokenIds, activeMovingTokenKey, activeMovingCoord) {
            detectTapGestures { tapOffset ->
              if (!canHumanSelect) return@detectTapGestures
              val cellSize = canvasSidePx / LudoBoardGeometry.GRID_SIZE
              val placed = computeRenderedTokens(
                players = players,
                currentPlayer = currentPlayer,
                canHumanSelect = true,
                movableTokenIds = movableTokenIds,
                activeMovingTokenKey = activeMovingTokenKey,
                activeMovingCoord = activeMovingCoord,
                cellSize = cellSize,
              )
              val hit = placed
                .filter { it.isSelectable }
                .minByOrNull { hypot(tapOffset.x - it.drawCenter.x, tapOffset.y - it.drawCenter.y) }
              if (hit != null) {
                val dist = hypot(tapOffset.x - hit.drawCenter.x, tapOffset.y - hit.drawCenter.y)
                if (dist <= cellSize * 1.15f) {
                  onTokenTapped(hit.token.id)
                }
              }
            }
          },
      ) {
        val boardSide = minOf(size.width, size.height)
        val cellSize = boardSide / LudoBoardGeometry.GRID_SIZE

        // 1. Subtle wooden rim backing inside frame
        drawRoundRect(
          brush = Brush.linearGradient(
            colors = listOf(TileIvory, WarmParchment),
          ),
          cornerRadius = CornerRadius(cellSize * 0.35f, cellSize * 0.35f),
          size = Size(boardSide, boardSide),
        )

        // 2. Corner Yards (6x6 each)
        drawCornerYard(
          color = LudoColor.RED,
          startRow = 0,
          startCol = 0,
          cellSize = cellSize,
          isActiveTurn = currentPlayer?.color == LudoColor.RED && currentPlayer.finishRank == null,
          pulse = pulse,
        )
        drawCornerYard(
          color = LudoColor.GREEN,
          startRow = 0,
          startCol = 9,
          cellSize = cellSize,
          isActiveTurn = currentPlayer?.color == LudoColor.GREEN && currentPlayer.finishRank == null,
          pulse = pulse,
        )
        drawCornerYard(
          color = LudoColor.YELLOW,
          startRow = 9,
          startCol = 9,
          cellSize = cellSize,
          isActiveTurn = currentPlayer?.color == LudoColor.YELLOW && currentPlayer.finishRank == null,
          pulse = pulse,
        )
        drawCornerYard(
          color = LudoColor.BLUE,
          startRow = 9,
          startCol = 0,
          cellSize = cellSize,
          isActiveTurn = currentPlayer?.color == LudoColor.BLUE && currentPlayer.finishRank == null,
          pulse = pulse,
        )

        // 3. Outer 52-square track
        LudoBoardGeometry.mainTrack.forEachIndexed { index, coord ->
          val left = coord.col * cellSize
          val top = coord.row * cellSize
          val startColor = LudoBoardGeometry.startTrackIndexByColor.entries
            .firstOrNull { it.value == index }?.key

          val fill = if (startColor != null) {
            startColor.palette().main.copy(alpha = 0.85f)
          } else {
            TileIvory
          }

          drawRect(
            color = fill,
            topLeft = Offset(left, top),
            size = Size(cellSize, cellSize),
          )
          drawRect(
            color = TileBorder,
            topLeft = Offset(left, top),
            size = Size(cellSize, cellSize),
            style = Stroke(width = (cellSize * 0.045f).coerceAtLeast(1f)),
          )

          if (index in LudoBoardGeometry.starTrackIndices) {
            drawStar(
              center = Offset(left + cellSize / 2f, top + cellSize / 2f),
              outerRadius = cellSize * 0.30f,
              innerRadius = cellSize * 0.13f,
              color = SafeStarTint,
            )
          } else if (startColor != null) {
            drawStar(
              center = Offset(left + cellSize / 2f, top + cellSize / 2f),
              outerRadius = cellSize * 0.27f,
              innerRadius = cellSize * 0.12f,
              color = PureWhite.copy(alpha = 0.9f),
            )
          }
        }

        // 4. Home entry arrows on outer turn-in squares
        drawEntryArrow(centerCell = BoardCoord(7f, 0f), angleDeg = 0f, cellSize = cellSize, color = LudoColor.RED.palette().main)
        drawEntryArrow(centerCell = BoardCoord(0f, 7f), angleDeg = 90f, cellSize = cellSize, color = LudoColor.GREEN.palette().main)
        drawEntryArrow(centerCell = BoardCoord(7f, 14f), angleDeg = 180f, cellSize = cellSize, color = LudoColor.YELLOW.palette().main)
        drawEntryArrow(centerCell = BoardCoord(14f, 7f), angleDeg = 270f, cellSize = cellSize, color = LudoColor.BLUE.palette().main)

        // 5. Home Columns (5 cells per color)
        LudoBoardGeometry.homeColumns.forEach { (color, cells) ->
          val palette = color.palette()
          cells.forEach { coord ->
            val left = coord.col * cellSize
            val top = coord.row * cellSize
            drawRect(
              color = palette.main.copy(alpha = 0.88f),
              topLeft = Offset(left, top),
              size = Size(cellSize, cellSize),
            )
            drawRect(
              color = PureWhite.copy(alpha = 0.45f),
              topLeft = Offset(left, top),
              size = Size(cellSize, cellSize),
              style = Stroke(width = (cellSize * 0.04f).coerceAtLeast(1f)),
            )
          }
        }

        // 6. Central Home Goal Triangles (3x3 at rows 6..8, cols 6..8)
        drawCenterGoal(cellSize)

        // 7. Crisp inner board border
        drawRect(
          color = BoardFrameLight.copy(alpha = 0.65f),
          topLeft = Offset.Zero,
          size = Size(boardSide, boardSide),
          style = Stroke(width = (cellSize * 0.07f).coerceAtLeast(2f)),
        )

        // 8. Tokens (non-selectable first, then selectable, then actively moving on top)
        val rendered = computeRenderedTokens(
          players = players,
          currentPlayer = currentPlayer,
          canHumanSelect = canHumanSelect,
          movableTokenIds = movableTokenIds,
          activeMovingTokenKey = activeMovingTokenKey,
          activeMovingCoord = activeMovingCoord,
          cellSize = cellSize,
        )

        rendered.sortedBy {
          when {
            activeMovingTokenKey == (it.token.color to it.token.id) -> 2
            it.isSelectable -> 1
            else -> 0
          }
        }.forEach { item ->
          val isMoving = activeMovingTokenKey == (item.token.color to item.token.id)
          val liftScale = if (isMoving) 1.18f else if (item.isSelectable) 1f + 0.08f * pulse else 1f
          drawLudoToken(
            center = item.drawCenter,
            radius = item.radius * liftScale,
            palette = item.token.color.palette(),
            isSelectable = item.isSelectable,
            pulse = pulse,
            cellSize = cellSize,
          )
        }
      }
    }
  }
}

private fun computeRenderedTokens(
  players: List<Player>,
  currentPlayer: Player?,
  canHumanSelect: Boolean,
  movableTokenIds: Set<Int>,
  activeMovingTokenKey: Pair<LudoColor, Int>?,
  activeMovingCoord: BoardCoord?,
  cellSize: Float,
): List<RenderedToken> {
  // Group stationary tokens by rounded board cell so overlapping pawns fan out neatly
  val stationaryTokens = mutableListOf<Pair<Token, BoardCoord>>()
  var movingEntry: Pair<Token, BoardCoord>? = null

  players.forEach { player ->
    player.tokens.forEach { token ->
      val key = token.color to token.id
      if (activeMovingTokenKey == key && activeMovingCoord != null) {
        movingEntry = token to activeMovingCoord
      } else {
        stationaryTokens.add(token to LudoBoardGeometry.cellCenterForToken(token))
      }
    }
  }

  val results = mutableListOf<RenderedToken>()

  // Tokens in yard or home already have distinct dedicated slots
  val grouped = stationaryTokens.groupBy { (token, coord) ->
    when {
      token.isInYard -> "yard_${token.color}_${token.id}"
      token.isHome -> "home_${token.color}_${token.id}"
      else -> "cell_${coord.row.toInt()}_${coord.col.toInt()}"
    }
  }

  grouped.values.forEach { group ->
    val count = group.size
    group.forEachIndexed { idx, (token, coord) ->
      val centerX = (coord.col + 0.5f) * cellSize
      val centerY = (coord.row + 0.5f) * cellSize

      val (offsetX, offsetY, radius) = when {
        token.isHome -> Triple(0f, 0f, cellSize * 0.20f)
        token.isInYard -> Triple(0f, 0f, cellSize * 0.36f)
        count == 1 -> Triple(0f, 0f, cellSize * 0.35f)
        count == 2 -> {
          val dx = if (idx == 0) -cellSize * 0.19f else cellSize * 0.19f
          Triple(dx, 0f, cellSize * 0.25f)
        }
        count == 3 -> {
          val offsets = listOf(
            Offset(0f, -cellSize * 0.18f),
            Offset(-cellSize * 0.19f, cellSize * 0.15f),
            Offset(cellSize * 0.19f, cellSize * 0.15f),
          )
          Triple(offsets[idx].x, offsets[idx].y, cellSize * 0.22f)
        }
        else -> {
          val colOff = if (idx % 2 == 0) -cellSize * 0.19f else cellSize * 0.19f
          val rowOff = if ((idx / 2) % 2 == 0) -cellSize * 0.19f else cellSize * 0.19f
          Triple(colOff, rowOff, cellSize * 0.20f)
        }
      }

      val isSelectable = canHumanSelect &&
        currentPlayer?.color == token.color &&
        token.id in movableTokenIds

      results.add(
        RenderedToken(
          token = token,
          baseCoord = coord,
          drawCenter = Offset(centerX + offsetX, centerY + offsetY),
          radius = radius,
          isSelectable = isSelectable,
        ),
      )
    }
  }

  movingEntry?.let { (token, coord) ->
    results.add(
      RenderedToken(
        token = token,
        baseCoord = coord,
        drawCenter = Offset((coord.col + 0.5f) * cellSize, (coord.row + 0.5f) * cellSize),
        radius = cellSize * 0.36f,
        isSelectable = false,
      ),
    )
  }

  return results
}

private fun DrawScope.drawCornerYard(
  color: LudoColor,
  startRow: Int,
  startCol: Int,
  cellSize: Float,
  isActiveTurn: Boolean,
  pulse: Float,
) {
  val palette = color.palette()
  val left = startCol * cellSize
  val top = startRow * cellSize
  val yardSize = cellSize * 6f

  drawRect(
    brush = Brush.linearGradient(
      colors = listOf(palette.main, palette.dark),
      start = Offset(left, top),
      end = Offset(left + yardSize, top + yardSize),
    ),
    topLeft = Offset(left, top),
    size = Size(yardSize, yardSize),
  )

  if (isActiveTurn) {
    drawRect(
      color = PureWhite.copy(alpha = 0.22f + 0.28f * pulse),
      topLeft = Offset(left + cellSize * 0.14f, top + cellSize * 0.14f),
      size = Size(yardSize - cellSize * 0.28f, yardSize - cellSize * 0.28f),
      style = Stroke(width = cellSize * 0.18f),
    )
  }

  // Recessed cream pad
  val padInset = cellSize * 0.92f
  val padSize = yardSize - padInset * 2f
  drawRoundRect(
    color = TileIvory,
    topLeft = Offset(left + padInset, top + padInset),
    size = Size(padSize, padSize),
    cornerRadius = CornerRadius(cellSize * 0.48f, cellSize * 0.48f),
  )
  drawRoundRect(
    color = palette.dark.copy(alpha = 0.25f),
    topLeft = Offset(left + padInset, top + padInset),
    size = Size(padSize, padSize),
    cornerRadius = CornerRadius(cellSize * 0.48f, cellSize * 0.48f),
    style = Stroke(width = (cellSize * 0.06f).coerceAtLeast(1.5f)),
  )

  // 4 circular pawn wells
  LudoBoardGeometry.yardSlots.getValue(color).forEach { coord ->
    val center = Offset((coord.col + 0.5f) * cellSize, (coord.row + 0.5f) * cellSize)
    drawCircle(
      color = palette.soft,
      radius = cellSize * 0.54f,
      center = center,
    )
    drawCircle(
      color = palette.main.copy(alpha = 0.45f),
      radius = cellSize * 0.54f,
      center = center,
      style = Stroke(width = (cellSize * 0.07f).coerceAtLeast(1.5f)),
    )
  }
}

private fun DrawScope.drawCenterGoal(cellSize: Float) {
  val left = 6f * cellSize
  val top = 6f * cellSize
  val boxSize = 3f * cellSize
  val right = left + boxSize
  val bottom = top + boxSize
  val cx = left + boxSize / 2f
  val cy = top + boxSize / 2f

  // Left triangle - Red
  drawPath(
    path = Path().apply {
      moveTo(left, top)
      lineTo(cx, cy)
      lineTo(left, bottom)
      close()
    },
    color = LudoColor.RED.palette().main,
  )
  // Top triangle - Green
  drawPath(
    path = Path().apply {
      moveTo(left, top)
      lineTo(right, top)
      lineTo(cx, cy)
      close()
    },
    color = LudoColor.GREEN.palette().main,
  )
  // Right triangle - Yellow
  drawPath(
    path = Path().apply {
      moveTo(right, top)
      lineTo(right, bottom)
      lineTo(cx, cy)
      close()
    },
    color = LudoColor.YELLOW.palette().main,
  )
  // Bottom triangle - Blue
  drawPath(
    path = Path().apply {
      moveTo(left, bottom)
      lineTo(cx, cy)
      lineTo(right, bottom)
      close()
    },
    color = LudoColor.BLUE.palette().main,
  )

  // Triangle divider lines
  val strokeW = (cellSize * 0.055f).coerceAtLeast(1.5f)
  drawLine(PureWhite.copy(alpha = 0.7f), Offset(left, top), Offset(right, bottom), strokeWidth = strokeW)
  drawLine(PureWhite.copy(alpha = 0.7f), Offset(right, top), Offset(left, bottom), strokeWidth = strokeW)
  drawRect(BoardFrameLight, topLeft = Offset(left, top), size = Size(boxSize, boxSize), style = Stroke(width = strokeW))

  // Center brass medallion
  drawCircle(color = PureWhite, radius = cellSize * 0.28f, center = Offset(cx, cy))
  drawCircle(color = BrassGold, radius = cellSize * 0.21f, center = Offset(cx, cy))
  drawStar(center = Offset(cx, cy), outerRadius = cellSize * 0.13f, innerRadius = cellSize * 0.06f, color = PureWhite)
}

private fun DrawScope.drawStar(
  center: Offset,
  outerRadius: Float,
  innerRadius: Float,
  color: Color,
) {
  val path = Path()
  val points = 5
  for (i in 0 until points * 2) {
    val angle = -PI / 2.0 + i * PI / points
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val x = center.x + (cos(angle) * r).toFloat()
    val y = center.y + (sin(angle) * r).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path = path, color = color)
}

private fun DrawScope.drawEntryArrow(
  centerCell: BoardCoord,
  angleDeg: Float,
  cellSize: Float,
  color: Color,
) {
  val cx = (centerCell.col + 0.5f) * cellSize
  val cy = (centerCell.row + 0.5f) * cellSize
  val rad = angleDeg * (PI / 180.0)
  val tip = cellSize * 0.26f
  val wing = cellSize * 0.18f

  fun rot(dx: Float, dy: Float): Offset {
    val rx = (dx * cos(rad) - dy * sin(rad)).toFloat()
    val ry = (dx * sin(rad) + dy * cos(rad)).toFloat()
    return Offset(cx + rx, cy + ry)
  }

  val path = Path().apply {
    val p1 = rot(tip, 0f)
    val p2 = rot(-wing, -wing)
    val p3 = rot(-wing * 0.45f, 0f)
    val p4 = rot(-wing, wing)
    moveTo(p1.x, p1.y)
    lineTo(p2.x, p2.y)
    lineTo(p3.x, p3.y)
    lineTo(p4.x, p4.y)
    close()
  }
  drawPath(path, color = color.copy(alpha = 0.78f))
}

private fun DrawScope.drawLudoToken(
  center: Offset,
  radius: Float,
  palette: LudoPalette,
  isSelectable: Boolean,
  pulse: Float,
  cellSize: Float,
) {
  // Pulsing halo ring for selectable tokens
  if (isSelectable) {
    drawCircle(
      color = BrassGold.copy(alpha = 0.28f + 0.30f * pulse),
      radius = radius * (1.38f + 0.18f * pulse),
      center = center,
    )
    drawCircle(
      color = PureWhite,
      radius = radius * (1.16f + 0.10f * pulse),
      center = center,
      style = Stroke(width = (cellSize * 0.08f).coerceAtLeast(2f)),
    )
  }

  // Soft drop shadow
  drawCircle(
    color = Color.Black.copy(alpha = 0.28f),
    radius = radius * 1.02f,
    center = Offset(center.x, center.y + radius * 0.20f),
  )

  // Outer bevel base
  drawCircle(
    color = palette.dark,
    radius = radius,
    center = center,
  )

  // Main lacquered dome
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(palette.light, palette.main, palette.dark),
      center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
      radius = radius * 1.35f,
    ),
    radius = radius * 0.86f,
    center = center,
  )

  // Crisp ivory collar ring
  drawCircle(
    color = PureWhite.copy(alpha = 0.85f),
    radius = radius * 0.56f,
    center = center,
    style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.4f)),
  )

  // Center jewel pip
  drawCircle(
    color = palette.dark.copy(alpha = 0.45f),
    radius = radius * 0.26f,
    center = center,
  )
  drawCircle(
    color = PureWhite.copy(alpha = 0.65f),
    radius = radius * 0.16f,
    center = Offset(center.x - radius * 0.26f, center.y - radius * 0.30f),
  )
}
