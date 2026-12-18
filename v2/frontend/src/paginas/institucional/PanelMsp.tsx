import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { ArrowRightIcon, CheckIcon, ClipboardTextIcon, ProhibitInsetIcon, SealCheckIcon, UserCheckIcon } from '@phosphor-icons/react'
import { Link } from 'react-router'
import { api, mensajeDe } from '../../api/cliente'
import type { AsignacionVista, ExpedienteResumen, HuertoTerritorio, PanelLiderazgos } from '../../api/tipos'
import { tieneFacultad } from '../../api/tipos'
import { useSesion } from '../../sesion/ContextoSesion'
import { ETIQUETA_EXPEDIENTE } from './etiquetas'
import { BandejaHitos } from './HitosMsp'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { useEnvio } from '../gestion/useEnvio'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'
import { BotonEnviar } from '../gestion/BotonEnviar'

const fecha = (iso: string) => new Date(iso).toLocaleDateString('es-EC', { day: 'numeric', month: 'short', year: 'numeric' })

/** Panel del representante del MSP: liderazgos de los huertos de su territorio (HU-022, HU-089). */
export function PanelMsp() {
  const { sesion } = useSesion()
  const [panel, setPanel] = useState<PanelLiderazgos | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(() => {
    api.get<PanelLiderazgos>('/api/msp/asignaciones').then(setPanel).catch((e) => setError(mensajeDe(e)))
  }, [])
  useEffect(cargar, [cargar])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!panel) return <Cargando lineas={4} />

  const nombreHuerto = (a: AsignacionVista) => {
    if (a.huertoId) return panel.huertos.find((h) => h.id === a.huertoId)?.nombre ?? `Huerto ${a.huertoId}`
    return `Comunidad ${a.comunidadId} (todos sus huertos)`
  }

  return (
    <>
      <header className="cabeza-gestion">
        <div className="fila">
          <div>
            <p className="cabeza-contexto">Representación del MSP</p>
            <h1>Panel MSP</h1>
            <p>Revisa las fichas y los hitos de los huertos de tu territorio y registra la autorización de sus líderes.</p>
          </div>
          {tieneFacultad(sesion, 'CATALOGO_MSP') && (
            <Link className="boton boton-tenue boton-pequeno" to="/msp/catalogo">Catálogo de plantas</Link>
          )}
        </div>
      </header>

      <EnEstaPagina apartados={[
        { id: 'titulo-bandeja', texto: 'Fichas' },
        { id: 'titulo-hitos-msp', texto: 'Hitos' },
        { id: 'titulo-liderazgos', texto: 'Liderazgos', cifra: panel.liderazgos.filter((a) => a.vigente).length },
        { id: 'titulo-autorizar', texto: 'Autorizar un líder' },
      ]} />

      <BandejaFichas />

      <BandejaHitos />

      <section className="seccion" aria-labelledby="titulo-liderazgos">
        <h2 id="titulo-liderazgos" className="titulo-seccion">
          <SealCheckIcon size={24} aria-hidden="true" />
          Liderazgos registrados
        </h2>
        {panel.liderazgos.length === 0 ? (
          <Vacio titulo="Aún no hay liderazgos en tu territorio" />
        ) : (
          <ul className="lista-gestion">
            {panel.liderazgos.map((a) => (
              <FilaLiderazgo key={a.id} asignacion={a} ambito={nombreHuerto(a)} alRevocar={cargar} />
            ))}
          </ul>
        )}
      </section>

      <Autorizar huertos={panel.huertos} alAutorizar={cargar} />
    </>
  )
}

