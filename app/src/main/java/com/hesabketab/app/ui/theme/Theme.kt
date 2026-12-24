package com.hesabketab.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hesabketab.app.R

enum class AppThemeStyle(val labelFa: String) {
    SOFT_PASTEL("پاستل نرم"),
    DARK_BENTO("دارک لوکس")
}

val IranYekanFontFamily = FontFamily(
    Font(R.font.iranyekan_light, FontWeight.Light),
    Font(R.font.iranyekan_regular, FontWeight.Normal),
    Font(R.font.iranyekan_medium, FontWeight.Medium),
    Font(R.font.iranyekan_medium, FontWeight.SemiBold),
    Font(R.font.iranyekan_bold, FontWeight.Bold),
    Font(R.font.iranyekan_extrabold, FontWeight.ExtraBold)
)

// Semantic Fintech Accents
val IncomeGreen = Color(0xFF059669)
val ExpenseRed = Color(0xFFE11D48)
val TransferBlue = Color(0xFF2563EB)
val ReceivableTeal = Color(0xFF0D9488)
val DebtOrange = Color(0xFFD97706)
val VioletAccent = Color(0xFF8B5CF6)
val GoldAccent = Color(0xFFF59E0B)

@Immutable
data class HesabPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val cardHighlightBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val incomeColor: Color,
    val expenseColor: Color,
    val receivableColor: Color,
    val debtColor: Color,
    val transferColor: Color,
    val dockBackground: Color,
    val dockActivePill: Color,
    val dockActiveIcon: Color,
    val dockInactiveIcon: Color,
    val heroPurpleStart: Color,
    val heroPurpleEnd: Color,
    val heroGoldStart: Color,
    val heroGoldEnd: Color,
    val pastelLavender: Color,
    val pastelSky: Color,
    val pastelAmber: Color,
    val pastelRose: Color,
    val pastelMint: Color
)

private val SoftPastelPalette = HesabPalette(
    isDark = false,
    background = Color(0xFFF7F5FC),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1ECFA),
    cardBorder = Color(0xFFE5DCF5),
    cardHighlightBorder = Color(0xFFD8CCF2),
    textPrimary = Color(0xFF161124),
    textSecondary = Color(0xFF56506B),
    primaryAccent = Color(0xFF6D28D9),
    secondaryAccent = Color(0xFFD97706),
    incomeColor = Color(0xFF047857),
    expenseColor = Color(0xFFDC2626),
    receivableColor = Color(0xFF0F766E),
    debtColor = Color(0xFFB45309),
    transferColor = Color(0xFF1D4ED8),
    dockBackground = Color(0xFF191030),
    dockActivePill = Color(0xFFFFFFFF),
    dockActiveIcon = Color(0xFF191030),
    dockInactiveIcon = Color(0xFFB8AFD4),
    heroPurpleStart = Color(0xFF8B5CF6),
    heroPurpleEnd = Color(0xFF6D28D9),
    heroGoldStart = Color(0xFFF59E0B),
    heroGoldEnd = Color(0xFFEA580C),
    pastelLavender = Color(0xFFEDE7FE),
    pastelSky = Color(0xFFE0F2FE),
    pastelAmber = Color(0xFFFEF3C7),
    pastelRose = Color(0xFFFEE2E2),
    pastelMint = Color(0xFFD1FAE5)
)

private val DarkBentoPalette = HesabPalette(
    isDark = true,
    background = Color(0xFF09090C),
    surface = Color(0xFF14141A),
    surfaceElevated = Color(0xFF1E1E27),
    cardBorder = Color(0xFF2B2B38),
    cardHighlightBorder = Color(0xFF3A3A4B),
    textPrimary = Color(0xFFF8F8FC),
    textSecondary = Color(0xFFA6A6BA),
    primaryAccent = Color(0xFFFF633B),
    secondaryAccent = Color(0xFFFBBF24),
    incomeColor = Color(0xFF34D399),
    expenseColor = Color(0xFFFF6E4A),
    receivableColor = Color(0xFF2DD4BF),
    debtColor = Color(0xFFFBBF24),
    transferColor = Color(0xFF60A5FA),
    dockBackground = Color(0xFF191922),
    dockActivePill = Color(0xFFFF5C35),
    dockActiveIcon = Color(0xFFFFFFFF),
    dockInactiveIcon = Color(0xFF9C9CB0),
    heroPurpleStart = Color(0xFF7C3AED),
    heroPurpleEnd = Color(0xFF5B21B6),
    heroGoldStart = Color(0xFFEA580C),
    heroGoldEnd = Color(0xFFD97706),
    pastelLavender = Color(0xFF251E3B),
    pastelSky = Color(0xFF15273B),
    pastelAmber = Color(0xFF2E2212),
    pastelRose = Color(0xFF2F191E),
    pastelMint = Color(0xFF112C24)
)

val LocalHesabPalette = staticCompositionLocalOf { SoftPastelPalette }

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 27.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 38.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 27.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = IranYekanFontFamily,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 17.sp,
        letterSpacing = 0.sp
    )
)

private val LightColors = lightColorScheme(
    primary = SoftPastelPalette.primaryAccent,
    onPrimary = Color.White,
    secondary = SoftPastelPalette.secondaryAccent,
    onSecondary = Color(0xFF1A1429),
    background = SoftPastelPalette.background,
    onBackground = SoftPastelPalette.textPrimary,
    surface = SoftPastelPalette.surface,
    onSurface = SoftPastelPalette.textPrimary,
    surfaceVariant = SoftPastelPalette.surfaceElevated,
    onSurfaceVariant = SoftPastelPalette.textSecondary,
    outline = SoftPastelPalette.cardBorder,
    error = SoftPastelPalette.expenseColor
)

private val DarkColors = darkColorScheme(
    primary = DarkBentoPalette.primaryAccent,
    onPrimary = Color.White,
    secondary = DarkBentoPalette.secondaryAccent,
    onSecondary = Color(0xFF1A1429),
    background = DarkBentoPalette.background,
    onBackground = DarkBentoPalette.textPrimary,
    surface = DarkBentoPalette.surface,
    onSurface = DarkBentoPalette.textPrimary,
    surfaceVariant = DarkBentoPalette.surfaceElevated,
    onSurfaceVariant = DarkBentoPalette.textSecondary,
    outline = DarkBentoPalette.cardBorder,
    error = DarkBentoPalette.expenseColor
)

@Composable
fun HesabKetabTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.DARK_BENTO,
    content: @Composable () -> Unit
) {
    val palette = if (themeStyle == AppThemeStyle.DARK_BENTO) DarkBentoPalette else SoftPastelPalette
    val colorScheme = if (themeStyle == AppThemeStyle.DARK_BENTO) DarkColors else LightColors

    CompositionLocalProvider(LocalHesabPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
