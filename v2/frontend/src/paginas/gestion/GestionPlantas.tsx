import { useCallback, useEffect, useState, type SubmitEvent } from 'react'
import { ArrowClockwiseIcon, CameraIcon, PlusIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { FichaMsp, Planta } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { SenalClasificacion } from '../../componentes/Senal'
import { dato, Procedencia } from '../../componentes/Procedencia'
import { useHuertoGestionado } from './Gestion'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

/**
 * HU-006 y HU-007: el líder vincula fichas del catálogo del MSP con su versión y fuente, y aporta la foto propia
 * de cada especie. El contenido institucional es de lectura (MSG-28).
 */
export function GestionPlantas() {
  const huertoId = useHuertoGestionado()
  const [plantas, setPlantas] = useState<Planta[] | null>(null)
  const [catalogo, setCatalogo] = useState<FichaMsp[]>([])
  const [error, setError] = useState<string | null>(null)
  const [editando, setEditando] = useState<Planta | 'nueva' | null>(null)
  const [guardada, setGuardada] = useState<string | null>(null)
  const cargar = useCallback(() => {
    Promise.all([
      api.get<Planta[]>(`/api/huertos/${huertoId}/plantas`),
      api.get<FichaMsp[]>('/api/publico/catalogo-plantas'),
    ]).then(([p, c]) => { setPlantas(p); setCatalogo(c); setError(null) })
      .catch((e) => setError(mensajeDe(e)))
  }, [huertoId])
  useEffect(cargar, [cargar])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!plantas) return <Cargando />

  const terminar = (mensaje: string | null) => {
    setEditando(null)
    if (mensaje) { setGuardada(mensaje); cargar() }
  }

  return (
    <>
      <h2>Fichas institucionales de plantas</h2>
      <p>
        La comunidad escoge al líder y el MSP lo autoriza. El líder selecciona la información suministrada por el MSP
        para su huerto y aporta sus fotografías; no redacta ni modifica indicaciones, dosis o contraindicaciones.
      </p>
      <AvisoExito>{guardada}</AvisoExito>
      {editando === null && (
        <button className="boton" onClick={() => setEditando('nueva')}>
          <PlusIcon size={20} aria-hidden="true" />
          Incorporar planta del catálogo MSP
        </button>
      )}
      {editando === 'nueva' && <Incorporar huertoId={huertoId} catalogo={catalogo} alTerminar={terminar} />}
      {editando !== null && editando !== 'nueva' && <CambiarFoto planta={editando} alTerminar={terminar} />}
      {plantas.length === 0 ? (
        <Vacio titulo="Aún no se han incorporado plantas del catálogo" />
      ) : (
        <ul className="lista-gestion">
          {plantas.map((p) => (
            <FilaPlanta key={p.id} planta={p} alEditar={() => setEditando(p)} alActualizar={terminar} />
          ))}
        </ul>
      )}
    </>
  )
}

function FilaPlanta({ planta: p, alEditar, alActualizar }: Readonly<{
  planta: Planta
  alEditar: () => void
  alActualizar: (mensaje: string) => void
}>) {
  const envio = useEnvio()
  const pr = p.procedencia
  const hayVersionNueva = pr != null && pr.fichaActiva && pr.versionVigente > pr.version

  async function actualizar() {
    const datos = new FormData()
    datos.append('catalogoCodigo', p.catalogoCodigo ?? '')
    const r = await envio.enviar(() => api.put<Planta>(`/api/plantas/${p.id}`, datos), '')
    if (r) alActualizar(`Ficha de ${r.nombreComun} actualizada a la versión ${r.procedencia?.version}.`)
  }

  return (
    <li>
      {p.fotoUrl ? (
        <img className="miniatura" src={p.fotoUrl} alt={`Foto de ${p.nombreComun} en tu huerto`} width={56} height={56} />
      ) : (
        <span className="miniatura miniatura-vacia">
          <CameraIcon size={22} weight="duotone" aria-hidden="true" />
          <span>Sin foto</span>
        </span>
      )}
      <div className="principal">
        <strong>{p.nombreComun}</strong>
        <span>{p.nombreCientifico ?? 'Nombre científico no informado en la fuente autorizada'}</span>
        <SenalClasificacion clasificacion={p.clasificacion} />
        {pr ? (
          <small>
            Ficha institucional de lectura · versión {pr.version} ({pr.versionReferencia})
            {!pr.fichaActiva && ' · el MSP desactivó esta ficha para nuevas selecciones'}
          </small>
        ) : (
          <small>Registro anterior sin referencia institucional; no se publica ni admite cultivos nuevos.</small>
        )}
        {hayVersionNueva && <small className="version-nueva">El MSP publicó la versión {pr.versionVigente} de esta ficha.</small>}
        <AvisoError>{envio.error}</AvisoError>
      </div>
      {hayVersionNueva && (
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={actualizar}
          disabled={envio.enviando} aria-label={`Actualizar ${p.nombreComun} a la versión ${pr.versionVigente}`}>
          <ArrowClockwiseIcon size={18} aria-hidden="true" />
          Usar la versión {pr.versionVigente}
        </button>
      )}
      {p.institucional && (
        <button className="boton boton-secundario boton-pequeno" onClick={alEditar}
          aria-label={`Gestionar fotografía de ${p.nombreComun}`}>
          <CameraIcon size={18} aria-hidden="true" />
          Gestionar fotografía
        </button>
      )}
    </li>
  )
}

