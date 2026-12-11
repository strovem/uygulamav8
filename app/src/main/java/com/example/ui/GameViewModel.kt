package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameHaptics
import com.example.audio.SyntheticSoundEngine
import com.example.data.AuctionEngine
import com.example.data.CollectionAndStatsEngine
import com.example.data.DailyQuestEngine
import com.example.data.GameCatalog
import com.example.data.GameStateRepository
import com.example.data.PalletGenerator
import com.example.data.RestorationRules
import com.example.data.ShopNegotiationEngine
import com.example.data.UpgradeRules
import com.example.model.AchievementProgress
import com.example.model.ActiveAuctionState
import com.example.model.ActiveCustomerNegotiation
import com.example.model.ActiveScrapRescueState
import com.example.model.ActiveShopSession
import com.example.model.ActiveUnboxingState
import com.example.model.AuctionOutcome
import com.example.model.CareerStats
import com.example.model.CatalogItem
import com.example.model.ConditionMultiplier
import com.example.model.DailyFinanceSummary
import com.example.model.DailyPalletOffer
import com.example.model.DailyQuest
import com.example.model.DailyQuestType
import com.example.model.FtueStep
import com.example.model.GameState
import com.example.model.ItemCategory
import com.example.model.NegotiationOutcome
import com.example.model.OfferStatus
import com.example.model.PalletSpec
import com.example.model.PersistedGameSnapshot
import com.example.model.ROUTE_SHOP
import com.example.model.ROUTE_WAREHOUSE
import com.example.model.ROUTE_WORKBENCH
import com.example.model.RarityTier
import com.example.model.ShelfListingMode
import com.example.model.ShopShelfItem
import com.example.model.ShopSubTab
import com.example.model.UpgradeLevels
import com.example.model.UpgradePreviewSpec
import com.example.model.UpgradeType
import com.example.model.WonPallet
import com.example.model.WorkbenchItem
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GameUiState(
  val isLoaded: Boolean = false,
  val gameState: GameState = GameState(),
  val dailyOffers: List<DailyPalletOffer> = emptyList(),
  val wonPallets: List<WonPallet> = emptyList(),
  val workbenchItems: List<WorkbenchItem> = emptyList(),
  val shopShelfItems: List<ShopShelfItem> = emptyList(),
  val activeAuction: ActiveAuctionState? = null,
  val activeUnboxing: ActiveUnboxingState? = null,
  val activeRestorationItemId: String? = null,
  val activeShopSession: ActiveShopSession? = null,
  val activeScrapRescue: ActiveScrapRescueState? = null,
  val endOfDaySummary: DailyFinanceSummary? = null,
  val selectedShopSubTab: ShopSubTab = ShopSubTab.RAFLARIM,
  val dailySalesRevenue: Int = 0,
  val dailyPalletCost: Int = 0,
  val upgradeLevels: UpgradeLevels = UpgradeLevels(),
  val ftueStep: FtueStep = FtueStep.COMPLETED,
  val dailyQuests: List<DailyQuest> = emptyList(),
  val dailyQuestBonusClaimed: Boolean = false,
  val showDailyQuestsOverlay: Boolean = false,
  val questRewardCelebrationNonce: Int = 0,
  val questRewardCelebrationAmount: Int = 0,
  val dailyScrapRunsUsed: Int = 0,
  val careerStats: CareerStats = CareerStats(),
  val showCollectionOverlay: Boolean = false,
  val achievementCelebrationNonce: Int = 0,
  val achievementCelebrationAmount: Int = 0,
  val pallets: List<PalletSpec> = GameCatalog.pallets,
  val multipliers: List<ConditionMultiplier> = GameCatalog.conditionMultipliers,
  val allItems: List<CatalogItem> = GameCatalog.starterItems,
  val upgrades: List<UpgradePreviewSpec> = GameCatalog.upgradePreviews,
  val selectedCategory: ItemCategory? = null,
  val selectedRarity: RarityTier? = null,
  val selectedPallet: PalletSpec? = null,
  val selectedItem: CatalogItem? = null,
  val showStatusDialog: Boolean = false,
  val statusToastMessage: String? = null,
  val lastOpenedPalletName: String? = null,
) {
  val filteredItems: List<CatalogItem>
    get() = allItems.filter { item ->
      val categoryMatches = selectedCategory == null || item.category == selectedCategory
      val rarityMatches = selectedRarity == null || item.rarity == selectedRarity
      categoryMatches && rarityMatches
    }

  val allDailyOffersSettled: Boolean
    get() = dailyOffers.isNotEmpty() && dailyOffers.all { it.status != OfferStatus.AVAILABLE }

  val unopenedPalletsCount: Int
    get() = wonPallets.count { !it.isOpened }

  val maxShelfCapacity: Int
    get() = UpgradeRules.maxShelfCapacity(upgradeLevels)

  val isBankruptcyRescueAvailable: Boolean
    get() = UpgradeRules.isBankruptcyRescueAvailable(gameState.cash, shopShelfItems.size) &&
      UpgradeRules.canStartScrapRun(dailyScrapRunsUsed, isBankrupt = true)

  val remainingDailyScrapRuns: Int
    get() = UpgradeRules.remainingDailyScrapRuns(dailyScrapRunsUsed)

  val canStartScrapRun: Boolean
    get() = UpgradeRules.canStartScrapRun(
      dailyScrapRunsUsed = dailyScrapRunsUsed,
      isBankrupt = UpgradeRules.isBankruptcyRescueAvailable(gameState.cash, shopShelfItems.size),
    )

  val activeRestorationItem: WorkbenchItem?
    get() = activeRestorationItemId?.let { id ->
      workbenchItems.firstOrNull { it.instanceId == id }
    }

  val claimableQuestsCount: Int
    get() {
      val questClaims = dailyQuests.count { it.isClaimable }
      val bonusClaim = if (DailyQuestEngine.canClaimAllBonus(dailyQuests, dailyQuestBonusClaimed)) 1 else 0
      return questClaims + bonusClaim
    }

  val completedQuestsCount: Int
    get() = dailyQuests.count { it.isCompleted }

  val achievements: List<AchievementProgress>
    get() = CollectionAndStatsEngine.evaluateAchievements(careerStats, allItems)

  val claimableAchievementsCount: Int
    get() = CollectionAndStatsEngine.claimableCount(careerStats, allItems)

  val unlockedTrophiesCount: Int
    get() = CollectionAndStatsEngine.unlockedCount(careerStats, allItems)

  val discoveredCatalogCount: Int
    get() {
      val validIds = allItems.map { it.id }.toSet()
      return careerStats.discoveredCatalogIds.count { it in validIds }
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = GameStateRepository(application.applicationContext)
  private val soundEngine = SyntheticSoundEngine(application.applicationContext)
  private val haptics = GameHaptics(application.applicationContext)
  private val catalogById = GameCatalog.starterItems.associateBy { it.id }

  val gameHaptics: GameHaptics
    get() = haptics

  private data class LocalUiState(
    val selectedCategory: ItemCategory? = null,
    val selectedRarity: RarityTier? = null,
    val selectedPallet: PalletSpec? = null,
    val selectedItem: CatalogItem? = null,
    val showStatusDialog: Boolean = false,
    val isLoaded: Boolean = false,
    val activeAuction: ActiveAuctionState? = null,
    val activeUnboxing: ActiveUnboxingState? = null,
    val activeRestorationItemId: String? = null,
    val activeShopSession: ActiveShopSession? = null,
    val activeScrapRescue: ActiveScrapRescueState? = null,
    val endOfDaySummary: DailyFinanceSummary? = null,
    val selectedShopSubTab: ShopSubTab = ShopSubTab.RAFLARIM,
    val statusToastMessage: String? = null,
    val lastOpenedPalletName: String? = null,
    val showDailyQuestsOverlay: Boolean = false,
    val questRewardCelebrationNonce: Int = 0,
    val questRewardCelebrationAmount: Int = 0,
    val showCollectionOverlay: Boolean = false,
    val achievementCelebrationNonce: Int = 0,
    val achievementCelebrationAmount: Int = 0,
  )

  private val localUiState = MutableStateFlow(LocalUiState())
  private var latestSnapshot: PersistedGameSnapshot = PersistedGameSnapshot()
  private var auctionLoopJob: Job? = null
  private var rivalCooldownMs: Long = 1_100L
  private var lastTapeSoundBucket: Int = -1
  private var lastAuctionWarningSecond: Int = -1

  val uiState: StateFlow<GameUiState> =
    combine(repository.snapshotFlow, localUiState) { snapshot, local ->
      latestSnapshot = snapshot
      soundEngine.enabled = snapshot.gameState.soundEnabled
      haptics.enabled = snapshot.gameState.hapticsEnabled
      GameUiState(
        isLoaded = local.isLoaded,
        gameState = snapshot.gameState,
        dailyOffers = snapshot.dailyOffers,
        wonPallets = snapshot.wonPallets,
        workbenchItems = snapshot.workbenchItems,
        shopShelfItems = snapshot.shopShelfItems,
        activeAuction = local.activeAuction,
        activeUnboxing = local.activeUnboxing,
        activeRestorationItemId = local.activeRestorationItemId,
        activeShopSession = local.activeShopSession,
        activeScrapRescue = local.activeScrapRescue,
        endOfDaySummary = local.endOfDaySummary,
        selectedShopSubTab = local.selectedShopSubTab,
        dailySalesRevenue = snapshot.dailySalesRevenue,
        dailyPalletCost = snapshot.dailyPalletCost,
        upgradeLevels = snapshot.upgradeLevels,
        ftueStep = snapshot.ftueStep,
        dailyQuests = snapshot.dailyQuests,
        dailyQuestBonusClaimed = snapshot.dailyQuestBonusClaimed,
        showDailyQuestsOverlay = local.showDailyQuestsOverlay,
        questRewardCelebrationNonce = local.questRewardCelebrationNonce,
        questRewardCelebrationAmount = local.questRewardCelebrationAmount,
        dailyScrapRunsUsed = snapshot.dailyScrapRunsUsed,
        careerStats = snapshot.careerStats,
        showCollectionOverlay = local.showCollectionOverlay,
        achievementCelebrationNonce = local.achievementCelebrationNonce,
        achievementCelebrationAmount = local.achievementCelebrationAmount,
        selectedCategory = local.selectedCategory,
        selectedRarity = local.selectedRarity,
        selectedPallet = local.selectedPallet,
        selectedItem = local.selectedItem,
        showStatusDialog = local.showStatusDialog,
        statusToastMessage = local.statusToastMessage,
        lastOpenedPalletName = local.lastOpenedPalletName,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = GameUiState(),
    )

  init {
    viewModelScope.launch {
      repository.ensureInitialized()
      localUiState.update { it.copy(isLoaded = true) }
    }
  }

  fun playClickSound() {
    soundEngine.playUiClick()
  }

  fun selectTab(route: String) {
    soundEngine.playUiClick()
    viewModelScope.launch {
      repository.saveSelectedTab(route)
    }
  }

  fun selectShopSubTab(subTab: ShopSubTab) {
    soundEngine.playUiClick()
    localUiState.update { it.copy(selectedShopSubTab = subTab) }
  }

  fun toggleSound() {
    val nextEnabled = !latestSnapshot.gameState.soundEnabled
    soundEngine.enabled = nextEnabled
    haptics.lightClick()
    if (nextEnabled) {
      soundEngine.playCoinSound()
    }
    viewModelScope.launch {
      repository.saveSoundEnabled(nextEnabled)
    }
  }

  fun toggleHaptics() {
    val nextEnabled = !latestSnapshot.gameState.hapticsEnabled
    haptics.enabled = nextEnabled
    soundEngine.playUiClick()
    if (nextEnabled) {
      haptics.mediumSnap()
    }
    viewModelScope.launch {
      repository.saveHapticsEnabled(nextEnabled)
    }
  }

  fun scanOfferWithXRay(offerId: String) {
    val snapshot = latestSnapshot
    val offer = snapshot.dailyOffers.firstOrNull { it.offerId == offerId } ?: return
    if (offer.status != OfferStatus.AVAILABLE || offer.xRayScanned) return

    if (snapshot.gameState.customsTickets <= 0) {
      showTransientMessage("Gümrük biletin kalmadı! Sonraki güne geçerek bilet yenileyebilirsin.")
      return
    }

    val previewItemId = PalletGenerator.pickXRayPreviewItemId(offer)
    val previewRarity = catalogById[previewItemId]?.rarity ?: RarityTier.YAYGIN
    soundEngine.playItemReveal(previewRarity)

    val updatedOffers = snapshot.dailyOffers.map {
      if (it.offerId == offerId) {
        it.copy(xRayScanned = true, xRayPreviewItemId = previewItemId)
      } else {
        it
      }
    }
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        customsTickets = (snapshot.gameState.customsTickets - 1).coerceAtLeast(0),
      ),
      dailyOffers = updatedOffers,
    )
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
    }
  }

  fun startAuction(offerId: String) {
    val snapshot = latestSnapshot
    val offer = snapshot.dailyOffers.firstOrNull { it.offerId == offerId } ?: return
    if (offer.status != OfferStatus.AVAILABLE) return

    if (snapshot.gameState.cash < offer.openingBid + 50) {
      showTransientMessage(
        "Bu ihaleye teklif verebilmek için en az ${Formatters.formatTry(offer.openingBid + 50)} nakit gerekiyor.",
      )
      return
    }

    auctionLoopJob?.cancel()
    val initialAuction = AuctionEngine.createAuction(offer)
    rivalCooldownMs = 1_150L
    lastAuctionWarningSecond = -1
    localUiState.update { it.copy(activeAuction = initialAuction) }
    launchAuctionTicker()
  }

  fun placePlayerBid(increment: Int) {
    val current = localUiState.value.activeAuction ?: return
    if (current.outcome != AuctionOutcome.RUNNING) return

    val nextAmount = current.currentBid + increment
    if (nextAmount > latestSnapshot.gameState.cash) {
      haptics.warningBuzz()
      showTransientMessage("Yetersiz nakit! En fazla ${Formatters.formatTry(latestSnapshot.gameState.cash)} verebilirsin.")
      return
    }

    soundEngine.playUiClick()
    haptics.mediumSnap()
    lastAuctionWarningSecond = -1
    val updated = AuctionEngine.placePlayerBid(
      state = current,
      increment = increment,
      playerCash = latestSnapshot.gameState.cash,
    )
    rivalCooldownMs = 950L
    localUiState.update { it.copy(activeAuction = updated) }
  }

  fun withdrawFromAuction() {
    val current = localUiState.value.activeAuction ?: return
    if (current.outcome != AuctionOutcome.RUNNING) {
      dismissAuctionModal()
      return
    }

    auctionLoopJob?.cancel()
    val ended = AuctionEngine.withdrawPlayer(current)
    localUiState.update { it.copy(activeAuction = ended) }
    settleAuctionResult(ended)
  }

  fun dismissAuctionModal() {
    val current = localUiState.value.activeAuction ?: return
    if (current.outcome == AuctionOutcome.RUNNING) {
      withdrawFromAuction()
      return
    }
    auctionLoopJob?.cancel()
    localUiState.update { it.copy(activeAuction = null) }
  }

  fun startUnboxing(palletId: String) {
    val snapshot = latestSnapshot
    val target = snapshot.wonPallets.firstOrNull { it.id == palletId && !it.isOpened } ?: return
    val preparedItems = if (target.id == UpgradeRules.WELCOME_PALLET_ID) {
      UpgradeRules.createWelcomeWorkbenchItems()
    } else {
      PalletGenerator.openWonPalletToWorkbenchItems(target)
    }
    lastTapeSoundBucket = -1
    localUiState.update {
      it.copy(
        activeUnboxing = ActiveUnboxingState(
          wonPallet = target,
          preparedItems = preparedItems,
          tapeProgress = 0f,
          isBoxOpen = false,
          revealedCount = 0,
          jackpotNonce = 0,
        ),
      )
    }
  }

  fun advanceTapeSlice(deltaFraction: Float) {
    if (deltaFraction <= 0f) return
    val current = localUiState.value.activeUnboxing ?: return
    if (current.isBoxOpen) return

    val nextProgress = (current.tapeProgress + deltaFraction).coerceIn(0f, 1f)
    val bucket = (nextProgress * 8f).toInt()
    if (bucket > lastTapeSoundBucket && nextProgress < 1f) {
      lastTapeSoundBucket = bucket
      soundEngine.playTapeTear(nextProgress)
      haptics.tapeSliceTick()
    }

    val nowOpen = nextProgress >= 0.99f
    if (nowOpen) {
      soundEngine.playBoxOpen()
      soundEngine.playGoldShimmer(0.98f)
      haptics.heavySuccess()
    }

    localUiState.update {
      it.copy(
        activeUnboxing = current.copy(
          tapeProgress = if (nowOpen) 1f else nextProgress,
          isBoxOpen = nowOpen,
        ),
      )
    }
  }

  fun revealNextUnboxingItem() {
    val current = localUiState.value.activeUnboxing ?: return
    if (!current.isBoxOpen || current.allRevealed) return

    val nextCount = (current.revealedCount + 1).coerceAtMost(current.totalItems)
    val revealedItem = current.preparedItems.getOrNull(nextCount - 1)
    val rarity = revealedItem?.let { catalogById[it.catalogItemId]?.rarity } ?: RarityTier.YAYGIN

    soundEngine.playItemReveal(rarity)
    val isJackpotRarity = rarity == RarityTier.NADIR ||
      rarity == RarityTier.EPIK ||
      rarity == RarityTier.EFSANEVI
    when (rarity) {
      RarityTier.TUZAK -> haptics.warningBuzz()
      RarityTier.EPIK, RarityTier.EFSANEVI -> haptics.celebrationBurst()
      else -> haptics.mediumSnap()
    }
    if (isJackpotRarity) {
      val pitch = when (rarity) {
        RarityTier.EFSANEVI -> 1.18f
        RarityTier.EPIK -> 1.08f
        else -> 1.0f
      }
      soundEngine.playGoldShimmer(pitch)
    }

    localUiState.update {
      it.copy(
        activeUnboxing = current.copy(
          revealedCount = nextCount,
          jackpotNonce = if (isJackpotRarity) current.jackpotNonce + 1 else current.jackpotNonce,
        ),
      )
    }
  }

  fun completeUnboxing() {
    val unboxing = localUiState.value.activeUnboxing ?: return
    if (!unboxing.isBoxOpen) {
      localUiState.update { it.copy(activeUnboxing = null) }
      return
    }

    val snapshot = latestSnapshot
    val updatedPallets = snapshot.wonPallets.map {
      if (it.id == unboxing.wonPallet.id) it.copy(isOpened = true) else it
    }
    val nextFtue = if (snapshot.ftueStep == FtueStep.STEP_1_UNBOX) {
      FtueStep.STEP_2_CLEAN
    } else {
      snapshot.ftueStep
    }
    val updatedQuests = DailyQuestEngine.onPalletOpened(snapshot.dailyQuests)
    val newlyCompletedQuest = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
    val updatedCareer = CollectionAndStatsEngine.recordPalletOpened(
      stats = snapshot.careerStats,
      revealedCatalogIds = unboxing.preparedItems.map { it.catalogItemId },
      catalogById = catalogById,
    )
    val updatedSnapshot = snapshot.copy(
      wonPallets = updatedPallets,
      workbenchItems = unboxing.preparedItems + snapshot.workbenchItems,
      ftueStep = nextFtue,
      dailyQuests = updatedQuests,
      careerStats = updatedCareer,
    )
    latestSnapshot = updatedSnapshot

    soundEngine.playCoinSound()
    haptics.mediumSnap()
    localUiState.update {
      it.copy(
        activeUnboxing = null,
        lastOpenedPalletName = unboxing.wonPallet.palletName,
      )
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val questNote = newlyCompletedQuest?.let { " • Görev tamam: ${it.title}!" } ?: ""
      showTransientMessage(
        "${unboxing.wonPallet.palletName} açıldı! Ürünlere dokunarak restore edebilirsin.$questNote",
      )
    }
  }

  fun dismissUnboxing() {
    val unboxing = localUiState.value.activeUnboxing ?: return
    if (unboxing.isBoxOpen) {
      completeUnboxing()
    } else {
      localUiState.update { it.copy(activeUnboxing = null) }
    }
  }

  // --- Restoration & Inspection Mini-Games ---

  fun openRestoration(instanceId: String) {
    soundEngine.playUiClick()
    localUiState.update { it.copy(activeRestorationItemId = instanceId) }
  }

  fun dismissRestoration() {
    localUiState.update { it.copy(activeRestorationItemId = null) }
  }

  fun playRepairStepSound(stepIndex: Int) {
    soundEngine.playRepairClick(stepIndex)
    haptics.mediumSnap()
  }

  fun completeCleaning(instanceId: String) {
    updateWorkbenchItem(
      instanceId = instanceId,
      questUpdate = { DailyQuestEngine.onItemCleaned(it) },
    ) { item ->
      if (item.isCleaned) return@updateWorkbenchItem item
      soundEngine.playSuccessFanfare()
      haptics.heavySuccess()
      val cleaned = item.copy(isCleaned = true)
      cleaned.copy(condition = RestorationRules.computeCondition(cleaned))
    }
  }

  fun completeRepair(instanceId: String) {
    updateWorkbenchItem(instanceId) { item ->
      if (item.isRepaired) return@updateWorkbenchItem item
      soundEngine.playSuccessFanfare()
      haptics.heavySuccess()
      val repaired = item.copy(isRepaired = true)
      repaired.copy(condition = RestorationRules.computeCondition(repaired))
    }
  }

  fun completeUvCheck(instanceId: String) {
    updateWorkbenchItem(
      instanceId = instanceId,
      questUpdate = { DailyQuestEngine.onUvChecked(it) },
    ) { item ->
      if (item.uvChecked) return@updateWorkbenchItem item
      soundEngine.playUvReveal(isOriginal = !item.isReplica)
      if (!item.isReplica) haptics.heavySuccess() else haptics.warningBuzz()
      val checked = item.copy(uvChecked = true, inspected = true)
      checked.copy(condition = RestorationRules.computeCondition(checked))
    }
  }

  fun scrapTrapItem(instanceId: String) {
    val snapshot = latestSnapshot
    val target = snapshot.workbenchItems.firstOrNull { it.instanceId == instanceId } ?: return
    val catalogItem = catalogById[target.catalogItemId] ?: return
    if (catalogItem.rarity != RarityTier.TUZAK) return

    val reward = UpgradeRules.TRAP_SCRAP_VALUE
    val updatedQuests = DailyQuestEngine.onScrapCollected(snapshot.dailyQuests, pieceCount = 1)
    val newlyCompleted = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
    val updatedCareer = CollectionAndStatsEngine.recordTrapsScrapped(
      stats = snapshot.careerStats,
      count = 1,
      rewardCash = reward,
    )
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(cash = snapshot.gameState.cash + reward),
      workbenchItems = snapshot.workbenchItems.filterNot { it.instanceId == instanceId },
      dailyQuests = updatedQuests,
      careerStats = updatedCareer,
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(0.95f)
    haptics.mediumSnap()
    if (localUiState.value.activeRestorationItemId == instanceId) {
      localUiState.update { it.copy(activeRestorationItemId = null) }
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val questNote = newlyCompleted?.let { " • Görev tamam: ${it.title}!" } ?: ""
      showTransientMessage("${catalogItem.name} hurdaya ayrıldı (+${Formatters.formatTry(reward)}).$questNote")
    }
  }

  fun scrapAllTrapItems() {
    val snapshot = latestSnapshot
    val trapIds = snapshot.workbenchItems
      .filter { wb -> catalogById[wb.catalogItemId]?.rarity == RarityTier.TUZAK }
      .map { it.instanceId }
      .toSet()
    if (trapIds.isEmpty()) return

    val count = trapIds.size
    val totalReward = count * UpgradeRules.TRAP_SCRAP_VALUE
    val updatedQuests = DailyQuestEngine.onScrapCollected(snapshot.dailyQuests, pieceCount = count)
    val newlyCompleted = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
    val updatedCareer = CollectionAndStatsEngine.recordTrapsScrapped(
      stats = snapshot.careerStats,
      count = count,
      rewardCash = totalReward,
    )
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(cash = snapshot.gameState.cash + totalReward),
      workbenchItems = snapshot.workbenchItems.filterNot { it.instanceId in trapIds },
      dailyQuests = updatedQuests,
      careerStats = updatedCareer,
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(1.05f)
    haptics.heavySuccess()
    if (localUiState.value.activeRestorationItemId in trapIds) {
      localUiState.update { it.copy(activeRestorationItemId = null) }
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val questNote = newlyCompleted?.let { " • Görev tamam: ${it.title}!" } ?: ""
      showTransientMessage("$count tuzak ürün tek tıkla hurdaya ayrıldı (+${Formatters.formatTry(totalReward)})!$questNote")
    }
  }

  fun moveItemToShopShelf(
    instanceId: String,
    listingMode: ShelfListingMode,
  ) {
    val snapshot = latestSnapshot
    val maxCap = UpgradeRules.maxShelfCapacity(snapshot.upgradeLevels)
    if (snapshot.shopShelfItems.size >= maxCap) {
      showTransientMessage(
        "Raf kapasitesi dolu ($maxCap/$maxCap)! Ürün sat veya Yükseltmeler'den Raf Kapasitesi'ni artır.",
      )
      return
    }
    val target = snapshot.workbenchItems.firstOrNull { it.instanceId == instanceId } ?: return
    val catalogItem = catalogById[target.catalogItemId] ?: GameCatalog.starterItems.first()

    val (effectiveCondition, listedPrice) = RestorationRules.computeListingPrice(
      baseValue = catalogItem.baseValue,
      item = target,
      listingMode = listingMode,
    )

    val shelfItem = ShopShelfItem(
      instanceId = target.instanceId,
      catalogItemId = target.catalogItemId,
      sourcePalletName = target.sourcePalletName,
      condition = effectiveCondition,
      listingMode = listingMode,
      listedPrice = listedPrice,
      isActuallyReplica = target.isReplica,
      dayListed = snapshot.gameState.day,
    )

    val advancingFtueToSell = snapshot.ftueStep == FtueStep.STEP_2_CLEAN
    val nextFtue = if (advancingFtueToSell) FtueStep.STEP_3_SELL else snapshot.ftueStep
    val nextTab = if (advancingFtueToSell) ROUTE_SHOP else snapshot.gameState.selectedTabRoute

    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(selectedTabRoute = nextTab),
      workbenchItems = snapshot.workbenchItems.filterNot { it.instanceId == instanceId },
      shopShelfItems = listOf(shelfItem) + snapshot.shopShelfItems,
      ftueStep = nextFtue,
    )
    latestSnapshot = updatedSnapshot

    soundEngine.playCoinSound()
    localUiState.update {
      it.copy(
        activeRestorationItemId = null,
        selectedShopSubTab = ShopSubTab.RAFLARIM,
      )
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val tag = when (listingMode) {
        ShelfListingMode.LABELED_REPLICA -> "Replika etiketiyle"
        ShelfListingMode.RISKY_AS_ORIGINAL -> "Riskli Orijinal etiketiyle"
        ShelfListingMode.CERTIFIED_ORIGINAL -> "Sertifikalı olarak"
        ShelfListingMode.STANDARD -> "Dükkân rafına"
      }
      showTransientMessage("${catalogItem.name} $tag ${Formatters.formatTry(listedPrice)} fiyatla rafa kondu.")
    }
  }

  private fun updateWorkbenchItem(
    instanceId: String,
    questUpdate: ((List<DailyQuest>) -> List<DailyQuest>)? = null,
    transform: (WorkbenchItem) -> WorkbenchItem,
  ) {
    val snapshot = latestSnapshot
    var changed = false
    val updatedItems = snapshot.workbenchItems.map { item ->
      if (item.instanceId == instanceId) {
        val next = transform(item)
        if (next != item) changed = true
        next
      } else {
        item
      }
    }
    if (!changed) return
    val updatedQuests = questUpdate?.invoke(snapshot.dailyQuests) ?: snapshot.dailyQuests
    val newlyCompleted = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
    val updatedSnapshot = snapshot.copy(
      workbenchItems = updatedItems,
      dailyQuests = updatedQuests,
    )
    latestSnapshot = updatedSnapshot
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      if (newlyCompleted != null) {
        showTransientMessage("Görev Tamamlandı: ${newlyCompleted.title}! Ödülünü Görevler'den al.")
      }
    }
  }

  // --- Shop Pricing, Customer Negotiation & End-of-Day Cycle ---

  fun updateShelfPricePercent(instanceId: String, pricePercent: Int) {
    val clamped = ShopNegotiationEngine.clampPricePercent(pricePercent)
    val snapshot = latestSnapshot
    var changed = false
    val updatedShelf = snapshot.shopShelfItems.map { item ->
      if (item.instanceId == instanceId && item.pricePercent != clamped) {
        changed = true
        item.copy(pricePercent = clamped)
      } else {
        item
      }
    }
    if (!changed) return
    val updatedSnapshot = snapshot.copy(shopShelfItems = updatedShelf)
    latestSnapshot = updatedSnapshot
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
    }
  }

  fun openShopForCustomers() {
    val snapshot = latestSnapshot
    if (snapshot.shopShelfItems.isEmpty()) {
      showTransientMessage("Dükkânı açmak için önce Tezgâh'tan en az 1 ürünü rafa koymalısın.")
      return
    }
    val session = ShopNegotiationEngine.startShopSession(
      shelfItems = snapshot.shopShelfItems,
      catalogById = catalogById,
      reputation = snapshot.gameState.reputation,
      cashierLevel = snapshot.upgradeLevels.cashierHelperLevel,
    ) ?: return
    soundEngine.playDoorBell()
    localUiState.update { it.copy(activeShopSession = session) }
  }

  fun acceptCustomerOffer() {
    val session = localUiState.value.activeShopSession ?: return
    val current = session.currentNegotiation
    if (current.outcome != NegotiationOutcome.IN_PROGRESS) return

    val resolved = ShopNegotiationEngine.acceptCurrentOffer(current)
    applyNegotiationResolution(session, resolved)
  }

  fun submitCounterOffer(counterPrice: Int) {
    val session = localUiState.value.activeShopSession ?: return
    val current = session.currentNegotiation
    if (current.outcome != NegotiationOutcome.IN_PROGRESS) return

    val next = ShopNegotiationEngine.submitCounterOffer(
      negotiation = current,
      counterPrice = counterPrice,
      cashierLevel = latestSnapshot.upgradeLevels.cashierHelperLevel,
    )
    if (next.outcome == NegotiationOutcome.IN_PROGRESS) {
      soundEngine.playRepairClick(next.round)
      localUiState.update { it.copy(activeShopSession = session.copy(currentNegotiation = next)) }
    } else {
      applyNegotiationResolution(session, next)
    }
  }

  fun rejectCustomer() {
    val session = localUiState.value.activeShopSession ?: return
    val current = session.currentNegotiation
    if (current.outcome != NegotiationOutcome.IN_PROGRESS) return

    soundEngine.playUiClick()
    val rejected = ShopNegotiationEngine.rejectCustomer(current)
    localUiState.update {
      it.copy(
        activeShopSession = session.copy(
          currentNegotiation = rejected,
          customersServed = session.customersServed + 1,
        ),
      )
    }
  }

  fun advanceToNextCustomer() {
    val session = localUiState.value.activeShopSession ?: return
    val snapshot = latestSnapshot
    val nextArchetype = session.remainingArchetypes.firstOrNull()

    if (nextArchetype == null || snapshot.shopShelfItems.isEmpty()) {
      localUiState.update { it.copy(activeShopSession = null) }
      openEndOfDayReport()
      return
    }

    val chosenItem = ShopNegotiationEngine.pickItemForCustomer(
      archetype = nextArchetype,
      shelfItems = snapshot.shopShelfItems,
      catalogById = catalogById,
    )
    val catalogItem = catalogById[chosenItem.catalogItemId] ?: GameCatalog.starterItems.first()
    val nextNegotiation = ShopNegotiationEngine.createNegotiation(
      customerIndex = session.currentNegotiation.customerIndex + 1,
      totalCustomers = session.totalPlannedCustomers,
      archetype = nextArchetype,
      shelfItem = chosenItem,
      catalogItem = catalogItem,
      reputation = snapshot.gameState.reputation,
      cashierLevel = snapshot.upgradeLevels.cashierHelperLevel,
    )
    soundEngine.playDoorBell()
    localUiState.update {
      it.copy(
        activeShopSession = session.copy(
          remainingArchetypes = session.remainingArchetypes.drop(1),
          currentNegotiation = nextNegotiation,
        ),
      )
    }
  }

  fun closeShopEarlyAndReport() {
    localUiState.update { it.copy(activeShopSession = null) }
    openEndOfDayReport()
  }

  private fun applyNegotiationResolution(
    session: ActiveShopSession,
    resolved: ActiveCustomerNegotiation,
  ) {
    val snapshot = latestSnapshot
    val updatedSession = session.copy(
      currentNegotiation = resolved,
      customersServed = session.customersServed + 1,
    )
    localUiState.update { it.copy(activeShopSession = updatedSession) }

    when (resolved.outcome) {
      NegotiationOutcome.SOLD -> {
        val salePrice = resolved.finalAgreedPrice ?: resolved.currentOffer
        val nextRep = ((snapshot.gameState.reputation + resolved.reputationDelta) * 10.0)
          .roundToInt().div(10.0)
          .coerceIn(1.0, 5.0)
        val completedFtueNow = snapshot.ftueStep == FtueStep.STEP_3_SELL
        val nextFtue = if (completedFtueNow) FtueStep.COMPLETED else snapshot.ftueStep
        val updatedQuests = DailyQuestEngine.onItemSold(
          quests = snapshot.dailyQuests,
          category = resolved.catalogItem.category,
          salePrice = salePrice,
        )
        val newlyCompleted = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
        val updatedCareer = CollectionAndStatsEngine.recordSale(
          stats = snapshot.careerStats,
          catalogId = resolved.catalogItem.id,
          salePrice = salePrice,
        )
        val updatedSnapshot = snapshot.copy(
          gameState = snapshot.gameState.copy(
            cash = snapshot.gameState.cash + salePrice,
            reputation = nextRep,
          ),
          shopShelfItems = snapshot.shopShelfItems.filterNot {
            it.instanceId == resolved.shelfItem.instanceId
          },
          dailySalesRevenue = snapshot.dailySalesRevenue + salePrice,
          dailyItemsSoldCount = snapshot.dailyItemsSoldCount + 1,
          dailyReputationDelta = ((snapshot.dailyReputationDelta + resolved.reputationDelta) * 10.0)
            .roundToInt().div(10.0),
          ftueStep = nextFtue,
          dailyQuests = updatedQuests,
          careerStats = updatedCareer,
        )
        latestSnapshot = updatedSnapshot
        soundEngine.playCoinSound()
        soundEngine.playGoldShimmer(1.04f)
        haptics.heavySuccess()
        if (completedFtueNow || newlyCompleted != null) {
          soundEngine.playSuccessFanfare()
        }
        viewModelScope.launch {
          repository.saveSnapshot(updatedSnapshot)
          if (completedFtueNow) {
            showTransientMessage("Tebrikler! Eğitimi tamamladın — artık İhale Deposu'nda büyük paletlerin peşine düşebilirsin.")
          } else if (newlyCompleted != null) {
            showTransientMessage("Görev Tamamlandı: ${newlyCompleted.title}! Ödülünü Görevler'den al.")
          }
        }
      }

      NegotiationOutcome.CAUGHT_FRAUD -> {
        val fine = resolved.fraudFineAmount
        val nextRep = ((snapshot.gameState.reputation + resolved.reputationDelta) * 10.0)
          .roundToInt().div(10.0)
          .coerceIn(1.0, 5.0)
        val updatedSnapshot = snapshot.copy(
          gameState = snapshot.gameState.copy(
            cash = (snapshot.gameState.cash - fine).coerceAtLeast(0),
            reputation = nextRep,
          ),
          // Counterfeit item confiscated as evidence
          shopShelfItems = snapshot.shopShelfItems.filterNot {
            it.instanceId == resolved.shelfItem.instanceId
          },
          dailyFraudFines = snapshot.dailyFraudFines + fine,
          dailyFraudCatchCount = snapshot.dailyFraudCatchCount + 1,
          dailyReputationDelta = ((snapshot.dailyReputationDelta + resolved.reputationDelta) * 10.0)
            .roundToInt().div(10.0),
          careerStats = CollectionAndStatsEngine.recordFraudCaught(snapshot.careerStats),
        )
        latestSnapshot = updatedSnapshot
        soundEngine.playFraudAlarm()
        haptics.warningBuzz()
        viewModelScope.launch {
          repository.saveSnapshot(updatedSnapshot)
        }
      }

      NegotiationOutcome.WALKED_OUT -> {
        soundEngine.playUvReveal(isOriginal = false)
        haptics.warningBuzz()
      }

      NegotiationOutcome.REJECTED, NegotiationOutcome.IN_PROGRESS -> Unit
    }
  }

  fun openEndOfDayReport() {
    val snapshot = latestSnapshot
    val summary = ShopNegotiationEngine.buildDailySummary(
      day = snapshot.gameState.day,
      salesRevenue = snapshot.dailySalesRevenue,
      itemsSoldCount = snapshot.dailyItemsSoldCount,
      palletCost = snapshot.dailyPalletCost,
      fraudFines = snapshot.dailyFraudFines,
      fraudCatchCount = snapshot.dailyFraudCatchCount,
      reputationDelta = snapshot.dailyReputationDelta,
      currentCash = snapshot.gameState.cash,
      playerLevel = snapshot.gameState.playerLevel,
    )
    localUiState.update { it.copy(endOfDaySummary = summary) }
  }

  fun confirmStartNewDay() {
    val snapshot = latestSnapshot
    val nextDay = snapshot.gameState.day + 1
    val scaledRent = ShopNegotiationEngine.dailyRentForLevel(snapshot.gameState.playerLevel)
    val dayNetProfit = snapshot.dailySalesRevenue -
      snapshot.dailyPalletCost -
      scaledRent -
      snapshot.dailyFraudFines
    val cashAfterRent = (snapshot.gameState.cash - scaledRent).coerceAtLeast(0)
    val refreshedTickets = maxOf(snapshot.gameState.customsTickets, 3)
    val nextLevel = ShopNegotiationEngine.computeNextPlayerLevel(
      currentLevel = snapshot.gameState.playerLevel,
      nextDay = nextDay,
      cashAfterRent = cashAfterRent,
      reputation = snapshot.gameState.reputation,
    )
    val freshOffers = PalletGenerator.generateDailyOffers(
      day = nextDay,
      playerLevel = nextLevel,
    )
    val freshQuests = DailyQuestEngine.generateDailyQuests(
      day = nextDay,
      playerLevel = nextLevel,
    )
    val leveledUp = nextLevel > snapshot.gameState.playerLevel
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = cashAfterRent,
        day = nextDay,
        playerLevel = nextLevel,
        customsTickets = refreshedTickets,
        selectedTabRoute = ROUTE_WAREHOUSE,
      ),
      dailyOffers = freshOffers,
      dailyOffersDay = nextDay,
      dailySalesRevenue = 0,
      dailyItemsSoldCount = 0,
      dailyPalletCost = 0,
      dailyFraudFines = 0,
      dailyFraudCatchCount = 0,
      dailyReputationDelta = 0.0,
      dailyQuests = freshQuests,
      dailyQuestsDay = nextDay,
      dailyQuestBonusClaimed = false,
      dailyScrapRunsUsed = 0,
      careerStats = CollectionAndStatsEngine.recordDayEnded(snapshot.careerStats, dayNetProfit),
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playSuccessFanfare()
    haptics.heavySuccess()
    localUiState.update { it.copy(endOfDaySummary = null, activeShopSession = null) }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val levelMsg = if (leveledUp) " Seviye $nextLevel açıldı!" else ""
      showTransientMessage("Gün $nextDay başladı! Kira (${Formatters.formatTry(scaledRent)}) ödendi, 3 palet & görev hazır.$levelMsg")
    }
  }

  fun advanceToNextDay() {
    openEndOfDayReport()
  }

  // --- Upgrades, FTUE & Bankruptcy Protection ---

  fun purchaseUpgrade(type: UpgradeType) {
    val snapshot = latestSnapshot
    val currentLevel = snapshot.upgradeLevels.levelOf(type)
    val cost = UpgradeRules.nextLevelCost(type, currentLevel)
    if (cost == null) {
      showTransientMessage("${type.title} zaten maksimum seviyede!")
      return
    }
    if (snapshot.gameState.cash < cost) {
      haptics.warningBuzz()
      showTransientMessage("Yetersiz nakit! ${type.title} için ${Formatters.formatTry(cost)} gerekiyor.")
      return
    }
    val updatedLevels = snapshot.upgradeLevels.withIncremented(type)
    val nextLevel = updatedLevels.levelOf(type)
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = (snapshot.gameState.cash - cost).coerceAtLeast(0),
      ),
      upgradeLevels = updatedLevels,
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playSuccessFanfare()
    haptics.heavySuccess()
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      showTransientMessage("${type.title} Seviye $nextLevel oldu! (${UpgradeRules.currentBonusLabel(type, nextLevel)})")
    }
  }

  fun startScrapRescueMiniGame() {
    if (localUiState.value.activeScrapRescue != null) return
    val snapshot = latestSnapshot
    val isBankrupt = UpgradeRules.isBankruptcyRescueAvailable(
      cash = snapshot.gameState.cash,
      shelfItemCount = snapshot.shopShelfItems.size,
    )
    if (!UpgradeRules.canStartScrapRun(snapshot.dailyScrapRunsUsed, isBankrupt)) {
      haptics.warningBuzz()
      showTransientMessage(
        "Bugünkü hurda toplama hakkın doldu (${UpgradeRules.DAILY_SCRAP_LIMIT}/${UpgradeRules.DAILY_SCRAP_LIMIT})! Yeni günde yenilenir.",
      )
      return
    }
    val pieces = UpgradeRules.createScrapRescuePieces()
    soundEngine.playRepairClick(1)
    haptics.mediumSnap()
    localUiState.update {
      it.copy(activeScrapRescue = ActiveScrapRescueState(pieces = pieces))
    }
  }

  fun collectScrapPiece(pieceId: String) {
    val current = localUiState.value.activeScrapRescue ?: return
    var changed = false
    val updatedPieces = current.pieces.map { piece ->
      if (piece.id == pieceId && !piece.collected) {
        changed = true
        piece.copy(collected = true)
      } else {
        piece
      }
    }
    if (!changed) return
    val nextState = current.copy(pieces = updatedPieces)
    if (nextState.isComplete) {
      soundEngine.playSuccessFanfare()
      haptics.heavySuccess()
    } else {
      soundEngine.playRepairClick(nextState.collectedCount)
      haptics.mediumSnap()
    }
    localUiState.update { it.copy(activeScrapRescue = nextState) }
  }

  fun claimScrapRescueReward() {
    val current = localUiState.value.activeScrapRescue ?: return
    if (!current.isComplete) return
    val reward = current.totalReward.coerceAtLeast(UpgradeRules.SCRAP_RESCUE_REWARD)
    val snapshot = latestSnapshot
    val updatedQuests = DailyQuestEngine.onScrapCollected(
      quests = snapshot.dailyQuests,
      pieceCount = current.collectedCount,
    )
    val newlyCompleted = findNewlyCompletedQuest(snapshot.dailyQuests, updatedQuests)
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = snapshot.gameState.cash + reward,
      ),
      dailyQuests = updatedQuests,
      dailyScrapRunsUsed = snapshot.dailyScrapRunsUsed + 1,
      careerStats = CollectionAndStatsEngine.recordScrapRunCompleted(
        stats = snapshot.careerStats,
        rewardCash = reward,
      ),
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(1.02f)
    soundEngine.playSuccessFanfare()
    haptics.heavySuccess()
    localUiState.update { it.copy(activeScrapRescue = null) }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val questNote = newlyCompleted?.let { " • Görev tamam: ${it.title}!" } ?: ""
      showTransientMessage("${current.totalPieces} hurda satıldı! Kasana +${Formatters.formatTry(reward)} eklendi.$questNote")
    }
  }

  fun dismissScrapRescue() {
    localUiState.update { it.copy(activeScrapRescue = null) }
  }

  // --- Daily Quests & Rewards ---

  fun openDailyQuestsOverlay() {
    localUiState.update { it.copy(showDailyQuestsOverlay = true) }
  }

  fun dismissDailyQuestsOverlay() {
    localUiState.update { it.copy(showDailyQuestsOverlay = false) }
  }

  fun claimDailyQuest(questId: String) {
    val snapshot = latestSnapshot
    val target = snapshot.dailyQuests.firstOrNull { it.id == questId } ?: return
    if (!target.isClaimable) return

    val updatedQuests = snapshot.dailyQuests.map { q ->
      if (q.id == questId) q.copy(claimed = true) else q
    }
    val nextRep = ((snapshot.gameState.reputation + target.rewardReputation) * 10.0)
      .roundToInt().div(10.0)
      .coerceIn(1.0, 5.0)
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = snapshot.gameState.cash + target.rewardCash,
        customsTickets = snapshot.gameState.customsTickets + target.rewardTickets,
        reputation = nextRep,
      ),
      dailyQuests = updatedQuests,
      careerStats = CollectionAndStatsEngine.recordQuestCompleted(
        stats = snapshot.careerStats,
        rewardCash = target.rewardCash,
      ),
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(1.08f)
    soundEngine.playSuccessFanfare()
    haptics.celebrationBurst()
    localUiState.update {
      it.copy(
        questRewardCelebrationNonce = it.questRewardCelebrationNonce + 1,
        questRewardCelebrationAmount = target.rewardCash,
      )
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val extras = buildList {
        add("+${Formatters.formatTry(target.rewardCash)}")
        if (target.rewardTickets > 0) add("+${target.rewardTickets} Bilet")
        if (target.rewardReputation > 0.0) add("+${Formatters.formatRating(target.rewardReputation)} ★")
      }.joinToString(" • ")
      showTransientMessage("Görev ödülü alındı: $extras")
    }
  }

  fun claimAllDailyQuestsBonus() {
    val snapshot = latestSnapshot
    if (!DailyQuestEngine.canClaimAllBonus(snapshot.dailyQuests, snapshot.dailyQuestBonusClaimed)) return

    val bonusCash = DailyQuestEngine.allQuestsBonusCash(snapshot.gameState.playerLevel)
    val bonusTickets = DailyQuestEngine.allQuestsBonusTickets()
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = snapshot.gameState.cash + bonusCash,
        customsTickets = snapshot.gameState.customsTickets + bonusTickets,
      ),
      dailyQuestBonusClaimed = true,
      careerStats = CollectionAndStatsEngine.recordBonusEarnings(
        stats = snapshot.careerStats,
        cashEarned = bonusCash,
      ),
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playItemReveal(RarityTier.EFSANEVI)
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(1.20f)
    haptics.celebrationBurst()
    localUiState.update {
      it.copy(
        questRewardCelebrationNonce = it.questRewardCelebrationNonce + 1,
        questRewardCelebrationAmount = bonusCash,
      )
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      showTransientMessage(
        "Günlük Kasa Ödülü alındı! +${Formatters.formatTry(bonusCash)} • +$bonusTickets Gümrük Bileti",
      )
    }
  }

  // --- Loot Collection Album, Career Stats & Achievements ---

  fun openCollectionOverlay() {
    soundEngine.playUiClick()
    localUiState.update { it.copy(showCollectionOverlay = true) }
  }

  fun dismissCollectionOverlay() {
    localUiState.update { it.copy(showCollectionOverlay = false) }
  }

  fun claimAchievement(achievementId: String) {
    val snapshot = latestSnapshot
    val progress = CollectionAndStatsEngine
      .evaluateAchievements(snapshot.careerStats)
      .firstOrNull { it.spec.id == achievementId } ?: return
    if (!progress.isClaimable) return

    val spec = progress.spec
    val updatedCareer = CollectionAndStatsEngine.markAchievementClaimed(
      stats = snapshot.careerStats,
      achievementId = achievementId,
      rewardCash = spec.rewardCash,
    )
    val updatedSnapshot = snapshot.copy(
      gameState = snapshot.gameState.copy(
        cash = snapshot.gameState.cash + spec.rewardCash,
        customsTickets = snapshot.gameState.customsTickets + spec.rewardTickets,
      ),
      careerStats = updatedCareer,
    )
    latestSnapshot = updatedSnapshot
    soundEngine.playItemReveal(RarityTier.EFSANEVI)
    soundEngine.playCoinSound()
    soundEngine.playGoldShimmer(1.15f)
    haptics.celebrationBurst()
    localUiState.update {
      it.copy(
        achievementCelebrationNonce = it.achievementCelebrationNonce + 1,
        achievementCelebrationAmount = spec.rewardCash,
      )
    }
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
      val extras = buildList {
        add("+${Formatters.formatTry(spec.rewardCash)}")
        if (spec.rewardTickets > 0) add("+${spec.rewardTickets} Bilet")
      }.joinToString(" • ")
      showTransientMessage("Başarım ödülü alındı (${spec.title}): $extras")
    }
  }

  fun launchQuestShortcut(quest: DailyQuest) {
    localUiState.update { it.copy(showDailyQuestsOverlay = false) }
    when (quest.type) {
      DailyQuestType.COLLECT_SCRAP -> startScrapRescueMiniGame()
      DailyQuestType.SELL_CATEGORY, DailyQuestType.EARN_REVENUE -> selectTab(ROUTE_SHOP)
      DailyQuestType.CLEAN_ITEMS, DailyQuestType.UV_VERIFY, DailyQuestType.OPEN_PALLETS -> selectTab(ROUTE_WORKBENCH)
    }
  }

  private fun findNewlyCompletedQuest(
    before: List<DailyQuest>,
    after: List<DailyQuest>,
  ): DailyQuest? {
    val beforeById = before.associateBy { it.id }
    return after.firstOrNull { next ->
      val prev = beforeById[next.id]
      next.isCompleted && (prev == null || !prev.isCompleted)
    }
  }

  fun skipFtue() {
    val snapshot = latestSnapshot
    if (snapshot.ftueStep == FtueStep.COMPLETED) return
    val updatedSnapshot = snapshot.copy(ftueStep = FtueStep.COMPLETED)
    latestSnapshot = updatedSnapshot
    viewModelScope.launch {
      repository.saveSnapshot(updatedSnapshot)
    }
  }

  fun selectCategory(category: ItemCategory?) {
    soundEngine.playUiClick()
    localUiState.update { state ->
      val next = if (state.selectedCategory == category) null else category
      state.copy(selectedCategory = next)
    }
  }

  fun selectRarity(rarity: RarityTier?) {
    soundEngine.playUiClick()
    localUiState.update { state ->
      val next = if (state.selectedRarity == rarity) null else rarity
      state.copy(selectedRarity = next)
    }
  }

  fun inspectPallet(pallet: PalletSpec) {
    soundEngine.playUiClick()
    localUiState.update { it.copy(selectedPallet = pallet) }
  }

  fun dismissPalletSheet() {
    localUiState.update { it.copy(selectedPallet = null) }
  }

  fun inspectItem(item: CatalogItem) {
    soundEngine.playUiClick()
    localUiState.update { it.copy(selectedItem = item) }
  }

  fun dismissItemSheet() {
    localUiState.update { it.copy(selectedItem = null) }
  }

  fun openStatusDialog() {
    soundEngine.playUiClick()
    localUiState.update { it.copy(showStatusDialog = true) }
  }

  fun dismissStatusDialog() {
    localUiState.update { it.copy(showStatusDialog = false) }
  }

  fun clearToastMessage() {
    localUiState.update { it.copy(statusToastMessage = null) }
  }

  fun resetSaveToDefaults() {
    auctionLoopJob?.cancel()
    viewModelScope.launch {
      repository.resetToInitialState(
        preserveSound = latestSnapshot.gameState.soundEnabled,
        preserveHaptics = latestSnapshot.gameState.hapticsEnabled,
      )
      localUiState.update {
        it.copy(
          showStatusDialog = false,
          showCollectionOverlay = false,
          showDailyQuestsOverlay = false,
          activeAuction = null,
          activeUnboxing = null,
          activeRestorationItemId = null,
          activeShopSession = null,
          activeScrapRescue = null,
          endOfDaySummary = null,
          lastOpenedPalletName = null,
        )
      }
      showTransientMessage("Oyun başlangıç değerlerine sıfırlandı.")
    }
  }

  private fun launchAuctionTicker() {
    auctionLoopJob?.cancel()
    auctionLoopJob = viewModelScope.launch {
      val tickStepMs = 100L
      while (isActive) {
        delay(tickStepMs)
        val current = localUiState.value.activeAuction ?: break
        if (current.outcome != AuctionOutcome.RUNNING) break

        var next = AuctionEngine.tickTimer(current, tickStepMs)
        if (next.outcome == AuctionOutcome.RUNNING) {
          val remainingSec = ((next.timeRemainingMs + 999L) / 1_000L).toInt()
          if (remainingSec in 1..3 && remainingSec != lastAuctionWarningSecond) {
            lastAuctionWarningSecond = remainingSec
            haptics.warningBuzz()
          }
          rivalCooldownMs -= tickStepMs
          if (rivalCooldownMs <= 0L) {
            val evaluated = AuctionEngine.evaluateRivalTurn(next)
            val rivalActed = evaluated.currentBid != next.currentBid
            next = evaluated
            if (rivalActed) {
              lastAuctionWarningSecond = -1
              haptics.lightClick()
            }
            rivalCooldownMs = if (rivalActed) 1_150L else 650L
          }
        }

        localUiState.update { it.copy(activeAuction = next) }

        if (next.outcome != AuctionOutcome.RUNNING) {
          settleAuctionResult(next)
          break
        }
      }
    }
  }

  private fun settleAuctionResult(finishedAuction: ActiveAuctionState) {
    val snapshot = latestSnapshot
    val offer = finishedAuction.offer

    when (finishedAuction.outcome) {
      AuctionOutcome.PLAYER_WON -> {
        soundEngine.playSuccessFanfare()
        soundEngine.playCoinSound()
        haptics.heavySuccess()
        val paidAmount = finishedAuction.currentBid.coerceAtMost(snapshot.gameState.cash)
        val updatedOffers = snapshot.dailyOffers.map {
          if (it.offerId == offer.offerId) {
            it.copy(
              status = OfferStatus.WON,
              finalPrice = paidAmount,
              winnerName = "Sen",
            )
          } else {
            it
          }
        }
        val wonPallet = WonPallet(
          id = "won_${offer.offerId}",
          palletSpecId = offer.palletSpecId,
          palletName = offer.palletName,
          originStamp = offer.originStamp,
          weightKg = offer.weightKg,
          boxCount = offer.boxCount,
          paidAmount = paidAmount,
          dayWon = snapshot.gameState.day,
          itemIds = offer.hiddenItemIds,
          xRayRevealedItemId = if (offer.xRayScanned) offer.xRayPreviewItemId else null,
          isOpened = false,
        )
        val updatedSnapshot = snapshot.copy(
          gameState = snapshot.gameState.copy(
            cash = (snapshot.gameState.cash - paidAmount).coerceAtLeast(0),
            selectedTabRoute = ROUTE_WORKBENCH,
          ),
          dailyOffers = updatedOffers,
          wonPallets = listOf(wonPallet) + snapshot.wonPallets,
          dailyPalletCost = snapshot.dailyPalletCost + paidAmount,
        )

        viewModelScope.launch {
          repository.saveSnapshot(updatedSnapshot)
          delay(1_050L)
          localUiState.update {
            it.copy(
              activeAuction = null,
              statusToastMessage = "${offer.palletName} kazanıldı! Tezgâh'a aktarıldı.",
            )
          }
        }
      }

      AuctionOutcome.RIVAL_WON, AuctionOutcome.PLAYER_WITHDREW -> {
        val updatedOffers = snapshot.dailyOffers.map {
          if (it.offerId == offer.offerId) {
            it.copy(
              status = OfferStatus.SOLD_TO_RIVAL,
              finalPrice = finishedAuction.currentBid,
              winnerName = finishedAuction.highestBidderName,
            )
          } else {
            it
          }
        }
        val updatedSnapshot = snapshot.copy(dailyOffers = updatedOffers)
        viewModelScope.launch {
          repository.saveSnapshot(updatedSnapshot)
        }
      }

      AuctionOutcome.RUNNING -> Unit
    }
  }

  private fun showTransientMessage(message: String) {
    localUiState.update { it.copy(statusToastMessage = message) }
  }

  override fun onCleared() {
    auctionLoopJob?.cancel()
    soundEngine.release()
    super.onCleared()
  }
}
