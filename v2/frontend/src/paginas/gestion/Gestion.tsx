import { useEffect, useState } from 'react'
import { api, mensajeDe } from '../../api/cliente'
import type { HuertoGestion } from '../../api/tipos'
import { AvisoError, Cargando } from '../../componentes/Estado'
import { Link, NavLink, Outlet, useLocation, useOutletContext } from 'react-router'
import { CalendarDots, ChatsCircle, Eye, Flag, Flower, House, Notebook, Plant, UsersThree, Warehouse } from '@phosphor-icons/react'
import type { AvisoLabor } from '../../api/tipos'
import { useSesion } from '../../sesion/ContextoSesion'
import { Vacio } from '../../componentes/Estado'
import { ESTADOS_FICHA } from './ficha'

interface ContextoGestion {
  huertoId: number
  zonaHoraria: string
  huerto: HuertoGestion
  actualizarHuerto: (huerto: HuertoGestion) => void
}

const CLAVE_HUERTO = 'huertos:huerto-gestion'

/**
 * Contenedor de las pantallas del líder (modo Operate): hereda el campo verde de la bolsa en la cabecera, con
 * las pestañas como su borde inferior. Con más de un huerto autorizado, el selector elige cuál se gestiona
 * (HU-041); la elección se recuerda durante la sesión del navegador.
 */
export function Gestion() {
  const { sesion } = useSesion()
  const [elegido, setElegido] = useState<number | null>(() => Number(sessionStorage.getItem(CLAVE_HUERTO)) || null)
  const huerto = sesion.huertos.find((h) => h.id === elegido) ?? sesion.huertos[0]

  function elegir(id: number) {
    sessionStorage.setItem(CLAVE_HUERTO, String(id))
    setElegido(id)
  }
  const [datos, setDatos] = useState<HuertoGestion | null>(null)
  const [avisos, setAvisos] = useState(0)
  const { pathname } = useLocation()
  // Avisos de hoy y de mañana del huerto que se gestiona (HU-058); un fallo no bloquea la gestión.
  useEffect(() => {
    let vigente = true
    if (huerto) api.get<AvisoLabor[]>('/api/avisos')
      .then((a) => { if (vigente) setAvisos(a.filter((x) => x.huertoId === huerto.id).length) })
      .catch(() => { if (vigente) setAvisos(0) })
    return () => { vigente = false }
  }, [huerto, pathname])
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    let vigente = true
    setDatos(null)
    setError(null)
    if (huerto) api.get<HuertoGestion>(`/api/huertos/${huerto.id}`)
      .then((h) => { if (vigente) setDatos(h) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [huerto?.id])

  if (!huerto) {
    return (
      <Vacio titulo="Tu cuenta no tiene un huerto asignado">
        La gestión se habilita cuando el MSP registra tu autorización como líder. Mientras tanto, revisa{' '}
        <Link to="/cuenta">tu cuenta</Link>.
      </Vacio>
    )
  }

  if (error) return <AvisoError>{error}</AvisoError>
  if (!datos || datos.id !== huerto.id) return <Cargando texto="Cargando el huerto…" />

  return (
    <>
      <header className="cabeza-gestion">
        <div className="fila">
          <div>
            <h1>{datos.nombre ?? huerto.nombre ?? 'Mi huerto'}</h1>
            <p>
              {datos.comunidad} · Revisión {datos.revision}: {ESTADOS_FICHA[datos.estado].toLowerCase()}
              {datos.publicado ? ', visible en el mapa.' : ', fuera del mapa público.'}
            </p>
          </div>
          {sesion.huertos.length > 1 && (
            <div className="selector-huerto">
              <label htmlFor="huerto-gestion">Huerto que gestionas</label>
              <select
                id="huerto-gestion"
                className="control"
                value={huerto.id}
                onChange={(e) => elegir(Number(e.target.value))}
              >
                {sesion.huertos.map((h) => (
                  <option key={h.id} value={h.id}>
                    {h.nombre ?? `Huerto ${h.id}`}
                  </option>
                ))}
              </select>
            </div>
          )}
          <Link className="boton boton-tenue boton-pequeno" to={`/huertos/${huerto.id}`}>
            <Eye size={18} aria-hidden="true" />
            Ver etiqueta pública
          </Link>
        </div>
        <nav className="pestanas" aria-label="Gestión del huerto">
          <NavLink to="/gestion" end>
            <House size={18} aria-hidden="true" />
            Huerto
          </NavLink>
          <NavLink to="/gestion/plantas">
            <Flower size={18} aria-hidden="true" />
            Plantas
          </NavLink>
          <NavLink to="/gestion/cultivos">
            <Plant size={18} aria-hidden="true" />
            Cultivos
          </NavLink>
          <NavLink to="/gestion/bitacora">
            <Notebook size={18} aria-hidden="true" />
            Bitácora
          </NavLink>
          <NavLink to="/gestion/bodega">
            <Warehouse size={18} aria-hidden="true" />
            Bodega
          </NavLink>
          <NavLink to="/gestion/misiones">
            <Flag size={18} aria-hidden="true" />
            Misiones
          </NavLink>
          <NavLink to="/gestion/agenda">
            <CalendarDots size={18} aria-hidden="true" />
            Agenda
            {avisos > 0 && (
              <span className="contador-pestana" aria-label={`${avisos} ${avisos === 1 ? 'aviso' : 'avisos'}`}>{avisos}</span>
            )}
          </NavLink>
          <NavLink to="/gestion/foro">
            <ChatsCircle size={18} aria-hidden="true" />
            Foro
          </NavLink>
          <NavLink to="/gestion/comunidad">
            <UsersThree size={18} aria-hidden="true" />
            Comunidad
          </NavLink>
        </nav>
      </header>
      <Outlet context={{ huertoId: huerto.id, zonaHoraria: datos.zonaHoraria,
        huerto: datos, actualizarHuerto: setDatos } satisfies ContextoGestion} />
    </>
  )
}

export function useHuertoGestionado(): number {
  return useOutletContext<ContextoGestion>().huertoId
}

export function useZonaHorariaHuerto(): string {
  return useOutletContext<ContextoGestion>().zonaHoraria
}

export function useDatosHuertoGestionado() {
  return useOutletContext<ContextoGestion>()
}
