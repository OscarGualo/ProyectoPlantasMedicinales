import type { IdFoto } from './medios'
import type { VIDEOS } from './medios'

/**
 * Presentación visual de cada lección de Aprender (REDISENO §5): ruta propia, etapa y fotografía que distingue la
 * tarea a primera vista. El texto, la condición lunar y la fuente siguen viniendo de /api/publico/lecciones.
 */
export interface Practica {
  codigo: string
  slug: string
  etapa: string
  /** Resumen de una línea para el índice. */
  resumen: string
  foto: IdFoto
  video?: keyof typeof VIDEOS
}

export const PRACTICAS: Practica[] = [
  {
    codigo: 'PREPARACION_SUELO',
    slug: 'preparar-el-suelo',
    etapa: 'Preparación',
    resumen: 'Retirar la maleza, abonar y dejar reposar la tierra en luna oscura.',
    foto: 'yunta-andina',
    video: 'preparar-suelo',
  },
  {
    codigo: 'SIEMBRA_FASE_LUNAR',
    slug: 'sembrar',
    etapa: 'Siembra',
    resumen: 'Sembrar en cuarto creciente o luna llena, con el ritual de producción.',
    foto: 'semillas-mano',
  },
  {
    codigo: 'CUIDADO_AVANCE',
    slug: 'cuidar-los-brotes',
    etapa: 'Cuidados',
    resumen: 'Deshierbar, reponer, aporcar y regar los brotes en crecimiento.',
    foto: 'maiz-frejol',
  },
  {
    codigo: 'COSECHA_SEGUN_PARTE',
    slug: 'cosechar',
    etapa: 'Cosecha',
    resumen: 'Cosechar en la fase que corresponde a la parte de la planta.',
    foto: 'manzanilla-flor',
  },
]

const RESPALDO: Practica = {
  codigo: '',
  slug: '',
  etapa: 'Práctica',
  resumen: '',
  foto: 'campo-oyambaro',
}

export function practicaDe(codigo: string): Practica {
  return PRACTICAS.find((p) => p.codigo === codigo) ?? { ...RESPALDO, codigo, slug: codigo.toLowerCase().replace(/_/g, '-') }
}

export function practicaPorSlug(slug: string): Practica | undefined {
  return PRACTICAS.find((p) => p.slug === slug) ?? PRACTICAS.find((p) => p.codigo.toLowerCase().replace(/_/g, '-') === slug)
}
