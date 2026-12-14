import type { EstadoExpediente } from '../../api/tipos'

/** Estado de un expediente de ficha tal como lo leen el líder y el MSP. */
export const ETIQUETA_EXPEDIENTE: Record<EstadoExpediente, string> = {
  PENDIENTE: 'En revisión',
  VALIDADA: 'Validada',
  OBSERVADA: 'Observada',
  REVOCADA: 'Validación revocada',
}

export const fechaHora = (iso: string) =>
  new Date(iso).toLocaleString('es-EC', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })
