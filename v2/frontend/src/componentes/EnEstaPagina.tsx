import type { ReactNode } from 'react'

export interface Apartado {
  /** id del encabezado o sección de destino. */
  id: string
  texto: string
  /** Cifra opcional, por ejemplo el número de registros del apartado. */
  cifra?: number | null
}

/**
 * Índice de los apartados de un módulo de trabajo (REDISENO §3): orienta en pantallas largas sin ocultar ningún
 * formulario detrás de pestañas. Los enlaces son anclas; el destino recibe el foco del navegador.
 */
export function EnEstaPagina({ apartados, children }: Readonly<{ apartados: Apartado[]; children?: ReactNode }>) {
  return (
    <nav className="en-esta-pagina" aria-label="En esta página">
      <ul role="list">
        {apartados.map((a) => (
          <li key={a.id}>
            <a href={`#${a.id}`}>
              {a.texto}
              {a.cifra != null && <span className="en-esta-pagina-cifra cifra">{a.cifra}</span>}
            </a>
          </li>
        ))}
      </ul>
      {children}
    </nav>
  )
}
