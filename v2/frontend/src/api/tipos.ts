// Tipos de los DTO del backend (doc 06 §9). Mantenerlos alineados con los records de Java.

export interface HuertoGestionado {
  id: number
  nombre: string | null
}

export type Permiso = 'ALTA_COMUNIDAD' | 'LIDERAZGO' | 'REVISION_MSP' | 'CATALOGO_MSP' | 'MODERACION'
export type TipoDocumento = 'TERMINOS' | 'DATOS_PERSONALES' | 'REGLAS_FORO'

/** Facultad vigente de la cuenta (asignación con su ámbito; RV2-01). */
export interface Facultad {
  permiso: Permiso
  huertoId: number | null
  comunidadId: number | null
  ambitoTerritorial: string | null
}

export interface ComunidadVinculada {
  id: number
  nombre: string | null
}

/** Versión vigente de un documento que se acepta (GET /api/documentos/vigentes). */
export interface DocumentoVista {
  id: number
  tipo: TipoDocumento
  nombre: string
  version: string
  contenido: string
  vigenteDesde: string
}

export interface Sesion {
  autenticado: boolean
  id: number | null
  usuario: string | null
  nombre: string | null
  huertos: HuertoGestionado[]
  facultades: Facultad[]
  comunidades: ComunidadVinculada[]
  /** Documentos vigentes que la cuenta aún no aceptó (MSG-45). */
  pendientes: DocumentoVista[]
}

export interface AceptacionVista {
  tipo: TipoDocumento
  version: string
  aceptadaEn: string
}

export interface ComunidadResumen {
  id: number
  nombre: string
  descripcion: string | null
}

export interface ComunidadRegistrada {
  comunidadId: number
  nombre: string
  huertoId: number
  nombreHuerto: string
  asignacionId: number
}

export interface IntegranteVista {
  id: number
  comunidadId: number
  nombre: string
  relacion: string
  fechaNacimiento: string | null
  genero: string | null
  conCuenta: boolean
  vigente: boolean
  inicioVigencia: string
  finVigencia: string | null
  actualizadoPor: number | null
  actualizadoEn: string | null
}

export type EstadoSolicitud = 'PENDIENTE' | 'CONFIRMADA' | 'RECHAZADA'

export interface SolicitudVista {
  id: number | null
  comunidadId: number
  comunidad: string | null
  usuarioId: number
  nombre: string | null
  estado: EstadoSolicitud
  solicitadaEn: string
  decididaEn: string | null
  motivo: string | null
  integranteId: number | null
}

export interface AsignacionVista {
  id: number
  usuarioId: number
  usuario: string
  nombre: string
  permiso: Permiso
  huertoId: number | null
  comunidadId: number | null
  ambitoTerritorial: string | null
  referencia: string
  registradaPor: number
  desde: string
  hasta: string | null
  revocadaEn: string | null
  revocadaPor: number | null
  motivoRevocacion: string | null
  vigente: boolean
}

export interface HuertoTerritorio {
  id: number
  nombre: string | null
  comunidadId: number
  provincia: string | null
  parroquia: string | null
}

export interface PanelLiderazgos {
  huertos: HuertoTerritorio[]
  liderazgos: AsignacionVista[]
}

export function tieneFacultad(sesion: Sesion, permiso: Permiso): boolean {
  return sesion.facultades.some((f) => f.permiso === permiso)
}

/** Huerto publicado en el mapa y en la lista pública (GET /api/publico/huertos). */
export interface ResumenHuerto {
  id: number
  nombre: string
  comunidad: string
  provincia: string | null
  parroquia: string | null
  latitud: number
  longitud: number
  plantas: number
  cultivos: number
}

export type EstadoFicha = 'BORRADOR' | 'EN_REVISION' | 'OBSERVADO' | 'VALIDADO' | 'PUBLICADO' | 'REVOCADO'
export type TipoHuerto = 'TIERRA' | 'VERTICAL' | 'COLGANTE' | 'RECIPIENTES'
export type TipoCerca = 'CERCA_VIVA' | 'MALLA' | 'MADERA' | 'SIN_CERCA'
export type TipoZona = 'CULTIVO' | 'CAMINO' | 'CERCA' | 'BODEGA'

