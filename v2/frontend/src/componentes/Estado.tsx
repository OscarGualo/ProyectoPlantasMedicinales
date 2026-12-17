import type { CSSProperties, ReactNode } from 'react'
import { CheckCircleIcon, InfoIcon, PlantIcon, WarningCircleIcon } from '@phosphor-icons/react'

/** Aviso de error con el texto exacto del catálogo MSG. Se anuncia a los lectores de pantalla. */
export function AvisoError({ children, titulo }: Readonly<{ children: ReactNode; titulo?: string }>) {
  if (!children) return null
  return (
    <div className="aviso aviso-error" role="alert">
      <WarningCircleIcon size={20} weight="fill" aria-hidden="true" />
      <div>
        {titulo && <span className="aviso-titulo">{titulo}</span>}
        {children}
      </div>
    </div>
  )
}

export function AvisoExito({ children }: Readonly<{ children: ReactNode }>) {
  if (!children) return null
  return (
    <div className="aviso aviso-exito" role="status" aria-live="polite">
      <CheckCircleIcon size={20} weight="fill" aria-hidden="true" />
      <div>{children}</div>
    </div>
  )
}

export function AvisoInfo({ children }: Readonly<{ children: ReactNode }>) {
  if (!children) return null
  return (
    <div className="aviso aviso-info">
      <InfoIcon size={20} weight="fill" aria-hidden="true" />
      <div>{children}</div>
    </div>
  )
}

/** Estado vacío con una indicación de qué hacer a continuación. */
export function Vacio({ titulo, children, icono }: Readonly<{ titulo: string; children?: ReactNode; icono?: ReactNode }>) {
  return (
    <div className="vacio">
      {icono ?? <PlantIcon size={32} weight="duotone" aria-hidden="true" />}
      <strong>{titulo}</strong>
      {children && <p>{children}</p>}
    </div>
  )
}

/** Bloque de carga que reserva el espacio del contenido para evitar saltos (CLS). */
export function Esqueleto({ alto = 16, ancho = '100%', estilo }: Readonly<{
  alto?: number | string
  ancho?: number | string
  estilo?: CSSProperties
}>) {
  return <span className="esqueleto" aria-hidden="true" style={{ height: alto, width: ancho, ...estilo }} />
}

export function Cargando({ texto = 'Cargando…', lineas = 3 }: Readonly<{ texto?: string; lineas?: number }>) {
  return (
    <div role="status" aria-live="polite" style={{ display: 'grid', gap: 12 }}>
      <span className="solo-lectores">{texto}</span>
      <Esqueleto alto={32} ancho="55%" />
      {Array.from({ length: lineas }, (_, i) => (
        <Esqueleto key={i} alto={16} ancho={`${90 - i * 12}%`} />
      ))}
    </div>
  )
}
