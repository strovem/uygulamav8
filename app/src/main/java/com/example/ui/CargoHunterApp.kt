package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ROUTE_SHOP
import com.example.model.ROUTE_UPGRADES
import com.example.model.ROUTE_WAREHOUSE
import com.example.model.ROUTE_WORKBENCH
import com.example.ui.components.AuctionOverlay
import com.example.ui.components.BankruptcyRescueBanner
import com.example.ui.components.CargoBottomNavBar
import com.example.ui.components.CollectionStatsOverlay
import com.example.ui.components.DailyQuestReadyBanner
import com.example.ui.components.DailyQuestsOverlay
import com.example.ui.components.EndOfDayReportOverlay
import com.example.ui.components.FtueCoachmarkBanner
import com.example.ui.components.LocalArcadeClickSound
import com.example.ui.components.LocalGameHaptics
import com.example.ui.components.RestorationOverlay
import com.example.ui.components.SaveStatusDialog
import com.example.ui.components.ScrapRescueOverlay
import com.example.ui.components.ShopNegotiationOverlay
import com.example.ui.components.TopHudBar
import com.example.ui.components.UnboxingOverlay
import com.example.ui.components.WarehouseAmbientBackdrop
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.screens.WarehouseScreen
import com.example.ui.screens.WorkbenchScreen
import com.example.ui.theme.LocalCargoColors

