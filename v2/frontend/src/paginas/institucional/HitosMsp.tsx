import { useCallback, useEffect, useRef, useState } from 'react'
import { Camera, Eye, ProhibitInset, SealCheck, Trophy } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { ExpedienteHitoVista, TipoDecisionHito } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useEnvio } from '../gestion/useEnvio'

const fecha = (iso: string) => new Date(iso).toLocaleDateString('es-EC', { day: 'numeric', month: 'short', year: 'numeric' })
const fechaHecho = (iso: string) =>
  new Date(iso.length > 10 ? iso : `${iso}T12:00:00`).toLocaleDateString('es-EC', { day: 'numeric', month: 'long', year: 'numeric' })

const ETIQUETA: Record<ExpedienteHitoVista['estado'], string> = {
  PENDIENTE: 'Pendiente',
  VERIFICADA: 'Verificado',
  OBSERVADA: 'Observado',
  REVOCADA: 'Verificación revocada',
}
const SELLO: Record<ExpedienteHitoVista['estado'], string> = {
  PENDIENTE: 'sello-expediente-pendiente',
  VERIFICADA: 'sello-expediente-validada',
  OBSERVADA: 'sello-expediente-observada',
  REVOCADA: 'sello-expediente-revocada',
}

/**
 * HU-052 a HU-054: hitos confirmados por los líderes del territorio. El MSP verifica, observa o revoca el respaldo
 * vigente; con una versión superada responde MSG-34 sin decisión nueva. Solo lo verificado suma en el ranking.
 */
export function BandejaHitos() {
  const [lista, setLista] = useState<ExpedienteHitoVista[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const cargar = useCallback(() => {
    api.get<ExpedienteHitoVista[]>('/api/msp/hitos').then((l) => {
      setLista(l)
      setError(null)
    }).catch((e) => setError(mensajeDe(e)))
  }, [])
  useEffect(cargar, [cargar])

  const pendientes = lista?.filter((x) => x.estado === 'PENDIENTE' && x.vigente).length ?? 0
  return (
    <section className="seccion" aria-labelledby="titulo-hitos-msp">
      <h2 id="titulo-hitos-msp" className="titulo-seccion">
        <Trophy size={24} aria-hidden="true" />
        Hitos por verificar
        {lista && <span className="secundario">· {pendientes} {pendientes === 1 ? 'pendiente' : 'pendientes'}</span>}
      </h2>
      <AvisoError>{error}</AvisoError>
      {lista === null && !error && <Cargando lineas={2} />}
      {lista?.length === 0 && (
        <Vacio titulo="No hay hitos confirmados en tu territorio">
          Cuando un líder confirme el respaldo de una misión, aparecerá aquí.
        </Vacio>
      )}
      {lista && lista.length > 0 && (
        <ul className="lista-gestion expedientes-hito">
          {lista.map((x) => <FilaExpediente key={x.id} e={x} alDecidir={cargar} />)}
        </ul>
      )}
    </section>
  )
}

function FilaExpediente({ e, alDecidir }: { e: ExpedienteHitoVista; alDecidir: () => void }) {
  const fila = useRef<HTMLLIElement>(null)
  const envio = useEnvio(fila)
  const [accion, setAccion] = useState<'OBSERVADA' | 'REVOCADA' | null>(null)
  const [motivo, setMotivo] = useState('')

  async function decidir(tipo: TipoDecisionHito) {
    const r = await envio.enviar(() => api.post<ExpedienteHitoVista>(`/api/msp/expedientes-hito/${e.id}/decisiones`,
      { tipo, motivo: tipo === 'VERIFICADA' ? null : motivo, decisionPreviaId: e.decisionVigenteId }),
    tipo === 'VERIFICADA' ? 'Respaldo verificado.' : tipo === 'OBSERVADA' ? 'Observación registrada.' : 'Verificación revocada.')
    if (r) {
      setAccion(null)
      setMotivo('')
      alDecidir()
    }
  }

  const decidible = e.vigente && (e.estado === 'PENDIENTE' || e.estado === 'VERIFICADA')
  return (
    <li ref={fila}>
      <div className="principal">
        <strong>{e.huerto} · {e.mision}</strong>
        <span className="secundario">
          Envío {e.numero} · {e.puntos} puntos · {e.regla} · {e.enviadoPor}, {fecha(e.enviadoEn)}
        </span>
        <span className={`sello ${e.vigente ? SELLO[e.estado] : 'sello-neutro'}`}>
          {e.vigente ? ETIQUETA[e.estado] : 'Superado por otra versión'}
        </span>
        {e.motivo && <span className="secundario">Motivo: {e.motivo}</span>}
        {e.decididaPor && e.decididaEn && <span className="secundario">Decidido por {e.decididaPor}, {fecha(e.decididaEn)}</span>}
        {e.respaldos.map((r) => (
          <details key={r.versionId} className="requisitos-mision">
            <summary>Respaldo v{r.numero}: hecho del {fechaHecho(r.fechaHecho)} (versión {r.versionHecho})</summary>
            <ul>
              {r.referencias.map((ref) => (
                <li key={ref.posicion}>
                  {ref.finalidad}
                  {ref.resultado ? `: ${ref.resultado.toLowerCase().replace('_', ' ')}` : ''}
                  {ref.conFoto && <> · <Camera size={14} aria-label="con foto" /></>}
                </li>
              ))}
            </ul>
          </details>
        ))}
      </div>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      {decidible && accion === null && (
        <div className="acciones-fila">
          {e.estado === 'PENDIENTE' && (
            <button type="button" className="boton boton-pequeno" disabled={envio.enviando} onClick={() => decidir('VERIFICADA')}>
              <SealCheck size={18} aria-hidden="true" /> Verificar
            </button>
          )}
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion('OBSERVADA')}>
            <Eye size={18} aria-hidden="true" /> Observar…
          </button>
          {e.estado === 'VERIFICADA' && (
            <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion('REVOCADA')}>
              <ProhibitInset size={18} aria-hidden="true" /> Revocar…
            </button>
          )}
        </div>
      )}
      {accion && (
        <div className="acciones-fila" role="group" aria-label={accion === 'OBSERVADA' ? 'Observar el respaldo' : 'Revocar la verificación'}>
          <Campo etiqueta={accion === 'OBSERVADA' ? 'Motivo de la observación' : 'Motivo de la revocación'} obligatorio
            error={envio.errorDe('motivo')} ayuda="El líder lo verá en el tablero del huerto.">
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} autoFocus
              onChange={(ev) => setMotivo(ev.target.value)} />}
          </Campo>
          <button type="button" className={`boton boton-pequeno ${accion === 'REVOCADA' ? 'boton-peligro' : ''}`}
            disabled={envio.enviando} onClick={() => decidir(accion)}>
            {accion === 'OBSERVADA' ? 'Registrar observación' : 'Confirmar revocación'}
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion(null)}>Cancelar</button>
        </div>
      )}
    </li>
  )
}
