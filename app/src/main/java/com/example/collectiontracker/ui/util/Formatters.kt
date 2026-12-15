package com.example.collectiontracker.ui.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.text.DateFormat
import java.util.Date

/** Value as euro in the phone's number style, e.g. €1,234.50 */
fun formatValue(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    format.currency = Currency.getInstance("EUR")
    return format.format(value)
}

/** Timestamp as a readable date */
fun formatDate(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))

/** e.g. 13 Dec 2026, 18:00 */
fun formatDateTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))