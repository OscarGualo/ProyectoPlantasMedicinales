import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { ArrowLeft, ClipboardText, ClockCounterClockwise, FilmStrip, Globe, PencilSimple, Tag, UploadSimple } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { nuevaClave } from '../../api/clave'
import type { Actividad, Checklist, CondicionHecho, HistorialActividad, ResultadoControl } from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

const ETIQUETA_DATO: Record<string, string> = {
  manejoMaleza: 'Manejo de la maleza', remocion: 'Remoción', abono: 'Abono', disposicion: 'Disposición',
  tecnica: 'Técnica', ritual: 'Ritual de producción', senaleticaColocada: 'Señalética colocada', tipo: 'Tipo de cuidado',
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
const valorDato = (v: string | number | boolean) => (v === true ? 'Sí' : v === false ? 'No' : String(v))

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
            <ArrowLeft size={18} aria-hidden="true" />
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
                  <Tag size={18} aria-hidden="true" /> Ver el lote y su etiqueta
                </Link>
              </p>
            )}
            {a.vinculos.length > 0 && (
              <p className="secundario">
                Vinculada a: {a.vinculos.map((x, i) => (
                  <span key={x.actividadId}>{i > 0 && ', '}<Link to={`/gestion/actividades/${x.actividadId}`}>
                    {x.etapaEtiqueta} del {x.fechaHechoLocal.replace('T', ' a las ')}</Link></span>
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

      <ChecklistSeccion actividad={a} />
      <Correccion actividad={a} alCorregir={(nueva) => { setActividad(nueva); setAviso(`Corrección guardada como versión ${nueva.version}.`) }} />
      <Historial actividadId={a.id} version={a.version} />
    </>
  )
}

function CondicionFila({ condicion: c }: { condicion: CondicionHecho }) {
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
function Evidencia({ actividad: a, alCambiar }: { actividad: Actividad; alCambiar: (a: Actividad) => void }) {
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
          <Globe size={18} aria-hidden="true" />
          {a.fotoPublica ? 'Quitar de la galería pública' : 'Mostrar en la galería pública'}
        </button>
        <span className="secundario">
          {a.fotoPublica ? 'Visible en la galería mientras el huerto esté publicado.' : 'Privada: solo la ve quien gestiona el huerto.'}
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
function ClipActividad({ actividad: a, alCambiar }: { actividad: Actividad; alCambiar: (a: Actividad) => void }) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function adjuntar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const datos = new FormData(e.currentTarget)
    const r = await envio.enviar(() => api.post<{ id: number; url: string }>(`/api/actividades/${a.id}/clip`, datos),
      'Clip adjuntado a esta versión del hecho.')
    if (r) alCambiar({ ...a, clipId: r.id, clipUrl: r.url })
  }

  if (a.clipUrl) {
    return (
      <div className="clip-actividad">
        <h3><FilmStrip size={18} aria-hidden="true" /> Clip de la práctica</h3>
        <video controls preload="none" src={a.clipUrl} width={320} height={180} aria-label={`Clip de ${a.etapaEtiqueta}`}>
          Tu navegador no reproduce el clip.
        </video>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    )
  }
  return (
    <form ref={formulario} className="clip-actividad" onSubmit={adjuntar} noValidate>
      <h3><FilmStrip size={18} aria-hidden="true" /> Clip de la práctica <span className="secundario">(opcional)</span></h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <Campo etiqueta="Video" obligatorio error={envio.errorDe('clip')}
        ayuda="MP4 con video H.264, de hasta 30 segundos y 5 MiB. Se adjunta a la versión vigente.">
        {(p) => <input {...p} data-campo="clip" type="file" name="clip" accept="video/mp4"
          className="control control-archivo" />}
      </Campo>
      <BotonEnviar enviando={envio.enviando} icono={<UploadSimple size={18} aria-hidden="true" />} textoEnviando="Subiendo…">
        Adjuntar clip
      </BotonEnviar>
    </form>
  )
}

/** HU-031: controles automáticos calculados y revisión humana con motivo para no cumple y no aplica (MSG-54). */
function ChecklistSeccion({ actividad }: { actividad: Actividad }) {
  const [lista, setLista] = useState<Checklist | null>(null)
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

  async function guardar(e: FormEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.put<Checklist>(`/api/actividades/${actividad.id}/checklist`, {
      versionEsperada: actividad.version,
      resultados: Object.entries(valores).map(([codigo, x]) => ({ codigo, resultado: x.resultado, motivo: x.motivo || null })),
    }), 'Revisión del checklist guardada.')
    if (r) aplicar(r)
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} noValidate aria-labelledby="titulo-checklist">
      <h2 id="titulo-checklist" className="titulo-seccion">
        <ClipboardText size={24} aria-hidden="true" />
        Lista de chequeo
      </h2>
      <AvisoError>{error ?? envio.errorGeneral}</AvisoError>
      {!lista ? <Cargando lineas={2} /> : (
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
function Correccion({ actividad: a, alCorregir }: { actividad: Actividad; alCorregir: (a: Actividad) => void }) {
  const [abierto, setAbierto] = useState(false)
  const [motivo, setMotivo] = useState('')
  const [fecha, setFecha] = useState(a.fechaHechoLocal.slice(0, 10))
  const [hora, setHora] = useState(a.fechaHechoLocal.slice(11, 16))
  const [descripcion, setDescripcion] = useState(a.descripcion ?? '')
  const [foto, setFoto] = useState<File | null>(null)
  const clave = useRef(nuevaClave())
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function corregir(e: FormEvent) {
    e.preventDefault()
    const f = new FormData()
    f.append('motivo', motivo)
    f.append('versionBase', String(a.version))
    f.append('fechaHecho', `${fecha}T${hora}`)
    f.append('descripcion', descripcion)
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
          <PencilSimple size={20} aria-hidden="true" />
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

/** HU-017: revisiones de la más reciente a la más antigua, con actor, fecha, motivo y respaldo. */
function Historial({ actividadId, version }: { actividadId: number; version: number }) {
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
        <ClockCounterClockwise size={24} aria-hidden="true" />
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
