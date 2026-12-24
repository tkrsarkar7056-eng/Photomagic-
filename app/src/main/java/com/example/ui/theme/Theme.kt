package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PhotoMagicExtras(
    val headerContainer: Color,
    val headerContent: Color,
    val headerMuted: Color,
    val stageCheckerA: Color,
    val stageCheckerB: Color,
    val stageDashedBorder: Color,
    val plainButtonContainer: Color,
    val plainButtonContent: Color,
    val successAccent: Color,
)

private val LightExtras = PhotoMagicExtras(
    headerContainer = MidnightIndigo,
    headerContent = PureWhite,
    headerMuted = Color(0xFFC8CBE0),
    stageCheckerA = CheckerLight,
    stageCheckerB = PureWhite,
    stageDashedBorder = DashedBorder,
    plainButtonContainer = PlainChipBg,
    plainButtonContent = PlainChipInk,
    successAccent = SuccessEmerald,
)

private val DarkExtras = PhotoMagicExtras(
    headerContainer = StudioHeader,
    headerContent = StudioInk,
    headerMuted = StudioMuted,
    stageCheckerA = StudioCheckerA,
    stageCheckerB = StudioCheckerB,
    stageDashedBorder = StudioBorder,
    plainButtonContainer = StudioSurfaceHigh,
    plainButtonContent = StudioInk,
    successAccent = SuccessEmeraldDark,
)

val LocalPhotoMagicExtras = staticCompositionLocalOf { LightExtras }

private val LightColorScheme = lightColorScheme(
    primary = ElectricViolet,
    onPrimary = PureWhite,
    primaryContainer = SoftVioletContainer,
    onPrimaryContainer = DeepViolet,
    secondary = DeepViolet,
    onSecondary = PureWhite,
    secondaryContainer = LavenderWash,
    onSecondaryContainer = DeepViolet,
    tertiary = MidnightIndigo,
    onTertiary = PureWhite,
    background = AlabasterBg,
    onBackground = MidnightIndigo,
    surface = PureWhite,
    onSurface = MidnightIndigo,
    surfaceVariant = PlainChipBg,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFF9F9FD),
    surfaceContainer = AlabasterBg,
    surfaceContainerHigh = Color(0xFFEDEEF7),
    surfaceContainerHighest = Color(0xFFE5E7F0),
    outline = SoftBorder,
    outlineVariant = DashedBorder,
    error = ErrorRose,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = StudioViolet,
    onPrimary = StudioVoid,
    primaryContainer = StudioVioletDark,
    onPrimaryContainer = Color(0xFFDCD3FF),
    secondary = Color(0xFFB7A6FF),
    onSecondary = StudioVoid,
    secondaryContainer = Color(0xFF252A47),
    onSecondaryContainer = Color(0xFFE3DCFF),
    tertiary = PureWhite,
    onTertiary = MidnightIndigo,
    background = StudioVoid,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = StudioMuted,
    surfaceContainerLowest = StudioVoid,
    surfaceContainerLow = StudioHeader,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioBorder,
    outline = StudioBorder,
    outlineVariant = Color(0xFF39416B),
    error = ErrorRoseDark,
    onError = Color(0xFF4F091A),
)

private val PhotoMagicShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PhotoMagicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    CompositionLocalProvider(LocalPhotoMagicExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PhotoMagicTypography,
            shapes = PhotoMagicShapes,
            content = content,
        )
    }
}

object PhotoMagicThemeTokens {
    val extras: PhotoMagicExtras
        @Composable get() = LocalPhotoMagicExtras.current
}
