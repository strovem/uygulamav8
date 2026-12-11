package com.example.data

import com.example.model.DailyQuest
import com.example.model.DailyQuestType
import com.example.model.ItemCategory
import kotlin.random.Random

/**
 * Generates and tracks daily-refreshing player quests ("X adet elektronik sat", "Y hurda topla", etc.)
 * and all-3 completion bonus chest rewards.
 */
object DailyQuestEngine {

  const val DAILY_QUEST_COUNT: Int = 3

  private val sellCategoriesRotation = listOf(
    ItemCategory.ELEKTRONIK,
    ItemCategory.MODA_AKSESUAR,
    ItemCategory.EV_YASAM,
    ItemCategory.KOLEKSIYON_HOBI,
  )

  fun allQuestsBonusCash(playerLevel: Int): Int {
    val lvl = playerLevel.coerceIn(1, 10)
    return 300 + (lvl - 1) * 120
  }

  fun allQuestsBonusTickets(): Int = 1

  fun generateDailyQuests(
    day: Int,
    playerLevel: Int,
  ): List<DailyQuest> {
    val safeDay = day.coerceAtLeast(1)
    val lvl = playerLevel.coerceIn(1, 10)
    val rng = Random(safeDay * 9_173 + lvl * 317)

    // Day 1 starts with iconic quests ("Elektronik Sat", "Hurda Topla", "Ürün Temizle")
    // Subsequent days deterministically rotate categories, targets & scaling rewards.
    val slot1 = buildCategorySaleQuest(day = safeDay, level = lvl, rng = rng)
    val slot2 = buildScrapOrWorkshopQuest(day = safeDay, level = lvl, rng = rng)
    val slot3 = buildThirdLoopQuest(
      day = safeDay,
      level = lvl,
      usedTypes = setOf(slot1.type, slot2.type),
      rng = rng,
    )
    return listOf(slot1, slot2, slot3)
  }

  private fun buildCategorySaleQuest(
    day: Int,
    level: Int,
    rng: Random,
  ): DailyQuest {
    val category = if (day == 1) {
      ItemCategory.ELEKTRONIK
    } else {
      sellCategoriesRotation[(day - 1 + rng.nextInt(2)) % sellCategoriesRotation.size]
    }
    val targetCount = when {
      day == 1 -> 1
      level >= 4 -> 3
      level >= 2 -> 2
      else -> 1 + (day % 2)
    }
    val rewardCash = 260 + targetCount * 110 + (level - 1) * 90
    val rewardTickets = if (targetCount >= 2) 1 else 0
    return DailyQuest(
      id = "dq_d${day}_sell_${category.name.lowercase()}",
      type = DailyQuestType.SELL_CATEGORY,
      title = "$targetCount Adet ${category.label} Sat",
      subtitle = "Dükkânda ${category.label.lowercase()} kategorisinden ürün sat.",
      targetCategory = category,
      targetCount = targetCount,
      rewardCash = rewardCash,
      rewardTickets = rewardTickets,
      rewardReputation = 0.1,
    )
  }

  private fun buildScrapOrWorkshopQuest(
    day: Int,
    level: Int,
    rng: Random,
  ): DailyQuest {
    // Include scrap collection frequently (Day 1 & every odd day, or 60% of even days)
    val pickScrap = day == 1 || day % 2 == 1 || rng.nextInt(100) < 60
    return if (pickScrap) {
      val scrapRuns = if (level >= 4 && day > 2) 2 else 1
      val targetPieces = scrapRuns * 6
      DailyQuest(
        id = "dq_d${day}_scrap",
        type = DailyQuestType.COLLECT_SCRAP,
        title = "$targetPieces Hurda Parçası Topla",
        subtitle = "Hurda toplama mini-oyununda depo parçalarını topla.",
        targetCount = targetPieces,
        rewardCash = 220 + scrapRuns * 100 + (level - 1) * 70,
        rewardTickets = 1,
      )
    } else {
      val targetUv = if (level >= 3) 3 else 2
      DailyQuest(
        id = "dq_d${day}_uv",
        type = DailyQuestType.UV_VERIFY,
        title = "$targetUv Ürüne UV Kontrolü Yap",
        subtitle = "Tezgâhta UV ışıkla orijinallik taraması tamamla.",
        targetCount = targetUv,
        rewardCash = 240 + targetUv * 85 + (level - 1) * 75,
        rewardReputation = 0.1,
      )
    }
  }

