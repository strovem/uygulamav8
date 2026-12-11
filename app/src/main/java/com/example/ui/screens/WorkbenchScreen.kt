package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.UpgradeRules
import com.example.model.ConditionMultiplier
import com.example.model.InitialDefect
import com.example.model.MiniGameType
import com.example.model.RarityTier
import com.example.model.WonPallet
import com.example.model.WorkbenchItem
import com.example.ui.Formatters
import com.example.ui.components.Game3DButton
import com.example.ui.components.ProductIllustration
import com.example.ui.components.RarityFrameBox
import com.example.ui.components.WorkbenchDeskBackground
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@Composable
fun WorkbenchScreen(
  wonPallets: List<WonPallet>,
  workbenchItems: List<WorkbenchItem>,
  multipliers: List<ConditionMultiplier>,
  onOpenPallet: (String) -> Unit,
  onInspectWorkbenchItem: (String) -> Unit,
  onScrapTrapItem: (String) -> Unit = {},
  onScrapAllTraps: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val unopenedPallets = wonPallets.filter { !it.isOpened }
  val catalogById = GameCatalog.starterItems.associateBy { it.id }
  val trapCount = workbenchItems.count { catalogById[it.catalogItemId]?.rarity == RarityTier.TUZAK }

  Box(modifier = modifier.fillMaxSize()) {
    // Warm wooden & metal workshop desk surface
    WorkbenchDeskBackground(modifier = Modifier.fillMaxSize())

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Compact Visual Workbench Strip Header (replaces bulky intro text box)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = colors.goldPrimary,
              border = BorderStroke(2.dp, colors.outlineInk),
            ) {
              Icon(
                imageVector = Icons.Filled.Build,
                contentDescription = null,
                tint = colors.navyAbyss,
                modifier = Modifier
                  .padding(7.dp)
                  .size(18.dp),
              )
            }
            Text(
              text = "ÇALIŞMA TEZGÂHI",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = colors.textPrimary,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CompactCounterBadge(
              icon = Icons.Filled.Inventory2,
              text = "${unopenedPallets.size} Koli",
              tint = colors.goldPrimary,
            )
            CompactCounterBadge(
              icon = Icons.Filled.Build,
              text = "${workbenchItems.size} Ürün",
              tint = colors.ticketCyan,
            )
          }
        }
      }

      // Unopened Pallets Section with Stylized Mini Cardboard Box & 3D Cutter Button
      if (unopenedPallets.isNotEmpty()) {
        items(unopenedPallets, key = { it.id }) { pallet ->
          VisualUnopenedPalletCard(
            pallet = pallet,
            onOpenClick = { onOpenPallet(pallet.id) },
          )
        }
      } else if (workbenchItems.isEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.navyDeep.copy(alpha = 0.88f),
            border = BorderStroke(2.dp, colors.kraftBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              MiniParcelArtwork(modifier = Modifier.size(56.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Tezgâh Boş",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.textPrimary,
                )
                Text(
                  text = "İhale Deposu'ndan koli kazan, burada aç ve restore et.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                )
              }
            }
          }
        }
      }

      // Workbench Products Ready for Restoration (Rich Cartoon Illustration + Rarity Frame)
      if (workbenchItems.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Restorasyon Bekleyenler",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.goldBright,
            )
            Text(
              text = "Dokun & Onar →",
              style = MaterialTheme.typography.labelMedium,
              color = colors.kraftLabel,
            )
          }
        }

        if (trapCount > 0) {
          item {
            val totalScrapValue = trapCount * UpgradeRules.TRAP_SCRAP_VALUE
            Game3DButton(
              onClick = onScrapAllTraps,
              faceColor = colors.rarityTrap,
              shadowColor = Color(0xFF991B1B),
              contentColor = colors.textPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("workbench_scrap_all_traps_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Recycling,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(7.dp))
              Text(
                text = "Tüm Tuzakları Hurdaya Çevir ($trapCount adet • +${Formatters.formatTry(totalScrapValue)})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        items(workbenchItems, key = { it.instanceId }) { wbItem ->
          val catalogItem = catalogById[wbItem.catalogItemId] ?: GameCatalog.starterItems.first()
          VisualWorkbenchProductCard(
            wbItem = wbItem,
            catalogItem = catalogItem,
            onClick = { onInspectWorkbenchItem(wbItem.instanceId) },
            onScrapTrap = if (catalogItem.rarity == RarityTier.TUZAK) {
              { onScrapTrapItem(wbItem.instanceId) }
            } else {
              null
            },
          )
        }
      }

      // Confirmed Phase 1 Choice: Compact Single-Row Icon + Multiplier Strips (No Long Guide Cards!)
      item {
        Column(
          modifier = Modifier.padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("workbench_multiplier_strip"),
          ) {
            items(multipliers, key = { it.id }) { condition ->
              val tint = colors.colorForCondition(condition)
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.navyDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, tint.copy(alpha = 0.75f)),
                modifier = Modifier.testTag("multiplier_card_${condition.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Text(
                    text = condition.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                  )
                  Text(
                    text = Formatters.formatMultiplier(condition.multiplier),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                  )
                }
              }
            }
          }

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("workbench_minigame_strip"),
          ) {
            items(MiniGameType.entries, key = { it.name }) { miniGame ->
              val icon = when (miniGame) {
                MiniGameType.TEMIZLEME -> Icons.Filled.CleaningServices
                MiniGameType.ONARIM -> Icons.Filled.Build
                MiniGameType.ORIJINALLIK -> Icons.Filled.LightMode
                MiniGameType.EKSPERTIZ -> Icons.Filled.Verified
              }
              val badgeTint = when (miniGame) {
                MiniGameType.TEMIZLEME -> colors.ticketCyan
                MiniGameType.ONARIM -> colors.goldPrimary
                MiniGameType.ORIJINALLIK -> colors.uvPurple
                MiniGameType.EKSPERTIZ -> colors.certifiedMint
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.navyDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, badgeTint.copy(alpha = 0.65f)),
                modifier = Modifier.testTag("minigame_card_${miniGame.name}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = miniGame.label,
                    tint = badgeTint,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = miniGame.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CompactCounterBadge(
  icon: ImageVector,
  text: String,
  tint: Color,
) {
  val colors = LocalCargoColors.current
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = colors.navyDeep.copy(alpha = 0.9f),
    border = BorderStroke(1.5.dp, tint.copy(alpha = 0.7f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = text,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textPrimary,
      )
    }
  }
}

@Composable
private fun MiniParcelArtwork(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val ink = Color(0xFF091326)
    val w = size.width
    val h = size.height
    drawRoundRect(
      color = Color(0xFFC89B6E),
      topLeft = Offset(w * 0.08f, h * 0.14f),
      size = Size(w * 0.84f, h * 0.74f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
    )
    drawRoundRect(
      color = Color(0xFF9E6B3B),
      topLeft = Offset(w * 0.08f, h * 0.56f),
      size = Size(w * 0.84f, h * 0.32f),
      cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
    )
    // Yellow kraft tape strip across box
    drawRect(
      color = Color(0xFFFBBF24),
      topLeft = Offset(w * 0.08f, h * 0.38f),
      size = Size(w * 0.84f, h * 0.18f),
    )
    // Mini barcode + red fragile corner dot
    drawRect(color = Color(0xFFF8F4EC), topLeft = Offset(w * 0.16f, h * 0.64f), size = Size(w * 0.28f, h * 0.16f))
    drawCircle(color = Color(0xFFEF4444), radius = w * 0.08f, center = Offset(w * 0.74f, h * 0.72f))
    // Bold comic ink outline
    drawRoundRect(
      color = ink,
      topLeft = Offset(w * 0.08f, h * 0.14f),
      size = Size(w * 0.84f, h * 0.74f),
      cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
      style = Stroke(width = 3.2f),
    )
  }
}

@Composable
private fun VisualUnopenedPalletCard(
  pallet: WonPallet,
  onOpenClick: () -> Unit,
) {
  val colors = LocalCargoColors.current

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("won_pallet_card_${pallet.id}"),
    shape = RoundedCornerShape(18.dp),
    color = colors.navyDeep.copy(alpha = 0.92f),
    border = BorderStroke(2.dp, colors.goldPrimary),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MiniParcelArtwork(modifier = Modifier.size(62.dp))

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = pallet.palletName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "${pallet.itemIds.size} Ürün",
              style = MaterialTheme.typography.labelMedium,
              color = colors.goldBright,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "• ${Formatters.formatWeightKg(pallet.weightKg)}",
              style = MaterialTheme.typography.labelMedium,
              color = colors.kraftLabel,
            )
          }
        }

        if (pallet.paidAmount > 0) {
          Text(
            text = Formatters.formatTry(pallet.paidAmount),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = colors.goldPrimary,
          )
        } else {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.rarityCommon.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, colors.rarityCommon),
          ) {
            Text(
              text = "HEDİYE",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = colors.rarityCommon,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Game3DButton(
        onClick = onOpenClick,
        faceColor = colors.goldPrimary,
        shadowColor = Color(0xFFB45309),
        contentColor = colors.navyAbyss,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("open_pallet_button_${pallet.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.ContentCut,
          contentDescription = null,
          tint = colors.cutterRed,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
          text = "Bandı Kes & Aç (${pallet.itemIds.size} Ürün)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun VisualWorkbenchProductCard(
  wbItem: WorkbenchItem,
  catalogItem: com.example.model.CatalogItem,
  onClick: () -> Unit,
  onScrapTrap: (() -> Unit)? = null,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(catalogItem.rarity)
  val conditionColor = colors.colorForCondition(wbItem.condition)
  val currentValue = Formatters.applyMultiplier(catalogItem.baseValue, wbItem.condition.multiplier)

  Surface(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("workbench_item_${wbItem.instanceId}"),
    shape = RoundedCornerShape(18.dp),
    color = colors.navyDeep.copy(alpha = 0.92f),
    border = BorderStroke(2.dp, rarityColor.copy(alpha = 0.78f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Cartoon Product Artwork inside Rarity Frame
      RarityFrameBox(
        rarity = catalogItem.rarity,
        cornerRadius = 14.dp,
        contentPadding = 6.dp,
        modifier = Modifier.size(72.dp),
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
          Text(
            text = catalogItem.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = Formatters.formatTry(currentValue),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            color = colors.goldBright,
          )
        }

        // Visual Icon Status Badges (horizontally scrollable so they never crowd multiplier/chevron)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WorkbenchIconChip(
              icon = if (wbItem.isCleaned) Icons.Filled.CheckCircle else Icons.Filled.CleaningServices,
              label = if (wbItem.isCleaned) "Temiz" else wbItem.initialDefect.label,
              tint = if (wbItem.isCleaned) colors.rarityCommon else if (wbItem.initialDefect == InitialDefect.HASARLI) colors.rarityTrap else colors.riskAmber,
            )
            if (wbItem.needsRepair) {
              WorkbenchIconChip(
                icon = if (wbItem.isRepaired) Icons.Filled.CheckCircle else Icons.Filled.Build,
                label = if (wbItem.isRepaired) "Tamir" else "Kırık",
                tint = if (wbItem.isRepaired) colors.rarityCommon else colors.rarityTrap,
              )
            }
            WorkbenchIconChip(
              icon = when {
                wbItem.isKnownReplica -> Icons.Filled.WarningAmber
                wbItem.isVerifiedOriginal -> Icons.Filled.Verified
                else -> Icons.Filled.LightMode
              },
              label = when {
                wbItem.isKnownReplica -> "Replika"
                wbItem.isVerifiedOriginal -> "Orijinal"
                else -> "UV"
              },
              tint = when {
                wbItem.isKnownReplica -> colors.rarityTrap
                wbItem.isVerifiedOriginal -> colors.certifiedMint
                else -> colors.uvPurple
              },
            )
          }
          if (onScrapTrap != null) {
            Surface(
              onClick = onScrapTrap,
              shape = RoundedCornerShape(8.dp),
              color = colors.rarityTrap.copy(alpha = 0.25f),
              border = BorderStroke(1.2.dp, colors.rarityTrap),
              modifier = Modifier.testTag("scrap_trap_${wbItem.instanceId}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Recycling,
                  contentDescription = "Hurdaya ayır",
                  tint = colors.goldBright,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "+₺${UpgradeRules.TRAP_SCRAP_VALUE}",
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.goldBright,
                )
              }
            }
          } else {
            Surface(
              shape = RoundedCornerShape(7.dp),
              color = conditionColor.copy(alpha = 0.2f),
            ) {
              Text(
                text = Formatters.formatMultiplier(wbItem.condition.multiplier),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
                color = conditionColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            Icon(
              imageVector = Icons.Filled.ChevronRight,
              contentDescription = "İncele",
              tint = colors.goldPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WorkbenchIconChip(
  icon: ImageVector,
  label: String,
  tint: Color,
) {
  Surface(
    shape = RoundedCornerShape(7.dp),
    color = tint.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(12.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = tint,
      )
    }
  }
}
