package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.GameHaptics
import com.example.model.RarityTier
import com.example.ui.theme.LocalCargoColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * CompositionLocal for playing a crisp retro arcade UI click sound on button taps.
 */
val LocalArcadeClickSound = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * CompositionLocal for tactile haptic feedback on buttons and game interactions.
 */
val LocalGameHaptics = staticCompositionLocalOf<GameHaptics?> { null }

/**
 * Tactile 3D cartoon game button with thick lower lip shadow that physically presses down on touch.
 */
@Composable
fun Game3DButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  faceColor: Color = LocalCargoColors.current.goldPrimary,
  shadowColor: Color = Color(0xFFB45309),
  contentColor: Color = LocalCargoColors.current.navyAbyss,
  borderColor: Color = LocalCargoColors.current.outlineInk,
  cornerRadius: Dp = 13.dp,
  depth: Dp = 4.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
  content: @Composable RowScope.() -> Unit,
) {
  val colors = LocalCargoColors.current
  val playClickSound = LocalArcadeClickSound.current
  val haptics = LocalGameHaptics.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val activeFace = if (enabled) faceColor else colors.navyElevated
  val activeShadow = if (enabled) shadowColor else colors.navyAbyss
  val activeContent = if (enabled) contentColor else colors.textMuted

  val pressOffset by animateDpAsState(
    targetValue = if (isPressed && enabled) (depth - 1.dp).coerceAtLeast(1.dp) else 0.dp,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "game_3d_button_press",
  )

  val shape = RoundedCornerShape(cornerRadius)

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = {
          playClickSound()
          haptics?.lightClick()
          onClick()
        },
      ),
  ) {
    // 3D Bottom Base / Shadow Bevel
    Box(
      modifier = Modifier
        .matchParentSize()
        .padding(top = depth)
        .clip(shape)
        .background(activeShadow),
    )

    // Raised Top Face (depresses smoothly on touch)
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = depth)
        .offset(y = pressOffset),
      shape = shape,
      color = activeFace,
      border = BorderStroke(2.dp, borderColor),
    ) {
      Box(modifier = Modifier.fillMaxWidth()) {
        // Subtle glossy top highlight bar for cartoon game feel
        if (enabled) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 8.dp, vertical = 2.dp)
              .heightIn(min = 3.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(Color.White.copy(alpha = 0.28f))
              .align(Alignment.TopCenter),
          )
        }
        CompositionLocalProvider(LocalContentColor provides activeContent) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 44.dp)
              .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
          )
        }
      }
    }
  }
}

/**
 * Stylized Rarity Frame wrapping product artwork with distinctive cartoon-game visual borders:
 * - TUZAK: Red cracked danger border
 * - YAYGIN: Clean silver metallic border
 * - NADIR: Bright sky-blue glowing border
 * - EPIK: Vibrant purple border with twinkling corner sparkles
 * - EFSANEVI: Animated golden light pulse & rotating shimmer highlight
 */
