package dev.seabat.cop.ui.screens.shop.edit

/** お店を保存した後に、お店の URL のページから画像を作る処理の状態 */
sealed interface ShopPageCapture {
    /**
     * ページを表示して、画像を作っている
     *
     * @property url `https://` で始まる、お店のページの URL
     */
    data class Capturing(
        val url: String
    ) : ShopPageCapture

    /**
     * 画像を作れなかった。お店は画像なしで保存済み
     *
     * @property message 作れなかった理由
     */
    data class Failed(
        val message: String
    ) : ShopPageCapture
}
