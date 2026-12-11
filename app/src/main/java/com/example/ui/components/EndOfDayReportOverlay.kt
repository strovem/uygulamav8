package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DailyFinanceSummary
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import java.util.Locale

@Composable
fun EndOfDayReportOverlay(
  summary: DailyFinanceSummary,
  onStartNewDay: () -> Unit,
) {
  // Consume system back so player explicitly confirms moving into the new day
  BackHandler(enabled = true) {}

  val colors = LocalCargoColors.current
  val netColor = if (summary.netProfit >= 0) colors.rarityCommon else colors.rarityTrap
  val netPrefix = if (summary.netProfit >= 0) "+" else "-"
  val absNet = kotlin.math.abs(summary.netProfit)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.navyAbyss.copy(alpha = 0.90f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      )
      .safeDrawingPadding()
      .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxWidth()
        .testTag("end_of_day_report_modal"),
      shape = RoundedCornerShape(22.dp),
      color = colors.navySurface,
      border = BorderStroke(1.5.dp, colors.goldPrimary.copy(alpha = 0.8f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = colors.goldPrimary.copy(alpha = 0.2f),
            border = BorderStroke(1.5.dp, colors.goldPrimary),
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Assessment,
                contentDescription = null,
                tint = colors.goldBright,
                modifier = Modifier.size(26.dp),
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "GÜN ${summary.day} KAPANIŞI",
              style = MaterialTheme.typography.labelSmall,
              color = colors.goldPrimary,
            )
            Text(
              text = "Gün Sonu Raporu",
              style = MaterialTheme.typography.headlineSmall,
              color = colors.textPrimary,
            )
          }
        }

        // Financial Ledger Card
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = colors.kraftDark,
          border = BorderStroke(1.dp, colors.kraftBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LedgerRow(
              label = "Toplam Satış (${summary.itemsSoldCount} ürün)",
              value = "+${Formatters.formatTry(summary.totalSales)}",
              valueColor = colors.rarityCommon,
              testTag = "report_total_sales",
            )
            LedgerRow(
              label = "Palet Maliyeti",
              value = "-${Formatters.formatTry(summary.palletCost)}",
              valueColor = if (summary.palletCost > 0) colors.riskAmber else colors.textSecondary,
              testTag = "report_pallet_cost",
            )
            LedgerRow(
              label = "Günlük Kira",
              value = "-${Formatters.formatTry(summary.dailyRent)}",
              valueColor = colors.riskAmber,
              testTag = "report_daily_rent",
            )
            if (summary.fraudFines > 0) {
              LedgerRow(
                label = "Sahte Ürün Cezası (${summary.fraudCatchCount})",
                value = "-${Formatters.formatTry(summary.fraudFines)}",
                valueColor = colors.rarityTrap,
                testTag = "report_fraud_fines",
              )
            }

            HorizontalDivider(color = colors.kraftBorder)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Net Kâr",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
              )
              Text(
                text = "$netPrefix${Formatters.formatTry(absNet)}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall,
                color = netColor,
                modifier = Modifier.testTag("report_net_profit"),
              )
            }
          }
        }

        // Cash after rent + Reputation summary
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = colors.navyElevated,
            border = BorderStroke(1.dp, colors.navyOutline),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "Kira Sonrası Kasa",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
              )
              Text(
                text = Formatters.formatTry(summary.cashAfterRent),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = colors.goldBright,
              )
            }
          }

          Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = colors.navyElevated,
            border = BorderStroke(1.dp, colors.navyOutline),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "Günlük İtibar",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
              )
              val repText = when {
                summary.reputationDelta > 0.001 ->
                  String.format(Locale.US, "+%.1f ★", summary.reputationDelta)
                summary.reputationDelta < -0.001 ->
                  String.format(Locale.US, "%.1f ★", summary.reputationDelta)
                else -> "Sabit (0.0 ★)"
              }
              val repColor = when {
                summary.reputationDelta > 0.001 -> colors.rarityCommon
                summary.reputationDelta < -0.001 -> colors.rarityTrap
                else -> colors.textSecondary
              }
              Text(
                text = repText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = repColor,
              )
            }
          }
        }

        Text(
          text = "Yeni günde 3 yeni ihale paleti depoya inecek ve Gümrük Biletlerin yenilenecek.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )

        val playClickSound = LocalArcadeClickSound.current
        Button(
          onClick = {
            playClickSound()
            onStartNewDay()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("start_new_day_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = colors.goldPrimary,
            contentColor = colors.navyAbyss,
          ),
        ) {
          Icon(
            imageVector = Icons.Filled.WbSunny,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(Modifier.width(7.dp))
          Text(
            text = "Yeni Güne Başla (Gün ${summary.day + 1})",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun LedgerRow(
  label: String,
  value: String,
  valueColor: Color,
  testTag: String,
) {
  val colors = LocalCargoColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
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
      style = MaterialTheme.typography.titleSmall,
      color = valueColor,
      modifier = Modifier.testTag(testTag),
    )
  }
}
