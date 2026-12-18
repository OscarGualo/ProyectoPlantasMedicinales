import { useCallback, useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { CheckCircleIcon, FlagIcon, HandHeartIcon, PaperclipIcon, SealCheckIcon, SparkleIcon, XCircleIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type {
  ContribucionVista, MisionTablero, RespaldoVista, ResultadoConfirmacion, TableroVista,
} from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { HistorialPuntos } from '../cuenta/MiProgreso'
import { useHuertoGestionado } from './Gestion'
import { useEnvio } from './useEnvio'

const fechaHecho = (iso: string) =>
  new Date(iso.length > 10 ? iso : `${iso}T12:00:00`).toLocaleDateString('es-EC', { day: 'numeric', month: 'long', year: 'numeric' })

const CONDICION: Record<RespaldoVista['condicion'], string> = {
  COMPLETA: 'Completo',
  PENDIENTE: 'Controles pendientes',
  INCUMPLIDA: 'Condición incumplida',
}
const SELLO_CONDICION: Record<RespaldoVista['condicion'], string> = {
  COMPLETA: 'cumple',
  PENDIENTE: 'pendiente',
  INCUMPLIDA: 'no_cumple',
}
const SELLO_CONTRIBUCION: Partial<Record<ContribucionVista['estado'], string>> = {
  CONFIRMADA: 'sello-fria',
  PENDIENTE: 'sello-sembrado',
}
const VERIFICACION: Record<RespaldoVista['verificacion'], string> = {
  SIN_ENVIAR: 'Sin confirmar',
  PENDIENTE_MSP: 'Esperando al MSP',
  VERIFICADA: 'Verificado por el MSP',
  OBSERVADA: 'Observado por el MSP',
  REVOCADA: 'Verificación revocada',
}
const SELLO_SITUACION: Record<MisionTablero['situacion'], string> = {
  SIN_RESPALDO: 'sello-neutro',
  PENDIENTE_REVISION: 'sello-sembrado',
  INCUMPLIDO: 'sello-caliente',
  REPORTADO: 'sello-sembrado',
  VERIFICADO: 'sello-fria',
  OBSERVADO: 'sello-caliente',
  REVOCADO: 'sello-caliente',
}

/**
 * Tablero del huerto en la campaña (HU-035, HU-065, HU-066, HU-069, HU-086, HU-087, HU-088): por misión, la
 * situación del hito, los respaldos con su condición y verificación, los hechos que pueden respaldarlo y las
 * contribuciones de las personas participantes. El ranking público solo suma lo verificado por el MSP.
 */
export function Misiones() {
  const huertoId = useHuertoGestionado()
  const [tablero, setTablero] = useState<TableroVista | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(async () => {
    try {
      setTablero(await api.get<TableroVista>(`/api/huertos/${huertoId}/tablero`))
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [huertoId])

  useEffect(() => {
    setTablero(null)
    void cargar()
  }, [cargar])

  if (error && !tablero) return <AvisoError>{error}</AvisoError>
  if (!tablero) return <Cargando texto="Cargando las misiones…" lineas={4} />

  return (
    <>
      <section className="seccion marcador-huerto" aria-labelledby="titulo-tablero">
        <div>
          <h2 id="titulo-tablero" className="titulo-seccion"><FlagIcon size={24} aria-hidden="true" /> {tablero.campana.nombre}</h2>
          <p className="secundario">
            El tablero suma los hitos confirmados por el líder. El ranking suma solo los verificados por el MSP
            {tablero.publicado ? '.' : ', y solo mientras el huerto esté publicado.'}{' '}
            <Link to="/ranking">Ver el ranking</Link>
          </p>
        </div>
        <dl className="marcadores">
          <div><dt>Tablero del huerto</dt><dd>{tablero.puntosPrivados}</dd></div>
          <div><dt>Ranking público</dt><dd>{tablero.puntosPublicos}</dd></div>
        </dl>
      </section>
      <AvisoError>{error}</AvisoError>

      <ListaTareas misiones={tablero.misiones} />

      <ol className="misiones-tablero">
        {tablero.misiones.map((m) => (
          <TarjetaHito key={m.mision.id} m={m} huertoId={huertoId} alCambiar={setTablero} />
        ))}
      </ol>

      {tablero.historial.length > 0 && <HistorialPuntos historial={tablero.historial} titulo="Historial de ajustes" />}
    </>
  )
}

/**
 * Lista de tareas de la campaña (patrón GOV.UK «Task list»): cada misión con su situación en texto y un enlace a su
 * tarjeta. El avance cuenta los hitos verificados por el MSP, que son los que suman en el ranking.
 */
function ListaTareas({ misiones }: Readonly<{ misiones: MisionTablero[] }>) {
  const verificadas = misiones.filter((m) => m.situacion === 'VERIFICADO').length
  return (
    <section className="seccion" aria-labelledby="titulo-tareas">
      <h2 id="titulo-tareas" className="titulo-seccion">Avance de la campaña</h2>
      <p className="progreso-misiones">
        <strong>{verificadas} de {misiones.length}</strong> {misiones.length === 1 ? 'hito verificado' : 'hitos verificados'} por el MSP
        <span className="progreso-misiones-barra" aria-hidden="true">
          <span style={{ width: `${misiones.length ? (verificadas / misiones.length) * 100 : 0}%` }} />
        </span>
      </p>
      <ol className="lista-tareas" role="list">
        {misiones.map((m) => (
          <li key={m.mision.id}>
            <a href={`#tarjeta-hito-${m.mision.id}`}>
              <span className="lista-tareas-nombre">{m.mision.orden}. {m.mision.nombre}</span>
              <span className={`sello ${SELLO_SITUACION[m.situacion]}`} aria-hidden="true">{m.situacionEtiqueta}</span>
              <span className="solo-lectores">: {m.situacionEtiqueta.toLowerCase()}</span>
            </a>
          </li>
        ))}
      </ol>
    </section>
  )
}

function TarjetaHito({ m, huertoId, alCambiar }: Readonly<{ m: MisionTablero; huertoId: number; alCambiar: (t: TableroVista) => void }>) {
  const caja = useRef<HTMLLIElement>(null)
  const envio = useEnvio(caja)
  const disponibles = m.candidatos.filter((c) => !c.usado)
  const [actividad, setActividad] = useState('')

  async function usar() {
    const r = await envio.enviar(() => api.post<TableroVista>(`/api/huertos/${huertoId}/hitos`,
      { misionId: m.mision.id, actividadId: actividad ? Number(actividad) : null }), 'Respaldo registrado. Revisa su condición.')
    if (r) {
      setActividad('')
      alCambiar(r)
    }
  }

  async function confirmar(r: RespaldoVista) {
    const res = await envio.enviar(() => api.post<ResultadoConfirmacion>(`/api/hitos/${m.hitoId}/respaldos/${r.id}/confirmacion`),
      'Hito confirmado.')
    // El MSG-39 queda como mensaje del hito en el tablero; aquí solo se confirma la acción.
    if (res) alCambiar(res.tablero)
  }

  return (
    <li ref={caja} id={`tarjeta-hito-${m.mision.id}`} className="tarjeta-mision" aria-labelledby={`hito-${m.mision.id}`}>
      <div className="tarjeta-mision-cabeza">
        <div>
          <h3 id={`hito-${m.mision.id}`}>{m.mision.orden}. {m.mision.nombre}</h3>
          <p className="secundario">{m.mision.proposito}</p>
        </div>
        <div className="hito-estado">
          <span className={`sello ${SELLO_SITUACION[m.situacion]}`}>{m.situacionEtiqueta}</span>
          <span className="secundario hito-puntos">
            {m.puntosPrivados} de {m.mision.puntosHuerto} en el tablero · {m.puntosPublicos} en el ranking
          </span>
        </div>
      </div>

      {m.mision.requisitos.length > 0 && (
        <details className="requisitos-mision">
          <summary>Qué exige el respaldo</summary>
          <ul>{m.mision.requisitos.map((r) => <li key={r}>{r}</li>)}</ul>
        </details>
      )}

      {m.mensaje && <AvisoInfo>{m.mensaje}</AvisoInfo>}
      <p className="siguiente-paso"><strong>Siguiente paso:</strong> {m.siguientePaso}</p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>

      {m.respaldos.length > 0 && (
        <ul className="lista-gestion respaldos">
          {m.respaldos.map((r) => (
            <li key={r.id}>
              <div className="principal">
                <strong>
                  <Link to={`/gestion/actividades/${r.actividadId}`}>Hecho del {fechaHecho(r.fechaHecho)}</Link>
                  <span className="secundario"> · versión {r.versionHecho} del hecho, respaldo v{r.version}</span>
                </strong>
                <span className={`sello sello-control-${SELLO_CONDICION[r.condicion]}`}>
                  {CONDICION[r.condicion]}
                </span>
                {r.detalle && <span className="secundario detalle-condicion">{r.detalle}</span>}
                <span className="secundario">
                  {VERIFICACION[r.verificacion]}{r.motivoMsp ? `: ${r.motivoMsp}` : ''}
                </span>
              </div>
              {r.confirmable && (
                <button type="button" className="boton boton-pequeno" disabled={envio.enviando} onClick={() => confirmar(r)}>
                  <SealCheckIcon size={18} aria-hidden="true" /> Confirmar hito
                </button>
              )}
            </li>
          ))}
        </ul>
      )}

      {disponibles.length > 0 && (
        <div className="acciones-fila">
          <Campo etiqueta={m.respaldos.length === 0 ? 'Hecho que respalda el hito' : 'Agregar otro respaldo'}
            error={envio.errorDe('actividadId')} ayuda={`Hechos de ${m.mision.etapa.toLowerCase()} registrados en la campaña.`}>
            {(p) => (
              <select {...p} data-campo="actividadId" className="control" value={actividad}
                onChange={(e) => setActividad(e.target.value)}>
                <option value="">Selecciona…</option>
                {disponibles.map((c) => (
                  <option key={c.actividadId} value={c.actividadId}>{fechaHecho(c.fecha)} · {c.detalle}</option>
                ))}
              </select>
            )}
          </Campo>
          <button type="button" className="boton boton-secundario boton-pequeno" disabled={envio.enviando || !actividad} onClick={usar}>
            <PaperclipIcon size={18} aria-hidden="true" /> Usar como respaldo
          </button>
        </div>
      )}

      {m.contribuciones.length > 0 && (
        <div className="contribuciones">
          <h4><HandHeartIcon size={18} aria-hidden="true" /> Aportes de participantes</h4>
          <ul className="lista-gestion">
            {m.contribuciones.map((c) => <FilaContribucion key={c.id} c={c} alCambiar={alCambiar} />)}
          </ul>
        </div>
      )}
    </li>
  )
}

const ESTADO_CONTRIBUCION: Record<ContribucionVista['estado'], string> = {
  PENDIENTE: 'Pendiente',
  CONFIRMADA: 'Confirmado',
  RECHAZADA: 'No confirmado',
  RETIRADA: 'Retirado por evidencia corregida',
}

function FilaContribucion({ c, alCambiar }: Readonly<{ c: ContribucionVista; alCambiar: (t: TableroVista) => void }>) {
  const fila = useRef<HTMLLIElement>(null)
  const envio = useEnvio(fila)
  const [rechazando, setRechazando] = useState(false)
  const [motivo, setMotivo] = useState('')

  async function decidir(estado: 'CONFIRMADA' | 'RECHAZADA') {
    const r = await envio.enviar(() => api.post<TableroVista>(`/api/contribuciones/${c.id}/decision`,
      { estado, motivo: estado === 'RECHAZADA' ? motivo : null }),
    estado === 'CONFIRMADA' ? 'Aporte confirmado.' : 'Aporte no confirmado.')
    if (r) {
      setRechazando(false)
      alCambiar(r)
    }
  }

  async function talento() {
    const r = await envio.enviar(() => api.post<TableroVista>(`/api/contribuciones/${c.id}/talento`), 'Talento reconocido.')
    if (r) alCambiar(r)
  }

  return (
    <li ref={fila}>
      <div className="principal">
        <strong>{c.persona}</strong>
        <span className="secundario">
          {c.actividadCompletada ? 'Lección completada' : 'Lección sin completar'}
          {c.motivo ? ` · ${c.motivo}` : ''}
        </span>
        <span className={`sello ${SELLO_CONTRIBUCION[c.estado] ?? 'sello-neutro'}`}>
          {ESTADO_CONTRIBUCION[c.estado]}{c.talentoVigente ? ' · talento reconocido' : ''}
        </span>
      </div>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {c.estado === 'PENDIENTE' && !rechazando && (
        <div className="acciones-fila">
          <button type="button" className="boton boton-pequeno" disabled={envio.enviando} onClick={() => decidir('CONFIRMADA')}>
            <CheckCircleIcon size={18} aria-hidden="true" /> Confirmar aporte
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRechazando(true)}>
            <XCircleIcon size={18} aria-hidden="true" /> No confirmar…
          </button>
        </div>
      )}
      {rechazando && (
        <fieldset className="acciones-fila" aria-label={`No confirmar el aporte de ${c.persona}`}>
          <Campo etiqueta="Motivo" obligatorio error={envio.errorDe('motivo')} ayuda="La persona lo verá en su progreso.">
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} ref={enfocarAlAparecer}
              onChange={(e) => setMotivo(e.target.value)} />}
          </Campo>
          <button type="button" className="boton boton-peligro boton-pequeno" disabled={envio.enviando} onClick={() => decidir('RECHAZADA')}>
            No confirmar
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRechazando(false)}>Cancelar</button>
        </fieldset>
      )}
      {c.estado === 'CONFIRMADA' && !c.talentoVigente && (
        <button type="button" className="boton boton-tenue boton-pequeno" disabled={envio.enviando} onClick={talento}>
          <SparkleIcon size={18} aria-hidden="true" /> Reconocer talento
        </button>
      )}
      <AvisoExito>{envio.exito}</AvisoExito>
    </li>
  )
}
