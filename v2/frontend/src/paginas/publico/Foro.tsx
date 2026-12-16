import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { ArrowBendDownRight, ChatsCircle, ClockCounterClockwise, Gavel, NotePencil, PencilSimple, Scroll, ShieldWarning } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { agruparHilos, CONTENIDO_MAXIMO, ESTADOS_APORTE, fechaForo, MOTIVO_MAXIMO, REGLA_MAXIMA, TITULO_MAXIMO, type Hilo } from '../../api/foro'
import type { AporteEnviado, AportePublico, AporteVista, DecisionForoVista, DocumentoVista, MisAportes } from '../../api/tipos'
import { tieneFacultad } from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Esqueleto, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useSesion } from '../../sesion/ContextoSesion'
import { useEnvio } from '../gestion/useEnvio'
import { BotonEnviar } from '../gestion/BotonEnviar'

const TAMANO_PAGINA = 20

/**
 * Foro comunitario (HU-070 a HU-075, HU-038). Cualquiera lee los temas y respuestas publicados con su autoría,
 * comunidad y fecha; las versiones pendientes no aparecen. Quien pertenece a una comunidad y aceptó las reglas
 * vigentes propone temas y respuestas, que revisa el líder de su comunidad; consulta además el estado de sus
 * aportes. Quien tiene la facultad de moderación retira lo publicado con la regla aplicada y su motivo.
 */
