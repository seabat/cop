package dev.seabat.cop.ui.screens.reservation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.reservation_empty
import cop.sharedui.generated.resources.screen_reservation_title
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

@NavDestination(route = Screen.Reservation::class)
@Composable
fun ReservationScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.screen_reservation_title))
        EmptyState(
            icon = Res.drawable.event_24px,
            message = stringResource(Res.string.reservation_empty),
            modifier = Modifier.padding(bottom = tabBarContentPadding())
        )
    }
}

@NavPreview(route = Screen.Reservation::class, primary = true)
@Preview
@Composable
fun ReservationScreenPreview() {
    CopTheme {
        ReservationScreen()
    }
}
