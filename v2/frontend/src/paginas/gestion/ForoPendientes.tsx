import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { CheckIcon, ChatsCircleIcon, TrayIcon, XIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { fechaForo, MOTIVO_MAXIMO } from '../../api/foro'
import type { DecisionForoVista, PendienteForo } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { useEnvio } from './useEnvio'

/**
 * Bandeja del líder (HU-039, HU-073): versiones pendientes de los aportes escritos por integrantes de las
 * comunidades que lidera, la más antigua primero. Aprobar publica esa versión; pedir cambios exige un motivo que
 * verá su autor (MSG-46) y la versión sigue privada. Si es una edición, muestra lo que hoy está publicado.
 */
export function ForoPendientes() {
  const [pendientes, setPendientes] = useState<PendienteForo[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)

  const cargar = useCallback(async () => {
    try {
      setPendientes(await api.get<PendienteForo[]>('/api/foro/pendientes'))
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [])

  useEffect(() => {
    void cargar()
  }, [cargar])

  async function decidido(mensaje: string) {
    setAviso(mensaje)
    await cargar()
  }

  return (
    <section className="seccion" aria-labelledby="titulo-bandeja-foro">
      <h2 id="titulo-bandeja-foro" className="titulo-seccion"><TrayIcon size={24} aria-hidden="true" /> Aportes por revisar</h2>
      <p className="tipo-moderacion">
        <strong>Revisión previa</strong> · nada se publica sin tu aprobación.
        {pendientes && <> <span className="cifra">{pendientes.length}</span> {pendientes.length === 1 ? 'aporte espera' : 'aportes esperan'} tu decisión.</>}
      </p>
      <p className="secundario">
        Revisas lo que escriben las personas de tu comunidad, también cuando responden temas de otras comunidades.
        Una indicación medicinal sin fuente institucional autorizada no se publica. Ver el{' '}
        <Link to="/foro">foro público</Link>.
      </p>
      <AvisoError>{error}</AvisoError>
      <AvisoExito>{aviso}</AvisoExito>
      {pendientes === null && !error && <Cargando texto="Cargando la bandeja…" />}
      {pendientes?.length === 0 && (
        <Vacio titulo="No hay aportes por revisar" icono={<ChatsCircleIcon size={28} aria-hidden="true" />}>
          Cuando alguien de tu comunidad envíe un tema, una respuesta o una edición, aparecerá aquí.
        </Vacio>
      )}
      {pendientes && pendientes.length > 0 && (
        <ul className="lista-gestion bandeja-foro">
          {pendientes.map((p) => <Pendiente key={p.versionId} pendiente={p} alDecidir={decidido} />)}
        </ul>
      )}
    </section>
  )
}

function Pendiente({ pendiente: p, alDecidir }: Readonly<{ pendiente: PendienteForo; alDecidir: (m: string) => Promise<void> }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [rechazando, setRechazando] = useState(false)
  const [motivo, setMotivo] = useState('')
  const edicion = p.numero > 1 && p.contenidoPublicado !== null

  async function decidir(tipo: 'APROBADA' | 'RECHAZADA', e?: SubmitEvent) {
    e?.preventDefault()
    const r = await envio.enviar(() => api.post<DecisionForoVista>(`/api/foro/aportes/${p.aporteId}/decision`,
      tipo === 'APROBADA' ? { tipo } : { tipo, motivo }), '')
    if (r) await alDecidir(tipo === 'APROBADA' ? 'Aporte publicado en el foro.' : 'Pediste cambios; su autor verá el motivo.')
  }

  return (
    <li className="pendiente-foro">
      <div className="fila-labor-cabecera">
        <span className="secundario">
          {p.esRespuesta && `Respuesta a «${p.tema ?? 'tema'}»`}
          {!p.esRespuesta && (edicion ? 'Edición de un tema' : 'Tema nuevo')}
          {' · '}{p.autor} · {p.comunidad}
        </span>
        <span className="sello sello-aporte-pendiente">{edicion ? `Versión ${p.numero}` : 'Pendiente'}</span>
      </div>
      {p.titulo && <strong>{p.titulo}</strong>}
      <p className="texto-aporte">{p.contenido}</p>
      <p className="secundario">Enviado el {fechaForo(p.enviadaEn)}.</p>
      {edicion && (
        <details className="historial-aporte">
          <summary>Versión publicada hoy</summary>
          {p.tituloPublicado && <strong>{p.tituloPublicado}</strong>}
          <p className="texto-aporte">{p.contenidoPublicado}</p>
        </details>
      )}
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {rechazando ? (
        <form ref={formulario} className="formulario" onSubmit={(e) => decidir('RECHAZADA', e)} noValidate>
          <Campo etiqueta="Qué debe cambiar" obligatorio error={envio.errorDe('motivo')}
            ayuda="Su autor verá este motivo y podrá enviar una versión corregida.">
            {(c) => <textarea {...c} data-campo="motivo" className="control" rows={2} maxLength={MOTIVO_MAXIMO}
              value={motivo} onChange={(e) => setMotivo(e.target.value)} ref={enfocarAlAparecer} />}
          </Campo>
          <div className="acciones-fila">
            <button type="submit" className="boton boton-peligro" disabled={envio.enviando} aria-busy={envio.enviando}>
              <XIcon size={18} aria-hidden="true" /> {envio.enviando ? 'Guardando…' : 'Pedir cambios'}
            </button>
            <button type="button" className="boton boton-tenue" onClick={() => setRechazando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <div className="acciones-fila">
          <button type="button" className="boton" onClick={() => decidir('APROBADA')} disabled={envio.enviando}
            aria-busy={envio.enviando}>
            <CheckIcon size={18} aria-hidden="true" /> {envio.enviando ? 'Publicando…' : 'Aprobar y publicar'}
          </button>
          <button type="button" className="boton boton-secundario" onClick={() => setRechazando(true)} disabled={envio.enviando}>
            Pedir cambios
          </button>
        </div>
      )}
    </li>
  )
}
