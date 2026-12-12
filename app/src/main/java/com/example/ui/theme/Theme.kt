package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AccountProLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = CrispIvory,
    primaryContainer = SoftSage,
    onPrimaryContainer = ForestGreen,
    secondary = SageEmerald,
    onSecondary = CrispIvory,
    secondaryContainer = MintTint,
    onSecondaryContainer = ForestGreen,
    tertiary = BurnishedGold,
    onTertiary = CrispIvory,
    tertiaryContainer = WarmGoldTint,
    onTertiaryContainer = DarkGoldText,
    background = WarmCream,
    onBackground = DeepCharcoal,
    surface = CrispIvory,
    onSurface = DeepCharcoal,
    surfaceVariant = ParchmentCream,
    onSurfaceVariant = SlateCharcoal,
    surfaceContainerLowest = CrispIvory,
    surfaceContainerLow = WarmCream,
    surfaceContainer = ParchmentCream,
    surfaceContainerHigh = SoftStone,
    outline = SoftStone,
    outlineVariant = ColorTokens.OutlineHairline,
    error = LedgerCrimson,
    onError = CrispIvory,
    errorContainer = LedgerCrimsonTint,
    onErrorContainer = LedgerCrimson
)

private val AccountProDarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkSageOnPrimary,
    primaryContainer = DarkPineContainer,
    onPrimaryContainer = DarkCreamText,
    secondary = DarkSagePrimary,
    onSecondary = DarkSageOnPrimary,
    secondaryContainer = DarkForestSurfaceVariant,
    onSecondaryContainer = DarkCreamText,
    tertiary = DarkGoldAccent,
    onTertiary = DarkGoldText,
    tertiaryContainer = DarkGoldText,
    onTertiaryContainer = DarkGoldAccent,
    background = DarkForestBg,
    onBackground = DarkCreamText,
    surface = DarkForestSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkForestSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = DarkForestBg,
    surfaceContainerLow = DarkForestSurface,
    surfaceContainer = DarkForestSurfaceVariant,
    outline = DarkForestSurfaceVariant,
    error = LedgerCrimsonTint,
    onError = LedgerCrimson
)

private object ColorTokens {
    val OutlineHairline = SoftStone
}

val AccountProShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AccountProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AccountProDarkColorScheme else AccountProLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AccountProTypography,
        shapes = AccountProShapes,
        content = content
    )
}
