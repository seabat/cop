package dev.seabat.cop.data.database

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import dev.seabat.cop.domain.model.Category
import kotlinx.coroutines.flow.first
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
