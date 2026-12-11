package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.RestorationRules
import com.example.model.RestorationTab
import com.example.model.ShelfListingMode
import com.example.model.WorkbenchItem
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@Composable
fun RestorationOverlay(
  item: WorkbenchItem,
  cleanRepairKitLevel: Int = 1,
  fakeDetectorLevel: Int = 1,
  onCompleteCleaning: () -> Unit,
  onRepairStepSound: (Int) -> Unit,
  onCompleteRepair: () -> Unit,
  onCompleteUvCheck: () -> Unit,
  onSendToShelf: (ShelfListingMode) -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val catalogItem = remember(item.catalogItemId) {
    GameCatalog.starterItems.firstOrNull { it.id == item.catalogItemId }
      ?: GameCatalog.starterItems.first()
  }
  val rarityColor = colors.colorForRarity(catalogItem.rarity)
  val conditionColor = colors.colorForCondition(item.condition)
  val currentValue = Formatters.applyMultiplier(catalogItem.baseValue, item.condition.multiplier)

  var activeTab by remember(item.instanceId) {
    mutableStateOf(
      when {
        !item.isCleaned -> RestorationTab.TEMIZLE
        item.needsRepair && !item.isRepaired -> RestorationTab.TAMIR
        !item.uvChecked -> RestorationTab.UV_KONTROL
        else -> RestorationTab.TEMIZLE
      },
    )
  }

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
    WorkbenchDeskBackground(modifier = Modifier.fillMaxSize())

    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .safeDrawingPadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
      // Compact Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "RESTORASYON TEZGÂHI",
            style = MaterialTheme.typography.labelSmall,
            color = colors.goldPrimary,
          )
          Text(
            text = catalogItem.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
            .testTag("restoration_close_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Restorasyon panelini kapat",
            tint = colors.textPrimary,
          )
        }
      }

      // Compact Live Condition & Value Pill
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.navyDeep.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, rarityColor),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(7.dp),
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
              text = "${item.condition.label} (${Formatters.formatMultiplier(item.condition.multiplier)})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = conditionColor,
              modifier = Modifier.testTag("restoration_condition_label"),
            )
          }

          Text(
            text = Formatters.formatTry(currentValue),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
            color = colors.goldBright,
            modifier = Modifier.testTag("restoration_current_value"),
          )
        }
      }

      // Free-Order 3 Mini-Game Tabs
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RestorationTabChip(
          tab = RestorationTab.TEMIZLE,
          selected = activeTab == RestorationTab.TEMIZLE,
          completed = item.isCleaned,
          onClick = { activeTab = RestorationTab.TEMIZLE },
          modifier = Modifier.weight(1f),
        )
        RestorationTabChip(
          tab = RestorationTab.TAMIR,
          selected = activeTab == RestorationTab.TAMIR,
          completed = item.isRepaired || !item.needsRepair,
          onClick = { activeTab = RestorationTab.TAMIR },
          modifier = Modifier.weight(1f),
        )
        RestorationTabChip(
          tab = RestorationTab.UV_KONTROL,
          selected = activeTab == RestorationTab.UV_KONTROL,
          completed = item.uvChecked,
          onClick = { activeTab = RestorationTab.UV_KONTROL },
          modifier = Modifier.weight(1f),
        )
      }

      // Active Mini-Game Visual Stage
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = colors.navyDeep.copy(alpha = 0.90f),
          border = BorderStroke(2.dp, colors.outlineInk),
        ) {
          Box(modifier = Modifier.padding(10.dp)) {
            when (activeTab) {
              RestorationTab.TEMIZLE -> CleaningCanvasMiniGame(
                instanceId = item.instanceId,
                catalogItem = catalogItem,
                isCleaned = item.isCleaned,
                kitLevel = cleanRepairKitLevel,
                onCleaningCompleted = onCompleteCleaning,
              )

              RestorationTab.TAMIR -> RepairPointsMiniGame(
                instanceId = item.instanceId,
                catalogItem = catalogItem,
                needsRepair = item.needsRepair,
                isRepaired = item.isRepaired,
                kitLevel = cleanRepairKitLevel,
                onStepSound = onRepairStepSound,
                onRepairCompleted = onCompleteRepair,
              )

              RestorationTab.UV_KONTROL -> UvScannerMiniGame(
                instanceId = item.instanceId,
                catalogItem = catalogItem,
                isReplica = item.isReplica,
                uvChecked = item.uvChecked,
                uvToolLevel = fakeDetectorLevel,
                onUvRevealed = onCompleteUvCheck,
              )
            }
          }
        }

        // Compact Multiplier Step Strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          StepBadge("Temiz 0.75x", item.isCleaned, modifier = Modifier.weight(1f))
          StepBadge("Tamir 1.25x", item.isRepaired || !item.needsRepair, modifier = Modifier.weight(1f))
          StepBadge(
            label = if (item.isKnownReplica) "Replika 0.25x" else "UV 1.50x",
            done = item.uvChecked,
            isWarning = item.isKnownReplica,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Bottom 3D Game Buttons ("Rafa Koy" or Replica Split Decision)
      if (item.isKnownReplica) {
        val (_, replicaPrice) = RestorationRules.computeListingPrice(
          baseValue = catalogItem.baseValue,
          item = item,
          listingMode = ShelfListingMode.LABELED_REPLICA,
        )
        val (_, riskyPrice) = RestorationRules.computeListingPrice(
          baseValue = catalogItem.baseValue,
          item = item,
          listingMode = ShelfListingMode.RISKY_AS_ORIGINAL,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = colors.rarityTrap.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, colors.rarityTrap),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = colors.rarityTrap,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "REPLİKA! Güvenli etiketle veya risk al.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Game3DButton(
              onClick = { onSendToShelf(ShelfListingMode.LABELED_REPLICA) },
              faceColor = colors.kraftTape,
              shadowColor = Color(0xFF78350F),
              contentColor = colors.navyAbyss,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("shelf_label_replica_button"),
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Replika Etiketle",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = Formatters.formatTry(replicaPrice),
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
              }
            }

            Game3DButton(
              onClick = { onSendToShelf(ShelfListingMode.RISKY_AS_ORIGINAL) },
              faceColor = colors.rarityTrap,
              shadowColor = Color(0xFF991B1B),
              contentColor = colors.textPrimary,
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("shelf_risky_original_button"),
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Orijinal Gibi Sat",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${Formatters.formatTry(riskyPrice)} • Risk!",
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      } else {
        val mode = if (item.isVerifiedOriginal) {
          ShelfListingMode.CERTIFIED_ORIGINAL
        } else {
          ShelfListingMode.STANDARD
        }
        val (_, listedPrice) = RestorationRules.computeListingPrice(
          baseValue = catalogItem.baseValue,
          item = item,
          listingMode = mode,
        )
        Game3DButton(
          onClick = { onSendToShelf(mode) },
          faceColor = colors.goldPrimary,
          shadowColor = Color(0xFFB45309),
          contentColor = colors.navyAbyss,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("shelf_put_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(7.dp))
          Text(
            text = "Rafa Koy (${Formatters.formatTry(listedPrice)})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun RestorationTabChip(
  tab: RestorationTab,
  selected: Boolean,
  completed: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val icon = when (tab) {
    RestorationTab.TEMIZLE -> Icons.Filled.CleaningServices
    RestorationTab.TAMIR -> Icons.Filled.Build
    RestorationTab.UV_KONTROL -> Icons.Filled.LightMode
  }

  Surface(
    onClick = onClick,
    modifier = modifier
      .height(48.dp)
      .testTag("restoration_tab_${tab.name}"),
    shape = RoundedCornerShape(12.dp),
    color = when {
      selected -> if (tab == RestorationTab.UV_KONTROL) colors.uvPurple else colors.goldPrimary
      completed -> colors.rarityCommon.copy(alpha = 0.22f)
      else -> colors.navyDeep.copy(alpha = 0.9f)
    },
    border = BorderStroke(
      width = 2.dp,
      color = when {
        selected -> colors.outlineInk
        completed -> colors.rarityCommon
        else -> colors.navyOutline
      },
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 6.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (completed && !selected) Icons.Filled.CheckCircle else icon,
        contentDescription = null,
        tint = when {
          selected -> if (tab == RestorationTab.UV_KONTROL) colors.textPrimary else colors.navyAbyss
          completed -> colors.rarityCommon
          else -> colors.textSecondary
        },
        modifier = Modifier.size(16.dp),
      )
      Spacer(Modifier.width(4.dp))
      Text(
        text = tab.label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = when {
          selected -> if (tab == RestorationTab.UV_KONTROL) colors.textPrimary else colors.navyAbyss
          completed -> colors.rarityCommon
          else -> colors.textPrimary
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun StepBadge(
  label: String,
  done: Boolean,
  isWarning: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val tint = when {
    isWarning -> colors.rarityTrap
    done -> colors.rarityCommon
    else -> colors.textSecondary
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = colors.navyDeep.copy(alpha = 0.88f),
    border = BorderStroke(1.5.dp, tint.copy(alpha = 0.7f)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = if (done && !isWarning) "✓ $label" else label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = tint,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
