package dev.seabat.cop.data.repository

import dev.seabat.cop.data.database.dao.CategoryDao
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepository(
    private val categoryDao: CategoryDao
) : CategoryRepositoryContract {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { categories -> categories.map { it.toDomainModel() } }

    override suspend fun findByName(name: String): Category? = categoryDao.findByName(name)?.toDomainModel()

    override suspend fun save(category: Category) {
        val entity = CategoryEntity(id = category.id, name = category.name)
        if (category.id == 0L) {
            categoryDao.insert(entity)
        } else {
            check(categoryDao.update(entity) == 1) { "更新する種類がありません" }
        }
    }

    override suspend fun delete(id: Long) {
        categoryDao.delete(id)
    }

    private fun CategoryEntity.toDomainModel() = Category(id = id, name = name)
}
