package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AchievementProgress
import com.example.model.CareerStats
import com.example.model.CatalogItem
import com.example.model.GameState
import com.example.model.TrophyTier
import com.example.ui.Formatters
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCargoColors
import kotlin.math.PI
import kotlin.math.sin

private enum class TrophyRoomTab(val label: String) {
  KUPA_ODASI("Kupa Odası"),
  BASARIMLAR("Başarımlar"),
  KARIYER("İstatistik"),
  ALBUM("Albüm"),
}

@Composable
fun CollectionStatsOverlay(
  gameState: GameState,
  careerStats: CareerStats,
  allItems: List<CatalogItem>,
  achievements: List<AchievementProgress>,
  celebrationNonce: Int,
  celebrationAmount: Int,
  onClaimAchievement: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(enabled = true) { onDismiss() }

  val colors = LocalCargoColors.current
  val playClickSound = LocalArcadeClickSound.current
  val haptics = LocalGameHaptics.current
  val claimableCount = achievements.count { it.isClaimable }
  val unlockedCount = achievements.count { it.isUnlocked }
  var selectedTab by remember { mutableStateOf(TrophyRoomTab.KUPA_ODASI) }
  var selectedTrophyId by remember {
    mutableStateOf(
      achievements.firstOrNull { it.isClaimable }?.spec?.id
        ?: achievements.firstOrNull { it.isUnlocked }?.spec?.id
        ?: achievements.firstOrNull()?.spec?.id,
    )
  }

  val sortedCatalog = remember(allItems) {
    allItems.sortedWith(compareByDescending<CatalogItem> { it.rarity.sortOrder }.thenByDescending { it.baseValue })
  }
  val discoveredCount = remember(careerStats.discoveredCatalogIds, allItems) {
    val valid = allItems.map { it.id }.toSet()
    careerStats.discoveredCatalogIds.count { it in valid }
  }
  val totalEarnings = maxOf(careerStats.totalEarnings, careerStats.totalRevenueEarned)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF0A1426),
            colors.navyAbyss,
            Color(0xFF1A120B),
          ),
        ),
      )
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      )
      .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 580.dp)
        .fillMaxSize()
        .padding(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                .size(21.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = "BAŞARIMLAR & KUPA ODASI",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "$unlockedCount / ${achievements.size} Kupa Açıldı • $discoveredCount / ${allItems.size} Ganimet",
              style = MaterialTheme.typography.labelSmall,
              color = colors.kraftLabel,
            )
          }
        }

        IconButton(
          onClick = {
            playClickSound()
            haptics?.lightClick()
            onDismiss()
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("collection_close_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Başarımlar ve Kupa Odasını kapat",
            tint = colors.textPrimary,
          )
        }
      }

      // Highlight Hero Strip: Nadir Kargo, Toplam Kazanç, Tamamlanan Görev
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("trophy_room_key_stats_strip"),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        HeroKeyStatPill(
          icon = Icons.Filled.Diamond,
          label = "Nadir Kargo",
          value = "${careerStats.totalRareFinds}",
          accent = colors.ticketCyan,
          modifier = Modifier.weight(1f),
        )
        HeroKeyStatPill(
          icon = Icons.Filled.AccountBalanceWallet,
          label = "Toplam Kazanç",
          value = Formatters.formatTry(totalEarnings),
          accent = colors.goldBright,
          modifier = Modifier.weight(1.2f),
        )
        HeroKeyStatPill(
          icon = Icons.Filled.TaskAlt,
          label = "Görev",
          value = "${careerStats.totalQuestsCompleted}",
          accent = colors.rarityCommon,
          modifier = Modifier.weight(0.9f),
        )
      }

      // 4-Tab Switcher
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        TrophyRoomTab.entries.forEach { tab ->
          val active = selectedTab == tab
          val showDot = (tab == TrophyRoomTab.BASARIMLAR || tab == TrophyRoomTab.KUPA_ODASI) && claimableCount > 0
          val label = if (tab == TrophyRoomTab.BASARIMLAR && claimableCount > 0) {
            "${tab.label} ($claimableCount)"
          } else {
            tab.label
          }
          Surface(
            onClick = {
              playClickSound()
              haptics?.lightClick()
              selectedTab = tab
            },
            modifier = Modifier
              .weight(1f)
              .height(42.dp)
              .testTag("collection_tab_${tab.name.lowercase()}"),
            shape = RoundedCornerShape(11.dp),
            color = if (active) colors.goldPrimary else colors.navySurface,
            border = BorderStroke(
              1.4.dp,
              when {
                active -> colors.outlineInk
                showDot -> colors.goldPrimary
                else -> colors.navyOutline
              },
            ),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) colors.navyAbyss else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Scrollable Tab Body
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (selectedTab) {
          TrophyRoomTab.KUPA_ODASI -> TrophyRoomCabinetContent(
            achievements = achievements,
            selectedTrophyId = selectedTrophyId,
            onSelectTrophy = { id ->
              playClickSound()
              haptics?.lightClick()
              selectedTrophyId = id
            },
            onClaimAchievement = onClaimAchievement,
          )
          TrophyRoomTab.BASARIMLAR -> AchievementsTabContent(
            achievements = achievements,
            onClaimAchievement = onClaimAchievement,
          )
          TrophyRoomTab.KARIYER -> CareerStatsTabContent(
            gameState = gameState,
            careerStats = careerStats,
            totalEarnings = totalEarnings,
            discoveredCount = discoveredCount,
            totalCatalogCount = allItems.size,
            unlockedTrophies = unlockedCount,
            totalTrophies = achievements.size,
          )
          TrophyRoomTab.ALBUM -> AlbumTabContent(
            sortedCatalog = sortedCatalog,
            discoveredIds = careerStats.discoveredCatalogIds,
          )
        }
        Spacer(Modifier.height(14.dp))
      }
    }

    if (celebrationNonce > 0) {
      SaleCelebrationGoldOverlay(
        triggerKey = celebrationNonce,
        earnedAmount = celebrationAmount,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
private fun HeroKeyStatPill(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = colors.navySurface,
    border = BorderStroke(1.4.dp, accent.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.ExtraBold,
        style = MaterialTheme.typography.titleSmall,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Wooden & Velvet Display Cabinet showcasing every Trophy Cup with metallic gleams and spotlight.
 */
@Composable
private fun TrophyRoomCabinetContent(
  achievements: List<AchievementProgress>,
  selectedTrophyId: String?,
  onSelectTrophy: (String) -> Unit,
  onClaimAchievement: (String) -> Unit,
) {
  val colors = LocalCargoColors.current
  val selected = achievements.firstOrNull { it.spec.id == selectedTrophyId } ?: achievements.firstOrNull()

  val infinite = rememberInfiniteTransition(label = "trophy_room_shimmer")
  val shimmerPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2_400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "trophy_shimmer_phase",
  )

  // Selected Trophy Spotlight Inspection Card
  if (selected != null) {
    val tierColor = colorForTrophyTier(selected.spec.tier)
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("trophy_spotlight_card"),
      shape = RoundedCornerShape(18.dp),
      color = if (selected.isClaimable) colors.goldDeep.copy(alpha = 0.72f) else colors.navySurface,
      border = BorderStroke(2.dp, if (selected.isUnlocked) tierColor else colors.kraftBorder),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.radialGradient(
                  listOf(
                    tierColor.copy(alpha = if (selected.isUnlocked) 0.34f else 0.10f),
                    colors.navyAbyss,
                  ),
                ),
              ),
            contentAlignment = Alignment.Center,
          ) {
            VectorTrophyCup(
              tier = selected.spec.tier,
              unlocked = selected.isUnlocked,
              shimmerPhase = shimmerPhase,
              modifier = Modifier.size(58.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = tierColor.copy(alpha = 0.22f),
              ) {
                Text(
                  text = selected.spec.tier.label,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = tierColor,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
              Text(
                text = if (selected.isUnlocked) "AÇILDI" else "KİLİTLİ",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected.isUnlocked) colors.rarityCommon else colors.textMuted,
              )
            }
            Text(
              text = selected.spec.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = colors.textPrimary,
            )
            Text(
              text = selected.spec.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LinearProgressIndicator(
            progress = { selected.progressFraction },
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = if (selected.isUnlocked) colors.rarityCommon else tierColor,
            trackColor = colors.navyAbyss,
          )
          Text(
            text = "${selected.currentValue.coerceAtMost(selected.spec.targetValue)} / ${selected.spec.targetValue}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = colors.goldBright,
          )
        }

        if (selected.isClaimable) {
          Game3DButton(
            onClick = { onClaimAchievement(selected.spec.id) },
            faceColor = colors.goldPrimary,
            shadowColor = Color(0xFFB45309),
            contentColor = colors.navyAbyss,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("trophy_spotlight_claim_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.EmojiEvents,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            val ticketNote = if (selected.spec.rewardTickets > 0) " + ${selected.spec.rewardTickets} Bilet" else ""
            Text(
              text = "Kupa Ödülünü Al (+${Formatters.formatTry(selected.spec.rewardCash)}$ticketNote)",
              fontWeight = FontWeight.ExtraBold,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }

  // Wooden Trophy Display Cabinet Shelves (3 trophies per shelf row)
  val shelfRows = achievements.chunked(3)
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("trophy_cabinet_shelves"),
    shape = RoundedCornerShape(18.dp),
    color = Color(0xFF2B1B12),
    border = BorderStroke(2.2.dp, Color(0xFF6B4226)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      shelfRows.forEach { rowItems ->
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowItems.forEach { ach ->
              val isSelected = ach.spec.id == selected?.spec?.id
              val tierColor = colorForTrophyTier(ach.spec.tier)
              Surface(
                onClick = { onSelectTrophy(ach.spec.id) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("trophy_pedestal_${ach.spec.id}"),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                color = when {
                  isSelected -> colors.navyElevated
                  ach.isUnlocked -> Color(0xFF1A253A).copy(alpha = 0.92f)
                  else -> Color(0xFF141B29).copy(alpha = 0.78f)
                },
                border = BorderStroke(
                  width = if (isSelected || ach.isClaimable) 2.dp else 1.dp,
                  color = when {
                    ach.isClaimable -> colors.goldBright
                    isSelected -> tierColor
                    ach.isUnlocked -> tierColor.copy(alpha = 0.55f)
                    else -> Color(0xFF3A2A1E)
                  },
                ),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(contentAlignment = Alignment.TopEnd) {
                    VectorTrophyCup(
                      tier = ach.spec.tier,
                      unlocked = ach.isUnlocked,
                      shimmerPhase = shimmerPhase,
                      modifier = Modifier.size(52.dp),
                    )
                    if (ach.isClaimable) {
                      Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.rarityTrap,
                      ) {
                        Text(
                          text = "AL!",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.ExtraBold,
                          color = colors.textPrimary,
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                      }
                    }
                  }
                  Text(
                    text = ach.spec.title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (ach.isUnlocked) colors.textPrimary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = if (ach.claimed) {
                      "✓ Alındı"
                    } else if (ach.isUnlocked) {
                      "Ödül Hazır"
                    } else {
                      "%${(ach.progressFraction * 100).toInt()}"
                    },
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                      ach.isClaimable -> colors.goldBright
                      ach.claimed -> colors.rarityCommon
                      else -> colors.textMuted
                    },
                  )
                }
              }
            }
            repeat(3 - rowItems.size) {
              Spacer(Modifier.weight(1f))
            }
          }

          // Thick Wooden Shelf Plank with Brass Rim
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(11.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0xFFC89B6E),
                    Color(0xFF8C5A32),
                    Color(0xFF4E3019),
                  ),
                ),
              ),
          )
        }
      }
    }
  }
}

