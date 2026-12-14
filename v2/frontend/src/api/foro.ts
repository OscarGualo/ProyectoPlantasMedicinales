import type { AportePublico, EstadoAporte } from './tipos'

/** Estado de una versión del foro con texto (el color del sello no lo comunica solo). */
export const ESTADOS_APORTE: Record<EstadoAporte, string> = {
  PENDIENTE: 'Pendiente',
  PUBLICADA: 'Publicada',
  RECHAZADA: 'Requiere cambios',
  RETIRADA: 'Retirada',
}

export const fechaForo = (iso: string) =>
  new Date(iso).toLocaleString('es-EC', { day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit' })

export interface Hilo {
  tema: AportePublico
  respuestas: AportePublico[]
}

/** La consulta pública entrega cada tema seguido de sus respuestas; aquí se agrupan en hilos. */
export function agruparHilos(aportes: AportePublico[]): Hilo[] {
  const hilos: Hilo[] = []
  for (const a of aportes) {
    if (a.temaId === null) hilos.push({ tema: a, respuestas: [] })
    else hilos.find((h) => h.tema.id === a.temaId)?.respuestas.push(a)
  }
  return hilos
}

/** Límites del servidor (ServicioForo): título, contenido y motivo. */
export const TITULO_MAXIMO = 180
export const CONTENIDO_MAXIMO = 5000
export const MOTIVO_MAXIMO = 1000
export const REGLA_MAXIMA = 80
