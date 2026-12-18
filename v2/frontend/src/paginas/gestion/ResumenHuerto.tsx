import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { CalendarCheckIcon, CalendarPlusIcon, NotebookIcon, PlantIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { Cultivo, HuertoGestion, LaborPlanificada, Zona } from '../../api/tipos'
import { AvisoError } from '../../componentes/Estado'
import { ESTADOS_FICHA } from './ficha'

const fechaLarga = (iso: string) =>
  new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { weekday: 'long', day: 'numeric', month: 'long' })

type Estado<T> = { estado: 'cargando' } | { estado: 'correcto'; datos: T } | { estado: 'error'; mensaje: string }

function useConsulta<T>(ruta: string) {
  const [estado, setEstado] = useState<Estado<T>>({ estado: 'cargando' })
  const [intento, setIntento] = useState(0)
  useEffect(() => {
    let vigente = true
    setEstado({ estado: 'cargando' })
    api.get<T>(ruta)
      .then((datos) => { if (vigente) setEstado({ estado: 'correcto', datos }) })
      .catch((e) => { if (vigente) setEstado({ estado: 'error', mensaje: mensajeDe(e) }) })
    return () => { vigente = false }
  }, [ruta, intento])
  return { estado, reintentar: () => setIntento((n) => n + 1) }
}

function ErrorConsulta({ mensaje, seccion, reintentar }: Readonly<{ mensaje: string; seccion: string; reintentar: () => void }>) {
  return <>
    <AvisoError titulo={seccion}>{mensaje}</AvisoError>
    <button type="button" className="boton boton-secundario boton-pequeno" onClick={reintentar}>
      Reintentar {seccion.toLowerCase()}
    </button>
  </>
}

/**
 * Resumen del huerto para su líder (REDISENO §5, trabajo): estado de la revisión y de la publicación, próxima labor
 * con su acción y lo que crece, antes de los formularios de la ficha. Un dato que no carga no bloquea la pantalla.
 */
export function ResumenHuerto({ huerto }: Readonly<{ huerto: HuertoGestion }>) {
  return <ResumenDatos key={huerto.id} huerto={huerto} />
}

function ResumenDatos({ huerto }: Readonly<{ huerto: HuertoGestion }>) {
  const agenda = useConsulta<LaborPlanificada[]>(`/api/huertos/${huerto.id}/agenda`)
  const cultivos = useConsulta<Cultivo[]>(`/api/huertos/${huerto.id}/cultivos`)
  const zonas = useConsulta<Zona[]>(`/api/huertos/${huerto.id}/zonas`)
  const proxima = agenda.estado.estado === 'correcto'
    ? agenda.estado.datos.slice().sort((a, b) => a.fechaPrevista.localeCompare(b.fechaPrevista))[0] : undefined
  const zonasCultivo = zonas.estado.estado === 'correcto' ? zonas.estado.datos.filter((z) => z.tipo === 'CULTIVO').length : null
  const cantidad = cultivos.estado.estado === 'correcto' ? cultivos.estado.datos.length : null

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
          {agenda.estado.estado === 'error' && (
            <ErrorConsulta mensaje={agenda.estado.mensaje} seccion="Agenda" reintentar={agenda.reintentar} />
          )}
          {agenda.estado.estado === 'cargando' && <p className="resumen-valor secundario">Cargando…</p>}
          {agenda.estado.estado === 'correcto' && proxima && (
            <>
              <p className="resumen-valor">{proxima.labor}</p>
              <p className="secundario con-icono">
                <CalendarCheckIcon size={18} aria-hidden="true" />
                {fechaLarga(proxima.fechaPrevista)}
              </p>
            </>
          )}
          {agenda.estado.estado === 'correcto' && !proxima && <p className="resumen-valor">Sin labores planificadas</p>}
          <Link className="enlace-accion" to="/gestion/agenda">
            {agenda.estado.estado !== 'correcto' || proxima ? 'Ver la agenda' : 'Planificar una labor'}
          </Link>
        </article>

        <article className="resumen-tarjeta">
          <p className="resumen-rotulo">Lo que crece</p>
          <p className="resumen-valor">
            <span className="cifra">{cantidad ?? '–'}</span> {cantidad === 1 ? 'cultivo' : 'cultivos'}
            {' '}en <span className="cifra">{zonasCultivo ?? '–'}</span> {zonasCultivo === 1 ? 'zona' : 'zonas'}
          </p>
          {cultivos.estado.estado === 'error' && <ErrorConsulta mensaje={cultivos.estado.mensaje} seccion="Cultivos" reintentar={cultivos.reintentar} />}
          {zonas.estado.estado === 'error' && <ErrorConsulta mensaje={zonas.estado.mensaje} seccion="Zonas" reintentar={zonas.reintentar} />}
          <p className="secundario">Cada cultivo lleva su bitácora de siembras.</p>
          <Link className="enlace-accion" to="/gestion/cultivos">Ver cultivos</Link>
        </article>
      </div>

      <div className="acciones resumen-acciones">
        <Link className="boton" to="/gestion/bitacora">
          <NotebookIcon size={20} aria-hidden="true" />
          Registrar actividad
        </Link>
        <Link className="boton boton-secundario" to="/gestion/agenda">
          <CalendarPlusIcon size={20} aria-hidden="true" />
          Planificar labor
        </Link>
        <Link className="boton boton-secundario" to="/gestion/plantas">
          <PlantIcon size={20} aria-hidden="true" />
          Fichas de plantas
        </Link>
      </div>
    </section>
  )
}
