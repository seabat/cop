package dev.seabat.cop.ui.util

/**
 * 入力された URL を、ブラウザーで開ける形にする
 *
 * @return `https://` がなければ補った URL。http / https 以外の形式は開かないため null
 */
fun toOpenableUrl(input: String): String? {
    val url = input.trim()
    return when {
        url.isEmpty() || url.any { it.isWhitespace() } -> null
        url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true) -> url
        "://" in url -> null
        else -> "https://$url"
    }
}

/** 電話番号を、電話アプリで開ける形にする。数字がなければ null */
fun toTelUri(phoneNumber: String): String? {
    val number = phoneNumber.filter { it in '0'..'9' || it == '+' }
    return if (number.any { it.isDigit() }) "tel:$number" else null
}
