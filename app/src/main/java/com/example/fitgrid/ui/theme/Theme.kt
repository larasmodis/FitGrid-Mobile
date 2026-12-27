package com.example.fitgrid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// ==============================
// FITGRID – LIGHT THEME
// ==============================

private val LightColorScheme = lightColorScheme(

    primary = ForestGreen,
    onPrimary = PureWhite,

    primaryContainer = LightGreen,
    onPrimaryContainer = DeepGreen,

    secondary = SportGreen,
    onSecondary = PureWhite,

    secondaryContainer = SurfaceGreen,
    onSecondaryContainer = ForestGreen,

    tertiary = EnergyLime,
    onTertiary = DeepGreen,

    tertiaryContainer = EnergyLime,
    onTertiaryContainer = DeepGreen,

    background = SoftWhite,
    onBackground = Charcoal,

    surface = PureWhite,
    onSurface = Charcoal,

    surfaceVariant = SurfaceGreen,
    onSurfaceVariant = MutedGrey,

    surfaceTint = ForestGreen,

    surfaceDim = LightBorder,
    surfaceBright = PureWhite,

    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftWhite,
    surfaceContainer = SurfaceGreen,
    surfaceContainerHigh = LightGreen,
    surfaceContainerHighest = LightBorder,

    outline = MutedGrey,
    outlineVariant = LightBorder,

    error = ErrorRed,
    onError = PureWhite,

    errorContainer = ErrorBackground,
    onErrorContainer = Color(0xFF410002),

    inverseSurface = Charcoal,
    inverseOnSurface = SoftWhite,
    inversePrimary = DarkPrimary,

    scrim = Color.Black
)

// ==============================
// FITGRID – DARK THEME
// ==============================

private val DarkColorScheme = darkColorScheme(

    primary = DarkPrimary,
    onPrimary = DeepGreen,

    primaryContainer = ForestGreen,
    onPrimaryContainer = LightGreen,

    secondary = DarkPrimary,
    onSecondary = DeepGreen,

    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkText,

    tertiary = EnergyLime,
    onTertiary = DeepGreen,

    tertiaryContainer = Color(0xFF354D19),
    onTertiaryContainer = EnergyLime,

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,

    surfaceTint = DarkPrimary,

    surfaceDim = DarkBackground,
    surfaceBright = DarkSurfaceVariant,

    surfaceContainerLowest = Color(0xFF0B130E),
    surfaceContainerLow = DarkBackground,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF304438),

    outline = DarkMutedText,
    outlineVariant = DarkBorder,

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),

    errorContainer = Color(0xFF93000A),
    onErrorContainer = ErrorBackground,

    inverseSurface = DarkText,
    inverseOnSurface = DarkBackground,
    inversePrimary = ForestGreen,

    scrim = Color.Black
)

// ==============================
// FITGRID – SHAPES
// ==============================

private val FitGridShapes = Shapes(

    extraSmall = RoundedCornerShape(8.dp),

    small = RoundedCornerShape(12.dp),

    medium = RoundedCornerShape(16.dp),

    large = RoundedCornerShape(24.dp),

    extraLarge = RoundedCornerShape(32.dp)
)

// ==============================
// GLOBALNA TEMA APLIKACIJE
// ==============================

@Composable
fun FitGridTheme(

    darkTheme: Boolean = isSystemInDarkTheme(),

    dynamicColor: Boolean = false,

    content: @Composable () -> Unit

) {

    val colorScheme = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(

        colorScheme = colorScheme,

        typography = Typography,

        shapes = FitGridShapes,

        content = content
    )
}