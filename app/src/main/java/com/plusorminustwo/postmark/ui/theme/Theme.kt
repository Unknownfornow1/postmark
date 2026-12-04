package com.plusorminustwo.postmark.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plusorminustwo.postmark.R
import com.plusorminustwo.postmark.domain.customization.ColorMath
import com.plusorminustwo.postmark.domain.customization.ContactPalette
import com.plusorminustwo.postmark.domain.customization.FontFamilyPreference
import com.plusorminustwo.postmark.domain.customization.ThemePreference

// ── Brand colors (dark) ──────────────────────────────────────────────────────
// ── Material You brand palette ────────────────────────────────────────────────

// Dark surfaces
private val BgPrimary = Color(0xFF10141B)
private val BgSecondary = Color(0xFF171D26)
private val BgTertiary = Color(0xFF242D39)

// Light surfaces
private val LightBgPrimary = Color(0xFFF5F7FC)

// Text colours
private val TextPrimary = Color(0xFFE6EAF2)
private val TextSecondary = Color(0xFFB8C2D2)

// Coordinated dark-theme accents
private val AccentBlue = Color(0xFFA8C7FA)
private val AccentGreen = Color(0xFF8BD5C2)
private val AccentPurple = Color(0xFFD0B8F4)

// Coordinated light-theme accents
private val LightAccentBlue = Color(0xFF315F9B)
private val LightAccentGreen = Color(0xFF27685B)
private val LightAccentPurple = Color(0xFF70509A)

// Dark-theme tonal containers
private val ContactBlueBg = Color(0xFF29496D)
private val ContactGreenBg = Color(0xFF173D37)
private val ContactPurpleBg = Color(0xFF3A2B52)

// ── Material 3 dark color scheme ─────────────────────────────────────────────

private val DarkColorScheme = darkColorScheme(
    background = BgPrimary,
    surface = BgSecondary,
    surfaceVariant = BgTertiary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,

    primary = AccentBlue,
    onPrimary = Color(0xFF10243D),
    primaryContainer = ContactBlueBg,
    onPrimaryContainer = Color(0xFFD8E6FF),

    secondary = AccentGreen,
    onSecondary = Color(0xFF082D27),
    secondaryContainer = ContactGreenBg,
    onSecondaryContainer = Color(0xFFC5F1E5),

    tertiary = AccentPurple,
    onTertiary = Color(0xFF24143B),
    tertiaryContainer = ContactPurpleBg,
    onTertiaryContainer = Color(0xFFEBDDFF),

    outline = Color(0xFF536171),
    outlineVariant = Color(0xFF354252),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),

    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6EAF2),
    inverseOnSurface = Color(0xFF242B35),
    inversePrimary = LightAccentBlue,
)

// ── Material 3 light color scheme ────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    background = LightBgPrimary,
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9EEF6),
    onBackground = Color(0xFF191D25),
    onSurface = Color(0xFF191D25),
    onSurfaceVariant = Color(0xFF465365),

    primary = LightAccentBlue,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE8F8),
    onPrimaryContainer = Color(0xFF183B68),

    secondary = LightAccentGreen,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5EEE7),
    onSecondaryContainer = Color(0xFF164D42),

    tertiary = LightAccentPurple,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEBDDFA),
    onTertiaryContainer = Color(0xFF4D326F),

    outline = Color(0xFF737F90),
    outlineVariant = Color(0xFFD8DFE9),

    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),

    inverseSurface = Color(0xFF2A303A),
    inverseOnSurface = Color(0xFFF0F2F8),
    inversePrimary = AccentBlue,
)

// ── Postmark Material You shape foundation ───────────────────────────────────

private val PostmarkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ── Postmark typography foundation ───────────────────────────────────────────

private fun createPostmarkTypography(): Typography {
    val base = Typography()

    return base.copy(
        displayLarge = base.displayLarge.copy(
            fontSize = 57.sp,
            lineHeight = 64.sp,
            letterSpacing = (-0.25).sp,
            fontWeight = FontWeight.Normal
        ),
        displayMedium = base.displayMedium.copy(
            fontSize = 45.sp,
            lineHeight = 52.sp,
            fontWeight = FontWeight.Normal
        ),
        displaySmall = base.displaySmall.copy(
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Normal
        ),
        headlineLarge = base.headlineLarge.copy(
            fontSize = 32.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.SemiBold
        ),
        headlineMedium = base.headlineMedium.copy(
            fontSize = 28.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.SemiBold
        ),
        headlineSmall = base.headlineSmall.copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleLarge = base.titleLarge.copy(
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleMedium = base.titleMedium.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleSmall = base.titleSmall.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold
        ),
        bodyLarge = base.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.3.sp
        ),
        bodyMedium = base.bodyMedium.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.2.sp
        ),
        bodySmall = base.bodySmall.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.3.sp
        ),
        labelLarge = base.labelLarge.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold
        ),
        labelMedium = base.labelMedium.copy(
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium
        ),
        labelSmall = base.labelSmall.copy(
            fontSize = 11.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium
        )
    )
}