  private fun buildThirdLoopQuest(
    day: Int,
    level: Int,
    usedTypes: Set<DailyQuestType>,
    rng: Random,
  ): DailyQuest {
    if (day == 1) {
      return DailyQuest(
        id = "dq_d1_clean",
        type = DailyQuestType.CLEAN_ITEMS,
        title = "2 Ürün Temizle",
        subtitle = "Tezgâhta kirli ürünleri %85 temizleyip parlat.",
        targetCount = 2,
        rewardCash = 280,
        rewardTickets = 1,
      )
    }

    val candidates = listOf(
      DailyQuestType.CLEAN_ITEMS,
      DailyQuestType.OPEN_PALLETS,
      DailyQuestType.EARN_REVENUE,
      DailyQuestType.UV_VERIFY,
    ).filterNot { it in usedTypes }

    val chosen = candidates[rng.nextInt(candidates.size)]
    return when (chosen) {
      DailyQuestType.CLEAN_ITEMS -> {
        val count = if (level >= 3) 3 else 2
        DailyQuest(
          id = "dq_d${day}_clean",
          type = DailyQuestType.CLEAN_ITEMS,
          title = "$count Ürün Temizle",
          subtitle = "Tezgâhta ürünleri %85 temizleyerek değerini artır.",
          targetCount = count,
          rewardCash = 250 + count * 75 + (level - 1) * 70,
          rewardTickets = 1,
        )
      }

      DailyQuestType.OPEN_PALLETS -> {
        val count = if (level >= 4) 2 else 1
        DailyQuest(
          id = "dq_d${day}_open",
          type = DailyQuestType.OPEN_PALLETS,
          title = "$count Kargo Kolisi Aç",
          subtitle = "İhale kazanıp tezgâhta koli bandını kes.",
          targetCount = count,
          rewardCash = 300 + count * 120 + (level - 1) * 80,
          rewardTickets = 1,
        )
      }

      DailyQuestType.EARN_REVENUE -> {
        val targetTry = 600 + (level - 1) * 350 + (day % 3) * 150
        DailyQuest(
          id = "dq_d${day}_revenue",
          type = DailyQuestType.EARN_REVENUE,
          title = "₺$targetTry Satış Cirosu Yap",
          subtitle = "Dükkânda müşterilerle anlaşıp toplam ciroya ulaş.",
          targetCount = targetTry,
          rewardCash = 320 + (level - 1) * 110,
          rewardReputation = 0.2,
        )
      }

      DailyQuestType.UV_VERIFY -> {
        val count = if (level >= 3) 3 else 2
        DailyQuest(
          id = "dq_d${day}_uv_alt",
          type = DailyQuestType.UV_VERIFY,
          title = "$count Ürüne UV Kontrolü Yap",
          subtitle = "Tezgâhta sahte/orijinal UV mührünü ortaya çıkar.",
          targetCount = count,
          rewardCash = 260 + count * 85 + (level - 1) * 75,
          rewardReputation = 0.1,
        )
      }

      else -> DailyQuest(
        id = "dq_d${day}_fallback",
        type = DailyQuestType.CLEAN_ITEMS,
        title = "2 Ürün Temizle",
        subtitle = "Tezgâhta ürünleri temizleyip parlat.",
        targetCount = 2,
        rewardCash = 280,
      )
    }
  }

  fun onItemSold(
    quests: List<DailyQuest>,
    category: ItemCategory,
    salePrice: Int,
  ): List<DailyQuest> = quests.map { q ->
    when (q.type) {
      DailyQuestType.SELL_CATEGORY -> {
        if (q.targetCategory == null || q.targetCategory == category) {
          q.copy(progress = (q.progress + 1).coerceAtMost(q.targetCount))
        } else {
          q
        }
      }

      DailyQuestType.EARN_REVENUE -> {
        q.copy(progress = (q.progress + salePrice.coerceAtLeast(0)).coerceAtMost(q.targetCount))
      }

      else -> q
    }
  }

  fun onScrapCollected(
    quests: List<DailyQuest>,
    pieceCount: Int,
  ): List<DailyQuest> = quests.map { q ->
    if (q.type == DailyQuestType.COLLECT_SCRAP) {
      q.copy(progress = (q.progress + pieceCount.coerceAtLeast(0)).coerceAtMost(q.targetCount))
    } else {
      q
    }
  }

  fun onItemCleaned(quests: List<DailyQuest>): List<DailyQuest> = quests.map { q ->
    if (q.type == DailyQuestType.CLEAN_ITEMS) {
      q.copy(progress = (q.progress + 1).coerceAtMost(q.targetCount))
    } else {
      q
    }
  }

  fun onUvChecked(quests: List<DailyQuest>): List<DailyQuest> = quests.map { q ->
    if (q.type == DailyQuestType.UV_VERIFY) {
      q.copy(progress = (q.progress + 1).coerceAtMost(q.targetCount))
    } else {
      q
    }
  }

  fun onPalletOpened(quests: List<DailyQuest>): List<DailyQuest> = quests.map { q ->
    if (q.type == DailyQuestType.OPEN_PALLETS) {
      q.copy(progress = (q.progress + 1).coerceAtMost(q.targetCount))
    } else {
      q
    }
  }

  fun canClaimAllBonus(
    quests: List<DailyQuest>,
    bonusAlreadyClaimed: Boolean,
  ): Boolean = quests.isNotEmpty() && quests.all { it.claimed } && !bonusAlreadyClaimed
}
