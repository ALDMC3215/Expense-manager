package com.hesabketab.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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

enum class AppFontStyle(val labelFa: String) {
    MIKHAK("فونت میخک (نرم و مدرن)"),
    ESTEDAD("فونت استعداد (حرفه‌ای)")
}

val MikhakFontFamily = FontFamily(
    Font(R.font.mikhak_regular, FontWeight.Normal),
    Font(R.font.mikhak_medium, FontWeight.Medium),
    Font(R.font.mikhak_semibold, FontWeight.SemiBold),
    Font(R.font.mikhak_bold, FontWeight.Bold),
    Font(R.font.mikhak_extrabold, FontWeight.ExtraBold)
)

val EstedadFontFamily = FontFamily(
    Font(R.font.estedad_regular, FontWeight.Normal),
    Font(R.font.estedad_medium, FontWeight.Medium),
    Font(R.font.estedad_bold, FontWeight.Bold),
    Font(R.font.estedad_bold, FontWeight.ExtraBold)
)

// Base Semantic Fintech Accents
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
    cardHighlightBorder = Color(0xFFFFFFFF),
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

fun buildAppTypography(fontFamily: FontFamily): Typography {
    return Typography(
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 38.sp,
            letterSpacing = 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 27.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 23.sp,
            letterSpacing = 0.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 22.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            letterSpacing = 0.sp
        )
    )
}

@Composable
fun HesabKetabTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.DARK_BENTO,
    fontStyle: AppFontStyle = AppFontStyle.MIKHAK,
    content: @Composable () -> Unit
) {
    val target = if (themeStyle == AppThemeStyle.DARK_BENTO) DarkBentoPalette else SoftPastelPalette
    val anim = remember { tween<Color>(durationMillis = 280, easing = FastOutSlowInEasing) }

    val bg = animateColorAsState(target.background, anim, label = "bg").value
    val surface = animateColorAsState(target.surface, anim, label = "surface").value
    val surfaceElev = animateColorAsState(target.surfaceElevated, anim, label = "elev").value
    val border = animateColorAsState(target.cardBorder, anim, label = "border").value
    val hiBorder = animateColorAsState(target.cardHighlightBorder, anim, label = "hiBorder").value
    val textPri = animateColorAsState(target.textPrimary, anim, label = "tp").value
    val textSec = animateColorAsState(target.textSecondary, anim, label = "ts").value
    val priAccent = animateColorAsState(target.primaryAccent, anim, label = "pa").value
    val secAccent = animateColorAsState(target.secondaryAccent, anim, label = "sa").value

    val palette = remember(
        target.isDark, bg, surface, surfaceElev, border, hiBorder, textPri, textSec, priAccent, secAccent
    ) {
        target.copy(
            background = bg,
            surface = surface,
            surfaceElevated = surfaceElev,
            cardBorder = border,
            cardHighlightBorder = hiBorder,
            textPrimary = textPri,
            textSecondary = textSec,
            primaryAccent = priAccent,
            secondaryAccent = secAccent
        )
    }

    val fontFamily = when (fontStyle) {
        AppFontStyle.MIKHAK -> MikhakFontFamily
        AppFontStyle.ESTEDAD -> EstedadFontFamily
    }
    val typography = remember(fontFamily) { buildAppTypography(fontFamily) }

    val colorScheme = remember(target.isDark, palette) {
        if (target.isDark) {
            darkColorScheme(
                primary = palette.primaryAccent,
                onPrimary = Color.White,
                secondary = palette.secondaryAccent,
                onSecondary = Color(0xFF1A1429),
                background = palette.background,
                onBackground = palette.textPrimary,
                surface = palette.surface,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSecondary,
                outline = palette.cardBorder,
                error = palette.expenseColor
            )
        } else {
            lightColorScheme(
                primary = palette.primaryAccent,
                onPrimary = Color.White,
                secondary = palette.secondaryAccent,
                onSecondary = Color(0xFF1A1429),
                background = palette.background,
                onBackground = palette.textPrimary,
                surface = palette.surface,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.surfaceElevated,
                onSurfaceVariant = palette.textSecondary,
                outline = palette.cardBorder,
                error = palette.expenseColor
            )
        }
    }

    CompositionLocalProvider(LocalHesabPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
