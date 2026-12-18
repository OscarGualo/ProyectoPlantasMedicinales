import { useCallback, useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import {
  ArrowDownIcon, ArrowUpIcon, CheckIcon, ClockCounterClockwiseIcon, CubeIcon, MapPinIcon, MinusIcon, PackageIcon, PlusIcon, TagIcon, WarehouseIcon,
} from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { nuevaClave } from '../../api/clave'
import type {
  CategoriaRecurso, EspacioBodega, Finalidad, LoteBodega, MovimientoBodega, RecursoBodega,
} from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando, Vacio } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useDatosHuertoGestionado } from './Gestion'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'

/** Debe coincidir con FinalidadEspacio del servidor (MSP 2017, pp. 24-25; RV2-15). */
const FINALIDADES: Record<Finalidad, { etiqueta: string; categorias: CategoriaRecurso[]; condiciones: string[] }> = {
  BODEGA: {
    etiqueta: 'Bodega',
    categorias: ['HERRAMIENTA', 'IMPLEMENTO', 'SEMILLA', 'ESTACA', 'ESQUEJE', 'PLANTULA', 'ABONO'],
    condiciones: ['seguridad', 'humedad', 'techo', 'ventilacion'],
  },
  SECADO: { etiqueta: 'Área de secado', categorias: [], condiciones: ['techo', 'luz', 'ventilacion', 'humedad'] },
  CONSERVACION: {
    etiqueta: 'Conservación', categorias: ['LOTE_EMPACADO', 'SEMILLA'],
    condiciones: ['seguridad', 'humedad', 'luz', 'ventilacion'],
  },
}
const CONDICIONES: Record<string, string> = {
  seguridad: 'Con seguridad: bajo llave o con acceso controlado',
  humedad: 'Seco y sin humedad',
  luz: 'Protegido de la luz directa del sol',
  techo: 'Bajo techo',
  ventilacion: 'Con ventilación',
}
const CATEGORIAS: Record<CategoriaRecurso, string> = {
  HERRAMIENTA: 'Herramienta', IMPLEMENTO: 'Implemento', SEMILLA: 'Semilla', ESTACA: 'Estaca', ESQUEJE: 'Esqueje',
  PLANTULA: 'Plántula', ABONO: 'Abono', LOTE_EMPACADO: 'Lote empacado',
}
const UNIDADES: [string, string][] = [['unidades', 'Unidades'], ['g', 'Gramos (g)'], ['kg', 'Kilogramos (kg)'],
  ['ml', 'Mililitros (ml)'], ['l', 'Litros (l)']]
const PARTES: Record<string, string> = { HOJAS: 'hojas', FLORES: 'flores', FRUTOS: 'frutos', SEMILLAS: 'semillas', RAICES: 'raíces' }

const numero = (n: number) => n.toLocaleString('es-EC', { maximumFractionDigits: 3 })
const fecha = (iso: string) => new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { dateStyle: 'medium' })
const fechaHora = (iso: string) => new Date(iso).toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' })

/**
 * Bodega del huerto (HU-033, HU-060 a HU-063): existencias de cada recurso según sus movimientos confirmados,
 * lotes empacados con su origen y caducidad, y los espacios con sus condiciones por finalidad.
 */
