package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.RetroPalette

val LocalRetroPalette = staticCompositionLocalOf { RetroPalette.Default }

// Authentic Minecraft zero-radius sharp rectangular pixel geometry
val SargamShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

@Composable
fun SargamTheme(
    targetPalette: RetroPalette = RetroPalette.Default,
    content: @Composable () -> Unit
) {
    val animSpec = tween<Color>(
        durationMillis = 280,
        easing = FastOutSlowInEasing
    )

    val animatedPalette = RetroPalette(
        primarySurface = animateColorAsState(targetPalette.primarySurface, animSpec, label = "primarySurface").value,
        cardSurface = animateColorAsState(targetPalette.cardSurface, animSpec, label = "cardSurface").value,
        elevatedSurface = animateColorAsState(targetPalette.elevatedSurface, animSpec, label = "elevatedSurface").value,
        slotSurface = animateColorAsState(targetPalette.slotSurface, animSpec, label = "slotSurface").value,
        bevelHighlight = animateColorAsState(targetPalette.bevelHighlight, animSpec, label = "bevelHighlight").value,
        bevelShadow = animateColorAsState(targetPalette.bevelShadow, animSpec, label = "bevelShadow").value,
        accent = animateColorAsState(targetPalette.accent, animSpec, label = "accent").value,
        accentHighlight = animateColorAsState(targetPalette.accentHighlight, animSpec, label = "accentHighlight").value,
        accentShadow = animateColorAsState(targetPalette.accentShadow, animSpec, label = "accentShadow").value,
        secondaryAccent = animateColorAsState(targetPalette.secondaryAccent, animSpec, label = "secondaryAccent").value,
        tertiaryAccent = animateColorAsState(targetPalette.tertiaryAccent, animSpec, label = "tertiaryAccent").value,
        onSurface = animateColorAsState(targetPalette.onSurface, animSpec, label = "onSurface").value,
        onAccent = animateColorAsState(targetPalette.onAccent, animSpec, label = "onAccent").value,
        mutedInk = animateColorAsState(targetPalette.mutedInk, animSpec, label = "mutedInk").value,
        outline = animateColorAsState(targetPalette.outline, animSpec, label = "outline").value,
        isExtracted = targetPalette.isExtracted
    )

    val colorScheme = androidx.compose.runtime.remember(animatedPalette) {
        darkColorScheme(
            primary = animatedPalette.accent,
            onPrimary = animatedPalette.onAccent,
            primaryContainer = animatedPalette.elevatedSurface,
            onPrimaryContainer = animatedPalette.accentHighlight,
            secondary = animatedPalette.secondaryAccent,
            onSecondary = animatedPalette.onAccent,
            secondaryContainer = animatedPalette.cardSurface,
            onSecondaryContainer = animatedPalette.onSurface,
            tertiary = animatedPalette.tertiaryAccent,
            onTertiary = animatedPalette.onAccent,
            background = animatedPalette.primarySurface,
            onBackground = animatedPalette.onSurface,
            surface = animatedPalette.primarySurface,
            onSurface = animatedPalette.onSurface,
            surfaceVariant = animatedPalette.cardSurface,
            onSurfaceVariant = animatedPalette.mutedInk,
            outline = animatedPalette.outline,
            outlineVariant = animatedPalette.bevelHighlight.copy(alpha = 0.65f)
        )
    }

    CompositionLocalProvider(LocalRetroPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SargamTypography,
            shapes = SargamShapes,
            content = content
        )
    }
}
