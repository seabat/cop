package dev.seabat.cop.data.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * スイーツの予約
 *
 * @property dateTime 受け取る日時。形は [ReportEntity.dateTime] と同じ
 * @property shopId お店の ID。お店を削除すると null になる
 * @property shopName 保存したときの店名。お店につながっている間は、お店の最新の名前を優先する
 * @property sweetsId スイーツの ID。スイーツを削除すると null になる
 * @property sweetsName 保存したときのスイーツ名。スイーツにつながっている間は、スイーツの最新の名前を優先する
 * @property imageFileName 予約画面を撮った画像のファイル名。絶対パスは保存しない（理由は [ShopEntity] と同じ）
 */
@Entity(
    tableName = "reservations",
    indices = [Index("shopId"), Index("sweetsId"), Index("dateTime")]
)
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTime: String,
    val shopId: Long?,
    val shopName: String,
    val sweetsId: Long?,
    val sweetsName: String,
    val phoneNumber: String,
    val url: String,
    val imageFileName: String?
)

/**
 * 予約と、つながっているお店・スイーツの今の名前
 *
 * @property currentShopName お店につながっていなければ null
 * @property currentSweetsName スイーツにつながっていなければ null
 */
data class ReservationWithNames(
    @Embedded val reservation: ReservationEntity,
    val currentShopName: String?,
    val currentSweetsName: String?
)
