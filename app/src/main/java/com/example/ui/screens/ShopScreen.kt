package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.model.CatalogItem
import com.example.model.ConditionMultiplier
import com.example.model.ItemCategory
import com.example.model.RarityTier
import com.example.model.ShopShelfItem
import com.example.model.ShopSubTab
import com.example.ui.Formatters
import com.example.ui.components.Game3DButton
import com.example.ui.components.KraftCardContainer
import com.example.ui.components.PinnedShelfPriceBar
import com.example.ui.components.ProductIllustration
import com.example.ui.components.RarityFrameBox
import com.example.ui.components.WoodenShopShelfShowcase
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
  shelfItems: List<ShopShelfItem>,
  maxShelfCapacity: Int,
  dailySalesRevenue: Int,
  selectedSubTab: ShopSubTab,
  items: List<CatalogItem>,
  totalItemCount: Int,
  selectedCategory: ItemCategory?,
  selectedRarity: RarityTier?,
  selectedItem: CatalogItem?,
  multipliers: List<ConditionMultiplier>,
  onUpdateShelfPricePercent: (String, Int) -> Unit,
  onOpenShop: () -> Unit,
  onEndDay: () -> Unit,
  onSelectSubTab: (ShopSubTab) -> Unit,
  onSelectCategory: (ItemCategory?) -> Unit,
  onSelectRarity: (RarityTier?) -> Unit,
  onInspectItem: (CatalogItem) -> Unit,
  onDismissSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val catalogById = remember { GameCatalog.starterItems.associateBy { it.id } }

  var selectedShelfId by remember { mutableStateOf<String?>(null) }
  val activeSelectedShelf = remember(shelfItems, selectedShelfId) {
    shelfItems.firstOrNull { it.instanceId == selectedShelfId } ?: shelfItems.firstOrNull()
  }
  val previewPercentById = remember { mutableStateMapOf<String, Int>() }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Top 2 Sub-tabs: Raflarım & Katalog
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ShopSubTabButton(
          label = "${ShopSubTab.RAFLARIM.label} (${shelfItems.size}/$maxShelfCapacity)",
          icon = Icons.Filled.Storefront,
          selected = selectedSubTab == ShopSubTab.RAFLARIM,
          onClick = { onSelectSubTab(ShopSubTab.RAFLARIM) },
          modifier = Modifier
            .weight(1f)
            .testTag("shop_subtab_raflarim"),
        )
        ShopSubTabButton(
          label = "${ShopSubTab.KATALOG.label} ($totalItemCount)",
          icon = Icons.Filled.MenuBook,
          selected = selectedSubTab == ShopSubTab.KATALOG,
          onClick = { onSelectSubTab(ShopSubTab.KATALOG) },
          modifier = Modifier
            .weight(1f)
            .testTag("shop_subtab_katalog"),
        )
      }
    }

    if (selectedSubTab == ShopSubTab.RAFLARIM) {
      // Compact Shop Counter Header + Tactile 3D Actions
      item {
        val totalAskingValue = shelfItems.sumOf { item ->
          val pct = previewPercentById[item.instanceId] ?: item.pricePercent
          ((item.marketValue * pct) / 100.0).toInt().coerceAtLeast(10)
        }
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
          shape = RoundedCornerShape(16.dp),
          color = colors.navySurface,
          border = BorderStroke(2.dp, colors.outlineInk),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = colors.kraftDark,
                  border = BorderStroke(1.5.dp, colors.kraftTape),
                ) {
                  Text(
                    text = "Raf ${shelfItems.size}/$maxShelfCapacity",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.kraftLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
                if (dailySalesRevenue > 0) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.rarityCommon.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.rarityCommon),
                  ) {
                    Text(
                      text = "+${Formatters.formatTry(dailySalesRevenue)}",
                      fontFamily = JetBrainsMonoFamily,
                      fontWeight = FontWeight.Bold,
                      style = MaterialTheme.typography.labelMedium,
                      color = colors.rarityCommon,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                  }
                }
              }

              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "Vitrin Değeri",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textMuted,
                )
                Text(
                  text = Formatters.formatTry(totalAskingValue),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.ExtraBold,
                  style = MaterialTheme.typography.titleMedium,
                  color = colors.goldBright,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Game3DButton(
                onClick = onOpenShop,
                enabled = shelfItems.isNotEmpty(),
                faceColor = colors.goldPrimary,
                shadowColor = Color(0xFFB45309),
                contentColor = colors.outlineInk,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(1.35f)
                  .testTag("open_shop_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Storefront,
                  contentDescription = null,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                  text = "Dükkânı Aç",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.ExtraBold,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Game3DButton(
                onClick = onEndDay,
                faceColor = colors.navyElevated,
                shadowColor = colors.outlineInk,
                contentColor = colors.kraftLabel,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("end_day_report_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.NightsStay,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = "Günü Bitir",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // 3-Tier Wooden Shop Shelf Showcase
      item {
        WoodenShopShelfShowcase(
          shelfItems = shelfItems,
          catalogById = catalogById,
          selectedInstanceId = activeSelectedShelf?.instanceId,
          previewPricePercentById = previewPercentById,
          onSelectItem = { tapped -> selectedShelfId = tapped.instanceId },
          modifier = Modifier.padding(horizontal = 14.dp),
        )
      }

      // Pinned Pricing Bar directly below the wooden shelf for the selected item
      if (activeSelectedShelf != null) {
        item(key = "pinned_price_${activeSelectedShelf.instanceId}") {
          val catalog = catalogById[activeSelectedShelf.catalogItemId] ?: GameCatalog.starterItems.first()
          PinnedShelfPriceBar(
            shelfItem = activeSelectedShelf,
            catalogItem = catalog,
            onPreviewPercentChange = { pct ->
              previewPercentById[activeSelectedShelf.instanceId] = pct
            },
            onCommitPricePercent = { pct ->
              previewPercentById[activeSelectedShelf.instanceId] = pct
              onUpdateShelfPricePercent(activeSelectedShelf.instanceId, pct)
            },
            modifier = Modifier.padding(horizontal = 14.dp),
          )
        }
      }
    } else {
      // Katalog Sub-tab
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = selectedCategory == null,
              onClick = { onSelectCategory(null) },
              modifier = Modifier.testTag("category_chip_all"),
              label = { Text("Tümü ($totalItemCount)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.goldPrimary,
                selectedLabelColor = colors.navyAbyss,
                containerColor = colors.navySurface,
                labelColor = colors.textSecondary,
              ),
            )
          }
          items(ItemCategory.entries, key = { it.name }) { category ->
            FilterChip(
              selected = selectedCategory == category,
              onClick = { onSelectCategory(category) },
              modifier = Modifier.testTag("category_chip_${category.name}"),
              label = { Text(category.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.goldPrimary,
                selectedLabelColor = colors.navyAbyss,
                containerColor = colors.navySurface,
                labelColor = colors.textSecondary,
              ),
            )
          }
        }
      }

      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = selectedRarity == null,
              onClick = { onSelectRarity(null) },
              modifier = Modifier.testTag("rarity_chip_all"),
              label = { Text("Tüm Nadirlikler") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.kraftTape,
                selectedLabelColor = colors.navyAbyss,
                containerColor = colors.navyDeep,
                labelColor = colors.textSecondary,
              ),
            )
          }
          items(RarityTier.entries, key = { it.name }) { rarity ->
            val rarityColor = colors.colorForRarity(rarity)
            FilterChip(
              selected = selectedRarity == rarity,
              onClick = { onSelectRarity(rarity) },
              modifier = Modifier.testTag("rarity_chip_${rarity.name}"),
              label = { Text(rarity.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = rarityColor,
                selectedLabelColor = colors.navyAbyss,
                containerColor = colors.navyDeep,
                labelColor = rarityColor,
              ),
            )
          }
        }
      }

      if (items.isEmpty()) {
        item {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp),
            shape = RoundedCornerShape(16.dp),
            color = colors.navySurface,
            border = BorderStroke(1.5.dp, colors.navyOutline),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Bu filtrede ürün yok",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
              )
            }
          }
        }
      } else {
        items(items, key = { it.id }) { item ->
          CatalogItemCard(
            item = item,
            onClick = { onInspectItem(item) },
            modifier = Modifier.padding(horizontal = 14.dp),
          )
        }
      }
    }
  }

  if (selectedItem != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onDismissSheet,
      sheetState = sheetState,
      containerColor = colors.navySurface,
      contentColor = colors.textPrimary,
    ) {
      ItemDetailSheetContent(
        item = selectedItem,
        multipliers = multipliers,
      )
    }
  }
}

