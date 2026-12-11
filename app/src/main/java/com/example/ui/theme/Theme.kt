package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ConditionMultiplier
import com.example.model.RarityTier

@Immutable
data class CargoColors(
  val navyAbyss: Color = NavyAbyss,
  val navyDeep: Color = NavyDeep,
  val navySurface: Color = NavySurface,
  val navyElevated: Color = NavyElevated,
  val navyOutline: Color = NavyOutline,
  val kraftDark: Color = KraftDark,
  val kraftCard: Color = KraftCard,
  val kraftElevated: Color = KraftElevated,
  val kraftTape: Color = KraftTape,
  val kraftBorder: Color = KraftBorder,
  val kraftLabel: Color = KraftLabel,
  val goldPrimary: Color = GoldPrimary,
  val goldBright: Color = GoldBright,
  val goldDeep: Color = GoldDeep,
  val goldBorder: Color = GoldBorder,
  val textPrimary: Color = TextPrimary,
  val textSecondary: Color = TextSecondary,
  val textMuted: Color = TextMuted,
  val ticketCyan: Color = TicketCyan,
  val riskAmber: Color = RiskAmber,
  val certifiedMint: Color = CertifiedMint,
  val cutterRed: Color = CutterRed,
  val uvPurple: Color = UvPurple,
  val outlineInk: Color = OutlineInk,
  val rarityTrap: Color = RarityTrap,
  val rarityCommon: Color = RarityCommon,
  val raritySilver: Color = RaritySilver,
  val rarityRare: Color = RarityRare,
  val rarityEpic: Color = RarityEpic,
  val rarityLegendary: Color = RarityLegendary,
) {
  fun colorForRarity(rarity: RarityTier): Color = when (rarity) {
    RarityTier.TUZAK -> rarityTrap
    RarityTier.YAYGIN -> raritySilver
    RarityTier.NADIR -> rarityRare
    RarityTier.EPIK -> rarityEpic
    RarityTier.EFSANEVI -> rarityLegendary
  }

  fun colorForCondition(condition: ConditionMultiplier): Color = when (condition) {
    ConditionMultiplier.KIRIK_KIRLI -> riskAmber
    ConditionMultiplier.TEMIZLENMIS -> rarityRare
    ConditionMultiplier.KUSURSUZ -> rarityCommon
    ConditionMultiplier.SERTIFIKALI -> goldPrimary
    ConditionMultiplier.REPLIKA -> rarityTrap
  }
}

val LocalCargoColors = staticCompositionLocalOf { CargoColors() }

private val CargoDarkColorScheme = darkColorScheme(
  primary = GoldPrimary,
  onPrimary = NavyAbyss,
  primaryContainer = GoldDeep,
  onPrimaryContainer = GoldBright,
  secondary = KraftTape,
  onSecondary = NavyAbyss,
  secondaryContainer = KraftCard,
  onSecondaryContainer = KraftLabel,
  tertiary = TicketCyan,
  onTertiary = NavyAbyss,
  background = NavyAbyss,
  onBackground = TextPrimary,
  surface = NavySurface,
  onSurface = TextPrimary,
  surfaceVariant = KraftDark,
  onSurfaceVariant = TextSecondary,
  outline = KraftBorder,
  outlineVariant = NavyOutline,
  error = RarityTrap,
  onError = TextPrimary,
)

private val CargoShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun CargoHunterTheme(
  content: @Composable () -> Unit,
) {
  val cargoColors = CargoColors()
  CompositionLocalProvider(LocalCargoColors provides cargoColors) {
    MaterialTheme(
      colorScheme = CargoDarkColorScheme,
      typography = CargoTypography,
      shapes = CargoShapes,
      content = content,
    )
  }
}
