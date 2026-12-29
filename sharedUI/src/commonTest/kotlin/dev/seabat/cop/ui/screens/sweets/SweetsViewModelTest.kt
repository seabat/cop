package dev.seabat.cop.ui.screens.sweets

import androidx.lifecycle.SavedStateHandle
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SaveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SetSweetsFavoriteUseCaseContract
import dev.seabat.cop.ui.screens.sweets.detail.SweetsDetailViewModel
import dev.seabat.cop.ui.screens.sweets.edit.SweetsEditViewModel
import dev.seabat.cop.ui.screens.sweets.edit.SweetsForm
import dev.seabat.cop.ui.screens.sweets.list.SweetsListViewModel
import dev.seabat.cop.ui.screens.sweets.list.SweetsSort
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SweetsViewModelTest {
    private val sweets =
        Sweets(id = 5, name = "タルト", shopId = 7, shopName = "店", imagePath = "/old.jpg", price = 680, categoryId = 2)
    private val source = MutableStateFlow<RunStatus<Sweets>>(RunStatus.Success(sweets))
    private val list = MutableStateFlow<RunStatus<List<Sweets>>>(RunStatus.Success(emptyList()))
    private val saved = mutableListOf<Pair<Sweets, ImageChange>>()
    private var favoriteResult: RunStatus<Unit> = RunStatus.Success(Unit)

    private val observeCategories =
        object : ObserveCategoriesUseCaseContract {
            override fun invoke() =
                MutableStateFlow<RunStatus<List<Category>>>(
                    RunStatus.Success(listOf(Category(2, "ケーキ"), Category(3, "パフェ"), Category(1, "その他")))
                )
        }
    private val setFavorite =
        object : SetSweetsFavoriteUseCaseContract {
            override suspend fun invoke(sweetsId: Long, isFavorite: Boolean) = favoriteResult
        }
    private val observeSweets =
        object : ObserveSweetsUseCaseContract {
            override fun invoke(sweetsId: Long) = source
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun listViewModel() =
        SweetsListViewModel(
            object : ObserveSweetsListUseCaseContract {
                override fun invoke() = list
            },
            observeCategories,
            setFavorite
        )

    private fun editViewModel(sweetsId: Long, handle: SavedStateHandle = SavedStateHandle()) =
        SweetsEditViewModel(
            sweetsId,
            handle,
            observeSweets,
            object : SaveSweetsUseCaseContract {
                override suspend fun invoke(sweets: Sweets, imageChange: ImageChange): RunStatus<Long> {
                    saved += sweets to imageChange
                    return RunStatus.Success(5)
                }
            },
            object : ObserveShopsUseCaseContract {
                override fun invoke() =
                    MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Success(listOf(Shop(id = 7, name = "店"))))
            },
            observeCategories,
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray) = RunStatus.Success(byteArrayOf(9))
            },
            object : DownloadImageUseCaseContract {
                override suspend fun invoke(url: String) = RunStatus.Success(byteArrayOf(9))
            }
        )

    private fun item(id: Long, categoryId: Long, rating: Double? = null) =
        Sweets(id = id, name = "$id", shopName = "店", categoryId = categoryId, rating = rating)

    @Test
    fun 評価順では評価なしを最後にし同じ評価は新しい順にする() = runTest {
        list.value =
            RunStatus.Success(listOf(item(5, 2), item(4, 2, 3.0), item(3, 2, 4.5), item(2, 2, 3.0), item(1, 2)))
        val viewModel = listViewModel()
        advanceUntilIdle()
        assertEquals(listOf(5L, 4, 3, 2, 1), viewModel.state.value.data?.sweets?.map { it.id })

        viewModel.selectSort(SweetsSort.RATING)
        advanceUntilIdle()
        assertEquals(listOf(3L, 4, 2, 5, 1), viewModel.state.value.data?.sweets?.map { it.id })
    }

    @Test
    fun 種類で絞り込みその種類がなくなったらすべてに戻す() = runTest {
        list.value = RunStatus.Success(listOf(item(3, 2), item(2, 1), item(1, 2)))
        val viewModel = listViewModel()
        viewModel.selectCategory(1)
        advanceUntilIdle()
        val state = viewModel.state.value.data!!
        assertEquals(listOf(2L), state.sweets.map { it.id })
        assertEquals(listOf("ケーキ", "その他"), state.categories.map { it.name })

        list.value = RunStatus.Success(listOf(item(3, 2), item(1, 2)))
        advanceUntilIdle()
        assertNull(viewModel.state.value.data?.selectedCategoryId)
        assertEquals(2, viewModel.state.value.data?.sweets?.size)
    }

    @Test
    fun 一覧を読み込めなければ理由を出す() = runTest {
        list.value = RunStatus.Error("失敗")
        val viewModel = listViewModel()
        advanceUntilIdle()
        assertEquals("失敗", viewModel.state.value.message)
    }

    @Test
    fun お気に入りの変更に失敗したら知らせる() = runTest {
        favoriteResult = RunStatus.Error("失敗")
        val viewModel = listViewModel()
        viewModel.setFavorite(1, true)
        advanceUntilIdle()
        assertEquals("失敗", viewModel.favoriteStatus.value.message)
        viewModel.clearFavoriteError()
        assertIs<RunStatus.Idle<Unit>>(viewModel.favoriteStatus.value)
    }

    @Test
    fun 編集では今の内容を読み込みそのまま保存できる() = runTest {
        val viewModel = editViewModel(5)
        advanceUntilIdle()
        assertEquals("680", viewModel.form.value.price)
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()
        assertEquals(sweets.copy(imagePath = null) to ImageChange.Keep, saved.single())
    }

    @Test
    fun 新規登録は種類をその他にし空の値段は値段なしにする() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(name = " プリン ", shopName = " 新しい店 ") }
        viewModel.save()
        advanceUntilIdle()
        assertEquals(Sweets(name = "プリン", shopName = "新しい店"), saved.single().first)
        assertEquals(3, viewModel.categories.value.size)
        assertEquals("店", viewModel.shops.value.single().name)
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
    fun 未登録の店名のときだけお店も登録すると知らせる() {
        val shops = listOf(Shop(id = 7, name = "店"))
        assertTrue(SweetsForm(shopName = "別の店").registersShop(shops))
        assertFalse(SweetsForm(shopName = " 店 ").registersShop(shops))
        assertFalse(SweetsForm(shopName = " ").registersShop(shops))
        assertFalse(SweetsForm(shopName = "削除した店", savedShopName = "削除した店").registersShop(shops))
    }

    @Test
    fun 名前と店名がそろうまで保存できない() {
        assertFalse(SweetsForm(name = "タルト").canSave)
        assertFalse(SweetsForm(shopName = "店").canSave)
        assertTrue(SweetsForm(name = "タルト", shopName = "店").canSave)
    }

    @Test
    fun 詳細でお気に入りの失敗を知らせ削除後は見つからない表示にしない() = runTest {
        val viewModel =
            SweetsDetailViewModel(
                5,
                observeSweets,
                object : DeleteSweetsUseCaseContract {
                    override suspend fun invoke(sweetsId: Long): RunStatus<Unit> {
                        source.value = RunStatus.Error("スイーツが見つかりません")
                        return RunStatus.Success(Unit)
                    }
                },
                setFavorite
            )
        favoriteResult = RunStatus.Error("失敗")
        viewModel.setFavorite(true)
        advanceUntilIdle()
        assertEquals("失敗", viewModel.favoriteStatus.value.message)
        viewModel.clearErrors()
        assertIs<RunStatus.Idle<Unit>>(viewModel.favoriteStatus.value)

        viewModel.delete()
        advanceUntilIdle()
        assertIs<RunStatus.Success<Unit>>(viewModel.deleteStatus.value)
        assertEquals("タルト", viewModel.sweets.value.data?.name)
    }
}
