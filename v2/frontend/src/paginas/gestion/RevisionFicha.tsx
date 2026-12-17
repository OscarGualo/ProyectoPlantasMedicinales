import { useCallback, useEffect, useRef, useState, type ChangeEvent, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { ArrowRightIcon, GlobeIcon, PaperPlaneTiltIcon, SealCheckIcon, TrashIcon, UploadSimpleIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { nuevaClave } from '../../api/clave'
import type { EnvioHistorial, ExpedienteEnviado, HuertoGestion } from '../../api/tipos'
import { AvisoError, AvisoExito } from '../../componentes/Estado'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'
import { ESTADOS_FICHA } from './ficha'
import { ETIQUETA_EXPEDIENTE, fechaHora as fecha } from '../institucional/etiquetas'

interface Respaldo {
  fotoId: number
  finalidad: string
  vistaPrevia: string
  archivo: string
}

/** Estado de la revisión vigente frente al MSP, envío con respaldos, publicación e historial (RV2-03). */
export function RevisionFicha({ huerto, alCambiar }: Readonly<{ huerto: HuertoGestion; alCambiar: (h: HuertoGestion) => void }>) {
  const [historial, setHistorial] = useState<EnvioHistorial[] | null>(null)
  const [errorHistorial, setErrorHistorial] = useState<string | null>(null)

  const cargarHistorial = useCallback(() => {
    api.get<EnvioHistorial[]>(`/api/huertos/${huerto.id}/expedientes`)
      .then(setHistorial)
      .catch((e) => setErrorHistorial(mensajeDe(e)))
  }, [huerto.id])
  useEffect(cargarHistorial, [cargarHistorial, huerto.revision, huerto.estado])

  const puedeEnviar = huerto.estado === 'BORRADOR' || huerto.estado === 'OBSERVADO' || huerto.estado === 'REVOCADO'

  return (
    <section className="seccion revision-ficha" aria-labelledby="titulo-revision">
      <div className="cabecera-seccion">
        <h2 id="titulo-revision" className="titulo-seccion">
          <SealCheckIcon size={24} aria-hidden="true" />
          Revisión del MSP y publicación
        </h2>
        <span className={`sello sello-ficha-${huerto.estado.toLowerCase()}`} data-testid="estado-ficha">
          {ESTADOS_FICHA[huerto.estado]} · revisión {huerto.revision}
        </span>
      </div>

      {huerto.observacion && (
        <section className="aviso aviso-info observacion-msp" aria-labelledby="titulo-observacion-msp">
          <p className="aviso-titulo" id="titulo-observacion-msp">Observación del MSP</p>
          <p>{huerto.observacion}</p>
          <p className="secundario">Corrige la ficha más abajo y vuelve a enviarla: el nuevo envío queda unido a esta observación.</p>
        </section>
      )}

      <Explicacion huerto={huerto} />

      {puedeEnviar && <EnvioRevision huerto={huerto} alEnviar={(h) => { alCambiar(h); cargarHistorial() }} />}
      {huerto.estado === 'VALIDADO' && <Publicar huerto={huerto} alPublicar={alCambiar} />}

      <AvisoError>{errorHistorial}</AvisoError>
      {historial && historial.length > 0 && (
        <details className="historial-envios">
          <summary>Envíos al MSP ({historial.length})</summary>
          <ol className="lista-envios">
            {historial.map((e) => (
              <li key={e.expedienteId}>
                <div className="envio-cabeza">
                  <strong>Revisión {e.revision}</strong>
                  <span className="secundario">
                    Envío {e.numeroEnvio} · {fecha(e.enviadoEn)}
                    {e.subsanaExpedienteId ? ' · subsana una observación' : ''}
                  </span>
                  <span className={`sello sello-expediente-${e.estado.toLowerCase()}`}>{ETIQUETA_EXPEDIENTE[e.estado]}</span>
                </div>
                {e.decisiones.filter((d) => d.motivo).map((d) => (
                  <p key={d.id} className="envio-motivo">
                    <span className="secundario">{ETIQUETA_EXPEDIENTE[d.resultado]} el {fecha(d.decididaEn)}:</span> {d.motivo}
                  </p>
                ))}
              </li>
            ))}
          </ol>
        </details>
      )}
    </section>
  )
}

function Explicacion({ huerto }: Readonly<{ huerto: HuertoGestion }>) {
  switch (huerto.estado) {
    case 'BORRADOR':
      return (
        <p className="secundario">
          Esta revisión todavía no se ha enviado. Para aparecer en el mapa, el MSP debe validarla y luego tú confirmas
          la publicación. Necesita nombre, provincia, parroquia, coordenadas y al menos un respaldo fotográfico.
        </p>
      )
    case 'EN_REVISION':
      return (
        <p className="secundario">
          El MSP está revisando la revisión {huerto.revision}. Puedes seguir gestionando tu huerto; si cambias la ficha,
          este envío queda superado y tendrás que enviar la nueva revisión.
        </p>
      )
    case 'OBSERVADO':
      return null
    case 'VALIDADO':
      return (
        <p className="secundario">
          El MSP validó la revisión {huerto.revision}. Confirma la publicación para que el huerto aparezca en el mapa,
          su etiqueta y su recorrido 3D.
        </p>
      )
    case 'PUBLICADO':
      return (
        <p className="con-icono">
          <GlobeIcon size={20} aria-hidden="true" />
          <span>
            Tu huerto está publicado con la revisión {huerto.revision}.{' '}
            <Link to={`/huertos/${huerto.id}`}>Ver la etiqueta pública</Link>. Si cambias un dato de la ficha, saldrá
            del mapa hasta una nueva validación.
          </span>
        </p>
      )
    case 'REVOCADO':
      return (
        <p className="secundario">
          El MSP revocó la validación de esta revisión y el huerto ya no es público. Revisa el motivo en los envíos,
          corrige lo necesario y envía la ficha de nuevo. Conservas la gestión del huerto.
        </p>
      )
  }
}

function EnvioRevision({ huerto, alEnviar }: Readonly<{ huerto: HuertoGestion; alEnviar: (h: HuertoGestion) => void }>) {
  const [respaldos, setRespaldos] = useState<Respaldo[]>([])
  const [cargando, setCargando] = useState(false)
  const [errorCarga, setErrorCarga] = useState<string | null>(null)
  // Una clave por intención de envío: un reintento tras una respuesta incierta no duplica el expediente (RV2-09).
  const clave = useRef(nuevaClave())
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  // Las vistas previas locales se liberan al salir; cada respaldo quitado libera la suya.
  const vistas = useRef<string[]>([])
  useEffect(() => () => vistas.current.forEach((u) => URL.revokeObjectURL(u)), [])

  function quitar(r: Respaldo) {
    URL.revokeObjectURL(r.vistaPrevia)
    setRespaldos((lista) => lista.filter((y) => y.fotoId !== r.fotoId))
  }

  async function agregar(e: ChangeEvent<HTMLInputElement>) {
    const archivo = e.target.files?.[0]
    e.target.value = ''
    if (!archivo) return
    setCargando(true)
    setErrorCarga(null)
    try {
      const datos = new FormData()
      datos.append('foto', archivo)
      const r = await api.post<{ fotoId: number }>(`/api/huertos/${huerto.id}/respaldos`, datos)
      const vistaPrevia = URL.createObjectURL(archivo)
      vistas.current.push(vistaPrevia)
      setRespaldos((lista) => [...lista, {
        fotoId: r.fotoId,
        finalidad: lista.length === 0 ? 'Acta de la comunidad' : 'Fotografía del huerto',
        vistaPrevia,
        archivo: archivo.name,
      }])
    } catch (err) {
      setErrorCarga(mensajeDe(err))
    } finally {
      setCargando(false)
    }
  }

  async function enviar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(async () => {
      await api.post<ExpedienteEnviado>(`/api/huertos/${huerto.id}/expedientes`, {
        revisionEsperada: huerto.revision,
        claveOperacion: clave.current,
        subsanaExpedienteId: huerto.expedienteObservadoId,
        fotos: respaldos.map((x) => ({ fotoId: x.fotoId, finalidad: x.finalidad })),
      })
      return api.get<HuertoGestion>(`/api/huertos/${huerto.id}`)
    }, `Revisión ${huerto.revision} enviada al MSP.`)
    if (r) {
      clave.current = nuevaClave()
      setRespaldos([])
      alEnviar(r)
    }
  }

  const errorFicha = envio.errorDe('nombre', 'provincia', 'parroquia')

  return (
    <form ref={formulario} className="formulario envio-revision" onSubmit={enviar} noValidate aria-labelledby="titulo-envio">
      <h3 id="titulo-envio">Enviar la revisión {huerto.revision} al MSP</h3>
      <AvisoError>{envio.errorGeneral ?? (errorFicha && `${errorFicha} Complétalo en la ficha y guarda antes de enviar.`)}</AvisoError>
      <div className="campo">
        <span className="campo-etiqueta" id="etiqueta-respaldos">
          Respaldos fotográficos<span className="obligatorio" aria-hidden="true">*</span>
        </span>
        <p className="campo-ayuda" id="ayuda-respaldos">
          Fotografía del acta de la comunidad o del huerto, en JPEG o PNG de hasta 5 MB. Solo el MSP de tu territorio los
          verá.
        </p>
        {respaldos.length > 0 && (
          <ul className="lista-respaldos" aria-labelledby="etiqueta-respaldos">
            {respaldos.map((x, i) => (
              <li key={x.fotoId}>
                <img src={x.vistaPrevia} alt={`Respaldo ${i + 1}: ${x.archivo}`} width={64} height={64} />
                <label className="respaldo-finalidad">
                  <span className="solo-lectores">Qué respalda la foto {i + 1}</span>
                  <input
                    className="control"
                    value={x.finalidad}
                    maxLength={80}
                    onChange={(e) => setRespaldos(respaldos.map((y) => (y.fotoId === x.fotoId ? { ...y, finalidad: e.target.value } : y)))}
                  />
                </label>
                <button
                  type="button"
                  className="boton boton-tenue boton-pequeno"
                  onClick={() => quitar(x)}
                  aria-label={`Quitar el respaldo ${i + 1}`}
                >
                  <TrashIcon size={18} aria-hidden="true" />
                </button>
              </li>
            ))}
          </ul>
        )}
        <label className="respaldo-carga">
          <span className="con-icono">
            <UploadSimpleIcon size={18} aria-hidden="true" />
            {cargando && 'Cargando la foto…'}
            {!cargando && (respaldos.length === 0 ? 'Agregar respaldo' : 'Agregar otro respaldo')}
          </span>
          <input
            type="file"
            accept="image/jpeg,image/png"
            onChange={agregar}
            disabled={cargando}
            data-campo="fotos"
            aria-describedby="ayuda-respaldos"
            aria-invalid={Boolean(errorCarga || envio.errorDe('fotos'))}
            className="control control-archivo"
          />
        </label>
        {(errorCarga || envio.errorDe('fotos')) && (
          <p className="campo-error" role="alert">{errorCarga ?? envio.errorDe('fotos')}</p>
        )}
      </div>
      <AvisoExito>{envio.exito}</AvisoExito>
      <div>
        <BotonEnviar enviando={envio.enviando} textoEnviando="Enviando…" icono={<PaperPlaneTiltIcon size={20} aria-hidden="true" />}>
          {huerto.expedienteObservadoId ? 'Reenviar con la corrección' : 'Enviar a revisión'}
        </BotonEnviar>
      </div>
    </form>
  )
}

function Publicar({ huerto, alPublicar }: Readonly<{ huerto: HuertoGestion; alPublicar: (h: HuertoGestion) => void }>) {
  const envio = useEnvio()

  async function publicar() {
    const r = await envio.enviar(
      () => api.post<HuertoGestion>(`/api/huertos/${huerto.id}/publicacion`, { revisionEsperada: huerto.revision }),
      'El huerto ya aparece en el mapa público.',
    )
    if (r) alPublicar(r)
  }

  return (
    <div className="acciones-fila">
      <AvisoError>{envio.error}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      <button type="button" className="boton" onClick={publicar} disabled={envio.enviando} aria-busy={envio.enviando}>
        <GlobeIcon size={20} aria-hidden="true" />
        Publicar en el mapa
        <ArrowRightIcon size={18} aria-hidden="true" />
      </button>
    </div>
  )
}
