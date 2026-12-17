import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link, useParams } from 'react-router'
import { ArrowLeftIcon, ClipboardTextIcon, ClockCounterClockwiseIcon, FilmStripIcon, GlobeIcon, PencilSimpleIcon, TagIcon, UploadSimpleIcon } from '@phosphor-icons/react'
import { api, ErrorApi, mensajeDe } from '../../api/cliente'
import { nuevaClave } from '../../api/clave'
import type { Actividad, Checklist, CondicionHecho, Etapa, HechoCalendario, HistorialActividad, ResultadoControl } from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando } from '../../componentes/Estado'
import { Campo, type PropsControl } from '../../componentes/Campo'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

const ETIQUETA_DATO: Record<string, string> = {
  manejoMaleza: 'Manejo de la maleza', remocion: 'Remoción', abono: 'Abono', disposicion: 'Disposición',
  tecnica: 'Técnica', ritual: 'Ritual de producción', horaRitual: 'Hora del ritual', origenMaterial: 'Origen del material de propagación', senaleticaColocada: 'Señalética colocada', tipo: 'Tipo de cuidado',
  fuenteAgua: 'Fuente de agua', medio: 'Medio de riego', preparado: 'Preparado del baño',
  ritualGratitud: 'Ritual de gratitud', sinHumedad: 'Sin humedad', procedimiento: 'Procedimiento', lugar: 'Lugar',
  inicio: 'Inicio del secado', fin: 'Fin del secado', sombra: 'A la sombra', techo: 'Bajo techo',
  ventilacion: 'Ventilación', peso: 'Peso', unidad: 'Unidad', referenciaLote: 'Referencia del lote', ubicacion: 'Ubicación',
  caducidad: 'Caducidad',
}
const RESULTADO: Record<string, string> = {
  CONFORME: 'Conforme', NO_CONFORME: 'No conforme', PENDIENTE: 'Pendiente', NO_APLICA: 'No aplica', DECLARADA: 'Declarada',
}
const ORIGEN: Record<string, string> = { CALCULADA: 'Calculada', DECLARADA: 'Declarada', OBSERVADA: 'Observada' }
const CONTROLES: { valor: ResultadoControl; etiqueta: string }[] = [
  { valor: 'CUMPLE', etiqueta: 'Cumple' }, { valor: 'NO_CUMPLE', etiqueta: 'No cumple' },
  { valor: 'PENDIENTE', etiqueta: 'Pendiente' }, { valor: 'NO_APLICA', etiqueta: 'No aplica' },
]

const fechaHora = (iso: string) => new Date(iso).toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' })
function valorDato(v: string | number | boolean): string {
  if (typeof v === 'boolean') return v ? 'Sí' : 'No'
  return String(v)
}

/** Antecedente que se puede cambiar al corregir el hecho, según su etapa (RV2-03.3). */
function vinculoCorregible(etapa: Etapa): { tipo: Etapa; campo: string } | null {
  if (etapa === 'SIEMBRA') return { tipo: 'PREPARACION', campo: 'preparacionId' }
  if (etapa === 'COSECHA') return { tipo: 'BANO_PREVIO', campo: 'banoId' }
  if (['LIMPIEZA', 'SECADO', 'EMPAQUETADO'].includes(etapa)) return { tipo: 'COSECHA', campo: 'cosechaId' }
  return null
}

function tipoEntrada(k: string): 'date' | 'time' | 'text' {
  if (k === 'inicio' || k === 'fin') return 'date'
  return k === 'horaRitual' ? 'time' : 'text'
}
type Comparacion = { actividadId: number; versionId: number; etapa: string; fechaHechoLocal: string; fotoUrl: string }

