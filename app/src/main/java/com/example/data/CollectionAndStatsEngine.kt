package com.example.data

import com.example.model.AchievementProgress
import com.example.model.AchievementSpec
import com.example.model.CareerStats
import com.example.model.CatalogItem
import com.example.model.RarityTier
import com.example.model.TrophyTier

/**
 * Pure game engine managing the Trophy Room, Achievements, Loot Collection Album, and Career Statistics.
 */
object CollectionAndStatsEngine {

  val achievements: List<AchievementSpec> = listOf(
    AchievementSpec(
      id = "ach_first_sale",
      title = "İlk Vurgun",
      subtitle = "Dükkânda ilk ürününü sat",
      targetValue = 1,
      rewardCash = 250,
      tier = TrophyTier.BRONZ,
    ),
    AchievementSpec(
      id = "ach_trap_cleaner",
      title = "Tuzak Ayıklayıcı",
      subtitle = "3 tuzak ürünü hurdaya çevir",
      targetValue = 3,
      rewardCash = 350,
      tier = TrophyTier.BRONZ,
    ),
    AchievementSpec(
      id = "ach_box_hunter",
      title = "Koli Avcısı",
      subtitle = "Toplam 5 palet kolisi aç",
      targetValue = 5,
      rewardCash = 400,
      rewardTickets = 1,
      tier = TrophyTier.BRONZ,
    ),
    AchievementSpec(
      id = "ach_scrap_master",
      title = "Hurdalık Müdavimi",
      subtitle = "3 hurda toplama seansı tamamla",
      targetValue = 3,
      rewardCash = 450,
      tier = TrophyTier.GUMUS,
    ),
    AchievementSpec(
      id = "ach_collector_5",
      title = "Meraklı Koleksiyoncu",
      subtitle = "Albümde 5 farklı ürün keşfet",
      targetValue = 5,
      rewardCash = 500,
      tier = TrophyTier.GUMUS,
    ),
    AchievementSpec(
      id = "ach_rare_finder",
      title = "Nadir Kargo Avcısı",
      subtitle = "5 adet Nadir, Epik veya Efsanevi kargo bul",
      targetValue = 5,
      rewardCash = 750,
      rewardTickets = 1,
      tier = TrophyTier.GUMUS,
    ),
    AchievementSpec(
      id = "ach_quest_master",
      title = "Görev Uzmanı",
      subtitle = "Toplam 5 günlük görev tamamla",
      targetValue = 5,
      rewardCash = 800,
      rewardTickets = 1,
      tier = TrophyTier.ALTIN,
    ),
    AchievementSpec(
      id = "ach_legendary_finder",
      title = "Efsane Avcısı",
      subtitle = "En az 1 Efsanevi kargo keşfet",
      targetValue = 1,
      rewardCash = 1_000,
      rewardTickets = 2,
      tier = TrophyTier.ALTIN,
    ),
    AchievementSpec(
      id = "ach_revenue_10k",
      title = "Depo Patronu",
      subtitle = "Toplam ₺10.000 kazanca ulaş",
      targetValue = 10_000,
      rewardCash = 1_200,
      rewardTickets = 1,
      tier = TrophyTier.ALTIN,
    ),
    AchievementSpec(
      id = "ach_collector_all",
      title = "Tam Katalog Ustası",
      subtitle = "Katalogdaki tüm ürünleri keşfet",
      targetValue = GameCatalog.starterItems.size,
      rewardCash = 2_500,
      rewardTickets = 3,
      tier = TrophyTier.EFSANEVI,
    ),
  )

  fun evaluateAchievements(
    stats: CareerStats,
    catalog: List<CatalogItem> = GameCatalog.starterItems,
  ): List<AchievementProgress> {
    val legendaryIds = catalog.filter { it.rarity == RarityTier.EFSANEVI }.map { it.id }.toSet()
    val discoveredLegendaryCount = stats.discoveredCatalogIds.count { it in legendaryIds }
    val validCatalogIds = catalog.map { it.id }.toSet()
    val discoveredCount = stats.discoveredCatalogIds.count { it in validCatalogIds }
    val effectiveTotalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned)

