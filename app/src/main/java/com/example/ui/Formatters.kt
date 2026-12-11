package com.example.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

object Formatters {
  private val trSymbols = DecimalFormatSymbols(Locale.forLanguageTag("tr-TR")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
  }

  private val currencyFormat = DecimalFormat("#,##0", trSymbols)
  private val multiplierFormat = DecimalFormat("0.00", trSymbols)
  private val oneDecimalFormat = DecimalFormat("0.0", trSymbols)

  fun formatTry(amount: Int): String = "₺${currencyFormat.format(amount)}"

  fun formatMultiplier(multiplier: Double): String = "${multiplierFormat.format(multiplier)}x"

  fun formatRating(rating: Double): String = oneDecimalFormat.format(rating)

  fun formatWeightKg(weightKg: Double): String = "${oneDecimalFormat.format(weightKg)} kg"

  fun formatCountdownSeconds(timeMs: Long): String {
    val seconds = (timeMs.coerceAtLeast(0L) / 100.0).roundToInt() / 10.0
    return "${oneDecimalFormat.format(seconds)} sn"
  }

  fun applyMultiplier(baseValue: Int, multiplier: Double): Int = (baseValue * multiplier).roundToInt()
}