@Composable
private fun ShopSubTabButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    onClick = onClick,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(12.dp),
    color = if (selected) colors.goldPrimary else colors.navySurface,
    border = BorderStroke(
      2.dp,
      if (selected) colors.outlineInk else colors.navyOutline,
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) colors.outlineInk else colors.textSecondary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) colors.outlineInk else colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CatalogItemCard(
  item: CatalogItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(item.rarity)

  KraftCardContainer(
    modifier = modifier.testTag("catalog_item_${item.id}"),
    onClick = onClick,
    accentColor = rarityColor,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      RarityFrameBox(
        rarity = item.rarity,
        cornerRadius = 14.dp,
        contentPadding = 6.dp,
        modifier = Modifier.size(66.dp),
      ) {
        ProductIllustration(
          catalogItemId = item.id,
          category = item.category,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = Formatters.formatTry(item.baseValue),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium,
            color = colors.goldBright,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = rarityColor.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, rarityColor),
          ) {
            Text(
              text = item.rarity.label,
              style = MaterialTheme.typography.labelSmall,
              color = rarityColor,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = colors.navySurface.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, colors.riskAmber.copy(alpha = 0.55f)),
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
                text = "%${item.fakeRiskPercent}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = colors.riskAmber,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = colors.navySurface.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, colors.navyOutline),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Build,
                contentDescription = null,
                tint = colors.goldBright,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = item.requiredMiniGame.label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ItemDetailSheetContent(
  item: CatalogItem,
  multipliers: List<ConditionMultiplier>,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(item.rarity)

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
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      RarityFrameBox(
        rarity = item.rarity,
        cornerRadius = 16.dp,
        contentPadding = 6.dp,
        modifier = Modifier.size(72.dp),
      ) {
        ProductIllustration(
          catalogItemId = item.id,
          category = item.category,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "${item.category.label} • ${item.rarity.label}",
          style = MaterialTheme.typography.labelMedium,
          color = rarityColor,
        )
        Text(
          text = item.name,
          style = MaterialTheme.typography.titleLarge,
          color = colors.textPrimary,
        )
        Text(
          text = Formatters.formatTry(item.baseValue),
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleLarge,
          color = colors.goldPrimary,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(10.dp),
        color = colors.navyElevated,
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text("Sahte Riski", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
          Text(
            text = "%${item.fakeRiskPercent}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = colors.riskAmber,
          )
        }
      }
      Surface(
        modifier = Modifier.weight(1.4f),
        shape = RoundedCornerShape(10.dp),
        color = colors.navyElevated,
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Text("Mini Oyun", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
          Text(
            text = item.requiredMiniGame.label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.goldBright,
          )
        }
      }
    }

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
          text = "Kondisyon Değerleri",
          style = MaterialTheme.typography.titleSmall,
          color = colors.kraftLabel,
        )
        multipliers.forEach { condition ->
          val calculated = Formatters.applyMultiplier(item.baseValue, condition.multiplier)
          val conditionColor = colors.colorForCondition(condition)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${condition.label} (${Formatters.formatMultiplier(condition.multiplier)})",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.textSecondary,
            )
            Text(
              text = Formatters.formatTry(calculated),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.bodyMedium,
              color = conditionColor,
            )
          }
        }
      }
    }
  }
}
