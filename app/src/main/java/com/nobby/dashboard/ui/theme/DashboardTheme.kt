package com.nobby.dashboard.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DashboardPrimary = Color(0xFF199FA0)
val DashboardBackground = Color(0xFFEAE4D6)
val DashboardBlack = Color(0xFF000000)
val DashboardWhite = Color(0xFFFFFFFF)

private val LightColorScheme = lightColorScheme(
    primary = DashboardPrimary,
    onPrimary = DashboardWhite,

    secondary = DashboardPrimary,
    onSecondary = DashboardWhite,

    background = DashboardBackground,
    onBackground = DashboardBlack,

    surface = DashboardWhite,
    onSurface = DashboardBlack,

    error = Color(0xFFB00020)
)

@Composable
fun DashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}