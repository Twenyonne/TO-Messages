package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.i18n.AppStrings
import com.example.i18n.EnglishStrings
import com.example.i18n.PersianStrings

val LocalIosColors = staticCompositionLocalOf { LightIosColors }
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

enum class AppThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    PERSIAN("fa");

    val isRtl: Boolean get() = this == PERSIAN
}

@Composable
fun TOMessagesTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val iosColors = if (isDark) DarkIosColors else LightIosColors
    val strings = if (language == AppLanguage.PERSIAN) PersianStrings else EnglishStrings
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildIosTypography(isPersian = language == AppLanguage.PERSIAN)

    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = iosColors.accentBlue,
            onPrimary = Color.White,
            background = iosColors.background,
            onBackground = iosColors.label,
            surface = iosColors.cardBackground,
            onSurface = iosColors.label,
            surfaceVariant = iosColors.secondaryCard,
            onSurfaceVariant = iosColors.secondaryLabel,
            outline = iosColors.separator,
            error = iosColors.destructive,
        )
    } else {
        lightColorScheme(
            primary = iosColors.accentBlue,
            onPrimary = Color.White,
            background = iosColors.background,
            onBackground = iosColors.label,
            surface = iosColors.cardBackground,
            onSurface = iosColors.label,
            surfaceVariant = iosColors.secondaryCard,
            onSurfaceVariant = iosColors.secondaryLabel,
            outline = iosColors.separator,
            error = iosColors.destructive,
        )
    }

    CompositionLocalProvider(
        LocalIosColors provides iosColors,
        LocalAppStrings provides strings,
        LocalAppLanguage provides language,
        LocalLayoutDirection provides direction,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            content = content,
        )
    }
}
