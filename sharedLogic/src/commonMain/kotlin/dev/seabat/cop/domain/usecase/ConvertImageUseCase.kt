package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlin.coroutines.cancellation.CancellationException

class ConvertImageUseCase(
    private val imageRepository: ImageRepositoryContract
) : ConvertImageUseCaseContract {
    override suspend operator fun invoke(imageBytes: ByteArray): RunStatus<ByteArray> =
        try {
            when (val image = imageRepository.convert(imageBytes)) {
                null -> RunStatus.Error("画像を読み込めませんでした")
                else -> RunStatus.Success(image)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logd(message = "画像を変換できませんでした: ${e.message}")
            RunStatus.Error("画像を読み込めませんでした")
        }
}
