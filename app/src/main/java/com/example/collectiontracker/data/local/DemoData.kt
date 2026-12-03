package com.example.collectiontracker.data.local

object DemoData {
    val items = listOf(
        CollectionItem(
            name = "Charizard Holo 1st Edition",
            category = "Trading cards",
            value = 350.0,
            condition = ItemCondition.GOOD,
            notes = "Base set, 1999"
        ),
        CollectionItem(
            name = "Air Jordan 1 Chicago",
            category = "Sneakers",
            value = 420.0,
            condition = ItemCondition.MINT
        ),
        CollectionItem(
            name = "The Dark Side of the Moon (LP)",
            category = "Vinyl",
            value = 85.0,
            condition = ItemCondition.FAIR
        ),
        CollectionItem(
            name = "LEGO Millennium Falcon 75192",
            category = "Lego",
            value = 799.99,
            condition = ItemCondition.MINT
        ),
        CollectionItem(
            name = "Game Boy Color",
            category = "Retro games",
            value = 60.0,
            condition = ItemCondition.POOR
        )
    )
}