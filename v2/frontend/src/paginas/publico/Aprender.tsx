import { useEffect, useState, type CSSProperties } from 'react'
import { Link, useParams, useSearchParams } from 'react-router'
import { ArrowLeftIcon, ArrowRightIcon, MoonStarsIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { LeccionVista } from '../../api/tipos'
import { AvisoError, Esqueleto, Vacio } from '../../componentes/Estado'
import { Procedencia } from '../../componentes/Procedencia'
import { Foto } from '../../componentes/Foto'
import { VideoBajoDemanda } from '../../componentes/VideoBajoDemanda'
import { practicaDe, practicaPorSlug } from '../../datos/practicas'

interface Partes {
  introduccion: string[]
  condicion: string | null
  pasos: string[]
}

/** El texto de la lección separa introducción, «Condición:» y «Pasos:» numerados (V6). */
function partesDe(contenido: string): Partes {
  const partes: Partes = { introduccion: [], condicion: null, pasos: [] }
  for (const bloque of contenido.split(/\n\s*\n/)) {
    const texto = bloque.trim()
    if (texto.startsWith('Condición:')) {
      partes.condicion = texto.slice('Condición:'.length).trim()
    } else if (texto.startsWith('Pasos:')) {
      partes.pasos = texto.split('\n').slice(1).map((l) => l.replace(/^\d+\.\s*/, '').trim()).filter(Boolean)
    } else if (texto) {
      partes.introduccion.push(texto)
    }
  }
  return partes
}

/** «Los cuidados no tienen una fase lunar de referencia» se distingue de un dato pendiente (REDISENO §5). */
function sinFase(condicion: string) {
  return /no tienen una fase|sin fase/i.test(condicion)
}

function useLecciones() {
  const [lecciones, setLecciones] = useState<LeccionVista[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    api.get<LeccionVista[]>('/api/publico/lecciones').then(setLecciones).catch((e) => setError(mensajeDe(e)))
  }, [])
  return { lecciones, error }
}

/**
 * HU-028: índice visual de las prácticas del ciclo (REDISENO §5). Cada tarjeta lleva a su detalle con enlace propio;
 * el filtro por etapa vive en la URL para que «atrás» lo conserve.
 */
export function Aprender() {
  const { lecciones, error } = useLecciones()
  const [parametros, setParametros] = useSearchParams()
  const etapa = parametros.get('etapa')
  const etapas = lecciones ? [...new Set(lecciones.map((l) => practicaDe(l.codigo).etapa))] : []
  const visibles = lecciones?.filter((l) => !etapa || practicaDe(l.codigo).etapa === etapa) ?? []

  return (
    <>
      <header className="portada portada-baja">
        <div className="portada-texto">
          <h1>Aprender</h1>
          <p className="bajada">
            Las prácticas del huerto medicinal tal como las describen los lineamientos del MSP: qué hacer, en qué fase
            de la luna y de dónde proviene cada indicación.
          </p>
        </div>
        <div className="portada-foto">
          <Foto id="campo-oyambaro" prioridad sizes="(min-width: 1024px) 600px, 100vw" conPie />
        </div>
      </header>

      <AvisoError>{error}</AvisoError>
      {lecciones && lecciones.length > 0 && (
        <fieldset className="filtros" aria-label="Filtrar por etapa">
          <button type="button" aria-pressed={!etapa} onClick={() => setParametros({}, { replace: true })}>
            Todas
          </button>
          {etapas.map((e) => (
            <button key={e} type="button" aria-pressed={etapa === e} onClick={() => setParametros({ etapa: e }, { replace: true })}>
              {e}
            </button>
          ))}
          <p className="filtros-conteo">
            <output>{visibles.length} {visibles.length === 1 ? 'práctica' : 'prácticas'}</output>
          </p>
        </fieldset>
      )}
      {lecciones === null && !error && (
        <div className="indice-practicas" aria-hidden="true">
          {[0, 1, 2, 3].map((i) => <Esqueleto key={i} alto={300} />)}
        </div>
      )}
      {lecciones?.length === 0 && <Vacio titulo="Aún no hay lecciones publicadas" />}
      {lecciones && lecciones.length > 0 && (
        <ul className="indice-practicas indice-lecciones lecciones" role="list">
          {visibles.map((l, i) => {
            const pr = practicaDe(l.codigo)
            const p = partesDe(l.contenido)
            return (
              // HU-028/CA-01: al abrir Aprender, cada lección presenta ya sus pasos, su condición y su referencia; el
              // detalle suma el texto completo y el video.
              <li key={l.codigo} id={l.codigo.toLowerCase()} className="revelar" style={{ '--orden': i } as CSSProperties}>
                <article className="tarjeta-leccion" aria-labelledby={`leccion-${l.codigo}`}>
                  <Foto id={pr.foto} decorativa sizes="(min-width: 1024px) 560px, (min-width: 640px) 50vw, 100vw" className="tarjeta-practica-foto" />
                  <div className="tarjeta-leccion-cuerpo">
                    <p className="tarjeta-practica-etapa">{pr.etapa}</p>
                    <h2 id={`leccion-${l.codigo}`} className="tarjeta-practica-titulo">
                      <Link to={`/aprender/${pr.slug}`}>{l.titulo}</Link>
                    </h2>
                    {p.condicion && (
                      <p className="tarjeta-leccion-luna">
                        <MoonStarsIcon size={18} aria-hidden="true" />
                        <span><strong>Condición:</strong> {sinFase(p.condicion) ? 'sin fase lunar de referencia' : p.condicion}</span>
                      </p>
                    )}
                    {p.pasos.length > 0 && (
                      <ol className="tarjeta-leccion-pasos" aria-label={`Pasos de «${l.titulo}»`}>
                        {p.pasos.map((paso) => <li key={paso}>{paso}</li>)}
                      </ol>
                    )}
                    {l.fuentes.map((f) => <Procedencia key={f.id} fuente={f} referencia={f.localizador} />)}
                    <Link className="enlace-accion tarjeta-leccion-mas" to={`/aprender/${pr.slug}`} aria-hidden="true" tabIndex={-1}>
                      {pr.video ? 'Ver la práctica completa y su video' : 'Ver la práctica completa'}
                      <ArrowRightIcon size={18} aria-hidden="true" />
                    </Link>
                  </div>
                </article>
              </li>
            )
          })}
        </ul>
      )}
      <p className="secundario">
        Consulta el origen de cada dato del producto en <Link to="/fuentes">Fuentes</Link>. La aplicación es educativa
        y no reemplaza la atención de salud.
      </p>
    </>
  )
}

