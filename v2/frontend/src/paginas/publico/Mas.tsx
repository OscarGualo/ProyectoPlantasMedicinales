import { Link } from 'react-router'
import { BooksIcon, CaretRightIcon } from '@phosphor-icons/react'
import { useSesion } from '../../sesion/ContextoSesion'
import { destinosDe, type Destino } from '../../componentes/destinos'

const COMUNIDAD = new Set(['/foro', '/ranking'])

const FUENTES: Destino = {
  a: '/fuentes',
  texto: 'Fuentes',
  detalle: 'De dónde proviene cada dato: catálogo, lecciones, reglas lunares y mapa.',
  icono: BooksIcon,
  fin: false,
  nivel: 'mas',
}

/**
 * Destinos que no caben en la barra (HU-001 CA-01, HU-Q-19 CA-01): el foro y el ranking de las comunidades, los
 * destinos secundarios del perfil y las fuentes. En celular y tableta es el quinto destino de la barra inferior.
 */
export function Mas() {
  const { sesion } = useSesion()
  const otros = destinosDe(sesion).filter((d) => d.nivel !== 'base')
  const grupos: { titulo: string; destinos: Destino[] }[] = [
    { titulo: 'Comunidades', destinos: otros.filter((d) => COMUNIDAD.has(d.a)) },
    { titulo: 'Tu cuenta', destinos: otros.filter((d) => !COMUNIDAD.has(d.a)) },
    { titulo: 'Sobre la aplicación', destinos: [FUENTES] },
  ]

  return (
    <>
      <header className="bolsa bolsa-compacta">
        <h1>Más</h1>
        <p className="bajada">Los destinos que no caben en la barra: foro, ranking, cuenta y fuentes.</p>
      </header>
      {grupos.filter((g) => g.destinos.length > 0).map((g) => (
        <section key={g.titulo} className="grupo-destinos" aria-labelledby={`grupo-${g.titulo}`}>
          <h2 id={`grupo-${g.titulo}`}>{g.titulo}</h2>
          <ul className="lista-destinos">
            {g.destinos.map(({ a, texto, detalle, icono: Icono }) => (
              <li key={a}>
                <Link to={a}>
                  <Icono size={24} aria-hidden="true" />
                  <span className="destino-texto">
                    <span className="destino-nombre">{texto}</span>
                    <span className="destino-detalle">{detalle}</span>
                  </span>
                  <CaretRightIcon size={20} aria-hidden="true" className="destino-ir" />
                </Link>
              </li>
            ))}
          </ul>
        </section>
      ))}
    </>
  )
}
