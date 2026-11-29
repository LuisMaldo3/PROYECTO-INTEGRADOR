package com.tecsup.tcweek.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.data.repository.DatosDeEntrada
import com.tecsup.tcweek.data.repository.ModoTema
import com.tecsup.tcweek.ui.components.DegradadoVynk
import com.tecsup.tcweek.ui.components.FranjaAreas
import com.tecsup.tcweek.ui.components.VynkLogo
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.theme.TemaApp
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSky
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.tonoSuave
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca

/**
 * Una opción del menú lateral: a qué ruta lleva, cómo se llama, su ícono y su color de acento.
 * El color es una función para que siga al tema (claro u oscuro) aunque la lista se recuerde.
 */
data class OpcionLateral(
    val ruta: String, val titulo: String, val icono: ImageVector, val iconoActivo: ImageVector = icono,
    val colorDe: () -> Color = { acentoMenu() }
) {
    val color: Color get() = colorDe()
}

/** Un grupo de opciones con su título. */
data class GrupoLateral(val titulo: String, val opciones: List<OpcionLateral>)

/**
 * Menú lateral: cabecera con la cuenta, las opciones agrupadas, el selector de apariencia y «Cerrar sesión».
 * [rutaActual] marca la opción abierta; [onIr] recibe la ruta elegida.
 */
@Composable
fun MenuLateral(
    usuario: DatosDeEntrada,
    rol: String,
    grupos: List<GrupoLateral>,
    rutaActual: String?,
    cerrando: Boolean,
    onIr: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = VynkSurface,
        drawerContentColor = VynkNavy,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxHeight()
    ) {
        CabeceraCuenta(usuario, rol)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            grupos.forEachIndexed { i, grupo ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp, horizontal = 16.dp), color = VynkLine)
                Text(
                    grupo.titulo.uppercase(), style = MaterialTheme.typography.labelSmall, color = VynkSubtle,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 6.dp)
                )
                grupo.opciones.forEach { op ->
                    val activa = rutaActual == op.ruta
                    // Un solo tono para todas: ícono de contorno en gris; la abierta, en azul con ícono relleno.
                    val acento = acentoMenu()
                    NavigationDrawerItem(
                        selected = activa,
                        onClick = { onIr(op.ruta) },
                        icon = {
                            Icon(if (activa) op.iconoActivo else op.icono, contentDescription = null,
                                tint = if (activa) acento else VynkMuted, modifier = Modifier.size(22.dp))
                        },
                        label = {
                            Text(op.titulo, style = MaterialTheme.typography.bodyLarge, maxLines = 1,
                                fontWeight = if (activa) FontWeight.ExtraBold else FontWeight.SemiBold)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = tonoSuave(acento, 0.10f, 0.18f),
                            unselectedContainerColor = Color.Transparent,
                            selectedTextColor = acento,
                            unselectedTextColor = VynkNavy
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = VynkLine)
        Column(
            Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectorApariencia()
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .selectable(selected = false, enabled = !cerrando, role = Role.Button, onClick = onCerrarSesion)
                    .height(48.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = VynkError, modifier = Modifier.size(20.dp))
                Text(if (cerrando) "Cerrando sesión…" else "Cerrar sesión", style = MaterialTheme.typography.labelLarge,
                    color = VynkError)
            }
        }
    }
}

