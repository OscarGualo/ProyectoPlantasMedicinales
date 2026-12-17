import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import {
  BookOpenTextIcon, CheckCircleIcon, FlagIcon, HandHeartIcon, MedalIcon, PlayIcon, QuestionIcon, SparkleIcon, TrophyIcon,
} from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { etiquetaCausa, useLeccionesPorVersion } from '../../api/juego'
import type { AjusteVista, MisionProgreso, ProgresoVista, Retroalimentacion } from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando, Vacio } from '../../componentes/Estado'
import { useEnvio } from '../gestion/useEnvio'
import { practicaDe } from '../../datos/practicas'
import { BotonEnviar } from '../gestion/BotonEnviar'

const fecha = (iso: string) => new Date(iso).toLocaleDateString('es-EC', { day: 'numeric', month: 'short', year: 'numeric' })

const ESTADO_CONTRIBUCION: Record<string, string> = {
  PENDIENTE: 'Esperando al líder',
  CONFIRMADA: 'Aporte confirmado',
  RECHAZADA: 'No confirmado',
  RETIRADA: 'Aporte retirado',
}

/**
 * Progreso propio de la persona participante (HU-034, HU-037, HU-064, HU-065, HU-069): misiones de la campaña en
 * el huerto de su comunidad, la pregunta de cada lección, la solicitud de atribución, su nivel con el criterio,
 * recompensas, talentos e historial. Solo muestra lo propio.
 */
