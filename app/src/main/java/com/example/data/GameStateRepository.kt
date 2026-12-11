package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CareerStats
import com.example.model.ConditionMultiplier
import com.example.model.DailyPalletOffer
import com.example.model.DailyQuest
import com.example.model.DailyQuestType
import com.example.model.FtueStep
import com.example.model.GameState
import com.example.model.InitialDefect
import com.example.model.ItemCategory
import com.example.model.OfferStatus
import com.example.model.PersistedGameSnapshot
import com.example.model.ROUTE_WAREHOUSE
import com.example.model.ROUTE_WORKBENCH
import com.example.model.ShelfListingMode
import com.example.model.ShopShelfItem
import com.example.model.UpgradeLevels
import com.example.model.WonPallet
import com.example.model.WorkbenchItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "kargo_iade_avcisi_state"
)

class GameStateRepository(private val context: Context) {

  private object Keys {
    val CASH = intPreferencesKey("cash")
    val CUSTOMS_TICKETS = intPreferencesKey("customs_tickets")
    val REPUTATION = doublePreferencesKey("reputation")
    val DAY = intPreferencesKey("day")
    val PLAYER_LEVEL = intPreferencesKey("player_level")
    val SELECTED_TAB_ROUTE = stringPreferencesKey("selected_tab_route")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val DAILY_OFFERS_DAY = intPreferencesKey("daily_offers_day")
    val DAILY_OFFERS_JSON = stringPreferencesKey("daily_offers_json")
    val WON_PALLETS_JSON = stringPreferencesKey("won_pallets_json")
    val WORKBENCH_ITEMS_JSON = stringPreferencesKey("workbench_items_json")
    val SHOP_SHELF_ITEMS_JSON = stringPreferencesKey("shop_shelf_items_json")
    val DAILY_SALES_REVENUE = intPreferencesKey("daily_sales_revenue")
    val DAILY_ITEMS_SOLD = intPreferencesKey("daily_items_sold")
    val DAILY_PALLET_COST = intPreferencesKey("daily_pallet_cost")
    val DAILY_FRAUD_FINES = intPreferencesKey("daily_fraud_fines")
    val DAILY_FRAUD_CATCH_COUNT = intPreferencesKey("daily_fraud_catch_count")
    val DAILY_REP_DELTA = doublePreferencesKey("daily_rep_delta")
    val UPG_SHELF_LEVEL = intPreferencesKey("upg_shelf_level")
    val UPG_KIT_LEVEL = intPreferencesKey("upg_kit_level")
    val UPG_UV_LEVEL = intPreferencesKey("upg_uv_level")
    val UPG_CASHIER_LEVEL = intPreferencesKey("upg_cashier_level")
    val FTUE_STEP = stringPreferencesKey("ftue_step")
    val FTUE_WELCOME_SEEDED = booleanPreferencesKey("ftue_welcome_seeded")
    val DAILY_QUESTS_DAY = intPreferencesKey("daily_quests_day")
    val DAILY_QUESTS_JSON = stringPreferencesKey("daily_quests_json")
    val DAILY_QUEST_BONUS_CLAIMED = booleanPreferencesKey("daily_quest_bonus_claimed")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val DAILY_SCRAP_RUNS_USED = intPreferencesKey("daily_scrap_runs_used")
    val CAREER_STATS_JSON = stringPreferencesKey("career_stats_json")
  }

