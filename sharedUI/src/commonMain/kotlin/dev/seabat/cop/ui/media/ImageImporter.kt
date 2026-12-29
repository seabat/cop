package dev.seabat.cop.ui.media

import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 登録画面の画像
 *
 * @property savedPath 保存済みの画像のパス
 * @property change 保存するときの画像の扱い
 */
data class ImageInputState(
    val savedPath: String? = null,
    val change: ImageChange = ImageChange.Keep
) {
    /** 画面に表示する画像（ファイルのパスか、画像のデータ） */
    val preview: Any?
        get() =
            when (change) {
                ImageChange.Keep -> savedPath
                ImageChange.Remove -> null
                is ImageChange.Replace -> change.imageBytes
            }
}

/**
 * 登録画面の ViewModel が使う、画像の取り込み
 *
 * @param onImageUrlChange 画像が変わったときに、取り込み元の URL を渡す。URL から取り込んだ画像でなければ空文字
 */
class ImageImporter(
    private val scope: CoroutineScope,
    private val convertImageUseCase: ConvertImageUseCaseContract,
    private val downloadImageUseCase: DownloadImageUseCaseContract,
    private val onImageUrlChange: (String) -> Unit
) {
    private val _image = MutableStateFlow(ImageInputState())
    val image: StateFlow<ImageInputState> = _image.asStateFlow()

    private val _status = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    val status: StateFlow<RunStatus<Unit>> = _status.asStateFlow()

    fun setSavedPath(path: String?) = _image.update { it.copy(savedPath = path) }

    // 写真を選び直したら、前の画像の取り込み元の URL は残さない
    fun import(imageBytes: ByteArray) = start(imageUrl = "") { convertImageUseCase(imageBytes) }

    fun importFromUrl(url: String) {
        val imageUrl = url.trim()
        start(imageUrl) { downloadImageUseCase(imageUrl) }
    }

    fun remove() {
        _image.update { it.copy(change = ImageChange.Remove) }
        onImageUrlChange("")
        // 前の取り込みの失敗を表示したままにしない
        _status.value = RunStatus.Idle()
    }

    private fun start(imageUrl: String, readImage: suspend () -> RunStatus<ByteArray>) {
        if (_status.value is RunStatus.Loading) return
        _status.value = RunStatus.Loading()
        scope.launch {
            val result = readImage()
            val imageBytes = result.data
            if (imageBytes == null) {
                _status.value = RunStatus.Error(result.message.orEmpty())
                return@launch
            }
            _image.update { it.copy(change = ImageChange.Replace(imageBytes)) }
            onImageUrlChange(imageUrl)
            _status.value = RunStatus.Success(Unit)
        }
    }
}
