package com.example.rentnear.ui.discovery.utils

import java.text.NumberFormat
import java.util.Locale

fun formatMoney(amount: Double): String {

    val formatter = NumberFormat.getNumberInstance(
        Locale.US
    ).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    return "৳${formatter.format(amount)}"
}