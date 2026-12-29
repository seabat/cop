package dev.seabat.cop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

private val defaultTypography = Typography()

internal val CopTypography =
    defaultTypography.copy(
        titleLarge = defaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
    )
