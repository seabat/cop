package dev.seabat.cop.ui.screens.shop

import androidx.lifecycle.SavedStateHandle
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteShopUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.SaveShopUseCaseContract
import dev.seabat.cop.ui.screens.shop.detail.ShopDetailViewModel
import dev.seabat.cop.ui.screens.shop.edit.ShopEditViewModel
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ShopViewModelTest {
    private val shop = Shop(id = 5, name = "店", imageUrl = "https://example.com/old.jpg", imagePath = "/old.jpg", rating = 3)
    private val source = MutableStateFlow<RunStatus<Shop>>(RunStatus.Success(shop))
    private val saved = mutableListOf<Pair<Shop, ImageChange>>()
    private var saveResult: RunStatus<Long> = RunStatus.Success(5)
    private var imageResult: RunStatus<ByteArray> = RunStatus.Success(byteArrayOf(9))
    private var deleteResult: RunStatus<Unit> = RunStatus.Success(Unit)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun editViewModel(shopId: Long, handle: SavedStateHandle = SavedStateHandle()) =
        ShopEditViewModel(
            shopId,
            handle,
            object : ObserveShopUseCaseContract {
                override fun invoke(shopId: Long) = source
            },
            object : SaveShopUseCaseContract {
                override suspend fun invoke(shop: Shop, imageChange: ImageChange): RunStatus<Long> {
                    saved += shop to imageChange
                    return saveResult
                }
            },
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray) = imageResult
            },
            object : DownloadImageUseCaseContract {
                override suspend fun invoke(url: String) = imageResult
            }
        )

    private fun detailViewModel() =
        ShopDetailViewModel(
            5,
            object : ObserveShopUseCaseContract {
                override fun invoke(shopId: Long) = source
            },
            object : DeleteShopUseCaseContract {
                override suspend fun invoke(shopId: Long): RunStatus<Unit> {
                    if (deleteResult is RunStatus.Success) source.value = RunStatus.Error("お店が見つかりません")
                    return deleteResult
                }
            }
        )

    @Test
    fun 一覧を読み込む() = runTest {
        val viewModel = ShopListViewModel(object : ObserveShopsUseCaseContract {
            override fun invoke() = MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Success(listOf(shop)))
        })
        assertIs<RunStatus.Loading<List<Shop>>>(viewModel.shops.value)
        advanceUntilIdle()
        assertEquals(listOf(shop), viewModel.shops.value.data)
    }

    @Test
    fun 新規登録は前後の空白を除いて一度だけ保存する() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(name = " 新しい店 ") }
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()

        assertEquals("新しい店", saved.single().first.name)
        assertEquals(0, saved.single().first.id)
        assertIs<RunStatus.Success<Long>>(viewModel.saveStatus.value)
    }

    @Test
    fun 編集では今の内容を読み込み画像を保つ() = runTest {
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        assertEquals("店", viewModel.form.value.name)
        assertEquals("/old.jpg", viewModel.image.value.preview)

        viewModel.save()
        advanceUntilIdle()
        assertEquals(shop.copy(imagePath = null), saved.single().first)
        assertEquals(ImageChange.Keep, saved.single().second)
    }

    @Test
    fun 写真を選ぶと取り込み元のURLが消える() = runTest {
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()

        assertEquals("", viewModel.form.value.imageUrl)
        assertContentEquals(byteArrayOf(9), viewModel.image.value.preview as ByteArray)
    }

    @Test
    fun URLから取り込むと取り込み元を残す() = runTest {
        val viewModel = editViewModel(0)
        viewModel.importImageFromUrl(" https://example.com/new.jpg ")
        advanceUntilIdle()
        assertEquals("https://example.com/new.jpg", viewModel.form.value.imageUrl)
    }

    @Test
    fun 取り込みに失敗しても今の画像を保つ() = runTest {
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        imageResult = RunStatus.Error("失敗")
        viewModel.importImageFromUrl("https://example.com/new.jpg")
        advanceUntilIdle()

        assertEquals("失敗", viewModel.importStatus.value.message)
        assertEquals("/old.jpg", viewModel.image.value.preview)
        assertEquals("https://example.com/old.jpg", viewModel.form.value.imageUrl)

        viewModel.removeImage()
        assertNull(viewModel.importStatus.value.message)
    }

    @Test
    fun 画像を外せる() = runTest {
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        viewModel.removeImage()
        assertNull(viewModel.image.value.preview)
        assertEquals("", viewModel.form.value.imageUrl)
    }

    @Test
    fun 保存に失敗したらもう一度保存できる() = runTest {
        val viewModel = editViewModel(0)
        saveResult = RunStatus.Error("失敗")
        viewModel.save()
        advanceUntilIdle()
        assertIs<RunStatus.Error<Long>>(viewModel.saveStatus.value)

        saveResult = RunStatus.Success(1)
        viewModel.save()
        advanceUntilIdle()
        assertIs<RunStatus.Success<Long>>(viewModel.saveStatus.value)
    }

    @Test
    fun アプリが終了させられても入力内容を復元する() = runTest {
        val handle = SavedStateHandle()
        editViewModel(5, handle).also { advanceUntilIdle() }.updateForm { it.copy(name = "入力の途中") }

        val restored = editViewModel(5, handle)
        advanceUntilIdle()
        assertEquals("入力の途中", restored.form.value.name)
        assertEquals("/old.jpg", restored.image.value.preview)
    }

    @Test
    fun 編集するお店がなければエラーにする() = runTest {
        source.value = RunStatus.Error("お店が見つかりません")
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        assertEquals("お店が見つかりません", viewModel.loadStatus.value.message)
    }

    @Test
    fun 削除後は見つからない表示にしない() = runTest {
        val viewModel = detailViewModel()
        advanceUntilIdle()
        viewModel.delete()
        advanceUntilIdle()

        assertIs<RunStatus.Success<Unit>>(viewModel.deleteStatus.value)
        assertEquals("店", viewModel.shop.value.data?.name)
    }

    @Test
    fun 削除に失敗したらもう一度削除できる() = runTest {
        val viewModel = detailViewModel()
        deleteResult = RunStatus.Error("失敗")
        viewModel.delete()
        advanceUntilIdle()
        assertEquals("失敗", viewModel.deleteStatus.value.message)

        viewModel.clearDeleteError()
        deleteResult = RunStatus.Success(Unit)
        viewModel.delete()
        advanceUntilIdle()
        assertIs<RunStatus.Success<Unit>>(viewModel.deleteStatus.value)
    }
}
