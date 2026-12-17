import { useEffect, useMemo, useRef, useState, type CSSProperties } from 'react'
import { Link } from 'react-router'
import { MapContainer, Marker, Popup, TileLayer } from 'react-leaflet'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { ArrowRightIcon, CalendarDotsIcon, ListBulletsIcon, MapPinIcon, MapTrifoldIcon, PlayCircleIcon } from '@phosphor-icons/react'
import type { Map as MapaLeaflet, Marker as MarcadorLeaflet } from 'leaflet'
import { Foto } from '../componentes/Foto'
import { VideoBajoDemanda } from '../componentes/VideoBajoDemanda'
import { PRACTICAS } from '../datos/practicas'
import { VIDEOS } from '../datos/medios'
import { api, mensajeDe } from '../api/cliente'
import type { ResumenHuerto } from '../api/tipos'
import { AvisoError, AvisoInfo, Esqueleto, Vacio } from '../componentes/Estado'

// Marcador con forma de etiqueta colgante y una hoja: vectorial, sin imágenes que descargar.
const HOJA_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 256 256" fill="currentColor" aria-hidden="true">' +
  '<path d="M223.45,40.07a8,8,0,0,0-7.52-7.52C139.8,28.08,78.82,51,52.82,94a87.09,87.09,0,0,0-12.76,49A101.72,101.72,0,0,0,46.7,175.2a4,4,0,0,0,6.61,1.43l85-86.3a8,8,0,0,1,11.32,11.32L56.74,195.94,42.55,210.13a8.2,8.2,0,0,0-.6,11.1,8,8,0,0,0,11.71.43l16.79-16.79c14.14,6.84,28.41,10.57,42.56,11.07q1.67.06,3.33.06A86.93,86.93,0,0,0,162,203.18C205,177.18,227.93,116.21,223.45,40.07Z"/></svg>'

const icono = L.divIcon({
  className: '',
  html: `<span class="marcador-etiqueta">${HOJA_SVG}</span>`,
  iconSize: [30, 38],
  iconAnchor: [15, 38],
  popupAnchor: [0, -36],
})

const MSG_42 = 'Aún no hay huertos publicados para mostrar.'
const MSG_43 = 'El mapa no está disponible. Puedes consultar los huertos en la lista.'

const CENTRO_ECUADOR: [number, number] = [-1.4, -78.4]

const plural = (n: number, uno: string, varios: string) => `${n} ${n === 1 ? uno : varios}`

const CLAVE_VISTA = 'huertos:vista-inicio'

/**
 * HU-010: portada pública. Descubrir huertos sigue siendo la primera tarea (REDISENO §5): la portada editorial es
 * baja y su acción principal lleva al mapa, que comparte la selección con la lista equivalente. En celular, «Ver
 * lista / Ver mapa» alterna las dos vistas y recuerda la elección. Debajo, las prácticas con su fotografía, el
 * calendario y el video de presentación, que solo se descarga al pulsarlo.
 */
