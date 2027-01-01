package dev.seabat.cop.ui.media

import kotlin.math.roundToInt

/**
 * ページの見えている部分のうち、画像にする範囲。横幅はいつも全て
 *
 * キーボードなどでページの表示の大きさが変わっても同じ所を指すように、見えている部分の高さに対する割合で持つ
 *
 * @property top 上端の位置（0〜1）
 * @property height 高さ（0〜1）
 */
data class CaptureRange(
    val top: Float,
    val height: Float
) {
    /** [delta] だけ下へ（負なら上へ）動かす。見えている部分からはみ出す分は動かさない */
    fun movedBy(delta: Float): CaptureRange = copy(top = (top + delta).coerceIn(0f, 1f - height))

    // 画面に見せる範囲と撮る範囲が1px もずれないように、どちらも次の2つで求める
    fun topPx(pageHeight: Int): Int = (pageHeight * top).roundToInt()

    fun bottomPx(pageHeight: Int): Int = topPx(pageHeight) + (pageHeight * height).toInt()

    companion object {
        /** 見えている範囲の全て */
        val Full = CaptureRange(top = 0f, height = 1f)

        /** 縦幅が半分の範囲。上端から始める */
        val Half = CaptureRange(top = 0f, height = 0.5f)
    }
}
