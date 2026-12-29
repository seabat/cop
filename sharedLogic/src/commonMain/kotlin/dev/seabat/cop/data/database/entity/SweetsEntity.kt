package dev.seabat.cop.data.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * スイーツ
 *
 * @property shopId お店の ID。お店を削除すると null になる
 * @property shopName 保存したときの店名。お店につながっている間は、お店の最新の名前を優先する
 * @property imageFileName 画像のファイル名。絶対パスは保存しない（理由は [ShopEntity] と同じ）
 */
@Entity(
    tableName = "sweets",
    indices = [Index("shopId"), Index("categoryId")]
)
data class SweetsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val shopId: Long?,
    val shopName: String,
    val url: String,
    val imageUrl: String,
    val imageFileName: String?,
    val memo: String,
    val price: Int?,
    val size: String,
    val categoryId: Long,
    val isFavorite: Boolean
)

/**
 * スイーツと、つながっているお店・種類の今の名前
 *
 * @property currentShopName お店につながっていなければ null
 * @property averageRating レポートの評価の平均。レポートがなければ null
 */
data class SweetsWithNames(
    @Embedded val sweets: SweetsEntity,
    val currentShopName: String?,
    val categoryName: String?,
    val averageRating: Double?
)
