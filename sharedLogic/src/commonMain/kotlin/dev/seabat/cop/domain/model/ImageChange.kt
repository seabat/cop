package dev.seabat.cop.domain.model

/** 記録を保存するときの、画像の扱い */
sealed interface ImageChange {
    /** 今の画像のまま変えない */
    data object Keep : ImageChange

    /** 画像を外す */
    data object Remove : ImageChange

    /** 新しい画像に差し替える */
    class Replace(
        val imageBytes: ByteArray
    ) : ImageChange
}