/** Revisión vigente de la ficha para su líder (GET /api/huertos/{id}); el estado se deriva en el servidor. */
export interface HuertoGestion {
  id: number
  revision: number
  estado: EstadoFicha
  publicado: boolean
  /** La operación que devolvió la ficha retiró el huerto de las vistas públicas (RV2-03.2). */
  publicacionRetirada: boolean
  /** MSG-33 con el motivo, mientras la observación del MSP siga por subsanar. */
  observacion: string | null
  expedienteObservadoId: number | null
  nombre: string | null
  descripcion: string | null
  provincia: string | null
  parroquia: string | null
  direccion: string | null
  latitud: number | null
  longitud: number | null
  zonaHoraria: string
  superficieM2: number | null
  tipoHuerto: TipoHuerto | null
  tipoCerca: TipoCerca | null
  plantilla: string | null
  tipoSuelo: string | null
  fuenteAgua: string | null
  tecnicaRiego: string | null
  tipoAbono: string | null
  comunidadId: number
  comunidad: string
  contactoResponsable: string | null
}

/** Parte del croquis (HU-025): (x, y) es el centro en metros; ancho en x, largo en y. */
export interface ParteCroquis {
  codigo: string
  nombre: string | null
  tipo: TipoZona
  x: number
  y: number
  ancho: number
  largo: number
  alto?: number | null
}

export type ResultadoDecision = 'VALIDADA' | 'OBSERVADA' | 'REVOCADA'
export type EstadoExpediente = 'PENDIENTE' | ResultadoDecision

export interface DecisionVista {
  id: number
  expedienteId: number
  resultado: ResultadoDecision
  actor: string | null
  motivo: string | null
  decididaEn: string
  decisionPreviaId: number | null
}

export interface ExpedienteEnviado {
  expedienteId: number
  revision: number
  numeroEnvio: number
  enviadoEn: string
  subsanaExpedienteId: number | null
  estado: EstadoFicha
}

export interface EnvioHistorial {
  expedienteId: number
  revision: number
  numeroEnvio: number
  enviadoEn: string
  subsanaExpedienteId: number | null
  estado: EstadoExpediente
  decisiones: DecisionVista[]
}

export interface ExpedienteResumen {
  id: number
  huertoId: number
  huerto: string | null
  provincia: string | null
  parroquia: string | null
  revision: number
  numeroEnvio: number
  enviadoEn: string
  enviadoPor: string | null
  estado: EstadoExpediente
  revisionVigente: boolean
  subsanaExpedienteId: number | null
}

export interface CampoFicha {
  clave: string
  etiqueta: string
  valor: string | null
}

export interface FichaRevision {
  revisionId: number
  huertoId: number
  numero: number
  nombre: string | null
  campos: CampoFicha[]
  zonas: { codigo: string; nombre: string | null; tipo: TipoZona; geometria: string }[]
}

/** Expediente institucional para el representante del MSP (HU-026). */
export interface ExpedienteVista {
  resumen: ExpedienteResumen
  ficha: FichaRevision
  fotos: { fotoId: number; finalidad: string; url: string }[]
  decisiones: DecisionVista[]
  historial: EnvioHistorial[]
  revisionValidadaAnterior: number | null
  diferencias: { etiqueta: string; anterior: string | null; actual: string | null }[]
  revisionVigente: number
  validacionVigenteId: number | null
  decidible: boolean
}

export type Clasificacion = 'CALIENTE' | 'FRIA'

