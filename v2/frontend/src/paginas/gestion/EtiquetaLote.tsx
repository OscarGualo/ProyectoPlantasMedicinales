import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { ArrowLeftIcon, PrinterIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { EtiquetaLote as Etiqueta } from '../../api/tipos'
import { AvisoError, AvisoInfo, Cargando } from '../../componentes/Estado'
import { dato } from '../../componentes/Procedencia'
import { Caducidad } from './Bodega'

const fecha = (iso: string) => new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { dateStyle: 'long' })
const numero = (n: number) => n.toLocaleString('es-EC', { maximumFractionDigits: 3 })
const PARTES: Record<string, string> = { HOJAS: 'Hojas', FLORES: 'Flores', FRUTOS: 'Frutos', SEMILLAS: 'Semillas', RAICES: 'Raíces' }

/**
 * Etiqueta de un lote (HU-063, RV2-14): los datos del lote los registra el líder; los datos medicinales vienen,
 * de solo lectura, de la versión de ficha con que se empacó, aunque el catálogo tenga otra más reciente.
 */
export function EtiquetaLote() {
  const { id } = useParams()
  const [e, setE] = useState<Etiqueta | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let vigente = true
    api.get<Etiqueta>(`/api/lotes/${id}/etiqueta`)
      .then((r) => { if (vigente) setE(r) })
      .catch((error_) => { if (vigente) setError(mensajeDe(error_)) })
    return () => { vigente = false }
  }, [id])

  if (error) return <AvisoError>{error}</AvisoError>
  if (!e) return <Cargando texto="Cargando la etiqueta…" />
  const l = e.lote
  const cita = [e.fuente, e.fuenteInstitucion, e.fuenteAnio].filter(Boolean).join(', ')

  return (
    <section className="seccion" aria-labelledby="titulo-etiqueta-lote">
      <div className="cabecera-seccion no-imprimir">
        <h2 id="titulo-etiqueta-lote" className="titulo-seccion">Etiqueta del lote {l.referencia}</h2>
        <div className="acciones-fila">
          <button type="button" className="boton boton-secundario boton-pequeno" onClick={() => window.print()}>
            <PrinterIcon size={18} aria-hidden="true" /> Imprimir
          </button>
          <Link className="boton boton-secundario boton-pequeno" to="/gestion/bodega">
            <ArrowLeftIcon size={18} aria-hidden="true" /> Volver a la bodega
          </Link>
        </div>
      </div>
      {e.fichaActualizada && (
        <div className="no-imprimir">
          <AvisoInfo>
            El catálogo tiene una versión más reciente de esta ficha. La etiqueta conserva la versión {e.fichaVersion} con
            la que se empacó el lote.
          </AvisoInfo>
        </div>
      )}
      <article className="etiqueta etiqueta-lote" aria-label={`Etiqueta del lote ${l.referencia}`}>
        <header className="etiqueta-cabeza">
          <p className="secundario">{e.huerto} · Lote {l.referencia}</p>
          <h3 className="etiqueta-nombre">{e.nombreComun}</h3>
          <p className="cientifico">{dato(e.nombreCientifico)}</p>
        </header>
        <dl className="campos">
          <div><dt>Contenido</dt><dd>{numero(l.pesoInicial)} {l.unidad}</dd></div>
          <div><dt>Parte usada</dt><dd>{l.origen?.parteCosechada ? PARTES[l.origen.parteCosechada] : dato(null)}</dd></div>
          <div><dt>Cosecha</dt><dd>{l.origen ? fecha(l.origen.cosechaFecha) : dato(null)}</dd></div>
          <div><dt>Empaquetado</dt><dd>{fecha(l.empaquetadoFecha)}</dd></div>
          <div className="ancho-completo"><dt>Caducidad</dt><dd><Caducidad lote={l} /></dd></div>
          <div className="ancho-completo"><dt>Familia</dt><dd>{dato(e.familia)}</dd></div>
          <div className="ancho-completo"><dt>Usos</dt><dd>{dato(e.usos)}</dd></div>
          <div className="ancho-completo"><dt>Advertencias</dt><dd>{dato(e.advertencias)}</dd></div>
          <div className="ancho-completo"><dt>Dosificación</dt><dd>{dato(e.dosificacionEtiqueta)}</dd></div>
        </dl>
        <footer className="etiqueta-pie">
          Datos medicinales de la ficha {e.fichaCodigo}, versión {e.fichaVersion} ({e.fichaVersionReferencia})
          {cita ? <>, según {e.fuenteUrl ? <a href={e.fuenteUrl}>{cita}</a> : cita}</> : null}. No reemplazan la atención de salud.
        </footer>
      </article>
    </section>
  )
}
