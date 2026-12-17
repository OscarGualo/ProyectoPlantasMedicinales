import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { ArrowLeftIcon, BookBookmarkIcon, LeafIcon, MagnifyingGlassIcon, PlusIcon, ProhibitInsetIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { FichaMsp, FuenteUso } from '../../api/tipos'
import { tieneFacultad } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { Procedencia } from '../../componentes/Procedencia'
import { useSesion } from '../../sesion/ContextoSesion'
import { useEnvio } from '../gestion/useEnvio'
import { BotonEnviar } from '../gestion/BotonEnviar'
import { fechaHora } from './etiquetas'
import { claveEspecie, laminaDe } from '../../datos/laminas'
import { FOTO_ESPECIE } from '../../datos/medios'
import { Foto } from '../../componentes/Foto'

type Valores = Record<string, string>

const CAMPOS_TEXTO: { k: string; etiqueta: string; max: number; ancho?: boolean }[] = [
  { k: 'nombreCientifico', etiqueta: 'Nombre científico', max: 150 },
  { k: 'familia', etiqueta: 'Familia', max: 120 },
  { k: 'otrosNombres', etiqueta: 'Otros nombres', max: 300, ancho: true },
  { k: 'altitud', etiqueta: 'Altitud', max: 120 },
  { k: 'distribucion', etiqueta: 'Distribución', max: 500 },
]

const vacia: Valores = {
  codigo: '', nombreComun: '', nombreCientifico: '', familia: '', otrosNombres: '', altitud: '', distribucion: '',
  ciclo: '', clasificacion: '', descripcion: '', usos: '', advertencias: '', dosificacionEtiqueta: '',
  referenciaContenido: '', versionReferencia: '', fuenteId: '', fuenteTitulo: '', fuenteInstitucion: '',
  fuenteAnio: '', fuenteUrl: '',
}

const desde = (f: FichaMsp): Valores => ({
  ...vacia,
  codigo: f.codigo,
  nombreComun: f.nombreComun,
  nombreCientifico: f.nombreCientifico ?? '',
  familia: f.familia ?? '',
  otrosNombres: f.otrosNombres ?? '',
  altitud: f.altitud ?? '',
  distribucion: f.distribucion ?? '',
  ciclo: f.ciclo ?? '',
  clasificacion: f.clasificacion ?? '',
  descripcion: f.descripcion ?? '',
  usos: f.usos ?? '',
  advertencias: f.advertencias ?? '',
  dosificacionEtiqueta: f.dosificacionEtiqueta ?? '',
  referenciaContenido: f.referenciaContenido ?? '',
  versionReferencia: '',
  fuenteId: f.fuente ? String(f.fuente.id) : '',
})

const nulo = (v: string) => (v.trim() === '' ? null : v.trim())

/**
 * HU-027, HU-084 y HU-085: el representante con permiso de catálogo incorpora fichas con su fuente, publica
 * versiones posteriores y desactiva fichas para nuevas selecciones. Las plantas conservan la versión que usaron.
 */
export function CatalogoMsp() {
  const { sesion } = useSesion()
  const [fichas, setFichas] = useState<FichaMsp[] | null>(null)
  const [fuentes, setFuentes] = useState<FuenteUso[]>([])
  const [error, setError] = useState<string | null>(null)
  const [editando, setEditando] = useState<FichaMsp | 'nueva' | null>(null)
  const [aviso, setAviso] = useState<string | null>(null)
  const [busqueda, setBusqueda] = useState('')
  const [estado, setEstado] = useState<'todas' | 'activas' | 'desactivadas'>('todas')

  const cargar = useCallback(() => {
    Promise.all([api.get<FichaMsp[]>('/api/msp/fichas'), api.get<FuenteUso[]>('/api/publico/fuentes')])
      .then(([f, fu]) => { setFichas(f); setFuentes(fu) })
      .catch((e) => setError(mensajeDe(e)))
  }, [])
  useEffect(cargar, [cargar])

  const texto = busqueda.trim().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '')
  const visibles = (fichas ?? []).filter((f) =>
    (estado === 'todas' || (estado === 'activas') === f.activo)
    && (!texto || `${f.nombreComun} ${f.codigo} ${f.nombreCientifico ?? ''}`.toLowerCase().normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '').includes(texto)))

  const terminar = (mensaje: string | null) => {
    setEditando(null)
    if (mensaje) { setAviso(mensaje); cargar() }
  }

  return (
    <>
      <header className="cabeza-gestion">
        {tieneFacultad(sesion, 'REVISION_MSP') && (
          <Link className="volver" to="/msp">
            <ArrowLeftIcon size={18} aria-hidden="true" />
            Volver al panel MSP
          </Link>
        )}
        <div className="fila">
          <div>
            <p className="cabeza-contexto">Representación del MSP</p>
            <h1>Catálogo de plantas</h1>
            <p>Fichas institucionales que los líderes pueden vincular a sus huertos, cada una con su fuente y versión.</p>
          </div>
        </div>
      </header>

      <AvisoError>{error}</AvisoError>
      <AvisoExito>{aviso}</AvisoExito>
      {editando === null && fichas && (
        <button type="button" className="boton" onClick={() => { setAviso(null); setEditando('nueva') }}>
          <PlusIcon size={20} aria-hidden="true" />
          Incorporar ficha
        </button>
      )}
      {editando !== null && (
        <FormularioFicha key={editando === 'nueva' ? 'nueva' : editando.codigo}
          ficha={editando === 'nueva' ? null : editando} fuentes={fuentes} alTerminar={terminar} />
      )}

      <section className="seccion" aria-labelledby="titulo-fichas">
        <h2 id="titulo-fichas" className="titulo-seccion">
          <BookBookmarkIcon size={24} aria-hidden="true" />
          Fichas del catálogo
        </h2>
        {fichas === null && !error && <Cargando lineas={3} />}
        {fichas?.length === 0 && <Vacio titulo="El catálogo no tiene fichas" />}
        {fichas && fichas.length > 0 && (
          <div className="filtros-catalogo" role="search" aria-label="Filtrar el catálogo">
            <label className="campo-busqueda">
              <span>Buscar por nombre o código</span>
              <span className="control-con-icono">
                <MagnifyingGlassIcon size={18} aria-hidden="true" />
                <input className="control" type="search" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
              </span>
            </label>
            <label>
              <span>Estado</span>
              <select className="control" value={estado} onChange={(e) => setEstado(e.target.value as typeof estado)}>
                <option value="todas">Todas</option>
                <option value="activas">Activas</option>
                <option value="desactivadas">Desactivadas</option>
              </select>
            </label>
            <p className="secundario">
              <output>
                {visibles.length === fichas.length ? `${fichas.length} fichas` : `${visibles.length} de ${fichas.length} fichas`}
              </output>
            </p>
          </div>
        )}
        {fichas && fichas.length > 0 && visibles.length === 0 && (
          <Vacio titulo="Ninguna ficha coincide">Cambia la búsqueda o el estado elegido.</Vacio>
        )}
        {fichas && visibles.length > 0 && (
          <ul className="lista-gestion lista-catalogo">
            {visibles.map((f) => (
              <FilaFicha key={f.codigo} ficha={f}
                alVersionar={() => { setAviso(null); setEditando(f) }} alDesactivar={terminar} />
            ))}
          </ul>
        )}
      </section>
    </>
  )
}