  val snapshotFlow: Flow<PersistedGameSnapshot> = context.gameDataStore.data.map { prefs ->
    val gameState = GameState(
      cash = prefs[Keys.CASH] ?: 1000,
      customsTickets = prefs[Keys.CUSTOMS_TICKETS] ?: 3,
      reputation = prefs[Keys.REPUTATION] ?: 3.0,
      day = prefs[Keys.DAY] ?: 1,
      playerLevel = prefs[Keys.PLAYER_LEVEL] ?: 1,
      selectedTabRoute = prefs[Keys.SELECTED_TAB_ROUTE] ?: ROUTE_WAREHOUSE,
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
    )
    val ftueStepName = prefs[Keys.FTUE_STEP] ?: FtueStep.STEP_1_UNBOX.name
    PersistedGameSnapshot(
      gameState = gameState,
      dailyOffers = decodeDailyOffers(prefs[Keys.DAILY_OFFERS_JSON]),
      dailyOffersDay = prefs[Keys.DAILY_OFFERS_DAY] ?: 0,
      wonPallets = decodeWonPallets(prefs[Keys.WON_PALLETS_JSON]),
      workbenchItems = decodeWorkbenchItems(prefs[Keys.WORKBENCH_ITEMS_JSON]),
      shopShelfItems = decodeShopShelfItems(prefs[Keys.SHOP_SHELF_ITEMS_JSON]),
      dailySalesRevenue = prefs[Keys.DAILY_SALES_REVENUE] ?: 0,
      dailyItemsSoldCount = prefs[Keys.DAILY_ITEMS_SOLD] ?: 0,
      dailyPalletCost = prefs[Keys.DAILY_PALLET_COST] ?: 0,
      dailyFraudFines = prefs[Keys.DAILY_FRAUD_FINES] ?: 0,
      dailyFraudCatchCount = prefs[Keys.DAILY_FRAUD_CATCH_COUNT] ?: 0,
      dailyReputationDelta = prefs[Keys.DAILY_REP_DELTA] ?: 0.0,
      upgradeLevels = UpgradeLevels(
        shelfCapacityLevel = (prefs[Keys.UPG_SHELF_LEVEL] ?: 1).coerceIn(1, 5),
        cleanRepairKitLevel = (prefs[Keys.UPG_KIT_LEVEL] ?: 1).coerceIn(1, 5),
        fakeDetectorLevel = (prefs[Keys.UPG_UV_LEVEL] ?: 1).coerceIn(1, 5),
        cashierHelperLevel = (prefs[Keys.UPG_CASHIER_LEVEL] ?: 1).coerceIn(1, 5),
      ),
      ftueStep = runCatching { FtueStep.valueOf(ftueStepName) }
        .getOrDefault(FtueStep.STEP_1_UNBOX),
      dailyQuests = decodeDailyQuests(prefs[Keys.DAILY_QUESTS_JSON]),
      dailyQuestsDay = prefs[Keys.DAILY_QUESTS_DAY] ?: 0,
      dailyQuestBonusClaimed = prefs[Keys.DAILY_QUEST_BONUS_CLAIMED] ?: false,
      dailyScrapRunsUsed = (prefs[Keys.DAILY_SCRAP_RUNS_USED] ?: 0).coerceAtLeast(0),
      careerStats = decodeCareerStats(prefs[Keys.CAREER_STATS_JSON]),
    )
  }

