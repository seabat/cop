package dev.seabat.cop.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.label_24px
import cop.sharedui.generated.resources.screen_settings_title
import cop.sharedui.generated.resources.settings_category
import cop.sharedui.generated.resources.settings_category_description
import cop.sharedui.generated.resources.settings_version
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.LinkRow
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.rememberAppVersion
import org.jetbrains.compose.resources.stringResource

@NavDestination(route = Screen.Settings::class)
@NavEdge(to = Screen.CategoryList::class, label = "種類の管理へ")
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    goToCategoryList: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.screen_settings_title),
            onBackClick = onBackClick
        )
        LinkRow(
            icon = Res.drawable.label_24px,
            label = stringResource(Res.string.settings_category),
            value = stringResource(Res.string.settings_category_description),
            onClick = goToCategoryList
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.settings_version),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = rememberAppVersion(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@NavPreview(route = Screen.Settings::class, primary = true)
@Preview
@Composable
fun SettingsScreenPreview() {
    CopTheme {
        SettingsScreen(onBackClick = {}, goToCategoryList = {})
    }
}