export interface Planta {
  id: number
  huertoId: number
  nombreComun: string
  nombreCientifico: string | null
  familia: string | null
  fuente: string
  otrosNombres: string | null
  descripcion: string | null
  altitud: string | null
  distribucion: string | null
  ciclo: 'CORTO' | 'LARGO' | null
  clasificacion: Clasificacion | null
  usos: string | null
  advertencias: string | null
  fotoUrl: string | null
  catalogoCodigo: string | null
  institucional: boolean
  /** Versión y fuente de la ficha vinculada; nula en un registro heredado sin procedencia. */
  procedencia: {
    fichaVersionId: number
    version: number
    versionReferencia: string
    fuente: FuenteVista | null
    referenciaContenido: string | null
    versionVigente: number
    fichaActiva: boolean
  } | null
}

/** Referencia institucional o bibliográfica (RV2-06). */
export interface FuenteVista {
  id: number
  titulo: string
  institucion: string | null
  anio: number | null
  localizador: string | null
  url: string | null
}

/** Ficha del catálogo con su versión vigente y procedencia (GET /api/publico/catalogo-plantas, /api/msp/fichas). */
export interface FichaMsp {
  codigo: string
  activo: boolean
  versionId: number
  version: number
  versionReferencia: string
  creadaEn: string
  nombreComun: string
  nombreCientifico: string | null
  familia: string | null
  otrosNombres: string | null
  altitud: string | null
  distribucion: string | null
  ciclo: 'CORTO' | 'LARGO' | null
  clasificacion: Clasificacion | null
  descripcion: string | null
  usos: string | null
  advertencias: string | null
  dosificacionEtiqueta: string | null
  referenciaContenido: string | null
  fuente: FuenteVista | null
  /** Solo en la vista del MSP. */
  plantasVinculadas: number | null
}

export interface LeccionVista {
  codigo: string
  /** Versión vigente: la que referencia una misión de la campaña. */
  versionId: number
  titulo: string
  contenido: string
  version: number
  fuentes: FuenteVista[]
}

export interface FuenteUso extends FuenteVista {
  usos: string[]
}

export interface FichaComunidad {
  id: number
  nombre: string
  descripcion: string | null
  contactoResponsable: string | null
}

export type EstadoCultivo = 'SEMBRADO' | 'EN_CRECIMIENTO' | 'COSECHADO' | 'PERDIDO'

export interface Cultivo {
  id: number
  plantaId: number
  planta: string
  clasificacion: Clasificacion | null
  zonaId: number
  zona: string
  estado: EstadoCultivo
  estadoEtiqueta: string
  registradoEn: string
  actualizadoEn: string
}

export interface Geometria {
  x: number
  z: number
  ancho: number
  largo: number
  alto: number
}

export interface Zona {
  id: number
  codigo: string
  nombre: string | null
  tipo: 'CULTIVO' | 'CAMINO' | 'CERCA' | 'BODEGA'
  geometria: Geometria
}

export interface FichaPublica {
  id: number
  nombre: string
  descripcion: string | null
  comunidad: string
  provincia: string | null
  parroquia: string | null
  direccion: string | null
  latitud: number
  longitud: number
  zonaHoraria: string
  superficieM2: number | null
  /** Etiquetas legibles de la revisión publicada. */
  tipoHuerto: string | null
  plantilla: string | null
  tipoCerca: string | null
  tipoSuelo: string | null
  fuenteAgua: string | null
  tecnicaRiego: string | null
  tipoAbono: string | null
  plantas: Planta[]
  cultivos: Cultivo[]
  zonas: Zona[]
}

export const ESTADOS_CULTIVO: { valor: EstadoCultivo; etiqueta: string }[] = [
  { valor: 'SEMBRADO', etiqueta: 'sembrado' },
  { valor: 'EN_CRECIMIENTO', etiqueta: 'en crecimiento' },
  { valor: 'COSECHADO', etiqueta: 'cosechado' },
  { valor: 'PERDIDO', etiqueta: 'perdido' },
]

// ---------- Siembras y condición lunar (HU-014, HU-015) ----------

export type Tecnica = 'SEMILLAS' | 'ESTACAS' | 'ESQUEJES' | 'PLANTULAS'