@Composable
private fun VectorTrophyCup(
  tier: TrophyTier,
  unlocked: Boolean,
  shimmerPhase: Float,
  modifier: Modifier = Modifier,
) {
  val primary = if (unlocked) {
    colorForTrophyTier(tier)
  } else {
    Color(0xFF475569)
  }
  val highlight = if (unlocked) {
    when (tier) {
      TrophyTier.BRONZ -> Color(0xFFFED7AA)
      TrophyTier.GUMUS -> Color(0xFFF8FAFC)
      TrophyTier.ALTIN -> Color(0xFFFEF08A)
      TrophyTier.EFSANEVI -> Color(0xFFF5D0FE)
    }
  } else {
    Color(0xFF64748B)
  }
  val shadow = if (unlocked) {
    when (tier) {
      TrophyTier.BRONZ -> Color(0xFF7C2D12)
      TrophyTier.GUMUS -> Color(0xFF475569)
      TrophyTier.ALTIN -> Color(0xFFB45309)
      TrophyTier.EFSANEVI -> Color(0xFF7E22CE)
    }
  } else {
    Color(0xFF1E293B)
  }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val ink = Color(0xFF091326)
    val strokeW = (w * 0.055f).coerceAtLeast(2.2f)

    // Soft spotlight aura behind unlocked cup
    if (unlocked) {
      val pulse = 0.24f + 0.14f * sin(shimmerPhase * 2f * PI).toFloat()
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(primary.copy(alpha = pulse), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.42f),
          radius = w * 0.52f,
        ),
        radius = w * 0.52f,
        center = Offset(w * 0.5f, h * 0.42f),
      )
    }

    // Left & Right Trophy Handles
    val leftHandle = Path().apply {
      moveTo(w * 0.28f, h * 0.22f)
      cubicTo(w * 0.08f, h * 0.22f, w * 0.08f, h * 0.48f, w * 0.30f, h * 0.48f)
    }
    val rightHandle = Path().apply {
      moveTo(w * 0.72f, h * 0.22f)
      cubicTo(w * 0.92f, h * 0.22f, w * 0.92f, h * 0.48f, w * 0.70f, h * 0.48f)
    }
    drawPath(leftHandle, color = ink, style = Stroke(width = strokeW + 3f, cap = StrokeCap.Round))
    drawPath(leftHandle, color = primary, style = Stroke(width = strokeW, cap = StrokeCap.Round))
    drawPath(rightHandle, color = ink, style = Stroke(width = strokeW + 3f, cap = StrokeCap.Round))
    drawPath(rightHandle, color = primary, style = Stroke(width = strokeW, cap = StrokeCap.Round))

    // Pedestal Base
    drawRoundRect(
      color = Color(0xFF451A03),
      topLeft = Offset(w * 0.24f, h * 0.76f),
      size = Size(w * 0.52f, h * 0.16f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )
    drawRoundRect(
      color = ink,
      topLeft = Offset(w * 0.24f, h * 0.76f),
      size = Size(w * 0.52f, h * 0.16f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
      style = Stroke(width = strokeW * 0.8f),
    )
    // Brass Nameplate on pedestal
    drawRoundRect(
      color = if (unlocked) Color(0xFFFBBF24) else Color(0xFF334155),
      topLeft = Offset(w * 0.34f, h * 0.81f),
      size = Size(w * 0.32f, h * 0.06f),
      cornerRadius = CornerRadius(2f, 2f),
    )

    // Stem
    drawRect(
      brush = Brush.horizontalGradient(listOf(shadow, primary, highlight, shadow)),
      topLeft = Offset(w * 0.42f, h * 0.58f),
      size = Size(w * 0.16f, h * 0.19f),
    )
    drawRect(
      color = ink,
      topLeft = Offset(w * 0.42f, h * 0.58f),
      size = Size(w * 0.16f, h * 0.19f),
      style = Stroke(width = strokeW * 0.75f),
    )

    // Cup Bowl
    val bowlPath = Path().apply {
      moveTo(w * 0.24f, h * 0.16f)
      lineTo(w * 0.76f, h * 0.16f)
      cubicTo(w * 0.75f, h * 0.48f, w * 0.66f, h * 0.61f, w * 0.50f, h * 0.61f)
      cubicTo(w * 0.34f, h * 0.61f, w * 0.25f, h * 0.48f, w * 0.24f, h * 0.16f)
      close()
    }
    drawPath(
      path = bowlPath,
      brush = Brush.horizontalGradient(listOf(shadow, primary, highlight, primary, shadow)),
    )
    drawPath(
      path = bowlPath,
      color = ink,
      style = Stroke(width = strokeW, join = StrokeJoin.Round),
    )

    // Rim cap
    drawRoundRect(
      brush = Brush.horizontalGradient(listOf(primary, highlight, primary)),
      topLeft = Offset(w * 0.21f, h * 0.12f),
      size = Size(w * 0.58f, h * 0.08f),
      cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
    )
    drawRoundRect(
      color = ink,
      topLeft = Offset(w * 0.21f, h * 0.12f),
      size = Size(w * 0.58f, h * 0.08f),
      cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
      style = Stroke(width = strokeW * 0.75f),
    )

    // Glossy specular shine stripe
    drawLine(
      color = Color.White.copy(alpha = if (unlocked) 0.55f else 0.18f),
      start = Offset(w * 0.35f, h * 0.24f),
      end = Offset(w * 0.38f, h * 0.46f),
      strokeWidth = strokeW * 0.9f,
      cap = StrokeCap.Round,
    )

    // Sparkle glint on Gold & Legendary unlocked trophies
    if (unlocked && (tier == TrophyTier.ALTIN || tier == TrophyTier.EFSANEVI)) {
      val glintAlpha = (0.45f + 0.55f * sin(shimmerPhase * 2f * PI).toFloat()).coerceIn(0.2f, 1f)
      val cx = w * 0.72f
      val cy = h * 0.22f
      val r = w * 0.09f
      drawLine(
        color = Color.White.copy(alpha = glintAlpha),
        start = Offset(cx - r, cy),
        end = Offset(cx + r, cy),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color.White.copy(alpha = glintAlpha),
        start = Offset(cx, cy - r),
        end = Offset(cx, cy + r),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round,
      )
    }
  }
}

