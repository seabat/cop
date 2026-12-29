package dev.seabat.cop.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.home_24px
import cop.sharedui.generated.resources.home_empty
import cop.sharedui.generated.resources.screen_home_title
import cop.sharedui.generated.resources.screen_settings_title
import cop.sharedui.generated.resources.settings_24px
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@NavDestination(route = Screen.Home::class)
@NavEdge(to = Screen.Settings::class, label = "設定へ")
@Composable
fun HomeScreen(
    goToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.screen_home_title),
            actions = {
                IconButton(onClick = goToSettings) {
                    Icon(
                        painter = painterResource(Res.drawable.settings_24px),
                        contentDescription = stringResource(Res.string.screen_settings_title)
                    )
                }
            }
        )
        EmptyState(
            icon = Res.drawable.home_24px,
            message = stringResource(Res.string.home_empty),
            modifier = Modifier.padding(bottom = tabBarContentPadding())
        )
    }
}

@NavPreview(route = Screen.Home::class, primary = true)
@Preview
@Composable
fun HomeScreenPreview() {
    CopTheme {
        HomeScreen(goToSettings = {})
    }
}
