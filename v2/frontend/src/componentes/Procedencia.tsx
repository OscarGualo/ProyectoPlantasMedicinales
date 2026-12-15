import type { FuenteVista } from '../api/tipos'

/** MSG-41: un dato que la fuente autorizada no informa se dice, no se deja en blanco (RV2-06, HU-Q-17). */
export const MSG_41 = 'Dato no informado en la fuente autorizada.'

/** Texto de un dato institucional o MSG-41 si falta. */
export function dato(valor: string | null | undefined) {
  return valor && valor.trim() !== '' ? valor : (
    <span className="no-informado">
      <span aria-hidden="true">No especificado</span>
      <span className="solo-lectores">{MSG_41}</span>
    </span>
  )
}

/** Título y autoría de una fuente, como se cita en el producto. */
export function citaDe(f: FuenteVista) {
  const autoria = [f.institucion, f.anio].filter(Boolean).join(', ')
  return autoria ? `${f.titulo} (${autoria})` : f.titulo
}

/**
 * Procedencia de un contenido institucional: fuente, pasaje y versión, con acceso a la referencia cuando existe
 * (RF-023, RV2-06).
 */
export function Procedencia({ fuente, referencia, version }: {
  fuente: FuenteVista | null
  referencia?: string | null
  version?: string | null
}) {
  if (!fuente) return <p className="fuente">Fuente: {MSG_41}</p>
  return (
    <p className="fuente">
      Fuente: {fuente.url ? (
        <a href={fuente.url} target="_blank" rel="noopener noreferrer">{citaDe(fuente)}</a>
      ) : citaDe(fuente)}
      {referencia ? ` · ${referencia}` : ''}
      {version ? ` · versión ${version}` : ''}
    </p>
  )
}
