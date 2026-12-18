import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { CheckIcon, FloppyDiskIcon, IdentificationBadgeIcon, PencilSimpleIcon, PlusIcon, TrayIcon, UserMinusIcon, UsersThreeIcon, XIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { FichaComunidad, IntegranteVista, SolicitudVista } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { enfocarAlAparecer } from '../../componentes/foco'
import { useDatosHuertoGestionado } from './Gestion'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

interface Datos {
  integrantes: IntegranteVista[]
  solicitudes: SolicitudVista[]
}

const fecha = (iso: string) => new Date(iso).toLocaleDateString('es-EC', { day: 'numeric', month: 'short', year: 'numeric' })

/** HU-024, HU-044, HU-045 y HU-046: integrantes y vínculos de la comunidad del huerto que se gestiona. */
export function GestionComunidad() {
  const { huerto } = useDatosHuertoGestionado()
  const comunidadId = huerto.comunidadId
  const [datos, setDatos] = useState<Datos | null>(null)
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(() => {
    Promise.all([
      api.get<IntegranteVista[]>(`/api/comunidades/${comunidadId}/integrantes`),
      api.get<SolicitudVista[]>(`/api/comunidades/${comunidadId}/solicitudes`),
    ])
      .then(([integrantes, solicitudes]) => setDatos({ integrantes, solicitudes }))
      .catch((e) => setError(mensajeDe(e)))
  }, [comunidadId])
  useEffect(cargar, [cargar])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!datos) return <Cargando lineas={4} />

  const sinCuenta = datos.integrantes.filter((i) => i.vigente && !i.conCuenta)
  const vigentes = datos.integrantes.filter((i) => i.vigente)
  const bajas = datos.integrantes.filter((i) => !i.vigente)
  const reemplazar = (nuevo: IntegranteVista) =>
    setDatos({ ...datos, integrantes: datos.integrantes.map((x) => (x.id === nuevo.id ? nuevo : x)) })

  return (
    <>
      <EnEstaPagina apartados={[
        { id: 'titulo-datos-comunidad', texto: 'Datos de la comunidad' },
        { id: 'titulo-solicitudes', texto: 'Solicitudes', cifra: datos.solicitudes.length },
        { id: 'titulo-integrantes', texto: 'Integrantes', cifra: vigentes.length },
        { id: 'titulo-nuevo-integrante', texto: 'Registrar integrante' },
      ]} />
      <DatosComunidad comunidadId={comunidadId} />
      <section className="seccion" aria-labelledby="titulo-solicitudes">
        <h2 id="titulo-solicitudes" className="titulo-seccion">
          <TrayIcon size={24} aria-hidden="true" />
          Solicitudes de pertenencia
        </h2>
        {datos.solicitudes.length === 0 ? (
          <Vacio titulo="No hay solicitudes pendientes" />
        ) : (
          <ul className="lista-gestion">
            {datos.solicitudes.map((s) => (
              <FilaSolicitud key={s.id} solicitud={s} sinCuenta={sinCuenta} alDecidir={cargar} />
            ))}
          </ul>
        )}
      </section>

      <NuevoIntegrante comunidadId={comunidadId}
        alRegistrar={(i) => setDatos({ ...datos, integrantes: [...datos.integrantes, i] })} />

      <section className="seccion" aria-labelledby="titulo-integrantes">
        <h2 id="titulo-integrantes" className="titulo-seccion">
          <UsersThreeIcon size={24} aria-hidden="true" />
          Integrantes de {huerto.comunidad}
        </h2>
        <p className="secundario">Datos privados: solo los consulta el liderazgo de la comunidad.</p>
        {vigentes.length === 0 ? (
          <Vacio titulo="Aún no registras integrantes" />
        ) : (
          <ul className="lista-gestion">
            {vigentes.map((i) => <FilaIntegrante key={i.id} integrante={i} alCambiar={reemplazar} />)}
          </ul>
        )}
        {bajas.length > 0 && (
          <details className="historial-bajas">
            <summary>Bajas registradas ({bajas.length})</summary>
            <ul className="lista-gestion">
              {bajas.map((i) => (
                <li key={i.id}>
                  <div className="principal">
                    <strong>{i.nombre}</strong>
                    <span className="secundario">
                      {i.relacion} · baja el {i.finVigencia ? fecha(i.finVigencia) : ''}. Su historial se conserva.
                    </span>
                  </div>
                </li>
              ))}
            </ul>
          </details>
        )}
      </section>
    </>
  )
}