function FilaFicha({ ficha: f, alVersionar, alDesactivar }: Readonly<{
  ficha: FichaMsp
  alVersionar: () => void
  alDesactivar: (mensaje: string) => void
}>) {
  const [confirmando, setConfirmando] = useState(false)
  const fila = useRef<HTMLLIElement>(null)
  const envio = useEnvio(fila)

  async function desactivar() {
    const r = await envio.enviar(() => api.post<FichaMsp>(`/api/msp/fichas/${f.codigo}/desactivacion`), '')
    if (r) alDesactivar(`${r.nombreComun} ya no se puede seleccionar; las ${r.plantasVinculadas ?? 0} plantas que la usan la conservan.`)
  }

  return (
    <li ref={fila}>
      <MiniaturaEspecie ficha={f} />
      <div className="principal">
        <strong>{f.nombreComun} <span className="secundario">· {f.codigo}</span></strong>
        <span className="secundario">
          Versión {f.version} ({f.versionReferencia}) · {fechaHora(f.creadaEn)} · {f.plantasVinculadas ?? 0}{' '}
          {f.plantasVinculadas === 1 ? 'planta vinculada' : 'plantas vinculadas'}
        </span>
        <Procedencia fuente={f.fuente} referencia={f.referenciaContenido} />
        <span className={`sello ${f.activo ? 'sello-fria' : 'sello-neutro'}`}>{f.activo ? 'Activa' : 'Desactivada'}</span>
        <AvisoError>{envio.error}</AvisoError>
      </div>
      <button type="button" className="boton boton-secundario boton-pequeno" onClick={alVersionar}
        aria-label={`Registrar una versión nueva de ${f.nombreComun}`}>
        Nueva versión…
      </button>
      {f.activo && !confirmando && (
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setConfirmando(true)}
          aria-label={`Desactivar ${f.nombreComun}`}>
          <ProhibitInsetIcon size={18} aria-hidden="true" />
          Desactivar…
        </button>
      )}
      {confirmando && (
        <fieldset className="acciones-fila" aria-label={`Desactivar ${f.nombreComun}`}>
          <p className="secundario">Los líderes ya no podrán seleccionarla. Las plantas que la usan conservan su versión.</p>
          <button type="button" className="boton boton-peligro boton-pequeno" onClick={desactivar} disabled={envio.enviando}>
            Confirmar desactivación
          </button>
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => setConfirmando(false)}>
            Cancelar
          </button>
        </fieldset>
      )}
    </li>
  )
}

