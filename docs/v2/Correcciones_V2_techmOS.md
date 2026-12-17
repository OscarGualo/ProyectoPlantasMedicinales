# Correcciones del producto y criterios de aceptación V2

Huertos Medicinales Comunitarios · techmOS  
Escuela Politécnica Nacional · Calidad de Software · Período 2026B  
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza

## 1. Alcance de la revisión

La corrección parte de la revisión de develop del 16 de diciembre de 2026, commit bf69c25a588706ceb8c7eceefa104b09aaf10df3. Las reglas se mantienen dentro de la arquitectura modular de V2, con los ocho hechos del ciclo agrícola, el calendario lunar, las cuatro misiones de la campaña, la autorización comunitaria y del MSP, el foro, la enseñanza y la bodega.

## 2. Reglas de aceptación integradas

| Referencia | Comportamiento exigido |
| --- | --- |
| OBS-01, RF-143, RV2-17 | El empaquetado que completa la misión Cosechar y conservar requiere un lote existente, cuidado anterior del cultivo, cosecha conforme, limpieza y secado terminado de esa cosecha y empaquetado conforme. Las fechas deben ser coherentes, los controles de la secuencia deben estar revisados y se conserva cada referencia exacta a un hecho. El baño vinculado se revisa como antecedente de esa cosecha. |
| OBS-02, RF-050, RV2-13 | Sembrar con saberes requiere el antecedente de preparación conforme, la espera de 15 días, condición lunar conforme, la señalética declarada como colocada y su control humano explícito, además de los demás controles obligatorios. |
| RF-100, HU-031 | Cuidar y mostrar avance exige la comparación de fotografías de fechas diferentes del mismo cultivo. Se verifica la revisión exacta de la evidencia anterior que el líder vio. Un cambio de esa evidencia devuelve a pendiente la comparación. |
| OBS-03, RF-036, RF-094 | Un expediente de hito presenta la fotografía o clip, etapa, cultivo o zona, instante, versión y control asociado. El MSP con facultad territorial puede leer el archivo incluido en el expediente, incluso su versión histórica. |
| OBS-04, RF-126, RF-143 | Los registros anteriores sin lista de chequeo continúan disponibles para su gestión. Al formar un respaldo deben satisfacer los controles exigidos. Una corrección permite aplicar la lista vigente y añadir los vínculos que faltan. |
| OBS-05, RF-046, RF-159 | La revisión de un hecho dependiente puede seleccionar el antecedente vigente de su mismo ámbito y etapa. Se preservan las versiones anteriores. La cosecha de origen de un lote existente continúa siendo la misma actividad. |
| OBS-06, RF-127, RV2-07 | Las fotos de las evidencias se publican únicamente cuando corresponden a la versión vigente, tienen autorización abierta del líder y el huerto es público. La insignia Documentación lunar conserva su cálculo y presenta foto pública cuando existe esa autorización. |
| OBS-07, RC-I2-10 y RC-I2-15 | Ante MSG-02, el cliente contrasta la cuenta y el estado actual de la sesión antes de finalizarla. Ignora respuestas tardías de una generación anterior. Una lectura GET puede reintentarse una sola vez si el servidor confirma la misma sesión vigente. |
| OBS-08, RF-086 | Las consultas de agenda, cultivos y zonas tienen estados de carga, éxito y error independientes. Cada error incluye un reintento. El resumen conserva las respuestas válidas aunque falle otra consulta. |
| OBS-09, RF-058, RC-I2-08 | Los rechazos de tamaño en la frontera HTTP conservan el código, campo y mensaje de la evidencia correspondiente. Las operaciones HTTP no admitidas responden 405 con cabecera Allow. |
| OBS-10, RF-024, RC-I2-24 | El catálogo incluye una nueva referencia educativa de la hierba luisa, con localizador verificable en el MSP. La ficha se versiona y conserva su histórico. Los campos ausentes se muestran explícitamente. La selección y publicación se realiza según las facultades del producto. |
| OBS-11, RF-049, RF-052, RF-156 | La siembra conserva hora informada del ritual y origen del material. Las prácticas se evalúan según el calendario lunar y las referencias culturales. El intervalo del baño previo se revisa mediante el criterio humano previsto en el diseño. |

### Decisiones de interpretación

Para el respaldo de cosecha se exige al menos un cuidado previo conforme del mismo cultivo. La aplicación busca una secuencia coherente de limpieza y secado de la cosecha identificada y conserva los respaldos alternativos. La duración de secado de 10 a 15 días se muestra como referencia del MSP. El intervalo de baño se conserva como revisión humana del momento de la práctica, incluyendo las referencias de la definición del proyecto y del MSP. El equipo debe ratificar estos criterios con la profesora. 

Los controles exigidos por cada misión deben tener resultado CUMPLE. La revisión de prácticas permite registrar NO_APLICA con motivo, mientras los ítems obligatorios de la recompensa requieren evidencia acreditada.

