package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.UpgradeRules
import com.example.model.UpgradeLevels
import com.example.model.UpgradeType
import com.example.ui.Formatters
import com.example.ui.components.Game3DButton
import com.example.ui.components.KraftCardContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@Composable
fun UpgradesScreen(
  upgradeLevels: UpgradeLevels,
  playerCash: Int,
  playerLevel: Int,
  onPurchaseUpgrade: (UpgradeType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.navySurface,
        border = BorderStroke(1.dp, colors.navyOutline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "EKİPMAN YÜKSELTMELERİ",
              style = MaterialTheme.typography.labelSmall,
              color = colors.goldPrimary,
            )
            Text(
              text = "4 Hat • 5 Seviye",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.kraftDark,
            border = BorderStroke(1.dp, colors.kraftBorder),
          ) {
            Text(
              text = "Seviye $playerLevel",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colors.kraftLabel,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }
    }

    items(UpgradeType.entries, key = { it.id }) { upgradeType ->
      val currentLevel = upgradeLevels.levelOf(upgradeType)
      val nextCost = UpgradeRules.nextLevelCost(upgradeType, currentLevel)
      val currentBonus = UpgradeRules.currentBonusLabel(upgradeType, currentLevel)
      val nextBonus = UpgradeRules.nextBonusPreview(upgradeType, currentLevel)
      val isMaxed = nextCost == null
      val canAfford = nextCost != null && playerCash >= nextCost

      UpgradeLineCard(
        type = upgradeType,
        currentLevel = currentLevel,
        nextCost = nextCost,
        currentBonus = currentBonus,
        nextBonus = nextBonus,
        isMaxed = isMaxed,
        canAfford = canAfford,
        onPurchase = { onPurchaseUpgrade(upgradeType) },
      )
    }
  }
}

@Composable
private fun UpgradeLineCard(
  type: UpgradeType,
  currentLevel: Int,
  nextCost: Int?,
  currentBonus: String,
  nextBonus: String?,
  isMaxed: Boolean,
  canAfford: Boolean,
  onPurchase: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val accentColor = when {
    isMaxed -> colors.rarityCommon
    canAfford -> colors.goldPrimary
    else -> colors.kraftTape
  }

  KraftCardContainer(
    modifier = Modifier.testTag("upgrade_card_${type.id}"),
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
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.navySurface,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
          ) {
            Icon(
              imageVector = iconForUpgrade(type),
              contentDescription = type.title,
              tint = accentColor,
              modifier = Modifier
                .padding(10.dp)
                .size(22.dp),
            )
          }
          Column {
            Text(
              text = type.categoryLabel,
              style = MaterialTheme.typography.labelMedium,
              color = colors.kraftLabel,
            )
            Text(
              text = type.title,
              style = MaterialTheme.typography.titleMedium,
              color = colors.textPrimary,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isMaxed) colors.rarityCommon.copy(alpha = 0.2f) else colors.navyElevated,
          border = BorderStroke(1.dp, if (isMaxed) colors.rarityCommon else colors.navyOutline),
        ) {
          Text(
            text = "Sev $currentLevel / ${UpgradeRules.MAX_UPGRADE_LEVEL}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = if (isMaxed) colors.rarityCommon else colors.goldBright,
            modifier = Modifier
              .padding(horizontal = 9.dp, vertical = 4.dp)
              .testTag("upgrade_level_${type.id}"),
          )
        }
      }

      // 5-Step Level Progress Segments with glossy highlight
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        for (lvl in 1..UpgradeRules.MAX_UPGRADE_LEVEL) {
          val filled = lvl <= currentLevel
          val pipShape = RoundedCornerShape(4.dp)
          Box(
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .clip(pipShape)
              .background(
                if (filled) {
                  Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.25f), accentColor))
                } else {
                  Brush.verticalGradient(listOf(colors.navyAbyss, colors.navyDeep))
                },
              )
              .border(
                width = 1.dp,
                color = if (filled) accentColor else colors.navyOutline.copy(alpha = 0.7f),
                shape = pipShape,
              ),
          )
        }
      }

      Text(
        text = type.summary,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )

      // Current & Next Bonus Info Box
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.navySurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, colors.navyOutline),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = "Mevcut: $currentBonus",
            style = MaterialTheme.typography.labelMedium,
            color = colors.goldBright,
          )
          if (nextBonus != null) {
            Text(
              text = "Sonraki (Sev ${currentLevel + 1}): $nextBonus",
              style = MaterialTheme.typography.labelSmall,
              color = colors.rarityCommon,
            )
          }
        }
      }

      // Purchase CTA
      if (isMaxed) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("upgrade_maxed_${type.id}"),
          shape = RoundedCornerShape(12.dp),
          color = colors.rarityCommon.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, colors.rarityCommon),
        ) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = colors.rarityCommon,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Maksimum Seviyeye Ulaşıldı",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = colors.rarityCommon,
            )
          }
        }
      } else {
        Game3DButton(
          onClick = onPurchase,
          enabled = canAfford,
          faceColor = colors.goldPrimary,
          shadowColor = Color(0xFFB45309),
          contentColor = colors.navyAbyss,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("upgrade_buy_${type.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Upgrade,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (canAfford) {
              "Sev ${currentLevel + 1} Yükselt (${Formatters.formatTry(nextCost!!)})"
            } else {
              "Yetersiz Nakit • ${Formatters.formatTry(nextCost!!)}"
            },
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

private fun iconForUpgrade(type: UpgradeType): ImageVector = when (type) {
  UpgradeType.RAF_KAPASITESI -> Icons.Filled.Inventory2
  UpgradeType.TEMIZLIK_TAMIR_KITI -> Icons.Filled.Build
  UpgradeType.SAHTE_TESPIT_ARACI -> Icons.Filled.LightMode
  UpgradeType.KASIYER_YARDIMCI -> Icons.Filled.SupportAgent
}
