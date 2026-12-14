import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api, SESION_FINALIZADA } from '../api/cliente'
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

export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [sesion, setSesion] = useState<Sesion>(ANONIMA)
  const [cargando, setCargando] = useState(true)
  const [finalizada, setFinalizada] = useState(false)

  // La primera consulta también entrega la cookie XSRF-TOKEN que exigen los envíos posteriores.
  useEffect(() => {
    api
      .get<Sesion>('/api/sesion')
      .then(setSesion)
      .catch(() => setSesion(ANONIMA))
      .finally(() => setCargando(false))
  }, [])

  useEffect(() => {
    const alFinalizar = () => {
      setSesion(ANONIMA)
      setFinalizada(true)
    }
    window.addEventListener(SESION_FINALIZADA, alFinalizar)
    return () => window.removeEventListener(SESION_FINALIZADA, alFinalizar)
  }, [])

  const iniciar = useCallback(async (usuario: string, contrasena: string) => {
    const nueva = await api.post<Sesion>('/api/sesion', { usuario, contrasena })
    setSesion(nueva)
    setFinalizada(false)
    return nueva
  }, [])

  const cerrar = useCallback(async () => {
    await api.delete('/api/sesion')
    setSesion(ANONIMA)
    setFinalizada(false)
  }, [])

  const refrescar = useCallback(async () => {
    setSesion(await api.get<Sesion>('/api/sesion'))
  }, [])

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
