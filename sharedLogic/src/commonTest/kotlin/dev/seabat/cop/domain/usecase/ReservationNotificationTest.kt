package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.datasource.ReservationNotificationDataSourceContract
import dev.seabat.cop.data.repository.ReservationNotificationRepository
import dev.seabat.cop.data.repository.ReservationRepository
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.ReservationNotification
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.fake.FakeImageStorageDataSource
import dev.seabat.cop.fake.FakeReservationDao
import dev.seabat.cop.fake.FakeShopDao
import dev.seabat.cop.fake.FakeSweetsDao
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReservationNotificationTest {
    private class FakeDataSource : ReservationNotificationDataSourceContract {
        var upcoming = emptyList<ReservationNotification>()
        var passedKeys = emptySet<String>()
        var isBroken = false

        override suspend fun sync(upcoming: List<ReservationNotification>, passedKeys: Set<String>) {
            check(!isBroken) { "登録に失敗" }
            this.upcoming = upcoming
            this.passedKeys = passedKeys
        }
    }

    private val dataSource = FakeDataSource()
    private val shopDao = FakeShopDao()
    private val repository = ReservationRepository(FakeReservationDao(shopDao, FakeSweetsDao(shopDao)), FakeImageStorageDataSource())
    private var now = LocalDateTime(2026, 12, 30, 12, 0)
    private val sync =
        SyncReservationNotificationsUseCase(repository, ReservationNotificationRepository(dataSource)) { now }
    private val reservation =
        Reservation(dateTime = LocalDateTime(2027, 1, 1, 14, 5), shopName = "店", sweetsName = "タルト")

    @Test
    fun 前日の20時と2時間前の通知を作る() {
        val notifications = ReservationNotification.from(reservation.copy(id = 3))
        assertEquals(
            listOf(LocalDateTime(2026, 12, 31, 20, 0), LocalDateTime(2027, 1, 1, 12, 5)),
            notifications.map { it.dateTime }
        )
        assertEquals(listOf("明日の予約です", "もうすぐ予約の時間です"), notifications.map { it.title })
        assertTrue(notifications.all { it.reservationId == 3L && it.body == "1月1日 14:05 タルト（店）" })
    }

    @Test
    fun 深夜の予約の2時間前は前の日になる() {
        val notifications = ReservationNotification.from(reservation.copy(dateTime = LocalDateTime(2027, 1, 1, 1, 0)))
        assertEquals(LocalDateTime(2026, 12, 31, 23, 0), notifications[1].dateTime)
    }

    @Test
    fun 過ぎた時刻の通知は登録しない() = runTest {
        repository.save(reservation, null)
        now = LocalDateTime(2026, 12, 31, 20, 0)
        assertIs<RunStatus.Success<Unit>>(sync())
        assertEquals(listOf(LocalDateTime(2027, 1, 1, 12, 5)), dataSource.upcoming.map { it.dateTime })
        assertEquals(1, dataSource.passedKeys.size)
    }

    @Test
    fun 予約の変更と削除に合わせる() = runTest {
        val id = repository.save(reservation, null)
        val other = repository.save(reservation.copy(dateTime = LocalDateTime(2027, 1, 3, 9, 0)), null)
        sync()
        val before = dataSource.upcoming
        assertEquals(listOf(id, id, other, other), before.map { it.reservationId })

        // 日時を変えると、前の日時の通知とは別のものになる
        repository.save(reservation.copy(id = id, dateTime = LocalDateTime(2027, 1, 2, 14, 5)), null)
        sync()
        val changed = dataSource.upcoming.filter { it.reservationId == id }
        assertNotEquals(before.first().key, changed.first().key)
        assertEquals(LocalDateTime(2027, 1, 1, 20, 0), changed.first().dateTime)

        repository.delete(id)
        sync()
        assertEquals(listOf(other, other), dataSource.upcoming.map { it.reservationId })
    }

    @Test
    fun 名前だけを変えたら同じ通知の内容が変わる() = runTest {
        val id = repository.save(reservation, null)
        sync()
        val key = dataSource.upcoming.first().key
        repository.save(reservation.copy(id = id, sweetsName = "プリン"), null)
        sync()
        assertEquals(key, dataSource.upcoming.first().key)
        assertEquals("1月1日 14:05 プリン（店）", dataSource.upcoming.first().body)
    }

    @Test
    fun 多すぎるときは近い順に64件まで登録する() = runTest {
        repeat(40) { repository.save(reservation.copy(dateTime = LocalDateTime(2027, 3, 1 + it % 28, 9, 0)), null) }
        val first = repository.save(reservation, null)
        sync()
        assertEquals(64, dataSource.upcoming.size)
        assertEquals(first, dataSource.upcoming.first().reservationId)
    }

    @Test
    fun 失敗したらエラーを返す() = runTest {
        dataSource.isBroken = true
        assertIs<RunStatus.Error<Unit>>(sync())
    }
}
