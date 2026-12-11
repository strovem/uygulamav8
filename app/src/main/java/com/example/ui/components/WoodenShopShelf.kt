package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.ShopNegotiationEngine
import com.example.model.CatalogItem
import com.example.model.ShelfListingMode
import com.example.model.ShopShelfItem
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlin.math.roundToInt

/**
 * 3-tier stylized wooden shop display cabinet with product vector illustrations,
 * rarity frames, and hanging yellow price tags along each wooden shelf plank.
 */
@Composable
fun WoodenShopShelfShowcase(
  shelfItems: List<ShopShelfItem>,
  catalogById: Map<String, CatalogItem>,
  selectedInstanceId: String?,
  previewPricePercentById: Map<String, Int>,
  onSelectItem: (ShopShelfItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val slotsPerTier = maxOf(3, (shelfItems.size + 2) / 3)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF24150C),
    border = BorderStroke(3.dp, colors.outlineInk),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      // Back wooden cabinet paneling + side wooden frames + overhead spotlight glow
      Canvas(modifier = Modifier.matchParentSize()) {
        // Warm recessed wooden back panel gradient
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(
              Color(0xFF2D1B10),
              Color(0xFF3E2616),
              Color(0xFF26160C),
            ),
          ),
        )

        // Subtle vertical wood slats on back wall
        val slatCount = 7
        val slatWidth = size.width / slatCount
        for (i in 1 until slatCount) {
          drawLine(
            color = Color(0xFF180D06).copy(alpha = 0.55f),
            start = Offset(i * slatWidth, 0f),
            end = Offset(i * slatWidth, size.height),
            strokeWidth = 2f,
          )
        }

        // Overhead warm golden shop showcase glow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFFFBBF24).copy(alpha = 0.24f),
              Color(0xFFC89B6E).copy(alpha = 0.08f),
              Color.Transparent,
            ),
            center = Offset(size.width / 2f, 0f),
            radius = size.width * 0.72f,
          ),
          radius = size.width * 0.72f,
          center = Offset(size.width / 2f, 0f),
        )

        // Left & Right thick wooden cabinet upright posts
        val postW = 10.dp.toPx()
        drawRect(
          brush = Brush.horizontalGradient(listOf(Color(0xFF6B4223), Color(0xFF9E6B3B))),
          topLeft = Offset(0f, 0f),
          size = Size(postW, size.height),
        )
        drawRect(
          brush = Brush.horizontalGradient(listOf(Color(0xFF9E6B3B), Color(0xFF6B4223))),
          topLeft = Offset(size.width - postW, 0f),
          size = Size(postW, size.height),
        )
        drawLine(
          color = Color(0xFF091326),
          start = Offset(postW, 0f),
          end = Offset(postW, size.height),
          strokeWidth = 2.5f,
        )
        drawLine(
          color = Color(0xFF091326),
          start = Offset(size.width - postW, 0f),
          end = Offset(size.width - postW, size.height),
          strokeWidth = 2.5f,
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        for (tier in 0 until 3) {
          val startIdx = tier * slotsPerTier
          val tierEntries = List(slotsPerTier) { slotOffset ->
            shelfItems.getOrNull(startIdx + slotOffset)
          }

          WoodenShelfTierRow(
            tierIndex = tier,
            entries = tierEntries,
            catalogById = catalogById,
            selectedInstanceId = selectedInstanceId,
            previewPricePercentById = previewPricePercentById,
            onSelectItem = onSelectItem,
          )
        }
      }

      if (shelfItems.isEmpty()) {
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(Color(0xFF091326).copy(alpha = 0.36f)),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.navySurface.copy(alpha = 0.94f),
            border = BorderStroke(2.dp, colors.kraftTape),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Inventory2,
                contentDescription = null,
                tint = colors.goldPrimary,
                modifier = Modifier.size(22.dp),
              )
              Text(
                text = "Raflar boş • Tezgâhtan ürün koy",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WoodenShelfTierRow(
  tierIndex: Int,
  entries: List<ShopShelfItem?>,
  catalogById: Map<String, CatalogItem>,
  selectedInstanceId: String?,
  previewPricePercentById: Map<String, Int>,
  onSelectItem: (ShopShelfItem) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    // Products resting directly above the wooden plank
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
      items(entries.size, key = { idx -> entries[idx]?.instanceId ?: "empty_${tierIndex}_$idx" }) { idx ->
        val shelfItem = entries[idx]
        if (shelfItem != null) {
          val catalog = catalogById[shelfItem.catalogItemId] ?: GameCatalog.starterItems.first()
          val activePercent = previewPricePercentById[shelfItem.instanceId] ?: shelfItem.pricePercent
          val livePrice = ((shelfItem.marketValue * activePercent) / 100.0).toInt().coerceAtLeast(10)
          ShelfSlotOccupied(
            shelfItem = shelfItem,
            catalogItem = catalog,
            displayPrice = livePrice,
            isSelected = shelfItem.instanceId == selectedInstanceId,
            onClick = { onSelectItem(shelfItem) },
          )
        } else {
          ShelfSlotEmpty()
        }
      }
    }

    // Thick cartoon wooden shelf plank directly under the items
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(18.dp),
    ) {
      // Top bevel (warm kraft highlight)
      drawRect(
        color = Color(0xFFC89B6E),
        topLeft = Offset(0f, 0f),
        size = Size(size.width, size.height * 0.36f),
      )
      // Front plank face
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFF9E6B3B), Color(0xFF774A22)),
          startY = size.height * 0.36f,
          endY = size.height * 0.85f,
        ),
        topLeft = Offset(0f, size.height * 0.36f),
        size = Size(size.width, size.height * 0.49f),
      )
      // Underside drop shadow
      drawRect(
        color = Color(0xFF091326).copy(alpha = 0.55f),
        topLeft = Offset(0f, size.height * 0.85f),
        size = Size(size.width, size.height * 0.15f),
      )
      // Crisp comic ink borders
      drawLine(
        color = Color(0xFF091326),
        start = Offset(0f, 0f),
        end = Offset(size.width, 0f),
        strokeWidth = 2.5f,
      )
      drawLine(
        color = Color(0xFF091326),
        start = Offset(0f, size.height * 0.85f),
        end = Offset(size.width, size.height * 0.85f),
        strokeWidth = 2.5f,
      )
    }
  }
}

