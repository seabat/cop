package dev.seabat.cop.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.screen_settings_title
import cop.sharedui.generated.resources.settings_24px
import cop.sharedui.generated.resources.settings_empty
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

@NavDestination(route = Screen.Settings::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.screen_settings_title),
            onBackClick = onBackClick
        )
        EmptyState(
            icon = Res.drawable.settings_24px,
            message = stringResource(Res.string.settings_empty),
            modifier = Modifier.navigationBarsPadding()
        )
    }
}

@NavPreview(route = Screen.Settings::class, primary = true)
@Preview
@Composable
fun SettingsScreenPreview() {
    CopTheme {
        SettingsScreen(onBackClick = {})
    }
}
