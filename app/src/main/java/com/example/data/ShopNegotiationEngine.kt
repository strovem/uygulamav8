package com.example.data

import com.example.model.ActiveCustomerNegotiation
import com.example.model.ActiveShopSession
import com.example.model.CatalogItem
import com.example.model.CustomerArchetype
import com.example.model.DailyFinanceSummary
import com.example.model.NegotiationOutcome
import com.example.model.RarityTier
import com.example.model.ShelfListingMode
import com.example.model.ShopShelfItem
import kotlin.math.roundToInt
import kotlin.random.Random

object ShopNegotiationEngine {

  const val MIN_PRICE_PERCENT: Int = 80
  const val MAX_PRICE_PERCENT: Int = 140
  const val MAX_ROUNDS: Int = 3
  const val DAILY_RENT: Int = 100
  const val FRAUD_REPUTATION_PENALTY: Double = -0.3
  const val CERTIFIED_REPUTATION_BONUS: Double = 0.1

  fun dailyRentForLevel(playerLevel: Int): Int = when (playerLevel.coerceAtLeast(1)) {
    1 -> DAILY_RENT
    2 -> 180
    3 -> 300
    4 -> 480
    else -> 700
  }

  fun clampPricePercent(percent: Int): Int =
    percent.coerceIn(MIN_PRICE_PERCENT, MAX_PRICE_PERCENT)

  fun buildCustomerQueue(cashierLevel: Int = 1): List<CustomerArchetype> {
    val base = listOf(
      CustomerArchetype.PAZARLIKCI,
      CustomerArchetype.ACELECI,
      CustomerArchetype.KOLEKSIYONCU,
      CustomerArchetype.SUPHECI_UZMAN,
    )
    val count = UpgradeRules.dailyShopCustomerCount(cashierLevel)
    return when {
      count >= 6 -> base + listOf(CustomerArchetype.ACELECI, CustomerArchetype.KOLEKSIYONCU)
      count == 5 -> base + listOf(CustomerArchetype.KOLEKSIYONCU)
      else -> base
    }
  }

  fun startShopSession(
    shelfItems: List<ShopShelfItem>,
    catalogById: Map<String, CatalogItem>,
    reputation: Double,
    cashierLevel: Int = 1,
    random: Random = Random.Default,
  ): ActiveShopSession? {
    if (shelfItems.isEmpty()) return null
    val queue = buildCustomerQueue(cashierLevel)
    val firstArchetype = queue.first()
    val chosenItem = pickItemForCustomer(firstArchetype, shelfItems, catalogById, random)
    val catalogItem = catalogById[chosenItem.catalogItemId] ?: GameCatalog.starterItems.first()
    val negotiation = createNegotiation(
      customerIndex = 1,
      totalCustomers = queue.size,
      archetype = firstArchetype,
      shelfItem = chosenItem,
      catalogItem = catalogItem,
      reputation = reputation,
      cashierLevel = cashierLevel,
      random = random,
    )
    return ActiveShopSession(
      remainingArchetypes = queue.drop(1),
      currentNegotiation = negotiation,
      customersServed = 0,
      totalPlannedCustomers = queue.size,
    )
  }

  fun pickItemForCustomer(
    archetype: CustomerArchetype,
    shelfItems: List<ShopShelfItem>,
    catalogById: Map<String, CatalogItem>,
    random: Random = Random.Default,
  ): ShopShelfItem {
    if (shelfItems.size == 1) return shelfItems.first()

    return when (archetype) {
      CustomerArchetype.KOLEKSIYONCU -> {
        shelfItems.maxByOrNull { item ->
          val rarity = catalogById[item.catalogItemId]?.rarity?.sortOrder ?: 0
          rarity * 1000 + item.marketValue
        } ?: shelfItems.first()
      }
      CustomerArchetype.SUPHECI_UZMAN -> {
        shelfItems.maxByOrNull { item ->
          val riskyWeight = if (item.listingMode == ShelfListingMode.RISKY_AS_ORIGINAL) 600 else 0
          val certWeight = if (item.listingMode == ShelfListingMode.CERTIFIED_ORIGINAL) 350 else 0
          riskyWeight + certWeight + item.askingPrice
        } ?: shelfItems.first()
      }
      CustomerArchetype.PAZARLIKCI -> {
        shelfItems[random.nextInt(shelfItems.size)]
      }
      CustomerArchetype.ACELECI -> {
        // Aceleci prefers reasonably priced items
        shelfItems.minByOrNull { it.pricePercent } ?: shelfItems.first()
      }
    }
  }

