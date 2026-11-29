package com.tecsup.tcweek.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Paleta VYNK propia: la app siempre usa los colores de la marca, sin tonos dinámicos del teléfono.
private fun esquemaClaro(c: PaletaVynk): ColorScheme = lightColorScheme(
    primary = c.azul,
    onPrimary = Color.White,
    primaryContainer = c.azulSuave,
    onPrimaryContainer = c.tinta,
    secondary = c.tinta,
    onSecondary = c.sobreTinta,
    secondaryContainer = Color(0xFFE3EAF5),
    onSecondaryContainer = c.tinta,
    tertiary = c.celeste,
    onTertiary = Color.White,
    background = c.fondo,
    onBackground = c.texto,
    surface = c.superficie,
    onSurface = c.texto,
    surfaceVariant = c.superficie2,
    onSurfaceVariant = c.muted,
    surfaceContainerLowest = c.superficie,
    surfaceContainerLow = c.superficie,
    surfaceContainer = c.superficie,
    surfaceContainerHigh = c.superficie2,
    surfaceContainerHighest = c.superficie2,
    inverseSurface = VynkBrand,
    inverseOnSurface = Color.White,
    outline = c.lineaFuerte,
    outlineVariant = c.linea,
    error = c.error,
    errorContainer = c.errorSuave,
    scrim = Color(0x99071C3F)
)

private fun esquemaOscuro(c: PaletaVynk): ColorScheme = darkColorScheme(
    primary = c.azul,
    onPrimary = c.sobreTinta,
    primaryContainer = c.azulSuave,
    onPrimaryContainer = c.tinta,
    secondary = c.tinta,
    onSecondary = c.sobreTinta,
    secondaryContainer = c.superficie2,
    onSecondaryContainer = c.tinta,
    tertiary = c.celeste,
    onTertiary = c.sobreTinta,
    background = c.fondo,
    onBackground = c.texto,
    surface = c.superficie,
    onSurface = c.texto,
    surfaceVariant = c.superficie2,
    onSurfaceVariant = c.muted,
    surfaceContainerLowest = c.fondo,
    surfaceContainerLow = c.superficie,
    surfaceContainer = c.superficie,
    surfaceContainerHigh = c.superficieElevada,
    surfaceContainerHighest = c.superficieElevada,
    inverseSurface = c.tinta,
    inverseOnSurface = c.sobreTinta,
    outline = c.lineaFuerte,
    outlineVariant = c.linea,
    error = c.error,
    onError = c.sobreTinta,
    errorContainer = c.errorSuave,
    scrim = Color(0xB3000000)
)

private val VynkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Tema de VYNK. El modo (sistema, claro u oscuro) lo decide [TemaApp]; [darkTheme] permite forzarlo en vistas
 * previas.
 */
@Composable
fun TCWeekTheme(
    darkTheme: Boolean = TemaApp.oscuro,
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val paleta = if (darkTheme) PaletaOscura else PaletaClara
    MaterialTheme(
        colorScheme = if (darkTheme) esquemaOscuro(paleta) else esquemaClaro(paleta),
        typography = Typography,
        shapes = VynkShapes,
        content = content
    )
}