export const TECNICAS: { valor: Tecnica; etiqueta: string }[] = [
  { valor: 'SEMILLAS', etiqueta: 'Semillas' },
  { valor: 'ESTACAS', etiqueta: 'Estacas' },
  { valor: 'ESQUEJES', etiqueta: 'Esquejes' },
  { valor: 'PLANTULAS', etiqueta: 'Plántulas' },
]

/** NO_APLICA identifica una etapa sin regla lunar (RV2-11.2). */
export type ResultadoLunar = 'CONFORME' | 'NO_CONFORME' | 'PENDIENTE' | 'NO_APLICA'

export interface CondicionLunar {
  resultado: ResultadoLunar
  fase: string | null
  codigo: string
  mensaje: string
  regla: string
}

export interface Siembra {
  id: number
  cultivoId: number
  version: number
  /** Verdadero si la vigente es una corrección (versión mayor que 1). */
  corregida: boolean
  fechaHecho: string
  /** Fecha y hora del hecho en la zona del huerto, `yyyy-MM-ddTHH:mm`. */
  fechaHechoLocal: string
  registradaEn: string
  autor: string
  tecnica: Tecnica
  tecnicaEtiqueta: string
  descripcion: string | null
  fotoUrl: string
  condicion: CondicionLunar
}

export interface Bitacora {
  cultivo: Cultivo
  zonaHoraria: string
  siembras: Siembra[]
  /** Hechos vigentes de todas las etapas del cultivo (V2). */
  actividades: Actividad[]
}

// ---------- Corrección e historial (HU-016, HU-017) ----------

export interface VersionSiembra {
  numero: number
  fechaHecho: string
  fechaHechoLocal: string
  tecnicaEtiqueta: string
  descripcion: string | null
  fotoUrl: string
  autor: string
  /** Fecha del registro (versión 1) o de la corrección. */
  creadaEn: string
  motivo: string | null
  condicion: CondicionLunar
}

export interface Historial {
  siembra: Siembra
  zonaHoraria: string
  versiones: VersionSiembra[]
  /** MSG-23 cuando la siembra nunca se corrigió. */
  mensaje: string | null
}

// ---------- Reto Documentación lunar (HU-018) ----------

export interface SustentoInsignia {
  siembraId: number
  planta: string
  zona: string
  fechaHechoLocal: string
  fotoUrl: string | null
  fase: string | null
  condicion: string
}

export interface Reto {
  huertoId: number
  huerto: string
  comunidad: string
  reto: string
  explicacion: string
  fuente: string
  alcance: string
  insignia: { nombre: string; sustento: SustentoInsignia } | null
  codigo: string | null
  mensaje: string | null
}

// ---------- Calendario lunar (HU-019, HU-020) ----------

export type FaseLunar = 'LUNA_OSCURA' | 'LUNA_CRECIENTE' | 'LUNA_LLENA' | 'LUNA_MENGUANTE'

export interface DiaLunar {
  fecha: string
  fase: FaseLunar | null
  faseEtiqueta: string | null
  resaltado: boolean
}

export interface EventoFase {
  fase: 'LUNA_NUEVA' | 'CUARTO_CRECIENTE' | 'LUNA_LLENA' | 'CUARTO_MENGUANTE'
  etiqueta: string
  instante: string
}

export interface CalendarioLunar {
  desde: string
  hasta: string
  disponibleDesde: string
  disponibleHasta: string
  zonaHoraria: string
  actividad: string | null
  dias: DiaLunar[]
  fasesPrincipales: EventoFase[]
  actividadesPorFase: Record<FaseLunar, string[]>
  opciones: { id: string; etiqueta: string }[]
  fuente: string
}

// ---------- Ciclo agrícola por etapas (F4) ----------

export type Etapa = 'PREPARACION' | 'SIEMBRA' | 'CUIDADO' | 'BANO_PREVIO' | 'COSECHA' | 'LIMPIEZA' | 'SECADO' | 'EMPAQUETADO'

