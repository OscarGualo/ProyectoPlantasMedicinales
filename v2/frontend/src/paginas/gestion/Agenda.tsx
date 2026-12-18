import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { BellRingingIcon, CalendarPlusIcon, CalendarDotsIcon, ClockIcon, NotebookIcon, PencilSimpleIcon, WarningCircleIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { AvisoLabor, LaborPlanificada } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useDatosHuertoGestionado } from './Gestion'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'

const fechaLarga = (iso: string) =>
  new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { weekday: 'long', day: 'numeric', month: 'long' })
const inicial = (t: string) => t.charAt(0).toUpperCase() + t.slice(1)

/** Días desde hoy (zona del huerto) hasta la fecha prevista: negativo si ya pasó. */
function diasHasta(iso: string, zona: string): number {
  const hoy = new Intl.DateTimeFormat('en-CA', { timeZone: zona }).format(new Date())
  return Math.round((Date.parse(`${iso}T12:00:00Z`) - Date.parse(`${hoy}T12:00:00Z`)) / 86_400_000)
}

/** Clase y texto del plazo de una labor: vencida, hoy, mañana o en N días. */
function cuandoToca(dias: number): [string, string] {
  if (dias < 0) return ['vencida', dias === -1 ? 'Venció ayer' : `Venció hace ${-dias} días`]
  if (dias === 0) return ['hoy', 'Hoy']
  if (dias === 1) return ['manana', 'Mañana']
  return ['futura', `En ${dias} días`]
}

/** Cuándo toca la labor, en texto y con icono: el color no es la única señal. */
function Cuando({ dias }: Readonly<{ dias: number }>) {
  const [clase, texto] = cuandoToca(dias)
  return (
    <span className="cuando-labor" data-cuando={clase}>
      {clase === 'vencida' ? <WarningCircleIcon size={16} weight="fill" aria-hidden="true" /> : <ClockIcon size={16} aria-hidden="true" />}
      {texto}
    </span>
  )
}

/** Día siguiente al de hoy en la zona del huerto, como mínimo del selector de fecha. */
function manana(zona: string): string {
  const hoy = new Intl.DateTimeFormat('en-CA', { timeZone: zona }).format(new Date())
  const d = new Date(`${hoy}T12:00:00`)
  d.setDate(d.getDate() + 1)
  return d.toISOString().slice(0, 10)
}

/**
 * Agenda del huerto (HU-059, HU-058): labores futuras planificadas, separadas de la bitácora de hechos, y los
 * avisos de hoy y de mañana de los huertos que la cuenta lidera. Una labor planificada no cuenta como realizada.
 */
