package dev.seabat.cop.fake

import dev.seabat.cop.data.database.dao.CategoryDao
import dev.seabat.cop.data.database.dao.ReportDao
import dev.seabat.cop.data.database.dao.ReservationDao
import dev.seabat.cop.data.database.dao.ShopDao
import dev.seabat.cop.data.database.dao.SweetsDao
import dev.seabat.cop.data.database.entity.CategoryEntity
import dev.seabat.cop.data.database.entity.ReportEntity
import dev.seabat.cop.data.database.entity.ReportWithNames
import dev.seabat.cop.data.database.entity.ReservationEntity
import dev.seabat.cop.data.database.entity.ReservationWithNames
import dev.seabat.cop.data.database.entity.ShopEntity
import dev.seabat.cop.data.database.entity.SweetsEntity
import dev.seabat.cop.data.database.entity.SweetsWithNames
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.data.repository.ImageRepositoryContract
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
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

    val detachedShopIds = mutableListOf<Long>()

    override suspend fun detachSweets(shopId: Long) {
        detachedShopIds += shopId
    }

    override suspend fun detachReports(shopId: Long) = Unit

    override suspend fun detachReservations(shopId: Long) = Unit

    override suspend fun findByName(name: String) = shops.value.find { it.name == name }

    override suspend fun findById(id: Long) = shops.value.find { it.id == id }

    override fun observeById(id: Long): Flow<ShopEntity?> = shops.map { list -> list.find { it.id == id } }

    override fun observeAll(): Flow<List<ShopEntity>> = shops
}

class FakeSweetsDao(
    private val shopDao: FakeShopDao
) : SweetsDao {
    val sweets = MutableStateFlow<List<SweetsEntity>>(emptyList())
    var isBroken = false

    override suspend fun insert(sweets: SweetsEntity): Long {
        check(!isBroken) { "書き込みに失敗" }
        val id = (this.sweets.value.maxOfOrNull { it.id } ?: 0) + 1
        this.sweets.value += sweets.copy(id = id)
        return id
    }

    override suspend fun update(sweets: SweetsEntity): Int {
        check(!isBroken) { "書き込みに失敗" }
        val count = this.sweets.value.count { it.id == sweets.id }
        this.sweets.value = this.sweets.value.map { if (it.id == sweets.id) sweets else it }
        return count
    }

    override suspend fun insertShop(shop: ShopEntity) = shopDao.insert(shop)

    override suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
        check(!isBroken) { "書き込みに失敗" }
        sweets.value = sweets.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
    }

    override suspend fun deleteById(id: Long) {
        sweets.value = sweets.value.filterNot { it.id == id }
    }

    override suspend fun detachReports(sweetsId: Long) = Unit

    override suspend fun detachReservations(sweetsId: Long) = Unit

    override suspend fun findByName(name: String, shopId: Long?, shopName: String) =
        sweets.value.find { it.name == name && it.shopId == shopId && (shopId != null || it.shopName == shopName) }

    override suspend fun findById(id: Long) = sweets.value.find { it.id == id }

    override fun observeById(id: Long): Flow<SweetsWithNames?> = observeAll().map { list -> list.find { it.sweets.id == id } }

    override fun observeAll(): Flow<List<SweetsWithNames>> =
        combine(sweets, shopDao.shops) { list, shops ->
            list.sortedByDescending { it.id }.map { item ->
                SweetsWithNames(item, shops.find { it.id == item.shopId }?.name, "ケーキ", null)
            }
        }
}

