package dev.seabat.cop.ui.screens.report.edit

import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/**
 * レポートの登録画面の入力内容
 *
 * @property shopId 候補から選んだお店。店名を手で変えたら null に戻す
 * @property sweetsId 候補から選んだスイーツ。スイーツ名かお店を変えたら null に戻す
 * @property rating 未入力なら null
 */
@Serializable
data class ReportForm(
    val dateTime: LocalDateTime,
    val shopId: Long? = null,
    val shopName: String = "",
    val sweetsId: Long? = null,
    val sweetsName: String = "",
    val rating: Int? = null,
    val comment: String = ""
) {
    val canSave: Boolean get() = shopName.isNotBlank() && sweetsName.isNotBlank() && rating != null

    // お店が変わると、同じ名前でも別のスイーツになるため、スイーツの選択も外す
    fun withShopName(text: String) = copy(shopId = null, shopName = text, sweetsId = null)

    fun withShop(shop: Shop) = copy(shopId = shop.id, shopName = shop.name, sweetsId = null)

    fun withSweetsName(text: String) = copy(sweetsId = null, sweetsName = text)

    /** スイーツを選ぶ。お店も、そのスイーツのお店にする */
    fun withSweets(sweets: Sweets) =
        copy(
            sweetsId = sweets.id,
            sweetsName = sweets.name,
            shopId = sweets.shopId,
            shopName = sweets.shopName
        )

    /** スイーツ名の候補。店名を入れていれば、そのお店のスイーツだけにする */
    fun sweetsCandidates(sweets: List<Sweets>): List<Sweets> {
        if (sweetsId != null) return emptyList()
        return sweets.filter { isSameShop(it) && it.name.contains(sweetsName.trim(), ignoreCase = true) }
    }

    /** 保存しても、登録済みのスイーツにつながらないか */
    fun isUnregisteredSweets(sweets: List<Sweets>): Boolean =
        sweetsId == null &&
            sweetsName.isNotBlank() &&
            shopName.isNotBlank() &&
            sweets.none { it.name == sweetsName.trim() && isExactShop(it) }

    private fun isSameShop(sweets: Sweets): Boolean =
        if (shopId != null) sweets.shopId == shopId else sweets.shopName.contains(shopName.trim(), ignoreCase = true)

    private fun isExactShop(sweets: Sweets): Boolean =
        if (shopId != null) sweets.shopId == shopId else sweets.shopName == shopName.trim()

    /** [canSave] が true のときだけ呼ぶ */
    fun toReport(id: Long) =
        Report(
            id = id,
            dateTime = dateTime,
            shopId = shopId,
            shopName = shopName.trim(),
            sweetsId = sweetsId,
            sweetsName = sweetsName.trim(),
            rating = requireNotNull(rating),
            comment = comment.trim()
        )

    companion object {
        fun from(report: Report) =
            ReportForm(
                dateTime = report.dateTime,
                shopId = report.shopId,
                shopName = report.shopName,
                sweetsId = report.sweetsId,
                sweetsName = report.sweetsName,
                rating = report.rating,
                comment = report.comment
            )
    }
}
