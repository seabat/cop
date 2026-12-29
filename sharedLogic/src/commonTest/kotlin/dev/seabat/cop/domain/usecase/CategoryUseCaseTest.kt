package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.CategoryRepository
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.fake.FakeCategoryDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CategoryUseCaseTest {
    private val dao = FakeCategoryDao()
    private val repository = CategoryRepository(dao)
    private val save = SaveCategoryUseCase(repository)
    private val delete = DeleteCategoryUseCase(repository)

    private suspend fun names() = ObserveCategoriesUseCase(repository)().first().data?.map { it.name }

    @Test
    fun 前後の空白を除いて追加し名前を変えられる() = runTest {
        assertIs<RunStatus.Success<Unit>>(save(Category(name = " 大福 ")))
        assertEquals(listOf("その他", "ケーキ", "大福"), names())

        assertIs<RunStatus.Success<Unit>>(save(Category(id = 3, name = "どら焼き")))
        assertIs<RunStatus.Success<Unit>>(save(Category(id = 3, name = "どら焼き")))
        assertEquals(listOf("その他", "ケーキ", "どら焼き"), names())
    }

    @Test
    fun 空の名前と同じ名前は断る() = runTest {
        assertIs<RunStatus.Error<Unit>>(save(Category(name = " ")))
        assertEquals("同じ名前の種類があります", save(Category(name = "ケーキ")).message)
        assertEquals(2, dao.categories.value.size)
    }

    @Test
    fun 削除するとスイーツをその他に移す() = runTest {
        assertIs<RunStatus.Success<Unit>>(delete(2))
        assertEquals(listOf(2L), dao.movedCategoryIds)
        assertEquals(listOf("その他"), names())
    }

    @Test
    fun その他は変更も削除もできない() = runTest {
        assertIs<RunStatus.Error<Unit>>(save(Category(id = Category.OTHER_ID, name = "別の名前")))
        assertIs<RunStatus.Error<Unit>>(delete(Category.OTHER_ID))
        assertEquals(listOf("その他", "ケーキ"), names())
    }
}