@Composable
fun CargoHunterApp(
  gameViewModel: GameViewModel = viewModel(),
) {
  val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: uiState.gameState.selectedTabRoute
  val snackbarHostState = remember { SnackbarHostState() }
  val colors = LocalCargoColors.current

  LaunchedEffect(uiState.isLoaded, uiState.gameState.selectedTabRoute) {
    val savedRoute = uiState.gameState.selectedTabRoute
    if (uiState.isLoaded && currentRoute != savedRoute) {
      navController.navigate(savedRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
          saveState = true
        }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  LaunchedEffect(uiState.statusToastMessage) {
    val message = uiState.statusToastMessage
    if (!message.isNullOrBlank()) {
      snackbarHostState.showSnackbar(message)
      gameViewModel.clearToastMessage()
    }
  }

  CompositionLocalProvider(
    LocalArcadeClickSound provides gameViewModel::playClickSound,
    LocalGameHaptics provides gameViewModel.gameHaptics,
  ) {
  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      containerColor = colors.navyAbyss,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
          containerColor = colors.kraftCard,
          contentColor = colors.textPrimary,
          actionColor = colors.goldPrimary,
        )
      }
    },
    topBar = {
      TopHudBar(
        gameState = uiState.gameState,
        claimableQuestsCount = uiState.claimableQuestsCount,
        claimableAchievementsCount = uiState.claimableAchievementsCount,
        onOpenQuests = gameViewModel::openDailyQuestsOverlay,
        onOpenTrophyRoom = gameViewModel::openCollectionOverlay,
        onToggleSound = gameViewModel::toggleSound,
        onStatusClick = gameViewModel::openStatusDialog,
      )
    },
    bottomBar = {
      CargoBottomNavBar(
        currentRoute = currentRoute,
        workbenchBadgeCount = uiState.unopenedPalletsCount,
        onTabSelected = { targetRoute ->
          gameViewModel.selectTab(targetRoute)
          navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
              saveState = true
            }
            launchSingleTop = true
            restoreState = true
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      WarehouseAmbientBackdrop(modifier = Modifier.fillMaxSize())
      Column(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize(),
      ) {
        FtueCoachmarkBanner(
          ftueStep = uiState.ftueStep,
          currentRoute = currentRoute,
          onNavigateToStepTarget = { targetRoute ->
            gameViewModel.selectTab(targetRoute)
            navController.navigate(targetRoute) {
              popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
              }
              launchSingleTop = true
              restoreState = true
            }
          },
          onSkipFtue = gameViewModel::skipFtue,
        )

        BankruptcyRescueBanner(
          visible = uiState.isBankruptcyRescueAvailable,
          onCollectScrap = gameViewModel::startScrapRescueMiniGame,
        )

        DailyQuestReadyBanner(
          claimableCount = uiState.claimableQuestsCount,
          onOpenQuests = gameViewModel::openDailyQuestsOverlay,
        )

        NavHost(
          navController = navController,
          startDestination = ROUTE_WAREHOUSE,
          modifier = Modifier
            .weight(1f)
            .fillMaxSize(),
        ) {
          composable(ROUTE_WAREHOUSE) {
            WarehouseScreen(
              dailyOffers = uiState.dailyOffers,
              pallets = uiState.pallets,
              playerLevel = uiState.gameState.playerLevel,
              day = uiState.gameState.day,
              customsTickets = uiState.gameState.customsTickets,
              playerCash = uiState.gameState.cash,
              allDailyOffersSettled = uiState.allDailyOffersSettled,
              selectedPallet = uiState.selectedPallet,
              dailyQuestsCompleted = uiState.completedQuestsCount,
              dailyQuestsTotal = uiState.dailyQuests.size.coerceAtLeast(3),
              claimableQuestsCount = uiState.claimableQuestsCount,
              remainingDailyScrapRuns = uiState.remainingDailyScrapRuns,
              canStartScrapRun = uiState.canStartScrapRun,
              discoveredCatalogCount = uiState.discoveredCatalogCount,
              totalCatalogCount = uiState.allItems.size,
              unlockedTrophiesCount = uiState.unlockedTrophiesCount,
              totalTrophiesCount = uiState.achievements.size,
              claimableAchievementsCount = uiState.claimableAchievementsCount,
              onOpenDailyQuests = gameViewModel::openDailyQuestsOverlay,
              onOpenScrapyard = gameViewModel::startScrapRescueMiniGame,
              onOpenCollection = gameViewModel::openCollectionOverlay,
              onScanXRay = gameViewModel::scanOfferWithXRay,
              onEnterAuction = gameViewModel::startAuction,
              onAdvanceDay = gameViewModel::advanceToNextDay,
              onInspectPallet = gameViewModel::inspectPallet,
              onDismissSheet = gameViewModel::dismissPalletSheet,
            )
          }
          composable(ROUTE_WORKBENCH) {
            WorkbenchScreen(
              wonPallets = uiState.wonPallets,
              workbenchItems = uiState.workbenchItems,
              multipliers = uiState.multipliers,
              onOpenPallet = gameViewModel::startUnboxing,
              onInspectWorkbenchItem = gameViewModel::openRestoration,
              onScrapTrapItem = gameViewModel::scrapTrapItem,
              onScrapAllTraps = gameViewModel::scrapAllTrapItems,
            )
          }
          composable(ROUTE_SHOP) {
            ShopScreen(
              shelfItems = uiState.shopShelfItems,
              maxShelfCapacity = uiState.maxShelfCapacity,
              dailySalesRevenue = uiState.dailySalesRevenue,
              selectedSubTab = uiState.selectedShopSubTab,
              items = uiState.filteredItems,
              totalItemCount = uiState.allItems.size,
              selectedCategory = uiState.selectedCategory,
              selectedRarity = uiState.selectedRarity,
              selectedItem = uiState.selectedItem,
              multipliers = uiState.multipliers,
              onUpdateShelfPricePercent = gameViewModel::updateShelfPricePercent,
              onOpenShop = gameViewModel::openShopForCustomers,
              onEndDay = gameViewModel::openEndOfDayReport,
              onSelectSubTab = gameViewModel::selectShopSubTab,
              onSelectCategory = gameViewModel::selectCategory,
              onSelectRarity = gameViewModel::selectRarity,
              onInspectItem = gameViewModel::inspectItem,
              onDismissSheet = gameViewModel::dismissItemSheet,
            )
          }
          composable(ROUTE_UPGRADES) {
            UpgradesScreen(
              upgradeLevels = uiState.upgradeLevels,
              playerCash = uiState.gameState.cash,
              playerLevel = uiState.gameState.playerLevel,
              onPurchaseUpgrade = gameViewModel::purchaseUpgrade,
            )
          }
        }
      }
    }
  }

  val activeAuction = uiState.activeAuction
  if (activeAuction != null) {
    AuctionOverlay(
      auction = activeAuction,
      playerCash = uiState.gameState.cash,
      onBid50 = { gameViewModel.placePlayerBid(50) },
      onBid150 = { gameViewModel.placePlayerBid(150) },
      onWithdraw = gameViewModel::withdrawFromAuction,
      onDismissFinished = gameViewModel::dismissAuctionModal,
    )
  }

  val activeUnboxing = uiState.activeUnboxing
  if (activeUnboxing != null) {
    UnboxingOverlay(
      unboxing = activeUnboxing,
      soundEnabled = uiState.gameState.soundEnabled,
      onToggleSound = gameViewModel::toggleSound,
      onSliceTape = gameViewModel::advanceTapeSlice,
      onRevealNext = gameViewModel::revealNextUnboxingItem,
      onComplete = gameViewModel::completeUnboxing,
      onDismiss = gameViewModel::dismissUnboxing,
    )
  }

  val activeRestoration = uiState.activeRestorationItem
  if (activeRestoration != null) {
    RestorationOverlay(
      item = activeRestoration,
      cleanRepairKitLevel = uiState.upgradeLevels.cleanRepairKitLevel,
      fakeDetectorLevel = uiState.upgradeLevels.fakeDetectorLevel,
      onCompleteCleaning = { gameViewModel.completeCleaning(activeRestoration.instanceId) },
      onRepairStepSound = gameViewModel::playRepairStepSound,
      onCompleteRepair = { gameViewModel.completeRepair(activeRestoration.instanceId) },
      onCompleteUvCheck = { gameViewModel.completeUvCheck(activeRestoration.instanceId) },
      onSendToShelf = { mode -> gameViewModel.moveItemToShopShelf(activeRestoration.instanceId, mode) },
      onDismiss = gameViewModel::dismissRestoration,
    )
  }

  val activeShopSession = uiState.activeShopSession
  if (activeShopSession != null) {
    ShopNegotiationOverlay(
      session = activeShopSession,
      remainingShelfCount = uiState.shopShelfItems.size,
      onAcceptOffer = gameViewModel::acceptCustomerOffer,
      onSubmitCounter = gameViewModel::submitCounterOffer,
      onRejectCustomer = gameViewModel::rejectCustomer,
      onNextCustomer = gameViewModel::advanceToNextCustomer,
      onCloseShopEarly = gameViewModel::closeShopEarlyAndReport,
    )
  }

  val activeScrapRescue = uiState.activeScrapRescue
  if (activeScrapRescue != null) {
    ScrapRescueOverlay(
      state = activeScrapRescue,
      onCollectPiece = gameViewModel::collectScrapPiece,
      onClaimReward = gameViewModel::claimScrapRescueReward,
      onDismiss = gameViewModel::dismissScrapRescue,
    )
  }

  val endOfDaySummary = uiState.endOfDaySummary
  if (endOfDaySummary != null) {
    EndOfDayReportOverlay(
      summary = endOfDaySummary,
      onStartNewDay = gameViewModel::confirmStartNewDay,
    )
  }

  if (uiState.showDailyQuestsOverlay) {
    DailyQuestsOverlay(
      day = uiState.gameState.day,
      playerLevel = uiState.gameState.playerLevel,
      quests = uiState.dailyQuests,
      bonusClaimed = uiState.dailyQuestBonusClaimed,
      celebrationNonce = uiState.questRewardCelebrationNonce,
      celebrationAmount = uiState.questRewardCelebrationAmount,
      onClaimQuest = gameViewModel::claimDailyQuest,
      onClaimAllBonus = gameViewModel::claimAllDailyQuestsBonus,
      onLaunchShortcut = gameViewModel::launchQuestShortcut,
      onDismiss = gameViewModel::dismissDailyQuestsOverlay,
    )
  }

  if (uiState.showCollectionOverlay) {
    CollectionStatsOverlay(
      gameState = uiState.gameState,
      careerStats = uiState.careerStats,
      allItems = uiState.allItems,
      achievements = uiState.achievements,
      celebrationNonce = uiState.achievementCelebrationNonce,
      celebrationAmount = uiState.achievementCelebrationAmount,
      onClaimAchievement = gameViewModel::claimAchievement,
      onDismiss = gameViewModel::dismissCollectionOverlay,
    )
  }

  if (uiState.showStatusDialog) {
    SaveStatusDialog(
      gameState = uiState.gameState,
      onToggleHaptics = gameViewModel::toggleHaptics,
      onReset = gameViewModel::resetSaveToDefaults,
      onDismiss = gameViewModel::dismissStatusDialog,
    )
  }
  }
  }
}