La selección de cercas conserva las cuatro representaciones del diseño actual: cerca viva, malla, madera y sin cerca. Debe acordarse con la profesora su correspondencia con las categorías de material de la definición inicial.

La fuente de la hierba luisa es el documento de 2017, páginas impresas 51 y 63, para Cymbopogon citratus. La ficha aporta contexto educativo sobre el saber tradicional. Las indicaciones asistenciales y las cantidades concretas deben recibir revisión profesional antes de publicarse como instrucciones de uso.

## 3. Cambios del diseño y persistencia

| Componente | Contrato actualizado |
| --- | --- |
| M7, ActividadDtos.CorreccionActividad | Campos opcionales preparacionId, banoId, cosechaId para fijar la revisión vigente de un antecedente. |
| M7, ServicioActividades | Forma HechoRespaldo con información de etapas relacionadas, lista, evidencias y vínculos. GET /api/actividades/{id}/comparacion permite inspeccionar la foto anterior del cultivo con su versión. |
| M7, ServicioChecklist | Usa las listas vigentes para una corrección, conserva revisiones e identifica la evidencia previa revisada. |
| M10, ReglaMision | Evalúa condiciones y secuencias, forma las referencias determinantes y produce la huella de la evaluación. |
| M10, ServicioPuntaje | Reevalúa los respaldos relacionados ante alta, corrección, checklist y clip; conserva historia y recalcula según condición y decisión vigentes. RevalidacionInicial revisa el contenido anterior. |
| M4, ConsultaHitos | ReferenciaRevisable incluye información de etapa, versión, fecha, URLs de foto y clip y datos del cultivo o zona. |
| Plataforma de archivos, ServicioFotos y M7 ServicioClips | Permiso de lectura por expediente de hito y ámbito territorial. Conservan la publicación explícita de fotos vigentes. |
| M12, BloqueoHuerto | Bloqueo transaccional PostgreSQL por huerto para coordinar las mutaciones del ciclo y las acreditaciones. |
| M12, ManejadorErrores | Tratamiento de tamaño multipart y métodos HTTP no admitidos. |
| Web, ContextoSesion y cliente | Verificación de sesión del servidor, generación de sesión y recuperación de lecturas. |

V10 introduce las listas de siembra y cuidado versión 2, el vínculo de evidencia anterior de la revisión del checklist y los índices de acceso a evidencia. Los retiros automáticos históricos se atribuyen al sistema. V11 incorpora una versión documental educativa del catálogo, preservando fichas y referencias previas.

## 4. Criterios pendientes de evaluación de calidad

El veredicto debe relacionar cada ejecución con el commit exacto. Son de aplicación los 82 protocolos de V1, los 228 criterios de V2, los requisitos de calidad del Anexo B y la aceptación de la tarea de entrega. La CI y el porcentaje de cobertura acreditan las comprobaciones que ejecutan. El análisis estático con SonarQube, sus correcciones y los hallazgos aceptados se registran en [Calidad del código V2 con SonarQube](Calidad_SonarQube_V2_techmOS.md), como evidencia de RC-I2-10, RC-I2-13 a RC-I2-15, RC-I2-17 a RC-I2-20 y de una parte de RC-I2-09.

- P-027 y P-066 requieren recorrido tridimensional, comparación del croquis y mediciones con caché fría.
- P-067 y RC-I2-04 requieren las 100 consultas y medidas de apertura del 3D según los perfiles de carga.
- P-068 y RC-I2-12 requieren la restauración de una copia en instancia independiente.
- RC-I2-10 requiere diez ejecuciones satisfactorias por cada flujo crítico.
- RC-I2-11 requiere medir la disponibilidad durante 48 h en el enlace de entrega.
- RC-I2-21 requiere comprobación de la matriz de navegadores y dispositivos.
- RC-I2-22 requiere comparar el rendimiento y capacidad con los datos Q2 y los recursos acordados.
- CU-V2-01 y CU-V2-02 requieren la observación de personas al cumplir sus tareas.

El gestor incorpora el video de 5 a 10 minutos, la URL del despliegue, la declaración de uso de IA y el informe de entrega en la plantilla oficial. La evidencia de revisión humana se registra con los nombres de quienes realmente ejecutaron las actividades.

## 5. Fuentes de verificación

