package dev.seabat.cop.domain.usecase

import dev.seabat.cop.domain.model.RunStatus

interface ConvertImageUseCaseContract {
    /** 選んだ写真や撮影した画像を、保存用の形式にそろえる */
    suspend operator fun invoke(imageBytes: ByteArray): RunStatus<ByteArray>
}
