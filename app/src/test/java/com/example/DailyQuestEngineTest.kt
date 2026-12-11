package com.example

import com.example.data.DailyQuestEngine
import com.example.model.DailyQuestType
import com.example.model.ItemCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuestEngineTest {

  @Test
  fun dayOneGeneratesThreeDistinctQuestsIncludingElectronicsAndScrap() {
    val quests = DailyQuestEngine.generateDailyQuests(day = 1, playerLevel = 1)
    assertEquals(3, quests.size)
    assertEquals(3, quests.map { it.type }.toSet().size)

    val sellQuest = quests.first { it.type == DailyQuestType.SELL_CATEGORY }
    assertEquals(ItemCategory.ELEKTRONIK, sellQuest.targetCategory)
    assertTrue(sellQuest.rewardCash > 0)

    val scrapQuest = quests.first { it.type == DailyQuestType.COLLECT_SCRAP }
    assertEquals(6, scrapQuest.targetCount)
    assertTrue(scrapQuest.rewardTickets >= 1)
  }

  @Test
  fun dailyQuestsRefreshAcrossDaysAndScaleRewardsWithLevel() {
    val day1 = DailyQuestEngine.generateDailyQuests(day = 1, playerLevel = 1)
    val day2 = DailyQuestEngine.generateDailyQuests(day = 2, playerLevel = 1)
    val day3High = DailyQuestEngine.generateDailyQuests(day = 3, playerLevel = 5)

    assertNotEquals(day1.map { it.id }, day2.map { it.id })
    assertEquals(3, day2.map { it.type }.toSet().size)
    assertEquals(3, day3High.map { it.type }.toSet().size)
    assertTrue(DailyQuestEngine.allQuestsBonusCash(5) > DailyQuestEngine.allQuestsBonusCash(1))
  }

  @Test
  fun progressHooksIncrementAndClampCorrectly() {
    var quests = DailyQuestEngine.generateDailyQuests(day = 1, playerLevel = 1)

    // Selling unrelated category shouldn't increment electronics sale quest
    quests = DailyQuestEngine.onItemSold(quests, ItemCategory.EV_YASAM, salePrice = 300)
    assertEquals(0, quests.first { it.type == DailyQuestType.SELL_CATEGORY }.progress)

    // Selling electronics completes the Day 1 electronics quest
    quests = DailyQuestEngine.onItemSold(quests, ItemCategory.ELEKTRONIK, salePrice = 450)
    val sellQuest = quests.first { it.type == DailyQuestType.SELL_CATEGORY }
    assertTrue(sellQuest.isCompleted)
    assertTrue(sellQuest.isClaimable)

    // Collecting 6 scrap pieces completes the scrap quest and clamps at target
    quests = DailyQuestEngine.onScrapCollected(quests, pieceCount = 6)
    quests = DailyQuestEngine.onScrapCollected(quests, pieceCount = 6)
    val scrapQuest = quests.first { it.type == DailyQuestType.COLLECT_SCRAP }
    assertEquals(scrapQuest.targetCount, scrapQuest.progress)
    assertTrue(scrapQuest.isClaimable)

    // Cleaning 2 items completes clean quest
    quests = DailyQuestEngine.onItemCleaned(quests)
    assertFalse(quests.first { it.type == DailyQuestType.CLEAN_ITEMS }.isCompleted)
    quests = DailyQuestEngine.onItemCleaned(quests)
    assertTrue(quests.first { it.type == DailyQuestType.CLEAN_ITEMS }.isCompleted)

    // All-3 bonus only unlocks once all 3 quests are claimed
    assertFalse(DailyQuestEngine.canClaimAllBonus(quests, bonusAlreadyClaimed = false))
    val claimedAll = quests.map { it.copy(claimed = true) }
    assertTrue(DailyQuestEngine.canClaimAllBonus(claimedAll, bonusAlreadyClaimed = false))
    assertFalse(DailyQuestEngine.canClaimAllBonus(claimedAll, bonusAlreadyClaimed = true))
  }
}
