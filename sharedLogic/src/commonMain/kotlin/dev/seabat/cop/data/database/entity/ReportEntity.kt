package dev.seabat.cop.data.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * スイーツを食べたレポート
 *
 * @property dateTime 食べた日時（`2026-12-29T14:05` の形）。文字の順がそのまま日時の順になる
 * @property shopId お店の ID。お店を削除すると null になる
 * @property shopName 保存したときの店名。お店につながっている間は、お店の最新の名前を優先する
 * @property sweetsId スイーツの ID。スイーツを削除すると null になる
 * @property sweetsName 保存したときのスイーツ名。スイーツにつながっている間は、スイーツの最新の名前を優先する
 * @property imageFileName 画像のファイル名。絶対パスは保存しない（理由は [ShopEntity] と同じ）
 */
@Entity(
    tableName = "reports",
    indices = [Index("shopId"), Index("sweetsId"), Index("dateTime")]
)
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTime: String,
    val shopId: Long?,
    val shopName: String,
    val sweetsId: Long?,
    val sweetsName: String,
    val rating: Int,
    val comment: String,
    val imageFileName: String?
)

/**
 * レポートと、つながっているお店・スイーツの今の内容
 *
 * @property currentShopName お店につながっていなければ null
 * @property currentSweetsName スイーツにつながっていなければ null
 */
data class ReportWithNames(
    @Embedded val report: ReportEntity,
    val currentShopName: String?,
    val currentSweetsName: String?,
    val sweetsImageFileName: String?
)
