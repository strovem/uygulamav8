package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ItemCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val InkColor = Color(0xFF091326)

/**
 * Bold dark-outlined, vibrant cartoon-game vector illustration for every item in GameCatalog.
 * Rendered at zero latency on Compose Canvas with crisp vector paths at any DPI.
 */
@Composable
fun ProductIllustration(
  catalogItemId: String,
  category: ItemCategory,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val s = size.minDimension
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    val strokeW = (s * 0.048f).coerceIn(2.2f, 6f)

    // Soft grounded shadow under every item
    drawOval(
      color = Color.Black.copy(alpha = 0.32f),
      topLeft = Offset(ox + s * 0.16f, oy + s * 0.84f),
      size = Size(s * 0.68f, s * 0.11f),
    )

    when (catalogItemId) {
      "item_e1" -> drawBrokenHeadphones(ox, oy, s, strokeW)
      "item_e2" -> drawEarbudsCase(ox, oy, s, strokeW)
      "item_e3" -> drawMechanicalKeyboard(ox, oy, s, strokeW)
      "item_e4" -> drawRetroConsole(ox, oy, s, strokeW)
      "item_m1" -> drawSingleSneaker(ox, oy, s, strokeW, isLimited = false)
      "item_m2" -> drawSunglasses(ox, oy, s, strokeW)
      "item_m3" -> drawSingleSneaker(ox, oy, s, strokeW, isLimited = true)
      "item_m4" -> drawLeatherTravelBag(ox, oy, s, strokeW)
      "item_h1" -> drawCrackedThermos(ox, oy, s, strokeW)
      "item_h2" -> drawSmartDeskLamp(ox, oy, s, strokeW)
      "item_h3" -> drawEspressoMachine(ox, oy, s, strokeW)
      "item_h4" -> drawRobotVacuum(ox, oy, s, strokeW)
      "item_k1" -> drawAnalogCamera(ox, oy, s, strokeW)
      "item_k2" -> drawSignedComic(ox, oy, s, strokeW)
      "item_k3" -> drawVintageTurntable(ox, oy, s, strokeW)
      "item_k4" -> drawCollectibleFigure(ox, oy, s, strokeW)
      "item_g1" -> drawPerfumeBottle(ox, oy, s, strokeW)
      "item_g2" -> drawPocketWatch(ox, oy, s, strokeW)
      "item_g3" -> drawLuxuryWristwatch(ox, oy, s, strokeW)
      "item_g4" -> drawAntiqueCompass(ox, oy, s, strokeW)
      else -> when (category) {
        ItemCategory.ELEKTRONIK -> drawRetroConsole(ox, oy, s, strokeW)
        ItemCategory.MODA_AKSESUAR -> drawLeatherTravelBag(ox, oy, s, strokeW)
        ItemCategory.EV_YASAM -> drawSmartDeskLamp(ox, oy, s, strokeW)
        ItemCategory.KOLEKSIYON_HOBI -> drawAnalogCamera(ox, oy, s, strokeW)
        ItemCategory.GUMRUK_LUKS -> drawLuxuryWristwatch(ox, oy, s, strokeW)
      }
    }
  }
}

