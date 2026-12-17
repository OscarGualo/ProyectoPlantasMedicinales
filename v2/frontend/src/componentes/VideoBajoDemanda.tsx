import { useEffect, useRef, useState } from 'react'
import { ClosedCaptioningIcon, PlayIcon } from '@phosphor-icons/react'
import { VIDEOS } from '../datos/medios'

interface Props {
  video: keyof typeof VIDEOS
  /** Nivel del título que acompaña al reproductor. */
  nivelTitulo?: 'h2' | 'h3'
}

function duracion(s: number) {
  return `${Math.floor(s / 60)}:${String(Math.round(s % 60)).padStart(2, '0')}`
}

/**
 * Video que se descarga solo al activarlo (RC-I2-05): antes es una portada ligera con su duración real. Tras
 * pulsar, el reproductor nativo con subtítulos en español; la transcripción y la descripción de lo que se ve quedan
 * junto al video. Sin reproducción automática al cargar la página.
 */
export function VideoBajoDemanda({ video, nivelTitulo: Titulo = 'h3' }: Readonly<Props>) {
  const v = VIDEOS[video]
  const [activo, setActivo] = useState(false)
  // Pista de subtítulos con tipo text/vtt explícito: el servidor de la aplicación no declara ese tipo para .vtt y
  // algunos navegadores descartan la pista sin él. Si la descarga falla, se usa la ruta directa.
  const [pista, setPista] = useState<string | null>(null)
  const reproductor = useRef<HTMLVideoElement>(null)
  const base = `/medios/videos/${v.id}`

  useEffect(() => {
    if (!activo) return
    let url: string | null = null
    let vigente = true
    fetch(`${base}.vtt`)
      .then((r) => (r.ok ? r.text() : Promise.reject(new Error(String(r.status)))))
      .then((texto) => {
        url = URL.createObjectURL(new Blob([texto], { type: 'text/vtt' }))
        if (vigente) setPista(url)
      })
      .catch(() => { if (vigente) setPista(`${base}.vtt`) })
    return () => {
      vigente = false
      if (url) URL.revokeObjectURL(url)
    }
  }, [activo, base])

  return (
    <figure className="video-demanda">
      <Titulo className="video-titulo">{v.titulo}</Titulo>
      <div className="video-marco">
        {activo && pista ? (
          <video
            ref={(el) => {
              reproductor.current = el
              el?.focus()
            }}
            controls
            autoPlay
            playsInline
            preload="metadata"
            width={1280}
            height={720}
            poster={`/medios/videos/${v.portada}.jpg`}
            aria-label={`${v.titulo}. Video sin sonido con subtítulos`}
          >
            <source src={`${base}.webm`} type="video/webm" />
            <source src={`${base}.mp4`} type="video/mp4" />
            <track kind="captions" src={pista} srcLang="es" label="Español" default />
          </video>
        ) : (
          <button type="button" className="video-portada" onClick={() => setActivo(true)} aria-busy={activo}>
            <picture>
              <source type="image/avif" srcSet={`/medios/videos/${v.portada}.avif`} />
              <source type="image/webp" srcSet={`/medios/videos/${v.portada}.webp`} />
              <img src={`/medios/videos/${v.portada}.jpg`} alt="" width={960} height={540} loading="lazy" decoding="async" />
            </picture>
            <span className="video-boton">
              <PlayIcon size={22} weight="fill" aria-hidden="true" />
              <span>
                Ver video · <span className="cifra">{duracion(v.duracion)}</span>
              </span>
            </span>
            <span className="solo-lectores">: {v.titulo}, sin sonido, con subtítulos</span>
          </button>
        )}
      </div>
      <figcaption className="video-pie">
        <span className="con-icono">
          <ClosedCaptioningIcon size={18} aria-hidden="true" />
          Sin sonido · subtítulos en español · {v.credito}
        </span>
        <details className="video-transcripcion">
          <summary>Transcripción y descripción</summary>
          <p>{v.descripcion}</p>
          <ol>
            {v.transcripcion.map((t) => <li key={t}>{t}</li>)}
          </ol>
        </details>
      </figcaption>
    </figure>
  )
}