@Composable
fun RarityFrameBox(
  rarity: RarityTier,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 16.dp,
  contentPadding: Dp = 8.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val colors = LocalCargoColors.current
  val frameColor = colors.colorForRarity(rarity)
  val needsAnimation = rarity == RarityTier.EFSANEVI || rarity == RarityTier.EPIK

  val shimmerProgress = if (needsAnimation) {
    val infinite = rememberInfiniteTransition(label = "rarity_frame_anim")
    val value by infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(
          durationMillis = if (rarity == RarityTier.EFSANEVI) 2_200 else 1_600,
          easing = LinearEasing,
        ),
        repeatMode = RepeatMode.Restart,
      ),
      label = "rarity_shimmer",
    )
    value
  } else {
    0f
  }

  val shape = RoundedCornerShape(cornerRadius)
  val bgTop = when (rarity) {
    RarityTier.TUZAK -> Color(0xFF3A121C)
    RarityTier.YAYGIN -> Color(0xFF1F314C)
    RarityTier.NADIR -> Color(0xFF0E3056)
    RarityTier.EPIK -> Color(0xFF2B174D)
    RarityTier.EFSANEVI -> Color(0xFF422C08)
  }
  val bgBottom = colors.navyAbyss

  Box(
    modifier = modifier
      .clip(shape)
      .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
    contentAlignment = Alignment.Center,
  ) {
    // Background aura + frame decorations
    Canvas(modifier = Modifier.matchParentSize()) {
      val cr = cornerRadius.toPx()

      // Soft inner radial spotlight
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            frameColor.copy(
              alpha = when (rarity) {
                RarityTier.EFSANEVI -> 0.38f + 0.14f * sin(shimmerProgress * 2f * PI).toFloat()
                RarityTier.EPIK -> 0.30f
                RarityTier.NADIR -> 0.25f
                RarityTier.YAYGIN -> 0.14f
                RarityTier.TUZAK -> 0.22f
              },
            ),
            Color.Transparent,
          ),
          center = Offset(size.width / 2f, size.height / 2f),
          radius = size.maxDimension * 0.62f,
        ),
        radius = size.maxDimension * 0.62f,
        center = Offset(size.width / 2f, size.height / 2f),
      )

      // Legendary rotating golden light rays behind item
      if (rarity == RarityTier.EFSANEVI) {
        val deg = shimmerProgress * 360f
        rotate(degrees = deg, pivot = Offset(size.width / 2f, size.height / 2f)) {
          val rayLen = size.maxDimension * 0.65f
          for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            drawLine(
              color = Color(0xFFFDE68A).copy(alpha = 0.22f),
              start = Offset(size.width / 2f, size.height / 2f),
              end = Offset(
                size.width / 2f + cos(angle).toFloat() * rayLen,
                size.height / 2f + sin(angle).toFloat() * rayLen,
              ),
              strokeWidth = 7f,
              cap = StrokeCap.Round,
            )
          }
        }
      }

      // Outer dark comic ink rim + main rarity rim
      drawRoundRect(
        color = Color(0xFF091326),
        topLeft = Offset(1.5f, 1.5f),
        size = Size(size.width - 3f, size.height - 3f),
        cornerRadius = CornerRadius(cr, cr),
        style = Stroke(width = 6f),
      )
      drawRoundRect(
        brush = when (rarity) {
          RarityTier.EFSANEVI -> Brush.sweepGradient(
            colors = listOf(
              Color(0xFFFBBF24),
              Color(0xFFFFF7CC),
              Color(0xFFD97706),
              Color(0xFFFDE68A),
              Color(0xFFFBBF24),
            ),
          )
          RarityTier.YAYGIN -> Brush.linearGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFF1F5F9)),
          )
          else -> Brush.linearGradient(
            colors = listOf(frameColor, frameColor.copy(alpha = 0.72f), frameColor),
          )
        },
        topLeft = Offset(3f, 3f),
        size = Size(size.width - 6f, size.height - 6f),
        cornerRadius = CornerRadius(cr - 1f, cr - 1f),
        style = Stroke(width = if (rarity == RarityTier.EFSANEVI) 4.5f else 3.5f),
      )

      // Trap: jagged red crack lines on top-right & bottom-left corners
      if (rarity == RarityTier.TUZAK) {
        val crack1 = Path().apply {
          moveTo(size.width * 0.78f, 3f)
          lineTo(size.width * 0.72f, size.height * 0.16f)
          lineTo(size.width * 0.82f, size.height * 0.25f)
          lineTo(size.width * 0.75f, size.height * 0.36f)
        }
        val crack2 = Path().apply {
          moveTo(3f, size.height * 0.68f)
          lineTo(size.width * 0.16f, size.height * 0.74f)
          lineTo(size.width * 0.12f, size.height * 0.85f)
        }
        drawPath(
          path = crack1,
          color = Color(0xFFEF4444),
          style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
          path = crack2,
          color = Color(0xFFEF4444).copy(alpha = 0.85f),
          style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }

      // Epic & Legendary corner sparkles
      if (rarity == RarityTier.EPIK || rarity == RarityTier.EFSANEVI) {
        val sparkleAlpha = (0.45f + 0.55f * sin(shimmerProgress * 2f * PI).toFloat()).coerceIn(0.2f, 1f)
        val sparkleColor = if (rarity == RarityTier.EFSANEVI) Color(0xFFFFF7CC) else Color(0xFFE9D5FF)
        drawSparkleStar(
          center = Offset(size.width * 0.84f, size.height * 0.17f),
          radius = 7f,
          color = sparkleColor.copy(alpha = sparkleAlpha),
        )
        drawSparkleStar(
          center = Offset(size.width * 0.16f, size.height * 0.83f),
          radius = 5.5f,
          color = sparkleColor.copy(alpha = 1.15f - sparkleAlpha),
        )
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding),
      contentAlignment = Alignment.Center,
      content = content,
    )
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkleStar(
  center: Offset,
  radius: Float,
  color: Color,
) {
  val path = Path().apply {
    moveTo(center.x, center.y - radius)
    lineTo(center.x + radius * 0.28f, center.y - radius * 0.28f)
    lineTo(center.x + radius, center.y)
    lineTo(center.x + radius * 0.28f, center.y + radius * 0.28f)
    lineTo(center.x, center.y + radius)
    lineTo(center.x - radius * 0.28f, center.y + radius * 0.28f)
    lineTo(center.x - radius, center.y)
    lineTo(center.x - radius * 0.28f, center.y - radius * 0.28f)
    close()
  }
  drawPath(path = path, color = color)
}

