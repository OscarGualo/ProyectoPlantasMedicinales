import { useRef, useState, type SubmitEvent } from 'react'
import { FloppyDiskIcon, MapPinIcon, SquaresFourIcon } from '@phosphor-icons/react'
import type { HuertoGestion } from '../../api/tipos'
import { AvisoError, AvisoExito } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useDatosHuertoGestionado } from './Gestion'
import { useEnvio } from './useEnvio'
import { BotonEnviar } from './BotonEnviar'
import { ABONOS, FUENTES_AGUA, PROVINCIAS, SUELOS, TECNICAS_RIEGO } from './catalogos'
import { guardarFicha, resultadoGuardado } from './ficha'
import { RevisionFicha } from './RevisionFicha'
import { Distribucion } from './Distribucion'
import { ResumenHuerto } from './ResumenHuerto'
import { EnEstaPagina } from '../../componentes/EnEstaPagina'

type Valores = Record<string, string>

const texto = (v: string | number | null | undefined) => (v == null ? '' : String(v))
const nulo = (v: string) => (v.trim() === '' ? null : v.trim())
const numero = (v: string) => (v.trim() === '' ? null : Number(v))

/**
 * Ficha del huerto para su líder: revisión y publicación (HU-005, HU-047 a HU-050), ubicación (HU-003),
 * características (HU-004) y distribución del croquis (HU-025). Cada guardado crea una revisión nueva.
 */
export function GestionHuerto() {
  const { huerto, actualizarHuerto } = useDatosHuertoGestionado()

  return (
    <>
      <ResumenHuerto huerto={huerto} />
      <EnEstaPagina apartados={[
        { id: 'titulo-revision', texto: 'Revisión y publicación' },
        { id: 'titulo-ubicacion', texto: 'Ubicación' },
        { id: 'titulo-caracteristicas', texto: 'Características' },
        { id: 'titulo-distribucion', texto: 'Distribución' },
      ]} />
      <RevisionFicha huerto={huerto} alCambiar={actualizarHuerto} />
      <Ubicacion huerto={huerto} alGuardar={actualizarHuerto} />
      <Caracteristicas huerto={huerto} alGuardar={actualizarHuerto} />
      <Distribucion huerto={huerto} alGuardar={actualizarHuerto} />
    </>
  )
}

interface PropsSeccion {
  huerto: HuertoGestion
  alGuardar: (h: HuertoGestion) => void
}

function Ubicacion({ huerto, alGuardar }: Readonly<PropsSeccion>) {
  const [v, setV] = useState<Valores>({
    provincia: texto(huerto.provincia),
    parroquia: texto(huerto.parroquia),
    direccion: texto(huerto.direccion),
    latitud: texto(huerto.latitud),
    longitud: texto(huerto.longitud),
  })
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const cambiar = (k: string) => (e: { target: { value: string } }) => setV({ ...v, [k]: e.target.value })

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    let mensaje = ''
    const r = await envio.enviar(async () => {
      const nuevo = await guardarFicha(huerto, {
        provincia: nulo(v.provincia),
        parroquia: nulo(v.parroquia),
        direccion: nulo(v.direccion),
        latitud: numero(v.latitud),
        longitud: numero(v.longitud),
      })
      mensaje = resultadoGuardado(huerto, nuevo, 'Ubicación guardada')
      return nuevo
    }, 'Ubicación guardada.')
    if (r) {
      alGuardar(r)
      envio.mostrarExito(mensaje)
    }
  }

  // MSG-06 se refiere al par de coordenadas: se muestra bajo la latitud y ambas quedan marcadas.
  const errorCoordenadas = envio.errorDe('coordenadas')

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} aria-labelledby="titulo-ubicacion" noValidate>
      <h2 id="titulo-ubicacion" className="titulo-seccion">
        <MapPinIcon size={24} aria-hidden="true" />
        Ubicación
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Provincia" error={envio.errorDe('provincia')}>
          {(p) => (
            <select {...p} data-campo="provincia" className="control" value={v.provincia} onChange={cambiar('provincia')}>
              <option value="">Selecciona…</option>
              {PROVINCIAS.map((pr) => (
                <option key={pr}>{pr}</option>
              ))}
            </select>
          )}
        </Campo>
        <Campo etiqueta="Parroquia" error={envio.errorDe('parroquia')}>
          {(p) => (
            <input {...p} data-campo="parroquia" className="control" value={v.parroquia} onChange={cambiar('parroquia')} maxLength={120} />
          )}
        </Campo>
        <Campo etiqueta="Dirección" className="ancho-completo">
          {(p) => (
            <input
              {...p} className="control" value={v.direccion} onChange={cambiar('direccion')} maxLength={250}
              autoComplete="street-address"
            />
          )}
        </Campo>
        <Campo etiqueta="Latitud" error={errorCoordenadas} ayuda="Entre -90 y 90. Ejemplo: -0.2">
          {(p) => (
            <input
              {...p} data-campo="coordenadas" className="control" type="number" step="any" inputMode="decimal"
              value={v.latitud} onChange={cambiar('latitud')}
            />
          )}
        </Campo>
        <Campo etiqueta="Longitud" ayuda="Entre -180 y 180. Ejemplo: -78.5">
          {(p) => (
            <input
              {...p} aria-invalid={Boolean(errorCoordenadas)} className="control" type="number" step="any"
              inputMode="decimal" value={v.longitud} onChange={cambiar('longitud')}
            />
          )}
        </Campo>
      </div>
      <AvisoExito>{envio.exito}</AvisoExito>
      <div>
        <BotonEnviar enviando={envio.enviando} icono={<FloppyDiskIcon size={20} aria-hidden="true" />}>
          Guardar ubicación
        </BotonEnviar>
      </div>
    </form>
  )
}