function FilaSolicitud({ solicitud, sinCuenta, alDecidir }: Readonly<{
  solicitud: SolicitudVista
  sinCuenta: IntegranteVista[]
  alDecidir: () => void
}>) {
  const [integranteId, setIntegranteId] = useState('')
  const [rechazando, setRechazando] = useState(false)
  const [motivo, setMotivo] = useState('')
  const ambito = useRef<HTMLLIElement>(null)
  const envio = useEnvio(ambito)

  async function decidir(decision: 'CONFIRMAR' | 'RECHAZAR') {
    const cuerpo = decision === 'CONFIRMAR'
      ? { decision, integranteId: integranteId ? Number(integranteId) : null }
      : { decision, motivo }
    const r = await envio.enviar(() => api.post(`/api/solicitudes/${solicitud.id}/decision`, cuerpo),
      decision === 'CONFIRMAR' ? 'Pertenencia confirmada.' : 'Solicitud rechazada.')
    if (r) alDecidir()
  }

  return (
    <li ref={ambito} className="fila-solicitud">
      <div className="principal">
        <strong>{solicitud.nombre}</strong>
        <span className="secundario">Solicitó el {fecha(solicitud.solicitadaEn)}</span>
      </div>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {!rechazando ? (
        <div className="acciones-fila">
          <Campo etiqueta="Ficha de integrante" error={envio.errorDe('integranteId')}
            ayuda="Si la persona ya figura sin cuenta, asóciala para conservar su historial.">
            {(p) => (
              <select {...p} data-campo="integranteId" className="control" value={integranteId}
                onChange={(e) => setIntegranteId(e.target.value)}>
                <option value="">Crear una ficha nueva</option>
                {sinCuenta.map((i) => <option key={i.id} value={i.id}>{i.nombre} ({i.relacion})</option>)}
              </select>
            )}
          </Campo>
          <button type="button" className="boton boton-pequeno" disabled={envio.enviando} onClick={() => decidir('CONFIRMAR')}>
            <CheckIcon size={18} aria-hidden="true" />
            Confirmar
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRechazando(true)}>
            <XIcon size={18} aria-hidden="true" />
            Rechazar…
          </button>
        </div>
      ) : (
        <div className="acciones-fila">
          <Campo etiqueta="Motivo del rechazo" obligatorio error={envio.errorDe('motivo')}>
            {(p) => <input {...p} data-campo="motivo" className="control" value={motivo} ref={enfocarAlAparecer}
              onChange={(e) => setMotivo(e.target.value)} />}
          </Campo>
          <button type="button" className="boton boton-peligro boton-pequeno" disabled={envio.enviando}
            onClick={() => decidir('RECHAZAR')}>
            Rechazar solicitud
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setRechazando(false)}>
            Cancelar
          </button>
        </div>
      )}
    </li>
  )
}

interface FormIntegrante {
  nombre: string
  relacion: string
  fechaNacimiento: string
  genero: string
}

const desde = (i?: IntegranteVista): FormIntegrante => ({
  nombre: i?.nombre ?? '', relacion: i?.relacion ?? '', fechaNacimiento: i?.fechaNacimiento ?? '', genero: i?.genero ?? '',
})
const cuerpo = (f: FormIntegrante) => ({ ...f, fechaNacimiento: f.fechaNacimiento || null, genero: f.genero || null })

