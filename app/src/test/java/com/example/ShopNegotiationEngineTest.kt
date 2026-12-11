package com.example

import com.example.data.GameCatalog
import com.example.data.ShopNegotiationEngine
import com.example.model.ConditionMultiplier
import com.example.model.CustomerArchetype
import com.example.model.NegotiationOutcome
import com.example.model.ShelfListingMode
import com.example.model.ShopShelfItem
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopNegotiationEngineTest {

  private val catalogById = GameCatalog.starterItems.associateBy { it.id }

  private fun sampleShelfItem(
    listedPrice: Int = 500,
    pricePercent: Int = 100,
    listingMode: ShelfListingMode = ShelfListingMode.STANDARD,
    isActuallyReplica: Boolean = false,
  ): ShopShelfItem = ShopShelfItem(
    instanceId = "shelf_1",
    catalogItemId = GameCatalog.starterItems.first().id,
    sourcePalletName = "İade Karışık Koli",
    condition = ConditionMultiplier.TEMIZLENMIS,
    listingMode = listingMode,
    listedPrice = listedPrice,
    pricePercent = pricePercent,
    isActuallyReplica = isActuallyReplica,
    dayListed = 1,
  )

  @Test
  fun pricePercentClampingAndAskingPrice_respects80To140Range() {
    assertEquals(80, ShopNegotiationEngine.clampPricePercent(50))
    assertEquals(140, ShopNegotiationEngine.clampPricePercent(200))
    assertEquals(115, ShopNegotiationEngine.clampPricePercent(115))

    val low = sampleShelfItem(listedPrice = 500, pricePercent = 80)
    val high = sampleShelfItem(listedPrice = 500, pricePercent = 140)
    assertEquals(400, low.askingPrice)
    assertEquals(700, high.askingPrice)
  }

  @Test
  fun startShopSession_queuesAllFourCustomerArchetypesInOrder() {
    val shelf = listOf(sampleShelfItem())
    val session = ShopNegotiationEngine.startShopSession(
      shelfItems = shelf,
      catalogById = catalogById,
      reputation = 3.0,
      random = Random(7),
    )
    assertNotNull(session)
    val allArchetypes = listOf(session!!.currentNegotiation.archetype) + session.remainingArchetypes
    assertEquals(
      listOf(
        CustomerArchetype.PAZARLIKCI,
        CustomerArchetype.ACELECI,
        CustomerArchetype.KOLEKSIYONCU,
        CustomerArchetype.SUPHECI_UZMAN,
      ),
      allArchetypes,
    )
    assertEquals(4, session.totalPlannedCustomers)
  }

  @Test
  fun submitCounterOffer_enforcesMaxThreeRoundsAndReducesPatience() {
    val item = sampleShelfItem(listedPrice = 500, pricePercent = 130)
    val catalog = catalogById[item.catalogItemId]!!
    var neg = ShopNegotiationEngine.createNegotiation(
      customerIndex = 1,
      totalCustomers = 4,
      archetype = CustomerArchetype.PAZARLIKCI,
      shelfItem = item,
      catalogItem = catalog,
      reputation = 3.0,
      random = Random(11),
    )
    assertEquals(1, neg.round)
    assertEquals(100, neg.patience)

    // Repeatedly demand well above customer ceiling -> patience drops and walks out by round 3
    var iterations = 0
    while (neg.outcome == NegotiationOutcome.IN_PROGRESS && iterations < 5) {
      val prevPatience = neg.patience
      neg = ShopNegotiationEngine.submitCounterOffer(
        negotiation = neg,
        counterPrice = neg.maxWillingPrice + 250,
        random = Random(11 + iterations),
      )
      assertTrue(neg.patience < prevPatience)
      assertTrue(neg.round <= 3)
      iterations++
    }
    assertEquals(NegotiationOutcome.WALKED_OUT, neg.outcome)
    assertTrue(iterations <= 3)
  }

  @Test
  fun fraudDetection_triggersZeroForLabeledReplicaAndPenalizesRiskyFakeWhenCaught() {
    val honestReplica = sampleShelfItem(
      listedPrice = 200,
      listingMode = ShelfListingMode.LABELED_REPLICA,
      isActuallyReplica = true,
    )
    val riskyFake = sampleShelfItem(
      listedPrice = 800,
      pricePercent = 120,
      listingMode = ShelfListingMode.RISKY_AS_ORIGINAL,
      isActuallyReplica = true,
    )
    val catalog = catalogById[riskyFake.catalogItemId]!!

    val honestNeg = ShopNegotiationEngine.createNegotiation(
      customerIndex = 4,
      totalCustomers = 4,
      archetype = CustomerArchetype.SUPHECI_UZMAN,
      shelfItem = honestReplica,
      catalogItem = catalog,
      reputation = 3.0,
      random = Random(1),
    )
    assertEquals(0, ShopNegotiationEngine.computeFraudCatchChancePercent(honestNeg))

    val riskyNeg = ShopNegotiationEngine.createNegotiation(
      customerIndex = 4,
      totalCustomers = 4,
      archetype = CustomerArchetype.SUPHECI_UZMAN,
      shelfItem = riskyFake,
      catalogItem = catalog,
      reputation = 3.0,
      random = Random(1),
    )
    assertEquals(95, ShopNegotiationEngine.computeFraudCatchChancePercent(riskyNeg))

    // Find a deterministic seed where roll < 95 (almost all seeds) to verify penalty values
    val caught = ShopNegotiationEngine.finalizeDealWithFraudCheck(
      negotiation = riskyNeg,
      agreedPrice = 800,
      random = Random(2),
    )
    assertEquals(NegotiationOutcome.CAUGHT_FRAUD, caught.outcome)
    assertEquals(-0.3, caught.reputationDelta, 0.0001)
    assertEquals(280, caught.fraudFineAmount)
  }

  @Test
  fun buildDailySummary_computesNetProfitWithDailyRent100() {
    val summary = ShopNegotiationEngine.buildDailySummary(
      day = 2,
      salesRevenue = 1450,
      itemsSoldCount = 3,
      palletCost = 550,
      fraudFines = 150,
      fraudCatchCount = 1,
      reputationDelta = -0.3,
      currentCash = 1200,
    )
    assertEquals(100, summary.dailyRent)
    assertEquals(650, summary.netProfit) // 1450 - 550 - 100 - 150
    assertEquals(1100, summary.cashAfterRent) // 1200 - 100
  }
}