  suspend fun ensureInitialized() {
    context.gameDataStore.edit { prefs ->
      val isFreshInstall = Keys.CASH !in prefs
      if (Keys.CASH !in prefs) prefs[Keys.CASH] = 1000
      if (Keys.CUSTOMS_TICKETS !in prefs) prefs[Keys.CUSTOMS_TICKETS] = 3
      if (Keys.REPUTATION !in prefs) prefs[Keys.REPUTATION] = 3.0
      if (Keys.DAY !in prefs) prefs[Keys.DAY] = 1
      if (Keys.PLAYER_LEVEL !in prefs) prefs[Keys.PLAYER_LEVEL] = 1
      if (Keys.SOUND_ENABLED !in prefs) prefs[Keys.SOUND_ENABLED] = true
      if (Keys.UPG_SHELF_LEVEL !in prefs) prefs[Keys.UPG_SHELF_LEVEL] = 1
      if (Keys.UPG_KIT_LEVEL !in prefs) prefs[Keys.UPG_KIT_LEVEL] = 1
      if (Keys.UPG_UV_LEVEL !in prefs) prefs[Keys.UPG_UV_LEVEL] = 1
      if (Keys.UPG_CASHIER_LEVEL !in prefs) prefs[Keys.UPG_CASHIER_LEVEL] = 1

      // Seed free Welcome Box & start on Workbench for brand-new players
      val welcomeSeeded = prefs[Keys.FTUE_WELCOME_SEEDED] ?: false
      if (!welcomeSeeded) {
        val existingPallets = decodeWonPallets(prefs[Keys.WON_PALLETS_JSON])
        val existingWorkbench = decodeWorkbenchItems(prefs[Keys.WORKBENCH_ITEMS_JSON])
        val existingShelf = decodeShopShelfItems(prefs[Keys.SHOP_SHELF_ITEMS_JSON])
        val hasWelcomeAlready = existingPallets.any { it.id == UpgradeRules.WELCOME_PALLET_ID }
        if (!hasWelcomeAlready && existingWorkbench.isEmpty() && existingShelf.isEmpty()) {
          val seededPallets = listOf(UpgradeRules.createWelcomePallet()) + existingPallets
          prefs[Keys.WON_PALLETS_JSON] = encodeWonPallets(seededPallets)
          prefs[Keys.FTUE_STEP] = FtueStep.STEP_1_UNBOX.name
          if (isFreshInstall || Keys.SELECTED_TAB_ROUTE !in prefs) {
            prefs[Keys.SELECTED_TAB_ROUTE] = ROUTE_WORKBENCH
          }
        } else if (Keys.FTUE_STEP !in prefs) {
          prefs[Keys.FTUE_STEP] = FtueStep.COMPLETED.name
        }
        prefs[Keys.FTUE_WELCOME_SEEDED] = true
      }

      if (Keys.SELECTED_TAB_ROUTE !in prefs) prefs[Keys.SELECTED_TAB_ROUTE] = ROUTE_WAREHOUSE

      val day = prefs[Keys.DAY] ?: 1
      val level = prefs[Keys.PLAYER_LEVEL] ?: 1
      val existingOffers = decodeDailyOffers(prefs[Keys.DAILY_OFFERS_JSON])
      val storedOffersDay = prefs[Keys.DAILY_OFFERS_DAY] ?: 0

      if (existingOffers.size != 3 || storedOffersDay != day) {
        val freshOffers = PalletGenerator.generateDailyOffers(day = day, playerLevel = level)
        prefs[Keys.DAILY_OFFERS_JSON] = encodeDailyOffers(freshOffers)
        prefs[Keys.DAILY_OFFERS_DAY] = day
      }

      val existingQuests = decodeDailyQuests(prefs[Keys.DAILY_QUESTS_JSON])
      val storedQuestsDay = prefs[Keys.DAILY_QUESTS_DAY] ?: 0
      if (existingQuests.size != DailyQuestEngine.DAILY_QUEST_COUNT || storedQuestsDay != day) {
        val freshQuests = DailyQuestEngine.generateDailyQuests(day = day, playerLevel = level)
        prefs[Keys.DAILY_QUESTS_JSON] = encodeDailyQuests(freshQuests)
        prefs[Keys.DAILY_QUESTS_DAY] = day
        prefs[Keys.DAILY_QUEST_BONUS_CLAIMED] = false
      }
    }
  }

