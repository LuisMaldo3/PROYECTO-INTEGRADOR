package com.tecsup.tcweek.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.domain.FiltrosCatalogo
import com.tecsup.tcweek.domain.Franja
import com.tecsup.tcweek.domain.OpcionesFiltro
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkText
import com.tecsup.tcweek.ui.theme.colorArea
import java.text.Normalizer

/** Tipo de actividad, igual que el filtro «Tipo» de la web de estudiantes. */
enum class TipoCatalogo(val id: String, val titulo: String) {
    TODAS("todas", "Todos los tipos"),
    COMPETENCIAS("competencias", "Competencias"),
    ACTIVIDADES("actividades", "Otras actividades");

    companion object {
        fun de(id: String?): TipoCatalogo = entries.firstOrNull { it.id == id } ?: TODAS
    }
}

/**
 * Búsqueda y tipo se aplican en el teléfono sobre la lista que ya mandó el servidor (como en la web): buscar por
 * nombre, descripción, categoría u organizador, sin importar tildes ni mayúsculas. Lógica pura (con prueba).
 */
fun filtrarCatalogo(lista: List<ActividadCatalogo>, busqueda: String, tipo: TipoCatalogo): List<ActividadCatalogo> {
    val termino = normalizar(busqueda)
    return lista.filter { a ->
        val tipoOk = when (tipo) {
            TipoCatalogo.TODAS -> true
            TipoCatalogo.COMPETENCIAS -> a.tipoActividad == "competencia"
            TipoCatalogo.ACTIVIDADES -> a.tipoActividad != "competencia"
        }
        tipoOk && (termino.isEmpty() ||
            normalizar("${a.nombre} ${a.descripcion} ${a.categoriaId} ${a.organizador} ${a.areaTecsup}").contains(termino))
    }
}

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase().trim()

/** Una opción de un menú de filtro. [id] vacío = «todas» (quita el filtro). */
private data class OpcionMenu(val id: String, val texto: String)

/**
 * Barra de filtros del catálogo, en dos líneas alineadas:
 *  1. el buscador;
 *  2. una fila de menús del mismo alto (Tipo, Horario, Categoría, Área y Orden). Cada menú muestra lo elegido y se
 *     pinta en marino cuando filtra; tocarlo abre sus opciones. Ocupa la mitad que las filas de chips anteriores.
 */
