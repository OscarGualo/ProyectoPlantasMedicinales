import { useCallback, useEffect, useMemo, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { ArrowRightIcon, CalendarCheckIcon, NotebookIcon, PlusIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { nuevaClave } from '../../api/clave'
import { ETAPAS, TECNICAS, type Actividad, type Cultivo, type Etapa, type HechoCalendario, type Zona } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useDatosHuertoGestionado } from './Gestion'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

type Valores = Record<string, string>

/** Datos propios de la etapa (campos «d.»): las casillas marcadas viajan como true y los vacíos se omiten. */
function datosDeEtapa(v: Valores): Record<string, string | boolean> {
  const datos: Record<string, string | boolean> = {}
  for (const [k, valor] of Object.entries(v)) {
    if (k.startsWith('d.') && valor !== '') datos[k.slice(2)] = valor === 'true' ? true : valor
  }
  return datos
}

/** Cuerpo multipart del alta (HU-015): ubica el hecho, fija su instante y vincula los antecedentes de la etapa. */
function formularioAlta(etapa: Etapa, v: Valores, claveEnvio: string, foto: File | null): FormData {
  const f = new FormData()
  f.append('etapa', etapa)
  if (etapa === 'PREPARACION') f.append('zonaId', v.zonaId ?? '')
  else f.append('cultivoId', v.cultivoId ?? '')
  f.append('fechaHecho', v.fecha && v.hora ? `${v.fecha}T${v.hora}` : '')
  f.append('descripcion', v.descripcion ?? '')
  f.append('datos', JSON.stringify(datosDeEtapa(v)))
  if (etapa === 'COSECHA') f.append('parteCosechada', v.parteCosechada ?? '')
  if (v.preparacionId && etapa === 'SIEMBRA') f.append('preparacionId', v.preparacionId)
  if (v.banoId && etapa === 'COSECHA') f.append('banoId', v.banoId)
  if (v.cosechaId && ['LIMPIEZA', 'SECADO', 'EMPAQUETADO'].includes(etapa)) f.append('cosechaId', v.cosechaId)
  f.append('claveEnvio', claveEnvio)
  if (foto) f.append('foto', foto)
  return f
}

/** Momento del alta en el resumen previo al envío: «el dd/mm/aaaa a las hh:mm» o «sin fecha todavía». */
function cuandoAlta(fecha: string | undefined, hora: string | undefined): string {
  if (!fecha) return 'sin fecha todavía'
  const dia = `el ${fecha.split('-').reverse().join('/')}`
  return hora ? `${dia} a las ${hora}` : dia
}

const pad = (n: number) => String(n).padStart(2, '0')
const aFecha = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
const aHora = (d: Date) => `${pad(d.getHours())}:${pad(d.getMinutes())}`
const haceDias = (n: number) => aFecha(new Date(Date.now() - n * 86_400_000))

const RESULTADO: Record<string, string> = {
  CONFORME: 'Conforme', NO_CONFORME: 'No conforme', PENDIENTE: 'Pendiente', NO_APLICA: 'Sin regla lunar',
}

/**
 * Bitácora del huerto (HU-029, HU-014, HU-076 a HU-080, HU-032): registra un hecho de cualquiera de las ocho
 * etapas con sus datos y antecedentes, y consulta los hechos del período por su fecha local.
 */
export function BitacoraHuerto() {
  const { huertoId } = useDatosHuertoGestionado()
  const [cultivos, setCultivos] = useState<Cultivo[] | null>(null)
  const [zonas, setZonas] = useState<Zona[]>([])
  const [hechos, setHechos] = useState<HechoCalendario[]>([])
  const [periodo, setPeriodo] = useState({ desde: haceDias(29), hasta: aFecha(new Date()) })
  const [error, setError] = useState<string | null>(null)
  const [recarga, setRecarga] = useState(0)

  useEffect(() => {
    let vigente = true
    Promise.all([
      api.get<Cultivo[]>(`/api/huertos/${huertoId}/cultivos`),
      api.get<Zona[]>(`/api/huertos/${huertoId}/zonas`),
      // Antecedentes posibles: los hechos del último año.
      api.get<HechoCalendario[]>(`/api/huertos/${huertoId}/calendario-hechos?desde=${haceDias(365)}&hasta=${aFecha(new Date())}`),
    ]).then(([c, z, h]) => {
      if (!vigente) return
      setCultivos(c)
      setZonas(z.filter((x) => x.tipo === 'CULTIVO'))
      setHechos(h)
    }).catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [huertoId, recarga])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!cultivos) return <Cargando lineas={4} />

  return (
    <>
      <EnEstaPagina apartados={[
        { id: 'titulo-calendario-hechos', texto: 'Hechos del período' },
        { id: 'titulo-registrar', texto: 'Registrar una actividad' },
      ]} />
      <CalendarioHechos huertoId={huertoId} periodo={periodo} alCambiarPeriodo={setPeriodo} recarga={recarga} />
      <Registro huertoId={huertoId} cultivos={cultivos} zonas={zonas} hechos={hechos}
        alRegistrar={() => setRecarga((n) => n + 1)} />
    </>
  )
}

function Registro({ huertoId, cultivos, zonas, hechos, alRegistrar }: Readonly<{
  huertoId: number
  cultivos: Cultivo[]
  zonas: Zona[]
  hechos: HechoCalendario[]
  alRegistrar: () => void
}>) {
  const ahora = new Date()
  const [etapa, setEtapa] = useState<Etapa>('SIEMBRA')
  const [v, setV] = useState<Valores>({ fecha: aFecha(ahora), hora: aHora(ahora) })
  const [foto, setFoto] = useState<File | null>(null)
  const [ultima, setUltima] = useState<Actividad | null>(null)
  // La clave se crea al abrir el formulario y se conserva en cada reintento (MSG-44); se renueva tras registrar.
  const clave = useRef(nuevaClave())
  const entradaFoto = useRef<HTMLInputElement>(null)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const cambiar = (k: string) => (e: { target: { value: string } }) => setV({ ...v, [k]: e.target.value })
  const marcar = (k: string) => (e: { target: { checked: boolean } }) => setV({ ...v, [k]: e.target.checked ? 'true' : '' })

  const cultivo = cultivos.find((c) => String(c.id) === v.cultivoId)
  const deEtapa = (e: Etapa, mismoCultivo: boolean) => hechos.filter((h) => h.etapa === e
    && (!mismoCultivo || String(h.cultivoId) === v.cultivoId))
  const preparaciones = useMemo(() => hechos.filter((h) => h.etapa === 'PREPARACION'
    && h.zonaId === cultivo?.zonaId), [hechos, cultivo])

  async function registrar(e: SubmitEvent) {
    e.preventDefault()
    const f = formularioAlta(etapa, v, clave.current, foto)
    const r = await envio.enviar(() => api.post<Actividad>(`/api/huertos/${huertoId}/actividades`, f),
      'Actividad registrada en la bitácora.')
    if (r) {
      setUltima(r)
      clave.current = nuevaClave()
      setV({ fecha: v.fecha, hora: v.hora, cultivoId: v.cultivoId ?? '', zonaId: v.zonaId ?? '' })
      setFoto(null)
      if (entradaFoto.current) entradaFoto.current.value = ''
      alRegistrar()
    }
  }

  const texto = (k: string, etiqueta: string, extra: { obligatorio?: boolean; ayuda?: string } = {}) => (
    <Campo key={k} etiqueta={etiqueta} obligatorio={extra.obligatorio} ayuda={extra.ayuda} error={envio.errorDe(`datos.${k}`)}>
      {(p) => <input {...p} data-campo={`datos.${k}`} className="control" maxLength={500} value={v[`d.${k}`] ?? ''}
        onChange={cambiar(`d.${k}`)} />}
    </Campo>
  )
  const opciones = (k: string, etiqueta: string, lista: [string, string][], obligatorio = false, campo = `datos.${k}`, clave_ = `d.${k}`) => (
    <Campo key={k} etiqueta={etiqueta} obligatorio={obligatorio} error={envio.errorDe(campo)}>
      {(p) => (
        <select {...p} data-campo={campo} className="control" value={v[clave_] ?? ''} onChange={cambiar(clave_)}>
          <option value="">{obligatorio ? 'Selecciona…' : 'Sin indicar'}</option>
          {lista.map(([valor, etq]) => <option key={valor} value={valor}>{etq}</option>)}
        </select>
      )}
    </Campo>
  )
  const casilla = (k: string, etiqueta: string) => (
    <label key={k} className="casilla">
      <input type="checkbox" checked={v[`d.${k}`] === 'true'} onChange={marcar(`d.${k}`)} />
      <span>{etiqueta}</span>
    </label>
  )
  const antecedente = (k: 'preparacionId' | 'banoId' | 'cosechaId', etiqueta: string, lista: HechoCalendario[],
    obligatorio: boolean) => (
    <Campo key={k} etiqueta={etiqueta} obligatorio={obligatorio} error={envio.errorDe(k)}
      ayuda={lista.length === 0 ? 'No hay hechos registrados que puedan vincularse.' : undefined}>
      {(p) => (
        <select {...p} data-campo={k} className="control" value={v[k] ?? ''} onChange={cambiar(k)}>
          <option value="">{obligatorio ? 'Selecciona…' : 'Sin vincular'}</option>
          {lista.map((h) => <option key={h.actividadId} value={h.actividadId}>
            {h.etapaEtiqueta} del {h.fechaHechoLocal.replace('T', ' a las ')}{h.zona ? ` · zona ${h.zona}` : ''}
          </option>)}
        </select>
      )}
    </Campo>
  )

  // Paso 3: lo que se registrará, en una frase, para revisar antes de confirmar (los datos no se pierden al corregir).
  const etiquetaEtapa = ETAPAS.find((x) => x.valor === etapa)?.etiqueta ?? etapa
  const destino = etapa === 'PREPARACION'
    ? zonas.find((z) => String(z.id) === String(v.zonaId ?? ''))?.codigo
    : (() => { const c = cultivos.find((x) => String(x.id) === String(v.cultivoId ?? '')); return c ? `${c.planta} · zona ${c.zona}` : undefined })()
  const resumenAlta = [
    destino ? `${etiquetaEtapa} en ${destino}` : etiquetaEtapa,
    cuandoAlta(v.fecha, v.hora),
    foto ? 'con su fotografía' : 'falta la fotografía',
  ].join(', ') + '.'

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={registrar} noValidate aria-labelledby="titulo-registrar">
      <h2 id="titulo-registrar" className="titulo-seccion">
        <PlusIcon size={24} aria-hidden="true" />
        Registrar una actividad
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="pasos-alta">
      <fieldset className="paso-alta">
        <legend><span className="paso-numero" aria-hidden="true">1</span> El hecho</legend>
      <div className="rejilla">
        <Campo etiqueta="Etapa" obligatorio error={envio.errorDe('etapa')}>
          {(p) => (
            <select {...p} data-campo="etapa" className="control" value={etapa}
              onChange={(e) => setEtapa(e.target.value as Etapa)}>
              {ETAPAS.map((x) => <option key={x.valor} value={x.valor}>{x.etiqueta}</option>)}
            </select>
          )}
        </Campo>
        {etapa === 'PREPARACION' ? (
          <Campo etiqueta="Zona" obligatorio error={envio.errorDe('zonaId')}>
            {(p) => (
              <select {...p} data-campo="zonaId" className="control" value={v.zonaId ?? ''} onChange={cambiar('zonaId')}>
                <option value="">Selecciona…</option>
                {zonas.map((z) => <option key={z.id} value={z.id}>{z.codigo}{z.nombre ? ` · ${z.nombre}` : ''}</option>)}
              </select>
            )}
          </Campo>
        ) : (
          <Campo etiqueta="Cultivo" obligatorio error={envio.errorDe('cultivoId')}>
            {(p) => (
              <select {...p} data-campo="cultivoId" className="control" value={v.cultivoId ?? ''} onChange={cambiar('cultivoId')}>
                <option value="">Selecciona…</option>
                {cultivos.map((c) => <option key={c.id} value={c.id}>{c.planta} · zona {c.zona}</option>)}
              </select>
            )}
          </Campo>
        )}
        <Campo etiqueta="Fecha del hecho" obligatorio error={envio.errorDe('fechaHecho')}>
          {(p) => <input {...p} data-campo="fechaHecho" type="date" className="control" value={v.fecha}
            max={aFecha(new Date())} onChange={cambiar('fecha')} />}
        </Campo>
        <Campo etiqueta="Hora" obligatorio ayuda="Hora local del huerto.">
          {(p) => <input {...p} type="time" className="control" value={v.hora} onChange={cambiar('hora')} />}
        </Campo>
      </div>
      </fieldset>

      <fieldset className="paso-alta">
        <legend><span className="paso-numero" aria-hidden="true">2</span> Datos de la etapa y evidencia</legend>
      <div className="rejilla">
        {etapa === 'PREPARACION' && <>
          {texto('manejoMaleza', 'Manejo de la maleza', { obligatorio: true, ayuda: 'Por ejemplo, retirada y esparcida desmenuzada.' })}
          {opciones('remocion', 'Remoción del suelo', [['MANUAL', 'Manual'], ['YUNTA', 'Con yunta'], ['TRACTOR', 'Con tractor']], true)}
          {texto('abono', 'Abono')}
          {opciones('disposicion', 'Disposición del terreno', [['SURCOS', 'Surcos'], ['TERRAZAS', 'Terrazas'], ['CAMELLONES', 'Camellones']])}
        </>}
        {etapa === 'SIEMBRA' && <>
          {opciones('tecnica', 'Técnica', TECNICAS.map((t) => [t.valor, t.etiqueta]), true, 'tecnica')}
          {texto('ritual', 'Ritual de producción', { ayuda: 'Lo que se hizo al salir el sol, si se realizó.' })}
          {texto('origenMaterial', 'Origen del material de propagación')}
          <Campo etiqueta="Hora del ritual" error={envio.errorDe('datos.horaRitual')}>
            {(p) => <input {...p} data-campo="datos.horaRitual" type="time" className="control"
              value={v['d.horaRitual'] ?? ''} onChange={cambiar('d.horaRitual')} />}
          </Campo>
          {antecedente('preparacionId', 'Preparación de la zona', preparaciones, false)}
          {casilla('senaleticaColocada', 'Se colocó la señalética del cultivo')}
        </>}
        {etapa === 'CUIDADO' && <>
          {opciones('tipo', 'Tipo de cuidado', [['RIEGO', 'Riego'], ['DESHIERBE', 'Deshierbe'], ['REPLANTE', 'Replante'], ['APORQUE', 'Aporque']], true)}
          {v['d.tipo'] === 'RIEGO' && <>
            {texto('fuenteAgua', 'Fuente de agua', { obligatorio: true })}
            {opciones('medio', 'Medio de riego', [['MANGUERA', 'Manguera'], ['REGADERA', 'Regadera']], true)}
          </>}
          {texto('tecnica', 'Técnica del cuidado')}
        </>}
        {etapa === 'BANO_PREVIO' && texto('preparado', 'Preparado del baño')}
        {etapa === 'COSECHA' && <>
          {opciones('parteCosechada', 'Parte cosechada', [['HOJAS', 'Hojas'], ['FLORES', 'Flores'], ['FRUTOS', 'Frutos'],
            ['SEMILLAS', 'Semillas'], ['RAICES', 'Raíces']], true, 'parteCosechada', 'parteCosechada')}
          {texto('ritualGratitud', 'Ritual de gratitud')}
          {antecedente('banoId', 'Baño previo', deEtapa('BANO_PREVIO', true), false)}
          {casilla('sinHumedad', 'Se cosechó sin humedad, con las plantas secas del rocío')}
        </>}
        {['LIMPIEZA', 'SECADO', 'EMPAQUETADO'].includes(etapa) && antecedente('cosechaId', 'Cosecha de origen', deEtapa('COSECHA', true), true)}
        {etapa === 'LIMPIEZA' && <>
          {texto('procedimiento', 'Procedimiento de limpieza', { obligatorio: true })}
          {texto('lugar', 'Lugar')}
        </>}
        {etapa === 'SECADO' && <>
          <Campo etiqueta="Inicio del secado" obligatorio error={envio.errorDe('datos.inicio')}>
            {(p) => <input {...p} data-campo="datos.inicio" type="date" className="control" value={v['d.inicio'] ?? ''} onChange={cambiar('d.inicio')} />}
          </Campo>
          <Campo etiqueta="Fin del secado" error={envio.errorDe('datos.fin')} ayuda="Déjalo vacío si sigue en curso. La referencia es de 10 a 15 días.">
            {(p) => <input {...p} data-campo="datos.fin" type="date" className="control" value={v['d.fin'] ?? ''} onChange={cambiar('d.fin')} />}
          </Campo>
          {texto('lugar', 'Lugar')}
          {texto('ventilacion', 'Ventilación')}
          {casilla('sombra', 'A la sombra')}
          {casilla('techo', 'Bajo techo')}
        </>}
        {etapa === 'EMPAQUETADO' && <>
          <Campo etiqueta="Peso" obligatorio error={envio.errorDe('datos.peso')}>
            {(p) => <input {...p} data-campo="datos.peso" type="number" min={0} step="any" inputMode="decimal" className="control"
              value={v['d.peso'] ?? ''} onChange={cambiar('d.peso')} />}
          </Campo>
          {opciones('unidad', 'Unidad', [['g', 'Gramos'], ['kg', 'Kilogramos']], true)}
          {texto('referenciaLote', 'Referencia del lote', { ayuda: 'Si la dejas vacía se genera con la fecha del empaquetado.' })}
          {texto('ubicacion', 'Ubicación')}
          <Campo etiqueta="Fecha de caducidad" error={envio.errorDe('datos.caducidad')} ayuda="Opcional. Se muestra en el lote y en su etiqueta.">
            {(p) => <input {...p} data-campo="datos.caducidad" type="date" className="control" value={v['d.caducidad'] ?? ''} onChange={cambiar('d.caducidad')} />}
          </Campo>
        </>}

        <Campo etiqueta="Descripción" className="ancho-completo" error={envio.errorDe('descripcion')}>
          {(p) => <textarea {...p} data-campo="descripcion" className="control" rows={2} maxLength={2000}
            value={v.descripcion ?? ''} onChange={cambiar('descripcion')} />}
        </Campo>
        <Campo etiqueta="Fotografía" obligatorio className="ancho-completo" error={envio.errorDe('foto')}
          ayuda="Evidencia de la labor. JPEG o PNG de hasta 5 MiB.">
          {(p) => <input {...p} ref={entradaFoto} data-campo="foto" type="file" accept="image/jpeg,image/png"
            className="control control-archivo" onChange={(e) => setFoto(e.target.files?.[0] ?? null)} />}
        </Campo>
      </div>
      </fieldset>

      <fieldset className="paso-alta">
        <legend><span className="paso-numero" aria-hidden="true">3</span> Revisa y confirma</legend>
        <p className="resumen-alta">{resumenAlta}</p>
      <AvisoExito>
        {envio.exito && ultima && <>
          {envio.exito} <Link to={`/gestion/actividades/${ultima.id}`}>Ver la {ultima.etapaEtiqueta} y su checklist</Link>.
        </>}
      </AvisoExito>
      <div>
        <BotonEnviar enviando={envio.enviando} textoEnviando="Registrando…" icono={<NotebookIcon size={20} aria-hidden="true" />}>
          Registrar actividad
        </BotonEnviar>
      </div>
      </fieldset>
      </div>
    </form>
  )
}

