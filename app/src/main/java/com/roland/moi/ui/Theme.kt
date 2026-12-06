package com.roland.moi.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roland.moi.R

// ---------- Thèmes de couleur : tous colorés, au choix dans Réglages ----------
class Theme(
    val name: String, val bg: Long, val s1: Long, val s2: Long, val line: Long,
    val accent: Long, val soft: Long, val text: Long, val dim: Long, val success: Long,
    val heroA: Long, val heroB: Long,
)

val THEMES = listOf(
    Theme("Émeraude", 0xFF06302E, 0xFF0D4540, 0xFF145A52, 0xFF1F7468, 0xFFFF6B57, 0xFFFFB199, 0xFFF2FFF9, 0xFF9FD1C3, 0xFF7CF2C0, 0xFF0F6B5E, 0xFF0A3F3A),
    Theme("Océan", 0xFF0B1240, 0xFF16206B, 0xFF1F2C8A, 0xFF3345B0, 0xFFFF4FA3, 0xFFFFA6D2, 0xFFF3F6FF, 0xFFA3B0F0, 0xFF5BF0B5, 0xFF3A2AA8, 0xFF121A6B),
    Theme("Rubis", 0xFF35081F, 0xFF4D0F2E, 0xFF671742, 0xFF8A2A5C, 0xFFF2551D, 0xFFFFB07A, 0xFFFFF4F8, 0xFFE0A3BE, 0xFF7CF2C0, 0xFF9B1F5B, 0xFF4A0B2B),
)

/** Le thème choisi. Les couleurs lisent cet état : tout l'écran se met à jour. */
object Palette {
    var index by mutableIntStateOf(0)
    var textScale by mutableFloatStateOf(1.15f)
    private const val PREFS = "moi_ui"
    val current: Theme get() = THEMES[index.coerceIn(0, THEMES.lastIndex)]

    fun load(c: Context) {
        val p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        index = p.getInt("theme", 0)
        textScale = p.getFloat("textScale", 1.15f)
    }

    fun setTheme(c: Context, i: Int) {
        index = i
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("theme", i).apply()
    }

    fun setTextScale(c: Context, v: Float) {
        textScale = v
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("textScale", v).apply()
    }
}

val Black: Color get() = Color(Palette.current.bg)
val Surface1: Color get() = Color(Palette.current.s1)
val Surface2: Color get() = Color(Palette.current.s2)
val Line: Color get() = Color(Palette.current.line)
val Accent: Color get() = Color(Palette.current.accent)
val AccentSoft: Color get() = Color(Palette.current.soft)
val Neon = Color(0xFFFF073A)            // rouge néon (urgence)
val TextMain: Color get() = Color(Palette.current.text)
val TextDim: Color get() = Color(Palette.current.dim)
val Danger = Neon
val OnAccent = Color.White
val Success: Color get() = Color(Palette.current.success)

/** Dégradé des cartes mises en avant. */
val HeroBrush: Brush get() = Brush.linearGradient(listOf(Color(Palette.current.heroA), Color(Palette.current.heroB)))
val GlowBorder: Brush get() = Brush.linearGradient(listOf(Accent, AccentSoft, Neon))

private fun scheme() = darkColorScheme(
    primary = Accent, onPrimary = Color.White, secondary = AccentSoft, tertiary = Neon,
    background = Black, onBackground = TextMain, surface = Surface1, onSurface = TextMain,
    surfaceVariant = Surface2, onSurfaceVariant = TextDim,
    surfaceContainerHigh = Surface1, surfaceContainerHighest = Surface2,
    outline = Line, error = Neon,
)

/** Police des titres et des chiffres : Space Grotesk. */
val Display = FontFamily(
    Font(R.font.grotesk_regular, FontWeight.Normal),
    Font(R.font.grotesk_medium, FontWeight.Medium),
    Font(R.font.grotesk_medium, FontWeight.SemiBold),
    Font(R.font.grotesk_bold, FontWeight.Bold),
)

private val typography = Typography().let { t ->
    t.copy(
        displayLarge = t.displayLarge.copy(fontFamily = Display),
        displayMedium = t.displayMedium.copy(fontFamily = Display),
        displaySmall = t.displaySmall.copy(fontFamily = Display),
        headlineLarge = t.headlineLarge.copy(fontFamily = Display),
        headlineMedium = t.headlineMedium.copy(fontFamily = Display),
        headlineSmall = t.headlineSmall.copy(fontFamily = Display),
        titleLarge = t.titleLarge.copy(fontFamily = Display),
    )
}

@Composable
fun MoiTheme(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale * Palette.textScale)) {
        MaterialTheme(colorScheme = scheme(), typography = typography, content = content)
    }
}

/** Style des grands titres d'écran. */
val TitleStyle = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = (-0.5).sp, color = TextMain)

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Surface1, RoundedCornerShape(22.dp))
            .border(BorderStroke(1.dp, Line), RoundedCornerShape(22.dp))
            .padding(18.dp),
        content = content,
    )
}

/** Carte mise en avant : fond bleu nuit et liseré néon. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(HeroBrush, RoundedCornerShape(24.dp))
            .border(BorderStroke(1.dp, GlowBorder), RoundedCornerShape(24.dp))
            .padding(20.dp),
        content = content,
    )
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = AccentSoft,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = Display,
    )
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Accent, contentColor = Color.White,
            disabledContainerColor = Surface2, disabledContentColor = TextDim,
        ),
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontFamily = Display, fontSize = 15.sp, modifier = Modifier.padding(vertical = 5.dp)) }
}

/** Bouton d'urgence rouge néon. */
@Composable
fun NeonButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Color.White),
    ) { Text(text, fontWeight = FontWeight.Bold, fontFamily = Display, fontSize = 15.sp, modifier = Modifier.padding(vertical = 5.dp)) }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, color: Color = TextMain, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
    ) { Text(text, fontFamily = Display, fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 5.dp)) }
}
