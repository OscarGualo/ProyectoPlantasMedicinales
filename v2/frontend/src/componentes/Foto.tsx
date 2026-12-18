import { FOTOS } from '../datos/medios'
import type { IdFoto } from '../datos/medios'

interface Props {
  id: IdFoto
  /** `sizes` del navegador; por defecto, el ancho completo hasta 1280 px. */
  sizes?: string
  /** Solo la imagen dominante inicial se prioriza (LCP); el resto se carga al acercarse. */
  prioridad?: boolean
  /** Sin texto alternativo cuando el título enlazado ya identifica la tarjeta (REDISENO §6). */
  decorativa?: boolean
  className?: string
  /** Muestra el crédito como pie de foto. */
  conPie?: boolean
}

const ANCHOS = [480, 800, 1280]

function srcset(id: string, formato: string) {
  return ANCHOS.map((a) => `/medios/fotos/${id}-${a}.${formato} ${a}w`).join(', ')
}

/**
 * Fotografía ilustrativa de banco libre: AVIF y WebP con JPG de respaldo, dimensiones reservadas y carga diferida.
 * Nunca representa la planta o el huerto de una persona: es una imagen de referencia con su crédito.
 */
export function Foto({ id, sizes = '(min-width: 1280px) 1280px, 100vw', prioridad = false, decorativa = false, className, conPie = false }: Readonly<Props>) {
  const f = FOTOS[id]
  const imagen = (
    <picture>
      <source type="image/avif" srcSet={srcset(id, 'avif')} sizes={sizes} />
      <source type="image/webp" srcSet={srcset(id, 'webp')} sizes={sizes} />
      <img
        src={`/medios/fotos/${id}-800.jpg`}
        srcSet={srcset(id, 'jpg')}
        sizes={sizes}
        width={f.ancho}
        height={f.alto}
        alt={decorativa ? '' : f.alt}
        loading={prioridad ? 'eager' : 'lazy'}
        decoding="async"
        fetchPriority={prioridad ? 'high' : 'auto'}
        style={{ objectPosition: f.foco }}
        className={className}
      />
    </picture>
  )
  if (!conPie) return imagen
  return (
    <figure className="foto-con-pie">
      {imagen}
      <figcaption>
        Imagen ilustrativa · <a href={f.pagina}>{f.credito}</a>
      </figcaption>
    </figure>
  )
}
