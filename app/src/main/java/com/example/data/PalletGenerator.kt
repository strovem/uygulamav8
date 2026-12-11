package com.example.data

import com.example.model.CatalogItem
import com.example.model.ConditionMultiplier
import com.example.model.DailyPalletOffer
import com.example.model.ItemCategory
import com.example.model.OfferStatus
import com.example.model.PalletSpec
import com.example.model.RarityTier
import com.example.model.WonPallet
import com.example.model.WorkbenchItem
import kotlin.math.roundToInt
import kotlin.random.Random

object PalletGenerator {

  private val originStampsByPallet: Map<String, List<String>> = mapOf(
    "pallet_standard" to listOf(
      "İstanbul Lojistik",
      "Ankara Antrepo",
      "Bursa İade Merkezi",
      "Kocaeli Aktarma",
      "İzmir Dağıtım",
    ),
    "pallet_tech" to listOf(
      "Almanya İade",
      "Shenzhen Express",
      "İstanbul Teknoloji Hub",
      "Hollanda Depo",
    ),
    "pallet_customs" to listOf(
      "Sabiha Gümrük",
      "İzmir Liman",
      "Avrupa Kayıp Bagaj",
      "Mersin Gümrük",
    ),
    "pallet_vip" to listOf(
      "Zürih Özel Mühür",
      "Dubai VIP Kargo",
      "Milano Müzayede",
      "İstanbul VIP Antrepo",
    ),
  )

  fun calculateOpeningBid(basePrice: Int): Int {
    val raw = basePrice * 0.70
    val rounded = (raw / 50.0).roundToInt() * 50
    return rounded.coerceAtLeast(100)
  }

  fun generateDailyOffers(
    day: Int,
    playerLevel: Int,
    count: Int = 3,
    random: Random = Random.Default,
  ): List<DailyPalletOffer> {
    val eligiblePallets = GameCatalog.pallets.filter { it.requiredLevel <= playerLevel }
      .ifEmpty { listOf(GameCatalog.pallets.first()) }

    val usedOrigins = mutableSetOf<String>()

    return List(count) { index ->
      val spec = eligiblePallets[random.nextInt(eligiblePallets.size)]
      val boxCount = random.nextInt(spec.minItems, spec.maxItems + 1)
      val hiddenItems = List(boxCount) { rollItemForPallet(spec, random) }

      val candidateOrigins = originStampsByPallet[spec.id].orEmpty().ifEmpty {
        listOf("İstanbul Lojistik", "İzmir Liman", "Ankara Antrepo")
      }
      val preferredOrigins = candidateOrigins.filterNot { it in usedOrigins }.ifEmpty { candidateOrigins }
      val originStamp = preferredOrigins[random.nextInt(preferredOrigins.size)]
      usedOrigins += originStamp

      val weightKg = computeClueWeightKg(hiddenItems, random)

      DailyPalletOffer(
        offerId = "day${day}_offer_${index + 1}_${random.nextInt(1000, 9999)}",
        palletSpecId = spec.id,
        palletName = spec.name,
        requiredLevel = spec.requiredLevel,
        basePrice = spec.price,
        openingBid = calculateOpeningBid(spec.price),
        weightKg = weightKg,
        originStamp = originStamp,
        boxCount = boxCount,
        hiddenItemIds = hiddenItems.map { it.id },
        xRayScanned = false,
        xRayPreviewItemId = null,
        status = OfferStatus.AVAILABLE,
      )
    }
  }

  fun rollItemForPallet(spec: PalletSpec, random: Random = Random.Default): CatalogItem {
    val roll = random.nextInt(100)
    val rarity = when {
      roll < spec.trapChance -> RarityTier.TUZAK
      roll < spec.trapChance + spec.commonChance -> RarityTier.YAYGIN
      roll < spec.trapChance + spec.commonChance + spec.rareChance -> RarityTier.NADIR
      roll < spec.trapChance + spec.commonChance + spec.rareChance + spec.epicChance -> RarityTier.EPIK
      else -> RarityTier.EFSANEVI
    }

    val matchingItems = GameCatalog.starterItems.filter { it.rarity == rarity }
    val pool = matchingItems.ifEmpty { GameCatalog.starterItems }
    return pool[random.nextInt(pool.size)]
  }

  fun pickXRayPreviewItemId(
    offer: DailyPalletOffer,
    random: Random = Random.Default,
  ): String {
    if (offer.hiddenItemIds.isEmpty()) {
      return GameCatalog.starterItems.first().id
    }
    return offer.hiddenItemIds[random.nextInt(offer.hiddenItemIds.size)]
  }

  fun openWonPalletToWorkbenchItems(
    wonPallet: WonPallet,
    random: Random = Random.Default,
  ): List<WorkbenchItem> {
    val itemsById = GameCatalog.starterItems.associateBy { it.id }
    return wonPallet.itemIds.mapIndexed { index, catalogItemId ->
      val catalogItem = itemsById[catalogItemId] ?: GameCatalog.starterItems.first()
      val isReplica = random.nextInt(100) < catalogItem.fakeRiskPercent
      val initialDefect = if (random.nextBoolean()) {
        com.example.model.InitialDefect.KIRLI
      } else {
        com.example.model.InitialDefect.HASARLI
      }
      WorkbenchItem(
        instanceId = "${wonPallet.id}_item_${index + 1}",
        catalogItemId = catalogItem.id,
        sourcePalletName = wonPallet.palletName,
        condition = ConditionMultiplier.KIRIK_KIRLI,
        initialDefect = initialDefect,
        isReplica = isReplica,
        inspected = false,
      )
    }
  }

  private fun computeClueWeightKg(items: List<CatalogItem>, random: Random): Double {
    val basePalletWeight = 4.5
    val itemsWeight = items.sumOf { item ->
      val categoryKg = when (item.category) {
        ItemCategory.ELEKTRONIK -> 2.4
        ItemCategory.MODA_AKSESUAR -> 1.3
        ItemCategory.EV_YASAM -> 3.6
        ItemCategory.KOLEKSIYON_HOBI -> 2.1
        ItemCategory.GUMRUK_LUKS -> 1.8
      }
      val rarityBonus = when (item.rarity) {
        RarityTier.TUZAK -> -0.3
        RarityTier.YAYGIN -> 0.2
        RarityTier.NADIR -> 0.6
        RarityTier.EPIK -> 1.1
        RarityTier.EFSANEVI -> 1.4
      }
      (categoryKg + rarityBonus + random.nextDouble(-0.3, 0.5)).coerceAtLeast(0.6)
    }
    return ((basePalletWeight + itemsWeight) * 10.0).roundToInt() / 10.0
  }
}
