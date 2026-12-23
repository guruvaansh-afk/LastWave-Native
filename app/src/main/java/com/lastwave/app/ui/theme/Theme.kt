package com.lastwave.app.ui.theme

import android.app.Activity
import android.content.res.Configuration
import android.os.Build
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.lastwave.app.data.repository.ThemeUiState

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.staticCompositionLocalOf
import com.lastwave.app.data.local.AppFont
import com.lastwave.app.data.local.ThemeMode

/** Shared composition local indicating whether the active theme is dark mode. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }
/** Shared composition local indicating whether bottom navigation tabs are hidden. */
val LocalHideNavTabs = staticCompositionLocalOf { false }
/** Selected custom app typeface (Settings > Appearance > App Font). */
val LocalAppFont = staticCompositionLocalOf { AppFont.GOOGLE_SANS_FLEX }
/** Settings "Use Bold Font": every text, lyrics included, drawn heavier. */
val LocalUseBoldFont = staticCompositionLocalOf { false }

/** Swallows every haptic request; provided app-wide when Settings > Haptic Feedback is off. */
private object SilentHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

/**
 * Wraps the whole app. Supports System Default, Light, and Dark modes.
 * Kyant0 Backdrop captures underlying content into a hardware-accelerated layer
 * shared app-wide; screens add their own sibling sources for local content
 * (nav bar, player, headers).
 */
