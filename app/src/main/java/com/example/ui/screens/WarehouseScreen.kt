package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.model.DailyPalletOffer
import com.example.model.OfferStatus
import com.example.model.PalletSpec
import com.example.ui.Formatters
import com.example.ui.components.Game3DButton
import com.example.ui.components.KraftCardContainer
import com.example.ui.components.XRayPreviewPanel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehouseScreen(
  dailyOffers: List<DailyPalletOffer>,
  pallets: List<PalletSpec>,
  playerLevel: Int,
  day: Int,
  customsTickets: Int,
  playerCash: Int,
  allDailyOffersSettled: Boolean,
  selectedPallet: PalletSpec?,
  dailyQuestsCompleted: Int = 0,
  dailyQuestsTotal: Int = 3,
  claimableQuestsCount: Int = 0,
  remainingDailyScrapRuns: Int = 2,
  canStartScrapRun: Boolean = true,
  discoveredCatalogCount: Int = 0,
  totalCatalogCount: Int = 15,
  unlockedTrophiesCount: Int = 0,
  totalTrophiesCount: Int = 10,
  claimableAchievementsCount: Int = 0,
  onOpenDailyQuests: () -> Unit = {},
  onOpenScrapyard: () -> Unit = {},
  onOpenCollection: () -> Unit = {},
  onScanXRay: (String) -> Unit,
  onEnterAuction: (String) -> Unit,
  onAdvanceDay: () -> Unit,
  onInspectPallet: (PalletSpec) -> Unit,
  onDismissSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val availableCount = dailyOffers.count { it.status == OfferStatus.AVAILABLE }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      WarehouseHeroCard(
        day = day,
        playerLevel = playerLevel,
        availableCount = availableCount,
      )
    }

    item {
      val playCardClick = com.example.ui.components.LocalArcadeClickSound.current
      val haptics = com.example.ui.components.LocalGameHaptics.current
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
          onClick = {
            playCardClick()
            haptics?.lightClick()
            onOpenDailyQuests()
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("warehouse_daily_quests_card"),
          shape = RoundedCornerShape(14.dp),
          color = if (claimableQuestsCount > 0) colors.goldDeep.copy(alpha = 0.72f) else colors.navySurface,
          border = BorderStroke(
            width = 1.6.dp,
            color = if (claimableQuestsCount > 0) colors.goldPrimary else colors.kraftBorder,
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(9.dp),
                color = colors.goldPrimary,
                border = BorderStroke(1.5.dp, colors.outlineInk),
              ) {
                Icon(
                  imageVector = Icons.Filled.TaskAlt,
                  contentDescription = null,
                  tint = colors.navyAbyss,
                  modifier = Modifier
                    .padding(6.dp)
                    .size(16.dp),
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                  text = "Gün $day Görevleri ($dailyQuestsCompleted/$dailyQuestsTotal)",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = if (claimableQuestsCount > 0) {
                    "$claimableQuestsCount ödül seni bekliyor!"
                  } else {
                    "Elektronik sat, hurda topla, bonus kasa aç"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (claimableQuestsCount > 0) colors.goldBright else colors.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Icon(
              imageVector = Icons.Filled.ChevronRight,
              contentDescription = "Günlük görevleri aç",
              tint = colors.goldPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        // Quick Hub Row: Always-accessible Scrapyard (with daily limit) + Collection Album & Career
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            onClick = {
              playCardClick()
              haptics?.lightClick()
              onOpenScrapyard()
            },
            modifier = Modifier
              .weight(1f)
              .testTag("warehouse_scrapyard_card"),
            shape = RoundedCornerShape(13.dp),
            color = colors.navySurface,
            border = BorderStroke(
              1.4.dp,
              if (canStartScrapRun) colors.kraftTape else colors.navyOutline,
            ),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (canStartScrapRun) colors.kraftTape else colors.navyElevated,
                border = BorderStroke(1.2.dp, colors.outlineInk),
              ) {
                Icon(
                  imageVector = Icons.Filled.Recycling,
                  contentDescription = null,
                  tint = if (canStartScrapRun) colors.navyAbyss else colors.textMuted,
                  modifier = Modifier
                    .padding(5.dp)
                    .size(15.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Hurdalık",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                  maxLines = 1,
                )
                Text(
                  text = if (remainingDailyScrapRuns > 0) {
                    "$remainingDailyScrapRuns hak • +₺300"
                  } else if (canStartScrapRun) {
                    "Acil hak açık"
                  } else {
                    "Günlük hak doldu"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (canStartScrapRun) colors.kraftLabel else colors.textMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          Surface(
            onClick = {
              playCardClick()
              haptics?.lightClick()
              onOpenCollection()
            },
            modifier = Modifier
              .weight(1f)
              .testTag("warehouse_collection_card"),
            shape = RoundedCornerShape(13.dp),
            color = if (claimableAchievementsCount > 0) colors.goldDeep.copy(alpha = 0.65f) else colors.navySurface,
            border = BorderStroke(
              1.4.dp,
              if (claimableAchievementsCount > 0) colors.goldPrimary else colors.uvPurple.copy(alpha = 0.7f),
            ),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (claimableAchievementsCount > 0) colors.goldPrimary else colors.goldDeep,
                border = BorderStroke(1.2.dp, colors.outlineInk),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = if (claimableAchievementsCount > 0) colors.navyAbyss else colors.goldBright,
                  modifier = Modifier
                    .padding(5.dp)
                    .size(15.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Kupa Odası",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = if (claimableAchievementsCount > 0) {
                    "$claimableAchievementsCount kupa ödülü!"
                  } else {
                    "$unlockedTrophiesCount/$totalTrophiesCount kupa • $discoveredCatalogCount/$totalCatalogCount albüm"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (claimableAchievementsCount > 0) colors.goldBright else colors.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Günün İhale Paletleri (${dailyOffers.size})",
          style = MaterialTheme.typography.titleLarge,
          color = colors.textPrimary,
        )
        Text(
          text = "Kalan: $availableCount / ${dailyOffers.size}",
          style = MaterialTheme.typography.labelMedium,
          color = colors.goldPrimary,
        )
      }
    }

    items(dailyOffers, key = { it.offerId }) { offer ->
      DailyOfferCard(
        offer = offer,
        customsTickets = customsTickets,
        playerCash = playerCash,
        onScanXRay = { onScanXRay(offer.offerId) },
        onEnterAuction = { onEnterAuction(offer.offerId) },
      )
    }

    if (allDailyOffersSettled) {
      item {
        NextDayCard(
          currentDay = day,
          onAdvanceDay = onAdvanceDay,
        )
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Palet Seviye Rehberi",
          style = MaterialTheme.typography.titleMedium,
          color = colors.textSecondary,
        )
        Text(
          text = "Olasılıkları gör",
          style = MaterialTheme.typography.labelMedium,
          color = colors.kraftLabel,
        )
      }
    }

    items(pallets, key = { it.id }) { pallet ->
      PalletTierSummaryCard(
        pallet = pallet,
        isUnlocked = playerLevel >= pallet.requiredLevel,
        onClick = { onInspectPallet(pallet) },
      )
    }
  }

  if (selectedPallet != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onDismissSheet,
      sheetState = sheetState,
      containerColor = colors.navySurface,
      contentColor = colors.textPrimary,
    ) {
      PalletDetailSheetContent(
        pallet = selectedPallet,
        isUnlocked = playerLevel >= selectedPallet.requiredLevel,
      )
    }
  }
}

@Composable
private fun WarehouseHeroCard(
  day: Int,
  playerLevel: Int,
  availableCount: Int,
) {
  val colors = LocalCargoColors.current
  val heroShape = RoundedCornerShape(18.dp)
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(128.dp)
      .clip(heroShape)
      .background(colors.navySurface)
      .border(2.dp, colors.outlineInk, heroShape),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_warehouse_hero_1797013251113),
      contentDescription = stringResource(R.string.cd_warehouse_hero),
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              colors.navyAbyss.copy(alpha = 0.28f),
              colors.navyAbyss.copy(alpha = 0.9f),
            ),
          ),
        ),
    )
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.goldPrimary,
        ) {
          Text(
            text = "GÜN $day İHALESİ • SEVİYE $playerLevel",
            style = MaterialTheme.typography.labelSmall,
            color = colors.navyAbyss,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.navySurface.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, colors.ticketCyan.copy(alpha = 0.55f)),
        ) {
          Text(
            text = "$availableCount Aktif Lot",
            style = MaterialTheme.typography.labelSmall,
            color = colors.ticketCyan,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = "İpuçlarını Oku, X-Ray ile Tara",
          style = MaterialTheme.typography.headlineSmall,
          color = colors.textPrimary,
        )
        Text(
          text = "Ağırlık, menşei ve koli sayısını inceleyip 3 rakibe karşı teklif ver.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun DailyOfferCard(
  offer: DailyPalletOffer,
  customsTickets: Int,
  playerCash: Int,
  onScanXRay: () -> Unit,
  onEnterAuction: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val previewItem = offer.xRayPreviewItemId?.let { id ->
    GameCatalog.starterItems.firstOrNull { it.id == id }
  }
  val accentColor = when (offer.status) {
    OfferStatus.AVAILABLE -> if (previewItem != null) colors.colorForRarity(previewItem.rarity) else colors.goldPrimary
    OfferStatus.WON -> colors.rarityCommon
    OfferStatus.SOLD_TO_RIVAL -> colors.navyOutline
  }

  KraftCardContainer(
    modifier = Modifier.testTag("daily_offer_card_${offer.offerId}"),
    accentColor = accentColor,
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
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = colors.goldDeep,
              border = BorderStroke(1.dp, colors.goldPrimary),
            ) {
              Text(
                text = "Sev ${offer.requiredLevel}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.goldBright,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
            Text(
              text = "Baz Değer: ${Formatters.formatTry(offer.basePrice)}",
              style = MaterialTheme.typography.labelMedium,
              color = colors.kraftLabel,
            )
          }
          Text(
            text = offer.palletName,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Açılış (%70)",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textMuted,
          )
          Text(
            text = Formatters.formatTry(offer.openingBid),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
            color = colors.goldPrimary,
          )
        }
      }

      // 3 Physical Clues Row: Weight, Origin Stamp, Box Count
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        ClueChip(
          icon = Icons.Filled.Scale,
          label = "Ağırlık",
          value = Formatters.formatWeightKg(offer.weightKg),
          modifier = Modifier.weight(0.95f),
        )
        ClueChip(
          icon = Icons.Filled.LocalShipping,
          label = "Menşei Damgası",
          value = offer.originStamp,
          modifier = Modifier.weight(1.35f),
        )
        ClueChip(
          icon = Icons.Filled.Inventory2,
          label = "Koli",
          value = "${offer.boxCount} Koli",
          modifier = Modifier.weight(0.8f),
        )
      }

      // Animated X-Ray Result Panel
      AnimatedVisibility(visible = offer.xRayScanned && previewItem != null) {
        if (previewItem != null) {
          XRayPreviewPanel(previewItem = previewItem)
        }
      }

      when (offer.status) {
        OfferStatus.AVAILABLE -> {
          val canScan = !offer.xRayScanned && customsTickets > 0
          val canBid = playerCash >= offer.openingBid + 50
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Game3DButton(
              onClick = onScanXRay,
              enabled = canScan,
              faceColor = colors.navySurface,
              shadowColor = colors.outlineInk,
              contentColor = colors.ticketCyan,
              borderColor = if (canScan) colors.ticketCyan else colors.navyOutline,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("xray_button_${offer.offerId}"),
            ) {
              Icon(
                imageVector = Icons.Filled.QrCodeScanner,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = when {
                  offer.xRayScanned -> "Tarandı"
                  customsTickets <= 0 -> "Bilet Yok"
                  else -> "X-Ray (1 Bilet)"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Game3DButton(
              onClick = onEnterAuction,
              enabled = canBid,
              faceColor = colors.goldPrimary,
              shadowColor = Color(0xFFB45309),
              contentColor = colors.navyAbyss,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier
                .weight(1.05f)
                .testTag("enter_auction_button_${offer.offerId}"),
            ) {
              Icon(
                imageVector = Icons.Filled.Gavel,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = if (canBid) "İhaleye Gir" else "Yetersiz Nakit",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        OfferStatus.WON -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.rarityCommon.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, colors.rarityCommon),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = colors.rarityCommon,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "KAZANILDI • Tezgâh'a Aktarıldı",
                  style = MaterialTheme.typography.labelLarge,
                  color = colors.rarityCommon,
                )
              }
              Text(
                text = Formatters.formatTry(offer.finalPrice ?: offer.openingBid),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary,
              )
            }
          }
        }

        OfferStatus.SOLD_TO_RIVAL -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.navySurface,
            border = BorderStroke(1.dp, colors.navyOutline),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Satıldı: ${offer.winnerName ?: "Rakip"}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textMuted,
              )
              Text(
                text = Formatters.formatTry(offer.finalPrice ?: offer.openingBid),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textMuted,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ClueChip(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(10.dp),
    color = colors.navySurface.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, colors.navyOutline.copy(alpha = 0.8f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.kraftTape,
          modifier = Modifier.size(12.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = colors.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun NextDayCard(
  currentDay: Int,
  onAdvanceDay: () -> Unit,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = colors.navySurface,
    border = BorderStroke(1.5.dp, colors.goldPrimary),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.WbSunny,
          contentDescription = null,
          tint = colors.goldPrimary,
        )
        Text(
          text = "Gün $currentDay İhaleleri Tamamlandı",
          style = MaterialTheme.typography.titleMedium,
          color = colors.textPrimary,
        )
      }
      Text(
        text = "Sonraki güne geçerek 3 yeni ihale paleti indir ve Gümrük Biletlerini 3 adede yenile.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      val playClickSound = com.example.ui.components.LocalArcadeClickSound.current
      Button(
        onClick = {
          playClickSound()
          onAdvanceDay()
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("next_day_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.goldPrimary,
          contentColor = colors.navyAbyss,
        ),
      ) {
        Text(
          text = "Sonraki Güne Geç (Gün ${currentDay + 1})",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun PalletTierSummaryCard(
  pallet: PalletSpec,
  isUnlocked: Boolean,
  onClick: () -> Unit,
) {
  val colors = LocalCargoColors.current
  Surface(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("pallet_card_${pallet.id}"),
    shape = RoundedCornerShape(14.dp),
    color = colors.navySurface,
    border = BorderStroke(
      1.dp,
      if (isUnlocked) colors.kraftBorder else colors.navyOutline,
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = if (isUnlocked) Icons.Filled.Verified else Icons.Filled.Lock,
          contentDescription = null,
          tint = if (isUnlocked) colors.goldPrimary else colors.textMuted,
          modifier = Modifier.size(18.dp),
        )
        Column {
          Text(
            text = pallet.name,
            style = MaterialTheme.typography.titleSmall,
            color = if (isUnlocked) colors.textPrimary else colors.textSecondary,
          )
          Text(
            text = "Sev ${pallet.requiredLevel} • ${pallet.minItems}-${pallet.maxItems} ürün • Baz ${Formatters.formatTry(pallet.price)}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted,
          )
        }
      }
      Icon(
        imageVector = Icons.Filled.ChevronRight,
        contentDescription = "Palet olasılıklarını gör",
        tint = colors.goldPrimary,
      )
    }
  }
}

@Composable
private fun PalletDetailSheetContent(
  pallet: PalletSpec,
  isUnlocked: Boolean,
) {
  val colors = LocalCargoColors.current
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .navigationBarsPadding()
      .padding(horizontal = 20.dp)
      .padding(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = pallet.badgeLabel,
          style = MaterialTheme.typography.labelMedium,
          color = colors.goldPrimary,
        )
        Text(
          text = pallet.name,
          style = MaterialTheme.typography.headlineSmall,
          color = colors.textPrimary,
        )
      }
      Text(
        text = Formatters.formatTry(pallet.price),
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.headlineSmall,
        color = colors.goldBright,
      )
    }

    Text(
      text = pallet.description,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.textSecondary,
    )

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = colors.kraftDark,
      border = BorderStroke(1.dp, colors.kraftBorder),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Palet Ekonomi Tablosu",
          style = MaterialTheme.typography.titleMedium,
          color = colors.kraftLabel,
        )
        DetailStatRow("Gereken Seviye", "Seviye ${pallet.requiredLevel}")
        DetailStatRow("Ürün Sayısı", "${pallet.minItems} - ${pallet.maxItems} adet")
        DetailStatRow("Tuzak Olasılığı", "%${pallet.trapChance}", colors.rarityTrap)
        DetailStatRow("Yaygın Olasılığı", "%${pallet.commonChance}", colors.rarityCommon)
        DetailStatRow("Nadir Olasılığı", "%${pallet.rareChance}", colors.rarityRare)
        DetailStatRow("Epik Olasılığı", "%${pallet.epicChance}", colors.rarityEpic)
        DetailStatRow("Efsanevi Olasılığı", "%${pallet.legendaryChance}", colors.rarityLegendary)
      }
    }

    Surface(
      shape = RoundedCornerShape(12.dp),
      color = if (isUnlocked) colors.goldDeep.copy(alpha = 0.6f) else colors.navyElevated,
      border = BorderStroke(
        1.dp,
        if (isUnlocked) colors.goldPrimary else colors.navyOutline,
      ),
    ) {
      Text(
        text = if (isUnlocked) {
          "Bu palet türü günlük ihale havuzunda aktif."
        } else {
          "Seviye ${pallet.requiredLevel} olduğunda günlük ihale havuzuna eklenir."
        },
        style = MaterialTheme.typography.bodySmall,
        color = if (isUnlocked) colors.goldBright else colors.textSecondary,
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
      )
    }
  }
}

@Composable
private fun DetailStatRow(
  label: String,
  value: String,
  valueColor: Color = LocalCargoColors.current.textPrimary,
) {
  val colors = LocalCargoColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.textSecondary,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.bodyMedium,
      color = valueColor,
    )
  }
}
