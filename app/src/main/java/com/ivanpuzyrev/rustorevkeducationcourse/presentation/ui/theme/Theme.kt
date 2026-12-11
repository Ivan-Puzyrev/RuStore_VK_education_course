package com.ivanpuzyrev.rustorevkeducationcourse.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun RuStoreVKEducationCourseTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        primary = Energy,
        onPrimary = White,
        onSurface = Color.Black,
        surfaceContainerHighest = White,
        secondary = NightEnergy
    )
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}