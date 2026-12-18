# Auditoría del producto · Versión 2

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
Auditoría técnica · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

[Dictamen](#1-dictamen) · [Consigna](#2-cumplimiento-de-la-consigna) · [Misiones](#seguimiento) · [Resultados](#4-calidad-y-evidencia) · [Herramientas](#5-herramientas-y-reproducción) · [Alcance pendiente](#6-evidencia-complementaria)

## 1. Dictamen

**Las 293 pruebas automatizadas de la versión evaluada pasaron sin fallos ni omisiones.** La ejecución [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) corresponde a la rama `develop`, a la integración de la [solicitud de cambios #22](https://github.com/OscarGualo/ProyectoPlantasMedicinales/pull/22) y al commit [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc). Las pruebas documentan las correcciones de elegibilidad de las misiones de cosecha y siembra. El alcance de la verificación se limita al código y a los escenarios ejecutados.

| Resultado | Medición |
| --- | ---: |
| Pruebas Java en 31 suites | 236/236 |
| Recorridos Playwright en 16 archivos | 57/57 |
| Líneas Java ejecutadas | 4 892 de 5 251 |
| Cobertura de líneas Java | 93,16 % |

**Método.** Se revisaron los resultados XML de Surefire y JaCoCo, el informe de Playwright, la configuración de CI, los métodos de prueba y las rutas de implementación pertinentes. Los metadatos de Playwright identifican el mismo commit y la ejecución de GitHub Actions. El análisis estático procede de las métricas archivadas en el repositorio. La revisión documental no incluyó una nueva ejecución del sistema ni una medición del servicio público.

**Referencia reproducible** · [`cfee2ff9cb57b6454088504f27ec984a94fcaecc`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [Artefactos](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612#artifacts) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#vinculos-ci)

## 2. Cumplimiento de la consigna

| Punto | Evidencia disponible | Alcance de la comprobación |
| --- | --- | --- |
| CG-1 · Planificación y calidad | [Plan](Plan_de_iteracion_2_techmOS.md) y [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) con 40 subcaracterísticas, 23 requisitos y el criterio de salida RC-I2-01. | Las estimaciones están consolidadas por paquete. D-03 corresponde a la asignación y revisión interna. |
| CG-2 · Documentación | [ERS 2.3](07_ERS_V2_techmOS.md) y anexos con 160 RF, 110 historias y 228 criterios. | El [registro de inspección](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#33-registro-de-inspección-documental) conserva las revisiones y distingue la validación del equipo. |
| CG-3 · Garantía de calidad | Pruebas automatizadas, migraciones, análisis estático, revisión de las misiones y [regresión](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#22-regresión-de-v1). | Los informes cubren los casos ejecutados. Falta acreditar todas las condiciones de regresión manual y las mediciones de entorno. |
| CG-4 · Repositorio | [Código de V2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2), [estructura del repositorio](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc) y [guía de desarrollo](../../README.md). | Las rutas de construcción se verificaron en la configuración. La reproducción por otra persona requiere su propio registro. |
| CG-5 · Despliegue | [Imagen Docker](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/Dockerfile), [configuración](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docker-compose.yml) y 15 verificaciones de navegación en Chromium. | La URL pública, el certificado, las cuentas de evaluación y los dispositivos físicos requieren evidencia del servicio desplegado. |
| CG-6 · Video | [Plan de demostración](Plan_de_iteracion_2_techmOS.md#83-video) para los cinco perfiles y la documentación. | El enlace accesible y la duración de 5 a 10 minutos se comprueban sobre la grabación publicada. |
| CG-7 · Informe | [Requisitos de entrega](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#13-consigna-y-evidencia-de-entrega) para `Proyecto-Version2-techmOS.pdf`. | El PDF, la declaración de IA, las referencias y los enlaces se verifican en el documento entregado al aula. |

## 3. Producto y diseño

### 3.1 Capacidades contrastadas

| Alcance | Código y evidencia localizada | Aceptación que requiere otra comprobación |
| --- | --- | --- |
| Consulta, mapa y 3D · OB-01 a OB-03 | Consulta pública y escena por plantilla, configuraciones de tipo, cerca, zonas y cultivos. Playwright verificó mapa, ficha pública, ruta privada, lista textual ante fallo del mapa y recorridos 3D. | Validar la correspondencia de cada plantilla de muestra con su croquis y el rendimiento físico de la escena. |
| Enseñanza, plantas y fuentes · OB-05, OB-10 y OB-15 | Versiones del catálogo institucional, selección de fichas por el líder, lecciones, fuentes y atribución. `CatalogoPruebaIntegracion`, `PlantaPruebaIntegracion` y recorridos de ficha y juego. | Inspeccionar la procedencia de los datos críticos con el inventario de fichas del candidato. El líder gestiona las fichas vinculadas y sus fotos. El MSP mantiene el contenido institucional. |
| Identidad y revisión · OB-08 y OB-12 a OB-14 | La comunidad escoge a su líder y el MSP autoriza su alcance y vigencia. El sistema registra las tres aceptaciones por separado. Se prueban permisos, revocación, reenvío y publicación solo con revisión vigente. | Verificar las cuentas y recorridos de evaluación en el despliegue y documentar la revisión por rol. |
| Ciclo, checklist y foto · OB-06 y RP-03 | Las ocho etapas, la evidencia fotográfica y el checklist versionado se incorporaron en V7.1. V10 añade controles de señalética y comparación de fotografías. CI ejercita historial, correcciones, reglas lunares y el ciclo. La agenda, avisos y clips tienen casos en Java y Playwright. | Comprobar las variantes de frontera, la revisión humana de saberes y evidencia, y las variantes de corrección de CF-01. |
| Bodega · OB-11 | Espacios, lotes, movimientos y existencias. `BodegaPruebaIntegracion` comprueba inventario, trazabilidad y controles de salida y acceso. | Corroborar la demostración de todas las categorías requeridas y el recorrido lote–origen–fuente. |
| Juego y ranking · OB-04, OB-07, RP-01 y RP-02 | Hay campaña, lección, pregunta con retroalimentación, misiones, recompensas, niveles, talentos y ranking. CI cubre confirmación por líder, verificación MSP, corrección, revocación, respaldos alternativos, empate y progreso personal. | Demostrar las cuatro misiones y validar con personas que entienden el avance, los estados y su acción siguiente. |
| Foro y UX · OB-09, RP-04 y RP-05 | CI cubre revisión del líder, retiro por moderación, edición y visibilidad del foro. La interfaz usa iconos y texto. Playwright comprobó navegación de cinco perfiles a 360, 1024 y 1280 px. | Completar los casos de teclado, ampliación, contraste, navegadores y dispositivos reales del Anexo B. |

[Pruebas Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos) · [Pruebas de navegador](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e) · [Migraciones](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/resources/db/migration)

<a name="seguimiento"></a>

### 3.2 Seguimiento de las observaciones funcionales

La revisión del 15 de diciembre identificó dos condiciones de acreditación insuficientes. En la revisión del 17 de diciembre se comprobó su tratamiento en el código y en las pruebas de la [HU-035](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035). La aprobación de los escenarios siguientes se circunscribe a los datos ensayados.

<a name="cf-01"></a>

#### CF-01 · Cosechar y conservar

**Corrección verificada para los escenarios ejecutados.** La [regla de cosecha](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/java/ec/epn/huertos/juego/ReglaMision.java#L113) comprueba el lote, la cosecha de origen, el cuidado previo, los baños vinculados cuando existen y la secuencia de limpieza y secado de la misma cosecha. El caso [`cosechaCompletaYPrivada`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L313) permite reconstruir el efecto de cada cambio.

| Condición ensayada | Resultado observado |
| --- | --- |
| Cosecha y empaquetado registrados con antecedentes incompletos | Se rechaza la confirmación con HTTP 422 y el tablero permanece en cero. |
| Limpieza revisada y secado aún sin revisar | La confirmación sigue bloqueada. |
| Se completa la revisión de secado y el líder confirma el hito | El tablero acredita 30 puntos privados. |
| El MSP verifica el expediente | El puntaje público alcanza 30. Las pruebas restringen también el acceso a fotografías del expediente. |
| Se corrige la foto de limpieza y se vuelve a confirmar | Ambos puntajes pasan primero a cero. Tras la reconfirmación del líder se recuperan los 30 privados y el puntaje público permanece en cero. |

La prueba modifica la fotografía de limpieza. La variante original que altera específicamente el secado se mantiene como caso de regresión independiente. [RF-143](07_ERS_V2_techmOS.md#rf-143) · [Reglas de campaña](07_ERS_V2_techmOS.md#43-misiones-de-la-campaña) · [Caso P-V2-10-03501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03501).

<a name="cf-02"></a>

#### CF-02 · Sembrar con saberes

**Corrección verificada para los escenarios ejecutados.** La [regla de siembra](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/java/ec/epn/huertos/juego/ReglaMision.java#L81) exige la señalética declarada, el ritual y la preparación vinculada. La [migración V10](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/resources/db/migration/V10__revision_evidencias.sql) incorpora el control humano `DATOS_SENALETICA` y conserva las listas históricas.

En [`senaleticaYAntecedente`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L223) la siembra sin señalética queda registrada, pero la confirmación devuelve HTTP 422. Después de corregirla y revisar sus controles, el líder puede confirmar y el MSP verificar. Al cambiar la evidencia de preparación, el hito vuelve a revisión. Tras vincular y confirmar la nueva versión, la prueba comprueba 20 puntos privados y cero públicos.

**Datos de siembra.** [RF-049](07_ERS_V2_techmOS.md#rf-049) y [RF-050](07_ERS_V2_techmOS.md#rf-050) se relacionan con los campos `horaRitual`, `origenMaterial` y `senaleticaColocada`. La [bitácora](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/src/paginas/gestion/BitacoraHuerto.tsx#L253) recoge estos datos y el [validador](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/java/ec/epn/huertos/actividades/ValidadorEtapa.java#L60) los procesa. La inspección confirma que existen campos separados. La obligatoriedad de cada dato debe evaluarse según la regla aplicable.

### 3.3 Decisiones de diseño incorporadas

- **Ámbito y publicación.** Permisos independientes para liderazgo, alta de comunidad, revisión institucional, gestión del catálogo y moderación. Una decisión institucional vigente por hito y versión del expediente, con historial de actos sucesivos y vigencia de los respaldos. Una modificación de datos revisados o una revocación retira la publicación. Las coordenadas se validan por rango y el MSP revisa la ubicación y jurisdicción.
- **Prácticas.** Calendario lunar con hora del huerto. Preparación en luna oscura, siembra en creciente o llena y cosecha según la parte recolectada. La espera usa al menos 15 días calendario locales. El baño pertenece al mismo cultivo y su anterioridad se revisa en el checklist. La gratitud se declara dentro del hecho de cosecha. La ERS 2.3 precisa la fecha y foto de la cosecha usadas por el código.
- **Clips, agenda y avisos.** Los tres quedan en alcance y tienen casos de CI. El clip es voluntario, se admite uno por versión con MP4/H.264, hasta 30 s y 5 MiB. Los avisos son internos al líder del huerto desde la víspera hasta la fecha prevista. La agenda se mantiene separada del hecho y del puntaje.
- **Datos históricos.** V10 conserva las listas de chequeo previas y permite distinguir reevaluaciones automáticas de decisiones humanas. La [migración V11](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/resources/db/migration/V11__referencia_educativa_hierba_luisa.sql) incorpora una referencia educativa de hierba luisa sin reemplazar las versiones seleccionadas previamente.
- **Recuperación de interfaz.** Los casos [OBS-07 y OBS-08](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/revision-final.spec.ts) controlan un error aislado de sesión y un fallo de la agenda. El segundo comprueba que el usuario mantiene el acceso a cultivos y puede reintentar la consulta.

## 4. Calidad y evidencia

### 4.1 Integración continua

El [flujo de GitHub Actions](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/.github/workflows/ci.yml) inicia tres trabajos independientes y construye la imagen tras su aprobación. Los cuatro trabajos terminaron correctamente en la [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612).

| Trabajo | Evidencia y resultado |
| --- | --- |
| Backend | `./mvnw -B verify` registró 236 pruebas aprobadas, cero fallos, cero errores y cero omisiones. Incluye siete casos de migración, cuatro de arquitectura y cinco de la política de reintentos. |
| Frontend | `npm ci` y `npm run build` instalaron las dependencias, comprobaron TypeScript y compilaron la aplicación. |
| Playwright | 57 pruebas aprobadas, sin fallos, omisiones ni resultados inestables en el proyecto `escritorio`. Incluye dos variantes P-055 y 15 recorridos de cinco perfiles a 360, 1024 y 1280 px. |
| Docker | Construcción de la imagen con el identificador del commit en `APP_VERSION`. La disponibilidad pública se evalúa en otra etapa. |

Fuentes de reproducción · [Migración desde V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/MigracionDesdeV1PruebaIntegracion.java) · [ArchUnit](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/ArquitecturaModulosTest.java) · [Reintentos](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/PoliticaReintentosTest.java) · [Perfiles](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/perfiles.spec.ts) · [Reportes de CI](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612#artifacts).

### 4.2 Cobertura del backend

Los contadores proceden del elemento raíz de `site/jacoco/jacoco.xml` en el artefacto `reportes-backend`. Cada porcentaje divide las unidades cubiertas entre las unidades totales de su categoría.

| Unidad | Cubiertas | Sin cubrir | Total | Cobertura |
| --- | ---: | ---: | ---: | ---: |
| Líneas | 4 892 | 359 | 5 251 | **93,16 %** |
| Instrucciones | 34 028 | 2 728 | 36 756 | 92,58 % |
| Métodos | 1 403 | 144 | 1 547 | 90,69 % |
| Ramas | 1 896 | 706 | 2 602 | 72,87 % |

Las 706 ramas sin cubrir señalan caminos de ejecución que conviene revisar. Estas medidas describen la ejecución del código Java. La adaptación de la interfaz y la aceptación de cada requisito se justifican con sus propios casos.

### 4.3 Análisis estático

El repositorio incluye dos exportaciones de SonarQube. Los valores describen el alcance y las reglas aplicados en cada análisis. SonarQube se documenta como una comprobación independiente de los cuatro trabajos de CI.

| Indicador | [Exportación inicial](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/evidencia/sonarqube/metricas-antes.json) | [Exportación posterior](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/evidencia/sonarqube/metricas-despues.json) |
| --- | ---: | ---: |
| Defectos detectados | 13 | 0 |
| Vulnerabilidades notificadas | 2 | 0 |
| Problemas de mantenibilidad (`code_smells`) | 1 027 | 0 |
| Densidad de líneas duplicadas | 0,1 % | 0,1 % |
| Estado del control de calidad | OK | OK |

La [configuración](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/sonar-project.properties) incluye el frontend en el análisis estático y lo excluye del cálculo de cobertura porque Playwright no genera LCOV en este flujo. La exportación posterior informa un 86,4 % de cobertura global de SonarQube y un 93,2 % de líneas. Este último coincide, al redondear a un decimal, con el 93,16 % de JaCoCo. Un conteo de cero hallazgos se limita a las reglas ejecutadas.

### 4.4 Alcance de la aceptación

La [matriz de regresión](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#22-regresión-de-v1) identifica 70 protocolos históricos por código, ocho por relación funcional y cuatro con necesidad de comprobación específica. Las pruebas aprobadas respaldan las funciones ejercitadas. Los umbrales de rendimiento, recuperación, disponibilidad y escalabilidad requieren mediciones independientes.

| Propiedad de calidad | Evidencia por registrar para la aceptación |
| --- | --- |
| RC-I2-04, RC-I2-05 y RC-I2-22 · Rendimiento, recursos y capacidad | Medir en Q2 con p95 hasta 3 s para texto y hasta 8 s para escena fría en celular físico. Medir transferencia de vistas, sostener 20 sesiones con p95 de hasta 3 s y hasta 1 % de errores y comprobar el incremento del 25 % de capacidad con los recursos ampliados. |
| RC-I2-07, RC-I2-09 y RC-I2-21 · Operabilidad, inclusividad y adaptabilidad | Recorridos sobre HTTPS con matriz de dispositivos y navegadores. Distinguir Chromium emulado, WebKit emulado y equipos físicos. Registrar teclado, foco, ampliación, contraste y consulta textual alternativa al 3D. |
| RC-I2-10 a RC-I2-13 · Fiabilidad, disponibilidad, recuperación y transporte | Registrar repetición de flujos con el candidato publicado, al menos 571 de 576 comprobaciones en 48 h, restauración en entorno independiente con copia de antigüedad máxima de 24 h y recuperación en 4 h, e integración en HTTPS con sesiones por perfil. |
| RC-I2-06 y calidad en uso · Juego y comprensión | Contrastar los cuatro recorridos y registrar con personas su comprensión de qué ganaron, con qué evidencia y qué pueden hacer después. |
| RC-I2-14 a RC-I2-20, RC-I2-23 y RC-I2-24 · Integridad, permisos, mantenibilidad y procedencia | Aprovechar las pruebas de integridad, roles, procedencia y arquitectura. Completar los casos manuales de auditoría, reconstrucción desde un clon, cambio de campaña y observación de incidencias según el Anexo B. |

[Contextos, medidas y umbrales](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [ISO/IEC 25010:2023](https://www.iso.org/standard/78176.html) · [ISO/IEC 25030:2019](https://www.iso.org/standard/72116.html) · [ISO/IEC 25019:2023](https://www.iso.org/standard/78177.html).

## 5. Herramientas y reproducción

| Capa | Herramientas comprobadas | Referencia |
| --- | --- | --- |
| Servidor | Java 21, Spring Boot 4.1.2 y Maven 3.10.0 mediante Wrapper 3.3.4. | [POM](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/pom.xml) · [Maven Wrapper](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/.mvn/wrapper/maven-wrapper.properties). |
| Interfaz | Node 22 en CI, React 19.3.1, TypeScript 5.9.3, Vite 8.3.8, Leaflet 1.9.4 y Three.js 0.187.0. | [Versiones resueltas](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/package-lock.json) · [CI](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/.github/workflows/ci.yml). |
| Datos y entrega | PostgreSQL 17 en Compose, Flyway hasta V11, Docker y GitHub Actions. El empaquetado sirve el frontend compilado desde el servidor. | [Compose](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docker-compose.yml) · [Migraciones](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/resources/db/migration) · [Dockerfile](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/Dockerfile). |
| Verificación | JUnit Jupiter 6.0.3 y Spring Boot Test, Testcontainers, ArchUnit 1.4.1, JaCoCo 0.8.13 y Playwright 1.64.1. | [POM](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/pom.xml) · [Bloque de navegador](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/playwright.config.ts) · [Versiones resueltas](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/package-lock.json). |

La [guía de desarrollo](../../README.md) identifica la rama, el commit de referencia y los comandos para generar los informes. La [etiqueta de V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/releases/tag/v1.0) identifica la primera entrega.

## 6. Evidencia complementaria

| Responsable funcional | Evidencia necesaria para la aceptación completa |
| --- | --- |
| Desarrollo y garantía de calidad | Correspondencia de los protocolos sin identificador explícito, variantes manuales y resultados de las pruebas de calidad bajo las condiciones del Anexo B. |
| Operación | URL HTTPS, versión publicada, acceso externo por perfil, disponibilidad, respaldo y restauración. |
| Equipo de revisión | Asignaciones y horas acordadas en D-03, revisión cruzada, dispositivos físicos y resultados de las pruebas de uso. |
| Gestión del proyecto | Informe oficial, video accesible y constancia de entrega. La revisión del material técnico no acredita por sí sola estos entregables. |