function CamposIntegrante({ valor, cambiar, errorDe }: Readonly<{
  valor: FormIntegrante
  cambiar: (v: FormIntegrante) => void
  errorDe: (...c: string[]) => string | null
}>) {
  const de = (k: keyof FormIntegrante) => (e: { target: { value: string } }) => cambiar({ ...valor, [k]: e.target.value })
  return (
    <div className="rejilla">
      <Campo etiqueta="Nombre" obligatorio error={errorDe('nombre')}>
        {(p) => <input {...p} data-campo="nombre" className="control" value={valor.nombre} onChange={de('nombre')} />}
      </Campo>
      <Campo etiqueta="Relación con la comunidad" obligatorio error={errorDe('relacion')} ayuda="Por ejemplo: familiar, vecina.">
        {(p) => <input {...p} data-campo="relacion" className="control" value={valor.relacion} onChange={de('relacion')} />}
      </Campo>
      <Campo etiqueta="Fecha de nacimiento" error={errorDe('fechaNacimiento')}>
        {(p) => <input {...p} data-campo="fechaNacimiento" type="date" className="control" value={valor.fechaNacimiento}
          onChange={de('fechaNacimiento')} />}
      </Campo>
      <Campo etiqueta="Género" error={errorDe('genero')}>
        {(p) => <input {...p} className="control" value={valor.genero} onChange={de('genero')} />}
      </Campo>
    </div>
  )
}

function NuevoIntegrante({ comunidadId, alRegistrar }: Readonly<{ comunidadId: number; alRegistrar: (i: IntegranteVista) => void }>) {
  const [valor, setValor] = useState(desde())
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  async function registrar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(
      () => api.post<IntegranteVista>(`/api/comunidades/${comunidadId}/integrantes`, cuerpo(valor)),
      'Integrante registrado sin cuenta de acceso.')
    if (r) {
      alRegistrar(r)
      setValor(desde())
    }
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={registrar} noValidate aria-labelledby="titulo-nuevo-integrante">
      <h2 id="titulo-nuevo-integrante" className="titulo-seccion">
        <PlusIcon size={24} aria-hidden="true" />
        Registrar un integrante
      </h2>
      <p className="secundario">Puede no tener cuenta; se le atribuirán actividades por su ficha.</p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <AvisoExito>{envio.exito}</AvisoExito>
      <CamposIntegrante valor={valor} cambiar={setValor} errorDe={envio.errorDe} />
      <BotonEnviar enviando={envio.enviando} icono={<PlusIcon size={20} aria-hidden="true" />}>Registrar integrante</BotonEnviar>
    </form>
  )
}