/** HU-032: hechos del período en su fecha local, con acceso al detalle. */
function CalendarioHechos({ huertoId, periodo, alCambiarPeriodo, recarga }: Readonly<{
  huertoId: number
  periodo: { desde: string; hasta: string }
  alCambiarPeriodo: (p: { desde: string; hasta: string }) => void
  recarga: number
}>) {
  const [hechos, setHechos] = useState<HechoCalendario[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(() => {
    let vigente = true
    setError(null)
    api.get<HechoCalendario[]>(`/api/huertos/${huertoId}/calendario-hechos?desde=${periodo.desde}&hasta=${periodo.hasta}`)
      .then((h) => { if (vigente) setHechos(h) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [huertoId, periodo.desde, periodo.hasta])
  useEffect(cargar, [cargar, recarga])

  const porFecha = useMemo(() => {
    const grupos = new Map<string, HechoCalendario[]>()
    for (const h of hechos ?? []) grupos.set(h.fecha, [...(grupos.get(h.fecha) ?? []), h])
    return [...grupos.entries()]
  }, [hechos])

  return (
    <section className="seccion" aria-labelledby="titulo-calendario-hechos">
      <h2 id="titulo-calendario-hechos" className="titulo-seccion">
        <CalendarCheckIcon size={24} aria-hidden="true" />
        Calendario de hechos
      </h2>
      <div className="rejilla">
        <Campo etiqueta="Desde">
          {(p) => <input {...p} type="date" className="control" value={periodo.desde}
            onChange={(e) => alCambiarPeriodo({ ...periodo, desde: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Hasta">
          {(p) => <input {...p} type="date" className="control" value={periodo.hasta}
            onChange={(e) => alCambiarPeriodo({ ...periodo, hasta: e.target.value })} />}
        </Campo>
      </div>
      <AvisoError>{error}</AvisoError>
      {hechos === null && !error && <Cargando lineas={2} />}
      {hechos?.length === 0 && <Vacio titulo="No hay hechos en este período" />}
      {porFecha.length > 0 && (
        <ol className="calendario-hechos">
          {porFecha.map(([fecha, lista]) => (
            <li key={fecha}>
              <h3 className="fecha-hechos">{new Date(`${fecha}T12:00`).toLocaleDateString('es-EC', {
                weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</h3>
              <ul className="lista-gestion">
                {lista.map((h) => (
                  <li key={h.actividadId}>
                    <div className="principal">
                      <strong>{h.etapaEtiqueta}</strong>
                      <span className="secundario">
                        {h.fechaHechoLocal.slice(11)} · {h.planta ? `${h.planta} · ` : ''}zona {h.zona} · registrada el{' '}
                        {new Date(h.registradaEn).toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' })}
                      </span>
                      <span className={`sello sello-lunar-${h.condicion.toLowerCase()}`}>{RESULTADO[h.condicion] ?? h.condicion}</span>
                    </div>
                    <Link className="boton boton-secundario boton-pequeno" to={`/gestion/actividades/${h.actividadId}`}>
                      Ver detalle
                      <ArrowRightIcon size={18} aria-hidden="true" />
                    </Link>
                  </li>
                ))}
              </ul>
            </li>
          ))}
        </ol>
      )}
    </section>
  )
}