export function MiProgreso() {
  const [huertoId, setHuertoId] = useState<number | null>(null)
  const [progreso, setProgreso] = useState<ProgresoVista | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(async (id: number | null) => {
    try {
      const consulta = id ? `?huertoId=${id}` : ''
      setProgreso(await api.get<ProgresoVista>(`/api/yo/progreso${consulta}`))
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [])

  useEffect(() => { void cargar(huertoId) }, [cargar, huertoId])

  if (error && !progreso) return <AvisoError>{error}</AvisoError>
  if (!progreso) return <Cargando texto="Cargando tu progreso…" lineas={4} />

  const p = progreso
  return (
    <>
      <header className="cabeza-gestion">
        <div className="fila">
          <div>
            <h1>Mis misiones</h1>
            <p>{p.campana.nombre}. Tus puntos personales no cambian el puntaje del huerto.</p>
          </div>
          {p.huertos.length > 1 && (
            <div className="selector-huerto">
              <label htmlFor="huerto-progreso">Huerto</label>
              <select id="huerto-progreso" className="control" value={p.huertoId ?? ''}
                onChange={(e) => setHuertoId(Number(e.target.value))}>
                {p.huertos.map((h) => <option key={h.id} value={h.id}>{h.nombre ?? `Huerto ${h.id}`}</option>)}
              </select>
            </div>
          )}
        </div>
      </header>

      <AvisoError>{error}</AvisoError>

      <section className="seccion nivel-personal" aria-labelledby="titulo-nivel">
        <div>
          <h2 id="titulo-nivel" className="titulo-seccion"><MedalIcon size={24} aria-hidden="true" /> Nivel</h2>
          <p className="nivel-nombre">{p.nivelEtiqueta}</p>
          <p className="secundario">{p.criterioNivel}</p>
        </div>
        <dl className="marcadores">
          <div><dt>Puntos personales</dt><dd>{p.puntos}</dd></div>
          <div><dt>Misiones acreditadas</dt><dd>{p.tiposAcreditados} de {p.misiones.length}</dd></div>
        </dl>
      </section>

      {p.huertoId === null ? (
        <Vacio titulo="Aún no perteneces a una comunidad con huerto">
          Pide tu pertenencia desde <Link to="/cuenta">tu cuenta</Link>; cuando el líder la confirme podrás iniciar misiones.
        </Vacio>
      ) : (
        <section className="seccion" aria-labelledby="titulo-misiones">
          <h2 id="titulo-misiones" className="titulo-seccion"><FlagIcon size={24} aria-hidden="true" /> Misiones</h2>
          <ol className="misiones-personales">
            {p.misiones.map((m) => (
              <TarjetaMision key={m.mision.id} m={m} huertoId={p.huertoId!} alCambiar={setProgreso}
                alResponder={() => cargar(p.huertoId)} />
            ))}
          </ol>
        </section>
      )}

      <section className="seccion" aria-labelledby="titulo-recompensas">
        <h2 id="titulo-recompensas" className="titulo-seccion"><TrophyIcon size={24} aria-hidden="true" /> Recompensas y talentos</h2>
        {p.recompensas.length === 0 && p.talentos.length === 0 ? (
          <Vacio titulo="Aún no tienes recompensas" icono={<TrophyIcon size={28} aria-hidden="true" />}>
            Llegan cuando el líder confirma tu aporte a un hito con la lección completada.
          </Vacio>
        ) : (
          <ul className="lista-gestion">
            {p.recompensas.map((r) => (
              <li key={`${r.mision}-${r.desde}`}>
                <div className="principal">
                  <strong>{r.mision} · {r.puntos} puntos</strong>
                  <span className="secundario">{r.criterio} Desde el {fecha(r.desde)}.</span>
                  {r.motivoRetiro && <span className="secundario">Retirada: {r.motivoRetiro}</span>}
                </div>
                <span className={`sello ${r.vigente ? 'sello-fria' : 'sello-neutro'}`}>{r.vigente ? 'Vigente' : 'Retirada'}</span>
              </li>
            ))}
            {p.talentos.map((t) => (
              <li key={t.codigo}>
                <div className="principal">
                  <strong><SparkleIcon size={18} aria-hidden="true" /> Talento: {t.nombre}</strong>
                  <span className="secundario">
                    {t.mision ? `${t.mision}. ` : ''}{t.criterio} Reconocido el {fecha(t.reconocidoEn)}
                    {t.retiradoEn ? `, retirado el ${fecha(t.retiradoEn)}` : ''}.
                  </span>
                </div>
                <span className={`sello ${t.vigente ? 'sello-fria' : 'sello-neutro'}`}>{t.vigente ? 'Vigente' : 'Retirado'}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      {p.historial.length > 0 && <HistorialPuntos historial={p.historial} />}
    </>
  )
}

/** Paso en curso de la misión: 1 iniciar, 2 lección y pregunta, 3 pedir confirmación. */
function pasoDe(m: MisionProgreso): 1 | 2 | 3 {
  if (!m.iniciada) return 1
  return m.actividadCompletada ? 3 : 2
}

/** Sello de la misión: acreditada, estado de la contribución o puntos que otorga. */
function SelloMision({ m }: Readonly<{ m: MisionProgreso }>) {
  if (m.acreditada) {
    return <span className="sello sello-fria"><CheckCircleIcon size={16} weight="fill" aria-hidden="true" /> Acreditada</span>
  }
  if (m.contribucion) {
    return (
      <span className={`sello ${m.contribucion === 'PENDIENTE' ? 'sello-sembrado' : 'sello-neutro'}`}>
        {ESTADO_CONTRIBUCION[m.contribucion]}
      </span>
    )
  }
  return <span className="sello sello-neutro">{m.mision.puntosPersonales} puntos personales</span>
}

function TarjetaMision({ m, huertoId, alCambiar, alResponder }: Readonly<{
  m: MisionProgreso
  huertoId: number
  alCambiar: (p: ProgresoVista) => void
  alResponder: () => void
}>) {
  const caja = useRef<HTMLLIElement>(null)
  const envio = useEnvio(caja)
  const { mision } = m
  const leccion = useLeccionesPorVersion().get(mision.leccionVersionId)

  async function iniciar() {
    const r = await envio.enviar(() => api.post<ProgresoVista>(`/api/misiones/${mision.id}/inicio`, { huertoId }),
      'Misión iniciada.')
    if (r) alCambiar(r)
  }

  async function contribuir() {
    if (m.hitoId === null) return
    const hito = m.hitoId
    const r = await envio.enviar(() => api.post<ProgresoVista>(`/api/hitos/${hito}/contribuciones`),
      'Solicitud enviada al líder.')
    if (r) alCambiar(r)
  }

  const paso = pasoDe(m)
  return (
    <li ref={caja} className="tarjeta-mision" aria-labelledby={`mision-${mision.id}`}>
      <div className="tarjeta-mision-cabeza">
        <div>
          <h3 id={`mision-${mision.id}`}>{mision.orden}. {mision.nombre}</h3>
          <p className="secundario">{mision.proposito}</p>
        </div>
        <SelloMision m={m} />
      </div>

      <ol className="pasos-mision" aria-label="Pasos de la misión">
        <li aria-current={paso === 1 ? 'step' : undefined} className={paso > 1 ? 'hecho' : undefined}>Iniciar</li>
        <li aria-current={paso === 2 ? 'step' : undefined} className={paso > 2 ? 'hecho' : undefined}>Lección y pregunta</li>
        <li aria-current={paso === 3 ? 'step' : undefined} className={m.contribucion ? 'hecho' : undefined}>Pedir confirmación</li>
      </ol>

      <p className="siguiente-paso"><strong>Siguiente paso:</strong> {m.siguientePaso}</p>
      {m.motivo && <AvisoInfo>Motivo: {m.motivo}</AvisoInfo>}
      <AvisoError>{envio.errorGeneral ?? envio.error}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>

      {!m.iniciada && (
        <button type="button" className="boton" onClick={iniciar} disabled={envio.enviando}>
          <PlayIcon size={18} aria-hidden="true" /> Iniciar misión
        </button>
      )}
      {m.iniciada && !m.actividadCompletada && (
        <>
          {leccion && (
            <Link className="boton boton-secundario boton-pequeno" to={`/aprender/${practicaDe(leccion.codigo).slug}`}>
              <BookOpenTextIcon size={18} aria-hidden="true" /> Leer la lección: {leccion.titulo}
            </Link>
          )}
          <Pregunta m={m} huertoId={huertoId} alCompletar={alResponder} />
        </>
      )}
      {m.actividadCompletada && !m.contribucion && (
        <button type="button" className="boton" onClick={contribuir} disabled={envio.enviando || m.hitoId === null}
          aria-describedby={m.hitoId !== null ? undefined : `sin-hito-${mision.id}`}>
          <HandHeartIcon size={18} aria-hidden="true" /> Pedir al líder que confirme mi aporte
        </button>
      )}
      {m.actividadCompletada && !m.contribucion && m.hitoId === null && (
        <p id={`sin-hito-${mision.id}`} className="secundario">El huerto aún no registra el respaldo de este hito.</p>
      )}
    </li>
  )
}

function Pregunta({ m, huertoId, alCompletar }: Readonly<{ m: MisionProgreso; huertoId: number; alCompletar: () => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [opcion, setOpcion] = useState<string | null>(null)
  const [resultado, setResultado] = useState<Retroalimentacion | null>(null)
  const { mision } = m

  async function responder(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<Retroalimentacion>(`/api/misiones/${mision.id}/respuesta`,
      { huertoId, opcionesElegidas: opcion === null ? [] : [opcion] }), 'Respuesta registrada.')
    if (r) {
      setResultado(r)
      if (r.correcta) alCompletar()
    }
  }

  return (
    <form ref={formulario} className="formulario pregunta-mision" onSubmit={responder} noValidate>
      <fieldset className="opciones-control" data-campo="opcionesElegidas" tabIndex={-1}>
        <legend><QuestionIcon size={18} aria-hidden="true" /> {mision.pregunta.enunciado}</legend>
        {mision.pregunta.opciones.map((texto) => (
          <label key={texto} className="casilla">
            <input type="radio" name={`pregunta-${mision.id}`} checked={opcion === texto}
              onChange={() => { setOpcion(texto); setResultado(null) }} />
            <span>{texto}</span>
          </label>
        ))}
      </fieldset>
      {envio.errorDe('opcionesElegidas') && <p className="campo-error" role="alert">Elige una opción.</p>}
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {resultado && !resultado.correcta && (
        <div className="aviso aviso-info">
          <output>
            <span className="aviso-titulo">Aún no. Puedes responder otra vez.</span>
            {resultado.explicacion}
          </output>
        </div>
      )}
      <BotonEnviar enviando={envio.enviando} textoEnviando="Revisando…">Responder</BotonEnviar>
    </form>
  )
}

export function HistorialPuntos({ historial, titulo = 'Historial de puntos' }: Readonly<{ historial: AjusteVista[]; titulo?: string }>) {
  return (
    <section className="seccion" aria-labelledby="titulo-historial-puntos">
      <details className="historial-bajas">
        <summary id="titulo-historial-puntos">{titulo} ({historial.length})</summary>
        <ul className="lista-gestion historial-puntos">
          {historial.map((a) => (
            <li key={a.id}>
              <span className={`variacion ${a.variacion >= 0 ? 'variacion-sube' : 'variacion-baja'}`}>
                {a.variacion >= 0 ? '+' : '−'}{Math.abs(a.variacion)}
              </span>
              <div className="principal">
                <strong>{etiquetaCausa(a.causaPublica) ?? 'Ajuste'} · {a.mision}</strong>
                <span className="secundario">
                  {ETIQUETA_AMBITO[a.ambito]}{a.persona ? ` de ${a.persona}` : ''}: de {a.antes} a {a.despues}
                  {a.versionRespaldo ? ` · respaldo v${a.versionRespaldo}` : ''} · {fecha(a.registradoEn)}
                  {a.actor ? ` · ${a.actor}` : ''}
                </span>
                {a.motivoPrivado && <span className="secundario">Motivo: {a.motivoPrivado}</span>}
              </div>
            </li>
          ))}
        </ul>
      </details>
    </section>
  )
}

const ETIQUETA_AMBITO: Record<AjusteVista['ambito'], string> = {
  PRIVADO_HUERTO: 'Tablero del huerto',
  PUBLICO: 'Ranking público',
  PERSONAL: 'Puntos personales',
}
