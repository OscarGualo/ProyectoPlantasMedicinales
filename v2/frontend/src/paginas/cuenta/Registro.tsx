import { useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { EyeIcon, EyeSlashIcon, UserPlusIcon } from '@phosphor-icons/react'
import { api, mensajeDe } from '../../api/cliente'
import type { DocumentoVista } from '../../api/tipos'
import { AvisoError, Cargando } from '../../componentes/Estado'
import { Campo } from '../../componentes/Campo'
import { useSesion } from '../../sesion/ContextoSesion'
import { useEnvio } from '../gestion/useEnvio'
import { BotonEnviar } from '../gestion/BotonEnviar'
import { Documento } from './Documento'

/**
 * HU-021: alta de una cuenta de participante. Los tres textos vigentes se leen en la misma pantalla y cada uno
 * se acepta por separado; las casillas empiezan desmarcadas. El servidor exige las tres aceptaciones (MSG-30).
 */
export function Registro() {
  const { iniciar } = useSesion()
  const navegar = useNavigate()
  const formulario = useRef<HTMLFormElement>(null)
  const envio = useEnvio(formulario)
  const [documentos, setDocumentos] = useState<DocumentoVista[] | null>(null)
  const [errorCarga, setErrorCarga] = useState<string | null>(null)
  const [usuario, setUsuario] = useState('')
  const [nombre, setNombre] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [visible, setVisible] = useState(false)
  const [aceptados, setAceptados] = useState<Set<number>>(new Set())

  useEffect(() => {
    api.get<DocumentoVista[]>('/api/documentos/vigentes').then(setDocumentos).catch((e) => setErrorCarga(mensajeDe(e)))
  }, [])

  function alternar(id: number, marcado: boolean) {
    setAceptados((actual) => {
      const nuevo = new Set(actual)
      if (marcado) nuevo.add(id)
      else nuevo.delete(id)
      return nuevo
    })
  }

  async function registrar(e: SubmitEvent) {
    e.preventDefault()
    const creada = await envio.enviar(
      () => api.post('/api/cuentas', { usuario, nombre, contrasena, documentosAceptados: [...aceptados] }),
      'Cuenta creada.',
    )
    if (creada) {
      try {
        await iniciar(usuario.trim().toLowerCase(), contrasena)
        await navegar('/cuenta', { replace: true })
      } catch {
        // Cuenta creada pero sin sesión: se ofrece ingresar con los mismos datos.
        await navegar('/ingresar', { replace: true })
      }
    }
  }

  if (errorCarga) return <AvisoError>{errorCarga}</AvisoError>
  if (!documentos) return <Cargando texto="Cargando los textos vigentes…" />

  return (
    <div className="registro revelar">
      <section className="etiqueta">
        <h1>Crear una cuenta de participante</h1>
        <p className="secundario">
          Con tu cuenta puedes pedir tu pertenencia a una comunidad. Las facultades de líder o del MSP no se solicitan
          aquí: se registran con la autorización correspondiente.
        </p>
        <form ref={formulario} className="formulario" onSubmit={registrar} noValidate>
          <AvisoError>{envio.errorGeneral}</AvisoError>
          <Campo etiqueta="Nombre para mostrar" obligatorio error={envio.errorDe('nombre')}>
            {(p) => (
              <input {...p} data-campo="nombre" name="nombre" className="control" autoComplete="name" value={nombre}
                onChange={(e) => setNombre(e.target.value)} />
            )}
          </Campo>
          <Campo
            etiqueta="Usuario"
            obligatorio
            error={envio.errorDe('usuario')}
            ayuda="De 3 a 60 caracteres: letras minúsculas, números, punto, guion o guion bajo."
          >
            {(p) => (
              <input {...p} data-campo="usuario" name="usuario" className="control" autoComplete="username" autoCapitalize="none"
                spellCheck={false} value={usuario} onChange={(e) => setUsuario(e.target.value)} />
            )}
          </Campo>
          <Campo etiqueta="Contraseña" obligatorio error={envio.errorDe('contrasena')} ayuda="Mínimo 8 caracteres.">
            {(p) => (
              <div className="con-boton">
                <input {...p} data-campo="contrasena" name="contrasena" className="control" type={visible ? 'text' : 'password'}
                  autoComplete="new-password" value={contrasena} onChange={(e) => setContrasena(e.target.value)} />
                <button type="button" className="boton-icono" onClick={() => setVisible((v) => !v)}
                  aria-label={visible ? 'Ocultar contraseña' : 'Mostrar contraseña'} aria-pressed={visible}>
                  {visible ? <EyeSlashIcon size={22} aria-hidden="true" /> : <EyeIcon size={22} aria-hidden="true" />}
                </button>
              </div>
            )}
          </Campo>

          <fieldset className="grupo-campos documentos">
            <legend>Textos que aceptas</legend>
            <p className="secundario">Lee cada texto y marca su casilla. Son tres aceptaciones separadas.</p>
            {documentos.map((d) => (
              <Documento
                key={d.id}
                documento={d}
                marcado={aceptados.has(d.id)}
                alCambiar={(m) => alternar(d.id, m)}
                error={envio.errorDe(`acepta-${d.tipo}`)}
              />
            ))}
          </fieldset>

          <BotonEnviar enviando={envio.enviando} icono={<UserPlusIcon size={20} aria-hidden="true" />}
            textoEnviando="Creando la cuenta…">
            Crear cuenta
          </BotonEnviar>
        </form>
        <p className="secundario nota-cuenta">
          ¿Ya tienes cuenta? <Link to="/ingresar">Ingresar</Link>
        </p>
      </section>
    </div>
  )
}