@Composable
private fun CabeceraCuenta(usuario: DatosDeEntrada, rol: String) {
    val nombre = usuario.nombre.ifBlank { "Mi cuenta" }
    val iniciales = usuario.nombre.ifBlank { usuario.correo }.trim().split(" ").filter { it.isNotBlank() }
        .take(2).joinToString("") { it.first().uppercase() }
    Column(Modifier.fillMaxWidth().background(DegradadoVynk)) {
        Column(
            Modifier.statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VynkLogo(tamano = 22.sp)
                Box(Modifier.weight(1f))
                // Atajo para alternar claro / oscuro.
                IconButton(onClick = { TemaApp.alternar() }) {
                    Icon(
                        if (TemaApp.oscuro) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (TemaApp.oscuro) "Cambiar a tema claro" else "Cambiar a tema oscuro",
                        tint = Color.White
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(54.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VynkCelesteMarca, VynkAzulMarca)))
                        .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(iniciales, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(nombre, color = Color.White, style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(usuario.correo, color = VynkSobreMarca, style = MaterialTheme.typography.bodySmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (rol != ROL_USUARIO) Box(Modifier.padding(top = 4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)) {
                        Text(etiquetaRol(rol), color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        // Los colores de los departamentos, como un hilo fino: identidad sin ruido.
        Box(Modifier.alpha(0.85f)) { FranjaAreas(alto = 2) }
    }
}

/** Selector de apariencia: Sistema, Claro u Oscuro, como control segmentado. Se guarda en la cuenta (US-84). */
@Composable
fun SelectorApariencia(modifier: Modifier = Modifier, conNota: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("APARIENCIA", style = MaterialTheme.typography.labelSmall, color = VynkSubtle, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VynkSurface2)
                .border(1.dp, VynkLine, RoundedCornerShape(14.dp)).padding(4.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModoTema.entries.forEach { modo ->
                val elegido = TemaApp.modo == modo
                val fondo by animateColorAsState(if (elegido) VynkNavy else Color.Transparent, tween(200), label = "fondoModo")
                val texto by animateColorAsState(if (elegido) VynkSobreTinta else VynkMuted, tween(200), label = "textoModo")
                Row(
                    Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(10.dp)).background(fondo)
                        .selectable(selected = elegido, role = Role.RadioButton, onClick = { TemaApp.cambiar(modo) }),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        when (modo) {
                            ModoTema.SISTEMA -> Icons.Outlined.PhoneAndroid
                            ModoTema.CLARO -> Icons.Outlined.LightMode
                            ModoTema.OSCURO -> Icons.Outlined.DarkMode
                        },
                        contentDescription = null, tint = texto, modifier = Modifier.size(16.dp)
                    )
                    Text(" " + modo.etiqueta, color = texto, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
        if (conNota) Text(
            "Se guarda en tu cuenta: la verás igual en cualquier celular donde entres.",
            style = MaterialTheme.typography.bodySmall, color = VynkSubtle, modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

/** Azul de la opción abierta: el de marca en claro y uno brillante en oscuro (el marino no se vería). */
fun acentoMenu(): Color = if (TemaApp.oscuro) Color(0xFF6EA8FF) else VynkAzulMarca

/** Las opciones del menú lateral, agrupadas. Las rutas son las del NavHost de [MainScreen]. */
fun gruposMenuLateral(
    rutaRecomendaciones: String,
    rutaProgramacion: String,
    rutaClasificacion: String,
    rutaHorasLibres: String
): List<GrupoLateral> = listOf(
    GrupoLateral("Principal", listOf(
        OpcionLateral(Destino.INICIO.ruta, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
        OpcionLateral(Destino.CATALOGO.ruta, "Actividades", Icons.Outlined.Search, Icons.Filled.Search),
        OpcionLateral(Destino.AGENDA.ruta, "Mi agenda", Icons.Outlined.Event, Icons.Filled.Event),
        OpcionLateral(Destino.ASISTENTE.ruta, "Asistente IA", Icons.Outlined.QuestionAnswer, Icons.Filled.QuestionAnswer)
    )),
    GrupoLateral("Descubre", listOf(
        OpcionLateral(rutaRecomendaciones, "Para ti", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
        OpcionLateral(rutaProgramacion, "Programación por día", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
        OpcionLateral(rutaClasificacion, "T&C Arena", Icons.Outlined.EmojiEvents, Icons.Filled.EmojiEvents)
    )),
    GrupoLateral("Mi cuenta", listOf(
        OpcionLateral(Destino.PERFIL.ruta, "Mi perfil", Icons.Outlined.Person, Icons.Filled.Person),
        OpcionLateral(RUTA_INTERESES, "Mis intereses", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
        OpcionLateral(rutaHorasLibres, "Mis horas libres", Icons.Outlined.Schedule, Icons.Filled.Schedule)
    ))
)
