package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import dev.seabat.cop.data.util.toByteArray
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val IMAGE_TYPE = "public.image"

@Composable
actual fun rememberPhotoPicker(onResult: (ByteArray) -> Unit, onError: () -> Unit): () -> Unit {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)

    // PHPickerViewController はデリゲートを弱参照で持つため、remember で保持する
    val pickerDelegate =
        remember {
            object : NSObject(), PHPickerViewControllerDelegateProtocol {
                override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
                    picker.dismissViewControllerAnimated(true, null)
                    // 選ぶのをやめたときは空のリストが届く
                    val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
                    result.itemProvider.loadDataRepresentationForTypeIdentifier(IMAGE_TYPE) { data, _ ->
                        val bytes = data?.toByteArray()
                        // メイン以外のスレッドで呼ばれる
                        dispatch_async(dispatch_get_main_queue()) {
                            if (bytes != null) currentOnResult(bytes) else currentOnError()
                        }
                    }
                }
            }
        }

    return remember(viewController) {
        {
            val configuration =
                PHPickerConfiguration().apply {
                    filter = PHPickerFilter.imagesFilter
                    selectionLimit = 1
                }
            val picker = PHPickerViewController(configuration)
            picker.delegate = pickerDelegate
            viewController.presentViewController(picker, true, null)
        }
    }
}