/** Vista de lectura de la ficha elegida con su procedencia; los datos ausentes muestran MSG-41. */
function FichaLectura({ ficha }: Readonly<{ ficha: FichaMsp }>) {
  return (
    <section className="etiqueta" aria-label="Información institucional de lectura">
      <h4>{ficha.nombreComun}</h4>
      <dl className="campos">
        <div><dt>Nombre científico</dt><dd>{dato(ficha.nombreCientifico)}</dd></div>
        <div><dt>Familia</dt><dd>{dato(ficha.familia)}</dd></div>
        <div><dt>Altitud</dt><dd>{dato(ficha.altitud)}</dd></div>
        <div><dt>Distribución</dt><dd>{dato(ficha.distribucion)}</dd></div>
      </dl>
      <SenalClasificacion clasificacion={ficha.clasificacion} />
      {ficha.descripcion && <p>{ficha.descripcion}</p>}
      {ficha.usos && <p>{ficha.usos}</p>}
      {ficha.advertencias && <p><strong>Advertencias:</strong> {ficha.advertencias}</p>}
      <Procedencia fuente={ficha.fuente} referencia={ficha.referenciaContenido}
        version={`${ficha.version} (${ficha.versionReferencia})`} />
    </section>
  )
}

function Incorporar({ huertoId, catalogo, alTerminar }: Readonly<{
  huertoId: number
  catalogo: FichaMsp[]
  alTerminar: (mensaje: string | null) => void
}>) {
  const [codigo, setCodigo] = useState('')
  const [foto, setFoto] = useState<File | null>(null)
  const envio = useEnvio()
  const ficha = catalogo.find((f) => f.codigo === codigo)

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const datos = new FormData()
    datos.append('catalogoCodigo', codigo)
    if (foto) datos.append('foto', foto)
    const r = await envio.enviar(() => api.post<Planta>(`/api/huertos/${huertoId}/plantas`, datos), 'Ficha guardada.')
    if (r) alTerminar(`Ficha de ${r.nombreComun} guardada.`)
  }

  return (
    <form className="formulario panel" onSubmit={guardar} noValidate aria-label="Ficha institucional MSP">
      <h3>Incorporar ficha institucional</h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <Campo etiqueta="Ficha del catálogo MSP" obligatorio error={envio.errorDe('catalogoCodigo')}
        ayuda="Solo aparecen las fichas activas del catálogo.">
        {(p) => (
          <select {...p} data-campo="catalogoCodigo" className="control" value={codigo} onChange={(e) => setCodigo(e.target.value)}>
            <option value="">Selecciona una planta</option>
            {catalogo.map((f) => <option key={f.codigo} value={f.codigo}>{f.nombreComun}</option>)}
          </select>
        )}
      </Campo>
      {ficha && <FichaLectura ficha={ficha} />}
      <Campo etiqueta="Fotografía del huerto" error={envio.errorDe('foto')}
        ayuda="Opcional. JPEG o PNG de hasta 5 MiB. La fotografía documenta tu huerto; no modifica el contenido institucional.">
        {(p) => <input {...p} data-campo="foto" className="control control-archivo" type="file" accept="image/jpeg,image/png"
          onChange={(e) => setFoto(e.target.files?.[0] ?? null)} />}
      </Campo>
      <div className="acciones">
        <BotonEnviar enviando={envio.enviando}>Guardar ficha</BotonEnviar>
        <button type="button" className="boton boton-secundario" onClick={() => alTerminar(null)}>Cancelar</button>
      </div>
    </form>
  )
}

/** HU-007: la foto propia se sustituye por separado; la ficha institucional y otros huertos no cambian. */
function CambiarFoto({ planta, alTerminar }: Readonly<{ planta: Planta; alTerminar: (mensaje: string | null) => void }>) {
  const [foto, setFoto] = useState<File | null>(null)
  const envio = useEnvio()

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const datos = new FormData()
    if (foto) datos.append('foto', foto)
    const r = await envio.enviar(() => api.put<Planta>(`/api/plantas/${planta.id}/foto`, datos), 'Foto guardada.')
    if (r) alTerminar(`Foto de ${r.nombreComun} guardada.`)
  }

  return (
    <form className="formulario panel" onSubmit={guardar} noValidate aria-label="Fotografía de la especie">
      <h3>Fotografía de {planta.nombreComun} en tu huerto</h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      {planta.fotoUrl && <img className="foto-actual" src={planta.fotoUrl} alt="Fotografía actual" width={160} height={160} />}
      <Campo etiqueta="Nueva fotografía" obligatorio error={envio.errorDe('foto')}
        ayuda="JPEG o PNG de hasta 5 MiB. Solo cambia la foto de este huerto.">
        {(p) => <input {...p} data-campo="foto" className="control control-archivo" type="file" accept="image/jpeg,image/png"
          onChange={(e) => setFoto(e.target.files?.[0] ?? null)} />}
      </Campo>
      <div className="acciones">
        <BotonEnviar enviando={envio.enviando}>Guardar fotografía</BotonEnviar>
        <button type="button" className="boton boton-secundario" onClick={() => alTerminar(null)}>Cancelar</button>
      </div>
    </form>
  )
}
