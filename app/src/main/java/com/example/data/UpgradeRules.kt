package com.example.data

import com.example.model.ConditionMultiplier
import com.example.model.InitialDefect
import com.example.model.ScrapKind
import com.example.model.ScrapPiece
import com.example.model.UpgradeLevels
import com.example.model.UpgradeType
import com.example.model.WonPallet
import com.example.model.WorkbenchItem
import kotlin.random.Random

object UpgradeRules {

  const val MAX_UPGRADE_LEVEL: Int = 5
  const val BANKRUPTCY_CASH_THRESHOLD: Int = 550
  const val SCRAP_RESCUE_REWARD: Int = 300
  const val DAILY_SCRAP_LIMIT: Int = 2
  const val TRAP_SCRAP_VALUE: Int = 45
  const val WELCOME_PALLET_ID: String = "ftue_welcome_pallet"

  private val shelfCosts = listOf(600, 1_800, 4_500, 10_000)
  private val kitCosts = listOf(500, 1_500, 3_800, 8_500)
  private val uvCosts = listOf(750, 2_200, 5_000, 12_000)
  private val cashierCosts = listOf(2_500, 6_000, 11_000, 20_000)

  private val shelfCapacities = listOf(4, 6, 9, 13, 20)
  private val cleanBrushRadiiDp = listOf(42f, 56f, 72f, 92f, 115f)
  private val repairRequiredPoints = listOf(3, 3, 2, 2, 1)
  private val uvRadiiDp = listOf(58f, 76f, 96f, 120f, 145f)
  private val cashierPatienceMultipliers = listOf(1.0, 0.85, 0.72, 0.60, 0.48)
  private val cashierOfferBonuses = listOf(0.0, 0.04, 0.08, 0.12, 0.16)
  private val cashierCustomerCounts = listOf(4, 4, 5, 5, 6)

  fun nextLevelCost(type: UpgradeType, currentLevel: Int): Int? {
    if (currentLevel >= MAX_UPGRADE_LEVEL) return null
    val idx = (currentLevel - 1).coerceIn(0, 3)
    return when (type) {
      UpgradeType.RAF_KAPASITESI -> shelfCosts[idx]
      UpgradeType.TEMIZLIK_TAMIR_KITI -> kitCosts[idx]
      UpgradeType.SAHTE_TESPIT_ARACI -> uvCosts[idx]
      UpgradeType.KASIYER_YARDIMCI -> cashierCosts[idx]
    }
  }

  fun allCostsFor(type: UpgradeType): List<Int> = when (type) {
    UpgradeType.RAF_KAPASITESI -> shelfCosts
    UpgradeType.TEMIZLIK_TAMIR_KITI -> kitCosts
    UpgradeType.SAHTE_TESPIT_ARACI -> uvCosts
    UpgradeType.KASIYER_YARDIMCI -> cashierCosts
  }

  fun maxShelfCapacity(levels: UpgradeLevels): Int =
    shelfCapacities[(levels.shelfCapacityLevel - 1).coerceIn(0, 4)]

  fun cleaningBrushRadiusDp(kitLevel: Int): Float =
    cleanBrushRadiiDp[(kitLevel - 1).coerceIn(0, 4)]

  fun requiredRepairPoints(kitLevel: Int): Int =
    repairRequiredPoints[(kitLevel - 1).coerceIn(0, 4)]

  fun uvBeamRadiusDp(uvLevel: Int): Float =
    uvRadiiDp[(uvLevel - 1).coerceIn(0, 4)]

  fun isAutoUvUnlocked(uvLevel: Int): Boolean = uvLevel >= MAX_UPGRADE_LEVEL

  fun cashierPatienceDropScale(cashierLevel: Int): Double =
    cashierPatienceMultipliers[(cashierLevel - 1).coerceIn(0, 4)]

  fun cashierOfferBonus(cashierLevel: Int): Double =
    cashierOfferBonuses[(cashierLevel - 1).coerceIn(0, 4)]

  fun dailyShopCustomerCount(cashierLevel: Int): Int =
    cashierCustomerCounts[(cashierLevel - 1).coerceIn(0, 4)]