function FilaIntegrante({ integrante, alCambiar }: Readonly<{ integrante: IntegranteVista; alCambiar: (i: IntegranteVista) => void }>) {
  const [modo, setModo] = useState<'ver' | 'editar' | 'baja'>('ver')
  const [valor, setValor] = useState(desde(integrante))
  const ambito = useRef<HTMLLIElement>(null)
  const envio = useEnvio(ambito)

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.put<IntegranteVista>(`/api/integrantes/${integrante.id}`, cuerpo(valor)),
      'Ficha actualizada.')
    if (r) {
      alCambiar(r)
      setModo('ver')
    }
  }

  async function darDeBaja() {
    const r = await envio.enviar(() => api.post<IntegranteVista>(`/api/integrantes/${integrante.id}/baja`), 'Baja registrada.')
    if (r) alCambiar(r)
  }

  return (
    <li ref={ambito}>
      {modo === 'editar' ? (
        <form className="formulario ancho-completo" onSubmit={guardar} noValidate>
          <AvisoError>{envio.errorGeneral}</AvisoError>
          <CamposIntegrante valor={valor} cambiar={setValor} errorDe={envio.errorDe} />
          <div className="acciones-fila">
            <BotonEnviar enviando={envio.enviando}>Guardar cambios</BotonEnviar>
            <button type="button" className="boton boton-secundario" onClick={() => { setValor(desde(integrante)); setModo('ver') }}>
              Cancelar
            </button>
          </div>
        </form>
      ) : (
        <>
          <div className="principal">
            <strong>{integrante.nombre}</strong>
            <span className="secundario">
              {integrante.relacion} · {integrante.conCuenta ? 'Con cuenta' : 'Sin cuenta'} · desde {fecha(integrante.inicioVigencia)}
            </span>
          </div>
          <AvisoError>{envio.errorGeneral}</AvisoError>
          <AvisoExito>{envio.exito}</AvisoExito>
          {modo === 'baja' ? (
            <fieldset className="acciones-fila" aria-label={`Confirmar la baja de ${integrante.nombre}`}>
              <span>Ya no se le podrán atribuir actividades nuevas.</span>
              <button type="button" className="boton boton-peligro boton-pequeno" disabled={envio.enviando} onClick={darDeBaja}>
                Confirmar baja
              </button>
              <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setModo('ver')}>Cancelar</button>
            </fieldset>
          ) : (
            <div className="acciones-fila">
              <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setModo('editar')}>
                <PencilSimpleIcon size={18} aria-hidden="true" />
                Corregir
              </button>
              <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setModo('baja')}>
                <UserMinusIcon size={18} aria-hidden="true" />
                Registrar baja…
              </button>
            </div>
          )}
        </>
      )}
    </li>
  )
}

/** HU-083: nombre, descripción y contacto de la comunidad. El contacto es privado: no aparece en la consulta pública. */
function DatosComunidad({ comunidadId }: Readonly<{ comunidadId: number }>) {
  const [v, setV] = useState<{ nombre: string; descripcion: string; contactoResponsable: string } | null>(null)
  const [error, setError] = useState<string | null>(null)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  useEffect(() => {
    api.get<FichaComunidad>(`/api/comunidades/${comunidadId}`)
      .then((c) => setV({ nombre: c.nombre, descripcion: c.descripcion ?? '', contactoResponsable: c.contactoResponsable ?? '' }))
      .catch((e) => setError(mensajeDe(e)))
  }, [comunidadId])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!v) return <Cargando lineas={2} />

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    await envio.enviar(() => api.put<FichaComunidad>(`/api/comunidades/${comunidadId}`, {
      nombre: v!.nombre,
      descripcion: v!.descripcion.trim() || null,
      contactoResponsable: v!.contactoResponsable.trim() || null,
    }), 'Datos de la comunidad guardados.')
  }

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} noValidate aria-labelledby="titulo-datos-comunidad">
      <h2 id="titulo-datos-comunidad" className="titulo-seccion">
        <IdentificationBadgeIcon size={24} aria-hidden="true" />
        Datos de la comunidad
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Nombre" obligatorio error={envio.errorDe('nombre')}>
          {(p) => <input {...p} data-campo="nombre" className="control" maxLength={150} value={v.nombre}
            onChange={(e) => setV({ ...v, nombre: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Contacto del responsable" error={envio.errorDe('contactoResponsable')}
          ayuda="Privado: solo lo ven quienes gestionan la comunidad.">
          {(p) => <input {...p} data-campo="contactoResponsable" className="control" maxLength={200} value={v.contactoResponsable}
            onChange={(e) => setV({ ...v, contactoResponsable: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Descripción" className="ancho-completo" error={envio.errorDe('descripcion')}>
          {(p) => <textarea {...p} data-campo="descripcion" className="control" rows={3} maxLength={2000} value={v.descripcion}
            onChange={(e) => setV({ ...v, descripcion: e.target.value })} />}
        </Campo>
      </div>
      <AvisoExito>{envio.exito}</AvisoExito>
      <div>
        <BotonEnviar enviando={envio.enviando} icono={<FloppyDiskIcon size={20} aria-hidden="true" />}>
          Guardar datos de la comunidad
        </BotonEnviar>
      </div>
    </form>
  )
}