export function Foro() {
  const { sesion } = useSesion()
  const [aportes, setAportes] = useState<AportePublico[] | null>(null)
  const [pagina, setPagina] = useState(0)
  const [hayMas, setHayMas] = useState(false)
  const [cargandoMas, setCargandoMas] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [reglas, setReglas] = useState<DocumentoVista | null>(null)
  const [mios, setMios] = useState<MisAportes | null>(null)
  const moderador = sesion.autenticado && tieneFacultad(sesion, 'MODERACION')

  const cargarPagina = useCallback(async (numero: number) => {
    const datos = await api.get<AportePublico[]>(`/api/publico/foro?numero=${numero}&tamano=${TAMANO_PAGINA}`)
    setHayMas(datos.filter((a) => a.temaId === null).length === TAMANO_PAGINA)
    return datos
  }, [])

  const recargarPublico = useCallback(async () => {
    try {
      const primera = await cargarPagina(0)
      setAportes(primera)
      setPagina(0)
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [cargarPagina])

  const recargarMios = useCallback(async () => {
    if (!sesion.autenticado) return
    try {
      setMios(await api.get<MisAportes>('/api/yo/aportes'))
    } catch {
      setMios(null)
    }
  }, [sesion.autenticado])

  useEffect(() => {
    void recargarPublico()
    api.get<DocumentoVista[]>('/api/documentos/vigentes')
      .then((ds) => setReglas(ds.find((d) => d.tipo === 'REGLAS_FORO') ?? null))
      .catch(() => setReglas(null))
  }, [recargarPublico])

  useEffect(() => {
    void recargarMios()
  }, [recargarMios])

  async function verAnteriores() {
    setCargandoMas(true)
    try {
      const siguiente = await cargarPagina(pagina + 1)
      setAportes((a) => [...(a ?? []), ...siguiente])
      setPagina(pagina + 1)
    } catch (e) {
      setError(mensajeDe(e))
    } finally {
      setCargandoMas(false)
    }
  }

  const habilitado = Boolean(mios && mios.comunidades.length > 0 && mios.reglasAceptadas)
  const hilos = aportes ? agruparHilos(aportes) : null

  return (
    <>
      <header className="bolsa bolsa-compacta">
        <h1>Foro de las comunidades</h1>
        <p className="bajada">
          Experiencias de cultivo contadas por las comunidades. Cada aporte se publica después de que lo revisa el
          líder de la comunidad de quien lo escribe.
        </p>
      </header>

      <Reglas reglas={mios?.reglas ?? reglas} aceptadas={mios?.reglasAceptadas ?? null} alAceptar={recargarMios} />

      <div className="foro-layout">
        <aside className="foro-participacion" aria-label="Participación en el foro">
          {sesion.autenticado && mios && (
            mios.comunidades.length === 0 ? (
              <AvisoInfo>
                Para escribir en el foro necesitas pertenecer a una comunidad. Solicítalo desde{' '}
                <Link to="/cuenta">tu cuenta</Link>.
              </AvisoInfo>
            ) : habilitado ? (
              <NuevoTema comunidades={mios.comunidades} alEnviar={recargarMios} />
            ) : null
          )}

          {!sesion.autenticado && (
            <p className="secundario">
              <Link to="/ingresar">Ingresa</Link> para proponer un tema o responder.
            </p>
          )}
        </aside>

        <section className="foro-temas" aria-label="Temas del foro">
          <section className="seccion" aria-labelledby="titulo-hilos">
            <h2 id="titulo-hilos" className="titulo-seccion"><ChatsCircle size={24} aria-hidden="true" /> Temas publicados</h2>
            <AvisoError>{error}</AvisoError>
            {!hilos && !error && (
              <div className="hilos" aria-hidden="true">
                {[0, 1, 2].map((i) => <Esqueleto key={i} alto={96} />)}
              </div>
            )}
            {hilos && hilos.length === 0 && (
              <Vacio titulo="Aún no hay temas publicados" icono={<ChatsCircle size={28} aria-hidden="true" />}>
                Cuando el líder de una comunidad apruebe el primer tema, aparecerá aquí.
              </Vacio>
            )}
            {hilos && hilos.length > 0 && (
              <ol className="hilos">
                {hilos.map((h) => (
                  <HiloForo key={h.tema.id} hilo={h} comunidades={habilitado ? mios!.comunidades : []}
                    moderador={moderador} alResponder={recargarMios} alRetirar={recargarPublico} />
                ))}
              </ol>
            )}
            {hayMas && (
              <button type="button" className="boton boton-secundario" onClick={verAnteriores} disabled={cargandoMas}
                aria-busy={cargandoMas}>
                <ClockCounterClockwise size={18} aria-hidden="true" />
                {cargandoMas ? 'Cargando…' : 'Ver temas anteriores'}
              </button>
            )}
          </section>
        </section>

        <aside className="foro-lateral" aria-label="Información y seguimiento">
          {sesion.autenticado && mios && (mios.aportes.length > 0 || habilitado) && (
            <MisAportesSeccion aportes={mios.aportes} habilitado={habilitado}
              alEditar={async () => { await recargarMios(); await recargarPublico() }} />
          )}

        </aside>
      </div>
    </>
  )
}

/** RF-081 y HU-070 CA-02: texto vigente de las reglas y quién revisa y quién modera. */
function Reglas({ reglas, aceptadas, alAceptar }: {
  reglas: DocumentoVista | null
  aceptadas: boolean | null
  alAceptar: () => Promise<void>
}) {
  const { refrescar } = useSesion()
  const envio = useEnvio()
  async function aceptar() {
    if (!reglas) return
    const r = await envio.enviar(() => api.post('/api/cuentas/yo/aceptaciones', { documentoVersionId: reglas.id }),
      'Aceptaste las reglas del foro. Ya puedes escribir.')
    if (r !== null) {
      await refrescar()
      await alAceptar()
    }
  }
  return (
    <section className="reglas-foro" aria-labelledby="titulo-reglas">
      <details className="documento" open={aceptadas === false}>
        <summary>
          <Scroll size={20} aria-hidden="true" />
          <span id="titulo-reglas">Reglas de participación</span>
          {reglas && <span className="version-reglas">versión {reglas.version}</span>}
        </summary>
        {reglas ? <p className="documento-texto">{reglas.contenido}</p> : <Esqueleto alto={48} />}
        <p className="secundario">
          El líder de la comunidad de quien escribe aprueba o pide cambios a cada aporte. Una persona con la facultad
          de moderación del foro, asignada para su ámbito, puede retirar lo publicado indicando la regla y el motivo.
        </p>
      </details>
      {aceptadas === false && reglas && (
        <div className="acciones-fila">
          <AvisoInfo>Para escribir en el foro, acepta la versión vigente de las reglas.</AvisoInfo>
          <button type="button" className="boton" onClick={aceptar} disabled={envio.enviando} aria-busy={envio.enviando}>
            Acepto las reglas del foro
          </button>
        </div>
      )}
      <AvisoError>{envio.error}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
    </section>
  )
}

function SelectorComunidad({ comunidades, valor, alCambiar, error }: {
  comunidades: { id: number; nombre: string | null }[]
  valor: string
  alCambiar: (v: string) => void
  error: string | null
}) {
  if (comunidades.length <= 1) return null
  return (
    <Campo etiqueta="Escribes como integrante de" obligatorio error={error}
      ayuda="El líder de esta comunidad revisará tu aporte.">
      {(p) => (
        <select {...p} data-campo="comunidadId" className="control" value={valor} onChange={(e) => alCambiar(e.target.value)}>
          {comunidades.map((c) => <option key={c.id} value={c.id}>{c.nombre ?? `Comunidad ${c.id}`}</option>)}
        </select>
      )}
    </Campo>
  )
}

/** HU-038: tema nuevo, pendiente del líder de la comunidad elegida (MSG-40). */
function NuevoTema({ comunidades, alEnviar }: { comunidades: { id: number; nombre: string | null }[]; alEnviar: () => Promise<void> }) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [abierto, setAbierto] = useState(false)
  const [comunidad, setComunidad] = useState(String(comunidades[0].id))
  const [titulo, setTitulo] = useState('')
  const [contenido, setContenido] = useState('')

  async function enviar(e: FormEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<AporteEnviado>('/api/foro/temas',
      { comunidadId: Number(comunidad), titulo, contenido }), '')
    if (r) {
      envio.mostrarExito(r.mensaje)
      setTitulo('')
      setContenido('')
      await alEnviar()
    }
  }

  return (
    <section className={`seccion foro-nuevo-tema ${abierto ? "abierto" : "colapsado"}`} aria-label="Proponer un tema">
      {!abierto ? (
        <div className="foro-abrir-tema-fila">
          <button
            type="button"
            className="boton foro-abrir-tema"
            aria-expanded={false}
            onClick={() => setAbierto(true)}
          >
            <NotePencil size={20} aria-hidden="true" />
            Proponer un tema
          </button>
          <p>¿Tienes una experiencia de cultivo? Compártela con la comunidad.</p>
        </div>
      ) : (
        <>
          <h2 id="titulo-nuevo-tema" className="titulo-seccion">
            <NotePencil size={24} aria-hidden="true" /> Proponer un tema
          </h2>
          <form ref={formulario} className="formulario" onSubmit={enviar} noValidate>
            <AvisoError>{envio.errorGeneral}</AvisoError>
            <SelectorComunidad comunidades={comunidades} valor={comunidad} alCambiar={setComunidad} error={envio.errorDe('comunidadId')} />
            <Campo etiqueta="Título" obligatorio error={envio.errorDe('titulo')}>
              {(p) => <input {...p} data-campo="titulo" className="control" maxLength={TITULO_MAXIMO} value={titulo}
                onChange={(e) => setTitulo(e.target.value)} />}
            </Campo>
            <Campo etiqueta="Tu experiencia" obligatorio error={envio.errorDe('contenido')}
              ayuda="Cuenta lo que hicieron y cómo resultó. Una indicación medicinal necesita una fuente institucional autorizada.">
              {(p) => <textarea {...p} data-campo="contenido" className="control" rows={5} maxLength={CONTENIDO_MAXIMO}
                value={contenido} onChange={(e) => setContenido(e.target.value)} />}
            </Campo>
            <div className="acciones-fila">
              <BotonEnviar enviando={envio.enviando} textoEnviando="Enviando…" icono={<NotePencil size={18} aria-hidden="true" />}>
                Enviar a revisión
              </BotonEnviar>
              <button
                type="button"
                className="boton boton-secundario"
                onClick={() => {
                  setTitulo('')
                  setContenido('')
                  setAbierto(false)
                }}
              >
                Cancelar
              </button>
              <AvisoExito>{envio.exito}</AvisoExito>
            </div>
          </form>
        </>
      )}
    </section>
  )
}
function Autoria({ aporte }: { aporte: AportePublico }) {
  return (
    <p className="autoria-aporte">
      <strong>{aporte.autor}</strong> · {aporte.comunidad} · <time dateTime={aporte.publicadoEn}>{fechaForo(aporte.publicadoEn)}</time>
    </p>
  )
}