export const ETAPAS: { valor: Etapa; etiqueta: string }[] = [
  { valor: 'PREPARACION', etiqueta: 'Preparación del suelo' },
  { valor: 'SIEMBRA', etiqueta: 'Siembra' },
  { valor: 'CUIDADO', etiqueta: 'Cuidado' },
  { valor: 'BANO_PREVIO', etiqueta: 'Baño previo a la cosecha' },
  { valor: 'COSECHA', etiqueta: 'Cosecha' },
  { valor: 'LIMPIEZA', etiqueta: 'Limpieza' },
  { valor: 'SECADO', etiqueta: 'Secado' },
  { valor: 'EMPAQUETADO', etiqueta: 'Empaquetado' },
]

/** Condición de un hecho con su origen: calculada por una regla versionada, declarada u observada. */
export interface CondicionHecho {
  nombre: string
  resultado: 'CONFORME' | 'NO_CONFORME' | 'PENDIENTE' | 'NO_APLICA' | 'DECLARADA'
  fase: string | null
  codigo: string | null
  mensaje: string
  origen: 'CALCULADA' | 'DECLARADA' | 'OBSERVADA'
  regla: string | null
  reglaVersion: number | null
  criterio: string | null
  fuenteId: number | null
}

export interface Actividad {
  id: number
  etapa: Etapa
  etapaEtiqueta: string
  huertoId: number
  cultivoId: number | null
  planta: string | null
  zonaId: number | null
  zona: string | null
  version: number
  corregida: boolean
  fechaHecho: string
  fechaHechoLocal: string
  registradaEn: string
  autor: string
  descripcion: string | null
  datos: Record<string, string | number | boolean>
  tecnica: string | null
  parteCosechada: string | null
  fotoId: number
  fotoUrl: string
  fotoPublica: boolean
  clipId: number | null
  clipUrl: string | null
  loteId: number | null
  listaVersionId: number | null
  condicionLunar: CondicionHecho
  condiciones: CondicionHecho[]
  vinculos: { actividadId: number; etapa: Etapa; etapaEtiqueta: string; fechaHechoLocal: string; tipo: string; version: number; vigente: boolean }[]
}

export interface RevisionActividad {
  numero: number
  fechaHechoLocal: string
  descripcion: string | null
  datos: Record<string, string | number | boolean>
  fotoUrl: string
  autor: string
  creadaEn: string
  motivo: string | null
  condicionLunar: CondicionHecho
}

export interface HistorialActividad {
  actividad: Actividad
  revisiones: RevisionActividad[]
  mensaje: string | null
}

export interface HechoCalendario {
  actividadId: number
  etapa: Etapa
  etapaEtiqueta: string
  fecha: string
  fechaHechoLocal: string
  registradaEn: string
  cultivoId: number | null
  planta: string | null
  zonaId: number | null
  zona: string | null
  condicion: string
}

export interface FotoEvidencia {
  actividadId: number
  version: number
  etapa: Etapa
  etapaEtiqueta: string
  fechaHechoLocal: string
  planta: string | null
  zona: string | null
  fotoId: number
  fotoUrl: string
  publica: boolean
}

export type ResultadoControl = 'CUMPLE' | 'NO_CUMPLE' | 'PENDIENTE' | 'NO_APLICA'

export interface ItemChecklist {
  itemId: number
  codigo: string
  enunciado: string
  tipoControl: 'AUTOMATICO' | 'HUMANO'
  resultado: ResultadoControl
  resultadoEtiqueta: string
  motivo: string | null
}

export interface Checklist {
  actividadId: number
  version: number
  listaVersionId: number
  practica: string
  listaNumero: number
  revision: number | null
  revisadaPor: string | null
  revisadaEn: string | null
  items: ItemChecklist[]
}

/** Labor futura de la agenda (HU-059): no es un hecho ni tiene evidencia. */
export interface LaborPlanificada {
  id: number
  huertoId: number
  labor: string
  fechaPrevista: string
  fechaAviso: string
  zonaHoraria: string
  estado: 'PLANIFICADA'
}

