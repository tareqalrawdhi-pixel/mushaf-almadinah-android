package alrawdhi.musahafmadina.ui.theme

import alrawdhi.musahafmadina.data.model.ReadingThemeMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

data class MushafVisualTokens(
    val pageBackground: Color,
    val pageInk: Color,
    val frameGold: Color,
    val highlightFill: Color,
    val highlightStroke: Color,
    val toolbarSurface: Color,
    val isDark: Boolean
)

val LocalMushafTokens = staticCompositionLocalOf {
    MushafVisualTokens(
        pageBackground = ParchmentBg,
        pageInk = ParchmentInk,
        frameGold = AntiqueGold,
        highlightFill = Color(0x40D4AF37),
        highlightStroke = AntiqueGold,
        toolbarSurface = ParchmentSurface.copy(alpha = 0.96f),
        isDark = false
    )
}

private val ParchmentColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldPrimary,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = Color(0xFF4A3508),
    background = ParchmentBg,
    onBackground = ParchmentInk,
    surface = ParchmentSurface,
    onSurface = ParchmentInk,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = ParchmentSecondaryInk,
    outline = ParchmentOutline
)

private val SepiaColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFCBB0),
    onPrimaryContainer = SepiaPrimary,
    secondary = SepiaGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7D3A6),
    onSecondaryContainer = Color(0xFF422E09),
    background = SepiaBg,
    onBackground = SepiaInk,
    surface = SepiaSurface,
    onSurface = SepiaInk,
    surfaceVariant = SepiaSurfaceVariant,
    onSurfaceVariant = SepiaSecondaryInk,
    outline = SepiaOutline
)

private val NightColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF06251C),
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightPrimary,
    secondary = NightGold,
    onSecondary = Color(0xFF281E04),
    secondaryContainer = Color(0xFF332912),
    onSecondaryContainer = NightGold,
    background = NightBg,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightSecondaryInk,
    outline = NightOutline
)

private val MushafShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun MushafTheme(
    themeMode: ReadingThemeMode = ReadingThemeMode.SEPIA,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ReadingThemeMode.PARCHMENT -> ParchmentColorScheme
        ReadingThemeMode.SEPIA -> SepiaColorScheme
        ReadingThemeMode.NIGHT -> NightColorScheme
    }

    val tokens = when (themeMode) {
        ReadingThemeMode.PARCHMENT -> MushafVisualTokens(
            pageBackground = ParchmentBg,
            pageInk = ParchmentInk,
            frameGold = AntiqueGold,
            highlightFill = Color(0x45D4AF37),
            highlightStroke = AntiqueGold,
            toolbarSurface = ParchmentSurface.copy(alpha = 0.96f),
            isDark = false
        )
        ReadingThemeMode.SEPIA -> MushafVisualTokens(
            pageBackground = SepiaBg,
            pageInk = SepiaInk,
            frameGold = SepiaGold,
            highlightFill = Color(0x45C8962C),
            highlightStroke = SepiaGold,
            toolbarSurface = SepiaSurface.copy(alpha = 0.96f),
            isDark = false
        )
        ReadingThemeMode.NIGHT -> MushafVisualTokens(
            pageBackground = NightBg,
            pageInk = NightInk,
            frameGold = NightGold,
            highlightFill = Color(0x42D4AF5A),
            highlightStroke = NightGold,
            toolbarSurface = NightSurface.copy(alpha = 0.96f),
            isDark = true
        )
    }

    CompositionLocalProvider(LocalMushafTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MushafTypography,
            shapes = MushafShapes,
            content = content
        )
    }
}
