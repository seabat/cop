package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ShopRepository
import dev.seabat.cop.data.repository.SweetsRepository
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.fake.FakeImageRepository
import dev.seabat.cop.fake.FakeImageStorageDataSource
import dev.seabat.cop.fake.FakeShopDao
import dev.seabat.cop.fake.FakeSweetsDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SweetsUseCaseTest {
    private val shopDao = FakeShopDao()
    private val dao = FakeSweetsDao(shopDao)
    private val images = FakeImageRepository()
    private val shops = ShopRepository(shopDao, FakeImageStorageDataSource())
    private val repository = SweetsRepository(dao, FakeImageStorageDataSource())
    private val save = SaveSweetsUseCase(repository, shops, images)
    private val replace = ImageChange.Replace(byteArrayOf(1))

    private suspend fun register(sweets: Sweets = Sweets(name = "タルト", shopName = "店")) =
        assertIs<RunStatus.Success<Long>>(save(sweets, replace)).data!!

    private suspend fun find(id: Long) = ObserveSweetsUseCase(repository)(id).first().data

    @Test
    fun 未登録の店名ならお店も登録する() = runTest {
        val id = register()

        val shop = shopDao.shops.value.single()
        assertEquals("店", shop.name)
        assertEquals(shop.id, find(id)?.shopId)
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
    }

    @Test
    fun 登録済みの店名ならそのお店につなぐ() = runTest {
        val shopId = shops.save(Shop(name = "店"), null)
        assertEquals(shopId, find(register())?.shopId)
        assertEquals(1, shopDao.shops.value.size)
    }

    @Test
    fun 同じ店名があっても選んだお店につなぐ() = runTest {
        shops.save(Shop(name = "店"), null)
        val second = shops.save(Shop(name = "店"), null)
        assertEquals(second, find(register(Sweets(name = "タルト", shopId = second, shopName = "店")))?.shopId)
    }

    @Test
    fun 削除したお店は店名を変えずに編集しても復活しない() = runTest {
        val id = register()
        dao.sweets.value = dao.sweets.value.map { it.copy(shopId = null) }
        shopDao.shops.value = emptyList()

        save(Sweets(id = id, name = "新しい名前", shopName = "店"), ImageChange.Keep)
        assertTrue(shopDao.shops.value.isEmpty())
        assertEquals("新しい名前", find(id)?.name)
        assertNull(find(id)?.shopId)

        save(Sweets(id = id, name = "新しい名前", shopName = "別の店"), ImageChange.Keep)
        assertEquals("別の店", shopDao.shops.value.single().name)
    }

    @Test
    fun 名前か店名が空なら保存しない() = runTest {
        assertIs<RunStatus.Error<Long>>(save(Sweets(name = " ", shopName = "店"), replace))
        assertIs<RunStatus.Error<Long>>(save(Sweets(name = "タルト", shopName = " "), replace))
        assertTrue(dao.sweets.value.isEmpty())
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 編集してもお気に入りは変わらない() = runTest {
        val id = register()
        assertIs<RunStatus.Success<Unit>>(SetSweetsFavoriteUseCase(repository)(id, true))
        save(Sweets(id = id, name = "新しい名前", shopName = "店"), ImageChange.Keep)
        assertEquals(true, find(id)?.isFavorite)
        assertEquals("/images/image1.jpg", find(id)?.imagePath)
    }

    @Test
    fun お気に入りの変更に失敗したら知らせる() = runTest {
        dao.isBroken = true
        assertIs<RunStatus.Error<Unit>>(SetSweetsFavoriteUseCase(repository)(1, true))
    }

    @Test
    fun 保存に失敗したら新しい画像を残さない() = runTest {
        val id = register()
        dao.isBroken = true
        assertIs<RunStatus.Error<Long>>(save(Sweets(id = id, name = "タルト", shopName = "店"), replace))
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 一覧を新しい順に流し削除すると画像も消える() = runTest {
        val id = register()
        register(Sweets(name = "プリン", shopName = "店"))
        val observeList = ObserveSweetsListUseCase(repository)
        assertEquals(listOf("プリン", "タルト"), observeList().first().data?.map { it.name })

        assertIs<RunStatus.Success<Unit>>(DeleteSweetsUseCase(repository, images)(id))
        assertEquals(listOf("image2.jpg"), images.savedNames)
        assertIs<RunStatus.Error<Sweets>>(ObserveSweetsUseCase(repository)(id).first())
    }
}
