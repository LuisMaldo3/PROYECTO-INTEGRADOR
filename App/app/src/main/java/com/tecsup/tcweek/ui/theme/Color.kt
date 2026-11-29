package com.tecsup.tcweek.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/*
 * Paleta VYNK: la misma identidad que la web de estudiantes y el panel de administración, ahora en claro y oscuro.
 *
 * Los tokens (VynkText, VynkMuted, VynkLine…) se leen de [TemaApp.paleta], que es estado de Compose: cuando el
 * estudiante cambia de tema, toda pantalla que use un token se vuelve a dibujar sola. Por eso son propiedades con
 * `get()` y no constantes: funcionan en composables, en Canvas y en modificadores.
 *
 * Regla de uso:
 *  - VynkNavy es la «tinta» de títulos: marino en claro, casi blanco en oscuro.
 *  - VynkBrand y VynkBrandDeep son el marino de marca fijo: cabeceras, barra superior y portadas. No cambian.
 *  - VynkSurface es el fondo de tarjetas y hojas; VynkBackground, el fondo de la pantalla.
 *  - VynkSobreTinta es el texto que va encima de VynkNavy (chips elegidos, botones oscuros).
 */

@Immutable
data class PaletaVynk(
    val oscuro: Boolean,
    val fondo: Color,
    val superficie: Color,
    val superficie2: Color,
    val superficieElevada: Color,
    val linea: Color,
    val lineaFuerte: Color,
    val tinta: Color,
    val texto: Color,
    val muted: Color,
    val subtle: Color,
    val sobreTinta: Color,
    val azul: Color,
    val azulSuave: Color,
    val celeste: Color,
    val ok: Color,
    val okSuave: Color,
    val aviso: Color,
    val avisoSuave: Color,
    val error: Color,
    val errorSuave: Color,
    val esqueleto: Color,
    val esqueletoBrillo: Color,
    val sombra: Color
)

/** Marino de marca: no cambia con el tema (la barra superior y las portadas siempre son marino Tecsup). */
val VynkBrand = Color(0xFF0B2A5B)
val VynkBrandDeep = Color(0xFF071C3F)
val VynkBrandMid = Color(0xFF123A78)
/** Texto secundario sobre fondos de marca (marino): legible en claro y oscuro. */
val VynkSobreMarca = Color(0xFFC9D8EE)

val PaletaClara = PaletaVynk(
    oscuro = false,
    fondo = Color(0xFFF3F5F9),
    superficie = Color(0xFFFFFFFF),
    superficie2 = Color(0xFFF6F8FB),
    superficieElevada = Color(0xFFFFFFFF),
    linea = Color(0xFFE2E7EF),
    lineaFuerte = Color(0xFFC9D3E1),
    tinta = Color(0xFF0B2A5B),
    texto = Color(0xFF14213D),
    muted = Color(0xFF55657E),
    subtle = Color(0xFF7D8AA0),
    sobreTinta = Color(0xFFFFFFFF),
    azul = Color(0xFF1557D0),
    azulSuave = Color(0xFFE8F0FD),
    celeste = Color(0xFF1AA9DC),
    ok = Color(0xFF12805C),
    okSuave = Color(0xFFE3F4EC),
    aviso = Color(0xFF9A5A00),
    avisoSuave = Color(0xFFFFF2D9),
    error = Color(0xFFC0322B),
    errorSuave = Color(0xFFFDECEA),
    esqueleto = Color(0xFFE7ECF3),
    esqueletoBrillo = Color(0xFFF5F7FB),
    sombra = Color(0xFF0B2A5B)
)

val PaletaOscura = PaletaVynk(
    oscuro = true,
    fondo = Color(0xFF070E1A),
    superficie = Color(0xFF0F1828),
    superficie2 = Color(0xFF152034),
    superficieElevada = Color(0xFF18243A),
    linea = Color(0xFF1F2C43),
    lineaFuerte = Color(0xFF2E3F5C),
    tinta = Color(0xFFEAF1FC),
    texto = Color(0xFFDCE5F2),
    muted = Color(0xFF9AAAC2),
    subtle = Color(0xFF7488A6),
    sobreTinta = Color(0xFF0A1424),
    azul = Color(0xFF6EA8FF),
    azulSuave = Color(0xFF14284A),
    celeste = Color(0xFF45CDF7),
    ok = Color(0xFF3FCB93),
    okSuave = Color(0xFF0E2E22),
    aviso = Color(0xFFF2B54F),
    avisoSuave = Color(0xFF33260C),
    error = Color(0xFFFF7A70),
    errorSuave = Color(0xFF3A1614),
    esqueleto = Color(0xFF162236),
    esqueletoBrillo = Color(0xFF1F2E47),
    sombra = Color(0xFF000000)
)

private val p: PaletaVynk get() = TemaApp.paleta