/** Aviso interno de una labor de hoy o de mañana (HU-058). */
export interface AvisoLabor {
  laborId: number
  labor: string
  fechaPrevista: string
  huertoId: number
  huerto: string
  cuando: 'HOY' | 'MANANA'
}

/** Bodega (F6; HU-033, HU-060 a HU-063, HU-081). */
export type Finalidad = 'BODEGA' | 'SECADO' | 'CONSERVACION'
export type CategoriaRecurso = 'HERRAMIENTA' | 'IMPLEMENTO' | 'SEMILLA' | 'ESTACA' | 'ESQUEJE' | 'PLANTULA' | 'ABONO' | 'LOTE_EMPACADO'

export interface RecursoBodega {
  id: number
  nombre: string
  categoria: CategoriaRecurso
  categoriaEtiqueta: string
  unidad: string
  espacioId: number | null
  espacio: string | null
  existencias: number
  loteId: number | null
  registradoEn: string
}

export interface EspacioBodega {
  id: number
  codigo: string
  nombre: string
  finalidad: Finalidad
  finalidadEtiqueta: string
  ubicacion: string
  condiciones: { clave: string; enunciado: string; declarada: boolean }[]
  categorias: CategoriaRecurso[]
  recursos: RecursoBodega[]
}

export interface MovimientoBodega {
  id: number
  recursoId: number
  tipo: 'ENTRADA' | 'SALIDA'
  cantidad: number
  unidad: string
  motivo: string
  autor: string
  confirmadoEn: string
}

export interface OrigenLote {
  cosechaActividadId: number
  cosechaFecha: string
  planta: string | null
  parteCosechada: string | null
  empaquetadoActividadId: number | null
}

export interface LoteBodega {
  id: number
  referencia: string
  recursoId: number
  espacioId: number | null
  espacio: string | null
  pesoInicial: number
  unidad: string
  existencias: number
  empaquetadoFecha: string
  caducidadFecha: string | null
  estadoCaducidad: 'VIGENTE' | 'VENCIDA' | null
  avisoCaducidad: string | null
  origen: OrigenLote | null
  fichaVersionId: number
}

export interface EtiquetaLote {
  lote: LoteBodega
  huerto: string | null
  fichaCodigo: string
  fichaVersion: number
  fichaVersionReferencia: string
  nombreComun: string
  nombreCientifico: string | null
  familia: string | null
  usos: string | null
  advertencias: string | null
  dosificacionEtiqueta: string | null
  fuente: string | null
  fuenteInstitucion: string | null
  fuenteAnio: number | null
  fuenteUrl: string | null
  fichaActiva: boolean
  fichaActualizada: boolean
}

// ---------------------------------------------------------------- M10 · juego, progreso y ranking (F7)

/** Período de la campaña con extremos locales; `fin` es el último día incluido. */
export interface CampanaVista {
  id: number
  codigo: string
  nombre: string
  reglaVersion: string
  inicio: string
  fin: string
  vigente: boolean
}

export interface PreguntaVista {
  enunciado: string
  opciones: string[]
}

export interface MisionVista {
  id: number
  codigo: string
  nombre: string
  orden: number
  etapa: string
  proposito: string
  requisitos: string[]
  /** Versión de la lección de Aprender que abre la misión. */
  leccionVersionId: number
  puntosHuerto: number
  puntosPersonales: number
  talento: string
  pregunta: PreguntaVista
}

export interface CampanaPublica {
  campana: CampanaVista
  misiones: MisionVista[]
}

export type SituacionHito =
  | 'SIN_RESPALDO' | 'PENDIENTE_REVISION' | 'INCUMPLIDO' | 'REPORTADO' | 'VERIFICADO' | 'OBSERVADO' | 'REVOCADO'
export type CondicionRespaldo = 'COMPLETA' | 'PENDIENTE' | 'INCUMPLIDA'
export type VerificacionRespaldo = 'SIN_ENVIAR' | 'PENDIENTE_MSP' | 'VERIFICADA' | 'OBSERVADA' | 'REVOCADA'
export type EstadoContribucion = 'PENDIENTE' | 'CONFIRMADA' | 'RECHAZADA' | 'RETIRADA'

