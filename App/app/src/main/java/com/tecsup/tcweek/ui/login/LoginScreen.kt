package com.tecsup.tcweek.ui.login

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.BiasAlignment
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.onFocusChanged
import androidx.annotation.DrawableRes
import com.tecsup.tcweek.ui.theme.TemaApp
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.DisposableEffect
import android.app.Activity
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import com.tecsup.tcweek.ui.components.aparecer
import com.tecsup.tcweek.ui.components.FranjaAreas
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Surface
import com.tecsup.tcweek.ui.components.FranjaAreasConNombre
import com.tecsup.tcweek.ui.components.VynkLogo
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.widthIn
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.tcweek.R
import com.tecsup.tcweek.ui.theme.VynkBlue
import com.tecsup.tcweek.ui.theme.VynkBrand
import com.tecsup.tcweek.ui.theme.VynkErrorSoft
import com.tecsup.tcweek.ui.theme.VynkLineStrong
import com.tecsup.tcweek.ui.theme.VynkMuted
import com.tecsup.tcweek.ui.theme.VynkSurface
import com.tecsup.tcweek.ui.theme.VynkSurface2
import com.tecsup.tcweek.ui.theme.VynkNavy
import com.tecsup.tcweek.ui.theme.VynkSobreTinta
import com.tecsup.tcweek.ui.theme.VynkBrandDeep
import com.tecsup.tcweek.ui.theme.VynkError
import com.tecsup.tcweek.ui.theme.VynkSobreMarca
import com.tecsup.tcweek.ui.theme.VynkAzulMarca
import com.tecsup.tcweek.ui.theme.VynkLine
import com.tecsup.tcweek.ui.theme.VynkSubtle

private val LightBlue = Color(0xFF7ED7FF)
private val BluePrimary get() = VynkBlue
private val FieldBg get() = VynkSurface2
private val FieldBorder get() = VynkLineStrong
private val FieldText get() = VynkMuted
private val DarkText get() = VynkNavy

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onAccessDenied: (String) -> Unit,
    vm: LoginViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnLoginSuccess by rememberUpdatedState(onLoginSuccess)
    val currentOnAccessDenied by rememberUpdatedState(onAccessDenied)
    val enabled = !state.isLoading && !state.isSuccess

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            currentOnLoginSuccess()
        }
    }

    LaunchedEffect(state.deniedReason) {
        state.deniedReason?.let { reason ->
            currentOnAccessDenied(reason)
            vm.onDeniedHandled()
        }
    }

    // Arriba va la foto del campus: iconos claros en la barra de estado mientras se ve el login.
    val oscuro = TemaApp.oscuro
    DisposableEffect(oscuro) {
        val ventana = (context as? Activity)?.window
        val barras = ventana?.let { WindowCompat.getInsetsController(it, it.decorView) }
        barras?.isAppearanceLightStatusBars = false
        onDispose { barras?.isAppearanceLightStatusBars = !oscuro }
    }

    // Arriba, la foto del campus con el logo T&C Week al centro; abajo, el formulario en una hoja con borde de ola
    // que llena el resto de la pantalla (blanca en tema claro, marino en oscuro).
    BoxWithConstraints(Modifier.fillMaxSize().background(VynkSurface)) {
        val altoFoto = (maxHeight * 0.46f).coerceIn(300.dp, 420.dp)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).imePadding()
        ) {
            PortadaLogin(Modifier.fillMaxWidth().height(altoFoto))
            Column(
                Modifier.fillMaxWidth().weight(1f)
                    .offset(y = -ALTO_BORDE)
                    .clip(BordeHoja(BORDE_LOGIN))
                    .background(VynkSurface)
                    .navigationBarsPadding()
                    .padding(start = 22.dp, end = 22.dp, top = ALTO_BORDE + 4.dp, bottom = 12.dp)
                    .aparecer(1, 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Iniciar sesión", style = MaterialTheme.typography.headlineSmall, color = DarkText,
                        fontWeight = FontWeight.ExtraBold)
                    Text("Ingresa con tu cuenta institucional de Tecsup.", style = MaterialTheme.typography.bodyMedium,
                        color = FieldText)
                }

                LoginField(
                    value = state.email,
                    onValueChange = vm::onEmailChange,
                    label = "Correo",
                    placeholder = "nombre.apellido@tecsup.edu.pe",
                    icono = R.drawable.ic_correo,
                    error = state.emailError,
                    keyboardType = KeyboardType.Email,
                    enabled = enabled
                )
                LoginField(
                    value = state.password,
                    onValueChange = vm::onPasswordChange,
                    label = "Contraseña",
                    placeholder = "Tu contraseña",
                    icono = R.drawable.ic_candado,
                    error = state.passwordError,
                    keyboardType = KeyboardType.Password,
                    enabled = enabled,
                    isPassword = true,
                    passwordVisible = state.passwordVisible,
                    onToggleVisibility = vm::togglePasswordVisibility,
                    onDone = vm::onLoginClick
                )

                state.errorMessage?.let { message ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(VynkErrorSoft).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = VynkError, modifier = Modifier.size(18.dp))
                        Text(message, color = VynkError, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Button(
                    onClick = vm::onLoginClick,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VynkAzulMarca, contentColor = Color.White)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Iniciar sesión", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
                    }
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f), color = VynkLine)
                    Text("o", style = MaterialTheme.typography.labelMedium, color = FieldText,
                        modifier = Modifier.padding(horizontal = 12.dp))
                    HorizontalDivider(Modifier.weight(1f), color = VynkLine)
                }

                OutlinedButton(
                    onClick = { vm.onGoogleClick(context) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, VynkLine),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (oscuro) VynkSurface2 else VynkSurface, contentColor = DarkText
                    )
                ) {
                    Image(painter = painterResource(R.drawable.google), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Continuar con Google", style = MaterialTheme.typography.labelLarge, fontSize = 15.sp)
                }
            }
        }
    }
}

