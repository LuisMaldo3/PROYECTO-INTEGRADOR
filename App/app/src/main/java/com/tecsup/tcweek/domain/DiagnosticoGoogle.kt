package com.tecsup.tcweek.domain

/**
 * Por qué falló «Continuar con Google» cuando Google responde que no hay credenciales.
 *
 * Google da la misma respuesta (NoCredentialException) en dos casos muy distintos:
 *  - el celular no tiene ninguna cuenta de Google, o
 *  - la app se compiló con una firma (SHA-1) que no está registrada en Google Cloud para com.tecsup.tcweek.
 *    Pasa al compilar en otra PC: cada PC tiene su propia llave de depuración.
 * Para distinguirlos se compara la huella de la app instalada con las registradas en google-services.json.
 * Lógica pura para poder probarla sin Android.
 */
enum class CausaSinCuentaGoogle { SIN_CUENTA, APP_NO_REGISTRADA, DESCONOCIDA }

/** "AA:BB:…" a partir de los bytes del SHA-1. */
fun formatearHuella(bytes: ByteArray): String = bytes.joinToString(":") { "%02X".format(it.toInt() and 0xFF) }

fun normalizarHuella(huella: String): String = huella.replace(":", "").trim().lowercase()

/** Huellas separadas por comas (vienen de google-services.json al compilar). */
fun huellasRegistradas(texto: String): Set<String> =
    texto.split(',').map(::normalizarHuella).filter { it.length == 40 && it.all { c -> c in '0'..'9' || c in 'a'..'f' } }.toSet()

fun causaSinCuentaGoogle(huellaApp: String?, registradas: Set<String>): CausaSinCuentaGoogle = when {
    huellaApp.isNullOrBlank() || registradas.isEmpty() -> CausaSinCuentaGoogle.DESCONOCIDA
    normalizarHuella(huellaApp) in registradas -> CausaSinCuentaGoogle.SIN_CUENTA
    else -> CausaSinCuentaGoogle.APP_NO_REGISTRADA
}

/** Google devolvió «Developer console is not set up correctly» (código 10) u otro error de configuración. */
fun esErrorDeConfiguracionGoogle(mensaje: String?): Boolean {
    val t = mensaje.orEmpty().lowercase()
    return "developer console" in t || "[10]" in t || "10:" in t || "not set up correctly" in t || "matching credential" in t
}

fun mensajeSinCuentaGoogle(causa: CausaSinCuentaGoogle, huellaApp: String?): String = when (causa) {
    CausaSinCuentaGoogle.SIN_CUENTA ->
        "Este celular no tiene una cuenta de Google. Ve a Ajustes > Cuentas > Agregar cuenta > Google, " +
            "entra con tu correo @tecsup.edu.pe y vuelve a tocar «Continuar con Google». " +
            "También puedes entrar con tu correo y contraseña."
    CausaSinCuentaGoogle.APP_NO_REGISTRADA -> mensajeAppNoRegistrada(huellaApp)
    CausaSinCuentaGoogle.DESCONOCIDA ->
        "Google no encontró una cuenta para entrar. Si tu celular no tiene una cuenta de Google, agrégala en " +
            "Ajustes > Cuentas. Si ya la tiene, entra con tu correo y contraseña y avisa al equipo para revisar " +
            "la configuración de Google."
}

fun mensajeAppNoRegistrada(huellaApp: String?): String =
    "Google no reconoce esta instalación de la app: se compiló en una PC cuya firma no está registrada en " +
        "Google Cloud. Mientras tanto, entra con tu correo y contraseña." +
        (huellaApp?.let { "\nSHA-1 de esta app: $it" } ?: "")