/** Detalle de una práctica: pasos, condición lunar, multimedia y fuente con su localizador (REDISENO §5). */
export function PracticaDetalle() {
  const { practica = '' } = useParams()
  const { lecciones, error } = useLecciones()
  const pr = practicaPorSlug(practica)
  const leccion = lecciones?.find((l) => (pr ? l.codigo === pr.codigo : practicaDe(l.codigo).slug === practica))
  const info = leccion ? practicaDe(leccion.codigo) : pr
  const otras = lecciones?.filter((l) => l !== leccion) ?? []

  if (error) return <AvisoError>{error}</AvisoError>
  if (lecciones === null) return <Esqueleto alto={480} />
  if (!leccion || !info) {
    return (
      <Vacio titulo="No encontramos esa práctica">
        Puede que el enlace haya cambiado. <Link to="/aprender">Ver todas las prácticas</Link>.
      </Vacio>
    )
  }
  const p = partesDe(leccion.contenido)

  return (
    <>
      <nav className="regreso" aria-label="Regreso">
        <Link to="/aprender" className="enlace-accion">
          <ArrowLeftIcon size={18} weight="bold" aria-hidden="true" />
          Todas las prácticas
        </Link>
      </nav>
      <div className="detalle-practica">
        <article className="leccion-detalle" aria-labelledby="titulo-leccion">
          <p className="cabeza-contexto">{info.etapa}</p>
          <h1 id="titulo-leccion">{leccion.titulo}</h1>
          {p.introduccion.map((t) => <p key={t} className="entrada">{t}</p>)}
          {p.condicion && (
            <p className="leccion-condicion">
              <MoonStarsIcon size={22} aria-hidden="true" />
              <span>
                <strong>Condición lunar:</strong> {p.condicion}
                {sinFase(p.condicion) && <span className="secundario"> (sin fase de referencia, no es un dato pendiente)</span>}
              </span>
            </p>
          )}
          {p.pasos.length > 0 && (
            <>
              <h2>Pasos</h2>
              <ol className="leccion-pasos pasos-numerados">
                {p.pasos.map((paso) => <li key={paso}>{paso}</li>)}
              </ol>
            </>
          )}
          {leccion.fuentes.map((f) => (
            <Procedencia key={f.id} fuente={f} referencia={f.localizador} />
          ))}
        </article>
        <aside className="detalle-practica-medios" aria-label="Imágenes y video de la práctica">
          {info.video ? (
            <VideoBajoDemanda video={info.video} nivelTitulo="h2" />
          ) : (
            <Foto id={info.foto} sizes="(min-width: 1024px) 480px, 100vw" conPie />
          )}
          {info.video && <Foto id={info.foto} sizes="(min-width: 1024px) 480px, 100vw" conPie />}
        </aside>
      </div>
      {otras.length > 0 && (
        <section className="seccion-editorial" aria-labelledby="titulo-otras">
          <h2 id="titulo-otras">Otras prácticas</h2>
          <ul className="otras-practicas" role="list">
            {otras.map((l) => {
              const o = practicaDe(l.codigo)
              return (
                <li key={l.codigo}>
                  <Link className="tarjeta-mini" to={`/aprender/${o.slug}`}>
                    <Foto id={o.foto} decorativa sizes="120px" className="tarjeta-mini-foto" />
                    <span>
                      <span className="tarjeta-practica-etapa">{o.etapa}</span>
                      <span className="tarjeta-mini-titulo">{l.titulo}</span>
                    </span>
                    <ArrowRightIcon size={18} weight="bold" aria-hidden="true" />
                  </Link>
                </li>
              )
            })}
          </ul>
        </section>
      )}
    </>
  )
}