@Composable
fun BarraFiltros(
    filtros: FiltrosCatalogo,
    opciones: OpcionesFiltro,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    tipo: TipoCatalogo,
    onTipo: (TipoCatalogo) -> Unit,
    mostrarOrden: Boolean,
    onOrden: (Boolean) -> Unit,
    onCambiar: (FiltrosCatalogo) -> Unit
) {
    val activos = filtros.activos + (if (tipo != TipoCatalogo.TODAS) 1 else 0) + (if (busqueda.isNotBlank()) 1 else 0)
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Buscador(busqueda, onBusqueda, Modifier.padding(horizontal = 16.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MenuFiltro(
                etiqueta = "Tipo",
                opciones = TipoCatalogo.entries.map { OpcionMenu(if (it == TipoCatalogo.TODAS) "" else it.id, it.titulo) },
                elegido = if (tipo == TipoCatalogo.TODAS) "" else tipo.id,
                onElegir = { onTipo(TipoCatalogo.de(it)) }
            )
            MenuFiltro(
                etiqueta = "Horario",
                opciones = listOf(OpcionMenu("", "Cualquier horario")) +
                    Franja.entries.map { OpcionMenu(it.id, conTotal(it.titulo, opciones.franjas[it])) },
                elegido = filtros.franja?.id.orEmpty(),
                textoElegido = filtros.franja?.titulo,
                onElegir = { onCambiar(filtros.copy(franja = Franja.de(it))) }
            )
            if (opciones.categorias.isNotEmpty()) MenuFiltro(
                etiqueta = "Categoría",
                opciones = listOf(OpcionMenu("", "Todas las categorías")) +
                    opciones.categorias.map { OpcionMenu(it.id, conTotal(it.nombre, it.total)) },
                elegido = filtros.categoria,
                textoElegido = opciones.categorias.firstOrNull { it.id == filtros.categoria }?.nombre,
                onElegir = { onCambiar(filtros.copy(categoria = it)) }
            )
            MenuFiltro(
                etiqueta = "Área",
                opciones = listOf(OpcionMenu("", "Todas las áreas")) +
                    opciones.areas.map { OpcionMenu(it.id, conTotal(it.nombre, it.total)) },
                elegido = filtros.area,
                textoElegido = opciones.areas.firstOrNull { it.id == filtros.area }?.nombre,
                colorElegido = if (filtros.area.isNotBlank()) colorArea(filtros.area).fuerte else null,
                textoColorElegido = if (filtros.area.isNotBlank()) colorArea(filtros.area).texto else null,
                onElegir = { onCambiar(filtros.copy(area = it)) }
            )
            if (mostrarOrden) MenuFiltro(
                etiqueta = "Orden",
                opciones = listOf(OpcionMenu("", "Para ti primero"), OpcionMenu("fecha", "Por fecha")),
                elegido = if (filtros.porFecha) "fecha" else "",
                textoElegido = if (filtros.porFecha) "Por fecha" else null,
                onElegir = { onOrden(it == "fecha") }
            )
        }
        if (activos > 0) Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (activos == 1) "1 filtro activo" else "$activos filtros activos",
                style = MaterialTheme.typography.labelMedium, color = VynkMuted
            )
            Spacer(Modifier.weight(1f))
            Text(
                "Quitar filtros", style = MaterialTheme.typography.labelLarge, color = VynkBlue,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                    onBusqueda("")
                    onTipo(TipoCatalogo.TODAS)
                    onCambiar(FiltrosCatalogo(porFecha = filtros.porFecha))
                }.padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

/** Campo de búsqueda compacto (44 dp), del mismo estilo que los menús. */
@Composable
private fun Buscador(texto: String, onCambiar: (String) -> Unit, modifier: Modifier = Modifier) {
    val foco = LocalFocusManager.current
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier.fillMaxWidth().height(44.dp).clip(forma).background(VynkSurface).border(1.dp, VynkLine, forma)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = VynkSubtle, modifier = Modifier.size(20.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (texto.isEmpty()) Text("Buscar actividades", style = MaterialTheme.typography.bodyMedium, color = VynkSubtle,
                maxLines = 1)
            BasicTextField(
                value = texto,
                onValueChange = onCambiar,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = VynkText),
                cursorBrush = SolidColor(VynkBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { foco.clearFocus() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Buscar actividades" }
            )
        }
        if (texto.isNotEmpty()) Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(50)).clickable { onCambiar("") }
                .semantics { contentDescription = "Borrar búsqueda" },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Close, contentDescription = null, tint = VynkMuted, modifier = Modifier.size(18.dp))
        }
    }
}

/** Menú de un filtro: muestra la etiqueta (o lo elegido) y una flecha; al tocarlo abre las opciones. */
@Composable
private fun MenuFiltro(
    etiqueta: String,
    opciones: List<OpcionMenu>,
    elegido: String,
    onElegir: (String) -> Unit,
    textoElegido: String? = null,
    colorElegido: Color? = null,
    textoColorElegido: Color? = null
) {
    var abierto by remember { mutableStateOf(false) }
    val activo = elegido.isNotEmpty()
    val texto = if (!activo) etiqueta else textoElegido ?: opciones.firstOrNull { it.id == elegido }?.texto ?: etiqueta
    val fondo = if (activo) colorElegido ?: VynkNavy else VynkSurface
    val color = if (activo) textoColorElegido ?: VynkSobreTinta else VynkNavy
    val forma = RoundedCornerShape(50)
    Box {
        Row(
            Modifier.height(38.dp).clip(forma).background(fondo)
                .border(1.dp, if (activo) fondo else VynkLineStrong, forma)
                .clickable { abierto = true }
                .semantics { contentDescription = "$etiqueta: $texto" }
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                val marcada = opcion.id == elegido
                DropdownMenuItem(
                    text = {
                        Text(opcion.texto, style = MaterialTheme.typography.bodyMedium,
                            color = if (marcada) VynkBlue else VynkText,
                            fontWeight = if (marcada) FontWeight.Bold else FontWeight.Normal)
                    },
                    leadingIcon = {
                        if (marcada) Icon(Icons.Filled.Check, contentDescription = null, tint = VynkBlue, modifier = Modifier.size(18.dp))
                        else Spacer(Modifier.size(18.dp))
                    },
                    onClick = {
                        abierto = false
                        onElegir(opcion.id)
                    }
                )
            }
        }
    }
}

private fun conTotal(nombre: String, total: Int?) = if (total == null) nombre else "$nombre · $total"
