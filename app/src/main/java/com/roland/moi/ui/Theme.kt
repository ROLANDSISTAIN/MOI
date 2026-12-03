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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

// ---------- Palette 2026 : noir profond (ou clair), bleu électrique, rouge néon ----------
/** Thème choisi dans Réglages. Les couleurs lisent cet état : tout l'écran se met à jour. */
object Palette {
    var light by mutableStateOf(false)
    var textScale by mutableFloatStateOf(1.15f)
    private const val PREFS = "moi_ui"

    fun load(c: Context) {
        val p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        light = p.getBoolean("light", false)
        textScale = p.getFloat("textScale", 1.15f)
    }

    fun setLight(c: Context, on: Boolean) {
        light = on
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("light", on).apply()
    }

    fun setTextScale(c: Context, v: Float) {
        textScale = v
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("textScale", v).apply()
    }
}

val Black: Color get() = if (Palette.light) Color(0xFFF6F7FB) else Color(0xFF000000)
val Surface1: Color get() = if (Palette.light) Color(0xFFFFFFFF) else Color(0xFF0C0D11)
val Surface2: Color get() = if (Palette.light) Color(0xFFEBEEF4) else Color(0xFF15171D)
val Line: Color get() = if (Palette.light) Color(0xFFD5D9E3) else Color(0xFF22252E)
val Accent = Color(0xFF007BFF)          // bleu électrique
val AccentSoft: Color get() = if (Palette.light) Color(0xFF0A5FD0) else Color(0xFF4DA3FF)
val Neon = Color(0xFFFF073A)            // rouge néon
val TextMain: Color get() = if (Palette.light) Color(0xFF0E1118) else Color(0xFFF4F6FA)
val TextDim: Color get() = if (Palette.light) Color(0xFF515868) else Color(0xFF8A90A0)
val Danger = Neon
val OnAccent = Color.White
val Success: Color get() = if (Palette.light) Color(0xFF0E9F6E) else Color(0xFF22D39A)

/** Dégradé « néon » utilisé pour les cartes mises en avant. */
val HeroBrush: Brush get() = if (Palette.light)
    Brush.linearGradient(listOf(Color(0xFFD6E6FF), Color(0xFFEEF4FF)))
else Brush.linearGradient(listOf(Color(0xFF0A2A5E), Color(0xFF050B1A)))
val GlowBorder = Brush.linearGradient(listOf(Accent, Color(0xFF7A3CFF), Neon))

private fun scheme() = if (Palette.light) lightColorScheme(
    primary = Accent, onPrimary = Color.White, secondary = AccentSoft, tertiary = Neon,
    background = Black, onBackground = TextMain, surface = Surface1, onSurface = TextMain,
    surfaceVariant = Surface2, onSurfaceVariant = TextDim,
    surfaceContainerHigh = Surface1, surfaceContainerHighest = Surface2,
    outline = Line, error = Neon,
) else darkColorScheme(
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
