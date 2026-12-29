package dev.seabat.cop.ui.screens.sweets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.screen_sweets_title
import cop.sharedui.generated.resources.sweets_empty
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

@NavDestination(route = Screen.Sweets::class)
@Composable
fun SweetsScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.screen_sweets_title))
        EmptyState(
            icon = Res.drawable.cake_24px,
            message = stringResource(Res.string.sweets_empty),
            modifier = Modifier.padding(bottom = tabBarContentPadding())
        )
    }
}

@NavPreview(route = Screen.Sweets::class, primary = true)
@Preview
@Composable
fun SweetsScreenPreview() {
    CopTheme {
        SweetsScreen()
    }
}
