package dev.seabat.cop.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.seabat.cop.ui.navigation.MainNavigation
import dev.seabat.cop.ui.theme.CopTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(viewModel: AppViewModelContract = koinViewModel<AppViewModel>()) {
    LifecycleStartEffect(viewModel) {
        viewModel.syncNotifications()
        onStopOrDispose {}
    }

    CopTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MainNavigation()
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App(viewModel = MockAppViewModel())
}
