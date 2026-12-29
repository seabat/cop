package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface DownloadImageUseCaseContract {
    /** URL から画像を取り込み、保存用の形式にそろえる */
    suspend operator fun invoke(url: String): RunStatus<ByteArray>
}
