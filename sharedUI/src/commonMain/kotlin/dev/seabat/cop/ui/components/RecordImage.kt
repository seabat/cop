package dev.seabat.cop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.image_none
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 記録に付けた画像。なければ [emptyIcon] を表示する
 *
 * @param image 端末内のファイルのパス、または画像のデータ
 */
@Composable
fun RecordImage(
    image: Any?,
    emptyIcon: DrawableResource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    iconSize: Dp = 32.dp
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (image == null) {
            Icon(
                painter = painterResource(emptyIcon),
                contentDescription = if (contentDescription == null) null else stringResource(Res.string.image_none),
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(iconSize)
            )
        } else {
            AsyncImage(
                model = image,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
