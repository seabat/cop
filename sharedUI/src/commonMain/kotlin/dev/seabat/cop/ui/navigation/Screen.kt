package dev.seabat.cop.ui.navigation

import kotlinx.serialization.Serializable

/** 画面の行き先 */
sealed interface Screen {
    @Serializable
    data object Home : Screen

    @Serializable
    data object Reservation : Screen

    @Serializable
    data class ReservationDetail(
        val reservationId: Long
    ) : Screen

    /** 予約の登録・編集。[reservationId] が [NEW_RESERVATION_ID] なら新しく登録する */
    @Serializable
    data class ReservationEdit(
        val reservationId: Long = NEW_RESERVATION_ID
    ) : Screen {
        companion object {
            const val NEW_RESERVATION_ID = 0L
        }
    }

    @Serializable
    data object Sweets : Screen

    @Serializable
    data class SweetsDetail(
        val sweetsId: Long
    ) : Screen

    /** スイーツの登録・編集。[sweetsId] が [NEW_SWEETS_ID] なら新しく登録する */
    @Serializable
    data class SweetsEdit(
        val sweetsId: Long = NEW_SWEETS_ID
    ) : Screen {
        companion object {
            const val NEW_SWEETS_ID = 0L
        }
    }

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
    data class ReportDetail(
        val reportId: Long
    ) : Screen

    /**
     * レポートの登録・編集。[reportId] が [NEW_REPORT_ID] なら新しく登録する
     *
     * @property reservationId レポートの元になる予約。なければ null
     */
    @Serializable
    data class ReportEdit(
        val reportId: Long = NEW_REPORT_ID,
        val reservationId: Long? = null
    ) : Screen {
        companion object {
            const val NEW_REPORT_ID = 0L
        }
    }

    /**
     * Web ページの撮影。撮った画像とページの URL は [dev.seabat.cop.ui.media.PageCaptureResult] で、開いた画面に返す
     *
     * @property url `https://` で始まる URL
     */
    @Serializable
    data class PageCapture(
        val url: String
    ) : Screen

    @Serializable
    data object Settings : Screen

    /** 種類の管理 */
    @Serializable
    data object CategoryList : Screen
}