class FakeReportDao(
    private val shopDao: FakeShopDao,
    private val sweetsDao: FakeSweetsDao,
    private val reservationDao: FakeReservationDao = FakeReservationDao(shopDao, sweetsDao)
) : ReportDao {
    val reports = MutableStateFlow<List<ReportEntity>>(emptyList())
    var isBroken = false

    override suspend fun insert(report: ReportEntity): Long {
        check(!isBroken) { "書き込みに失敗" }
        val id = (reports.value.maxOfOrNull { it.id } ?: 0) + 1
        reports.value += report.copy(id = id)
        return id
    }

    override suspend fun update(report: ReportEntity): Int {
        check(!isBroken) { "書き込みに失敗" }
        val count = reports.value.count { it.id == report.id }
        reports.value = reports.value.map { if (it.id == report.id) report else it }
        return count
    }

    override suspend fun deleteById(id: Long) {
        reports.value = reports.value.filterNot { it.id == id }
    }

    override suspend fun deleteReservation(reservationId: Long) = reservationDao.deleteById(reservationId)

    override suspend fun findById(id: Long) = reports.value.find { it.id == id }

    override fun observeById(id: Long): Flow<ReportWithNames?> = observeAll().map { list -> list.find { it.report.id == id } }

    override fun observeAll(): Flow<List<ReportWithNames>> =
        combine(reports, shopDao.shops, sweetsDao.sweets) { list, shops, sweets ->
            list.sortedWith(compareByDescending<ReportEntity> { it.dateTime }.thenByDescending { it.id }).map { item ->
                val linked = sweets.find { it.id == item.sweetsId }
                ReportWithNames(item, shops.find { it.id == item.shopId }?.name, linked?.name, linked?.imageFileName)
            }
        }
}

class FakeReservationDao(
    private val shopDao: FakeShopDao,
    private val sweetsDao: FakeSweetsDao
) : ReservationDao {
    val reservations = MutableStateFlow<List<ReservationEntity>>(emptyList())
    var isBroken = false

    override suspend fun insert(reservation: ReservationEntity): Long {
        check(!isBroken) { "書き込みに失敗" }
        val id = (reservations.value.maxOfOrNull { it.id } ?: 0) + 1
        reservations.value += reservation.copy(id = id)
        return id
    }

    override suspend fun update(reservation: ReservationEntity): Int {
        check(!isBroken) { "書き込みに失敗" }
        val count = reservations.value.count { it.id == reservation.id }
        reservations.value = reservations.value.map { if (it.id == reservation.id) reservation else it }
        return count
    }

    override suspend fun deleteById(id: Long) {
        check(!isBroken) { "書き込みに失敗" }
        reservations.value = reservations.value.filterNot { it.id == id }
    }

    override suspend fun findById(id: Long) = reservations.value.find { it.id == id }

    override fun observeById(id: Long): Flow<ReservationWithNames?> =
        observeAll().map { list -> list.find { it.reservation.id == id } }

    override fun observeAll(): Flow<List<ReservationWithNames>> =
        combine(reservations, shopDao.shops, sweetsDao.sweets) { list, shops, sweets ->
            list.sortedWith(compareBy({ it.dateTime }, { it.id })).map { item ->
                ReservationWithNames(
                    item,
                    shops.find { it.id == item.shopId }?.name,
                    sweets.find { it.id == item.sweetsId }?.name
                )
            }
        }
}

class FakeCategoryDao : CategoryDao {
    val categories = MutableStateFlow(listOf(CategoryEntity(1, "その他"), CategoryEntity(2, "ケーキ")))
    val movedCategoryIds = mutableListOf<Long>()

    override suspend fun insert(category: CategoryEntity): Long {
        val id = categories.value.maxOf { it.id } + 1
        categories.value += category.copy(id = id)
        return id
    }

    override suspend fun update(category: CategoryEntity): Int {
        val count = categories.value.count { it.id == category.id }
        categories.value = categories.value.map { if (it.id == category.id) category else it }
        return count
    }

    override suspend fun moveSweetsToOther(categoryId: Long) {
        movedCategoryIds += categoryId
    }

    override suspend fun deleteById(id: Long) {
        categories.value = categories.value.filterNot { it.id == id }
    }

    override suspend fun findByName(name: String) = categories.value.find { it.name == name }

    override fun observeAll(): Flow<List<CategoryEntity>> = categories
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
    var isSaveBroken = false
    var isDeleteBroken = false
    var download: () -> ByteArray = { byteArrayOf(1) }
    var converted: ByteArray? = byteArrayOf(2)
    private var count = 0

    override suspend fun download(url: String) = download.invoke()

    override suspend fun convert(imageBytes: ByteArray) = converted

    override suspend fun save(imageBytes: ByteArray): String {
        check(!isSaveBroken) { "画像の書き込みに失敗" }
        return "image${++count}.jpg".also { savedNames += it }
    }

    override suspend fun delete(fileName: String) {
        check(!isDeleteBroken) { "削除に失敗" }
        savedNames -= fileName
    }
}
