package com.example

import com.example.data.ShopNegotiationEngine
import com.example.data.UpgradeRules
import com.example.model.UpgradeLevels
import com.example.model.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpgradeAndRescueTest {

  @Test
  fun upgradeCostLadders_matchExactPromptPricesAcrossAllFiveLevels() {
    assertEquals(listOf(600, 1_800, 4_500, 10_000), UpgradeRules.allCostsFor(UpgradeType.RAF_KAPASITESI))
    assertEquals(listOf(500, 1_500, 3_800, 8_500), UpgradeRules.allCostsFor(UpgradeType.TEMIZLIK_TAMIR_KITI))
    assertEquals(listOf(750, 2_200, 5_000, 12_000), UpgradeRules.allCostsFor(UpgradeType.SAHTE_TESPIT_ARACI))
    assertEquals(listOf(2_500, 6_000, 11_000, 20_000), UpgradeRules.allCostsFor(UpgradeType.KASIYER_YARDIMCI))

    UpgradeType.entries.forEach { type ->
      assertNull("Level 5 should have no further cost for $type", UpgradeRules.nextLevelCost(type, 5))
    }
  }

  @Test
  fun upgradeEffects_scaleShelfCapacityKitSpeedUvAutoAndCashier() {
    assertEquals(4, UpgradeRules.maxShelfCapacity(UpgradeLevels(shelfCapacityLevel = 1)))
    assertEquals(20, UpgradeRules.maxShelfCapacity(UpgradeLevels(shelfCapacityLevel = 5)))

    assertTrue(UpgradeRules.cleaningBrushRadiusDp(5) > UpgradeRules.cleaningBrushRadiusDp(1))
    assertEquals(3, UpgradeRules.requiredRepairPoints(1))
    assertEquals(1, UpgradeRules.requiredRepairPoints(5))

    assertTrue(UpgradeRules.uvBeamRadiusDp(4) > UpgradeRules.uvBeamRadiusDp(1))
    assertFalse(UpgradeRules.isAutoUvUnlocked(4))
    assertTrue(UpgradeRules.isAutoUvUnlocked(5))

    assertTrue(UpgradeRules.cashierPatienceDropScale(5) < UpgradeRules.cashierPatienceDropScale(1))
    assertTrue(UpgradeRules.cashierOfferBonus(5) > UpgradeRules.cashierOfferBonus(1))
    assertEquals(4, ShopNegotiationEngine.buildCustomerQueue(cashierLevel = 1).size)
    assertEquals(6, ShopNegotiationEngine.buildCustomerQueue(cashierLevel = 5).size)
  }

  @Test
  fun bankruptcyRescue_triggersOnlyBelow550WithEmptyShelf() {
    assertTrue(UpgradeRules.isBankruptcyRescueAvailable(cash = 549, shelfItemCount = 0))
    assertTrue(UpgradeRules.isBankruptcyRescueAvailable(cash = 0, shelfItemCount = 0))
    assertFalse(UpgradeRules.isBankruptcyRescueAvailable(cash = 550, shelfItemCount = 0))
    assertFalse(UpgradeRules.isBankruptcyRescueAvailable(cash = 200, shelfItemCount = 1))
    assertEquals(300, UpgradeRules.SCRAP_RESCUE_REWARD)
  }

  @Test
  fun welcomePallet_isFreeAndProducesAuthenticCleanableTutorialItem() {
    val welcome = UpgradeRules.createWelcomePallet()
    assertEquals(0, welcome.paidAmount)
    assertFalse(welcome.isOpened)
    assertEquals(1, welcome.itemIds.size)

    val items = UpgradeRules.createWelcomeWorkbenchItems()
    assertEquals(1, items.size)
    assertFalse(items.first().isReplica)
    assertFalse(items.first().isCleaned)
  }

  @Test
  fun scrapRescueMiniGame_generatesSixInBoundsPiecesTotaling300Try() {
    val pieces = UpgradeRules.createScrapRescuePieces(kotlin.random.Random(42))
    assertEquals(6, pieces.size)
    assertEquals(6, pieces.map { it.id }.toSet().size)
    pieces.forEach { piece ->
      assertTrue(piece.xFraction in 0.15f..0.85f)
      assertTrue(piece.yFraction in 0.12f..0.88f)
      assertFalse(piece.collected)
    }

    val initialState = com.example.model.ActiveScrapRescueState(pieces = pieces)
    assertEquals(300, initialState.totalReward)
    assertEquals(0, initialState.earnedReward)
    assertFalse(initialState.isComplete)

    val halfState = initialState.copy(
      pieces = pieces.mapIndexed { idx, p -> if (idx < 3) p.copy(collected = true) else p },
    )
    assertEquals(3, halfState.collectedCount)
    assertEquals(150, halfState.earnedReward)
    assertFalse(halfState.isComplete)

    val completedState = initialState.copy(pieces = pieces.map { it.copy(collected = true) })
    assertEquals(6, completedState.collectedCount)
    assertEquals(300, completedState.earnedReward)
    assertTrue(completedState.isComplete)
  }
}
