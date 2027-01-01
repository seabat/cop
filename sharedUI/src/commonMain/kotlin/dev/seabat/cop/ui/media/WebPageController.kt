package dev.seabat.cop.ui.media

/** [WebPageView] からページの出来事を受け取り、ページを画像にする時点を決める */
interface WebPageController {
    /** 別のページへの移動が始まった */
    fun onLoadStarted()

    /** ページが表示され始めた */
    fun onPageVisible()

    /** ページの読み込みが終わった */
    fun onPageLoaded()

    /**
     * ページを読み込めなかった。この後に完了が届いても、失敗として扱う
     *
     * @param isPageKept 移動する前のページが、表示されたまま残っているか
     */
    fun onLoadFailed(isPageKept: Boolean = false)

    /** ページの表示が異常終了した。同じページの表示はもう使えない */
    fun onPageCrashed()

    /** 読み直すとフォームをもう一度送ることになるため、読み直しをやめた */
    fun onReloadBlocked()

    /** 移動するとフォームをもう一度送ることになるため、移動をやめた。今のページは表示されたまま残る */
    fun onResendBlocked()

    /**
     * 開けない移動先（https でないページや別のアプリ）への移動が止まった
     *
     * @param isPageKept 移動する前のページが、表示されたまま残っているか
     */
    fun onNavigationBlocked(isPageKept: Boolean = true)

    /** ページを表示している間、[page] を操作する */
    suspend fun run(page: WebPage)
}

/** [WebPageView] が表示しているページ */
interface WebPage {
    /**
     * 見えている部分のうち [range] を画像にし、そのページの URL と組にして返す。画像にできなければ null を返す
     *
     * @param onShot 画面を写し終え、画像の形式への変換を始める前に呼ぶ。この後に画面に描いたものは、画像に写らない
     */
    suspend fun capture(range: CaptureRange, onShot: () -> Unit): CapturedWebPage?

    /** 1つ前のページに戻る。最初のページなら何もしない */
    fun goBack()

    /** 読み込めなかったページをもう一度読み込む。フォームを送ることになるなら、読み込まずに知らせる */
    fun reload()
}
