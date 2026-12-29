package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.datasource.ImageDownloadException
import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlin.coroutines.cancellation.CancellationException

class DownloadImageUseCase(
    private val imageRepository: ImageRepositoryContract
) : DownloadImageUseCaseContract {
    override suspend operator fun invoke(url: String): RunStatus<ByteArray> {
        // Android も iOS も、暗号化されない http の通信を既定で禁止している
        if (!url.startsWith("https://", ignoreCase = true)) {
            return RunStatus.Error("https:// で始まる URL を入力してください")
        }
        return try {
            when (val image = imageRepository.convert(imageRepository.download(url))) {
                null -> RunStatus.Error("画像の URL ではありません")
                else -> RunStatus.Success(image)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ImageDownloadException) {
            RunStatus.Error(e.message ?: "画像を取得できませんでした")
        } catch (e: Exception) {
            logd(message = "画像を取得できませんでした: ${e.message}")
            RunStatus.Error("画像を取得できませんでした。URL と通信状態を確認してください")
        }
    }
}
