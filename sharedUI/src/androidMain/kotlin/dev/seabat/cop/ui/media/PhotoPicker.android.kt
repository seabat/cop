package dev.seabat.cop.ui.media

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@Composable
actual fun rememberPhotoPicker(onResult: (ByteArray) -> Unit, onError: () -> Unit): () -> Unit {
    val contentResolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val bytes =
                    withContext(Dispatchers.IO) {
                        try {
                            contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        } catch (e: IOException) {
                            logd(message = "写真を読み込めませんでした: ${e.message}")
                            null
                        }
                    }
                if (bytes != null) currentOnResult(bytes) else currentOnError()
            }
        }

    return remember(launcher) {
        {
            try {
                launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (e: ActivityNotFoundException) {
                logd(message = "写真の選択画面を開けませんでした: ${e.message}")
                currentOnError()
            }
        }
    }
}
