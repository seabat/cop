package dev.seabat.cop.ui.media

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private const val CAPTURE_DIRECTORY = "camera"

/** カメラアプリに撮影を任せるため、アプリ自身はカメラの許可を持たない（マニフェストに書かない） */
@Composable
actual fun rememberCameraLauncher(onResult: (ByteArray) -> Unit, onError: (CameraError) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)
    // カメラアプリの表示中にアプリが終了させられても、戻ったときに撮影結果を読めるようにする
    var capturePath by rememberSaveable { mutableStateOf<String?>(null) }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { isSaved ->
            val file = capturePath?.let { File(it) } ?: return@rememberLauncherForActivityResult
            capturePath = null
            scope.launch {
                val bytes = withContext(Dispatchers.IO) { readAndDelete(file, isSaved) }
                when {
                    !isSaved -> Unit
                    bytes != null -> currentOnResult(bytes)
                    else -> currentOnError(CameraError.READ_FAILED)
                }
            }
        }

    return remember(context, launcher) {
        {
            // 撮影中にもう一度押されると、撮影先のパスが上書きされて結果を読めなくなるため無視する
            if (capturePath == null) {
                val directory = File(context.cacheDir, CAPTURE_DIRECTORY).apply { mkdirs() }
                val file = File(directory, "capture_${System.currentTimeMillis()}.jpg")
                capturePath = file.absolutePath
                try {
                    launcher.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file))
                } catch (e: ActivityNotFoundException) {
                    logd(message = "カメラアプリがありません: ${e.message}")
                    capturePath = null
                    currentOnError(CameraError.UNAVAILABLE)
                }
            }
        }
    }
}

private fun readAndDelete(file: File, isSaved: Boolean): ByteArray? =
    try {
        if (isSaved) file.readBytes() else null
    } catch (e: IOException) {
        logd(message = "撮影した写真を読み込めませんでした: ${e.message}")
        null
    } finally {
        file.delete()
    }