export function Bodega() {
  const { huertoId } = useDatosHuertoGestionado()
  const [espacios, setEspacios] = useState<EspacioBodega[] | null>(null)
  const [recursos, setRecursos] = useState<RecursoBodega[]>([])
  const [lotes, setLotes] = useState<LoteBodega[]>([])
  const [error, setError] = useState<string | null>(null)

  const cargar = useCallback(async () => {
    try {
      const [e, r, l] = await Promise.all([
        api.get<EspacioBodega[]>(`/api/huertos/${huertoId}/espacios`),
        api.get<RecursoBodega[]>(`/api/huertos/${huertoId}/recursos`),
        api.get<LoteBodega[]>(`/api/huertos/${huertoId}/lotes`),
      ])
      setEspacios(e)
      setRecursos(r)
      setLotes(l)
      setError(null)
    } catch (e) {
      setError(mensajeDe(e))
    }
  }, [huertoId])

  useEffect(() => {
    setEspacios(null)
    void cargar()
  }, [cargar])

  if (error && !espacios) return <AvisoError>{error}</AvisoError>
  if (!espacios) return <Cargando texto="Cargando la bodega…" />
  const inventario = recursos.filter((r) => r.categoria !== 'LOTE_EMPACADO')

  const sinExistencias = inventario.filter((r) => r.existencias <= 0).length
  return (
    <>
      <section className="cabecera-modulo" aria-labelledby="titulo-bodega">
        <h2 id="titulo-bodega" className="titulo-seccion"><WarehouseIcon size={24} aria-hidden="true" /> Bodega comunal</h2>
        <dl className="cifras-modulo">
          <div><dt>Recursos</dt><dd className="cifra">{inventario.length}</dd></div>
          <div><dt>Sin existencias</dt><dd className="cifra">{sinExistencias}</dd></div>
          <div><dt>Lotes</dt><dd className="cifra">{lotes.length}</dd></div>
          <div><dt>Espacios</dt><dd className="cifra">{espacios.length}</dd></div>
        </dl>
        <EnEstaPagina apartados={[
          { id: 'titulo-existencias', texto: 'Existencias', cifra: inventario.length },
          { id: 'titulo-lotes', texto: 'Lotes', cifra: lotes.length },
          { id: 'titulo-espacios', texto: 'Espacios', cifra: espacios.length },
        ]} />
      </section>

      <section className="seccion" aria-labelledby="titulo-existencias">
        <h2 id="titulo-existencias" className="titulo-seccion"><CubeIcon size={24} aria-hidden="true" /> Recursos y existencias</h2>
        <p className="secundario">Las existencias son las entradas menos las salidas confirmadas, en la unidad de cada recurso.</p>
        {inventario.length === 0 ? (
          <Vacio titulo="Aún no hay recursos en la bodega" icono={<CubeIcon size={28} aria-hidden="true" />}>
            Registra herramientas, semillas, material de propagación o abonos para llevar sus existencias.
          </Vacio>
        ) : (
          <ul className="lista-gestion recursos-bodega">
            {inventario.map((r) => (
              <FilaRecurso key={r.id} huertoId={huertoId} recurso={r} espacios={espacios} alCambiar={cargar} />
            ))}
          </ul>
        )}
        <NuevoRecurso huertoId={huertoId} espacios={espacios} alGuardar={cargar} />
      </section>

      <section className="seccion" aria-labelledby="titulo-lotes">
        <h2 id="titulo-lotes" className="titulo-seccion"><PackageIcon size={24} aria-hidden="true" /> Lotes empacados</h2>
        <p className="secundario">
          Cada lote nace de un empaquetado registrado en la <Link to="/gestion/bitacora">bitácora</Link> con su cosecha de origen.
        </p>
        {lotes.length === 0 ? (
          <Vacio titulo="Aún no hay lotes" icono={<PackageIcon size={28} aria-hidden="true" />}>
            Registra un empaquetado con su peso para crear el primer lote.
          </Vacio>
        ) : (
          <ul className="lista-gestion lotes-bodega">
            {lotes.map((l) => (
              <FilaLote key={l.id} huertoId={huertoId} lote={l} espacios={espacios} alCambiar={cargar} />
            ))}
          </ul>
        )}
      </section>

      <section className="seccion" aria-labelledby="titulo-espacios">
        <h2 id="titulo-espacios" className="titulo-seccion"><WarehouseIcon size={24} aria-hidden="true" /> Espacios</h2>
        {espacios.length === 0 ? (
          <Vacio titulo="Aún no hay espacios" icono={<WarehouseIcon size={28} aria-hidden="true" />}>
            Registra la bodega, el área de secado y el espacio de conservación con sus condiciones.
          </Vacio>
        ) : (
          <ul className="espacios-bodega">
            {espacios.map((e) => <TarjetaEspacio key={e.id} espacio={e} />)}
          </ul>
        )}
        <NuevoEspacio huertoId={huertoId} alGuardar={cargar} />
      </section>
    </>
  )
}

// ---------------------------------------------------------------- recursos y movimientos (HU-060, HU-061)