  suspend fun saveSelectedTab(route: String) {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.SELECTED_TAB_ROUTE] = route
    }
  }

  suspend fun saveSoundEnabled(enabled: Boolean) {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.SOUND_ENABLED] = enabled
    }
  }

  suspend fun saveHapticsEnabled(enabled: Boolean) {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.HAPTICS_ENABLED] = enabled
    }
  }

  suspend fun saveSnapshot(snapshot: PersistedGameSnapshot) {
    context.gameDataStore.edit { prefs ->
      prefs[Keys.CASH] = snapshot.gameState.cash
      prefs[Keys.CUSTOMS_TICKETS] = snapshot.gameState.customsTickets
      prefs[Keys.REPUTATION] = snapshot.gameState.reputation
      prefs[Keys.DAY] = snapshot.gameState.day
      prefs[Keys.PLAYER_LEVEL] = snapshot.gameState.playerLevel
      prefs[Keys.SELECTED_TAB_ROUTE] = snapshot.gameState.selectedTabRoute
      prefs[Keys.SOUND_ENABLED] = snapshot.gameState.soundEnabled
      prefs[Keys.HAPTICS_ENABLED] = snapshot.gameState.hapticsEnabled
      prefs[Keys.DAILY_OFFERS_DAY] = snapshot.dailyOffersDay
      prefs[Keys.DAILY_OFFERS_JSON] = encodeDailyOffers(snapshot.dailyOffers)
      prefs[Keys.WON_PALLETS_JSON] = encodeWonPallets(snapshot.wonPallets)
      prefs[Keys.WORKBENCH_ITEMS_JSON] = encodeWorkbenchItems(snapshot.workbenchItems)
      prefs[Keys.SHOP_SHELF_ITEMS_JSON] = encodeShopShelfItems(snapshot.shopShelfItems)
      prefs[Keys.DAILY_SALES_REVENUE] = snapshot.dailySalesRevenue
      prefs[Keys.DAILY_ITEMS_SOLD] = snapshot.dailyItemsSoldCount
      prefs[Keys.DAILY_PALLET_COST] = snapshot.dailyPalletCost
      prefs[Keys.DAILY_FRAUD_FINES] = snapshot.dailyFraudFines
      prefs[Keys.DAILY_FRAUD_CATCH_COUNT] = snapshot.dailyFraudCatchCount
      prefs[Keys.DAILY_REP_DELTA] = snapshot.dailyReputationDelta
      prefs[Keys.UPG_SHELF_LEVEL] = snapshot.upgradeLevels.shelfCapacityLevel
      prefs[Keys.UPG_KIT_LEVEL] = snapshot.upgradeLevels.cleanRepairKitLevel
      prefs[Keys.UPG_UV_LEVEL] = snapshot.upgradeLevels.fakeDetectorLevel
      prefs[Keys.UPG_CASHIER_LEVEL] = snapshot.upgradeLevels.cashierHelperLevel
      prefs[Keys.FTUE_STEP] = snapshot.ftueStep.name
      prefs[Keys.FTUE_WELCOME_SEEDED] = true
      prefs[Keys.DAILY_QUESTS_DAY] = snapshot.dailyQuestsDay
      prefs[Keys.DAILY_QUESTS_JSON] = encodeDailyQuests(snapshot.dailyQuests)
      prefs[Keys.DAILY_QUEST_BONUS_CLAIMED] = snapshot.dailyQuestBonusClaimed
      prefs[Keys.DAILY_SCRAP_RUNS_USED] = snapshot.dailyScrapRunsUsed
      prefs[Keys.CAREER_STATS_JSON] = encodeCareerStats(snapshot.careerStats)
    }
  }

  suspend fun resetToInitialState(
    preserveSound: Boolean = true,
    preserveHaptics: Boolean = true,
  ) {
    val initialGameState = GameState(
      selectedTabRoute = ROUTE_WORKBENCH,
      soundEnabled = preserveSound,
      hapticsEnabled = preserveHaptics,
    )
    val freshOffers = PalletGenerator.generateDailyOffers(
      day = initialGameState.day,
      playerLevel = initialGameState.playerLevel,
    )
    val freshQuests = DailyQuestEngine.generateDailyQuests(
      day = initialGameState.day,
      playerLevel = initialGameState.playerLevel,
    )
    saveSnapshot(
      PersistedGameSnapshot(
        gameState = initialGameState,
        dailyOffers = freshOffers,
        dailyOffersDay = initialGameState.day,
        wonPallets = listOf(UpgradeRules.createWelcomePallet()),
        workbenchItems = emptyList(),
        shopShelfItems = emptyList(),
        upgradeLevels = UpgradeLevels(),
        ftueStep = FtueStep.STEP_1_UNBOX,
        dailyQuests = freshQuests,
        dailyQuestsDay = initialGameState.day,
        dailyQuestBonusClaimed = false,
        dailyScrapRunsUsed = 0,
        careerStats = CareerStats(),
      ),
    )
  }

  private fun encodeDailyOffers(offers: List<DailyPalletOffer>): String {
    val arr = JSONArray()
    offers.forEach { offer ->
      val obj = JSONObject()
        .put("offerId", offer.offerId)
        .put("palletSpecId", offer.palletSpecId)
        .put("palletName", offer.palletName)
        .put("requiredLevel", offer.requiredLevel)
        .put("basePrice", offer.basePrice)
        .put("openingBid", offer.openingBid)
        .put("weightKg", offer.weightKg)
        .put("originStamp", offer.originStamp)
        .put("boxCount", offer.boxCount)
        .put("hiddenItemIds", JSONArray(offer.hiddenItemIds))
        .put("xRayScanned", offer.xRayScanned)
        .put("xRayPreviewItemId", offer.xRayPreviewItemId ?: JSONObject.NULL)
        .put("status", offer.status.name)
        .put("finalPrice", offer.finalPrice ?: JSONObject.NULL)
        .put("winnerName", offer.winnerName ?: JSONObject.NULL)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeDailyOffers(raw: String?): List<DailyPalletOffer> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { index ->
        val obj = arr.getJSONObject(index)
        val hiddenArr = obj.optJSONArray("hiddenItemIds") ?: JSONArray()
        val hiddenIds = List(hiddenArr.length()) { i -> hiddenArr.getString(i) }
        val statusName = obj.optString("status", OfferStatus.AVAILABLE.name)
        DailyPalletOffer(
          offerId = obj.getString("offerId"),
          palletSpecId = obj.getString("palletSpecId"),
          palletName = obj.getString("palletName"),
          requiredLevel = obj.optInt("requiredLevel", 1),
          basePrice = obj.getInt("basePrice"),
          openingBid = obj.getInt("openingBid"),
          weightKg = obj.optDouble("weightKg", 12.0),
          originStamp = obj.optString("originStamp", "İstanbul Lojistik"),
          boxCount = obj.optInt("boxCount", hiddenIds.size.coerceAtLeast(3)),
          hiddenItemIds = hiddenIds,
          xRayScanned = obj.optBoolean("xRayScanned", false),
          xRayPreviewItemId = obj.optString("xRayPreviewItemId", "").ifBlank { null },
          status = runCatching { OfferStatus.valueOf(statusName) }.getOrDefault(OfferStatus.AVAILABLE),
          finalPrice = if (obj.isNull("finalPrice")) null else obj.optInt("finalPrice"),
          winnerName = if (obj.isNull("winnerName")) null else obj.optString("winnerName"),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeWonPallets(pallets: List<WonPallet>): String {
    val arr = JSONArray()
    pallets.forEach { pallet ->
      val obj = JSONObject()
        .put("id", pallet.id)
        .put("palletSpecId", pallet.palletSpecId)
        .put("palletName", pallet.palletName)
        .put("originStamp", pallet.originStamp)
        .put("weightKg", pallet.weightKg)
        .put("boxCount", pallet.boxCount)
        .put("paidAmount", pallet.paidAmount)
        .put("dayWon", pallet.dayWon)
        .put("itemIds", JSONArray(pallet.itemIds))
        .put("xRayRevealedItemId", pallet.xRayRevealedItemId ?: JSONObject.NULL)
        .put("isOpened", pallet.isOpened)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeWonPallets(raw: String?): List<WonPallet> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { index ->
        val obj = arr.getJSONObject(index)
        val itemArr = obj.optJSONArray("itemIds") ?: JSONArray()
        val itemIds = List(itemArr.length()) { i -> itemArr.getString(i) }
        WonPallet(
          id = obj.getString("id"),
          palletSpecId = obj.getString("palletSpecId"),
          palletName = obj.getString("palletName"),
          originStamp = obj.optString("originStamp", "İstanbul Lojistik"),
          weightKg = obj.optDouble("weightKg", 12.0),
          boxCount = obj.optInt("boxCount", itemIds.size),
          paidAmount = obj.optInt("paidAmount", 400),
          dayWon = obj.optInt("dayWon", 1),
          itemIds = itemIds,
          xRayRevealedItemId = if (obj.isNull("xRayRevealedItemId")) null else obj.optString("xRayRevealedItemId"),
          isOpened = obj.optBoolean("isOpened", false),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeWorkbenchItems(items: List<WorkbenchItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
      val obj = JSONObject()
        .put("instanceId", item.instanceId)
        .put("catalogItemId", item.catalogItemId)
        .put("sourcePalletName", item.sourcePalletName)
        .put("condition", item.condition.name)
        .put("initialDefect", item.initialDefect.name)
        .put("isReplica", item.isReplica)
        .put("inspected", item.inspected)
        .put("isCleaned", item.isCleaned)
        .put("isRepaired", item.isRepaired)
        .put("uvChecked", item.uvChecked)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeWorkbenchItems(raw: String?): List<WorkbenchItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { index ->
        val obj = arr.getJSONObject(index)
        val condName = obj.optString("condition", ConditionMultiplier.KIRIK_KIRLI.name)
        val defectName = obj.optString("initialDefect", InitialDefect.KIRLI.name)
        WorkbenchItem(
          instanceId = obj.getString("instanceId"),
          catalogItemId = obj.getString("catalogItemId"),
          sourcePalletName = obj.optString("sourcePalletName", "İhale Paleti"),
          condition = runCatching { ConditionMultiplier.valueOf(condName) }
            .getOrDefault(ConditionMultiplier.KIRIK_KIRLI),
          initialDefect = runCatching { InitialDefect.valueOf(defectName) }
            .getOrDefault(InitialDefect.KIRLI),
          isReplica = obj.optBoolean("isReplica", false),
          inspected = obj.optBoolean("inspected", false),
          isCleaned = obj.optBoolean("isCleaned", false),
          isRepaired = obj.optBoolean("isRepaired", false),
          uvChecked = obj.optBoolean("uvChecked", false),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeShopShelfItems(items: List<ShopShelfItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
      val obj = JSONObject()
        .put("instanceId", item.instanceId)
        .put("catalogItemId", item.catalogItemId)
        .put("sourcePalletName", item.sourcePalletName)
        .put("condition", item.condition.name)
        .put("listingMode", item.listingMode.name)
        .put("listedPrice", item.listedPrice)
        .put("pricePercent", item.pricePercent)
        .put("isActuallyReplica", item.isActuallyReplica)
        .put("dayListed", item.dayListed)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeShopShelfItems(raw: String?): List<ShopShelfItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { index ->
        val obj = arr.getJSONObject(index)
        val condName = obj.optString("condition", ConditionMultiplier.TEMIZLENMIS.name)
        val modeName = obj.optString("listingMode", ShelfListingMode.STANDARD.name)
        ShopShelfItem(
          instanceId = obj.getString("instanceId"),
          catalogItemId = obj.getString("catalogItemId"),
          sourcePalletName = obj.optString("sourcePalletName", "İhale Paleti"),
          condition = runCatching { ConditionMultiplier.valueOf(condName) }
            .getOrDefault(ConditionMultiplier.TEMIZLENMIS),
          listingMode = runCatching { ShelfListingMode.valueOf(modeName) }
            .getOrDefault(ShelfListingMode.STANDARD),
          listedPrice = obj.optInt("listedPrice", 100),
          pricePercent = ShopNegotiationEngine.clampPricePercent(obj.optInt("pricePercent", 100)),
          isActuallyReplica = obj.optBoolean("isActuallyReplica", false),
          dayListed = obj.optInt("dayListed", 1),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeDailyQuests(quests: List<DailyQuest>): String {
    val arr = JSONArray()
    quests.forEach { q ->
      val obj = JSONObject()
        .put("id", q.id)
        .put("type", q.type.name)
        .put("title", q.title)
        .put("subtitle", q.subtitle)
        .put("targetCategory", q.targetCategory?.name ?: JSONObject.NULL)
        .put("targetCount", q.targetCount)
        .put("progress", q.progress)
        .put("rewardCash", q.rewardCash)
        .put("rewardTickets", q.rewardTickets)
        .put("rewardReputation", q.rewardReputation)
        .put("claimed", q.claimed)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeDailyQuests(raw: String?): List<DailyQuest> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      List(arr.length()) { index ->
        val obj = arr.getJSONObject(index)
        val typeName = obj.optString("type", DailyQuestType.CLEAN_ITEMS.name)
        val catName = if (obj.isNull("targetCategory")) null else obj.optString("targetCategory", "")
        val category = catName?.takeIf { it.isNotBlank() }?.let { name ->
          runCatching { ItemCategory.valueOf(name) }.getOrNull()
        }
        DailyQuest(
          id = obj.getString("id"),
          type = runCatching { DailyQuestType.valueOf(typeName) }
            .getOrDefault(DailyQuestType.CLEAN_ITEMS),
          title = obj.optString("title", "Günlük Görev"),
          subtitle = obj.optString("subtitle", ""),
          targetCategory = category,
          targetCount = obj.optInt("targetCount", 1).coerceAtLeast(1),
          progress = obj.optInt("progress", 0).coerceAtLeast(0),
          rewardCash = obj.optInt("rewardCash", 250),
          rewardTickets = obj.optInt("rewardTickets", 0),
          rewardReputation = obj.optDouble("rewardReputation", 0.0),
          claimed = obj.optBoolean("claimed", false),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeCareerStats(stats: CareerStats): String = JSONObject()
    .put("discoveredCatalogIds", JSONArray(stats.discoveredCatalogIds.toList()))
    .put("claimedAchievementIds", JSONArray(stats.claimedAchievementIds.toList()))
    .put("totalPalletsOpened", stats.totalPalletsOpened)
    .put("totalItemsSold", stats.totalItemsSold)
    .put("totalRevenueEarned", stats.totalRevenueEarned)
    .put("totalEarnings", stats.totalEarnings)
    .put("totalRareFinds", stats.totalRareFinds)
    .put("totalQuestsCompleted", stats.totalQuestsCompleted)
    .put("bestSingleSalePrice", stats.bestSingleSalePrice)
    .put("bestDayNetProfit", stats.bestDayNetProfit)
    .put("totalTrapsScrapped", stats.totalTrapsScrapped)
    .put("totalFraudsCaught", stats.totalFraudsCaught)
    .put("totalScrapRunsCompleted", stats.totalScrapRunsCompleted)
    .toString()

  private fun decodeCareerStats(raw: String?): CareerStats {
    if (raw.isNullOrBlank()) return CareerStats()
    return runCatching {
      val obj = JSONObject(raw)
      val discArr = obj.optJSONArray("discoveredCatalogIds") ?: JSONArray()
      val discovered = buildSet {
        for (i in 0 until discArr.length()) {
          val id = discArr.optString(i)
          if (id.isNotBlank()) add(id)
        }
      }
      val achArr = obj.optJSONArray("claimedAchievementIds") ?: JSONArray()
      val claimed = buildSet {
        for (i in 0 until achArr.length()) {
          val id = achArr.optString(i)
          if (id.isNotBlank()) add(id)
        }
      }
      val revenue = obj.optInt("totalRevenueEarned", 0).coerceAtLeast(0)
      val earnings = obj.optInt("totalEarnings", revenue).coerceAtLeast(revenue)
      CareerStats(
        discoveredCatalogIds = discovered,
        claimedAchievementIds = claimed,
        totalPalletsOpened = obj.optInt("totalPalletsOpened", 0).coerceAtLeast(0),
        totalItemsSold = obj.optInt("totalItemsSold", 0).coerceAtLeast(0),
        totalRevenueEarned = revenue,
        totalEarnings = earnings,
        totalRareFinds = obj.optInt("totalRareFinds", 0).coerceAtLeast(0),
        totalQuestsCompleted = obj.optInt("totalQuestsCompleted", 0).coerceAtLeast(0),
        bestSingleSalePrice = obj.optInt("bestSingleSalePrice", 0).coerceAtLeast(0),
        bestDayNetProfit = obj.optInt("bestDayNetProfit", 0),
        totalTrapsScrapped = obj.optInt("totalTrapsScrapped", 0).coerceAtLeast(0),
        totalFraudsCaught = obj.optInt("totalFraudsCaught", 0).coerceAtLeast(0),
        totalScrapRunsCompleted = obj.optInt("totalScrapRunsCompleted", 0).coerceAtLeast(0),
      )
    }.getOrDefault(CareerStats())
  }
}
