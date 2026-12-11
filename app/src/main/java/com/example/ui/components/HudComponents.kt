package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameState
import com.example.model.ROUTE_SHOP
import com.example.model.ROUTE_UPGRADES
import com.example.model.ROUTE_WAREHOUSE
import com.example.model.ROUTE_WORKBENCH
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors

data class BottomTabItem(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

val bottomTabs = listOf(
  BottomTabItem(
    route = ROUTE_WAREHOUSE,
    labelRes = R.string.nav_warehouse,
    selectedIcon = Icons.Filled.Inventory2,
    unselectedIcon = Icons.Outlined.Inventory2,
    testTag = "tab_warehouse",
  ),
  BottomTabItem(
    route = ROUTE_WORKBENCH,
    labelRes = R.string.nav_workbench,
    selectedIcon = Icons.Filled.Build,
    unselectedIcon = Icons.Outlined.Build,
    testTag = "tab_workbench",
  ),
  BottomTabItem(
    route = ROUTE_SHOP,
    labelRes = R.string.nav_shop,
    selectedIcon = Icons.Filled.Storefront,
    unselectedIcon = Icons.Outlined.Storefront,
    testTag = "tab_shop",
  ),
  BottomTabItem(
    route = ROUTE_UPGRADES,
    labelRes = R.string.nav_upgrades,
    selectedIcon = Icons.Filled.TrendingUp,
    unselectedIcon = Icons.Outlined.TrendingUp,
    testTag = "tab_upgrades",
  ),
)

@Composable
fun TopHudBar(
  gameState: GameState,
  claimableQuestsCount: Int = 0,
  claimableAchievementsCount: Int = 0,
  onOpenQuests: () -> Unit = {},
  onOpenTrophyRoom: () -> Unit = {},
  onToggleSound: () -> Unit,
  onStatusClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val animatedCash by animateIntAsState(
    targetValue = gameState.cash,
    animationSpec = tween(durationMillis = 480),
    label = "hud_animated_cash",
  )
  var lastCash by remember { mutableIntStateOf(gameState.cash) }
  var cashGainPulse by remember { mutableStateOf(false) }

  LaunchedEffect(gameState.cash) {
    if (gameState.cash > lastCash) {
      cashGainPulse = true
      delay(650)
      cashGainPulse = false
    }
    lastCash = gameState.cash
  }

  val cashAccent by animateColorAsState(
    targetValue = if (cashGainPulse) colors.goldBright else colors.goldPrimary,
    animationSpec = tween(250),
    label = "hud_cash_pulse",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = colors.navyDeep,
    tonalElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            listOf(colors.navyAbyss, colors.navyDeep),
          ),
        )
        .statusBarsPadding(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(9.dp),
              color = colors.goldPrimary,
              border = BorderStroke(1.8.dp, colors.outlineInk),
            ) {
              Icon(
                imageVector = Icons.Filled.Inventory2,
                contentDescription = null,
                tint = colors.navyAbyss,
                modifier = Modifier
                  .padding(5.dp)
                  .size(16.dp),
              )
            }
            Text(
              text = stringResource(R.string.app_full_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = colors.kraftCard,
              border = BorderStroke(1.2.dp, colors.kraftTape),
            ) {
              Text(
                text = stringResource(R.string.hud_level_format, gameState.playerLevel),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.kraftLabel,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
              )
            }
          }

          val playClickSound = LocalArcadeClickSound.current
          val haptics = LocalGameHaptics.current
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = {
                playClickSound()
                haptics?.lightClick()
                onOpenTrophyRoom()
              },
              modifier = Modifier
                .size(48.dp)
                .testTag("hud_trophy_room_button"),
            ) {
              if (claimableAchievementsCount > 0) {
                androidx.compose.material3.BadgedBox(
                  badge = {
                    androidx.compose.material3.Badge(
                      containerColor = colors.rarityTrap,
                      contentColor = colors.textPrimary,
                    ) {
                      Text(text = "$claimableAchievementsCount")
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Başarımlar ve Kupa Odası ($claimableAchievementsCount ödül hazır)",
                    tint = colors.goldBright,
                    modifier = Modifier.size(21.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = "Başarımlar ve Kupa Odası",
                  tint = colors.goldPrimary,
                  modifier = Modifier.size(21.dp),
                )
              }
            }

            IconButton(
              onClick = {
                playClickSound()
                haptics?.lightClick()
                onOpenQuests()
              },
              modifier = Modifier
                .size(48.dp)
                .testTag("hud_quests_button"),
            ) {
              if (claimableQuestsCount > 0) {
                androidx.compose.material3.BadgedBox(
                  badge = {
                    androidx.compose.material3.Badge(
                      containerColor = colors.rarityTrap,
                      contentColor = colors.textPrimary,
                    ) {
                      Text(text = "$claimableQuestsCount")
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Filled.TaskAlt,
                    contentDescription = "Günlük Görevler ($claimableQuestsCount ödül hazır)",
                    tint = colors.goldBright,
                    modifier = Modifier.size(21.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = Icons.Filled.TaskAlt,
                  contentDescription = "Günlük Görevler",
                  tint = colors.ticketCyan,
                  modifier = Modifier.size(21.dp),
                )
              }
            }

            IconButton(
              onClick = onToggleSound,
              modifier = Modifier
                .size(48.dp)
                .testTag("hud_sound_toggle"),
            ) {
              Icon(
                imageVector = if (gameState.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                contentDescription = if (gameState.soundEnabled) "Sesleri kapat" else "Sesleri aç",
                tint = if (gameState.soundEnabled) colors.goldPrimary else colors.textMuted,
                modifier = Modifier.size(21.dp),
              )
            }

            IconButton(
              onClick = onStatusClick,
              modifier = Modifier
                .size(48.dp)
                .testTag("hud_status_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Save,
                contentDescription = stringResource(R.string.cd_status_info),
                tint = colors.goldPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          HudMetricPill(
            label = stringResource(R.string.hud_cash_label),
            value = Formatters.formatTry(animatedCash),
            icon = Icons.Filled.AccountBalanceWallet,
            accentColor = cashAccent,
            containerColor = if (cashGainPulse) colors.goldDeep.copy(alpha = 0.85f) else colors.goldDeep.copy(alpha = 0.58f),
            highlight = cashGainPulse,
            modifier = Modifier
              .weight(1.25f)
              .testTag("hud_cash"),
          )
          HudMetricPill(
            label = stringResource(R.string.hud_tickets_label),
            value = "${gameState.customsTickets}",
            icon = Icons.Filled.ConfirmationNumber,
            accentColor = colors.ticketCyan,
            containerColor = colors.navySurface,
            modifier = Modifier
              .weight(0.85f)
              .testTag("hud_tickets"),
          )
          HudMetricPill(
            label = stringResource(R.string.hud_reputation_label),
            value = "${Formatters.formatRating(gameState.reputation)}★",
            icon = Icons.Filled.Star,
            accentColor = colors.goldBright,
            containerColor = colors.navySurface,
            modifier = Modifier
              .weight(0.95f)
              .testTag("hud_reputation"),
          )
          HudMetricPill(
            label = "Döngü",
            value = stringResource(R.string.hud_day_format, gameState.day),
            icon = Icons.Filled.CalendarToday,
            accentColor = colors.kraftTape,
            containerColor = colors.kraftDark,
            modifier = Modifier
              .weight(0.95f)
              .testTag("hud_day"),
          )
        }
      }

      // Crisp metallic gold/navy bottom divider hairline
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.5.dp)
          .background(
            Brush.horizontalGradient(
              listOf(
                colors.outlineInk,
                colors.goldPrimary.copy(alpha = 0.45f),
                colors.outlineInk,
              ),
            ),
          ),
      )
    }
  }
}

@Composable
private fun HudMetricPill(
  label: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  containerColor: Color,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(
      width = if (highlight) 1.8.dp else 1.2.dp,
      color = accentColor.copy(alpha = if (highlight) 0.95f else 0.52f),
    ),
  ) {
    Box {
      // Subtle glossy top sheen inside each HUD pill
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp)
          .background(Color.White.copy(alpha = 0.10f))
          .align(Alignment.TopCenter),
      )
      Column(
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = value,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleSmall,
          color = if (highlight) colors.goldBright else colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun CargoBottomNavBar(
  currentRoute: String,
  workbenchBadgeCount: Int,
  onTabSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.5.dp)
        .background(
          Brush.horizontalGradient(
            listOf(
              colors.outlineInk,
              colors.goldPrimary.copy(alpha = 0.4f),
              colors.outlineInk,
            ),
          ),
        ),
    )
    NavigationBar(
      windowInsets = NavigationBarDefaults.windowInsets,
      containerColor = colors.navyDeep,
      contentColor = colors.textPrimary,
      tonalElevation = 0.dp,
    ) {
    bottomTabs.forEach { tab ->
      val selected = currentRoute == tab.route
      val label = stringResource(tab.labelRes)
      NavigationBarItem(
        selected = selected,
        onClick = { onTabSelected(tab.route) },
        modifier = Modifier.testTag(tab.testTag),
        icon = {
          val showBadge = tab.route == ROUTE_WORKBENCH && workbenchBadgeCount > 0
          if (showBadge) {
            androidx.compose.material3.BadgedBox(
              badge = {
                androidx.compose.material3.Badge(
                  containerColor = colors.rarityTrap,
                  contentColor = colors.textPrimary,
                ) {
                  Text(text = "$workbenchBadgeCount")
                }
              },
            ) {
              Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = label,
              )
            }
          } else {
            Icon(
              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
              contentDescription = label,
            )
          }
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = colors.navyAbyss,
          selectedTextColor = colors.goldPrimary,
          indicatorColor = colors.goldPrimary,
          unselectedIconColor = colors.textSecondary,
          unselectedTextColor = colors.textMuted,
        ),
      )
    }
    }
  }
}

