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
    SOFT_PASTEL("روشن مدرن (بنفش)"),
    DARK_BENTO("شب مدرن (دارک)")
}

val IranYekanFontFamily = FontFamily(
    Font(R.font.iranyekan_light, FontWeight.Light),
    Font(R.font.iranyekan_regular, FontWeight.Normal),
    Font(R.font.iranyekan_medium, FontWeight.Medium),
    Font(R.font.iranyekan_medium, FontWeight.SemiBold),
    Font(R.font.iranyekan_bold, FontWeight.Bold),
    Font(R.font.iranyekan_extrabold, FontWeight.ExtraBold)
)

// Semantic FinTech Accents aligned with modern purple aesthetic
val IncomeGreen = Color(0xFF15803D)
val ExpenseRed = Color(0xFFE11D48)
val TransferBlue = Color(0xFF4F46E5)
val ReceivableTeal = Color(0xFF0F766E)
val DebtOrange = Color(0xFFD97706)
val VioletAccent = Color(0xFF6938EF)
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
    background = Color(0xFFF6F5FB),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1ECFE),
    cardBorder = Color(0xFFEAE5F7),
    cardHighlightBorder = Color(0xFFD6CAFA),
    textPrimary = Color(0xFF17132B),
    textSecondary = Color(0xFF76708E),
    primaryAccent = Color(0xFF6938EF),
    secondaryAccent = Color(0xFF8B5CF6),
    incomeColor = Color(0xFF15803D),
    expenseColor = Color(0xFFE11D48),
    receivableColor = Color(0xFF0F766E),
    debtColor = Color(0xFFD97706),
    transferColor = Color(0xFF4F46E5),
    dockBackground = Color(0xFFFFFFFF),
    dockActivePill = Color(0xFF6938EF),
    dockActiveIcon = Color(0xFF6938EF),
    dockInactiveIcon = Color(0xFF8B84A3),
    heroPurpleStart = Color(0xFF7E52FF),
    heroPurpleEnd = Color(0xFF5324D4),
    heroGoldStart = Color(0xFF9E77ED),
    heroGoldEnd = Color(0xFF6938EF),
    pastelLavender = Color(0xFFEFEAFE),
    pastelSky = Color(0xFFE0F2FE),
    pastelAmber = Color(0xFFFEF3C7),
    pastelRose = Color(0xFFFEE2E2),
    pastelMint = Color(0xFFDCFCE7)
)

private val DarkBentoPalette = HesabPalette(
    isDark = true,
    background = Color(0xFF0D0B16),
    surface = Color(0xFF161323),
    surfaceElevated = Color(0xFF211C33),
    cardBorder = Color(0xFF2C2643),
    cardHighlightBorder = Color(0xFF44396B),
    textPrimary = Color(0xFFF8F7FC),
    textSecondary = Color(0xFFA7A0C0),
    primaryAccent = Color(0xFF845EF7),
    secondaryAccent = Color(0xFFA78BFA),
    incomeColor = Color(0xFF34D399),
    expenseColor = Color(0xFFFB7185),
    receivableColor = Color(0xFF2DD4BF),
    debtColor = Color(0xFFFBBF24),
    transferColor = Color(0xFF818CF8),
    dockBackground = Color(0xFF161323),
    dockActivePill = Color(0xFF845EF7),
    dockActiveIcon = Color(0xFFA78BFA),
    dockInactiveIcon = Color(0xFF7E7799),
    heroPurpleStart = Color(0xFF845EF7),
    heroPurpleEnd = Color(0xFF4E26C8),
    heroGoldStart = Color(0xFF9E77ED),
    heroGoldEnd = Color(0xFF5F33E1),
    pastelLavender = Color(0xFF261F3E),
    pastelSky = Color(0xFF17273C),
    pastelAmber = Color(0xFF2D2313),
    pastelRose = Color(0xFF321A24),
    pastelMint = Color(0xFF122C21)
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
