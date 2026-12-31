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

    private val replace = ImageChange.Replace(byteArrayOf(1))

    private suspend fun registerWithImage() = assertIs<RunStatus.Success<Long>>(save(reservation, replace)).data!!

    @Test
    fun 撮った画像を保存して読み出す() = runTest {
        val id = registerWithImage()
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 画像がなくても保存できる() = runTest {
        val id = register(reservation)
        assertNull(find(id)?.imagePath)
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 画像を変えずに保存すると元の画像が残る() = runTest {
        val id = registerWithImage()
        register(reservation.copy(id = id, phoneNumber = ""))
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 撮り直すと新しい画像に替わり古いファイルは消える() = runTest {
        val id = registerWithImage()
        assertIs<RunStatus.Success<Long>>(save(reservation.copy(id = id), replace))
        assertEquals("/images/image2.jpg", find(id)?.imagePath)
        assertEquals(listOf("image2.jpg"), images.savedNames)
    }

    @Test
    fun 画像を外して保存するとファイルも消える() = runTest {
        val id = registerWithImage()
        assertIs<RunStatus.Success<Long>>(save(reservation.copy(id = id), ImageChange.Remove))
        assertNull(find(id)?.imagePath)
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 画像を保存できなければ元の画像のままにする() = runTest {
        val id = registerWithImage()
        images.isSaveBroken = true
        assertIs<RunStatus.Error<Long>>(save(reservation.copy(id = id), replace))
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 予約を保存できなければ新しい画像を消して元の画像を残す() = runTest {
        val id = registerWithImage()
        dao.isBroken = true
        assertIs<RunStatus.Error<Long>>(save(reservation.copy(id = id), replace))
        assertIs<RunStatus.Error<Long>>(save(reservation.copy(id = id), ImageChange.Remove))
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 予約を削除すると画像も消える() = runTest {
        val id = registerWithImage()
        assertIs<RunStatus.Success<Unit>>(DeleteReservationUseCase(repository, images)(id))
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 予約を削除できなければ画像を残す() = runTest {
        val id = registerWithImage()
        dao.isBroken = true
        assertIs<RunStatus.Error<Unit>>(DeleteReservationUseCase(repository, images)(id))
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 画像のファイルを消せなくても予約の削除は成功にする() = runTest {
        val id = registerWithImage()
        images.isDeleteBroken = true
        assertIs<RunStatus.Success<Unit>>(DeleteReservationUseCase(repository, images)(id))
        assertNull(find(id))
    }

    @Test
    fun 予約からレポートを書くと予約の画像も消える() = runTest {
        val id = registerWithImage()
        assertIs<RunStatus.Success<Long>>(saveReport(report, ImageChange.Keep, id))
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun レポートを保存できなければ予約の画像も残す() = runTest {
        val id = registerWithImage()
        reportDao.isBroken = true
        assertIs<RunStatus.Error<Long>>(saveReport(report, ImageChange.Keep, id))
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }
}
