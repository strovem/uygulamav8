package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.ActiveScrapRescueState
import com.example.model.ScrapKind
import com.example.model.ScrapPiece
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlin.math.roundToInt

@Composable
fun ScrapRescueOverlay(
  state: ActiveScrapRescueState,
  onCollectPiece: (String) -> Unit,
  onClaimReward: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler { onDismiss() }

  val colors = LocalCargoColors.current
  val progress by animateFloatAsState(
    targetValue = if (state.totalPieces > 0) {
      state.collectedCount.toFloat() / state.totalPieces.toFloat()
    } else {
      0f
    },
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "scrap_progress",
  )

  val pulseTransition = rememberInfiniteTransition(label = "scrap_pulse")
  val pulseAlpha by pulseTransition.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 850, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "scrap_pulse_alpha",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(colors.navyAbyss, colors.navyDeep, colors.navyAbyss),
        ),
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      )
      .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.goldPrimary,
          ) {
            Icon(
              imageVector = Icons.Filled.Recycling,
              contentDescription = "Hurda Toplama",
              tint = colors.navyAbyss,
              modifier = Modifier
                .padding(8.dp)
                .size(22.dp),
            )
          }
          Column {
            Text(
              text = "ACİL KURTARMA • HURDA SAHASI",
              style = MaterialTheme.typography.labelSmall,
              color = colors.goldPrimary,
            )
            Text(
              text = "Hurda Toplama Mini-Oyunu",
              style = MaterialTheme.typography.titleLarge,
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        val playClickSound = LocalArcadeClickSound.current
        IconButton(
          onClick = {
            playClickSound()
            onDismiss()
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("scrap_rescue_close_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Hurda toplamayı kapat",
            tint = colors.textSecondary,
          )
        }
      }

      // Live Progress & Reward Card
      KraftCardContainer(
        accentColor = if (state.isComplete) colors.rarityCommon else colors.goldPrimary,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Toplanan Hurda",
                style = MaterialTheme.typography.labelMedium,
                color = colors.kraftLabel,
              )
              Text(
                text = "${state.collectedCount} / ${state.totalPieces} Parça",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.testTag("scrap_collected_count"),
              )
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "Kazanılan Değer",
                style = MaterialTheme.typography.labelMedium,
                color = colors.kraftLabel,
              )
              Text(
                text = "+${Formatters.formatTry(state.earnedReward)} / ${Formatters.formatTry(state.totalReward)}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (state.isComplete) colors.rarityCommon else colors.goldBright,
                modifier = Modifier.testTag("scrap_earned_reward"),
              )
            }
          }

          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(5.dp))
              .testTag("scrap_progress_bar"),
            color = if (state.isComplete) colors.rarityCommon else colors.goldPrimary,
            trackColor = colors.navyAbyss,
          )
        }
      }

      // Interactive Scrapyard Scavenging Board
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(306.dp)
          .testTag("scrap_yard_board"),
        shape = RoundedCornerShape(20.dp),
        color = colors.navySurface,
        border = BorderStroke(
          1.5.dp,
          if (state.isComplete) colors.rarityCommon else colors.kraftBorder,
        ),
      ) {
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        ) {
          val boardWidthPx = constraints.maxWidth.toFloat()
          val boardHeightPx = constraints.maxHeight.toFloat()
          val cardWidthDp = (maxWidth * 0.44f).coerceIn(124.dp, 168.dp)
          val cardHeightDp = (maxHeight * 0.24f).coerceIn(82.dp, 112.dp)

          // Industrial warehouse scrapyard backdrop grid & spotlight
          Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 28.dp.toPx()
            val gridColor = Color(0xFF22355D).copy(alpha = 0.35f)
            var x = 0f
            while (x <= size.width) {
              drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
              )
              x += gridStep
            }
            var y = 0f
            while (y <= size.height) {
              drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
              )
              y += gridStep
            }

            // Warm worklamp spotlight in center
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  Color(0xFFF5B82E).copy(alpha = if (state.isComplete) 0.18f else 0.10f),
                  Color.Transparent,
                ),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.maxDimension * 0.55f,
              ),
              radius = size.maxDimension * 0.55f,
              center = Offset(size.width / 2f, size.height / 2f),
            )
          }

          val cardWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) { cardWidthDp.toPx() }
          val cardHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { cardHeightDp.toPx() }

          state.pieces.forEach { piece ->
            val maxOffsetX = (boardWidthPx - cardWidthPx).coerceAtLeast(0f)
            val maxOffsetY = (boardHeightPx - cardHeightPx).coerceAtLeast(0f)
            val offsetX = ((piece.xFraction * boardWidthPx) - cardWidthPx / 2f)
              .coerceIn(0f, maxOffsetX)
              .roundToInt()
            val offsetY = ((piece.yFraction * boardHeightPx) - cardHeightPx / 2f)
              .coerceIn(0f, maxOffsetY)
              .roundToInt()

            ScrapPieceNode(
              piece = piece,
              pulseAlpha = pulseAlpha,
              onCollect = { onCollectPiece(piece.id) },
              modifier = Modifier
                .offset { IntOffset(offsetX, offsetY) }
                .size(width = cardWidthDp, height = cardHeightDp),
            )
          }
        }
      }

      // Bottom Action Button (always well above Android gesture/navigation bar)
      if (state.isComplete) {
        val playClaimClick = LocalArcadeClickSound.current
        Button(
          onClick = {
            playClaimClick()
            onClaimReward()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("scrap_claim_reward_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = colors.rarityCommon,
            contentColor = colors.navyAbyss,
          ),
        ) {
          Icon(
            imageVector = Icons.Filled.AccountBalanceWallet,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "${Formatters.formatTry(state.totalReward)} Kasaya Al",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      } else {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = colors.navySurface,
          border = BorderStroke(1.dp, colors.goldPrimary.copy(alpha = 0.55f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.TouchApp,
              contentDescription = null,
              tint = colors.goldPrimary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Kalan ${state.totalPieces - state.collectedCount} hurdaya dokunarak +${Formatters.formatTry(state.totalReward)} kazan!",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ScrapPieceNode(
  piece: ScrapPiece,
  pulseAlpha: Float,
  onCollect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val scale by animateFloatAsState(
    targetValue = if (piece.collected) 0.92f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "scrap_node_scale",
  )
  val borderColor by animateColorAsState(
    targetValue = if (piece.collected) {
      colors.rarityCommon
    } else {
      colors.goldPrimary.copy(alpha = pulseAlpha)
    },
    label = "scrap_node_border",
  )
  val containerColor by animateColorAsState(
    targetValue = if (piece.collected) {
      colors.rarityCommon.copy(alpha = 0.16f)
    } else {
      colors.kraftCard
    },
    label = "scrap_node_bg",
  )

  Surface(
    onClick = {
      if (!piece.collected) onCollect()
    },
    enabled = !piece.collected,
    modifier = modifier
      .scale(scale)
      .rotate(if (piece.collected) 0f else piece.rotationDeg)
      .testTag("scrap_piece_${piece.id}"),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (piece.collected) 1.5.dp else 2.dp, borderColor),
    shadowElevation = if (piece.collected) 0.dp else 6.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 8.dp, vertical = 7.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = if (piece.collected) {
            colors.rarityCommon.copy(alpha = 0.22f)
          } else {
            colors.navyAbyss.copy(alpha = 0.7f)
          },
          modifier = Modifier.size(32.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (piece.collected) Icons.Filled.CheckCircle else iconForScrapKind(piece.kind),
              contentDescription = piece.kind.label,
              tint = if (piece.collected) colors.rarityCommon else colors.goldBright,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (piece.collected) {
            colors.rarityCommon.copy(alpha = 0.24f)
          } else {
            colors.goldPrimary.copy(alpha = 0.22f)
          },
        ) {
          Text(
            text = if (piece.collected) "TOPLANDI" else "+${Formatters.formatTry(piece.kind.rewardTry)}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = if (piece.collected) colors.rarityCommon else colors.goldBright,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Text(
        text = piece.kind.label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (piece.collected) colors.rarityCommon else colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private fun iconForScrapKind(kind: ScrapKind): ImageVector = when (kind) {
  ScrapKind.BAKIR_KABLO -> Icons.Filled.Cable
  ScrapKind.ALUMINYUM_KASA -> Icons.Filled.Recycling
  ScrapKind.DEVRE_KARTI -> Icons.Filled.Memory
  ScrapKind.DEMIR_DISLI -> Icons.Filled.Settings
  ScrapKind.PIRINC_VANA -> Icons.Filled.Hardware
  ScrapKind.ESKI_BATARYA -> Icons.Filled.BatteryChargingFull
}
