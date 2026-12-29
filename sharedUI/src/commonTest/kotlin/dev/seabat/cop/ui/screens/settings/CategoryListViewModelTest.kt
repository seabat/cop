package dev.seabat.cop.ui.screens.settings

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.DeleteCategoryUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.SaveCategoryUseCaseContract
import dev.seabat.cop.ui.screens.settings.category.CategoryListViewModel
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryListViewModelTest {
    private val saved = mutableListOf<Category>()
    private val deleted = mutableListOf<Long>()
    private var result: RunStatus<Unit> = RunStatus.Success(Unit)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() =
        CategoryListViewModel(
            object : ObserveCategoriesUseCaseContract {
                override fun invoke() =
                    MutableStateFlow<RunStatus<List<Category>>>(RunStatus.Success(listOf(Category(2, "ケーキ"))))
            },
            object : SaveCategoryUseCaseContract {
                override suspend fun invoke(category: Category): RunStatus<Unit> {
                    saved += category
                    return result
                }
            },
            object : DeleteCategoryUseCaseContract {
                override suspend fun invoke(categoryId: Long): RunStatus<Unit> {
                    deleted += categoryId
                    return result
                }
            }
        )

    @Test
    fun 一覧を読み込み連打しても一度だけ保存する() = runTest {
        val viewModel = viewModel()
        viewModel.save(Category(name = "大福"))
        viewModel.save(Category(name = "大福"))
        advanceUntilIdle()

        assertEquals("ケーキ", viewModel.categories.value.data?.single()?.name)
        assertEquals("大福", saved.single().name)
        assertIs<RunStatus.Success<Unit>>(viewModel.saveStatus.value)
    }

    @Test
    fun 失敗を知らせた後にやり直せる() = runTest {
        val viewModel = viewModel()
        result = RunStatus.Error("失敗")
        viewModel.save(Category(name = "大福"))
        viewModel.delete(2)
        advanceUntilIdle()
        assertEquals("失敗", viewModel.saveStatus.value.message)
        assertEquals("失敗", viewModel.deleteStatus.value.message)

        viewModel.clearStatus()
        assertIs<RunStatus.Idle<Unit>>(viewModel.saveStatus.value)
        viewModel.delete(2)
        advanceUntilIdle()
        assertEquals(listOf(2L, 2L), deleted)
    }
}
