package dev.seabat.cop.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cancel
import cop.sharedui.generated.resources.close
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

/** 取り消せない操作の前に確認する */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    )
}

/** 失敗した理由などを知らせる */
@Composable
fun MessageDialog(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.close)) }
        }
    )
}

@Preview
@Composable
private fun ConfirmDialogPreview() {
    CopTheme {
        ConfirmDialog("お店を削除しますか？", "この操作は取り消せません。", "削除", {}, {})
    }
}
