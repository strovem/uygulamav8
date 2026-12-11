package com.example.model

enum class ConditionMultiplier(
  val id: String,
  val label: String,
  val multiplier: Double,
  val description: String,
) {
  KIRIK_KIRLI(
    id = "broken_dirty",
    label = "Kırık / Kirli",
    multiplier = 0.40,
    description = "Hasarlı, tozlu veya eksik parçalı başlangıç durumu. Tezgâh işlemi gerektirir.",
  ),
  TEMIZLENMIS(
    id = "cleaned",
    label = "Temizlenmiş",
    multiplier = 0.75,
    description = "Buhar ve yüzey temizliğinden geçmiş, temel satışa uygun kondisyon.",
  ),
  KUSURSUZ(
    id = "flawless",
    label = "Kusursuz",
    multiplier = 1.25,
    description = "Hassas onarımı tamamlanmış, vitrin kalitesinde yüksek talep gören durum.",
  ),
  SERTIFIKALI(
    id = "certified",
    label = "Sertifikalı",
    multiplier = 1.50,
    description = "Ekspertiz mührü ve orijinallik onayı almış maksimum satış çarpanı.",
  ),
  REPLIKA(
    id = "replica",
    label = "Replika",
    multiplier = 0.25,
    description = "Orijinal çıkmayan sahte ürün. Yasal satış değeri sert biçimde düşer.",
  ),
}

enum class InitialDefect(
  val label: String,
  val shortHint: String,
) {
  KIRLI(
    label = "Kirli",
    shortHint = "Tozlu ve etiket izli — temizlik bekliyor",
  ),
  HASARLI(
    label = "Hasarlı",
    shortHint = "Kargo darbesi almış — onarım bekliyor",
  ),
}

enum class RestorationTab(val label: String) {
  TEMIZLE("Temizle"),
  TAMIR("Tamir Et"),
  UV_KONTROL("UV Kontrol"),
}

enum class ShelfListingMode(val badgeLabel: String) {
  STANDARD("Satışa Hazır"),
  CERTIFIED_ORIGINAL("Sertifikalı Orijinal"),
  LABELED_REPLICA("Replika Etiketli"),
  RISKY_AS_ORIGINAL("Orijinal Gibi (Riskli)"),
}

enum class ShopSubTab(val label: String) {
  RAFLARIM("Raflarım"),
  KATALOG("Katalog"),
}

enum class RarityTier(
  val label: String,
  val sortOrder: Int,
) {
  TUZAK("Tuzak", 0),
  YAYGIN("Yaygın", 1),
  NADIR("Nadir", 2),
  EPIK("Epik", 3),
  EFSANEVI("Efsanevi", 4),
}

enum class ItemCategory(
  val label: String,
) {
  ELEKTRONIK("Elektronik"),
  MODA_AKSESUAR("Moda & Aksesuar"),
  EV_YASAM("Ev & Yaşam"),
  KOLEKSIYON_HOBI("Koleksiyon & Hobi"),
  GUMRUK_LUKS("Gümrük & Lüks"),
}

enum class MiniGameType(
  val label: String,
  val description: String,
  val targetStage: String,
) {
  TEMIZLEME(
    label = "Buharlı Temizlik",
    description = "Etiket izlerini ve kiri temizleyerek ürünü 0.75x kondisyona taşır.",
    targetStage = "0.75x Hedef",
  ),
  ONARIM(
    label = "Hassas Onarım",
    description = "Kırık bağlantıları ve kasayı onarıp 1.25x kusursuz çarpanı açar.",
    targetStage = "1.25x Hedef",
  ),
  ORIJINALLIK(
    label = "UV & Seri Testi",
    description = "Sahte riskini kontrol ederek replika cezasından ve itibar kaybından korur.",
    targetStage = "Sahte Kontrolü",
  ),
  EKSPERTIZ(
    label = "Usta Ekspertiz",
    description = "Nadir parçalara resmi mühür ekleyip 1.50x sertifikalı fiyata çıkarır.",
    targetStage = "1.50x Zirve",
  ),
}

data class PalletSpec(
  val id: String,
  val name: String,
  val requiredLevel: Int,
  val price: Int,
  val minItems: Int,
  val maxItems: Int,
  val trapChance: Int,
  val commonChance: Int,
  val rareChance: Int,
  val epicChance: Int,
  val legendaryChance: Int,
  val badgeLabel: String,
  val description: String,
)