function HiloForo({ hilo, comunidades, moderador, alResponder, alRetirar }: {
  hilo: Hilo
  comunidades: { id: number; nombre: string | null }[]
  moderador: boolean
  alResponder: () => Promise<void>
  alRetirar: () => Promise<void>
}) {
  const { tema, respuestas } = hilo
  const [respuestasAbiertas, setRespuestasAbiertas] = useState(false)
  return (
    <li className="hilo">
      <article aria-labelledby={`tema-${tema.id}`}>
        <h3 id={`tema-${tema.id}`}>{tema.tema}</h3>
        <Autoria aporte={tema} />
        <p className="texto-aporte">{tema.texto}</p>
        {moderador && <Retiro aporteId={tema.id} esTema alRetirar={alRetirar} />}
      </article>
      {respuestas.length > 0 && (
        <>
          <button
            type="button"
            className="boton boton-secundario boton-pequeno boton-ver-respuestas"
            aria-expanded={respuestasAbiertas}
            aria-controls={`respuestas-${tema.id}`}
            onClick={() => setRespuestasAbiertas((abiertas) => !abiertas)}
          >
            {respuestasAbiertas
              ? 'Ocultar respuestas'
              : `Ver ${respuestas.length} ${respuestas.length === 1 ? 'respuesta' : 'respuestas'}`}
          </button>
          {respuestasAbiertas && (
            <ol id={`respuestas-${tema.id}`} className="respuestas" aria-label={`Respuestas a «${tema.tema}»`}>
              {respuestas.map((r) => (
                <li key={r.id} className="respuesta">
                  <ArrowBendDownRight size={18} aria-hidden="true" className="respuesta-marca" />
                  <div>
                    <Autoria aporte={r} />
                    <p className="texto-aporte">{r.texto}</p>
                    {moderador && <Retiro aporteId={r.id} esTema={false} alRetirar={alRetirar} />}
                  </div>
                </li>
              ))}
            </ol>
          )}
        </>
      )}
      {comunidades.length > 0 && <Responder temaId={tema.id} comunidades={comunidades} alEnviar={alResponder} />}
    </li>
  )
}

