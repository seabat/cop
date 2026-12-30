package dev.seabat.cop.data.database

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.data.database.entity.ReportEntity
import dev.seabat.cop.data.database.entity.ReservationEntity
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import dev.seabat.cop.domain.model.Category
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Room が iOS で実際に読み書きできることを確かめる */
class CopDatabaseTest {
    private val database =
        Room
            .inMemoryDatabaseBuilder<CopDatabase>()
            .setDriver(BundledSQLiteDriver())
            .addCallback(InitialCategoryCallback())
            .build()

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun `種類の初期値が入り、その他が最後になる`() =
        runTest {
            val dao = database.categoryDao()
            dao.insert(CategoryEntity(name = "大福"))

            val names = dao.observeAll().first().map { it.name }
            assertEquals(13, names.size)
            assertEquals("ケーキ", names.first())
            assertEquals(listOf("かき氷", "大福", "その他"), names.takeLast(3))
        }

    @Test
    fun `同じ名前の種類は追加できない`() =
        runTest {
            assertFailsWith<SQLiteException> { database.categoryDao().insert(CategoryEntity(name = "ケーキ")) }
        }

    @Test
    fun `使用中の種類を削除するとスイーツはその他に移る`() =
        runTest {
            val categoryDao = database.categoryDao()
            val cakeId = categoryDao.findByName("ケーキ")!!.id
            val id = database.sweetsDao().save(sweets("タルト").copy(categoryId = cakeId))
            assertEquals("ケーキ", database.sweetsDao().observeById(id).first()?.categoryName)

            categoryDao.delete(cakeId)
            assertEquals("その他", database.sweetsDao().observeById(id).first()?.categoryName)
        }

    @Test
    fun `お店の名前の変更に追従し、お店を削除しても最後の店名が残る`() =
        runTest {
            val shopDao = database.shopDao()
            val sweetsDao = database.sweetsDao()
            val id = sweetsDao.saveWithNewShop(sweets("タルト"), shop("古い店名"))
            val shop = shopDao.findByName("古い店名")!!
            assertEquals(shop.id, sweetsDao.findById(id)?.shopId)

            shopDao.update(shop.copy(name = "新しい店名"))
            assertEquals("新しい店名", sweetsDao.observeById(id).first()?.currentShopName)

            shopDao.delete(shop.id)
            val saved = sweetsDao.observeById(id).first()!!
            assertEquals(null, saved.currentShopName)
            assertEquals(null, saved.sweets.shopId)
            assertEquals("新しい店名", saved.sweets.shopName)
        }

    @Test
    fun `スイーツを保存できなければお店も登録しない`() =
        runTest {
            assertFailsWith<IllegalStateException> {
                database.sweetsDao().saveWithNewShop(sweets("ない").copy(id = 99), shop("店"))
            }
            assertEquals(null, database.shopDao().findByName("店"))
        }

    @Test
    fun `スイーツを新しい順に読み出しお気に入りと削除ができる`() =
        runTest {
            val dao = database.sweetsDao()
            val first = dao.save(sweets("1番目"))
            dao.save(sweets("2番目"))
            assertEquals(listOf("2番目", "1番目"), dao.observeAll().first().map { it.sweets.name })

            dao.updateFavorite(first, true)
            assertEquals(true, dao.findById(first)?.isFavorite)

            dao.deleteById(first)
            assertEquals(null, dao.observeById(first).first())
        }

    @Test
    fun `お店を店名順に読み出し更新と削除ができる`() =
        runTest {
            val dao = database.shopDao()
            dao.insert(shop("banana"))
            val id = dao.insert(shop("Cherry"))
            dao.insert(shop("Apple"))
            assertEquals(listOf("Apple", "banana", "Cherry"), dao.observeAll().first().map { it.name })

            assertEquals(1, dao.update(shop("Cherry").copy(id = id, rating = 5)))
            assertEquals(5, dao.observeById(id).first()?.rating)

            dao.deleteById(id)
            assertEquals(null, dao.findById(id))
            assertEquals(0, dao.update(shop("Cherry").copy(id = id)))
        }

    @Test
    fun `スイーツの評価はレポートの平均になり、レポートが変わると流し直す`() =
        runTest {
            val reportDao = database.reportDao()
            val sweetsDao = database.sweetsDao()
            val id = sweetsDao.save(sweets("タルト"))
            val ratings = Channel<Double?>(Channel.UNLIMITED)
            val job = launch { sweetsDao.observeById(id).collect { ratings.send(it?.averageRating) } }
            assertEquals(null, ratings.receive())

            reportDao.save(report("2026-01-01T10:00", rating = 5).copy(sweetsId = id))
            assertEquals(5.0, ratings.receive())
            val second = reportDao.save(report("2026-01-02T10:00", rating = 2).copy(sweetsId = id))
            assertEquals(3.5, ratings.receive())
            reportDao.deleteById(second)
            assertEquals(5.0, ratings.receive())
            job.cancel()
        }

    @Test
    fun `レポートを食べた日時の新しい順に読み出す`() =
        runTest {
            val dao = database.reportDao()
            dao.save(report("2026-01-02T09:30"))
            dao.save(report("2026-12-01T09:00"))
            dao.save(report("2026-01-02T10:00"))
            assertEquals(
                listOf("2026-12-01T09:00", "2026-01-02T10:00", "2026-01-02T09:30"),
                dao.observeAll().first().map { it.report.dateTime }
            )
        }

