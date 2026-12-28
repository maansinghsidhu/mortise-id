package com.northfield.mortiseid.ui.theme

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = WalnutRustPrimary,
    onPrimary = PureWhiteOnPrimary,
    primaryContainer = SoftAmberContainer,
    onPrimaryContainer = DeepBarkOnPrimaryContainer,
    secondary = VerdigrisSecondary,
    onSecondary = PureWhiteOnSecondary,
    secondaryContainer = SageWashContainer,
    onSecondaryContainer = ForestOnSecondaryContainer,
    tertiary = AgedBrassTertiary,
    onTertiary = PureWhiteOnTertiary,
    tertiaryContainer = ParchmentGoldContainer,
    onTertiaryContainer = BronzeOnTertiaryContainer,
    background = LinenBackground,
    onBackground = EspressoOnSurface,
    surface = LinenSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = WalnutMutedOnSurface,
    surfaceContainerLow = LinenSurfaceContainer,
    surfaceContainer = LinenSurfaceContainer,
    surfaceContainerHigh = LinenSurfaceVariant,
    outline = WalnutOutline,
    error = OxbloodError,
    onError = PureWhiteOnError,
    errorContainer = OxbloodContainer,
    onErrorContainer = DeepOxbloodOnContainer,
)

private val DarkColors = darkColorScheme(
    primary = WarmCherryPrimary,
    onPrimary = DeepWalnutOnPrimary,
    primaryContainer = DarkCopperContainer,
    onPrimaryContainer = PeachParchmentOnContainer,
    secondary = SageVerdigrisSecondary,
    onSecondary = DeepForestOnSecondary,
    secondaryContainer = DarkMossContainer,
    onSecondaryContainer = MintLinenOnContainer,
    tertiary = PolishedBrassTertiary,
    onTertiary = DarkBronzeOnTertiary,
    tertiaryContainer = DarkBrassContainer,
    onTertiaryContainer = CreamBrassOnContainer,
    background = CharredOakBackground,
    onBackground = WarmParchmentOnDark,
    surface = CharredOakSurface,
    onSurface = WarmParchmentOnDark,
    surfaceVariant = DarkTimberVariant,
    onSurfaceVariant = StoneTanOnSurfaceVariant,
    surfaceContainerLow = SmokedWalnutContainer,
    surfaceContainer = SmokedWalnutContainer,
    surfaceContainerHigh = DarkTimberVariant,
    outline = AgedTanOutline,
    error = SoftOxbloodError,
    onError = DeepWineOnError,
    errorContainer = DarkOxbloodContainer,
    onErrorContainer = RoseOnErrorContainer,
)

private val MortiseShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MortiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MortiseTypography,
        shapes = MortiseShapes,
        content = content,
    )
}