function Autorizar({ huertos, alAutorizar }: Readonly<{ huertos: HuertoTerritorio[]; alAutorizar: () => void }>) {
  const vacio = { usuario: '', huertoId: '', referencia: '', hasta: '' }
  const [datos, setDatos] = useState(vacio)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const de = (k: keyof typeof vacio) => (e: { target: { value: string } }) => setDatos({ ...datos, [k]: e.target.value })

  async function autorizar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<AsignacionVista>('/api/msp/asignaciones', {
      usuario: datos.usuario,
      huertoId: datos.huertoId ? Number(datos.huertoId) : null,
      referencia: datos.referencia,
      // Fin de vigencia al terminar el día elegido, en la hora de Ecuador continental.
      hasta: datos.hasta ? `${datos.hasta}T23:59:59-05:00` : null,
    }), 'Autorización registrada.')
    if (r) {
      setDatos(vacio)
      alAutorizar()
    }
  }

  if (huertos.length === 0) {
    return <Vacio titulo="No hay huertos en tu territorio" />
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={autorizar} noValidate aria-labelledby="titulo-autorizar">
      <h2 id="titulo-autorizar" className="titulo-seccion">
        <UserCheckIcon size={24} aria-hidden="true" />
        Registrar la autorización de un líder
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      <div className="rejilla">
        <Campo etiqueta="Usuario de la persona elegida" obligatorio error={envio.errorDe('usuario')}
          ayuda="Debe tener una cuenta de participante.">
          {(p) => <input {...p} data-campo="usuario" className="control" autoCapitalize="none" spellCheck={false}
            value={datos.usuario} onChange={de('usuario')} />}
        </Campo>
        <Campo etiqueta="Huerto" obligatorio error={envio.errorDe('ambito')}>
          {(p) => (
            <select {...p} data-campo="ambito" className="control" value={datos.huertoId} onChange={de('huertoId')}>
              <option value="">Selecciona…</option>
              {huertos.map((h) => (
                <option key={h.id} value={h.id}>
                  {h.nombre ?? `Huerto ${h.id}`}{h.provincia ? ` · ${h.provincia}` : ''}
                </option>
              ))}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Referencia de la autorización" obligatorio error={envio.errorDe('referencia')}
          ayuda="Por ejemplo, el acta comunal o el oficio.">
          {(p) => <input {...p} data-campo="referencia" className="control" value={datos.referencia} onChange={de('referencia')} />}
        </Campo>
        <Campo etiqueta="Vigente hasta" error={envio.errorDe('hasta')} ayuda="Opcional. Sin fecha, rige hasta su revocación.">
          {(p) => <input {...p} data-campo="hasta" type="date" className="control" value={datos.hasta} onChange={de('hasta')} />}
        </Campo>
      </div>
      <BotonEnviar enviando={envio.enviando} icono={<UserCheckIcon size={20} aria-hidden="true" />} textoEnviando="Registrando…">
        Registrar autorización
      </BotonEnviar>
    </form>
  )
}

function FilaLiderazgo({ asignacion: a, ambito, alRevocar }: Readonly<{
  asignacion: AsignacionVista
  ambito: string
  alRevocar: () => void
}>) {
  const [revocando, setRevocando] = useState(false)
  const [motivo, setMotivo] = useState('')
  const fila = useRef<HTMLLIElement>(null)
  const envio = useEnvio(fila)

  async function revocar() {
    const r = await envio.enviar(() => api.post(`/api/msp/asignaciones/${a.id}/revocacion`, { motivo }), 'Liderazgo revocado.')
    if (r) alRevocar()
  }

  const vigencia = a.vigente ? 'Vigente' : 'Fuera de vigencia'
  const estado = a.revocadaEn ? `Revocado el ${fecha(a.revocadaEn)}: ${a.motivoRevocacion}` : vigencia

  return (
    <li ref={fila}>
      <div className="principal">
        <strong>{a.nombre} <span className="secundario">({a.usuario})</span></strong>
        <span className="secundario">
          {ambito} · {a.referencia} · desde {fecha(a.desde)}{a.hasta ? ` hasta ${fecha(a.hasta)}` : ''}
        </span>
        <span className={`sello ${a.vigente ? 'sello-fria' : 'sello-neutro'}`}>{estado}</span>
      </div>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {a.vigente && !revocando && (
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRevocando(true)}>
          <ProhibitInsetIcon size={18} aria-hidden="true" />
          Revocar…
        </button>
      )}
      {revocando && (
        <fieldset className="acciones-fila" aria-label={`Revocar el liderazgo de ${a.nombre}`}>
          <Campo etiqueta="Motivo de la revocación" obligatorio error={envio.errorDe('motivo')}
            ayuda="La siguiente operación de esta persona quedará restringida.">
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} ref={enfocarAlAparecer}
              onChange={(e) => setMotivo(e.target.value)} />}
          </Campo>
          <button type="button" className="boton boton-peligro boton-pequeno" disabled={envio.enviando} onClick={revocar}>
            Confirmar revocación
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRevocando(false)}>
            Cancelar
          </button>
        </fieldset>
      )}
    </li>
  )
}

