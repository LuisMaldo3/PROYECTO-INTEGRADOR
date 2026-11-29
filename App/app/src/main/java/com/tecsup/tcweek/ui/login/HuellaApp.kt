package com.tecsup.tcweek.ui.login

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.tecsup.tcweek.domain.formatearHuella
import java.security.MessageDigest

/** SHA-1 del certificado con el que se firmó la app instalada (el que Google compara con el registrado). */
@Suppress("DEPRECATION")
fun huellaDeLaApp(context: Context): String? = try {
    val pm = context.packageManager
    val certificado = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val firma = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
        when {
            firma == null -> null
            firma.hasMultipleSigners() -> firma.apkContentsSigners?.firstOrNull()
            else -> firma.signingCertificateHistory?.lastOrNull()
        }
    } else {
        pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures?.firstOrNull()
    }
    certificado?.toByteArray()?.let { formatearHuella(MessageDigest.getInstance("SHA-1").digest(it)) }
} catch (e: Exception) {
    null
}
