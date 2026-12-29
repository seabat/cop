package dev.seabat.cop.ui.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.add_24px
import org.jetbrains.compose.resources.painterResource

/** 一覧の右下に出す追加ボタン */
@Composable
fun AddButton(description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier
    ) {
        Icon(painter = painterResource(Res.drawable.add_24px), contentDescription = description)
    }
}
