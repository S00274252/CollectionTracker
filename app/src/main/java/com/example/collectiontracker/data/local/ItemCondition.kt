package com.example.collectiontracker.data.local

/** Physical condition of an item. Room stores it by name (e.g. "MINT") */
enum class ItemCondition(val label: String) {
    MINT("Mint"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor")
}