/** HU-071: respuesta pendiente del líder de la comunidad de quien responde. */
function Responder({ temaId, comunidades, alEnviar }: {
  temaId: number
  comunidades: { id: number; nombre: string | null }[]
  alEnviar: () => Promise<void>
}) {
  const [abierto, setAbierto] = useState(false)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [comunidad, setComunidad] = useState(String(comunidades[0].id))
  const [contenido, setContenido] = useState('')

  async function enviar(e: FormEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<AporteEnviado>(`/api/foro/temas/${temaId}/respuestas`,
      { comunidadId: Number(comunidad), contenido }), '')
    if (r) {
      envio.mostrarExito(r.mensaje)
      setContenido('')
      setAbierto(false)
      await alEnviar()
    }
  }

  if (!abierto) {
    return (
      <div className="acciones-fila">
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setAbierto(true)}>
          <ArrowBendDownRight size={18} aria-hidden="true" /> Responder
        </button>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    )
  }
  return (
    <form ref={formulario} className="formulario responder" onSubmit={enviar} noValidate>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <SelectorComunidad comunidades={comunidades} valor={comunidad} alCambiar={setComunidad} error={envio.errorDe('comunidadId')} />
      <Campo etiqueta="Tu respuesta" obligatorio error={envio.errorDe('contenido')}>
        {(p) => <textarea {...p} data-campo="contenido" className="control" rows={3} maxLength={CONTENIDO_MAXIMO}
          value={contenido} onChange={(e) => setContenido(e.target.value)} autoFocus />}
      </Campo>
      <div className="acciones-fila">
        <BotonEnviar enviando={envio.enviando} textoEnviando="Enviando…">Enviar a revisión</BotonEnviar>
        <button type="button" className="boton boton-secundario" onClick={() => setAbierto(false)}>Cancelar</button>
      </div>
    </form>
  )
}