@Composable
fun LastWaveTheme(
    themeState: ThemeUiState,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeState.themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    // ThemeRepository resolves the scheme (now-playing artwork, else wallpaper
    // Monet on S+), so the UI, widgets and notification agree. Not animated: the
    // scheme is a static local, so each animation frame recomposed the whole app
    // and froze the full player opening on a new song for ~0.5 s.
    val baseColorScheme = if (isDark) themeState.darkColorScheme else themeState.lightColorScheme
    // Oracle Red Bull Racing-inspired palette: midnight navy surfaces, restrained
    // racing-red primary, and cool blue/gold accents. Playback artwork still owns
    // the full-player palette; this themes the app chrome.
    val activeColorScheme = baseColorScheme.copy(
        primary = if (isDark) Color(0xFFFF6548) else Color(0xFFB72D1D),
        onPrimary = Color.White,
        primaryContainer = if (isDark) Color(0xFF65251B) else Color(0xFFFFDAD2),
        onPrimaryContainer = if (isDark) Color(0xFFFFDAD2) else Color(0xFF410900),
        secondary = if (isDark) Color(0xFF9ABEF0) else Color(0xFF285487),
        onSecondary = if (isDark) Color(0xFF102746) else Color.White,
        secondaryContainer = if (isDark) Color(0xFF1C385D) else Color(0xFFD8E6FF),
        onSecondaryContainer = if (isDark) Color(0xFFD8E6FF) else Color(0xFF0A2749),
        tertiary = if (isDark) Color(0xFFFFC45C) else Color(0xFF795000),
        onTertiary = if (isDark) Color(0xFF382500) else Color.White,
        tertiaryContainer = if (isDark) Color(0xFF563B00) else Color(0xFFFFE1A6),
        onTertiaryContainer = if (isDark) Color(0xFFFFE1A6) else Color(0xFF261900),
        background = if (isDark) Color(0xFF071426) else Color(0xFFF4F7FC),
        onBackground = if (isDark) Color(0xFFEAF0FA) else Color(0xFF101C2C),
        surface = if (isDark) Color(0xFF0A1B31) else Color(0xFFF4F7FC),
        onSurface = if (isDark) Color(0xFFEAF0FA) else Color(0xFF101C2C),
        surfaceVariant = if (isDark) Color(0xFF26384F) else Color(0xFFE3EAF4),
        onSurfaceVariant = if (isDark) Color(0xFFB9C7DA) else Color(0xFF46566D),
        surfaceContainerLowest = if (isDark) Color(0xFF050F1E) else Color(0xFFFFFFFF),
        surfaceContainerLow = if (isDark) Color(0xFF0B1B30) else Color(0xFFEEF2F8),
        surfaceContainer = if (isDark) Color(0xFF11233B) else Color(0xFFE9EEF6),
        surfaceContainerHigh = if (isDark) Color(0xFF1A2D47) else Color(0xFFE3EAF4),
        surfaceContainerHighest = if (isDark) Color(0xFF243852) else Color(0xFFDCE5F1),
        outline = if (isDark) Color(0xFF71839C) else Color(0xFF77869B),
        outlineVariant = if (isDark) Color(0xFF3B4D65) else Color(0xFFC6D1E0),
    )

    // A screen that paints its own surface (the full player) can state what its bar
    // icons need; this theme is still the one place that writes the window, so a
    // theme update re-applies the override instead of undoing it.
    val darkIconsOverride by SystemBarIconAppearance.darkIconsOverride.collectAsState()
    val darkIcons = darkIconsOverride ?: !isDark

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            runCatching {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkIcons
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = darkIcons
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
            }
        }
    }

    MaterialExpressiveTheme(
        colorScheme = activeColorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = appTypography(themeState.appFont, themeState.useBoldFont),
        shapes = LastWaveShapes,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            // Settings > Haptic Feedback gates every LocalHapticFeedback call in
            // the app from this single point (the system "touch feedback"
            // setting still applies on top when it is on).
            val systemHaptics = LocalHapticFeedback.current
            val appHaptics = remember(systemHaptics, themeState.uiHaptics) {
                if (themeState.uiHaptics) systemHaptics else SilentHapticFeedback
            }
            // The system font has real weights, so Android's own "Bold text"
            // adjustment thickens it everywhere, even text with an explicit
            // fontWeight. Not used for the app font: its stroke is set by the
            // wght axis above, and adjusting the requested weight would only
            // fake-bold it on top.
            val context = LocalContext.current
            val defaultFontResolver = LocalFontFamilyResolver.current
            val fontResolver = remember(context, themeState.useBoldFont, themeState.useCustomFont, defaultFontResolver) {
                if (themeState.useBoldFont && !themeState.useCustomFont &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ) {
                    val config = Configuration(context.resources.configuration).apply {
                        fontWeightAdjustment = BOLD_FONT_BOOST.toInt()
                    }
                    createFontFamilyResolver(context.createConfigurationContext(config))
                } else {
                    defaultFontResolver
                }
            }
            CompositionLocalProvider(
                LocalDensity provides rememberFittedDensity(),
                LocalFontFamilyResolver provides fontResolver,
                LocalHapticFeedback provides appHaptics,
                LocalLiquidGlass provides themeState.liquidGlass,
                LocalMd3NavBar provides themeState.md3NavBar,
                LocalLiquidTabsNavBar provides themeState.liquidTabsNavBar,
                LocalHideNavTabs provides themeState.hideNavTabs,
                LocalAppFont provides themeState.appFont,
                LocalUseBoldFont provides themeState.useBoldFont,
                LocalIsDarkTheme provides isDark,
            ) {
                content()
            }
        }
    }
}

private const val MAX_FONT_SCALE = 1.3f
private const val MIN_LAYOUT_WIDTH_DP = 360f

/**
 * Layouts use fixed dp boxes, so huge system font or a very narrow screen
 * (old phones, large "Display size") overflowed them. Cap the font scale and
 * lay narrow screens out as 360dp wide. Normal setups get the system density untouched.
 */
@Composable
private fun rememberFittedDensity(): Density {
    val density = LocalDensity.current
    val widthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val shrink = if (widthDp > 0f && widthDp < MIN_LAYOUT_WIDTH_DP) widthDp / MIN_LAYOUT_WIDTH_DP else 1f
    if (shrink == 1f && density.fontScale <= MAX_FONT_SCALE) return density
    return remember(density, shrink) {
        Density(density.density * shrink, density.fontScale.coerceAtMost(MAX_FONT_SCALE))
    }
}