  fun createNegotiation(
    customerIndex: Int,
    totalCustomers: Int,
    archetype: CustomerArchetype,
    shelfItem: ShopShelfItem,
    catalogItem: CatalogItem,
    reputation: Double,
    cashierLevel: Int = 1,
    random: Random = Random.Default,
  ): ActiveCustomerNegotiation {
    val market = shelfItem.marketValue.coerceAtLeast(20)
    val asking = shelfItem.askingPrice.coerceAtLeast(20)
    // Higher shop reputation & Cashier Helper boost customer willingness
    val cashierBonus = UpgradeRules.cashierOfferBonus(cashierLevel)
    val repFactor = 1.0 + ((reputation - 3.0) * 0.04).coerceIn(-0.08, 0.08) + cashierBonus

    val isRarePlus = catalogItem.rarity == RarityTier.NADIR ||
      catalogItem.rarity == RarityTier.EPIK ||
      catalogItem.rarity == RarityTier.EFSANEVI
    val isCertified = shelfItem.listingMode == ShelfListingMode.CERTIFIED_ORIGINAL

    val (initRatio, maxRatio) = when (archetype) {
      CustomerArchetype.PAZARLIKCI -> {
        (0.76 + random.nextDouble(0.0, 0.08)) to (1.02 + random.nextDouble(0.0, 0.08))
      }
      CustomerArchetype.ACELECI -> {
        (0.92 + random.nextDouble(0.0, 0.08)) to (1.14 + random.nextDouble(0.0, 0.08))
      }
      CustomerArchetype.KOLEKSIYONCU -> {
        if (isRarePlus) {
          (0.98 + random.nextDouble(0.0, 0.12)) to (1.30 + random.nextDouble(0.0, 0.14))
        } else {
          (0.84 + random.nextDouble(0.0, 0.08)) to (1.08 + random.nextDouble(0.0, 0.08))
        }
      }
      CustomerArchetype.SUPHECI_UZMAN -> {
        val certBonus = if (isCertified) 0.12 else 0.0
        (0.86 + certBonus * 0.5 + random.nextDouble(0.0, 0.07)) to
          (1.12 + certBonus + random.nextDouble(0.0, 0.08))
      }
    }

    val maxWilling = (market * maxRatio * repFactor).roundToInt().coerceAtLeast(25)
    val rawInitial = (market * initRatio * repFactor).roundToInt().coerceAtLeast(15)
    // Customer never initially offers above the player's own asking tag
    val currentOffer = minOf(rawInitial, asking).coerceAtLeast(10)

    val openingLine = when {
      currentOffer >= asking -> "Etiket fiyatın gayet makul, ${formatTrySimple(currentOffer)} hemen vereyim!"
      archetype == CustomerArchetype.KOLEKSIYONCU && isRarePlus ->
        "Bu nadir parça ilgimi çekti! İlk teklifim ${formatTrySimple(currentOffer)}."
      archetype == CustomerArchetype.SUPHECI_UZMAN && isCertified ->
        "Sertifikalı olması güven verdi. ${formatTrySimple(currentOffer)} teklif ediyorum."
      else -> archetype.greeting
    }

    return ActiveCustomerNegotiation(
      customerIndex = customerIndex,
      totalCustomers = totalCustomers,
      archetype = archetype,
      shelfItem = shelfItem,
      catalogItem = catalogItem,
      currentOffer = currentOffer,
      maxWillingPrice = maxWilling,
      round = 1,
      maxRounds = MAX_ROUNDS,
      patience = 100,
      customerDialogue = openingLine,
      outcome = NegotiationOutcome.IN_PROGRESS,
    )
  }

  fun acceptCurrentOffer(
    negotiation: ActiveCustomerNegotiation,
    random: Random = Random.Default,
  ): ActiveCustomerNegotiation {
    if (negotiation.outcome != NegotiationOutcome.IN_PROGRESS) return negotiation
    return finalizeDealWithFraudCheck(
      negotiation = negotiation,
      agreedPrice = negotiation.currentOffer,
      random = random,
    )
  }

