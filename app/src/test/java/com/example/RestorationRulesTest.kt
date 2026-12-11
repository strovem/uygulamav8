package com.example

import com.example.data.RestorationRules
import com.example.model.ConditionMultiplier
import com.example.model.InitialDefect
import com.example.model.ShelfListingMode
import com.example.model.WorkbenchItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestorationRulesTest {

  private fun sampleItem(
    isCleaned: Boolean = false,
    isRepaired: Boolean = false,
    uvChecked: Boolean = false,
    isReplica: Boolean = false,
    initialDefect: InitialDefect = InitialDefect.HASARLI,
  ): WorkbenchItem = WorkbenchItem(
    instanceId = "wb_test_1",
    catalogItemId = "item_1",
    sourcePalletName = "İade Karışık Koli",
    condition = ConditionMultiplier.KIRIK_KIRLI,
    initialDefect = initialDefect,
    isReplica = isReplica,
    isCleaned = isCleaned,
    isRepaired = isRepaired,
    uvChecked = uvChecked,
  )

  @Test
  fun computeCondition_followsApprovedMultiplierLadder() {
    assertEquals(
      ConditionMultiplier.KIRIK_KIRLI,
      RestorationRules.computeCondition(sampleItem()),
    )
    assertEquals(
      ConditionMultiplier.TEMIZLENMIS,
      RestorationRules.computeCondition(sampleItem(isCleaned = true)),
    )
    assertEquals(
      ConditionMultiplier.KUSURSUZ,
      RestorationRules.computeCondition(sampleItem(isCleaned = true, isRepaired = true)),
    )
    assertEquals(
      ConditionMultiplier.SERTIFIKALI,
      RestorationRules.computeCondition(
        sampleItem(isCleaned = true, isRepaired = true, uvChecked = true, isReplica = false),
      ),
    )
  }

  @Test
  fun computeCondition_appliesReplicaPenaltyWhenUvRevealedReplica() {
    val revealedReplica = sampleItem(
      isCleaned = true,
      isRepaired = true,
      uvChecked = true,
      isReplica = true,
    )
    assertEquals(
      ConditionMultiplier.REPLIKA,
      RestorationRules.computeCondition(revealedReplica, ignoreReplicaPenalty = false),
    )
    assertEquals(
      ConditionMultiplier.KUSURSUZ,
      RestorationRules.computeCondition(revealedReplica, ignoreReplicaPenalty = true),
    )
  }

  @Test
  fun computeListingPrice_handlesHonestReplicaRiskyOriginalAndCertified() {
    val baseValue = 1000
    val revealedReplica = sampleItem(
      isCleaned = true,
      isRepaired = true,
      uvChecked = true,
      isReplica = true,
    )

    val (replicaCond, replicaPrice) = RestorationRules.computeListingPrice(
      baseValue = baseValue,
      item = revealedReplica,
      listingMode = ShelfListingMode.LABELED_REPLICA,
    )
    assertEquals(ConditionMultiplier.REPLIKA, replicaCond)
    assertEquals(250, replicaPrice)

    val (riskyCond, riskyPrice) = RestorationRules.computeListingPrice(
      baseValue = baseValue,
      item = revealedReplica,
      listingMode = ShelfListingMode.RISKY_AS_ORIGINAL,
    )
    assertEquals(ConditionMultiplier.KUSURSUZ, riskyCond)
    assertEquals(1250, riskyPrice)

    val uncleanedReplica = sampleItem(uvChecked = true, isReplica = true)
    val (riskyBaseCond, riskyBasePrice) = RestorationRules.computeListingPrice(
      baseValue = baseValue,
      item = uncleanedReplica,
      listingMode = ShelfListingMode.RISKY_AS_ORIGINAL,
    )
    assertEquals(ConditionMultiplier.TEMIZLENMIS, riskyBaseCond)
    assertEquals(750, riskyBasePrice)

    val certifiedOriginal = sampleItem(uvChecked = true, isReplica = false)
    val (certCond, certPrice) = RestorationRules.computeListingPrice(
      baseValue = baseValue,
      item = certifiedOriginal,
      listingMode = ShelfListingMode.CERTIFIED_ORIGINAL,
    )
    assertEquals(ConditionMultiplier.SERTIFIKALI, certCond)
    assertEquals(1500, certPrice)
  }

  @Test
  fun deterministicUvStampPosition_isStableAndWithinBounds() {
    val first = RestorationRules.deterministicUvStampPosition("wb_item_42")
    val second = RestorationRules.deterministicUvStampPosition("wb_item_42")
    assertEquals(first, second)
    assertTrue("x out of bounds: ${first.first}", first.first in 0.20f..0.80f)
    assertTrue("y out of bounds: ${first.second}", first.second in 0.20f..0.80f)
  }
}
