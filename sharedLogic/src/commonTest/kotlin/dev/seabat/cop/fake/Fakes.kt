package dev.seabat.cop.fake

import dev.seabat.cop.data.database.dao.ShopDao
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.data.repository.ImageRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeShopDao : ShopDao {
    val shops = MutableStateFlow<List<ShopEntity>>(emptyList())
    var isBroken = false

    override suspend fun insert(shop: ShopEntity): Long {
        check(!isBroken) { "書き込みに失敗" }
        val id = (shops.value.maxOfOrNull { it.id } ?: 0) + 1
        shops.value += shop.copy(id = id)
        return id
    }

    override suspend fun update(shop: ShopEntity): Int {
        check(!isBroken) { "書き込みに失敗" }
        val count = shops.value.count { it.id == shop.id }
        shops.value = shops.value.map { if (it.id == shop.id) shop else it }
        return count
    }

    override suspend fun deleteById(id: Long) {
        check(!isBroken) { "書き込みに失敗" }
        shops.value = shops.value.filterNot { it.id == id }
    }

    override suspend fun findById(id: Long) = shops.value.find { it.id == id }

    override fun observeById(id: Long): Flow<ShopEntity?> = shops.map { list -> list.find { it.id == id } }

    override fun observeAll(): Flow<List<ShopEntity>> = shops
}

class FakeImageStorageDataSource : ImageStorageDataSourceContract {
    val files = mutableMapOf<String, ByteArray>()

    override suspend fun write(fileName: String, imageBytes: ByteArray) {
        files[fileName] = imageBytes
    }

    override suspend fun delete(fileName: String) {
        files.remove(fileName)
    }

    override fun pathOf(fileName: String) = "/images/$fileName"
}

class FakeImageRepository : ImageRepositoryContract {
    val savedNames = mutableListOf<String>()
    var isDeleteBroken = false
    var download: () -> ByteArray = { byteArrayOf(1) }
    var converted: ByteArray? = byteArrayOf(2)
    private var count = 0

    override suspend fun download(url: String) = download.invoke()

    override suspend fun convert(imageBytes: ByteArray) = converted

    override suspend fun save(imageBytes: ByteArray): String = "image${++count}.jpg".also { savedNames += it }

    override suspend fun delete(fileName: String) {
        check(!isDeleteBroken) { "削除に失敗" }
        savedNames -= fileName
    }
}