// Tokens del tema (claro u oscuro según la preferencia del estudiante).
val VynkNavy: Color get() = p.tinta
val VynkNavy2: Color get() = if (p.oscuro) p.texto else VynkBrandMid
val VynkBlue: Color get() = p.azul
val VynkBlueSoft: Color get() = p.azulSuave
val VynkSky: Color get() = p.celeste
val VynkTeal: Color get() = if (p.oscuro) Color(0xFF34C9A0) else Color(0xFF0F9A76)
val VynkBackground: Color get() = p.fondo
val VynkSurface: Color get() = p.superficie
val VynkSurface2: Color get() = p.superficie2
val VynkSurfaceElevada: Color get() = p.superficieElevada
val VynkLine: Color get() = p.linea
val VynkLineStrong: Color get() = p.lineaFuerte
val VynkLineFuerte: Color get() = p.lineaFuerte
val VynkText: Color get() = p.texto
val VynkMuted: Color get() = p.muted
val VynkSubtle: Color get() = p.subtle
val VynkSobreTinta: Color get() = p.sobreTinta
val VynkSkeleton: Color get() = p.esqueleto
val VynkSkeletonBrillo: Color get() = p.esqueletoBrillo
val VynkSombra: Color get() = p.sombra

val VynkOk: Color get() = p.ok
val VynkOkSoft: Color get() = p.okSuave
val VynkWarn: Color get() = p.aviso
val VynkWarnSoft: Color get() = p.avisoSuave
val VynkError: Color get() = p.error
val VynkErrorSoft: Color get() = p.errorSuave

/**
 * Tono suave de un color de acento que funciona en los dos temas: en claro un pastel, en oscuro un velo del
 * color sobre la superficie (sin «brillar» sobre el fondo oscuro).
 */
fun tonoSuave(color: Color, alfaClaro: Float = 0.12f, alfaOscuro: Float = 0.20f): Color =
    color.copy(alpha = if (p.oscuro) alfaOscuro else alfaClaro).compositeOver(p.superficie)

/** Colores de acento de cada sección de la app: iconos, chips y detalles (nunca fondos enteros). */
object ColorSeccion {
    val ACTIVIDADES: Color get() = if (p.oscuro) Color(0xFF6EA8FF) else Color(0xFF1557D0)
    val AGENDA: Color get() = if (p.oscuro) Color(0xFF34C9A0) else Color(0xFF0F8F6E)
    val PARA_TI: Color get() = if (p.oscuro) Color(0xFFA78BFA) else Color(0xFF6D3FE0)
    val ASISTENTE: Color get() = if (p.oscuro) Color(0xFF45CDF7) else Color(0xFF0B8FC0)
    val CLASIFICACION: Color get() = if (p.oscuro) Color(0xFFF2B54F) else Color(0xFFC26A00)
    val PROGRAMACION: Color get() = if (p.oscuro) Color(0xFF8B9CFF) else Color(0xFF3F4FD8)
    val PERFIL: Color get() = if (p.oscuro) Color(0xFF9AAAC2) else Color(0xFF475A78)
}

/** Color propio de cada una de las cinco áreas de Tecsup. [suave] se adapta al tema. */
class ColorArea(val fuerte: Color, private val suaveClaro: Color, val texto: Color = Color.White) {
    val suave: Color get() = if (p.oscuro) fuerte.copy(alpha = 0.22f).compositeOver(p.superficie) else suaveClaro
    override fun equals(other: Any?): Boolean = other is ColorArea && other.fuerte == fuerte && other.texto == texto
    override fun hashCode(): Int = fuerte.hashCode() * 31 + texto.hashCode()
}

private val AreaGeneral = ColorArea(Color(0xFF1557D0), Color(0xFFE8F0FD))

fun colorArea(nombre: String?): ColorArea {
    val t = java.text.Normalizer.normalize(nombre.orEmpty(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase()
    return when {
        t.isBlank() -> AreaGeneral
        "digital" in t -> ColorArea(Color(0xFFDC2626), Color(0xFFFDE3E3))                          // TD · rojo
        "electr" in t -> ColorArea(Color(0xFF1D6FE0), Color(0xFFE0EDFD))                           // Electricidad · azul
        "mecanica" in t -> ColorArea(Color(0xFFF5B700), Color(0xFFFFF4CC), Color(0xFF3A2A00))      // Mecánica · amarillo (texto oscuro)
        "quimic" in t || "mineria" in t -> ColorArea(Color(0xFF12A150), Color(0xFFDDF5E7))         // Química · verde
        "gestion" in t || "produccion" in t -> ColorArea(Color(0xFF7C3AED), Color(0xFFEDE5FD))    // DPG (por confirmar) · morado
        else -> AreaGeneral
    }
}

/** Las cinco áreas en el orden de la franja de colores. */
val AreasTecsup = listOf(
    "Gestión y Producción", "Tecnología Digital", "Minería y Procesos Químicos",
    "Electricidad y Electrónica", "Mecánica"
)

/** Azul y celeste de marca fijos: para degradados que llevan texto o íconos blancos encima (no cambian con el tema). */
val VynkAzulMarca = Color(0xFF1557D0)
val VynkCelesteMarca = Color(0xFF1AA9DC)