function FilaRecurso({ huertoId, recurso: r, espacios, alCambiar }: Readonly<{
  huertoId: number; recurso: RecursoBodega; espacios: EspacioBodega[]; alCambiar: () => void
}>) {
  const [abierto, setAbierto] = useState<'movimiento' | 'historial' | null>(null)
  return (
    <li className="fila-recurso" aria-label={r.nombre}>
      <div className="fila-recurso-cabeza">
        <div className="principal">
          <strong>{r.nombre}</strong>
          <span className="secundario">
            {r.categoriaEtiqueta} · {r.espacio ? <><MapPinIcon size={14} aria-hidden="true" /> {r.espacio}</> : 'Sin ubicar'}
          </span>
        </div>
        <p className="existencias" aria-label={`Existencias: ${numero(r.existencias)} ${r.unidad}`}>
          <span className="existencias-cifra">{numero(r.existencias)}</span> <span>{r.unidad}</span>
        </p>
      </div>
      <div className="acciones-fila">
        <button type="button" className="boton boton-secundario boton-pequeno" aria-expanded={abierto === 'movimiento'}
          onClick={() => setAbierto(abierto === 'movimiento' ? null : 'movimiento')}>
          <ArrowDownIcon size={18} aria-hidden="true" /> Registrar movimiento
        </button>
        <button type="button" className="boton boton-secundario boton-pequeno" aria-expanded={abierto === 'historial'}
          onClick={() => setAbierto(abierto === 'historial' ? null : 'historial')}>
          <ClockCounterClockwiseIcon size={18} aria-hidden="true" /> Historial
        </button>
        <Ubicar recurso={r} espacios={espacios} categoria={r.categoria} alCambiar={alCambiar} />
      </div>
      {abierto === 'movimiento' && <Movimiento huertoId={huertoId} recurso={r} alGuardar={alCambiar} />}
      {abierto === 'historial' && <Historial recursoId={r.id} />}
    </li>
  )
}

