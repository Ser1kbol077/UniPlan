
package com.example.uniplan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Светлая тема
private val UniPlanLightColors = lightColorScheme(

    primary = Color(0xFF6759D1),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFEAE5FF),
    onPrimaryContainer = Color(0xFF282052),

    secondary = Color(0xFF625B8A),
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFE8E2FF),
    onSecondaryContainer = Color(0xFF30274D),

    tertiary = Color(0xFF187B5B),
    onTertiary = Color.White,

    background = Color(0xFFF7F7FC),
    onBackground = Color(0xFF191927),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191927),

    surfaceVariant = Color(0xFFEDEBF5),
    onSurfaceVariant = Color(0xFF625F72),

    surfaceContainer = Color(0xFFEFEDF8),

    outline = Color(0xFF858093),
    outlineVariant = Color(0xFFDDDAE7),

    error = Color(0xFFBA3345),
    onError = Color.White
)

// Тёмная тема
private val UniPlanDarkColors = darkColorScheme(

    primary = Color(0xFFA99AF5),
    onPrimary = Color(0xFF24194D),

    primaryContainer = Color(0xFF393065),
    onPrimaryContainer = Color(0xFFEAE5FF),

    secondary = Color(0xFFC6BDF0),
    onSecondary = Color(0xFF28223F),

    secondaryContainer = Color(0xFF35304E),
    onSecondaryContainer = Color(0xFFE8E2FF),

    tertiary = Color(0xFF70DBB4),
    onTertiary = Color(0xFF003824),

    background = Color(0xFF141421),
    onBackground = Color(0xFFF3F2FA),

    surface = Color(0xFF202038),
    onSurface = Color(0xFFF3F2FA),

    surfaceVariant = Color(0xFF2D2D45),
    onSurfaceVariant = Color(0xFFC3C0D6),

    surfaceContainer = Color(0xFF24243B),

    outline = Color(0xFF9793AC),
    outlineVariant = Color(0xFF45435A),

    error = Color(0xFFFF8690),
    onError = Color(0xFF680D1D)
)

// Скругление кнопок и карточек
private val UniPlanShapes = Shapes(

    extraSmall = RoundedCornerShape(8.dp),

    small = RoundedCornerShape(12.dp),

    medium = RoundedCornerShape(20.dp),

    large = RoundedCornerShape(24.dp),

    extraLarge = RoundedCornerShape(32.dp)
)

// Шрифты приложения
private val UniPlanTypography = Typography(

    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),

    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),

    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),

    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),

    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),

    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

// Главная тема приложения
@Composable
fun UniPlanDesignTheme(

    darkTheme: Boolean = isSystemInDarkTheme(),

    content: @Composable () -> Unit
) {

    val colors = if (darkTheme) {
        UniPlanDarkColors
    } else {
        UniPlanLightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = UniPlanTypography,
        shapes = UniPlanShapes,
        content = content
    )
}
