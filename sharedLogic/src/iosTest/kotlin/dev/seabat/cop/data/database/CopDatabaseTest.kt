package dev.seabat.cop.data.database

import androidx.room.Room
import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.data.database.entity.ShopEntity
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
            .build()

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun `追加した種類を登録順に読み出せる`() =
        runTest {
            val dao = database.categoryDao()
            dao.insert(CategoryEntity(name = "ケーキ"))
            dao.insert(CategoryEntity(name = "和菓子"))

            assertEquals(listOf("ケーキ", "和菓子"), dao.observeAll().first().map { it.name })
        }

    @Test
    fun `同じ名前の種類は追加できない`() =
        runTest {
            val dao = database.categoryDao()
            dao.insert(CategoryEntity(name = "ケーキ"))

            assertFailsWith<SQLiteException> { dao.insert(CategoryEntity(name = "ケーキ")) }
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
