package dev.seabat.cop.ui.navigation

import kotlinx.serialization.Serializable

/** 画面の行き先 */
sealed interface Screen {
    @Serializable
    data object Home : Screen

    @Serializable
    data object Reservation : Screen

    @Serializable
    data object Sweets : Screen

    @Serializable
    data class ShopDetail(
        val shopId: Long
    ) : Screen

    /** お店の登録・編集。[shopId] が [NEW_SHOP_ID] なら新しく登録する */
    @Serializable
    data class ShopEdit(
        val shopId: Long = NEW_SHOP_ID
    ) : Screen {
        companion object {
            const val NEW_SHOP_ID = 0L
        }
    }

    @Serializable
    data object Report : Screen

    @Serializable
    data object Settings : Screen
}