private fun DrawScope.drawOutlinedRect(
  topLeft: Offset,
  size: Size,
  fill: Color,
  strokeW: Float,
  radius: Float = 10f,
) {
  drawRoundRect(color = fill, topLeft = topLeft, size = size, cornerRadius = CornerRadius(radius, radius))
  drawRoundRect(
    color = InkColor,
    topLeft = topLeft,
    size = size,
    cornerRadius = CornerRadius(radius, radius),
    style = Stroke(width = strokeW, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawOutlinedCircle(
  center: Offset,
  radius: Float,
  fill: Color,
  strokeW: Float,
) {
  drawCircle(color = fill, radius = radius, center = center)
  drawCircle(color = InkColor, radius = radius, center = center, style = Stroke(width = strokeW))
}

private fun DrawScope.drawBrokenHeadphones(ox: Float, oy: Float, s: Float, sw: Float) {
  // Tangled red wire below
  val wire = Path().apply {
    moveTo(ox + s * 0.25f, oy + s * 0.68f)
    cubicTo(ox + s * 0.15f, oy + s * 0.86f, ox + s * 0.55f, oy + s * 0.74f, ox + s * 0.72f, oy + s * 0.85f)
  }
  drawPath(wire, color = Color(0xFFEF4444), style = Stroke(width = sw * 0.9f, cap = StrokeCap.Round))

  // Headband arc
  drawArc(
    color = InkColor,
    startAngle = 190f,
    sweepAngle = 160f,
    useCenter = false,
    topLeft = Offset(ox + s * 0.18f, oy + s * 0.15f),
    size = Size(s * 0.64f, s * 0.60f),
    style = Stroke(width = sw * 2.5f, cap = StrokeCap.Round),
  )
  drawArc(
    color = Color(0xFFEF4444),
    startAngle = 190f,
    sweepAngle = 160f,
    useCenter = false,
    topLeft = Offset(ox + s * 0.18f, oy + s * 0.15f),
    size = Size(s * 0.64f, s * 0.60f),
    style = Stroke(width = sw * 1.4f, cap = StrokeCap.Round),
  )

  // Left & Right earcups
  drawOutlinedRect(Offset(ox + s * 0.13f, oy + s * 0.44f), Size(s * 0.20f, s * 0.28f), Color(0xFF334155), sw, s * 0.08f)
  drawOutlinedRect(Offset(ox + s * 0.67f, oy + s * 0.46f), Size(s * 0.20f, s * 0.28f), Color(0xFF334155), sw, s * 0.08f)
  // Crack mark on right cup
  drawLine(
    color = Color(0xFFFBBF24),
    start = Offset(ox + s * 0.73f, oy + s * 0.52f),
    end = Offset(ox + s * 0.81f, oy + s * 0.66f),
    strokeWidth = sw * 0.7f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawEarbudsCase(ox: Float, oy: Float, s: Float, sw: Float) {
  // Open charging case
  drawOutlinedRect(Offset(ox + s * 0.20f, oy + s * 0.36f), Size(s * 0.60f, s * 0.44f), Color(0xFFE2E8F0), sw, s * 0.14f)
  // Open lid behind
  drawOutlinedRect(Offset(ox + s * 0.22f, oy + s * 0.14f), Size(s * 0.56f, s * 0.24f), Color(0xFFF8FAFC), sw, s * 0.11f)
  // Interior dark tray
  drawRoundRect(
    color = Color(0xFF1E293B),
    topLeft = Offset(ox + s * 0.27f, oy + s * 0.39f),
    size = Size(s * 0.46f, s * 0.14f),
    cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
  )
  // Two cyan earbuds peeking out
  drawOutlinedCircle(Offset(ox + s * 0.39f, oy + s * 0.37f), s * 0.075f, Color(0xFF38BDF8), sw * 0.8f)
  drawOutlinedCircle(Offset(ox + s * 0.61f, oy + s * 0.37f), s * 0.075f, Color(0xFF38BDF8), sw * 0.8f)
  // Status LED green dot
  drawCircle(color = Color(0xFF22C55E), radius = s * 0.032f, center = Offset(ox + s * 0.50f, oy + s * 0.62f))
}

private fun DrawScope.drawMechanicalKeyboard(ox: Float, oy: Float, s: Float, sw: Float) {
  drawOutlinedRect(Offset(ox + s * 0.08f, oy + s * 0.30f), Size(s * 0.84f, s * 0.44f), Color(0xFF1E293B), sw, s * 0.08f)
  // RGB underglow strip
  drawLine(
    brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFFBBF24))),
    start = Offset(ox + s * 0.13f, oy + s * 0.70f),
    end = Offset(ox + s * 0.87f, oy + s * 0.70f),
    strokeWidth = sw * 1.1f,
    cap = StrokeCap.Round,
  )
  // Keycaps grid
  val keyColors = listOf(Color(0xFF38BDF8), Color(0xFFF8FAFC), Color(0xFFF8FAFC), Color(0xFFF8FAFC), Color(0xFFF8FAFC), Color(0xFFEF4444))
  for (row in 0..2) {
    for (col in 0..5) {
      val kx = ox + s * (0.14f + col * 0.122f)
      val ky = oy + s * (0.36f + row * 0.095f)
      val kw = if (row == 2 && col == 2) s * 0.22f else s * 0.095f
      if (row == 2 && col == 3) continue
      val fill = if (row == 0) keyColors[col] else if (row == 2 && col == 2) Color(0xFFFBBF24) else Color(0xFFCBD5E1)
      drawOutlinedRect(Offset(kx, ky), Size(kw, s * 0.072f), fill, sw * 0.55f, s * 0.02f)
    }
  }
}

private fun DrawScope.drawRetroConsole(ox: Float, oy: Float, s: Float, sw: Float) {
  // Vibrant purple handheld body
  drawOutlinedRect(Offset(ox + s * 0.18f, oy + s * 0.10f), Size(s * 0.64f, s * 0.78f), Color(0xFFA855F7), sw, s * 0.12f)
  // Screen bezel
  drawOutlinedRect(Offset(ox + s * 0.25f, oy + s * 0.18f), Size(s * 0.50f, s * 0.34f), Color(0xFF0F172A), sw * 0.8f, s * 0.06f)
  // Bright retro green-cyan display with pixel shine
  drawRoundRect(
    color = Color(0xFF4ADE80),
    topLeft = Offset(ox + s * 0.30f, oy + s * 0.22f),
    size = Size(s * 0.40f, s * 0.26f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
  )
  drawLine(
    color = Color.White.copy(alpha = 0.65f),
    start = Offset(ox + s * 0.34f, oy + s * 0.26f),
    end = Offset(ox + s * 0.46f, oy + s * 0.26f),
    strokeWidth = sw * 0.7f,
    cap = StrokeCap.Round,
  )
  // D-Pad left
  drawRect(color = InkColor, topLeft = Offset(ox + s * 0.27f, oy + s * 0.63f), size = Size(s * 0.17f, s * 0.06f))
  drawRect(color = InkColor, topLeft = Offset(ox + s * 0.325f, oy + s * 0.575f), size = Size(s * 0.06f, s * 0.17f))
  // A & B glossy red/gold buttons
  drawOutlinedCircle(Offset(ox + s * 0.68f, oy + s * 0.61f), s * 0.055f, Color(0xFFEF4444), sw * 0.7f)
  drawOutlinedCircle(Offset(ox + s * 0.57f, oy + s * 0.70f), s * 0.055f, Color(0xFFFBBF24), sw * 0.7f)
}

private fun DrawScope.drawSingleSneaker(ox: Float, oy: Float, s: Float, sw: Float, isLimited: Boolean) {
  val bodyColor = if (isLimited) Color(0xFF38BDF8) else Color(0xFF94A3B8)
  val accentColor = if (isLimited) Color(0xFFFBBF24) else Color(0xFFEF4444)

  val upper = Path().apply {
    moveTo(ox + s * 0.14f, oy + s * 0.66f)
    lineTo(ox + s * 0.20f, oy + s * 0.30f)
    lineTo(ox + s * 0.42f, oy + s * 0.32f)
    lineTo(ox + s * 0.56f, oy + s * 0.50f)
    lineTo(ox + s * 0.84f, oy + s * 0.54f)
    quadraticTo(ox + s * 0.90f, oy + s * 0.64f, ox + s * 0.85f, oy + s * 0.70f)
    lineTo(ox + s * 0.14f, oy + s * 0.70f)
    close()
  }
  drawPath(upper, color = bodyColor)
  drawPath(upper, color = InkColor, style = Stroke(width = sw, join = StrokeJoin.Round))

  // Sole
  drawOutlinedRect(Offset(ox + s * 0.12f, oy + s * 0.68f), Size(s * 0.76f, s * 0.11f), Color(0xFFF8FAFC), sw, s * 0.05f)
  // Lightning/swoosh stripe
  val stripe = Path().apply {
    moveTo(ox + s * 0.28f, oy + s * 0.58f)
    lineTo(ox + s * 0.58f, oy + s * 0.52f)
    lineTo(ox + s * 0.48f, oy + s * 0.64f)
    close()
  }
  drawPath(stripe, color = accentColor)
  drawPath(stripe, color = InkColor, style = Stroke(width = sw * 0.65f, join = StrokeJoin.Round))
  // Laces
  for (i in 0..2) {
    val ly = oy + s * (0.40f + i * 0.055f)
    drawLine(Color.White, Offset(ox + s * 0.44f, ly), Offset(ox + s * 0.53f, ly - s * 0.02f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
  }
}

private fun DrawScope.drawSunglasses(ox: Float, oy: Float, s: Float, sw: Float) {
  // Bridge
  drawLine(InkColor, Offset(ox + s * 0.44f, oy + s * 0.46f), Offset(ox + s * 0.56f, oy + s * 0.46f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
  // Left & Right frames
  drawOutlinedRect(Offset(ox + s * 0.10f, oy + s * 0.36f), Size(s * 0.36f, s * 0.28f), Color(0xFF0EA5E9), sw, s * 0.09f)
  drawOutlinedRect(Offset(ox + s * 0.54f, oy + s * 0.36f), Size(s * 0.36f, s * 0.28f), Color(0xFF0EA5E9), sw, s * 0.09f)
  // Diagonal white lens glints
  drawLine(Color.White.copy(alpha = 0.8f), Offset(ox + s * 0.18f, oy + s * 0.56f), Offset(ox + s * 0.30f, oy + s * 0.42f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
  drawLine(Color.White.copy(alpha = 0.8f), Offset(ox + s * 0.62f, oy + s * 0.56f), Offset(ox + s * 0.74f, oy + s * 0.42f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
  // Gold temple tips
  drawLine(Color(0xFFFBBF24), Offset(ox + s * 0.10f, oy + s * 0.40f), Offset(ox + s * 0.20f, oy + s * 0.28f), strokeWidth = sw, cap = StrokeCap.Round)
  drawLine(Color(0xFFFBBF24), Offset(ox + s * 0.90f, oy + s * 0.40f), Offset(ox + s * 0.80f, oy + s * 0.28f), strokeWidth = sw, cap = StrokeCap.Round)
}

private fun DrawScope.drawLeatherTravelBag(ox: Float, oy: Float, s: Float, sw: Float) {
  // Top arched handle
  drawArc(
    color = InkColor,
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = false,
    topLeft = Offset(ox + s * 0.34f, oy + s * 0.16f),
    size = Size(s * 0.32f, s * 0.26f),
    style = Stroke(width = sw * 2.1f, cap = StrokeCap.Round),
  )
  drawArc(
    color = Color(0xFFC89B6E),
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = false,
    topLeft = Offset(ox + s * 0.34f, oy + s * 0.16f),
    size = Size(s * 0.32f, s * 0.26f),
    style = Stroke(width = sw * 1.1f, cap = StrokeCap.Round),
  )
  // Rich warm leather duffel body
  drawOutlinedRect(Offset(ox + s * 0.12f, oy + s * 0.32f), Size(s * 0.76f, s * 0.48f), Color(0xFFB45309), sw, s * 0.12f)
  // Vertical belt straps
  drawOutlinedRect(Offset(ox + s * 0.26f, oy + s * 0.32f), Size(s * 0.09f, s * 0.48f), Color(0xFF78350F), sw * 0.75f, s * 0.02f)
  drawOutlinedRect(Offset(ox + s * 0.65f, oy + s * 0.32f), Size(s * 0.09f, s * 0.48f), Color(0xFF78350F), sw * 0.75f, s * 0.02f)
  // Gold luggage tag & clasps
  drawOutlinedRect(Offset(ox + s * 0.44f, oy + s * 0.48f), Size(s * 0.12f, s * 0.14f), Color(0xFFFBBF24), sw * 0.75f, s * 0.03f)
}

private fun DrawScope.drawCrackedThermos(ox: Float, oy: Float, s: Float, sw: Float) {
  // Cap
  drawOutlinedRect(Offset(ox + s * 0.35f, oy + s * 0.12f), Size(s * 0.30f, s * 0.14f), Color(0xFF334155), sw, s * 0.04f)
  // Bottle body
  drawOutlinedRect(Offset(ox + s * 0.30f, oy + s * 0.24f), Size(s * 0.40f, s * 0.58f), Color(0xFFEF4444), sw, s * 0.09f)
  // Steel band
  drawOutlinedRect(Offset(ox + s * 0.30f, oy + s * 0.64f), Size(s * 0.40f, s * 0.12f), Color(0xFFCBD5E1), sw * 0.8f, s * 0.02f)
  // Jagged dark dent/crack
  val crack = Path().apply {
    moveTo(ox + s * 0.40f, oy + s * 0.36f)
    lineTo(ox + s * 0.54f, oy + s * 0.44f)
    lineTo(ox + s * 0.45f, oy + s * 0.53f)
    lineTo(ox + s * 0.58f, oy + s * 0.60f)
  }
  drawPath(crack, color = InkColor, style = Stroke(width = sw * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawSmartDeskLamp(ox: Float, oy: Float, s: Float, sw: Float) {
  // Warm glow cone
  val cone = Path().apply {
    moveTo(ox + s * 0.48f, oy + s * 0.38f)
    lineTo(ox + s * 0.76f, oy + s * 0.38f)
    lineTo(ox + s * 0.86f, oy + s * 0.76f)
    lineTo(ox + s * 0.40f, oy + s * 0.76f)
    close()
  }
  drawPath(cone, color = Color(0xFFFBBF24).copy(alpha = 0.28f))
  // Arm stem
  val arm = Path().apply {
    moveTo(ox + s * 0.36f, oy + s * 0.74f)
    lineTo(ox + s * 0.24f, oy + s * 0.46f)
    lineTo(ox + s * 0.52f, oy + s * 0.22f)
  }
  drawPath(arm, color = InkColor, style = Stroke(width = sw * 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
  drawPath(arm, color = Color(0xFFCBD5E1), style = Stroke(width = sw * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
  // Lamp shade
  val shade = Path().apply {
    moveTo(ox + s * 0.46f, oy + s * 0.16f)
    lineTo(ox + s * 0.68f, oy + s * 0.16f)
    lineTo(ox + s * 0.80f, oy + s * 0.38f)
    lineTo(ox + s * 0.42f, oy + s * 0.38f)
    close()
  }
  drawPath(shade, color = Color(0xFFFBBF24))
  drawPath(shade, color = InkColor, style = Stroke(width = sw, join = StrokeJoin.Round))
  // Base
  drawOutlinedRect(Offset(ox + s * 0.20f, oy + s * 0.72f), Size(s * 0.36f, s * 0.10f), Color(0xFF38BDF8), sw, s * 0.05f)
}

private fun DrawScope.drawEspressoMachine(ox: Float, oy: Float, s: Float, sw: Float) {
  // Chrome machine body
  drawOutlinedRect(Offset(ox + s * 0.20f, oy + s * 0.16f), Size(s * 0.60f, s * 0.66f), Color(0xFFCBD5E1), sw, s * 0.08f)
  // Dark brew chamber recess
  drawOutlinedRect(Offset(ox + s * 0.28f, oy + s * 0.40f), Size(s * 0.44f, s * 0.32f), Color(0xFF1E293B), sw * 0.8f, s * 0.04f)
  // Pressure gauge
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.28f), s * 0.075f, Color(0xFFFEF3C7), sw * 0.7f)
  drawLine(Color(0xFFEF4444), Offset(ox + s * 0.50f, oy + s * 0.28f), Offset(ox + s * 0.54f, oy + s * 0.24f), strokeWidth = sw * 0.6f)
  // Coffee cup + crema
  drawOutlinedRect(Offset(ox + s * 0.40f, oy + s * 0.54f), Size(s * 0.20f, s * 0.16f), Color(0xFFF8FAFC), sw * 0.75f, s * 0.04f)
  drawLine(Color(0xFF78350F), Offset(ox + s * 0.50f, oy + s * 0.43f), Offset(ox + s * 0.50f, oy + s * 0.54f), strokeWidth = sw * 0.85f)
}

private fun DrawScope.drawRobotVacuum(ox: Float, oy: Float, s: Float, sw: Float) {
  // Circular glossy disc
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.52f), s * 0.36f, Color(0xFF334155), sw)
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.52f), s * 0.28f, Color(0xFF475569), sw * 0.75f)
  // Lidar turret
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.46f), s * 0.10f, Color(0xFF38BDF8), sw * 0.8f)
  // Glowing power ring
  drawCircle(color = Color(0xFF22C55E), radius = s * 0.045f, center = Offset(ox + s * 0.50f, oy + s * 0.68f))
}

private fun DrawScope.drawAnalogCamera(ox: Float, oy: Float, s: Float, sw: Float) {
  // Top prism hump & shutter button
  drawOutlinedRect(Offset(ox + s * 0.34f, oy + s * 0.20f), Size(s * 0.32f, s * 0.14f), Color(0xFFE2E8F0), sw, s * 0.04f)
  drawOutlinedRect(Offset(ox + s * 0.70f, oy + s * 0.23f), Size(s * 0.11f, s * 0.08f), Color(0xFFEF4444), sw * 0.8f, s * 0.03f)
  // Camera body (silver top + dark leather grip)
  drawOutlinedRect(Offset(ox + s * 0.12f, oy + s * 0.30f), Size(s * 0.76f, s * 0.50f), Color(0xFF1E293B), sw, s * 0.08f)
  drawOutlinedRect(Offset(ox + s * 0.12f, oy + s * 0.30f), Size(s * 0.76f, s * 0.15f), Color(0xFFCBD5E1), sw, s * 0.06f)
  // Big multi-ring lens
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.57f), s * 0.18f, Color(0xFF94A3B8), sw)
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.57f), s * 0.12f, Color(0xFF0EA5E9), sw * 0.8f)
  drawCircle(color = Color.White.copy(alpha = 0.85f), radius = s * 0.035f, center = Offset(ox + s * 0.45f, oy + s * 0.52f))
}

private fun DrawScope.drawSignedComic(ox: Float, oy: Float, s: Float, sw: Float) {
  // Protective comic cover
  drawOutlinedRect(Offset(ox + s * 0.22f, oy + s * 0.12f), Size(s * 0.56f, s * 0.74f), Color(0xFF38BDF8), sw, s * 0.06f)
  // Top banner
  drawOutlinedRect(Offset(ox + s * 0.26f, oy + s * 0.17f), Size(s * 0.48f, s * 0.13f), Color(0xFFFBBF24), sw * 0.7f, s * 0.03f)
  // Comic starburst action emblem
  val bolt = Path().apply {
    moveTo(ox + s * 0.54f, oy + s * 0.36f)
    lineTo(ox + s * 0.38f, oy + s * 0.56f)
    lineTo(ox + s * 0.50f, oy + s * 0.56f)
    lineTo(ox + s * 0.44f, oy + s * 0.76f)
    lineTo(ox + s * 0.64f, oy + s * 0.51f)
    lineTo(ox + s * 0.52f, oy + s * 0.51f)
    close()
  }
  drawPath(bolt, color = Color(0xFFEF4444))
  drawPath(bolt, color = InkColor, style = Stroke(width = sw * 0.75f, join = StrokeJoin.Round))
}

private fun DrawScope.drawVintageTurntable(ox: Float, oy: Float, s: Float, sw: Float) {
  // Warm walnut plinth
  drawOutlinedRect(Offset(ox + s * 0.10f, oy + s * 0.22f), Size(s * 0.80f, s * 0.58f), Color(0xFF9E6B3B), sw, s * 0.08f)
  // Black vinyl record
  drawOutlinedCircle(Offset(ox + s * 0.42f, oy + s * 0.51f), s * 0.24f, Color(0xFF1E293B), sw)
  drawCircle(color = Color(0xFF475569), radius = s * 0.16f, center = Offset(ox + s * 0.42f, oy + s * 0.51f), style = Stroke(width = sw * 0.45f))
  // Red/gold center label
  drawOutlinedCircle(Offset(ox + s * 0.42f, oy + s * 0.51f), s * 0.08f, Color(0xFFFBBF24), sw * 0.65f)
  // Tonearm
  drawOutlinedCircle(Offset(ox + s * 0.76f, oy + s * 0.34f), s * 0.055f, Color(0xFFE2E8F0), sw * 0.7f)
  drawLine(Color(0xFFE2E8F0), Offset(ox + s * 0.76f, oy + s * 0.34f), Offset(ox + s * 0.60f, oy + s * 0.64f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCollectibleFigure(ox: Float, oy: Float, s: Float, sw: Float) {
  // Display window box
  drawOutlinedRect(Offset(ox + s * 0.20f, oy + s * 0.12f), Size(s * 0.60f, s * 0.74f), Color(0xFFA855F7), sw, s * 0.08f)
  drawOutlinedRect(Offset(ox + s * 0.27f, oy + s * 0.22f), Size(s * 0.46f, s * 0.50f), Color(0xFF162A4A), sw * 0.75f, s * 0.05f)
  // Cute stylized hero figure inside
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.40f), s * 0.12f, Color(0xFFFDE68A), sw * 0.8f)
  drawOutlinedRect(Offset(ox + s * 0.39f, oy + s * 0.52f), Size(s * 0.22f, s * 0.16f), Color(0xFF38BDF8), sw * 0.8f, s * 0.05f)
  drawCircle(InkColor, s * 0.024f, Offset(ox + s * 0.45f, oy + s * 0.39f))
  drawCircle(InkColor, s * 0.024f, Offset(ox + s * 0.55f, oy + s * 0.39f))
}

private fun DrawScope.drawPerfumeBottle(ox: Float, oy: Float, s: Float, sw: Float) {
  // Gold atomizer cap
  drawOutlinedRect(Offset(ox + s * 0.39f, oy + s * 0.14f), Size(s * 0.22f, s * 0.14f), Color(0xFFFBBF24), sw, s * 0.04f)
  // Glass flacon filled with rose-gold elixir
  drawOutlinedRect(Offset(ox + s * 0.24f, oy + s * 0.30f), Size(s * 0.52f, s * 0.52f), Color(0xFFF472B6), sw, s * 0.10f)
  // Cream front label
  drawOutlinedRect(Offset(ox + s * 0.34f, oy + s * 0.44f), Size(s * 0.32f, s * 0.22f), Color(0xFFFFFBEB), sw * 0.75f, s * 0.04f)
  // Shine streak
  drawLine(Color.White.copy(alpha = 0.7f), Offset(ox + s * 0.30f, oy + s * 0.36f), Offset(ox + s * 0.30f, oy + s * 0.74f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
}

private fun DrawScope.drawPocketWatch(ox: Float, oy: Float, s: Float, sw: Float) {
  // Top loop ring
  drawCircle(color = InkColor, radius = s * 0.09f, center = Offset(ox + s * 0.50f, oy + s * 0.18f), style = Stroke(width = sw * 1.4f))
  drawCircle(color = Color(0xFFCBD5E1), radius = s * 0.09f, center = Offset(ox + s * 0.50f, oy + s * 0.18f), style = Stroke(width = sw * 0.7f))
  // Silver case & cream dial
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.55f), s * 0.31f, Color(0xFFCBD5E1), sw)
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.55f), s * 0.23f, Color(0xFFFFFBEB), sw * 0.75f)
  // Hands
  drawLine(InkColor, Offset(ox + s * 0.50f, oy + s * 0.55f), Offset(ox + s * 0.50f, oy + s * 0.39f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
  drawLine(Color(0xFF38BDF8), Offset(ox + s * 0.50f, oy + s * 0.55f), Offset(ox + s * 0.62f, oy + s * 0.55f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
}

private fun DrawScope.drawLuxuryWristwatch(ox: Float, oy: Float, s: Float, sw: Float) {
  // Top & bottom leather/gold straps
  drawOutlinedRect(Offset(ox + s * 0.36f, oy + s * 0.08f), Size(s * 0.28f, s * 0.26f), Color(0xFF78350F), sw, s * 0.05f)
  drawOutlinedRect(Offset(ox + s * 0.36f, oy + s * 0.66f), Size(s * 0.28f, s * 0.24f), Color(0xFF78350F), sw, s * 0.05f)
  // Crown knob
  drawOutlinedRect(Offset(ox + s * 0.74f, oy + s * 0.45f), Size(s * 0.08f, s * 0.10f), Color(0xFFFBBF24), sw * 0.75f, s * 0.02f)
  // Gold bezel & royal navy dial
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.50f), s * 0.26f, Color(0xFFFBBF24), sw)
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.50f), s * 0.19f, Color(0xFF0F1E36), sw * 0.75f)
  // Golden hands & markers
  drawLine(Color(0xFFFDE68A), Offset(ox + s * 0.50f, oy + s * 0.50f), Offset(ox + s * 0.50f, oy + s * 0.37f), strokeWidth = sw * 0.8f, cap = StrokeCap.Round)
  drawLine(Color(0xFFFBBF24), Offset(ox + s * 0.50f, oy + s * 0.50f), Offset(ox + s * 0.60f, oy + s * 0.44f), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
  drawCircle(Color(0xFFFDE68A), s * 0.03f, Offset(ox + s * 0.50f, oy + s * 0.50f))
}

private fun DrawScope.drawAntiqueCompass(ox: Float, oy: Float, s: Float, sw: Float) {
  // Golden compass ring
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.52f), s * 0.34f, Color(0xFFFBBF24), sw)
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.52f), s * 0.25f, Color(0xFFFFFBEB), sw * 0.8f)
  // Cardinal ticks
  for (i in 0 until 4) {
    val a = (i * 90.0) * PI / 180.0
    drawLine(
      color = InkColor,
      start = Offset(ox + s * 0.50f + cos(a).toFloat() * s * 0.19f, oy + s * 0.52f + sin(a).toFloat() * s * 0.19f),
      end = Offset(ox + s * 0.50f + cos(a).toFloat() * s * 0.24f, oy + s * 0.52f + sin(a).toFloat() * s * 0.24f),
      strokeWidth = sw * 0.7f,
      cap = StrokeCap.Round,
    )
  }
  // Red North / Navy South diamond needle
  val north = Path().apply {
    moveTo(ox + s * 0.50f, oy + s * 0.31f)
    lineTo(ox + s * 0.56f, oy + s * 0.52f)
    lineTo(ox + s * 0.44f, oy + s * 0.52f)
    close()
  }
  val south = Path().apply {
    moveTo(ox + s * 0.50f, oy + s * 0.73f)
    lineTo(ox + s * 0.56f, oy + s * 0.52f)
    lineTo(ox + s * 0.44f, oy + s * 0.52f)
    close()
  }
  drawPath(north, color = Color(0xFFEF4444))
  drawPath(south, color = Color(0xFF1E3A8A))
  drawPath(north, color = InkColor, style = Stroke(width = sw * 0.55f, join = StrokeJoin.Round))
  drawPath(south, color = InkColor, style = Stroke(width = sw * 0.55f, join = StrokeJoin.Round))
  drawOutlinedCircle(Offset(ox + s * 0.50f, oy + s * 0.52f), s * 0.045f, Color(0xFFFBBF24), sw * 0.6f)
}