/**
 * Campo del acceso: etiqueta arriba (siempre visible), ícono de línea propio a la izquierda y, en la contraseña,
 * el ojo para mostrarla u ocultarla. El ícono se pinta de azul cuando el campo tiene el foco.
 */
@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    @DrawableRes icono: Int,
    error: String?,
    keyboardType: KeyboardType,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onToggleVisibility: () -> Unit = {},
    onDone: (() -> Unit)? = null
) {
    var enfocado by remember { mutableStateOf(false) }
    val colorIcono = when {
        error != null -> VynkError
        enfocado -> BluePrimary
        else -> FieldText
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = FieldText)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().onFocusChanged { enfocado = it.isFocused },
            placeholder = { Text(placeholder, color = VynkSubtle) },
            leadingIcon = {
                Icon(painterResource(icono), contentDescription = null, tint = colorIcono, modifier = Modifier.size(22.dp))
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onToggleVisibility, enabled = enabled) {
                        Icon(
                            painterResource(if (passwordVisible) R.drawable.ic_ojo_cerrado else R.drawable.ic_ojo),
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                            tint = FieldText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            isError = error != null,
            supportingText = if (error != null) { { Text(text = error) } } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = VynkSurface,
                unfocusedContainerColor = VynkSurface2,
                disabledContainerColor = FieldBg,
                focusedBorderColor = BluePrimary,
                unfocusedBorderColor = VynkLine,
                focusedTextColor = DarkText,
                unfocusedTextColor = DarkText,
                disabledTextColor = FieldText,
                cursorColor = BluePrimary
            )
        )
    }
}

/** Forma del borde superior de la hoja del formulario. Para cambiarla, cambia BORDE_LOGIN. */
private enum class Borde { OLA, NUBE, LADO }
private val BORDE_LOGIN = Borde.OLA
private val ALTO_BORDE = 52.dp

/** Borde superior de la hoja: ola, nube o corte en diagonal (dibujado sobre un lienzo de 340 × 70). */
private class BordeHoja(private val tipo: Borde) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val alto = with(density) { ALTO_BORDE.toPx() }
        val x = { v: Float -> v / 340f * size.width }
        val y = { v: Float -> v / 70f * alto }
        val camino = Path().apply {
            when (tipo) {
                Borde.OLA -> {
                    moveTo(0f, y(46f))
                    cubicTo(x(60f), y(8f), x(120f), y(8f), x(170f), y(34f))
                    cubicTo(x(220f), y(60f), x(280f), y(62f), x(340f), y(22f))
                }
                Borde.NUBE -> {
                    moveTo(0f, y(40f))
                    cubicTo(x(20f), y(10f), x(60f), y(8f), x(80f), y(30f))
                    cubicTo(x(95f), y(5f), x(140f), y(0f), x(160f), y(28f))
                    cubicTo(x(180f), y(4f), x(225f), y(4f), x(240f), y(30f))
                    cubicTo(x(258f), y(8f), x(305f), y(10f), x(340f), y(34f))
                }
                Borde.LADO -> {
                    moveTo(0f, y(62f))
                    lineTo(x(340f), y(4f))
                }
            }
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(camino)
    }
}

@Composable
private fun PortadaLogin(modifier: Modifier) {
    // Acercamiento lento de la foto (efecto «Ken Burns»): da vida sin distraer.
    val zoom by rememberInfiniteTransition(label = "zoom").animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Reverse), label = "zoom"
    )
    Box(modifier.clipToBounds().background(VynkBrandDeep)) {
        Image(
            painter = painterResource(R.drawable.bg_campus),
            contentDescription = "Campus de Tecsup de noche",
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(-0.15f, 0f),
            modifier = Modifier.matchParentSize().graphicsLayer { scaleX = zoom; scaleY = zoom }
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(0f to Color(0x8C071026), 0.45f to Color(0x33071026), 1f to Color(0x8C071026))
            )
        )
        // Logo al centro de la parte visible de la foto (sin contar la barra de estado ni la ola de abajo).
        Box(
            Modifier.matchParentSize().statusBarsPadding().padding(bottom = ALTO_BORDE),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_tcweek),
                contentDescription = "T&C Week, Tecnología y Cultura que nos une",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth(0.74f).widthIn(max = 320.dp).aparecer(0, 16.dp)
            )
        }
    }
}
