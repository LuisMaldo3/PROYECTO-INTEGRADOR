package com.tecsup.tcweek.domain

import com.tecsup.tcweek.data.remote.esDireccionLocal
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El permiso de red local solo se pide cuando el servidor está en la PC o en la red de casa. */
class ServidorLocalTest {
    @Test fun direccionesLocales() {
        listOf("http://10.0.2.2:8081", "http://192.168.1.5:8081", "http://localhost:8081", "http://172.20.1.2:8081")
            .forEach { assertTrue(it, esDireccionLocal(it)) }
    }

    @Test fun servidorEnInternetNoPideRedLocal() {
        assertFalse(esDireccionLocal("https://vynk-usuario-api-27maker333.onrender.com"))
        assertFalse(esDireccionLocal("http://172.32.0.1"))
    }
}