/** HU-075: retiro del moderador con la regla aplicada y su motivo; se confirma porque saca el hilo del foro. */
function Retiro({ aporteId, esTema, alRetirar }: { aporteId: number; esTema: boolean; alRetirar: () => Promise<void> }) {
  const [abierto, setAbierto] = useState(false)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [regla, setRegla] = useState('')
  const [motivo, setMotivo] = useState('')

  async function retirar(e: FormEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<DecisionForoVista>(`/api/foro/aportes/${aporteId}/retiro`,
      { reglaAplicada: regla, motivo }), 'Aporte retirado del foro público.')
    if (r) await alRetirar()
  }

  if (!abierto) {
    return (
      <button type="button" className="boton boton-tenue boton-pequeno boton-retiro" onClick={() => setAbierto(true)}>
        <ShieldWarning size={18} aria-hidden="true" /> Retirar {esTema ? 'tema' : 'respuesta'}
      </button>
    )
  }
  return (
    <form ref={formulario} className="formulario retiro-foro" onSubmit={retirar} noValidate>
      <p className="secundario">
        {esTema ? 'El tema y todas sus respuestas saldrán del foro público.' : 'La respuesta saldrá del foro público.'}{' '}
        Quien la escribió verá la regla y el motivo.
      </p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <Campo etiqueta="Regla aplicada" obligatorio error={envio.errorDe('reglaAplicada')}
        ayuda="Por ejemplo, «Indicación medicinal sin fuente autorizada».">
        {(p) => <input {...p} data-campo="reglaAplicada" className="control" maxLength={REGLA_MAXIMA} value={regla}
          onChange={(e) => setRegla(e.target.value)} autoFocus />}
      </Campo>
      <Campo etiqueta="Motivo" obligatorio error={envio.errorDe('motivo')}>
        {(p) => <textarea {...p} data-campo="motivo" className="control" rows={2} maxLength={MOTIVO_MAXIMO} value={motivo}
          onChange={(e) => setMotivo(e.target.value)} />}
      </Campo>
      <div className="acciones-fila">
        <button type="submit" className="boton boton-peligro" disabled={envio.enviando} aria-busy={envio.enviando}>
          <Gavel size={18} aria-hidden="true" /> {envio.enviando ? 'Retirando…' : 'Confirmar retiro'}
        </button>
        <button type="button" className="boton boton-secundario" onClick={() => setAbierto(false)}>Cancelar</button>
      </div>
    </form>
  )
}

/** HU-072 y HU-074: estado de cada versión de mis aportes, con el motivo de un rechazo o retiro, y su edición. */
function MisAportesSeccion({ aportes, habilitado, alEditar }: {
  aportes: AporteVista[]
  habilitado: boolean
  alEditar: () => Promise<void>
}) {
  return (
    <section className="seccion" aria-labelledby="titulo-mis-aportes">
      <h2 id="titulo-mis-aportes" className="titulo-seccion"><PencilSimple size={24} aria-hidden="true" /> Mis aportes</h2>
      {aportes.length === 0 ? (
        <Vacio titulo="Aún no has enviado aportes" icono={<NotePencil size={28} aria-hidden="true" />}>
          Propón un tema o responde uno publicado; aquí verás si ya se publicó o si requiere cambios.
        </Vacio>
      ) : (
        <ul className="lista-gestion mis-aportes">
          {aportes.map((a) => <MiAporte key={a.id} aporte={a} habilitado={habilitado} alEditar={alEditar} />)}
        </ul>
      )}
    </section>
  )
}

