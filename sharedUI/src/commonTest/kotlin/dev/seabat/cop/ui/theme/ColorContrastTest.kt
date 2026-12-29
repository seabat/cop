package dev.seabat.cop.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.seabat.cop.ui.components.SELECTED_TAB_ALPHA
import dev.seabat.cop.ui.components.TAB_BAR_ALPHA
import kotlin.test.Test
import kotlin.test.assertTrue

/** 文字と背景のコントラスト比が WCAG 2.1 AA（4.5 以上）を満たすことを確かめる */
class ColorContrastTest {
    @Test
    fun ライトの文字色が読みやすい() = assertReadable(lightScheme)

    @Test
    fun ダークの文字色が読みやすい() = assertReadable(darkScheme)

    private fun assertReadable(scheme: ColorScheme) {
        val tabBar = scheme.surfaceContainer.copy(alpha = TAB_BAR_ALPHA).compositeOver(scheme.background)
        val selectedTab = scheme.primary.copy(alpha = SELECTED_TAB_ALPHA).compositeOver(tabBar)
        listOf(
            Triple("onPrimary", scheme.onPrimary, scheme.primary),
            Triple("onPrimaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer),
            Triple("onSecondary", scheme.onSecondary, scheme.secondary),
            Triple("onSecondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer),
            Triple("onTertiary", scheme.onTertiary, scheme.tertiary),
            Triple("onTertiaryContainer", scheme.onTertiaryContainer, scheme.tertiaryContainer),
            Triple("onError", scheme.onError, scheme.error),
            Triple("onErrorContainer", scheme.onErrorContainer, scheme.errorContainer),
            Triple("onBackground", scheme.onBackground, scheme.background),
            Triple("onSurfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant),
            Triple("背景の上の primary", scheme.primary, scheme.background),
            Triple("inverseOnSurface", scheme.inverseOnSurface, scheme.inverseSurface),
            Triple("選択中のタブ", scheme.primary, selectedTab),
            Triple("選択していないタブ", scheme.onSurfaceVariant, tabBar)
        ).forEach { (name, foreground, background) ->
            val ratio = contrast(foreground, background)
            assertTrue(ratio >= 4.5f, "$name のコントラスト比が $ratio")
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