/** Imagen de la especie (foto ilustrativa o lámina botánica) solo como apoyo visual; el nombre ya la identifica. */
function MiniaturaEspecie({ ficha: f }: Readonly<{ ficha: FichaMsp }>) {
  const clave = claveEspecie(f.nombreCientifico)
  const foto = clave ? FOTO_ESPECIE[clave] : undefined
  const lamina = foto ? null : laminaDe(f.nombreCientifico)
  if (foto) return <span className="miniatura miniatura-especie"><Foto id={foto} sizes="72px" decorativa /></span>
  if (lamina) {
    return (
      <span className="miniatura miniatura-especie">
        <img src={lamina.src} alt="" width={72} height={72} loading="lazy" decoding="async" />
      </span>
    )
  }
  return <span className="miniatura miniatura-vacia" aria-hidden="true"><LeafIcon size={24} weight="duotone" /></span>
}

function FormularioFicha({ ficha, fuentes, alTerminar }: Readonly<{
  ficha: FichaMsp | null
  fuentes: FuenteUso[]
  alTerminar: (mensaje: string | null) => void
}>) {
  const [v, setV] = useState<Valores>(ficha ? desde(ficha) : vacia)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const cambiar = (k: string) => (e: { target: { value: string } }) => setV({ ...v, [k]: e.target.value })
  const nuevaFuente = v.fuenteId === 'nueva'

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const cuerpo = {
      codigo: nulo(v.codigo),
      nombreComun: nulo(v.nombreComun),
      nombreCientifico: nulo(v.nombreCientifico),
      familia: nulo(v.familia),
      otrosNombres: nulo(v.otrosNombres),
      altitud: nulo(v.altitud),
      distribucion: nulo(v.distribucion),
      ciclo: nulo(v.ciclo),
      clasificacion: nulo(v.clasificacion),
      descripcion: nulo(v.descripcion),
      usos: nulo(v.usos),
      advertencias: nulo(v.advertencias),
      dosificacionEtiqueta: nulo(v.dosificacionEtiqueta),
      referenciaContenido: nulo(v.referenciaContenido),
      versionReferencia: nulo(v.versionReferencia),
      fuenteId: !nuevaFuente && v.fuenteId ? Number(v.fuenteId) : null,
      fuenteNueva: nuevaFuente ? {
        titulo: nulo(v.fuenteTitulo), institucion: nulo(v.fuenteInstitucion),
        anio: v.fuenteAnio ? Number(v.fuenteAnio) : null, url: nulo(v.fuenteUrl),
      } : null,
    }
    const r = await envio.enviar(() => ficha
      ? api.put<FichaMsp>(`/api/msp/fichas/${ficha.codigo}`, cuerpo)
      : api.post<FichaMsp>('/api/msp/fichas', cuerpo), '')
    if (r) {
      alTerminar(ficha
        ? `${r.nombreComun}: versión ${r.version} registrada. Las plantas que usan la anterior la conservan.`
        : `${r.nombreComun} incorporada al catálogo con la versión 1.`)
    }
  }

  const texto = (k: string, etiqueta: string, max: number, extra: { obligatorio?: boolean; ancho?: boolean; ayuda?: string } = {}) => (
    <Campo key={k} etiqueta={etiqueta} obligatorio={extra.obligatorio} error={envio.errorDe(k)} ayuda={extra.ayuda}
      className={extra.ancho ? 'ancho-completo' : ''}>
      {(p) => <input {...p} data-campo={k} className="control" value={v[k]} maxLength={max} onChange={cambiar(k)} />}
    </Campo>
  )
  const area = (k: string, etiqueta: string, ayuda?: string) => (
    <Campo etiqueta={etiqueta} className="ancho-completo" ayuda={ayuda} error={envio.errorDe(k)}>
      {(p) => <textarea {...p} data-campo={k} className="control" rows={3} value={v[k]} onChange={cambiar(k)} />}
    </Campo>
  )

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} noValidate aria-labelledby="titulo-ficha-msp">
      <h2 id="titulo-ficha-msp" className="titulo-seccion">
        {ficha ? `Nueva versión de ${ficha.nombreComun} (sigue a la ${ficha.version})` : 'Incorporar ficha institucional'}
      </h2>
      <p className="secundario">
        Registra solo datos que consten en la fuente. Los usos, advertencias y la dosificación para la etiqueta exigen
        indicar dónde constan en ella. Lo que la fuente no informe, déjalo vacío: se mostrará como no informado.
      </p>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <fieldset className="grupo-campos">
        <legend>Identificación</legend>
        <div className="rejilla">
          {!ficha && texto('codigo', 'Código', 40, { obligatorio: true, ayuda: 'Mayúsculas, números y guiones. Por ejemplo, MSP-MATICO.' })}
          {texto('nombreComun', 'Nombre común', 120, { obligatorio: true })}
          {CAMPOS_TEXTO.map((c) => texto(c.k, c.etiqueta, c.max, { ancho: c.ancho }))}
          <Campo etiqueta="Ciclo" error={envio.errorDe('ciclo')}>
            {(p) => (
              <select {...p} data-campo="ciclo" className="control" value={v.ciclo} onChange={cambiar('ciclo')}>
                <option value="">No informado</option>
                <option value="CORTO">Corto</option>
                <option value="LARGO">Largo</option>
              </select>
            )}
          </Campo>
          <Campo etiqueta="Clasificación" error={envio.errorDe('clasificacion')}>
            {(p) => (
              <select {...p} data-campo="clasificacion" className="control" value={v.clasificacion} onChange={cambiar('clasificacion')}>
                <option value="">No informada</option>
                <option value="CALIENTE">Caliente</option>
                <option value="FRIA">Fría</option>
              </select>
            )}
          </Campo>
          {area('descripcion', 'Descripción')}
        </div>
      </fieldset>
      <fieldset className="grupo-campos">
        <legend>Contenido medicinal</legend>
        <div className="rejilla">
          {area('usos', 'Usos')}
          {area('advertencias', 'Advertencias')}
          {area('dosificacionEtiqueta', 'Dosificación para la etiqueta')}
          {texto('referenciaContenido', 'Referencia del contenido en la fuente', 2000, {
            ancho: true, ayuda: 'Anexo, página o sección donde constan los datos. Por ejemplo, anexo 3; página impresa 66.',
          })}
        </div>
      </fieldset>
      <fieldset className="grupo-campos">
        <legend>Procedencia</legend>
        <div className="rejilla">
          <Campo etiqueta="Fuente" obligatorio error={envio.errorDe('fuenteId', 'fuenteUrl', 'fuenteAnio')}>
            {(p) => (
              <select {...p} data-campo="fuenteId" className="control" value={v.fuenteId} onChange={cambiar('fuenteId')}>
                <option value="">Selecciona…</option>
                {fuentes.map((f) => <option key={f.id} value={f.id}>{f.titulo}</option>)}
                <option value="nueva">Registrar otra fuente…</option>
              </select>
            )}
          </Campo>
          {texto('versionReferencia', 'Versión de la referencia institucional', 60, {
            obligatorio: true, ayuda: 'Identifica esta versión. Por ejemplo, MSP-2017-I2-1.',
          })}
          {nuevaFuente && (
            <>
              {texto('fuenteTitulo', 'Título de la fuente', 300, { obligatorio: true, ancho: true })}
              {texto('fuenteInstitucion', 'Institución', 150)}
              <Campo etiqueta="Año">
                {(p) => <input {...p} className="control" type="number" inputMode="numeric" value={v.fuenteAnio} onChange={cambiar('fuenteAnio')} />}
              </Campo>
              {texto('fuenteUrl', 'Enlace a la fuente', 2000, { ancho: true, ayuda: 'Dirección https del documento, si existe.' })}
            </>
          )}
        </div>
      </fieldset>
      <div className="acciones">
        <BotonEnviar enviando={envio.enviando} textoEnviando="Registrando…">
          {ficha ? 'Registrar versión' : 'Incorporar ficha'}
        </BotonEnviar>
        <button type="button" className="boton boton-secundario" onClick={() => alTerminar(null)}>Cancelar</button>
      </div>
    </form>
  )
}
