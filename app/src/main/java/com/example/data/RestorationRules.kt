package com.example.data

import com.example.model.ConditionMultiplier
import com.example.model.ShelfListingMode
import com.example.model.WorkbenchItem
import kotlin.math.abs
import kotlin.math.roundToInt

object RestorationRules {

  const val CLEAN_THRESHOLD_PERCENT: Int = 85
  const val REPAIR_POINTS_COUNT: Int = 3

  /**
   * Onaylanan çarpan kademesi:
   * - Başlangıç: Kırık / Kirli (0.40x)
   * - Temizleme (%85+): Temizlenmiş (0.75x)
   * - Tamir (3 nokta): Kusursuz (1.25x)
   * - UV Orijinal: Sertifikalı (1.50x)
   * - UV Replika (dürüst etiket): Replika (0.25x)
   */
  fun computeCondition(
    item: WorkbenchItem,
    ignoreReplicaPenalty: Boolean = false,
  ): ConditionMultiplier {
    if (item.isKnownReplica && !ignoreReplicaPenalty) {
      return ConditionMultiplier.REPLIKA
    }
    return when {
      item.isVerifiedOriginal -> ConditionMultiplier.SERTIFIKALI
      item.isRepaired -> ConditionMultiplier.KUSURSUZ
      item.isCleaned -> ConditionMultiplier.TEMIZLENMIS
      else -> ConditionMultiplier.KIRIK_KIRLI
    }
  }

  fun computeListingPrice(
    baseValue: Int,
    item: WorkbenchItem,
    listingMode: ShelfListingMode,
  ): Pair<ConditionMultiplier, Int> {
    val effectiveCondition = when (listingMode) {
      ShelfListingMode.LABELED_REPLICA -> ConditionMultiplier.REPLIKA
      ShelfListingMode.RISKY_AS_ORIGINAL -> {
        val restored = computeCondition(item, ignoreReplicaPenalty = true)
        if (restored == ConditionMultiplier.KIRIK_KIRLI) {
          ConditionMultiplier.TEMIZLENMIS
        } else {
          restored
        }
      }
      ShelfListingMode.CERTIFIED_ORIGINAL -> ConditionMultiplier.SERTIFIKALI
      ShelfListingMode.STANDARD -> computeCondition(item, ignoreReplicaPenalty = false)
    }
    val price = (baseValue * effectiveCondition.multiplier).roundToInt()
    return effectiveCondition to price
  }

  fun deterministicUvStampPosition(instanceId: String): Pair<Float, Float> {
    val hash = abs(instanceId.hashCode())
    val xBucket = (hash % 5) // 0..4
    val yBucket = ((hash / 7) % 4) // 0..3
    val x = 0.24f + xBucket * 0.13f
    val y = 0.26f + yBucket * 0.15f
    return x to y
  }
}
