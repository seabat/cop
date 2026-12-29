package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ShopRepository
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.fake.FakeImageRepository
import dev.seabat.cop.fake.FakeImageStorageDataSource
import dev.seabat.cop.fake.FakeShopDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShopUseCaseTest {
    private val dao = FakeShopDao()
    private val images = FakeImageRepository()
    private val repository = ShopRepository(dao, FakeImageStorageDataSource())
    private val save = SaveShopUseCase(repository, images)
    private val delete = DeleteShopUseCase(repository, images)
    private val replace = ImageChange.Replace(byteArrayOf(1))

    private suspend fun register(change: ImageChange = replace) =
        assertIs<RunStatus.Success<Long>>(save(Shop(name = "店"), change)).data!!

    @Test
    fun 登録すると画像と記録が保存される() = runTest {
        val id = register()

        assertEquals(listOf("image1.jpg"), images.savedNames)
        val shop = ObserveShopUseCase(repository)(id).first().data
        assertEquals("店", shop?.name)
        assertEquals("/images/image1.jpg", shop?.imagePath)
    }

    @Test
    fun 店名が空なら保存しない() = runTest {
        assertIs<RunStatus.Error<Long>>(save(Shop(name = "  "), replace))
        assertTrue(dao.shops.value.isEmpty())
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 画像を変えずに更新すると今の画像が残る() = runTest {
        val id = register()
        save(Shop(id = id, name = "新しい店名"), ImageChange.Keep)

        assertEquals("新しい店名", dao.shops.value.single().name)
        assertEquals("image1.jpg", dao.shops.value.single().imageFileName)
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 画像を差し替えると古い画像が消える() = runTest {
        val id = register()
        save(Shop(id = id, name = "店"), replace)

        assertEquals("image2.jpg", dao.shops.value.single().imageFileName)
        assertEquals(listOf("image2.jpg"), images.savedNames)
    }

    @Test
    fun 画像を外すとファイルも消える() = runTest {
        val id = register()
        save(Shop(id = id, name = "店"), ImageChange.Remove)

        assertNull(dao.shops.value.single().imageFileName)
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 記録の保存に失敗したら新しい画像を消し古い画像を残す() = runTest {
        val id = register()
        dao.isBroken = true

        assertIs<RunStatus.Error<Long>>(save(Shop(id = id, name = "店"), replace))
        assertEquals(listOf("image1.jpg"), images.savedNames)
    }

    @Test
    fun 存在しないお店の更新は失敗する() = runTest {
        assertIs<RunStatus.Error<Long>>(save(Shop(id = 99, name = "店"), replace))
        assertTrue(images.savedNames.isEmpty())
    }

    @Test
    fun 削除すると画像も消え見つからなくなる() = runTest {
        val id = register()

        assertIs<RunStatus.Success<Unit>>(delete(id))
        assertEquals(listOf(id), dao.detachedShopIds)
        assertTrue(images.savedNames.isEmpty())
        assertIs<RunStatus.Error<Shop>>(ObserveShopUseCase(repository)(id).first())
    }

    @Test
    fun 画像を消せなくても削除は成功する() = runTest {
        val id = register()
        images.isDeleteBroken = true

        assertIs<RunStatus.Success<Unit>>(delete(id))
        assertTrue(dao.shops.value.isEmpty())
    }

    @Test
    fun 一覧を流す() = runTest {
        register(ImageChange.Keep)
        assertEquals(1, ObserveShopsUseCase(repository)().first().data?.size)
    }
}
