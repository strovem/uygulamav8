package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.RestorationRules
import com.example.data.UpgradeRules
import com.example.model.CatalogItem
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class DirtSpot(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val shade: Color,
  val subOffsetX: Float,
  val subOffsetY: Float,
)

@Composable
fun CleaningCanvasMiniGame(
  instanceId: String,
  catalogItem: CatalogItem,
  isCleaned: Boolean,
  kitLevel: Int = 1,
  onCleaningCompleted: () -> Unit,
) {
  val colors = LocalCargoColors.current

  val dirtSpots = remember(instanceId) {
    val spots = mutableListOf<DirtSpot>()
    val seed = instanceId.hashCode()
    val cols = 6
    val rows = 6
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val idx = r * cols + c
        val jitterX = (((seed + idx * 31) and 7) - 3) * 0.013f
        val jitterY = (((seed + idx * 17) and 7) - 3) * 0.013f
        val x = (0.14f + c * 0.145f + jitterX).coerceIn(0.10f, 0.90f)
        val y = (0.14f + r * 0.145f + jitterY).coerceIn(0.10f, 0.90f)
        val radius = 21f + ((idx * 13) % 10)
        val shade = when (idx % 3) {
          0 -> Color(0xFF4A331E)
          1 -> Color(0xFF6B4E32)
          else -> Color(0xFF3A2818)
        }
        spots += DirtSpot(
          xFraction = x,
          yFraction = y,
          radiusDp = radius,
          shade = shade,
          subOffsetX = (((idx * 7) % 5) - 2) * 0.22f,
          subOffsetY = (((idx * 11) % 5) - 2) * 0.22f,
        )
      }
    }
    spots
  }

  val clearedFlags = remember(instanceId, isCleaned) {
    mutableStateListOf<Boolean>().apply {
      repeat(dirtSpots.size) { add(isCleaned) }
    }
  }
  var canvasSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize(1, 1)) }
  var pointerPos by remember { mutableStateOf<Offset?>(null) }
  var completionFired by remember(instanceId, isCleaned) { mutableStateOf(isCleaned) }

  val cleanedCount = clearedFlags.count { it }
  val cleanedPercent = if (isCleaned) 100 else ((cleanedCount * 100f) / dirtSpots.size).roundToInt()

  fun eraseNear(pos: Offset, brushRadiusPx: Float) {
    if (completionFired || canvasSize.width <= 1 || canvasSize.height <= 1) return
    var anyNewlyCleared = false
    dirtSpots.forEachIndexed { index, spot ->
      if (!clearedFlags[index]) {
        val sx = spot.xFraction * canvasSize.width
        val sy = spot.yFraction * canvasSize.height
        if (hypot(pos.x - sx, pos.y - sy) <= brushRadiusPx) {
          clearedFlags[index] = true
          anyNewlyCleared = true
        }
      }
    }
    if (anyNewlyCleared) {
      val nowCleared = clearedFlags.count { it }
      val pct = ((nowCleared * 100f) / dirtSpots.size).roundToInt()
      if (pct >= RestorationRules.CLEAN_THRESHOLD_PERCENT) {
        completionFired = true
        for (i in clearedFlags.indices) clearedFlags[i] = true
        onCleaningCompleted()
      }
    }
  }

  val density = LocalDensity.current
  val brushDp = UpgradeRules.cleaningBrushRadiusDp(kitLevel)
  val brushRadiusPx = with(density) { brushDp.dp.toPx() }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.CleaningServices,
          contentDescription = null,
          tint = if (isCleaned) colors.rarityCommon else colors.ticketCyan,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = if (isCleaned) "Tertemiz! (0.75x)" else "Kirleri parmakla sil",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = if (isCleaned) colors.rarityCommon else colors.textPrimary,
        )
      }
      Text(
        text = "%$cleanedPercent / %${RestorationRules.CLEAN_THRESHOLD_PERCENT}",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelLarge,
        color = if (isCleaned) colors.rarityCommon else colors.ticketCyan,
        modifier = Modifier.testTag("cleaning_percent_text"),
      )
    }

    LinearProgressIndicator(
      progress = { (cleanedPercent / 100f).coerceIn(0f, 1f) },
      modifier = Modifier
        .fillMaxWidth()
        .height(10.dp)
        .clip(RoundedCornerShape(5.dp)),
      color = if (isCleaned) colors.rarityCommon else colors.ticketCyan,
      trackColor = colors.navyAbyss,
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(212.dp)
        .clip(RoundedCornerShape(18.dp))
        .onSizeChanged { canvasSize = it }
        .pointerInput(instanceId, isCleaned) {
          if (!isCleaned) {
            detectTapGestures { offset ->
              pointerPos = offset
              eraseNear(offset, brushRadiusPx)
            }
          }
        }
        .pointerInput(instanceId, isCleaned) {
          if (!isCleaned) {
            detectDragGestures(
              onDragStart = { start ->
                pointerPos = start
                eraseNear(start, brushRadiusPx)
              },
              onDragEnd = { pointerPos = null },
              onDragCancel = { pointerPos = null },
            ) { change, _ ->
              change.consume()
              pointerPos = change.position
              eraseNear(change.position, brushRadiusPx)
            }
          }
        }
        .testTag("cleaning_canvas_surface"),
      contentAlignment = Alignment.Center,
    ) {
      // Vibrant Product Artwork inside Rarity Frame beneath the removable mud/dust canvas
      RarityFrameBox(
        rarity = catalogItem.rarity,
        cornerRadius = 18.dp,
        contentPadding = 16.dp,
        modifier = Modifier.fillMaxSize(),
      ) {
        ProductIllustration(
          catalogItemId = catalogItem.id,
          category = catalogItem.category,
          modifier = Modifier.size(168.dp),
        )
      }

      // Organic Mud / Dust Blotches & Soapy Sponge Bubbles Canvas Layer
      Canvas(modifier = Modifier.fillMaxSize()) {
        dirtSpots.forEachIndexed { index, spot ->
          if (!clearedFlags[index]) {
            val cx = spot.xFraction * size.width
            val cy = spot.yFraction * size.height
            val rad = spot.radiusDp.dp.toPx()
            // Primary mud blotch
            drawCircle(
              color = spot.shade.copy(alpha = 0.88f),
              radius = rad,
              center = Offset(cx, cy),
            )
            // Secondary organic splatter lobe
            drawCircle(
              color = spot.shade.copy(alpha = 0.72f),
              radius = rad * 0.68f,
              center = Offset(cx + rad * spot.subOffsetX, cy + rad * spot.subOffsetY),
            )
            // Dark dust grit core
            drawCircle(
              color = Color(0xFF23160B).copy(alpha = 0.55f),
              radius = rad * 0.34f,
              center = Offset(cx - rad * 0.18f, cy + rad * 0.14f),
            )
            // Light sand speck
            drawCircle(
              color = Color(0xFF9E7B56).copy(alpha = 0.45f),
              radius = rad * 0.15f,
              center = Offset(cx + rad * 0.28f, cy - rad * 0.22f),
            )
          }
        }

        // Sparkle bursts when sparkling clean
        if (isCleaned) {
          val sparklePositions = listOf(
            Offset(size.width * 0.24f, size.height * 0.24f),
            Offset(size.width * 0.78f, size.height * 0.28f),
            Offset(size.width * 0.74f, size.height * 0.76f),
          )
          sparklePositions.forEach { sp ->
            drawCircle(Color(0xFFFDE68A), 4.5.dp.toPx(), sp)
            drawLine(Color.White, Offset(sp.x - 10.dp.toPx(), sp.y), Offset(sp.x + 10.dp.toPx(), sp.y), 2.5f)
            drawLine(Color.White, Offset(sp.x, sp.y - 10.dp.toPx()), Offset(sp.x, sp.y + 10.dp.toPx()), 2.5f)
          }
        }

        // Active foamy sponge brush cursor while dragging
        val activePointer = pointerPos
        if (activePointer != null && !isCleaned) {
          val visualRadius = (brushDp * 0.85f).dp.toPx()
          drawCircle(
            color = colors.ticketCyan.copy(alpha = 0.24f),
            radius = visualRadius,
            center = activePointer,
          )
          drawCircle(
            color = colors.ticketCyan,
            radius = visualRadius,
            center = activePointer,
            style = Stroke(width = 3f),
          )
          // Soap foam bubbles around sponge
          drawCircle(Color.White.copy(alpha = 0.75f), 5.dp.toPx(), Offset(activePointer.x - visualRadius * 0.55f, activePointer.y - visualRadius * 0.45f))
          drawCircle(Color.White.copy(alpha = 0.65f), 3.5.dp.toPx(), Offset(activePointer.x + visualRadius * 0.5f, activePointer.y + visualRadius * 0.4f))
        }
      }
    }
  }
}

