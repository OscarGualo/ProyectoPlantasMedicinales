import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { CalendarCheck, CalendarPlus, Notebook, Plant } from '@phosphor-icons/react'
import { api } from '../../api/cliente'
import type { Cultivo, HuertoGestion, LaborPlanificada, Zona } from '../../api/tipos'
import { ESTADOS_FICHA } from './ficha'

const fechaLarga = (iso: string) =>
  new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { weekday: 'long', day: 'numeric', month: 'long' })

interface Datos {
  labores: LaborPlanificada[]
  cultivos: Cultivo[]
  zonas: Zona[]
}

/**
 * Resumen del huerto para su líder (REDISENO §5, trabajo): estado de la revisión y de la publicación, próxima labor
 * con su acción y lo que crece, antes de los formularios de la ficha. Un dato que no carga no bloquea la pantalla.
 */
export function ResumenHuerto({ huerto }: { huerto: HuertoGestion }) {
  const [datos, setDatos] = useState<Datos | null>(null)

  useEffect(() => {
    let vigente = true
    Promise.all([
      api.get<LaborPlanificada[]>(`/api/huertos/${huerto.id}/agenda`).catch(() => []),
      api.get<Cultivo[]>(`/api/huertos/${huerto.id}/cultivos`).catch(() => []),
      api.get<Zona[]>(`/api/huertos/${huerto.id}/zonas`).catch(() => []),
    ]).then(([labores, cultivos, zonas]) => {
      if (vigente) setDatos({ labores, cultivos, zonas })
    })
    return () => { vigente = false }
  }, [huerto.id])

  const proxima = datos?.labores.slice().sort((a, b) => a.fechaPrevista.localeCompare(b.fechaPrevista))[0]
  const zonasCultivo = datos?.zonas.filter((z) => z.tipo === 'CULTIVO').length ?? 0

  return (
    <section className="resumen-huerto" aria-labelledby="titulo-resumen">
      <h2 id="titulo-resumen" className="solo-lectores">Resumen del huerto</h2>
      <div className="resumen-tarjetas">
        <article className="resumen-tarjeta">
          <p className="resumen-rotulo">Ficha del huerto</p>
          <p className="resumen-valor">
            Revisión {huerto.revision} · {ESTADOS_FICHA[huerto.estado].toLowerCase()}
          </p>
          <p className="secundario">
            {huerto.publicado ? 'Visible en el mapa público.' : 'Fuera del mapa público hasta su publicación.'}
          </p>
          <a className="enlace-accion" href="#titulo-revision">Revisión y publicación</a>
        </article>

        <article className="resumen-tarjeta">
          <p className="resumen-rotulo">Próxima labor</p>
          {datos === null ? (
            <p className="resumen-valor secundario">Cargando…</p>
          ) : proxima ? (
            <>
              <p className="resumen-valor">{proxima.labor}</p>
              <p className="secundario con-icono">
                <CalendarCheck size={18} aria-hidden="true" />
                {fechaLarga(proxima.fechaPrevista)}
              </p>
            </>
          ) : (
            <p className="resumen-valor">Sin labores planificadas</p>
          )}
          <Link className="enlace-accion" to="/gestion/agenda">
            {proxima ? 'Ver la agenda' : 'Planificar una labor'}
          </Link>
        </article>

        <article className="resumen-tarjeta">
          <p className="resumen-rotulo">Lo que crece</p>
          <p className="resumen-valor">
            <span className="cifra">{datos?.cultivos.length ?? '–'}</span> {datos?.cultivos.length === 1 ? 'cultivo' : 'cultivos'}
            {' '}en <span className="cifra">{datos ? zonasCultivo : '–'}</span> {zonasCultivo === 1 ? 'zona' : 'zonas'}
          </p>
          <p className="secundario">Cada cultivo lleva su bitácora de siembras.</p>
          <Link className="enlace-accion" to="/gestion/cultivos">Ver cultivos</Link>
        </article>
      </div>

      <div className="acciones resumen-acciones">
        <Link className="boton" to="/gestion/bitacora">
          <Notebook size={20} aria-hidden="true" />
          Registrar actividad
        </Link>
        <Link className="boton boton-secundario" to="/gestion/agenda">
          <CalendarPlus size={20} aria-hidden="true" />
          Planificar labor
        </Link>
        <Link className="boton boton-secundario" to="/gestion/plantas">
          <Plant size={20} aria-hidden="true" />
          Fichas de plantas
        </Link>
      </div>
    </section>
  )
}