data class CatalogItem(
  val id: String,
  val name: String,
  val category: ItemCategory,
  val rarity: RarityTier,
  val baseValue: Int,
  val fakeRiskPercent: Int,
  val requiredMiniGame: MiniGameType,
  val note: String,
)

data class UpgradePreviewSpec(
  val id: String,
  val title: String,
  val categoryLabel: String,
  val unlockRequirement: String,
  val summary: String,
  val currentBonus: String,
)

enum class UpgradeType(
  val id: String,
  val title: String,
  val categoryLabel: String,
  val summary: String,
) {
  RAF_KAPASITESI(
    id = "upg_shelf_capacity",
    title = "Raf Kapasitesi",
    categoryLabel = "Dükkân Vitrini",
    summary = "Dükkân raflarında aynı anda sergileyebileceğin maksimum ürün sayısını artırır.",
  ),
  TEMIZLIK_TAMIR_KITI(
    id = "upg_clean_repair_kit",
    title = "Temizlik & Tamir Kiti",
    categoryLabel = "Tezgâh Hızı",
    summary = "Sünger fırçasını büyütür, kırık noktaları azaltarak temizleme ve tamiri hızlandırır.",
  ),
  SAHTE_TESPIT_ARACI(
    id = "upg_fake_detector",
    title = "Sahte Tespit Aracı",
    categoryLabel = "UV Ekspertiz",
    summary = "UV ışık alanını genişletir; 5. seviyede gizli mühürleri otomatik tarar.",
  ),
  KASIYER_YARDIMCI(
    id = "upg_cashier_helper",
    title = "Kasiyer / Yardımcı",
    categoryLabel = "Müşteri & Satış",
    summary = "Müşteri sabrını korur, başlangıç tekliflerini güçlendirir ve günlük müşteri akışını hızlandırır.",
  ),
}

data class UpgradeLevels(
  val shelfCapacityLevel: Int = 1,
  val cleanRepairKitLevel: Int = 1,
  val fakeDetectorLevel: Int = 1,
  val cashierHelperLevel: Int = 1,
) {
  fun levelOf(type: UpgradeType): Int = when (type) {
    UpgradeType.RAF_KAPASITESI -> shelfCapacityLevel
    UpgradeType.TEMIZLIK_TAMIR_KITI -> cleanRepairKitLevel
    UpgradeType.SAHTE_TESPIT_ARACI -> fakeDetectorLevel
    UpgradeType.KASIYER_YARDIMCI -> cashierHelperLevel
  }

  fun withIncremented(type: UpgradeType): UpgradeLevels = when (type) {
    UpgradeType.RAF_KAPASITESI -> copy(shelfCapacityLevel = (shelfCapacityLevel + 1).coerceAtMost(5))
    UpgradeType.TEMIZLIK_TAMIR_KITI -> copy(cleanRepairKitLevel = (cleanRepairKitLevel + 1).coerceAtMost(5))
    UpgradeType.SAHTE_TESPIT_ARACI -> copy(fakeDetectorLevel = (fakeDetectorLevel + 1).coerceAtMost(5))
    UpgradeType.KASIYER_YARDIMCI -> copy(cashierHelperLevel = (cashierHelperLevel + 1).coerceAtMost(5))
  }
}

enum class FtueStep(
  val stepNumber: Int,
  val title: String,
  val body: String,
  val targetRoute: String,
) {
  STEP_1_UNBOX(
    stepNumber = 1,
    title = "1/3 • Hoş Geldin Kolisini Aç",
    body = "Tezgâhında bedava bir Hoş Geldin Kolisi var! 'Bandı Kes & Koliyi Aç' butonuna dokunup bandı soldan sağa sürükle.",
    targetRoute = ROUTE_WORKBENCH,
  ),
  STEP_2_CLEAN(
    stepNumber = 2,
    title = "2/3 • Ürünü Temizle ve Rafa Koy",
    body = "Çıkan ürüne dokun, üzerindeki tozu sürükleyerek %85 temizle ve 'Rafa Koy' ile Dükkân'a gönder.",
    targetRoute = ROUTE_WORKBENCH,
  ),
  STEP_3_SELL(
    stepNumber = 3,
    title = "3/3 • İlk Satışını Gerçekleştir",
    body = "Dükkân'da fiyat kaydırıcısını ayarla, 'Dükkânı Aç' butonuna bas ve ilk müşterinle pazarlık yapıp kâr et!",
    targetRoute = ROUTE_SHOP,
  ),
  COMPLETED(
    stepNumber = 4,
    title = "Eğitim Tamamlandı",
    body = "",
    targetRoute = ROUTE_WAREHOUSE,
  ),
}

