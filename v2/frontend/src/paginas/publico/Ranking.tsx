import { useEffect, useState, type CSSProperties } from 'react'
import { Link } from 'react-router'
import { ArrowDownIcon, ArrowUpIcon, ListNumbersIcon, TrophyIcon, UsersThreeIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import { etiquetaCausa, useLeccionesPorVersion } from '../../api/juego'
import type { AjustePublico, CampanaPublica, FilaRanking, RankingVista } from '../../api/tipos'
import { practicaDe } from '../../datos/practicas'
import { AvisoError, Esqueleto, Vacio } from '../../componentes/Estado'

const dia = (iso: string) =>
  new Date(`${iso}T12:00:00`).toLocaleDateString('es-EC', { day: 'numeric', month: 'long', year: 'numeric' })
const instante = (iso: string) =>
  new Date(iso).toLocaleString('es-EC', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })
const puntos = (n: number) => `${n} ${n === 1 ? 'punto' : 'puntos'}`

/**
 * Ranking público de la campaña (HU-036, HU-067, HU-068): solo huertos publicados con puntos verificados por el
 * MSP, con el criterio de orden y de empates a la vista, el resumen público de cada ajuste y las comunidades por su
 * mejor huerto. No muestra motivos privados ni datos personales.
 */
export function Ranking() {
  const [ranking, setRanking] = useState<RankingVista | null>(null)
  const [campana, setCampana] = useState<CampanaPublica | null>(null)
  const [error, setError] = useState<string | null>(null)
  const lecciones = useLeccionesPorVersion()

  useEffect(() => {
    Promise.all([
      api.get<RankingVista>('/api/publico/ranking'),
      api.get<CampanaPublica>('/api/publico/campanas/vigente'),
    ]).then(([r, c]) => {
      setRanking(r)
      setCampana(c)
    }).catch((e) => setError(mensajeDe(e)))
  }, [])

  const c = ranking?.campana
  return (
    <>
      <header className="bolsa bolsa-compacta">
        <h1>Ranking de huertos</h1>
        <p className="bajada">
          {c ? <>{c.nombre}, del {dia(c.inicio)} al {dia(c.fin)}. </> : null}
          Cuentan solo los puntos de misiones cuyo respaldo verificó el MSP.
        </p>
      </header>

      <AvisoError>{error}</AvisoError>
      {!ranking && !error && (
        <div className="ranking-esqueleto" aria-hidden="true">
          {[0, 1, 2].map((i) => <Esqueleto key={i} alto={72} />)}
        </div>
      )}

      {ranking && (
        <>
          <section className="seccion" aria-labelledby="titulo-huertos-ranking">
            <h2 id="titulo-huertos-ranking" className="titulo-seccion">
              <TrophyIcon size={24} aria-hidden="true" /> Huertos
            </h2>
            <p className="secundario criterio-ranking">{ranking.criterio}</p>
            {ranking.huertos.length === 0 ? (
              <Vacio titulo="Aún no hay huertos con puntos verificados" icono={<TrophyIcon size={28} aria-hidden="true" />}>
                Cuando el MSP verifique el primer hito de un huerto publicado, aparecerá aquí.
              </Vacio>
            ) : (
              <ol className="ranking">
                {ranking.huertos.map((h, i) => <FilaHuerto key={h.huertoId} fila={h} orden={i} />)}
              </ol>
            )}
          </section>

          <section className="seccion" aria-labelledby="titulo-comunidades-ranking">
            <h2 id="titulo-comunidades-ranking" className="titulo-seccion">
              <UsersThreeIcon size={24} aria-hidden="true" /> Comunidades
            </h2>
            <p className="secundario criterio-ranking">{ranking.criterioComunidades}</p>
            {ranking.comunidades.length === 0 ? (
              <Vacio titulo="Aún no hay comunidades en el ranking" icono={<UsersThreeIcon size={28} aria-hidden="true" />} />
            ) : (
              <ol className="ranking ranking-comunidades">
                {ranking.comunidades.map((x) => (
                  <li key={x.comunidadId}>
                    <span className="ranking-posicion" aria-label={`Posición ${x.posicion}`}>{x.posicion}</span>
                    <div className="ranking-nombre">
                      <strong>{x.nombre}</strong>
                      <span className="secundario">Mejor huerto: {x.mejorHuerto}</span>
                    </div>
                    <span className="ranking-puntos">{puntos(x.puntos)}</span>
                  </li>
                ))}
              </ol>
            )}
          </section>
        </>
      )}

      {campana && campana.misiones.length > 0 && (
        <section className="seccion" aria-labelledby="titulo-misiones-campana">
          <h2 id="titulo-misiones-campana" className="titulo-seccion">
            <ListNumbersIcon size={24} aria-hidden="true" /> Misiones de la campaña
          </h2>
          <ol className="misiones-campana">
            {campana.misiones.map((m) => {
              const leccion = lecciones.get(m.leccionVersionId)
              return (
              <li key={m.id}>
                <span className="mision-orden" aria-hidden="true">{m.orden}</span>
                <div>
                  <strong>{m.nombre}</strong>
                  <p className="secundario">{m.proposito}</p>
                  {leccion && (
                    <Link to={`/aprender/${practicaDe(leccion.codigo).slug}`}>Lección: {leccion.titulo}</Link>
                  )}
                </div>
                <span className="ranking-puntos">{puntos(m.puntosHuerto)}</span>
              </li>
              )
            })}
          </ol>
        </section>
      )}
    </>
  )
}

function FilaHuerto({ fila: h, orden }: Readonly<{ fila: FilaRanking; orden: number }>) {
  return (
    <li className="revelar" style={{ '--orden': orden } as CSSProperties}>
      <div className="ranking-fila">
        <span className="ranking-posicion" aria-label={`Posición ${h.posicion}`}>{h.posicion}</span>
        <div className="ranking-nombre">
          <Link to={`/huertos/${h.huertoId}`}><strong>{h.huerto}</strong></Link>
          <span className="secundario">{h.comunidad}</span>
        </div>
        <span className="ranking-puntos">{puntos(h.puntos)}</span>
      </div>
      {h.ajustes.length > 0 && (
        <details className="ajustes-publicos">
          <summary>Cambios de puntaje ({h.ajustes.length})</summary>
          <ul>
            {h.ajustes.map((a) => <FilaAjuste key={`${a.instante}-${a.mision}-${a.causa}`} ajuste={a} />)}
          </ul>
        </details>
      )}
    </li>
  )
}

function FilaAjuste({ ajuste: a }: Readonly<{ ajuste: AjustePublico }>) {
  const sube = a.variacion > 0
  return (
    <li>
      <span className={`variacion ${sube ? 'variacion-sube' : 'variacion-baja'}`}>
        {sube ? <ArrowUpIcon size={16} aria-hidden="true" /> : <ArrowDownIcon size={16} aria-hidden="true" />}
        {sube ? '+' : '−'}{Math.abs(a.variacion)}
      </span>
      <span>
        <strong>{etiquetaCausa(a.causa)}</strong> · {a.mision}
        <span className="secundario"> · de {a.antes} a {a.despues} · {instante(a.instante)} · {a.regla}</span>
      </span>
    </li>
  )
}
