package com.app.foodcustomer.helpers

import java.util.Locale

// Formats a numeric amount using the Ghana cedi currency label.
fun formatGhanaCedis(amount: Double): String {
    return "GH₵ ${String.format(Locale.US, "%.2f", amount)}"
}