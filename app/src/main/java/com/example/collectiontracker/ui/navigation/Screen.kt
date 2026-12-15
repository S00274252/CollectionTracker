package com.example.collectiontracker.ui.navigation

/** Every destination in the app in one place */
sealed class Screen(val route: String) {
    /** Start destination */
    data object CollectionList : Screen("collection_list")

    /** Required itemId argument */
    data object ItemDetail : Screen("item_detail/{itemId}") {
        const val ARG_ITEM_ID = "itemId"
        fun createRoute(itemId: Long) = "item_detail/$itemId"
    }
    /** Optional itemId - NEW_ITEM_ID (-1) means add, anything else means edit */
    data object AddEditItem : Screen("add_edit_item?itemId={itemId}") {
        const val ARG_ITEM_ID = "itemId"
        const val NEW_ITEM_ID = -1L

        fun createRoute(itemId: Long = NEW_ITEM_ID) = "add_edit_item?itemId=$itemId"
    }
    /** CameraX screen, sends the photo path back under RESULT_PHOTO_PATH */
    data object Camera : Screen("camera") {
        const val RESULT_PHOTO_PATH = "photo_path"
    }

    data object Settings : Screen("settings")
}