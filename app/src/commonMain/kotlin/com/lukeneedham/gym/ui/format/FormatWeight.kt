package com.lukeneedham.gym.ui.format

import kotlin.math.roundToLong

/** A weight as it is shown and typed: `60` for a whole number, `62.5` otherwise (at most two decimals). */
fun formatWeight(weight: Double): String {
    val rounded = (weight * 100).roundToLong() / 100.0
    val whole = rounded.toLong()
    return if (rounded == whole.toDouble()) whole.toString() else rounded.toString()
}

/** What a person typed as a number: a comma works as the decimal point. Null if it is not a number. */
fun parseDecimal(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
