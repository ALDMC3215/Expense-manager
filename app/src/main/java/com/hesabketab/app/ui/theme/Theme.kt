package com.hesabketab.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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

// Semantic Fintech Accents
val IncomeGreen = Color(0xFF10B981)
val ExpenseRed = Color(0xFFFF5C35)
val TransferBlue = Color(0xFF3B82F6)
val ReceivableTeal = Color(0xFF14B8A6)
val DebtOrange = Color(0xFFF59E0B)
val VioletAccent = Color(0xFF8B5CF6)
val GoldAccent = Color(0xFFFBBF24)

@Immutable
data class HesabPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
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
    background = Color(0xFFF9F7FD),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF3EEFC),
    cardBorder = Color(0xFFE9E2F8),
    textPrimary = Color(0xFF1A1429),
    textSecondary = Color(0xFF6B6580),
    primaryAccent = Color(0xFF7C3AED),
    secondaryAccent = Color(0xFFF59E0B),
    dockBackground = Color(0xFF1D1336),
    dockActivePill = Color(0xFFFFFFFF),
    dockActiveIcon = Color(0xFF1D1336),
    dockInactiveIcon = Color(0xFFA79DC4),
    heroPurpleStart = Color(0xFF9F7AEA),
    heroPurpleEnd = Color(0xFF7C3AED),
    heroGoldStart = Color(0xFFFCD34D),
    heroGoldEnd = Color(0xFFF59E0B),
    pastelLavender = Color(0xFFF1ECFF),
    pastelSky = Color(0xFFE6F4FE),
    pastelAmber = Color(0xFFFEF5DC),
    pastelRose = Color(0xFFFCE9F3),
    pastelMint = Color(0xFFE6FAF3)
)

private val DarkBentoPalette = HesabPalette(
    isDark = true,
    background = Color(0xFF0A0A0D),
    surface = Color(0xFF141419),
    surfaceElevated = Color(0xFF1C1C24),
    cardBorder = Color(0xFF282834),
    textPrimary = Color(0xFFF5F5FA),
    textSecondary = Color(0xFF8E8EA0),
    primaryAccent = Color(0xFFFF5C35),
    secondaryAccent = Color(0xFFFBBF24),
    dockBackground = Color(0xFF181820),
    dockActivePill = Color(0xFFFF5C35),
    dockActiveIcon = Color(0xFFFFFFFF),
    dockInactiveIcon = Color(0xFF8A8A9D),
    heroPurpleStart = Color(0xFF6D28D9),
    heroPurpleEnd = Color(0xFF4C1D95),
    heroGoldStart = Color(0xFFEA580C),
    heroGoldEnd = Color(0xFFD97706),
    pastelLavender = Color(0xFF221D35),
    pastelSky = Color(0xFF162536),
    pastelAmber = Color(0xFF2D2315),
    pastelRose = Color(0xFF2D1924),
    pastelMint = Color(0xFF132A24)
)

val LocalHesabPalette = staticCompositionLocalOf { SoftPastelPalette }

fun buildAppTypography(fontFamily: FontFamily): Typography {
    return Typography(
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 40.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 23.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 19.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 16.sp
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
    val anim = tween<Color>(durationMillis = 380)

    val palette = HesabPalette(
        isDark = target.isDark,
        background = animateColorAsState(target.background, anim, label = "bg").value,
        surface = animateColorAsState(target.surface, anim, label = "surface").value,
        surfaceElevated = animateColorAsState(target.surfaceElevated, anim, label = "elev").value,
        cardBorder = animateColorAsState(target.cardBorder, anim, label = "border").value,
        textPrimary = animateColorAsState(target.textPrimary, anim, label = "tp").value,
        textSecondary = animateColorAsState(target.textSecondary, anim, label = "ts").value,
        primaryAccent = animateColorAsState(target.primaryAccent, anim, label = "pa").value,
        secondaryAccent = animateColorAsState(target.secondaryAccent, anim, label = "sa").value,
        dockBackground = animateColorAsState(target.dockBackground, anim, label = "dock").value,
        dockActivePill = animateColorAsState(target.dockActivePill, anim, label = "dockPill").value,
        dockActiveIcon = animateColorAsState(target.dockActiveIcon, anim, label = "dockAi").value,
        dockInactiveIcon = animateColorAsState(target.dockInactiveIcon, anim, label = "dockIi").value,
        heroPurpleStart = animateColorAsState(target.heroPurpleStart, anim, label = "hp1").value,
        heroPurpleEnd = animateColorAsState(target.heroPurpleEnd, anim, label = "hp2").value,
        heroGoldStart = animateColorAsState(target.heroGoldStart, anim, label = "hg1").value,
        heroGoldEnd = animateColorAsState(target.heroGoldEnd, anim, label = "hg2").value,
        pastelLavender = animateColorAsState(target.pastelLavender, anim, label = "pl").value,
        pastelSky = animateColorAsState(target.pastelSky, anim, label = "ps").value,
        pastelAmber = animateColorAsState(target.pastelAmber, anim, label = "pam").value,
        pastelRose = animateColorAsState(target.pastelRose, anim, label = "pr").value,
        pastelMint = animateColorAsState(target.pastelMint, anim, label = "pm").value
    )

    val fontFamily = when (fontStyle) {
        AppFontStyle.MIKHAK -> MikhakFontFamily
        AppFontStyle.ESTEDAD -> EstedadFontFamily
    }

    val colorScheme = if (target.isDark) {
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
            error = ExpenseRed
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
            error = ExpenseRed
        )
    }

    CompositionLocalProvider(LocalHesabPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(fontFamily),
            content = content
        )
    }
}
