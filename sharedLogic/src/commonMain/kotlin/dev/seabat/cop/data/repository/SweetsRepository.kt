package dev.seabat.cop.data.repository

import dev.seabat.cop.data.database.dao.SweetsDao
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import dev.seabat.cop.data.database.entity.SweetsWithNames
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.domain.model.Sweets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SweetsRepository(
    private val sweetsDao: SweetsDao,
    private val imageStorageDataSource: ImageStorageDataSourceContract
) : SweetsRepositoryContract {
    override fun observeSweetsList(): Flow<List<Sweets>> =
        sweetsDao.observeAll().map { list -> list.map { it.toDomainModel() } }

    override fun observeSweets(id: Long): Flow<Sweets?> = sweetsDao.observeById(id).map { it?.toDomainModel() }

    override suspend fun findImageFileName(id: Long): String? = sweetsDao.findById(id)?.imageFileName

    override suspend fun save(sweets: Sweets, imageFileName: String?, shouldRegisterShop: Boolean): Long {
        // お気に入りは登録画面で変えないため、今の値を引き継ぐ
        val isFavorite = sweetsDao.findById(sweets.id)?.isFavorite ?: false
        val entity = sweets.toEntity(imageFileName, isFavorite)
        return if (shouldRegisterShop) {
            sweetsDao.saveWithNewShop(entity, newShop(sweets.shopName))
        } else {
            sweetsDao.save(entity)
        }
    }

    override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        sweetsDao.updateFavorite(id, isFavorite)
    }

    override suspend fun delete(id: Long) {
        sweetsDao.delete(id)
    }

    override suspend fun findByName(name: String, shopId: Long?, shopName: String): Sweets? =
        sweetsDao.findByName(name, shopId, shopName)?.let { sweetsDao.observeById(it.id).first()?.toDomainModel() }

    private fun newShop(name: String) =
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

    private fun SweetsWithNames.toDomainModel() =
        Sweets(
            id = sweets.id,
            name = sweets.name,
            shopId = sweets.shopId,
            shopName = currentShopName ?: sweets.shopName,
            url = sweets.url,
            imageUrl = sweets.imageUrl,
            imagePath = sweets.imageFileName?.let { imageStorageDataSource.pathOf(it) },
            memo = sweets.memo,
            price = sweets.price,
            size = sweets.size,
            categoryId = sweets.categoryId,
            categoryName = categoryName.orEmpty(),
            isFavorite = sweets.isFavorite,
            rating = averageRating
        )

    private fun Sweets.toEntity(imageFileName: String?, isFavorite: Boolean) =
        SweetsEntity(
            id = id,
            name = name,
            shopId = shopId,
            shopName = shopName,
            url = url,
            imageUrl = imageUrl,
            imageFileName = imageFileName,
            memo = memo,
            price = price,
            size = size,
            categoryId = categoryId,
            isFavorite = isFavorite
        )
}
