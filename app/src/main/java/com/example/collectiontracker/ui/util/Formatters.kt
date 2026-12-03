package com.example.collectiontracker.ui.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun formatValue(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    format.currency = Currency.getInstance("EUR")
    return format.format(value)
}