enum class ScrapKind(
  val label: String,
  val rewardTry: Int,
) {
  BAKIR_KABLO("Bakır Kablo", 50),
  ALUMINYUM_KASA("Alüminyum Kasa", 50),
  DEVRE_KARTI("Devre Kartı", 50),
  DEMIR_DISLI("Demir Dişli", 50),
  PIRINC_VANA("Pirinç Vana", 50),
  ESKI_BATARYA("Lityum Batarya", 50),
}

data class ScrapPiece(
  val id: String,
  val kind: ScrapKind,
  val xFraction: Float,
  val yFraction: Float,
  val rotationDeg: Float,
  val collected: Boolean = false,
)

data class ActiveScrapRescueState(
  val pieces: List<ScrapPiece>,
) {
  val totalPieces: Int
    get() = pieces.size

  val collectedCount: Int
    get() = pieces.count { it.collected }

  val earnedReward: Int
    get() = pieces.filter { it.collected }.sumOf { it.kind.rewardTry }

  val totalReward: Int
    get() = pieces.sumOf { it.kind.rewardTry }

  val isComplete: Boolean
    get() = pieces.isNotEmpty() && collectedCount >= totalPieces
}

enum class OfferStatus {
  AVAILABLE,
  WON,
  SOLD_TO_RIVAL,
}

data class DailyPalletOffer(
  val offerId: String,
  val palletSpecId: String,
  val palletName: String,
  val requiredLevel: Int,
  val basePrice: Int,
  val openingBid: Int,
  val weightKg: Double,
  val originStamp: String,
  val boxCount: Int,
  val hiddenItemIds: List<String>,
  val xRayScanned: Boolean = false,
  val xRayPreviewItemId: String? = null,
  val status: OfferStatus = OfferStatus.AVAILABLE,
  val finalPrice: Int? = null,
  val winnerName: String? = null,
)

data class WonPallet(
  val id: String,
  val palletSpecId: String,
  val palletName: String,
  val originStamp: String,
  val weightKg: Double,
  val boxCount: Int,
  val paidAmount: Int,
  val dayWon: Int,
  val itemIds: List<String>,
  val xRayRevealedItemId: String? = null,
  val isOpened: Boolean = false,
)

data class WorkbenchItem(
  val instanceId: String,
  val catalogItemId: String,
  val sourcePalletName: String,
  val condition: ConditionMultiplier = ConditionMultiplier.KIRIK_KIRLI,
  val initialDefect: InitialDefect = InitialDefect.KIRLI,
  val isReplica: Boolean = false,
  val inspected: Boolean = false,
  val isCleaned: Boolean = false,
  val isRepaired: Boolean = false,
  val uvChecked: Boolean = false,
) {
  val needsRepair: Boolean
    get() = initialDefect == InitialDefect.HASARLI

  val isKnownReplica: Boolean
    get() = uvChecked && isReplica

  val isVerifiedOriginal: Boolean
    get() = uvChecked && !isReplica
}

data class ShopShelfItem(
  val instanceId: String,
  val catalogItemId: String,
  val sourcePalletName: String,
  val condition: ConditionMultiplier,
  val listingMode: ShelfListingMode,
  val listedPrice: Int,
  val pricePercent: Int = 100,
  val isActuallyReplica: Boolean,
  val dayListed: Int,
) {
  /** Piyasa değeri (kondisyon çarpanlı taban fiyat). */
  val marketValue: Int
    get() = listedPrice

  /** Oyuncunun %80-%140 kaydırıcıyla belirlediği satış etiketi. */
  val askingPrice: Int
    get() = ((listedPrice * pricePercent.coerceIn(80, 140)) / 100.0).toInt().coerceAtLeast(10)
}