/** Pendiente de decisión: mismo filtro para el contador y para la lista (REDISENO §5, institucional). */
const esPendiente = (x: ExpedienteResumen) => x.estado === 'PENDIENTE' && x.revisionVigente

/** HU-026: bandeja de expedientes de ficha del territorio; lo que espera decisión, separado del historial. */
function BandejaFichas() {
  const [lista, setLista] = useState<ExpedienteResumen[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    api.get<ExpedienteResumen[]>('/api/msp/expedientes').then(setLista).catch((e) => setError(mensajeDe(e)))
  }, [])

  const pendientes = lista?.filter(esPendiente) ?? []
  const historial = lista?.filter((x) => !esPendiente(x)) ?? []

  return (
    <section className="seccion" aria-labelledby="titulo-bandeja">
      <h2 id="titulo-bandeja" className="titulo-seccion">
        <ClipboardTextIcon size={24} aria-hidden="true" />
        Fichas por revisar
        {lista && <span className="secundario">· {pendientes.length} {pendientes.length === 1 ? 'pendiente' : 'pendientes'}</span>}
      </h2>
      <AvisoError>{error}</AvisoError>
      {lista === null && !error && <Cargando lineas={2} />}
      {lista?.length === 0 && (
        <Vacio titulo="No hay fichas enviadas en tu territorio">
          Cuando un líder envíe la ficha de su huerto, aparecerá aquí.
        </Vacio>
      )}
      {lista && lista.length > 0 && (
        <>
          <h3 className="subtitulo-bandeja">Pendientes de decisión <span className="cifra-bandeja cifra">{pendientes.length}</span></h3>
          {pendientes.length === 0 ? (
            <p className="bandeja-al-dia secundario"><CheckIcon size={18} aria-hidden="true" /> No hay fichas esperando tu decisión.</p>
          ) : (
            <ul className="lista-gestion">
              {pendientes.map((x) => <FilaFicha key={x.id} x={x} />)}
            </ul>
          )}
          {historial.length > 0 && (
            <>
              <h3 className="subtitulo-bandeja">Historial <span className="cifra-bandeja cifra">{historial.length}</span></h3>
              <ul className="lista-gestion lista-historial">
                {historial.map((x) => <FilaFicha key={x.id} x={x} />)}
              </ul>
            </>
          )}
        </>
      )}
    </section>
  )
}

function FilaFicha({ x }: Readonly<{ x: ExpedienteResumen }>) {
  const pendiente = esPendiente(x)
  return (
    <li>
      <div className="principal">
        <strong>{x.huerto ?? `Huerto ${x.huertoId}`}</strong>
        <span className="secundario">
          {[x.parroquia, x.provincia].filter(Boolean).join(', ')} · revisión {x.revision}, envío {x.numeroEnvio} ·{' '}
          {fecha(x.enviadoEn)}{x.enviadoPor ? ` · ${x.enviadoPor}` : ''}
        </span>
        <span className={`sello sello-expediente-${x.estado.toLowerCase()}`}>
          {x.estado === 'PENDIENTE' && !x.revisionVigente ? 'Superada por otra revisión' : ETIQUETA_EXPEDIENTE[x.estado]}
        </span>
      </div>
      <Link className={`boton boton-pequeno ${pendiente ? '' : 'boton-secundario'}`} to={`/msp/expedientes/${x.id}`}>
        {pendiente && 'Abrir expediente'}
        {!pendiente && (x.estado === 'VALIDADA' ? 'Ver expediente validado' : 'Ver expediente')}
        <ArrowRightIcon size={18} aria-hidden="true" />
      </Link>
    </li>
  )
}
