import { useCallback, useEffect, useRef, useState } from 'react'
import { CameraIcon, CheckIcon, EyeIcon, ProhibitInsetIcon, SealCheckIcon, TrophyIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { ExpedienteHitoVista, TipoDecisionHito } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { useEnvio } from '../gestion/useEnvio'

const fecha = (iso: string) => new Date(iso).toLocaleDateString('es-EC', { day: 'numeric', month: 'short', year: 'numeric' })
const fechaHecho = (iso: string) =>
  new Date(iso.length > 10 ? iso : `${iso}T12:00:00`).toLocaleDateString('es-EC', { day: 'numeric', month: 'long', year: 'numeric' })

const RESULTADO_DECISION: Record<TipoDecisionHito, string> = {
  VERIFICADA: 'respaldo verificado.',
  OBSERVADA: 'observación registrada.',
  REVOCADA: 'verificación revocada.',
}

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

  // Tras decidir, el expediente pasa al historial: el aviso vive en la bandeja para no perderse con la fila.
  const [aviso, setAviso] = useState<string | null>(null)
  const esPendiente = (x: ExpedienteHitoVista) => x.estado === 'PENDIENTE' && x.vigente
  const porDecidir = lista?.filter(esPendiente) ?? []
  const historial = lista?.filter((x) => !esPendiente(x)) ?? []
  const pendientes = porDecidir.length
  const decidido = (mensaje: string) => { setAviso(mensaje); cargar() }
  return (
    <section className="seccion" aria-labelledby="titulo-hitos-msp">
      <h2 id="titulo-hitos-msp" className="titulo-seccion">
        <TrophyIcon size={24} aria-hidden="true" />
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
      <AvisoExito>{aviso}</AvisoExito>
      {lista && lista.length > 0 && (
        <>
          <h3 className="subtitulo-bandeja">Pendientes de decisión <span className="cifra-bandeja cifra">{pendientes}</span></h3>
          {pendientes === 0 ? (
            <p className="bandeja-al-dia secundario"><CheckIcon size={18} aria-hidden="true" /> No hay hitos esperando tu verificación.</p>
          ) : (
            <ul className="lista-gestion expedientes-hito">
              {porDecidir.map((x) => <FilaExpediente key={x.id} e={x} alDecidir={decidido} />)}
            </ul>
          )}
          {historial.length > 0 && (
            <>
              <h3 className="subtitulo-bandeja">Historial <span className="cifra-bandeja cifra">{historial.length}</span></h3>
              <ul className="lista-gestion expedientes-hito lista-historial">
                {historial.map((x) => <FilaExpediente key={x.id} e={x} alDecidir={decidido} />)}
              </ul>
            </>
          )}
        </>
      )}
    </section>
  )
}

function FilaExpediente({ e, alDecidir }: Readonly<{ e: ExpedienteHitoVista; alDecidir: (mensaje: string) => void }>) {
  const fila = useRef<HTMLLIElement>(null)
  const envio = useEnvio(fila)
  const [accion, setAccion] = useState<'OBSERVADA' | 'REVOCADA' | null>(null)
  const [motivo, setMotivo] = useState('')

  async function decidir(tipo: TipoDecisionHito) {
    const mensaje = `${e.huerto} · ${e.mision}: ${RESULTADO_DECISION[tipo]}`
    const r = await envio.enviar(() => api.post<ExpedienteHitoVista>(`/api/msp/expedientes-hito/${e.id}/decisiones`,
      { tipo, motivo: tipo === 'VERIFICADA' ? null : motivo, decisionPreviaId: e.decisionVigenteId }), '')
    if (r) {
      setAccion(null)
      setMotivo('')
      alDecidir(mensaje)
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
                  <p className="secundario">{ref.etapa.toLowerCase().replaceAll('_', ' ')} · {fechaHecho(ref.fechaHecho)} · versión {ref.versionHecho}</p>
                  {(ref.planta || ref.zona) && <p className="secundario">{ref.planta}{ref.zona && ` · zona ${ref.zona}`}</p>}
                  {ref.fotoUrl && (
                    <figure>
                      <a href={ref.fotoUrl} target="_blank" rel="noreferrer">
                        <img src={ref.fotoUrl} loading="lazy" alt={`Evidencia de ${ref.finalidad}, ${ref.fechaHecho}`}
                          width={320} height={240} style={{ maxWidth: '100%', height: 'auto' }} />
                      </a>
                      <figcaption><CameraIcon size={14} aria-hidden="true" /> Abrir foto de respaldo</figcaption>
                    </figure>
                  )}
                  {ref.clipUrl && <video src={ref.clipUrl} controls preload="none" width={320} height={180}
                    style={{ maxWidth: '100%' }} aria-label={`Clip de ${ref.finalidad}`} />}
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
              <SealCheckIcon size={18} aria-hidden="true" /> Verificar
            </button>
          )}
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion('OBSERVADA')}>
            <EyeIcon size={18} aria-hidden="true" /> Observar…
          </button>
          {e.estado === 'VERIFICADA' && (
            <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion('REVOCADA')}>
              <ProhibitInsetIcon size={18} aria-hidden="true" /> Revocar…
            </button>
          )}
        </div>
      )}
      {accion && (
        <fieldset className="acciones-fila" aria-label={accion === 'OBSERVADA' ? 'Observar el respaldo' : 'Revocar la verificación'}>
          <Campo etiqueta={accion === 'OBSERVADA' ? 'Motivo de la observación' : 'Motivo de la revocación'} obligatorio
            error={envio.errorDe('motivo')} ayuda="El líder lo verá en el tablero del huerto.">
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} ref={enfocarAlAparecer}
              onChange={(ev) => setMotivo(ev.target.value)} />}
          </Campo>
          <button type="button" className={`boton boton-pequeno ${accion === 'REVOCADA' ? 'boton-peligro' : ''}`}
            disabled={envio.enviando} onClick={() => decidir(accion)}>
            {accion === 'OBSERVADA' ? 'Registrar observación' : 'Confirmar revocación'}
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAccion(null)}>Cancelar</button>
        </fieldset>
      )}
    </li>
  )
}
