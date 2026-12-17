import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api, actualizarCuentaSesion, establecerTransicionSesion, generacionActual, nuevaGeneracionSesion, SESION_FINALIZADA } from '../api/cliente'
import type { Sesion } from '../api/tipos'
import { tieneFacultad } from '../api/tipos'

const ANONIMA: Sesion = {
  autenticado: false, id: null, usuario: null, nombre: null, huertos: [], facultades: [], comunidades: [], pendientes: [],
}

interface ValorSesion {
  sesion: Sesion
  cargando: boolean
  /** true cuando el servidor informó MSG-02 y hay que pedir un nuevo inicio de sesión. */
  finalizada: boolean
  iniciar: (usuario: string, contrasena: string) => Promise<Sesion>
  cerrar: () => Promise<void>
  /** Vuelve a leer la sesión tras un cambio de facultades, aceptaciones o pertenencias. */
  refrescar: () => Promise<void>
}

const Contexto = createContext<ValorSesion | null>(null)

export function ProveedorSesion({ children }: Readonly<{ children: ReactNode }>) {
  const [sesion, setSesion] = useState<Sesion>(ANONIMA)
  const [cargando, setCargando] = useState(true)
  const [finalizada, setFinalizada] = useState(false)

  const aplicar = useCallback((nueva: Sesion, generacion: number) => {
    if (generacion !== generacionActual()) return
    actualizarCuentaSesion(generacion, nueva.id)
    setSesion(nueva)
  }, [])

  // La primera consulta también entrega la cookie XSRF-TOKEN que exigen los envíos posteriores.
  useEffect(() => {
    let vigente = true
    const generacion = generacionActual()
    api
      .get<Sesion>('/api/sesion')
      .then((s) => { if (vigente) aplicar(s, generacion) })
      .catch(() => { if (vigente) aplicar(ANONIMA, generacion) })
      .finally(() => { if (vigente) setCargando(false) })
    return () => { vigente = false }
  }, [aplicar])

  useEffect(() => {
    const alFinalizar = (evento: Event) => {
      if ((evento as CustomEvent<number>).detail !== generacionActual()) return
      aplicar(ANONIMA, nuevaGeneracionSesion())
      setFinalizada(true)
    }
    window.addEventListener(SESION_FINALIZADA, alFinalizar)
    return () => window.removeEventListener(SESION_FINALIZADA, alFinalizar)
  }, [aplicar])

  const iniciar = useCallback(async (usuario: string, contrasena: string) => {
    const generacion = nuevaGeneracionSesion()
    try {
      const nueva = await api.post<Sesion>('/api/sesion', { usuario, contrasena })
      aplicar(nueva, generacion)
      if (generacion === generacionActual()) setFinalizada(false)
      return nueva
    } catch (error) {
      actualizarCuentaSesion(generacion, sesion.id)
      throw error
    }
  }, [aplicar, sesion.id])

  const cerrar = useCallback(async () => {
    const generacion = generacionActual()
    establecerTransicionSesion(true)
    try {
      await api.delete('/api/sesion')
      if (generacion === generacionActual()) {
        aplicar(ANONIMA, nuevaGeneracionSesion())
        setFinalizada(false)
      }
    } finally {
      establecerTransicionSesion(false)
    }
  }, [aplicar])

  const refrescar = useCallback(async () => {
    const generacion = generacionActual()
    aplicar(await api.get<Sesion>('/api/sesion'), generacion)
  }, [aplicar])

  const valor = useMemo(
    () => ({ sesion, cargando, finalizada, iniciar, cerrar, refrescar }),
    [sesion, cargando, finalizada, iniciar, cerrar, refrescar],
  )
  return <Contexto.Provider value={valor}>{children}</Contexto.Provider>
}

export function useSesion(): ValorSesion {
  const valor = useContext(Contexto)
  if (!valor) throw new Error('useSesion debe usarse dentro de ProveedorSesion')
  return valor
}

/** Pantalla de inicio de cada perfil después de ingresar (HU-001 CA-01). */
export function inicioDe(sesion: Sesion): string {
  if (sesion.huertos.length > 0) return '/gestion'
  if (tieneFacultad(sesion, 'REVISION_MSP')) return '/msp'
  if (tieneFacultad(sesion, 'CATALOGO_MSP')) return '/msp/catalogo'
  return '/cuenta'
}

/**
 * ¿El perfil puede abrir la ruta guardada antes de ingresar? Evita que, tras cerrar una sesión y entrar con
 * otra cuenta, se intente abrir la pantalla del perfil anterior.
 */
export function puedeAbrir(sesion: Sesion, ruta: string): boolean {
  if (ruta.startsWith('/gestion')) return sesion.huertos.length > 0
  if (ruta.startsWith('/msp/catalogo')) return tieneFacultad(sesion, 'CATALOGO_MSP')
  if (ruta.startsWith('/msp')) return tieneFacultad(sesion, 'REVISION_MSP')
  return true
}