enum class CustomerArchetype(
  val displayName: String,
  val roleTag: String,
  val greeting: String,
  val patienceDropFactor: Int,
  val baseFraudDetectChance: Int,
) {
  PAZARLIKCI(
    displayName = "Pazarlıkçı",
    roleTag = "Sıkı Pazarlık",
    greeting = "Etiket biraz yüksek geldi, orta yolu bulalım!",
    patienceDropFactor = 26,
    baseFraudDetectChance = 30,
  ),
  ACELECI(
    displayName = "Aceleci",
    roleTag = "Hızlı Karar",
    greeting = "Vaktim dar! Makul bir fiyat ver hemen alayım.",
    patienceDropFactor = 48,
    baseFraudDetectChance = 20,
  ),
  KOLEKSIYONCU(
    displayName = "Koleksiyoncu",
    roleTag = "Nadir Avcısı",
    greeting = "Özel parça arıyorum, kaliteliyse hakkını veririm.",
    patienceDropFactor = 32,
    baseFraudDetectChance = 55,
  ),
  SUPHECI_UZMAN(
    displayName = "Şüpheci Uzman",
    roleTag = "Keskin Göz",
    greeting = "Bunu yakından inceleyeyim, orijinalliğine dikkat ederim.",
    patienceDropFactor = 34,
    baseFraudDetectChance = 85,
  ),
}

enum class NegotiationOutcome {
  IN_PROGRESS,
  SOLD,
  CAUGHT_FRAUD,
  WALKED_OUT,
  REJECTED,
}

data class ActiveCustomerNegotiation(
  val customerIndex: Int,
  val totalCustomers: Int,
  val archetype: CustomerArchetype,
  val shelfItem: ShopShelfItem,
  val catalogItem: CatalogItem,
  val currentOffer: Int,
  val maxWillingPrice: Int,
  val round: Int = 1,
  val maxRounds: Int = 3,
  val patience: Int = 100,
  val customerDialogue: String,
  val outcome: NegotiationOutcome = NegotiationOutcome.IN_PROGRESS,
  val finalAgreedPrice: Int? = null,
  val fraudFineAmount: Int = 0,
  val reputationDelta: Double = 0.0,
)

data class ActiveShopSession(
  val remainingArchetypes: List<CustomerArchetype>,
  val currentNegotiation: ActiveCustomerNegotiation,
  val customersServed: Int = 0,
  val totalPlannedCustomers: Int = 4,
)

data class DailyFinanceSummary(
  val day: Int,
  val totalSales: Int,
  val itemsSoldCount: Int,
  val palletCost: Int,
  val dailyRent: Int,
  val fraudFines: Int,
  val fraudCatchCount: Int,
  val reputationDelta: Double,
  val currentCash: Int,
) {
  val netProfit: Int
    get() = totalSales - palletCost - dailyRent - fraudFines

  val cashAfterRent: Int
    get() = (currentCash - dailyRent).coerceAtLeast(0)
}

data class ActiveUnboxingState(
  val wonPallet: WonPallet,
  val preparedItems: List<WorkbenchItem>,
  val tapeProgress: Float = 0f,
  val isBoxOpen: Boolean = false,
  val revealedCount: Int = 0,
  val jackpotNonce: Int = 0,
) {
  val totalItems: Int
    get() = preparedItems.size

  val allRevealed: Boolean
    get() = isBoxOpen && revealedCount >= preparedItems.size

  val currentHighlightedItem: WorkbenchItem?
    get() = if (revealedCount > 0) preparedItems.getOrNull(revealedCount - 1) else null

  val revealedItems: List<WorkbenchItem>
    get() = preparedItems.take(revealedCount)
}

enum class RivalArchetype(
  val displayName: String,
  val roleTag: String,
  val motto: String,
) {
  TEMKINLI_ESNAF(
    displayName = "Temkinli Esnaf",
    roleTag = "Dengeli",
    motto = "Fiyat şişerse masadan ilk ben kalkarım.",
  ),
  AGRESIF_KOLEKSIYONCU(
    displayName = "Agresif Koleksiyoncu",
    roleTag = "Hızlı Artış",
    motto = "Nadir parça kokusu aldıysam kolay bırakmam!",
  ),
  BLOFCU_TUCCAR(
    displayName = "Blöfçü Tüccar",
    roleTag = "Son Saniye",
    motto = "Sürpriz teklifle rakipleri ürkütürüm.",
  ),
}

data class AuctionRivalState(
  val archetype: RivalArchetype,
  val maxWillingBid: Int,
  val isActive: Boolean = true,
  val lastActionText: String = "Koliyi tartıyor...",
  val lastBidAmount: Int? = null,
  val bluffsRemaining: Int = 0,
)

data class BidLogEntry(
  val bidderName: String,
  val amount: Int,
  val isPlayer: Boolean,
  val note: String,
)

enum class AuctionOutcome {
  RUNNING,
  PLAYER_WON,
  RIVAL_WON,
  PLAYER_WITHDREW,
}

