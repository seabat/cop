package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReportRepository
import dev.seabat.cop.data.repository.ReservationRepository
import dev.seabat.cop.data.repository.ShopRepository
import dev.seabat.cop.data.repository.SweetsRepository
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.fake.FakeImageRepository
import dev.seabat.cop.fake.FakeImageStorageDataSource
import dev.seabat.cop.fake.FakeReportDao
import dev.seabat.cop.fake.FakeReservationDao
import dev.seabat.cop.fake.FakeShopDao
import dev.seabat.cop.fake.FakeSweetsDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReservationUseCaseTest {
    private val shopDao = FakeShopDao()
    private val sweetsDao = FakeSweetsDao(shopDao)
    private val dao = FakeReservationDao(shopDao, sweetsDao)
    private val reportDao = FakeReportDao(shopDao, sweetsDao, dao)
    private val storage = FakeImageStorageDataSource()
    private val shops = ShopRepository(shopDao, storage)
    private val sweets = SweetsRepository(sweetsDao, storage)
    private val repository = ReservationRepository(dao, storage)
    private val images = FakeImageRepository()
    private val save = SaveReservationUseCase(repository, shops, sweets, images)
    private val saveReport =
        SaveReportUseCase(ReportRepository(reportDao, storage), shops, sweets, repository, images)
    private val reservation =
        Reservation(
            dateTime = LocalDateTime(2026, 12, 31, 14, 0, 35),
            shopName = "店",
            sweetsName = "タルト",
            phoneNumber = "03-1234-5678",
            url = "https://example.com"
        )
    private val report = Report(dateTime = reservation.dateTime, shopName = "店", sweetsName = "タルト", rating = 4)

    private suspend fun register(reservation: Reservation) =
        assertIs<RunStatus.Success<Long>>(save(reservation, ImageChange.Keep)).data!!

    private suspend fun find(id: Long) = ObserveReservationUseCase(repository)(id).first().data

    @Test
    fun 未登録の店名とスイーツ名でも保存でき登録はしない() = runTest {
        val id = register(reservation)
        assertEquals(reservation.copy(id = id, dateTime = LocalDateTime(2026, 12, 31, 14, 0)), find(id))
        assertTrue(shopDao.shops.value.isEmpty())
        assertTrue(sweetsDao.sweets.value.isEmpty())
    }

    @Test
    fun 登録済みのお店と同じお店のスイーツにつなぐ() = runTest {
        val other = shops.save(Shop(name = "別の店"), null)
        val shop = shops.save(Shop(name = "店"), null)
        sweets.save(Sweets(name = "タルト", shopId = other, shopName = "別の店"), null, false)
        val sweetsId = sweets.save(Sweets(name = "タルト", shopId = shop, shopName = "店"), null, false)

        val saved = find(register(reservation))!!
        assertEquals(shop, saved.shopId)
        assertEquals(sweetsId, saved.sweetsId)
        assertNull(find(register(reservation.copy(shopName = "知らない店")))?.sweetsId)
    }

    @Test
    fun 必須の入力が足りなければ保存しない() = runTest {
        assertIs<RunStatus.Error<Long>>(save(reservation.copy(shopName = " "), ImageChange.Keep))
        assertIs<RunStatus.Error<Long>>(save(reservation.copy(sweetsName = " "), ImageChange.Keep))
        assertTrue(dao.reservations.value.isEmpty())
    }

    @Test
    fun 日時の早い順に流し変更と削除ができる() = runTest {
        val id = register(reservation)
        register(reservation.copy(dateTime = LocalDateTime(2026, 12, 30, 9, 0), sweetsName = "プリン"))
        val observe = ObserveReservationsUseCase(repository)
        assertEquals(listOf("プリン", "タルト"), observe().first().data?.map { it.sweetsName })

        register(reservation.copy(id = id, dateTime = LocalDateTime(2026, 12, 1, 9, 0)))
        assertEquals(listOf("タルト", "プリン"), observe().first().data?.map { it.sweetsName })

        assertIs<RunStatus.Success<Unit>>(DeleteReservationUseCase(repository, images)(id))
        assertIs<RunStatus.Error<Reservation>>(ObserveReservationUseCase(repository)(id).first())
    }

    @Test
    fun 失敗したらエラーを返す() = runTest {
        dao.isBroken = true
        assertIs<RunStatus.Error<Long>>(save(reservation, ImageChange.Keep))
        assertIs<RunStatus.Error<Unit>>(DeleteReservationUseCase(repository, images)(1))
    }

    @Test
    fun 予約からレポートを書くとその予約だけが消える() = runTest {
        val id = register(reservation)
        val other = register(reservation)
        assertIs<RunStatus.Success<Long>>(saveReport(report, ImageChange.Keep, id))
        assertNull(find(id))
        assertEquals(other, find(other)?.id)

        assertIs<RunStatus.Success<Long>>(saveReport(report, ImageChange.Keep))
        assertEquals(other, find(other)?.id)
    }

    @Test
    fun レポートを保存できなければ予約を残す() = runTest {
        val id = register(reservation)
        reportDao.isBroken = true
        assertIs<RunStatus.Error<Long>>(saveReport(report, ImageChange.Keep, id))
        assertEquals(id, find(id)?.id)
    }
}
