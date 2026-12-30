package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.camera_error_permission
import cop.sharedui.generated.resources.camera_error_unavailable
import cop.sharedui.generated.resources.cancel
import cop.sharedui.generated.resources.image_24px
import cop.sharedui.generated.resources.image_camera
import cop.sharedui.generated.resources.image_description
import cop.sharedui.generated.resources.image_error_read
import cop.sharedui.generated.resources.image_import
import cop.sharedui.generated.resources.image_pick
import cop.sharedui.generated.resources.image_remove
import cop.sharedui.generated.resources.image_url
import cop.sharedui.generated.resources.image_url_label
import cop.sharedui.generated.resources.image_url_title
import cop.sharedui.generated.resources.link_24px
import cop.sharedui.generated.resources.photo_camera_24px
import dev.seabat.cop.ui.media.CameraError
import dev.seabat.cop.ui.media.rememberCameraLauncher
import dev.seabat.cop.ui.media.rememberPhotoPicker
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 画像の入力。写真・カメラ・画像URL のどれかから取り込む
 *
 * @param image 表示する画像（ファイルのパスか、画像のデータ）
 * @param imageUrl 今の画像を URL から取り込んだときの、取り込み元
 * @param isImporting 取り込み中か
 * @param importError 取り込みに失敗した理由
 */
@Composable
fun ImageInput(
    image: Any?,
    imageUrl: String,
    emptyIcon: DrawableResource,
    isImporting: Boolean,
    importError: String?,
    onImagePick: (ByteArray) -> Unit,
    onUrlSubmit: (String) -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickError by remember { mutableStateOf<StringResource?>(null) }
    var isUrlDialogOpen by rememberSaveable { mutableStateOf(false) }

    val onPicked: (ByteArray) -> Unit = {
        pickError = null
        onImagePick(it)
    }
    val openPhotoPicker =
        rememberPhotoPicker(onResult = onPicked, onError = { pickError = Res.string.image_error_read })
    val openCamera =
        rememberCameraLauncher(
            onResult = onPicked,
            onError = { error ->
                pickError =
                    when (error) {
                        CameraError.PERMISSION_DENIED -> Res.string.camera_error_permission
                        CameraError.UNAVAILABLE -> Res.string.camera_error_unavailable
                        CameraError.READ_FAILED -> Res.string.image_error_read
                    }
            }
        )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center) {
            RecordImage(
                image = image,
                emptyIcon = emptyIcon,
                contentDescription = stringResource(Res.string.image_description),
                iconSize = 56.dp,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium)
            )
            if (isImporting) CircularProgressIndicator()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SourceButton(Res.drawable.image_24px, Res.string.image_pick, !isImporting, Modifier.weight(1f), openPhotoPicker)
            SourceButton(Res.drawable.photo_camera_24px, Res.string.image_camera, !isImporting, Modifier.weight(1f), openCamera)
            SourceButton(Res.drawable.link_24px, Res.string.image_url, !isImporting, Modifier.weight(1f)) {
                isUrlDialogOpen = true
            }
        }
        val error = pickError?.let { stringResource(it) } ?: importError
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (image != null) {
            TextButton(onClick = onRemoveClick, enabled = !isImporting) {
                Text(stringResource(Res.string.image_remove))
            }
        }
    }

    if (isUrlDialogOpen) {
        ImageUrlDialog(
            initialUrl = imageUrl,
            onSubmit = {
                isUrlDialogOpen = false
                pickError = null
                onUrlSubmit(it)
            },
            onDismiss = { isUrlDialogOpen = false }
        )
    }
}

@Composable
private fun SourceButton(
    icon: DrawableResource,
    label: StringResource,
    isEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = isEnabled,
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ImageUrlDialog(initialUrl: String, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    var url by rememberSaveable { mutableStateOf(initialUrl) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.image_url_title)) },
        text = {
            FormTextField(
                initialValue = url,
                onValueChange = { url = it },
                label = stringResource(Res.string.image_url_label),
                keyboardType = KeyboardType.Uri
            )
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(url) }, enabled = url.isNotBlank()) {
                Text(stringResource(Res.string.image_import))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    )
}
