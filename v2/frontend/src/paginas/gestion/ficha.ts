import { api } from '../../api/cliente'
import type { EstadoFicha, HuertoGestion, ParteCroquis, TipoCerca, TipoHuerto, TipoZona } from '../../api/tipos'

/** Cuerpo de PUT /api/huertos/{id}/ficha: la ficha completa sobre la revisión que se abrió. */
export interface DatosFicha {
  revisionEsperada: number
  nombre: string | null
  descripcion: string | null
  provincia: string | null
  parroquia: string | null
  direccion: string | null
  latitud: number | null
  longitud: number | null
  superficieM2: number | null
  tipoHuerto: TipoHuerto | null
  tipoCerca: TipoCerca | null
  plantilla: string | null
  tipoSuelo: string | null
  fuenteAgua: string | null
  tecnicaRiego: string | null
  tipoAbono: string | null
  partes?: ParteCroquis[]
}

/** Ficha vigente como base de un cambio: cada formulario reemplaza solo sus campos. */
export function fichaDe(h: HuertoGestion): DatosFicha {
  return {
    revisionEsperada: h.revision,
    nombre: h.nombre,
    descripcion: h.descripcion,
    provincia: h.provincia,
    parroquia: h.parroquia,
    direccion: h.direccion,
    latitud: h.latitud,
    longitud: h.longitud,
    superficieM2: h.superficieM2,
    tipoHuerto: h.tipoHuerto,
    tipoCerca: h.tipoCerca,
    plantilla: h.plantilla,
    tipoSuelo: h.tipoSuelo,
    fuenteAgua: h.fuenteAgua,
    tecnicaRiego: h.tecnicaRiego,
    tipoAbono: h.tipoAbono,
  }
}

export function guardarFicha(huerto: HuertoGestion, cambios: Partial<DatosFicha>) {
  return api.put<HuertoGestion>(`/api/huertos/${huerto.id}/ficha`, { ...fichaDe(huerto), ...cambios })
}

/** Mensaje de éxito: dice si hubo revisión nueva y si el huerto salió de las vistas públicas (RV2-03.2). */
export function resultadoGuardado(antes: HuertoGestion, despues: HuertoGestion, que: string): string {
  if (despues.revision === antes.revision) return `${que}: no había cambios que guardar.`
  const base = `${que} en la revisión ${despues.revision}.`
  return despues.publicacionRetirada
    ? `${base} El huerto salió del mapa público hasta que el MSP valide esta revisión y la publiques.`
    : base
}

export const TIPOS_HUERTO: { valor: TipoHuerto; etiqueta: string }[] = [
  { valor: 'TIERRA', etiqueta: 'En tierra' },
  { valor: 'VERTICAL', etiqueta: 'Vertical' },
  { valor: 'COLGANTE', etiqueta: 'Colgante' },
  { valor: 'RECIPIENTES', etiqueta: 'En recipientes' },
]

export const TIPOS_CERCA: { valor: TipoCerca; etiqueta: string }[] = [
  { valor: 'CERCA_VIVA', etiqueta: 'Cerca viva' },
  { valor: 'MALLA', etiqueta: 'Malla' },
  { valor: 'MADERA', etiqueta: 'Madera' },
  { valor: 'SIN_CERCA', etiqueta: 'Sin cerca' },
]

export const TIPOS_ZONA: { valor: TipoZona; etiqueta: string }[] = [
  { valor: 'CULTIVO', etiqueta: 'Cultivo' },
  { valor: 'CAMINO', etiqueta: 'Camino' },
  { valor: 'CERCA', etiqueta: 'Cerca' },
  { valor: 'BODEGA', etiqueta: 'Bodega' },
]

export const ESTADOS_FICHA: Record<EstadoFicha, string> = {
  BORRADOR: 'Borrador',
  EN_REVISION: 'En revisión',
  OBSERVADO: 'Observado',
  VALIDADO: 'Validado',
  PUBLICADO: 'Publicado',
  REVOCADO: 'Revocado',
}
