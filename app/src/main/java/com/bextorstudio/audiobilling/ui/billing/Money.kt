package com.bextorstudio.audiobilling.ui.billing

import java.util.Locale

fun formatMoney(amount: Double): String = "₹${String.format(Locale.US, "%,.2f", amount)}"

fun formatQuantity(quantity: Double, type: com.bextorstudio.audiobilling.data.billing.QuantityType): String {
    val value = if (type.step < 1.0) {
        String.format(Locale.US, "%.2f", quantity).trimEnd('0').trimEnd('.')
    } else {
        String.format(Locale.US, "%.0f", quantity)
    }
    return "$value ${type.shortLabel}"
}