@Composable
fun KraftCardContainer(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  accentColor: Color = LocalCargoColors.current.kraftTape,
  content: @Composable () -> Unit,
) {
  val colors = LocalCargoColors.current
  val playClickSound = LocalArcadeClickSound.current
  val shape = RoundedCornerShape(18.dp)
  val baseModifier = modifier
    .fillMaxWidth()
    .clip(shape)
    .background(
      Brush.verticalGradient(
        listOf(colors.kraftElevated, colors.kraftCard, colors.kraftDark),
      ),
    )
    .border(2.dp, colors.outlineInk, shape)
    .let { mod ->
      if (onClick != null) {
        mod.clickable {
          playClickSound()
          onClick()
        }
      } else {
        mod
      }
    }

  Box(modifier = baseModifier) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .background(
            Brush.horizontalGradient(
              listOf(
                accentColor.copy(alpha = 0.72f),
                accentColor,
                accentColor.copy(alpha = 0.72f),
              ),
            ),
          ),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(Color.White.copy(alpha = 0.28f))
            .align(Alignment.TopCenter),
        )
      }
      content()
    }
  }
}

@Composable
fun SaveStatusDialog(
  gameState: GameState,
  onToggleHaptics: () -> Unit = {},
  onReset: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalCargoColors.current
  val currentRent = com.example.data.ShopNegotiationEngine.dailyRentForLevel(gameState.playerLevel)
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.navySurface,
    titleContentColor = colors.textPrimary,
    textContentColor = colors.textSecondary,
    title = {
      Text(
        text = stringResource(R.string.save_status_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.save_status_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary,
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.kraftDark,
          border = BorderStroke(1.dp, colors.kraftBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            StatusRow("Nakit", Formatters.formatTry(gameState.cash))
            StatusRow("Gümrük Bileti", "${gameState.customsTickets} adet")
            StatusRow("İtibar", "${Formatters.formatRating(gameState.reputation)} Yıldız")
            StatusRow("Gün Sayacı", "Gün ${gameState.day}")
            StatusRow("Oyuncu Seviyesi", "Seviye ${gameState.playerLevel}")
            StatusRow("Günlük Kira (Sv.${gameState.playerLevel})", Formatters.formatTry(currentRent))
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.navyElevated,
          border = BorderStroke(1.dp, colors.navyOutline),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Dokunsal Titreşim (Haptics)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
              )
              Text(
                text = "Koli kesme, ihale ve satış titreşimleri",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
              )
            }
            Switch(
              checked = gameState.hapticsEnabled,
              onCheckedChange = { onToggleHaptics() },
              modifier = Modifier.testTag("haptics_toggle_switch"),
              colors = SwitchDefaults.colors(
                checkedThumbColor = colors.navyAbyss,
                checkedTrackColor = colors.goldPrimary,
              ),
            )
          }
        }
      }
    },
    confirmButton = {
      val playClickSound = LocalArcadeClickSound.current
      Button(
        onClick = {
          playClickSound()
          onReset()
        },
        modifier = Modifier.testTag("reset_save_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.goldPrimary,
          contentColor = colors.navyAbyss,
        ),
      ) {
        Text(text = stringResource(R.string.action_reset_save))
      }
    },
    dismissButton = {
      val playClickSound = LocalArcadeClickSound.current
      TextButton(
        onClick = {
          playClickSound()
          onDismiss()
        },
        modifier = Modifier.testTag("close_status_dialog_button"),
      ) {
        Text(
          text = stringResource(R.string.action_close),
          color = colors.textSecondary,
        )
      }
    },
  )
}

@Composable
private fun StatusRow(label: String, value: String) {
  val colors = LocalCargoColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.kraftLabel,
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = value,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.goldBright,
    )
  }
}