  fun rejectCustomer(negotiation: ActiveCustomerNegotiation): ActiveCustomerNegotiation {
    if (negotiation.outcome != NegotiationOutcome.IN_PROGRESS) return negotiation
    return negotiation.copy(
      outcome = NegotiationOutcome.REJECTED,
      customerDialogue = "Anladım, başka zaman tekrar uğrarım. İyi satışlar!",
    )
  }

  fun submitCounterOffer(
    negotiation: ActiveCustomerNegotiation,
    counterPrice: Int,
    cashierLevel: Int = 1,
    random: Random = Random.Default,
  ): ActiveCustomerNegotiation {
    if (negotiation.outcome != NegotiationOutcome.IN_PROGRESS) return negotiation

    val safeCounter = counterPrice.coerceAtLeast(negotiation.currentOffer)
    val patienceScale = UpgradeRules.cashierPatienceDropScale(cashierLevel)

    // Case 1: Counter is within customer's budget
    if (safeCounter <= negotiation.maxWillingPrice) {
      val overOfferRatio = (safeCounter - negotiation.currentOffer).toDouble() /
        negotiation.maxWillingPrice.coerceAtLeast(1)

      // Accept directly if close enough, or on final round, or Aceleci likes fast close
      val acceptsImmediately = overOfferRatio <= 0.14 ||
        negotiation.round >= negotiation.maxRounds ||
        (negotiation.archetype == CustomerArchetype.ACELECI && overOfferRatio <= 0.24)

      if (acceptsImmediately) {
        return finalizeDealWithFraudCheck(
          negotiation = negotiation,
          agreedPrice = safeCounter,
          random = random,
        )
      }

      // Otherwise customer meets halfway and loses moderate patience (reduced by Cashier upgrade)
      val patienceDrop = (negotiation.archetype.patienceDropFactor * 0.85 * patienceScale)
        .roundToInt()
        .coerceAtLeast(8)
      val nextPatience = (negotiation.patience - patienceDrop).coerceAtLeast(0)
      val nextRound = negotiation.round + 1
      val bumpedOffer = ((negotiation.currentOffer + safeCounter) / 2.0).roundToInt()
        .coerceIn(negotiation.currentOffer + 5, negotiation.maxWillingPrice)

      if (nextPatience <= 0) {
        return negotiation.copy(
          patience = 0,
          round = nextRound.coerceAtMost(negotiation.maxRounds),
          outcome = NegotiationOutcome.WALKED_OUT,
          customerDialogue = "Çok uzadı, bu kadar bekleyemem. Vazgeçtim!",
        )
      }

      return negotiation.copy(
        currentOffer = bumpedOffer,
        round = nextRound,
        patience = nextPatience,
        customerDialogue = "Biraz daha çıktım: ${formatTrySimple(bumpedOffer)} olsun, anlaşalım!",
      )
    }

    // Case 2: Counter exceeds customer's max willing price
    val overshootRatio = (safeCounter - negotiation.maxWillingPrice).toDouble() /
      negotiation.maxWillingPrice.coerceAtLeast(1)
    val extraAnger = (overshootRatio * 90.0).roundToInt().coerceIn(8, 55)
    val patienceDrop = ((negotiation.archetype.patienceDropFactor + extraAnger) * patienceScale)
      .roundToInt()
      .coerceAtLeast(10)
    val nextPatience = (negotiation.patience - patienceDrop).coerceAtLeast(0)
    val nextRound = negotiation.round + 1

    if (nextPatience <= 0 || negotiation.round >= negotiation.maxRounds) {
      return negotiation.copy(
        patience = nextPatience,
        round = negotiation.maxRounds,
        outcome = NegotiationOutcome.WALKED_OUT,
        customerDialogue = when (negotiation.archetype) {
          CustomerArchetype.ACELECI -> "Fiyat çok uçuk, zamanımı harcayamam. Gidiyorum!"
          CustomerArchetype.SUPHECI_UZMAN -> "Bu fiyata asla değmez, üstelik pek içime sinmedi."
          else -> "Bütçemi çok aşıyor, pazarlık bitti. İyi günler!"
        },
      )
    }

    // Customer inches closer to their ceiling with a warning
    val nudgedOffer = (
      negotiation.currentOffer +
        ((negotiation.maxWillingPrice - negotiation.currentOffer) * 0.55).roundToInt()
      ).coerceIn(negotiation.currentOffer, negotiation.maxWillingPrice)

    return negotiation.copy(
      currentOffer = nudgedOffer,
      round = nextRound,
      patience = nextPatience,
      customerDialogue = "O kadar çıkamam! En fazla ${formatTrySimple(nudgedOffer)} verebilirim.",
    )
  }

