package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private val GoldWhite = Color(0xFFFFFBEB)
private val GoldCream = Color(0xFFFFF3C4)
private val GoldBright = Color(0xFFFDE047)
private val GoldRich = Color(0xFFFBBF24)
private val GoldAmber = Color(0xFFF59E0B)
private val GoldDeep = Color(0xFFB45309)
private val GoldEmerald = Color(0xFF4ADE80)
private val ComicInk = Color(0xFF091326)

private enum class SparkParticleKind {
  DIAMOND_STAR,
  EIGHT_POINT_GLINT,
  GLOW_ORB,
  GOLD_RIBBON,
}

private data class FloatingGoldParticle(
  val kind: SparkParticleKind,
  val vxRatio: Float,
  val vyRatio: Float,
  val drag: Float,
  val driftUpSpeed: Float,
  val swayAmpDp: Float,
  val swayFreq: Float,
  val swayPhase: Float,
  val sizeDp: Float,
  val spinSpeed: Float,
  val delaySec: Float,
  val lifetimeSec: Float,
  val tintMix: Float,
  val originJitterX: Float,
  val originJitterY: Float,
  val hasTrail: Boolean,
)

private data class AmbientMote(
  val startXFrac: Float,
  val phaseOffset: Float,
  val speedScale: Float,
  val swayAmpDp: Float,
  val swayCycles: Float,
  val sizeDp: Float,
  val isStar: Boolean,
  val brightness: Float,
)

private data class FlyingCoinSpec(
  val vxRatio: Float,
  val vyRatio: Float,
  val gravityRatio: Float,
  val spinSpeed: Float,
  val tiltDeg: Float,
  val radiusDp: Float,
  val delaySec: Float,
  val lifetimeSec: Float,
  val originJitterX: Float,
  val originJitterY: Float,
  val homingToHud: Boolean,
  val controlOffsetX: Float,
  val controlOffsetY: Float,
)

/**
 * Ultra-fluid, draw-phase-only golden loot celebration for parcel opening & item reveals:
 * - Zero recompositions per frame & zero per-particle Brush/Path allocations for silky 60fps fluidity
 * - Rotating radiant golden sunbeam flash + triple expanding shockwave rings
 * - Gleaming 3D spinning gold coins bursting out of the parcel with luminous comet trails
 * - Multi-wave sparkling diamond stars, 8-point glints, tumbling gold ribbons & air-dragged drifting embers
 * - Silky continuous ambient golden dust floating across the screen while the parcel stays open
 */