/** Detalle de un hecho del ciclo (HU-015, HU-016, HU-017, HU-031, HU-056). */
export function ActividadDetalle() {
  const { id } = useParams()
  const [actividad, setActividad] = useState<Actividad | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)

  const cargar = useCallback(() => {
    let vigente = true
    api.get<Actividad>(`/api/actividades/${id}`)
      .then((a) => { if (vigente) setActividad(a) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [id])
  useEffect(cargar, [cargar])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!actividad) return <Cargando texto="Cargando la actividad…" />
  const a = actividad
  const ambito = a.planta ? `${a.planta} · zona ${a.zona}` : `zona ${a.zona}`

  return (
    <>
      <section className="seccion">
        <div className="cabecera-seccion">
          <div>
            <h2 className="titulo-seccion" style={{ margin: 0 }}>{a.etapaEtiqueta[0].toUpperCase() + a.etapaEtiqueta.slice(1)} · {ambito}</h2>
            <p className="secundario" style={{ margin: '6px 0 0' }}>
              Hecho del {a.fechaHechoLocal.replace('T', ' a las ')} · registrado el {fechaHora(a.registradaEn)} por {a.autor}
              {a.corregida ? ` · versión ${a.version}` : ''}
            </p>
          </div>
          <Link className="boton boton-secundario boton-pequeno" to="/gestion/bitacora">
            <ArrowLeftIcon size={18} aria-hidden="true" />
            Volver a la bitácora
          </Link>
        </div>
        <AvisoExito>{aviso}</AvisoExito>
        <div className="detalle-actividad">
          <Evidencia actividad={a} alCambiar={setActividad} />
          <div>
            {Object.keys(a.datos).length > 0 && (
              <dl className="campos">
                {Object.entries(a.datos).map(([k, valor]) => (
                  <div key={k}><dt>{ETIQUETA_DATO[k] ?? k}</dt><dd>{valorDato(valor)}</dd></div>
                ))}
                {a.parteCosechada && <div><dt>Parte cosechada</dt><dd>{a.parteCosechada.toLowerCase().replace('raices', 'raíces')}</dd></div>}
              </dl>
            )}
            {a.descripcion && <p>{a.descripcion}</p>}
            {a.loteId && (
              <p>
                <Link className="boton boton-secundario boton-pequeno" to={`/gestion/lotes/${a.loteId}/etiqueta`}>
                  <TagIcon size={18} aria-hidden="true" /> Ver el lote y su etiqueta
                </Link>
              </p>
            )}
            {a.vinculos.length > 0 && (
              <p className="secundario">
                Vinculada a: {a.vinculos.map((x, i) => (
                  <span key={x.actividadId}>{i > 0 && ', '}<Link to={`/gestion/actividades/${x.actividadId}`}>
                    {x.etapaEtiqueta} del {x.fechaHechoLocal.replace('T', ' a las ')}</Link>
                    {' · versión '}{x.version}{!x.vigente && ' (superada; actualiza el vínculo en la corrección)'}</span>
                ))}
              </p>
            )}
          </div>
        </div>
      </section>

      <section className="seccion" aria-labelledby="titulo-condiciones">
        <h2 id="titulo-condiciones" className="titulo-seccion">Condiciones</h2>
        <ul className="condiciones">
          {[a.condicionLunar, ...a.condiciones].map((c) => <CondicionFila key={c.nombre} condicion={c} />)}
        </ul>
      </section>

      <ChecklistSeccion key={`lista-${a.id}-${a.version}`} actividad={a} />
      <Correccion key={`correccion-${a.id}-${a.version}`} actividad={a} alCorregir={(nueva) => { setActividad(nueva); setAviso(`Corrección guardada como versión ${nueva.version}.`) }} />
      <Historial actividadId={a.id} version={a.version} />
    </>
  )
}

function CondicionFila({ condicion: c }: Readonly<{ condicion: CondicionHecho }>) {
  return (
    <li>
      <div className="condicion-cabeza">
        <strong>{c.nombre}</strong>
        <span className={`sello sello-lunar-${c.resultado.toLowerCase()}`}>{RESULTADO[c.resultado] ?? c.resultado}</span>
        <span className="secundario">
          {ORIGEN[c.origen]}{c.regla ? ` · regla ${c.regla} versión ${c.reglaVersion}` : ''}
        </span>
      </div>
      <p>{c.mensaje}</p>
      {c.criterio && <p className="fuente">{c.criterio} <Link to="/fuentes">Fuentes</Link></p>}
    </li>
  )
}

/** HU-056: la foto vigente se puede mostrar en la galería del huerto publicado; las versiones anteriores, no. */
function Evidencia({ actividad: a, alCambiar }: Readonly<{ actividad: Actividad; alCambiar: (a: Actividad) => void }>) {
  const envio = useEnvio()

  async function cambiar(publicar: boolean) {
    const r = await envio.enviar(() => api.put(`/api/fotos/${a.fotoId}/publicacion`, { publicar }),
      publicar ? 'La foto se muestra en la galería pública.' : 'La foto ya no se muestra en la galería.')
    if (r) alCambiar({ ...a, fotoPublica: publicar })
  }

  return (
    <figure className="evidencia">
      <img src={a.fotoUrl} alt={`Evidencia de ${a.etapaEtiqueta}`} width={320} height={240} />
      <figcaption>
        <button type="button" className="boton boton-secundario boton-pequeno" aria-pressed={a.fotoPublica}
          disabled={envio.enviando} aria-busy={envio.enviando} onClick={() => cambiar(!a.fotoPublica)}>
          <GlobeIcon size={18} aria-hidden="true" />
          {a.fotoPublica ? 'Quitar de la galería pública' : 'Mostrar en la galería pública'}
        </button>
        <span className="secundario">
          {a.fotoPublica ? 'Visible en la galería mientras el huerto esté publicado.' : 'Privada: la ve quien gestiona el huerto y el MSP autorizado si forma parte de un expediente.'}
        </span>
        <AvisoError>{envio.error}</AvisoError>
        <AvisoExito>{envio.exito}</AvisoExito>
      </figcaption>
      <ClipActividad actividad={a} alCambiar={alCambiar} />
    </figure>
  )
}

/**
 * Clip opcional del hecho (HU-057): el video se descarga solo al reproducirlo y comparte la visibilidad de la foto.
 * Una versión admite un clip; para cambiarlo se corrige el hecho y se adjunta a la versión nueva.
 */
function ClipActividad({ actividad: a, alCambiar }: Readonly<{ actividad: Actividad; alCambiar: (a: Actividad) => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function adjuntar(e: SubmitEvent<HTMLFormElement>) {
    e.preventDefault()
    const datos = new FormData(e.currentTarget)
    const r = await envio.enviar(async () => {
      const archivo = datos.get('clip')
      if (archivo instanceof File && archivo.size > 5 * 1024 * 1024) {
        throw new ErrorApi(400, 'MSG-04', 'Completa el campo obligatorio: Clip MP4 con video H.264 de hasta 30 segundos y 5 MiB.', 'clip')
      }
      return api.post<{ id: number; url: string }>(`/api/actividades/${a.id}/clip`, datos)
    },
      'Clip adjuntado a esta versión del hecho.')
    if (r) alCambiar({ ...a, clipId: r.id, clipUrl: r.url })
  }

  if (a.clipUrl) {
    return (
      <div className="clip-actividad">
        <h3><FilmStripIcon size={18} aria-hidden="true" /> Clip de la práctica</h3>
        <video controls preload="none" src={a.clipUrl} width={320} height={180} aria-label={`Clip de ${a.etapaEtiqueta}`}>
          Tu navegador no reproduce el clip.
        </video>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    )
  }
  return (
    <form ref={formulario} className="clip-actividad" onSubmit={adjuntar} noValidate>
      <h3><FilmStripIcon size={18} aria-hidden="true" /> Clip de la práctica <span className="secundario">(opcional)</span></h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <Campo etiqueta="Video" obligatorio error={envio.errorDe('clip')}
        ayuda="MP4 con video H.264, de hasta 30 segundos y 5 MiB. Se adjunta a la versión vigente.">
        {(p) => <input {...p} data-campo="clip" type="file" name="clip" accept="video/mp4"
          className="control control-archivo" />}
      </Campo>
      <BotonEnviar enviando={envio.enviando} icono={<UploadSimpleIcon size={18} aria-hidden="true" />} textoEnviando="Subiendo…">
        Adjuntar clip
      </BotonEnviar>
    </form>
  )
}

/** Muestra la evidencia anterior que usa el control de avance y la fotografía vigente del cuidado. */
function ComparacionAvance({ actividad: a, alConsultar }: Readonly<{ actividad: Actividad; alConsultar: (id: number | null) => void }>) {
  const [previa, setPrevia] = useState<Comparacion | null | undefined>(undefined)
  const [error, setError] = useState<string | null>(null)
  const [intento, setIntento] = useState(0)
  useEffect(() => {
    let vigente = true
    setError(null)
    setPrevia(undefined)
    alConsultar(null)
    api.get<Comparacion | undefined>(`/api/actividades/${a.id}/comparacion`)
      .then((r) => { if (vigente) { setPrevia(r ?? null); alConsultar(r?.versionId ?? null) } })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [a.id, a.version, intento, alConsultar])

  return (
    <section aria-labelledby="titulo-comparacion">
      <h3 className="titulo-seccion" id="titulo-comparacion">Comparar el avance del cultivo</h3>
      {error && <><AvisoError>{error}</AvisoError><button className="boton boton-secundario" onClick={() => setIntento((n) => n + 1)}>Reintentar comparación</button></>}
      {!error && previa === undefined && <Cargando texto="Buscando evidencia anterior…" />}
      {!error && previa === null && <AvisoInfo>Registra otra evidencia con fotografía de este mismo cultivo, de una fecha anterior.</AvisoInfo>}
      {!error && previa && (
        <div className="rejilla">
          <figure><img src={previa.fotoUrl} alt="Evidencia anterior del cultivo" width={320} height={240}
            style={{ maxWidth: '100%', height: 'auto' }} /><figcaption>{previa.etapa} · {previa.fechaHechoLocal.replace('T', ' a las ')}</figcaption></figure>
          <figure><img src={a.fotoUrl} alt="Evidencia vigente del cuidado" width={320} height={240}
            style={{ maxWidth: '100%', height: 'auto' }} /><figcaption>{a.etapaEtiqueta} · {a.fechaHechoLocal.replace('T', ' a las ')}</figcaption></figure>
        </div>
      )}
      {previa && <p className="secundario">Revisa ambas fotografías antes de confirmar el control de avance en la lista de chequeo.</p>}
    </section>
  )
}

/** HU-031: controles automáticos calculados y revisión humana con motivo para no cumple y no aplica (MSG-54). */
function ChecklistSeccion({ actividad }: Readonly<{ actividad: Actividad }>) {
  const [lista, setLista] = useState<Checklist | null>(null)
  const [versionComparada, setVersionComparada] = useState<number | null>(null)
  const [valores, setValores] = useState<Record<string, { resultado: ResultadoControl; motivo: string }>>({})
  const [error, setError] = useState<string | null>(null)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  const aplicar = (c: Checklist) => {
    setLista(c)
    setValores(Object.fromEntries(c.items.filter((i) => i.tipoControl === 'HUMANO')
      .map((i) => [i.codigo, { resultado: i.resultado, motivo: i.motivo ?? '' }])))
  }

  useEffect(() => {
    let vigente = true
    api.get<Checklist>(`/api/actividades/${actividad.id}/checklist`)
      .then((c) => { if (vigente) aplicar(c) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [actividad.id, actividad.version])

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.put<Checklist>(`/api/actividades/${actividad.id}/checklist`, {
      versionEsperada: actividad.version,
      evidenciaPreviaVersionId: versionComparada,
      resultados: Object.entries(valores).map(([codigo, x]) => ({ codigo, resultado: x.resultado, motivo: x.motivo || null })),
    }), 'Revisión del checklist guardada.')
    if (r) aplicar(r)
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} noValidate aria-labelledby="titulo-checklist">
      <h2 id="titulo-checklist" className="titulo-seccion">
        <ClipboardTextIcon size={24} aria-hidden="true" />
        Lista de chequeo
      </h2>
      <AvisoError>{error ?? envio.errorGeneral}</AvisoError>
      {actividad.etapa === 'CUIDADO' && <ComparacionAvance actividad={actividad} alConsultar={setVersionComparada} />}
      {!lista && error && <p className="secundario">Si el hecho es de una versión anterior, corrígelo para incorporar la lista vigente.</p>}
      {!lista && !error && <Cargando lineas={2} />}
      {lista && (
        <>
          <p className="secundario">
            Práctica {lista.practica.toLowerCase()}, versión {lista.listaNumero}.{' '}
            {lista.revision ? `Revisión ${lista.revision} de ${lista.revisadaPor} el ${fechaHora(lista.revisadaEn!)}.`
              : 'Sin revisión del líder todavía.'}
          </p>
          <ol className="lista-checklist">
            {lista.items.map((i) => {
              const v = valores[i.codigo]
              const exigeMotivo = v && (v.resultado === 'NO_CUMPLE' || v.resultado === 'NO_APLICA')
              return (
                <li key={i.codigo}>
                  <p className="item-enunciado">{i.enunciado}</p>
                  {i.tipoControl === 'AUTOMATICO' ? (
                    <p className="secundario">
                      <span className={`sello sello-control-${i.resultado.toLowerCase()}`}>{i.resultadoEtiqueta}</span>{' '}
                      Calculado por el sistema{i.motivo ? `: ${i.motivo}` : '.'}
                    </p>
                  ) : (
                    <fieldset className="opciones-control">
                      <legend className="solo-lectores">{i.enunciado}</legend>
                      {CONTROLES.map((o) => (
                        <label key={o.valor} className="casilla">
                          <input type="radio" name={`control-${i.codigo}`} value={o.valor} checked={v?.resultado === o.valor}
                            onChange={() => setValores({ ...valores, [i.codigo]: { ...v, resultado: o.valor } })} />
                          <span>{o.etiqueta}</span>
                        </label>
                      ))}
                      {exigeMotivo && (
                        <Campo etiqueta="Motivo" obligatorio error={envio.errorDe(`item-${i.codigo}`)}>
                          {(p) => <input {...p} data-campo={`item-${i.codigo}`} className="control" value={v.motivo}
                            onChange={(e) => setValores({ ...valores, [i.codigo]: { ...v, motivo: e.target.value } })} />}
                        </Campo>
                      )}
                    </fieldset>
                  )}
                </li>
              )
            })}
          </ol>
          <AvisoExito>{envio.exito}</AvisoExito>
          <BotonEnviar enviando={envio.enviando}>Guardar revisión</BotonEnviar>
        </>
      )}
    </form>
  )
}

/** HU-016: corrección con motivo sobre la versión vigente; la anterior se conserva en el historial. */
function Correccion({ actividad: a, alCorregir }: Readonly<{ actividad: Actividad; alCorregir: (a: Actividad) => void }>) {
  const [abierto, setAbierto] = useState(false)
  const [motivo, setMotivo] = useState('')
  const [fecha, setFecha] = useState(a.fechaHechoLocal.slice(0, 10))
  const [hora, setHora] = useState(a.fechaHechoLocal.slice(11, 16))
  const [descripcion, setDescripcion] = useState(a.descripcion ?? '')
  const [foto, setFoto] = useState<File | null>(null)
  const [datos, setDatos] = useState(a.datos)
  const [parte, setParte] = useState(a.parteCosechada ?? '')
  const vinculo = vinculoCorregible(a.etapa)
  const tipoVinculo = vinculo?.tipo ?? null
  const campoVinculo = vinculo?.campo ?? 'cosechaId'
  const [antecedente, setAntecedente] = useState(String(a.vinculos.find((v) => v.etapa === tipoVinculo)?.actividadId ?? ''))
  const [hechos, setHechos] = useState<HechoCalendario[]>([])
  const [errorHechos, setErrorHechos] = useState<string | null>(null)
  const [recargarHechos, setRecargarHechos] = useState(0)
  useEffect(() => {
    if (!abierto || !tipoVinculo || !fecha) return
    let vigente = true
    const fin = new Date(fecha + 'T12:00:00Z')
    const inicio = new Date(fin.getTime() - 365 * 86_400_000).toISOString().slice(0, 10)
    setErrorHechos(null)
    api.get<HechoCalendario[]>(`/api/huertos/${a.huertoId}/calendario-hechos?desde=${inicio}&hasta=${fin.toISOString().slice(0, 10)}`)
      .then((h) => { if (vigente) setHechos(h.filter((x) => x.etapa === tipoVinculo &&
        (tipoVinculo === 'PREPARACION' ? x.zonaId === a.zonaId : x.cultivoId === a.cultivoId))) })
      .catch((e) => { if (vigente) setErrorHechos(mensajeDe(e)) })
    return () => { vigente = false }
  }, [a.huertoId, fecha, a.zonaId, a.cultivoId, abierto, tipoVinculo, recargarHechos])
  const clave = useRef(nuevaClave())
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function corregir(e: SubmitEvent) {
    e.preventDefault()
    const f = new FormData()
    f.append('motivo', motivo)
    f.append('versionBase', String(a.version))
    f.append('fechaHecho', `${fecha}T${hora}`)
    f.append('descripcion', descripcion)
    if (JSON.stringify(datos) !== JSON.stringify(a.datos)) f.append('datos', JSON.stringify(datos))
    if (a.etapa === 'COSECHA' && parte !== a.parteCosechada) f.append('parteCosechada', parte)
    if (tipoVinculo && antecedente) f.append(campoVinculo, antecedente)
    f.append('claveEnvio', clave.current)
    if (foto) f.append('foto', foto)
    const r = await envio.enviar(() => api.post<Actividad>(`/api/actividades/${a.id}/correcciones`, f), 'Corrección guardada.')
    if (r) {
      clave.current = nuevaClave()
      setAbierto(false)
      setMotivo('')
      alCorregir(r)
    }
  }

  if (!abierto) {
    return (
      <section className="seccion">
        <button type="button" className="boton boton-secundario" onClick={() => setAbierto(true)}>
          <PencilSimpleIcon size={20} aria-hidden="true" />
          Corregir esta actividad
        </button>
      </section>
    )
  }
  return (
    <form ref={formulario} className="formulario seccion" onSubmit={corregir} noValidate aria-labelledby="titulo-corregir">
      <h2 id="titulo-corregir" className="titulo-seccion">Corregir la versión {a.version}</h2>
      <AvisoInfo>Los controles del checklist que dependen de lo que cambies vuelven a quedar pendientes.</AvisoInfo>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Motivo de la corrección" obligatorio className="ancho-completo" error={envio.errorDe('motivo')}>
          {(p) => <input {...p} data-campo="motivo" className="control" maxLength={500} value={motivo} onChange={(e) => setMotivo(e.target.value)} />}
        </Campo>
        <Campo etiqueta="Fecha del hecho" error={envio.errorDe('fechaHecho')}>
          {(p) => <input {...p} data-campo="fechaHecho" type="date" className="control" value={fecha} onChange={(e) => setFecha(e.target.value)} />}
        </Campo>
        <Campo etiqueta="Hora">
          {(p) => <input {...p} type="time" className="control" value={hora} onChange={(e) => setHora(e.target.value)} />}
        </Campo>
        <Campo etiqueta="Descripción" className="ancho-completo">
          {(p) => <textarea {...p} className="control" rows={2} maxLength={2000} value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />}
        </Campo>
        {tipoVinculo && <Campo etiqueta="Antecedente vigente" error={envio.errorDe(campoVinculo)}
          ayuda="Selecciona el hecho que corresponde. Guardar con su ID fija la versión vigente.">
          {(p) => <select {...p} data-campo={campoVinculo} className="control" value={antecedente}
            onChange={(e) => setAntecedente(e.target.value)} disabled={a.etapa === 'EMPAQUETADO'}>
            <option value="">Conservar sin cambio</option>
            {antecedente && !hechos.some((h) => String(h.actividadId) === antecedente) &&
              <option value={antecedente}>Antecedente {antecedente} (seleccionado)</option>}
            {hechos.filter((h) => a.etapa !== 'EMPAQUETADO' || String(h.actividadId) === antecedente)
              .map((h) => <option key={h.actividadId} value={h.actividadId}>{h.etapaEtiqueta} · {h.fechaHechoLocal}</option>)}
          </select>}
        </Campo>}
        {errorHechos && <div className="ancho-completo"><AvisoError>{errorHechos}</AvisoError>
          <button type="button" className="boton boton-secundario" onClick={() => setRecargarHechos((n) => n + 1)}>Reintentar antecedentes</button></div>}
        <DatosCorreccion actividad={a} datos={datos} cambiar={setDatos} errorDe={envio.errorDe} />
        {a.etapa === 'COSECHA' && <Campo etiqueta="Parte cosechada" error={envio.errorDe('parteCosechada')}>
          {(p) => <select {...p} data-campo="parteCosechada" className="control" value={parte} onChange={(e) => setParte(e.target.value)}>
            {['HOJAS', 'FLORES', 'FRUTOS', 'SEMILLAS', 'RAICES'].map((x) => <option key={x} value={x}>{x.toLowerCase()}</option>)}
          </select>}
        </Campo>}
        <Campo etiqueta="Nueva fotografía" className="ancho-completo" error={envio.errorDe('foto')} ayuda="Opcional. Sin foto nueva se conserva la vigente.">
          {(p) => <input {...p} data-campo="foto" type="file" accept="image/jpeg,image/png" className="control control-archivo"
            onChange={(e) => setFoto(e.target.files?.[0] ?? null)} />}
        </Campo>
      </div>
      <div className="acciones">
        <BotonEnviar enviando={envio.enviando}>Guardar corrección</BotonEnviar>
        <button type="button" className="boton boton-secundario" onClick={() => setAbierto(false)}>Cancelar</button>
      </div>
    </form>
  )
}

const CAMPOS_ETAPA: Record<string, string[]> = {
  PREPARACION: ['manejoMaleza', 'remocion', 'abono', 'disposicion'],
  SIEMBRA: ['tecnica', 'ritual', 'horaRitual', 'origenMaterial', 'senaleticaColocada'],
  CUIDADO: ['tipo', 'fuenteAgua', 'medio', 'tecnica'],
  BANO_PREVIO: ['preparado'],
  COSECHA: ['ritualGratitud', 'sinHumedad'],
  LIMPIEZA: ['procedimiento', 'lugar'],
  SECADO: ['inicio', 'fin', 'lugar', 'sombra', 'techo', 'ventilacion'],
  EMPAQUETADO: ['ubicacion'],
}
const OPCIONES_DATO: Record<string, string[]> = {
  remocion: ['MANUAL', 'YUNTA', 'TRACTOR'], disposicion: ['SURCOS', 'TERRAZAS', 'CAMELLONES'],
  tipo: ['RIEGO', 'DESHIERBE', 'REPLANTE', 'APORQUE'], medio: ['MANGUERA', 'REGADERA'],
}
function DatosCorreccion({ actividad, datos, cambiar, errorDe }: Readonly<{
  actividad: Actividad; datos: Actividad['datos']; cambiar: (d: Actividad['datos']) => void;
  errorDe: (campo: string) => string | null | undefined
}>) {
  const campos = CAMPOS_ETAPA[actividad.etapa] ?? []
  return <>{campos.filter((k) => actividad.etapa !== 'CUIDADO' || !['fuenteAgua', 'medio'].includes(k) || datos.tipo === 'RIEGO')
    .map((k) => {
      const opciones = k === 'tecnica' && actividad.etapa === 'SIEMBRA' ? ['SEMILLAS', 'ESTACAS', 'ESQUEJES', 'PLANTULAS'] : OPCIONES_DATO[k]
      const logico = ['senaleticaColocada', 'sinHumedad', 'sombra', 'techo'].includes(k)
      const asignar = (valor: string | boolean) => {
        const siguiente = { ...datos }
        if (valor === '') delete siguiente[k]
        else siguiente[k] = valor
        cambiar(siguiente)
      }
      const control = (p: PropsControl) => {
        if (logico) {
          return <select {...p} data-campo={`datos.${k}`} className="control" value={String(datos[k] ?? '')}
            onChange={(e) => asignar(e.target.value === '' ? '' : e.target.value === 'true')}>
            <option value="">Sin indicar</option><option value="true">Sí</option><option value="false">No</option>
          </select>
        }
        if (opciones) {
          return <select {...p} data-campo={`datos.${k}`} className="control" value={String(datos[k] ?? '')}
            onChange={(e) => asignar(e.target.value)}><option value="">Sin indicar</option>
            {opciones.map((x) => <option value={x} key={x}>{x.toLowerCase()}</option>)}
          </select>
        }
        return <input {...p} data-campo={`datos.${k}`} className="control" maxLength={500} type={tipoEntrada(k)}
          value={String(datos[k] ?? '')} onChange={(e) => asignar(e.target.value)} />
      }
      return <Campo key={k} etiqueta={ETIQUETA_DATO[k] ?? k} error={errorDe(`datos.${k}`)}>
        {control}
      </Campo>
    })}</>
}

/** HU-017: revisiones de la más reciente a la más antigua, con actor, fecha, motivo y respaldo. */
function Historial({ actividadId, version }: Readonly<{ actividadId: number; version: number }>) {
  const [historial, setHistorial] = useState<HistorialActividad | null>(null)
  const [abierto, setAbierto] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!abierto) return
    let vigente = true
    api.get<HistorialActividad>(`/api/actividades/${actividadId}/revisiones`)
      .then((h) => { if (vigente) setHistorial(h) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [abierto, actividadId, version])

  return (
    <section className="seccion" aria-labelledby="titulo-historial-actividad">
      <h2 id="titulo-historial-actividad" className="titulo-seccion">
        <ClockCounterClockwiseIcon size={24} aria-hidden="true" />
        Historial
      </h2>
      {!abierto ? (
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAbierto(true)}>Ver revisiones</button>
      ) : (
        <>
          <AvisoError>{error}</AvisoError>
          {historial === null && !error && <Cargando lineas={2} />}
          {historial?.mensaje && <AvisoInfo>{historial.mensaje}</AvisoInfo>}
          {historial && (
            <ol className="versiones">
              {historial.revisiones.map((r) => (
                <li key={r.numero} className="version">
                  <img src={r.fotoUrl} alt={`Evidencia de la versión ${r.numero}`} loading="lazy" width={96} height={96} />
                  <div>
                    <strong>{r.numero === 1 ? 'Registro original' : `Corrección ${r.numero - 1}`}{r.numero === version ? ' · vigente' : ''}</strong>
                    <p className="secundario">
                      {r.fechaHechoLocal.replace('T', ' a las ')} · {r.autor} · {fechaHora(r.creadaEn)}
                    </p>
                    {r.motivo && <p>Motivo: {r.motivo}</p>}
                  </div>
                </li>
              ))}
            </ol>
          )}
        </>
      )}
    </section>
  )
}