function Movimiento({ huertoId, recurso: r, alGuardar }: Readonly<{ huertoId: number; recurso: RecursoBodega; alGuardar: () => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const clave = useRef(nuevaClave())
  const [tipo, setTipo] = useState<'ENTRADA' | 'SALIDA'>('SALIDA')
  const [cantidad, setCantidad] = useState('')
  const [unidad, setUnidad] = useState(r.unidad)
  const [motivo, setMotivo] = useState('')

  async function confirmar(e: SubmitEvent) {
    e.preventDefault()
    const resultado = await envio.enviar(() => api.post<{ existencias: number }>(`/api/huertos/${huertoId}/movimientos`, {
      recursoId: r.id, tipo, cantidad: cantidad === '' ? null : Number(cantidad), unidad, motivo, claveEnvio: clave.current,
    }), tipo === 'ENTRADA' ? 'Entrada confirmada.' : 'Salida confirmada.')
    if (resultado) {
      clave.current = nuevaClave()
      setCantidad('')
      setMotivo('')
      alGuardar()
    }
  }

  return (
    <form ref={formulario} className="formulario movimiento-bodega" onSubmit={confirmar} noValidate
      aria-label={`Movimiento de ${r.nombre}`}>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <fieldset className="opciones-control">
        <legend>Tipo de movimiento</legend>
        <label className="casilla">
          <input type="radio" name={`tipo-${r.id}`} checked={tipo === 'ENTRADA'} onChange={() => setTipo('ENTRADA')} />
          <span><ArrowDownIcon size={16} aria-hidden="true" /> Entrada</span>
        </label>
        <label className="casilla">
          <input type="radio" name={`tipo-${r.id}`} checked={tipo === 'SALIDA'} onChange={() => setTipo('SALIDA')} />
          <span><ArrowUpIcon size={16} aria-hidden="true" /> Salida</span>
        </label>
      </fieldset>
      <div className="rejilla">
        <Campo etiqueta="Cantidad" obligatorio error={envio.errorDe('cantidad')}
          ayuda={`Disponibles: ${numero(r.existencias)} ${r.unidad}.`}>
          {(p) => <input {...p} data-campo="cantidad" type="number" step="any" inputMode="decimal" className="control"
            value={cantidad} onChange={(e) => setCantidad(e.target.value)} />}
        </Campo>
        <Campo etiqueta="Unidad" obligatorio error={envio.errorDe('unidad')}>
          {(p) => (
            <select {...p} data-campo="unidad" className="control" value={unidad} onChange={(e) => setUnidad(e.target.value)}>
              {UNIDADES.map(([v, t]) => <option key={v} value={v}>{t}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Motivo" obligatorio className="ancho-completo" error={envio.errorDe('motivo')}
          ayuda="Por ejemplo «Compra en la feria» o «Siembra de la zona Z2».">
          {(p) => <input {...p} data-campo="motivo" className="control" maxLength={200} value={motivo}
            onChange={(e) => setMotivo(e.target.value)} />}
        </Campo>
      </div>
      <SaldoResultante recurso={r} tipo={tipo} cantidad={cantidad} unidad={unidad} />
      <div className="acciones-fila">
        <BotonEnviar enviando={envio.enviando} textoEnviando="Confirmando…">Confirmar movimiento</BotonEnviar>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    </form>
  )
}

/** Saldo que quedaría al confirmar: se anuncia sin mover el foco y no sustituye la validación del servicio. */
function textoSaldo(saldo: number | null, r: RecursoBodega): string {
  if (saldo == null) return `Existencias actuales: ${numero(r.existencias)} ${r.unidad}.`
  if (saldo < 0) return `No alcanza: faltarían ${numero(-saldo)} ${r.unidad}.`
  return `Al confirmar quedarán ${numero(saldo)} ${r.unidad}.`
}

function SaldoResultante({ recurso: r, tipo, cantidad, unidad }: Readonly<{
  recurso: RecursoBodega; tipo: 'ENTRADA' | 'SALIDA'; cantidad: string; unidad: string
}>) {
  const n = Number(cantidad)
  const calculable = cantidad.trim() !== '' && Number.isFinite(n) && n > 0 && unidad === r.unidad
  const variacion = tipo === 'ENTRADA' ? n : -n
  const saldo = calculable ? r.existencias + variacion : null
  return (
    <p className="saldo-resultante secundario" data-negativo={saldo != null && saldo < 0}>
      <output>{textoSaldo(saldo, r)}</output>
    </p>
  )
}

function Historial({ recursoId }: Readonly<{ recursoId: number }>) {
  const [movimientos, setMovimientos] = useState<MovimientoBodega[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  useEffect(() => {
    let vigente = true
    api.get<MovimientoBodega[]>(`/api/recursos/${recursoId}/movimientos`)
      .then((m) => { if (vigente) setMovimientos(m) })
      .catch((e) => { if (vigente) setError(mensajeDe(e)) })
    return () => { vigente = false }
  }, [recursoId])
  if (error) return <AvisoError>{error}</AvisoError>
  if (!movimientos) return <Cargando texto="Cargando el historial…" lineas={2} />
  if (movimientos.length === 0) return <p className="secundario">Sin movimientos confirmados.</p>
  return (
    <ol className="historial-movimientos" aria-label="Historial de movimientos">
      {movimientos.map((m) => (
        <li key={m.id}>
          <span className={`sello sello-mov-${m.tipo.toLowerCase()}`}>{m.tipo === 'ENTRADA' ? 'Entrada' : 'Salida'}</span>
          <strong>{m.tipo === 'ENTRADA' ? '+' : '−'}{numero(m.cantidad)} {m.unidad}</strong>
          <span>{m.motivo}</span>
          <span className="secundario">{m.autor} · {fechaHora(m.confirmadoEn)}</span>
        </li>
      ))}
    </ol>
  )
}

function Ubicar({ recurso: r, espacios, categoria, alCambiar }: Readonly<{
  recurso: { id: number; espacioId: number | null; nombre?: string }; espacios: EspacioBodega[]
  categoria: CategoriaRecurso; alCambiar: () => void
}>) {
  const envio = useEnvio()
  const admisibles = espacios.filter((e) => e.categorias.includes(categoria))
  if (admisibles.length === 0) return null
  async function ubicar(espacioId: string) {
    if (!espacioId) return
    const ok = await envio.enviar(() => api.put(`/api/recursos/${r.id}/espacio`, { espacioId: Number(espacioId) }), 'Ubicación guardada.')
    if (ok) alCambiar()
  }
  return (
    <span className="ubicar">
      <label className="solo-lectores" htmlFor={`ubicar-${r.id}`}>Ubicar en un espacio</label>
      <select id={`ubicar-${r.id}`} className="control control-pequeno" value={r.espacioId ?? ''} disabled={envio.enviando}
        onChange={(e) => ubicar(e.target.value)}>
        <option value="" disabled>Ubicar en…</option>
        {admisibles.map((e) => <option key={e.id} value={e.id}>{e.codigo} · {e.nombre}</option>)}
      </select>
      <AvisoError>{envio.error}</AvisoError>
    </span>
  )
}

function NuevoRecurso({ huertoId, espacios, alGuardar }: Readonly<{ huertoId: number; espacios: EspacioBodega[]; alGuardar: () => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const vacio = { nombre: '', categoria: '', unidad: '', espacioId: '' }
  const [v, setV] = useState(vacio)
  const admisibles = espacios.filter((e) => v.categoria && e.categorias.includes(v.categoria as CategoriaRecurso))

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post(`/api/huertos/${huertoId}/recursos`, {
      nombre: v.nombre, categoria: v.categoria || null, unidad: v.unidad || null,
      espacioId: v.espacioId ? Number(v.espacioId) : null,
    }), 'Recurso registrado.')
    if (r) {
      setV(vacio)
      alGuardar()
    }
  }

  return (
    <form ref={formulario} className="formulario subformulario" onSubmit={guardar} noValidate aria-labelledby="titulo-nuevo-recurso">
      <h3 id="titulo-nuevo-recurso"><PlusIcon size={20} aria-hidden="true" /> Registrar un recurso</h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Nombre" obligatorio error={envio.errorDe('nombre')}>
          {(p) => <input {...p} data-campo="nombre" className="control" maxLength={150} value={v.nombre}
            onChange={(e) => setV({ ...v, nombre: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Categoría" obligatorio error={envio.errorDe('categoria')}>
          {(p) => (
            <select {...p} data-campo="categoria" className="control" value={v.categoria}
              onChange={(e) => setV({ ...v, categoria: e.target.value, espacioId: '' })}>
              <option value="">Selecciona…</option>
              {(Object.keys(CATEGORIAS) as CategoriaRecurso[]).filter((c) => c !== 'LOTE_EMPACADO')
                .map((c) => <option key={c} value={c}>{CATEGORIAS[c]}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Unidad" obligatorio error={envio.errorDe('unidad')} ayuda="Todos sus movimientos usarán esta unidad.">
          {(p) => (
            <select {...p} data-campo="unidad" className="control" value={v.unidad} onChange={(e) => setV({ ...v, unidad: e.target.value })}>
              <option value="">Selecciona…</option>
              {UNIDADES.map(([u, t]) => <option key={u} value={u}>{t}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Espacio" error={envio.errorDe('espacioId')}
          ayuda={v.categoria && admisibles.length === 0 ? 'Ningún espacio admite esta categoría todavía.' : 'Opcional.'}>
          {(p) => (
            <select {...p} data-campo="espacioId" className="control" value={v.espacioId} disabled={admisibles.length === 0}
              onChange={(e) => setV({ ...v, espacioId: e.target.value })}>
              <option value="">Sin ubicar</option>
              {admisibles.map((e) => <option key={e.id} value={e.id}>{e.codigo} · {e.nombre}</option>)}
            </select>
          )}
        </Campo>
      </div>
      <div className="acciones-fila">
        <BotonEnviar enviando={envio.enviando} icono={<PlusIcon size={18} aria-hidden="true" />}>Registrar recurso</BotonEnviar>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    </form>
  )
}

// ---------------------------------------------------------------- lotes (HU-062, HU-063)

function FilaLote({ huertoId, lote: l, espacios, alCambiar }: Readonly<{
  huertoId: number; lote: LoteBodega; espacios: EspacioBodega[]; alCambiar: () => void
}>) {
  const [abierto, setAbierto] = useState(false)
  const recurso: RecursoBodega = {
    id: l.recursoId, nombre: `Lote ${l.referencia}`, categoria: 'LOTE_EMPACADO', categoriaEtiqueta: 'Lote empacado',
    unidad: l.unidad, espacioId: l.espacioId, espacio: l.espacio, existencias: l.existencias, loteId: l.id, registradoEn: '',
  }
  return (
    <li className="fila-lote" aria-label={`Lote ${l.referencia}`}>
      <div className="fila-recurso-cabeza">
        <div className="principal">
          <strong>Lote {l.referencia}</strong>
          {l.origen && (
            <span className="secundario">
              {l.origen.planta}{l.origen.parteCosechada ? ` · ${PARTES[l.origen.parteCosechada] ?? l.origen.parteCosechada}` : ''} ·{' '}
              <Link to={`/gestion/actividades/${l.origen.cosechaActividadId}`}>cosecha del {fecha(l.origen.cosechaFecha)}</Link>
            </span>
          )}
          <span className="secundario">
            Empacado el {fecha(l.empaquetadoFecha)} · {numero(l.pesoInicial)} {l.unidad} ·{' '}
            {l.espacio ? <><MapPinIcon size={14} aria-hidden="true" /> {l.espacio}</> : 'Sin ubicar'}
          </span>
          <Caducidad lote={l} />
        </div>
        <p className="existencias" aria-label={`Existencias: ${numero(l.existencias)} ${l.unidad}`}>
          <span className="existencias-cifra">{numero(l.existencias)}</span> <span>{l.unidad}</span>
        </p>
      </div>
      <div className="acciones-fila">
        <Link className="boton boton-secundario boton-pequeno" to={`/gestion/lotes/${l.id}/etiqueta`}>
          <TagIcon size={18} aria-hidden="true" /> Ver etiqueta
        </Link>
        <button type="button" className="boton boton-secundario boton-pequeno" aria-expanded={abierto}
          onClick={() => setAbierto(!abierto)}>
          <ArrowUpIcon size={18} aria-hidden="true" /> Registrar salida
        </button>
        <Ubicar recurso={recurso} espacios={espacios} categoria="LOTE_EMPACADO" alCambiar={alCambiar} />
      </div>
      {abierto && <Movimiento huertoId={huertoId} recurso={recurso} alGuardar={alCambiar} />}
    </li>
  )
}

export function Caducidad({ lote: l }: Readonly<{ lote: LoteBodega }>) {
  if (!l.caducidadFecha) return <span className="secundario caducidad">{l.avisoCaducidad}</span>
  return (
    <span className="caducidad">
      Caduca el {fecha(l.caducidadFecha)}{' '}
      <span className={`sello sello-caducidad-${l.estadoCaducidad === 'VENCIDA' ? 'vencida' : 'vigente'}`}>
        {l.estadoCaducidad === 'VENCIDA' ? 'Caducado' : 'Vigente'}
      </span>
    </span>
  )
}

// ---------------------------------------------------------------- espacios (HU-033)

function TarjetaEspacio({ espacio: e }: Readonly<{ espacio: EspacioBodega }>) {
  return (
    <li className="tarjeta-espacio" aria-label={`${e.codigo} · ${e.nombre}`}>
      <div className="fila-labor-cabecera">
        <strong>{e.codigo} · {e.nombre}</strong>
        <span className={`sello sello-finalidad-${e.finalidad.toLowerCase()}`}>{e.finalidadEtiqueta}</span>
      </div>
      <span className="secundario"><MapPinIcon size={14} aria-hidden="true" /> {e.ubicacion}</span>
      <ul className="condiciones-espacio" aria-label="Condiciones declaradas">
        {e.condiciones.map((c) => (
          <li key={c.clave} className={c.declarada ? 'declarada' : 'no-declarada'}>
            {c.declarada ? <CheckIcon size={16} aria-hidden="true" /> : <MinusIcon size={16} aria-hidden="true" />}
            <span>{c.enunciado}</span>
            <span className="solo-lectores">{c.declarada ? ': declarada' : ': no declarada'}</span>
          </li>
        ))}
      </ul>
      {e.categorias.length > 0 && (
        <p className="secundario">Admite: {e.categorias.map((c) => CATEGORIAS[c].toLowerCase()).join(', ')}.</p>
      )}
      {e.recursos.length > 0 && (
        <p className="secundario">Contiene: {e.recursos.map((r) => r.nombre).join(', ')}.</p>
      )}
    </li>
  )
}

function NuevoEspacio({ huertoId, alGuardar }: Readonly<{ huertoId: number; alGuardar: () => void }>) {
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [v, setV] = useState({ codigo: '', nombre: '', finalidad: '' as Finalidad | '', ubicacion: '' })
  const [condiciones, setCondiciones] = useState<Record<string, boolean>>({})
  const [categorias, setCategorias] = useState<CategoriaRecurso[]>([])
  const politica = v.finalidad ? FINALIDADES[v.finalidad] : null

  function elegirFinalidad(f: Finalidad | '') {
    setV({ ...v, finalidad: f })
    setCondiciones({})
    setCategorias(f ? FINALIDADES[f].categorias : [])
  }

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    const r = await envio.enviar(() => api.post(`/api/huertos/${huertoId}/espacios`, {
      ...v, finalidad: v.finalidad || null, condiciones, categorias,
    }), 'Espacio registrado.')
    if (r) {
      setV({ codigo: '', nombre: '', finalidad: '', ubicacion: '' })
      setCondiciones({})
      setCategorias([])
      alGuardar()
    }
  }

  return (
    <form ref={formulario} className="formulario subformulario" onSubmit={guardar} noValidate aria-labelledby="titulo-nuevo-espacio">
      <h3 id="titulo-nuevo-espacio"><PlusIcon size={20} aria-hidden="true" /> Registrar un espacio</h3>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Código" obligatorio error={envio.errorDe('codigo')} ayuda="Corto y único en el huerto, por ejemplo B1.">
          {(p) => <input {...p} data-campo="codigo" className="control" maxLength={40} value={v.codigo}
            onChange={(e) => setV({ ...v, codigo: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Nombre" obligatorio error={envio.errorDe('nombre')}>
          {(p) => <input {...p} data-campo="nombre" className="control" maxLength={120} value={v.nombre}
            onChange={(e) => setV({ ...v, nombre: e.target.value })} />}
        </Campo>
        <Campo etiqueta="Finalidad" obligatorio error={envio.errorDe('finalidad')}>
          {(p) => (
            <select {...p} data-campo="finalidad" className="control" value={v.finalidad}
              onChange={(e) => elegirFinalidad(e.target.value as Finalidad | '')}>
              <option value="">Selecciona…</option>
              {(Object.keys(FINALIDADES) as Finalidad[]).map((f) => <option key={f} value={f}>{FINALIDADES[f].etiqueta}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Ubicación" obligatorio error={envio.errorDe('ubicacion')} ayuda="Dónde está, por ejemplo «Cuarto junto a la casa comunal».">
          {(p) => <input {...p} data-campo="ubicacion" className="control" maxLength={500} value={v.ubicacion}
            onChange={(e) => setV({ ...v, ubicacion: e.target.value })} />}
        </Campo>
      </div>
      {politica && (
        <div className="rejilla">
          <fieldset className="grupo-casillas" aria-describedby={envio.errorDe('condiciones') ? 'error-condiciones' : undefined}>
            <legend>Condiciones que se cumplen</legend>
            {politica.condiciones.map((c, i) => (
              <label key={c} className="casilla">
                <input type="checkbox" data-campo={i === 0 ? 'condiciones' : undefined} checked={!!condiciones[c]}
                  onChange={(e) => setCondiciones({ ...condiciones, [c]: e.target.checked })} />
                <span>{CONDICIONES[c]}</span>
              </label>
            ))}
            {envio.errorDe('condiciones') && <p id="error-condiciones" className="campo-error">{envio.errorDe('condiciones')}</p>}
          </fieldset>
          {politica.categorias.length > 0 ? (
            <fieldset className="grupo-casillas">
              <legend>Qué admite</legend>
              {politica.categorias.map((c, i) => (
                <label key={c} className="casilla">
                  <input type="checkbox" data-campo={i === 0 ? 'categorias' : undefined} checked={categorias.includes(c)}
                    onChange={(e) => setCategorias(e.target.checked ? [...categorias, c] : categorias.filter((x) => x !== c))} />
                  <span>{CATEGORIAS[c]}</span>
                </label>
              ))}
              {envio.errorDe('categorias') && <p className="campo-error">{envio.errorDe('categorias')}</p>}
            </fieldset>
          ) : (
            <p className="secundario">El área de secado es un espacio de proceso: no guarda recursos de inventario.</p>
          )}
        </div>
      )}
      <div className="acciones-fila">
        <BotonEnviar enviando={envio.enviando} icono={<PlusIcon size={18} aria-hidden="true" />}>Registrar espacio</BotonEnviar>
        <AvisoExito>{envio.exito}</AvisoExito>
      </div>
    </form>
  )
}