export interface RespaldoVista {
  id: number
  version: number
  condicion: CondicionRespaldo
  detalle: string | null
  confirmada: boolean
  verificacion: VerificacionRespaldo
  motivoMsp: string | null
  actividadId: number
  etapa: string
  fechaHecho: string
  versionHecho: number
  confirmable: boolean
}

export interface HechoCandidato {
  actividadId: number
  fecha: string
  detalle: string
  usado: boolean
}

export interface ContribucionVista {
  id: number
  persona: string
  estado: EstadoContribucion
  solicitadaEn: string
  actividadCompletada: boolean
  motivo: string | null
  talentoVigente: boolean
}

export interface MisionTablero {
  mision: MisionVista
  hitoId: number | null
  situacion: SituacionHito
  situacionEtiqueta: string
  puntosPrivados: number
  puntosPublicos: number
  mensaje: string | null
  siguientePaso: string
  respaldos: RespaldoVista[]
  candidatos: HechoCandidato[]
  contribuciones: ContribucionVista[]
}

/** Causa de un ajuste (diseño, §4.13); las cuatro últimas son las causas públicas de RV2-17.6. */
export type CausaAjuste =
  | 'RESPALDO_CONFIRMADO' | 'RESPALDO_VERIFICADO' | 'EVIDENCIA_CORREGIDA' | 'RESPALDO_OBSERVADO_MSP'
  | 'VERIFICACION_REVOCADA_MSP'

/** Ajuste con el detalle privado (HU-087). */
export interface AjusteVista {
  id: number
  mision: string
  ambito: 'PRIVADO_HUERTO' | 'PUBLICO' | 'PERSONAL'
  persona: string | null
  antes: number
  despues: number
  variacion: number
  causaPublica: CausaAjuste | null
  motivoPrivado: string | null
  actor: string | null
  registradoEn: string
  versionRespaldo: number | null
}

export interface TableroVista {
  huertoId: number
  campana: CampanaVista
  puntosPrivados: number
  puntosPublicos: number
  publicado: boolean
  misiones: MisionTablero[]
  historial: AjusteVista[]
}

export interface ResultadoConfirmacion {
  creada: boolean
  mensaje: string
  tablero: TableroVista
}

export interface HuertoOpcion {
  id: number
  nombre: string | null
}

export interface MisionProgreso {
  mision: MisionVista
  iniciada: boolean
  iniciadaEn: string | null
  actividadCompletada: boolean
  /** Hito del huerto al que se pide la atribución (`POST /api/hitos/{id}/contribuciones`); nulo si aún no existe. */
  hitoId: number | null
  contribucion: EstadoContribucion | null
  motivo: string | null
  acreditada: boolean
  siguientePaso: string
}

export interface TalentoVista {
  codigo: string
  nombre: string
  mision: string | null
  criterio: string
  vigente: boolean
  reconocidoEn: string
  retiradoEn: string | null
}

export interface RecompensaVista {
  mision: string
  puntos: number
  criterio: string
  vigente: boolean
  desde: string
  motivoRetiro: string | null
}

export interface ProgresoVista {
  huertos: HuertoOpcion[]
  huertoId: number | null
  campana: CampanaVista
  nivel: 'APRENDIZ' | 'OFICIAL' | 'MAESTRO'
  nivelEtiqueta: string
  criterioNivel: string
  puntos: number
  tiposAcreditados: number
  misiones: MisionProgreso[]
  recompensas: RecompensaVista[]
  talentos: TalentoVista[]
  historial: AjusteVista[]
}

/** Diseño, §4.13: `leccionId` es la versión de la lección de la misión. */
export interface Retroalimentacion {
  correcta: boolean
  explicacion: string
  leccionId: number
}

export interface AjustePublico {
  mision: string
  causa: CausaAjuste
  instante: string
  regla: string
  antes: number
  despues: number
  variacion: number
}