function Caracteristicas({ huerto, alGuardar }: Readonly<PropsSeccion>) {
  const [v, setV] = useState<Valores>({
    nombre: texto(huerto.nombre),
    descripcion: texto(huerto.descripcion),
    superficieM2: texto(huerto.superficieM2),
    tipoSuelo: texto(huerto.tipoSuelo),
    fuenteAgua: texto(huerto.fuenteAgua),
    tecnicaRiego: texto(huerto.tecnicaRiego),
    tipoAbono: texto(huerto.tipoAbono),
  })
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const cambiar = (k: string) => (e: { target: { value: string } }) => setV({ ...v, [k]: e.target.value })

  async function guardar(e: SubmitEvent) {
    e.preventDefault()
    let mensaje = ''
    const r = await envio.enviar(async () => {
      const nuevo = await guardarFicha(huerto, {
        nombre: v.nombre,
        descripcion: nulo(v.descripcion),
        superficieM2: numero(v.superficieM2),
        tipoSuelo: nulo(v.tipoSuelo),
        fuenteAgua: nulo(v.fuenteAgua),
        tecnicaRiego: nulo(v.tecnicaRiego),
        tipoAbono: nulo(v.tipoAbono),
      })
      mensaje = resultadoGuardado(huerto, nuevo, 'Características guardadas')
      return nuevo
    }, 'Características guardadas.')
    if (r) {
      alGuardar(r)
      envio.mostrarExito(mensaje)
    }
  }

  const conSugerencias = (k: string, etiqueta: string, opciones: string[]) => (
    <Campo etiqueta={etiqueta} ayuda="Elige una sugerencia o escribe otra.">
      {(p) => (
        <>
          <input {...p} className="control" value={v[k]} onChange={cambiar(k)} list={`lista-${k}`} maxLength={80} />
          <datalist id={`lista-${k}`}>
            {opciones.map((o) => (
              <option key={o} value={o} />
            ))}
          </datalist>
        </>
      )}
    </Campo>
  )

  return (
    <form ref={formulario} className="formulario seccion" onSubmit={guardar} aria-labelledby="titulo-caracteristicas" noValidate>
      <h2 id="titulo-caracteristicas" className="titulo-seccion">
        <SquaresFourIcon size={24} aria-hidden="true" />
        Características
      </h2>
      <AvisoError>{envio.errorGeneral}</AvisoError>
      <div className="rejilla">
        <Campo etiqueta="Nombre" obligatorio error={envio.errorDe('nombre')} className="ancho-completo">
          {(p) => (
            <input {...p} data-campo="nombre" className="control" value={v.nombre} onChange={cambiar('nombre')} maxLength={150} />
          )}
        </Campo>
        <Campo etiqueta="Descripción" className="ancho-completo">
          {(p) => (
            <textarea {...p} className="control" value={v.descripcion} onChange={cambiar('descripcion')} rows={3} maxLength={2000} />
          )}
        </Campo>
        <Campo etiqueta="Superficie (m²)" error={envio.errorDe('superficieM2')} ayuda="Número mayor o igual a 0.">
          {(p) => (
            <input
              {...p} data-campo="superficieM2" className="control" type="number" step="any" min={0}
              inputMode="decimal" value={v.superficieM2} onChange={cambiar('superficieM2')}
            />
          )}
        </Campo>
        {conSugerencias('tipoSuelo', 'Tipo de suelo', SUELOS)}
        {conSugerencias('fuenteAgua', 'Fuente de agua', FUENTES_AGUA)}
        {conSugerencias('tecnicaRiego', 'Técnica de riego', TECNICAS_RIEGO)}
        {conSugerencias('tipoAbono', 'Tipo de abono', ABONOS)}
      </div>
      <AvisoExito>{envio.exito}</AvisoExito>
      <div>
        <BotonEnviar enviando={envio.enviando} icono={<FloppyDiskIcon size={20} aria-hidden="true" />}>
          Guardar características
        </BotonEnviar>
      </div>
    </form>
  )
}
