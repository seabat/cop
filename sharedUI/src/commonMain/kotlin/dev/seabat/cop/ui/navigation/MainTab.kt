package dev.seabat.cop.ui.navigation

import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.home_24px
import cop.sharedui.generated.resources.rate_review_24px
import cop.sharedui.generated.resources.screen_home_title
import cop.sharedui.generated.resources.screen_report_title
import cop.sharedui.generated.resources.screen_reservation_title
import cop.sharedui.generated.resources.screen_sweets_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/** タブバーに並べるタブ。並び順は宣言順 */
enum class MainTab(
    val screen: Screen,
    val title: StringResource,
    val icon: DrawableResource
) {
    HOME(Screen.Home, Res.string.screen_home_title, Res.drawable.home_24px),
    RESERVATION(Screen.Reservation, Res.string.screen_reservation_title, Res.drawable.event_24px),
    SWEETS(Screen.Sweets, Res.string.screen_sweets_title, Res.drawable.cake_24px),
    REPORT(Screen.Report, Res.string.screen_report_title, Res.drawable.rate_review_24px)
}
