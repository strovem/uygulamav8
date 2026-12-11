package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.ActiveUnboxingState
import com.example.model.CatalogItem
import com.example.model.InitialDefect
import com.example.model.RarityTier
import com.example.model.WorkbenchItem
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun UnboxingOverlay(
  unboxing: ActiveUnboxingState,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onSliceTape: (Float) -> Unit,
  onRevealNext: () -> Unit,
  onComplete: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val catalogById = remember { GameCatalog.starterItems.associateBy { it.id } }

  val highlightedWorkbenchItem = unboxing.currentHighlightedItem
  val highlightedCatalogItem = highlightedWorkbenchItem?.let { catalogById[it.catalogItemId] }
  val activeGlowColor = highlightedCatalogItem?.let { colors.colorForRarity(it.rarity) } ?: colors.goldPrimary
  val isJackpotItem = highlightedCatalogItem?.rarity in setOf(
    RarityTier.NADIR,
    RarityTier.EPIK,
    RarityTier.EFSANEVI,
  )

  val flapOpenFraction by animateFloatAsState(
    targetValue = if (unboxing.isBoxOpen) 1f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "flap_open_anim",
  )

  val parcelPopScale = remember { Animatable(1f) }
  LaunchedEffect(unboxing.isBoxOpen, unboxing.revealedCount) {
    if (unboxing.isBoxOpen) {
      parcelPopScale.snapTo(1.08f)
      parcelPopScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      )
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "unboxing_loot_fx")
  val particlePhaseState = infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2_200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "loot_particles",
  )
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.5f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 850, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_alpha",
  )

  BackHandler { onDismiss() }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Warm Wooden & Metal Workshop Desk Backdrop
    WorkbenchDeskBackground(modifier = Modifier.fillMaxSize())

    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .safeDrawingPadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Compact Top Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "KUTU AÇILIMI • ${unboxing.wonPallet.originStamp.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.goldPrimary,
          )
          Text(
            text = unboxing.wonPallet.palletName,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleSound,
            modifier = Modifier
              .size(48.dp)
              .testTag("unboxing_sound_toggle"),
          ) {
            Icon(
              imageVector = if (soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
              contentDescription = if (soundEnabled) "Sesleri kapat" else "Sesleri aç",
              tint = if (soundEnabled) colors.goldPrimary else colors.textMuted,
            )
          }
          val playClickSound = LocalArcadeClickSound.current
          IconButton(
            onClick = {
              playClickSound()
              onDismiss()
            },
            modifier = Modifier
              .size(48.dp)
              .testTag("unboxing_close_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Kutu açılımını kapat",
              tint = colors.textPrimary,
            )
          }
        }
      }

      // Center Workbench Stage: Layered Vector Parcel + Red Box Cutter / Loot Showcase
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AnimatedVisibility(
          visible = unboxing.isBoxOpen && highlightedCatalogItem != null && isJackpotItem,
          enter = fadeIn() + scaleIn(initialScale = 0.78f),
          exit = fadeOut(),
        ) {
          if (highlightedCatalogItem != null) {
            val jackpotTitle = when (highlightedCatalogItem.rarity) {
              RarityTier.EFSANEVI -> "EFSANEVİ JACKPOT!"
              RarityTier.EPIK -> "EPİK JACKPOT!"
              else -> "NADİR GANİMET!"
            }
            Surface(
              modifier = Modifier
                .padding(bottom = 2.dp)
                .testTag("unboxing_jackpot_banner"),
              shape = RoundedCornerShape(999.dp),
              color = activeGlowColor.copy(alpha = 0.25f),
              border = BorderStroke(2.dp, activeGlowColor.copy(alpha = pulseAlpha)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = activeGlowColor,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = jackpotTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = activeGlowColor,
                )
                Icon(
                  imageVector = Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = activeGlowColor,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        // Layered Cartoon Parcel Canvas with Red Box Cutter, Barcode, Fragile Stamp & Golden Loot Particles
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(if (unboxing.revealedCount > 0) 152.dp else 216.dp)
            .graphicsLayer {
              val s = parcelPopScale.value
              scaleX = s
              scaleY = s
            },
          contentAlignment = Alignment.Center,
        ) {
          InteractiveCartoonParcel(
            tapeProgress = unboxing.tapeProgress,
            flapOpenFraction = flapOpenFraction,
            glowColor = if (unboxing.isBoxOpen) activeGlowColor else colors.goldPrimary,
            particlePhaseProvider = { particlePhaseState.value },
            onSliceTape = onSliceTape,
            onTapOpenBox = {
              if (unboxing.isBoxOpen && !unboxing.allRevealed) {
                onRevealNext()
              }
            },
          )
        }

        Spacer(Modifier.height(10.dp))

        if (!unboxing.isBoxOpen) {
          val pct = (unboxing.tapeProgress * 100f).roundToInt()
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.navyDeep.copy(alpha = 0.88f),
            border = BorderStroke(2.dp, colors.outlineInk),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    imageVector = Icons.Filled.ContentCut,
                    contentDescription = null,
                    tint = colors.cutterRed,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Bandı soldan sağa kes",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                  )
                }
                Text(
                  text = "%$pct",
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.goldBright,
                )
              }

              LinearProgressIndicator(
                progress = { unboxing.tapeProgress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(12.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .testTag("tape_cut_progress_bar"),
                color = colors.cutterRed,
                trackColor = colors.navyAbyss,
              )
            }
          }
        } else {
          // Stage 2: Revealed Product Showcase with Cartoon Illustration + Rarity Frame
          AnimatedContent(
            targetState = highlightedWorkbenchItem,
            transitionSpec = {
              (fadeIn(tween(240)) + slideInVertically { it / 3 } + scaleIn(initialScale = 0.88f))
                .togetherWith(fadeOut(tween(140)))
            },
            label = "revealed_item_card",
          ) { currentItem ->
            if (currentItem == null) {
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(onClick = onRevealNext)
                  .testTag("unboxing_first_tap_prompt"),
                shape = RoundedCornerShape(18.dp),
                color = colors.navyDeep.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, colors.goldPrimary),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.TouchApp,
                    contentDescription = null,
                    tint = colors.goldBright,
                    modifier = Modifier.size(26.dp),
                  )
                  Spacer(Modifier.width(10.dp))
                  Text(
                    text = "Koli Açıldı! ${unboxing.totalItems} Ürün İçin Dokun",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.goldBright,
                  )
                }
              }
            } else {
              val catalogItem = catalogById[currentItem.catalogItemId] ?: GameCatalog.starterItems.first()
              RevealedLootShowcaseCard(
                wbItem = currentItem,
                catalogItem = catalogItem,
                indexNumber = unboxing.revealedCount,
                totalCount = unboxing.totalItems,
              )
            }
          }

          // Compact Mini-Thumbnail Tray
          if (unboxing.revealedItems.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyRow(
              modifier = Modifier.fillMaxWidth(),
              contentPadding = PaddingValues(horizontal = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              itemsIndexed(unboxing.revealedItems) { idx, item ->
                val cat = catalogById[item.catalogItemId] ?: GameCatalog.starterItems.first()
                RarityFrameBox(
                  rarity = cat.rarity,
                  cornerRadius = 10.dp,
                  contentPadding = 4.dp,
                  modifier = Modifier.size(46.dp),
                ) {
                  ProductIllustration(
                    catalogItemId = cat.id,
                    category = cat.category,
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Tactile 3D Game Button (flows cleanly inside scrollable container)
      when {
        !unboxing.isBoxOpen -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.navyDeep.copy(alpha = 0.85f),
            border = BorderStroke(1.5.dp, colors.kraftBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCut,
                contentDescription = null,
                tint = colors.cutterRed,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Koli bandı üzerinde parmağını sürükle →",
                style = MaterialTheme.typography.labelLarge,
                color = colors.kraftLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        !unboxing.allRevealed -> {
          val nextNumber = unboxing.revealedCount + 1
          Game3DButton(
            onClick = onRevealNext,
            faceColor = colors.goldPrimary,
            shadowColor = Color(0xFFB45309),
            contentColor = colors.navyAbyss,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("unboxing_reveal_next_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.TouchApp,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Ürünü Çıkar ($nextNumber / ${unboxing.totalItems})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        else -> {
          Game3DButton(
            onClick = onComplete,
            faceColor = colors.rarityCommon,
            shadowColor = Color(0xFF15803D),
            contentColor = colors.navyAbyss,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("unboxing_finish_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Tezgâha Al (${unboxing.totalItems} Ürün)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // Full-screen floating golden particles burst on parcel opening & each revealed item
    if (unboxing.isBoxOpen) {
      val burstIntensity = when (highlightedCatalogItem?.rarity) {
        RarityTier.EFSANEVI -> 1.55f
        RarityTier.EPIK -> 1.35f
        RarityTier.NADIR -> 1.20f
        else -> 1.0f
      }
      ParcelLootGoldParticlesOverlay(
        burstTriggerKey = "${unboxing.wonPallet.id}_open_${unboxing.revealedCount}",
        ambientActive = true,
        accentColor = activeGlowColor,
        intensityBoost = burstIntensity,
        originYFraction = if (unboxing.revealedCount > 0) 0.28f else 0.36f,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun InteractiveCartoonParcel(
  tapeProgress: Float,
  flapOpenFraction: Float,
  glowColor: Color,
  particlePhaseProvider: () -> Float,
  onSliceTape: (Float) -> Unit,
  onTapOpenBox: () -> Unit,
) {
  var boxWidthPx by remember { mutableFloatStateOf(600f) }
  var dragPointer by remember { mutableStateOf<Offset?>(null) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .onSizeChanged { size ->
        if (size.width > 0) boxWidthPx = size.width.toFloat()
      }
      .pointerInput(tapeProgress >= 1f) {
        if (tapeProgress < 1f) {
          detectHorizontalDragGestures(
            onDragStart = { start -> dragPointer = start },
            onDragEnd = { dragPointer = null },
            onDragCancel = { dragPointer = null },
          ) { change, dragAmount ->
            change.consume()
            dragPointer = change.position
            if (dragAmount > 0f) {
              val sliceTrackPx = (boxWidthPx * 0.56f).coerceAtLeast(170f)
              onSliceTape(dragAmount / sliceTrackPx)
            }
          }
        }
      }
      .let { mod ->
        if (flapOpenFraction >= 0.85f) {
          mod.clickable(onClick = onTapOpenBox)
        } else {
          mod
        }
      }
      .testTag("unboxing_parcel_canvas"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val ink = Color(0xFF091326)
      val centerX = size.width / 2f
      val centerY = size.height / 2f + 12.dp.toPx()
      val boxW = (size.width * 0.68f).coerceAtMost(272.dp.toPx())
      val boxH = (size.height * 0.64f).coerceAtMost(168.dp.toPx())
      val left = centerX - boxW / 2f
      val top = centerY - boxH / 2f

      // Upward Golden Loot Beams & Rising Sparkle Particles when box opens!
      if (flapOpenFraction > 0.08f) {
        val beamCone = Path().apply {
          moveTo(left + boxW * 0.14f, top + 6f)
          lineTo(left + boxW * 0.86f, top + 6f)
          lineTo(centerX + boxW * 0.72f, 0f)
          lineTo(centerX - boxW * 0.72f, 0f)
          close()
        }
        drawPath(
          path = beamCone,
          brush = Brush.verticalGradient(
            colors = listOf(
              Color.Transparent,
              Color(0xFFFBBF24).copy(alpha = 0.28f * flapOpenFraction),
              glowColor.copy(alpha = 0.55f * flapOpenFraction),
            ),
            startY = 0f,
            endY = top + 12f,
          ),
        )

        val particlePhase = particlePhaseProvider()
        // Secondary sharp rotating golden light shafts
        for (i in -3..3) {
          val sway = sin((particlePhase * 2f * PI + i * 0.7).toDouble()).toFloat() * 10f
          val startX = centerX + i * boxW * 0.09f
          val endX = centerX + i * boxW * 0.25f + sway
          drawLine(
            brush = Brush.verticalGradient(
              colors = listOf(
                Color.Transparent,
                Color(0xFFFFF7CC).copy(alpha = 0.48f * flapOpenFraction),
                glowColor.copy(alpha = 0.62f * flapOpenFraction),
              ),
              startY = 0f,
              endY = top + 6f,
            ),
            start = Offset(startX, top + 6f),
            end = Offset(endX, 0f),
            strokeWidth = if (i % 2 == 0) 9f else 5f,
            cap = StrokeCap.Round,
          )
        }

        // Fast zero-allocation rising golden sparkle particles bursting upward from the box
        for (p in 0 until 20) {
          val localT = (particlePhase + p * 0.05f) % 1f
          val spread = (((p * 37) % 13) - 6) / 6f
          val sway = sin((localT * 4f * PI + p).toDouble()).toFloat() * 10.dp.toPx()
          val px = centerX + spread * boxW * (0.24f + 0.44f * localT) + sway
          val py = (top + 6f) - localT * (top + 36.dp.toPx())
          val pAlpha = sin(localT * PI).toFloat().coerceIn(0f, 1f) * flapOpenFraction
          val r = (2.8f + (p % 4) * 1.6f).dp.toPx() * (1.08f - localT * 0.35f)
          val pColor = when (p % 3) {
            0 -> Color(0xFFFFFBEB)
            1 -> Color(0xFFFDE047)
            else -> glowColor
          }
          drawCircle(
            color = pColor.copy(alpha = 0.18f * pAlpha),
            radius = r * 2.5f,
            center = Offset(px, py),
          )
          drawCircle(
            color = pColor.copy(alpha = 0.42f * pAlpha),
            radius = r * 1.5f,
            center = Offset(px, py),
          )
          drawCircle(
            color = Color(0xFFFFFBEB).copy(alpha = pAlpha),
            radius = r * 0.85f,
            center = Offset(px, py),
          )
        }
      }

      // Desk cast shadow under box
      drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(left - 14f, top + boxH - 12f),
        size = Size(boxW + 28f, 28f),
      )

      // Dark Inner Box Cavity + Golden Core Glow
      if (flapOpenFraction > 0.04f) {
        drawRoundRect(
          color = Color(0xFF211309),
          topLeft = Offset(left + 6f, top - 16f * flapOpenFraction),
          size = Size(boxW - 12f, boxH * 0.38f),
          cornerRadius = CornerRadius(12f, 12f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFBBF24).copy(alpha = 0.75f * flapOpenFraction), Color.Transparent),
            center = Offset(centerX, top + 8f),
            radius = boxW * 0.48f,
          ),
          radius = boxW * 0.48f,
          center = Offset(centerX, top + 8f),
        )
      }

      // Main Layered Kraft Cardboard Body (#C89B6E -> #9E6B3B) with Bold Ink Outline
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFC89B6E), Color(0xFF9E6B3B)),
          startY = top,
          endY = top + boxH,
        ),
        topLeft = Offset(left, top),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(16f, 16f),
      )
      // Side bevel shade on right edge for depth
      drawRoundRect(
        color = Color(0xFF6B421E).copy(alpha = 0.42f),
        topLeft = Offset(left + boxW - 16.dp.toPx(), top + 4f),
        size = Size(14.dp.toPx(), boxH - 8f),
        cornerRadius = CornerRadius(10f, 10f),
      )
      drawRoundRect(
        color = ink,
        topLeft = Offset(left, top),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(16f, 16f),
        style = Stroke(width = 4.5f),
      )

      // Center vertical seam
      drawLine(
        color = Color(0xFF5A3718),
        start = Offset(centerX, top + 6f),
        end = Offset(centerX, top + boxH - 6f),
        strokeWidth = 3f,
      )

      // --- Shipping Barcode Label (Bottom-Left) ---
      val labelW = boxW * 0.28f
      val labelH = boxH * 0.24f
      val labelLeft = left + 12.dp.toPx()
      val labelTop = top + boxH - labelH - 12.dp.toPx()
      drawRoundRect(
        color = Color(0xFFF8F4EC),
        topLeft = Offset(labelLeft, labelTop),
        size = Size(labelW, labelH),
        cornerRadius = CornerRadius(5f, 5f),
      )
      drawRoundRect(
        color = ink,
        topLeft = Offset(labelLeft, labelTop),
        size = Size(labelW, labelH),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 2.2f),
      )
      val barCount = 9
      for (b in 0 until barCount) {
        val bx = labelLeft + 6.dp.toPx() + b * ((labelW - 12.dp.toPx()) / barCount)
        val bw = if (b % 3 == 0) 3.2f else 1.8f
        drawLine(
          color = ink,
          start = Offset(bx, labelTop + 5.dp.toPx()),
          end = Offset(bx, labelTop + labelH - 5.dp.toPx()),
          strokeWidth = bw,
        )
      }

      // --- Red Fragile Stamp (Bottom-Right) ---
      val stampW = boxW * 0.23f
      val stampH = boxH * 0.23f
      val stampLeft = left + boxW - stampW - 14.dp.toPx()
      val stampTop = top + boxH - stampH - 12.dp.toPx()
      val fragileRed = Color(0xFFEF4444)
      drawRoundRect(
        color = fragileRed.copy(alpha = 0.18f),
        topLeft = Offset(stampLeft, stampTop),
        size = Size(stampW, stampH),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRoundRect(
        color = fragileRed,
        topLeft = Offset(stampLeft, stampTop),
        size = Size(stampW, stampH),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 2.4f),
      )
      // Wine glass fragile icon inside stamp
      val gx = stampLeft + stampW * 0.36f
      val gy = stampTop + stampH * 0.30f
      drawArc(
        color = fragileRed,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(gx - 6.dp.toPx(), gy - 4.dp.toPx()),
        size = Size(12.dp.toPx(), 12.dp.toPx()),
      )
      drawLine(fragileRed, Offset(gx, gy + 8.dp.toPx()), Offset(gx, stampTop + stampH - 5.dp.toPx()), strokeWidth = 2.4f)
      drawLine(fragileRed, Offset(gx - 5.dp.toPx(), stampTop + stampH - 5.dp.toPx()), Offset(gx + 5.dp.toPx(), stampTop + stampH - 5.dp.toPx()), strokeWidth = 2.4f)
      // Upward arrows beside glass
      val ax = stampLeft + stampW * 0.72f
      drawLine(fragileRed, Offset(ax, stampTop + stampH - 6.dp.toPx()), Offset(ax, stampTop + 6.dp.toPx()), strokeWidth = 2.4f, cap = StrokeCap.Round)
      drawLine(fragileRed, Offset(ax - 4.dp.toPx(), stampTop + 10.dp.toPx()), Offset(ax, stampTop + 6.dp.toPx()), strokeWidth = 2.4f, cap = StrokeCap.Round)
      drawLine(fragileRed, Offset(ax + 4.dp.toPx(), stampTop + 10.dp.toPx()), Offset(ax, stampTop + 6.dp.toPx()), strokeWidth = 2.4f, cap = StrokeCap.Round)

      // --- 3D Opening Left & Right Cardboard Flaps ---
      val flapH = boxH * 0.36f
      val swingOut = flapOpenFraction * (boxW * 0.28f)
      val swingLift = flapOpenFraction * (flapH * 1.15f)

      val leftFlap = Path().apply {
        moveTo(left, top)
        lineTo(centerX - 2f, top)
        lineTo(centerX - 2f - swingOut * 1.45f, top + flapH * (1f - flapOpenFraction * 0.9f) - swingLift)
        lineTo(left - swingOut, top + flapH * (1f - flapOpenFraction * 0.7f) - swingLift * 0.65f)
        close()
      }
      drawPath(leftFlap, color = Color(0xFFD8AE7E))
      drawPath(leftFlap, color = ink, style = Stroke(width = 3.6f, join = StrokeJoin.Round))

      val rightFlap = Path().apply {
        moveTo(centerX + 2f, top)
        lineTo(left + boxW, top)
        lineTo(left + boxW + swingOut, top + flapH * (1f - flapOpenFraction * 0.7f) - swingLift * 0.65f)
        lineTo(centerX + 2f + swingOut * 1.45f, top + flapH * (1f - flapOpenFraction * 0.9f) - swingLift)
        close()
      }
      drawPath(rightFlap, color = Color(0xFFB88452))
      drawPath(rightFlap, color = ink, style = Stroke(width = 3.6f, join = StrokeJoin.Round))

      // --- Splitting Kraft Tape & Red Box Cutter (#EF4444) ---
      if (flapOpenFraction < 0.35f) {
        val tapeAlpha = 1f - (flapOpenFraction / 0.35f)
        val tapeH = 30.dp.toPx()
        val tapeTop = top + boxH * 0.32f
        val cutX = left + boxW * tapeProgress.coerceIn(0f, 1f)

        // Split curling upper & lower tape halves
        if (tapeProgress > 0.01f) {
          val cutW = (cutX - left).coerceAtLeast(0f)
          val upperSplit = Path().apply {
            moveTo(left, tapeTop - 8.dp.toPx())
            lineTo(cutX, tapeTop)
            lineTo(cutX, tapeTop + tapeH * 0.38f)
            lineTo(left, tapeTop + tapeH * 0.22f - 7.dp.toPx())
            close()
          }
          val lowerSplit = Path().apply {
            moveTo(left, tapeTop + tapeH * 0.78f + 7.dp.toPx())
            lineTo(cutX, tapeTop + tapeH * 0.62f)
            lineTo(cutX, tapeTop + tapeH)
            lineTo(left, tapeTop + tapeH + 8.dp.toPx())
            close()
          }
          drawPath(upperSplit, color = Color(0xFFFBBF24).copy(alpha = 0.78f * tapeAlpha))
          drawPath(upperSplit, color = ink.copy(alpha = 0.7f * tapeAlpha), style = Stroke(width = 2.4f))
          drawPath(lowerSplit, color = Color(0xFFF59E0B).copy(alpha = 0.78f * tapeAlpha))
          drawPath(lowerSplit, color = ink.copy(alpha = 0.7f * tapeAlpha), style = Stroke(width = 2.4f))

          // Bright golden slit line down the middle
          drawLine(
            color = Color(0xFFFFFBEB).copy(alpha = 0.95f * tapeAlpha),
            start = Offset(left, tapeTop + tapeH / 2f),
            end = Offset(cutX, tapeTop + tapeH / 2f),
            strokeWidth = 4f,
            cap = StrokeCap.Round,
          )
        }

        // Uncut tape right segment
        val uncutW = (left + boxW - cutX).coerceAtLeast(0f)
        if (uncutW > 1f) {
          drawRect(
            brush = Brush.horizontalGradient(
              colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706)),
              startX = cutX,
              endX = left + boxW,
            ),
            topLeft = Offset(cutX, tapeTop),
            size = Size(uncutW, tapeH),
            alpha = tapeAlpha,
          )
          drawRect(
            color = ink.copy(alpha = 0.85f * tapeAlpha),
            topLeft = Offset(cutX, tapeTop),
            size = Size(uncutW, tapeH),
            style = Stroke(width = 3f),
          )
          // Dotted cut guide line
          drawLine(
            color = Color(0xFFEF4444).copy(alpha = 0.85f * tapeAlpha),
            start = Offset(cutX + 6f, tapeTop + tapeH / 2f),
            end = Offset(left + boxW - 6f, tapeTop + tapeH / 2f),
            strokeWidth = 3f,
          )
        }

        // Bold-Outlined Red Box Cutter (#EF4444) following drag cursor!
        val bladeTipX = (dragPointer?.x ?: cutX).coerceIn(left + 4f, left + boxW + 6f)
        val bladeTipY = (dragPointer?.y ?: (tapeTop + tapeH / 2f)).coerceIn(tapeTop - 16.dp.toPx(), tapeTop + tapeH + 16.dp.toPx())
        rotate(degrees = -34f, pivot = Offset(bladeTipX, bladeTipY)) {
          // Metallic slanted cutter blade
          val blade = Path().apply {
            moveTo(bladeTipX, bladeTipY)
            lineTo(bladeTipX + 20.dp.toPx(), bladeTipY - 7.dp.toPx())
            lineTo(bladeTipX + 22.dp.toPx(), bladeTipY + 6.dp.toPx())
            close()
          }
          drawPath(blade, color = Color(0xFFE2E8F0).copy(alpha = tapeAlpha))
          drawPath(blade, color = ink.copy(alpha = tapeAlpha), style = Stroke(width = 2.8f, join = StrokeJoin.Round))

          // Red ergonomic utility knife handle
          drawRoundRect(
            color = Color(0xFFEF4444).copy(alpha = tapeAlpha),
            topLeft = Offset(bladeTipX + 18.dp.toPx(), bladeTipY - 11.dp.toPx()),
            size = Size(44.dp.toPx(), 21.dp.toPx()),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
          )
          drawRoundRect(
            color = ink.copy(alpha = tapeAlpha),
            topLeft = Offset(bladeTipX + 18.dp.toPx(), bladeTipY - 11.dp.toPx()),
            size = Size(44.dp.toPx(), 21.dp.toPx()),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
            style = Stroke(width = 3.2f),
          )
          // Black thumb slider knob on red cutter
          drawRoundRect(
            color = Color(0xFF1E293B).copy(alpha = tapeAlpha),
            topLeft = Offset(bladeTipX + 26.dp.toPx(), bladeTipY - 5.dp.toPx()),
            size = Size(14.dp.toPx(), 9.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
          )
        }
      }
    }
  }
}

@Composable
private fun RevealedLootShowcaseCard(
  wbItem: WorkbenchItem,
  catalogItem: CatalogItem,
  indexNumber: Int,
  totalCount: Int,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(catalogItem.rarity)
  val defectColor = if (wbItem.initialDefect == InitialDefect.HASARLI) {
    colors.rarityTrap
  } else {
    colors.riskAmber
  }
  val currentVal = Formatters.applyMultiplier(catalogItem.baseValue, wbItem.condition.multiplier)

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("unboxing_revealed_card_$indexNumber"),
    shape = RoundedCornerShape(18.dp),
    color = colors.navyDeep.copy(alpha = 0.94f),
    border = BorderStroke(2.5.dp, rarityColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RarityFrameBox(
        rarity = catalogItem.rarity,
        cornerRadius = 14.dp,
        contentPadding = 8.dp,
        modifier = Modifier.size(84.dp),
      ) {
        ProductIllustration(
          catalogItemId = catalogItem.id,
          category = catalogItem.category,
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = rarityColor.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, rarityColor),
          ) {
            Text(
              text = catalogItem.rarity.label.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = rarityColor,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
          Text(
            text = "$indexNumber / $totalCount",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
          )
        }

        Text(
          text = catalogItem.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(7.dp),
            color = defectColor.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, defectColor),
          ) {
            Text(
              text = wbItem.initialDefect.label,
              style = MaterialTheme.typography.labelSmall,
              color = defectColor,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(7.dp),
            color = colors.navySurface,
            border = BorderStroke(1.dp, colors.riskAmber.copy(alpha = 0.7f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = colors.riskAmber,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = "Sahte %${catalogItem.fakeRiskPercent}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.riskAmber,
              )
            }
          }
          Spacer(Modifier.weight(1f))
          Text(
            text = Formatters.formatTry(currentVal),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = colors.goldBright,
          )
        }
      }
    }
  }
}
