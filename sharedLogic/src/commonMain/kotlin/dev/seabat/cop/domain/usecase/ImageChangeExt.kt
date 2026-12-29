package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.util.logd

/**
 * 画像の変更と、記録の保存を行う。記録を保存できなければ新しい画像を消し、保存できれば古い画像を消す
 *
 * @param saveRecord 画像のファイル名を受け取り、記録を保存する。失敗したら例外を投げる
 */
internal suspend fun <T> ImageRepositoryContract.saveWithImage(
    oldFileName: String?,
    imageChange: ImageChange,
    saveRecord: suspend (fileName: String?) -> T
): T {
    val newFileName = if (imageChange is ImageChange.Replace) save(imageChange.imageBytes) else null
    val fileName = if (imageChange is ImageChange.Keep) oldFileName else newFileName
    val result =
        try {
            saveRecord(fileName)
        } catch (e: Exception) {
            newFileName?.let { deleteQuietly(it) }
            throw e
        }
    if (oldFileName != null && oldFileName != fileName) deleteQuietly(oldFileName)
    return result
}

/** 不要になった画像を消す。消せなくても記録は正しいため、失敗として扱わない */
internal suspend fun ImageRepositoryContract.deleteQuietly(fileName: String) {
    try {
        delete(fileName)
    } catch (e: Exception) {
        logd(message = "画像を削除できませんでした: ${e.message}")
    }
}
