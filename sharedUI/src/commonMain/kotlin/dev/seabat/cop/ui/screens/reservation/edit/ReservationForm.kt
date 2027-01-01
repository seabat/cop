package dev.seabat.cop.ui.screens.reservation.edit

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.ShopAndSweets
import dev.seabat.cop.ui.util.toOpenableUrl
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** 予約画面を撮るために開くページ */
sealed interface ReservationCapturePage {
    /** @property url `https://` で始まる URL */
    data class Available(
        val url: String
    ) : ReservationCapturePage

    /** 予約にもスイーツにも URL がない */
    data object NoUrl : ReservationCapturePage

    /** `https://` のページとして開けない URL */
    data object NotHttps : ReservationCapturePage
}

/**
 * 予約の登録画面の入力内容
 *
 * @property capturedUrl 撮影で [url] に入れた、撮ったページの URL。[url] と違えば、その後に手で直されている
 */
@Serializable
data class ReservationForm(
    val dateTime: LocalDateTime,
    val names: ShopAndSweets = ShopAndSweets(),
    val phoneNumber: String = "",
    val url: String = "",
    val capturedUrl: String? = null
) {
    val canSave: Boolean get() = names.isFilled

    /**
     * お店とスイーツを変える。選んだお店が変わったら電話番号を、選んだスイーツが変わったら URL を、選んだもののものにする
     *
     * 手で入れた電話番号と URL は変えない。前のお店の番号が残ると別のお店にかけてしまうため、前に選んだもののものなら入れ替える。
     * 撮影で入った URL は、登録済みのスイーツを選ぶまで残し、選んだらそのスイーツの URL に替える
     */
    fun withNames(names: ShopAndSweets, shops: List<Shop>, sweets: List<Sweets>): ReservationForm {
        val isTypedPhone = phoneNumber.isNotBlank() && phoneNumber != shops.phoneNumberOf(this.names.shopId)
        val isCapturedUrl = url == capturedUrl
        val isTypedUrl = url.isNotBlank() && url != sweets.urlOf(this.names.sweetsId) && !isCapturedUrl
        val isSweetsSelected = names.sweetsId != null && names.sweetsId != this.names.sweetsId
        val isUrlKept =
            names.sweetsId == this.names.sweetsId || isTypedUrl || (isCapturedUrl && !isSweetsSelected)
        return copy(
            names = names,
            phoneNumber =
                if (names.shopId == this.names.shopId || isTypedPhone) phoneNumber else shops.phoneNumberOf(names.shopId),
            url = if (isUrlKept) url else sweets.urlOf(names.sweetsId),
            // 覚えたままだと、後で同じ URL を手で入れたときに、撮影で入ったものと取り違える
            capturedUrl = if (isSweetsSelected) null else capturedUrl
        )
    }

    /** 撮ったページの URL を入れる。URL を取得できなかったときは変えない */
    fun withCapturedUrl(pageUrl: String?): ReservationForm =
        if (pageUrl.isNullOrBlank()) this else copy(url = pageUrl, capturedUrl = pageUrl)

    private fun List<Shop>.phoneNumberOf(shopId: Long?): String =
        if (shopId == null) "" else find { it.id == shopId }?.phoneNumber.orEmpty()

    private fun List<Sweets>.urlOf(sweetsId: Long?): String =
        if (sweetsId == null) "" else find { it.id == sweetsId }?.url.orEmpty()

    /**
     * 撮影のために開くページ
     *
     * URL の欄が空なら、つながっているスイーツの URL を使う。スイーツの URL を後から登録した予約でも撮れるようにするため
     */
    fun capturePage(sweets: List<Sweets>): ReservationCapturePage {
        val input = url.ifBlank { sweets.urlOf(names.sweetsId) }
        if (input.isBlank()) return ReservationCapturePage.NoUrl
        val pageUrl = toOpenableUrl(input)
        // Android も iOS も、暗号化されない http の通信を既定で禁止している
        val isHttps = pageUrl != null && pageUrl.startsWith(HTTPS, ignoreCase = true) && pageUrl.length > HTTPS.length
        return if (isHttps) ReservationCapturePage.Available(pageUrl) else ReservationCapturePage.NotHttps
    }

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
        private const val HTTPS = "https://"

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
