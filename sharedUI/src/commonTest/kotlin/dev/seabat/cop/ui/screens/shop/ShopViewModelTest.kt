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
import dev.seabat.cop.ui.screens.shop.edit.ShopPageCapture
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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

    // 画像の変換や保存が終わる前の操作を確かめるときに、待たせる
    private var saveGate: CompletableDeferred<Unit>? = null
    private var convertGate: CompletableDeferred<Unit>? = null

    // 画像がなく、お店の URL がある保存済みのお店
    private val pageShop = Shop(id = 5, name = "店", url = "https://example.com/shop")
    private val pageImage = byteArrayOf(7)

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
                    saveGate?.await()
                    return saveResult
                }
            },
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray): RunStatus<ByteArray> {
                    convertGate?.await()
                    return imageResult
                }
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

    /** 新しいお店を登録して保存を押し、お店の保存が終わるまで進める */
    private fun TestScope.saveNewShop(url: String, handle: SavedStateHandle = SavedStateHandle()): ShopEditViewModel {
        source.value = RunStatus.Success(pageShop.copy(url = url))
        val viewModel = editViewModel(0, handle)
        viewModel.updateForm { it.copy(name = "店", url = url) }
        viewModel.save()
        advanceUntilIdle()
        return viewModel
    }

    /** 保存済みのお店を編集で開く */
    private fun TestScope.openShop(target: Shop): ShopEditViewModel {
        source.value = RunStatus.Success(target)
        return editViewModel(5).also { advanceUntilIdle() }
    }

    private fun assertFinished(viewModel: ShopEditViewModel) = assertEquals(5L, assertIs<RunStatus.Success<Long>>(viewModel.saveStatus.value).data)

    private fun failureMessage(viewModel: ShopEditViewModel) = assertIs<ShopPageCapture.Failed>(viewModel.pageCapture.value).message

    @Test
    fun お店を保存してからページの画像を付ける() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        assertEquals(ImageChange.Keep, saved.single().second)
        assertEquals(ShopPageCapture.Capturing("https://example.com/shop"), viewModel.pageCapture.value)
        assertIs<RunStatus.Loading<Long>>(viewModel.saveStatus.value)

        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()

        val (attached, change) = saved.last()
        assertEquals(2, saved.size)
        assertEquals(5, attached.id)
        assertContentEquals(byteArrayOf(9), assertIs<ImageChange.Replace>(change).imageBytes)
        assertFinished(viewModel)
    }

    @Test
    fun httpsを省いたURLは補ってページの画像を付ける() = runTest {
        val viewModel = saveNewShop("example.com/shop")
        assertEquals(ShopPageCapture.Capturing("https://example.com/shop"), viewModel.pageCapture.value)

        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()
        assertEquals(2, saved.size)
        assertFinished(viewModel)
    }

    @Test
    fun 大文字のhttpsのURLからも画像を作る() = runTest {
        val viewModel = saveNewShop("HTTPS://example.com/shop")
        assertEquals(ShopPageCapture.Capturing("HTTPS://example.com/shop"), viewModel.pageCapture.value)
    }

    @Test
    fun httpのURLは画像を作らずに理由を知らせる() = runTest {
        val viewModel = saveNewShop("http://example.com/shop")
        assertEquals("https:// で始まる URL ではないため、画像を作れませんでした", failureMessage(viewModel))
        assertEquals(1, saved.size)
        assertIs<RunStatus.Loading<Long>>(viewModel.saveStatus.value)

        viewModel.finishWithoutImage()
        assertNull(viewModel.pageCapture.value)
        assertFinished(viewModel)
    }

    @Test
    fun ページとして開けないURLは画像を作らずに理由を知らせる() = runTest {
        val viewModel = saveNewShop("ftp://example.com/shop")
        assertEquals("お店の URL を開けないため、画像を作れませんでした", failureMessage(viewModel))
        assertEquals(1, saved.size)
    }

    @Test
    fun お店のURLが空白だけなら待たずに終える() = runTest {
        val viewModel = saveNewShop("  ")
        assertNull(viewModel.pageCapture.value)
        assertEquals(1, saved.size)
        assertFinished(viewModel)
    }

    @Test
    fun 写真を設定したお店はURLがあっても画像を作らない() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(name = "店", url = "https://example.com/shop") }
        viewModel.importImage(byteArrayOf(1))
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()

        assertNull(viewModel.pageCapture.value)
        assertIs<ImageChange.Replace>(saved.single().second)
        assertFinished(viewModel)
    }

    @Test
    fun 画像URLから取り込んだお店はURLがあっても画像を作らない() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(name = "店", url = "https://example.com/shop") }
        viewModel.importImageFromUrl("https://example.com/new.jpg")
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()

        assertNull(viewModel.pageCapture.value)
        assertEquals("https://example.com/new.jpg", saved.single().first.imageUrl)
        assertFinished(viewModel)
    }

    @Test
    fun 画像URLの取り込みに失敗したまま保存するとページから作る() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(name = "店", url = "https://example.com/shop") }
        imageResult = RunStatus.Error("失敗")
        viewModel.importImageFromUrl("https://example.com/new.jpg")
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()

        assertIs<ShopPageCapture.Capturing>(viewModel.pageCapture.value)
    }

    @Test
    fun 画像のないお店を編集して保存するとページから作り取り込み元は空にする() = runTest {
        val target = pageShop.copy(imageUrl = "https://example.com/old.jpg")
        val viewModel = openShop(target)
        viewModel.save()
        advanceUntilIdle()
        assertIs<ShopPageCapture.Capturing>(viewModel.pageCapture.value)

        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()
        assertEquals("", saved.last().first.imageUrl)
        assertFinished(viewModel)

        // もう一度編集で開くと、画像URL の入力欄に入る値は空
        val reopened = openShop(saved.last().first.copy(imagePath = "/page.jpg"))
        assertEquals("", reopened.form.value.imageUrl)
    }

    @Test
    fun 編集で画像を外して保存すると画像を作らない() = runTest {
        val viewModel = openShop(pageShop.copy(imagePath = "/old.jpg"))
        viewModel.removeImage()
        viewModel.save()
        advanceUntilIdle()

        assertNull(viewModel.pageCapture.value)
        assertEquals(ImageChange.Remove, saved.single().second)
        assertFinished(viewModel)
    }

    @Test
    fun 画像のあるお店はURLを変えても画像を作らない() = runTest {
        val viewModel = openShop(pageShop.copy(imagePath = "/old.jpg"))
        viewModel.updateForm { it.copy(url = "https://example.com/other") }
        viewModel.save()
        advanceUntilIdle()

        assertNull(viewModel.pageCapture.value)
        assertEquals(ImageChange.Keep, saved.single().second)
        assertFinished(viewModel)
    }

    @Test
    fun お店の保存に失敗したら画像を作らない() = runTest {
        saveResult = RunStatus.Error("失敗")
        val viewModel = saveNewShop("https://example.com/shop")
        viewModel.onPageCaptured(pageImage)
        viewModel.finishWithoutImage()
        advanceUntilIdle()

        assertNull(viewModel.pageCapture.value)
        assertEquals("失敗", viewModel.saveStatus.value.message)
        assertEquals(1, saved.size)
    }

    @Test
    fun 画像を付けずに終えると後から届いた画像は付けない() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        viewModel.finishWithoutImage()
        // 画面が閉じるまで、入力欄は表示しない
        assertIs<ShopPageCapture.Capturing>(viewModel.pageCapture.value)
        assertFinished(viewModel)

        viewModel.onPageCaptured(pageImage)
        viewModel.onPageCaptureFailed("失敗")
        viewModel.save()
        advanceUntilIdle()

        assertEquals(1, saved.size)
        assertIs<ShopPageCapture.Capturing>(viewModel.pageCapture.value)
        assertFinished(viewModel)
    }

    @Test
    fun 画像の変換中に付けずに終えると画像を保存しない() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        val gate = CompletableDeferred<Unit>().also { convertGate = it }
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()
        viewModel.finishWithoutImage()
        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, saved.size)
        assertFinished(viewModel)
    }

    @Test
    fun 画像の保存中に付けずに終えると失敗を知らせない() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        val gate = CompletableDeferred<Unit>().also { saveGate = it }
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()
        viewModel.finishWithoutImage()
        saveResult = RunStatus.Error("失敗")
        gate.complete(Unit)
        advanceUntilIdle()

        assertIs<ShopPageCapture.Capturing>(viewModel.pageCapture.value)
        assertFinished(viewModel)
    }

    @Test
    fun 画像が2回届いても付けるのは1回だけ() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        viewModel.onPageCaptured(pageImage)
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()
        assertEquals(2, saved.size)
    }

    @Test
    fun 画像を作る途中でアプリが終了させられたら二重に登録せずに閉じる() = runTest {
        val handle = SavedStateHandle()
        saveNewShop("https://example.com/shop", handle)

        val restored = editViewModel(0, handle)
        assertFinished(restored)
        restored.save()
        advanceUntilIdle()
        assertEquals(1, saved.size)
    }

    @Test
    fun ページを画像にできなければ理由を知らせて閉じる() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        viewModel.onPageCaptureFailed("時間内にページを表示できませんでした")
        assertEquals("時間内にページを表示できませんでした", failureMessage(viewModel))
        assertIs<RunStatus.Loading<Long>>(viewModel.saveStatus.value)

        viewModel.finishWithoutImage()
        assertNull(viewModel.pageCapture.value)
        assertEquals(1, saved.size)
        assertFinished(viewModel)
    }

    @Test
    fun 画像の変換に失敗したら理由を知らせる() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        imageResult = RunStatus.Error("失敗")
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()

        assertEquals("お店のページから画像を作れませんでした", failureMessage(viewModel))
        assertEquals(1, saved.size)
    }

    @Test
    fun 画像の保存に失敗したら理由を知らせる() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        saveResult = RunStatus.Error("失敗")
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()

        assertEquals("画像を保存できませんでした", failureMessage(viewModel))
        viewModel.finishWithoutImage()
        assertFinished(viewModel)
    }

    @Test
    fun 待つ間に別の画面で直した内容は残して画像を付ける() = runTest {
        val viewModel = saveNewShop("https://example.com/shop")
        source.value = RunStatus.Success(pageShop.copy(name = "直した名前", memo = "直したメモ"))
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()

        assertEquals("直した名前", saved.last().first.name)
        assertEquals("直したメモ", saved.last().first.memo)
        assertIs<ImageChange.Replace>(saved.last().second)
    }

    /** 画像を作っている間にお店が [current] になったら、画像を保存せずに終える */
    private fun TestScope.assertNotAttached(current: RunStatus<Shop>) {
        val viewModel = saveNewShop("https://example.com/shop")
        source.value = current
        viewModel.onPageCaptured(pageImage)
        advanceUntilIdle()

        assertEquals(1, saved.size)
        assertFinished(viewModel)
    }

    @Test
    fun 待つ間に画像が付いていたら置き換えない() = runTest {
        assertNotAttached(RunStatus.Success(pageShop.copy(imagePath = "/photo.jpg")))
    }

    @Test
    fun 待つ間にお店が消されたら作り直さない() = runTest {
        assertNotAttached(RunStatus.Error("お店が見つかりません"))
    }

    @Test
    fun 待つ間にお店のURLが変わったら画像を付けない() = runTest {
        assertNotAttached(RunStatus.Success(pageShop.copy(url = "https://example.com/other")))
    }

    @Test
    fun 待つ間にお店のURLが空になったら画像を付けない() = runTest {
        assertNotAttached(RunStatus.Success(pageShop.copy(url = "")))
    }
}
