package com.example.data

import com.example.model.ActiveAuctionState
import com.example.model.AuctionOutcome
import com.example.model.AuctionRivalState
import com.example.model.BidLogEntry
import com.example.model.DailyPalletOffer
import com.example.model.RarityTier
import com.example.model.RivalArchetype
import kotlin.math.roundToInt
import kotlin.random.Random

object AuctionEngine {

  const val BID_TIMER_MS: Long = 5_000L

  fun createAuction(
    offer: DailyPalletOffer,
    random: Random = Random.Default,
  ): ActiveAuctionState {
    val itemsById = GameCatalog.starterItems.associateBy { it.id }
    val hiddenItems = offer.hiddenItemIds.mapNotNull { itemsById[it] }
    val hasHighRarity = hiddenItems.any {
      it.rarity == RarityTier.NADIR || it.rarity == RarityTier.EPIK || it.rarity == RarityTier.EFSANEVI
    }

    val esnafCeiling = roundTo50(
      offer.basePrice * random.nextDouble(0.82, 0.98),
    ).coerceAtLeast(offer.openingBid + 50)

    val collectorMultiplier = if (hasHighRarity) {
      random.nextDouble(1.05, 1.32)
    } else {
      random.nextDouble(0.95, 1.18)
    }
    val collectorCeiling = roundTo50(offer.basePrice * collectorMultiplier)
      .coerceAtLeast(offer.openingBid + 100)

    val blufferCeiling = roundTo50(
      offer.basePrice * random.nextDouble(0.92, 1.16),
    ).coerceAtLeast(offer.openingBid + 100)

    val rivals = listOf(
      AuctionRivalState(
        archetype = RivalArchetype.TEMKINLI_ESNAF,
        maxWillingBid = esnafCeiling,
        isActive = true,
        lastActionText = "Temkinli izliyor...",
        bluffsRemaining = 0,
      ),
      AuctionRivalState(
        archetype = RivalArchetype.AGRESIF_KOLEKSIYONCU,
        maxWillingBid = collectorCeiling,
        isActive = true,
        lastActionText = if (hasHighRarity) "Gözü bu kolide!" else "Fırsat kolluyor...",
        bluffsRemaining = 0,
      ),
      AuctionRivalState(
        archetype = RivalArchetype.BLOFCU_TUCCAR,
        maxWillingBid = blufferCeiling,
        isActive = true,
        lastActionText = "Sürpriz yapabilir...",
        bluffsRemaining = 1,
      ),
    )

    return ActiveAuctionState(
      offer = offer,
      currentBid = offer.openingBid,
      hasAnyBid = false,
      highestBidderName = "Açılış Fiyatı",
      isPlayerLeading = false,
      timeRemainingMs = BID_TIMER_MS,
      totalTimerMs = BID_TIMER_MS,
      rivals = rivals,
      bidHistory = emptyList(),
      outcome = AuctionOutcome.RUNNING,
      statusBanner = "Açık artırma başladı! İlk teklifi ver veya rakipleri izle.",
    )
  }

  fun placePlayerBid(
    state: ActiveAuctionState,
    increment: Int,
    playerCash: Int,
  ): ActiveAuctionState {
    if (state.outcome != AuctionOutcome.RUNNING) return state
    val nextBid = state.currentBid + increment
    if (nextBid > playerCash) return state

    val entry = BidLogEntry(
      bidderName = "Sen",
      amount = nextBid,
      isPlayer = true,
      note = "+₺$increment teklif verdin",
    )

    return state.copy(
      currentBid = nextBid,
      hasAnyBid = true,
      highestBidderName = "Sen",
      isPlayerLeading = true,
      timeRemainingMs = BID_TIMER_MS,
      bidHistory = (listOf(entry) + state.bidHistory).take(8),
      statusBanner = "En yüksek teklif sende! Rakiplerin tepkisini bekle.",
    )
  }

  fun withdrawPlayer(state: ActiveAuctionState): ActiveAuctionState {
    if (state.outcome != AuctionOutcome.RUNNING) return state
    val fallbackWinner = if (!state.isPlayerLeading && state.hasAnyBid) {
      state.highestBidderName
    } else {
      state.rivals.firstOrNull { it.isActive }?.archetype?.displayName
        ?: RivalArchetype.TEMKINLI_ESNAF.displayName
    }

    return state.copy(
      highestBidderName = fallbackWinner,
      isPlayerLeading = false,
      timeRemainingMs = 0L,
      outcome = AuctionOutcome.PLAYER_WITHDREW,
      statusBanner = "İhaleden çekildin. Palet $fallbackWinner tarafına geçti.",
    )
  }

