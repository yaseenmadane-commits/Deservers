package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(
    val code: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String
) {
    WHITE(
        code = "white",
        label = "Pure White",
        shortLabel = "White",
        subtitle = "Crisp bright white canvas with clean indigo & teal accents"
    ),
    LIGHT(
        code = "light",
        label = "Cool Frost",
        shortLabel = "Frost",
        subtitle = "Sleek ice-tinted backdrop making white cards pop clearly"
    ),
    DARK(
        code = "dark",
        label = "Midnight Navy",
        shortLabel = "Midnight",
        subtitle = "Deep slate-navy night mode with glowing indigo & aqua accents"
    ),
    SYSTEM(
        code = "system",
        label = "Follow System",
        shortLabel = "Auto",
        subtitle = "Matches your phone theme using Cool Frost or Midnight Navy"
    );

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

object ThemePreferences {
    private const val PREFS_NAME = "deservers_prefs"
    private const val KEY_THEME_MODE = "app_theme_mode"

    fun load(context: Context): AppThemeMode {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppThemeMode.fromCode(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.code))
    }

    fun save(context: Context, mode: AppThemeMode) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_MODE, mode.code).apply()
    }
}

private val DeserversDarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkOnEmeraldContainer,
    secondary = DarkNavySecondary,
    onSecondary = DarkNavyOnSecondary,
    secondaryContainer = DarkNavyContainer,
    onSecondaryContainer = DarkOnNavyContainer,
    tertiary = DarkSaffronTertiary,
    onTertiary = DarkSaffronOnTertiary,
    tertiaryContainer = DarkSaffronContainer,
    onTertiaryContainer = DarkOnSaffronContainer,
    background = ObsidianBackground,
    onBackground = DarkInkOnSurface,
    surface = ObsidianSurface,
    onSurface = DarkInkOnSurface,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceContainer,
    surfaceContainerHighest = ObsidianSurfaceVariant,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = DarkMutedOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = ObsidianSurfaceVariant
)

private val DeserversLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = NavySecondary,
    onSecondary = NavyOnSecondary,
    secondaryContainer = NavyContainer,
    onSecondaryContainer = OnNavyContainer,
    tertiary = SaffronTertiary,
    onTertiary = SaffronOnTertiary,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = OnSaffronContainer,
    background = AlabasterBackground,
    onBackground = InkOnSurface,
    surface = AlabasterSurface,
    onSurface = InkOnSurface,
    surfaceContainerLowest = AlabasterSurface,
    surfaceContainerLow = FrostSurfaceLow,
    surfaceContainer = FrostSurfaceContainer,
    surfaceContainerHigh = CreamSurfaceVariant,
    surfaceContainerHighest = FrostSurfaceHighest,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedOnSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = FrostSurfaceHighest
)

private val DeserversWhiteColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = NavySecondary,
    onSecondary = NavyOnSecondary,
    secondaryContainer = NavyContainer,
    onSecondaryContainer = OnNavyContainer,
    tertiary = SaffronTertiary,
    onTertiary = SaffronOnTertiary,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = OnSaffronContainer,
    background = PureWhiteBackground,
    onBackground = PureWhiteInk,
    surface = PureWhiteSurface,
    onSurface = PureWhiteInk,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = PureWhiteSurfaceLow,
    surfaceContainer = PureWhiteSurfaceContainer,
    surfaceContainerHigh = PureWhiteSurfaceHigh,
    surfaceContainerHighest = PureWhiteSurfaceHighest,
    surfaceVariant = PureWhiteSurfaceHigh,
    onSurfaceVariant = PureWhiteMutedInk,
    outline = PureWhiteOutline,
    outlineVariant = PureWhiteSurfaceHighest
)

val DeserversShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DeserversTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.WHITE, AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = when (themeMode) {
        AppThemeMode.WHITE -> DeserversWhiteColorScheme
        AppThemeMode.LIGHT -> DeserversLightColorScheme
        AppThemeMode.DARK -> DeserversDarkColorScheme
        AppThemeMode.SYSTEM -> if (systemDark) DeserversDarkColorScheme else DeserversLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            if (activity != null) {
                runCatching {
                    val controller = WindowCompat.getInsetsController(activity.window, view)
                    controller.isAppearanceLightStatusBars = !useDark
                    controller.isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DeserversTypography,
        shapes = DeserversShapes,
        content = content
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
