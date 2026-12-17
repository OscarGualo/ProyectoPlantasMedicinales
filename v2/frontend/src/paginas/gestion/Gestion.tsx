import { useEffect, useState } from 'react'
import { api, mensajeDe } from '../../api/cliente'
import type { HuertoGestion } from '../../api/tipos'
import { AvisoError, Cargando } from '../../componentes/Estado'
import { Link, NavLink, Outlet, useLocation, useOutletContext } from 'react-router'
import { CalendarDots, CaretDown, ChatsCircle, Eye, Flag, Flower, House, Notebook, Plant, UsersThree, Warehouse } from '@phosphor-icons/react'
import type { Icon } from '@phosphor-icons/react'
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

interface Modulo {
  a: string
  texto: string
  icono: Icon
  fin?: boolean
}

/** Módulos del líder agrupados por la pregunta que responden (REDISENO §3). */
const GRUPOS: { titulo: string; modulos: Modulo[] }[] = [
  {
    titulo: 'Huerto',
    modulos: [
      { a: '/gestion', texto: 'Huerto', icono: House, fin: true },
      { a: '/gestion/plantas', texto: 'Plantas', icono: Flower },
      { a: '/gestion/cultivos', texto: 'Cultivos', icono: Plant },
    ],
  },
  {
    titulo: 'Trabajo de campo',
    modulos: [
      { a: '/gestion/bitacora', texto: 'Bitácora', icono: Notebook },
      { a: '/gestion/agenda', texto: 'Agenda', icono: CalendarDots },
      { a: '/gestion/bodega', texto: 'Bodega', icono: Warehouse },
      { a: '/gestion/misiones', texto: 'Misiones', icono: Flag },
    ],
  },
  {
    titulo: 'Comunidad',
    modulos: [
      { a: '/gestion/comunidad', texto: 'Comunidad', icono: UsersThree },
      { a: '/gestion/foro', texto: 'Revisar aportes', icono: ChatsCircle },
    ],
  },
]

function moduloVigente(ruta: string): Modulo {
  const todos = GRUPOS.flatMap((g) => g.modulos)
  return todos.filter((m) => !m.fin && (ruta === m.a || ruta.startsWith(m.a + '/')))
    .sort((x, y) => y.a.length - x.a.length)[0] ?? todos[0]
}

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
  const [menuAbierto, setMenuAbierto] = useState(false)
  useEffect(() => setMenuAbierto(false), [pathname])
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

  const vigente = moduloVigente(pathname)
  return (
    <>
      <header className="cabeza-gestion">
        <div className="fila">
          <div>
            <p className="cabeza-contexto">Mi huerto</p>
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
          {datos.publicado && (
            <Link className="boton boton-secundario boton-pequeno" to={`/huertos/${huerto.id}`}>
              <Eye size={18} aria-hidden="true" />
              Ver etiqueta pública
            </Link>
          )}
        </div>
      </header>
      <div className="trabajo">
        <div className="trabajo-lateral">
          <button
            type="button"
            className="selector-modulo"
            aria-expanded={menuAbierto}
            aria-controls="nav-gestion"
            onClick={() => setMenuAbierto((v) => !v)}
          >
            <span>
              <span className="selector-modulo-rotulo">Módulo</span>
              <span className="selector-modulo-valor">{vigente.texto}</span>
            </span>
            <CaretDown size={20} aria-hidden="true" />
          </button>
          <nav id="nav-gestion" className="nav-trabajo" data-abierto={menuAbierto} aria-label="Gestión del huerto">
            {GRUPOS.map((g) => (
              <div key={g.titulo} className="nav-trabajo-grupo">
                <p className="nav-trabajo-titulo" aria-hidden="true">{g.titulo}</p>
                <ul role="list" aria-label={g.titulo}>
                  {g.modulos.map(({ a, texto, icono: Icono, fin }) => (
                    <li key={a}>
                      <NavLink to={a} end={fin}>
                        <Icono size={20} aria-hidden="true" />
                        {texto}
                        {a === '/gestion/agenda' && avisos > 0 && (
                          <span className="contador-pestana" aria-label={`${avisos} ${avisos === 1 ? 'aviso' : 'avisos'}`}>{avisos}</span>
                        )}
                      </NavLink>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </nav>
        </div>
        <div className="trabajo-contenido">
          <Outlet context={{ huertoId: huerto.id, zonaHoraria: datos.zonaHoraria,
            huerto: datos, actualizarHuerto: setDatos } satisfies ContextoGestion} />
        </div>
      </div>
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
