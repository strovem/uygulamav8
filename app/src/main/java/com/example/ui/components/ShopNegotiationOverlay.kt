package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ShopNegotiationEngine
import com.example.model.ActiveShopSession
import com.example.model.CustomerArchetype
import com.example.model.NegotiationOutcome
import com.example.model.ShelfListingMode
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlin.math.roundToInt

@Composable
fun ShopNegotiationOverlay(
  session: ActiveShopSession,
  remainingShelfCount: Int,
  onAcceptOffer: () -> Unit,
  onSubmitCounter: (Int) -> Unit,
  onRejectCustomer: () -> Unit,
  onNextCustomer: () -> Unit,
  onCloseShopEarly: () -> Unit,
) {
  BackHandler { onCloseShopEarly() }

  val colors = LocalCargoColors.current
  val neg = session.currentNegotiation
  val rarityColor = colors.colorForRarity(neg.catalogItem.rarity)
  val archetypeColor = when (neg.archetype) {
    CustomerArchetype.PAZARLIKCI -> colors.goldPrimary
    CustomerArchetype.ACELECI -> colors.ticketCyan
    CustomerArchetype.KOLEKSIYONCU -> colors.rarityEpic
    CustomerArchetype.SUPHECI_UZMAN -> colors.riskAmber
  }

  val mood = resolveCustomerMood(neg.patience, neg.outcome)
  val (moodLabel, moodColor) = when (mood) {
    CustomerMood.SMILING -> "Memnun" to colors.rarityCommon
    CustomerMood.SKEPTICAL -> "Şüpheli" to colors.riskAmber
    CustomerMood.ANGRY -> "Sinirli" to colors.rarityTrap
  }

  val animatedPatience by animateFloatAsState(
    targetValue = (neg.patience / 100f).coerceIn(0f, 1f),
    animationSpec = tween(320),
    label = "customer_patience",
  )
  val patienceColor = when {
    neg.patience >= 60 -> colors.rarityCommon
    neg.patience >= 30 -> colors.riskAmber
    else -> colors.rarityTrap
  }

  val minCounter = (neg.currentOffer + 5).coerceAtLeast(15)
  val maxCounter = maxOf(
    minCounter + 25,
    maxOf(neg.shelfItem.askingPrice, (neg.shelfItem.marketValue * 1.45).roundToInt()),
  )
  val defaultCounter = ((neg.currentOffer + neg.shelfItem.askingPrice) / 2.0)
    .roundToInt()
    .coerceIn(minCounter, maxCounter)

  var counterSliderValue by remember(neg.customerIndex, neg.round, neg.currentOffer) {
    mutableFloatStateOf(defaultCounter.toFloat())
  }
  val selectedCounter = counterSliderValue.roundToInt().coerceIn(minCounter, maxCounter)

  val fraudChance = ShopNegotiationEngine.computeFraudCatchChancePercent(neg)
  val hasMoreCustomers = session.remainingArchetypes.isNotEmpty() && remainingShelfCount > 0

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(colors.navyAbyss, colors.navyDeep, Color(0xFF21150C)),
        ),
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Warm boutique shop spotlight glow behind the negotiation counter
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            archetypeColor.copy(alpha = 0.16f),
            Color(0xFFFBBF24).copy(alpha = 0.07f),
            Color.Transparent,
          ),
          center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.18f),
          radius = size.maxDimension * 0.58f,
        ),
        radius = size.maxDimension * 0.58f,
        center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.18f),
      )
    }

    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .safeDrawingPadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Bar: Customer progress + Close early
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "MÜŞTERİ ${neg.customerIndex} / ${neg.totalCustomers}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.goldPrimary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 1..neg.totalCustomers) {
              val active = i <= neg.customerIndex
              Box(
                modifier = Modifier
                  .size(width = if (i == neg.customerIndex) 26.dp else 14.dp, height = 6.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(if (active) colors.goldPrimary else colors.navyOutline),
              )
            }
          }
        }

        val playClickSound = LocalArcadeClickSound.current
        IconButton(
          onClick = {
            playClickSound()
            onCloseShopEarly()
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("negotiation_close_shop_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Dükkânı kapat ve gün sonu raporunu aç",
            tint = colors.textSecondary,
          )
        }
      }

      // Stylized Customer Portrait & Dynamic Expression Scene Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.navySurface,
        border = BorderStroke(2.dp, archetypeColor.copy(alpha = 0.85f)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Cartoon Vector Character Portrait
            Box(modifier = Modifier.size(82.dp)) {
              CustomerPortrait(
                archetype = neg.archetype,
                patience = neg.patience,
                outcome = neg.outcome,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = neg.archetype.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = moodColor.copy(alpha = 0.18f),
                  border = BorderStroke(1.dp, moodColor),
                ) {
                  Text(
                    text = moodLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = moodColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }

              // Comic dialogue speech bubble
              Surface(
                shape = RoundedCornerShape(
                  topStart = 4.dp,
                  topEnd = 14.dp,
                  bottomEnd = 14.dp,
                  bottomStart = 14.dp,
                ),
                color = colors.navyDeep,
                border = BorderStroke(1.5.dp, colors.navyOutline),
              ) {
                Text(
                  text = "\"${neg.customerDialogue}\"",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
              }
            }
          }

          // Patience Bar + Round Pill
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Sabır • ${neg.archetype.roleTag}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = "Tur ${neg.round}/${neg.maxRounds}",
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.goldBright,
                  modifier = Modifier.testTag("negotiation_round_text"),
                )
                Text(
                  text = "%${neg.patience}",
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelMedium,
                  color = patienceColor,
                  modifier = Modifier.testTag("negotiation_patience_text"),
                )
              }
            }
            LinearProgressIndicator(
              progress = { animatedPatience },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .testTag("negotiation_patience_bar"),
              color = patienceColor,
              trackColor = colors.navyAbyss,
            )
          }
        }
      }

      // Target Product Showcase & Offer Comparison
      KraftCardContainer(accentColor = rarityColor) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            RarityFrameBox(
              rarity = neg.catalogItem.rarity,
              cornerRadius = 14.dp,
              contentPadding = 6.dp,
              modifier = Modifier.size(72.dp),
            ) {
              ProductIllustration(
                catalogItemId = neg.catalogItem.id,
                category = neg.catalogItem.category,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = rarityColor.copy(alpha = 0.22f),
                  border = BorderStroke(1.dp, rarityColor),
                ) {
                  Text(
                    text = neg.catalogItem.rarity.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = rarityColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                  )
                }
                Text(
                  text = neg.shelfItem.condition.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.kraftLabel,
                )
              }
              Text(
                text = neg.catalogItem.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
              )
              Text(
                text = neg.shelfItem.listingMode.badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (neg.shelfItem.listingMode == ShelfListingMode.RISKY_AS_ORIGINAL) {
                  colors.rarityTrap
                } else {
                  colors.certifiedMint
                },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PriceStatBox(
              label = "Etiket (%${neg.shelfItem.pricePercent})",
              value = Formatters.formatTry(neg.shelfItem.askingPrice),
              accent = colors.kraftLabel,
              modifier = Modifier.weight(1f),
            )
            PriceStatBox(
              label = "Müşteri Teklifi",
              value = Formatters.formatTry(neg.currentOffer),
              accent = colors.goldBright,
              modifier = Modifier.weight(1f),
            )
          }

          if (fraudChance > 0 && neg.outcome == NegotiationOutcome.IN_PROGRESS) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = colors.rarityTrap.copy(alpha = 0.18f),
              border = BorderStroke(1.5.dp, colors.rarityTrap),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.WarningAmber,
                  contentDescription = null,
                  tint = colors.rarityTrap,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = if (neg.shelfItem.listingMode == ShelfListingMode.RISKY_AS_ORIGINAL) {
                    "Yakalanma Riski ~%$fraudChance (-0.3 ★ & Ceza)"
                  } else {
                    "UV Kontrolsüz! Sahte çıkarsa ceza riski var"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = colors.textPrimary,
                )
              }
            }
          }
        }
      }

      // Negotiation Controls OR Resolution Banner
      if (neg.outcome == NegotiationOutcome.IN_PROGRESS) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = colors.navySurface,
          border = BorderStroke(2.dp, colors.outlineInk),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Karşı Teklifin",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
              )
              Text(
                text = Formatters.formatTry(selectedCounter),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge,
                color = colors.ticketCyan,
                modifier = Modifier.testTag("negotiation_counter_amount"),
              )
            }

            val playStepperClick = LocalArcadeClickSound.current
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  playStepperClick()
                  counterSliderValue = (selectedCounter - 25).coerceIn(minCounter, maxCounter).toFloat()
                },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border = BorderStroke(1.5.dp, colors.navyOutline),
              ) {
                Text(
                  text = "-₺25",
                  fontFamily = JetBrainsMonoFamily,
                  color = colors.textPrimary,
                  maxLines = 1,
                  softWrap = false,
                )
              }

              Slider(
                value = counterSliderValue,
                onValueChange = { counterSliderValue = it },
                valueRange = minCounter.toFloat()..maxCounter.toFloat(),
                modifier = Modifier
                  .weight(1f)
                  .testTag("negotiation_counter_slider"),
                colors = SliderDefaults.colors(
                  thumbColor = colors.ticketCyan,
                  activeTrackColor = colors.ticketCyan,
                  inactiveTrackColor = colors.navyElevated,
                ),
              )

              OutlinedButton(
                onClick = {
                  playStepperClick()
                  counterSliderValue = (selectedCounter + 25).coerceIn(minCounter, maxCounter).toFloat()
                },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border = BorderStroke(1.5.dp, colors.navyOutline),
              ) {
                Text(
                  text = "+₺25",
                  fontFamily = JetBrainsMonoFamily,
                  color = colors.textPrimary,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }

            // Primary 3D Game Buttons: Kabul Et / Karşı Teklif / Reddet
            Game3DButton(
              onClick = onAcceptOffer,
              faceColor = colors.rarityCommon,
              shadowColor = Color(0xFF15803D),
              contentColor = colors.outlineInk,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("negotiation_accept_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Handshake,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(7.dp))
              Text(
                text = "Kabul Et (${Formatters.formatTry(neg.currentOffer)})",
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Game3DButton(
                onClick = { onSubmitCounter(selectedCounter) },
                faceColor = colors.goldPrimary,
                shadowColor = Color(0xFFB45309),
                contentColor = colors.outlineInk,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(1.45f)
                  .testTag("negotiation_counter_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.LocalOffer,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                  text = "Teklif (${Formatters.formatTry(selectedCounter)})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.ExtraBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Game3DButton(
                onClick = onRejectCustomer,
                faceColor = colors.cutterRed,
                shadowColor = Color(0xFF991B1B),
                contentColor = Color.White,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(0.85f)
                  .testTag("negotiation_reject_button"),
              ) {
                Text(
                  text = "Reddet",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }
          }
        }
      } else {
        // Outcome Summary Card
        val (accentColor, icon, title, subtitle) = when (neg.outcome) {
          NegotiationOutcome.SOLD -> {
            val repNote = if (neg.reputationDelta > 0) " • +${neg.reputationDelta} ★" else ""
            Quad(
              colors.rarityCommon,
              Icons.Filled.CheckCircle,
              "SATILDI • +${Formatters.formatTry(neg.finalAgreedPrice ?: neg.currentOffer)}",
              "Ödeme kasana eklendi$repNote",
            )
          }
          NegotiationOutcome.CAUGHT_FRAUD -> Quad(
            colors.rarityTrap,
            Icons.Filled.WarningAmber,
            "SAHTE ÜRÜN YAKALANDI!",
            "-${Formatters.formatTry(neg.fraudFineAmount)} Ceza • -0.3 ★ İtibar",
          )
          NegotiationOutcome.WALKED_OUT -> Quad(
            colors.riskAmber,
            Icons.Filled.SentimentDissatisfied,
            "Müşteri Ayrıldı",
            "Sabrı tükendi, ürün rafta kaldı.",
          )
          NegotiationOutcome.REJECTED -> Quad(
            colors.kraftTape,
            Icons.Filled.Close,
            "Teklif Reddedildi",
            "Ürün rafında durmaya devam ediyor.",
          )
          NegotiationOutcome.IN_PROGRESS -> Quad(colors.goldPrimary, Icons.Filled.Verified, "", "")
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("negotiation_outcome_card"),
          shape = RoundedCornerShape(18.dp),
          color = accentColor.copy(alpha = 0.16f),
          border = BorderStroke(2.dp, accentColor),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(30.dp),
              )
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = accentColor,
                )
                Text(
                  text = subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary,
                )
              }
            }

            Game3DButton(
              onClick = onNextCustomer,
              faceColor = colors.goldPrimary,
              shadowColor = Color(0xFFB45309),
              contentColor = colors.outlineInk,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("negotiation_next_customer_button"),
            ) {
              Text(
                text = if (hasMoreCustomers) "Sıradaki Müşteri" else "Gün Sonu Raporu",
                fontWeight = FontWeight.ExtraBold,
              )
              Spacer(Modifier.width(8.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // Celebratory spinning 3D coins, floating golden sparkles & rising profit callout on sale!
    if (neg.outcome == NegotiationOutcome.SOLD) {
      SaleCelebrationGoldOverlay(
        triggerKey = "${neg.customerIndex}_${neg.shelfItem.instanceId}_${neg.finalAgreedPrice}",
        earnedAmount = neg.finalAgreedPrice ?: neg.currentOffer,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

private data class Quad(
  val color: Color,
  val icon: ImageVector,
  val title: String,
  val subtitle: String,
)

@Composable
private fun PriceStatBox(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = colors.navySurface.copy(alpha = 0.9f),
    border = BorderStroke(1.5.dp, colors.outlineInk),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textMuted,
      )
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.ExtraBold,
        style = MaterialTheme.typography.titleLarge,
        color = accent,
      )
    }
  }
}