/** Fila del ranking de huertos (diseño, Figura 17). */
export interface FilaRanking {
  posicion: number
  huertoId: number
  huerto: string
  comunidad: string
  puntos: number
  ajustes: AjustePublico[]
}

export interface FilaComunidadRanking {
  posicion: number
  comunidadId: number
  nombre: string
  puntos: number
  mejorHuerto: string
}

export interface RankingVista {
  campana: CampanaVista
  criterio: string
  criterioComunidades: string
  huertos: FilaRanking[]
  comunidades: FilaComunidadRanking[]
}

/** Expediente de hito de M4 (`GET /api/msp/hitos`). */
export interface ReferenciaRevisable {
  posicion: number
  finalidad: string
  actividadVersionId: number
  conFoto: boolean
  resultado: string | null
  fotoUrl: string | null
  clipUrl: string | null
  etapa: string
  fechaHecho: string
  versionHecho: number
  cultivoId: number | null
  planta: string | null
  zona: string | null
}

export interface RespaldoRevisable {
  versionId: number
  respaldoId: number
  numero: number
  condicion: CondicionRespaldo
  etapa: string
  fechaHecho: string
  versionHecho: number
  referencias: ReferenciaRevisable[]
}

export type TipoDecisionHito = 'VERIFICADA' | 'OBSERVADA' | 'REVOCADA'

export interface ExpedienteHitoVista {
  id: number
  numero: number
  hitoId: number
  huertoId: number
  huerto: string
  mision: string
  puntos: number
  regla: string
  enviadoPor: string
  enviadoEn: string
  vigente: boolean
  estado: 'PENDIENTE' | TipoDecisionHito
  motivo: string | null
  decididaPor: string | null
  decididaEn: string | null
  /** Última decisión: se devuelve como `decisionPreviaId` al decidir otra vez (MSG-34 si cambió). */
  decisionVigenteId: number | null
  respaldos: RespaldoRevisable[]
}

// ---------------------------------------------------------------- Foro (M11; RV2-20)

export type TipoDecisionForo = 'APROBADA' | 'RECHAZADA' | 'RETIRADA'
export type EstadoAporte = 'PENDIENTE' | 'PUBLICADA' | 'RECHAZADA' | 'RETIRADA'

/** Tema o respuesta con su versión publicada (GET /api/publico/foro): un tema seguido de sus respuestas. */
export interface AportePublico {
  id: number
  temaId: number | null
  tema: string
  texto: string
  autor: string
  comunidad: string
  publicadoEn: string
}

export interface VersionAporte {
  id: number
  numero: number
  titulo: string | null
  contenido: string
  enviadaEn: string
  estado: EstadoAporte
  motivo: string | null
  decididaEn: string | null
  /** MSG-40 si está pendiente; MSG-46 con el motivo si fue rechazada. */
  mensaje: string | null
}

export interface AporteVista {
  id: number
  temaId: number | null
  tema: string | null
  comunidad: string
  creadoEn: string
  versionPublicada: number | null
  visible: boolean
  retiradoEn: string | null
  editable: boolean
  versiones: VersionAporte[]
}

/** GET /api/yo/aportes (RF-152). */
export interface MisAportes {
  comunidades: ComunidadVinculada[]
  reglas: DocumentoVista
  reglasAceptadas: boolean
  aportes: AporteVista[]
}

export interface AporteEnviado {
  mensaje: string
  aporte: AporteVista
}

/** Versión pendiente en la bandeja del líder (GET /api/foro/pendientes). */
export interface PendienteForo {
  aporteId: number
  versionId: number
  numero: number
  esRespuesta: boolean
  tema: string | null
  comunidad: string
  autor: string
  titulo: string | null
  contenido: string
  enviadaEn: string
  tituloPublicado: string | null
  contenidoPublicado: string | null
}

export interface DecisionForoVista {
  id: number
  aporteId: number
  versionId: number
  numero: number
  tipo: TipoDecisionForo
  reglaAplicada: string
  motivo: string | null
  actor: string
  decididaEn: string
}