  fun evaluateRivalTurn(
    state: ActiveAuctionState,
    random: Random = Random.Default,
  ): ActiveAuctionState {
    if (state.outcome != AuctionOutcome.RUNNING) return state

    val eligibleRivals = state.rivals.filter { rival ->
      rival.isActive && rival.archetype.displayName != state.highestBidderName
    }
    if (eligibleRivals.isEmpty()) return state

    val updatedRivals = state.rivals.toMutableList()
    val candidates = mutableListOf<Pair<Int, Int>>() // rivalIndex to proposedIncrement

    state.rivals.forEachIndexed { index, rival ->
      if (!rival.isActive) return@forEachIndexed
      if (rival.archetype.displayName == state.highestBidderName) return@forEachIndexed

      when (rival.archetype) {
        RivalArchetype.TEMKINLI_ESNAF -> {
          val nextBid = state.currentBid + 50
          if (nextBid <= rival.maxWillingBid) {
            if (state.timeRemainingMs <= 3_800L) {
              candidates += index to 50
            }
          } else {
            updatedRivals[index] = rival.copy(
              isActive = false,
              lastActionText = "Bu fiyat bana fazla, çekildim.",
            )
          }
        }

        RivalArchetype.AGRESIF_KOLEKSIYONCU -> {
          val desiredIncrement = if (state.currentBid + 150 <= rival.maxWillingBid && random.nextFloat() < 0.45f) {
            150
          } else {
            50
          }
          val nextBid = state.currentBid + desiredIncrement
          if (nextBid <= rival.maxWillingBid) {
            if (state.timeRemainingMs <= 4_200L) {
              candidates += index to desiredIncrement
            }
          } else if (state.currentBid + 50 <= rival.maxWillingBid) {
            candidates += index to 50
          } else {
            updatedRivals[index] = rival.copy(
              isActive = false,
              lastActionText = "Bütçe sınırına geldim, pas!",
            )
          }
        }

        RivalArchetype.BLOFCU_TUCCAR -> {
          val isLateWindow = state.timeRemainingMs <= 2_600L
          val canBluff = rival.bluffsRemaining > 0 && state.currentBid < rival.maxWillingBid + 100
          if (state.currentBid + 50 <= rival.maxWillingBid) {
            val inc = if (isLateWindow && random.nextFloat() < 0.6f) 150 else 50
            if (state.currentBid + inc <= rival.maxWillingBid + 50) {
              candidates += index to inc
            } else {
              candidates += index to 50
            }
          } else if (isLateWindow && canBluff && state.isPlayerLeading) {
            candidates += index to 150
          } else {
            updatedRivals[index] = rival.copy(
              isActive = false,
              lastActionText = "Blöf bitti, bu koliyi bırakıyorum!",
            )
          }
        }
      }
    }

    if (candidates.isEmpty()) {
      return state.copy(rivals = updatedRivals)
    }

    val (chosenIndex, increment) = candidates[random.nextInt(candidates.size)]
    val chosenRival = updatedRivals[chosenIndex]
    val newBid = state.currentBid + increment
    val wasBluff = chosenRival.archetype == RivalArchetype.BLOFCU_TUCCAR && newBid > chosenRival.maxWillingBid

    val reactionText = when (chosenRival.archetype) {
      RivalArchetype.TEMKINLI_ESNAF -> "₺$newBid veriyorum, makul fiyat."
      RivalArchetype.AGRESIF_KOLEKSIYONCU -> if (increment >= 150) "₺$newBid! Bu palet benim!" else "₺$newBid ile artırıyorum!"
      RivalArchetype.BLOFCU_TUCCAR -> if (wasBluff) "Son saniye ₺$newBid! Var mısın?" else "₺$newBid benden!"
    }

    updatedRivals[chosenIndex] = chosenRival.copy(
      lastActionText = reactionText,
      lastBidAmount = newBid,
      bluffsRemaining = if (wasBluff) (chosenRival.bluffsRemaining - 1).coerceAtLeast(0) else chosenRival.bluffsRemaining,
    )

    val entry = BidLogEntry(
      bidderName = chosenRival.archetype.displayName,
      amount = newBid,
      isPlayer = false,
      note = if (wasBluff) "Blöf artışı (+₺$increment)" else "+₺$increment teklif verdi",
    )

    return state.copy(
      currentBid = newBid,
      hasAnyBid = true,
      highestBidderName = chosenRival.archetype.displayName,
      isPlayerLeading = false,
      timeRemainingMs = BID_TIMER_MS,
      rivals = updatedRivals,
      bidHistory = (listOf(entry) + state.bidHistory).take(8),
      statusBanner = "${chosenRival.archetype.displayName} ₺$newBid teklif verdi! 5 saniyen var.",
    )
  }

  fun tickTimer(
    state: ActiveAuctionState,
    deltaMs: Long,
  ): ActiveAuctionState {
    if (state.outcome != AuctionOutcome.RUNNING) return state
    val nextRemaining = (state.timeRemainingMs - deltaMs).coerceAtLeast(0L)
    if (nextRemaining > 0L) {
      return state.copy(timeRemainingMs = nextRemaining)
    }

    return if (state.isPlayerLeading && state.hasAnyBid) {
      state.copy(
        timeRemainingMs = 0L,
        outcome = AuctionOutcome.PLAYER_WON,
        statusBanner = "TEBRİKLER! Paleti ₺${state.currentBid} bedelle kazandın.",
      )
    } else {
      val winner = if (state.hasAnyBid) {
        state.highestBidderName
      } else {
        RivalArchetype.TEMKINLI_ESNAF.displayName
      }
      state.copy(
        timeRemainingMs = 0L,
        highestBidderName = winner,
        isPlayerLeading = false,
        outcome = AuctionOutcome.RIVAL_WON,
        statusBanner = "Süre doldu! Paleti $winner kazandı.",
      )
    }
  }

  private fun roundTo50(value: Double): Int = (value / 50.0).roundToInt() * 50
}
