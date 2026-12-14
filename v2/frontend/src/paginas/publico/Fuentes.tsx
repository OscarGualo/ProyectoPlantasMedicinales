import { useEffect, useState } from 'react'
import { ArrowSquareOut, Books } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { FuenteUso } from '../../api/tipos'
import { AvisoError, Cargando, Vacio } from '../../componentes/Estado'
import { citaDe } from '../../componentes/Procedencia'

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
          lunares y el mapa.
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
                <Books size={22} aria-hidden="true" />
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
                  <ArrowSquareOut size={16} aria-hidden="true" />
                  <span className="solo-lectores"> (se abre en otra pestaña)</span>
                </a>
              ) : (
                <p className="secundario">Referencia sin acceso en línea: se cita con su texto original.</p>
              )}
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
