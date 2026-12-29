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
    data object Report : Screen

    @Serializable
    data object Settings : Screen
}
