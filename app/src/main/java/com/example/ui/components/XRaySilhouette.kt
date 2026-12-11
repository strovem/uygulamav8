package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CoffeeMaker
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogItem
import com.example.model.ItemCategory
import com.example.ui.theme.LocalCargoColors

fun silhouetteIconForCategory(category: ItemCategory): ImageVector = when (category) {
  ItemCategory.ELEKTRONIK -> Icons.Filled.Headphones
  ItemCategory.MODA_AKSESUAR -> Icons.Filled.ShoppingBag
  ItemCategory.EV_YASAM -> Icons.Filled.CoffeeMaker
  ItemCategory.KOLEKSIYON_HOBI -> Icons.Filled.PhotoCamera
  ItemCategory.GUMRUK_LUKS -> Icons.Filled.Diamond
}

@Composable
fun XRayPreviewPanel(
  previewItem: CatalogItem,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(previewItem.rarity)
  val silhouetteIcon = silhouetteIconForCategory(previewItem.category)

  val infiniteTransition = rememberInfiniteTransition(label = "xray_scan")
  val scanProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "xray_scan_line",
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("xray_preview_panel"),
    shape = RoundedCornerShape(14.dp),
    color = colors.navyAbyss,
    border = BorderStroke(1.5.dp, rarityColor.copy(alpha = 0.85f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.radialGradient(
              listOf(
                rarityColor.copy(alpha = 0.32f),
                colors.navyDeep,
              ),
            ),
          ),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val gridStep = size.width / 4f
          for (i in 1..3) {
            drawLine(
              color = colors.ticketCyan.copy(alpha = 0.14f),
              start = Offset(gridStep * i, 0f),
              end = Offset(gridStep * i, size.height),
              strokeWidth = 1f,
            )
            drawLine(
              color = colors.ticketCyan.copy(alpha = 0.14f),
              start = Offset(0f, gridStep * i),
              end = Offset(size.width, gridStep * i),
              strokeWidth = 1f,
            )
          }
          val scanY = size.height * scanProgress
          drawLine(
            color = rarityColor.copy(alpha = 0.85f),
            start = Offset(0f, scanY),
            end = Offset(size.width, scanY),
            strokeWidth = 2.5f,
          )
        }

        // Glow outline silhouette + dark core silhouette for unmistakable X-Ray feel
        Icon(
          imageVector = silhouetteIcon,
          contentDescription = "X-Ray ürün silueti",
          tint = rarityColor.copy(alpha = 0.65f),
          modifier = Modifier.size(40.dp),
        )
        Icon(
          imageVector = silhouetteIcon,
          contentDescription = null,
          tint = Color(0xFF040A17),
          modifier = Modifier.size(34.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = rarityColor.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, rarityColor),
          ) {
            Text(
              text = "X-RAY • ${previewItem.rarity.label.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = rarityColor,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "${previewItem.category.label} Silueti Tespit Edildi",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
        )
        Text(
          text = "Bu paletten çıkacak ürünlerden biri ${previewItem.rarity.label} nadirlikte.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }
    }
  }
}
