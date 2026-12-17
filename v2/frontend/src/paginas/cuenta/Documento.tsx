import { useId } from 'react'
import { WarningCircleIcon } from '@phosphor-icons/react'
import type { DocumentoVista } from '../../api/tipos'

/** Texto versionado desplegable con su casilla de aceptación (RV2-02). */
export function Documento({ documento, marcado, alCambiar, error }: Readonly<{
  documento: DocumentoVista
  marcado: boolean
  alCambiar: (marcado: boolean) => void
  error?: string | null
}>) {
  const id = useId()
  return (
    <div className="documento">
      <details>
        <summary>
          Leer {documento.nombre} <span className="version">versión {documento.version}</span>
        </summary>
        <p className="documento-texto">{documento.contenido}</p>
      </details>
      <label className="casilla" htmlFor={id}>
        <input
          id={id}
          type="checkbox"
          data-campo={`acepta-${documento.tipo}`}
          checked={marcado}
          onChange={(e) => alCambiar(e.target.checked)}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : undefined}
        />
        <span>Acepto {documento.nombre}</span>
      </label>
      {error && (
        <p className="campo-error" id={`${id}-error`}>
          <WarningCircleIcon size={16} weight="fill" aria-hidden="true" />
          {error}
        </p>
      )}
    </div>
  )
}