private fun colorForTrophyTier(tier: TrophyTier): Color = when (tier) {
  TrophyTier.BRONZ -> Color(0xFFD97706)
  TrophyTier.GUMUS -> Color(0xFFCBD5E1)
  TrophyTier.ALTIN -> Color(0xFFFBBF24)
  TrophyTier.EFSANEVI -> Color(0xFFC084FC)
}

@Composable
private fun AlbumTabContent(
  sortedCatalog: List<CatalogItem>,
  discoveredIds: Set<String>,
) {
  val colors = LocalCargoColors.current
  val validDiscovered = sortedCatalog.count { it.id in discoveredIds }
  val ratio = (validDiscovered.toFloat() / sortedCatalog.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = colors.navySurface,
    border = BorderStroke(1.5.dp, colors.kraftBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Katalog Tamamlama",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = colors.textPrimary,
        )
        Text(
          text = "$validDiscovered / ${sortedCatalog.size} (%${(ratio * 100).toInt()})",
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.labelMedium,
          color = colors.goldBright,
        )
      }
      LinearProgressIndicator(
        progress = { ratio },
        modifier = Modifier
          .fillMaxWidth()
          .height(9.dp)
          .clip(RoundedCornerShape(5.dp)),
        color = colors.goldPrimary,
        trackColor = colors.navyAbyss,
      )
    }
  }

  val rows = sortedCatalog.chunked(2)
  rows.forEach { pair ->
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      pair.forEach { item ->
        val discovered = item.id in discoveredIds
        AlbumItemTile(
          item = item,
          discovered = discovered,
          modifier = Modifier.weight(1f),
        )
      }
      if (pair.size == 1) {
        Spacer(Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun AlbumItemTile(
  item: CatalogItem,
  discovered: Boolean,
  modifier: Modifier = Modifier,
) {
  val colors = LocalCargoColors.current
  val rarityColor = colors.colorForRarity(item.rarity)

  Surface(
    modifier = modifier.testTag("album_item_${item.id}"),
    shape = RoundedCornerShape(16.dp),
    color = if (discovered) colors.navySurface else colors.navyAbyss.copy(alpha = 0.86f),
    border = BorderStroke(
      width = if (discovered) 1.8.dp else 1.2.dp,
      color = if (discovered) rarityColor.copy(alpha = 0.85f) else colors.navyOutline,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (discovered) {
        RarityFrameBox(
          rarity = item.rarity,
          cornerRadius = 12.dp,
          contentPadding = 6.dp,
          modifier = Modifier.size(66.dp),
        ) {
          ProductIllustration(
            catalogItemId = item.id,
            category = item.category,
          )
        }
      } else {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.navyDeep,
          border = BorderStroke(1.5.dp, rarityColor.copy(alpha = 0.35f)),
          modifier = Modifier.size(66.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "Keşfedilmedi",
              tint = colors.textMuted,
              modifier = Modifier.size(26.dp),
            )
          }
        }
      }

      Text(
        text = if (discovered) item.name else "???",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (discovered) colors.textPrimary else colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = rarityColor.copy(alpha = 0.2f),
        ) {
          Text(
            text = item.rarity.label,
            style = MaterialTheme.typography.labelSmall,
            color = rarityColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        Text(
          text = if (discovered) Formatters.formatTry(item.baseValue) else "—",
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.labelSmall,
          color = if (discovered) colors.goldBright else colors.textMuted,
        )
      }
    }
  }
}

@Composable
private fun CareerStatsTabContent(
  gameState: GameState,
  careerStats: CareerStats,
  totalEarnings: Int,
  discoveredCount: Int,
  totalCatalogCount: Int,
  unlockedTrophies: Int,
  totalTrophies: Int,
) {
  val colors = LocalCargoColors.current
  val tiles = listOf(
    StatTileSpec("Toplam Kazanç", Formatters.formatTry(totalEarnings), Icons.Filled.AccountBalanceWallet, colors.goldBright),
    StatTileSpec("Nadir+ Kargo Bulma", "${careerStats.totalRareFinds} adet", Icons.Filled.Diamond, colors.ticketCyan),
    StatTileSpec("Tamamlanan Görev", "${careerStats.totalQuestsCompleted} görev", Icons.Filled.TaskAlt, colors.rarityCommon),
    StatTileSpec("Kazanılan Kupa", "$unlockedTrophies / $totalTrophies", Icons.Filled.EmojiEvents, colors.goldPrimary),
    StatTileSpec("Satış Cirosu", Formatters.formatTry(careerStats.totalRevenueEarned), Icons.Filled.TrendingUp, colors.rarityCommon),
    StatTileSpec("En Büyük Tek Satış", Formatters.formatTry(careerStats.bestSingleSalePrice), Icons.Filled.AutoAwesome, colors.uvPurple),
    StatTileSpec("En Kârlı Gün", Formatters.formatTry(careerStats.bestDayNetProfit), Icons.Filled.Assessment, colors.ticketCyan),
    StatTileSpec("Açılan Palet", "${careerStats.totalPalletsOpened} adet", Icons.Filled.Inventory2, colors.kraftTape),
    StatTileSpec("Satılan Ürün", "${careerStats.totalItemsSold} adet", Icons.Filled.CheckCircle, colors.rarityCommon),
    StatTileSpec("Albüm Keşfi", "$discoveredCount / $totalCatalogCount", Icons.Filled.Star, colors.goldBright),
    StatTileSpec("Hurda Tuzak", "${careerStats.totalTrapsScrapped} adet", Icons.Filled.Recycling, colors.riskAmber),
    StatTileSpec("Sahte Yakalanma", "${careerStats.totalFraudsCaught} kez", Icons.Filled.WarningAmber, colors.rarityTrap),
  )

  tiles.chunked(2).forEach { pair ->
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      pair.forEach { spec ->
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          color = colors.navySurface,
          border = BorderStroke(1.5.dp, spec.accent.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.accent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = spec.label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = spec.value,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.ExtraBold,
              style = MaterialTheme.typography.titleMedium,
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

private data class StatTileSpec(
  val label: String,
  val value: String,
  val icon: ImageVector,
  val accent: Color,
)

@Composable
private fun AchievementsTabContent(
  achievements: List<AchievementProgress>,
  onClaimAchievement: (String) -> Unit,
) {
  val colors = LocalCargoColors.current

  achievements.forEach { ach ->
    val tierColor = colorForTrophyTier(ach.spec.tier)
    val accent = when {
      ach.claimed -> colors.rarityCommon
      ach.isClaimable -> colors.goldPrimary
      else -> tierColor.copy(alpha = 0.5f)
    }
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("achievement_card_${ach.spec.id}"),
      shape = RoundedCornerShape(16.dp),
      color = if (ach.isClaimable) colors.goldDeep.copy(alpha = 0.65f) else colors.navySurface,
      border = BorderStroke(1.8.dp, accent),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            VectorTrophyCup(
              tier = ach.spec.tier,
              unlocked = ach.isUnlocked,
              shimmerPhase = 0.25f,
              modifier = Modifier.size(40.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = ach.spec.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
              )
              Text(
                text = ach.spec.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
              )
            }
          }
          Spacer(Modifier.width(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(
              shape = RoundedCornerShape(7.dp),
              color = colors.navyAbyss,
            ) {
              Text(
                text = "+${Formatters.formatTry(ach.spec.rewardCash)}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
                color = colors.goldBright,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
              )
            }
            if (ach.spec.rewardTickets > 0) {
              Surface(
                shape = RoundedCornerShape(7.dp),
                color = colors.navyAbyss,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.ConfirmationNumber,
                    contentDescription = null,
                    tint = colors.ticketCyan,
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = "+${ach.spec.rewardTickets}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ticketCyan,
                  )
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LinearProgressIndicator(
            progress = { ach.progressFraction },
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = if (ach.isUnlocked) colors.rarityCommon else tierColor,
            trackColor = colors.navyAbyss,
          )
          Text(
            text = "${ach.currentValue.coerceAtMost(ach.spec.targetValue)}/${ach.spec.targetValue}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
          )
        }

        when {
          ach.claimed -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = colors.rarityCommon,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "Kupa Kazanıldı & Ödül Alındı",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.rarityCommon,
              )
            }
          }
          ach.isClaimable -> {
            Game3DButton(
              onClick = { onClaimAchievement(ach.spec.id) },
              faceColor = colors.goldPrimary,
              shadowColor = Color(0xFFB45309),
              contentColor = colors.navyAbyss,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("claim_achievement_${ach.spec.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "Başarım Ödülünü Al",
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }
    }
  }
}
