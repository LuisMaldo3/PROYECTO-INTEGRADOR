import { useCallback, useEffect, useState } from 'react'
import { aplicarTema, guardarTema, leerTemaGuardado, temaInicial, temaOpuesto } from '../services/tema'

/** Tema actual y cómo cambiarlo. Se comparte entre el menú y el perfil mediante un evento. */
export function useTema() {
  const [tema, setTema] = useState(() => temaInicial(leerTemaGuardado()))
  useEffect(() => { aplicarTema(tema) }, [tema])
  useEffect(() => {
    const sync = (e) => setTema(e.detail)
    window.addEventListener('vynk:tema', sync)
    return () => window.removeEventListener('vynk:tema', sync)
  }, [])
  const cambiar = useCallback((nuevo) => {
    const valor = nuevo ?? temaOpuesto(tema)
    guardarTema(valor)
    setTema(valor)
    window.dispatchEvent(new CustomEvent('vynk:tema', { detail: valor }))
  }, [tema])
  return [tema, cambiar]
}