- [Lineamientos del MSP, ejemplo de etiqueta, página impresa 51](https://www.salud.gob.ec/wp-content/uploads/2022/09/MSP-Lineamientos-implementaci%D0%B2n-huertos-medicinales-PNA-2017-2.pdf#page=52).
- [Lineamientos del MSP, anexo 2.1, página impresa 63](https://www.salud.gob.ec/wp-content/uploads/2022/09/MSP-Lineamientos-implementaci%D0%B2n-huertos-medicinales-PNA-2017-2.pdf#page=64).
- [Juan Castelblanco, valle andino](https://www.pexels.com/video/drone-footage-of-a-valley-in-the-andes-13830636/).
- [Kindel Media, deshierbe](https://www.pexels.com/video/people-removing-weeds-in-their-crops-7456568/).
- [8 K, remoción de tierra](https://www.pexels.com/video/a-person-shoveling-dirt-6160034/).
- [fatiha maarouf, siembra](https://www.pexels.com/video/hands-planting-seeds-11915510/).
- [Ron Lach, riego](https://www.pexels.com/video/a-person-watering-a-plant-7944614/).
- [Kampus Production, cosecha](https://www.pexels.com/video/harvesting-vegetables-7655575/).


## 6. Evidencia y diagramas de actualización del diseño

El commit 520bb50bfe4ded449443778c25c356885ae16d3d reúne la implementación sometida a revisión. Los diagramas de esta sección complementan los diagramas de clases y datos de la arquitectura detallada en los componentes afectados.

### 6.1. Contratos de clases de ciclo, respaldo y revisión

~~~mermaid
classDiagram
direction LR
class ServicioActividades {
  +hechoParaRespaldo(actividadId)
  +comparacion(actividadId)
  +corregir(actividadId, solicitud, foto)
}
class HechoRespaldo {
  +versionId Long
  +cultivoId Long
  +fechaHecho Instant
  +datos Map
  +parteCosechada String
  +relacionados List
  +controles List
}
class HechoRelacionado {
  +versionId Long
  +etapa String
  +fechaHecho Instant
  +fotoId Long
  +clipId Long
  +antecedentes List
}
class ServicioChecklist {
  +revisar(contexto, pedidos, actor, t)
  +arrastrar(anterior, nuevo, afectados, actor, t)
}
class RevisionChecklist {
  -actividadVersionId Long
  -listaVersionId Long
  -evidenciaPreviaVersionId Long
}
class ReglaMision {
  +evaluar(campana, mision, criterios, hecho, zona)
}
class ServicioPuntaje {
  +alActualizarHecho(evento)
  +revalidarHuerto(huertoId)
  +confirmarRespaldo(hitoId, respaldoId)
}
class BloqueoHuerto {
  +ciclo(huertoId)
}
class ServicioFotos {
  +visible(id)
  +evidenciaHitoVisible(cuentaId, archivoId, clip)
}
class ConsultaHitos {
  <<interface>>
  +respaldos(respaldoVersionIds)
}
class ConsultaHitosJuego {
  +respaldos(respaldoVersionIds)
}
ServicioActividades --> ServicioChecklist
ServicioChecklist --> RevisionChecklist
ServicioActividades ..> HechoRespaldo
HechoRespaldo *-- "0..*" HechoRelacionado
ServicioActividades --> BloqueoHuerto
ServicioPuntaje --> BloqueoHuerto
ServicioPuntaje --> ReglaMision
ReglaMision ..> HechoRespaldo
ConsultaHitos <|.. ConsultaHitosJuego
~~~

### 6.2. Persistencia de la evidencia determinante

~~~mermaid
erDiagram
    ACTIVIDAD_VERSION ||--o{ REVISION_CHECKLIST : revisa
    ACTIVIDAD_VERSION o|--o{ REVISION_CHECKLIST : evidencia_previa
    LISTA_CHEQUEO_VERSION ||--o{ REVISION_CHECKLIST : aplica
    RESPALDO_VERSION ||--o{ REFERENCIA_EVIDENCIA : conserva
    ACTIVIDAD_VERSION ||--o{ REFERENCIA_EVIDENCIA : referencia
    FOTO o|--o{ REFERENCIA_EVIDENCIA : incluye
    CLIP o|--o{ REFERENCIA_EVIDENCIA : incluye
    RESULTADO_ITEM o|--o{ REFERENCIA_EVIDENCIA : incluye
    EXPEDIENTE_HITO ||--|{ RESPALDO_EVALUADO : remite
    RESPALDO_VERSION ||--o{ RESPALDO_EVALUADO : evaluado
    REVISION_CHECKLIST {
      bigint actividad_version_id FK
      bigint lista_version_id FK
      bigint evidencia_previa_version_id FK
    }
~~~

### 6.3. Resultados reproducidos sobre el candidato

- Maven verify en la rama de IntelliJ: 230 pruebas ejecutadas, 230 aprobadas, cero fallos, errores u omisiones. Se verificaron las migraciones hasta V11 y los límites de módulos.
- JaCoCo: 93,17 % de líneas (4812 de 5165), 92,60 % de instrucciones y 72,91 % de ramas.
- Compilación de frontend con TypeScript y Vite: aprobada. La escena 3D mantiene la carga diferida y la advertencia de tamaño del archivo JavaScript de Three.js.
- Prueba HTTP real de multipart: rechazo 400, MSG-04 con campo clip, ante un MP4 de más de 6 MiB.
- La ejecución de Playwright y la imagen Docker se registran al finalizar en la descripción del PR 20 y en los informes de CI.

Se conserva la traza de inspección y la revisión humana se registra por el equipo. Los resultados de las pruebas instrumentadas cubren los criterios ejercitados por cada escenario.