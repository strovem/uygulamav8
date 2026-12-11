package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CustomerArchetype
import com.example.model.NegotiationOutcome

enum class CustomerMood {
  SMILING,
  SKEPTICAL,
  ANGRY,
}

fun resolveCustomerMood(patience: Int, outcome: NegotiationOutcome): CustomerMood = when {
  outcome == NegotiationOutcome.SOLD -> CustomerMood.SMILING
  outcome == NegotiationOutcome.CAUGHT_FRAUD ||
    outcome == NegotiationOutcome.WALKED_OUT ||
    outcome == NegotiationOutcome.REJECTED -> CustomerMood.ANGRY
  patience >= 60 -> CustomerMood.SMILING
  patience >= 30 -> CustomerMood.SKEPTICAL
  else -> CustomerMood.ANGRY
}

/**
 * Stylized bold dark-outlined cartoon portrait for each of the 4 customer archetypes.
 * Facial expression dynamically adapts to customer patience & negotiation outcome.
 */
@Composable
fun CustomerPortrait(
  archetype: CustomerArchetype,
  patience: Int,
  outcome: NegotiationOutcome,
  modifier: Modifier = Modifier,
) {
  val mood = resolveCustomerMood(patience, outcome)

  Canvas(modifier = modifier.fillMaxSize()) {
    val s = size.minDimension
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    val ink = Color(0xFF091326)
    val sw = (s * 0.045f).coerceIn(2f, 4.5f)

    val (bgColor, shirtColor, skinColor, hairColor) = when (archetype) {
      CustomerArchetype.PAZARLIKCI -> QuadColor(
        Color(0xFF422D09),
        Color(0xFFD97706),
        Color(0xFFF6C296),
        Color(0xFF451A03),
      )
      CustomerArchetype.ACELECI -> QuadColor(
        Color(0xFF0C2E4A),
        Color(0xFF0EA5E9),
        Color(0xFFFBD1A2),
        Color(0xFF1E293B),
      )
      CustomerArchetype.KOLEKSIYONCU -> QuadColor(
        Color(0xFF2E144D),
        Color(0xFF9333EA),
        Color(0xFFF7CBA8),
        Color(0xFF7C2D12),
      )
      CustomerArchetype.SUPHECI_UZMAN -> QuadColor(
        Color(0xFF3D220A),
        Color(0xFF475569),
        Color(0xFFEDBA92),
        Color(0xFF94A3B8),
      )
    }

    // Circular portrait medallion backdrop
    drawCircle(color = bgColor, radius = s * 0.48f, center = Offset(ox + s * 0.50f, oy + s * 0.50f))

    // Shoulders / Coat
    val shoulders = Path().apply {
      moveTo(ox + s * 0.14f, oy + s * 0.94f)
      quadraticTo(ox + s * 0.50f, oy + s * 0.64f, ox + s * 0.86f, oy + s * 0.94f)
      close()
    }
    drawPath(shoulders, color = shirtColor)
    drawPath(shoulders, color = ink, style = Stroke(width = sw, join = StrokeJoin.Round))

    // Collar / Scarf / Bowtie accent per archetype
    when (archetype) {
      CustomerArchetype.KOLEKSIYONCU -> {
        // Gold bowtie
        val bow = Path().apply {
          moveTo(ox + s * 0.40f, oy + s * 0.78f)
          lineTo(ox + s * 0.60f, oy + s * 0.86f)
          lineTo(ox + s * 0.60f, oy + s * 0.78f)
          lineTo(ox + s * 0.40f, oy + s * 0.86f)
          close()
        }
        drawPath(bow, color = Color(0xFFFBBF24))
        drawPath(bow, color = ink, style = Stroke(width = sw * 0.7f, join = StrokeJoin.Round))
      }
      CustomerArchetype.SUPHECI_UZMAN -> {
        // Trench coat upturned lapels
        val lapelL = Path().apply {
          moveTo(ox + s * 0.34f, oy + s * 0.72f)
          lineTo(ox + s * 0.48f, oy + s * 0.88f)
          lineTo(ox + s * 0.38f, oy + s * 0.90f)
          close()
        }
        val lapelR = Path().apply {
          moveTo(ox + s * 0.66f, oy + s * 0.72f)
          lineTo(ox + s * 0.52f, oy + s * 0.88f)
          lineTo(ox + s * 0.62f, oy + s * 0.90f)
          close()
        }
        drawPath(lapelL, color = Color(0xFFC89B6E))
        drawPath(lapelR, color = Color(0xFFC89B6E))
        drawPath(lapelL, color = ink, style = Stroke(width = sw * 0.6f))
        drawPath(lapelR, color = ink, style = Stroke(width = sw * 0.6f))
      }
      else -> Unit
    }

    // Neck
    drawRoundRect(
      color = skinColor,
      topLeft = Offset(ox + s * 0.43f, oy + s * 0.64f),
      size = Size(s * 0.14f, s * 0.14f),
      cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
    )

    // Ears
    drawCircle(skinColor, s * 0.065f, Offset(ox + s * 0.25f, oy + s * 0.49f))
    drawCircle(ink, s * 0.065f, Offset(ox + s * 0.25f, oy + s * 0.49f), style = Stroke(width = sw * 0.85f))
    drawCircle(skinColor, s * 0.065f, Offset(ox + s * 0.75f, oy + s * 0.49f))
    drawCircle(ink, s * 0.065f, Offset(ox + s * 0.75f, oy + s * 0.49f), style = Stroke(width = sw * 0.85f))

    // Head
    drawCircle(skinColor, s * 0.25f, Offset(ox + s * 0.50f, oy + s * 0.47f))
    drawCircle(ink, s * 0.25f, Offset(ox + s * 0.50f, oy + s * 0.47f), style = Stroke(width = sw))

    // Angry flushed cheeks
    if (mood == CustomerMood.ANGRY) {
      drawCircle(Color(0xFFEF4444).copy(alpha = 0.42f), s * 0.055f, Offset(ox + s * 0.36f, oy + s * 0.54f))
      drawCircle(Color(0xFFEF4444).copy(alpha = 0.42f), s * 0.055f, Offset(ox + s * 0.64f, oy + s * 0.54f))
    }

    // Headgear & Hair per archetype
    when (archetype) {
      CustomerArchetype.PAZARLIKCI -> {
        // Merchant flat cap
        drawArc(
          color = Color(0xFF9E6B3B),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(ox + s * 0.22f, oy + s * 0.18f),
          size = Size(s * 0.56f, s * 0.28f),
        )
        drawArc(
          color = ink,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(ox + s * 0.22f, oy + s * 0.18f),
          size = Size(s * 0.56f, s * 0.28f),
          style = Stroke(width = sw),
        )
        drawLine(ink, Offset(ox + s * 0.24f, oy + s * 0.32f), Offset(ox + s * 0.82f, oy + s * 0.32f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
      }
      CustomerArchetype.ACELECI -> {
        // Spiky hair + cyan visor cap
        drawArc(
          color = Color(0xFF38BDF8),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(ox + s * 0.24f, oy + s * 0.19f),
          size = Size(s * 0.52f, s * 0.24f),
        )
        drawArc(
          color = ink,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(ox + s * 0.24f, oy + s * 0.19f),
          size = Size(s * 0.52f, s * 0.24f),
          style = Stroke(width = sw),
        )
        // Quick headset mic
        drawLine(ink, Offset(ox + s * 0.75f, oy + s * 0.52f), Offset(ox + s * 0.64f, oy + s * 0.60f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
      }
      CustomerArchetype.KOLEKSIYONCU -> {
        // Purple artist/collector beret
        val beret = Path().apply {
          moveTo(ox + s * 0.22f, oy + s * 0.34f)
          cubicTo(ox + s * 0.24f, oy + s * 0.12f, ox + s * 0.80f, oy + s * 0.14f, ox + s * 0.78f, oy + s * 0.32f)
          close()
        }
        drawPath(beret, color = Color(0xFFA855F7))
        drawPath(beret, color = ink, style = Stroke(width = sw, join = StrokeJoin.Round))
      }
      CustomerArchetype.SUPHECI_UZMAN -> {
        // Silver-streaked detective hair
        drawArc(
          color = hairColor,
          startAngle = 190f,
          sweepAngle = 160f,
          useCenter = true,
          topLeft = Offset(ox + s * 0.24f, oy + s * 0.20f),
          size = Size(s * 0.52f, s * 0.24f),
        )
        drawArc(
          color = ink,
          startAngle = 190f,
          sweepAngle = 160f,
          useCenter = false,
          topLeft = Offset(ox + s * 0.24f, oy + s * 0.20f),
          size = Size(s * 0.52f, s * 0.24f),
          style = Stroke(width = sw),
        )
      }
    }

    // Eyes
    val leftEye = Offset(ox + s * 0.41f, oy + s * 0.46f)
    val rightEye = Offset(ox + s * 0.59f, oy + s * 0.46f)
    drawCircle(Color.White, s * 0.048f, leftEye)
    drawCircle(Color.White, s * 0.048f, rightEye)
    drawCircle(ink, s * 0.028f, leftEye)
    drawCircle(ink, s * 0.028f, rightEye)
    drawCircle(Color.White, s * 0.011f, Offset(leftEye.x - s * 0.012f, leftEye.y - s * 0.012f))
    drawCircle(Color.White, s * 0.011f, Offset(rightEye.x - s * 0.012f, rightEye.y - s * 0.012f))

    // Archetype eyewear
    if (archetype == CustomerArchetype.KOLEKSIYONCU) {
      drawCircle(Color(0xFFFBBF24), s * 0.07f, leftEye, style = Stroke(width = sw * 0.7f))
      drawCircle(Color(0xFFFBBF24), s * 0.07f, rightEye, style = Stroke(width = sw * 0.7f))
      drawLine(Color(0xFFFBBF24), Offset(ox + s * 0.48f, oy + s * 0.46f), Offset(ox + s * 0.52f, oy + s * 0.46f), strokeWidth = sw * 0.7f)
    } else if (archetype == CustomerArchetype.SUPHECI_UZMAN) {
      // Gold monocle on right eye
      drawCircle(Color(0xFF38BDF8).copy(alpha = 0.28f), s * 0.078f, rightEye)
      drawCircle(Color(0xFFFBBF24), s * 0.078f, rightEye, style = Stroke(width = sw * 0.85f))
      drawLine(Color(0xFFFBBF24), Offset(ox + s * 0.66f, oy + s * 0.51f), Offset(ox + s * 0.70f, oy + s * 0.68f), strokeWidth = sw * 0.5f)
    }

    // Dynamic Eyebrows based on Mood
    when (mood) {
      CustomerMood.SMILING -> {
        drawLine(ink, Offset(ox + s * 0.35f, oy + s * 0.38f), Offset(ox + s * 0.46f, oy + s * 0.37f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
        drawLine(ink, Offset(ox + s * 0.54f, oy + s * 0.37f), Offset(ox + s * 0.65f, oy + s * 0.38f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
      }
      CustomerMood.SKEPTICAL -> {
        // Left brow flat, right brow arched high
        drawLine(ink, Offset(ox + s * 0.35f, oy + s * 0.39f), Offset(ox + s * 0.46f, oy + s * 0.39f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawLine(ink, Offset(ox + s * 0.54f, oy + s * 0.35f), Offset(ox + s * 0.65f, oy + s * 0.32f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
      }
      CustomerMood.ANGRY -> {
        // Sharp furrowed V-brows
        drawLine(ink, Offset(ox + s * 0.34f, oy + s * 0.35f), Offset(ox + s * 0.47f, oy + s * 0.41f), strokeWidth = sw * 1.05f, cap = StrokeCap.Round)
        drawLine(ink, Offset(ox + s * 0.66f, oy + s * 0.35f), Offset(ox + s * 0.53f, oy + s * 0.41f), strokeWidth = sw * 1.05f, cap = StrokeCap.Round)
      }
    }

    // Mustache for Pazarlıkçı
    if (archetype == CustomerArchetype.PAZARLIKCI) {
      val stache = Path().apply {
        moveTo(ox + s * 0.38f, oy + s * 0.57f)
        quadraticTo(ox + s * 0.50f, oy + s * 0.52f, ox + s * 0.62f, oy + s * 0.57f)
        quadraticTo(ox + s * 0.50f, oy + s * 0.60f, ox + s * 0.38f, oy + s * 0.57f)
        close()
      }
      drawPath(stache, color = hairColor)
      drawPath(stache, color = ink, style = Stroke(width = sw * 0.55f))
    }

    // Dynamic Mouth based on Mood
    when (mood) {
      CustomerMood.SMILING -> {
        val smile = Path().apply {
          moveTo(ox + s * 0.40f, oy + s * 0.58f)
          quadraticTo(ox + s * 0.50f, oy + s * 0.68f, ox + s * 0.60f, oy + s * 0.58f)
        }
        drawPath(smile, color = ink, style = Stroke(width = sw * 0.95f, cap = StrokeCap.Round))
      }
      CustomerMood.SKEPTICAL -> {
        val smirk = Path().apply {
          moveTo(ox + s * 0.41f, oy + s * 0.61f)
          quadraticTo(ox + s * 0.51f, oy + s * 0.59f, ox + s * 0.60f, oy + s * 0.57f)
        }
        drawPath(smirk, color = ink, style = Stroke(width = sw * 0.95f, cap = StrokeCap.Round))
      }
      CustomerMood.ANGRY -> {
        val frown = Path().apply {
          moveTo(ox + s * 0.40f, oy + s * 0.64f)
          quadraticTo(ox + s * 0.50f, oy + s * 0.55f, ox + s * 0.60f, oy + s * 0.64f)
        }
        drawPath(frown, color = ink, style = Stroke(width = sw * 1.0f, cap = StrokeCap.Round))
      }
    }

    // Outer circular cartoon medallion border
    drawCircle(
      color = ink,
      radius = s * 0.47f,
      center = Offset(ox + s * 0.50f, oy + s * 0.50f),
      style = Stroke(width = sw * 1.15f),
    )
  }
}

private data class QuadColor(
  val bg: Color,
  val shirt: Color,
  val skin: Color,
  val hair: Color,
)
