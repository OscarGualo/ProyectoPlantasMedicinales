// Cliente HTTP común (doc 06 §8.2): envía la cookie de sesión, agrega el token CSRF y convierte las
// respuestas de error {codigo, mensaje, campo} en ErrorApi. La interfaz ayuda, pero el servidor valida.

export class ErrorApi extends Error {
  readonly codigo: string
  readonly campo: string | null
  readonly estado: number

  constructor(estado: number, codigo: string, mensaje: string, campo: string | null) {
    super(mensaje)
    this.name = 'ErrorApi'
    this.estado = estado
    this.codigo = codigo
    this.campo = campo
  }
}

/** Evento que se emite cuando la sesión vigente ha terminado según el servidor. */
export const SESION_FINALIZADA = 'huertos:sesion-finalizada'

let generacionSesion = 0
let cuentaSesion: number | null = null
let transicionSesion = false
let verificacion: { generacion: number; promesa: Promise<boolean | undefined> } | undefined

export function generacionActual(): number {
  return generacionSesion
}

/** Las respuestas de una cuenta anterior no pueden modificar el estado de otra sesión. */
export function nuevaGeneracionSesion(): number {
  cuentaSesion = null
  transicionSesion = false
  return ++generacionSesion
}

export function establecerTransicionSesion(activa: boolean): void {
  transicionSesion = activa
}

export function actualizarCuentaSesion(generacion: number, id: number | null): void {
  if (generacion === generacionSesion) cuentaSesion = id
}

async function comprobarSesion(generacion: number, cuenta: number): Promise<boolean | undefined> {
  if (generacion !== generacionSesion) return undefined
  if (verificacion?.generacion === generacion) return verificacion.promesa
  const promesa = fetch('/api/sesion', {
    headers: { Accept: 'application/json' }, credentials: 'same-origin', cache: 'no-store',
  }).then(async (respuesta) => {
    if (!respuesta.ok) return undefined
    const actual = await respuesta.json()
    return actual.autenticado === true && actual.id === cuenta
  }).catch(() => undefined).finally(() => {
    if (verificacion?.promesa === promesa) verificacion = undefined
  })
  verificacion = { generacion, promesa }
  return promesa
}

const MENSAJE_SIN_CONEXION = 'No se pudo conectar con el servidor. Revisa tu conexión e inténtalo nuevamente.'
/** MSG-44: un envío cuya respuesta se perdió pudo registrarse; se reintenta con la misma clave (HU-Q-07 CA-03). */
export const MSG_44 = 'No se ha confirmado el resultado del envío. Consulta el estado o reintenta el mismo envío.'

function leerCookie(nombre: string): string | null {
  const par = document.cookie.split('; ').find((c) => c.startsWith(`${nombre}=`))
  return par ? decodeURIComponent(par.slice(nombre.length + 1)) : null
}

type Cuerpo = FormData | object | undefined

/** Opciones de fetch: cuerpo JSON o multipart y, en las escrituras, el token CSRF de la cookie. */
function opcionesDe(metodo: string, cuerpo: Cuerpo): RequestInit {
  const cabeceras: Record<string, string> = { Accept: 'application/json' }
  let body: BodyInit | undefined
  if (cuerpo instanceof FormData) {
    body = cuerpo // el navegador define el multipart boundary
  } else if (cuerpo !== undefined) {
    cabeceras['Content-Type'] = 'application/json'
    body = JSON.stringify(cuerpo)
  }
  if (metodo !== 'GET') {
    const token = leerCookie('XSRF-TOKEN')
    if (token) cabeceras['X-XSRF-TOKEN'] = token
  }
  return { method: metodo, headers: cabeceras, body, credentials: 'same-origin' }
}

/** Una respuesta que llega después de cambiar de sesión no se aplica a la sesión nueva. */
function exigirMismaSesion(ruta: string, generacion: number): void {
  if (ruta !== '/api/sesion' && generacion !== generacionSesion) {
    throw new ErrorApi(0, 'SOLICITUD_SUPERADA', 'La sesión cambió durante esta solicitud. Vuelve a consultar la pantalla.', null)
  }
}

/**
 * Ante MSG-02 con una sesión que el cliente creía vigente, pregunta al servidor: si terminó, avisa a la interfaz;
 * si sigue siendo la misma, indica que se puede repetir una sola vez la lectura.
 */
async function repetirTrasMsg02(error: ErrorApi, metodo: string, ruta: string, generacion: number,
  cuenta: number | null, reintentoSesion: boolean): Promise<boolean> {
  if (error.codigo !== 'MSG-02' || ruta === '/api/sesion' || cuenta === null || transicionSesion
    || generacion !== generacionSesion) return false
  const activa = await comprobarSesion(generacion, cuenta)
  if (generacion !== generacionSesion) return false
  if (activa === false) {
    window.dispatchEvent(new CustomEvent(SESION_FINALIZADA, { detail: generacion }))
    return false
  }
  return activa === true && metodo === 'GET' && !reintentoSesion
}

async function solicitar<T>(metodo: string, ruta: string, cuerpo?: Cuerpo, reintentoSesion = false): Promise<T> {
  const generacion = generacionSesion
  const cuenta = cuentaSesion

  let respuesta: Response
  try {
    respuesta = await fetch(ruta, opcionesDe(metodo, cuerpo))
  } catch {
    // Una lectura fallida no cambia nada; una escritura pudo llegar al servidor sin que veamos la respuesta.
    if (metodo === 'GET') throw new ErrorApi(0, 'SIN_CONEXION', MENSAJE_SIN_CONEXION, null)
    throw new ErrorApi(0, 'MSG-44', MSG_44, null)
  }

  exigirMismaSesion(ruta, generacion)
  if (respuesta.status === 204) return undefined as T
  const datos = await respuesta.json().catch(() => null)
  exigirMismaSesion(ruta, generacion)
  if (respuesta.ok) return datos as T

  const error = new ErrorApi(
    respuesta.status,
    datos?.codigo ?? 'ERROR',
    datos?.mensaje ?? 'Ocurrió un error inesperado. Inténtalo nuevamente.',
    datos?.campo ?? null,
  )
  if (await repetirTrasMsg02(error, metodo, ruta, generacion, cuenta, reintentoSesion)) {
    // Repite una sola lectura cuando el servidor confirma que sigue existiendo la misma sesión.
    return solicitar<T>(metodo, ruta, cuerpo, true)
  }
  throw error
}

export const api = {
  get: <T>(ruta: string) => solicitar<T>('GET', ruta),
  post: <T>(ruta: string, cuerpo?: Cuerpo) => solicitar<T>('POST', ruta, cuerpo),
  put: <T>(ruta: string, cuerpo?: Cuerpo) => solicitar<T>('PUT', ruta, cuerpo),
  patch: <T>(ruta: string, cuerpo?: Cuerpo) => solicitar<T>('PATCH', ruta, cuerpo),
  delete: <T>(ruta: string) => solicitar<T>('DELETE', ruta),
}

/** Mensaje para mostrar al usuario a partir de cualquier error. */
export function mensajeDe(error: unknown): string {
  if (error instanceof ErrorApi) return error.message
  return 'Ocurrió un error inesperado. Inténtalo nuevamente.'
}
