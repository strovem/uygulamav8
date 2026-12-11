package com.example

import com.example.data.AuctionEngine
import com.example.data.PalletGenerator
import com.example.model.AuctionOutcome
import com.example.model.ConditionMultiplier
import com.example.model.RivalArchetype
import com.example.model.WonPallet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AuctionAndPalletTest {

  @Test
  fun generateDailyOffers_createsThreeLevelAppropriateOffersWithClues() {
    val offers = PalletGenerator.generateDailyOffers(day = 1, playerLevel = 1, random = Random(42))
    assertEquals(3, offers.size)
    offers.forEach { offer ->
      assertEquals(1, offer.requiredLevel)
      assertEquals(400, offer.openingBid) // 70% of 550 rounded to nearest 50
      assertTrue(offer.weightKg > 4.5)
      assertTrue(offer.originStamp.isNotBlank())
      assertTrue(offer.boxCount in 3..4)
      assertEquals(offer.boxCount, offer.hiddenItemIds.size)
    }
  }

  @Test
  fun xRayPreview_picksItemGuaranteedInsidePallet() {
    val offer = PalletGenerator.generateDailyOffers(day = 1, playerLevel = 1, random = Random(7)).first()
    val previewId = PalletGenerator.pickXRayPreviewItemId(offer, random = Random(7))
    assertTrue(previewId in offer.hiddenItemIds)
  }

  @Test
  fun auctionEngine_hasThreeRivals_resets5sTimerOnBid_andWinsAtZero() {
    val offer = PalletGenerator.generateDailyOffers(day = 1, playerLevel = 1, random = Random(12)).first()
    val initial = AuctionEngine.createAuction(offer, random = Random(12))

    assertEquals(3, initial.rivals.size)
    assertEquals(
      setOf(
        RivalArchetype.TEMKINLI_ESNAF,
        RivalArchetype.AGRESIF_KOLEKSIYONCU,
        RivalArchetype.BLOFCU_TUCCAR,
      ),
      initial.rivals.map { it.archetype }.toSet(),
    )
    assertEquals(AuctionEngine.BID_TIMER_MS, initial.timeRemainingMs)

    val ticked = AuctionEngine.tickTimer(initial, 2_000L)
    assertEquals(3_000L, ticked.timeRemainingMs)

    val afterBid50 = AuctionEngine.placePlayerBid(ticked, increment = 50, playerCash = 1000)
    assertEquals(offer.openingBid + 50, afterBid50.currentBid)
    assertTrue(afterBid50.isPlayerLeading)
    assertEquals(AuctionEngine.BID_TIMER_MS, afterBid50.timeRemainingMs)

    val afterBid150 = AuctionEngine.placePlayerBid(afterBid50, increment = 150, playerCash = 1000)
    assertEquals(offer.openingBid + 200, afterBid150.currentBid)

    val finished = AuctionEngine.tickTimer(afterBid150, 5_000L)
    assertEquals(AuctionOutcome.PLAYER_WON, finished.outcome)
    assertEquals(0L, finished.timeRemainingMs)
  }

  @Test
  fun auctionEngine_withdrawEndsAuctionForRival() {
    val offer = PalletGenerator.generateDailyOffers(day = 1, playerLevel = 1, random = Random(3)).first()
    val initial = AuctionEngine.createAuction(offer, random = Random(3))
    val withdrawn = AuctionEngine.withdrawPlayer(initial)
    assertEquals(AuctionOutcome.PLAYER_WITHDREW, withdrawn.outcome)
    assertFalse(withdrawn.isPlayerLeading)
  }

  @Test
  fun openWonPallet_createsBrokenDirtyWorkbenchItemsWithInitialDefect() {
    val offer = PalletGenerator.generateDailyOffers(day = 1, playerLevel = 1, random = Random(99)).first()
    val won = WonPallet(
      id = "won_1",
      palletSpecId = offer.palletSpecId,
      palletName = offer.palletName,
      originStamp = offer.originStamp,
      weightKg = offer.weightKg,
      boxCount = offer.boxCount,
      paidAmount = 500,
      dayWon = 1,
      itemIds = offer.hiddenItemIds,
      isOpened = false,
    )
    val items = PalletGenerator.openWonPalletToWorkbenchItems(won, random = Random(99))
    assertEquals(offer.hiddenItemIds.size, items.size)
    assertTrue(items.all { it.condition == ConditionMultiplier.KIRIK_KIRLI })
    assertTrue(items.all { it.initialDefect in com.example.model.InitialDefect.entries })

    val unboxing = com.example.model.ActiveUnboxingState(
      wonPallet = won,
      preparedItems = items,
      tapeProgress = 1f,
      isBoxOpen = true,
      revealedCount = 1,
    )
    assertEquals(items.first(), unboxing.currentHighlightedItem)
    assertFalse(unboxing.allRevealed)
  }
}
