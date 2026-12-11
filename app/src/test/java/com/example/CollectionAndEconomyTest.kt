package com.example

import com.example.data.CollectionAndStatsEngine
import com.example.data.GameCatalog
import com.example.data.ShopNegotiationEngine
import com.example.data.UpgradeRules
import com.example.model.CareerStats
import com.example.model.RarityTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CollectionAndEconomyTest {

  @Test
  fun dailyRentScalesWithPlayerLevel() {
    assertEquals(100, ShopNegotiationEngine.dailyRentForLevel(1))
    assertEquals(180, ShopNegotiationEngine.dailyRentForLevel(2))
    assertEquals(300, ShopNegotiationEngine.dailyRentForLevel(3))
    assertEquals(480, ShopNegotiationEngine.dailyRentForLevel(4))
    assertEquals(700, ShopNegotiationEngine.dailyRentForLevel(5))

    val summaryLv3 = ShopNegotiationEngine.buildDailySummary(
      day = 5,
      salesRevenue = 1200,
      itemsSoldCount = 2,
      palletCost = 500,
      fraudFines = 0,
      fraudCatchCount = 0,
      reputationDelta = 0.1,
      currentCash = 2000,
      playerLevel = 3,
    )
    assertEquals(300, summaryLv3.dailyRent)
    assertEquals(400, summaryLv3.netProfit)
  }

  @Test
  fun scrapyardEnforcesDailyLimitWithSingleEmergencyBankruptcyRun() {
    assertTrue(UpgradeRules.canStartScrapRun(dailyScrapRunsUsed = 0, isBankrupt = false))
    assertTrue(UpgradeRules.canStartScrapRun(dailyScrapRunsUsed = 1, isBankrupt = false))
    assertFalse(UpgradeRules.canStartScrapRun(dailyScrapRunsUsed = 2, isBankrupt = false))

    // Truly bankrupt players get 1 emergency run beyond daily limit, then capped
    assertTrue(UpgradeRules.canStartScrapRun(dailyScrapRunsUsed = 2, isBankrupt = true))
    assertFalse(UpgradeRules.canStartScrapRun(dailyScrapRunsUsed = 3, isBankrupt = true))

    assertEquals(2, UpgradeRules.remainingDailyScrapRuns(0))
    assertEquals(1, UpgradeRules.remainingDailyScrapRuns(1))
    assertEquals(0, UpgradeRules.remainingDailyScrapRuns(2))
    assertEquals(0, UpgradeRules.remainingDailyScrapRuns(5))
  }

  @Test
  fun careerStatsAndAchievementsTrackDiscoverySalesTrapsAndClaiming() {
    val legendary = GameCatalog.starterItems.first { it.rarity == RarityTier.EFSANEVI }
    var stats = CareerStats()

    // Open 5 pallets including a legendary item
    repeat(5) {
      stats = CollectionAndStatsEngine.recordPalletOpened(stats, listOf(legendary.id))
    }
    stats = CollectionAndStatsEngine.recordSale(stats, legendary.id, salePrice = 3_200)
    stats = CollectionAndStatsEngine.recordTrapsScrapped(stats, count = 3)
    stats = CollectionAndStatsEngine.recordScrapRunCompleted(stats)
    stats = CollectionAndStatsEngine.recordDayEnded(stats, netProfit = 2_400)

    assertEquals(5, stats.totalPalletsOpened)
    assertEquals(1, stats.totalItemsSold)
    assertEquals(3_200, stats.totalRevenueEarned)
    assertEquals(3_200, stats.bestSingleSalePrice)
    assertEquals(2_400, stats.bestDayNetProfit)
    assertEquals(3, stats.totalTrapsScrapped)
    assertEquals(1, stats.totalScrapRunsCompleted)
    assertTrue(legendary.id in stats.discoveredCatalogIds)

    val eval = CollectionAndStatsEngine.evaluateAchievements(stats).associateBy { it.spec.id }
    assertTrue(eval.getValue("ach_first_sale").isClaimable)
    assertTrue(eval.getValue("ach_box_hunter").isClaimable)
    assertTrue(eval.getValue("ach_rare_finder").isClaimable)
    assertTrue(eval.getValue("ach_legendary_finder").isClaimable)
    assertTrue(eval.getValue("ach_trap_cleaner").isClaimable)
    assertFalse(eval.getValue("ach_scrap_master").isClaimable)
    assertEquals(5, CollectionAndStatsEngine.claimableCount(stats))
    assertEquals(5, CollectionAndStatsEngine.unlockedCount(stats))

    // Claiming reduces claimable count cleanly while keeping unlocked trophy count intact
    stats = CollectionAndStatsEngine.markAchievementClaimed(stats, "ach_first_sale", rewardCash = 250)
    assertEquals(4, CollectionAndStatsEngine.claimableCount(stats))
    assertEquals(5, CollectionAndStatsEngine.unlockedCount(stats))
    assertEquals(3_450, stats.totalEarnings)
    val afterClaim = CollectionAndStatsEngine.evaluateAchievements(stats).first { it.spec.id == "ach_first_sale" }
    assertTrue(afterClaim.claimed)
    assertFalse(afterClaim.isClaimable)
  }

  @Test
  fun trophyRoomTracksRareFindsTotalEarningsAndCompletedQuests() {
    val common = GameCatalog.starterItems.first { it.rarity == RarityTier.YAYGIN }
    val trap = GameCatalog.starterItems.first { it.rarity == RarityTier.TUZAK }
    val rare = GameCatalog.starterItems.first { it.rarity == RarityTier.NADIR }
    val epic = GameCatalog.starterItems.first { it.rarity == RarityTier.EPIK }
    val legendary = GameCatalog.starterItems.first { it.rarity == RarityTier.EFSANEVI }

    var stats = CareerStats()
    // Only NADIR, EPIK, EFSANEVI should count toward totalRareFinds
    stats = CollectionAndStatsEngine.recordPalletOpened(
      stats,
      listOf(common.id, trap.id, rare.id, epic.id, legendary.id),
    )
    assertEquals(3, stats.totalRareFinds)

    stats = CollectionAndStatsEngine.recordPalletOpened(stats, listOf(rare.id, epic.id))
    assertEquals(5, stats.totalRareFinds)

    // Complete 5 daily quests with cash rewards and accumulate mixed earnings
    repeat(5) {
      stats = CollectionAndStatsEngine.recordQuestCompleted(stats, rewardCash = 400)
    }
    stats = CollectionAndStatsEngine.recordSale(stats, legendary.id, salePrice = 6_500)
    stats = CollectionAndStatsEngine.recordScrapRunCompleted(stats, rewardCash = 300)
    stats = CollectionAndStatsEngine.recordTrapsScrapped(stats, count = 2, rewardCash = 120)
    stats = CollectionAndStatsEngine.recordBonusEarnings(stats, cashEarned = 1_100)

    assertEquals(5, stats.totalQuestsCompleted)
    assertEquals(10_020, stats.totalEarnings)

    val eval = CollectionAndStatsEngine.evaluateAchievements(stats).associateBy { it.spec.id }
    assertTrue(eval.getValue("ach_rare_finder").isUnlocked)
    assertTrue(eval.getValue("ach_quest_master").isUnlocked)
    assertTrue(eval.getValue("ach_revenue_10k").isUnlocked)
    assertTrue(eval.getValue("ach_collector_5").isUnlocked)
  }
}