@Composable
private fun ShelfSlotOccupied(
  shelfItem: ShopShelfItem,
  catalogItem: CatalogItem,
  displayPrice: Int,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val modeColor = when (shelfItem.listingMode) {
    ShelfListingMode.CERTIFIED_ORIGINAL -> colors.certifiedMint
    ShelfListingMode.LABELED_REPLICA -> colors.kraftTape
    ShelfListingMode.RISKY_AS_ORIGINAL -> colors.rarityTrap
    ShelfListingMode.STANDARD -> colors.goldPrimary
  }

  Column(
    modifier = Modifier
      .width(96.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(
        if (isSelected) colors.goldPrimary.copy(alpha = 0.16f) else Color.Transparent,
      )
      .clickable(onClick = onClick)
      .padding(top = 4.dp, bottom = 2.dp, start = 4.dp, end = 4.dp)
      .testTag("shelf_item_${shelfItem.instanceId}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier = Modifier.size(74.dp),
      contentAlignment = Alignment.Center,
    ) {
      RarityFrameBox(
        rarity = catalogItem.rarity,
        cornerRadius = 14.dp,
        contentPadding = 6.dp,
        modifier = Modifier.fillMaxSize(),
      ) {
        ProductIllustration(
          catalogItemId = catalogItem.id,
          category = catalogItem.category,
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Selection golden ring highlight
      if (isSelected) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          shape = RoundedCornerShape(14.dp),
          color = Color.Transparent,
          border = BorderStroke(2.5.dp, colors.goldBright),
        ) {}
      }

      // Compact status badge icon (top-right corner)
      Surface(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(3.dp)
          .size(20.dp),
        shape = CircleShape,
        color = colors.navyAbyss.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, modeColor),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = when (shelfItem.listingMode) {
              ShelfListingMode.CERTIFIED_ORIGINAL -> Icons.Filled.Verified
              ShelfListingMode.RISKY_AS_ORIGINAL -> Icons.Filled.WarningAmber
              else -> Icons.Filled.LocalOffer
            },
            contentDescription = shelfItem.listingMode.badgeLabel,
            tint = modeColor,
            modifier = Modifier.size(12.dp),
          )
        }
      }
    }

    // Yellow cartoon hanging price tag
    YellowPriceTag(
      priceText = Formatters.formatTry(displayPrice),
      highlighted = isSelected,
    )
  }
}

