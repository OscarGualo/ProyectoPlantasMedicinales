# Calidad del código V2 con SonarQube

Huertos Medicinales Comunitarios · techmOS  
Escuela Politécnica Nacional · Calidad de Software · Período 2026B  
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza

## 1. Alcance y entorno

El análisis estático cubre el código de `v2/`: backend Java 21 con Spring Boot 4.1.2, frontend TypeScript con React y Vite, hojas de estilo y pruebas. El código de V1 (`backend/` y `frontend/`) queda fuera. Los hallazgos se agrupan por característica de ISO/IEC 25010:2023 y se trazan a los requisitos de calidad del [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md).

| Elemento | Valor |
| --- | --- |
| Servidor | SonarQube Community Build 26.12.0.136340 en Docker, publicado solo en `127.0.0.1:9000` |
| Analizador | SonarScanner CLI 8.5.0.16571 en contenedor, red `techmos-sonar` |
| Perfiles | Sonar way comprehensive para Java, TypeScript y CSS. Sonar way core para HTML |
| Configuración | [`sonar-project.properties`](../../sonar-project.properties), versionada y sin secretos |
| Línea base | `origin/develop` en `1192262`, con el mismo perfil |
| Candidato | rama `correccion/sonar-calidad-v2`, `f011fa0`. Los commits posteriores añaden este documento y su evidencia, ignoran la caché del analizador y completan el lockfile; no cambian código analizado |
| Fecha | 17 de diciembre de 2026 |

La lista de hallazgos que entregó el equipo se obtuvo sobre `98f49ec`, que solo difiere de la línea base en un documento. Esa lista tenía 1 041 hallazgos y la línea base reproducida tiene 1 042. La diferencia es S7780 en `playwright.config.ts`, que también se corrige.

## 2. Resultado antes y después

