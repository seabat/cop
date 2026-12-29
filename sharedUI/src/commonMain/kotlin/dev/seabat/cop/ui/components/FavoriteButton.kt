package dev.seabat.cop.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.favorite_24px
import cop.sharedui.generated.resources.favorite_border_24px
import cop.sharedui.generated.resources.sweets_favorite
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** お気に入りの切り替え */
@Composable
fun FavoriteButton(isFavorite: Boolean, onFavoriteChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    IconToggleButton(checked = isFavorite, onCheckedChange = onFavoriteChange, modifier = modifier) {
        Icon(
            painter = painterResource(if (isFavorite) Res.drawable.favorite_24px else Res.drawable.favorite_border_24px),
            contentDescription = stringResource(Res.string.sweets_favorite),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview
@Composable
private fun FavoriteButtonPreview() {
    CopTheme {
        FavoriteButton(isFavorite = true, onFavoriteChange = {})
    }
}
