package dev.seabat.cop.data.repository

interface ImageRepositoryContract {
    /** URL から画像をダウンロードする */
    suspend fun download(url: String): ByteArray

    /** 保存用に形式と大きさをそろえる。画像として読めなければ null */
    suspend fun convert(imageBytes: ByteArray): ByteArray?

    /**
     * 画像を端末内に保存する
     *
     * @return ファイル名（保存のたびに新しい名前になる）
     */
    suspend fun save(imageBytes: ByteArray): String

    suspend fun delete(fileName: String)
}
