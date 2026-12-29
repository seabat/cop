package dev.seabat.cop.data.datasource

/** アプリ内のプライベート領域に画像ファイルを置く */
interface ImageStorageDataSourceContract {
    suspend fun write(fileName: String, imageBytes: ByteArray)

    suspend fun delete(fileName: String)

    /** ファイル名から絶対パスを求める（ファイルがあるかは確かめない） */
    fun pathOf(fileName: String): String
}
