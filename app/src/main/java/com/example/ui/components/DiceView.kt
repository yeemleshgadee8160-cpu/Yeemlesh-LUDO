package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DiceIvory
import com.example.ui.theme.DicePipAccent
import com.example.ui.theme.DicePipDark
import com.example.ui.theme.DiceShadowEdge

@Composable
fun DiceView(
  value: Int,
  accentColor: Color,
  isRolling: Boolean,
  isInteractive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 76.dp,
) {
  val cd = stringResource(R.string.cd_dice, value)

  val infinite = rememberInfiniteTransition(label = "dice_anim")
  val rollRotation by infinite.animateFloat(
    initialValue = -18f,
    targetValue = 18f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 120, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "roll_rot",
  )
  val idlePulse by infinite.animateFloat(
    initialValue = 1f,
    targetValue = 1.07f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "idle_pulse",
  )
  val targetScale = when {
    isRolling -> 1.10f
    isInteractive -> idlePulse
    else -> 1f
  }
  val scale by animateFloatAsState(
    targetValue = targetScale,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "dice_scale",
  )
  val rotation by animateFloatAsState(
    targetValue = if (isRolling) rollRotation else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "dice_rotation",
  )

  val shape = RoundedCornerShape(18.dp)
  val interactionSource = remember { MutableInteractionSource() }

  Surface(
    modifier = modifier
      .size(size)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationZ = rotation
      }
      .clip(shape)
      .border(
        width = if (isInteractive) 3.dp else 1.5.dp,
        color = if (isInteractive) accentColor else DiceShadowEdge,
        shape = shape,
      )
      .clickable(
        enabled = isInteractive,
        interactionSource = interactionSource,
        indication = ripple(color = accentColor),
        onClick = onClick,
      )
      .semantics { contentDescription = cd }
      .testTag("dice_button"),
    shape = shape,
    shadowElevation = if (isInteractive || isRolling) 10.dp else 4.dp,
    color = DiceIvory,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.size(size)) {
        // Tactile ivory gradient body
        drawRect(
          brush = Brush.linearGradient(
            colors = listOf(Color.White, DiceIvory, DiceShadowEdge.copy(alpha = 0.5f)),
            start = Offset.Zero,
            end = Offset(this.size.width, this.size.height),
          ),
        )

        val pipRadius = this.size.minDimension * 0.095f
        val left = this.size.width * 0.25f
        val midX = this.size.width * 0.50f
        val right = this.size.width * 0.75f
        val top = this.size.height * 0.25f
        val midY = this.size.height * 0.50f
        val bottom = this.size.height * 0.75f

        val pips = when (value.coerceIn(1, 6)) {
          1 -> listOf(Offset(midX, midY))
          2 -> listOf(Offset(left, top), Offset(right, bottom))
          3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bottom))
          4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))
          5 -> listOf(
            Offset(left, top), Offset(right, top),
            Offset(midX, midY),
            Offset(left, bottom), Offset(right, bottom),
          )
          else -> listOf(
            Offset(left, top), Offset(right, top),
            Offset(left, midY), Offset(right, midY),
            Offset(left, bottom), Offset(right, bottom),
          )
        }

        val pipColor = if (value == 1 || value == 6) DicePipAccent else DicePipDark
        pips.forEach { pt ->
          drawCircle(
            color = Color.Black.copy(alpha = 0.14f),
            radius = pipRadius * 1.04f,
            center = Offset(pt.x, pt.y + pipRadius * 0.16f),
          )
          drawCircle(
            color = pipColor,
            radius = pipRadius,
            center = pt,
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = pipRadius * 0.30f,
            center = Offset(pt.x - pipRadius * 0.25f, pt.y - pipRadius * 0.28f),
          )
        }
      }
    }
  }
}
