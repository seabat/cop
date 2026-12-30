package dev.seabat.cop.ui

interface AppViewModelContract {
    /** 端末に登録した通知を、今ある予約に合わせる。設定アプリで通知を許可して戻ったときのために、画面を表示するたびに呼ぶ */
    fun syncNotifications()
}