// ── Theme entry point ─────────────────────────────────────────────────────────

@Composable
fun PostmarkTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    fontFamilyPreference: FontFamilyPreference = FontFamilyPreference.SYSTEM,
    useDynamicColor: Boolean = false,
    appAccentArgb: Int? = null,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.ALWAYS_DARK  -> true
        ThemePreference.ALWAYS_LIGHT -> false
        ThemePreference.SYSTEM       -> isSystemInDarkTheme()
    }
    val useDynamic = shouldUseDynamicColor(useDynamicColor, Build.VERSION.SDK_INT)
    val baseColorScheme = if (useDynamic) {
        val context = LocalContext.current
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (useDark) DarkColorScheme else LightColorScheme
    }
    // Phase I: a global app accent overrides only the primary color family, and only
    // when Material You isn't already driving the palette — Phase G's dynamic color
    // wins outright (see shouldUseDynamicColor's doc). remember mirrors the Phase D
    // typography rebuild below: applyAppAccent's legibility walk is cheap but there's
    // no reason to redo it every recomposition when its inputs haven't changed.
    val colorScheme = if (!useDynamic && appAccentArgb != null) {
        remember(baseColorScheme, appAccentArgb, useDark) {
            applyAppAccent(baseColorScheme, appAccentArgb, useDark)
        }
    } else {
        baseColorScheme
    }
    val fontFamily = fontFamilyPreference.toFontFamilyOrNull()

        val baseTypography = remember {
        createPostmarkTypography()
    }

    if (fontFamily == null) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = baseTypography,
            shapes = PostmarkShapes,
            content = content
        )
    } else {
        val typography = remember(fontFamily, baseTypography) {
            applyFontFamily(baseTypography, fontFamily)
        }

            MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = PostmarkShapes,
            content = content
        )
    }
}
/** Pure decision for whether [PostmarkTheme] should build a dynamic (wallpaper-derived)
 *  color scheme: the user must have opted in AND the device must be API 31+ (Android 12),
 *  the minimum SDK level `dynamicDarkColorScheme`/`dynamicLightColorScheme` support. This
 *  is the single gate — [PostmarkTheme] has no other SDK_INT check for dynamic color. */
fun shouldUseDynamicColor(enabled: Boolean, sdkInt: Int): Boolean =
    enabled && sdkInt >= Build.VERSION_CODES.S

/**
 * Overrides only the primary color family on [scheme] with [accentArgb] — the Phase I
 * global app accent. Mirrors [ContactPalette]'s sent-bubble derivation (vivid
 * container, white/black-by-contrast content) so an app-accent-tinted sent bubble
 * with no per-thread override reads exactly like any other accented bubble. Every
 * other role on [scheme] — secondary/tertiary/background/surface/error/etc. — passes
 * through unchanged. Callers are responsible for the Material You gate (this function
 * has no dynamic-color awareness of its own — see [shouldUseDynamicColor]).
 *
 * - `primary`/`primaryContainer` become [accentArgb], first guarded through
 *   [ColorMath.adjustAccentForBackground] against [scheme]'s own `background` so a
 *   pathological accent (e.g. one that matches the background almost exactly) never
 *   visually vanishes.
 * - `onPrimary`/`onPrimaryContainer` become white or black, whichever contrasts that
 *   (possibly-adjusted) accent more, via [ContactPalette.onBubbleContentColor].
 * - `inversePrimary` nudges the ORIGINAL, unadjusted [accentArgb] against the OTHER
 *   theme's background constant — inversePrimary's whole purpose is rendering on the
 *   opposite theme's surfaces (e.g. a Snackbar action button), so it needs its own
 *   guard against that other background, not the current scheme's.
 */
fun applyAppAccent(scheme: ColorScheme, accentArgb: Int, isDark: Boolean): ColorScheme {
    val pair = ContactPalette.deriveAccentPair(accentArgb, scheme.background.toArgb(), isDark)
    val accent = Color(pair.containerArgb)
    val onAccent = Color(pair.contentArgb)
    val inverseBackgroundArgb = (if (isDark) LightBgPrimary else BgPrimary).toArgb()
    val inversePrimary = Color(ColorMath.adjustAccentForBackground(accentArgb, inverseBackgroundArgb))
    return scheme.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent,
        onPrimaryContainer = onAccent,
        inversePrimary = inversePrimary
    )
}

