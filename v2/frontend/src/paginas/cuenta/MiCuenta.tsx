import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { FlagIcon, HandWavingIcon, IdentificationCardIcon, PaperPlaneTiltIcon, PlusIcon, UsersThreeIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import {
  tieneFacultad, type ComunidadRegistrada, type ComunidadResumen, type DocumentoVista, type EstadoSolicitud,
  type Facultad, type Permiso, type SolicitudVista,
} from '../../api/tipos'
import { AvisoError, AvisoExito, AvisoInfo, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useSesion } from '../../sesion/ContextoSesion'
import { useEnvio } from '../gestion/useEnvio'
import { BotonEnviar } from '../gestion/BotonEnviar'

export const NOMBRE_PERMISO: Record<Permiso, string> = {
  ALTA_COMUNIDAD: 'Alta de comunidad',
  LIDERAZGO: 'Liderazgo',
  REVISION_MSP: 'Revisión MSP',
  CATALOGO_MSP: 'Catálogo MSP',
  MODERACION: 'Moderación',
}

const ESTADO_SOLICITUD: Record<EstadoSolicitud, string> = {
  PENDIENTE: 'Pendiente de revisión',
  CONFIRMADA: 'Confirmada',
  RECHAZADA: 'Rechazada',
}

function ambitoDe(f: Facultad): string {
  if (f.ambitoTerritorial) return f.ambitoTerritorial === 'EC' ? 'Todo el país' : f.ambitoTerritorial.replace('EC/', '').replaceAll('/', ' · ')
  if (f.comunidadId) return `Comunidad ${f.comunidadId}`
  return `Huerto ${f.huertoId}`
}

/** Cuenta del participante: aceptaciones vigentes (HU-021 CA-04), pertenencias (HU-043) y alta (HU-023). */
export function MiCuenta() {
  const { sesion, refrescar } = useSesion()
  const [solicitudes, setSolicitudes] = useState<SolicitudVista[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(() => {
    api.get<SolicitudVista[]>('/api/cuentas/yo/solicitudes').then(setSolicitudes).catch((e) => setError(mensajeDe(e)))
  }, [])
  useEffect(cargar, [cargar])

  return (
    <>
      <header className="cabeza-gestion">
        <div className="fila">
          <div>
            <h1>{sesion.nombre}</h1>
            <p>Usuario {sesion.usuario}. Tus facultades se revisan en cada operación.</p>
          </div>
        </div>
      </header>

      {sesion.pendientes.length > 0 && <Pendientes documentos={sesion.pendientes} alAceptar={refrescar} />}

      <section className="seccion" aria-labelledby="titulo-facultades">
        <h2 id="titulo-facultades" className="titulo-seccion">
          <IdentificationCardIcon size={24} aria-hidden="true" />
          Facultades vigentes
        </h2>
        {sesion.facultades.length === 0 ? (
          <p className="secundario">Cuenta de participante, sin facultades administrativas.</p>
        ) : (
          <ul className="lista-gestion">
            {sesion.facultades.map((f) => (
              <li key={`${f.permiso}-${ambitoDe(f)}`}>
                <div className="principal">
                  <strong>{NOMBRE_PERMISO[f.permiso]}</strong>
                  <span className="secundario">{ambitoDe(f)}</span>
                </div>
              </li>
            ))}
          </ul>
        )}
        {sesion.huertos.length > 0 && (
          <p><Link to="/gestion">Ir a la gestión de tus huertos</Link></p>
        )}
      </section>

      <section className="seccion" aria-labelledby="titulo-comunidades">
        <h2 id="titulo-comunidades" className="titulo-seccion">
          <UsersThreeIcon size={24} aria-hidden="true" />
          Mis comunidades
        </h2>
        {sesion.comunidades.length === 0 ? (
          <Vacio titulo="Aún no perteneces a una comunidad">
            Pide tu pertenencia; el líder de la comunidad la confirma.
          </Vacio>
        ) : (
          <ul className="lista-gestion">
            {sesion.comunidades.map((c) => (
              <li key={c.id}><div className="principal"><strong>{c.nombre}</strong></div></li>
            ))}
          </ul>
        )}
        {sesion.comunidades.length > 0 && (
          <Link className="boton boton-secundario boton-pequeno" to="/progreso">
            <FlagIcon size={18} aria-hidden="true" />
            Mis misiones de la campaña
          </Link>
        )}
        <AvisoError>{error}</AvisoError>
        {solicitudes && solicitudes.length > 0 && (
          <>
            <h3>Mis solicitudes</h3>
            <ul className="lista-gestion">
              {solicitudes.map((s) => (
                <li key={s.id ?? `c${s.comunidadId}`}>
                  <div className="principal">
                    <strong>{s.comunidad}</strong>
                    <span className="secundario">
                      {ESTADO_SOLICITUD[s.estado]}
                      {s.motivo ? `. Motivo: ${s.motivo}` : ''}
                    </span>
                  </div>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>

      <SolicitarPertenencia
        excluir={new Set(sesion.comunidades.map((c) => c.id))}
        alSolicitar={() => { cargar(); void refrescar() }}
      />

      {tieneFacultad(sesion, 'ALTA_COMUNIDAD') && <AltaComunidad alRegistrar={refrescar} />}
    </>
  )
}

function Pendientes({ documentos, alAceptar }: Readonly<{ documentos: DocumentoVista[]; alAceptar: () => Promise<void> }>) {
  const envio = useEnvio()
  async function aceptar(d: DocumentoVista) {
    const r = await envio.enviar(() => api.post('/api/cuentas/yo/aceptaciones', { documentoVersionId: d.id }),
      `Aceptaste ${d.nombre}.`)
    if (r) await alAceptar()
  }
  return (
    <section className="seccion" aria-labelledby="titulo-pendientes">
      <h2 id="titulo-pendientes" className="titulo-seccion">Textos por aceptar</h2>
      <AvisoInfo>
        Hay una versión vigente que aún no aceptas. Las funciones que dependen de ella quedan restringidas hasta
        aceptarla.
      </AvisoInfo>
      <AvisoError>{envio.error}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      {documentos.map((d) => (
        <article key={d.id} className="documento">
          <h3>{d.nombre} <span className="version">versión {d.version}</span></h3>
          <p className="documento-texto">{d.contenido}</p>
          <button type="button" className="boton" disabled={envio.enviando} onClick={() => aceptar(d)}>
            Acepto {d.nombre}
          </button>
        </article>
      ))}
    </section>
  )
}

function SolicitarPertenencia({ excluir, alSolicitar }: Readonly<{ excluir: Set<number>; alSolicitar: () => void }>) {
  const [comunidades, setComunidades] = useState<ComunidadResumen[] | null>(null)
  const [comunidadId, setComunidadId] = useState('')
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  useEffect(() => {
    api.get<ComunidadResumen[]>('/api/comunidades').then(setComunidades).catch(() => setComunidades([]))
  }, [])

  async function solicitar(e: SubmitEvent) {
    e.preventDefault()
    if (!comunidadId) return
    const r = await envio.enviar(() => api.post<SolicitudVista>(`/api/comunidades/${comunidadId}/solicitudes`),
      'Solicitud enviada. El líder de la comunidad la revisará.')
    if (r) {
      setComunidadId('')
      alSolicitar()
    }
  }

  if (!comunidades) return <Cargando lineas={2} />
  const disponibles = comunidades.filter((c) => !excluir.has(c.id))
  if (disponibles.length === 0) return null

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={solicitar} noValidate
      aria-labelledby="titulo-solicitar">
      <h2 id="titulo-solicitar" className="titulo-seccion">
        <HandWavingIcon size={24} aria-hidden="true" />
        Pedir pertenencia a una comunidad
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      <Campo etiqueta="Comunidad" obligatorio
        ayuda="Mientras la solicitud esté pendiente no tendrás las funciones de integrante.">
        {(p) => (
          <select {...p} className="control" value={comunidadId} onChange={(e) => setComunidadId(e.target.value)}>
            <option value="">Selecciona…</option>
            {disponibles.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        )}
      </Campo>
      <BotonEnviar enviando={envio.enviando} icono={<PaperPlaneTiltIcon size={20} aria-hidden="true" />}
        textoEnviando="Enviando…">
        Enviar solicitud
      </BotonEnviar>
    </form>
  )
}

function AltaComunidad({ alRegistrar }: Readonly<{ alRegistrar: () => Promise<void> }>) {
  const vacio = { nombre: '', descripcion: '', contactoResponsable: '', nombreHuerto: '', provincia: '', parroquia: '' }
  const [datos, setDatos] = useState(vacio)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [registrada, setRegistrada] = useState<ComunidadRegistrada | null>(null)

  const cambiar = (clave: keyof typeof vacio) => (e: { target: { value: string } }) =>
    setDatos({ ...datos, [clave]: e.target.value })

  async function registrar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post<ComunidadRegistrada>('/api/comunidades', datos),
      'Comunidad registrada con su huerto en borrador.')
    if (r) {
      setRegistrada(r)
      setDatos(vacio)
      await alRegistrar()
    }
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={registrar} noValidate
      aria-labelledby="titulo-alta">
      <h2 id="titulo-alta" className="titulo-seccion">
        <PlusIcon size={24} aria-hidden="true" />
        Registrar una comunidad y su primer huerto
      </h2>
      <p className="secundario">
        El huerto queda en borrador y fuera del mapa. Tú quedas como líder de la comunidad.
      </p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {registrada && (
        <AvisoExito>
          {registrada.nombre} quedó registrada. <Link to="/gestion">Gestionar {registrada.nombreHuerto}</Link>
        </AvisoExito>
      )}
      <div className="rejilla">
        <Campo etiqueta="Nombre de la comunidad" obligatorio error={envio.errorDe('nombre')}>
          {(p) => <input {...p} data-campo="nombre" className="control" value={datos.nombre} onChange={cambiar('nombre')} />}
        </Campo>
        <Campo etiqueta="Contacto del responsable" error={envio.errorDe('contactoResponsable')}
          ayuda="Privado: no aparece en la consulta pública.">
          {(p) => <input {...p} className="control" value={datos.contactoResponsable} onChange={cambiar('contactoResponsable')} />}
        </Campo>
        <Campo etiqueta="Nombre del primer huerto" obligatorio error={envio.errorDe('nombreHuerto')}>
          {(p) => <input {...p} data-campo="nombreHuerto" className="control" value={datos.nombreHuerto} onChange={cambiar('nombreHuerto')} />}
        </Campo>
        <Campo etiqueta="Provincia" obligatorio error={envio.errorDe('provincia')}>
          {(p) => <input {...p} data-campo="provincia" className="control" value={datos.provincia} onChange={cambiar('provincia')} />}
        </Campo>
        <Campo etiqueta="Parroquia" error={envio.errorDe('parroquia')}>
          {(p) => <input {...p} className="control" value={datos.parroquia} onChange={cambiar('parroquia')} />}
        </Campo>
      </div>
      <Campo etiqueta="Descripción de la comunidad">
        {(p) => <textarea {...p} className="control" rows={3} value={datos.descripcion} onChange={cambiar('descripcion')} />}
      </Campo>
      <BotonEnviar enviando={envio.enviando} icono={<PlusIcon size={20} aria-hidden="true" />} textoEnviando="Registrando…">
        Registrar comunidad
      </BotonEnviar>
    </form>
  )
}
