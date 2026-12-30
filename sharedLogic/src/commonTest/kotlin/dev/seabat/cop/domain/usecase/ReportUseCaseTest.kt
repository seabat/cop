package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ReportRepository
import dev.seabat.cop.data.repository.ReservationRepository
import dev.seabat.cop.data.repository.ShopRepository
import dev.seabat.cop.data.repository.SweetsRepository
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Report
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

class ReportUseCaseTest {
    private val shopDao = FakeShopDao()
    private val sweetsDao = FakeSweetsDao(shopDao)
    private val reservationDao = FakeReservationDao(shopDao, sweetsDao)
    private val dao = FakeReportDao(shopDao, sweetsDao, reservationDao)
    private val images = FakeImageRepository()
    private val storage = FakeImageStorageDataSource()
    private val shops = ShopRepository(shopDao, storage)
    private val sweets = SweetsRepository(sweetsDao, storage)
    private val repository = ReportRepository(dao, storage)
    private val reservations = ReservationRepository(reservationDao, storage)
    private val save = SaveReportUseCase(repository, shops, sweets, reservations, images)
    private val replace = ImageChange.Replace(byteArrayOf(1))
    private val report =
        Report(dateTime = LocalDateTime(2026, 12, 29, 14, 0, 35), shopName = "店", sweetsName = "タルト", rating = 4)

    private suspend fun register(report: Report, imageChange: ImageChange = ImageChange.Keep) =
        assertIs<RunStatus.Success<Long>>(save(report, imageChange)).data!!

    private suspend fun find(id: Long) = ObserveReportUseCase(repository)(id).first().data

    @Test
    fun 未登録の店名とスイーツ名でも保存でき登録はしない() = runTest {
        val saved = find(register(report))!!
        assertNull(saved.shopId)
        assertNull(saved.sweetsId)
        assertEquals("タルト", saved.sweetsName)
        assertEquals(LocalDateTime(2026, 12, 29, 14, 0), saved.dateTime)
        assertTrue(shopDao.shops.value.isEmpty())
        assertTrue(sweetsDao.sweets.value.isEmpty())
    }

    @Test
    fun 同じ名前のスイーツは同じお店のものにつなぐ() = runTest {
        val other = shops.save(Shop(name = "別の店"), null)
        val shop = shops.save(Shop(name = "店"), null)
        sweets.save(Sweets(name = "タルト", shopId = other, shopName = "別の店"), null, false)
        val sweetsId = sweets.save(Sweets(name = "タルト", shopId = shop, shopName = "店"), "s.jpg", false)

        val saved = find(register(report))!!
        assertEquals(shop, saved.shopId)
        assertEquals(sweetsId, saved.sweetsId)
        assertEquals("/images/s.jpg", saved.displayImagePath)
        assertNull(find(register(report.copy(shopName = "知らない店")))?.sweetsId)
    }

    @Test
    fun レポートの画像をスイーツの画像より優先する() = runTest {
        sweets.save(Sweets(name = "タルト", shopName = "店"), "s.jpg", false)
        assertEquals("/images/image1.jpg", find(register(report, replace))?.displayImagePath)
    }

    @Test
    fun 必須の入力が足りなければ保存しない() = runTest {
        assertIs<RunStatus.Error<Long>>(save(report.copy(shopName = " "), replace))
        assertIs<RunStatus.Error<Long>>(save(report.copy(sweetsName = " "), replace))
        assertIs<RunStatus.Error<Long>>(save(report.copy(rating = 0), replace))
        assertIs<RunStatus.Error<Long>>(save(report.copy(rating = 6), replace))
        assertTrue(dao.reports.value.isEmpty())
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 保存に失敗したら新しい画像を残さない() = runTest {
        val id = register(report, replace)
        dao.isBroken = true
        assertIs<RunStatus.Error<Long>>(save(report.copy(id = id), replace))
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 日時の新しい順に流し削除すると画像も消える() = runTest {
        val id = register(report, replace)
        register(report.copy(dateTime = LocalDateTime(2025, 1, 1, 0, 0), sweetsName = "プリン"))
        val names = ObserveReportsUseCase(repository)().first().data?.map { it.sweetsName }
        assertEquals(listOf("タルト", "プリン"), names)

        assertIs<RunStatus.Success<Unit>>(DeleteReportUseCase(repository, images)(id))
        assertTrue(images.savedNames.isEmpty())
        assertIs<RunStatus.Error<Report>>(ObserveReportUseCase(repository)(id).first())
    }
}
