package com.tecsup.tcweek.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.ui.theme.Archivo
import com.tecsup.tcweek.ui.theme.AreasTecsup
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkBrandDeep
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.colorArea
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Entrada animada de TC Week (≈2,4 s). Coreografía:
 *  1. «TC» y «WEEK» suben y aparecen, una palabra tras otra.
 *  2. La franja de las cinco áreas se llena de izquierda a derecha.
 *  3. Aparece «Tecsup · VYNK» y todo se desvanece hacia el login (o al Inicio si ya hay sesión).
 * Tocar la pantalla no hace falta: avanza sola.
 */
@Composable
fun EntradaScreen(onTerminar: () -> Unit) {
    val terminar by rememberUpdatedState(onTerminar)
    val tc = remember { Animatable(0f) }
    val week = remember { Animatable(0f) }
    val franja = remember { Animatable(0f) }
    val firma = remember { Animatable(0f) }
    val salida = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val suave = tween<Float>(520, easing = FastOutSlowInEasing)
        launch { tc.animateTo(1f, suave) }
        delay(160)
        launch { week.animateTo(1f, suave) }
        delay(420)
        launch { franja.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        delay(450)
        firma.animateTo(1f, tween(400))
        delay(650)
        salida.animateTo(0f, tween(280))
        terminar()
    }

    // Destellos lentos de fondo (mismo lenguaje que la portada del Inicio).
    val deriva by rememberInfiniteTransition(label = "entrada").animateFloat(
        0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse), label = "deriva"
    )

    Box(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(VynkBrandDeep, VynkBrand, Color(0xFF16468F)), Offset.Zero, Offset(900f, 2000f)))
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(listOf(VynkCelesteMarca.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(size.width * (0.85f - 0.15f * deriva), size.height * 0.22f), radius = size.width * 0.8f),
                    radius = size.width * 0.8f, center = Offset(size.width * (0.85f - 0.15f * deriva), size.height * 0.22f)
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFF7C3AED).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * (0.1f + 0.1f * deriva), size.height * 0.85f), radius = size.width * 0.7f),
                    radius = size.width * 0.7f, center = Offset(size.width * (0.1f + 0.1f * deriva), size.height * 0.85f)
                )
            }
            .graphicsLayer { alpha = salida.value }
            .semantics { contentDescription = "TC Week, cargando" },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Palabra("TC", tc.value, Color.White)
                Spacer(Modifier.width(12.dp))
                Palabra("WEEK", week.value, VynkCelesteMarca)
            }
            Spacer(Modifier.height(18.dp))
            // Franja de áreas que se llena.
            Row(
                Modifier.width(220.dp).height(5.dp).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Row(Modifier.fillMaxWidth(franja.value).height(5.dp)) {
                    AreasTecsup.forEach { area ->
                        Box(Modifier.weight(1f).height(5.dp).background(colorArea(area).fuerte))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "SEMANA DE ACTIVIDADES TECSUP",
                color = VynkSobreMarca, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.graphicsLayer { alpha = franja.value }
            )
        }
        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp)
                .graphicsLayer { alpha = firma.value; translationY = (1f - firma.value) * 16f },
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Text("con", color = VynkSobreMarca, fontSize = 12.sp)
            Text(
                "VYNK", color = Color.White, fontFamily = Archivo, fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp, letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun Palabra(texto: String, progreso: Float, color: Color) {
    Text(
        texto,
        color = color,
        fontFamily = Archivo,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 52.sp,
        letterSpacing = (-1).sp,
        modifier = Modifier.graphicsLayer {
            alpha = progreso
            translationY = (1f - progreso) * 40f
            val escala = 0.92f + 0.08f * progreso
            scaleX = escala; scaleY = escala
        }
    )
}
