import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { DotsThreeCircleIcon, LeafIcon, SignOutIcon } from '@phosphor-icons/react'
import { useSesion } from '../sesion/ContextoSesion'
import { CLASE_NIVEL, coincide, destinosDe } from './destinos'
import { CREDITO_LAMINAS } from '../datos/laminas'
import { CREDITO_MEDIOS } from '../datos/medios'
import { api } from '../api/cliente'

/** Identificación del entorno (GET /api/publico/entorno; RT-V2-01 y AD-V2-12). */
interface Entorno {
  demostracion: boolean
  version: string
}

/**
 * Estructura común: barra plana en el verde de la bolsa (marca, destinos, sesión). Por debajo de 1024 px la
 * navegación baja a una barra inferior con ícono y texto; cerrar sesión queda separado de ella.
 */
function varianteDe(pathname: string): 'trabajo' | 'institucional' | 'publica' {
  if (coincide(pathname, '/gestion')) return 'trabajo'
  if (coincide(pathname, '/msp')) return 'institucional'
  return 'publica'
}

export function Diseno() {
  const { sesion, cerrar } = useSesion()
  const [errorSalida, setErrorSalida] = useState<string | null>(null)
  const [saliendo, setSaliendo] = useState(false)
  const navegar = useNavigate()
  const { pathname } = useLocation()
  const principal = useRef<HTMLElement>(null)
  const primeraCarga = useRef(true)
  const [entorno, setEntorno] = useState<Entorno | null>(null)

  useEffect(() => {
    api.get<Entorno>('/api/publico/entorno').then(setEntorno).catch(() => setEntorno(null))
  }, [])

  // Al cambiar de pantalla, el foco va al contenido para los lectores de pantalla.
  useEffect(() => {
    if (primeraCarga.current) {
      primeraCarga.current = false
      return
    }
    principal.current?.focus({ preventScroll: true })
    window.scrollTo({ top: 0 })
  }, [pathname])

  async function salir() {
    if (saliendo) return
    setSaliendo(true)
    setErrorSalida(null)
    try {
      await cerrar()
      await navegar('/')
    } catch {
      setErrorSalida('No se confirmó el cierre de sesión. Revisa tu conexión y vuelve a intentarlo.')
    } finally {
      setSaliendo(false)
    }
  }

  const destinos = destinosDe(sesion)
  // «Más» se marca activo solo cuando la pantalla abierta no tiene destino propio en esa barra: un destino vigente
  // por nivel (REDISENO §3). Arriba el foro tiene su enlace; abajo vive en «Más».
  const enMasArriba = pathname === '/mas' || destinos.some((d) => d.nivel === 'mas' && coincide(pathname, d.a))
  const enMas = pathname === '/mas' || destinos.some((d) => d.nivel !== 'base' && coincide(pathname, d.a))
  // Tres estructuras con un solo sistema: pública editorial, trabajo del líder e institucional (REDISENO §7).
  const variante = varianteDe(pathname)

  return (
    <div className="pagina" data-variante={variante}>
      <a className="salto" href="#contenido">
        Saltar al contenido
      </a>

      <header className="barra">
        <div className="barra-interior">
          <Link to="/" className="marca">
            <LeafIcon size={24} weight="fill" aria-hidden="true" />
            <span className="marca-texto">
              Huertos Medicinales <span className="marca-linea">Comunitarios</span>
            </span>
          </Link>

          <nav className="nav-escritorio" aria-label="Principal">
            {destinos.filter((d) => d.nivel !== 'mas').map(({ a, texto, corto, icono: Icono, fin, nivel }) => (
              <NavLink key={a} to={a} end={fin} className={CLASE_NIVEL[nivel]}>
                <Icono size={20} aria-hidden="true" />
                {corto ? (
                  <>
                    <span className="rotulo-largo">{texto}</span>
                    <span className="rotulo-corto">{corto}</span>
                  </>
                ) : texto}
              </NavLink>
            ))}
            <Link to="/mas" className={enMasArriba ? 'active' : undefined} aria-current={pathname === '/mas' ? 'page' : undefined}>
              <DotsThreeCircleIcon size={20} aria-hidden="true" />
              Más
            </Link>
          </nav>

          {sesion.autenticado && (
            <button
              type="button"
              className="boton boton-tenue boton-pequeno boton-salir"
              onClick={salir}
              disabled={saliendo}
              aria-label="Cerrar sesión"
            >
              <SignOutIcon size={20} aria-hidden="true" />
              <span className="solo-escritorio">Cerrar sesión</span>
            </button>
          )}
        </div>
      </header>

      <div className="lienzo">
        <main id="contenido" className="contenido" ref={principal} tabIndex={-1}>
          {errorSalida && <p className="aviso aviso-error" role="alert">{errorSalida}</p>}
          <Outlet />
        </main>
      </div>

      <footer className="pie">
        <div className="pie-interior">
          <div className="pie-identidad">
            <p className="pie-nombre">
              <LeafIcon size={22} weight="fill" aria-hidden="true" />
              Huertos Medicinales Comunitarios
            </p>
            <p>
              Aplicación educativa de huertos medicinales con información de los lineamientos del MSP. El contenido se
              atribuye a su fuente y no reemplaza la atención de salud.
            </p>
            {entorno?.demostracion && (
              <p className="pie-demostracion">
                <strong>Demostración académica (EPN).</strong> Los huertos, comunidades, personas, expedientes y
                aportes de esta instancia son ficticios.
              </p>
            )}
          </div>
          <nav className="pie-enlaces" aria-label="Pie de página">
            <Link to="/fuentes">Fuentes del producto</Link>
            <Link to="/foro">Foro de las comunidades</Link>
            <Link to="/ranking">Ranking de huertos</Link>
            <Link to="/mas">Más destinos y ayuda</Link>
          </nav>
          <p className="pie-creditos">
            Fotografías y videos ilustrativos: {CREDITO_MEDIOS} (detalle en <Link to="/fuentes">Fuentes</Link>).
            Láminas botánicas: {CREDITO_LAMINAS}, vía{' '}
            <a href="https://commons.wikimedia.org/wiki/Category:K%C3%B6hler%27s_Medizinal-Pflanzen">
              Wikimedia Commons
            </a>
            . Mapa: © colaboradores de OpenStreetMap.
            {entorno && <> <span className="pie-version">Versión {entorno.version}</span></>}
          </p>
        </div>
      </footer>

      <nav className="nav-inferior" aria-label="Principal (móvil)">
        {destinos.filter((d) => d.nivel === 'base').map(({ a, texto, corto, icono: Icono, fin }) => (
          <NavLink key={a} to={a} end={fin}>
            {({ isActive }) => (
              <>
                <Icono size={24} weight={isActive ? 'fill' : 'regular'} aria-hidden="true" />
                {corto ?? texto}
              </>
            )}
          </NavLink>
        ))}
        <Link to="/mas" className={enMas ? 'active' : undefined} aria-current={pathname === '/mas' ? 'page' : undefined}>
          <DotsThreeCircleIcon size={24} weight={enMas ? 'fill' : 'regular'} aria-hidden="true" />
          Más
        </Link>
      </nav>
    </div>
  )
}
