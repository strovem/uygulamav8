package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UpgradeRules
import com.example.model.FtueStep
import com.example.model.ROUTE_SHOP
import com.example.model.ROUTE_WORKBENCH
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

@Composable
fun FtueCoachmarkBanner(
  ftueStep: FtueStep,
  currentRoute: String,
  onNavigateToStepTarget: (String) -> Unit,
  onSkipFtue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current

  AnimatedVisibility(visible = ftueStep != FtueStep.COMPLETED) {
    Surface(
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 6.dp)
        .testTag("ftue_coachmark_banner"),
      shape = RoundedCornerShape(16.dp),
      color = colors.navyElevated,
      border = BorderStroke(1.5.dp, colors.goldPrimary),
      shadowElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = colors.goldBright,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = ftueStep.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = colors.goldBright,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              modifier = Modifier.testTag("ftue_step_title"),
            )
          }

          val playClickSound = LocalArcadeClickSound.current
          TextButton(
            onClick = {
              playClickSound()
              onSkipFtue()
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            modifier = Modifier
              .height(32.dp)
              .testTag("ftue_skip_button"),
          ) {
            Text(
              text = "Atla",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textMuted,
            )
          }
        }

        Text(
          text = ftueStep.body,
          style = MaterialTheme.typography.bodySmall,
          color = colors.textPrimary,
          maxLines = 2,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // 3-step indicator dots
          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (step in 1..3) {
              val isDoneOrActive = step <= ftueStep.stepNumber
              Box(
                modifier = Modifier
                  .size(width = if (step == ftueStep.stepNumber) 20.dp else 9.dp, height = 5.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(if (isDoneOrActive) colors.goldPrimary else colors.navyOutline),
              )
            }
          }

          if (currentRoute != ftueStep.targetRoute) {
            val destLabel = when (ftueStep.targetRoute) {
              ROUTE_WORKBENCH -> "Tezgâh'a Git"
              ROUTE_SHOP -> "Dükkân'a Git"
              else -> "Git"
            }
            val playNavClick = LocalArcadeClickSound.current
            Button(
              onClick = {
                playNavClick()
                onNavigateToStepTarget(ftueStep.targetRoute)
              },
              modifier = Modifier
                .height(34.dp)
                .testTag("ftue_goto_target_button"),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = colors.goldPrimary,
                contentColor = colors.navyAbyss,
              ),
            ) {
              Text(
                text = destLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
              Spacer(Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun BankruptcyRescueBanner(
  visible: Boolean,
  onCollectScrap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current

  AnimatedVisibility(visible = visible) {
    Surface(
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 4.dp)
        .testTag("bankruptcy_rescue_banner"),
      shape = RoundedCornerShape(14.dp),
      color = colors.rarityTrap.copy(alpha = 0.18f),
      border = BorderStroke(1.5.dp, colors.rarityTrap),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.WarningAmber,
          contentDescription = null,
          tint = colors.rarityTrap,
          modifier = Modifier.size(20.dp),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Text(
            text = "İFLAS KORUMASI",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.rarityTrap,
          )
          Text(
            text = "Sermaye kritik! Hurda topla.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
          )
        }

        val playScrapClick = LocalArcadeClickSound.current
        Button(
          onClick = {
            playScrapClick()
            onCollectScrap()
          },
          modifier = Modifier
            .height(44.dp)
            .testTag("scrap_rescue_button"),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = colors.goldPrimary,
            contentColor = colors.navyAbyss,
          ),
        ) {
          Icon(
            imageVector = Icons.Filled.Recycling,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = "Hurda (+${Formatters.formatTry(UpgradeRules.SCRAP_RESCUE_REWARD)})",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
          )
        }
      }
    }
  }
}
