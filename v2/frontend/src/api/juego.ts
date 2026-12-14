import { useEffect, useState } from 'react'
import { api } from './cliente'
import type { CausaAjuste, LeccionVista } from './tipos'

/** Etiquetas de RV2-17.6: el servidor guarda y envía el código de `CausaAjuste`. */
export const ETIQUETA_CAUSA: Record<CausaAjuste, string> = {
  RESPALDO_CONFIRMADO: 'Respaldo confirmado',
  RESPALDO_VERIFICADO: 'Respaldo verificado',
  EVIDENCIA_CORREGIDA: 'Evidencia corregida',
  RESPALDO_OBSERVADO_MSP: 'Respaldo observado por el MSP',
  VERIFICACION_REVOCADA_MSP: 'Verificación revocada por el MSP',
}

export function etiquetaCausa(causa: CausaAjuste | null): string | null {
  return causa ? ETIQUETA_CAUSA[causa] ?? causa : null
}

/**
 * Lecciones públicas de Aprender por versión: una misión referencia la versión de su lección (M10 no lee M5), así que
 * la interfaz la reconoce aquí para mostrar su título y enlazarla.
 */
export function useLeccionesPorVersion(): Map<number, LeccionVista> {
  const [lecciones, setLecciones] = useState<Map<number, LeccionVista>>(new Map())
  useEffect(() => {
    api.get<LeccionVista[]>('/api/publico/lecciones')
      .then((ls) => setLecciones(new Map(ls.map((l) => [l.versionId, l]))))
      .catch(() => setLecciones(new Map()))
  }, [])
  return lecciones
}