| Medida | Línea base | Candidato |
| --- | ---: | ---: |
| Hallazgos abiertos | 1 042 | 0 |
| Bugs | 13 | 0 |
| Vulnerabilidades | 2 | 0 |
| Code smells | 1 027 | 0 |
| Security hotspots | 0 | 0 |
| Calificación de fiabilidad | E (5,0) | A (1,0) |
| Calificación de seguridad | D (4,0) | A (1,0) |
| Calificación de mantenibilidad | A (1,0) | A (1,0) |
| Deuda técnica estimada | 10 155 min | 0 min |
| Duplicación | 0,1 % | 0,1 % |
| Pruebas JUnit | 230 | 236 |
| Quality Gate | Aprobado, sin código nuevo que evaluar | Aprobado sobre todo el cambio frente a `develop`: 2 108 líneas nuevas, 0 violaciones nuevas, 82,2 % de cobertura del código nuevo (87,0 % de líneas) y 0 % de duplicación |
| Vulnerabilidades npm (`npm audit`) | 1 crítica: Vite 8.3.5, [GHSA-p4f5-76q4-ffq7](https://github.com/advisories/GHSA-p4f5-76q4-ffq7) | 0 |
| Dependencias Maven con aviso en OSV | 0 de 91 | 0 de 91, sin cambios en `pom.xml` |

La cobertura del backend se mantiene: JaCoCo mide 93,2 % de líneas antes y después, y 72,9 % y 72,8 % de ramas. SonarQube combina líneas y ramas. En la línea base informaba 69,1 % porque sumaba el frontend con 0 %, ya que no tiene reporte LCOV. En el candidato informa 86,4 %, con el frontend excluido solo de la cobertura (§6).

Los datos completos están en [evidencia/sonarqube](evidencia/sonarqube): `metricas-antes.json`, `metricas-despues.json`, `hallazgos-antes.csv`, `hallazgos-despues.csv`, `npm-audit-antes.json`, `npm-audit-despues.json` y `maven-osv-audit.json`.

## 3. Trazabilidad con ISO/IEC 25010 y el Anexo B

| Característica · subcaracterística | Requisito | Reglas | Corrección | Comprobación |
| --- | --- | --- | --- | --- |
| Seguridad · resistencia y autenticidad | [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15), RNF-I1-02 | java:S4502 | La ruta de restauración e2e deja de estar exenta del control CSRF (Diseño detalle: «Exigir el control CSRF en las escrituras que usan sesión»). La prueba obtiene el token y lo envía en `X-XSRF-TOKEN`. | `csrf.spec.ts`, P-063 y todos los casos de Playwright, que restauran datos con token |
| Seguridad · confidencialidad | [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13) | npm audit, java:S3330 | Vite 8.3.8 corrige la ejecución remota en el servidor de desarrollo. La cookie XSRF legible se acepta (§4). | `npm audit` sin hallazgos |
| Fiabilidad · ausencia de fallos | [RC-I2-10](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-10) | java:S2184, S2447, S5841, S6218; typescript:S9383, S6479 | Desbordamiento en el tamaño de cajas MP4, `Boolean` nulo, aserción vacía, igualdad de registros con arreglos, navegaciones sin esperar y claves de lista estables en lugar de índices. | `ValidadorClipTest`, `ForoPruebaIntegracion`, ingreso, registro y calendario en Playwright |
| Seguridad · integridad | [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14), RNF-I1-04 | java:S2229, S6809 | Los receptores de eventos exigen la transacción del publicador (`Propagation.MANDATORY`). Las llamadas internas ya no pasan por métodos `@Transactional` de la misma clase, porque el proxy no los intercepta. | Puntaje, revocación y revisión institucional en `mvnw verify` |
| Mantenibilidad · modularidad y reusabilidad | [RC-I2-17](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-17) | java:S1128, S1192, S2094, S6539 | Importaciones sin uso, literales repetidos convertidos en constantes y evento e2e con contenido. Los servicios orquestadores se aceptan (§4). | Compilación y `mvnw verify` |
| Mantenibilidad · facilidad de analizar | [RC-I2-18](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-18) | java:S3776, S3358, S1845, S1135, S135, S108; typescript:S3776, S3358, S4624; css:S4666, S125 | Métodos complejos divididos en pasos con nombre, ternarios anidados sustituidos por funciones o mapas, constantes que chocaban con accesores de registros renombradas y selectores CSS duplicados unidos. | `mvnw verify`, `tsc -b` y comparación de estilos computados (§3.1) |
| Mantenibilidad · facilidad de modificar | [RC-I2-19](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-19) | java:S107, S6916, S9435; typescript:S1874, S6759 | Registros de parámetros para versiones y ajustes, iconos y tipos de React con su nombre vigente, y props de solo lectura. | `tsc -b`, `npm run build` y Playwright |
| Mantenibilidad · capacidad para ser probado | [RC-I2-20](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-20) | java:S5838, S5778, S8786, S5961, S3577; typescript:S2925 | Aserciones específicas de AssertJ, una sola llamada por `assertThrows` y expresión regular lineal. En P-072, la espera fija se sustituye por la respuesta observable. | `mvnw verify` y `correcciones.spec.ts` |
| Capacidad de interacción · inclusividad | [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09), WCAG 2.2 | typescript:S6819, S9379, S6822, S4084 | `role="group"` pasa a `<fieldset>` y `role="status"` a `<output>`. El foco al abrir un formulario usa una referencia en lugar de `autoFocus`. Las listas con `role="list"` y los clips se aceptan (§4). | Playwright, incluido el grupo del checklist en `ciclo.spec.ts`, y revisión visual |

Las demás reglas de la línea base, de menor alcance, se corrigieron sin cambiar el comportamiento: variables y parámetros sin uso, expresiones simplificadas, APIs modernas de cadenas y números, e importaciones combinadas. Todas figuran en hallazgos-antes.csv.

### 3.1. Selectores CSS duplicados

Las segundas apariciones de los 35 selectores duplicados de `estilos.css` son reglas del rediseño que sobrescriben las originales, así que unirlas sin más podía cambiar qué regla gana. Cada unión se hizo en la dirección en que ninguna regla intermedia de igual especificidad, que pueda alcanzar el mismo elemento, declara la misma propiedad. Se descartaron los casos en que las clases nunca aparecen juntas en un mismo `className` de los componentes.

Para comprobar el resultado, se compararon todos los estilos computados, incluidos `::before` y `::after`, de 112 vistas (28 rutas) con la hoja unida y con la anterior a la unión, que ya incluía la regla del `fieldset`. Se cubrieron pantallas públicas, de líder, del MSP y de participante, a 390 y 1280 px, en esquema claro y oscuro. No hubo ninguna diferencia. Como control, la comparación con la hoja anterior a la regla del `fieldset` sí detecta el cambio de borde y relleno, lo que confirma que el cambio de hoja se refleja en los estilos medidos.

## 4. Hallazgos aceptados

Cada aceptación está acotada en `sonar-project.properties` a la regla y a los archivos revisados. Un caso nuevo de la misma regla en otro archivo vuelve a aparecer en el análisis.

| Regla | Ámbito | Razón | Riesgo y control |
| --- | --- | --- | --- |
| java:S3330 | `SeguridadConfig.repositorioCsrf` (`// NOSONAR`) | La SPA lee la cookie `XSRF-TOKEN` y la devuelve en `X-XSRF-TOKEN`, que es el patrón de Spring Security para una SPA del mismo origen. La cookie no contiene credenciales: la sesión viaja en `JSESSIONID`, que es `HttpOnly`. | El token se rota al ingresar y al cerrar sesión, con `SameSite=Lax`. P-063 y `csrf.spec.ts` |
| java:S3577 | `**/*PruebaIntegracion.java` | Es la convención del equipo, incluida explícitamente en Surefire (`pom.xml`) y usada en los informes. | Surefire ejecuta esas clases: 236 pruebas en `mvnw verify` |
| java:S5961 | `juego/JuegoPruebaIntegracion.java` | Los escenarios del Anexo C §2.1 verifican una secuencia de estados del puntaje. Dividirlos rompería esa secuencia. | Cada escenario se detiene en el primer estado incorrecto, que es el que hay que revisar |
| java:S6539 | `**/Servicio*.java` | `ServicioActividades`, `ServicioPuntaje` y `ServicioRevisionInstitucional` orquestan transacciones de negocio críticas (RV2-03.2). Partirlos cambiaría los límites transaccionales. | Se reduce su complejidad con métodos y registros internos. La división queda como deuda acotada para una iteración con pruebas de regresión dedicadas |
| java:S107 | Constructores de `Lote`, `MovimientoBodega`, `DetalleEtapa`, `ExpedienteHuerto`, `Integrante` y `AjustePuntaje` | Reflejan columnas `NOT NULL` e invariantes de la entidad que deben fijarse al crearla. | Los métodos de servicio con muchos parámetros sí se corrigieron con registros |
| typescript:S6747 | `paginas/escena/**` | `intensity`, `position` y similares son props de React Three Fiber tipadas por `@react-three/fiber`, no atributos del DOM. | `tsc -b` y la prueba de la escena 3D |
| typescript:S6822 | `EnEstaPagina`, `Mapa`, `gestion/Gestion`, `gestion/Misiones`, `publico/Aprender`, `publico/Fuentes` | Las siete listas usan `list-style: none`, y Safari con VoiceOver deja de anunciarlas como listas si no tienen `role="list"`. | Revisión de cada lista en `estilos.css` |
| typescript:S4084 | `gestion/ActividadDetalle`, `institucional/HitosMsp` | Los clips son evidencia de campo que sube el líder (RF-058, HU-057). El sistema no puede subtitular contenido de terceros, y WCAG 2.2 admite una declaración de conformidad parcial para ese caso. Junto al clip se muestran los datos escritos del hecho: en la actividad, su descripción; en la revisión del MSP, la finalidad, la etapa, la fecha y la planta o zona. | Los videos educativos propios (`VideoBajoDemanda`) sí tienen pistas de subtítulos |

## 5. Cómo repetir el análisis

1. Levantar el servidor una vez: `docker network create techmos-sonar` y `docker run -d --name techmos-sonarqube --network techmos-sonar -p 127.0.0.1:9000:9000 -v techmos_sonar_data:/opt/sonarqube/data -v techmos_sonar_ext:/opt/sonarqube/extensions -v techmos_sonar_logs:/opt/sonarqube/logs sonarqube:community`. Después, cambiar la contraseña de `admin`, crear el proyecto `techmos-v2` y asignarle los perfiles Sonar way comprehensive.
2. Guardar el token de análisis fuera del repositorio, protegido con DPAPI: `Read-Host -AsSecureString | ConvertFrom-SecureString | Set-Content "$env:LOCALAPPDATA\techmos-sonarqube\analysis-token.dpapi"`.
3. Desde la raíz del clon, ejecutar `v2\scripts\Analizar-SonarQube.ps1`. El script corre `mvnw clean verify` para Surefire y JaCoCo, compila el frontend y lanza el analizador en un contenedor. Con `-ReutilizarReportes` aprovecha los reportes ya generados de la misma revisión. En un worktree de git desactiva la lectura de SCM, porque `.git` es un archivo.
4. Para evaluar una rama completa, fijar antes el periodo de código nuevo en el análisis de `develop` (Configuración del proyecto → Código nuevo → Análisis específico). Por defecto, el periodo empieza en la versión anterior, y el script usa el commit como versión. Sin este ajuste, el Quality Gate juzga solo lo cambiado desde el último análisis y omite la cobertura cuando hay menos de 20 líneas nuevas.
5. Contrastar el resultado con §2. Un hallazgo nuevo se corrige o, si se acepta, se añade con su ámbito y su razón a `sonar-project.properties` y a §4.

## 6. Límites

- El análisis estático aporta evidencia sobre fiabilidad, seguridad y mantenibilidad, y sobre una parte de la accesibilidad. No sustituye las medidas del Anexo B que requieren ejecución, carga u observación de personas, que siguen pendientes según [Correcciones V2 §4](Correcciones_V2_techmOS.md#4-criterios-pendientes-de-evaluación-de-calidad).
- Las reglas de accesibilidad comprueban la estructura del marcado. La conformidad con WCAG 2.2 requiere además la revisión manual por criterio que indica RC-I2-09.
- El frontend no tiene cobertura medida: lo verifican los 57 casos de Playwright, que no generan un reporte LCOV. Por eso `sonar.coverage.exclusions` lo excluye de la métrica de cobertura y del umbral de cobertura del Quality Gate; las demás reglas sí lo analizan. Medir esa cobertura requeriría instrumentar el frontend durante las pruebas e2e.
