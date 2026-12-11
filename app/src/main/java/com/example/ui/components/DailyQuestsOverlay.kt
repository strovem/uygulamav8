package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyQuestEngine
import com.example.model.DailyQuest
import com.example.model.DailyQuestType
import com.example.model.ItemCategory
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

/**
 * Compact 1-line celebratory banner shown when one or more daily quest rewards are ready to claim.
 */
@Composable
fun DailyQuestReadyBanner(
  claimableCount: Int,
  onOpenQuests: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  AnimatedVisibility(
    visible = claimableCount > 0,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
  ) {
    Surface(
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 4.dp)
        .clickable(onClick = onOpenQuests)
        .testTag("daily_quest_ready_banner"),
      shape = RoundedCornerShape(14.dp),
      color = colors.goldDeep.copy(alpha = 0.85f),
      border = BorderStroke(1.8.dp, colors.goldPrimary),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = colors.goldBright,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "$claimableCount Günlük Görev Ödülü Hazır!",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.goldBright,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = colors.goldPrimary,
          border = BorderStroke(1.5.dp, colors.outlineInk),
        ) {
          Text(
            text = "Ödülü Al →",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = colors.navyAbyss,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

/**
 * Full-screen scrollable Daily Quests overlay with 3 daily-refreshing quests,
 * all-3 completion bonus chest, direct action shortcuts, and golden coin reward celebrations.
 */
@Composable
fun DailyQuestsOverlay(
  day: Int,
  playerLevel: Int,
  quests: List<DailyQuest>,
  bonusClaimed: Boolean,
  celebrationNonce: Int,
  celebrationAmount: Int,
  onClaimQuest: (String) -> Unit,
  onClaimAllBonus: () -> Unit,
  onLaunchShortcut: (DailyQuest) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler { onDismiss() }

  val colors = LocalCargoColors.current
  val claimedCount = quests.count { it.claimed }
  val canClaimBonus = DailyQuestEngine.canClaimAllBonus(quests, bonusClaimed)
  val bonusCash = DailyQuestEngine.allQuestsBonusCash(playerLevel)
  val bonusTickets = DailyQuestEngine.allQuestsBonusTickets()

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

    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .safeDrawingPadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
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
            border = BorderStroke(2.dp, colors.outlineInk),
          ) {
            Icon(
              imageVector = Icons.Filled.EmojiEvents,
              contentDescription = null,
              tint = colors.navyAbyss,
              modifier = Modifier
                .padding(8.dp)
                .size(22.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "GÜN $day GÖREVLERİ",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Her yeni günde yenilenir • Ödüllerini topla",
              style = MaterialTheme.typography.labelSmall,
              color = colors.kraftLabel,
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
            .testTag("daily_quests_close_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Günlük görevleri kapat",
            tint = colors.textPrimary,
          )
        }
      }

      // 3/3 Super Daily Bonus Chest Card
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("daily_quests_bonus_card"),
        shape = RoundedCornerShape(18.dp),
        color = if (canClaimBonus) colors.goldDeep.copy(alpha = 0.85f) else colors.navySurface,
        border = BorderStroke(
          width = 2.dp,
          color = when {
            bonusClaimed -> colors.rarityCommon
            canClaimBonus -> colors.goldPrimary
            else -> colors.outlineInk
          },
        ),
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
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = null,
                tint = if (bonusClaimed) colors.rarityCommon else colors.goldBright,
                modifier = Modifier.size(22.dp),
              )
              Column {
                Text(
                  text = "Günlük Süper Kasa ($claimedCount / ${quests.size})",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = colors.textPrimary,
                )
                Text(
                  text = "3 görevi de bitirip ödüllerini al",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary,
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              RewardChip(
                text = "+${Formatters.formatTry(bonusCash)}",
                tint = colors.goldBright,
              )
              RewardChip(
                text = "+$bonusTickets Bilet",
                tint = colors.ticketCyan,
              )
            }
          }

          // 3 Glowing Progress Pips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            for (i in 0 until DailyQuestEngine.DAILY_QUEST_COUNT) {
              val filled = i < claimedCount
              val pipShape = RoundedCornerShape(5.dp)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(9.dp)
                  .clip(pipShape)
                  .background(
                    if (filled) {
                      Brush.horizontalGradient(listOf(colors.goldPrimary, colors.goldBright))
                    } else {
                      Brush.horizontalGradient(listOf(colors.navyAbyss, colors.navyDeep))
                    },
                  )
                  .border(
                    width = 1.dp,
                    color = if (filled) colors.goldBright else colors.navyOutline,
                    shape = pipShape,
                  ),
              )
            }
          }

          if (bonusClaimed) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = colors.rarityCommon,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Bugünün Süper Kasa Ödülü Alındı!",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.rarityCommon,
              )
            }
          } else if (canClaimBonus) {
            Game3DButton(
              onClick = onClaimAllBonus,
              faceColor = colors.goldPrimary,
              shadowColor = Color(0xFFB45309),
              contentColor = colors.navyAbyss,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("claim_daily_bonus_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Süper Ödülü Al (+${Formatters.formatTry(bonusCash)} • +$bonusTickets Bilet)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // 3 Daily Quest Cards
      quests.forEach { quest ->
        DailyQuestCard(
          quest = quest,
          onClaim = { onClaimQuest(quest.id) },
          onShortcut = { onLaunchShortcut(quest) },
        )
      }
    }

    // Celebratory flying 3D gold coins + floating "+₺" burst on quest reward claim!
    if (celebrationNonce > 0) {
      SaleCelebrationGoldOverlay(
        triggerKey = "quest_claim_$celebrationNonce",
        earnedAmount = celebrationAmount,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun DailyQuestCard(
  quest: DailyQuest,
  onClaim: () -> Unit,
  onShortcut: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val accentColor = when {
    quest.claimed -> colors.rarityCommon
    quest.isClaimable -> colors.goldBright
    quest.type == DailyQuestType.COLLECT_SCRAP -> colors.riskAmber
    quest.type == DailyQuestType.UV_VERIFY -> colors.uvPurple
    quest.type == DailyQuestType.CLEAN_ITEMS -> colors.ticketCyan
    else -> colors.goldPrimary
  }

  val animatedProgress by animateFloatAsState(
    targetValue = quest.progressFraction,
    animationSpec = tween(320),
    label = "quest_progress_${quest.id}",
  )

  val progressLabel = if (quest.type == DailyQuestType.EARN_REVENUE) {
    "${Formatters.formatTry(quest.progress)} / ${Formatters.formatTry(quest.targetCount)}"
  } else {
    "${quest.progress} / ${quest.targetCount}"
  }

  KraftCardContainer(
    modifier = Modifier.testTag("daily_quest_card_${quest.id}"),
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.navySurface,
          border = BorderStroke(1.5.dp, accentColor),
        ) {
          Icon(
            imageVector = iconForQuest(quest),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier
              .padding(9.dp)
              .size(21.dp),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = quest.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = quest.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Rewards Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RewardChip(
          text = "+${Formatters.formatTry(quest.rewardCash)}",
          tint = colors.goldBright,
        )
        if (quest.rewardTickets > 0) {
          RewardChip(
            text = "+${quest.rewardTickets} Bilet",
            tint = colors.ticketCyan,
            icon = Icons.Filled.ConfirmationNumber,
          )
        }
        if (quest.rewardReputation > 0.0) {
          RewardChip(
            text = "+${Formatters.formatRating(quest.rewardReputation)} ★",
            tint = colors.rarityCommon,
            icon = Icons.Filled.Star,
          )
        }
        Spacer(Modifier.weight(1f))
        Text(
          text = progressLabel,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.labelMedium,
          color = if (quest.isCompleted) colors.rarityCommon else colors.goldBright,
        )
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(9.dp)
          .clip(RoundedCornerShape(5.dp)),
        color = if (quest.isCompleted) colors.rarityCommon else accentColor,
        trackColor = colors.navyAbyss,
      )

      // Action Button
      when {
        quest.claimed -> {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(11.dp),
            color = colors.rarityCommon.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, colors.rarityCommon),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = colors.rarityCommon,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Ödül Alındı",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.rarityCommon,
              )
            }
          }
        }

        quest.isClaimable -> {
          Game3DButton(
            onClick = onClaim,
            faceColor = colors.rarityCommon,
            shadowColor = Color(0xFF15803D),
            contentColor = colors.navyAbyss,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("claim_quest_${quest.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.CardGiftcard,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Ödülü Al (+${Formatters.formatTry(quest.rewardCash)})",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        else -> {
          val actionLabel = when (quest.type) {
            DailyQuestType.COLLECT_SCRAP -> "Hurda Topla Mini-Oyunu"
            DailyQuestType.SELL_CATEGORY, DailyQuestType.EARN_REVENUE -> "Dükkân'a Git"
            DailyQuestType.CLEAN_ITEMS, DailyQuestType.UV_VERIFY, DailyQuestType.OPEN_PALLETS -> "Tezgâh'a Git"
          }
          Game3DButton(
            onClick = onShortcut,
            faceColor = if (quest.type == DailyQuestType.COLLECT_SCRAP) colors.riskAmber else colors.navySurface,
            shadowColor = if (quest.type == DailyQuestType.COLLECT_SCRAP) Color(0xFFB45309) else colors.outlineInk,
            contentColor = if (quest.type == DailyQuestType.COLLECT_SCRAP) colors.navyAbyss else colors.goldBright,
            borderColor = if (quest.type == DailyQuestType.COLLECT_SCRAP) colors.outlineInk else colors.goldPrimary.copy(alpha = 0.7f),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("shortcut_quest_${quest.id}"),
          ) {
            Text(
              text = actionLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RewardChip(
  text: String,
  tint: Color,
  icon: ImageVector? = null,
) {
  val colors = LocalCargoColors.current
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = colors.navyAbyss.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tint,
          modifier = Modifier.size(12.dp),
        )
      }
      Text(
        text = text,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelSmall,
        color = tint,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

private fun iconForQuest(quest: DailyQuest): ImageVector = when (quest.type) {
  DailyQuestType.SELL_CATEGORY -> when (quest.targetCategory) {
    ItemCategory.ELEKTRONIK -> Icons.Filled.Devices
    else -> Icons.Filled.Storefront
  }
  DailyQuestType.COLLECT_SCRAP -> Icons.Filled.Recycling
  DailyQuestType.CLEAN_ITEMS -> Icons.Filled.CleaningServices
  DailyQuestType.UV_VERIFY -> Icons.Filled.LightMode
  DailyQuestType.OPEN_PALLETS -> Icons.Filled.Inventory2
  DailyQuestType.EARN_REVENUE -> Icons.Filled.Paid
}
