import { useCallback, useEffect, useMemo, useRef, useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { CheckIcon, FloppyDiskIcon, PencilSimpleIcon, PlusIcon, TrashIcon, TreeStructureIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { HuertoGestion, ParteCroquis, TipoCerca, TipoHuerto, TipoZona, Zona } from '../../api/tipos'
import { AvisoError, AvisoExito, Cargando } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'
import { DISENOS } from './catalogos'
import { guardarFicha, resultadoGuardado, TIPOS_CERCA, TIPOS_HUERTO, TIPOS_ZONA } from './ficha'

interface ParteEditable {
  clave: string
  existente: boolean
  codigo: string
  nombre: string
  tipo: TipoZona
  x: string
  y: string
  ancho: string
  largo: string
}

const PREFIJO: Record<TipoZona, string> = { CULTIVO: 'Z', CAMINO: 'C', CERCA: 'CE', BODEGA: 'B' }

const desdeZona = (z: Zona): ParteEditable => ({
  clave: `z${z.id}`,
  existente: true,
  codigo: z.codigo,
  nombre: z.nombre ?? '',
  tipo: z.tipo,
  x: String(z.geometria.x),
  y: String(z.geometria.z),
  ancho: String(z.geometria.ancho),
  largo: String(z.geometria.largo),
})

const num = (v: string) => (v.trim() === '' ? Number.NaN : Number(v))

/**
 * HU-025: el líder indica el tipo de huerto, la cerca y las partes de su croquis (posición y medidas en metros).
 * Guardar crea una revisión; retirar una zona con cultivos activos exige reasignarlos antes (MSG-31).
 */
export function Distribucion({ huerto, alGuardar }: Readonly<{ huerto: HuertoGestion; alGuardar: (h: HuertoGestion) => void }>) {
  const [zonas, setZonas] = useState<Zona[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  // El configurador se vuelve a montar con la revisión nueva: el aviso de éxito vive aquí para no perderse.
  const [aviso, setAviso] = useState<string | null>(null)

  const cargar = useCallback(() => {
    api.get<Zona[]>(`/api/huertos/${huerto.id}/zonas`).then(setZonas).catch((e) => setError(mensajeDe(e)))
  }, [huerto.id])
  useEffect(cargar, [cargar])

  return (
    <section className="seccion" aria-labelledby="titulo-distribucion">
      <h2 id="titulo-distribucion" className="titulo-seccion">
        <TreeStructureIcon size={24} aria-hidden="true" />
        Distribución del huerto
      </h2>
      <AvisoError>{error}</AvisoError>
      {zonas === null && !error && <Cargando lineas={3} />}
      {zonas && (
        <Configurador
          key={`${huerto.revision}-${zonas.length}`}
          huerto={huerto}
          zonas={zonas}
          alGuardar={(h, mensaje) => { setAviso(mensaje); alGuardar(h); cargar() }}
          alEditar={() => setAviso(null)}
        />
      )}
      <AvisoExito>{aviso}</AvisoExito>
    </section>
  )
}

function Configurador({ huerto, zonas, alGuardar, alEditar }: Readonly<{
  huerto: HuertoGestion
  zonas: Zona[]
  alGuardar: (h: HuertoGestion, mensaje: string) => void
  alEditar: () => void
}>) {
  const [tipoHuerto, setTipoHuerto] = useState<TipoHuerto | ''>(huerto.tipoHuerto ?? '')
  const [tipoCerca, setTipoCerca] = useState<TipoCerca | ''>(huerto.tipoCerca ?? '')
  const [plantilla, setPlantilla] = useState(huerto.plantilla ?? '')
  const [partes, setPartes] = useState<ParteEditable[]>(() => zonas.map(desdeZona))
  // Parte en edición: se resalta en el plano y en la lista (REDISENO §5: plano, lista e inspector sincronizados).
  const [activa, setActiva] = useState<string | null>(null)
  const contador = useRef(0)
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)

  function cambiar(clave: string, campo: keyof ParteEditable, valor: string) {
    setPartes((lista) => lista.map((p) => (p.clave === clave ? { ...p, [campo]: valor } : p)))
  }

  /** Abre una parte en el inspector y lleva el foco a su primer campo editable. */
  function editar(clave: string) {
    setActiva(clave)
    requestAnimationFrame(() => {
      document.getElementById(`parte-${clave}`)?.querySelector<HTMLElement>('input:not([readonly]), select')?.focus()
    })
  }

  function agregar() {
    const usados = new Set(partes.map((p) => p.codigo))
    let n = partes.filter((p) => p.tipo === 'CULTIVO').length + 1
    while (usados.has(`Z${n}`)) n += 1
    contador.current += 1
    const clave = `nueva-${contador.current}`
    setPartes([...partes, {
      clave, existente: false, codigo: `Z${n}`, nombre: '', tipo: 'CULTIVO',
      x: '0', y: '0', ancho: '2', largo: '1',
    }])
    editar(clave)
  }

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    alEditar()
    let mensaje = ''
    const r = await envio.enviar(async () => {
      const nuevo = await guardarFicha(huerto, {
        tipoHuerto: tipoHuerto || null,
        tipoCerca: tipoCerca || null,
        plantilla: plantilla.trim() || null,
        partes: partes.map((p): ParteCroquis => ({
          codigo: p.codigo.trim(),
          nombre: p.nombre.trim() || null,
          tipo: p.tipo,
          x: num(p.x),
          y: num(p.y),
          ancho: num(p.ancho),
          largo: num(p.largo),
        })),
      })
      mensaje = resultadoGuardado(huerto, nuevo, 'Distribución guardada')
      return nuevo
    }, 'Distribución guardada.')
    if (r) alGuardar(r, mensaje)
  }

  const conCultivos = envio.error?.startsWith('Reasigna')

  return (
    <form ref={formulario} className="formulario" onSubmit={guardar} noValidate aria-describedby="ayuda-distribucion">
      <p id="ayuda-distribucion" className="secundario">
        Indica cada parte de tu croquis con su centro (x, y) y sus medidas en metros. La escena 3D pública se arma con
        la revisión que valide el MSP.
      </p>
      <AvisoError>
        {envio.errorGeneral && (
          <>
            {envio.errorGeneral}
            {conCultivos && <> Cámbialos de zona en la pestaña <Link to="/gestion/cultivos">Cultivos</Link>.</>}
          </>
        )}
      </AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Tipo de huerto" error={envio.errorDe('tipoHuerto')}>
          {(p) => (
            <select {...p} data-campo="tipoHuerto" className="control" value={tipoHuerto}
              onChange={(e) => setTipoHuerto(e.target.value as TipoHuerto | '')}>
              <option value="">Sin indicar</option>
              {TIPOS_HUERTO.map((t) => <option key={t.valor} value={t.valor}>{t.etiqueta}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Tipo de cerca" error={envio.errorDe('tipoCerca')}>
          {(p) => (
            <select {...p} data-campo="tipoCerca" className="control" value={tipoCerca}
              onChange={(e) => setTipoCerca(e.target.value as TipoCerca | '')}>
              <option value="">Sin indicar</option>
              {TIPOS_CERCA.map((t) => <option key={t.valor} value={t.valor}>{t.etiqueta}</option>)}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Diseño del croquis" ayuda="Por ejemplo, camellones, terrazas o maceteros." className="ancho-completo">
          {(p) => (
            <>
              <input {...p} className="control" value={plantilla} onChange={(e) => setPlantilla(e.target.value)}
                list="lista-plantillas" maxLength={80} />
              <datalist id="lista-plantillas">
                {DISENOS.map((d) => <option key={d} value={d} />)}
              </datalist>
            </>
          )}
        </Campo>
      </div>

      <div className="distribucion-cuerpo">
      <VistaCroquis partes={partes} activa={activa} alElegir={editar} />

      <fieldset className="partes-croquis" data-campo="partes" tabIndex={-1}>
        <legend>Partes del croquis ({partes.length})</legend>
        {envio.errorDe('partes') && <p className="campo-error" role="alert">{envio.errorDe('partes')}
          {conCultivos && <> Cámbialos de zona en la pestaña <Link to="/gestion/cultivos">Cultivos</Link>.</>}</p>}
        <ol className="lista-partes">
          {partes.map((p) => (
            <li key={p.clave} id={`parte-${p.clave}`} className={`parte parte-${p.tipo.toLowerCase()}${activa === p.clave ? ' activa' : ''}`}>
              {activa !== p.clave ? (
                <div className="parte-resumen">
                  <span className="parte-codigo">{p.codigo || 'Sin código'}</span>
                  <span className="parte-detalle">
                    <strong>{p.nombre || TIPOS_ZONA.find((t) => t.valor === p.tipo)?.etiqueta}</strong>
                    <span className="secundario cifra">
                      {TIPOS_ZONA.find((t) => t.valor === p.tipo)?.etiqueta} · {p.ancho} × {p.largo} m · centro ({p.x}, {p.y})
                    </span>
                  </span>
                  <button type="button" className="boton boton-secundario boton-pequeno" aria-expanded={false}
                    aria-controls={`parte-${p.clave}`} onClick={() => editar(p.clave)}
                    aria-label={`Editar la parte ${p.codigo || 'sin código'}`}>
                    <PencilSimpleIcon size={18} aria-hidden="true" />
                    Editar
                  </button>
                </div>
              ) : (
              <>
              <div className="parte-campos">
                <label>
                  <span>Código</span>
                  <input className="control" value={p.codigo} maxLength={20} readOnly={p.existente}
                    onChange={(e) => cambiar(p.clave, 'codigo', e.target.value.toUpperCase())} />
                </label>
                <label className="parte-nombre">
                  <span>Nombre</span>
                  <input className="control" value={p.nombre} maxLength={120}
                    onChange={(e) => cambiar(p.clave, 'nombre', e.target.value)} />
                </label>
                <label>
                  <span>Tipo</span>
                  <select className="control" value={p.tipo} onChange={(e) => {
                    const tipo = e.target.value as TipoZona
                    cambiar(p.clave, 'tipo', tipo)
                    if (!p.existente && p.codigo.startsWith(PREFIJO[p.tipo])) {
                      cambiar(p.clave, 'codigo', `${PREFIJO[tipo]}${p.codigo.slice(PREFIJO[p.tipo].length)}`)
                    }
                  }}>
                    {TIPOS_ZONA.map((t) => <option key={t.valor} value={t.valor}>{t.etiqueta}</option>)}
                  </select>
                </label>
                {(['x', 'y', 'ancho', 'largo'] as const).map((k) => (
                  <label key={k} className="parte-numero">
                    <span>{k === 'x' || k === 'y' ? `${k} (m)` : `${k[0].toUpperCase()}${k.slice(1)} (m)`}</span>
                    <input className="control" type="number" step="0.1" inputMode="decimal"
                      min={k === 'ancho' || k === 'largo' ? 0.1 : undefined}
                      value={p[k]} onChange={(e) => cambiar(p.clave, k, e.target.value)} />
                  </label>
                ))}
              </div>
              <button type="button" className="boton boton-pequeno" onClick={() => setActiva(null)}>
                <CheckIcon size={18} aria-hidden="true" />
                Listo
              </button>
              </>
              )}
              <button type="button" className="boton boton-secundario boton-pequeno"
                onClick={() => { setPartes(partes.filter((x) => x.clave !== p.clave)); if (activa === p.clave) setActiva(null) }}
                aria-label={`Retirar la parte ${p.codigo || 'sin código'}`}>
                <TrashIcon size={18} aria-hidden="true" />
                Retirar
              </button>
            </li>
          ))}
        </ol>
        <button type="button" className="boton boton-secundario boton-pequeno" onClick={agregar}>
          <PlusIcon size={18} aria-hidden="true" />
          Agregar parte
        </button>
      </fieldset>
      </div>

      <div>
        <BotonEnviar enviando={envio.enviando} icono={<FloppyDiskIcon size={20} aria-hidden="true" />}>
          Guardar distribución
        </BotonEnviar>
      </div>
    </form>
  )
}

/** Plano del croquis visto desde arriba; la lista de partes es su alternativa textual. */
function VistaCroquis({ partes, activa, alElegir }: Readonly<{
  partes: ParteEditable[]
  activa: string | null
  alElegir: (clave: string) => void
}>) {
  const validas = useMemo(() => partes
    .map((p) => ({ ...p, nx: num(p.x), ny: num(p.y), na: num(p.ancho), nl: num(p.largo) }))
    .filter((p) => [p.nx, p.ny, p.na, p.nl].every(Number.isFinite) && p.na > 0 && p.nl > 0), [partes])

  if (validas.length === 0) {
    return <p className="croquis-vacio secundario">Agrega partes para ver el croquis.</p>
  }
  const minX = Math.min(...validas.map((p) => p.nx - p.na / 2)) - 0.5
  const maxX = Math.max(...validas.map((p) => p.nx + p.na / 2)) + 0.5
  const minY = Math.min(...validas.map((p) => p.ny - p.nl / 2)) - 0.5
  const maxY = Math.max(...validas.map((p) => p.ny + p.nl / 2)) + 0.5
  const ancho = maxX - minX
  const alto = maxY - minY
  const letra = Math.max(ancho, alto) / 28

  return (
    <figure className="croquis">
      <svg viewBox={`${minX} ${minY} ${ancho} ${alto}`} role="img"
        aria-label={`Croquis con ${validas.length} ${validas.length === 1 ? 'parte' : 'partes'}, visto desde arriba`}>
        <rect x={minX} y={minY} width={ancho} height={alto} className="croquis-terreno" />
        {validas.map((p) => (
          // El plano es apoyo visual: con teclado se edita en la lista, que es su alternativa completa.
          <g key={p.clave} data-clave={p.clave} className={`croquis-${p.tipo.toLowerCase()}${activa === p.clave ? ' activa' : ''}`}
            onClick={() => alElegir(p.clave)}>
            <rect x={p.nx - p.na / 2} y={p.ny - p.nl / 2} width={p.na} height={p.nl} />
            {/* Las partes delgadas (cercas) no llevan rótulo: no cabe y la lista las nombra. */}
            {Math.min(p.na, p.nl) >= letra * 1.4 && (
              <text x={p.nx} y={p.ny} fontSize={letra} textAnchor="middle" dominantBaseline="central">{p.codigo}</text>
            )}
          </g>
        ))}
      </svg>
      <figcaption className="leyenda">
        {TIPOS_ZONA.map((t) => (
          <span key={t.valor}><span className={`leyenda-muestra croquis-muestra-${t.valor.toLowerCase()}`} aria-hidden="true" />{t.etiqueta}</span>
        ))}
      </figcaption>
    </figure>
  )
}
