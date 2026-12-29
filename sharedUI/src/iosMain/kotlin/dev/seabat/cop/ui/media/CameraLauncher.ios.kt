package dev.seabat.cop.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import dev.seabat.cop.data.util.toByteArray
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val CAPTURE_QUALITY = 0.95

@Composable
actual fun rememberCameraLauncher(onResult: (ByteArray) -> Unit, onError: (CameraError) -> Unit): () -> Unit {
    val viewController = LocalUIViewController.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnError by rememberUpdatedState(onError)

    // UIImagePickerController はデリゲートを弱参照で持つため、remember で保持する
    val cameraDelegate =
        remember {
            object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                override fun imagePickerController(
                    picker: UIImagePickerController,
                    didFinishPickingMediaWithInfo: Map<Any?, *>
                ) {
                    val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                    picker.dismissViewControllerAnimated(true, null)
                    val bytes = image?.let { UIImageJPEGRepresentation(it, CAPTURE_QUALITY) }?.toByteArray()
                    if (bytes != null) currentOnResult(bytes) else currentOnError(CameraError.READ_FAILED)
                }

                override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                    picker.dismissViewControllerAnimated(true, null)
                }
            }
        }

    return remember(viewController) {
        {
            val camera = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
            val openCamera = {
                val picker = UIImagePickerController()
                picker.sourceType = camera
                picker.delegate = cameraDelegate
                viewController.presentViewController(picker, true, null)
            }

            if (!UIImagePickerController.isSourceTypeAvailable(camera)) {
                currentOnError(CameraError.UNAVAILABLE)
            } else {
                when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
                    AVAuthorizationStatusAuthorized -> openCamera()
                    AVAuthorizationStatusNotDetermined ->
                        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { isGranted ->
                            // メイン以外のスレッドで呼ばれる
                            dispatch_async(dispatch_get_main_queue()) {
                                if (isGranted) openCamera() else currentOnError(CameraError.PERMISSION_DENIED)
                            }
                        }
                    else -> currentOnError(CameraError.PERMISSION_DENIED)
                }
            }
        }
    }
}