data class ActiveAuctionState(
  val offer: DailyPalletOffer,
  val currentBid: Int,
  val hasAnyBid: Boolean = false,
  val highestBidderName: String = "Açılış Fiyatı",
  val isPlayerLeading: Boolean = false,
  val timeRemainingMs: Long = 5_000L,
  val totalTimerMs: Long = 5_000L,
  val rivals: List<AuctionRivalState>,
  val bidHistory: List<BidLogEntry> = emptyList(),
  val outcome: AuctionOutcome = AuctionOutcome.RUNNING,
  val statusBanner: String = "Açık artırma başladı! İlk teklifini ver.",
)

enum class DailyQuestType {
  SELL_CATEGORY,
  COLLECT_SCRAP,
  CLEAN_ITEMS,
  UV_VERIFY,
  OPEN_PALLETS,
  EARN_REVENUE,
}

data class DailyQuest(
  val id: String,
  val type: DailyQuestType,
  val title: String,
  val subtitle: String,
  val targetCategory: ItemCategory? = null,
  val targetCount: Int,
  val progress: Int = 0,
  val rewardCash: Int,
  val rewardTickets: Int = 0,
  val rewardReputation: Double = 0.0,
  val claimed: Boolean = false,
) {
  val isCompleted: Boolean
    get() = progress >= targetCount

  val isClaimable: Boolean
    get() = isCompleted && !claimed

  val progressFraction: Float
    get() = (progress.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

enum class TrophyTier(val label: String) {
  BRONZ("Bronz Kupa"),
  GUMUS("Gümüş Kupa"),
  ALTIN("Altın Kupa"),
  EFSANEVI("Efsanevi Kupa"),
}

data class CareerStats(
  val discoveredCatalogIds: Set<String> = emptySet(),
  val claimedAchievementIds: Set<String> = emptySet(),
  val totalPalletsOpened: Int = 0,
  val totalItemsSold: Int = 0,
  val totalRevenueEarned: Int = 0,
  val totalEarnings: Int = 0,
  val totalRareFinds: Int = 0,
  val totalQuestsCompleted: Int = 0,
  val bestSingleSalePrice: Int = 0,
  val bestDayNetProfit: Int = 0,
  val totalTrapsScrapped: Int = 0,
  val totalFraudsCaught: Int = 0,
  val totalScrapRunsCompleted: Int = 0,
)

data class AchievementSpec(
  val id: String,
  val title: String,
  val subtitle: String,
  val targetValue: Int,
  val rewardCash: Int,
  val rewardTickets: Int = 0,
  val tier: TrophyTier = TrophyTier.BRONZ,
)

data class AchievementProgress(
  val spec: AchievementSpec,
  val currentValue: Int,
  val claimed: Boolean,
) {
  val isUnlocked: Boolean
    get() = currentValue >= spec.targetValue

  val isClaimable: Boolean
    get() = isUnlocked && !claimed

  val progressFraction: Float
    get() = (currentValue.toFloat() / spec.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

data class GameState(
  val cash: Int = 1000,
  val customsTickets: Int = 3,
  val reputation: Double = 3.0,
  val day: Int = 1,
  val playerLevel: Int = 1,
  val selectedTabRoute: String = ROUTE_WAREHOUSE,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class PersistedGameSnapshot(
  val gameState: GameState = GameState(),
  val dailyOffers: List<DailyPalletOffer> = emptyList(),
  val dailyOffersDay: Int = 0,
  val wonPallets: List<WonPallet> = emptyList(),
  val workbenchItems: List<WorkbenchItem> = emptyList(),
  val shopShelfItems: List<ShopShelfItem> = emptyList(),
  val dailySalesRevenue: Int = 0,
  val dailyItemsSoldCount: Int = 0,
  val dailyPalletCost: Int = 0,
  val dailyFraudFines: Int = 0,
  val dailyFraudCatchCount: Int = 0,
  val dailyReputationDelta: Double = 0.0,
  val upgradeLevels: UpgradeLevels = UpgradeLevels(),
  val ftueStep: FtueStep = FtueStep.STEP_1_UNBOX,
  val dailyQuests: List<DailyQuest> = emptyList(),
  val dailyQuestsDay: Int = 0,
  val dailyQuestBonusClaimed: Boolean = false,
  val dailyScrapRunsUsed: Int = 0,
  val careerStats: CareerStats = CareerStats(),
)

const val ROUTE_WAREHOUSE = "warehouse"
const val ROUTE_WORKBENCH = "workbench"
const val ROUTE_SHOP = "shop"
const val ROUTE_UPGRADES = "upgrades"
