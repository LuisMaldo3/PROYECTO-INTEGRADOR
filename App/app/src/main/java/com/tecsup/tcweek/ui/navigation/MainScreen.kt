
package com.tecsup.tcweek.ui.navigation

import com.tecsup.tcweek.data.remote.Departamento
import com.tecsup.tcweek.data.remote.DepartamentoApi
import com.tecsup.tcweek.data.remote.ErrorDepartamento
import com.tecsup.tcweek.ui.profile.ElegirDepartamentoScreen
import com.tecsup.tcweek.domain.IrAAvisos
import com.tecsup.tcweek.data.repository.MemoriaPantallas
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.AutoAwesome
import com.tecsup.tcweek.data.remote.AvisosApi
import com.tecsup.tcweek.data.remote.AgendaApi
import com.tecsup.tcweek.recordatorios.AvisosLocales
import com.tecsup.tcweek.recordatorios.RecordatoriosLocales
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle
import com.tecsup.tcweek.ui.profile.cerrarSesionCompleta
import com.tecsup.tcweek.ui.agenda.AgendaInteligenteScreen
import com.tecsup.tcweek.ui.agenda.AgendaScreen
import com.tecsup.tcweek.ui.agenda.HorarioLibreScreen
import com.tecsup.tcweek.ui.assistant.AsistenteScreen
import com.tecsup.tcweek.ui.catalog.CatalogoScreen
import com.tecsup.tcweek.ui.home.ActividadDeAviso
import com.tecsup.tcweek.ui.home.InicioScreen
import com.tecsup.tcweek.ui.profile.InteresesScreen
import com.tecsup.tcweek.ui.profile.PerfilScreen
import com.tecsup.tcweek.ui.profile.contextoOmitir
import com.tecsup.tcweek.ui.profile.debeSolicitarIntereses
import com.tecsup.tcweek.ui.programacion.ProgramacionScreen
import com.tecsup.tcweek.ui.programacion.UbicacionScreen
import com.tecsup.tcweek.ui.recommendations.RecomendacionesScreen
import com.tecsup.tcweek.ui.results.ClasificacionScreen
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkSurface
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.foundation.layout.Column
import com.tecsup.tcweek.ui.components.FranjaAreas
import com.tecsup.tcweek.ui.theme.VynkSubtle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecsup.tcweek.ui.components.VynkLogo
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSky
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.domain.AvisoPendiente
import com.tecsup.tcweek.domain.AvisoCampusPendiente
import com.tecsup.tcweek.data.remote.AvisoInicio
import com.tecsup.tcweek.ui.home.DialogoAviso
import com.tecsup.tcweek.ui.components.PermisoNotificaciones
import com.tecsup.tcweek.data.remote.ErrorIntereses
import com.tecsup.tcweek.data.remote.InteresesApi
import com.tecsup.tcweek.recordatorios.RegistroDispositivo
import kotlinx.coroutines.CancellationException

private val AzulVynk get() = VynkBlue