/** True when the resolved app theme is dark — compares background luminance rather than
 *  the raw system setting, so it reflects [ThemePreference.ALWAYS_DARK]/[ThemePreference.ALWAYS_LIGHT]
 *  overrides too, not just SYSTEM. */
@Composable
fun isAppInDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

// ── Bundled typefaces ────────────────────────────────────────────────────────
// All OFL; license texts live in docs/font-licenses/. Every family except Poppins ships
// as a single VARIABLE font file, so one resource covers every weight: each registration
// pins the same file to a different `wght` axis value. That needs API 26 for the platform
// to honour the variation settings, which is exactly this app's minSdk — no fallback path.
//
// The four weights registered are the ones Material 3's Typography actually asks for
// (W400 body/headline, W500 title/label) plus W600/W700 for emphasis; without them the
// platform would synthesize a slanted-and-smeared bold instead of using the real design.
// Poppins has no variable release, so it ships static Regular + Bold — Compose resolves
// its W500/W600 requests to the nearest real weight rather than faking one.

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) =
    Font(resId, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

private fun variableFamily(resId: Int) = FontFamily(
    variableFont(resId, FontWeight.Normal),
    variableFont(resId, FontWeight.Medium),
    variableFont(resId, FontWeight.SemiBold),
    variableFont(resId, FontWeight.Bold)
)

private val InterFamily by lazy { variableFamily(R.font.inter) }
private val NunitoFamily by lazy { variableFamily(R.font.nunito) }
private val LoraFamily by lazy { variableFamily(R.font.lora) }
private val PlayfairDisplayFamily by lazy { variableFamily(R.font.playfair_display) }
private val JetBrainsMonoFamily by lazy { variableFamily(R.font.jetbrains_mono) }
private val PoppinsFamily by lazy {
    FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_bold, FontWeight.Bold)
    )
}

/** Maps [FontFamilyPreference] to the Compose [FontFamily] it applies; SYSTEM applies
 *  none (the platform default), so callers skip building a custom [Typography]. */
fun FontFamilyPreference.toFontFamilyOrNull(): FontFamily? = when (this) {
    FontFamilyPreference.SYSTEM           -> null
    FontFamilyPreference.SERIF            -> FontFamily.Serif
    FontFamilyPreference.MONOSPACE        -> FontFamily.Monospace
    FontFamilyPreference.INTER            -> InterFamily
    FontFamilyPreference.POPPINS          -> PoppinsFamily
    FontFamilyPreference.NUNITO           -> NunitoFamily
    FontFamilyPreference.LORA             -> LoraFamily
    FontFamilyPreference.PLAYFAIR_DISPLAY -> PlayfairDisplayFamily
    FontFamilyPreference.JETBRAINS_MONO   -> JetBrainsMonoFamily
}

/** Copies [typography]'s 15 M3 text styles with [fontFamily] applied to each. */
private fun applyFontFamily(typography: Typography, fontFamily: FontFamily): Typography = typography.copy(
    displayLarge   = typography.displayLarge.copy(fontFamily = fontFamily),
    displayMedium  = typography.displayMedium.copy(fontFamily = fontFamily),
    displaySmall   = typography.displaySmall.copy(fontFamily = fontFamily),
    headlineLarge  = typography.headlineLarge.copy(fontFamily = fontFamily),
    headlineMedium = typography.headlineMedium.copy(fontFamily = fontFamily),
    headlineSmall  = typography.headlineSmall.copy(fontFamily = fontFamily),
    titleLarge     = typography.titleLarge.copy(fontFamily = fontFamily),
    titleMedium    = typography.titleMedium.copy(fontFamily = fontFamily),
    titleSmall     = typography.titleSmall.copy(fontFamily = fontFamily),
    bodyLarge      = typography.bodyLarge.copy(fontFamily = fontFamily),
    bodyMedium     = typography.bodyMedium.copy(fontFamily = fontFamily),
    bodySmall      = typography.bodySmall.copy(fontFamily = fontFamily),
    labelLarge     = typography.labelLarge.copy(fontFamily = fontFamily),
    labelMedium    = typography.labelMedium.copy(fontFamily = fontFamily),
    labelSmall     = typography.labelSmall.copy(fontFamily = fontFamily),
)