export function Agenda() {
  const { huertoId, zonaHoraria } = useDatosHuertoGestionado()
  const [labores, setLabores] = useState<LaborPlanificada[] | null>(null)
  const [avisos, setAvisos] = useState<AvisoLabor[]>([])
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(async () => {
    try {
      const [l, a] = await Promise.all([
        api.get<LaborPlanificada[]>(`/api/huertos/${huertoId}/agenda`),
        api.get<AvisoLabor[]>('/api/avisos'),
      ])
      setLabores(l)
      setAvisos(a)
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [huertoId])

  useEffect(() => {
    setLabores(null)
    void cargar()
  }, [cargar])

  return (
    <>
      <Avisos avisos={avisos} />
      <EnEstaPagina apartados={[
        { id: 'titulo-agenda', texto: 'Labores planificadas', cifra: labores?.length ?? null },
        { id: 'titulo-planificar', texto: 'Planificar una labor' },
      ]} />
      <section className="seccion" aria-labelledby="titulo-agenda">
        <h2 id="titulo-agenda" className="titulo-seccion"><CalendarDotsIcon size={24} aria-hidden="true" /> Labores planificadas</h2>
        <p className="secundario">
          Lo planificado no es un hecho. Cuando realices la labor, regístrala en la{' '}
          <Link to="/gestion/bitacora">bitácora</Link> con su fecha real y su foto.
        </p>
        <AvisoError>{error}</AvisoError>
        {labores === null && !error ? <Cargando texto="Cargando la agenda…" /> : null}
        {labores?.length === 0 ? (
          <Vacio titulo="No hay labores planificadas" icono={<CalendarDotsIcon size={28} aria-hidden="true" />}>
            Planifica la próxima labor para recibir su aviso el día anterior.
          </Vacio>
        ) : null}
        {labores && labores.length > 0 ? (
          <ul className="lista-gestion agenda">
            {labores.slice().sort((a, b) => a.fechaPrevista.localeCompare(b.fechaPrevista)).map((l) => (
              <FilaLabor key={l.id} labor={l} minimo={manana(zonaHoraria)} dias={diasHasta(l.fechaPrevista, zonaHoraria)}
                alGuardar={cargar} />
            ))}
          </ul>
        ) : null}
      </section>
      <Planificar huertoId={huertoId} minimo={manana(zonaHoraria)} alGuardar={cargar} />
    </>
  )
}

function Avisos({ avisos }: Readonly<{ avisos: AvisoLabor[] }>) {
  if (avisos.length === 0) return null
  return (
    <section className="seccion avisos-labor" aria-labelledby="titulo-avisos">
      <h2 id="titulo-avisos" className="titulo-seccion"><BellRingingIcon size={24} aria-hidden="true" /> Avisos</h2>
      <ul>
        {avisos.map((a) => (
          <li key={a.laborId}>
            <span className={`sello sello-${a.cuando === 'HOY' ? 'hoy' : 'manana'}`}>{a.cuando === 'HOY' ? 'Hoy' : 'Mañana'}</span>
            <span><strong>{a.labor}</strong> <span className="secundario">· {a.huerto}</span></span>
          </li>
        ))}
      </ul>
    </section>
  )
}

function Planificar({ huertoId, minimo, alGuardar }: Readonly<{ huertoId: number; minimo: string; alGuardar: () => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [labor, setLabor] = useState('')
  const [fecha, setFecha] = useState('')

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<LaborPlanificada>(`/api/huertos/${huertoId}/agenda`,
      { labor, fechaPrevista: fecha || null }), 'Labor planificada. El aviso aparecerá el día anterior.')
    if (r) {
      setLabor('')
      setFecha('')
      alGuardar()
    }
  }

  return (
    <section className="seccion" aria-labelledby="titulo-planificar">
      <h2 id="titulo-planificar" className="titulo-seccion"><CalendarPlusIcon size={24} aria-hidden="true" /> Planificar una labor</h2>
      <form ref={formulario} className="formulario" onSubmit={guardar} noValidate>
        <AvisoError>{envio.errorGeneral}</AvisoError>
        <div className="rejilla">
        <Campo etiqueta="Labor" obligatorio error={envio.errorDe('labor')} ayuda="Qué se hará, por ejemplo «Cosecha de hojas de toronjil».">
          {(p) => <input {...p} data-campo="labor" className="control" maxLength={150} value={labor}
            onChange={(e) => setLabor(e.target.value)} />}
        </Campo>
        <Campo etiqueta="Fecha prevista" obligatorio error={envio.errorDe('fechaPrevista')} ayuda="Un día posterior a hoy, en la hora local del huerto.">
          {(p) => <input {...p} data-campo="fechaPrevista" type="date" className="control" min={minimo} value={fecha}
            onChange={(e) => setFecha(e.target.value)} />}
        </Campo>
        </div>
        <div className="acciones-fila">
          <BotonEnviar enviando={envio.enviando} icono={<CalendarPlusIcon size={18} aria-hidden="true" />}>Planificar</BotonEnviar>
          <AvisoExito>{envio.exito}</AvisoExito>
        </div>
      </form>
    </section>
  )
}

function FilaLabor({ labor: l, minimo, dias, alGuardar }: Readonly<{
  labor: LaborPlanificada; minimo: string; dias: number; alGuardar: () => void
}>) {
  const [editando, setEditando] = useState(false)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [texto, setTexto] = useState(l.labor)
  const [fecha, setFecha] = useState(l.fechaPrevista)

  async function reprogramar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.put<LaborPlanificada>(`/api/agenda/${l.id}`, { labor: texto, fechaPrevista: fecha || null }),
      'Labor reprogramada.')
    if (r) {
      setEditando(false)
      alGuardar()
    }
  }

  return (
    <li className="fila-labor">
      <div className="fila-labor-cabecera">
        <span className="fecha-labor">{inicial(fechaLarga(l.fechaPrevista))}</span>
        <Cuando dias={dias} />
        <span className="sello sello-planificada">Planificada</span>
      </div>
      <strong>{l.labor}</strong>
      <span className="secundario">Aviso desde el {fechaLarga(l.fechaAviso)}.</span>
      {editando ? (
        <form ref={formulario} className="formulario rejilla" onSubmit={reprogramar} noValidate>
          <AvisoError>{envio.errorGeneral}</AvisoError>
          <Campo etiqueta="Labor" obligatorio error={envio.errorDe('labor')}>
            {(p) => <input {...p} data-campo="labor" className="control" maxLength={150} value={texto}
              onChange={(e) => setTexto(e.target.value)} />}
          </Campo>
          <Campo etiqueta="Nueva fecha prevista" obligatorio error={envio.errorDe('fechaPrevista')}>
            {(p) => <input {...p} data-campo="fechaPrevista" type="date" className="control" min={minimo} value={fecha}
              onChange={(e) => setFecha(e.target.value)} />}
          </Campo>
          <div className="ancho-completo acciones-fila">
            <BotonEnviar enviando={envio.enviando}>Guardar fecha</BotonEnviar>
            <button type="button" className="boton boton-secundario" onClick={() => setEditando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <div className="acciones-fila">
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setEditando(true)}>
            <PencilSimpleIcon size={18} aria-hidden="true" /> Reprogramar
          </button>
          <Link className="boton boton-secundario boton-pequeno" to="/gestion/bitacora">
            <NotebookIcon size={18} aria-hidden="true" /> Registrar como hecho
          </Link>
          <AvisoExito>{envio.exito}</AvisoExito>
        </div>
      )}
    </li>
  )
}