private const val RUTA_RECOMENDACIONES = "recomendaciones"
private const val RUTA_CLASIFICACION = "clasificacion"
private const val RUTA_AGENDA_SUGERIDA = "agenda-sugerida"
private const val RUTA_HORAS_LIBRES = "horas-libres"
private const val RUTA_PROGRAMACION = "programacion"
private const val RUTA_UBICACION = "ubicacion/{actividadId}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { AuthRepository(context) }
    val user = remember { repository.currentSession() }

    if (user == null) {
        LaunchedEffect(Unit) {
            repository.logout()
            onLogout()
        }
        return
    }

    val rol = normalizarRol(user.rol)

    val navMenu = rememberNavController()
    var comprobandoIntereses by remember(user.llave) { mutableStateOf(true) }
    var primerIngreso by remember(user.llave) { mutableStateOf(false) }
    // Primer ingreso de un estudiante sin departamento: lo elige antes que nada (obligatorio, no se salta).
    var pideDepartamento by remember(user.llave) { mutableStateOf(false) }
    var opcionesDepartamento by remember(user.llave) { mutableStateOf(emptyList<Departamento>()) }
    val bloqueado = primerIngreso || pideDepartamento

    LaunchedEffect(user.llave) {
        try {
            try {
                val dep = DepartamentoApi.estado(user.llave)
                if (dep.requerido && dep.opciones.isNotEmpty()) {
                    opcionesDepartamento = dep.opciones
                    pideDepartamento = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ErrorDepartamento) {
                if (e.estado == 401) { repository.logout(); onLogout() }
                // Sin conexión no se bloquea la app: al inscribirse en una competencia igual se le pedirá.
            } catch (_: Exception) { }
            val estado = InteresesApi.estado(user.llave)
            val preferencias = contextoOmitir(context)
            val clave = "pendiente_${user.correo}"
            val pendiente = preferencias.getBoolean(clave, false)
            if (estado.configurados || estado.omitido) preferencias.edit().remove(clave).apply()
            else if (pendiente) {
                try {
                    InteresesApi.omitir(user.llave)
                    preferencias.edit().remove(clave).apply()
                } catch (e: CancellationException) { throw e }
                  catch (_: Exception) { /* Reintentar en la próxima entrada. */ }
            }
            primerIngreso = !pendiente && debeSolicitarIntereses(estado.configurados, estado.omitido)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ErrorIntereses) {
            if (e.estado == 401) {
                repository.logout()
                onLogout()
            }
            // Ante errores de red, no bloqueamos toda la app.
        } catch (e: Exception) {
            // Una respuesta inesperada del servidor tampoco debe cerrar la aplicación.
        } finally {
            comprobandoIntereses = false
        }
    }

    // Recordatorios: este celular queda registrado con la cuenta que acaba de entrar.
    LaunchedEffect(user.llave) {
        RegistroDispositivo(context).sincronizar()
    }
    // Recordatorios locales: el teléfono programa sus propios avisos con la agenda y revisa avisos nuevos del campus.
    LaunchedEffect(user.llave) {
        RecordatoriosLocales.programarRevisionPeriodica(context)
        try { RecordatoriosLocales.sincronizarAgenda(context, AgendaApi.cargar(user.llave)) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { RecordatoriosLocales.reprogramar(context) }
        try { AvisosLocales.notificarNuevos(context, AvisosApi.recientes(user.llave)) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { }
    }
    // Mientras la app está en pantalla, los avisos nuevos del campus se revisan cada 10 s: llegan al momento aunque el
    // servidor todavía no tenga Firebase. Con Firebase llegan por push y, si ya llegaron, no se repiten (mismo id).
    val ciclo = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(user.llave, ciclo) {
        ciclo.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            while (true) {
                kotlinx.coroutines.delay(10_000)
                try { AvisosLocales.notificarNuevos(context, AvisosApi.recientes(user.llave)) }
                catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { }
            }
        }
    }
    // Actividad del aviso que el estudiante tocó: se abre cuando ya pasó la pantalla de intereses.
    val aperturaAviso by AvisoPendiente.apertura.collectAsState()

    val entradaActual by navMenu.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    // Menú lateral: perfil, intereses, clasificación, programación y el resto de opciones.
    val estadoLateral = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    var cerrandoSesion by remember { mutableStateOf(false) }
    val grupos = remember { gruposMenuLateral(RUTA_RECOMENDACIONES, RUTA_PROGRAMACION, RUTA_CLASIFICACION, RUTA_HORAS_LIBRES) }
    val irDesdeLateral: (String) -> Unit = { ruta ->
        alcance.launch { estadoLateral.close() }
        if (ruta != rutaActual) navMenu.irA(ruta, rutaActual)
    }
    // «Para ti» no tiene botón propio para volver: la barra superior muestra «Atrás» en vez del menú.
    // (Clasificación, Programación, Ubicación, etc. ya traen su propio «Volver».)
    val enSubpantalla = !primerIngreso && rutaActual == RUTA_RECOMENDACIONES

    ModalNavigationDrawer(
        drawerState = estadoLateral,
        gesturesEnabled = !bloqueado && !comprobandoIntereses,
        drawerContent = {
            MenuLateral(
                usuario = user,
                rol = rol,
                grupos = grupos,
                rutaActual = rutaActual,
                cerrando = cerrandoSesion,
                onIr = irDesdeLateral,
                onCerrarSesion = {
                    cerrandoSesion = true
                    alcance.launch {
                        cerrarSesionCompleta(context)
                        onLogout()
                    }
                }
            )
        }
    ) {
    Scaffold(
        topBar = {
            Column {
            TopAppBar(
                navigationIcon = {
                    if (enSubpantalla) IconButton(onClick = {
                        if (!navMenu.popBackStack()) navMenu.irA(Destino.INICIO.ruta, rutaActual)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    } else if (!bloqueado) IconButton(onClick = { alcance.launch { estadoLateral.open() } }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Abrir menú", tint = Color.White)
                    }
                },
                title = { VynkLogo(tamano = 22.sp) },
                actions = {
                    if (!bloqueado) {
                        // Avisos: lleva al Inicio y baja hasta la sección de avisos; el punto marca si hay nuevos.
                        val hayNuevos = MemoriaPantallas.inicio?.first?.avisos?.any { it.nuevo } == true
                        IconButton(onClick = {
                            if (rutaActual != Destino.INICIO.ruta) navMenu.irA(Destino.INICIO.ruta, rutaActual)
                            IrAAvisos.pedir()
                        }) {
                            BadgedBox(badge = { if (hayNuevos) Badge(containerColor = Color(0xFFF87171)) }) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Avisos", tint = Color.White)
                            }
                        }
                    }
                    if (!bloqueado && rutaActual != RUTA_RECOMENDACIONES) IconButton(onClick = {
                        navMenu.irA(RUTA_RECOMENDACIONES, rutaActual)
                    }) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "Para ti, recomendaciones con IA", tint = VynkSky)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VynkBrand,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
            FranjaAreas(alto = 2)
            }
        },
        bottomBar = {
            if (!bloqueado) BarraInferior(
                destinos = DESTINOS_BARRA,
                rutaActual = rutaActual,
                onIr = { destino -> navMenu.irA(destino.ruta, rutaActual) }
            )
        }
    ) { relleno ->
        if (comprobandoIntereses) {
            Box(Modifier.fillMaxSize().padding(relleno), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulVynk)
            }
        } else if (pideDepartamento) {
            Box(Modifier.fillMaxSize().padding(relleno)) {
                ElegirDepartamentoScreen(user.llave, opcionesDepartamento, pasos = if (primerIngreso) 2 else 1) { pideDepartamento = false }
            }
        } else NavHost(
            enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 14 } },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 14 } },
            navController = navMenu,
            startDestination = if (primerIngreso) RUTA_INTERESES else Destino.INICIO.ruta,
            modifier = Modifier.padding(relleno)
        ) {
            composable(Destino.INICIO.ruta) {
                InicioScreen(
                    // Las pestañas se abren como desde la barra inferior (así la barra marca la correcta).
                    onCatalogo = { navMenu.irA(Destino.CATALOGO.ruta, rutaActual) },
                    onRecomendaciones = { navMenu.navigate(RUTA_RECOMENDACIONES) { launchSingleTop = true } },
                    onAgenda = { navMenu.irA(Destino.AGENDA.ruta, rutaActual) },
                    onAsistente = { navMenu.irA(Destino.ASISTENTE.ruta, rutaActual) },
                    onResultados = { navMenu.navigate(RUTA_CLASIFICACION) { launchSingleTop = true } },
                    onProgramacion = { navMenu.navigate(RUTA_PROGRAMACION) { launchSingleTop = true } },
                    onVerUbicacion = { navMenu.navigate("ubicacion/$it") }
                )
            }

            composable(Destino.CATALOGO.ruta) {
                CatalogoScreen(
                    onProgramacion = { navMenu.navigate(RUTA_PROGRAMACION) { launchSingleTop = true } },
                    onVerUbicacion = { navMenu.navigate("ubicacion/${it.id}") }
                )
            }

            // US-70: programación completa del día.
            composable(RUTA_PROGRAMACION) {
                ProgramacionScreen(
                    onVolver = { navMenu.popBackStack() },
                    onVerUbicacion = { navMenu.navigate("ubicacion/${it.id}") }
                )
            }

            // US-71: dónde es una actividad.
            composable(RUTA_UBICACION) { entrada ->
                val actividadId = entrada.arguments?.getString("actividadId").orEmpty()
                UbicacionScreen(actividadId = actividadId, onVolver = { navMenu.popBackStack() })
            }
            composable(RUTA_CLASIFICACION) {
                ClasificacionScreen(onVolver = { navMenu.popBackStack() })
            }

            composable(Destino.AGENDA.ruta) {
                AgendaScreen(onVerSugerida = {
                    navMenu.navigate(RUTA_AGENDA_SUGERIDA) { launchSingleTop = true }
                }, onVerHuecos = { navMenu.navigate(RUTA_HORAS_LIBRES) { launchSingleTop = true } })
            }

            composable(Destino.ASISTENTE.ruta) {
                AsistenteScreen()
            }

            composable(Destino.PERFIL.ruta) {
                PerfilScreen(
                    user = user,
                    rol = rol,
                    onLogout = onLogout,
                    onIntereses = {
                        navMenu.navigate(RUTA_INTERESES) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(RUTA_INTERESES) {
                InteresesScreen(
                    onVolver = {
                        navMenu.popBackStack()
                    },
                    onSesionExpirada = onLogout,
                    primerIngreso = primerIngreso,
                    onTerminar = {
                        primerIngreso = false
                        navMenu.navigate(Destino.INICIO.ruta) {
                            popUpTo(RUTA_INTERESES) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(RUTA_HORAS_LIBRES) {
                HorarioLibreScreen(onVolver = { navMenu.popBackStack() })
            }

            composable(RUTA_AGENDA_SUGERIDA) {
                AgendaInteligenteScreen(onVolver = { navMenu.popBackStack() })
            }

            composable(RUTA_RECOMENDACIONES) {
                RecomendacionesScreen(
                    onSubirHorario = { navMenu.navigate(RUTA_HORAS_LIBRES) { launchSingleTop = true } },
                    onIntereses = { navMenu.navigate(RUTA_INTERESES) { launchSingleTop = true } }
                )
            }
        }
    }

    }
    val abrir = aperturaAviso
    val listo = abrir != null && !comprobandoIntereses && !bloqueado
    // Cancelación: la actividad ya no existe para el estudiante; se muestra su agenda ya sin ella.
    LaunchedEffect(abrir, listo) {
        if (listo && abrir!!.agenda) {
            navMenu.navigate(Destino.AGENDA.ruta) {
                popUpTo(Destino.INICIO.ruta) { saveState = true }
                launchSingleTop = true
            }
            AvisoPendiente.consumir()
        }
    }
    if (listo && !abrir!!.agenda) {
        ActividadDeAviso(abrir.actividadId, user.llave, nota = abrir.nota, alCerrar = AvisoPendiente::consumir)
    }
    // Después de elegir intereses (no encima de esa pantalla), se explica y se pide el permiso de notificaciones.
    PermisoNotificaciones(habilitado = !comprobandoIntereses && !bloqueado && avisoCampusAbierto() == null)
    // Aviso del campus tocado en la notificación: se muestra completo, esté en la pestaña que esté.
    val avisoCampus by AvisoCampusPendiente.apertura.collectAsState()
    avisoCampus?.takeIf { !comprobandoIntereses && !bloqueado }?.let { a ->
        DialogoAviso(AvisoInicio(a.id, a.titulo, a.mensaje, "", a.portadaUrl, "", "", false), AvisoCampusPendiente::consumir)
    }
}

@Composable
private fun avisoCampusAbierto() = AvisoCampusPendiente.apertura.collectAsState().value

/** A qué pestaña pertenece una pantalla (para marcarla en la barra y para volver a su pantalla principal). */
private fun seccionDe(ruta: String?): Destino? = when (ruta) {
    null -> null
    RUTA_INTERESES -> Destino.PERFIL
    RUTA_AGENDA_SUGERIDA, RUTA_HORAS_LIBRES -> Destino.AGENDA
    RUTA_PROGRAMACION, RUTA_UBICACION -> Destino.CATALOGO
    else -> Destino.entries.firstOrNull { it.ruta == ruta }
}

/**
 * Navegación de la barra inferior, el menú lateral y el ícono «Para ti».
 *
 * - Inicio es la base de la pila: volver a él quita todo lo que hay encima. Antes se navegaba con restoreState y
 *   Navigation restauraba justo la pantalla de la que se quería salir (desde «Para ti» no se podía volver a Inicio).
 * - Tocar la pestaña en la que ya estás (Agenda desde «Agenda sugerida») vuelve a su pantalla principal.
 * - Las demás pestañas guardan y recuperan su estado, como en cualquier app con barra inferior.
 * - Las pantallas sueltas (Para ti, Clasificación, …) se abren encima de Inicio, no encima de otra pestaña, para que
 *   no queden «pegadas» a esa pestaña al volver a ella.
 */
private fun NavHostController.irA(ruta: String, rutaActual: String?) {
    if (ruta == Destino.INICIO.ruta) {
        if (!popBackStack(Destino.INICIO.ruta, inclusive = false)) navigate(ruta) { launchSingleTop = true }
        return
    }
    val pestana = DESTINOS_BARRA.any { it.ruta == ruta } || ruta == Destino.PERFIL.ruta
    if (pestana && seccionDe(rutaActual)?.ruta == ruta && rutaActual != ruta && popBackStack(ruta, inclusive = false)) return
    navigate(ruta) {
        popUpTo(Destino.INICIO.ruta) { saveState = true }
        launchSingleTop = true
        restoreState = pestana
    }
}

/**
 * Barra inferior: los cinco destinos siempre con su nombre; el activo lleva el ícono relleno y un indicador azul
 * tenue. Una línea fina la separa del contenido.
 */
@Composable
private fun BarraInferior(
    destinos: List<Destino>,
    rutaActual: String?,
    onIr: (Destino) -> Unit
) {
    Column(Modifier.fillMaxWidth().background(VynkSurface)) {
        HorizontalDivider(color = VynkLine)
        NavigationBar(containerColor = VynkSurface, tonalElevation = 0.dp) {
            destinos.forEach { destino ->
                val activo = seccionDe(rutaActual) == destino
                NavigationBarItem(
                    selected = activo,
                    onClick = { onIr(destino) },
                    icon = { Icon(destino.icono(activo), contentDescription = null, modifier = Modifier.size(24.dp)) },
                    label = {
                        Text(destino.titulo, style = MaterialTheme.typography.labelMedium, maxLines = 1,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium)
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VynkBlue,
                        selectedTextColor = VynkNavy,
                        indicatorColor = VynkBlueSoft,
                        unselectedIconColor = VynkSubtle,
                        unselectedTextColor = VynkSubtle
                    )
                )
            }
        }
    }
}

private fun Destino.icono(activo: Boolean): ImageVector = when (this) {
    Destino.INICIO -> if (activo) Icons.Filled.Home else Icons.Outlined.Home
    Destino.CATALOGO -> if (activo) Icons.Filled.Search else Icons.Outlined.Search
    Destino.AGENDA -> if (activo) Icons.Filled.Event else Icons.Outlined.Event
    Destino.ASISTENTE -> if (activo) Icons.Filled.QuestionAnswer else Icons.Outlined.QuestionAnswer
    Destino.PERFIL -> if (activo) Icons.Filled.Person else Icons.Outlined.Person
}
