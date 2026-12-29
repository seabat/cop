package dev.seabat.cop.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.seabat.cop.ui.navigation.MainNavigation
import dev.seabat.cop.ui.theme.CopTheme

@Composable
fun App() {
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
    App()
}