@Composable
private fun ShelfSlotEmpty() {
  Column(
    modifier = Modifier
      .width(96.dp)
      .padding(top = 4.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Canvas(modifier = Modifier.size(74.dp)) {
      drawRoundRect(
        color = Color(0xFFC89B6E).copy(alpha = 0.22f),
        topLeft = Offset(3f, 3f),
        size = Size(size.width - 6f, size.height - 6f),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(
          width = 2f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        ),
      )
    }
    Spacer(modifier = Modifier.height(22.dp))
  }
}

/**
 * Stylized bright yellow shop price sticker with bold dark outline and pin hole.
 */
@Composable
fun YellowPriceTag(
  priceText: String,
  highlighted: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = if (highlighted) Color(0xFFFDE047) else colors.goldPrimary,
    border = BorderStroke(
      width = if (highlighted) 2.dp else 1.5.dp,
      color = colors.outlineInk,
    ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(4.dp)
          .clip(CircleShape)
          .background(colors.outlineInk),
      )
      Text(
        text = priceText,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        color = colors.outlineInk,
        maxLines = 1,
      )
    }
  }
}

/**
 * Pinned pricing bar anchored right below the 3-tier wooden shelf for the selected product.
 * Allows adjusting price between 80% and 140% of market value with immediate tag preview.
 */
@Composable
fun PinnedShelfPriceBar(
  shelfItem: ShopShelfItem,
  catalogItem: CatalogItem,
  onPreviewPercentChange: (Int) -> Unit,
  onCommitPricePercent: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val modeColor = when (shelfItem.listingMode) {
    ShelfListingMode.CERTIFIED_ORIGINAL -> colors.certifiedMint
    ShelfListingMode.LABELED_REPLICA -> colors.kraftTape
    ShelfListingMode.RISKY_AS_ORIGINAL -> colors.rarityTrap
    ShelfListingMode.STANDARD -> colors.goldPrimary
  }

  var sliderValue by remember(shelfItem.instanceId, shelfItem.pricePercent) {
    mutableFloatStateOf(shelfItem.pricePercent.toFloat())
  }
  val activePercent = sliderValue.roundToInt().coerceIn(
    ShopNegotiationEngine.MIN_PRICE_PERCENT,
    ShopNegotiationEngine.MAX_PRICE_PERCENT,
  )
  val previewAskingPrice = ((shelfItem.marketValue * activePercent) / 100.0).toInt().coerceAtLeast(10)
  val priceTierLabel = when {
    activePercent <= 95 -> "Hızlı Satış"
    activePercent <= 115 -> "Dengeli"
    else -> "Yüksek Kâr"
  }
  val priceTierColor = when {
    activePercent <= 95 -> colors.rarityCommon
    activePercent <= 115 -> colors.goldBright
    else -> colors.riskAmber
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("pinned_shelf_price_bar"),
    shape = RoundedCornerShape(18.dp),
    color = colors.navySurface,
    border = BorderStroke(2.dp, colors.goldPrimary.copy(alpha = 0.85f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RarityFrameBox(
          rarity = catalogItem.rarity,
          cornerRadius = 12.dp,
          contentPadding = 4.dp,
          modifier = Modifier.size(54.dp),
        ) {
          ProductIllustration(
            catalogItemId = catalogItem.id,
            category = catalogItem.category,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = catalogItem.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = modeColor.copy(alpha = 0.18f),
              border = BorderStroke(1.dp, modeColor),
            ) {
              Text(
                text = shelfItem.listingMode.badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = modeColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
              )
            }
            Text(
              text = Formatters.formatMultiplier(shelfItem.condition.multiplier),
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall,
              color = colors.kraftLabel,
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          YellowPriceTag(
            priceText = Formatters.formatTry(previewAskingPrice),
            highlighted = true,
          )
          Spacer(Modifier.height(2.dp))
          Text(
            text = "Piyasa ${Formatters.formatTry(shelfItem.marketValue)}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
          )
        }
      }

      // Slider + compact 80%–140% range indicators
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Etiket Fiyatı",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = priceTierColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, priceTierColor.copy(alpha = 0.7f)),
          ) {
            Text(
              text = "%$activePercent • $priceTierLabel",
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.labelSmall,
              color = priceTierColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }

        Slider(
          value = sliderValue,
          onValueChange = { raw ->
            val rounded = raw.roundToInt()
            sliderValue = rounded.toFloat()
            onPreviewPercentChange(rounded)
          },
          onValueChangeFinished = { onCommitPricePercent(activePercent) },
          valueRange = ShopNegotiationEngine.MIN_PRICE_PERCENT.toFloat()..
            ShopNegotiationEngine.MAX_PRICE_PERCENT.toFloat(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("shelf_price_slider_${shelfItem.instanceId}"),
          colors = SliderDefaults.colors(
            thumbColor = priceTierColor,
            activeTrackColor = priceTierColor,
            inactiveTrackColor = colors.navyElevated,
          ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("%80", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
          Text("%100", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
          Text("%140", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
        }
      }
    }
  }
}