@Composable
fun RepairPointsMiniGame(
  instanceId: String,
  catalogItem: CatalogItem,
  needsRepair: Boolean,
  isRepaired: Boolean,
  kitLevel: Int = 1,
  onStepSound: (Int) -> Unit,
  onRepairCompleted: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val requiredPoints = UpgradeRules.requiredRepairPoints(kitLevel)

  var repairedStepCount by remember(instanceId, isRepaired, requiredPoints) {
    mutableIntStateOf(if (isRepaired) requiredPoints else 0)
  }

  val pulse = rememberInfiniteTransition(label = "repair_point_pulse")
  val pulseAlpha by pulse.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
    label = "repair_pulse_alpha",
  )

  val pointFractions = remember(instanceId, requiredPoints) {
    listOf(
      0.26f to 0.30f,
      0.74f to 0.36f,
      0.48f to 0.72f,
    ).take(requiredPoints)
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Build,
          contentDescription = null,
          tint = if (isRepaired || !needsRepair) colors.rarityCommon else colors.goldPrimary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = when {
            !needsRepair -> "Gövde Sağlam"
            isRepaired -> "Tamir Edildi! (1.25x)"
            requiredPoints == 1 -> "Turbo Kit • Tek vidayı sık!"
            else -> "Gevşek vidalara sırayla dokun"
          },
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = if (isRepaired || !needsRepair) colors.rarityCommon else colors.textPrimary,
        )
      }
      if (needsRepair) {
        Text(
          text = "$repairedStepCount / $requiredPoints",
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.labelLarge,
          color = if (isRepaired) colors.rarityCommon else colors.goldPrimary,
        )
      }
    }

    if (!needsRepair) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(212.dp),
        contentAlignment = Alignment.Center,
      ) {
        RarityFrameBox(
          rarity = catalogItem.rarity,
          cornerRadius = 18.dp,
          contentPadding = 16.dp,
          modifier = Modifier.fillMaxSize(),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ProductIllustration(
              catalogItemId = catalogItem.id,
              category = catalogItem.category,
              modifier = Modifier.size(134.dp),
            )
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = colors.rarityCommon.copy(alpha = 0.22f),
              border = BorderStroke(1.5.dp, colors.rarityCommon),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = colors.rarityCommon,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Hasarsız Gövde",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = colors.rarityCommon,
                )
              }
            }
          }
        }
      }
    } else {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .height(212.dp)
          .clip(RoundedCornerShape(18.dp))
          .testTag("repair_stage_box"),
      ) {
        val boxW = maxWidth
        val boxH = maxHeight

        // Product artwork inside rarity frame
        RarityFrameBox(
          rarity = catalogItem.rarity,
          cornerRadius = 18.dp,
          contentPadding = 16.dp,
          modifier = Modifier.fillMaxSize(),
        ) {
          ProductIllustration(
            catalogItemId = catalogItem.id,
            category = catalogItem.category,
            modifier = Modifier.size(166.dp),
          )
        }

        // Jagged Fracture Cracks radiating from un-repaired screw points (disappear as repaired!)
        Canvas(modifier = Modifier.fillMaxSize()) {
          pointFractions.forEachIndexed { index, (fx, fy) ->
            val isDone = index < repairedStepCount || isRepaired
            if (!isDone) {
              val cx = size.width * fx
              val cy = size.height * fy
              val crack = Path().apply {
                moveTo(cx - 28.dp.toPx(), cy - 18.dp.toPx())
                lineTo(cx - 9.dp.toPx(), cy - 6.dp.toPx())
                lineTo(cx, cy)
                lineTo(cx + 14.dp.toPx(), cy + 12.dp.toPx())
                lineTo(cx + 30.dp.toPx(), cy + 6.dp.toPx())
              }
              val branch = Path().apply {
                moveTo(cx, cy)
                lineTo(cx - 12.dp.toPx(), cy + 20.dp.toPx())
                lineTo(cx - 24.dp.toPx(), cy + 28.dp.toPx())
              }
              drawPath(crack, color = Color(0xFF091326), style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
              drawPath(crack, color = Color(0xFFEF4444), style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
              drawPath(branch, color = Color(0xFF091326), style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
              drawPath(branch, color = Color(0xFFEF4444), style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
          }
        }

        // Interactive Loose Phillips Screw Heads (56dp touch targets)
        pointFractions.forEachIndexed { index, (fx, fy) ->
          val isDone = index < repairedStepCount || isRepaired
          val isNext = !isDone && index == repairedStepCount
          val pointSize = 56.dp
          val xPos = (boxW * fx) - pointSize / 2
          val yPos = (boxH * fy) - pointSize / 2
          val screwRotation by animateFloatAsState(
            targetValue = if (isDone) 180f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "screw_turn_$index",
          )

          Box(
            modifier = Modifier
              .offset(x = xPos, y = yPos)
              .size(pointSize)
              .testTag("repair_point_${index + 1}")
              .clickable(enabled = isNext) {
                val nextCount = repairedStepCount + 1
                repairedStepCount = nextCount
                onStepSound(nextCount)
                if (nextCount >= requiredPoints) {
                  onRepairCompleted()
                }
              },
            contentAlignment = Alignment.Center,
          ) {
            Canvas(
              modifier = Modifier
                .size(48.dp)
                .rotate(screwRotation),
            ) {
              val r = size.minDimension * 0.42f
              val center = Offset(size.width / 2f, size.height / 2f)
              val ink = Color(0xFF091326)

              // Pulsing ring for active next screw
              if (isNext) {
                drawCircle(
                  color = Color(0xFFFBBF24).copy(alpha = 0.35f * pulseAlpha),
                  radius = r * 1.28f,
                  center = center,
                )
              }

              // Metallic bolt head
              drawCircle(
                color = when {
                  isDone -> Color(0xFF22C55E)
                  isNext -> Color(0xFFFBBF24)
                  else -> Color(0xFF94A3B8)
                },
                radius = r,
                center = center,
              )
              drawCircle(
                color = ink,
                radius = r,
                center = center,
                style = Stroke(width = 3.5f),
              )

              // Phillips cross slot (turns smoothly on tap!)
              val slot = r * 0.55f
              drawLine(ink, Offset(center.x - slot, center.y), Offset(center.x + slot, center.y), strokeWidth = 4.5f, cap = StrokeCap.Round)
              drawLine(ink, Offset(center.x, center.y - slot), Offset(center.x, center.y + slot), strokeWidth = 4.5f, cap = StrokeCap.Round)
            }
          }
        }
      }
    }
  }
}

@Composable
fun UvScannerMiniGame(
  instanceId: String,
  catalogItem: CatalogItem,
  isReplica: Boolean,
  uvChecked: Boolean,
  uvToolLevel: Int = 1,
  onUvRevealed: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val uvPurple = colors.uvPurple
  val uvBright = Color(0xFFD8B4FE)
  val autoUvEnabled = UpgradeRules.isAutoUvUnlocked(uvToolLevel)
  val uvRadiusDp = UpgradeRules.uvBeamRadiusDp(uvToolLevel)

  val (stampFx, stampFy) = remember(instanceId) {
    RestorationRules.deterministicUvStampPosition(instanceId)
  }

  var padSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize(1, 1)) }
  var uvCenter by remember(instanceId) { mutableStateOf<Offset?>(null) }
  var revealFired by remember(instanceId, uvChecked) { mutableStateOf(uvChecked) }

  LaunchedEffect(instanceId, autoUvEnabled, uvChecked, padSize) {
    if (autoUvEnabled && !uvChecked && !revealFired && padSize.width > 1) {
      delay(350L)
      uvCenter = Offset(padSize.width * stampFx, padSize.height * stampFy)
      revealFired = true
      onUvRevealed()
    }
  }

  val density = LocalDensity.current
  val uvRadiusPx = with(density) { uvRadiusDp.dp.toPx() }
  val lockRadiusPx = with(density) { (uvRadiusDp * 0.84f).dp.toPx() }

  val stampCenterPx = Offset(
    x = padSize.width * stampFx,
    y = padSize.height * stampFy,
  )
  val currentUvPos = uvCenter ?: Offset(padSize.width * 0.22f, padSize.height * 0.25f)
  val distanceToStamp = hypot(
    currentUvPos.x - stampCenterPx.x,
    currentUvPos.y - stampCenterPx.y,
  )

  val stampAlpha = when {
    uvChecked -> 1f
    uvCenter == null -> 0f
    distanceToStamp <= uvRadiusPx * 1.18f -> {
      (1f - (distanceToStamp / (uvRadiusPx * 1.18f))).coerceIn(0f, 1f)
    }
    else -> 0f
  }

  fun checkDiscovery(pos: Offset) {
    if (revealFired || padSize.width <= 1) return
    val d = hypot(pos.x - stampCenterPx.x, pos.y - stampCenterPx.y)
    if (d <= lockRadiusPx) {
      revealFired = true
      onUvRevealed()
    }
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.LightMode,
          contentDescription = null,
          tint = if (uvChecked) {
            if (isReplica) colors.rarityTrap else colors.certifiedMint
          } else {
            uvBright
          },
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = when {
            uvChecked && !isReplica -> "Hologram: ORİJİNAL! (1.50x)"
            uvChecked && isReplica -> "Tespit: REPLİKA Damgası!"
            else -> "Mor UV ışığını ürün üzerinde gezdir"
          },
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = when {
            uvChecked && !isReplica -> colors.certifiedMint
            uvChecked && isReplica -> colors.rarityTrap
            else -> colors.textPrimary
          },
        )
      }
      Text(
        text = if (uvChecked) "TARANDI" else "UV FENER",
        style = MaterialTheme.typography.labelSmall,
        color = uvBright,
      )
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(212.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(Color(0xFF070818))
        .onSizeChanged { padSize = it }
        .pointerInput(instanceId, uvChecked) {
          detectTapGestures { tap ->
            uvCenter = tap
            checkDiscovery(tap)
          }
        }
        .pointerInput(instanceId, uvChecked) {
          detectDragGestures(
            onDragStart = { start ->
              uvCenter = start
              checkDiscovery(start)
            },
          ) { change, _ ->
            change.consume()
            uvCenter = change.position
            checkDiscovery(change.position)
          }
        }
        .testTag("uv_scanner_surface"),
    ) {
      // Dimmed Cartoon Product Artwork under dark UV chamber
      Box(
        modifier = Modifier
          .fillMaxSize()
          .alpha(if (uvChecked) 0.55f else 0.34f),
        contentAlignment = Alignment.Center,
      ) {
        ProductIllustration(
          catalogItemId = catalogItem.id,
          category = catalogItem.category,
          modifier = Modifier.size(170.dp),
        )
      }

      // Bright Purple UV Spotlight Circle (#A855F7)
      Canvas(modifier = Modifier.fillMaxSize()) {
        val beamPos = uvCenter ?: if (uvChecked) stampCenterPx else Offset(size.width * 0.24f, size.height * 0.26f)
        // Outer violet aura
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              uvPurple.copy(alpha = 0.65f),
              uvPurple.copy(alpha = 0.28f),
              Color.Transparent,
            ),
            center = beamPos,
            radius = uvRadiusPx * 1.32f,
          ),
          radius = uvRadiusPx * 1.32f,
          center = beamPos,
        )
        // Crisp glowing purple scanner rim
        drawCircle(
          color = uvBright.copy(alpha = 0.92f),
          radius = uvRadiusPx,
          center = beamPos,
          style = Stroke(width = 3.2f),
        )
        drawCircle(
          color = Color(0xFF091326).copy(alpha = 0.65f),
          radius = uvRadiusPx + 2.5f,
          center = beamPos,
          style = Stroke(width = 2f),
        )
      }

      // Hidden Hologram ("ORİJİNAL") or Counterfeit Stamp ("REPLİKA") revealed dynamically
      val stampW = 142.dp
      val stampH = 46.dp
      val stampLeftPx = (stampCenterPx.x - with(density) { stampW.toPx() } / 2f)
        .coerceIn(8f, (padSize.width - with(density) { stampW.toPx() } - 8f).coerceAtLeast(8f))
      val stampTopPx = (stampCenterPx.y - with(density) { stampH.toPx() } / 2f)
        .coerceIn(8f, (padSize.height - with(density) { stampH.toPx() } - 8f).coerceAtLeast(8f))

      val stampColor = if (isReplica) colors.rarityTrap else colors.certifiedMint
      Surface(
        modifier = Modifier
          .offset { IntOffset(stampLeftPx.roundToInt(), stampTopPx.roundToInt()) }
          .size(width = stampW, height = stampH)
          .alpha(stampAlpha)
          .testTag("uv_hidden_stamp"),
        shape = RoundedCornerShape(10.dp),
        color = if (isReplica) Color(0xFF3F0D18).copy(alpha = 0.92f) else Color(0xFF0A3336).copy(alpha = 0.92f),
        border = BorderStroke(2.5.dp, stampColor),
      ) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isReplica) Icons.Filled.WarningAmber else Icons.Filled.Verified,
            contentDescription = null,
            tint = stampColor,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(
            text = if (isReplica) "REPLİKA" else "ORİJİNAL",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = stampColor,
          )
        }
      }
    }
  }
}
