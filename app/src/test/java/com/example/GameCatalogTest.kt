package com.example

import com.example.data.GameCatalog
import com.example.model.GameState
import com.example.model.ItemCategory
import com.example.model.RarityTier
import com.example.ui.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCatalogTest {

  @Test
  fun initialGameState_matchesEconomyDefaults() {
    val state = GameState()
    assertEquals(1000, state.cash)
    assertEquals(3, state.customsTickets)
    assertEquals(3.0, state.reputation, 0.001)
    assertEquals(1, state.day)
    assertEquals("₺1.000", Formatters.formatTry(state.cash))
  }

  @Test
  fun multipliers_matchExactFiveValues() {
    assertEquals(5, GameCatalog.conditionMultipliers.size)
    val byId = GameCatalog.conditionMultipliers.associateBy { it.id }
    assertEquals(0.40, byId.getValue("broken_dirty").multiplier, 0.0001)
    assertEquals(0.75, byId.getValue("cleaned").multiplier, 0.0001)
    assertEquals(1.25, byId.getValue("flawless").multiplier, 0.0001)
    assertEquals(1.50, byId.getValue("certified").multiplier, 0.0001)
    assertEquals(0.25, byId.getValue("replica").multiplier, 0.0001)
  }

  @Test
  fun pallets_matchFourTiersAndSumToHundredPercent() {
    assertEquals(4, GameCatalog.pallets.size)
    GameCatalog.pallets.forEach { pallet ->
      val totalChance =
        pallet.trapChance +
          pallet.commonChance +
          pallet.rareChance +
          pallet.epicChance +
          pallet.legendaryChance
      assertEquals("Sum for ${pallet.name}", 100, totalChance)
    }
    assertEquals(listOf(550, 1150, 2400, 5600), GameCatalog.pallets.map { it.price })
    assertEquals(listOf(1, 3, 6, 10), GameCatalog.pallets.map { it.requiredLevel })
  }

  @Test
  fun starterItems_coverTwentyItemsFiveCategoriesAndAllRarities() {
    assertEquals(20, GameCatalog.starterItems.size)
    val categories = GameCatalog.starterItems.map { it.category }.toSet()
    assertEquals(ItemCategory.entries.toSet(), categories)

    val rarities = GameCatalog.starterItems.map { it.rarity }.toSet()
    assertEquals(RarityTier.entries.toSet(), rarities)

    assertTrue(GameCatalog.starterItems.all { it.baseValue > 0 && it.fakeRiskPercent in 1..100 })
  }
}