  fun currentBonusLabel(type: UpgradeType, level: Int): String {
    val clamped = level.coerceIn(1, MAX_UPGRADE_LEVEL)
    return when (type) {
      UpgradeType.RAF_KAPASITESI -> "${shelfCapacities[clamped - 1]} Ürün Kapasitesi"
      UpgradeType.TEMIZLIK_TAMIR_KITI -> {
        val brush = cleanBrushRadiiDp[clamped - 1].toInt()
        val pts = repairRequiredPoints[clamped - 1]
        if (clamped == MAX_UPGRADE_LEVEL) {
          "Turbo Sünger ($brush dp) • Tek Dokunuş Tamir"
        } else {
          "Sünger $brush dp • $pts Kırık Nokta"
        }
      }
      UpgradeType.SAHTE_TESPIT_ARACI -> {
        val rad = uvRadiiDp[clamped - 1].toInt()
        if (clamped == MAX_UPGRADE_LEVEL) {
          "Otomatik UV Tarama Aktif ($rad dp)"
        } else {
          "UV Mercek Çapı $rad dp"
        }
      }
      UpgradeType.KASIYER_YARDIMCI -> {
        val patiencePct = ((1.0 - cashierPatienceMultipliers[clamped - 1]) * 100).toInt()
        val offerPct = (cashierOfferBonuses[clamped - 1] * 100).toInt()
        val cust = cashierCustomerCounts[clamped - 1]
        if (clamped == 1) {
          "Tek Başına • 4 Müşteri/Gün"
        } else {
          "+%$patiencePct Sabır • +%$offerPct Teklif • $cust Müşteri"
        }
      }
    }
  }

  fun nextBonusPreview(type: UpgradeType, level: Int): String? {
    if (level >= MAX_UPGRADE_LEVEL) return null
    return currentBonusLabel(type, level + 1)
  }

  fun isBankruptcyRescueAvailable(cash: Int, shelfItemCount: Int): Boolean =
    cash < BANKRUPTCY_CASH_THRESHOLD && shelfItemCount == 0

  fun remainingDailyScrapRuns(dailyScrapRunsUsed: Int): Int =
    (DAILY_SCRAP_LIMIT - dailyScrapRunsUsed).coerceAtLeast(0)

  fun canStartScrapRun(dailyScrapRunsUsed: Int, isBankrupt: Boolean): Boolean =
    dailyScrapRunsUsed < DAILY_SCRAP_LIMIT ||
      (isBankrupt && dailyScrapRunsUsed < DAILY_SCRAP_LIMIT + 1)

  fun createWelcomePallet(): WonPallet = WonPallet(
    id = WELCOME_PALLET_ID,
    palletSpecId = "pallet_standard",
    palletName = "Hoş Geldin Kolisi (Bedava)",
    originStamp = "Başlangıç Hediyesi",
    weightKg = 4.2,
    boxCount = 1,
    paidAmount = 0,
    dayWon = 1,
    itemIds = listOf("item_h2"), // Akıllı Masa Lambası (Baz ₺290)
    xRayRevealedItemId = "item_h2",
    isOpened = false,
  )

  fun createWelcomeWorkbenchItems(): List<WorkbenchItem> = listOf(
    WorkbenchItem(
      instanceId = "ftue_welcome_item_1",
      catalogItemId = "item_h2",
      sourcePalletName = "Hoş Geldin Kolisi (Bedava)",
      condition = ConditionMultiplier.KIRIK_KIRLI,
      initialDefect = InitialDefect.KIRLI,
      isReplica = false,
      inspected = false,
      isCleaned = false,
      isRepaired = false,
      uvChecked = false,
    ),
  )

  fun createScrapRescuePieces(random: Random = Random.Default): List<ScrapPiece> {
    val shuffledKinds = ScrapKind.entries.shuffled(random)
    val baseSlots = listOf(
      0.26f to 0.18f,
      0.74f to 0.21f,
      0.27f to 0.50f,
      0.73f to 0.52f,
      0.26f to 0.81f,
      0.74f to 0.80f,
    )
    return shuffledKinds.mapIndexed { index, kind ->
      val (baseX, baseY) = baseSlots[index]
      val jitterX = (random.nextFloat() - 0.5f) * 0.08f
      val jitterY = (random.nextFloat() - 0.5f) * 0.07f
      val rotation = (random.nextFloat() - 0.5f) * 14f
      ScrapPiece(
        id = "scrap_${index}_${kind.name}",
        kind = kind,
        xFraction = (baseX + jitterX).coerceIn(0.18f, 0.82f),
        yFraction = (baseY + jitterY).coerceIn(0.14f, 0.86f),
        rotationDeg = rotation,
        collected = false,
      )
    }
  }
}
