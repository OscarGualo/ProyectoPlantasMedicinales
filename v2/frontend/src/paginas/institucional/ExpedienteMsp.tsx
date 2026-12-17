import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link, useParams } from 'react-router'
import { ArrowLeftIcon, CheckIcon, ProhibitInsetIcon, WarningCircleIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { DecisionVista, ExpedienteVista } from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { useEnvio } from '../gestion/useEnvio'
import { BotonEnviar } from '../gestion/BotonEnviar'
import { ETIQUETA_EXPEDIENTE, fechaHora } from './etiquetas'

const TIPO_ZONA: Record<string, string> = { CULTIVO: 'cultivo', CAMINO: 'camino', CERCA: 'cerca', BODEGA: 'bodega' }

/**
 * HU-026, HU-048, HU-049 y HU-051: expediente de la ficha de un huerto del territorio del representante. Abrirlo
 * queda registrado. Desde aquí se valida u observa la revisión vigente y se revoca una validación.
 */
export function ExpedienteMsp() {
  const { id } = useParams()
  const [vista, setVista] = useState<ExpedienteVista | null>(null)
  const [error, setError] = useState<string | null>(null)
  // Tras decidir o revocar, el formulario desaparece: el aviso queda en la página.
  const [aviso, setAviso] = useState<string | null>(null)
  const registrado = (mensaje: string) => { setAviso(mensaje); cargar() }

  const cargar = useCallback(() => {
    api.get<ExpedienteVista>(`/api/msp/expedientes/${id}`).then(setVista).catch((e) => setError(mensajeDe(e)))
  }, [id])
  useEffect(cargar, [cargar])

  if (error) {
    return (
      <>
        <Volver enBolsa={false} />
        <AvisoError>{error}</AvisoError>
      </>
    )
  }
  if (!vista) return <Cargando texto="Abriendo el expediente…" lineas={5} />

  const { resumen, ficha } = vista
  const superada = resumen.estado === 'PENDIENTE' && !resumen.revisionVigente

  return (
    <>
      <header className="cabeza-gestion">
        <Volver enBolsa />
        <div className="fila">
          <div>
            <p className="cabeza-contexto">Expediente de la ficha del huerto</p>
            <h1>{resumen.huerto ?? `Huerto ${resumen.huertoId}`}</h1>
            <p>
              Revisión {resumen.revision} · envío {resumen.numeroEnvio} · {fechaHora(resumen.enviadoEn)}
              {resumen.enviadoPor ? ` · enviado por ${resumen.enviadoPor}` : ''}
              {resumen.subsanaExpedienteId ? ' · subsana una observación anterior' : ''}
            </p>
          </div>
          <div className="cabeza-expediente-estado">
            <span className={`sello sello-expediente-${resumen.estado.toLowerCase()}`}>
              {superada ? 'Superada por otra revisión' : ETIQUETA_EXPEDIENTE[resumen.estado]}
            </span>
            {vista.decidible && <a className="enlace-accion ir-decision" href="#titulo-decidir">Ir a la decisión</a>}
          </div>
        </div>
      </header>

      <AvisoExito>{aviso}</AvisoExito>

      {superada && (
        <AvisoInfo>
          El líder guardó la revisión {vista.revisionVigente} después de este envío. No se puede decidir sobre una
          revisión superada: espera el envío de la revisión vigente.
        </AvisoInfo>
      )}

      <div className="expediente-cuerpo">
      <div className="expediente-principal">
      <section className="seccion" aria-labelledby="titulo-ficha-enviada">
        <h2 id="titulo-ficha-enviada" className="titulo-seccion">Ficha enviada</h2>
        <dl className="campos campos-expediente">
          {ficha.campos.map((c) => (
            <div key={c.clave}>
              <dt>{c.etiqueta}</dt>
              <dd>{c.valor ?? <span className="secundario">Sin registrar</span>}</dd>
            </div>
          ))}
        </dl>
        <h3>Distribución ({ficha.zonas.length} {ficha.zonas.length === 1 ? 'parte' : 'partes'})</h3>
        {ficha.zonas.length === 0 ? (
          <p className="secundario">La ficha no tiene partes registradas.</p>
        ) : (
          <ul className="zonas-expediente">
            {ficha.zonas.map((z) => {
              const g = JSON.parse(z.geometria) as { x: number; z: number; ancho: number; largo: number }
              return (
                <li key={z.codigo}>
                  <strong>{z.codigo}</strong> {z.nombre ?? ''} <span className="secundario">({TIPO_ZONA[z.tipo] ?? z.tipo},
                  {' '}{g.ancho} × {g.largo} m en x {g.x}, y {g.z})</span>
                </li>
              )
            })}
          </ul>
        )}
      </section>

      {vista.revisionValidadaAnterior != null && (
        <section className="seccion" aria-labelledby="titulo-diferencias">
          <h2 id="titulo-diferencias" className="titulo-seccion">
            Cambios desde la revisión validada {vista.revisionValidadaAnterior}
          </h2>
          {vista.diferencias.length === 0 ? (
            <p className="secundario">Los datos son iguales a los de esa revisión.</p>
          ) : (
            <table className="tabla-diferencias">
              <thead>
                <tr><th scope="col">Dato</th><th scope="col">Antes</th><th scope="col">Ahora</th></tr>
              </thead>
              <tbody>
                {vista.diferencias.map((d) => (
                  <tr key={d.etiqueta}>
                    <th scope="row">{d.etiqueta}</th>
                    <td>{d.anterior ?? '—'}</td>
                    <td>{d.actual ?? '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      )}

      <section className="seccion" aria-labelledby="titulo-respaldos">
        <h2 id="titulo-respaldos" className="titulo-seccion">Respaldos ({vista.fotos.length})</h2>
        {vista.fotos.length === 0 ? (
          <p className="secundario">Este envío no tiene respaldos fotográficos.</p>
        ) : (
          <ul className="respaldos-expediente">
            {vista.fotos.map((f) => (
              <li key={f.fotoId}>
                <a href={f.url} target="_blank" rel="noreferrer">
                  <img src={f.url} alt={`Respaldo: ${f.finalidad}`} loading="lazy" width={240} height={180} />
                </a>
                <span>{legible(f.finalidad)}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      </div>

      <aside className="expediente-lateral" aria-label="Decisión e historial del expediente">
      {vista.decidible ? <Decidir vista={vista} alDecidir={registrado} /> : <DecisionRegistrada vista={vista} />}

      {vista.validacionVigenteId != null && (
        <Revocar huertoId={resumen.huertoId} validacionId={vista.validacionVigenteId} alRevocar={registrado} />
      )}

      <section className="seccion" aria-labelledby="titulo-historial-expediente">
        <h2 id="titulo-historial-expediente" className="titulo-seccion">Historial del huerto</h2>
        <ol className="lista-envios">
          {vista.historial.map((e) => (
            <li key={e.expedienteId} aria-current={e.expedienteId === resumen.id ? 'true' : undefined}>
              <div className="envio-cabeza">
                <strong>Revisión {e.revision}</strong>
                <span className="secundario">Envío {e.numeroEnvio} · {fechaHora(e.enviadoEn)}</span>
                <span className={`sello sello-expediente-${e.estado.toLowerCase()}`}>{ETIQUETA_EXPEDIENTE[e.estado]}</span>
              </div>
              {e.decisiones.map((d) => <Decision key={d.id} decision={d} />)}
            </li>
          ))}
        </ol>
      </section>
      </aside>
      </div>
    </>
  )
}

/** Una finalidad guardada como código (UBICACION) se muestra con solo la inicial en mayúscula. */
const legible = (t: string) => (t === t.toUpperCase() ? t.charAt(0) + t.slice(1).toLowerCase().replaceAll('_', ' ') : t)

/** Expediente ya decidido: se abre en lectura con la decisión vigente a la vista (REDISENO §5, institucional). */
function DecisionRegistrada({ vista }: Readonly<{ vista: ExpedienteVista }>) {
  const { resumen } = vista
  const propio = vista.historial.find((e) => e.expedienteId === resumen.id)
  const ultima = propio?.decisiones[propio.decisiones.length - 1]
  return (
    <section className="seccion decision-registrada" aria-labelledby="titulo-decision-registrada">
      <h2 id="titulo-decision-registrada" className="titulo-seccion">Decisión registrada</h2>
      <p>
        <span className={`sello sello-expediente-${resumen.estado.toLowerCase()}`}>{ETIQUETA_EXPEDIENTE[resumen.estado]}</span>
      </p>
      {ultima ? <Decision decision={ultima} /> : (
        <p className="secundario">Este envío no admite una decisión nueva.</p>
      )}
      <p className="secundario">Expediente en lectura: los datos enviados no cambian.</p>
    </section>
  )
}

/** Sobre el campo verde usa el estilo claro de la bolsa; fuera de él, el de un enlace de acción. */
function Volver({ enBolsa }: Readonly<{ enBolsa: boolean }>) {
  return (
    <Link className={enBolsa ? 'volver' : 'enlace-accion'} to="/msp">
      <ArrowLeftIcon size={18} aria-hidden="true" />
      Volver al panel MSP
    </Link>
  )
}

function Decision({ decision: d }: Readonly<{ decision: DecisionVista }>) {
  return (
    <p className="envio-motivo">
      <span className="secundario">
        {ETIQUETA_EXPEDIENTE[d.resultado]} el {fechaHora(d.decididaEn)}{d.actor ? ` por ${d.actor}` : ''}
        {d.motivo ? ':' : '.'}
      </span>{' '}
      {d.motivo}
    </p>
  )
}

/** Validar u observar la revisión vigente; observar exige motivo (MSG-04). */
function Decidir({ vista, alDecidir }: Readonly<{ vista: ExpedienteVista; alDecidir: (mensaje: string) => void }>) {
  const [resultado, setResultado] = useState<'VALIDADA' | 'OBSERVADA'>('VALIDADA')
  const [motivo, setMotivo] = useState('')
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function decidir(e: SubmitEvent) {
    e.preventDefault()
    const exito = resultado === 'VALIDADA' ? 'Revisión validada. El líder ya puede publicarla.' : 'Observación registrada.'
    const r = await envio.enviar(
      () => api.post<DecisionVista>(`/api/msp/expedientes/${vista.resumen.id}/decisiones`, {
        resultado,
        motivo: motivo.trim() || null,
        revisionEsperada: vista.resumen.revision,
      }),
      exito,
    )
    if (r) alDecidir(exito)
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={decidir} noValidate aria-labelledby="titulo-decidir">
      <h2 id="titulo-decidir" className="titulo-seccion">Decisión sobre la revisión {vista.resumen.revision}</h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <fieldset className="opciones-decision">
        <legend className="solo-lectores">Resultado</legend>
        <label className="casilla">
          <input type="radio" name="resultado" value="VALIDADA" checked={resultado === 'VALIDADA'}
            onChange={() => setResultado('VALIDADA')} />
          <span><strong>Validar</strong> · los datos y respaldos corresponden al huerto.</span>
        </label>
        <label className="casilla">
          <input type="radio" name="resultado" value="OBSERVADA" checked={resultado === 'OBSERVADA'}
            onChange={() => setResultado('OBSERVADA')} />
          <span><strong>Observar</strong> · el líder debe corregir algo antes de publicar.</span>
        </label>
      </fieldset>
      <Campo etiqueta={resultado === 'OBSERVADA' ? 'Qué debe corregir' : 'Comentario (opcional)'}
        obligatorio={resultado === 'OBSERVADA'} error={envio.errorDe('motivo')}
        ayuda={resultado === 'OBSERVADA' ? 'El líder lo verá tal cual en la gestión de su huerto.' : undefined}>
        {(p) => <textarea {...p} data-campo="motivo" className="control" rows={3} maxLength={2000}
          value={motivo} onChange={(e) => setMotivo(e.target.value)} />}
      </Campo>
      <div>
        <BotonEnviar enviando={envio.enviando} textoEnviando="Registrando…"
          icono={resultado === 'VALIDADA' ? <CheckIcon size={20} aria-hidden="true" /> : <WarningCircleIcon size={20} aria-hidden="true" />}>
          {resultado === 'VALIDADA' ? 'Validar revisión' : 'Registrar observación'}
        </BotonEnviar>
      </div>
    </form>
  )
}

/** HU-051: revocación en dos pasos; el huerto sale de las vistas públicas en la misma operación. */
function Revocar({ huertoId, validacionId, alRevocar }: Readonly<{
  huertoId: number
  validacionId: number
  alRevocar: (mensaje: string) => void
}>) {
  const [abierto, setAbierto] = useState(false)
  const [motivo, setMotivo] = useState('')
  const bloque = useRef<HTMLElement>(null)
  const envio = useEnvio(bloque)

  async function revocar() {
    const exito = 'Validación revocada. El huerto salió del mapa y de las vistas públicas.'
    const r = await envio.enviar(
      () => api.post(`/api/msp/huertos/${huertoId}/revocacion`, { validacionEsperada: validacionId, motivo }),
      exito,
    )
    if (r) alRevocar(exito)
  }

  return (
    <section ref={bloque} className="seccion" aria-labelledby="titulo-revocar">
      <h2 id="titulo-revocar" className="titulo-seccion">
        <ProhibitInsetIcon size={24} aria-hidden="true" />
        Validación vigente
      </h2>
      <p className="secundario">
        Si la ficha validada ya no corresponde, revoca la validación con un motivo. El huerto dejará de ser público y su
        líder conservará la gestión.
      </p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {!abierto ? (
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAbierto(true)}>
          Revocar validación…
        </button>
      ) : (
        <fieldset className="acciones-fila" aria-label="Revocar la validación">
          <Campo etiqueta="Motivo de la revocación" obligatorio error={envio.errorDe('motivo')}>
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} ref={enfocarAlAparecer}
              onChange={(e) => setMotivo(e.target.value)} />}
          </Campo>
          <button type="button" className="boton boton-peligro boton-pequeno" disabled={envio.enviando} onClick={revocar}>
            Confirmar revocación
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAbierto(false)}>
            Cancelar
          </button>
        </fieldset>
      )}
    </section>
  )
}
