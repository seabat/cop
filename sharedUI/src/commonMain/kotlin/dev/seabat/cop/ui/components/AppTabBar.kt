package dev.seabat.cop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.seabat.cop.ui.navigation.MainTab
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal const val TAB_BAR_ALPHA = 0.88f
internal const val SELECTED_TAB_ALPHA = 0.12f

private val itemMinHeight = 56.dp
private val barPadding = 4.dp
private val bottomMargin = 8.dp
private val contentGap = 16.dp

/** タブバーに隠れないよう、画面の下に空ける高さ */
@Composable
fun tabBarContentPadding(): Dp {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return navigationBar + bottomMargin + barPadding * 2 + itemMinHeight + contentGap
}

/** iOS のタブバーに似た、画面の端から浮いたタブバー */
@Composable
fun AppTabBar(
    selectedTab: MainTab,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier =
            modifier
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = bottomMargin)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = TAB_BAR_ALPHA))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(barPadding)
                .selectableGroup()
    ) {
        MainTab.entries.forEach { tab ->
            TabItem(
                tab = tab,
                isSelected = tab == selectedTab,
                onClick = { onTabClick(tab) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TabItem(
    tab: MainTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (isSelected) colors.primary else colors.onSurfaceVariant

    Column(
        modifier =
            modifier
                .heightIn(min = itemMinHeight)
                .clip(CircleShape)
                .background(
                    if (isSelected) colors.primary.copy(alpha = SELECTED_TAB_ALPHA) else Color.Transparent
                ).selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(tab.icon),
            // 下の文字が読み上げられるため、アイコンは装飾として扱う
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = stringResource(tab.title),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun AppTabBarPreview() {
    CopTheme(darkTheme = false) {
        AppTabBar(selectedTab = MainTab.HOME, onTabClick = {})
    }
}

@Preview
@Composable
private fun AppTabBarDarkPreview() {
    CopTheme(darkTheme = true) {
        AppTabBar(selectedTab = MainTab.SWEETS, onTabClick = {})
    }
}