export function Mapa() {
  const [falloMapa, setFalloMapa] = useState(false)
  const [huertos, setHuertos] = useState<ResumenHuerto[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [seleccion, setSeleccion] = useState<number | null>(null)
  const [vista, setVista] = useState<'mapa' | 'lista'>(() => (sessionStorage.getItem(CLAVE_VISTA) === 'lista' ? 'lista' : 'mapa'))
  const [mapa, setMapa] = useState<MapaLeaflet | null>(null)
  const marcadores = useRef(new Map<number, MarcadorLeaflet>())

  useEffect(() => {
    if (falloMapa) setVista('lista')
  }, [falloMapa])

  useEffect(() => {
    api
      .get<ResumenHuerto[]>('/api/publico/huertos')
      .then(setHuertos)
      .catch((e) => setError(mensajeDe(e)))
  }, [])

  const provincias = useMemo(() => new Set(huertos?.map((h) => h.provincia).filter(Boolean)).size, [huertos])
  const plantas = useMemo(() => huertos?.reduce((s, h) => s + h.plantas, 0) ?? 0, [huertos])

  function cambiarVista(v: 'mapa' | 'lista') {
    setVista(v)
    sessionStorage.setItem(CLAVE_VISTA, v)
    // Leaflet mide su contenedor: al volver a mostrarse, recalcula su tamaño.
    if (v === 'mapa') requestAnimationFrame(() => mapa?.invalidateSize())
  }

  function verEnMapa(h: ResumenHuerto) {
    setSeleccion(h.id)
    if (vista === 'lista') cambiarVista('mapa')
    const reducir = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    requestAnimationFrame(() => {
      if (!mapa) return
      if (reducir) mapa.setView([h.latitud, h.longitud], 11)
      else mapa.flyTo([h.latitud, h.longitud], 11, { duration: 0.6 })
      marcadores.current.get(h.id)?.openPopup()
    })
  }

  return (
    <>
      <section className="portada" aria-labelledby="titulo-inicio">
        <div className="portada-texto">
          <h1 id="titulo-inicio">Huertos medicinales del Ecuador</h1>
          <p className="bajada">
            Cada huerto comunitario muestra sus plantas, la fuente de sus prácticas y lo que siembra según la luna.
            Elige uno en el mapa para leer su etiqueta.
          </p>
          <div className="acciones portada-acciones">
            <a className="boton" href="#explorar">
              <MapTrifoldIcon size={20} aria-hidden="true" />
              Explorar huertos
            </a>
            <a className="boton boton-secundario" href="#conocer">
              <PlayCircleIcon size={20} aria-hidden="true" />
              Conocer el proyecto <span className="cifra">· 0:{String(VIDEOS.presentacion.duracion).padStart(2, '0')}</span>
            </a>
          </div>
          <div className="conteos" aria-live="polite">
            {huertos ? (
              <>
                <p className="conteo">
                  <strong>{huertos.length}</strong>
                  <span>{huertos.length === 1 ? 'huerto publicado' : 'huertos publicados'}</span>
                </p>
                <p className="conteo">
                  <strong>{provincias}</strong>
                  <span>{provincias === 1 ? 'provincia' : 'provincias'}</span>
                </p>
                <p className="conteo">
                  <strong>{plantas}</strong>
                  <span>{plantas === 1 ? 'planta registrada' : 'plantas registradas'}</span>
                </p>
              </>
            ) : (
              !error && <Esqueleto alto={52} ancho={320} />
            )}
          </div>
        </div>
        <div className="portada-foto">
          <Foto id="minga-ladera" prioridad sizes="(min-width: 1024px) 600px, 100vw" conPie />
        </div>
      </section>

      <section id="explorar" className="explorar" aria-labelledby="titulo-lista">
        <div className="explorar-cabeza">
          <h2 id="titulo-lista" tabIndex={-1}>Huertos publicados</h2>
          <fieldset className="conmutador-vista" aria-label="Forma de ver los huertos">
            <button type="button" aria-pressed={vista === 'mapa'} onClick={() => cambiarVista('mapa')}>
              <MapTrifoldIcon size={18} aria-hidden="true" />
              Ver mapa
            </button>
            <button type="button" aria-pressed={vista === 'lista'} onClick={() => cambiarVista('lista')}>
              <ListBulletsIcon size={18} aria-hidden="true" />
              Ver lista{huertos ? ` (${huertos.length})` : ''}
            </button>
          </fieldset>
        </div>

        {/* HU-010 CA-03: sin teselas, MSG-43 y la lista enlazada sigue disponible. */}
        {falloMapa && (
          <AvisoInfo>
            {MSG_43} <a href="#titulo-lista">Ir a la lista</a>
          </AvisoInfo>
        )}
        <AvisoError>{error}</AvisoError>

        <div className="explorar-cuerpo" data-vista={vista}>
          <div className="ventana-mapa" data-testid="mapa">
            <MapContainer
              center={CENTRO_ECUADOR}
              zoom={6}
              scrollWheelZoom={false}
              className="mapa-lienzo"
              ref={setMapa}
              aria-label="Mapa de huertos publicados en el Ecuador"
            >
              <TileLayer
                eventHandlers={{ tileerror: () => setFalloMapa(true) }}
                attribution='&copy; <a href="https://www.openstreetmap.org/copyright">colaboradores de OpenStreetMap</a>'
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
              />
              {huertos?.map((h) => (
                <Marker
                  key={h.id}
                  position={[h.latitud, h.longitud]}
                  icon={icono}
                  title={h.nombre}
                  alt={h.nombre}
                  ref={(m) => {
                    if (m) marcadores.current.set(h.id, m)
                    else marcadores.current.delete(h.id)
                  }}
                  eventHandlers={{ click: () => setSeleccion(h.id) }}
                >
                  <Popup>
                    <span className="popup-titulo">{h.nombre}</span>
                    <span className="secundario">
                      {[h.parroquia, h.provincia].filter(Boolean).join(', ')} · {plural(h.plantas, 'planta', 'plantas')}
                    </span>
                    <div style={{ marginTop: 8 }}>
                      <Link to={`/huertos/${h.id}`}>Leer la etiqueta del huerto</Link>
                    </div>
                  </Popup>
                </Marker>
              ))}
            </MapContainer>
          </div>

          <div className="explorar-lista">
            {huertos === null && !error && (
              <div className="lista-huertos" aria-hidden="true">
                {[0, 1, 2].map((i) => (
                  <Esqueleto key={i} alto={160} />
                ))}
              </div>
            )}
            {huertos?.length === 0 && (
              <Vacio titulo={MSG_42}>
                Un huerto aparece aquí y en el mapa cuando el MSP valida su ficha y su líder confirma la publicación.
              </Vacio>
            )}
            {huertos && huertos.length > 0 && (
              <ul className="lista-huertos" aria-labelledby="titulo-lista">
                {huertos.map((h) => (
                  <li key={h.id} className="tarjeta-huerto" aria-current={seleccion === h.id ? 'true' : undefined}>
                    <h3 className="tarjeta-huerto-nombre">
                      <Link to={`/huertos/${h.id}`}>{h.nombre}</Link>
                    </h3>
                    <p className="secundario">{h.comunidad}</p>
                    <p className="tarjeta-huerto-lugar">
                      <MapPinIcon size={16} aria-hidden="true" />
                      {[h.parroquia, h.provincia].filter(Boolean).join(', ') || 'Ubicación sin registrar'}
                    </p>
                    <p className="tarjeta-huerto-cifras">
                      <span><strong className="cifra">{h.plantas}</strong> {h.plantas === 1 ? 'planta' : 'plantas'}</span>
                      <span><strong className="cifra">{h.cultivos}</strong> {h.cultivos === 1 ? 'cultivo' : 'cultivos'}</span>
                    </p>
                    <div className="tarjeta-huerto-acciones">
                      <Link className="enlace-accion" to={`/huertos/${h.id}`} aria-hidden="true" tabIndex={-1}>
                        Leer la etiqueta
                        <ArrowRightIcon size={18} weight="bold" aria-hidden="true" />
                      </Link>
                      {!falloMapa && (
                        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => verEnMapa(h)}>
                          <MapPinIcon size={18} aria-hidden="true" />
                          <span>Ver en el mapa<span className="solo-lectores">: {h.nombre}</span></span>
                        </button>
                      )}
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      </section>

      <section className="seccion-editorial" aria-labelledby="titulo-practicas">
        <div className="seccion-editorial-cabeza">
          <h2 id="titulo-practicas">Qué se hace en un huerto medicinal</h2>
          <Link className="enlace-accion" to="/aprender">
            Todas las prácticas
            <ArrowRightIcon size={18} weight="bold" aria-hidden="true" />
          </Link>
        </div>
        <ul className="indice-practicas" role="list">
          {PRACTICAS.map((p, i) => (
            <li key={p.codigo} className="revelar" style={{ '--orden': i } as CSSProperties}>
              <Link className="tarjeta-practica" to={`/aprender/${p.slug}`}>
                <Foto id={p.foto} decorativa sizes="(min-width: 1024px) 300px, (min-width: 640px) 50vw, 100vw" className="tarjeta-practica-foto" />
                <span className="tarjeta-practica-etapa">{p.etapa}</span>
                <span className="tarjeta-practica-resumen">{p.resumen}</span>
              </Link>
            </li>
          ))}
        </ul>
      </section>

      <section className="franja-luna" aria-labelledby="titulo-luna">
        <Foto id="luna-llena" decorativa sizes="320px" className="franja-luna-foto" />
        <div>
          <h2 id="titulo-luna">Sembrar y cosechar con la luna</h2>
          <p>
            El calendario muestra la fase de cada día, la regla cultural que aplica a cada práctica y su fuente, por
            separado.
          </p>
          <Link className="boton boton-claro" to="/calendario">
            <CalendarDotsIcon size={20} aria-hidden="true" />
            Abrir el calendario lunar
          </Link>
        </div>
      </section>

      <section id="conocer" className="seccion-editorial conocer" aria-labelledby="titulo-conocer">
        <div className="conocer-texto">
          <h2 id="titulo-conocer">Conocer el proyecto</h2>
          <p>
            Las comunidades registran lo que hacen en su huerto, el MSP valida cada ficha antes de publicarla y
            cualquier persona puede aprender de las prácticas con su fuente.
          </p>
          <p className="secundario">
            Aplicación educativa: no reemplaza la atención de salud.
          </p>
        </div>
        <VideoBajoDemanda video="presentacion" />
      </section>
    </>
  )
}