    @Test
    fun `お店とスイーツを削除してもレポートに最後の名前が残る`() =
        runTest {
            val shopDao = database.shopDao()
            val sweetsDao = database.sweetsDao()
            val shopId = shopDao.insert(shop("古い店名"))
            val sweetsId = sweetsDao.save(sweets("古い名前").copy(shopId = shopId, imageFileName = "a.jpg"))
            val id = database.reportDao().save(report("2026-01-01T10:00").copy(shopId = shopId, sweetsId = sweetsId))

            shopDao.update(shop("新しい店名").copy(id = shopId))
            sweetsDao.update(sweets("新しい名前").copy(id = sweetsId, shopId = shopId, imageFileName = "a.jpg"))
            val linked = database.reportDao().observeById(id).first()!!
            assertEquals("新しい店名", linked.currentShopName)
            assertEquals("新しい名前", linked.currentSweetsName)
            assertEquals("a.jpg", linked.sweetsImageFileName)

            shopDao.delete(shopId)
            sweetsDao.delete(sweetsId)
            val saved = database.reportDao().observeById(id).first()!!
            assertEquals(null, saved.report.shopId)
            assertEquals("新しい店名", saved.report.shopName)
            assertEquals(null, saved.report.sweetsId)
            assertEquals("新しい名前", saved.report.sweetsName)
        }

    @Test
    fun `同じ名前のスイーツは同じお店のものだけを見つける`() =
        runTest {
            val shopId = database.shopDao().insert(shop("A"))
            val dao = database.sweetsDao()
            dao.save(sweets("タルト").copy(shopName = "B"))
            val id = dao.save(sweets("タルト").copy(shopId = shopId, shopName = "A"))
            assertEquals(id, dao.findByName("タルト", shopId, "A")?.id)
            assertEquals("B", dao.findByName("タルト", null, "B")?.shopName)
            assertEquals(null, dao.findByName("タルト", null, "A"))
            assertEquals(null, dao.findByName("タルト", 99, "B"))
        }

    @Test
    fun `予約を日時の早い順に読み出し、お店とスイーツを削除しても最後の名前が残る`() =
        runTest {
            val shopDao = database.shopDao()
            val sweetsDao = database.sweetsDao()
            val dao = database.reservationDao()
            val shopId = shopDao.insert(shop("古い店名"))
            val sweetsId = sweetsDao.save(sweets("古い名前").copy(shopId = shopId))
            val id = dao.save(reservation("2027-01-02T10:00").copy(shopId = shopId, sweetsId = sweetsId))
            dao.save(reservation("2027-01-02T09:30"))
            assertEquals(
                listOf("2027-01-02T09:30", "2027-01-02T10:00"),
                dao.observeAll().first().map { it.reservation.dateTime }
            )

            shopDao.update(shop("新しい店名").copy(id = shopId))
            sweetsDao.update(sweets("新しい名前").copy(id = sweetsId, shopId = shopId))
            val linked = dao.observeById(id).first()!!
            assertEquals("新しい店名", linked.currentShopName)
            assertEquals("新しい名前", linked.currentSweetsName)

            shopDao.delete(shopId)
            sweetsDao.delete(sweetsId)
            val saved = dao.observeById(id).first()!!.reservation
            assertEquals(null, saved.shopId)
            assertEquals("新しい店名", saved.shopName)
            assertEquals(null, saved.sweetsId)
            assertEquals("新しい名前", saved.sweetsName)
        }

    @Test
    fun `予約の画像のファイル名を保存して読み出し、外すと null になる`() =
        runTest {
            val dao = database.reservationDao()
            val id = dao.save(reservation("2027-01-02T10:00").copy(imageFileName = "a.jpg"))
            assertEquals("a.jpg", dao.findById(id)?.imageFileName)
            assertEquals("a.jpg", dao.observeById(id).first()?.reservation?.imageFileName)

            dao.save(reservation("2027-01-02T10:00").copy(id = id))
            assertEquals(null, dao.findById(id)?.imageFileName)
            assertEquals(null, dao.findById(id + 1))
        }

    @Test
    fun `レポートの保存と予約の削除はまとめて行う`() =
        runTest {
            val dao = database.reservationDao()
            val reportDao = database.reportDao()
            val id = dao.save(reservation("2027-01-02T10:00"))
            assertFailsWith<IllegalStateException> {
                reportDao.saveAndDeleteReservation(report("2027-01-02T10:00").copy(id = 99), id)
            }
            assertEquals(1, dao.observeAll().first().size)

            reportDao.saveAndDeleteReservation(report("2027-01-02T10:00"), id)
            assertEquals(0, dao.observeAll().first().size)
            assertEquals(1, reportDao.observeAll().first().size)
        }

    private fun reservation(dateTime: String) =
        ReservationEntity(
            dateTime = dateTime,
            shopId = null,
            shopName = "店",
            sweetsId = null,
            sweetsName = "タルト",
            phoneNumber = "",
            url = "",
            imageFileName = null
        )

    private fun report(dateTime: String, rating: Int = 3) =
        ReportEntity(
            dateTime = dateTime,
            shopId = null,
            shopName = "店",
            sweetsId = null,
            sweetsName = "タルト",
            rating = rating,
            comment = "",
            imageFileName = null
        )

    private fun sweets(name: String) =
        SweetsEntity(
            name = name,
            shopId = null,
            shopName = "店",
            url = "",
            imageUrl = "",
            imageFileName = null,
            memo = "",
            price = null,
            size = "",
            categoryId = Category.OTHER_ID,
            isFavorite = false
        )

    private fun shop(name: String) =
        ShopEntity(
            name = name,
            area = "",
            phoneNumber = "",
            url = "",
            mapUrl = "",
            imageUrl = "",
            imageFileName = null,
            rating = null,
            memo = ""
        )
}
