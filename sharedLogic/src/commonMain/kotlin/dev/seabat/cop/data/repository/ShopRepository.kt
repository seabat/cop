package dev.seabat.cop.data.repository

import dev.seabat.cop.data.database.dao.ShopDao
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.domain.model.Shop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShopRepository(
    private val shopDao: ShopDao,
    private val imageStorageDataSource: ImageStorageDataSourceContract
) : ShopRepositoryContract {
    override fun observeShops(): Flow<List<Shop>> = shopDao.observeAll().map { shops -> shops.map { it.toDomainModel() } }

    override fun observeShop(id: Long): Flow<Shop?> = shopDao.observeById(id).map { it?.toDomainModel() }

    override suspend fun findImageFileName(id: Long): String? = shopDao.findById(id)?.imageFileName

    override suspend fun findByName(name: String): Shop? = shopDao.findByName(name)?.toDomainModel()

    override suspend fun save(shop: Shop, imageFileName: String?): Long {
        val entity = shop.toEntity(imageFileName)
        if (shop.id == 0L) return shopDao.insert(entity)
        check(shopDao.update(entity) == 1) { "更新するお店がありません" }
        return shop.id
    }

    override suspend fun delete(id: Long) {
        shopDao.delete(id)
    }

    private fun ShopEntity.toDomainModel() =
        Shop(
            id = id,
            name = name,
            area = area,
            phoneNumber = phoneNumber,
            url = url,
            mapUrl = mapUrl,
            imageUrl = imageUrl,
            imagePath = imageFileName?.let { imageStorageDataSource.pathOf(it) },
            rating = rating,
            memo = memo
        )

    private fun Shop.toEntity(imageFileName: String?) =
        ShopEntity(
            id = id,
            name = name,
            area = area,
            phoneNumber = phoneNumber,
            url = url,
            mapUrl = mapUrl,
            imageUrl = imageUrl,
            imageFileName = imageFileName,
            rating = rating,
            memo = memo
        )
}