/**
 * Warm illuminated workshop desk backdrop (wood planks, metal side brackets, overhead lamp glow).
 */
@Composable
fun WorkbenchDeskBackground(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    // Base warm dark workshop wall-to-desk gradient
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          Color(0xFF0F1E36),
          Color(0xFF281A10),
          Color(0xFF472E1B),
          Color(0xFF311F12),
        ),
      ),
    )

    // Horizontal wood planks texture
    val plankCount = 7
    val plankHeight = size.height / plankCount
    for (i in 0 until plankCount) {
      val topY = i * plankHeight
      if (i % 2 == 0) {
        drawRect(
          color = Color(0xFF5A3B23).copy(alpha = 0.22f),
          topLeft = Offset(0f, topY),
          size = Size(size.width, plankHeight),
        )
      }
      // Plank seam line
      drawLine(
        color = Color(0xFF1A0F08).copy(alpha = 0.55f),
        start = Offset(0f, topY),
        end = Offset(size.width, topY),
        strokeWidth = 2.5f,
      )
      // Subtle wood grain waves
      drawLine(
        color = Color(0xFFC89B6E).copy(alpha = 0.08f),
        start = Offset(size.width * 0.08f, topY + plankHeight * 0.35f),
        end = Offset(size.width * 0.92f, topY + plankHeight * 0.42f),
        strokeWidth = 2f,
      )
    }

    // Brushed steel side rails with rivets
    val railW = 10.dp.toPx()
    drawRect(
      color = Color(0xFF1E2D45).copy(alpha = 0.85f),
      topLeft = Offset(0f, 0f),
      size = Size(railW, size.height),
    )
    drawRect(
      color = Color(0xFF1E2D45).copy(alpha = 0.85f),
      topLeft = Offset(size.width - railW, 0f),
      size = Size(railW, size.height),
    )
    val rivetStep = 72.dp.toPx()
    var ry = 24.dp.toPx()
    while (ry < size.height) {
      drawCircle(color = Color(0xFF64748B), radius = 2.5.dp.toPx(), center = Offset(railW / 2f, ry))
      drawCircle(
        color = Color(0xFF64748B),
        radius = 2.5.dp.toPx(),
        center = Offset(size.width - railW / 2f, ry),
      )
      ry += rivetStep
    }

    // Warm overhead workshop spotlight cone
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFFFBBF24).copy(alpha = 0.22f),
          Color(0xFFC89B6E).copy(alpha = 0.08f),
          Color.Transparent,
        ),
        center = Offset(size.width / 2f, size.height * 0.18f),
        radius = size.maxDimension * 0.68f,
      ),
      radius = size.maxDimension * 0.68f,
      center = Offset(size.width / 2f, size.height * 0.18f),
    )
  }
}

/**
 * Subtle industrial depot ambient backdrop with warm overhead golden spotlight and faint architectural grid.
 */
@Composable
fun WarehouseAmbientBackdrop(
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Canvas(modifier = modifier.fillMaxSize()) {
    // Rich deep navy base gradient
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(colors.navyAbyss, colors.navyDeep, Color(0xFF0A1426)),
      ),
    )

    // Subtle warehouse blueprint / steel grid lines
    val stepPx = 36.dp.toPx()
    var x = stepPx
    while (x < size.width) {
      drawLine(
        color = Color(0xFF334E73).copy(alpha = 0.08f),
        start = Offset(x, 0f),
        end = Offset(x, size.height),
        strokeWidth = 1f,
      )
      x += stepPx
    }
    var y = stepPx
    while (y < size.height) {
      drawLine(
        color = Color(0xFF334E73).copy(alpha = 0.08f),
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 1f,
      )
      y += stepPx
    }

    // Warm overhead depot spotlight glow
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFFFBBF24).copy(alpha = 0.11f),
          Color(0xFFC89B6E).copy(alpha = 0.04f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.5f, size.height * 0.06f),
        radius = size.maxDimension * 0.58f,
      ),
      radius = size.maxDimension * 0.58f,
      center = Offset(size.width * 0.5f, size.height * 0.06f),
    )

    // Subtle cool cyan scanner glow near bottom corner
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFF38BDF8).copy(alpha = 0.06f),
          Color.Transparent,
        ),
        center = Offset(size.width * 0.88f, size.height * 0.90f),
        radius = size.maxDimension * 0.42f,
      ),
      radius = size.maxDimension * 0.42f,
      center = Offset(size.width * 0.88f, size.height * 0.90f),
    )
  }
}

@Composable
fun FlyingGoldCoinsOverlay(
  triggerKey: Any,
  earnedAmount: Int = 0,
  modifier: Modifier = Modifier,
) {
  SaleCelebrationGoldOverlay(
    triggerKey = triggerKey,
    earnedAmount = earnedAmount,
    modifier = modifier,
  )
}