    return achievements.map { spec ->
      val current = when (spec.id) {
        "ach_first_sale" -> stats.totalItemsSold
        "ach_box_hunter" -> stats.totalPalletsOpened
        "ach_collector_5" -> discoveredCount
        "ach_rare_finder" -> stats.totalRareFinds
        "ach_quest_master" -> stats.totalQuestsCompleted
        "ach_legendary_finder" -> discoveredLegendaryCount
        "ach_trap_cleaner" -> stats.totalTrapsScrapped
        "ach_scrap_master" -> stats.totalScrapRunsCompleted
        "ach_revenue_10k" -> effectiveTotalEarnings
        "ach_collector_all" -> discoveredCount
        else -> 0
      }
      AchievementProgress(
        spec = spec,
        currentValue = current,
        claimed = spec.id in stats.claimedAchievementIds,
      )
    }
  }

  fun claimableCount(
    stats: CareerStats,
    catalog: List<CatalogItem> = GameCatalog.starterItems,
  ): Int = evaluateAchievements(stats, catalog).count { it.isClaimable }

  fun unlockedCount(
    stats: CareerStats,
    catalog: List<CatalogItem> = GameCatalog.starterItems,
  ): Int = evaluateAchievements(stats, catalog).count { it.isUnlocked }

  fun findAchievement(id: String): AchievementSpec? =
    achievements.firstOrNull { it.id == id }

  fun recordPalletOpened(
    stats: CareerStats,
    revealedCatalogIds: Collection<String>,
    catalogById: Map<String, CatalogItem> = GameCatalog.starterItems.associateBy { it.id },
  ): CareerStats {
    val rareFindsInBox = revealedCatalogIds.count { id ->
      val rarity = catalogById[id]?.rarity
      rarity == RarityTier.NADIR || rarity == RarityTier.EPIK || rarity == RarityTier.EFSANEVI
    }
    return stats.copy(
      discoveredCatalogIds = stats.discoveredCatalogIds + revealedCatalogIds,
      totalPalletsOpened = stats.totalPalletsOpened + 1,
      totalRareFinds = stats.totalRareFinds + rareFindsInBox,
    )
  }

  fun recordSale(
    stats: CareerStats,
    catalogId: String,
    salePrice: Int,
  ): CareerStats {
    val safePrice = salePrice.coerceAtLeast(0)
    return stats.copy(
      discoveredCatalogIds = stats.discoveredCatalogIds + catalogId,
      totalItemsSold = stats.totalItemsSold + 1,
      totalRevenueEarned = stats.totalRevenueEarned + safePrice,
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safePrice,
      bestSingleSalePrice = maxOf(stats.bestSingleSalePrice, safePrice),
    )
  }

  fun recordBonusEarnings(
    stats: CareerStats,
    cashEarned: Int,
  ): CareerStats {
    val safe = cashEarned.coerceAtLeast(0)
    return stats.copy(
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safe,
    )
  }

  fun recordQuestCompleted(
    stats: CareerStats,
    rewardCash: Int = 0,
  ): CareerStats {
    val safe = rewardCash.coerceAtLeast(0)
    return stats.copy(
      totalQuestsCompleted = stats.totalQuestsCompleted + 1,
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safe,
    )
  }

  fun recordFraudCaught(stats: CareerStats): CareerStats =
    stats.copy(totalFraudsCaught = stats.totalFraudsCaught + 1)

  fun recordDayEnded(stats: CareerStats, netProfit: Int): CareerStats =
    stats.copy(bestDayNetProfit = maxOf(stats.bestDayNetProfit, netProfit))

  fun recordTrapsScrapped(stats: CareerStats, count: Int, rewardCash: Int = 0): CareerStats {
    val safe = rewardCash.coerceAtLeast(0)
    return stats.copy(
      totalTrapsScrapped = stats.totalTrapsScrapped + count.coerceAtLeast(0),
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safe,
    )
  }

  fun recordScrapRunCompleted(stats: CareerStats, rewardCash: Int = 0): CareerStats {
    val safe = rewardCash.coerceAtLeast(0)
    return stats.copy(
      totalScrapRunsCompleted = stats.totalScrapRunsCompleted + 1,
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safe,
    )
  }

  fun markAchievementClaimed(
    stats: CareerStats,
    achievementId: String,
    rewardCash: Int = 0,
  ): CareerStats {
    val safe = rewardCash.coerceAtLeast(0)
    return stats.copy(
      claimedAchievementIds = stats.claimedAchievementIds + achievementId,
      totalEarnings = maxOf(stats.totalEarnings, stats.totalRevenueEarned) + safe,
    )
  }
}