function MiAporte({ aporte: a, habilitado, alEditar }: { aporte: AporteVista; habilitado: boolean; alEditar: () => Promise<void> }) {
  const ultima = a.versiones[a.versiones.length - 1]
  const esRespuesta = a.temaId !== null
  const [editando, setEditando] = useState(false)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [titulo, setTitulo] = useState(ultima.titulo ?? '')
  const [contenido, setContenido] = useState(ultima.contenido)

  async function editar(e: FormEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.put<AporteEnviado>(`/api/foro/aportes/${a.id}`,
      { titulo: esRespuesta ? null : titulo, contenido, versionEsperada: ultima.numero }), '')
    if (r) {
      envio.mostrarExito(r.mensaje)
      setEditando(false)
      await alEditar()
    }
  }

  return (
    <li className="mi-aporte">
      <div className="fila-labor-cabecera">
        <span className="secundario">{esRespuesta ? `Respuesta a «${a.tema ?? 'tema'}»` : 'Tema'} · {a.comunidad}</span>
        <span className={`sello sello-aporte-${ultima.estado.toLowerCase()}`}>{ESTADOS_APORTE[ultima.estado]}</span>
      </div>
      <strong>{esRespuesta ? ultima.contenido.slice(0, 120) : ultima.titulo}</strong>
      {ultima.estado === 'RECHAZADA' && ultima.mensaje && <AvisoInfo>{ultima.mensaje}</AvisoInfo>}
      {ultima.estado === 'RETIRADA' && (
        <AvisoInfo>Retirado del foro por moderación: {ultima.motivo}.</AvisoInfo>
      )}
      {ultima.estado === 'PENDIENTE' && !envio.exito && <p className="secundario">{ultima.mensaje}</p>}
      {esRespuesta && !a.visible && a.retiradoEn === null && a.versionPublicada !== null && (
        <p className="secundario">El tema de esta respuesta fue retirado; ya no se muestra en el foro.</p>
      )}
      {a.versionPublicada !== null && a.visible && ultima.numero !== a.versionPublicada && (
        <p className="secundario">Mientras se revisa tu edición, el foro muestra la versión {a.versionPublicada}.</p>
      )}

      {a.versiones.length > 1 && (
        <details className="historial-aporte">
          <summary>Historial de versiones ({a.versiones.length})</summary>
          <ol>
            {a.versiones.map((v) => (
              <li key={v.id}>
                <span className={`sello sello-aporte-${v.estado.toLowerCase()}`}>{ESTADOS_APORTE[v.estado]}</span>{' '}
                Versión {v.numero} · enviada el {fechaForo(v.enviadaEn)}
                {v.motivo && <> · motivo: {v.motivo}</>}
              </li>
            ))}
          </ol>
        </details>
      )}

      {editando ? (
        <form ref={formulario} className="formulario" onSubmit={editar} noValidate>
          <AvisoError>{envio.errorGeneral}</AvisoError>
          {!esRespuesta && (
            <Campo etiqueta="Título" obligatorio error={envio.errorDe('titulo')}>
              {(p) => <input {...p} data-campo="titulo" className="control" maxLength={TITULO_MAXIMO} value={titulo}
                onChange={(e) => setTitulo(e.target.value)} />}
            </Campo>
          )}
          <Campo etiqueta="Contenido" obligatorio error={envio.errorDe('contenido')}
            ayuda={a.versionPublicada !== null ? 'La versión publicada sigue visible hasta que el líder revise esta edición.' : undefined}>
            {(p) => <textarea {...p} data-campo="contenido" className="control" rows={4} maxLength={CONTENIDO_MAXIMO}
              value={contenido} onChange={(e) => setContenido(e.target.value)} />}
          </Campo>
          <div className="acciones-fila">
            <BotonEnviar enviando={envio.enviando} textoEnviando="Enviando…">Enviar edición a revisión</BotonEnviar>
            <button type="button" className="boton boton-secundario" onClick={() => setEditando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <div className="acciones-fila">
          {a.editable && habilitado && (
            <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setEditando(true)}>
              <PencilSimple size={18} aria-hidden="true" /> {ultima.estado === 'RECHAZADA' ? 'Corregir' : 'Editar'}
            </button>
          )}
          <AvisoExito>{envio.exito}</AvisoExito>
        </div>
      )}
    </li>
  )
}
