import { BookOpenTextIcon, CalendarDotsIcon, ChatsCircleIcon, FlagIcon, IdentificationCardIcon, MapTrifoldIcon, PlantIcon, SealCheckIcon, SignInIcon, TrophyIcon } from '@phosphor-icons/react'
import type { Icon } from '@phosphor-icons/react'
import { tieneFacultad } from '../api/tipos'
import type { Sesion } from '../api/tipos'

/**
 * Destino de la navegación principal (HU-001 CA-01). El nivel decide dónde aparece:
 * - base: en la barra inferior (celular y tableta) y en la superior;
 * - amplio: en la barra superior desde 1024 px; por debajo, en «Más»;
 * - mas: solo en «Más» (la barra superior tiene 1100 px útiles y no admite todos los destinos del perfil).
 * Ambas barras terminan en «Más»; la inferior lleva cuatro destinos base y «Más» (cinco como máximo).
 */
export interface Destino {
  a: string
  texto: string
  corto?: string
  detalle: string
  icono: Icon
  fin: boolean
  nivel: 'base' | 'amplio' | 'mas'
}

export const CLASE_NIVEL: Record<Destino['nivel'], string | undefined> = {
  base: undefined,
  amplio: 'solo-amplio',
  mas: undefined,
}

export function coincide(ruta: string, destino: string) {
  return ruta === destino || ruta.startsWith(destino + '/')
}

/** Destinos por perfil: mapa, calendario y aprender para todos; el primero del rol en la barra; el resto en «Más». */
export function destinosDe(sesion: Sesion): Destino[] {
  const rol: Omit<Destino, 'nivel'>[] = []
  if (!sesion.autenticado) {
    rol.push({ a: '/ingresar', texto: 'Ingresar', detalle: 'Entra con tu cuenta o crea una nueva.', icono: SignInIcon, fin: false })
  } else {
    if (sesion.huertos.length > 0) {
      rol.push({ a: '/gestion', texto: 'Mi huerto', detalle: 'Plantas, cultivos, bitácora, comunidad y revisiones del huerto que lideras.', icono: PlantIcon, fin: false })
    } else if (sesion.comunidades.length > 0) {
      rol.push({ a: '/progreso', texto: 'Mis misiones', corto: 'Misiones', detalle: 'Tu avance en las misiones de la campaña de tu comunidad.', icono: FlagIcon, fin: false })
    }
    if (tieneFacultad(sesion, 'REVISION_MSP')) {
      rol.push({ a: '/msp', texto: 'Panel MSP', detalle: 'Expedientes de huertos por revisar.', icono: SealCheckIcon, fin: false })
    } else if (tieneFacultad(sesion, 'CATALOGO_MSP')) {
      rol.push({ a: '/msp/catalogo', texto: 'Catálogo MSP', corto: 'Catálogo', detalle: 'Fichas institucionales de plantas medicinales.', icono: SealCheckIcon, fin: false })
    }
    rol.push({ a: '/cuenta', texto: 'Mi cuenta', corto: 'Cuenta', detalle: 'Tus datos, textos aceptados y pertenencia a comunidades.', icono: IdentificationCardIcon, fin: false })
  }
  const [principal, ...resto] = rol
  return [
    { a: '/', texto: 'Mapa', detalle: 'Huertos publicados en el mapa.', icono: MapTrifoldIcon, fin: true, nivel: 'base' },
    { a: '/calendario', texto: 'Calendario lunar', corto: 'Calendario', detalle: 'Fases de la luna y labores sugeridas.', icono: CalendarDotsIcon, fin: false, nivel: 'base' },
    { a: '/aprender', texto: 'Aprender', detalle: 'Fichas de plantas y lecciones.', icono: BookOpenTextIcon, fin: false, nivel: 'base' },
    { a: '/foro', texto: 'Foro', detalle: 'Temas y respuestas de las comunidades, revisados antes de publicarse.', icono: ChatsCircleIcon, fin: false, nivel: 'amplio' },
    { ...principal, nivel: 'base' },
    { a: '/ranking', texto: 'Ranking', detalle: 'Huertos con más hitos verificados en la campaña.', icono: TrophyIcon, fin: false, nivel: 'mas' },
    ...resto.map((d) => ({ ...d, nivel: 'mas' as const })),
  ]
}