  fun computeFraudCatchChancePercent(negotiation: ActiveCustomerNegotiation): Int {
    val item = negotiation.shelfItem
    if (!item.isActuallyReplica || item.listingMode == ShelfListingMode.LABELED_REPLICA) {
      return 0
    }
    val baseChance = negotiation.archetype.baseFraudDetectChance
    val greedPenalty = if (item.pricePercent > 115) 10 else 0
    return (baseChance + greedPenalty).coerceIn(15, 95)
  }

  fun computeFraudFine(agreedPrice: Int): Int {
    return maxOf(150, (agreedPrice * 0.35).roundToInt())
  }

  fun finalizeDealWithFraudCheck(
    negotiation: ActiveCustomerNegotiation,
    agreedPrice: Int,
    random: Random = Random.Default,
  ): ActiveCustomerNegotiation {
    val catchChance = computeFraudCatchChancePercent(negotiation)
    if (catchChance > 0) {
      val roll = random.nextInt(100)
      if (roll < catchChance) {
        val fine = computeFraudFine(agreedPrice)
        return negotiation.copy(
          outcome = NegotiationOutcome.CAUGHT_FRAUD,
          finalAgreedPrice = null,
          fraudFineAmount = fine,
          reputationDelta = FRAUD_REPUTATION_PENALTY,
          customerDialogue = when (negotiation.archetype) {
            CustomerArchetype.SUPHECI_UZMAN ->
              "Biliyordum! Seri numarası ve baskı sahte! Zabıta ve tüketici hattına bildiriyorum!"
            else ->
              "Bir dakika, bu ürün REPLİKA çıktı! Orijinal diye satamazsın, şikâyet ediyorum!"
          },
        )
      }
    }

    val repBonus = if (
      negotiation.shelfItem.listingMode == ShelfListingMode.CERTIFIED_ORIGINAL &&
      !negotiation.shelfItem.isActuallyReplica
    ) {
      CERTIFIED_REPUTATION_BONUS
    } else {
      0.0
    }

    return negotiation.copy(
      outcome = NegotiationOutcome.SOLD,
      finalAgreedPrice = agreedPrice,
      fraudFineAmount = 0,
      reputationDelta = repBonus,
      customerDialogue = "Harika alışveriş oldu! ${formatTrySimple(agreedPrice)} ödemeni yaptım, hayırlı işler.",
    )
  }

  fun buildDailySummary(
    day: Int,
    salesRevenue: Int,
    itemsSoldCount: Int,
    palletCost: Int,
    fraudFines: Int,
    fraudCatchCount: Int,
    reputationDelta: Double,
    currentCash: Int,
    playerLevel: Int = 1,
  ): DailyFinanceSummary = DailyFinanceSummary(
    day = day,
    totalSales = salesRevenue,
    itemsSoldCount = itemsSoldCount,
    palletCost = palletCost,
    dailyRent = dailyRentForLevel(playerLevel),
    fraudFines = fraudFines,
    fraudCatchCount = fraudCatchCount,
    reputationDelta = reputationDelta,
    currentCash = currentCash,
  )

  fun computeNextPlayerLevel(
    currentLevel: Int,
    nextDay: Int,
    cashAfterRent: Int,
    reputation: Double,
  ): Int {
    val targetLevel = when {
      nextDay >= 7 && cashAfterRent >= 4500 && reputation >= 3.5 -> 4
      nextDay >= 4 && cashAfterRent >= 2500 && reputation >= 3.0 -> 3
      nextDay >= 2 && cashAfterRent >= 1300 -> 2
      else -> 1
    }
    return maxOf(currentLevel, targetLevel).coerceAtMost(4)
  }

  private fun formatTrySimple(amount: Int): String = "₺$amount"
}
