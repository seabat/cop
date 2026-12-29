package dev.seabat.cop.ui.screens.reservation.edit

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.components.ShopAndSweets
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** 予約の登録画面の入力内容 */
@Serializable
data class ReservationForm(
    val dateTime: LocalDateTime,
    val names: ShopAndSweets = ShopAndSweets(),
    val phoneNumber: String = "",
    val url: String = ""
) {
    val canSave: Boolean get() = names.isFilled

    /**
     * お店とスイーツを変える。選んだお店が変わったら、電話番号もそのお店のものにする
     *
     * 手で入れた電話番号は変えない。前のお店の番号が残ると別のお店にかけてしまうため、前のお店のものなら入れ替える
     */
    fun withNames(names: ShopAndSweets, shops: List<Shop>): ReservationForm {
        val isTypedPhone = phoneNumber.isNotBlank() && phoneNumber != shops.phoneNumberOf(this.names.shopId)
        if (names.shopId == this.names.shopId || isTypedPhone) return copy(names = names)
        return copy(names = names, phoneNumber = shops.phoneNumberOf(names.shopId))
    }

    private fun List<Shop>.phoneNumberOf(shopId: Long?): String =
        if (shopId == null) "" else find { it.id == shopId }?.phoneNumber.orEmpty()

    /** [canSave] が true のときだけ呼ぶ */
    fun toReservation(id: Long) =
        Reservation(
            id = id,
            dateTime = dateTime,
            shopId = names.shopId,
            shopName = names.shopName.trim(),
            sweetsId = names.sweetsId,
            sweetsName = names.sweetsName.trim(),
            phoneNumber = phoneNumber.trim(),
            url = url.trim()
        )

    companion object {
        fun from(reservation: Reservation) =
            ReservationForm(
                dateTime = reservation.dateTime,
                names =
                    ShopAndSweets(
                        reservation.shopId,
                        reservation.shopName,
                        reservation.sweetsId,
                        reservation.sweetsName
                    ),
                phoneNumber = reservation.phoneNumber,
                url = reservation.url
            )
    }
}
