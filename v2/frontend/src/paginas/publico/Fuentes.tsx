import { useEffect, useState } from 'react'
import { ArrowSquareOutIcon, BooksIcon, FilmStripIcon, ImageIcon as Imagen } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { FuenteUso } from '../../api/tipos'
import { AvisoError, Cargando, Vacio } from '../../componentes/Estado'
import { citaDe } from '../../componentes/Procedencia'
import { Foto } from '../../componentes/Foto'
import { FOTOS, type IdFoto } from '../../datos/medios'

interface CreditoFoto {
  id: string
  title: string
  creator: string | null
  license: string
  licenseUrl: string | null
  page: string
  uso: string
  cambios: string
}

interface CreditoVideo {
  id: string
  titulo: string
  uso: string
  license: string
  licenseUrl: string
  cambios: string
  clips: { ref: string; title: string; page: string; creator: string | null }[]
}

interface Creditos {
  fotos: CreditoFoto[]
  videos: CreditoVideo[]
}

/** Procedencia de cada fotografía y video ilustrativo (REDISENO §6): autor, licencia, página, uso y cambios. */
function MediosIlustrativos() {
  const [creditos, setCreditos] = useState<Creditos | null>(null)
  useEffect(() => {
    fetch('/medios/credits.json').then((r) => (r.ok ? r.json() : null)).then(setCreditos).catch(() => setCreditos(null))
  }, [])
  if (!creditos) return null
  return (
    <section className="seccion-editorial" aria-labelledby="titulo-medios">
      <h2 id="titulo-medios">Fotografías y videos ilustrativos</h2>
      <p className="secundario medios-nota">
        Provienen de bancos libres y muestran escenas de referencia: no son evidencia de ningún huerto del producto.
        La fotografía que autoriza cada líder tiene prioridad sobre ellas.
      </p>
      <ul className="lista-medios" role="list">
        {creditos.fotos.map((f) => (
          <li key={f.id} className="medio">
            {f.id in FOTOS && <Foto id={f.id as IdFoto} decorativa sizes="96px" className="medio-miniatura" />}
            <div>
              <p className="medio-titulo">
                <Imagen size={18} aria-hidden="true" />
                {FOTOS[f.id as IdFoto]?.alt ?? f.title}
              </p>
              <p className="secundario">
                {f.creator ?? 'Autor sin nombre'} ·{' '}
                {f.licenseUrl ? <a href={f.licenseUrl}>{f.license}</a> : f.license} ·{' '}
                <a href={f.page}>página en Wikimedia Commons</a>
              </p>
              <p className="secundario">Uso: {f.uso}. Cambios: {f.cambios}.</p>
            </div>
          </li>
        ))}
        {creditos.videos.map((v) => (
          <li key={v.id} className="medio">
            <img className="medio-miniatura" src={`/medios/videos/${v.id}-portada.jpg`} alt="" width={96} height={54} decoding="async" />
            <div>
              <p className="medio-titulo">
                <FilmStripIcon size={18} aria-hidden="true" />
                Video «{v.titulo}»
              </p>
              <p className="secundario">
                Clips: {v.clips.map((c, i) => (
                  <span key={c.ref}>{i > 0 && ', '}<a href={c.page}>{c.title}</a>{c.creator && ` — ${c.creator}`}</span>
                ))} · <a href={v.licenseUrl}>{v.license}</a>
              </p>
              <p className="secundario">Uso: {v.uso}. Cambios: {v.cambios}.</p>
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}

/** HU-028 CA-02 y RF-109: cada referencia usada en fichas, lecciones, reglas y cartografía, con su acceso. */
export function Fuentes() {
  const [fuentes, setFuentes] = useState<FuenteUso[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.get<FuenteUso[]>('/api/publico/fuentes').then(setFuentes).catch((e) => setError(mensajeDe(e)))
  }, [])

  return (
    <>
      <header className="bolsa bolsa-compacta">
        <h1>Fuentes</h1>
        <p className="bajada">
          De dónde proviene cada dato que muestra la aplicación: el catálogo de plantas, las lecciones, las reglas
          lunares, el mapa y las fotografías y videos ilustrativos.
        </p>
      </header>
      <AvisoError>{error}</AvisoError>
      {fuentes === null && !error && <Cargando lineas={4} />}
      {fuentes?.length === 0 && <Vacio titulo="Aún no hay fuentes registradas" />}
      {fuentes && fuentes.length > 0 && (
        <ul className="lista-fuentes">
          {fuentes.map((f) => (
            <li key={f.id} className="etiqueta">
              <h2 className="fuente-titulo">
                <BooksIcon size={22} aria-hidden="true" />
                {citaDe(f)}
              </h2>
              {f.localizador && <p className="secundario">{f.localizador}</p>}
              <h3 className="solo-lectores">Dónde se usa</h3>
              <ul className="fuente-usos">
                {f.usos.map((u) => <li key={u}>{u}</li>)}
              </ul>
              {f.url ? (
                <a className="enlace-accion" href={f.url} target="_blank" rel="noopener noreferrer">
                  Consultar la referencia
                  <ArrowSquareOutIcon size={16} aria-hidden="true" />
                  <span className="solo-lectores"> (se abre en otra pestaña)</span>
                </a>
              ) : (
                <p className="secundario">Referencia sin acceso en línea: se cita con su texto original.</p>
              )}
            </li>
          ))}
        </ul>
      )}
      <MediosIlustrativos />
    </>
  )
}
