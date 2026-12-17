# Diseño de la V2 · Documento de resumen

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · Ingeniería de Software · ISWD652 Calidad de Software · Período 2026B\
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza\
**Versión 2 · 10 de diciembre de 2026**

## Índice

### Contenido

- [Parte I · Línea base y alcance del diseño de la V2](#parte-i--línea-base-y-alcance-del-diseño-de-la-v2)
  - [1. Fuentes del diseño](#1-fuentes-del-diseño)
  - [Acuerdos para el diseño](#acuerdos-para-el-diseño)
  - [2. Base técnica de V1 para el diseño de V2](#2-base-técnica-de-v1-para-el-diseño-de-v2)
  - [3. Matriz de alcance funcional de V2](#3-matriz-de-alcance-funcional-de-v2)
  - [4. Cómo se incorporará la calidad al diseño de V2](#4-cómo-se-incorporará-la-calidad-al-diseño-de-v2)
    - [4.1 Prioridad de las características (escala de 1 a 5)](#41-prioridad-de-las-características-escala-de-1-a-5)
  - [5. Reglas de dominio del diseño](#5-reglas-de-dominio-del-diseño)
    - [Clips, agenda y avisos en la aplicación](#clips-agenda-y-avisos-en-la-aplicación)
  - [6. Continuidad con la arquitectura](#6-continuidad-con-la-arquitectura)
- [Parte II · Arquitectura de la V2](#parte-ii--arquitectura-de-la-v2)
  - [1. Enfoque arquitectónico](#1-enfoque-arquitectónico)
  - [2. C4 nivel 1 · Contexto](#2-c4-nivel-1--contexto)
  - [3. C4 nivel 2 · Contenedores](#3-c4-nivel-2--contenedores)
  - [4. C4 nivel 3 · Componentes del servidor](#4-c4-nivel-3--componentes-del-servidor)
  - [5. C4 nivel 3 · Detalle de clips, agenda y avisos](#5-c4-nivel-3--detalle-de-clips-agenda-y-avisos)
  - [6. Operaciones que coordinan varios componentes](#6-operaciones-que-coordinan-varios-componentes)
  - [7. Calidad, despliegue y comprobación](#7-calidad-despliegue-y-comprobación)
- [Parte III · Modelo de datos y estados de la V2](#parte-iii--modelo-de-datos-y-estados-de-la-v2)
  - [1. Qué se conserva y qué se incorpora](#1-qué-se-conserva-y-qué-se-incorpora)
    - [1.1 Cambios por área](#11-cambios-por-área)
    - [1.2 Tablas de V1 y entidades nuevas de V2](#12-tablas-de-v1-y-entidades-nuevas-de-v2)
    - [1.2 Calidad que protege el modelo](#12-calidad-que-protege-el-modelo)
  - [2. Relaciones principales](#2-relaciones-principales)
    - [2.1 Acceso y publicación del huerto](#21-acceso-y-publicación-del-huerto)
    - [2.2 Cultivos, hechos, evidencias y agenda](#22-cultivos-hechos-evidencias-y-agenda)
    - [2.3 Puntuación, expedientes y respaldo](#23-puntuación-expedientes-y-respaldo)
    - [2.4 Relaciones de catálogo, bodega y foro](#24-relaciones-de-catálogo-bodega-y-foro)
  - [3. Estados principales](#3-estados-principales)
    - [3.1 Revisión y publicación del huerto](#31-revisión-y-publicación-del-huerto)
    - [3.2 Respaldo del hito y sus dos efectos de puntuación](#32-respaldo-del-hito-y-sus-dos-efectos-de-puntuación)
    - [3.3 Otros estados y decisiones](#33-otros-estados-y-decisiones)
  - [4. Migración y alcance del modelo físico](#4-migración-y-alcance-del-modelo-físico)
- [Parte IV · Diseño de software de Huertos Medicinales Comunitarios V2](#parte-iv--diseño-de-software-de-huertos-medicinales-comunitarios-v2)
  - [1. Organización y principios de diseño](#1-organización-y-principios-de-diseño)
    - [1.1 Módulos](#11-módulos)
    - [1.2 Principios](#12-principios)
    - [1.3 Patrones de diseño](#13-patrones-de-diseño)
    - [1.4 Calidad que guía el diseño de clases](#14-calidad-que-guía-el-diseño-de-clases)
  - [2. Diagramas de clases por módulo](#2-diagramas-de-clases-por-módulo)
    - [2.1 Identidad, pertenencia y autorización](#21-identidad-pertenencia-y-autorización)
    - [2.2 Huerto, expediente y revisión remota del MSP](#22-huerto-expediente-y-revisión-remota-del-msp)
    - [2.3 Consulta pública, cultivos y catálogo](#23-consulta-pública-cultivos-y-catálogo)
    - [2.4 Actividades, revisiones y evidencias](#24-actividades-revisiones-y-evidencias)
    - [2.5 Evaluación lunar extensible por etapa](#25-evaluación-lunar-extensible-por-etapa)
    - [2.6 Agenda y avisos internos](#26-agenda-y-avisos-internos)
    - [2.7 Bodega, lotes y movimientos](#27-bodega-lotes-y-movimientos)
    - [2.8 Juego, respaldos y puntuación](#28-juego-respaldos-y-puntuación)
    - [2.9 Foro, versiones y moderación](#29-foro-versiones-y-moderación)
    - [2.10 Plataforma y continuidad](#210-plataforma-y-continuidad)
  - [3. Colaboración entre módulos](#3-colaboración-entre-módulos)
  - [4. Comprobaciones que guían el diseño detallado](#4-comprobaciones-que-guían-el-diseño-detallado)
  - [5. Cobertura de los requisitos de la ERS 2.2](#5-cobertura-de-los-requisitos-de-la-ers-22)
    - [5.1 Requisitos e historias por módulo](#51-requisitos-e-historias-por-módulo)

### Índice de diagramas

| Parte | Figura | Diagrama | Archivo |
| :---: | :---: | --- | --- |
| I | [Figura 1](#resumen-pi-fig1) | Prioridad de las nueve características del modelo ISO/IEC 25010:2023 para la V2. | [SVG](v2/img/radar_prioridad_iso25010.svg) |
| II | [Figura 1](#resumen-pii-fig1) | Perfiles que interactúan con el sistema y servicio externo de cartografía. | [SVG](v2/diagramas/c4/01_nivel_1_contexto.svg) |
| II | [Figura 2](#resumen-pii-fig2) | Piezas ejecutables y almacén de datos. | [SVG](v2/diagramas/c4/02_nivel_2_contenedores.svg) |
| II | [Figura 3](#resumen-pii-fig3) | Componentes lógicos del servidor. | [SVG](v2/diagramas/c4/03_nivel_3_componentes_del_servidor.svg) |
| II | [Figura 4](#resumen-pii-fig4) | Responsabilidades dentro del servidor para evidencias, agenda y recordatorios. | [SVG](v2/diagramas/c4/04_nivel_3_clips_agenda_y_avisos.svg) |
| III | [Figura 1](#resumen-piii-fig1) | Conexiones entre los seis grupos de tablas. | [SVG](v2/diagramas/conexiones/01_mapa_conexion_grupos_de_tablas.svg) |
| III | [Figura 2](#resumen-piii-fig2) | Identidad, autorización, revisión y publicación. | [SVG](v2/diagramas/datos/01_comunidad_autoridad_y_expediente_del_huerto.svg) |
| III | [Figura 3](#resumen-piii-fig3) | Configuración del huerto, versiones del catálogo y procedencia de lecciones. | [SVG](v2/diagramas/datos/02_configuracion_catalogo_y_aprendizaje.svg) |
| III | [Figura 4](#resumen-piii-fig4) | Hechos y versiones, evidencias, controles y planificación. | [SVG](v2/diagramas/datos/03_ciclo_checklist_evidencias_y_agenda.svg) |
| III | [Figura 5](#resumen-piii-fig5) | Campañas, respaldos, expedientes de hito y alcance de decisiones institucionales. | [SVG](v2/diagramas/datos/05_juego_puntos_y_expediente_de_hito.svg) |
| III | [Figura 6](#resumen-piii-fig6) | Espacios y recursos de bodega, origen del lote y movimientos. | [SVG](v2/diagramas/datos/04_bodega_y_origen_de_lotes.svg) |
| III | [Figura 7](#resumen-piii-fig7) | Tema, respuesta y revisión de versiones del foro. | [SVG](v2/diagramas/datos/06_foro_participacion_y_versiones_visibles.svg) |
| III | [Figura 8](#resumen-piii-fig8) | Resultado observable de combinar el estado de revisión con la visibilidad (ERS, sección 4.1, RV2-03.1 y… | [SVG](v2/diagramas/estados/01_revision_del_huerto_expediente_remoto_y_publicacion.svg) |
| IV | [Figura 1](#resumen-piv-fig1) | Módulos del producto. | [SVG](v2/diagramas/conexiones/02_modulos_interfaz_y_servidor.svg) |
| IV | [Figura 2](#resumen-piv-fig2) | `AutorizacionAmbito` amplía la `AutorizacionHuerto` de V1 y la usan todos los módulos para las operaciones… | [SVG](v2/diagramas/clases/03_m1_servicios_identidad_y_acceso.svg) |
| IV | [Figura 3](#resumen-piv-fig3) | Entidades persistentes de M1 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/04_entidades_m1.svg) |
| IV | [Figura 4](#resumen-piv-fig4) | El alta de comunidad exige `ALTA_COMUNIDAD`. | [SVG](v2/diagramas/clases/05_m2_servicios_comunidades_y_pertenencia.svg) |
| IV | [Figura 5](#resumen-piv-fig5) | Entidades persistentes de M2 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/06_entidades_m2.svg) |
| IV | [Figura 6](#resumen-piv-fig6) | `EstadoFicha` no se guarda: se deriva de la revisión vigente, de su último expediente y decisión, y de la… | [SVG](v2/diagramas/clases/07_m3_servicios_huerto_ficha_y_cultivos.svg) |
| IV | [Figura 7](#resumen-piv-fig7) | Entidades persistentes de M3 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/08_entidades_m3.svg) |
| IV | [Figura 8](#resumen-piv-fig8) | El módulo institucional no modifica la publicación: devuelve la decisión y `ServicioFichaHuerto` la aplica,… | [SVG](v2/diagramas/clases/09_m4_servicios_revision_institucional.svg) |
| IV | [Figura 9](#resumen-piv-fig9) | Entidades persistentes de M4 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/10_entidades_m4.svg) |
| IV | [Figura 10](#resumen-piv-fig10) | Fachada de consulta pública. | [SVG](v2/diagramas/clases/02_patron_fachada_consulta_publica.svg) |
| IV | [Figura 11](#resumen-piv-fig11) | M6 no tiene tablas propias: solo lee proyecciones públicas de otros módulos. | [SVG](v2/diagramas/clases/13_m6_servicios_consulta_publica.svg) |
| IV | [Figura 12](#resumen-piv-fig12) | El contenido medicinal es de solo lectura para el líder (MSG-28, RF-023) y siempre se atribuye a su fuente y… | [SVG](v2/diagramas/clases/11_m5_servicios_catalogo_y_aprender.svg) |
| IV | [Figura 13](#resumen-piv-fig13) | Entidades persistentes de M5 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/12_entidades_m5.svg) |
| IV | [Figura 14](#resumen-piv-fig14) | Un solo tipo `Actividad` cubre las ocho etapas del ciclo de la Definición del proyecto y del MSP. | [SVG](v2/diagramas/clases/14_m7_servicios_ciclo_evidencias_y_calendario.svg) |
| IV | [Figura 15](#resumen-piv-fig15) | Entidades persistentes de M7 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/15_entidades_m7.svg) |
| IV | [Figura 16](#resumen-piv-fig16) | Estrategia lunar. | [SVG](v2/diagramas/clases/01_patron_estrategia_lunar.svg) |
| IV | [Figura 17](#resumen-piv-fig17) | El módulo está aislado: si una reducción futura del alcance excluye la agenda y los avisos, se retira… | [SVG](v2/diagramas/clases/16_m8_servicios_agenda_y_avisos.svg) |
| IV | [Figura 18](#resumen-piv-fig18) | Entidades persistentes de M8 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/17_entidades_m8.svg) |
| IV | [Figura 19](#resumen-piv-fig19) | Las categorías siguen la Definición del proyecto: herramientas, semillas, estacas, esquejes, plántulas y… | [SVG](v2/diagramas/clases/18_m9_servicios_bodega_y_lotes.svg) |
| IV | [Figura 20](#resumen-piv-fig20) | Entidades persistentes de M9 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/19_entidades_m9.svg) |
| IV | [Figura 21](#resumen-piv-fig21) | El juego sigue la Definición del proyecto: misiones, puntos, insignias, talentos certificados, niveles… | [SVG](v2/diagramas/clases/20_m10_servicios_juego_progreso_y_ranking.svg) |
| IV | [Figura 22](#resumen-piv-fig22) | Entidades persistentes de M10 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/21_entidades_m10.svg) |
| IV | [Figura 23](#resumen-piv-fig23) | Antes de proponer un aporte, `ServicioForo` comprueba que la persona pertenece a la comunidad y que aceptó… | [SVG](v2/diagramas/clases/22_m11_servicios_foro_y_moderacion.svg) |
| IV | [Figura 24](#resumen-piv-fig24) | Entidades persistentes de M11 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/23_entidades_m11.svg) |
| IV | [Figura 25](#resumen-piv-fig25) | Paquete `comun`, compartido por todos los módulos. | [SVG](v2/diagramas/clases/24_m12_servicios_plataforma_y_continuidad.svg) |
| IV | [Figura 26](#resumen-piv-fig26) | Mapa de comunicación entre módulos. | [SVG](v2/diagramas/conexiones/03_mapa_comunicacion_entre_modulos.svg) |
| IV | [Figura 27](#resumen-piv-fig27) | Comunicación entre módulos a nivel de clases. | [SVG](v2/diagramas/conexiones/04_comunicacion_entre_modulos_nivel_clases.svg) |

## Parte I · Línea base y alcance del diseño de la V2

**Huertos Medicinales Comunitarios · techmOS**  
**Línea base y alcance del diseño · Versión 2 · 10 de diciembre de 2026**

### 1. Fuentes del diseño

La línea base técnica de V1 es el commit `8108ab28e3901e4f6394a157f24a17481d718e60` de `develop`, identificado en la ERS de V2. En el código local se comprobó la misma versión de `backend/`, `frontend/` y los archivos de empaquetado y ejecución local. El documento de arquitectura y diseño de la entrega V1 tiene el mismo contenido en la copia local y en ese commit. El alcance objetivo se tomó de la ERS 2.2 y sus anexos A, B y C. Los identificadores de esta matriz permiten volver a esas fuentes. [Commit de referencia](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/8108ab28e3901e4f6394a157f24a17481d718e60) · [Arquitectura y diseño de V1](v1/06_Arquitectura_y_diseno_techmOS.md)

La definición del producto y la retroalimentación recibida sobre la V1 aportan los compromisos de esta versión. El prototipo visual *Huertos Medicinales Comunitarios* aporta contexto sobre perfiles, ciclo, inventario y juego. Los lineamientos del MSP aportan la referencia de dominio para el catálogo, los saberes y la poscosecha. La ERS registra las reglas del producto, y la sección 5 de este documento resume las reglas de dominio con las que trabaja el diseño.

### Acuerdos para el diseño

- Se conserva la base implementada de V1 en el repositorio. La V2 ampliará la aplicación existente, con React, Spring Boot y PostgreSQL como punto de partida.
- La ERS 2.2 y sus anexos son la referencia de alcance. El diseño cubre todos los requisitos de la V2 con las reglas de dominio de la sección 5. La definición inicial del proyecto aporta contexto para interpretar ese alcance.
- La V2 incluye los clips de video, la agenda y los avisos internos (RF-058, RF-083 y RF-144). Se diseñan en componentes y tablas separables (*Agenda y avisos*, `clip`, `labor_planificada`), de modo que una reducción futura del alcance los retire sin cambiar el resto de la arquitectura ni del modelo. El calendario lunar, el calendario de actividades realizadas y la historia visual con fotos autorizadas también forman parte del alcance.

### 2. Base técnica de V1 para el diseño de V2

| Vista de V1 | Base técnica que se toma como referencia | Fuente en el repositorio |
| --- | --- | --- |
| Contexto y contenedores, secciones 3–4 | Una aplicación Spring Boot entrega React y expone la API. PostgreSQL se configura por separado. El mapa toma las teselas de OpenStreetMap y los datos de huertos de la aplicación. Las fichas del MSP se cargan en PostgreSQL mediante una migración. | [Dockerfile](../Dockerfile) · [Compose](../docker-compose.yml) · [Mapa](../frontend/src/paginas/Mapa.tsx) |
| Componentes, secciones 5–6 | Diez paquetes Java organizan las funciones de la aplicación. La gestión usa sesión de servidor y autorización por huerto. Se confirmó el inventario de 76 archivos Java y 105 tipos con nombre. | [Paquetes Java](../backend/src/main/java/ec/epn/huertos) · [Seguridad](../backend/src/main/java/ec/epn/huertos/acceso/SeguridadConfig.java) · [Autorización por huerto](../backend/src/main/java/ec/epn/huertos/acceso/AutorizacionHuerto.java) |
| Dominio y datos, secciones 11.3–11.7 | El diagrama físico coincide con las 10 tablas, 90 columnas y 14 relaciones definidas por las migraciones. Las referencias compuestas vinculan cultivo, planta y zona al mismo huerto. La siembra conserva sus versiones y la fotografía asociada. | [Migraciones Flyway](../backend/src/main/resources/db/migration) |
| API y pantallas, secciones 11.8 y 11.11 | Las 24 operaciones de la API de uso normal corresponden a los controladores documentados. Los 11 archivos de pantalla se cargan desde las rutas React. La escena 3D ofrece una lista de zonas y cultivos como alternativa. | [Código del backend](../backend/src/main/java/ec/epn/huertos) · [Rutas web](../frontend/src/App.tsx) · [Recorrido 3D](../frontend/src/paginas/Recorrido3D.tsx) |
| Secuencias, sección 11.9 | El registro guarda la evidencia y la primera versión en una transacción. Un reenvío idéntico recupera el resultado previo. Corregir agrega otra versión. El reto consulta las siembras vigentes y decide si corresponde la insignia comunitaria. | [Servicio de actividades](../backend/src/main/java/ec/epn/huertos/actividades/ServicioActividades.java) · [Servicio de retos](../backend/src/main/java/ec/epn/huertos/retos/ServicioRetos.java) |

### 3. Matriz de alcance funcional de V2

| Capacidad y paquete | Base que se puede reutilizar | Trabajo de diseño que exige la V2 | Referencia de requisitos |
| --- | --- | --- | --- |
| Identidad y comunidad · I2-01 | Sesión y cierre de sesión, gestión acotada al huerto asignado, entidades Usuario, Comunidad y Huerto. | Incorporar registro del participante, tres aceptaciones versionadas, solicitud y confirmación del vínculo, altas y cambios de miembros, y autorización o revocación del líder. Definir permisos por operación y ámbito vigente. | ERS, secciones 2.3, 3.3–3.4 · RF-032 a RF-035, RF-087 a RF-089, RF-122, RF-125 · OB-12 a OB-14 |
| Publicación y validación del MSP · I2-02/I2-03 | El líder publica un huerto con nombre y coordenadas. La consulta pública filtra por publicación. | El líder habilitado envía desde la aplicación la versión de la ficha con sus datos y respaldos. El representante del MSP revisa el expediente a distancia y registra si valida u observa. El líder conserva la gestión privada mientras espera y confirma la publicación cuando la validación está vigente. Una modificación relevante o revocación retira la ficha pública. La verificación de respaldos de hitos se registra por separado. | ERS, secciones 2.3 y 4.1 · RF-036, RF-086, RF-090 a RF-095, RF-135, RF-142, RF-146, RF-150 · OB-08, RP-06 |
| Catálogo, aprendizaje y fuentes · I2-02 | Fichas institucionales activas precargadas, selección por el líder y foto propia del huerto. | Añadir alta, versionado y desactivación por el perfil MSP habilitado, procedencia visible, lecciones en **Aprender** y consulta de fuentes. El líder selecciona fichas y gestiona la foto del huerto. | RF-021 a RF-024, RF-105 a RF-109, RF-118 · OB-05, OB-10, OB-15 |
| Mapa, huerto virtual y experiencia de uso · I2-03/I2-08 | Mapa del Ecuador, ficha, escena generada desde zonas y cultivos, configuración de diseño y cerca, calendario y alternativas de consulta. | Mantener la consulta con la regla de publicación V2. Precisar tipos de huerto y cerca, nomenclatura, representación de los hitos, iconografía y estados comprensibles en los dispositivos de evaluación. | ERS, secciones 3.1–3.2 · RF-007 a RF-011, RF-116, RF-151 · OB-01 a OB-03, RP-04 |
| Ciclo agrícola, calendario y saberes · I2-04 | Siembra con foto, fecha local del huerto, fases lunares, bitácora, historial y control de reenvíos. | Extender el registro a preparación, cuidados, baño, cosecha, limpieza, secado y empaquetado. Incorporar señalética, ritual de gratitud, revisión versionada de la lista de chequeo, calendario de hechos e historia visual con autorización por foto. Mostrar el clip en el detalle autorizado de la actividad y las fechas futuras y sus avisos en la agenda del huerto. | ERS, secciones 3.5 y 4.2 · RF-048 a RF-058, RF-083 a RF-085, RF-096 a RF-102, RF-127, RF-144, RF-156 a RF-157, RF-160 · OB-06, RP-03 |
| Bodega y lotes · I2-05 | Huerto, cultivos y siembras como referencias de origen. | Incorporar espacios, condiciones declaradas, herramientas, implementos, semillas y abonos. Diseñar lotes con origen, etiqueta, localización, caducidad informada y movimientos sin duplicación ni salidas superiores a las existencias. | ERS, sección 3.6 · RF-055, RF-059 a RF-065, RF-103 a RF-104, RF-124, RF-147 · OB-11 |
| Misiones, progreso y rankings · I2-06 | Reto e insignia *Documentación lunar*, calculada desde siembras vigentes con evidencia y condición lunar conforme. | Conservar la insignia heredada e incorporar misiones, puntos, niveles, talentos y rankings de huertos y comunidades. Distinguir el puntaje reportado del tablero privado y el puntaje público con verificación vigente del MSP. Una corrección o revocación debe revisar el respaldo afectado sin retirar una recompensa si otro respaldo válido la sostiene según las reglas aplicables. | ERS, secciones 3.7, 4.1 y 4.3 · RF-066 a RF-075, RF-112 a RF-114, RF-128, RF-145, RF-154 a RF-155, RF-159 · OB-04, OB-07, RP-01 a RP-02 |
| Foro · I2-07 | Sesión, comunidades y controles de acceso por huerto como base para extender autorización. | Añadir lectura pública, temas, respuestas y versiones de aportes. El líder revisa los aportes pendientes de su comunidad. El moderador puede retirar publicaciones según su ámbito. Conservar autoría, motivo e historial y aplicar la aceptación vigente de las reglas. | ERS, secciones 2.3, 3.8 y 4.1 · RF-076 a RF-082, RF-115, RF-139, RF-152, RF-158 · OB-09, OB-14, RP-05 |
| Continuidad del producto y de la entrega · I2-00/I2-09/I2-10/I2-11 | Esquema migrado por Flyway, ejecución integrada en Docker y evidencia de verificación de V1. | Diseñar la migración de los datos existentes, documentar herramientas y actualizar las evidencias junto con los cambios. Conservar el inventario de 82 protocolos V1 para regresión. El despliegue de evaluación deberá permitir la revisión por perfiles, con HTTPS y datos ficticios. | RF-126 · RT-V2-01 y RT-V2-04 · Anexo C, secciones 1.3 y 2.2 · CG-2 a CG-5, RP-07 |

### 4. Cómo se incorporará la calidad al diseño de V2

El modelo de calidad de producto ISO/IEC 25010:2023 tiene nueve características y cuarenta subcaracterísticas, y el Anexo B clasifica todas ellas. Identifica 15 exigencias explícitas de la retroalimentación, 19 prioridades del proyecto, 3 aplicaciones de alcance acotado y 3 subcaracterísticas fuera del compromiso específico.

Los anexos A y B especifican qué debe cumplir el producto y cómo se comprobará. Los documentos de arquitectura, datos y diseño de software documentan cómo lo soporta la solución, tanto al reutilizar mecanismos de V1 como al diseñar los que hagan falta. La sección 5 fija las decisiones de alcance que condicionan esa solución. La conformidad se comprobará al ejecutar los casos sobre el candidato de V2.

| Característica del modelo | Qué documentará el diseño |
| --- | --- |
| Adecuación funcional · RC-I2-01 a RC-I2-03 | Rutas por perfil y reglas de publicación, puntaje y existencias. Conservar el contexto al navegar entre mapa, huerto, actividad y misión. |
| Eficiencia en el desempeño · RC-I2-04, RC-I2-05 y RC-I2-22 | Carga de las vistas iniciales, la escena 3D y el ranking. Relacionar las decisiones de interfaz, consultas y capacidad bajo carga con el perfil Q2. |
| Compatibilidad · RC-I2-23 y P-V2-03 | Coexistencia del entorno de prueba mediante configuración y puertos propios. Intercambio de coordenadas y teselas con el mapa base, atribución y respuesta cuando este falle. El Anexo B acota la cobertura a esos escenarios. |
| Capacidad de interacción · RC-I2-06 a RC-I2-09 | Estados y acciones comprensibles, mensajes con una acción para continuar, recuperación de envíos, teclado, foco, contraste, ampliación y alternativa a la escena 3D. |
| Fiabilidad · RC-I2-10 a RC-I2-12 | Recorridos repetibles, comprobación externa de disponibilidad y procedimiento para restaurar registros y evidencias. |
| Seguridad · RC-I2-13 a RC-I2-16 | Identidad, ámbito y vigencia de permisos, transporte protegido, evidencia privada, cambios atómicos y autoría de decisiones. |
| Mantenibilidad · RC-I2-17 a RC-I2-20 | Límites entre módulos, diagnóstico, cambios de recompensas sin alterar campañas previas y verificación reproducible. |
| Flexibilidad · RC-I2-21 a RC-I2-23 | Uso en los dispositivos previstos, escalabilidad al ampliar recursos y procedimiento de instalación reproducible. |
| Protección (safety) · RC-I2-24 | Restricciones y advertencias sobre el contenido educativo. Conservar la procedencia institucional y controlar la publicación cuando falte una fuente o autorización aplicable. |

#### 4.1 Prioridad de las características (escala de 1 a 5)

No todas las características pesan igual en el diseño. Como muestra una telaraña de calidad, un sistema no puede llevar todas las características al máximo: reforzar una suele costar en otra. Por eso el equipo asignó a cada característica una prioridad de 1 a 5 según cuatro criterios:

1. la política de calidad de techmOS: Adecuación funcional, Capacidad de interacción y Mantenibilidad son la base de calidad de todo producto del equipo;
2. cuántas subcaracterísticas son exigencias explícitas (**E**) o prioridades del proyecto (**P**) en el Anexo B;
3. el riesgo que tendría su incumplimiento para las comunidades, el MSP y la operación del producto;
4. si la característica obliga a tomar decisiones de arquitectura o si basta con aplicar prácticas estándar y medirla.

| Valor | Significado en el diseño |
| ---: | --- |
| 5 | Guía las decisiones de arquitectura. Tiene exigencias explícitas y su falla afecta a personas o datos. |
| 4 | Alta. Se diseña y prueba de forma específica en los recorridos principales. |
| 3 | Media. Se atiende con mecanismos estándar y se mide con un umbral acordado. |
| 2 | Acotada a escenarios concretos. |
| 1 | Fuera del compromiso específico de la V2. |

<a name="resumen-pi-fig1"></a>
![Telaraña de prioridad de calidad según ISO/IEC 25010:2023](v2/img/radar_prioridad_iso25010.svg)

**Figura 1.** Prioridad de las nueve características del modelo ISO/IEC 25010:2023 para la V2.

##### Síntesis de la priorización

| # | Característica | Prioridad | Subcaracterísticas priorizadas | En una frase |
| :---: | --- | :---: | --- | --- |
| 1 | **Adecuación funcional** | 5 | Correctitud · Completitud · Pertinencia | Que la fase lunar, los puntos, las existencias y la publicación salgan bien. |
| 2 | **Capacidad de interacción** | 5 | Facilidad de operación · Protección contra errores · Involucramiento · Inclusividad | Que una persona de la comunidad la use desde el celular y no pierda lo que ingresó. |
| 3 | **Mantenibilidad** | 5 | Modularidad · Facilidad de modificar · Facilidad de analizar · Capacidad para ser probado | Que ajustar una regla del dominio no rompa lo demás. |
| 4 | **Seguridad** | 4 | Confidencialidad · Integridad · Autenticidad | Que cada uno vea y cambie solo lo que le toca. |

- Las tres primeras son la base de calidad de todo producto de techmOS. Seguridad es la siguiente porque el producto maneja datos personales y decisiones del MSP.
- Las subcaracterísticas listadas son las exigidas (E) en el Anexo B. Adecuación funcional no tiene ninguna E, así que se listan sus tres P.
- El resto queda así: Fiabilidad 4; Eficiencia, Flexibilidad y Protección 3; Compatibilidad 2. Las definiciones y la justificación completa están a continuación.

**Qué evalúa cada característica.** Las definiciones siguen la norma ISO/IEC 25010:2023. Las subcaracterísticas llevan entre paréntesis la clase que les asignó el Anexo B:

| Clase | Significado |
| :---: | --- |
| E | Exigencia explícita de la retroalimentación sobre la V1. |
| P | Prioridad del proyecto. |
| A | Cobertura acotada. |
| F | Fuera del compromiso específico. |

| Característica | Qué evalúa | Subcaracterísticas y clase en el Anexo B |
| --- | --- | --- |
| Adecuación funcional | Que el producto ofrezca las funciones que se necesitan, que den resultados correctos y que sirvan para la tarea prevista. | Completitud (P), correctitud (P) y pertinencia (P). |
| Eficiencia en el desempeño | Que responda en el tiempo esperado con un uso razonable de recursos como CPU, memoria y red, y con la carga prevista. | Comportamiento temporal (P), utilización de recursos (P) y capacidad (P). |
| Compatibilidad | Que conviva con otros productos en un mismo entorno y que intercambie información con ellos. | Coexistencia (A) e interoperabilidad (A). |
| Capacidad de interacción | Que personas concretas entiendan, aprendan y usen el producto, que se recuperen de sus errores y que puedan usarlo sin importar sus capacidades. Antes se llamaba usabilidad. | Reconocibilidad de la adecuación (P), aprendizaje (P), facilidad de operación (E), protección contra errores de usuario (E), involucramiento (E), inclusividad (E), asistencia al usuario (P) y autodescriptividad (P). |
| Fiabilidad | Que funcione sin fallar durante el tiempo previsto, que esté disponible y que se recupere si algo falla. | Ausencia de fallos (E), disponibilidad (E), tolerancia a fallos (P) y capacidad de recuperación (P). |
| Seguridad | Que proteja la información, de modo que cada persona acceda solo según su autorización, que nada se altere indebidamente y que se sepa quién hizo cada cosa. | Confidencialidad (E), integridad (E), no repudio (F), responsabilidad y rendición de cuentas (P), autenticidad (E) y resistencia (P). |
| Mantenibilidad | Que el producto se pueda analizar, modificar y probar con eficacia, sin degradar otras partes. | Modularidad (E), reusabilidad (A), facilidad de analizar (E), facilidad de modificar (E) y capacidad para ser probado (E). |
| Flexibilidad | Que se adapte a otros dispositivos, navegadores, cargas y entornos, y que se pueda instalar con facilidad. Antes se llamaba portabilidad. | Adaptabilidad (E), escalabilidad (E), instalabilidad (P) y reemplazabilidad (F). |
| Protección (safety) | Que evite poner en peligro la vida, la salud, la propiedad o el ambiente. No es lo mismo que seguridad (security): la seguridad protege los datos y la protección protege a las personas. | Restricción operativa (P), identificación de riesgos (P), protección ante fallos (P), advertencia de peligro (P) e integración segura (F). |

**Prioridad y justificación.** La tabla siguiente asigna el valor de la escala a cada característica y explica por qué.

| Característica | E · P · A · F en el Anexo B | Prioridad | Justificación |
| --- | --- | ---: | --- |
| **Adecuación funcional** | 0 · 3 · 0 · 0 | **5** | Es una de las tres características base de la política de calidad del equipo. Es la razón de ser del producto: fase lunar, permisos, puntajes, existencias y publicación deben ser completos, correctos y pertinentes. Se asegura con los 160 RF de la ERS, sus casos P-V2 y una sola regla por servicio. |
| **Capacidad de interacción** | 4 · 4 · 0 · 0 | **5** | También es característica base, y además es la característica con más exigencias explícitas. Las personas usuarias son de comunidades con distinta experiencia digital y usan sobre todo el celular. El juego y el aprendizaje solo funcionan si la persona entiende qué hacer y puede recuperarse de un error. |
| **Mantenibilidad** | 4 · 0 · 1 · 0 | **5** | Es la tercera característica base, y la más demandada durante el ciclo de vida del software. En la V2, la mitad de los RF dependen de reglas de dominio (calendario lunar, campaña, verificación del MSP, permisos y foro) que el piloto con las comunidades y el MSP puede afinar, así que esas reglas deben poder cambiar con impacto localizado. Por eso esta característica justifica el monolito modular, las reglas versionadas y el reloj inyectable. |
| Seguridad | 3 · 2 · 0 · 1 | 4 | Es la siguiente prioridad. Maneja datos personales de los integrantes, evidencias privadas y decisiones del MSP, y cada operación depende del permiso, el ámbito y la vigencia. Tiene 3 exigencias explícitas y se diseña y prueba en todos los recorridos protegidos. |
| Fiabilidad | 2 · 2 · 0 · 0 | 4 | La evaluación necesita un candidato disponible, recorridos repetibles y una restauración probada. Las alternativas textuales cubren las fallas del mapa y de la escena 3D. |
| Eficiencia en el desempeño | 0 · 3 · 0 · 0 | 3 | La carga del piloto es acotada. Importa que el mapa y el 3D abran en un celular dentro del umbral del perfil Q2, lo que se logra con carga bajo demanda. |
| Flexibilidad | 2 · 1 · 0 · 1 | 3 | Debe operar en varios navegadores y dispositivos (escritorio, tableta y celular) y escalar al ampliar recursos. Se resuelve con una interfaz responsiva única y una imagen Docker reproducible. |
| Protección (safety) | 0 · 4 · 0 · 1 | 3 | En software sin hardware la protección suele ser mínima, pero aquí el contenido medicinal podría inducir un uso inadecuado de plantas, con riesgo para la salud. Se mitiga con contenido institucional de solo lectura, fuente visible y advertencias. |
| Compatibilidad | 0 · 0 · 2 · 0 | 2 | Se limita a convivir en el entorno de prueba y a consumir las teselas del mapa base con atribución. |

**Las tres prioridades.** Adecuación funcional, Capacidad de interacción y Mantenibilidad reciben 5 por ser la base de calidad del equipo. Seguridad (4) y Fiabilidad (4) quedan como prioridad alta. **Compromisos aceptados:**
- **Seguridad frente a eficiencia.** Revalidar la vigencia del permiso en cada operación cuesta una consulta extra, y eso se acepta.
- **Mantenibilidad frente a flexibilidad.** Se mantiene un solo despliegue en lugar de microservicios. Así la escalabilidad se logra ampliando los recursos de una sola instancia.
- **Capacidad de interacción frente a eficiencia.** Las alternativas textuales al mapa y al 3D agregan vistas que hay que mantener, a cambio de que la consulta funcione en cualquier dispositivo.

El soporte de cada una de las 40 subcaracterísticas en la arquitectura se detalla en la [arquitectura detallada, sección 7.1](Arquitectura_y_diseno_techmOS.md#71-prioridad-iso-25010-y-tácticas-de-arquitectura).

### 5. Reglas de dominio del diseño

Estas son las reglas de dominio con las que el diseño resuelve el comportamiento de la V2. Cada valor que el piloto con las comunidades y el MSP pudiera afinar queda en un solo lugar: una regla intercambiable, datos versionados o un módulo separable. Así, un ajuste posterior cambia ese punto y no la estructura.

| Tema | Qué define | Cómo lo resuelve el diseño |
| --- | --- | --- |
| Nombre del producto | Nombre visible en la interfaz. | El nombre **Huertos Medicinales Comunitarios** se muestra en navegación, inicio y título de página (RF-116). |
| Clips, agenda y avisos | Evidencia en video, labores planificadas y recordatorios internos. | Forman parte de la V2 como componentes separables: el módulo M8 de agenda y avisos, el clip en `ServicioEvidencias` y sus tablas propias. |
| Verificación de hitos | Decisión del MSP sobre los respaldos que cuentan para el puntaje público. | Una decisión MSP por hito y versión de expediente, con verificación explícita de cada respaldo usado en la puntuación (`ExpedienteHito`, `DecisionHito`). Sin revisión vigente no hay publicación (RF-142). |
| Calendario lunar | Fase, cortes, secuencia y controles por etapa; calendario, lista de chequeo y elegibilidad de hitos. | Patrón Estrategia con una regla por etapa: preparación en luna oscura; siembra en creciente o llena; cosecha en creciente o llena para hojas, flores y frutos, y en menguante para semillas y raíces (RV2-12). Cada evaluación guarda la versión de la regla. |
| Campaña y recompensas | Período, cuatro misiones, recompensas, niveles y evidencia de talento. | Campaña con las cuatro misiones, puntos y niveles (aprendiz, oficial y maestro) de la ERS, sección 4.3, guardados como datos versionados en `MisionCampana`. Un cambio crea una campaña nueva sin alterar los resultados históricos. |
| Facultades del MSP y visibilidad | Alcance del MSP, contenido del expediente, visibilidad de datos, evidencias, historial y retención. | Permisos `REVISION_MSP` y `CATALOGO_MSP` con ámbito territorial. Expediente remoto con acceso registrado. Lo privado se entrega solo con permiso vigente, y la galería pública muestra solo fotos autorizadas de huertos publicados. |
| Moderación del foro | Revisión del líder y del moderador y motivos de rechazo o retiro. | El líder aprueba o rechaza los aportes de su comunidad. El moderador, con permiso `MODERACION`, retira lo publicado indicando la regla y el motivo. |
| Alta de comunidad y aceptaciones | Quién inicia la comunidad y el primer huerto, vinculación de integrantes y versiones de las aceptaciones. | El permiso `ALTA_COMUNIDAD` crea la comunidad, su primer huerto y el liderazgo en una transacción. Hay tres documentos versionados (términos, datos personales y reglas del foro), y una versión nueva exige volver a aceptar. |
| Entorno de evaluación | Alojamiento, dispositivos y límites de carga de clips. | Imagen Docker única servida por HTTPS, interfaz responsiva para escritorio, tableta y celular, y límites de clip como parámetros de configuración. |
| Coordenadas en Ecuador | Validación de coordenadas, incluidos Galápagos y casos de frontera. | Control del rango numérico al guardar la ficha y revisión de la ubicación por el MSP en el expediente. Un criterio geográfico más preciso solo cambiaría la validación de `RevisionHuerto`. |

#### Clips, agenda y avisos en la aplicación

| Función incluida | Comportamiento visible |
| --- | --- |
| Clip de video · RF-058 · HU-057 | El líder puede adjuntar un clip como evidencia adicional. Se reproduce en el detalle de la actividad para las personas con acceso a la evidencia. Si el archivo incumple los límites, el formulario explica el motivo y conserva los demás datos. |
| Agenda · RF-144 · HU-059 | El líder programa una fecha futura para una labor del huerto. La agenda muestra la labor como **Planificada**. El registro de lo que ocurrió se crea mediante el flujo de actividad realizada y conserva su propia fecha y evidencia. |
| Avisos · RF-083 · HU-058 | La aplicación muestra un recordatorio interno de la labor y su fecha prevista al destinatario autorizado. Desde el aviso se puede abrir la labor en la agenda del huerto. |

### 6. Continuidad con la arquitectura

La arquitectura parte del monolito modular ya implementado y del alcance funcional de esta matriz. Las decisiones de arquitectura y diseño se documentan con sus requisitos y casos de verificación, incluidos P-V2-08-05701, P-V2-08-05901 y P-V2-08-05801 para clip, agenda y aviso, respectivamente.


## Parte II · Arquitectura de la V2

**Huertos Medicinales Comunitarios · techmOS**  
**Arquitectura y vistas C4 · Versión 2 · 10 de diciembre de 2026**

### 1. Enfoque arquitectónico

La V2 amplía el **monolito modular** de la V1. Conserva React y TypeScript en el navegador, Java y Spring Boot para la API, y PostgreSQL con Flyway para los datos. La imagen Docker sigue compilando la interfaz e incorporándola al servidor. En el entorno de evaluación, el navegador carga la aplicación y consulta la API desde el mismo origen HTTPS.

Esta estructura permite extender las funciones que ya existen y coordinar en una transacción operaciones que comparten datos. Los módulos de V2 exponen operaciones para colaborar dentro de la aplicación. Cada módulo conserva el control de sus escrituras. Las vistas siguientes describen la arquitectura objetivo a partir del commit de V1 `8108ab28` y la ERS 2.2. [Línea base y alcance](#parte-i--línea-base-y-alcance-del-diseño-de-la-v2) · [Documento de V1](v1/06_Arquitectura_y_diseno_techmOS.md) · [Empaquetado existente](../Dockerfile)

### 2. C4 nivel 1 · Contexto

<a name="resumen-pii-fig1"></a>
```mermaid
flowchart LR
    visitante(["Visitante"])
    participante(["Participante"])
    lider(["Líder comunitario"])
    msp(["Representante del MSP"])
    moderador(["Moderador del foro"])
    sistema["Huertos Medicinales Comunitarios<br/>Sistema web de gestión, aprendizaje y participación"]
    mapa["OpenStreetMap<br/>Servicio externo de mapa base"]

    visitante -->|"Consulta mapa, huertos, aprendizaje, ranking y foro público"| sistema
    participante -->|"Gestiona su cuenta, solicita vínculo, inicia misiones y aporta al foro"| sistema
    lider -->|"Gestiona el huerto, programa labores, registra hechos y evidencias, revisa aportes"| sistema
    msp -->|"Autoriza líderes y revisa huertos, respaldos y catálogo según su permiso"| sistema
    moderador -->|"Retira publicaciones del foro dentro de su ámbito"| sistema
    sistema -->|"Solicita teselas para mostrar el mapa base"| mapa

    classDef persona fill:#eaf2f8,stroke:#35617d,color:#183149
    classDef interno fill:#dcefe3,stroke:#36664c,color:#1b3e2c
    classDef externo fill:#f2f3f5,stroke:#64748b,color:#1f2937
    class visitante,participante,lider,msp,moderador persona
    class sistema interno
    class mapa externo
```

**Figura 1.** Perfiles que interactúan con el sistema y servicio externo de cartografía.

Un usuario autenticado puede tener más de una función. La aplicación evalúa cada operación con el permiso y el ámbito vigentes. La comunidad elige al líder y el representante del MSP registra su autorización desde su cuenta. Para la publicación, el líder habilitado envía desde la aplicación una versión de la ficha con sus datos y respaldos. El representante revisa el expediente a distancia y registra si valida u observa. Durante la evaluación trabaja con expedientes ficticios identificados como parte del demostrador. El catálogo y las lecciones citan los lineamientos y demás fuentes institucionales.

El calendario lunar calcula la fase a partir de la fecha y la zona del huerto mediante la biblioteca que ya usa el servidor. La cartografía base sirve para la presentación del mapa. Los registros de huertos y su visibilidad se resuelven en el producto y se pueden consultar mediante una lista cuando falle el mapa.

### 3. C4 nivel 2 · Contenedores

<a name="resumen-pii-fig2"></a>
```mermaid
flowchart LR
    personas(["Personas usuarias<br/>Navegador de escritorio, laptop, tableta o celular"])
    mapa["OpenStreetMap<br/>Teselas del mapa base"]

    subgraph producto["Huertos Medicinales Comunitarios V2"]
        web["Interfaz web<br/>React, TypeScript, Vite, Leaflet y Three.js<br/>Consulta pública, gestión y revisión"]
        api["Aplicación de servidor<br/>Java, Spring Boot y Spring Security<br/>API REST, sesión, reglas y entrega de la interfaz"]
        datos[("PostgreSQL<br/>Datos, revisiones, evidencias y agenda<br/>Migraciones Flyway")]
    end

    personas -->|"Abren la aplicación web"| web
    api -->|"Sirve los archivos compilados"| web
    web -->|"HTTPS del mismo origen: JSON, adjuntos y reproducción"| api
    web -->|"HTTPS: carga teselas"| mapa
    api -->|"JDBC: consulta y guarda en transacciones"| datos

    classDef persona fill:#eaf2f8,stroke:#35617d,color:#183149
    classDef interno fill:#dcefe3,stroke:#36664c,color:#1b3e2c
    classDef externo fill:#f2f3f5,stroke:#64748b,color:#1f2937
    class personas persona
    class web,api,datos interno
    class mapa externo
```

**Figura 2.** Piezas ejecutables y almacén de datos. La interfaz se ejecuta en el navegador y se distribuye en la misma imagen que el servidor. PostgreSQL se ejecuta por separado.

| Contenedor | Responsabilidad en V2 | Punto de partida en el repositorio |
| --- | --- | --- |
| Interfaz web | Mantener mapa, ficha, 3D, calendario y gestión. Incorporar registro, aprendizaje, expediente, foro, tablero, bodega, agenda y avisos. Cargar las rutas y la escena bajo demanda. Solicitar el clip al abrir el reproductor. | [Rutas React](../v2/frontend/src/App.tsx) · [Cliente HTTP](../v2/frontend/src/api/cliente.ts) · [Alternativa del 3D](../v2/frontend/src/paginas/Recorrido3D.tsx) |
| Servidor | Resolver sesión, permisos, validación y reglas de negocio antes de escribir o devolver datos. Exponer respuestas públicas con los campos autorizados y entregar archivos con el permiso correspondiente. | [Paquetes Java](../backend/src/main/java/ec/epn/huertos) · [Configuración de seguridad](../backend/src/main/java/ec/epn/huertos/acceso/SeguridadConfig.java) · [Configuración de aplicación](../backend/src/main/resources/application.yml) |
| PostgreSQL | Conservar registros y relaciones de V1, ampliar el esquema con migraciones Flyway y persistir el historial de las nuevas funciones. Los archivos se guardan junto a sus metadatos en la misma base transaccional. | [Migraciones V1–V4](../backend/src/main/resources/db/migration) · [Compose](../docker-compose.yml) |

La API recibe los archivos con solicitudes multipart. Las lecturas habituales de mapa, ficha, bitácora, agenda y ranking recuperan datos estructurados. La reproducción del clip abre un recurso de la API y permite lecturas parciales del archivo, con autorización en cada solicitud. El calendario lunar, el calendario de hechos y la agenda de labores futuras tienen respuestas diferenciadas aunque se presenten en una misma pantalla.

### 4. C4 nivel 3 · Componentes del servidor

<a name="resumen-pii-fig3"></a>
```mermaid
flowchart TB
    web["Interfaz React<br/>Contenedor cliente"]

    subgraph servidor["Aplicación Spring Boot"]
        entrada["Controladores y acceso<br/>API REST y permisos"]
        publico["Consulta pública<br/>Compone vistas públicas"]
        gestion["Operaciones de aplicación<br/>Coordina casos de uso"]

        huerto["Comunidad y huerto<br/>Ficha, zonas y cultivos"]
        aprender["Catálogo y Aprender<br/>Fichas y lecciones"]
        juego["Juego y ranking<br/>Campañas y puntuación"]
        foro["Foro<br/>Aportes y moderación"]
        msp["Revisión institucional<br/>Expedientes y decisiones"]
        ciclo["Ciclo y evidencias<br/>Hechos y checklist"]
        agenda["Agenda y avisos<br/>Planes y recordatorios"]
        bodega["Bodega<br/>Lotes y movimientos"]
    end

    web -->|"HTTPS"| entrada
    entrada -->|"Consultas públicas"| publico
    entrada -->|"Operaciones y gestión"| gestion
    publico -.-> huerto
    publico -.-> aprender
    publico -.-> juego
    publico -.-> foro
    publico -.-> ciclo
    gestion --> huerto
    gestion --> msp
    gestion --> aprender
    gestion --> ciclo
    gestion --> agenda
    gestion --> bodega
    gestion --> juego
    gestion --> foro
    huerto -->|"envía expediente"| msp
    huerto -->|"planta del catálogo"| aprender
    ciclo -->|"cultivo del hecho"| huerto
    ciclo -->|"lote al empaquetar"| bodega
    bodega -->|"ficha del lote"| aprender
    agenda -->|"huerto de la labor"| huerto
    juego -->|"respaldos"| ciclo
    juego -->|"verificación"| msp
    juego -->|"huerto publicado"| huerto
    foro -->|"pertenencia"| huerto
    msp ==>|"evento de decisión"| juego
    classDef interno fill:#dcefe3,stroke:#36664c,color:#1b3e2c
    classDef exterior fill:#eaf2f8,stroke:#35617d,color:#183149
    class entrada,publico,gestion,huerto,msp,aprender,ciclo,agenda,bodega,juego,foro interno
    class web exterior
```

**Figura 3.** Componentes lógicos del servidor. Las líneas discontinuas muestran lecturas de información publicable; la lectura de *Ciclo y evidencias* entrega solo las fotos autorizadas de revisiones vigentes para la galería pública (RF-127). Las operaciones de aplicación se ubican en los servicios de los casos de uso que requieren coordinación. Cada flecha apunta al componente que proporciona la operación. Las flechas entre componentes son las mismas dependencias del mapa de módulos del diseño de software; la flecha gruesa es el evento con el que revisión institucional avisa al juego sin depender de él. El acceso a PostgreSQL se muestra en la Figura 2.

| Componente | Responsabilidad y límite | Base V1 o ampliación de V2 |
| --- | --- | --- |
| Controladores y acceso | Gestionar sesión, registro y aceptaciones versionadas. Resolver permiso por operación y ámbito con el estado vigente de la cuenta, asignación o pertenencia. Traducir las respuestas de los casos de uso a HTTP. | Ampliación de `acceso`, de sus controles de seguridad y de las respuestas de `comun`. |
| Consulta pública | Componer respuestas para mapa, ficha, huerto virtual y galería a partir de información publicable. La galería obtiene de Ciclo y evidencias solo las fotos autorizadas de revisiones vigentes de huertos publicados. Leer las vistas públicas de catálogo, ranking y foro mediante las operaciones que cada módulo ofrece. Seleccionar los hitos y evidencias autorizados para la ficha. | Ampliación de `consulta` y de sus lecturas de `huertos`, `plantas` y `cultivos`. |
| Comunidad y huerto | Gestionar miembros y vínculos, datos del huerto, geometría, zonas y cultivos. Identificar la revisión vigente que se envía al MSP y el estado de publicación de la ficha. | Ampliación de `huertos` y `cultivos`. |
| Revisión institucional | Resolver autorización del líder y decisiones sobre expedientes de huerto y sobre respaldos de hitos. Registrar objeto, versión, decisión, autor, motivo e instante. Entregar el resultado a la operación que actualiza el huerto, la asignación o la elegibilidad del respaldo. | Componente nuevo dentro del servidor. |
| Catálogo y Aprender | Gestionar versiones de la ficha institucional y su procedencia. Permitir que el líder vincule la ficha autorizada y que el usuario consulte lecciones y fuentes. | Ampliación de `plantas` y `CatalogoMsp`, con operaciones nuevas de administración y enseñanza. |
| Ciclo y evidencias | Registrar las etapas, sus versiones y el checklist. Aplicar la regla lunar cuando corresponda. Validar y asociar fotos y clips a una revisión. Aplicar visibilidad de la evidencia al entregarla. | Ampliación de `actividades`, `luna` y `fotos`. |
| Agenda y avisos | Registrar labores planificadas, determinar qué avisos internos ya corresponden y entregarlos por destinatario y ámbito. Mantener la fecha planificada diferenciada del hecho registrado. | Componente nuevo sobre los permisos, la zona horaria y el reloj del servidor existentes. |
| Bodega | Administrar espacios, recursos, lotes y movimientos. Guardar la procedencia del lote y verificar que una salida respete las existencias y la unidad. | Componente nuevo con referencias al huerto y al registro de empaquetado. |
| Juego y ranking | Conservar la insignia heredada. Gestionar campañas, misiones, contribuciones, niveles y talentos. Determinar puntajes privado y público a partir de los respaldos vigentes y las decisiones que correspondan. | Ampliación de `retos`, con lecturas de los módulos que poseen los datos del respaldo. |
| Foro | Registrar temas, respuestas y versiones. Aplicar aprobaciones del líder de la comunidad autora y retiros por moderación. Entregar la versión pública autorizada y conservar las decisiones. | Componente nuevo que usa pertenencia y aceptación vigente de reglas. |

**Reglas de colaboración.** Los controladores llaman servicios de aplicación. Los servicios comparten información mediante operaciones de los módulos e identificadores de las revisiones. La escritura de una tabla se realiza mediante los repositorios del módulo responsable. Los repositorios de infraestructura permanecen dentro de su módulo. Una operación que modifica datos de varios módulos puede confirmar esos cambios en una transacción del servidor. Las dependencias entre módulos y la existencia de ciclos se revisarán con el criterio RC-I2-17.

### 5. C4 nivel 3 · Detalle de clips, agenda y avisos

<a name="resumen-pii-fig4"></a>
```mermaid
flowchart TB
    web["Interfaz React<br/>Bitácora, reproductor, agenda y bandeja"]

    subgraph servidor["Aplicación Spring Boot"]
        acceso["Controladores y acceso<br/>Comprueba permisos"]
        hechos["Actividades y checklist<br/>Registra y revisa hechos"]
        evidencia["Evidencias<br/>Valida y entrega archivos"]
        plan["Agenda<br/>Programa labores futuras"]
        avisos["Avisos internos<br/>Presenta recordatorios"]
        reloj["Reloj del servidor<br/>Proporciona el instante actual"]
    end

    datos[("PostgreSQL<br/>Hechos, archivos y planes")]
    web -->|"Solicita los recursos"| acceso
    acceso -->|"Gestiona el hecho"| hechos
    acceso -->|"Solicita el archivo"| evidencia
    acceso -->|"Gestiona fechas futuras"| plan
    acceso -->|"Consulta avisos"| avisos
    hechos -->|"Asocia evidencia"| evidencia
    plan -.->|"Comprueba fecha futura"| reloj
    avisos -->|"Lee fechas de aviso"| plan
    avisos -.->|"Comprueba vencimiento"| reloj
    hechos --> datos
    evidencia --> datos
    plan --> datos

    classDef interno fill:#dcefe3,stroke:#36664c,color:#1b3e2c
    classDef exterior fill:#eaf2f8,stroke:#35617d,color:#183149
    class acceso,hechos,evidencia,plan,avisos,reloj interno
    class web,datos exterior
```

**Figura 4.** Responsabilidades dentro del servidor para evidencias, agenda y recordatorios. `Reloj` representa la configuración de tiempo compartida que proviene de V1.

| Función | Decisión de arquitectura y resultado visible | Trazabilidad |
| --- | --- | --- |
| Clip | El líder adjunta un clip como evidencia adicional de una actividad. Se guarda en PostgreSQL con sus metadatos y con referencia a la revisión del hecho. El servidor comprueba contenido, tamaño, duración y permiso. La interfaz lo reproduce bajo demanda desde el detalle autorizado. La galería pública conserva la consulta de las fotos autorizadas conforme a la ERS. | RF-058 · HU-057 · P-V2-08-05701 |
| Agenda | El líder programa una labor futura en la zona horaria del huerto. Se guarda la planificación por separado. La agenda muestra la labor como **Planificada** y la bitácora registra el hecho cuando se documenta su realización. | RF-144 · HU-059 · P-V2-08-05901 |
| Aviso | La agenda guarda la fecha en que corresponde mostrar el recordatorio. La API obtiene los avisos vigentes del ámbito del destinatario al abrir o actualizar la bandeja. El aviso muestra el nombre de la labor, la fecha prevista y un acceso a la agenda. Si cambia la planificación, la consulta toma la fecha vigente. | RF-083 · HU-058 · P-V2-08-05801 |

Para la evaluación se adopta como configuración inicial **un clip MP4 con video H.264 de hasta 30 segundos y 5 MiB por revisión**. El tamaño aprovecha el margen multipart de 6 MB por archivo y 7 MB por solicitud que ya existe en V1. La carga del clip usa una operación multipart propia para conservar ese margen cuando la siembra también requiere una foto. Un rechazo del clip preserva la versión vigente y la foto. Los límites se mantienen en configuración del servidor y se muestran antes de adjuntar el archivo.

El aviso es interno y se calcula al consultar la aplicación. Como regla inicial, queda disponible **el día anterior a la fecha prevista, según la zona horaria del huerto**, o al programar la labor si esa fecha de aviso ya llegó y la labor sigue siendo futura. Leer el aviso mantiene separada la planificación del registro de la actividad realizada. Esta solución usa el servidor y la base existentes para entregar los recordatorios.

### 6. Operaciones que coordinan varios componentes

| Operación | Coordinación entre componentes | Regla que conserva el diseño |
| --- | --- | --- |
| Revisar y publicar un huerto | El líder habilitado envía el expediente desde la aplicación. El representante registra su decisión tras revisar los datos y respaldos de esa versión. Consulta pública evalúa la publicación al preparar el mapa, la ficha y el 3D. | La gestión privada continúa durante la revisión. La confirmación del líder publica con validación vigente. Una modificación relevante o revocación retira la autorización de la vista pública. RF-036, RF-086, RF-090 a RF-095, RF-142 y RF-146. |
| Registrar, corregir o confirmar un respaldo | Ciclo conserva los hechos, sus versiones y el checklist. Juego recibe los identificadores vigentes y actualiza la elegibilidad afectada como parte del caso de uso. El MSP registra su decisión sobre el respaldo presentado. | La confirmación del líder habilita puntaje privado. El puntaje público requiere respaldo verificado vigente y huerto elegible. Se aplica una recompensa por hito y se conserva otra evidencia válida cuando corresponda. RF-070, RF-074, RF-094, RF-112 a RF-114, RF-145 y RF-154. |
| Empaquetar y registrar el lote | Ciclo entrega la referencia de empaquetado. Bodega vincula el lote con su origen y controla ubicación, cantidad, unidad y movimientos. La operación confirma juntos los cambios correspondientes a la acción. | La procedencia sigue disponible para la etiqueta y los movimientos respetan existencias y control de duplicados. RF-055, RF-062, RF-103, RF-104 y RF-147. |
| Revisar o retirar un aporte | Acceso comprueba pertenencia y aceptación de reglas. Foro conserva la versión y la decisión del líder o moderador según corresponda. Consulta pública obtiene la versión visible. | El historial conserva autor, motivo y fecha. Las ediciones pendientes mantienen la versión pública autorizada hasta resolución, conforme a la ERS. RF-076 a RF-082, RF-115, RF-139 y RF-158. |

### 7. Calidad, despliegue y comprobación

La arquitectura se orienta con el modelo de calidad del producto ISO/IEC 25010:2023. Según la [priorización de la línea base, sección 4.1](#41-prioridad-de-las-características-escala-de-1-a-5), las características que guían las decisiones son:

| Característica | Prioridad | Decisiones que la soportan |
| --- | ---: | --- |
| Adecuación funcional | 5 | Cada regla se resuelve en un único servicio, y la visibilidad pública se deriva de la revisión vigente. |
| Capacidad de interacción | 5 | Carga por ruta, alternativas a la escena y al mapa, y reintento con valores conservados. |
| Mantenibilidad | 5 | Monolito modular y reglas y recompensas versionadas. |
| Seguridad | 4 | Autorización por recurso, ámbito y vigencia, y mismo origen con HTTPS. |
| Fiabilidad | 4 | Recorridos repetibles, alternativas textuales y restauración probada. |

La tabla siguiente agrupa el soporte y la comprobación por aspecto.

| Aspecto | Apoyo en la arquitectura | Cómo se comprobará |
| --- | --- | --- |
| Rendimiento y escalabilidad | Cargar rutas, escena y clips bajo demanda. Entregar consultas públicas y privadas con campos acotados y paginar las listas de crecimiento continuo. Dimensionar inicialmente la aplicación y la base con un entorno reproducible. | Medir las vistas en Q2 según RC-I2-04 y RC-I2-05. Para RC-I2-22, medir capacidad con una configuración base y otra ampliada bajo el mismo perfil de carga. |
| Seguridad y privacidad | Utilizar HTTPS en evaluación, sesión de servidor, cookie segura, protección CSRF y autorización por recurso y ámbito en cada operación. Consultar evidencias, expedientes e historial por canales autorizados. | Comprobar accesos por perfil, cierre y revocación de permisos, visibilidad pública y entrega de archivos. RC-I2-13 a RC-I2-16 y política de acceso del Anexo B. |
| Integridad y continuidad | Aplicar migraciones Flyway sobre el esquema existente. Mantener transacciones, referencias y control de reenvíos donde la operación puede repetirse. Conservar autoría e historial de las decisiones. | Migrar una copia de V1 con referencias de control. Probar reintentos, conflictos de versión y operaciones concurrentes. RF-126, RC-I2-14 y RC-I2-23. |
| Disponibilidad y recuperación | Servir la aplicación en un entorno HTTPS con base persistente y copia que incluya datos, fotos y clips. Preparar restauración en un entorno independiente. Conservar alternativas textuales cuando las teselas o la escena fallen. | Medir disponibilidad del candidato y restaurar una copia representativa. Ejecutar recorridos completos y variantes de fallo en mapa, escena y adjuntos. RC-I2-10 a RC-I2-12. |
| Interacción y compatibilidad | Presentar la misma aplicación en los dispositivos previstos. Combinar iconos con textos, mantener el foco y el contexto de navegación, y ofrecer mensajes y acciones para recuperar un envío. | Revisar teclado, contraste, ampliación y tacto en los recorridos del Anexo B. Comprobar la consulta en teléfono y tableta, incluido el reproductor cuando el usuario esté autorizado. RC-I2-06 a RC-I2-09 y RC-I2-21. |
| Mantenibilidad y procedencia | Mantener responsabilidades por módulo, compartir el reloj de prueba y registrar resultados técnicos sin incluir datos personales ni contenido privado. Versionar reglas, fichas y decisiones que inciden en el historial. | Inspeccionar dependencias, reproducir un diagnóstico y un cambio de recompensa, y revisar que el contenido educativo conserve su fuente y alcance. RC-I2-17 a RC-I2-20 y RC-I2-24. |

El entorno local conserva Docker Compose para la base y la opción de ejecutar la aplicación integrada. El candidato de evaluación se construye desde el commit de entrega y usa una base separada con datos ficticios y cuentas de evaluación. Se mantienen Maven y las pruebas Java, Playwright para recorridos de navegador y la compilación en CI como base de verificación. Las pruebas de carga, disponibilidad y restauración se registrarán contra el candidato y su configuración. [Configuración local](../docker-compose.yml) · [Flujo de CI](../.github/workflows/ci.yml) · [Pruebas de navegador](../v2/frontend/e2e)



## Parte III · Modelo de datos y estados de la V2

**Huertos Medicinales Comunitarios · techmOS**  
**Resumen del modelo de datos y estados · Versión 2 · 10 de diciembre de 2026**

El **diagrama entidad–relación (ER)** representa las entidades del producto, sus vínculos y la cantidad de registros que pueden participar en cada relación. Este resumen presenta el modelo lógico de la V2. Conserva los identificadores, relaciones, fotos e historial de la V1 y añade versiones explícitas cuando una decisión depende de los datos examinados. El modelo físico de PostgreSQL precisará nombres de tablas, columnas, tipos, restricciones e índices.

[Arquitectura detallada](Arquitectura_y_diseno_techmOS.md#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2) · [Trazabilidad funcional](Arquitectura_y_diseno_techmOS.md#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2) · [Migraciones de V1](../backend/src/main/resources/db/migration)

### 1. Qué se conserva y qué se incorpora

#### 1.1 Cambios por área

| Área | Base de la V1 | Modelo de la V2 |
| --- | --- | --- |
| Cuenta y comunidad | Identidad de usuario, comunidad y relación del líder con el huerto. | Integrantes con o sin cuenta, pertenencias con vigencia, asignaciones por ámbito y tres aceptaciones separadas, ligadas a la versión de cada documento. |
| Huerto y configuración | Huerto, zonas, cultivos y configuración de la escena guardada en datos. | Identidad estable del huerto y revisiones de su ficha y configuración. Cada decisión del MSP apunta a la revisión exacta del expediente. |
| Catálogo y aprendizaje | Planta del huerto, foto propia y ficha institucional precargada. | Identidad de ficha y versiones institucionales con fuente y estado. Las fichas, lecciones y etiquetas consultan la referencia que les corresponde. Una foto propia puede cambiar sin alterar el contenido institucional. |
| Actividades y evidencias | Siembra, historial de revisiones, foto y control de reenvíos. | Hechos de las etapas del ciclo con revisiones, relaciones entre hechos, checklist por versión y autorizaciones de evidencia. La foto es obligatoria para confirmar el hecho. El clip se adjunta como evidencia adicional a una revisión. |
| Agenda y avisos | Calendario lunar y bitácora de hechos. | Labor futura y fecha local de aviso. La bandeja de recordatorios se obtiene de la planificación vigente y el ámbito del destinatario. El hecho real se registra por la bitácora. |
| Bodega | Huertos, cultivos y actividades como datos de origen. | Espacios, recursos, lote empacado y movimientos por unidad. La etiqueta conserva la versión de ficha institucional y el lote mantiene su origen de cosecha y empaquetado. |
| Juego y foro | Reto e insignia comunitaria calculada desde las siembras vigentes. | Campañas, misiones, hitos, respaldos con versiones exactas, expedientes de revisión y contribuciones personales. El foro agrega temas, respuestas, versiones y decisiones de moderación. |

#### 1.2 Tablas de V1 y entidades nuevas de V2

La base implementada de V1 tiene **10 tablas de negocio**, identificadas en las migraciones V1 a V4. La tabla técnica de Flyway queda fuera de ese recuento.

| Tablas existentes en V1 | Qué se conserva o se amplía |
| --- | --- |
| `usuario`, `comunidad`, `huerto` | Identidades de las cuentas, comunidades y huertos. La V2 amplía las relaciones de pertenencia, autorización y revisión. |
| `zona`, `planta`, `cultivo` | Identidades de zonas, plantas vinculadas y cultivos. Se mantiene la pertenencia al mismo huerto. |
| `actividad`, `actividad_version`, `foto` | Identidad del hecho, historial y fotos existentes. Se amplía el ciclo agrícola y se incorporan checklist y clips. |
| `catalogo_planta_msp` | Identidad de la ficha institucional y su referencia. Se amplía con versiones de contenido. |

Las siguientes son **entidades nuevas del diseño lógico de V2**. Sus nombres identifican conceptos del modelo. El esquema físico determinará cuáles se materializan en tablas propias o en tablas compartidas.

| Área | Entidades nuevas principales | Por qué se incorporan |
| --- | --- | --- |
| Cuenta y comunidad | `INTEGRANTE`, `SOLICITUD_VINCULO`, `ASIGNACION`, `DOCUMENTO_VERSION`, `ACEPTACION` | Registrar personas con o sin cuenta, administrar vínculos y permisos vigentes y conservar qué versión de cada texto aceptó la persona. |
| Huerto y MSP | `REVISION_HUERTO`, `DECISION_MSP` | Identificar qué configuración del huerto se presentó y sobre cuál se emitió la decisión institucional. |
| Catálogo y aprendizaje | `FICHA_CATALOGO_VERSION`, `LECCION`, `FUENTE` | Conservar las versiones institucionales y mostrar la procedencia del contenido y las lecciones. |
| Ciclo y evidencias | `VINCULO_ACTIVIDAD`, `LISTA_CHEQUEO_VERSION`, `REVISION_CHECKLIST`, `RESULTADO_ITEM`, `CLIP` | Relacionar hechos, conservar los controles aplicados a cada revisión y adjuntar video complementario. Las fotos siguen en la entidad existente. |
| Agenda | `LABOR_PLANIFICADA` | Guardar la labor futura y la fecha de su aviso. La bandeja de avisos se obtiene de las labores vigentes y el permiso del destinatario. |
| Bodega | `ESPACIO_BODEGA`, `RECURSO_BODEGA`, `LOTE`, `MOVIMIENTO_BODEGA` | Identificar espacios y recursos, mantener el origen del lote y registrar entradas y salidas por unidad. |
| Juego y revisión de hitos | `CAMPANA`, `MISION_CAMPANA`, `HITO_HUERTO`, `RESPALDO_VERSION`, `REFERENCIA_EVIDENCIA`, `EXPEDIENTE_HITO`, `RESPALDO_EVALUADO`, `DECISION_HITO`, `CONTRIBUCION`, `AJUSTE_PUNTAJE` | Vincular recompensas, participación y decisiones con evidencias exactas. Los tableros y rankings se obtienen de esos datos y su vigencia. |
| Foro | `APORTE`, `APORTE_VERSION`, `DECISION_FORO` | Representar temas y respuestas, conservar el historial de edición y distinguir la versión visible de las decisiones de aprobación, rechazo o retiro. |

#### 1.2 Calidad que protege el modelo

El modelo de datos soporta sobre todo estas subcaracterísticas de ISO/IEC 25010:2023, dentro de la [priorización del diseño](#41-prioridad-de-las-características-escala-de-1-a-5):

| Característica | Subcaracterística | Qué la protege en el modelo |
| --- | --- | --- |
| Seguridad | Integridad | Restricciones declarativas, como claves, unicidad y `CHECK`. |
| Seguridad | Responsabilidad | Cada decisión registra su autor y el instante. |
| Fiabilidad | Capacidad de recuperación | Historial que no se sobrescribe y copias que incluyen los binarios. |
| Mantenibilidad | Facilidad de modificar | Reglas y recompensas guardadas como datos versionados. |

El detalle está en el [modelo detallado, sección 1.4](Arquitectura_y_diseno_techmOS.md#14-calidad-que-soporta-el-esquema).

### 2. Relaciones principales

**Cómo leer la cardinalidad.** Indica el número mínimo y máximo de registros que pueden relacionarse con un registro del otro extremo.

- **`1`** significa exactamente uno. En Mermaid se dibuja con dos barras `||`.
- **`0..1`** significa cero o uno. Se dibuja con un círculo y una barra, como `o|` en el extremo derecho.
- **`0..N`** significa cero, uno o muchos. Se dibuja con un círculo y una pata de cuervo, como `o{` en el extremo derecho.
- **`1..N`** significa uno o muchos. Se dibuja con una barra y una pata de cuervo, como `|{` en el extremo derecho.

**Conexiones entre grupos de tablas.** Las tablas se agrupan igual que en el [modelo de datos detallado](Arquitectura_y_diseno_techmOS.md#conexiones-entre-los-grupos-de-tablas). Este mapa muestra cómo se conectan los grupos antes de entrar al detalle de cada uno.

<a name="resumen-piii-fig1"></a>
```mermaid
flowchart TB
    g21["<b>2.1 Acceso y publicación del huerto</b><br/>usuario · comunidad · integrante<br/>asignación · huerto · expedientes MSP"]
    g22["<b>2.2 Configuración, catálogo y aprendizaje</b><br/>zonas · plantas · cultivos<br/>fichas MSP · lecciones · fuentes"]
    g23["<b>2.3 Ciclo, evidencias y agenda</b><br/>actividades y versiones · fotos · clips<br/>checklist · evaluación lunar · labores"]
    g24["<b>2.4 Bodega y lotes</b><br/>espacios · recursos · lotes · movimientos"]
    g25["<b>2.5 Juego y expedientes de hito</b><br/>campañas · misiones · hitos · respaldos<br/>decisiones · contribuciones · puntaje"]
    g26["<b>2.6 Foro</b><br/>aportes · versiones · decisiones"]
    g21 -->|"foto"| g23
    g22 -->|"revisión del huerto, usuario, huerto"| g21
    g22 -->|"foto"| g23
    g23 -->|"huerto, integrante, usuario"| g21
    g23 -->|"cultivo, zona, fuente"| g22
    g24 -->|"huerto, usuario"| g21
    g24 -->|"ficha del catálogo"| g22
    g24 -->|"cosecha y empaquetado"| g23
    g25 -->|"huerto, usuario, asignación, integrante"| g21
    g25 -->|"versión de lección"| g22
    g25 -->|"versión de actividad, foto, clip, resultado del checklist"| g23
    g26 -->|"comunidad, usuario, reglas del foro, asignación"| g21
```

**Figura 1.** Conexiones entre los seis grupos de tablas. Cada flecha sale del grupo que guarda la clave foránea y apunta al grupo dueño de la tabla referida; la etiqueta nombra esas tablas. El grupo 2.1 es la base de todo el modelo y `foto` es la tabla compartida del grupo 2.3. El foro solo depende del grupo 2.1.

#### 2.1 Acceso y publicación del huerto

<a name="resumen-piii-fig2"></a>
```mermaid
erDiagram
    USUARIO o|--o{ INTEGRANTE : "cuenta vinculada"
    COMUNIDAD ||--o{ INTEGRANTE : "integra"
    USUARIO ||--o{ SOLICITUD_VINCULO : "solicita"
    COMUNIDAD ||--o{ SOLICITUD_VINCULO : "recibe"
    USUARIO ||--o{ ASIGNACION : "se habilita"
    USUARIO ||--o{ ACEPTACION : "acepta"
    DOCUMENTO_VERSION ||--o{ ACEPTACION : "identifica texto"
    COMUNIDAD ||--o{ HUERTO : "gestiona"
    HUERTO ||--|{ REVISION_HUERTO : "versiona"
    REVISION_HUERTO ||--o{ EXPEDIENTE_HUERTO : "se presenta"
    EXPEDIENTE_HUERTO |o--o| EXPEDIENTE_HUERTO : "subsana"
    EXPEDIENTE_HUERTO ||--o{ DECISION_MSP : "recibe"
    EXPEDIENTE_HUERTO ||--o{ EXPEDIENTE_HUERTO_FOTO : "incluye"
    REVISION_HUERTO ||--o{ PUBLICACION_HUERTO : "se publica"
    DECISION_MSP ||--o{ PUBLICACION_HUERTO : "habilita"
    INTEGRANTE o|--o{ SOLICITUD_VINCULO : "vinculo resultante"
    HUERTO o|--o{ ASIGNACION : "ambito huerto"
    COMUNIDAD o|--o{ ASIGNACION : "ambito comunidad"
    USUARIO o|--o{ REVISION_HUERTO : "crea"
    USUARIO ||--o{ EXPEDIENTE_HUERTO : "envia"
    ASIGNACION ||--o{ EXPEDIENTE_HUERTO : "autoriza envio"
    USUARIO ||--o{ DECISION_MSP : "decide"
    ASIGNACION ||--o{ DECISION_MSP : "respalda decision"
    EXPEDIENTE_HUERTO ||--o{ PUBLICACION_HUERTO : "origina"
    USUARIO ||--o{ PUBLICACION_HUERTO : "confirma"
    INTEGRANTE {
        bigint id PK
        bigint comunidad_id FK
        bigint usuario_id FK
        varchar nombre
        varchar relacion
        date fecha_nacimiento
        varchar genero
        timestamptz inicio_vigencia
        timestamptz fin_vigencia
    }
    SOLICITUD_VINCULO {
        bigint id PK
        bigint usuario_id FK
        bigint comunidad_id FK
        timestamptz solicitada_en
        varchar estado
        bigint decidida_por FK
        timestamptz decidida_en
        text motivo
        bigint integrante_id FK
    }
    DOCUMENTO_VERSION {
        bigint id PK
        varchar tipo UK
        varchar version UK
        text contenido
        timestamptz vigente_desde
        timestamptz vigente_hasta
    }
    ACEPTACION {
        bigint id PK
        bigint usuario_id FK
        bigint documento_version_id FK
        timestamptz aceptada_en
    }
    ASIGNACION {
        bigint id PK
        bigint usuario_id FK
        varchar permiso
        bigint huerto_id FK
        bigint comunidad_id FK
        varchar ambito_territorial
        varchar referencia
        bigint registrada_por FK
        timestamptz desde
        timestamptz hasta
        timestamptz revocada_en
        bigint revocada_por FK
        text motivo_revocacion
    }
    REVISION_HUERTO {
        bigint id PK
        bigint huerto_id FK, UK
        integer numero UK
        varchar nombre
        text descripcion
        varchar provincia
        varchar parroquia
        varchar direccion
        numeric latitud
        numeric longitud
        varchar zona_horaria
        numeric superficie_m2
        varchar tipo_huerto
        varchar tipo_cerca
        jsonb croquis
        jsonb caracteristicas
        bigint creada_por FK
        timestamptz creada_en
        varchar origen
    }
    EXPEDIENTE_HUERTO {
        bigint id PK
        bigint huerto_id FK
        bigint revision_huerto_id FK, UK
        integer numero_envio UK
        bigint subsana_expediente_id FK, UK
        uuid clave_operacion UK
        bigint enviado_por FK
        bigint asignacion_id FK
        timestamptz enviado_en
    }
    EXPEDIENTE_HUERTO_FOTO {
        bigint expediente_huerto_id PK, FK
        bigint foto_id PK, FK
        varchar finalidad
    }
    DECISION_MSP {
        bigint id PK
        bigint expediente_huerto_id FK
        bigint decision_previa_id FK
        varchar resultado
        bigint actor_id FK
        bigint asignacion_id FK
        text motivo
        timestamptz decidida_en
    }
    PUBLICACION_HUERTO {
        bigint id PK
        bigint huerto_id FK, UK
        bigint revision_huerto_id FK
        bigint expediente_huerto_id FK
        bigint validacion_id FK
        bigint confirmada_por FK
        timestamptz confirmada_en
        timestamptz retirada_en
        varchar causa_retiro
    }
    USUARIO {
        bigint id PK
        varchar usuario UK
        varchar hash_contrasena
        varchar nombre
        boolean activo
    }
    COMUNIDAD {
        bigint id PK
        varchar nombre
        varchar descripcion
        varchar contacto_responsable
    }
    HUERTO {
        bigint id PK
        bigint comunidad_id FK
        bigint lider_id FK
        varchar nombre
        varchar descripcion
        varchar provincia
        varchar parroquia
        varchar direccion
        numeric latitud
        numeric longitud
        varchar zona_horaria
        numeric superficie_m2
        varchar diseno
        varchar tipo_cerca
        varchar tipo_suelo
        varchar fuente_agua
        varchar tecnica_riego
        varchar tipo_abono
        boolean publicado
    }
```

**Figura 2.** Identidad, autorización, revisión y publicación. Cuenta, comunidad y revisión institucional. La asignación identifica un ámbito vigente. Un integrante puede existir sin cuenta y conserva sus atribuciones históricas cuando termina su pertenencia. La decisión del MSP recae sobre el expediente, que fija la revisión y los respaldos presentados. La publicación referencia la validación que la habilitó.

| Relación | Por cada entidad de la izquierda | Por cada entidad de la derecha |
| --- | --- | --- |
| Usuario → integrante | `0..N` registros de integrante. | `0..1` cuenta de usuario. |
| Comunidad → integrante | `0..N` integrantes. | `1` comunidad. |
| Usuario → aceptación | `0..N` constancias en su historial. El alta confirmada exige tres. | `1` usuario. |
| Versión de documento → aceptación | `0..N` constancias de esa versión. | `1` versión de documento. |
| Usuario → asignación | `0..N` asignaciones de permiso y ámbito. | `1` usuario asignado. |
| Comunidad → huerto | `0..N` huertos. | `1` comunidad responsable. |
| Huerto → revisión del huerto | `1..N` revisiones, con una vigente. | `1` huerto. |
| Revisión del huerto → expediente | `0..N` expedientes. Hay más de uno cuando una observación solo sobre respaldos se subsana reenviando la misma revisión. | `1` revisión exacta. |
| Expediente → expediente observado | `0..1` expediente observado que se subsana. | `0..1` expediente de subsanación. |
| Expediente → decisión MSP | `0..2`: una primera decisión (validar u observar) y, si fue validación, una posible revocación. | `1` expediente. |
| Huerto → publicación | `0..N` publicaciones en su historial, con a lo sumo una abierta. | `1` huerto. |
| Decisión MSP → publicación | `0..N` publicaciones habilitadas por una validación del mismo expediente. | `1` validación. |

Una aceptación identifica cuenta, versión del texto e instante. Las constancias de términos, tratamiento de datos y reglas del foro se guardan por separado. La autorización del líder se resuelve desde su asignación. El expediente de huerto conserva la revisión presentada, la decisión y su autoría.

**Revisión documental remota.** El líder habilitado prepara la ficha en borrador y envía la versión con sus datos y respaldos desde la aplicación. El representante del MSP consulta el expediente en su ámbito y registra si valida u observa la revisión. Mientras se resuelve la solicitud, el líder puede continuar la gestión privada del huerto. Este flujo corresponde a RF-036, RF-086 y RF-090 a RF-092.

**Regla de visibilidad.** La revisión vigente debe estar validada y el líder debe confirmar la publicación. Consultas como mapa, ficha, 3D, galería y ranking aplican esta misma condición base. Si cambia un dato sujeto a validación o se revoca la decisión, el huerto sale de esas vistas y los antecedentes quedan en su historial.

#### 2.2 Cultivos, hechos, evidencias y agenda

<a name="resumen-piii-fig3"></a>
```mermaid
erDiagram
    HUERTO ||--o{ ZONA : "organiza"
    REVISION_HUERTO ||--o{ ZONA_REVISION_HUERTO : "captura"
    ZONA ||--o{ ZONA_REVISION_HUERTO : "queda versionada"
    HUERTO ||--o{ PLANTA : "vincula"
    ZONA ||--o{ CULTIVO : "ubica"
    PLANTA ||--o{ CULTIVO : "identifica especie"
    CATALOGO_PLANTA_MSP ||--|{ FICHA_CATALOGO_VERSION : "versiona"
    FUENTE ||--o{ FICHA_CATALOGO_VERSION : "respalda"
    FICHA_CATALOGO_VERSION o|--o{ PLANTA : "se selecciona"
    LECCION ||--|{ LECCION_VERSION : "versiona"
    LECCION_VERSION ||--|{ LECCION_VERSION_FUENTE : "cita"
    FUENTE ||--o{ LECCION_VERSION_FUENTE : "se referencia"
    ZONA_REVISION_HUERTO {
        bigint revision_huerto_id PK, FK
        bigint zona_id PK, FK
        bigint huerto_id FK
        varchar codigo UK
        varchar nombre
        varchar tipo
        jsonb geometria
    }
    FUENTE {
        bigint id PK
        varchar titulo
        varchar institucion
        smallint anio
        varchar localizador
        text url
    }
    FICHA_CATALOGO_VERSION {
        bigint id PK
        varchar catalogo_codigo FK
        integer numero UK
        varchar version_referencia
        bigint fuente_id FK
        varchar nombre_comun
        varchar nombre_cientifico
        varchar familia
        varchar otros_nombres
        varchar altitud
        varchar distribucion
        varchar ciclo
        varchar clasificacion
        text descripcion
        text usos
        text advertencias
        text dosificacion_etiqueta
        text referencia_contenido
        bigint creada_por FK
        timestamptz creada_en
    }
    LECCION {
        bigint id PK
        varchar codigo UK
        boolean disponible
    }
    LECCION_VERSION {
        bigint id PK
        bigint leccion_id FK
        integer numero UK
        varchar titulo
        text contenido
        bigint creada_por FK
        timestamptz creada_en
    }
    LECCION_VERSION_FUENTE {
        bigint leccion_version_id PK, FK
        bigint fuente_id PK, FK
        varchar localizador
    }
    ZONA {
        bigint id PK
        bigint huerto_id FK
        varchar codigo
        varchar nombre
        varchar tipo
        jsonb geometria
        boolean activa
    }
    CATALOGO_PLANTA_MSP {
        varchar codigo PK
        varchar nombre_comun
        varchar nombre_cientifico
        varchar familia
        varchar fuente
        varchar descripcion
        varchar clasificacion
        varchar usos
        varchar version
        boolean activo
    }
    PLANTA {
        bigint id PK
        bigint huerto_id FK
        varchar nombre_comun
        varchar nombre_cientifico
        varchar familia
        varchar fuente
        varchar otros_nombres
        varchar descripcion
        varchar altitud
        varchar distribucion
        varchar ciclo
        varchar clasificacion
        varchar usos
        bigint foto_id FK
        varchar catalogo_codigo FK
        bigint ficha_version_id FK
    }
    CULTIVO {
        bigint id PK
        bigint huerto_id FK
        bigint planta_id FK
        bigint zona_id FK
        varchar estado
        timestamptz registrado_en
        timestamptz actualizado_en
    }
```

**Figura 3.** Configuración del huerto, versiones del catálogo y procedencia de lecciones.

<a name="resumen-piii-fig4"></a>
```mermaid
erDiagram
    HUERTO ||--o{ ACTIVIDAD : "registra"
    ACTIVIDAD ||--|{ ACTIVIDAD_VERSION : "historial"
    ACTIVIDAD_VERSION ||--o| ACTIVIDAD_DETALLE_VERSION : "identifica alcance"
    FOTO ||--o{ ACTIVIDAD_VERSION : "respalda"
    ACTIVIDAD_VERSION ||--o| CLIP : "puede adjuntar"
    ACTIVIDAD_VERSION ||--o{ FOTO_PUBLICACION : "autoriza foto"
    ACTIVIDAD_DETALLE_VERSION ||--o{ VINCULO_ACTIVIDAD : "usa antecedente"
    ACTIVIDAD_DETALLE_VERSION ||--o{ VINCULO_ACTIVIDAD : "es antecedente"
    LISTA_CHEQUEO_VERSION o|--o{ ACTIVIDAD_DETALLE_VERSION : "asigna lista"
    FOTO ||--o{ FOTO_PUBLICACION : "se autoriza"
    LISTA_CHEQUEO_ITEM ||--o{ RESULTADO_ITEM : "se responde"
    REGLA_LUNAR_VERSION o|--o{ EVALUACION_LUNAR : "regla aplicada"
    ACTIVIDAD_VERSION ||--o{ REVISION_CHECKLIST : "recibe revisiones"
    LISTA_CHEQUEO_VERSION ||--|{ LISTA_CHEQUEO_ITEM : "define"
    LISTA_CHEQUEO_VERSION ||--o{ REVISION_CHECKLIST : "se aplica"
    REVISION_CHECKLIST ||--|{ RESULTADO_ITEM : "registra"
    ACTIVIDAD_VERSION ||--o| EVALUACION_LUNAR : "se evalua"
    HUERTO ||--o{ LABOR_PLANIFICADA : "programa"
    ACTIVIDAD_VERSION ||--o{ ATRIBUCION_ACTIVIDAD : "actividad_version_id"
    INTEGRANTE ||--o{ ATRIBUCION_ACTIVIDAD : "integrante_id"
    USUARIO ||--o{ ATRIBUCION_ACTIVIDAD : "atribuida_por"
    ACTIVIDAD ||--o{ NOTA_ACTIVIDAD : "actividad_id"
    USUARIO ||--o{ NOTA_ACTIVIDAD : "autor_id"
    FUENTE ||--o{ REGLA_LUNAR_VERSION : "fuente_id"
    ACTIVIDAD_DETALLE_VERSION {
        bigint actividad_version_id PK, FK
        bigint huerto_id FK, UK
        bigint cultivo_id FK
        bigint zona_id FK
        varchar zona_horaria
        bigint lista_version_id FK
        varchar parte_cosechada
        jsonb datos_etapa
        varchar origen
    }
    VINCULO_ACTIVIDAD {
        bigint version_origen_id PK, FK
        bigint version_antecedente_id PK, FK
        bigint huerto_id FK
        varchar tipo PK
    }
    ATRIBUCION_ACTIVIDAD {
        bigint actividad_version_id PK, FK
        bigint integrante_id PK, FK
        bigint atribuida_por FK
        timestamptz atribuida_en
    }
    NOTA_ACTIVIDAD {
        bigint id PK
        bigint actividad_id FK
        text contenido
        bigint autor_id FK
        timestamptz creada_en
    }
    CLIP {
        bigint id PK
        bigint actividad_version_id FK, UK
        bytea contenido
        varchar tipo_mime
        varchar codec_video
        integer tamano_bytes
        integer duracion_ms
        varchar sha256
        bigint subido_por FK
        timestamptz creado_en
    }
    FOTO_PUBLICACION {
        bigint id PK
        bigint actividad_version_id FK
        bigint foto_id FK
        bigint autorizada_por FK
        timestamptz autorizada_en
        timestamptz retirada_en
    }
    LISTA_CHEQUEO_VERSION {
        bigint id PK
        varchar etapa
        varchar practica_codigo UK
        integer numero UK
        timestamptz vigente_desde
        timestamptz vigente_hasta
    }
    LISTA_CHEQUEO_ITEM {
        bigint id PK
        bigint lista_version_id FK
        varchar codigo UK
        text enunciado
        varchar tipo_control
        integer orden
    }
    REVISION_CHECKLIST {
        bigint id PK
        bigint actividad_version_id FK
        bigint lista_version_id FK
        integer numero UK
        bigint revisada_por FK
        timestamptz revisada_en
    }
    RESULTADO_ITEM {
        bigint id PK
        bigint revision_checklist_id FK
        bigint item_id FK
        bigint lista_version_id FK
        varchar resultado
        text motivo
        bigint actor_id FK
        timestamptz registrado_en
    }
    REGLA_LUNAR_VERSION {
        bigint id PK
        varchar codigo UK
        integer version UK
        varchar etapa
        bigint fuente_id FK
        text criterio
        timestamptz vigente_desde
    }
    EVALUACION_LUNAR {
        bigint actividad_version_id PK, FK
        bigint regla_lunar_version_id FK
        varchar fase
        varchar resultado
        varchar codigo_mensaje
        timestamptz evaluada_en
    }
    LABOR_PLANIFICADA {
        bigint id PK
        bigint huerto_id FK
        varchar labor
        date fecha_prevista
        date fecha_aviso
        varchar zona_horaria
        bigint creada_por FK
        timestamptz creada_en
        timestamptz actualizada_en
    }
    FOTO {
        bigint id PK
        bytea contenido
        varchar tipo_mime
        integer tamano_bytes
        varchar sha256
        timestamptz creada_en
    }
    ACTIVIDAD {
        bigint id PK
        bigint cultivo_id FK
        bigint huerto_id FK
        varchar tipo
        uuid clave_envio UK
        varchar huella_envio
        bigint autor_id FK
        timestamptz registrada_en
    }
    ACTIVIDAD_VERSION {
        bigint id PK
        bigint actividad_id FK
        integer numero
        timestamptz fecha_hecho
        varchar tecnica
        varchar descripcion
        bigint foto_id FK
        varchar motivo
        uuid clave_correccion
        varchar huella_correccion
        bigint autor_id FK
        timestamptz creada_en
    }
```

**Figura 4.** Hechos y versiones, evidencias, controles y planificación. La fecha real y la evidencia quedan en el hecho, y la fecha futura queda en la agenda. Los hechos se vinculan a un cultivo o una zona del mismo huerto según la etapa. Se conserva la regla de V1 que impide asociar un cultivo con una planta o zona de otro huerto.

| Relación | Por cada entidad de la izquierda | Por cada entidad de la derecha |
| --- | --- | --- |
| Huerto → zona | `0..N` zonas. | `1` huerto. |
| Zona → cultivo | `0..N` cultivos. | `1` zona cultivable. |
| Planta del huerto → cultivo | `0..N` cultivos de esa planta seleccionada. | `1` planta del mismo huerto. |
| Huerto → actividad | `0..N` actividades. | `1` huerto. |
| Actividad → versión de actividad | `1..N` versiones de un hecho confirmado, con una vigente. | `1` actividad. |
| Foto → versión de actividad | `0..N` versiones, porque una corrección puede conservar la foto. | `1` foto para una versión confirmada. |
| Versión de actividad → clip | `0..1` clip. | `1` versión de actividad. |
| Versión de actividad → revisión de checklist | `0..N` revisiones del control. | `1` versión de actividad. |
| Huerto → labor planificada | `0..N` labores en la agenda. | `1` huerto. |

| Dato | Decisión de diseño |
| --- | --- |
| Fechas | Diferenciar el instante real del hecho, el instante de registro y la fecha local de la labor planificada. El aviso usa la zona horaria del huerto. |
| Foto | Una foto válida respalda cada versión confirmada del hecho. Una corrección puede seguir referenciando la foto anterior cuando la evidencia no cambia. Las fotos vigentes requieren la autorización correspondiente para aparecer en la galería. |
| Clip | La carga comprueba que la revisión esperada siga vigente. Se conserva como máximo un clip por revisión, con los límites acordados de MP4 H.264, 30 segundos y 5 MiB. Su reproducción se comprueba desde el detalle autorizado. |
| Checklist | Guardar la regla, versión de la lista, resultado, autor, instante y motivo cuando aplica. Se distinguen controles automáticos y declarados. La corrección devuelve a pendiente los controles humanos afectados. |
| Agenda y aviso | Guardar la labor con fecha prevista y fecha de aviso. El aviso se muestra desde el día anterior según la fecha local y se calcula al consultar la bandeja. Si se reprograma, la consulta usa la nueva fecha vigente. |

#### 2.3 Puntuación, expedientes y respaldo

<a name="resumen-piii-fig5"></a>
```mermaid
erDiagram
    CAMPANA ||--|{ MISION_CAMPANA : "define"
    MISION_CAMPANA ||--o{ HITO_HUERTO : "se acredita"
    HUERTO ||--o{ HITO_HUERTO : "obtiene"
    HITO_HUERTO ||--o{ RESPALDO : "admite alternativas"
    RESPALDO ||--|{ RESPALDO_VERSION : "conserva"
    RESPALDO_VERSION ||--|{ REFERENCIA_EVIDENCIA : "fija evidencias"
    RESPALDO_VERSION ||--o| CONFIRMACION_RESPALDO : "recibe confirmacion"
    HITO_HUERTO ||--o{ EXPEDIENTE_HITO : "se presenta"
    EXPEDIENTE_HITO ||--|{ RESPALDO_EVALUADO : "incluye"
    RESPALDO_VERSION ||--o{ RESPALDO_EVALUADO : "se presenta"
    EXPEDIENTE_HITO ||--o{ DECISION_HITO : "recibe"
    DECISION_HITO ||--|{ DECISION_RESPALDO : "aplica a"
    RESPALDO_EVALUADO ||--o{ DECISION_RESPALDO : "se afecta"
    USUARIO ||--o{ PROGRESO_MISION : "usuario_id"
    MISION_CAMPANA ||--o{ PROGRESO_MISION : "mision_campana_id"
    HUERTO ||--o{ PROGRESO_MISION : "huerto_id"
    PROGRESO_MISION ||--o{ CONTRIBUCION : "progreso_mision_id"
    HITO_HUERTO ||--o{ CONTRIBUCION : "hito_id"
    INTEGRANTE ||--o{ CONTRIBUCION : "integrante_id"
    CONTRIBUCION ||--o{ DECISION_CONTRIBUCION : "contribucion_id"
    RESPALDO_VERSION |o--o{ DECISION_CONTRIBUCION : "respaldo_version_id"
    USUARIO ||--o{ DECISION_CONTRIBUCION : "actor_id"
    USUARIO ||--o{ TALENTO_RECONOCIMIENTO : "usuario_id"
    CAMPANA ||--o{ TALENTO_RECONOCIMIENTO : "campana_id"
    DECISION_CONTRIBUCION ||--o{ TALENTO_RECONOCIMIENTO : "decision_contribucion_id"
    HITO_HUERTO ||--o{ AJUSTE_PUNTAJE : "hito_id"
    USUARIO |o--o{ AJUSTE_PUNTAJE : "usuario_id"
    RESPALDO_VERSION |o--o{ AJUSTE_PUNTAJE : "respaldo_version_id"
    DECISION_HITO |o--o{ AJUSTE_PUNTAJE : "decision_hito_id"
    USUARIO ||--o{ AJUSTE_PUNTAJE : "actor_id"
    CAMPANA {
        bigint id PK
        varchar codigo UK
        varchar nombre
        varchar regla_version UK
        timestamptz inicio
        timestamptz fin
    }
    MISION_CAMPANA {
        bigint id PK
        bigint campana_id FK
        varchar codigo UK
        varchar nombre
        bigint leccion_version_id FK
        jsonb criterios
        integer puntos_huerto
        integer puntos_personales
    }
    HITO_HUERTO {
        bigint id PK
        bigint huerto_id FK
        bigint mision_campana_id FK
        timestamptz creado_en
    }
    RESPALDO {
        bigint id PK
        bigint hito_id FK
        bigint creado_por FK
        timestamptz creado_en
    }
    RESPALDO_VERSION {
        bigint id PK
        bigint hito_id
        bigint respaldo_id FK
        integer numero UK
        bigint hecho_completitud_id FK
        varchar huella_determinante
        varchar condicion_calculada
        timestamptz creada_en
    }
    REFERENCIA_EVIDENCIA {
        bigint id PK
        bigint respaldo_version_id FK
        integer posicion UK
        bigint actividad_version_id FK
        bigint foto_id FK
        bigint clip_id FK
        bigint resultado_item_id FK
        varchar finalidad
    }
    CONFIRMACION_RESPALDO {
        bigint id PK
        bigint respaldo_version_id FK, UK
        bigint confirmada_por FK
        timestamptz confirmada_en
    }
    EXPEDIENTE_HITO {
        bigint id PK
        bigint hito_id FK
        integer numero UK
        bigint enviado_por FK
        timestamptz enviado_en
    }
    RESPALDO_EVALUADO {
        bigint id PK
        bigint expediente_hito_id FK
        bigint respaldo_version_id FK
        bigint hito_id FK
    }
    DECISION_HITO {
        bigint id PK
        bigint expediente_hito_id FK
        bigint decision_previa_id FK
        varchar tipo
        bigint actor_id FK
        bigint asignacion_id FK
        text motivo
        timestamptz decidida_en
    }
    DECISION_RESPALDO {
        bigint decision_hito_id PK, FK
        bigint respaldo_evaluado_id PK, FK
        bigint expediente_hito_id FK
    }
    PROGRESO_MISION {
        bigint id PK
        bigint usuario_id FK
        bigint mision_campana_id FK
        bigint huerto_id FK
        timestamptz iniciada_en
        timestamptz actividad_educativa_completada_en
    }
    CONTRIBUCION {
        bigint id PK
        bigint progreso_mision_id FK
        bigint hito_id FK
        bigint integrante_id FK
        timestamptz solicitada_en
    }
    DECISION_CONTRIBUCION {
        bigint id PK
        bigint contribucion_id FK
        bigint respaldo_version_id FK
        varchar estado_resultante
        bigint actor_id FK
        text motivo
        timestamptz decidida_en
    }
    TALENTO_RECONOCIMIENTO {
        bigint id PK
        bigint usuario_id FK
        bigint campana_id FK
        varchar codigo_talento
        bigint decision_contribucion_id FK
        timestamptz reconocido_en
        timestamptz retirado_en
    }
    AJUSTE_PUNTAJE {
        bigint id PK
        bigint hito_id FK
        bigint usuario_id FK
        varchar ambito
        integer puntos_antes
        integer puntos_despues
        bigint respaldo_version_id FK
        bigint decision_hito_id FK
        varchar causa_publica
        text motivo_privado
        bigint actor_id FK
        uuid operacion_id
        timestamptz registrado_en
    }
```

**Figura 5.** Campañas, respaldos, expedientes de hito y alcance de decisiones institucionales. La recompensa pertenece al hito del huerto dentro de una campaña. Un respaldo identifica las revisiones de hechos, archivos y controles que empleó esa regla. El expediente del hito indica qué versiones exactas de respaldo se evaluaron.

| Relación | Por cada entidad de la izquierda | Por cada entidad de la derecha |
| --- | --- | --- |
| Campaña → misión de campaña | `1..N` misiones en una campaña definida. | `1` campaña. |
| Misión de campaña → hito del huerto | `0..N` hitos de huertos distintos. | `1` misión de campaña. |
| Huerto → hito del huerto | `0..N` hitos, con máximo uno por misión y campaña. | `1` huerto. |
| Hito del huerto → versión de respaldo | `0..N` respaldos, incluidas alternativas e historial. | `1` hito. |
| Hito del huerto → expediente del hito | `0..N` expedientes de revisiones sometidas. | `1` hito. |
| Versión de respaldo → referencia de evidencia | `1..N` referencias que componen el respaldo. | `1` versión de respaldo. |
| Expediente → respaldo evaluado | `1..N` referencias a respaldos sometidos. | `1` expediente. |
| Versión de respaldo → respaldo evaluado | `0..N` apariciones en expedientes. | `1` versión exacta de respaldo. |
| Expediente → decisión del MSP | `0..N` registros en su historial de decisión. | `1` expediente. |

- **Tablero privado.** Cuenta la recompensa una vez si conserva al menos un respaldo completo vigente confirmado por el líder.
- **Ranking público.** Cuenta esa recompensa una vez si el huerto sigue publicado y conserva al menos un respaldo completo vigente verificado por el MSP. El ranking de comunidades usa el mejor huerto elegible de cada comunidad según la ERS.
- **Progreso personal.** La contribución guarda participante, misión, campaña y el respaldo que acredita su práctica. Otro respaldo puede mantener la recompensa del huerto y el progreso personal solo se conserva cuando ese respaldo también acredita la contribución de la persona.
- **Explicación de ajustes.** El historial conserva instantes, puntos anteriores y actuales, versión de regla y motivo. La consulta pública usa el resumen autorizado. El detalle queda dentro del ámbito del responsable del huerto.

#### 2.4 Relaciones de catálogo, bodega y foro

<a name="resumen-piii-fig6"></a>
```mermaid
erDiagram
    HUERTO ||--o{ ESPACIO_BODEGA : "dispone"
    HUERTO ||--o{ RECURSO_BODEGA : "posee"
    ESPACIO_BODEGA o|--o{ RECURSO_BODEGA : "ubica"
    RECURSO_BODEGA ||--o| LOTE : "representa"
    RECURSO_BODEGA ||--o{ MOVIMIENTO_BODEGA : "recibe"
    ACTIVIDAD_DETALLE_VERSION ||--o{ LOTE : "cosecha de origen"
    ACTIVIDAD_DETALLE_VERSION ||--o{ LOTE : "empaquetado"
    FICHA_CATALOGO_VERSION ||--o{ LOTE : "respalda etiqueta"
    ESPACIO_BODEGA ||--o{ ESPACIO_BODEGA_CATEGORIA : "espacio_id"
    ESPACIO_BODEGA {
        bigint id PK
        bigint huerto_id FK
        varchar codigo UK
        varchar nombre
        varchar finalidad
        text ubicacion
        jsonb condiciones_declaradas
    }
    ESPACIO_BODEGA_CATEGORIA {
        bigint espacio_id PK, FK
        varchar categoria PK
    }
    RECURSO_BODEGA {
        bigint id PK
        bigint huerto_id FK, UK
        bigint espacio_id FK
        varchar nombre
        varchar categoria
        varchar unidad UK
        timestamptz registrado_en
    }
    LOTE {
        bigint id PK
        bigint huerto_id FK
        bigint recurso_id FK, UK
        varchar referencia UK
        bigint empaquetado_version_id FK
        bigint cosecha_version_id FK
        bigint ficha_version_id FK
        numeric peso_inicial
        date empaquetado_fecha
        date caducidad_fecha
    }
    MOVIMIENTO_BODEGA {
        bigint id PK
        bigint recurso_id FK
        varchar tipo
        numeric cantidad
        varchar unidad FK
        uuid clave_envio UK
        varchar huella_envio
        bigint autor_id FK
        timestamptz confirmado_en
    }
```

**Figura 6.** Espacios y recursos de bodega, origen del lote y movimientos.

<a name="resumen-piii-fig7"></a>
```mermaid
erDiagram
    USUARIO ||--o{ APORTE : "escribe"
    COMUNIDAD ||--o{ APORTE : "atribuye"
    APORTE o|--o{ APORTE : "tema y respuestas"
    APORTE ||--|{ APORTE_VERSION : "conserva"
    DOCUMENTO_VERSION ||--o{ APORTE_VERSION : "regla aplicada"
    APORTE_VERSION ||--o{ DECISION_FORO : "se revisa"
    APORTE {
        bigint id PK
        bigint comunidad_id FK
        bigint autor_id FK
        bigint tema_id FK
        bigint version_publicada_id FK
        timestamptz creado_en
        timestamptz retirado_en
    }
    APORTE_VERSION {
        bigint id PK
        bigint aporte_id FK
        integer numero UK
        varchar titulo
        text contenido
        bigint documento_reglas_id FK
        bigint enviada_por FK
        timestamptz enviada_en
    }
    DECISION_FORO {
        bigint id PK
        bigint aporte_version_id FK
        varchar tipo
        bigint actor_id FK
        bigint asignacion_id FK
        varchar regla_aplicada
        text motivo
        timestamptz decidida_en
    }
```

**Figura 7.** Tema, respuesta y revisión de versiones del foro.

| Relación | Cardinalidad expresada en palabras | Regla que protege |
| --- | --- | --- |
| Ficha institucional → versiones | Una ficha publicada tiene `1..N` versiones. Cada versión pertenece a `1` ficha. | Desactivar una ficha restringe las nuevas incorporaciones y conserva sus referencias válidas anteriores. |
| Versión institucional → lotes | Una versión puede sustentar `0..N` lotes. Cada lote fija `1` versión institucional para su etiqueta. | La etiqueta conserva la referencia histórica que usó el lote. |
| Cosecha → lote | Una cosecha puede dar origen a `0..N` lotes. Cada lote conserva `1` cosecha de origen. | Se puede reconstruir el origen del lote desde la bodega. |
| Espacio de bodega → lote | Un espacio admite `0..N` lotes. Un lote tiene `0..1` ubicación actual mientras se gestiona su asignación. | El espacio asignado pertenece al huerto y admite la categoría del lote. |
| Recurso o lote → movimientos | Cada recurso o lote puede tener `0..N` movimientos. Un movimiento afecta `1` recurso o lote, en su unidad. | El movimiento y el saldo se comprueban juntos para proteger salidas concurrentes. |
| Tema → respuestas | Un tema puede tener `0..N` respuestas. Cada respuesta pertenece a `1` tema. | El retiro del aporte público afecta las respuestas dependientes según la ERS. |
| Aporte → versiones → decisiones | Un aporte tiene `1..N` versiones. Cada versión pertenece a `1` aporte y puede tener `0..N` decisiones registradas. | Una edición pendiente puede coexistir con la versión pública anterior. La decisión conserva versión, actor, ámbito y causa. |

### 3. Estados principales

#### 3.1 Revisión y publicación del huerto

<a name="resumen-piii-fig8"></a>
```mermaid
stateDiagram-v2
    state "Borrador privado" as Borrador
    state "En revisión documental" as Revision
    state "Observado, privado" as Observado
    state "Validado, privado" as Validado
    state "Validado y publicado" as Publicado
    state "Revocado, privado" as Revocado

    [*] --> Borrador
    Borrador --> Revision: líder presenta ficha y respaldos
    Revision --> Observado: representante registra observación
    Observado --> Revision: reenvía la misma revisión con respaldos corregidos
    Observado --> Borrador: cambia un dato sujeto a revisión
    Revision --> Borrador: cambia un dato sujeto a revisión
    Revision --> Validado: representante valida revisión vigente
    Validado --> Publicado: líder confirma publicación
    Validado --> Borrador: cambia un dato sujeto a revisión
    Publicado --> Borrador: cambia un dato sujeto a revisión
    Validado --> Revocado: representante revoca validación
    Publicado --> Revocado: representante revoca validación
    Revocado --> Borrador: líder prepara una nueva revisión
```

**Figura 8.** Resultado observable de combinar el estado de revisión con la visibilidad (ERS, sección 4.1, RV2-03.1 y RV2-03.2). Un cambio en un dato sujeto a validación, desde cualquier estado, crea una revisión nueva en borrador y cierra la publicación abierta. El expediente que estaba en revisión queda superado: si el MSP intenta decidir sobre él, recibe MSG-34 y se conserva el estado vigente (HU-048 CA-02). Una observación se subsana de dos formas: reenviando la misma revisión con los respaldos corregidos, o creando una revisión nueva que luego se envía (RF-135). En ambos casos el líder conserva la gestión privada del huerto (RF-086).

#### 3.2 Respaldo del hito y sus dos efectos de puntuación

El **control comunitario** y la **verificación del MSP** se guardan por separado. El estado que ve la persona se obtiene de los respaldos vigentes. Esto permite que un respaldo observado conserve puntaje privado cuando sus controles comunitarios siguen cumplidos.

| Evento | Respaldo resultante | Tablero privado | Ranking público |
| --- | --- | --- | --- |
| El líder confirma controles y evidencia vigentes. | Reportado y disponible para revisión. | Cuenta la recompensa una vez. | Espera verificación para contar por este respaldo. |
| El MSP verifica el respaldo vigente. | Conserva el reporte y obtiene verificación vigente. | Mantiene la misma recompensa. | Cuenta la recompensa si el huerto es elegible. |
| El MSP observa o revoca y los controles siguen cumplidos. | Conserva confirmación comunitaria. El respaldo observado o revocado pierde efecto público. | Conserva los puntos reportados. | Se retira el efecto de ese respaldo y se comprueba si hay otro verificado vigente. |
| Se corrige una parte determinante del único respaldo. | La decisión anterior queda histórica. La revisión queda pendiente o incumplida según su condición. | El hito aporta cero hasta recuperar un respaldo elegible. | El hito pierde la recompensa de ese respaldo. |
| Un respaldo cambia, pero otro completo sigue vigente y verificado. | El respaldo alternativo mantiene la elegibilidad. | Conserva la recompensa una vez. | Conserva la recompensa una vez. |
| Tras subsanar, el líder confirma el nuevo respaldo. | Reportado sobre la nueva versión elegible. | Recupera la recompensa una vez. | Recupera la recompensa pública cuando el MSP verifica el respaldo vigente. |

El caso de referencia del Anexo C, sección 2.1 parte de un huerto con **10 puntos** y un nuevo hito de **20**. Con la confirmación del líder pasa a **30 en privado y 10 en público**. Tras la verificación queda **30 y 30**. Si se reemplaza la foto del único respaldo y quedan controles por revisar, vuelve a **10 y 10**. Una nota ajena a la evidencia y a los datos determinantes conserva la elegibilidad.

#### 3.3 Otros estados y decisiones

| Objeto | Estados o situaciones que se distinguen | Condición relevante |
| --- | --- | --- |
| Pertenencia y asignación | Solicitud, vigencia y finalización o revocación. | La siguiente acción protegida consulta la vigencia. Los hechos previos conservan autoría. |
| Evaluación lunar | Conforme, no conforme, pendiente y no aplica. | Se evalúa con el instante del hecho, la zona del huerto y la regla aplicable. La fase indeterminada y la ausencia de regla tienen resultados distintos. |
| Ítem de checklist | Cumple, no cumple, pendiente y no aplica. | No cumple y no aplica exigen motivo. Un control requerido pendiente o incumplido impide confirmar el respaldo. |
| Revisión del hecho | Vigente e históricas. | Una corrección exige motivo y versión esperada. El mismo reenvío recupera su resultado sin duplicar el registro. |
| Agenda | Planificada y presentación derivada del aviso. | Abrir o recibir el aviso conserva la labor como planificada. Registrar el hecho requiere su propio momento real y evidencia. |
| Catálogo | Disponible para seleccionar o desactivado. | Una desactivación restringe nuevas selecciones y conserva las referencias previas válidas. |
| Aporte del foro | Versión pendiente, publicada, rechazada o retirada. | La aprobación y el retiro trazan actor, versión y motivo cuando corresponde. Un cambio pendiente conserva la versión pública anterior mientras siga autorizada. |

### 4. Migración y alcance del modelo físico

La V2 partirá de las migraciones V1 a V4 y añadirá cambios versionados de Flyway. Se conservarán los IDs de huertos, zonas, plantas, cultivos y actividades, junto con las fotos y revisiones asociadas. Las relaciones de liderazgo de V1 se mantienen como antecedentes de origen; el acceso de V2 se decide según las asignaciones vigentes. El marcado de publicado de V1 se conserva como antecedente y la visibilidad en V2 se determina con la revisión vigente y la confirmación que exige la ERS.

| Parte del modelo | Qué se concreta en el modelo físico y el diseño detallado |
| --- | --- |
| Separación entre huerto, revisión y decisión | Claves, cardinalidades y gestión de la revisión vigente. Incluye qué debe sobrevivir a la migración. |
| Separación entre plan y hecho | Datos mínimos del calendario, clip y aviso, sus restricciones y su consulta autorizada. |
| Puntos privados, públicos y personales | Entidades de respaldo, referencias de evidencia, reglas de unicidad y efectos de las transiciones en cada vista. |
| Catálogo, bodega y foro | Versiones, relaciones de procedencia, movimientos verificables y estados de aportes. |
| Trazabilidad de los cambios | Casos de transición, migración y concurrencia vinculados a la ERS 2.2 y los anexos A y C. |

El resumen permite explicar las relaciones, cardinalidades y cambios de la V2. El diccionario de datos precisará las columnas y restricciones que llevan esas reglas al esquema de PostgreSQL.


## Parte IV · Diseño de software de Huertos Medicinales Comunitarios V2

**Huertos Medicinales Comunitarios · techmOS**  
**Resumen del diseño de software · Versión 2 · 10 de diciembre de 2026**

Este documento presenta las clases principales del dominio y los servicios que coordinan los casos de uso. Parte del monolito modular, del código Java de la V1 y del [modelo de datos y estados de la V2](Arquitectura_y_diseno_techmOS.md#parte-iii--modelo-de-datos-y-estados-de-huertos-medicinales-comunitarios-v2). Los nombres y métodos nuevos representan el diseño objetivo de V2. Cada diagrama vincula sus responsabilidades con los requisitos funcionales y las historias de usuario de la ERS 2.2.

[Diseño de software detallado](Arquitectura_y_diseno_techmOS.md#parte-iv--diseño-de-software-detallado-de-huertos-medicinales-comunitarios-v2) · [Arquitectura detallada](Arquitectura_y_diseno_techmOS.md#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2) · [Matriz de los 160 requisitos](Arquitectura_y_diseno_techmOS.md#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2)

El [detalle, Parte IV](Arquitectura_y_diseno_techmOS.md#parte-iv--diseño-de-software-detallado-de-huertos-medicinales-comunitarios-v2) amplía este resumen con:

- la vista de módulos con sus dependencias permitidas;
- la delimitación entre interfaz web, servidor y herramientas;
- las clases por capa: controlador, servicio, dominio y repositorio;
- cinco diagramas de secuencia;
- el contrato de la API;
- la matriz completa de los 160 RF.

### 1. Organización y principios de diseño

#### 1.1 Módulos

El servidor se divide en doce módulos, y la interfaz web repite esa división en sus páginas. Cada módulo es dueño de sus tablas y ofrece servicios públicos a los demás. Las dependencias van en un solo sentido, sin ciclos (RC-I2-17).

<a name="resumen-piv-fig1"></a>
```mermaid
flowchart TB
    subgraph web["Interfaz web · React + TypeScript"]
        wpub["paginas/publico<br/>Mapa, Ficha, 3D, Calendario,<br/>Aprender, Ranking, Foro"]
        wges["paginas/gestion<br/>Ficha y expediente, Cultivos,<br/>Actividades, Bodega, Agenda, Juego"]
        winst["paginas/institucional<br/>Bandeja MSP, Catálogo"]
        wcta["paginas/cuenta y sesion<br/>Ingreso, Registro, Rutas protegidas"]
        wapi["api<br/>cliente HTTP, clave de operación, tipos"]
    end

    subgraph srv["Servidor · Spring Boot"]
        m6["M6 consulta"]
        m1["M1 acceso"]
        m2["M2 comunidades"]
        m3["M3 huertos · cultivos"]
        m4["M4 institucional"]
        m5["M5 plantas · aprender"]
        m7["M7 actividades · luna · fotos"]
        m8["M8 agenda"]
        m9["M9 bodega"]
        m10["M10 juego · retos"]
        m11["M11 foro"]
        m12["M12 comun"]
    end
    db[("PostgreSQL 17<br/>Flyway V1 a V11")]

    wpub --> wapi
    wges --> wapi
    winst --> wapi
    wcta --> wapi
    wapi -->|"HTTPS · JSON · sesión"| srv

    m6 -.-> m3
    m6 -.-> m5
    m6 -.-> m7
    m6 -.-> m10
    m6 -.-> m11
    m2 --> m1
    m2 --> m3
    m3 --> m1
    m3 --> m4
    m3 --> m5
    m4 --> m1
    m7 --> m1
    m7 --> m3
    m8 --> m3
    m7 --> m9
    m9 --> m5
    m10 --> m7
    m10 --> m4
    m10 --> m3
    m11 --> m1
    m11 --> m2
    srv --> db
```

**Figura 1.** Módulos del producto. La interfaz web solo presenta, guía y conserva lo ingresado. Las reglas, los permisos y las transacciones se resuelven en el servidor. Las dependencias entre módulos, la tabla de herramientas y la delimitación completa entre interfaz web y servidor están en el [detalle, Parte IV, secciones 1–2](Arquitectura_y_diseno_techmOS.md#1-vista-de-módulos). Módulos de la interfaz web y del servidor. Las flechas continuas son dependencias permitidas, es decir, llamadas a servicios públicos de otro módulo. Las discontinuas son lecturas de información publicable. Todos los módulos usan `M12 comun` (reloj, errores, mensajes), así que esas flechas no se dibujan. **No se admiten ciclos**: por ejemplo, `M4 institucional` no llama a `M3 huertos`. Devuelve su decisión y es el servicio de ficha del módulo `M3` el que la aplica a la publicación.

| Capa | Responsabilidad | Ejemplo |
| --- | --- | --- |
| Controlador | Traduce HTTP y JSON. | `HuertoGestionController` |
| Servicio de aplicación | Autoriza, abre la transacción y coordina. | `ServicioFichaHuerto` |
| Dominio | Protege las invariantes. | `RevisionHuerto.aptaParaPresentar()` |
| Repositorio | Persiste en las tablas del módulo. | `HuertoRepositorio` |

#### 1.2 Principios

Se conserva una sola aplicación Spring Boot, con **alta cohesión dentro de cada módulo** y **bajo acoplamiento entre módulos**. Alta cohesión significa reunir clases que cambian por la misma capacidad del producto. Bajo acoplamiento significa que los módulos intercambian operaciones e identificadores acotados. Por ejemplo, juego consulta la condición de un respaldo y bodega controla las existencias mediante sus propias operaciones.

El controlador traduce la solicitud. El servicio de aplicación autoriza y coordina la operación. La entidad o la regla de dominio decide el cambio permitido, y el repositorio del módulo guarda el resultado. En una operación que afecta a varios módulos, el servicio del caso de uso coordina los cambios mediante sus operaciones públicas y controla la transacción. RC-I2-17 pide revisar los límites, los ciclos y la reutilización de la evaluación lunar.

| Principio SOLID | Aplicación concreta |
| --- | --- |
| **S · Responsabilidad única** | `ServicioRevisionInstitucional` gestiona expedientes y decisiones. La publicación se confirma por el caso de uso del huerto. `ServicioAvisos` consulta planes vigentes y determina cuándo mostrar el recordatorio. |
| **O · Abierto a extensión, cerrado a modificación** | Se introduce el contrato `ReglaLunarPorEtapa`. El evaluador selecciona la regla de preparación, siembra o cosecha según la labor. Una regla adicional se incorpora en su propia implementación. |
| **L · Sustitución de Liskov** | `ServicioFaseLunar` y `CalendarioControladoCalT` ya implementan `CalculadoraFase` en V1. Ambos aceptan instante y zona y conservan el contrato de devolver una fase disponible o un resultado vacío. Las reglas por etapa mantienen el mismo contrato de evaluación. |
| **I · Segregación de interfaces** | La interfaz `ConsultaAgenda` expone la lectura que usa la bandeja. Las operaciones de programar y reprogramar quedan en el servicio de agenda. |
| **D · Inversión de dependencias** | La evaluación recibe `CalculadoraFase` y las reglas por etapa. El aviso recibe `ConsultaAgenda` y un reloj inyectado. Las pruebas sustituyen esas dependencias por referencias controladas. |

Las entidades se relacionan por **composición** cuando un elemento tiene su ciclo de vida dentro de otro, como una revisión de actividad o una versión de aporte. Las variaciones de comportamiento se representan mediante implementaciones de interfaz, como las reglas de la luna. Así las etapas conservan una clase `Actividad` con identidad e historial comunes. [Contrato lunar de V1](../backend/src/main/java/ec/epn/huertos/luna/CalculadoraFase.java) · [Implementación de producción](../backend/src/main/java/ec/epn/huertos/luna/ServicioFaseLunar.java) · [Implementación controlada](../backend/src/main/java/ec/epn/huertos/luna/CalendarioControladoCalT.java)

**Lectura UML.** `1` significa exactamente uno, `0..1` un vínculo opcional, `0..*` cero o muchos y `1..*` uno o muchos. El rombo indica composición y la flecha discontinua muestra una dependencia de uso. La línea discontinua con triángulo muestra la implementación de una interfaz.

#### 1.3 Patrones de diseño

Se aplican dos patrones sencillos, elegidos porque resuelven problemas concretos del producto:

| Patrón | Dónde | Problema que resuelve |
| --- | --- | --- |
| **Estrategia (Strategy)** | `ReglaLunarPorEtapa` con `ReglaPreparacion`, `ReglaSiembra` y `ReglaCosecha`; `EvaluadorLunar` elige la estrategia según la etapa. | Cada etapa usa un criterio lunar distinto, y el piloto puede afinarlo. Una regla nueva se agrega sin modificar el evaluador (sección 2.5). |
| **Fachada (Facade)** | `ServicioConsultaPublica` reúne mapa, ficha, 3D, galería, ranking y foro. | La condición de publicación del huerto (RV2-03.1) se aplica en un solo lugar, y la interfaz no conoce las entidades internas de cinco módulos. |

Spring ya aporta Repository, DTO e inyección de dependencias como convenciones del framework. No se usan eventos asíncronos ni microservicios: las operaciones que afectan a varios módulos se confirman en una sola transacción (AD-V2-01).

#### 1.4 Calidad que guía el diseño de clases

El diseño de clases responde a las tres características con prioridad 5 en la [telaraña ISO/IEC 25010:2023](#41-prioridad-de-las-características-escala-de-1-a-5):

| Característica | Cómo la atiende el diseño de clases |
| --- | --- |
| Adecuación funcional | Cada regla de negocio vive en un único servicio responsable, como `EvaluadorLunar`, `ServicioPuntaje` o `ServicioBodega`, y cada RF tiene una clase responsable (sección 5). |
| Capacidad de interacción | `claveOperacion`, `revisionEsperada` y mensajes MSG con una acción para continuar. |
| Mantenibilidad | Módulos sin ciclos, principios SOLID y los patrones Estrategia y Fachada. |

La Seguridad, que sigue con prioridad 4, se atiende porque todos los servicios exigen `AutorizacionAmbito` antes de operar.

`-` identifica atributos privados y `+` operaciones públicas. En los servicios, los atributos representan dependencias. Las interfaces y las reglas sin estado muestran su contrato de operaciones. Las entidades identifican sus referencias mediante campos `Id` o asociaciones. `Optional` indica que una consulta puede devolver un resultado vacío. En `FichaPublica`, los métodos de lectura corresponden al registro Java de V1.

### 2. Diagramas de clases por módulo

Los enumerados, objetos de valor, datos de entrada y vistas que aparecen como tipos en estos diagramas se definen en el [detalle, Parte IV, sección 4.13](Arquitectura_y_diseno_techmOS.md#413-tipos-de-apoyo-enumerados-datos-de-entrada-y-vistas).

#### 2.1 Identidad, pertenencia y autorización

<a name="resumen-piv-fig2"></a>
```mermaid
classDiagram
    direction TB
    class SesionController {
        +POST /api/sesion
        +GET /api/sesion
        +DELETE /api/sesion
    }
    class CuentaController {
        +GET /api/documentos/vigentes
        +POST /api/cuentas
        +POST /api/cuentas/yo/aceptaciones
    }
    class ServicioSesion {
        -UsuarioRepositorio usuarios
        -PoliticaReintentos politica
        +iniciar(Credenciales c) ContextoSesion
        +cerrar(Sesion s) void
    }
    class ServicioCuentas {
        -UsuarioRepositorio usuarios
        -DocumentoRepositorio documentos
        -AceptacionRepositorio aceptaciones
        +registrar(RegistroCuenta datos) Usuario
        +aceptarVersion(Long usuarioId, Long documentoVersionId) Aceptacion
        +aceptacionPendiente(Long usuarioId, TipoDocumento tipo) Optional~DocumentoVersion~
    }
    class AutorizacionAmbito {
        -AsignacionRepositorio asignaciones
        -ConsultaPertenencia pertenencias
        -Clock reloj
        +exigir(Long actorId, Permiso p, Ambito a) Asignacion
        +exigirPertenencia(Long actorId, Long comunidadId) void
    }
    class Usuario {
        -Long id
        -String usuario
        -String hashContrasena
        -boolean activo
        +habilitadaParaAcceso() boolean
    }
    class DocumentoVersion {
        -Long id
        -TipoDocumento tipo
        -String version
        -Instant vigenteDesde
        -Instant vigenteHasta
        +vigenteEn(Instant t) boolean
    }
    class Aceptacion {
        -Long usuarioId
        -Long documentoVersionId
        -Instant aceptadaEn
    }
    class Asignacion {
        -Long usuarioId
        -Permiso permiso
        -Long huertoId
        -Long comunidadId
        -String ambitoTerritorial
        -String referencia
        -Instant desde
        -Instant hasta
        -Instant revocadaEn
        +vigenteEn(Instant t) boolean
        +cubre(Permiso p, Ambito a) boolean
    }
    class Permiso {
        <<enumeration>>
        ALTA_COMUNIDAD
        LIDERAZGO
        REVISION_MSP
        CATALOGO_MSP
        MODERACION
    }
    class TipoDocumento {
        <<enumeration>>
        TERMINOS
        DATOS_PERSONALES
        REGLAS_FORO
    }
    SesionController --> ServicioSesion
    CuentaController --> ServicioCuentas
    ServicioCuentas ..> Usuario
    ServicioCuentas ..> Aceptacion
    Usuario "1" --> "0..*" Aceptacion
    DocumentoVersion "1" <-- "0..*" Aceptacion
    DocumentoVersion --> TipoDocumento
    Usuario "1" --> "0..*" Asignacion
    Asignacion --> Permiso
    AutorizacionAmbito ..> Asignacion : vigencia y ámbito
```

**Figura 2.** `AutorizacionAmbito` amplía la `AutorizacionHuerto` de V1 y la usan todos los módulos para las operaciones protegidas (RF-032). `PoliticaReintentos` aplica el retardo progresivo de RC-I2-15 (MSG-49). El registro guarda la cuenta y las tres aceptaciones en una sola transacción (RF-087 a RF-089).

<a name="resumen-piv-fig3"></a>
```mermaid
classDiagram
    direction LR
    class Usuario {
        <<entity>>
        -Long id
        -String usuario
        -String hashContrasena
        -String nombre
        -Boolean activo
    }
    class DocumentoVersion {
        <<entity>>
        -Long id
        -TipoDocumento tipo
        -String version
        -String contenido
        -Instant vigenteDesde
        -Instant vigenteHasta
    }
    class Aceptacion {
        <<entity>>
        -Long id
        -Long usuarioId
        -Long documentoVersionId
        -Instant aceptadaEn
    }
    class Asignacion {
        <<entity>>
        -Long id
        -Long usuarioId
        -Permiso permiso
        -Long huertoId
        -Long comunidadId
        -String ambitoTerritorial
        -String referencia
        -Long registradaPor
        -Instant desde
        -Instant hasta
        -Instant revocadaEn
        -Long revocadaPor
        -String motivoRevocacion
    }
    class Huerto {
        <<M3>>
    }
    class Comunidad {
        <<M2>>
    }
    class Permiso {
        <<enumeration>>
        ALTA_COMUNIDAD
        LIDERAZGO
        REVISION_MSP
        CATALOGO_MSP
        MODERACION
    }
    Aceptacion "0..*" --> "1" Usuario : usuarioId
    Aceptacion "0..*" --> "1" DocumentoVersion : documentoVersionId
    Asignacion "0..*" --> "1" Usuario : usuarioId
    Asignacion "0..*" --> "0..1" Huerto : huertoId
    Asignacion "0..*" --> "0..1" Comunidad : comunidadId
    Asignacion "0..*" --> "1" Usuario : registradaPor
    Asignacion "0..*" --> "0..1" Usuario : revocadaPor
```

**Figura 3.** Entidades persistentes de M1 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `UsuarioRepositorio`, `DocumentoVersionRepositorio`, `AceptacionRepositorio`, `AsignacionRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

<a name="resumen-piv-fig4"></a>
```mermaid
classDiagram
    direction TB
    class ComunidadController {
        +POST /api/comunidades
        +PUT /api/comunidades/:id
        +GET /api/comunidades/:id/integrantes
        +POST /api/comunidades/:id/integrantes
        +POST /api/comunidades/:id/solicitudes
        +POST /api/solicitudes/:id/decision
        +POST /api/integrantes/:id/baja
    }
    class ServicioComunidades {
        -ComunidadRepositorio comunidades
        -IntegranteRepositorio integrantes
        -SolicitudRepositorio solicitudes
        -AutorizacionAmbito acceso
        -ServicioFichaHuerto fichas
        +registrarConHuerto(Long actorId, AltaComunidad datos) Comunidad
        +registrarIntegrante(Long actorId, DatosIntegrante d) Integrante
        +solicitarVinculo(Long usuarioId, Long comunidadId) SolicitudVinculo
        +decidirSolicitud(Long liderId, Long solicitudId, boolean confirmar, String motivo) SolicitudVinculo
        +finalizarPertenencia(Long liderId, Long integranteId, Instant fin) void
    }
    class ConsultaPertenencia {
        <<interface>>
        +vigente(Long usuarioId, Long comunidadId, Instant t) boolean
    }
    class Comunidad {
        -Long id
        -String nombre
        -String descripcion
        -String contactoResponsable
    }
    class Integrante {
        -Long id
        -Long comunidadId
        -Long usuarioId
        -String nombre
        -String relacion
        -LocalDate fechaNacimiento
        -String genero
        -Instant inicioVigencia
        -Instant finVigencia
        +vigenteEn(Instant t) boolean
    }
    class SolicitudVinculo {
        -Long id
        -Long usuarioId
        -Long comunidadId
        -EstadoSolicitud estado
        -Long decididaPor
        -String motivo
        +confirmar(Long liderId, Instant t) Integrante
        +rechazar(Long liderId, String motivo) void
    }
    ComunidadController --> ServicioComunidades
    ServicioComunidades ..|> ConsultaPertenencia
    Comunidad "1" *-- "0..*" Integrante
    Comunidad "1" <-- "0..*" SolicitudVinculo
    SolicitudVinculo "0..1" --> "0..1" Integrante : resulta en
```

**Figura 4.** El alta de comunidad exige `ALTA_COMUNIDAD`. En la misma transacción crea el primer huerto mediante `ServicioFichaHuerto` y la asignación `LIDERAZGO` sobre la comunidad. Una baja conserva la identidad del integrante y sus atribuciones históricas (RV2-02).

<a name="resumen-piv-fig5"></a>
```mermaid
classDiagram
    direction LR
    class Comunidad {
        <<entity>>
        -Long id
        -String nombre
        -String descripcion
        -String contactoResponsable
    }
    class Integrante {
        <<entity>>
        -Long id
        -Long comunidadId
        -Long usuarioId
        -String nombre
        -String relacion
        -LocalDate fechaNacimiento
        -String genero
        -Instant inicioVigencia
        -Instant finVigencia
    }
    class SolicitudVinculo {
        <<entity>>
        -Long id
        -Long usuarioId
        -Long comunidadId
        -Instant solicitadaEn
        -EstadoSolicitud estado
        -Long decididaPor
        -Instant decididaEn
        -String motivo
        -Long integranteId
    }
    class Usuario {
        <<M1>>
    }
    Integrante "0..*" --> "1" Comunidad : comunidadId
    Integrante "0..*" --> "0..1" Usuario : usuarioId
    SolicitudVinculo "0..*" --> "1" Usuario : usuarioId
    SolicitudVinculo "0..*" --> "1" Comunidad : comunidadId
    SolicitudVinculo "0..*" --> "0..1" Usuario : decididaPor
    SolicitudVinculo "0..*" --> "0..1" Integrante : integranteId
```

**Figura 5.** Entidades persistentes de M2 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ComunidadRepositorio`, `IntegranteRepositorio`, `SolicitudVinculoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

El registro confirma la cuenta y las tres aceptaciones vigentes en una transacción. Un integrante puede existir sin cuenta. La comunidad elige al líder y el representante del MSP registra su autorización. Cada operación protegida comprueba el ámbito y la vigencia actuales de la asignación. El servicio de acceso amplía las comprobaciones que ya usa `AutorizacionHuerto` en V1.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Iniciar y cerrar sesión con el contexto de la cuenta. | `RF-029`, `RF-031` | `HU-001`, `HU-002` |
| Registrar la cuenta, conservar las tres aceptaciones y solicitar renovación. | `RF-087` a `RF-089`, `RF-125` | `HU-021` |
| Administrar integrantes, solicitud, confirmación y finalización del vínculo. | `RF-018`, `RF-020`, `RF-035`, `RF-122` | `HU-024`, `HU-043`, `HU-044`, `HU-046` |
| Registrar la autorización del líder, aplicar el ámbito y hacer efectiva su revocación. | `RF-032` a `RF-034`, `RF-086` | `HU-022`, `HU-041`, `HU-089`, `HU-Q-08` |

#### 2.2 Huerto, expediente y revisión remota del MSP

<a name="resumen-piv-fig6"></a>
```mermaid
classDiagram
    direction TB
    class HuertoGestionController {
        +GET /api/huertos/:id
        +PUT /api/huertos/:id/ficha
        +POST /api/huertos/:id/expedientes
        +POST /api/huertos/:id/publicacion
    }
    class CultivoController {
        +GET /api/huertos/:id/cultivos
        +POST /api/huertos/:id/cultivos
        +PATCH /api/cultivos/:id/estado
    }
    class ServicioFichaHuerto {
        -HuertoRepositorio huertos
        -AutorizacionAmbito acceso
        -ServicioRevisionInstitucional revision
        -ServicioVisibilidadPublica visibilidad
        +guardarCambio(Long liderId, Long huertoId, int revisionEsperada, DatosFicha d) RevisionHuerto
        +enviar(Long liderId, EnvioFicha envio) ExpedienteHuerto
        +publicar(Long liderId, Long huertoId, int revisionEsperada) PublicacionHuerto
    }
    class ServicioVisibilidadPublica {
        -PublicacionRepositorio publicaciones
        +abrir(RevisionHuerto r, DecisionMsp validacion, Long liderId) PublicacionHuerto
        +cerrar(Long huertoId, CausaRetiro causa) void
        +esPublico(Long huertoId) boolean
    }
    class ServicioCultivos {
        -CultivoRepositorio cultivos
        -AutorizacionAmbito acceso
        +registrar(Long liderId, NuevoCultivo d) Cultivo
        +actualizarEstado(Long liderId, Long cultivoId, EstadoCultivo e) Cultivo
    }
    class Huerto {
        -Long id
        -Long comunidadId
        -Long liderId
        +revisionVigente() RevisionHuerto
        +estadoFicha() EstadoFicha
    }
    class RevisionHuerto {
        -Long id
        -int numero
        -String nombre
        -String provincia
        -String parroquia
        -BigDecimal latitud
        -BigDecimal longitud
        -String zonaHoraria
        -TipoHuerto tipoHuerto
        -TipoCerca tipoCerca
        -Croquis croquis
        -Caracteristicas caracteristicas
        +aptaParaPresentar() boolean
        +aptaParaPublicar() boolean
        +difiereEnDatosRevisados(DatosFicha d) boolean
    }
    class Zona {
        -Long id
        -String codigo
        -TipoZona tipo
        +admiteCultivo() boolean
    }
    class Cultivo {
        -Long id
        -Long plantaId
        -Long zonaId
        -EstadoCultivo estado
        +actualizarEstado(EstadoCultivo e, Instant t) void
    }
    class PublicacionHuerto {
        -Long revisionHuertoId
        -Long expedienteHuertoId
        -Long validacionId
        -Instant confirmadaEn
        -Instant retiradaEn
        -CausaRetiro causaRetiro
        +estaAbierta() boolean
    }
    class EstadoFicha {
        <<enumeration>>
        BORRADOR
        EN_REVISION
        OBSERVADO
        VALIDADO
        PUBLICADO
        REVOCADO
    }
    HuertoGestionController --> ServicioFichaHuerto
    CultivoController --> ServicioCultivos
    ServicioFichaHuerto ..> ServicioVisibilidadPublica
    Huerto "1" *-- "1..*" RevisionHuerto
    Huerto "1" *-- "0..*" Zona
    Zona "1" <-- "0..*" Cultivo
    Huerto "1" --> "0..*" PublicacionHuerto
    Huerto ..> EstadoFicha : deriva
```

**Figura 6.** `EstadoFicha` no se guarda: se deriva de la revisión vigente, de su último expediente y decisión, y de la publicación abierta (ERS, sección 4.1). Si `difiereEnDatosRevisados` es verdadero, `guardarCambio` crea una revisión nueva y cierra la publicación (RV2-03.2). Los tipos `TipoHuerto` y `TipoCerca` corresponden a la configuración implementada: el huerto puede ser en tierra, vertical, colgante o en recipientes, y la cerca viva, malla, madera o sin cerca (RV2-04); su correspondencia con los materiales de la definición inicial se ratifica en la aceptación.

<a name="resumen-piv-fig7"></a>
```mermaid
classDiagram
    direction LR
    class Huerto {
        <<entity>>
        -Long id
        -Long comunidadId
        -Long liderId
        -String nombre
        -String descripcion
        -String provincia
        -String parroquia
        -String direccion
        -BigDecimal latitud
        -BigDecimal longitud
        -String zonaHoraria
        -BigDecimal superficieM2
        -String diseno
        -String tipoCerca
        -String tipoSuelo
        -String fuenteAgua
        -String tecnicaRiego
        -String tipoAbono
        -Boolean publicado
    }
    class RevisionHuerto {
        <<entity>>
        -Long id
        -Long huertoId
        -Integer numero
        -String nombre
        -String descripcion
        -String provincia
        -String parroquia
        -String direccion
        -BigDecimal latitud
        -BigDecimal longitud
        -String zonaHoraria
        -BigDecimal superficieM2
        -TipoHuerto tipoHuerto
        -TipoCerca tipoCerca
        -Croquis croquis
        -Caracteristicas caracteristicas
        -Long creadaPor
        -Instant creadaEn
        -String origen
    }
    class Zona {
        <<entity>>
        -Long id
        -Long huertoId
        -String codigo
        -String nombre
        -TipoZona tipo
        -JsonNode geometria
        -Boolean activa
    }
    class ZonaRevisionHuerto {
        <<entity>>
        -Long revisionHuertoId
        -Long zonaId
        -Long huertoId
        -String codigo
        -String nombre
        -String tipo
        -JsonNode geometria
    }
    class Cultivo {
        <<entity>>
        -Long id
        -Long huertoId
        -Long plantaId
        -Long zonaId
        -EstadoCultivo estado
        -Instant registradoEn
        -Instant actualizadoEn
    }
    class PublicacionHuerto {
        <<entity>>
        -Long id
        -Long huertoId
        -Long revisionHuertoId
        -Long expedienteHuertoId
        -Long validacionId
        -Long confirmadaPor
        -Instant confirmadaEn
        -Instant retiradaEn
        -CausaRetiro causaRetiro
    }
    class Comunidad {
        <<M2>>
    }
    class Usuario {
        <<M1>>
    }
    class Planta {
        <<M5>>
    }
    class ExpedienteHuerto {
        <<M4>>
    }
    class DecisionMsp {
        <<M4>>
    }
    class TipoZona {
        <<enumeration>>
        CULTIVO
        CAMINO
        CERCA
        BODEGA
    }
    class EstadoCultivo {
        <<enumeration>>
        SEMBRADO
        EN_CRECIMIENTO
        COSECHADO
        PERDIDO
    }
    Huerto "0..*" --> "1" Comunidad : comunidadId
    Huerto "0..*" --> "1" Usuario : liderId
    RevisionHuerto "0..1" --> "1" Huerto : huertoId
    RevisionHuerto "0..*" --> "0..1" Usuario : creadaPor
    Zona "0..*" --> "1" Huerto : huertoId
    ZonaRevisionHuerto "0..*" --> "1" RevisionHuerto : revisionHuertoId
    ZonaRevisionHuerto "0..*" --> "1" Zona : zonaId
    Cultivo "0..*" --> "1" Huerto : huertoId
    Cultivo "0..*" --> "1" Planta : plantaId
    Cultivo "0..*" --> "1" Zona : zonaId
    PublicacionHuerto "0..*" --> "1" RevisionHuerto : revisionHuertoId
    PublicacionHuerto "0..*" --> "1" ExpedienteHuerto : expedienteHuertoId
    PublicacionHuerto "0..*" --> "1" DecisionMsp : validacionId
    PublicacionHuerto "0..*" --> "1" Usuario : confirmadaPor
```

**Figura 7.** Entidades persistentes de M3 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `HuertoRepositorio`, `RevisionHuertoRepositorio`, `ZonaRepositorio`, `ZonaRevisionHuertoRepositorio`, `CultivoRepositorio`, `PublicacionHuertoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

<a name="resumen-piv-fig8"></a>
```mermaid
classDiagram
    direction TB
    class RevisionInstitucionalController {
        +POST /api/msp/asignaciones
        +POST /api/msp/asignaciones/:id/revocacion
        +GET /api/msp/expedientes
        +GET /api/msp/expedientes/:id
        +POST /api/msp/expedientes/:id/decisiones
        +POST /api/msp/huertos/:id/revocacion
        +GET /api/msp/hitos
        +POST /api/msp/expedientes-hito/:id/decisiones
    }
    class ServicioAutorizacionLider {
        -AsignacionRepositorio asignaciones
        -AutorizacionAmbito acceso
        +autorizar(Long representanteId, AutorizacionEmitida a) Asignacion
        +revocar(Long representanteId, Long asignacionId, String motivo) Asignacion
    }
    class ServicioRevisionInstitucional {
        -ExpedienteRepositorio expedientes
        -DecisionRepositorio decisiones
        -RegistroAccesoExpediente accesos
        -AutorizacionAmbito acceso
        +recibir(EnvioFicha envio, Long asignacionId) ExpedienteHuerto
        +consultar(Long representanteId, Long expedienteId) ExpedienteVista
        +decidir(Long representanteId, SolicitudDecision s) DecisionMsp
        +revocar(Long representanteId, Long huertoId, Long validacionEsperada, String motivo) DecisionMsp
        +validacionVigente(Long revisionId) Optional~DecisionMsp~
        +decidirHito(Long representanteId, SolicitudDecisionHito s) DecisionHito
    }
    class ExpedienteHuerto {
        -Long revisionHuertoId
        -int numeroEnvio
        -Long subsanaExpedienteId
        -UUID claveOperacion
        -Long enviadoPor
        -Instant enviadoEn
        +tieneDecision() boolean
    }
    class DecisionMsp {
        -ResultadoDecision resultado
        -Long decisionPreviaId
        -Long actorId
        -Long asignacionId
        -String motivo
        -Instant decididaEn
        +esValidacionVigente() boolean
    }
    class ExpedienteHito {
        -Long hitoId
        -Instant enviadoEn
    }
    class DecisionHito {
        -TipoDecisionHito tipo
        -String motivo
        -Instant decididaEn
    }
    class RegistroAccesoExpediente {
        +registrar(Long usuarioId, Long expedienteId, Instant t) void
    }
    class ResultadoDecision {
        <<enumeration>>
        VALIDADA
        OBSERVADA
        REVOCADA
    }
    class TipoDecisionHito {
        <<enumeration>>
        VERIFICADA
        OBSERVADA
        REVOCADA
    }
    RevisionInstitucionalController --> ServicioAutorizacionLider
    RevisionInstitucionalController --> ServicioRevisionInstitucional
    ServicioRevisionInstitucional ..> RegistroAccesoExpediente
    ExpedienteHuerto "0..1" --> "0..1" ExpedienteHuerto : subsana
    ExpedienteHuerto "1" *-- "0..2" DecisionMsp
    ExpedienteHito "1" *-- "0..*" DecisionHito
    DecisionMsp --> ResultadoDecision
```

**Figura 8.** El módulo institucional no modifica la publicación: devuelve la decisión y `ServicioFichaHuerto` la aplica, sin crear un ciclo entre módulos. Un expediente tiene a lo sumo dos decisiones: la primera (validar u observar) y una revocación si fue validación. Las decisiones sobre hitos identifican los respaldos exactos que evaluaron (RV2-17.3).

<a name="resumen-piv-fig9"></a>
```mermaid
classDiagram
    direction LR
    class ExpedienteHuerto {
        <<entity>>
        -Long id
        -Long huertoId
        -Long revisionHuertoId
        -Integer numeroEnvio
        -Long subsanaExpedienteId
        -UUID claveOperacion
        -Long enviadoPor
        -Long asignacionId
        -Instant enviadoEn
    }
    class ExpedienteHuertoFoto {
        <<entity>>
        -Long expedienteHuertoId
        -Long fotoId
        -String finalidad
    }
    class DecisionMsp {
        <<entity>>
        -Long id
        -Long expedienteHuertoId
        -Long decisionPreviaId
        -ResultadoDecision resultado
        -Long actorId
        -Long asignacionId
        -String motivo
        -Instant decididaEn
    }
    class ExpedienteHito {
        <<entity>>
        -Long id
        -Long hitoId
        -Integer numero
        -Long enviadoPor
        -Instant enviadoEn
    }
    class RespaldoEvaluado {
        <<entity>>
        -Long id
        -Long expedienteHitoId
        -Long respaldoVersionId
        -Long hitoId
    }
    class DecisionHito {
        <<entity>>
        -Long id
        -Long expedienteHitoId
        -Long decisionPreviaId
        -TipoDecisionHito tipo
        -Long actorId
        -Long asignacionId
        -String motivo
        -Instant decididaEn
    }
    class DecisionRespaldo {
        <<entity>>
        -Long decisionHitoId
        -Long respaldoEvaluadoId
        -Long expedienteHitoId
    }
    class RevisionHuerto {
        <<M3>>
    }
    class Usuario {
        <<M1>>
    }
    class Asignacion {
        <<M1>>
    }
    class Foto {
        <<M7>>
    }
    class HitoHuerto {
        <<M10>>
    }
    class RespaldoVersion {
        <<M10>>
    }
    ExpedienteHuerto "0..1" --> "1" RevisionHuerto : revisionHuertoId
    ExpedienteHuerto "0..1" --> "0..1" ExpedienteHuerto : subsanaExpedienteId
    ExpedienteHuerto "0..*" --> "1" Usuario : enviadoPor
    ExpedienteHuerto "0..*" --> "1" Asignacion : asignacionId
    ExpedienteHuertoFoto "0..*" --> "1" ExpedienteHuerto : expedienteHuertoId
    ExpedienteHuertoFoto "0..*" --> "1" Foto : fotoId
    DecisionMsp "0..*" --> "1" ExpedienteHuerto : expedienteHuertoId
    DecisionMsp "0..*" --> "0..1" DecisionMsp : decisionPreviaId
    DecisionMsp "0..*" --> "1" Usuario : actorId
    DecisionMsp "0..*" --> "1" Asignacion : asignacionId
    ExpedienteHito "0..*" --> "1" HitoHuerto : hitoId
    ExpedienteHito "0..*" --> "1" Usuario : enviadoPor
    RespaldoEvaluado "0..*" --> "1" ExpedienteHito : expedienteHitoId
    RespaldoEvaluado "0..*" --> "1" RespaldoVersion : respaldoVersionId
    DecisionHito "0..*" --> "1" ExpedienteHito : expedienteHitoId
    DecisionHito "0..*" --> "0..1" DecisionHito : decisionPreviaId
    DecisionHito "0..*" --> "1" Usuario : actorId
    DecisionHito "0..*" --> "1" Asignacion : asignacionId
    DecisionRespaldo "0..*" --> "1" DecisionHito : decisionHitoId
    DecisionRespaldo "0..*" --> "1" RespaldoEvaluado : respaldoEvaluadoId
```

**Figura 9.** Entidades persistentes de M4 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ExpedienteHuertoRepositorio`, `ExpedienteHuertoFotoRepositorio`, `DecisionMspRepositorio`, `ExpedienteHitoRepositorio`, `RespaldoEvaluadoRepositorio`, `DecisionHitoRepositorio`, `DecisionRespaldoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

`ServicioFichaHuerto` es el punto de coordinación del caso de uso. Envía la revisión vigente mediante una operación de revisión institucional y mantiene la gestión privada del líder habilitado. El representante examina a distancia la ficha y los respaldos desde la aplicación y registra si valida u observa. Para publicar, se comprueba que la validación corresponde a la revisión vigente. Si se cambia un dato revisado, se crea una revisión nueva y se retira la publicación. Una observación se subsana con un expediente nuevo que referencia al observado, ya sea con una revisión nueva o con la misma revisión y respaldos corregidos (RF-135). Un expediente tiene a lo sumo dos decisiones: la primera y, si fue validación, una posible revocación. El módulo institucional mantiene su propio repositorio de expedientes y decisiones.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Crear el huerto, consultar la gestión previa a la publicación y presentar el expediente. | `RF-013`, `RF-036`, `RF-086`, `RF-090` | `HU-023`, `HU-026`, `HU-041`, `HU-047` |
| Registrar validación u observación y rechazar una decisión desactualizada. | `RF-091`, `RF-092`, `RF-095` | `HU-048`, `HU-049` |
| Confirmar la publicación o retirarla cuando se pierde la validación. | `RF-015`, `RF-093`, `RF-142`, `RF-146` | `HU-005`, `HU-051` |

#### 2.3 Consulta pública, cultivos y catálogo

<a name="resumen-piv-fig10"></a>
```mermaid
classDiagram
    direction LR
    class ConsultaPublicaController {
        +GET /api/publico/huertos
        +GET /api/publico/huertos/:id
        +GET /api/publico/huertos/:id/galeria
        +GET /api/publico/ranking
        +GET /api/publico/foro
    }
    class ServicioConsultaPublica {
        +huertosPublicados(FiltroPublico f) List~ResumenHuerto~
        +fichaPublica(Long huertoId) Optional~FichaPublica~
        +galeria(Long huertoId) List~FotoPublica~
        +ranking(Long campanaId) List~FilaRanking~
        +foro(Pagina p) List~AportePublico~
    }
    class ServicioVisibilidadPublica {
        +esPublico(Long huertoId) boolean
    }
    class ConsultaCatalogo {
        <<interface>>
        +fichaVigente(String codigo) Optional~FichaCatalogoVersion~
    }
    class ConsultaEvidencias {
        <<interface>>
        +fotosPublicas(Long huertoId) List~FotoPublica~
    }
    class ConsultaPuntaje {
        <<interface>>
        +rankingPublico(Long campanaId) List~FilaRanking~
    }
    class ConsultaForo {
        <<interface>>
        +publicados(Pagina p) List~AportePublico~
    }
    ConsultaPublicaController --> ServicioConsultaPublica
    ServicioConsultaPublica ..> ServicioVisibilidadPublica : condición común
    ServicioConsultaPublica ..> ConsultaCatalogo
    ServicioConsultaPublica ..> ConsultaEvidencias
    ServicioConsultaPublica ..> ConsultaPuntaje
    ServicioConsultaPublica ..> ConsultaForo
```

**Figura 10.** Fachada de consulta pública. Toda vista pública pasa primero por `ServicioVisibilidadPublica.esPublico`. Si un huerto pierde su validación, desaparece de todas las vistas en la siguiente lectura (RF-093).

<a name="resumen-piv-fig11"></a>
```mermaid
classDiagram
    direction LR
    class ConsultaPublicaController {
        +GET /api/publico/huertos
        +GET /api/publico/huertos/:id
        +GET /api/publico/huertos/:id/galeria
        +GET /api/publico/huertos/:id/reto
        +GET /api/publico/ranking
        +GET /api/publico/foro
    }
    class AprendizajePublicoController {
        +GET /api/publico/catalogo-plantas
        +GET /api/publico/lecciones
        +GET /api/publico/fuentes
        +GET /api/publico/campanas/vigente
        +GET /api/publico/calendario-lunar
    }
    class ServicioConsultaPublica {
        -ServicioVisibilidadPublica visibilidad
        -ConsultaCatalogo catalogo
        -ConsultaEvidencias evidencias
        -ConsultaPuntaje puntaje
        -ConsultaForo foro
        +huertosPublicados(FiltroPublico f) List~ResumenHuerto~
        +fichaPublica(Long huertoId) Optional~FichaPublica~
        +galeria(Long huertoId) List~FotoPublica~
        +ranking(Long campanaId) List~FilaRanking~
        +foro(Pagina p) List~AportePublico~
    }
    class FiltroPublico {
        <<record>>
        +String provincia
        +String codigoPlanta
        +String texto
    }
    class ResumenHuerto {
        <<record>>
        +Long id
        +String nombre
        +String comunidad
        +BigDecimal latitud
        +BigDecimal longitud
    }
    class FichaPublica {
        <<record>>
        +Long id
        +String nombre
        +String descripcion
        +String provincia
        +String parroquia
        +List~ZonaPublica~ zonas
        +List~CultivoPublico~ cultivos
        +Instant validadaEn
    }
    class ZonaPublica {
        <<record>>
        +String codigo
        +String tipo
        +JsonNode geometria
    }
    class CultivoPublico {
        <<record>>
        +String especie
        +String zona
        +String estado
    }
    class FotoPublica {
        <<record>>
        +Long fotoId
        +String etapa
        +Instant instanteHecho
    }
    class FilaRanking {
        <<record>>
        +int posicion
        +Long huertoId
        +String huerto
        +int puntos
    }
    class AportePublico {
        <<record>>
        +Long id
        +String tema
        +String texto
        +Instant publicadoEn
    }
    ConsultaPublicaController --> ServicioConsultaPublica
    AprendizajePublicoController ..> ConsultaCatalogo
    ServicioConsultaPublica ..> ServicioVisibilidadPublica : esPublico
    ServicioConsultaPublica ..> ResumenHuerto
    ServicioConsultaPublica ..> FichaPublica
    FichaPublica *-- ZonaPublica
    FichaPublica *-- CultivoPublico
    ServicioConsultaPublica ..> FotoPublica
    ServicioConsultaPublica ..> FilaRanking
    ServicioConsultaPublica ..> AportePublico
    class ServicioVisibilidadPublica {
        <<M3>>
    }
    class ConsultaCatalogo {
        <<interface>>
    }
```

**Figura 11.** M6 no tiene tablas propias: solo lee proyecciones públicas de otros módulos. Las respuestas son *records* inmutables sin contactos, integrantes ni fotos no autorizadas (RV2-07.1 y RV2-07.2); por eso la interfaz web nunca recibe una entidad. `AprendizajePublicoController` sirve catálogo, lecciones, fuentes, campaña y calendario con las interfaces de consulta de M5, M7 y M10.

<a name="resumen-piv-fig12"></a>
```mermaid
classDiagram
    direction TB
    class CatalogoController {
        +GET /api/publico/catalogo-plantas
        +POST /api/msp/fichas
        +PUT /api/msp/fichas/:codigo
        +POST /api/msp/fichas/:codigo/desactivacion
    }
    class PlantaController {
        +GET /api/huertos/:id/plantas
        +POST /api/huertos/:id/plantas
        +PUT /api/plantas/:id/foto
    }
    class AprenderController {
        +GET /api/publico/lecciones
        +GET /api/publico/fuentes
    }
    class ServicioCatalogo {
        +incorporar(Long actorId, NuevaFicha f) FichaCatalogoVersion
        +versionar(Long actorId, String codigo, NuevaFicha f) FichaCatalogoVersion
        +desactivar(Long actorId, String codigo) void
    }
    class ServicioPlantas {
        +seleccionar(Long liderId, Long huertoId, String codigo) Planta
        +cambiarFoto(Long liderId, Long plantaId, Archivo foto) Planta
    }
    class ServicioAprender {
        +lecciones() List~LeccionVista~
        +fuentes() List~Fuente~
    }
    class ConsultaCatalogo {
        <<interface>>
        +fichaVigente(String codigo) Optional~FichaCatalogoVersion~
    }
    class CatalogoPlantaMsp {
        -String codigo
        -boolean activo
        +versionSeleccionable() Optional~FichaCatalogoVersion~
    }
    class FichaCatalogoVersion {
        -int numero
        -String nombreComun
        -String nombreCientifico
        -String otrosNombres
        -String familia
        -String altitud
        -String distribucion
        -String ciclo
        -String clasificacion
        -String usos
        -String advertencias
        -Long fuenteId
        -String referenciaContenido
        +tieneProcedenciaParaEtiqueta() boolean
    }
    class Planta {
        -Long huertoId
        -String catalogoCodigo
        -Long fichaVersionId
        -Long fotoId
    }
    class Leccion {
        -String codigo
        -boolean disponible
    }
    class LeccionVersion {
        -int numero
        -String contenido
    }
    class Fuente {
        -String titulo
        -String institucion
        -int anio
        -String localizador
    }
    CatalogoController --> ServicioCatalogo
    PlantaController --> ServicioPlantas
    AprenderController --> ServicioAprender
    ServicioCatalogo ..|> ConsultaCatalogo
    CatalogoPlantaMsp "1" *-- "1..*" FichaCatalogoVersion
    FichaCatalogoVersion "0..1" <-- "0..*" Planta
    FichaCatalogoVersion --> Fuente
    Leccion "1" *-- "1..*" LeccionVersion
    LeccionVersion "0..*" --> "1..*" Fuente
```

**Figura 12.** El contenido medicinal es de solo lectura para el líder (MSG-28, RF-023) y siempre se atribuye a su fuente y versión institucional (RV2-06, RT-V2-03). Los campos siguen la Definición del proyecto: nombres, familia, altitud, distribución por provincias, ciclo corto o largo, cualidad caliente o fría y usos. Un dato sin respaldo se presenta como no informado (MSG-41).

<a name="resumen-piv-fig13"></a>
```mermaid
classDiagram
    direction LR
    class CatalogoPlantaMsp {
        <<entity>>
        -String codigo
        -String nombreComun
        -String nombreCientifico
        -String familia
        -String fuente
        -String descripcion
        -String clasificacion
        -String usos
        -String version
        -Boolean activo
    }
    class FichaCatalogoVersion {
        <<entity>>
        -Long id
        -String catalogoCodigo
        -Integer numero
        -String versionReferencia
        -Long fuenteId
        -String nombreComun
        -String nombreCientifico
        -String familia
        -String otrosNombres
        -String altitud
        -String distribucion
        -String ciclo
        -String clasificacion
        -String descripcion
        -String usos
        -String advertencias
        -String dosificacionEtiqueta
        -String referenciaContenido
        -Long creadaPor
        -Instant creadaEn
    }
    class Fuente {
        <<entity>>
        -Long id
        -String titulo
        -String institucion
        -Integer anio
        -String localizador
        -String url
    }
    class Planta {
        <<entity>>
        -Long id
        -Long huertoId
        -String nombreComun
        -String nombreCientifico
        -String familia
        -String fuente
        -String otrosNombres
        -String descripcion
        -String altitud
        -String distribucion
        -String ciclo
        -String clasificacion
        -String usos
        -Long fotoId
        -String catalogoCodigo
        -Long fichaVersionId
    }
    class Leccion {
        <<entity>>
        -Long id
        -String codigo
        -Boolean disponible
    }
    class LeccionVersion {
        <<entity>>
        -Long id
        -Long leccionId
        -Integer numero
        -String titulo
        -String contenido
        -Long creadaPor
        -Instant creadaEn
    }
    class LeccionVersionFuente {
        <<entity>>
        -Long leccionVersionId
        -Long fuenteId
        -String localizador
    }
    class Usuario {
        <<M1>>
    }
    class Huerto {
        <<M3>>
    }
    class Foto {
        <<M7>>
    }
    FichaCatalogoVersion "0..*" --> "1" CatalogoPlantaMsp : catalogoCodigo
    FichaCatalogoVersion "0..*" --> "1" Fuente : fuenteId
    FichaCatalogoVersion "0..*" --> "0..1" Usuario : creadaPor
    Planta "0..*" --> "1" Huerto : huertoId
    Planta "0..*" --> "0..1" Foto : fotoId
    Planta "0..*" --> "0..1" CatalogoPlantaMsp : catalogoCodigo
    Planta "0..*" --> "0..1" FichaCatalogoVersion : fichaVersionId
    LeccionVersion "0..*" --> "1" Leccion : leccionId
    LeccionVersion "0..*" --> "1" Usuario : creadaPor
    LeccionVersionFuente "0..*" --> "1" LeccionVersion : leccionVersionId
    LeccionVersionFuente "0..*" --> "1" Fuente : fuenteId
```

**Figura 13.** Entidades persistentes de M5 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `CatalogoPlantaMspRepositorio`, `FichaCatalogoVersionRepositorio`, `FuenteRepositorio`, `PlantaRepositorio`, `LeccionRepositorio`, `LeccionVersionRepositorio`, `LeccionVersionFuenteRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

`ServicioConsultaPublica` reutiliza la proyección pública de la V1 y aplica la condición de visibilidad de la revisión actual. Mapa, lista y ficha usan la misma selección de huertos publicados: revisión vigente validada y publicación confirmada por el líder (RV2-03.1). Los cultivos conservan la zona y la planta del mismo huerto. Una planta nueva fija una versión institucional disponible; la cardinalidad opcional conserva las plantas legadas sin conciliación. El código de `CatalogoPlantaMsp` identifica la planta a través de sus versiones y el indicador `activo` habilita nuevas selecciones. `FichaCatalogoVersion` reúne el nombre, la descripción, los usos y la fuente de una edición concreta. Las lecciones y etiquetas consumen contenido con procedencia.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Consultar huertos, limitar fichas privadas y ofrecer consulta textual o lista alternativa. | `RF-001`, `RF-003`, `RF-006`, `RF-007`, `RF-010`, `RF-151` | `HU-010`, `HU-011`, `HU-012` |
| Ubicar un cultivo y proteger el ámbito de sus referencias. | `RF-012`, `RF-025`, `RF-027` | `HU-008`, `HU-025` |
| Seleccionar fichas, mantener fotos propias y conservar versiones institucionales. | `RF-021` a `RF-023`, `RF-105` a `RF-107` | `HU-006`, `HU-007`, `HU-027`, `HU-084`, `HU-085` |
| Consultar lecciones y fuentes. | `RF-108`, `RF-109` | `HU-028`, `HU-011` |

#### 2.4 Actividades, revisiones y evidencias

<a name="resumen-piv-fig14"></a>
```mermaid
classDiagram
    direction TB
    class ActividadController {
        +POST /api/huertos/:id/actividades
        +POST /api/actividades/:id/correcciones
        +GET /api/actividades/:id/revisiones
        +PUT /api/actividades/:id/checklist
        +GET /api/cultivos/:id/bitacora
    }
    class EvidenciaController {
        +GET /api/fotos/:id
        +PUT /api/fotos/:id/publicacion
        +POST /api/actividades/:id/clip
        +GET /api/clips/:id
    }
    class CalendarioController {
        +GET /api/publico/calendario-lunar
        +GET /api/huertos/:id/calendario-hechos
    }
    class ServicioCalendario {
        -CalculadoraFase calculadora
        -FuenteFaseLunar fuente
        -Clock reloj
        +calendario(LocalDate desde, Integer dias, String actividad) Calendario
    }
    class CalculadoraFase {
        <<interface>>
        +faseEn(Instant instante, ZoneId zona) Optional~FaseLunar~
    }
    class ServicioActividades {
        -ActividadRepositorio actividades
        -AutorizacionAmbito acceso
        -EvaluadorLunar evaluador
        -ServicioEvidencias evidencias
        -Clock reloj
        +registrar(Long actorId, RegistroActividad r) ResultadoRegistro
        +corregir(Long actorId, CorreccionActividad c) ActividadVersion
    }
    class ServicioChecklist {
        +revisar(Long liderId, Long versionId, List~ResultadoItem~ r) RevisionChecklist
    }
    class ServicioEvidencias {
        -ValidadorImagen validador
        +guardarFoto(Archivo a) Foto
        +adjuntarClip(Long actorId, Long versionId, Archivo a) Clip
        +autorizarPublicacion(Long liderId, Long fotoId) void
        +entregar(Long actorId, Long archivoId, Rango r) Contenido
    }
    class ConsultaRespaldos {
        <<interface>>
        +revisionesVigentes(Long cultivoId) List~ActividadVersion~
    }
    class Actividad {
        -Long id
        -Long cultivoId
        -Etapa tipo
        -UUID claveEnvio
        -String huellaEnvio
        +vigente() ActividadVersion
    }
    class ActividadVersion {
        -int numero
        -Instant fechaHecho
        -String motivo
        -Long fotoId
        +esCorreccion() boolean
    }
    class DetalleEtapa {
        -String parteCosechada
        -DatosEtapa datosEtapa
    }
    class Foto {
        -String tipoMime
        -int tamanoBytes
        -String sha256
    }
    class Clip {
        -int tamanoBytes
        -int duracionMs
    }
    class RevisionChecklist {
        -Long listaVersionId
        -Instant revisadaEn
    }
    class ResultadoItem {
        -ResultadoControl resultado
        -String motivo
    }
    class EvaluacionLunar {
        -Long reglaLunarVersionId
        -FaseLunar fase
        -Resultado resultado
        -String codigoMensaje
        -Instant evaluadaEn
    }
    class Etapa {
        <<enumeration>>
        PREPARACION
        SIEMBRA
        CUIDADO
        BANO_PREVIO
        COSECHA
        LIMPIEZA
        SECADO
        EMPAQUETADO
    }
    ActividadController --> ServicioActividades
    ActividadController --> ServicioChecklist
    EvidenciaController --> ServicioEvidencias
    CalendarioController --> ServicioCalendario
    ServicioCalendario ..> CalculadoraFase
    ServicioActividades ..> ServicioEvidencias
    ServicioActividades ..|> ConsultaRespaldos
    Actividad --> Etapa
    Actividad "1" *-- "1..*" ActividadVersion
    ActividadVersion "1" *-- "0..1" DetalleEtapa
    ActividadVersion "0..*" --> "1" Foto
    ActividadVersion "1" --> "0..1" Clip
    ActividadVersion "1" --> "0..*" RevisionChecklist
    RevisionChecklist "1" *-- "1..*" ResultadoItem
    ActividadVersion "1" --> "0..1" EvaluacionLunar
```

**Figura 14.** Un solo tipo `Actividad` cubre las ocho etapas del ciclo de la Definición del proyecto y del MSP. Lo que cambia entre etapas va en `DetalleEtapa.datosEtapa`, que guarda por ejemplo: `ServicioCalendario` viene de V1: arma el calendario lunar público y resalta las fechas que sirven para una labor, y rechaza un período fuera del rango calculable, de 30 días por defecto y hasta 60 (RF-084, RF-085 y RF-117).

<a name="resumen-piv-fig15"></a>
```mermaid
classDiagram
    direction LR
    class Actividad {
        <<entity>>
        -Long id
        -Long cultivoId
        -Long huertoId
        -Etapa tipo
        -UUID claveEnvio
        -String huellaEnvio
        -Long autorId
        -Instant registradaEn
    }
    class ActividadVersion {
        <<entity>>
        -Long id
        -Long actividadId
        -Integer numero
        -Instant fechaHecho
        -String tecnica
        -String descripcion
        -Long fotoId
        -String motivo
        -UUID claveCorreccion
        -String huellaCorreccion
        -Long autorId
        -Instant creadaEn
    }
    class DetalleEtapa {
        <<entity>>
        -Long actividadVersionId
        -Long huertoId
        -Long cultivoId
        -Long zonaId
        -String zonaHoraria
        -Long listaVersionId
        -String parteCosechada
        -DatosEtapa datosEtapa
        -String origen
    }
    class VinculoActividad {
        <<entity>>
        -Long versionOrigenId
        -Long versionAntecedenteId
        -Long huertoId
        -String tipo
    }
    class AtribucionActividad {
        <<entity>>
        -Long actividadVersionId
        -Long integranteId
        -Long atribuidaPor
        -Instant atribuidaEn
    }
    class NotaActividad {
        <<entity>>
        -Long id
        -Long actividadId
        -String contenido
        -Long autorId
        -Instant creadaEn
    }
    class Foto {
        <<entity>>
        -Long id
        -byte[] contenido
        -String tipoMime
        -Integer tamanoBytes
        -String sha256
        -Instant creadaEn
    }
    class FotoPublicacion {
        <<entity>>
        -Long id
        -Long actividadVersionId
        -Long fotoId
        -Long autorizadaPor
        -Instant autorizadaEn
        -Instant retiradaEn
    }
    class Clip {
        <<entity>>
        -Long id
        -Long actividadVersionId
        -byte[] contenido
        -String tipoMime
        -String codecVideo
        -Integer tamanoBytes
        -Integer duracionMs
        -String sha256
        -Long subidoPor
        -Instant creadoEn
    }
    class ListaChequeoVersion {
        <<entity>>
        -Long id
        -Etapa etapa
        -String practicaCodigo
        -Integer numero
        -Instant vigenteDesde
        -Instant vigenteHasta
    }
    class ListaChequeoItem {
        <<entity>>
        -Long id
        -Long listaVersionId
        -String codigo
        -String enunciado
        -String tipoControl
        -Integer orden
    }
    class RevisionChecklist {
        <<entity>>
        -Long id
        -Long actividadVersionId
        -Long listaVersionId
        -Integer numero
        -Long revisadaPor
        -Instant revisadaEn
    }
    class ResultadoItem {
        <<entity>>
        -Long id
        -Long revisionChecklistId
        -Long itemId
        -Long listaVersionId
        -ResultadoControl resultado
        -String motivo
        -Long actorId
        -Instant registradoEn
    }
    class ReglaLunarVersion {
        <<entity>>
        -Long id
        -String codigo
        -Integer version
        -Etapa etapa
        -Long fuenteId
        -String criterio
        -Instant vigenteDesde
    }
    class EvaluacionLunar {
        <<entity>>
        -Long actividadVersionId
        -Long reglaLunarVersionId
        -FaseLunar fase
        -Resultado resultado
        -String codigoMensaje
        -Instant evaluadaEn
    }
    class Cultivo {
        <<M3>>
    }
    class Huerto {
        <<M3>>
    }
    class Usuario {
        <<M1>>
    }
    class Zona {
        <<M3>>
    }
    class Integrante {
        <<M2>>
    }
    class Fuente {
        <<M5>>
    }
    class Etapa {
        <<enumeration>>
        PREPARACION
        SIEMBRA
        CUIDADO
        BANO_PREVIO
        COSECHA
        LIMPIEZA
        SECADO
        EMPAQUETADO
    }
    Actividad "0..*" --> "1" Cultivo : cultivoId
    Actividad "0..*" --> "1" Huerto : huertoId
    Actividad "0..*" --> "1" Usuario : autorId
    ActividadVersion "0..*" --> "1" Actividad : actividadId
    ActividadVersion "0..*" --> "1" Foto : fotoId
    ActividadVersion "0..*" --> "1" Usuario : autorId
    DetalleEtapa "0..*" --> "1" ActividadVersion : actividadVersionId
    DetalleEtapa "0..1" --> "1" Huerto : huertoId
    DetalleEtapa "0..*" --> "0..1" Cultivo : cultivoId
    DetalleEtapa "0..*" --> "0..1" Zona : zonaId
    DetalleEtapa "0..*" --> "0..1" ListaChequeoVersion : listaVersionId
    VinculoActividad "0..*" --> "1" DetalleEtapa : versionOrigenId
    VinculoActividad "0..*" --> "1" DetalleEtapa : versionAntecedenteId
    AtribucionActividad "0..*" --> "1" ActividadVersion : actividadVersionId
    AtribucionActividad "0..*" --> "1" Integrante : integranteId
    AtribucionActividad "0..*" --> "1" Usuario : atribuidaPor
    NotaActividad "0..*" --> "1" Actividad : actividadId
    NotaActividad "0..*" --> "1" Usuario : autorId
    FotoPublicacion "0..*" --> "1" ActividadVersion : actividadVersionId
    FotoPublicacion "0..*" --> "1" Foto : fotoId
    FotoPublicacion "0..*" --> "1" Usuario : autorizadaPor
    Clip "0..1" --> "1" ActividadVersion : actividadVersionId
    Clip "0..*" --> "1" Usuario : subidoPor
    ListaChequeoItem "0..*" --> "1" ListaChequeoVersion : listaVersionId
    RevisionChecklist "0..*" --> "1" ActividadVersion : actividadVersionId
    RevisionChecklist "0..*" --> "1" ListaChequeoVersion : listaVersionId
    RevisionChecklist "0..*" --> "1" Usuario : revisadaPor
    ResultadoItem "0..*" --> "1" RevisionChecklist : revisionChecklistId
    ResultadoItem "0..*" --> "1" ListaChequeoItem : itemId
    ResultadoItem "0..*" --> "1" Usuario : actorId
    ReglaLunarVersion "0..*" --> "1" Fuente : fuenteId
    EvaluacionLunar "0..*" --> "1" ActividadVersion : actividadVersionId
    EvaluacionLunar "0..*" --> "0..1" ReglaLunarVersion : reglaLunarVersionId
```

**Figura 15.** Entidades persistentes de M7 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ActividadRepositorio`, `ActividadVersionRepositorio`, `DetalleEtapaRepositorio`, `VinculoActividadRepositorio`, `AtribucionActividadRepositorio`, `NotaActividadRepositorio`, `FotoRepositorio`, `FotoPublicacionRepositorio`, `ClipRepositorio`, `ListaChequeoVersionRepositorio`, `ListaChequeoItemRepositorio`, `RevisionChecklistRepositorio`, `ResultadoItemRepositorio`, `ReglaLunarVersionRepositorio`, `EvaluacionLunarRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

`ServicioActividades` conserva la identidad estable, la corrección versionada y el reintento de V1. Una revisión confirmada guarda la foto requerida; una corrección puede reutilizar esa foto. El servicio de evidencias resuelve la autorización antes de adjuntar o entregar un clip. Un rechazo conserva la revisión y la foto vigentes. Los resultados del checklist se auditan por revisión y un cambio relevante vuelve a dejar pendientes los controles humanos afectados.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Registrar un hecho, validar la foto y recuperar un envío confirmado. | `RF-037` a `RF-039`, `RF-096`, `RF-134` | `HU-014`, `HU-016`, `HU-029` |
| Corregir la revisión y conservar el control por checklist. | `RF-042`, `RF-046`, `RF-099` | `HU-015`, `HU-016`, `HU-031`, `HU-066` |
| Adjuntar clip y exponer fotos vigentes autorizadas en galería. | `RF-057`, `RF-058`, `RF-127` | `HU-055`, `HU-056`, `HU-057` |

#### 2.5 Evaluación lunar extensible por etapa

<a name="resumen-piv-fig16"></a>
```mermaid
classDiagram
    direction LR
    class ServicioActividades {
        <<servicio M7>>
    }
    class EvaluadorLunar {
        -CalculadoraFase calculadora
        -Map~Etapa,ReglaLunarPorEtapa~ reglas
        -Clock reloj
        +evaluar(ContextoEvaluacion c) EvaluacionLunar
        -reglaPara(Etapa etapa) Optional~ReglaLunarPorEtapa~
    }
    class ContextoEvaluacion {
        <<record>>
        +Long actividadVersionId
        +Etapa etapa
        +Instant instanteHecho
        +ZoneId zonaHoraria
        +String parteCosechada
    }
    class ReglaLunarPorEtapa {
        <<interface>>
        +etapa() Etapa
        +codigo() String
        +version() int
        +evaluar(Optional~FaseLunar~ fase, ContextoEvaluacion c) CondicionLunar
    }
    class ReglaPreparacion {
        -Set~FaseLunar~ fasesAdmitidas
        +etapa() Etapa
        +codigo() String
        +version() int
        +evaluar(Optional~FaseLunar~ fase, ContextoEvaluacion c) CondicionLunar
    }
    class ReglaSiembra {
        -Set~FaseLunar~ fasesAdmitidas
        +etapa() Etapa
        +codigo() String
        +version() int
        +evaluar(Optional~FaseLunar~ fase, ContextoEvaluacion c) CondicionLunar
    }
    class ReglaCosecha {
        -Set~FaseLunar~ fasesHojasFloresFrutos
        -Set~FaseLunar~ fasesSemillasRaices
        +etapa() Etapa
        +codigo() String
        +version() int
        +evaluar(Optional~FaseLunar~ fase, ContextoEvaluacion c) CondicionLunar
    }
    class CondicionLunar {
        <<record>>
        +Resultado resultado
        +FaseLunar fase
        +String codigo
        +String mensaje
        +String regla
        +conforme() boolean
    }
    class Resultado {
        <<enumeration>>
        CONFORME
        NO_CONFORME
        PENDIENTE
        NO_APLICA
    }
    class FaseLunar {
        <<enumeration>>
        LUNA_OSCURA
        LUNA_CRECIENTE
        LUNA_LLENA
        LUNA_MENGUANTE
        +etiqueta() String
    }
    class CalculadoraFase {
        <<interface>>
        +faseEn(Instant instante, ZoneId zona) Optional~FaseLunar~
    }
    class ServicioFaseLunar {
        -FuenteFaseLunar fuente
        +faseEn(Instant instante, ZoneId zona) Optional~FaseLunar~
    }
    class CalendarioControladoCalT {
        +faseEn(Instant instante, ZoneId zona) Optional~FaseLunar~
    }
    class EvaluacionLunar {
        <<entity>>
        -Long actividadVersionId
        -Long reglaLunarVersionId
        -FaseLunar fase
        -Resultado resultado
        -String codigoMensaje
        -Instant evaluadaEn
    }
    note for ReglaPreparacion "Admite LUNA_OSCURA"
    note for ReglaSiembra "Admite LUNA_CRECIENTE y LUNA_LLENA (V1)"
    note for ReglaCosecha "Hojas, flores y frutos: LUNA_CRECIENTE o LUNA_LLENA. Semillas y raíces: LUNA_MENGUANTE"
    ServicioActividades --> EvaluadorLunar : evalúa cada versión del hecho
    EvaluadorLunar o-- "0..*" ReglaLunarPorEtapa : estrategia por etapa
    ReglaPreparacion ..|> ReglaLunarPorEtapa
    ReglaSiembra ..|> ReglaLunarPorEtapa
    ReglaCosecha ..|> ReglaLunarPorEtapa
    EvaluadorLunar --> CalculadoraFase : fase del instante
    ServicioFaseLunar ..|> CalculadoraFase
    CalendarioControladoCalT ..|> CalculadoraFase
    EvaluadorLunar ..> ContextoEvaluacion : recibe
    EvaluadorLunar ..> EvaluacionLunar : crea
    ReglaLunarPorEtapa ..> CondicionLunar : devuelve
    CondicionLunar --> Resultado
    CondicionLunar --> FaseLunar
    EvaluacionLunar --> Resultado
```

**Figura 16.** Estrategia lunar. `ReglaPreparacion` exige luna oscura. `ReglaSiembra` (ya existe en V1) exige creciente o llena. `ReglaCosecha` exige creciente o llena para hojas, flores y frutos, y menguante para semillas y raíces. Cada regla devuelve su versión, que se guarda en la evaluación (RV2-12.4). `EvaluadorLunar` toma la zona del huerto y el instante del hecho del `ContextoEvaluacion`, pide la fase a `CalculadoraFase` y aplica la regla de la etapa. Si la etapa no tiene regla, devuelve `NO_APLICA` sin consultar la fase; si la regla aplica y no hay fase disponible, la regla responde `PENDIENTE` (MSG-17). `CondicionLunar`, `FaseLunar`, `CalculadoraFase`, `ServicioFaseLunar`, `CalendarioControladoCalT` y `ReglaSiembra` vienen de V1; la V2 agrega el resultado `NO_APLICA`, el contexto de evaluación y las reglas de preparación y cosecha.

El contrato `CalculadoraFase` y sus dos implementaciones vienen de V1. `ReglaLunarPorEtapa` es la interfaz nueva de la V2. La regla de siembra existente se adapta al contrato y conserva su comportamiento. El evaluador obtiene la fase una sola vez. Cada regla aplica su criterio a la labor y devuelve una condición con la versión evaluada. Las etapas sin regla lunar obtienen `NO_APLICA`; cuando sí hay regla y falta la fase, el resultado queda `PENDIENTE`.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Calcular y explicar la condición lunar de un hecho y reevaluarla tras una corrección. | `RF-044` a `RF-047` | `HU-015`, `HU-016`, `HU-031`, `HU-066` |
| Aplicar reglas de preparación y cosecha a la labor correspondiente. | `RF-157`, `RF-160` | `HU-029`, `HU-030` |
| Reutilizar el cálculo para el calendario y sus fechas de referencia. | `RF-084`, `RF-085` | `HU-019`, `HU-020` |

#### 2.6 Agenda y avisos internos

<a name="resumen-piv-fig17"></a>
```mermaid
classDiagram
    direction LR
    class AgendaController {
        +GET /api/huertos/:id/agenda
        +POST /api/huertos/:id/agenda
        +PUT /api/agenda/:id
        +GET /api/avisos
    }
    class ServicioAgenda {
        -AgendaRepositorio agenda
        -AutorizacionAmbito acceso
        -Clock reloj
        +programar(Long liderId, NuevaLabor d) LaborPlanificada
        +reprogramar(Long liderId, Long laborId, LocalDate fecha) LaborPlanificada
    }
    class ConsultaAgenda {
        <<interface>>
        +laboresVigentes(Ambito a, LocalDate hoyLocal) List~LaborPlanificada~
    }
    class ServicioAvisos {
        -ConsultaAgenda agenda
        -Clock reloj
        +avisosDe(Long destinatarioId) List~Aviso~
    }
    class LaborPlanificada {
        -Long huertoId
        -Etapa labor
        -LocalDate fechaPrevista
        -LocalDate fechaAviso
        -String zonaHoraria
        +correspondeAviso(LocalDate hoyLocal) boolean
    }
    AgendaController --> ServicioAgenda
    AgendaController --> ServicioAvisos
    ServicioAgenda ..|> ConsultaAgenda
    ServicioAvisos ..> ConsultaAgenda : solo lectura
    ServicioAgenda ..> LaborPlanificada
```

**Figura 17.** El módulo está aislado: si una reducción futura del alcance excluye la agenda y los avisos, se retira completo sin afectar a los demás. Una labor planificada no es un hecho: lo que realmente ocurrió se registra en M7 con su fecha real y su foto (RF-144).

<a name="resumen-piv-fig18"></a>
```mermaid
classDiagram
    direction LR
    class LaborPlanificada {
        <<entity>>
        -Long id
        -Long huertoId
        -Etapa labor
        -LocalDate fechaPrevista
        -LocalDate fechaAviso
        -String zonaHoraria
        -Long creadaPor
        -Instant creadaEn
        -Instant actualizadaEn
    }
    class Huerto {
        <<M3>>
    }
    class Usuario {
        <<M1>>
    }
    LaborPlanificada "0..*" --> "1" Huerto : huertoId
    LaborPlanificada "0..*" --> "1" Usuario : creadaPor
```

**Figura 18.** Entidades persistentes de M8 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `LaborPlanificadaRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

La agenda valida la fecha futura y el ámbito del huerto. El aviso se obtiene de la planificación vigente usando la zona del huerto y el reloj del servidor. La fecha real y la foto entran mediante la confirmación del hecho en bitácora. La bandeja usa una interfaz de consulta que también sirve para probar avisos antes y después del límite de fecha.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Programar la labor y mostrar el recordatorio interno al destinatario autorizado. | `RF-083`, `RF-144` | `HU-058`, `HU-059` |
| Separar la planificación de los hechos ya realizados. | `RF-056`, `RF-144` | `HU-032`, `HU-059` |

#### 2.7 Bodega, lotes y movimientos

<a name="resumen-piv-fig19"></a>
```mermaid
classDiagram
    direction TB
    class BodegaController {
        +GET /api/huertos/:id/espacios
        +POST /api/huertos/:id/espacios
        +POST /api/huertos/:id/recursos
        +POST /api/huertos/:id/movimientos
        +GET /api/huertos/:id/lotes
        +GET /api/lotes/:id/etiqueta
    }
    class ServicioBodega {
        -BodegaRepositorio bodega
        -AutorizacionAmbito acceso
        -ConsultaCatalogo catalogo
        +registrarEspacio(Long liderId, NuevoEspacio d) EspacioBodega
        +registrarLote(Long liderId, Long empaquetadoVersionId, NuevoLote d) Lote
        +registrarMovimiento(Long liderId, SolicitudMovimiento s) MovimientoBodega
        +existencias(Long recursoId) BigDecimal
        +etiqueta(Long loteId) Etiqueta
    }
    class EspacioBodega {
        -String codigo
        -FinalidadEspacio finalidad
        -CondicionesDeclaradas condicionesDeclaradas
        +admite(Categoria c) boolean
    }
    class RecursoBodega {
        -String nombre
        -Categoria categoria
        -String unidad
        +aceptaUnidad(String u) boolean
    }
    class Lote {
        -String referencia
        -Long cosechaVersionId
        -Long empaquetadoVersionId
        -Long fichaVersionId
        -BigDecimal pesoInicial
        -LocalDate empaquetadoFecha
        -LocalDate caducidadFecha
    }
    class MovimientoBodega {
        -TipoMovimiento tipo
        -BigDecimal cantidad
        -String unidad
        -UUID claveEnvio
        +cantidadConSigno() BigDecimal
    }
    class Categoria {
        <<enumeration>>
        HERRAMIENTA
        IMPLEMENTO
        SEMILLA
        ESTACA
        ESQUEJE
        PLANTULA
        ABONO
        LOTE_EMPACADO
    }
    BodegaController --> ServicioBodega
    EspacioBodega "0..1" <-- "0..*" RecursoBodega : ubicación
    RecursoBodega --> Categoria
    RecursoBodega "1" <-- "0..1" Lote
    RecursoBodega "1" *-- "0..*" MovimientoBodega
```

**Figura 19.** Las categorías siguen la Definición del proyecto: herramientas, semillas, estacas, esquejes, plántulas y abonos. La finalidad del espacio distingue bodega, secado y conservación (MSP, pp. 24–25). `existencias()` es la suma de entradas menos salidas confirmadas en la misma unidad (RV2-15). La etiqueta toma sus datos medicinales de la ficha institucional del lote (RV2-14).

<a name="resumen-piv-fig20"></a>
```mermaid
classDiagram
    direction LR
    class EspacioBodega {
        <<entity>>
        -Long id
        -Long huertoId
        -String codigo
        -String nombre
        -FinalidadEspacio finalidad
        -String ubicacion
        -CondicionesDeclaradas condicionesDeclaradas
    }
    class EspacioBodegaCategoria {
        <<entity>>
        -Long espacioId
        -String categoria
    }
    class RecursoBodega {
        <<entity>>
        -Long id
        -Long huertoId
        -Long espacioId
        -String nombre
        -Categoria categoria
        -String unidad
        -Instant registradoEn
    }
    class Lote {
        <<entity>>
        -Long id
        -Long huertoId
        -Long recursoId
        -String referencia
        -Long empaquetadoVersionId
        -Long cosechaVersionId
        -Long fichaVersionId
        -BigDecimal pesoInicial
        -LocalDate empaquetadoFecha
        -LocalDate caducidadFecha
    }
    class MovimientoBodega {
        <<entity>>
        -Long id
        -Long recursoId
        -TipoMovimiento tipo
        -BigDecimal cantidad
        -String unidad
        -UUID claveEnvio
        -String huellaEnvio
        -Long autorId
        -Instant confirmadoEn
    }
    class Huerto {
        <<M3>>
    }
    class DetalleEtapa {
        <<M7>>
    }
    class FichaCatalogoVersion {
        <<M5>>
    }
    class Usuario {
        <<M1>>
    }
    class Categoria {
        <<enumeration>>
        HERRAMIENTA
        IMPLEMENTO
        SEMILLA
        ESTACA
        ESQUEJE
        PLANTULA
        ABONO
        LOTE_EMPACADO
    }
    EspacioBodega "0..*" --> "1" Huerto : huertoId
    EspacioBodegaCategoria "0..*" --> "1" EspacioBodega : espacioId
    RecursoBodega "0..1" --> "1" Huerto : huertoId
    RecursoBodega "0..*" --> "0..1" EspacioBodega : espacioId
    Lote "0..1" --> "1" RecursoBodega : recursoId
    Lote "0..*" --> "1" DetalleEtapa : empaquetadoVersionId
    Lote "0..*" --> "1" DetalleEtapa : cosechaVersionId
    Lote "0..*" --> "1" FichaCatalogoVersion : fichaVersionId
    MovimientoBodega "0..*" --> "1" RecursoBodega : recursoId
    MovimientoBodega "0..*" --> "1" Usuario : autorId
```

**Figura 20.** Entidades persistentes de M9 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `EspacioBodegaRepositorio`, `EspacioBodegaCategoriaRepositorio`, `RecursoBodegaRepositorio`, `LoteRepositorio`, `MovimientoBodegaRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

`ServicioBodega` valida ámbito, cantidad y unidad. Al confirmar una salida, el servicio bloquea el recurso, comprueba el saldo derivado de sus movimientos y guarda la operación una sola vez. El lote conserva el origen de cosecha y empaquetado y la versión institucional que respalda su etiqueta.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Registrar lote y espacio, asignar ubicación y recuperar la etiqueta con procedencia. | `RF-055`, `RF-059`, `RF-062`, `RF-103` | `HU-033`, `HU-062`, `HU-063`, `HU-081` |
| Consultar existencias, registrar movimientos y rechazar salidas excesivas o duplicadas. | `RF-063`, `RF-064`, `RF-104`, `RF-147` | `HU-061` |

#### 2.8 Juego, respaldos y puntuación

<a name="resumen-piv-fig21"></a>
```mermaid
classDiagram
    direction TB
    class JuegoController {
        +GET /api/publico/campanas/vigente
        +POST /api/misiones/:id/inicio
        +POST /api/misiones/:id/respuesta
        +POST /api/hitos/:id/respaldos/:rid/confirmacion
        +POST /api/hitos/:id/contribuciones
        +GET /api/huertos/:id/tablero
        +GET /api/yo/progreso
        +GET /api/publico/ranking
    }
    class ServicioMisiones {
        +iniciar(Long usuarioId, Long misionId) ProgresoMision
        +responder(Long usuarioId, Long misionId, Respuesta r) Retroalimentacion
    }
    class ServicioPuntaje {
        -ConsultaRespaldos ciclo
        -ServicioRevisionInstitucional institucional
        -ServicioVisibilidadPublica visibilidad
        +confirmarRespaldo(Long liderId, Long respaldoVersionId) ConfirmacionRespaldo
        +recalcular(Long hitoId, CausaAjuste causa) List~AjustePuntaje~
        +tableroPrivado(Long huertoId, Long campanaId) Tablero
        +ranking(Long campanaId) List~FilaRanking~
    }
    class ServicioProgreso {
        +acreditar(Long liderId, Long contribucionId) void
        +nivel(Long usuarioId) Nivel
        +reevaluarTalento(Long usuarioId) void
    }
    class ServicioRetos {
        +insigniaDocumentacionLunar(Long comunidadId) RetoVista
    }
    class ConsultaPuntaje {
        <<interface>>
        +rankingPublico(Long campanaId) List~FilaRanking~
    }
    class Campana {
        -Instant inicio
        -Instant fin
        -String reglaVersion
    }
    class MisionCampana {
        -String codigo
        -int puntosHuerto
        -int puntosPersonales
    }
    class HitoHuerto {
        -Long huertoId
    }
    class Respaldo
    class RespaldoVersion {
        -int numero
        -String huellaDeterminante
        +satisfaceCriterios() boolean
    }
    class ConfirmacionRespaldo {
        -Long confirmadaPor
        -Instant confirmadaEn
    }
    class AjustePuntaje {
        -AmbitoPuntaje ambito
        -int puntosAntes
        -int puntosDespues
        -String causaPublica
    }
    class Contribucion {
        -Long integranteId
        +estado() EstadoContribucion
    }
    class TalentoReconocimiento {
        -String codigoTalento
        +vigente() boolean
    }
    class Nivel {
        <<enumeration>>
        APRENDIZ
        OFICIAL
        MAESTRO
    }
    JuegoController --> ServicioMisiones
    JuegoController --> ServicioPuntaje
    JuegoController --> ServicioProgreso
    ServicioPuntaje ..|> ConsultaPuntaje
    Campana "1" *-- "1..*" MisionCampana
    MisionCampana "1" <-- "0..*" HitoHuerto
    HitoHuerto "1" *-- "1..*" Respaldo
    Respaldo "1" *-- "1..*" RespaldoVersion
    RespaldoVersion "1" --> "0..1" ConfirmacionRespaldo
    HitoHuerto "1" --> "0..*" AjustePuntaje
    HitoHuerto "1" <-- "0..*" Contribucion
    ServicioProgreso ..> Nivel
    ServicioProgreso ..> TalentoReconocimiento
```

**Figura 21.** El juego sigue la Definición del proyecto: misiones, puntos, insignias, talentos certificados, niveles (aprendiz, oficial, maestro) y ranking. `ServicioPuntaje` aplica RV2-17. El tablero privado cuenta los respaldos confirmados por el líder. El ranking público exige verificación del MSP y huerto publicado. Cada hito aporta una sola recompensa por campaña, y un respaldo alternativo verificado la conserva. La insignia de V1 mantiene su propia regla en `ServicioRetos` (RV2-19).

<a name="resumen-piv-fig22"></a>
```mermaid
classDiagram
    direction LR
    class Campana {
        <<entity>>
        -Long id
        -String codigo
        -String nombre
        -String reglaVersion
        -Instant inicio
        -Instant fin
    }
    class MisionCampana {
        <<entity>>
        -Long id
        -Long campanaId
        -String codigo
        -String nombre
        -Long leccionVersionId
        -JsonNode criterios
        -Integer puntosHuerto
        -Integer puntosPersonales
    }
    class HitoHuerto {
        <<entity>>
        -Long id
        -Long huertoId
        -Long misionCampanaId
        -Instant creadoEn
    }
    class Respaldo {
        <<entity>>
        -Long id
        -Long hitoId
        -Long creadoPor
        -Instant creadoEn
    }
    class RespaldoVersion {
        <<entity>>
        -Long id
        -Long hitoId
        -Long respaldoId
        -Integer numero
        -Long hechoCompletitudId
        -String huellaDeterminante
        -String condicionCalculada
        -Instant creadaEn
    }
    class ReferenciaEvidencia {
        <<entity>>
        -Long id
        -Long respaldoVersionId
        -Integer posicion
        -Long actividadVersionId
        -Long fotoId
        -Long clipId
        -Long resultadoItemId
        -String finalidad
    }
    class ConfirmacionRespaldo {
        <<entity>>
        -Long id
        -Long respaldoVersionId
        -Long confirmadaPor
        -Instant confirmadaEn
    }
    class ProgresoMision {
        <<entity>>
        -Long id
        -Long usuarioId
        -Long misionCampanaId
        -Long huertoId
        -Instant iniciadaEn
        -Instant actividadEducativaCompletadaEn
    }
    class Contribucion {
        <<entity>>
        -Long id
        -Long progresoMisionId
        -Long hitoId
        -Long integranteId
        -Instant solicitadaEn
    }
    class DecisionContribucion {
        <<entity>>
        -Long id
        -Long contribucionId
        -Long respaldoVersionId
        -String estadoResultante
        -Long actorId
        -String motivo
        -Instant decididaEn
    }
    class TalentoReconocimiento {
        <<entity>>
        -Long id
        -Long usuarioId
        -Long campanaId
        -String codigoTalento
        -Long decisionContribucionId
        -Instant reconocidoEn
        -Instant retiradoEn
    }
    class AjustePuntaje {
        <<entity>>
        -Long id
        -Long hitoId
        -Long usuarioId
        -AmbitoPuntaje ambito
        -Integer puntosAntes
        -Integer puntosDespues
        -Long respaldoVersionId
        -Long decisionHitoId
        -String causaPublica
        -String motivoPrivado
        -Long actorId
        -UUID operacionId
        -Instant registradoEn
    }
    class LeccionVersion {
        <<M5>>
    }
    class Huerto {
        <<M3>>
    }
    class Usuario {
        <<M1>>
    }
    class ActividadVersion {
        <<M7>>
    }
    class Foto {
        <<M7>>
    }
    class Clip {
        <<M7>>
    }
    class ResultadoItem {
        <<M7>>
    }
    class Integrante {
        <<M2>>
    }
    class DecisionHito {
        <<M4>>
    }
    MisionCampana "0..*" --> "1" Campana : campanaId
    MisionCampana "0..*" --> "1" LeccionVersion : leccionVersionId
    HitoHuerto "0..*" --> "1" Huerto : huertoId
    HitoHuerto "0..*" --> "1" MisionCampana : misionCampanaId
    Respaldo "0..*" --> "1" HitoHuerto : hitoId
    Respaldo "0..*" --> "1" Usuario : creadoPor
    RespaldoVersion "0..*" --> "1" Respaldo : respaldoId
    RespaldoVersion "0..*" --> "1" ActividadVersion : hechoCompletitudId
    ReferenciaEvidencia "0..*" --> "1" RespaldoVersion : respaldoVersionId
    ReferenciaEvidencia "0..*" --> "1" ActividadVersion : actividadVersionId
    ReferenciaEvidencia "0..*" --> "0..1" Foto : fotoId
    ReferenciaEvidencia "0..*" --> "0..1" Clip : clipId
    ReferenciaEvidencia "0..*" --> "0..1" ResultadoItem : resultadoItemId
    ConfirmacionRespaldo "0..1" --> "1" RespaldoVersion : respaldoVersionId
    ConfirmacionRespaldo "0..*" --> "1" Usuario : confirmadaPor
    ProgresoMision "0..*" --> "1" Usuario : usuarioId
    ProgresoMision "0..*" --> "1" MisionCampana : misionCampanaId
    ProgresoMision "0..*" --> "1" Huerto : huertoId
    Contribucion "0..*" --> "1" ProgresoMision : progresoMisionId
    Contribucion "0..*" --> "1" HitoHuerto : hitoId
    Contribucion "0..*" --> "1" Integrante : integranteId
    DecisionContribucion "0..*" --> "1" Contribucion : contribucionId
    DecisionContribucion "0..*" --> "0..1" RespaldoVersion : respaldoVersionId
    DecisionContribucion "0..*" --> "1" Usuario : actorId
    TalentoReconocimiento "0..*" --> "1" Usuario : usuarioId
    TalentoReconocimiento "0..*" --> "1" Campana : campanaId
    TalentoReconocimiento "0..*" --> "1" DecisionContribucion : decisionContribucionId
    AjustePuntaje "0..*" --> "1" HitoHuerto : hitoId
    AjustePuntaje "0..*" --> "0..1" Usuario : usuarioId
    AjustePuntaje "0..*" --> "0..1" RespaldoVersion : respaldoVersionId
    AjustePuntaje "0..*" --> "0..1" DecisionHito : decisionHitoId
    AjustePuntaje "0..*" --> "1" Usuario : actorId
```

**Figura 22.** Entidades persistentes de M10 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `CampanaRepositorio`, `MisionCampanaRepositorio`, `HitoHuertoRepositorio`, `RespaldoRepositorio`, `RespaldoVersionRepositorio`, `ReferenciaEvidenciaRepositorio`, `ConfirmacionRespaldoRepositorio`, `ProgresoMisionRepositorio`, `ContribucionRepositorio`, `DecisionContribucionRepositorio`, `TalentoReconocimientoRepositorio`, `AjustePuntajeRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

El hito agrupa respaldos por huerto, misión y campaña. `ServicioPuntaje` calcula una recompensa por hito a partir de esos respaldos. El tablero privado toma confirmaciones vigentes del líder. El ranking público exige una verificación vigente del MSP y un huerto publicado. La acreditación personal requiere una contribución confirmada para esa persona. El caso de uso que corrige una evidencia coordina el cambio con juego mediante su operación pública. La insignia heredada conserva su evaluación propia en `ServicioRetos`.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Mantener la insignia heredada y ofrecer misión, avance, nivel y talento. | `RF-066`, `RF-069`, `RF-071`, `RF-072`, `RF-075`, `RF-110` | `HU-018`, `HU-034`, `HU-037`, `HU-069` |
| Calcular puntaje reportado y ranking por huerto y comunidad. | `RF-070`, `RF-073`, `RF-112`, `RF-113` | `HU-035`, `HU-036`, `HU-052`, `HU-068`, `HU-087` |
| Acreditar contribución personal y rectificar puntos ante cambios. | `RF-074`, `RF-114`, `RF-123`, `RF-145`, `RF-149`, `RF-154`, `RF-159` | `HU-053`, `HU-054`, `HU-066`, `HU-086`, `HU-088` |

#### 2.9 Foro, versiones y moderación

<a name="resumen-piv-fig23"></a>
```mermaid
classDiagram
    direction TB
    class ForoController {
        +GET /api/publico/foro
        +POST /api/foro/temas
        +POST /api/foro/temas/:id/respuestas
        +PUT /api/foro/aportes/:id
        +GET /api/foro/pendientes
        +POST /api/foro/aportes/:id/decision
        +POST /api/foro/aportes/:id/retiro
    }
    class ServicioForo {
        -AporteRepositorio aportes
        -AutorizacionAmbito acceso
        -ServicioCuentas cuentas
        +proponer(Long autorId, NuevoAporte d) Aporte
        +editar(Long autorId, Long aporteId, EdicionAporte d) AporteVersion
        +decidir(Long liderId, Long versionId, DecisionSolicitada d) DecisionForo
        +retirar(Long moderadorId, Long aporteId, RetiroForo r) DecisionForo
    }
    class ConsultaForo {
        <<interface>>
        +publicados(Pagina p) List~AportePublico~
    }
    class Aporte {
        -Long comunidadId
        -Long autorId
        -Long temaId
        -Long versionPublicadaId
        -Instant retiradoEn
        +esRespuesta() boolean
    }
    class AporteVersion {
        -int numero
        -String titulo
        -String contenido
        -Long documentoReglasId
        +estado() EstadoAporte
    }
    class DecisionForo {
        -TipoDecisionForo tipo
        -String reglaAplicada
        -String motivo
        -Instant decididaEn
    }
    ForoController --> ServicioForo
    ServicioForo ..|> ConsultaForo
    Aporte "0..1" <-- "0..*" Aporte : respuesta de
    Aporte "1" *-- "1..*" AporteVersion
    AporteVersion "1" <-- "0..*" DecisionForo
```

**Figura 23.** Antes de proponer un aporte, `ServicioForo` comprueba que la persona pertenece a la comunidad y que aceptó las reglas vigentes del foro (MSG-45). El líder de la comunidad autora aprueba o rechaza. El moderador retira lo ya publicado, junto con sus respuestas dependientes. Una indicación medicinal sin fuente institucional se rechaza o retira con motivo (RF-139, RF-158).

<a name="resumen-piv-fig24"></a>
```mermaid
classDiagram
    direction LR
    class Aporte {
        <<entity>>
        -Long id
        -Long comunidadId
        -Long autorId
        -Long temaId
        -Long versionPublicadaId
        -Instant creadoEn
        -Instant retiradoEn
    }
    class AporteVersion {
        <<entity>>
        -Long id
        -Long aporteId
        -Integer numero
        -String titulo
        -String contenido
        -Long documentoReglasId
        -Long enviadaPor
        -Instant enviadaEn
    }
    class DecisionForo {
        <<entity>>
        -Long id
        -Long aporteVersionId
        -TipoDecisionForo tipo
        -Long actorId
        -Long asignacionId
        -String reglaAplicada
        -String motivo
        -Instant decididaEn
    }
    class Comunidad {
        <<M2>>
    }
    class Usuario {
        <<M1>>
    }
    class DocumentoVersion {
        <<M1>>
    }
    class Asignacion {
        <<M1>>
    }
    Aporte "0..*" --> "1" Comunidad : comunidadId
    Aporte "0..*" --> "1" Usuario : autorId
    Aporte "0..*" --> "0..1" Aporte : temaId
    Aporte "0..*" --> "0..1" AporteVersion : versionPublicadaId
    AporteVersion "0..*" --> "1" Aporte : aporteId
    AporteVersion "0..*" --> "1" DocumentoVersion : documentoReglasId
    AporteVersion "0..*" --> "1" Usuario : enviadaPor
    DecisionForo "0..*" --> "1" AporteVersion : aporteVersionId
    DecisionForo "0..*" --> "1" Usuario : actorId
    DecisionForo "0..*" --> "1" Asignacion : asignacionId
```

**Figura 24.** Entidades persistentes de M11 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `AporteRepositorio`, `AporteVersionRepositorio`, `DecisionForoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](Arquitectura_y_diseno_techmOS.md#3-inventario-y-diccionario-físico).

`ServicioForo` verifica pertenencia y aceptación de reglas mediante acceso. El líder revisa la versión pendiente en la comunidad autora. El moderador puede retirar la publicación conforme a su ámbito. La edición conserva su historial y la versión pública que sigue autorizada. El retiro de un tema se hace efectivo también al consultar sus respuestas dependientes.

| Responsabilidad de la vista | Requisitos | Historias |
| --- | --- | --- |
| Proponer temas y respuestas y consultar la versión pública. | `RF-076` a `RF-078`, `RF-081` | `HU-038`, `HU-070`, `HU-071` |
| Aprobar, rechazar y consultar la revisión de un aporte propio. | `RF-079`, `RF-115`, `RF-139`, `RF-152` | `HU-039`, `HU-072`, `HU-073` |
| Editar y retirar una publicación y sus respuestas dependientes. | `RF-080`, `RF-082`, `RF-158` | `HU-074`, `HU-075` |

#### 2.10 Plataforma y continuidad

<a name="resumen-piv-fig25"></a>
```mermaid
classDiagram
    direction LR
    class RelojConfig {
        <<configuration>>
        +ZoneId ZONA_ECUADOR
        +reloj() Clock
    }
    class Mensaje {
        <<enumeration>>
        MSG_01 ... MSG_55
        +codigo() String
        +estadoHttp() HttpStatus
        +plantilla() String
        +texto(Object... argumentos) String
    }
    class ErrorNegocio {
        -Mensaje mensaje
        -String campo
        +de(Mensaje m, Object... args)$ ErrorNegocio
        +campoObligatorio(String nombreVisible, String clave)$ ErrorNegocio
        +enCampo(Mensaje m, String clave, Object... args)$ ErrorNegocio
    }
    class SolicitudInvalida {
        +SolicitudInvalida(String detalle)
    }
    class RespuestaError {
        <<record>>
        +String codigo
        +String mensaje
        +String campo
        +de(Mensaje m)$ RespuestaError
    }
    class ManejadorErrores {
        <<RestControllerAdvice>>
        +negocio(ErrorNegocio e) ResponseEntity~RespuestaError~
        +tamanoExcedido(MaxUploadSizeExceededException e) ResponseEntity~RespuestaError~
        +solicitudInvalida(Exception e) ResponseEntity~RespuestaError~
        +noEncontrado(NoResourceFoundException e) ResponseEntity~RespuestaError~
        +inesperado(Exception e) ResponseEntity~RespuestaError~
    }
    class SpaConfig {
        <<configuration>>
        +addResourceHandlers(ResourceHandlerRegistry r) void
    }
    class RestauracionE2eController {
        <<perfil e2e>>
        +POST /api/publico/e2e/restaurar
    }
    class MigracionesFlyway {
        <<recurso>>
        V1 a V4 existentes
        V5 a V11 de la V2
    }
    RuntimeException <|-- ErrorNegocio
    RuntimeException <|-- SolicitudInvalida
    ErrorNegocio --> Mensaje
    ManejadorErrores ..> ErrorNegocio : traduce
    ManejadorErrores ..> SolicitudInvalida : traduce
    ManejadorErrores ..> RespuestaError : responde
    RespuestaError ..> Mensaje
```

**Figura 25.** Paquete `comun`, compartido por todos los módulos. Los servicios lanzan `ErrorNegocio` con un `Mensaje` (MSG-01 a MSG-55) y `ManejadorErrores` lo convierte en `RespuestaError` con el estado HTTP del mensaje; ninguna excepción técnica llega a la interfaz. Todo servicio recibe el `Clock` de `RelojConfig`, y las pruebas lo sustituyen con `RELOJ_FIJO`. `SpaConfig` sirve la interfaz web desde el mismo origen que la API. `RestauracionE2eController` solo existe con el perfil `e2e`.

### 3. Colaboración entre módulos

<a name="resumen-piv-fig26"></a>
```mermaid
flowchart TB
    m6["M6 Consulta pública"]
    m1["M1 Identidad y acceso"]
    m2["M2 Comunidades"]
    m11["M11 Foro"]
    m3["M3 Huerto, ficha y cultivos"]
    m4["M4 Revisión institucional"]
    m5["M5 Catálogo y Aprender"]
    m7["M7 Ciclo y evidencias"]
    m8["M8 Agenda y avisos"]
    m9["M9 Bodega"]
    m10["M10 Juego y ranking"]
    m2 -->|"cuentas y permisos"| m1
    m2 -->|"crea el primer huerto"| m3
    m11 -->|"aceptación de reglas"| m1
    m11 -->|"pertenencia"| m2
    m3 -->|"autoriza al líder"| m1
    m3 -->|"envía expediente y lee validación"| m4
    m3 -->|"planta del catálogo"| m5
    m4 -->|"permiso del MSP"| m1
    m7 -->|"cultivo y huerto del hecho"| m3
    m7 -->|"lote al empaquetar"| m9
    m9 -->|"ficha vigente del lote"| m5
    m8 -->|"huerto de la labor"| m3
    m10 -->|"respaldos y checklist"| m7
    m10 -->|"verificación vigente"| m4
    m10 -->|"huerto publicado"| m3
    m4 ==>|"evento DecisionHitoRegistrada"| m10
    m6 -.->|"visibilidad"| m3
    m6 -.->|"catálogo"| m5
    m6 -.->|"fotos públicas"| m7
    m6 -.->|"ranking"| m10
    m6 -.->|"aportes publicados"| m11
```

**Figura 26.** Mapa de comunicación entre módulos. La flecha continua es una llamada a un servicio público del otro módulo, la discontinua es una lectura por una interfaz de consulta (`Consulta*`) y la gruesa es un evento de dominio: M4 publica la decisión y M10 la escucha sin que M4 dependa de M10. Todos los módulos usan `M12 Plataforma` (reloj, errores y mensajes), y los servicios protegidos usan `AutorizacionAmbito` de M1; esas flechas no se dibujan. No hay ciclos. Las clases que hacen cada llamada están en el [detalle, Parte IV, sección 1](Arquitectura_y_diseno_techmOS.md#1-vista-de-módulos).

<a name="resumen-piv-fig27"></a>
```mermaid
classDiagram
    direction LR
    namespace M1_acceso {
        class AutorizacionAmbito
        class ServicioCuentas
        class ConsultaPertenencia {
            <<interface>>
        }
    }
    namespace M2_comunidades {
        class ServicioComunidades
    }
    namespace M3_huertos_cultivos {
        class ServicioFichaHuerto
        class ServicioCultivos
        class ServicioVisibilidadPublica
    }
    namespace M4_institucional {
        class ServicioRevisionInstitucional
        class DecisionHitoRegistrada {
            <<evento>>
            +Long hitoId
            +Long expedienteId
            +String resultado
            +Instant decididaEn
        }
    }
    namespace M5_plantas_aprender {
        class ServicioCatalogo
        class ConsultaCatalogo {
            <<interface>>
        }
    }
    namespace M6_consulta {
        class ServicioConsultaPublica
    }
    namespace M7_actividades {
        class ServicioActividades
        class ServicioEvidencias
        class ConsultaRespaldos {
            <<interface>>
        }
        class ConsultaEvidencias {
            <<interface>>
            +fotosPublicas(Long huertoId) List~FotoPublica~
        }
    }
    namespace M8_agenda {
        class ServicioAgenda
        class ServicioAvisos
        class ConsultaAgenda {
            <<interface>>
        }
    }
    namespace M9_bodega {
        class ServicioBodega
    }
    namespace M10_juego {
        class ServicioPuntaje
        class ConsultaPuntaje {
            <<interface>>
        }
    }
    namespace M11_foro {
        class ServicioForo
        class ConsultaForo {
            <<interface>>
        }
    }

    AutorizacionAmbito ..> ConsultaPertenencia : pertenencia vigente
    ServicioComunidades ..|> ConsultaPertenencia
    ServicioComunidades --> ServicioFichaHuerto : crea el primer huerto
    ServicioFichaHuerto --> ServicioRevisionInstitucional : envía y lee la validación
    ServicioFichaHuerto --> ServicioVisibilidadPublica : abre o cierra la publicación
    ServicioCultivos ..> ConsultaCatalogo : planta del cultivo
    ServicioCatalogo ..|> ConsultaCatalogo
    ServicioActividades --> ServicioCultivos : cultivo y huerto del hecho
    ServicioActividades ..|> ConsultaRespaldos
    ServicioEvidencias ..|> ConsultaEvidencias
    ServicioActividades --> ServicioBodega : registra el lote al empaquetar
    ServicioBodega ..> ConsultaCatalogo : ficha vigente del lote
    ServicioAgenda --> ServicioFichaHuerto : huerto de la labor
    ServicioAgenda ..|> ConsultaAgenda
    ServicioAvisos ..> ConsultaAgenda : solo lectura
    ServicioPuntaje ..> ConsultaRespaldos : respaldos y checklist
    ServicioPuntaje --> ServicioRevisionInstitucional : verificación vigente
    ServicioPuntaje --> ServicioVisibilidadPublica : huerto publicado
    ServicioPuntaje ..|> ConsultaPuntaje
    ServicioRevisionInstitucional ..> DecisionHitoRegistrada : publica
    ServicioPuntaje ..> DecisionHitoRegistrada : escucha y recalcula
    ServicioForo --> ServicioCuentas : aceptación de reglas
    ServicioForo ..|> ConsultaForo
    ServicioConsultaPublica ..> ServicioVisibilidadPublica : condición común
    ServicioConsultaPublica ..> ConsultaCatalogo
    ServicioConsultaPublica ..> ConsultaEvidencias
    ServicioConsultaPublica ..> ConsultaPuntaje
    ServicioConsultaPublica ..> ConsultaForo
```

**Figura 27.** Comunicación entre módulos a nivel de clases. Cada caja agrupa las clases de un módulo. `-->` es una llamada a un servicio público, `..|>` indica que el servicio implementa la interfaz de consulta, y `..>` indica que la usa o que publica o escucha un evento. Las relaciones siguen las dependencias de la Figura 1, sin ciclos. El orden de las llamadas en casos concretos está en las secuencias de la sección 5.

| Caso de uso | Orden de colaboración | Estado que se protege |
| --- | --- | --- |
| Revisar y publicar un huerto | Gestión recibe el envío. Revisión institucional conserva la decisión. Gestión verifica la decisión vigente y confirma la publicación. Consulta pública lee el resultado. | El líder conserva el acceso privado. Una revisión superada se rechaza y la publicación solo puede apuntar a la revisión validada vigente. |
| Corregir una evidencia que sustenta un premio | Actividades guarda la revisión. El caso de uso comunica la referencia a juego y juego recalcula el efecto de los respaldos afectados. | Se conserva el historial y se mantiene el puntaje cuando otra evidencia vigente satisface la misma regla. |
| Registrar el empaquetado | Actividades y bodega colaboran mediante sus operaciones públicas. El caso de uso enlaza el hecho con el lote. | Se conserva la procedencia y la existencia se calcula desde los movimientos. |
| Mostrar un aviso | Agenda entrega planes vigentes al servicio de avisos y este aplica fecha, zona y ámbito. | La planificación permanece separada del registro de la labor realizada. |

La colaboración se coordina desde los casos de uso. Cada módulo conserva sus repositorios y sus reglas. Esta distribución permite que revisión institucional, ciclo, bodega, juego y foro cambien con impacto localizado. Las pruebas deben comprobar que la API y las lecturas públicas observan el estado posterior a la misma transacción cuando una regla afecta varios módulos.

### 4. Comprobaciones que guían el diseño detallado

| Aspecto | Caso que debe cubrir el diseño de clases |
| --- | --- |
| Separación de responsabilidades | Al modificar una regla lunar, las clases de autorización, evidencias y HTTP conservan sus contratos de uso. |
| Sustitución | El calendario controlado y la fuente real permiten ejecutar la misma operación de evaluación. Ambos conservan el comportamiento previsto para una fase ausente. |
| Límites | Los módulos llaman operaciones públicas de sus vecinos. La revisión de dependencias comprueba ausencia de ciclos nuevos y cálculo lunar reutilizado según `RC-I2-17`. |
| Multiplicidades | Revisión con una foto y clip opcional, varios controles históricos, expediente ligado a una revisión exacta y respaldos alternativos de un mismo hito. |
| Cobertura del producto | Los diagramas resumen las capacidades principales. La cobertura por módulo está en la sección 5, y la [matriz funcional](Arquitectura_y_diseno_techmOS.md#4-trazabilidad-funcional) mantiene la traza individual de los criterios. |

### 5. Cobertura de los requisitos de la ERS 2.2

Para medir la cobertura, cada uno de los 160 RF de la ERS se asignó a un módulo y a una clase responsable. Las historias de usuario se alcanzan a través de esos RF (Anexo A). La medida es documental: indica qué parte del alcance tiene una solución diseñada. La implementación se comprobará con los casos P-V2 sobre el candidato.

| Módulo | RF asignados | Con clase y operación | Cobertura del diseño | HU funcionales |
| --- | ---: | ---: | ---: | ---: |
| M1 · Identidad y acceso | 8 | 8 | 100 % | 6 |
| M2 · Comunidades y pertenencia | 7 | 7 | 100 % | 7 |
| M3 · Huerto, ficha y cultivos | 16 | 16 | 100 % | 12 |
| M4 · Revisión institucional | 9 | 9 | 100 % | 9 |
| M5 · Catálogo y Aprender | 12 | 12 | 100 % | 7 |
| M6 · Consulta pública | 12 | 12 | 100 % | 5 |
| M7 · Ciclo, evidencias y calendario | 42 | 42 | 100 % | 24 |
| M8 · Agenda y avisos | 2 | 2 | 100 % | 2 |
| M9 · Bodega y lotes | 12 | 12 | 100 % | 6 |
| M10 · Juego, progreso y ranking | 28 | 28 | 100 % | 19 |
| M11 · Foro y moderación | 11 | 11 | 100 % | 8 |
| M12 · Plataforma y continuidad | 1 | 1 | 100 % | 1 |
| **Total** | **160** | **160** | **100 %** | **89 de 89** |

**Resultado.** El diseño cubre el **100 %** de los requisitos funcionales: 160 de 160 RF y 89 de 89 historias funcionales. Las reglas de dominio que fijan ese comportamiento están en la [línea base, sección 5](#5-reglas-de-dominio-del-diseño); las que el piloto podría afinar quedan en datos versionados o en reglas intercambiables.

Las 21 historias de calidad y los 23 RC del Anexo B se resuelven con los mecanismos de la [arquitectura detallada, sección 7](Arquitectura_y_diseno_techmOS.md#7-calidad-y-estrategia-de-verificación). Su reflejo en las clases está en el [detalle, Parte IV, sección 7.2](Arquitectura_y_diseno_techmOS.md#72-historias-de-calidad-y-requisitos-de-calidad).

#### 5.1 Requisitos e historias por módulo

| Módulo | Requisitos funcionales | Historias de usuario |
| --- | --- | --- |
| M1 · Identidad y acceso | RF-029, RF-030, RF-031, RF-032, RF-087, RF-088, RF-089, RF-125 | HU-001, HU-002, HU-016, HU-021, HU-026, HU-041, HU-Q-08 |
| M2 · Comunidades y pertenencia | RF-013, RF-014, RF-018, RF-019, RF-020, RF-035, RF-122 | HU-023, HU-024, HU-043, HU-044, HU-045, HU-046, HU-083 |
| M3 · Huerto, ficha y cultivos | RF-004, RF-011, RF-012, RF-015, RF-016, RF-017, RF-025, RF-026, RF-027, RF-086, RF-090, RF-093, RF-132, RF-135, RF-141, RF-142 | HU-003, HU-004, HU-005, HU-008, HU-009, HU-012, HU-025, HU-036, HU-041, HU-047, HU-050, HU-051 |
| M4 · Revisión institucional | RF-033, RF-034, RF-036, RF-091, RF-092, RF-094, RF-095, RF-146, RF-150 | HU-022, HU-026, HU-048, HU-049, HU-051, HU-052, HU-053, HU-054, HU-089 |
| M5 · Catálogo y Aprender | RF-021, RF-022, RF-023, RF-024, RF-105, RF-106, RF-107, RF-108, RF-109, RF-118, RF-129, RF-130 | HU-006, HU-007, HU-011, HU-027, HU-028, HU-084, HU-085, HU-Q-17 |
| M6 · Consulta pública | RF-001, RF-002, RF-003, RF-005, RF-006, RF-007, RF-008, RF-009, RF-010, RF-116, RF-131, RF-151 | HU-010, HU-011, HU-012, HU-013, HU-055, HU-Q-08, HU-Q-20 |
| M7 · Ciclo, evidencias y calendario | RF-028, RF-037, RF-038, RF-039, RF-040, RF-041, RF-042, RF-043, RF-044, RF-045, RF-046, RF-047, RF-048, RF-049, RF-050, RF-051, RF-052, RF-053, RF-054, RF-056, RF-057, RF-058, RF-084, RF-085, RF-096, RF-097, RF-098, RF-099, RF-100, RF-101, RF-102, RF-117, RF-119, RF-120, RF-121, RF-127, RF-133, RF-134, RF-140, RF-156, RF-157, RF-160 | HU-012, HU-014, HU-015, HU-016, HU-017, HU-019, HU-020, HU-029, HU-030, HU-031, HU-032, HU-035, HU-042, HU-055, HU-056, HU-057, HU-066, HU-076, HU-077, HU-078, HU-079, HU-080, HU-081, HU-082 |
| M8 · Agenda y avisos | RF-083, RF-144 | HU-058, HU-059 |
| M9 · Bodega y lotes | RF-055, RF-059, RF-060, RF-061, RF-062, RF-063, RF-064, RF-065, RF-103, RF-104, RF-124, RF-147 | HU-033, HU-060, HU-061, HU-062, HU-063, HU-081 |
| M10 · Juego, progreso y ranking | RF-066, RF-067, RF-068, RF-069, RF-070, RF-071, RF-072, RF-073, RF-074, RF-075, RF-110, RF-111, RF-112, RF-113, RF-114, RF-123, RF-128, RF-136, RF-137, RF-138, RF-143, RF-145, RF-148, RF-149, RF-153, RF-154, RF-155, RF-159 | HU-018, HU-028, HU-031, HU-034, HU-035, HU-036, HU-037, HU-052, HU-053, HU-054, HU-064, HU-065, HU-066, HU-067, HU-068, HU-069, HU-086, HU-087, HU-088 |
| M11 · Foro y moderación | RF-076, RF-077, RF-078, RF-079, RF-080, RF-081, RF-082, RF-115, RF-139, RF-152, RF-158 | HU-038, HU-039, HU-070, HU-071, HU-072, HU-073, HU-074, HU-075 |
| M12 · Plataforma y continuidad | RF-126 | HU-040, HU-Q-16 |

La matriz completa, con el título de cada RF, su clase responsable y sus historias, está en el [detalle, Parte IV, sección 7.3](Arquitectura_y_diseno_techmOS.md#73-matriz-completa-de-requisitos-funcionales).

## Actualización de integración V2

Para el candidato corregido se aplica el [anexo de actualización de diseño y requisitos](v2/Correcciones_V2_techmOS.md).
