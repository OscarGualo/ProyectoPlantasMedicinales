import { useEffect, useState, type CSSProperties } from 'react'
import { Link, useLocation } from 'react-router'
import { BookOpenText, MoonStars } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { LeccionVista } from '../../api/tipos'
import { AvisoError, Esqueleto, Vacio } from '../../componentes/Estado'
import { Procedencia } from '../../componentes/Procedencia'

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

/** HU-028: prácticas del ciclo del huerto con sus pasos, condición lunar y fuente, sin iniciar sesión. */
export function Aprender() {
  const { hash } = useLocation()
  const [lecciones, setLecciones] = useState<LeccionVista[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.get<LeccionVista[]>('/api/publico/lecciones').then(setLecciones).catch((e) => setError(mensajeDe(e)))
  }, [])

  // Desplazarse a la leccion indicada cuando ya este cargada.
  useEffect(() => {
    if (!hash || !lecciones) return

    let codigo: string
    try {
      codigo = decodeURIComponent(hash.slice(1))
    } catch {
      codigo = hash.slice(1)
    }

    document.getElementById(codigo)?.scrollIntoView({ behavior: 'auto', block: 'start' })
  }, [hash, lecciones])

  return (
    <>
      <header className="bolsa bolsa-compacta">
        <h1>Aprender</h1>
        <p className="bajada">
          Las prácticas del huerto medicinal tal como las describen los lineamientos del MSP: qué hacer, en qué fase de
          la luna y de dónde proviene cada indicación.
        </p>
      </header>

      <AvisoError>{error}</AvisoError>
      {lecciones === null && !error && (
        <div className="lecciones" aria-hidden="true">
          {[0, 1, 2].map((i) => <Esqueleto key={i} alto={320} />)}
        </div>
      )}
      {lecciones?.length === 0 && <Vacio titulo="Aún no hay lecciones publicadas" />}
      {lecciones && lecciones.length > 0 && (
        <div className="aprendizaje">
          <nav className="indice-lecciones" aria-label="Índice de prácticas">
            <h2>Prácticas</h2>
            <ol>
              {lecciones.map((l, i) => (
                <li key={l.codigo}>
                  <a href={`#${l.codigo.toLowerCase()}`}>
                    <span className="indice-numero">{String(i + 1).padStart(2, '0')}</span>
                    <span>{l.titulo}</span>
                  </a>
                </li>
              ))}
            </ol>
          </nav>

          <ol className="lecciones">
            {lecciones.map((l, i) => {
              const p = partesDe(l.contenido)
              return (
                <li key={l.codigo} id={l.codigo.toLowerCase()} className="revelar" style={{ '--orden': i } as CSSProperties}>
                  <article className="etiqueta leccion" aria-labelledby={`titulo-${l.codigo}`}>
                    <h2 id={`titulo-${l.codigo}`} className="etiqueta-nombre">
                      <BookOpenText size={26} aria-hidden="true" />
                      {l.titulo}
                    </h2>
                    {p.introduccion.map((t) => <p key={t}>{t}</p>)}
                    {p.condicion && (
                      <p className="leccion-condicion">
                        <MoonStars size={22} aria-hidden="true" />
                        <span><strong>Condición lunar:</strong> {p.condicion}</span>
                      </p>
                    )}
                    {p.pasos.length > 0 && (
                      <>
                        <h3>Pasos</h3>
                        <ol className="leccion-pasos">
                          {p.pasos.map((paso) => <li key={paso}>{paso}</li>)}
                        </ol>
                      </>
                    )}
                    {l.fuentes.map((f) => (
                      <Procedencia key={f.id} fuente={f} referencia={f.localizador} />
                    ))}
                  </article>
                </li>
              )
            })}
          </ol>
        </div>
      )}
      <p className="secundario">
        Consulta el origen de cada dato del producto en <Link to="/fuentes">Fuentes</Link>. La aplicación es educativa
        y no reemplaza la atención de salud.
      </p>
    </>
  )
}
