package dev.seabat.cop.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * お店
 *
 * @property imageFileName 画像のファイル名。iOS はアプリの更新でフォルダのパスが変わるため、絶対パスは保存しない
 * @property rating 評価（1〜5）。未評価なら null
 */
@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val area: String,
    val phoneNumber: String,
    val url: String,
    val mapUrl: String,
    val imageUrl: String,
    val imageFileName: String?,
    val rating: Int?,
    val memo: String
)
