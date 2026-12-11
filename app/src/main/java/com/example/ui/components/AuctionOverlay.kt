package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.ActiveAuctionState
import com.example.model.AuctionOutcome
import com.example.model.AuctionRivalState
import com.example.model.RivalArchetype
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@Composable
fun AuctionOverlay(
  auction: ActiveAuctionState,
  playerCash: Int,
  onBid50: () -> Unit,
  onBid150: () -> Unit,
  onWithdraw: () -> Unit,
  onDismissFinished: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val isRunning = auction.outcome == AuctionOutcome.RUNNING
  val isUrgent = isRunning && auction.timeRemainingMs <= 2_000L

  val timerFraction by animateFloatAsState(
    targetValue = (auction.timeRemainingMs.toFloat() / auction.totalTimerMs.toFloat()).coerceIn(0f, 1f),
    label = "auction_timer_progress",
  )
  val timerColor by animateColorAsState(
    targetValue = when {
      auction.outcome == AuctionOutcome.PLAYER_WON -> colors.rarityCommon
      isUrgent -> colors.rarityTrap
      else -> colors.goldPrimary
    },
    label = "auction_timer_color",
  )

  val xRayItem = auction.offer.xRayPreviewItemId?.let { id ->
    GameCatalog.starterItems.firstOrNull { it.id == id }
  }

  BackHandler {
    if (isRunning) onWithdraw() else onDismissFinished()
  }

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
    WarehouseAmbientBackdrop(modifier = Modifier.fillMaxSize())

    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .safeDrawingPadding(),
      contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = colors.goldPrimary,
            ) {
              Icon(
                imageVector = Icons.Filled.Gavel,
                contentDescription = "Canlı Açık Artırma",
                tint = colors.navyAbyss,
                modifier = Modifier
                  .padding(7.dp)
                  .size(18.dp),
              )
            }
            Column {
              Text(
                text = "CANLI AÇIK ARTIRMA",
                style = MaterialTheme.typography.labelSmall,
                color = colors.goldPrimary,
              )
              Text(
                text = auction.offer.palletName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.goldDeep.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, colors.goldPrimary.copy(alpha = 0.6f)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              horizontalAlignment = Alignment.End,
            ) {
              Text(
                text = "Bakiye",
                style = MaterialTheme.typography.labelSmall,
                color = colors.kraftLabel,
              )
              Text(
                text = Formatters.formatTry(playerCash),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = colors.goldBright,
              )
            }
          }
        }
      }

      // Current bid + 5s countdown card
      item {
        KraftCardContainer(
          accentColor = timerColor,
          modifier = Modifier.testTag("auction_bid_stage"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = if (auction.hasAnyBid) "EN YÜKSEK TEKLİF" else "AÇILIŞ FİYATI (%70)",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.kraftLabel,
                )
                Text(
                  text = Formatters.formatTry(auction.currentBid),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.headlineMedium,
                  color = colors.goldBright,
                  modifier = Modifier.testTag("auction_current_bid"),
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (auction.isPlayerLeading) {
                    colors.rarityCommon.copy(alpha = 0.22f)
                  } else {
                    colors.navySurface
                  },
                  border = BorderStroke(
                    1.dp,
                    if (auction.isPlayerLeading) colors.rarityCommon else colors.navyOutline,
                  ),
                ) {
                  Text(
                    text = if (auction.isPlayerLeading) "LİDER: SEN" else auction.highestBidderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (auction.isPlayerLeading) colors.rarityCommon else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "Kalan süre",
                    tint = timerColor,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = Formatters.formatCountdownSeconds(auction.timeRemainingMs),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = timerColor,
                    modifier = Modifier.testTag("auction_timer_text"),
                  )
                }
              }
            }

            LinearProgressIndicator(
              progress = { timerFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
              color = timerColor,
              trackColor = colors.navyAbyss,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${auction.offer.originStamp} • ${Formatters.formatWeightKg(auction.offer.weightKg)} • ${auction.offer.boxCount} Koli",
                style = MaterialTheme.typography.labelSmall,
                color = colors.kraftLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              if (xRayItem != null) {
                val rarityColor = colors.colorForRarity(xRayItem.rarity)
                Spacer(Modifier.width(6.dp))
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = rarityColor.copy(alpha = 0.22f),
                  border = BorderStroke(1.dp, rarityColor),
                ) {
                  Text(
                    text = "X-Ray: ${xRayItem.rarity.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = rarityColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Status banner
      item {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = when (auction.outcome) {
            AuctionOutcome.PLAYER_WON -> colors.rarityCommon.copy(alpha = 0.2f)
            AuctionOutcome.RIVAL_WON, AuctionOutcome.PLAYER_WITHDREW -> colors.rarityTrap.copy(alpha = 0.18f)
            AuctionOutcome.RUNNING -> colors.navySurface
          },
          border = BorderStroke(
            1.dp,
            when (auction.outcome) {
              AuctionOutcome.PLAYER_WON -> colors.rarityCommon
              AuctionOutcome.RIVAL_WON, AuctionOutcome.PLAYER_WITHDREW -> colors.rarityTrap
              AuctionOutcome.RUNNING -> colors.navyOutline
            },
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = if (auction.outcome == AuctionOutcome.PLAYER_WON) {
                Icons.Filled.EmojiEvents
              } else {
                Icons.Filled.Inventory2
              },
              contentDescription = null,
              tint = when (auction.outcome) {
                AuctionOutcome.PLAYER_WON -> colors.rarityCommon
                AuctionOutcome.RIVAL_WON, AuctionOutcome.PLAYER_WITHDREW -> colors.rarityTrap
                AuctionOutcome.RUNNING -> colors.goldPrimary
              },
              modifier = Modifier.size(17.dp),
            )
            Text(
              text = auction.statusBanner,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = colors.textPrimary,
            )
          }
        }
      }

      // Compact Action Bar placed directly below status so it is always reachable without overlapping!
      item {
        if (isRunning) {
          val canAfford50 = playerCash >= auction.currentBid + 50
          val canAfford150 = playerCash >= auction.currentBid + 150

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Game3DButton(
                onClick = onBid50,
                enabled = canAfford50 && !auction.isPlayerLeading,
                faceColor = colors.goldPrimary,
                shadowColor = Color(0xFFB45309),
                contentColor = colors.navyAbyss,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("auction_bid_50_button"),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = "+₺50 Teklif",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = Formatters.formatTry(auction.currentBid + 50),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                }
              }

              Game3DButton(
                onClick = onBid150,
                enabled = canAfford150 && !auction.isPlayerLeading,
                faceColor = colors.kraftTape,
                shadowColor = Color(0xFF8C5A2B),
                contentColor = colors.navyAbyss,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("auction_bid_150_button"),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = "+₺150 Teklif",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = Formatters.formatTry(auction.currentBid + 150),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                }
              }
            }

            Game3DButton(
              onClick = onWithdraw,
              faceColor = colors.navySurface,
              shadowColor = colors.outlineInk,
              contentColor = colors.rarityTrap,
              borderColor = colors.rarityTrap.copy(alpha = 0.8f),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("auction_withdraw_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "İhaleden Çekil",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
        } else if (auction.outcome == AuctionOutcome.PLAYER_WON) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.goldPrimary,
            border = BorderStroke(2.dp, colors.outlineInk),
          ) {
            Text(
              text = "KAZANILDI! Tezgâh ekranına aktarılıyor...",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = colors.navyAbyss,
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            )
          }
        } else {
          Game3DButton(
            onClick = onDismissFinished,
            faceColor = colors.goldPrimary,
            shadowColor = Color(0xFFB45309),
            contentColor = colors.navyAbyss,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auction_return_warehouse_button"),
          ) {
            Text(
              text = "İhale Deposuna Dön",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
            )
          }
        }
      }

      // 3 AI Rivals
      item {
        Text(
          text = "Açık Artırma Rakipleri (3 Yapay Zekâ)",
          style = MaterialTheme.typography.titleSmall,
          color = colors.textSecondary,
        )
      }

      items(auction.rivals, key = { it.archetype.name }) { rival ->
        RivalBidderCard(
          rival = rival,
          isCurrentLeader = !auction.isPlayerLeading &&
            auction.hasAnyBid &&
            auction.highestBidderName == rival.archetype.displayName,
        )
      }

      // Recent Bid History (scrolls cleanly below rivals)
      if (auction.bidHistory.isNotEmpty()) {
        item {
          Text(
            text = "Son Teklifler",
            style = MaterialTheme.typography.titleSmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(top = 2.dp),
          )
        }
        items(auction.bidHistory.take(5)) { log ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(colors.navySurface.copy(alpha = 0.7f))
              .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${log.bidderName} • ${log.note}",
              style = MaterialTheme.typography.bodySmall,
              color = if (log.isPlayer) colors.goldBright else colors.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = Formatters.formatTry(log.amount),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.labelSmall,
              color = if (log.isPlayer) colors.goldPrimary else colors.textPrimary,
            )
          }
        }
      }
    }

    if (auction.outcome == AuctionOutcome.PLAYER_WON) {
      ParcelLootGoldParticlesOverlay(
        burstTriggerKey = "auction_won_${auction.offer.offerId}_${auction.currentBid}",
        ambientActive = true,
        accentColor = colors.goldBright,
        intensityBoost = 1.25f,
        originYFraction = 0.42f,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun RivalBidderCard(
  rival: AuctionRivalState,
  isCurrentLeader: Boolean,
) {
  val colors = LocalCargoColors.current
  val accentColor = when (rival.archetype) {
    RivalArchetype.TEMKINLI_ESNAF -> colors.rarityCommon
    RivalArchetype.AGRESIF_KOLEKSIYONCU -> colors.rarityEpic
    RivalArchetype.BLOFCU_TUCCAR -> colors.riskAmber
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("rival_card_${rival.archetype.name}"),
    shape = RoundedCornerShape(14.dp),
    color = if (isCurrentLeader) colors.navyElevated else colors.navySurface,
    border = BorderStroke(
      width = if (isCurrentLeader) 1.5.dp else 1.dp,
      color = when {
        isCurrentLeader -> colors.goldPrimary
        !rival.isActive -> colors.navyOutline.copy(alpha = 0.45f)
        else -> accentColor.copy(alpha = 0.45f)
      },
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(11.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = if (rival.isActive) accentColor.copy(alpha = 0.22f) else colors.navyAbyss,
        border = BorderStroke(1.dp, if (rival.isActive) accentColor else colors.textMuted),
      ) {
        Icon(
          imageVector = Icons.Filled.Person,
          contentDescription = rival.archetype.displayName,
          tint = if (rival.isActive) accentColor else colors.textMuted,
          modifier = Modifier
            .padding(8.dp)
            .size(18.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = rival.archetype.displayName,
            style = MaterialTheme.typography.titleSmall,
            color = if (rival.isActive) colors.textPrimary else colors.textMuted,
          )
          Surface(
            shape = RoundedCornerShape(5.dp),
            color = accentColor.copy(alpha = 0.18f),
          ) {
            Text(
              text = rival.archetype.roleTag,
              style = MaterialTheme.typography.labelSmall,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            )
          }
        }
        Text(
          text = rival.lastActionText,
          style = MaterialTheme.typography.bodySmall,
          color = if (rival.isActive) colors.textSecondary else colors.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = RoundedCornerShape(7.dp),
        color = when {
          isCurrentLeader -> colors.goldPrimary
          !rival.isActive -> colors.navyAbyss
          else -> colors.navyElevated
        },
      ) {
        Text(
          text = when {
            isCurrentLeader -> "LİDER"
            !rival.isActive -> "ÇEKİLDİ"
            else -> "AKTİF"
          },
          style = MaterialTheme.typography.labelSmall,
          color = when {
            isCurrentLeader -> colors.navyAbyss
            !rival.isActive -> colors.textMuted
            else -> colors.textSecondary
          },
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
      }
    }
  }
}
