package dev.seabat.cop.data.datasource

import dev.seabat.cop.domain.model.ReservationNotification

/** 端末内の通知の登録 */
interface ReservationNotificationDataSourceContract {
    /**
     * 端末に登録した通知を、[upcoming] に合わせる。[upcoming] にも [passedKeys] にもない通知は取り消す
     *
     * @param upcoming これから出す通知。登録済みなら内容を更新する
     * @param passedKeys 時刻を過ぎた通知の [ReservationNotification.key]。新しく登録はしないが、
     * 端末が遅らせていて、まだ出ていないことがあるため取り消さない
     */
    suspend fun sync(upcoming: List<ReservationNotification>, passedKeys: Set<String>)
}