@Composable
fun ParcelLootGoldParticlesOverlay(
  burstTriggerKey: Any,
  ambientActive: Boolean,
  accentColor: Color = GoldRich,
  intensityBoost: Float = 1f,
  originYFraction: Float = 0.34f,
  modifier: Modifier = Modifier,
) {
  val sparkCount = (58 * intensityBoost).toInt().coerceIn(48, 92)
  val coinCount = (14 * intensityBoost).toInt().coerceIn(10, 24)

  val burstParticles = remember(burstTriggerKey, sparkCount) {
    val rng = Random(burstTriggerKey.hashCode())
    List(sparkCount) { idx ->
      val isSecondWave = idx >= (sparkCount * 0.65f).toInt()
      val kind = when {
        idx % 5 == 0 -> SparkParticleKind.EIGHT_POINT_GLINT
        idx % 3 == 0 -> SparkParticleKind.DIAMOND_STAR
        idx % 4 == 0 -> SparkParticleKind.GOLD_RIBBON
        else -> SparkParticleKind.GLOW_ORB
      }
      val spreadSpan = if (isSecondWave) PI * 1.45 else PI * 1.15
      val angle = -PI * 0.5 + (rng.nextDouble() - 0.5) * spreadSpan
      val speed = (if (isSecondWave) 0.34f else 0.48f) +
        rng.nextFloat() * 0.86f * intensityBoost.coerceAtMost(1.38f)

      FloatingGoldParticle(
        kind = kind,
        vxRatio = (cos(angle) * speed * 1.18).toFloat(),
        vyRatio = (sin(angle) * speed * 1.12).toFloat(),
        drag = 1.45f + rng.nextFloat() * 1.15f,
        driftUpSpeed = 0.055f + rng.nextFloat() * 0.085f,
        swayAmpDp = 12f + rng.nextFloat() * 28f,
        swayFreq = 1.8f + rng.nextFloat() * 2.6f,
        swayPhase = rng.nextFloat() * (2f * PI.toFloat()),
        sizeDp = when (kind) {
          SparkParticleKind.EIGHT_POINT_GLINT -> 7.0f + rng.nextFloat() * 6.5f
          SparkParticleKind.DIAMOND_STAR -> 5.5f + rng.nextFloat() * 6.0f
          SparkParticleKind.GOLD_RIBBON -> 4.8f + rng.nextFloat() * 4.8f
          SparkParticleKind.GLOW_ORB -> 3.0f + rng.nextFloat() * 4.4f
        },
        spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (3.2f + rng.nextFloat() * 6.2f),
        delaySec = (if (isSecondWave) 0.16f else 0f) + rng.nextFloat() * 0.22f,
        lifetimeSec = 2.0f + rng.nextFloat() * 1.25f,
        tintMix = rng.nextFloat(),
        originJitterX = (rng.nextFloat() - 0.5f) * 0.28f,
        originJitterY = (rng.nextFloat() - 0.5f) * 0.05f,
        hasTrail = kind != SparkParticleKind.GOLD_RIBBON && idx % 3 == 0,
      )
    }
  }

  val lootCoins = remember(burstTriggerKey, coinCount) {
    val rng = Random(burstTriggerKey.hashCode() xor 0x1007C01)
    List(coinCount) { idx ->
      val spread = ((idx - (coinCount - 1) / 2f) / ((coinCount - 1).coerceAtLeast(1) / 2f)) +
        (rng.nextFloat() - 0.5f) * 0.26f
      FlyingCoinSpec(
        vxRatio = spread * 0.58f,
        vyRatio = -(0.62f + rng.nextFloat() * 0.52f),
        gravityRatio = 1.22f + rng.nextFloat() * 0.35f,
        spinSpeed = 7.5f + rng.nextFloat() * 6.5f,
        tiltDeg = spread * 26f,
        radiusDp = 9.2f + (idx % 3) * 2.1f,
        delaySec = (idx % 5) * 0.042f + rng.nextFloat() * 0.03f,
        lifetimeSec = 1.65f + rng.nextFloat() * 0.50f,
        originJitterX = (rng.nextFloat() - 0.5f) * 0.18f,
        originJitterY = (rng.nextFloat() - 0.5f) * 0.04f,
        homingToHud = false,
        controlOffsetX = 0f,
        controlOffsetY = 0f,
      )
    }
  }

  val ambientMotes = remember {
    val rng = Random(77_421)
    List(28) { idx ->
      AmbientMote(
        startXFrac = 0.05f + rng.nextFloat() * 0.90f,
        phaseOffset = rng.nextFloat(),
        speedScale = 0.65f + rng.nextFloat() * 0.72f,
        swayAmpDp = 11f + rng.nextFloat() * 24f,
        swayCycles = 1.3f + rng.nextFloat() * 1.9f,
        sizeDp = 2.4f + rng.nextFloat() * 4.4f,
        isStar = idx % 3 == 0,
        brightness = 0.58f + rng.nextFloat() * 0.42f,
      )
    }
  }

  // State objects read ONLY inside Canvas draw phase -> zero recompositions per frame!
  val burstElapsedState = remember(burstTriggerKey) { mutableFloatStateOf(0f) }
  val ambientSecState = remember { mutableFloatStateOf(0f) }
  var isRunning by remember(burstTriggerKey, ambientActive) { mutableStateOf(true) }

  LaunchedEffect(burstTriggerKey, ambientActive) {
    burstElapsedState.floatValue = 0f
    isRunning = true
    val startNanos = withFrameNanos { it }
    while (ambientActive || burstElapsedState.floatValue < 3.6f) {
      val now = withFrameNanos { it }
      val dtSec = (now - startNanos) / 1_000_000_000f
      burstElapsedState.floatValue = dtSec
      ambientSecState.floatValue = dtSec
    }
    isRunning = false
  }

  if (!isRunning) return

  val reusablePath = remember { Path() }

  Canvas(modifier = modifier.fillMaxSize()) {
    val burstElapsed = burstElapsedState.floatValue
    val ambientPhase = (ambientSecState.floatValue / 4.8f) % 1f
    val originX = size.width * 0.5f
    val originY = size.height * originYFraction
    val minDim = size.minDimension

    // 1. Continuous silky-smooth ambient golden dust floating across the entire screen
    if (ambientActive) {
      ambientMotes.forEach { mote ->
        val progress = (ambientPhase * mote.speedScale + mote.phaseOffset) % 1f
        val y = size.height * (0.96f - progress * 0.96f)
        val sway = sin(progress * 2f * PI.toFloat() * mote.swayCycles + mote.phaseOffset * 6.28f) *
          mote.swayAmpDp.dp.toPx()
        val x = (size.width * mote.startXFrac + sway).coerceIn(8f, size.width - 8f)
        val fadeEnvelope = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
        val twinkle = 0.62f + 0.38f * sin((progress * 12f + mote.phaseOffset * 9f) * PI.toFloat())
        val alpha = (fadeEnvelope * twinkle * 0.68f * mote.brightness).coerceIn(0f, 0.80f)
        val rad = mote.sizeDp.dp.toPx()

        drawLuminousParticleFast(
          path = reusablePath,
          center = Offset(x, y),
          radius = rad,
          coreColor = GoldWhite,
          haloColor = if (mote.isStar) GoldBright else accentColor,
          alpha = alpha,
          starPoints = if (mote.isStar) 4 else 0,
          rotationDeg = progress * 165f,
        )
      }
    }

    // 2. Radiant golden starburst flash + expanding triple shockwave rings
    if (burstElapsed < 0.92f) {
      val shockT = (burstElapsed / 0.92f).coerceIn(0f, 1f)
      val eased = 1f - (1f - shockT) * (1f - shockT) * (1f - shockT)
      val maxRingR = minDim * (0.64f * intensityBoost.coerceAtMost(1.32f))

      // Warm golden bloom core (fast layered circles)
      val bloomAlpha = (1f - shockT) * (1f - shockT)
      val bloomR = maxRingR * (0.28f + 0.58f * eased)
      drawCircle(
        color = accentColor.copy(alpha = 0.16f * bloomAlpha),
        radius = bloomR,
        center = Offset(originX, originY),
      )
      drawCircle(
        color = GoldBright.copy(alpha = 0.24f * bloomAlpha),
        radius = bloomR * 0.62f,
        center = Offset(originX, originY),
      )
      drawCircle(
        color = GoldWhite.copy(alpha = 0.36f * bloomAlpha),
        radius = bloomR * 0.28f,
        center = Offset(originX, originY),
      )

      // Rotating radiant golden sunbeam rays
      val rayCount = 12
      val rayAlpha = (1f - shockT) * 0.42f
      val rayOuterR = maxRingR * (0.42f + 0.65f * eased)
      val rayInnerR = maxRingR * 0.08f
      rotate(degrees = burstElapsed * 42f, pivot = Offset(originX, originY)) {
        for (r in 0 until rayCount) {
          val a = (r * (360.0 / rayCount)) * PI / 180.0
          val c = cos(a).toFloat()
          val s = sin(a).toFloat()
          val len = if (r % 2 == 0) rayOuterR else rayOuterR * 0.72f
          drawLine(
            color = (if (r % 2 == 0) GoldCream else accentColor).copy(alpha = rayAlpha),
            start = Offset(originX + c * rayInnerR, originY + s * rayInnerR),
            end = Offset(originX + c * len, originY + s * len),
            strokeWidth = (if (r % 2 == 0) 6.5f else 3.5f) * (1f - shockT * 0.55f),
            cap = StrokeCap.Round,
          )
        }
      }

      // Primary + staggered secondary golden shockwave rings
      drawCircle(
        color = GoldBright.copy(alpha = (1f - shockT) * 0.78f),
        radius = (maxRingR * eased).coerceAtLeast(1f),
        center = Offset(originX, originY),
        style = Stroke(width = (7.5f * (1f - shockT)).coerceAtLeast(1.5f)),
      )
      if (burstElapsed > 0.11f) {
        val ring2T = ((burstElapsed - 0.11f) / 0.80f).coerceIn(0f, 1f)
        val ring2Ease = 1f - (1f - ring2T) * (1f - ring2T)
        drawCircle(
          color = accentColor.copy(alpha = (1f - ring2T) * 0.55f),
          radius = (maxRingR * 0.86f * ring2Ease).coerceAtLeast(1f),
          center = Offset(originX, originY),
          style = Stroke(width = (4.5f * (1f - ring2T)).coerceAtLeast(1f)),
        )
      }
    }

    // 3. Bursting + air-dragged floating golden sparkles, glints & foil ribbons
    if (burstElapsed < 3.6f) {
      burstParticles.forEach { p ->
        val t = burstElapsed - p.delaySec
        if (t > 0f && t < p.lifetimeSec) {
          val lifeFrac = (t / p.lifetimeSec).coerceIn(0f, 1f)
          val dragIntegral = (1f - exp((-p.drag * t).toDouble()).toFloat()) / p.drag
          val swayX = sin(t * p.swayFreq + p.swayPhase) * p.swayAmpDp.dp.toPx() *
            (lifeFrac * 1.15f).coerceAtMost(1f)
          val px = originX + p.originJitterX * size.width +
            p.vxRatio * minDim * dragIntegral + swayX
          val py = originY + p.originJitterY * size.height +
            p.vyRatio * minDim * dragIntegral -
            p.driftUpSpeed * size.height * t

          val alphaIn = (t / 0.09f).coerceIn(0f, 1f)
          val alphaOut = if (lifeFrac > 0.58f) 1f - ((lifeFrac - 0.58f) / 0.42f) else 1f
          val twinkle = 0.72f + 0.28f * sin(t * 13f + p.swayPhase)
          val alpha = (alphaIn * alphaOut * twinkle).coerceIn(0f, 1f)

          val baseGold = when {
            p.tintMix < 0.36f -> GoldBright
            p.tintMix < 0.72f -> GoldRich
            p.tintMix < 0.88f -> GoldAmber
            else -> accentColor
          }
          val rad = p.sizeDp.dp.toPx() * (1.12f - lifeFrac * 0.32f)

          // Luminous comet streak during fast initial pop
          if (p.hasTrail && t < 0.72f) {
            val prevT = (t - 0.045f).coerceAtLeast(0f)
            val prevDrag = (1f - exp((-p.drag * prevT).toDouble()).toFloat()) / p.drag
            val prevSway = sin(prevT * p.swayFreq + p.swayPhase) * p.swayAmpDp.dp.toPx() *
              ((prevT / p.lifetimeSec) * 1.15f).coerceAtMost(1f)
            val prevX = originX + p.originJitterX * size.width +
              p.vxRatio * minDim * prevDrag + prevSway
            val prevY = originY + p.originJitterY * size.height +
              p.vyRatio * minDim * prevDrag -
              p.driftUpSpeed * size.height * prevT
            drawLine(
              color = GoldCream.copy(alpha = 0.42f * alpha * (1f - t / 0.72f)),
              start = Offset(prevX, prevY),
              end = Offset(px, py),
              strokeWidth = (rad * 0.72f).coerceAtLeast(1.8f),
              cap = StrokeCap.Round,
            )
          }

          when (p.kind) {
            SparkParticleKind.DIAMOND_STAR -> drawLuminousParticleFast(
              path = reusablePath,
              center = Offset(px, py),
              radius = rad,
              coreColor = GoldWhite,
              haloColor = baseGold,
              alpha = alpha,
              starPoints = 4,
              rotationDeg = t * p.spinSpeed * 32f,
            )

            SparkParticleKind.EIGHT_POINT_GLINT -> drawLuminousParticleFast(
              path = reusablePath,
              center = Offset(px, py),
              radius = rad,
              coreColor = GoldWhite,
              haloColor = baseGold,
              alpha = alpha,
              starPoints = 8,
              rotationDeg = t * p.spinSpeed * 22f,
            )

            SparkParticleKind.GLOW_ORB -> drawLuminousParticleFast(
              path = reusablePath,
              center = Offset(px, py),
              radius = rad,
              coreColor = GoldWhite,
              haloColor = baseGold,
              alpha = alpha,
              starPoints = 0,
              rotationDeg = 0f,
            )

            SparkParticleKind.GOLD_RIBBON -> {
              val flipScale = (0.26f + 0.74f * abs(cos(t * p.spinSpeed))).coerceIn(0.26f, 1f)
              val w = rad * 2.1f
              val h = rad * 0.96f * flipScale
              rotate(degrees = t * p.spinSpeed * 48f, pivot = Offset(px, py)) {
                drawRoundRect(
                  color = baseGold.copy(alpha = alpha),
                  topLeft = Offset(px - w / 2f, py - h / 2f),
                  size = Size(w, h),
                  cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
                drawRoundRect(
                  color = GoldWhite.copy(alpha = 0.65f * alpha * flipScale),
                  topLeft = Offset(px - w * 0.36f, py - h * 0.35f),
                  size = Size(w * 0.72f, h * 0.38f),
                  cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                )
              }
            }
          }
        }
      }

      // 4. Gleaming 3D spinning gold coins popping out of the opened parcel!
      lootCoins.forEach { c ->
        val t = burstElapsed - c.delaySec
        if (t > 0f && t < c.lifetimeSec) {
          val lifeFrac = (t / c.lifetimeSec).coerceIn(0f, 1f)
          val alpha = if (lifeFrac > 0.68f) {
            (1f - ((lifeFrac - 0.68f) / 0.32f)).coerceIn(0f, 1f)
          } else {
            (t / 0.06f).coerceIn(0f, 1f)
          }
          val cx = originX + c.originJitterX * size.width + c.vxRatio * size.width * t
          val cy = originY + c.originJitterY * size.height + c.vyRatio * size.height * t +
            0.5f * c.gravityRatio * size.height * t * t

          val prevT = (t - 0.042f).coerceAtLeast(0f)
          val prevX = originX + c.originJitterX * size.width + c.vxRatio * size.width * prevT
          val prevY = originY + c.originJitterY * size.height + c.vyRatio * size.height * prevT +
            0.5f * c.gravityRatio * size.height * prevT * prevT

          drawSpinningGoldCoinFast(
            center = Offset(cx, cy),
            prevCenter = Offset(prevX, prevY),
            radiusPx = c.radiusDp.dp.toPx(),
            timeSec = t,
            spinSpeed = c.spinSpeed,
            tiltDeg = c.tiltDeg + t * 34f,
            alpha = alpha,
          )
        }
      }
    }
  }
}

/**
 * Ultra-lively, buttery-smooth celebratory overlay for successful shop sales:
 * - Zero recompositions per frame & zero per-particle Brush/Path allocations
 * - Two-wave eruption of 30 spinning 3D gold coins:
 *   Wave 1 bursts in a joyful fountain from the counter;
 *   Wave 2 arcs magnetically along smooth quadratic Bézier curves straight toward the top HUD cash counter!
 * - Rich shower of twinkling diamond sparkles, 8-point glints, shimmering gold ribbons & comet trails
 * - Elastic spring-bounced "+₺XXXX" golden profit callout with rotating sunbeam radiance
 */
@Composable
fun SaleCelebrationGoldOverlay(
  triggerKey: Any,
  earnedAmount: Int,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  val coins = remember(triggerKey) {
    val rng = Random(triggerKey.hashCode() xor 0x5A1E)
    List(30) { idx ->
      val homing = idx >= 18 // Last 12 coins arc straight into top-left HUD cash pill!
      val spread = ((idx % 18 - 8.5f) / 8.5f) + (rng.nextFloat() - 0.5f) * 0.24f
      FlyingCoinSpec(
        vxRatio = spread * 0.66f,
        vyRatio = -(0.92f + rng.nextFloat() * 0.58f),
        gravityRatio = 1.18f + rng.nextFloat() * 0.34f,
        spinSpeed = 7.5f + rng.nextFloat() * 7.5f,
        tiltDeg = spread * 28f,
        radiusDp = if (homing) 11.0f + (idx % 3) * 1.8f else 11.5f + (idx % 4) * 2.4f,
        delaySec = if (homing) {
          0.16f + (idx - 18) * 0.055f
        } else {
          (idx % 6) * 0.036f + rng.nextFloat() * 0.025f
        },
        lifetimeSec = if (homing) 1.05f + rng.nextFloat() * 0.28f else 1.85f + rng.nextFloat() * 0.55f,
        originJitterX = (rng.nextFloat() - 0.5f) * 0.22f,
        originJitterY = (rng.nextFloat() - 0.5f) * 0.06f,
        homingToHud = homing,
        controlOffsetX = (if (idx % 2 == 0) 1f else -1f) * (0.20f + rng.nextFloat() * 0.26f),
        controlOffsetY = -(0.12f + rng.nextFloat() * 0.24f),
      )
    }
  }

  val sparkles = remember(triggerKey) {
    val rng = Random(triggerKey.hashCode() xor 0x601D)
    List(64) { idx ->
      val isSecondWave = idx >= 40
      val kind = when {
        idx % 5 == 0 -> SparkParticleKind.EIGHT_POINT_GLINT
        idx % 3 == 0 -> SparkParticleKind.DIAMOND_STAR
        idx % 4 == 0 -> SparkParticleKind.GOLD_RIBBON
        else -> SparkParticleKind.GLOW_ORB
      }
      val angle = -PI * 0.5 + (rng.nextDouble() - 0.5) * PI * 1.25
      val speed = (if (isSecondWave) 0.36f else 0.52f) + rng.nextFloat() * 0.85f
      FloatingGoldParticle(
        kind = kind,
        vxRatio = (cos(angle) * speed * 1.15).toFloat(),
        vyRatio = (sin(angle) * speed * 1.18).toFloat(),
        drag = 1.38f + rng.nextFloat() * 0.95f,
        driftUpSpeed = 0.085f + rng.nextFloat() * 0.105f,
        swayAmpDp = 14f + rng.nextFloat() * 28f,
        swayFreq = 2.0f + rng.nextFloat() * 2.6f,
        swayPhase = rng.nextFloat() * (2f * PI.toFloat()),
        sizeDp = when (kind) {
          SparkParticleKind.EIGHT_POINT_GLINT -> 7.0f + rng.nextFloat() * 6.0f
          SparkParticleKind.DIAMOND_STAR -> 5.5f + rng.nextFloat() * 6.2f
          SparkParticleKind.GOLD_RIBBON -> 4.8f + rng.nextFloat() * 4.5f
          SparkParticleKind.GLOW_ORB -> 3.0f + rng.nextFloat() * 4.5f
        },
        spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (3.5f + rng.nextFloat() * 5.8f),
        delaySec = (if (isSecondWave) 0.18f else 0f) + rng.nextFloat() * 0.24f,
        lifetimeSec = 2.0f + rng.nextFloat() * 1.2f,
        tintMix = rng.nextFloat(),
        originJitterX = (rng.nextFloat() - 0.5f) * 0.36f,
        originJitterY = (rng.nextFloat() - 0.5f) * 0.08f,
        hasTrail = kind != SparkParticleKind.GOLD_RIBBON && idx % 3 == 0,
      )
    }
  }

  // Draw-phase-only elapsed state -> zero recompositions during 60fps animation
  val elapsedSecState = remember(triggerKey) { mutableFloatStateOf(0f) }
  var isRunning by remember(triggerKey) { mutableStateOf(true) }

  LaunchedEffect(triggerKey) {
    elapsedSecState.floatValue = 0f
    isRunning = true
    val startNanos = withFrameNanos { it }
    while (elapsedSecState.floatValue < 3.4f) {
      val now = withFrameNanos { it }
      elapsedSecState.floatValue = (now - startNanos) / 1_000_000_000f
    }
    isRunning = false
  }

  if (!isRunning) return

  val showProfitBanner = earnedAmount > 0
  val profitLabel = remember(earnedAmount) { "+${Formatters.formatTry(earnedAmount)}" }
  val profitLayout = remember(profitLabel) {
    textMeasurer.measure(
      text = profitLabel,
      style = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 27.sp,
      ),
    )
  }
  val reusablePath = remember { Path() }

  Canvas(modifier = modifier.fillMaxSize()) {
    val elapsedSec = elapsedSecState.floatValue
    val originX = size.width * 0.5f
    val originY = size.height * 0.65f
    val minDim = size.minDimension

    // Target HUD wallet destination near top-left for homing coins
    val targetHudX = size.width * 0.20f
    val targetHudY = size.height * 0.07f

    // 1. Cash-register radiant starburst & double golden shockwave
    if (elapsedSec < 0.85f) {
      val shockT = (elapsedSec / 0.85f).coerceIn(0f, 1f)
      val eased = 1f - (1f - shockT) * (1f - shockT) * (1f - shockT)
      val maxRingR = minDim * 0.68f
      val bloomAlpha = (1f - shockT) * (1f - shockT)

      drawCircle(
        color = GoldRich.copy(alpha = 0.20f * bloomAlpha),
        radius = (maxRingR * (0.3f + 0.6f * eased)).coerceAtLeast(1f),
        center = Offset(originX, originY),
      )
      drawCircle(
        color = GoldWhite.copy(alpha = 0.34f * bloomAlpha),
        radius = (maxRingR * 0.32f * (0.4f + 0.6f * eased)).coerceAtLeast(1f),
        center = Offset(originX, originY),
      )

      // Golden starburst rays
      val rayAlpha = (1f - shockT) * 0.45f
      rotate(degrees = elapsedSec * 52f, pivot = Offset(originX, originY)) {
        for (r in 0 until 12) {
          val a = (r * 30.0) * PI / 180.0
          val c = cos(a).toFloat()
          val s = sin(a).toFloat()
          val len = maxRingR * (if (r % 2 == 0) 0.82f else 0.56f) * (0.35f + 0.65f * eased)
          drawLine(
            color = (if (r % 2 == 0) GoldBright else GoldEmerald).copy(alpha = rayAlpha),
            start = Offset(originX + c * 18f, originY + s * 18f),
            end = Offset(originX + c * len, originY + s * len),
            strokeWidth = (if (r % 2 == 0) 6.5f else 3.5f) * (1f - shockT * 0.5f),
            cap = StrokeCap.Round,
          )
        }
      }

      drawCircle(
        color = GoldBright.copy(alpha = 0.80f * (1f - shockT)),
        radius = (maxRingR * eased).coerceAtLeast(1f),
        center = Offset(originX, originY),
        style = Stroke(width = (7.5f * (1f - shockT)).coerceAtLeast(1.5f)),
      )
      if (elapsedSec > 0.12f) {
        val ring2T = ((elapsedSec - 0.12f) / 0.72f).coerceIn(0f, 1f)
        val ring2Ease = 1f - (1f - ring2T) * (1f - ring2T)
        drawCircle(
          color = GoldEmerald.copy(alpha = 0.52f * (1f - ring2T)),
          radius = (maxRingR * 0.85f * ring2Ease).coerceAtLeast(1f),
          center = Offset(originX, originY),
          style = Stroke(width = (4.5f * (1f - ring2T)).coerceAtLeast(1f)),
        )
      }
    }

    // 2. Vibrant floating golden sparkles, glints & confetti ribbons across full screen
    sparkles.forEach { p ->
      val t = elapsedSec - p.delaySec
      if (t > 0f && t < p.lifetimeSec) {
        val lifeFrac = (t / p.lifetimeSec).coerceIn(0f, 1f)
        val dragIntegral = (1f - exp((-p.drag * t).toDouble()).toFloat()) / p.drag
        val swayX = sin(t * p.swayFreq + p.swayPhase) * p.swayAmpDp.dp.toPx() *
          (lifeFrac * 1.2f).coerceAtMost(1f)
        val px = originX + p.originJitterX * size.width +
          p.vxRatio * minDim * dragIntegral + swayX
        val py = originY + p.originJitterY * size.height +
          p.vyRatio * minDim * dragIntegral -
          p.driftUpSpeed * size.height * t

        val alphaIn = (t / 0.08f).coerceIn(0f, 1f)
        val alphaOut = if (lifeFrac > 0.58f) 1f - ((lifeFrac - 0.58f) / 0.42f) else 1f
        val twinkle = 0.70f + 0.30f * sin(t * 14f + p.swayPhase)
        val alpha = (alphaIn * alphaOut * twinkle).coerceIn(0f, 1f)

        val goldColor = when {
          p.tintMix < 0.34f -> GoldBright
          p.tintMix < 0.70f -> GoldRich
          p.tintMix < 0.84f -> GoldAmber
          else -> GoldEmerald
        }
        val rad = p.sizeDp.dp.toPx() * (1.10f - lifeFrac * 0.28f)

        if (p.hasTrail && t < 0.68f) {
          val prevT = (t - 0.045f).coerceAtLeast(0f)
          val prevDrag = (1f - exp((-p.drag * prevT).toDouble()).toFloat()) / p.drag
          val prevSway = sin(prevT * p.swayFreq + p.swayPhase) * p.swayAmpDp.dp.toPx() *
            ((prevT / p.lifetimeSec) * 1.2f).coerceAtMost(1f)
          val prevX = originX + p.originJitterX * size.width +
            p.vxRatio * minDim * prevDrag + prevSway
          val prevY = originY + p.originJitterY * size.height +
            p.vyRatio * minDim * prevDrag -
            p.driftUpSpeed * size.height * prevT
          drawLine(
            color = GoldCream.copy(alpha = 0.44f * alpha * (1f - t / 0.68f)),
            start = Offset(prevX, prevY),
            end = Offset(px, py),
            strokeWidth = (rad * 0.72f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round,
          )
        }

        when (p.kind) {
          SparkParticleKind.DIAMOND_STAR -> drawLuminousParticleFast(
            path = reusablePath,
            center = Offset(px, py),
            radius = rad,
            coreColor = GoldWhite,
            haloColor = goldColor,
            alpha = alpha,
            starPoints = 4,
            rotationDeg = t * p.spinSpeed * 34f,
          )

          SparkParticleKind.EIGHT_POINT_GLINT -> drawLuminousParticleFast(
            path = reusablePath,
            center = Offset(px, py),
            radius = rad,
            coreColor = GoldWhite,
            haloColor = goldColor,
            alpha = alpha,
            starPoints = 8,
            rotationDeg = t * p.spinSpeed * 24f,
          )

          SparkParticleKind.GLOW_ORB -> drawLuminousParticleFast(
            path = reusablePath,
            center = Offset(px, py),
            radius = rad,
            coreColor = GoldWhite,
            haloColor = goldColor,
            alpha = alpha,
            starPoints = 0,
            rotationDeg = 0f,
          )

          SparkParticleKind.GOLD_RIBBON -> {
            val flipScale = (0.26f + 0.74f * abs(cos(t * p.spinSpeed))).coerceIn(0.26f, 1f)
            val w = rad * 2.1f
            val h = rad * 0.96f * flipScale
            rotate(degrees = t * p.spinSpeed * 48f, pivot = Offset(px, py)) {
              drawRoundRect(
                color = goldColor.copy(alpha = alpha),
                topLeft = Offset(px - w / 2f, py - h / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
              )
              drawRoundRect(
                color = GoldWhite.copy(alpha = 0.65f * alpha * flipScale),
                topLeft = Offset(px - w * 0.36f, py - h * 0.35f),
                size = Size(w * 0.72f, h * 0.38f),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
              )
            }
          }
        }
      }
    }

    // 3. Spinning 3D Gold Coins (Wave 1 fountain + Wave 2 magnetic Bézier flight to HUD!)
    coins.forEach { c ->
      val t = elapsedSec - c.delaySec
      if (t > 0f && t < c.lifetimeSec) {
        val lifeFrac = (t / c.lifetimeSec).coerceIn(0f, 1f)

        val cx: Float
        val cy: Float
        val prevX: Float
        val prevY: Float
        val alpha: Float
        val scaleMod: Float

        if (c.homingToHud) {
          // Smooth ease-in-out cubic along quadratic Bézier curve toward top cash counter
          val u = if (lifeFrac < 0.5f) {
            2f * lifeFrac * lifeFrac
          } else {
            1f - (-2f * lifeFrac + 2f) * (-2f * lifeFrac + 2f) / 2f
          }
          val p0x = originX + c.originJitterX * size.width
          val p0y = originY + c.originJitterY * size.height
          val p1x = (p0x + targetHudX) * 0.5f + c.controlOffsetX * size.width
          val p1y = (p0y + targetHudY) * 0.5f + c.controlOffsetY * size.height

          val oneMinusU = 1f - u
          cx = oneMinusU * oneMinusU * p0x + 2f * oneMinusU * u * p1x + u * u * targetHudX
          cy = oneMinusU * oneMinusU * p0y + 2f * oneMinusU * u * p1y + u * u * targetHudY

          val prevU = (u - 0.08f).coerceAtLeast(0f)
          val prevOneMinus = 1f - prevU
          prevX = prevOneMinus * prevOneMinus * p0x + 2f * prevOneMinus * prevU * p1x + prevU * prevU * targetHudX
          prevY = prevOneMinus * prevOneMinus * p0y + 2f * prevOneMinus * prevU * p1y + prevU * prevU * targetHudY

          alpha = when {
            lifeFrac < 0.12f -> lifeFrac / 0.12f
            lifeFrac > 0.82f -> (1f - ((lifeFrac - 0.82f) / 0.18f)).coerceIn(0f, 1f)
            else -> 1f
          }
          scaleMod = (1.05f - lifeFrac * 0.35f).coerceIn(0.65f, 1.1f)
        } else {
          cx = originX + c.originJitterX * size.width + c.vxRatio * size.width * t
          cy = originY + c.originJitterY * size.height + c.vyRatio * size.height * t +
            0.5f * c.gravityRatio * size.height * t * t

          val prevT = (t - 0.045f).coerceAtLeast(0f)
          prevX = originX + c.originJitterX * size.width + c.vxRatio * size.width * prevT
          prevY = originY + c.originJitterY * size.height + c.vyRatio * size.height * prevT +
            0.5f * c.gravityRatio * size.height * prevT * prevT

          alpha = if (lifeFrac > 0.68f) {
            (1f - ((lifeFrac - 0.68f) / 0.32f)).coerceIn(0f, 1f)
          } else {
            (t / 0.06f).coerceIn(0f, 1f)
          }
          scaleMod = 1f
        }

        drawSpinningGoldCoinFast(
          center = Offset(cx, cy),
          prevCenter = Offset(prevX, prevY),
          radiusPx = c.radiusDp.dp.toPx() * scaleMod,
          timeSec = t,
          spinSpeed = c.spinSpeed,
          tiltDeg = c.tiltDeg + t * 32f,
          alpha = alpha,
        )
      }
    }

    // 4. Elastic Spring-Bounced Golden "+₺XXXX" Floating Cash Banner
    if (showProfitBanner && elapsedSec < 2.15f) {
      val textT = (elapsedSec / 2.15f).coerceIn(0f, 1f)
      val riseEase = 1f - (1f - textT) * (1f - textT) * (1f - textT)
      val textAlpha = when {
        textT < 0.09f -> textT / 0.09f
        textT > 0.68f -> 1f - ((textT - 0.68f) / 0.32f)
        else -> 1f
      }.coerceIn(0f, 1f)

      // Damped harmonic spring overshoot: pops 0.45 -> 1.18 -> 1.0 smoothly!
      val popScale = (1f - exp((-8.5 * elapsedSec).toDouble()).toFloat() *
        cos((14.0 * elapsedSec).toDouble()).toFloat() * 0.55f).coerceIn(0.45f, 1.24f)

      val pillW = profitLayout.size.width + 32.dp.toPx()
      val pillH = profitLayout.size.height + 16.dp.toPx()
      val pillCx = originX
      val pillCy = size.height * 0.47f - riseEase * size.height * 0.23f

      scale(scale = popScale, pivot = Offset(pillCx, pillCy)) {
        // Warm luminous golden aura behind profit banner
        drawRoundRect(
          color = GoldRich.copy(alpha = 0.26f * textAlpha),
          topLeft = Offset(pillCx - pillW / 2f - 7.dp.toPx(), pillCy - pillH / 2f - 7.dp.toPx()),
          size = Size(pillW + 14.dp.toPx(), pillH + 14.dp.toPx()),
          cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
        )
        // Dark comic pill surface
        drawRoundRect(
          color = ComicInk.copy(alpha = 0.92f * textAlpha),
          topLeft = Offset(pillCx - pillW / 2f, pillCy - pillH / 2f),
          size = Size(pillW, pillH),
          cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
        )
        // Glossy top sheen bar inside pill
        drawRoundRect(
          color = GoldWhite.copy(alpha = 0.14f * textAlpha),
          topLeft = Offset(pillCx - pillW * 0.42f, pillCy - pillH * 0.42f),
          size = Size(pillW * 0.84f, pillH * 0.30f),
          cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        )
        // Crisp bright gold border
        drawRoundRect(
          brush = Brush.horizontalGradient(
            colors = listOf(GoldAmber, GoldBright, GoldWhite, GoldRich),
            startX = pillCx - pillW / 2f,
            endX = pillCx + pillW / 2f,
          ),
          topLeft = Offset(pillCx - pillW / 2f, pillCy - pillH / 2f),
          size = Size(pillW, pillH),
          cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
          style = Stroke(width = 2.8.dp.toPx()),
          alpha = textAlpha,
        )
        drawText(
          textLayoutResult = profitLayout,
          color = GoldBright.copy(alpha = textAlpha),
          topLeft = Offset(
            pillCx - profitLayout.size.width / 2f,
            pillCy - profitLayout.size.height / 2f,
          ),
        )
      }
    }
  }
}

/**
 * Allocation-free fast renderer for luminous golden particles (stars, 8-point glints, or soft orbs).
 * Uses layered concentric alpha circles instead of per-particle Brush allocations for 60fps fluidity.
 */
private fun DrawScope.drawLuminousParticleFast(
  path: Path,
  center: Offset,
  radius: Float,
  coreColor: Color,
  haloColor: Color,
  alpha: Float,
  starPoints: Int,
  rotationDeg: Float,
) {
  if (alpha <= 0.01f || radius <= 0.5f) return

  // Soft 2-ring concentric glow halo (zero Brush allocation!)
  drawCircle(
    color = haloColor.copy(alpha = 0.14f * alpha),
    radius = radius * 2.55f,
    center = center,
  )
  drawCircle(
    color = haloColor.copy(alpha = 0.30f * alpha),
    radius = radius * 1.55f,
    center = center,
  )

  if (starPoints > 0) {
    rotate(degrees = rotationDeg, pivot = center) {
      val outer = radius * 1.58f
      val inner = radius * 0.32f
      path.reset()
      path.moveTo(center.x, center.y - outer)
      path.lineTo(center.x + inner, center.y - inner)
      path.lineTo(center.x + outer, center.y)
      path.lineTo(center.x + inner, center.y + inner)
      path.lineTo(center.x, center.y + outer)
      path.lineTo(center.x - inner, center.y + inner)
      path.lineTo(center.x - outer, center.y)
      path.lineTo(center.x - inner, center.y - inner)
      path.close()
      drawPath(path = path, color = haloColor.copy(alpha = alpha))

      if (starPoints == 8) {
        val diagOuter = radius * 1.05f
        val diagInner = radius * 0.24f
        rotate(degrees = 45f, pivot = center) {
          path.reset()
          path.moveTo(center.x, center.y - diagOuter)
          path.lineTo(center.x + diagInner, center.y - diagInner)
          path.lineTo(center.x + diagOuter, center.y)
          path.lineTo(center.x + diagInner, center.y + diagInner)
          path.lineTo(center.x, center.y + diagOuter)
          path.lineTo(center.x - diagInner, center.y + diagInner)
          path.lineTo(center.x - diagOuter, center.y)
          path.lineTo(center.x - diagInner, center.y - diagInner)
          path.close()
          drawPath(path = path, color = coreColor.copy(alpha = 0.90f * alpha))
        }
      }

      drawCircle(
        color = coreColor.copy(alpha = alpha),
        radius = radius * 0.48f,
        center = center,
      )
    }
  } else {
    drawCircle(
      color = haloColor.copy(alpha = 0.88f * alpha),
      radius = radius,
      center = center,
    )
    drawCircle(
      color = coreColor.copy(alpha = alpha),
      radius = radius * 0.56f,
      center = center,
    )
  }
}

/**
 * Allocation-free fast 3D spinning gold coin renderer with comet trail, metallic bevel,
 * animated specular glint sweep, comic ink outline, and embossed ₺ emblem.
 */
private fun DrawScope.drawSpinningGoldCoinFast(
  center: Offset,
  prevCenter: Offset,
  radiusPx: Float,
  timeSec: Float,
  spinSpeed: Float,
  tiltDeg: Float,
  alpha: Float,
) {
  if (alpha <= 0.01f) return
  val cx = center.x
  val cy = center.y

  // Luminous golden motion trail behind coin
  drawLine(
    color = GoldBright.copy(alpha = 0.26f * alpha),
    start = prevCenter,
    end = center,
    strokeWidth = radiusPx * 0.72f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = GoldWhite.copy(alpha = 0.36f * alpha),
    start = Offset((prevCenter.x + cx) * 0.5f, (prevCenter.y + cy) * 0.5f),
    end = center,
    strokeWidth = radiusPx * 0.34f,
    cap = StrokeCap.Round,
  )

  val spinCos = cos(timeSec * spinSpeed)
  val squeezeX = (0.28f + 0.72f * abs(spinCos)).coerceIn(0.28f, 1f)
  val coinW = radiusPx * squeezeX * 2f
  val coinH = radiusPx * 2f
  val edgeShift = (if (spinCos >= 0f) 1f else -1f) * 2.2.dp.toPx() * (1.15f - squeezeX)

  rotate(degrees = tiltDeg, pivot = center) {
    // Soft warm glow halo around coin
    drawCircle(
      color = GoldRich.copy(alpha = 0.22f * alpha),
      radius = radiusPx * 1.55f,
      center = center,
    )

    // Outer dark cartoon ink outline
    drawOval(
      color = ComicInk.copy(alpha = alpha),
      topLeft = Offset(cx - radiusPx * squeezeX - 2.3f, cy - radiusPx - 2.3f),
      size = Size(coinW + 4.6f, coinH + 4.6f),
    )

    // Metallic 3D coin rim thickness
    drawOval(
      color = GoldDeep.copy(alpha = alpha),
      topLeft = Offset(cx - radiusPx * squeezeX + edgeShift, cy - radiusPx + 1.dp.toPx()),
      size = Size(coinW, coinH),
    )

    // Vibrant golden coin face
    drawOval(
      color = GoldRich.copy(alpha = alpha),
      topLeft = Offset(cx - radiusPx * squeezeX, cy - radiusPx),
      size = Size(coinW, coinH),
    )

    // Upper specular gold highlight crescent (shifts dynamically with spin)
    drawOval(
      color = GoldBright.copy(alpha = 0.82f * alpha),
      topLeft = Offset(cx - radiusPx * squeezeX * 0.80f, cy - radiusPx * 0.82f),
      size = Size(coinW * 0.72f, coinH * 0.56f),
    )

    // Gleaming white-gold specular flash streak across face at peak angle
    if (squeezeX > 0.78f) {
      val gleamAlpha = ((squeezeX - 0.78f) / 0.22f).coerceIn(0f, 1f) * 0.85f * alpha
      drawLine(
        color = GoldWhite.copy(alpha = gleamAlpha),
        start = Offset(cx - radiusPx * 0.42f, cy - radiusPx * 0.52f),
        end = Offset(cx + radiusPx * 0.34f, cy + radiusPx * 0.44f),
        strokeWidth = (radiusPx * 0.28f).coerceAtLeast(2f),
        cap = StrokeCap.Round,
      )
    }

    // Embossed inner coin ring
    drawOval(
      color = GoldWhite.copy(alpha = 0.78f * alpha),
      topLeft = Offset(cx - radiusPx * squeezeX * 0.66f, cy - radiusPx * 0.66f),
      size = Size(coinW * 0.66f, coinH * 0.66f),
      style = Stroke(width = 1.6.dp.toPx()),
    )

    // Crisp embossed ₺ mark when coin faces viewer
    if (squeezeX > 0.52f) {
      val markAlpha = ((squeezeX - 0.52f) / 0.48f).coerceIn(0f, 1f) * 0.90f * alpha
      drawLine(
        color = GoldDeep.copy(alpha = markAlpha),
        start = Offset(cx, cy - radiusPx * 0.36f),
        end = Offset(cx, cy + radiusPx * 0.36f),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = GoldDeep.copy(alpha = markAlpha),
        start = Offset(cx - radiusPx * 0.24f * squeezeX, cy - radiusPx * 0.08f),
        end = Offset(cx + radiusPx * 0.24f * squeezeX, cy - radiusPx * 0.17f),
        strokeWidth = 1.7.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = GoldDeep.copy(alpha = markAlpha),
        start = Offset(cx - radiusPx * 0.24f * squeezeX, cy + radiusPx * 0.13f),
        end = Offset(cx + radiusPx * 0.24f * squeezeX, cy + radiusPx * 0.04f),
        strokeWidth = 1.7.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
  }
}
