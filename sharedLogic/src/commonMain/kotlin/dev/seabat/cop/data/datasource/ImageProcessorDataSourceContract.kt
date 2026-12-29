package dev.seabat.cop.data.datasource

/** 画像の形式・大きさ・向きをそろえる */
interface ImageProcessorDataSourceContract {
    /**
     * 向きを直し、長辺が [MAX_IMAGE_SIDE] px 以下の JPEG にする
     *
     * @return 画像として読めなければ null
     */
    suspend fun toJpeg(imageBytes: ByteArray): ByteArray?
}

const val MAX_IMAGE_SIDE = 1600
const val JPEG_QUALITY = 85
