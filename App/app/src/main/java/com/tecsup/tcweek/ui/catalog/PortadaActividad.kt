package com.tecsup.tcweek.ui.catalog

import com.tecsup.tcweek.ui.components.EstadoImagen
import com.tecsup.tcweek.ui.components.Esqueleto
import com.tecsup.tcweek.ui.components.rememberImagenRemota
import androidx.compose.material.icons.filled.EmojiEvents

import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Search
import com.tecsup.tcweek.ui.components.CabeceraColor
import com.tecsup.tcweek.ui.components.ChipCabecera
import com.tecsup.tcweek.ui.components.CifraCabecera
import com.tecsup.tcweek.ui.theme.ColorSeccion
import com.tecsup.tcweek.ui.agenda.BotonNoPuedoAsistir
import com.tecsup.tcweek.ui.agenda.HojaNoPuedoAsistir
import com.tecsup.tcweek.ui.components.EstadoVacio
import android.content.Intent
import android.net.Uri
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.tecsup.tcweek.R
import com.tecsup.tcweek.data.remote.InscripcionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tecsup.tcweek.data.remote.ActividadCatalogo
import com.tecsup.tcweek.data.repository.AuthRepository
import com.tecsup.tcweek.data.remote.CatalogoApi
import com.tecsup.tcweek.ui.components.EsqueletoTarjetas
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.presionable
import com.tecsup.tcweek.ui.components.sombraSuave
import androidx.compose.ui.graphics.Brush
import com.tecsup.tcweek.domain.FiltrosCatalogo
import com.tecsup.tcweek.domain.Franja
import com.tecsup.tcweek.domain.OpcionesFiltro
import androidx.compose.runtime.saveable.rememberSaveable
import com.tecsup.tcweek.domain.CambiosAgenda
import com.tecsup.tcweek.domain.RespaldoPortada
import com.tecsup.tcweek.domain.portadaRemotaSegura
import com.tecsup.tcweek.domain.respaldoPortada
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.CancellationException
import androidx.compose.material.icons.filled.Place
import com.tecsup.tcweek.ui.components.EtiquetaArea
import com.tecsup.tcweek.ui.components.Pildora
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSubtle
import com.tecsup.tcweek.ui.theme.colorArea
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.AutoAwesome
import com.tecsup.tcweek.ui.theme.VynkSky
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.domain.PreferenciaOrdenCatalogo
import com.tecsup.tcweek.domain.ResultadoCatalogo
import com.tecsup.tcweek.domain.seccionesCatalogo
import com.tecsup.tcweek.ui.theme.VynkBackground
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkOk
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkWarn
import com.tecsup.tcweek.ui.theme.VynkWarnSoft
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkCelesteMarca
import com.tecsup.tcweek.ui.theme.VynkBlueSoft
import com.tecsup.tcweek.ui.theme.VynkErrorSoft
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkText

/*
 * Portadas de actividades: foto publicada por administración o ilustración del área. La usan el catálogo, el
 * inicio, la programación, las recomendaciones y los resultados.
 */

/**
 * Portada publicada por administración (subida, generada o de Wikimedia Commons). Se descarga una sola vez y queda
 * en memoria; mientras carga se ve un bloque de carga y, si no se puede descargar, la ilustración del área.
 * No se envía la clave de Gemini a Android.
 */
@Composable
fun ImagenPortadaCatalogo(url: String, nombre: String, respaldo: Int = R.drawable.vynk_actividades, alto: Dp = 158.dp) {
    // US-71 T06: solo https o el propio backend; lo demás usa directamente la ilustración local.
    val estado = rememberImagenRemota(if (portadaRemotaSegura(url)) url else "")
    when (estado) {
        is EstadoImagen.Lista -> Image(bitmap = estado.imagen, contentDescription = "Portada de $nombre",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(alto).background(VynkBrand))
        EstadoImagen.Cargando -> Esqueleto(Modifier.fillMaxWidth().height(alto), RoundedCornerShape(0.dp))
        EstadoImagen.Fallo -> Image(painter = painterResource(respaldo), contentDescription = "Ilustración de $nombre",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(alto))
    }
}


/** US-71 T05: ilustración local por área (o por tema) si la actividad no tiene portada o no se puede descargar. */
internal fun portadaTematica(a: ActividadCatalogo): Int = when (respaldoPortada(a.nombre, a.areaTecsup, a.categoriaId)) {
    RespaldoPortada.DEPORTES -> R.drawable.vynk_futbol
    RespaldoPortada.QUIMICA -> R.drawable.vynk_quimica
    RespaldoPortada.ELECTRONICA -> R.drawable.vynk_electronica
    RespaldoPortada.MECANICA -> R.drawable.vynk_mecanica
    RespaldoPortada.DIGITAL -> R.drawable.vynk_digital
    RespaldoPortada.GESTION -> R.drawable.vynk_gestion
    RespaldoPortada.GENERAL -> R.drawable.vynk_actividades
}
