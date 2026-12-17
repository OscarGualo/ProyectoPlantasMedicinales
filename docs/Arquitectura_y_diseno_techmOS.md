# Diseño de la V2 · Documento detallado

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · Ingeniería de Software · ISWD652 Calidad de Software · Período 2026B\
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza\
**Versión 2 · 10 de diciembre de 2026**

## Índice

### Contenido

- [Parte I · Línea base, alcance y trazabilidad del diseño de la V2](#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2)
  - [1. Línea base](#1-línea-base)
    - [1.1 Fuentes y alcance de cada fuente](#11-fuentes-y-alcance-de-cada-fuente)
    - [1.2 Identificadores y control de cambios](#12-identificadores-y-control-de-cambios)
    - [1.3 Estados de la evidencia](#13-estados-de-la-evidencia)
    - [1.4 Calidad ISO/IEC 25010:2023 y prioridad de las características](#14-calidad-isoiec-250102023-y-prioridad-de-las-características)
  - [2. Inventario técnico y continuidad](#2-inventario-técnico-y-continuidad)
    - [2.1 Piezas ejecutables y herramientas](#21-piezas-ejecutables-y-herramientas)
    - [2.2 Módulos de V1 y punto de extensión](#22-módulos-de-v1-y-punto-de-extensión)
    - [2.3 Información y relaciones que deben sobrevivir a una actualización](#23-información-y-relaciones-que-deben-sobrevivir-a-una-actualización)
  - [3. Alcance de la V2](#3-alcance-de-la-v2)
    - [3.1 Identidad, revisión y alcance territorial](#31-identidad-revisión-y-alcance-territorial)
    - [3.2 Evidencia, actividad y planificación](#32-evidencia-actividad-y-planificación)
    - [3.3 Puntuación, bodega y foro](#33-puntuación-bodega-y-foro)
    - [3.4 Reglas de dominio aplicadas en el diseño](#34-reglas-de-dominio-aplicadas-en-el-diseño)
  - [4. Trazabilidad funcional](#4-trazabilidad-funcional)
    - [4.1 Consulta pública e identidad](#41-consulta-pública-e-identidad)
    - [4.2 Huerto virtual y cultivos](#42-huerto-virtual-y-cultivos)
    - [4.3 Comunidad, catálogo y aprendizaje](#43-comunidad-catálogo-y-aprendizaje)
    - [4.4 Cuenta, autoridad y revisión institucional](#44-cuenta-autoridad-y-revisión-institucional)
    - [4.5 Ciclo, calendario y lista de chequeo](#45-ciclo-calendario-y-lista-de-chequeo)
    - [4.6 Bodega y lotes](#46-bodega-y-lotes)
    - [4.7 Juego, progreso y ranking](#47-juego-progreso-y-ranking)
    - [4.8 Foro y moderación](#48-foro-y-moderación)
    - [4.9 Continuidad de los datos](#49-continuidad-de-los-datos)
  - [5. Trazabilidad no funcional](#5-trazabilidad-no-funcional)
    - [5.1 Requisitos de calidad](#51-requisitos-de-calidad)
    - [5.2 Historias de calidad](#52-historias-de-calidad)
    - [5.3 Restricciones transversales](#53-restricciones-transversales)
  - [6. Criterios de cierre de la línea base](#6-criterios-de-cierre-de-la-línea-base)
    - [6.1 Cobertura de alcance](#61-cobertura-de-alcance)
    - [6.2 Regresión e incorporación de cambios](#62-regresión-e-incorporación-de-cambios)
- [Parte II · Arquitectura detallada de Huertos Medicinales Comunitarios V2](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2)
  - [1. Propósito, alcance y convenciones](#1-propósito-alcance-y-convenciones)
    - [1.1. Vocabulario de las vistas](#11-vocabulario-de-las-vistas)
    - [1.2. Condiciones que más inciden en el diseño](#12-condiciones-que-más-inciden-en-el-diseño)
  - [2. Decisiones de arquitectura](#2-decisiones-de-arquitectura)
    - [AD-V2-01 · Mantener el monolito modular](#ad-v2-01--mantener-el-monolito-modular)
    - [AD-V2-02 · Conservar el mismo origen web](#ad-v2-02--conservar-el-mismo-origen-web)
    - [AD-V2-03 · Autorizar por recurso, ámbito y vigencia](#ad-v2-03--autorizar-por-recurso-ámbito-y-vigencia)
    - [AD-V2-04 · Migrar datos existentes y mantener referencias históricas](#ad-v2-04--migrar-datos-existentes-y-mantener-referencias-históricas)
    - [AD-V2-05 · Derivar la visibilidad pública de la revisión vigente](#ad-v2-05--derivar-la-visibilidad-pública-de-la-revisión-vigente)
    - [AD-V2-06 · Versionar hechos y respaldos de puntuación](#ad-v2-06--versionar-hechos-y-respaldos-de-puntuación)
    - [AD-V2-07 · Guardar fotos y clips con sus revisiones](#ad-v2-07--guardar-fotos-y-clips-con-sus-revisiones)
    - [AD-V2-08 · Persistir la agenda y calcular avisos internos](#ad-v2-08--persistir-la-agenda-y-calcular-avisos-internos)
    - [AD-V2-09 · Separar cálculo astronómico y regla de práctica](#ad-v2-09--separar-cálculo-astronómico-y-regla-de-práctica)
    - [AD-V2-10 · Cargar por ruta y mantener alternativas de consulta](#ad-v2-10--cargar-por-ruta-y-mantener-alternativas-de-consulta)
    - [AD-V2-11 · Identificar reintentos y proteger escrituras concurrentes](#ad-v2-11--identificar-reintentos-y-proteger-escrituras-concurrentes)
    - [AD-V2-12 · Identificar el candidato y aislar los entornos](#ad-v2-12--identificar-el-candidato-y-aislar-los-entornos)
  - [3. Vistas C4](#3-vistas-c4)
    - [3.1. Nivel 1 · Contexto](#31-nivel-1--contexto)
    - [3.2. Nivel 2 · Contenedores](#32-nivel-2--contenedores)
    - [3.3. Nivel 3 · Componentes del servidor](#33-nivel-3--componentes-del-servidor)
    - [3.4. Nivel 3 · Clips, agenda y avisos](#34-nivel-3--clips-agenda-y-avisos)
    - [3.5. Lectura conjunta de las vistas](#35-lectura-conjunta-de-las-vistas)
  - [4. Responsabilidades y contratos de los componentes](#4-responsabilidades-y-contratos-de-los-componentes)
    - [4.1. Interfaz web y cliente HTTP](#41-interfaz-web-y-cliente-http)
    - [4.2. Identidad, sesión y autorización](#42-identidad-sesión-y-autorización)
    - [4.3. Comunidad, huerto, zonas y cultivos](#43-comunidad-huerto-zonas-y-cultivos)
    - [4.4. Expediente y revisión institucional](#44-expediente-y-revisión-institucional)
    - [4.5. Catálogo institucional, aprendizaje y fuentes](#45-catálogo-institucional-aprendizaje-y-fuentes)
    - [4.6. Ciclo agrícola, bitácora y revisión de hechos](#46-ciclo-agrícola-bitácora-y-revisión-de-hechos)
    - [4.7. Calendario lunar y reglas temporales](#47-calendario-lunar-y-reglas-temporales)
    - [4.8. Evidencias fotográficas y clips](#48-evidencias-fotográficas-y-clips)
    - [4.9. Agenda y avisos internos](#49-agenda-y-avisos-internos)
    - [4.10. Bodega, lotes y existencias](#410-bodega-lotes-y-existencias)
    - [4.11. Juego, misiones y vistas de puntuación](#411-juego-misiones-y-vistas-de-puntuación)
    - [4.12. Foro, revisión comunitaria y moderación](#412-foro-revisión-comunitaria-y-moderación)
    - [4.13. Consulta pública y composición de datos](#413-consulta-pública-y-composición-de-datos)
    - [4.14. Servicios compartidos y dependencias permitidas](#414-servicios-compartidos-y-dependencias-permitidas)
  - [5. Coordinación de operaciones y consistencia](#5-coordinación-de-operaciones-y-consistencia)
    - [5.1. Enviar, validar y publicar un huerto](#51-enviar-validar-y-publicar-un-huerto)
    - [5.2. Confirmar un hecho y recuperar una respuesta incierta](#52-confirmar-un-hecho-y-recuperar-una-respuesta-incierta)
    - [5.3. Adjuntar y consultar un clip](#53-adjuntar-y-consultar-un-clip)
    - [5.4. Programar una labor y consultar el recordatorio](#54-programar-una-labor-y-consultar-el-recordatorio)
    - [5.5. Confirmar o rectificar una recompensa](#55-confirmar-o-rectificar-una-recompensa)
    - [5.6. Empaquetar y mover un recurso de bodega](#56-empaquetar-y-mover-un-recurso-de-bodega)
    - [5.7. Revisar, publicar y retirar un aporte](#57-revisar-publicar-y-retirar-un-aporte)
    - [5.8. Fronteras transaccionales y efectos de un rechazo](#58-fronteras-transaccionales-y-efectos-de-un-rechazo)
  - [6. Acceso, visibilidad y procedencia](#6-acceso-visibilidad-y-procedencia)
    - [6.1. Matriz arquitectónica de permisos](#61-matriz-arquitectónica-de-permisos)
    - [6.2. Sesión, configuración HTTPS y adjuntos](#62-sesión-configuración-https-y-adjuntos)
    - [6.3. Autoría y diagnóstico](#63-autoría-y-diagnóstico)
    - [6.4. Procedencia y protección del contenido](#64-procedencia-y-protección-del-contenido)
  - [7. Calidad y estrategia de verificación](#7-calidad-y-estrategia-de-verificación)
    - [7.1. Prioridad ISO 25010 y tácticas de arquitectura](#71-prioridad-iso-25010-y-tácticas-de-arquitectura)
    - [RC-I2-01 · Completitud](#rc-i2-01--completitud)
    - [RC-I2-02 · Correctitud](#rc-i2-02--correctitud)
    - [RC-I2-03 · Pertinencia y contexto](#rc-i2-03--pertinencia-y-contexto)
    - [RC-I2-04 · Tiempo de consulta y escena](#rc-i2-04--tiempo-de-consulta-y-escena)
    - [RC-I2-05 · Recursos iniciales](#rc-i2-05--recursos-iniciales)
    - [RC-I2-06 · Avance y acción de aprendizaje](#rc-i2-06--avance-y-acción-de-aprendizaje)
    - [RC-I2-07 · Operación de recorridos](#rc-i2-07--operación-de-recorridos)
    - [RC-I2-08 · Errores y recuperación](#rc-i2-08--errores-y-recuperación)
    - [RC-I2-09 · Inclusividad](#rc-i2-09--inclusividad)
    - [RC-I2-10 · Ausencia de fallos en recorridos](#rc-i2-10--ausencia-de-fallos-en-recorridos)
    - [RC-I2-11 · Disponibilidad de la evaluación](#rc-i2-11--disponibilidad-de-la-evaluación)
    - [RC-I2-12 · Copia y restauración](#rc-i2-12--copia-y-restauración)
    - [RC-I2-13 · Acceso a datos y HTTPS](#rc-i2-13--acceso-a-datos-y-https)
    - [RC-I2-14 · Integridad](#rc-i2-14--integridad)
    - [RC-I2-15 · Identidad y vigencia](#rc-i2-15--identidad-y-vigencia)
    - [RC-I2-16 · Autoría](#rc-i2-16--autoría)
    - [RC-I2-17 · Modularidad](#rc-i2-17--modularidad)
    - [RC-I2-18 · Diagnóstico](#rc-i2-18--diagnóstico)
    - [RC-I2-19 · Cambio de recompensas](#rc-i2-19--cambio-de-recompensas)
    - [RC-I2-20 · Repetibilidad de pruebas](#rc-i2-20--repetibilidad-de-pruebas)
    - [RC-I2-21 · Dispositivos y navegadores](#rc-i2-21--dispositivos-y-navegadores)
    - [RC-I2-22 · Capacidad y escalabilidad](#rc-i2-22--capacidad-y-escalabilidad)
    - [RC-I2-23 · Instalación y coexistencia](#rc-i2-23--instalación-y-coexistencia)
    - [RC-I2-24 · Procedencia](#rc-i2-24--procedencia)
  - [8. Construcción, despliegue y operación](#8-construcción-despliegue-y-operación)
    - [8.1. Secuencia de construcción del candidato](#81-secuencia-de-construcción-del-candidato)
    - [8.2. Ambientes y aislamiento](#82-ambientes-y-aislamiento)
    - [8.3. Configuración y diagnóstico de arranque](#83-configuración-y-diagnóstico-de-arranque)
    - [8.4. Actualizar una base a partir de V1](#84-actualizar-una-base-a-partir-de-v1)
    - [8.5. Disponibilidad y recuperación de la evaluación](#85-disponibilidad-y-recuperación-de-la-evaluación)
    - [8.6. Evidencias que acompañan el despliegue](#86-evidencias-que-acompañan-el-despliegue)
    - [8.7. Herramientas y responsabilidad de uso](#87-herramientas-y-responsabilidad-de-uso)
    - [8.8. Presupuesto de almacenamiento para clips](#88-presupuesto-de-almacenamiento-para-clips)
    - [8.9. Parámetros con efecto sobre casos de prueba](#89-parámetros-con-efecto-sobre-casos-de-prueba)
  - [9. Criterios de integración y revisión](#9-criterios-de-integración-y-revisión)
    - [9.1. Qué debe mostrar una revisión técnica](#91-qué-debe-mostrar-una-revisión-técnica)
    - [9.2. Relación con los demás documentos](#92-relación-con-los-demás-documentos)
    - [9.3. Referencias de trazabilidad](#93-referencias-de-trazabilidad)
- [Parte III · Modelo de datos y estados de Huertos Medicinales Comunitarios V2](#parte-iii--modelo-de-datos-y-estados-de-huertos-medicinales-comunitarios-v2)
  - [1. Alcance y decisiones del esquema](#1-alcance-y-decisiones-del-esquema)
    - [1.1. Convenciones](#11-convenciones)
    - [1.2. Justificación de las decisiones del modelo](#12-justificación-de-las-decisiones-del-modelo)
    - [1.3. Flujo institucional que conserva el modelo](#13-flujo-institucional-que-conserva-el-modelo)
    - [1.4. Calidad que soporta el esquema](#14-calidad-que-soporta-el-esquema)
  - [2. Diagramas entidad–relación y cardinalidades](#2-diagramas-entidadrelación-y-cardinalidades)
    - [Conexiones entre los grupos de tablas](#conexiones-entre-los-grupos-de-tablas)
    - [2.1. Comunidad, autoridad y expediente del huerto](#21-comunidad-autoridad-y-expediente-del-huerto)
    - [2.2. Configuración, catálogo y aprendizaje](#22-configuración-catálogo-y-aprendizaje)
    - [2.3. Ciclo, checklist, evidencias y agenda](#23-ciclo-checklist-evidencias-y-agenda)
    - [2.4. Bodega y origen de lotes](#24-bodega-y-origen-de-lotes)
    - [2.5. Juego, puntos y expediente de hito](#25-juego-puntos-y-expediente-de-hito)
    - [2.6. Foro, participación y versiones visibles](#26-foro-participación-y-versiones-visibles)
  - [3. Inventario y diccionario físico](#3-inventario-y-diccionario-físico)
    - [3.1. Tablas existentes y cambios](#31-tablas-existentes-y-cambios)
    - [3.2. Especificaciones de tablas nuevas](#32-especificaciones-de-tablas-nuevas)
    - [3.2.1. Identidad, comunidad y autoridad](#321-identidad-comunidad-y-autoridad)
    - [3.2.2. Huerto, configuración, expediente y publicación](#322-huerto-configuración-expediente-y-publicación)
    - [3.2.3. Procedencia, catálogo y aprendizaje](#323-procedencia-catálogo-y-aprendizaje)
    - [3.2.4. Ciclo agrícola, evaluaciones y agenda](#324-ciclo-agrícola-evaluaciones-y-agenda)
    - [3.2.5. Bodega, lote y movimientos](#325-bodega-lote-y-movimientos)
    - [3.2.6. Campaña, respaldos y progreso](#326-campaña-respaldos-y-progreso)
    - [3.2.7. Foro y moderación](#327-foro-y-moderación)
  - [4. Estados y transiciones](#4-estados-y-transiciones)
    - [4.1. Cuenta, pertenencia y asignación](#41-cuenta-pertenencia-y-asignación)
    - [4.2. Revisión del huerto, expediente remoto y publicación](#42-revisión-del-huerto-expediente-remoto-y-publicación)
    - [4.3. Revisión de actividad, evidencia y checklist](#43-revisión-de-actividad-evidencia-y-checklist)
    - [4.4. Agenda, avisos, selección de catálogo e inventario](#44-agenda-avisos-selección-de-catálogo-e-inventario)
    - [4.5. Respaldo comunitario, institucional y acreditación personal](#45-respaldo-comunitario-institucional-y-acreditación-personal)
    - [4.6. Aportes del foro](#46-aportes-del-foro)
  - [5. Claves, transacciones y consultas derivadas](#5-claves-transacciones-y-consultas-derivadas)
    - [5.1. Restricciones de base de datos y controles del servicio](#51-restricciones-de-base-de-datos-y-controles-del-servicio)
    - [5.2. Fronteras de transacción](#52-fronteras-de-transacción)
    - [5.3. Identidad de operaciones y tratamiento de huellas](#53-identidad-de-operaciones-y-tratamiento-de-huellas)
    - [5.4. Consultas derivadas y visibilidad](#54-consultas-derivadas-y-visibilidad)
    - [5.5. Índices de acceso y alcance](#55-índices-de-acceso-y-alcance)
  - [6. Migración desde la V1](#6-migración-desde-la-v1)
    - [6.1. Preparación del origen](#61-preparación-del-origen)
    - [6.2. Secuencia de cambios Flyway](#62-secuencia-de-cambios-flyway)
    - [6.3. Reglas para transformar datos existentes](#63-reglas-para-transformar-datos-existentes)
    - [6.4. Orden de restricciones y recuperación](#64-orden-de-restricciones-y-recuperación)
    - [6.5. Lista de aceptación de la migración](#65-lista-de-aceptación-de-la-migración)
  - [7. Verificación y trazabilidad](#7-verificación-y-trazabilidad)
    - [7.1. Casos de concurrencia mínimos](#71-casos-de-concurrencia-mínimos)
- [Parte IV · Diseño de software detallado de Huertos Medicinales Comunitarios V2](#parte-iv--diseño-de-software-detallado-de-huertos-medicinales-comunitarios-v2)
  - [1. Vista de módulos](#1-vista-de-módulos)
  - [2. Delimitación de interfaz web, servidor y herramientas](#2-delimitación-de-interfaz-web-servidor-y-herramientas)
    - [2.1. Qué hace cada lado](#21-qué-hace-cada-lado)
    - [2.2. Herramientas](#22-herramientas)
  - [3. Principios SOLID y patrones de diseño](#3-principios-solid-y-patrones-de-diseño)
    - [3.1. SOLID aplicado a clases concretas](#31-solid-aplicado-a-clases-concretas)
    - [3.2. Patrones de diseño adoptados](#32-patrones-de-diseño-adoptados)
  - [4. Diagramas de clases detallados por módulo](#4-diagramas-de-clases-detallados-por-módulo)
    - [4.1. M1 · Identidad y acceso](#41-m1--identidad-y-acceso)
    - [4.2. M2 · Comunidades y pertenencia](#42-m2--comunidades-y-pertenencia)
    - [4.3. M3 · Huerto, ficha y cultivos](#43-m3--huerto-ficha-y-cultivos)
    - [4.4. M4 · Revisión institucional](#44-m4--revisión-institucional)
    - [4.5. M5 · Catálogo y Aprender](#45-m5--catálogo-y-aprender)
    - [4.6. M6 · Consulta pública](#46-m6--consulta-pública)
    - [4.7. M7 · Ciclo, evidencias y calendario](#47-m7--ciclo-evidencias-y-calendario)
    - [4.8. M8 · Agenda y avisos](#48-m8--agenda-y-avisos)
    - [4.9. M9 · Bodega y lotes](#49-m9--bodega-y-lotes)
    - [4.10. M10 · Juego, progreso y ranking](#410-m10--juego-progreso-y-ranking)
    - [4.11. M11 · Foro y moderación](#411-m11--foro-y-moderación)
    - [4.12. M12 · Plataforma y continuidad](#412-m12--plataforma-y-continuidad)
    - [4.13. Tipos de apoyo: enumerados, datos de entrada y vistas](#413-tipos-de-apoyo-enumerados-datos-de-entrada-y-vistas)
  - [5. Diagramas de secuencia de los cinco flujos principales](#5-diagramas-de-secuencia-de-los-cinco-flujos-principales)
    - [5.1. Enviar, validar y publicar la ficha del huerto](#51-enviar-validar-y-publicar-la-ficha-del-huerto)
    - [5.2. Registrar una actividad con evidencia y condición lunar](#52-registrar-una-actividad-con-evidencia-y-condición-lunar)
    - [5.3. Confirmar un hito, verificarlo y reflejarlo en el ranking](#53-confirmar-un-hito-verificarlo-y-reflejarlo-en-el-ranking)
    - [5.4. Empaquetar un lote y registrar una salida de bodega](#54-empaquetar-un-lote-y-registrar-una-salida-de-bodega)
    - [5.5. Proponer, aprobar y retirar un aporte del foro](#55-proponer-aprobar-y-retirar-un-aporte-del-foro)
  - [6. Contrato de la API](#6-contrato-de-la-api)
    - [6.1. Convenciones](#61-convenciones)
    - [6.2. Rutas por módulo](#62-rutas-por-módulo)
    - [6.3. Cuerpos y respuestas del flujo de ficha](#63-cuerpos-y-respuestas-del-flujo-de-ficha)
  - [7. Trazabilidad y cobertura de requisitos](#7-trazabilidad-y-cobertura-de-requisitos)
    - [7.1. Cómo se mide la cobertura](#71-cómo-se-mide-la-cobertura)
    - [7.2. Historias de calidad y requisitos de calidad](#72-historias-de-calidad-y-requisitos-de-calidad)
    - [7.3. Matriz completa de requisitos funcionales](#73-matriz-completa-de-requisitos-funcionales)

### Índice de diagramas

| Parte | Figura | Diagrama | Archivo |
| :---: | :---: | --- | --- |
| I | [Figura 1](#detalle-pi-fig1) | Prioridad de las nueve características del modelo ISO/IEC 25010:2023 para la V2. | [SVG](v2/img/radar_prioridad_iso25010.svg) |
| II | [Figura 1](#detalle-pii-fig1) | Perfiles que interactúan con el sistema y servicio externo de cartografía. | [SVG](v2/diagramas/c4/01_nivel_1_contexto.svg) |
| II | [Figura 2](#detalle-pii-fig2) | Piezas ejecutables y almacén de datos. | [SVG](v2/diagramas/c4/02_nivel_2_contenedores.svg) |
| II | [Figura 3](#detalle-pii-fig3) | Componentes lógicos del servidor. | [SVG](v2/diagramas/c4/03_nivel_3_componentes_del_servidor.svg) |
| II | [Figura 4](#detalle-pii-fig4) | Responsabilidades dentro del servidor para evidencias, agenda y recordatorios. | [SVG](v2/diagramas/c4/04_nivel_3_clips_agenda_y_avisos.svg) |
| III | [Figura 1](#detalle-piii-fig1) | Conexiones entre los seis grupos de tablas. | [SVG](v2/diagramas/conexiones/01_mapa_conexion_grupos_de_tablas.svg) |
| III | [Figura 2](#detalle-piii-fig2) | Identidad, autorización, revisión y publicación. | [SVG](v2/diagramas/datos/01_comunidad_autoridad_y_expediente_del_huerto.svg) |
| III | [Figura 3](#detalle-piii-fig3) | Configuración del huerto, versiones del catálogo y procedencia de lecciones. | [SVG](v2/diagramas/datos/02_configuracion_catalogo_y_aprendizaje.svg) |
| III | [Figura 4](#detalle-piii-fig4) | Hechos y versiones, evidencias, controles y planificación. | [SVG](v2/diagramas/datos/03_ciclo_checklist_evidencias_y_agenda.svg) |
| III | [Figura 5](#detalle-piii-fig5) | Espacios y recursos de bodega, origen del lote y movimientos. | [SVG](v2/diagramas/datos/04_bodega_y_origen_de_lotes.svg) |
| III | [Figura 6](#detalle-piii-fig6) | Campañas, respaldos, expedientes de hito y alcance de decisiones institucionales. | [SVG](v2/diagramas/datos/05_juego_puntos_y_expediente_de_hito.svg) |
| III | [Figura 7](#detalle-piii-fig7) | Tema, respuesta y revisión de versiones del foro. | [SVG](v2/diagramas/datos/06_foro_participacion_y_versiones_visibles.svg) |
| III | [Figura 8](#detalle-piii-fig8) | Estados observables del huerto, según ERS, sección 4.1, RV2-03.1 y RV2-03.2. | [SVG](v2/diagramas/estados/01_revision_del_huerto_expediente_remoto_y_publicacion.svg) |
| III | [Figura 9](#detalle-piii-fig9) | Ciclo de vida de una versión individual. | [SVG](v2/diagramas/estados/02_revision_de_actividad_evidencia_y_checklist.svg) |
| IV | [Figura 1](#detalle-piv-fig1) | Módulos de la interfaz web y del servidor. | [SVG](v2/diagramas/conexiones/02_modulos_interfaz_y_servidor.svg) |
| IV | [Figura 2](#detalle-piv-fig2) | Mapa de comunicación entre módulos. | [SVG](v2/diagramas/conexiones/03_mapa_comunicacion_entre_modulos.svg) |
| IV | [Figura 3](#detalle-piv-fig3) | Comunicación entre módulos a nivel de clases. | [SVG](v2/diagramas/conexiones/04_comunicacion_entre_modulos_nivel_clases.svg) |
| IV | [Figura 4](#detalle-piv-fig4) | Delimitación entre la interfaz web, el servidor y la base. | [SVG](v2/diagramas/otros/01_delimitacion_interfaz_servidor_base.svg) |
| IV | [Figura 5](#detalle-piv-fig5) | Estrategia lunar. | [SVG](v2/diagramas/clases/01_patron_estrategia_lunar.svg) |
| IV | [Figura 6](#detalle-piv-fig6) | Fachada de consulta pública. | [SVG](v2/diagramas/clases/02_patron_fachada_consulta_publica.svg) |
| IV | [Figura 7](#detalle-piv-fig7) | `AutorizacionAmbito` amplía la `AutorizacionHuerto` de V1 y la usan todos los módulos para las operaciones… | [SVG](v2/diagramas/clases/03_m1_servicios_identidad_y_acceso.svg) |
| IV | [Figura 8](#detalle-piv-fig8) | Entidades persistentes de M1 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/04_entidades_m1.svg) |
| IV | [Figura 9](#detalle-piv-fig9) | El alta de comunidad exige `ALTA_COMUNIDAD`. | [SVG](v2/diagramas/clases/05_m2_servicios_comunidades_y_pertenencia.svg) |
| IV | [Figura 10](#detalle-piv-fig10) | Entidades persistentes de M2 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/06_entidades_m2.svg) |
| IV | [Figura 11](#detalle-piv-fig11) | `EstadoFicha` no se guarda: se deriva de la revisión vigente, de su último expediente y decisión, y de la… | [SVG](v2/diagramas/clases/07_m3_servicios_huerto_ficha_y_cultivos.svg) |
| IV | [Figura 12](#detalle-piv-fig12) | Entidades persistentes de M3 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/08_entidades_m3.svg) |
| IV | [Figura 13](#detalle-piv-fig13) | El módulo institucional no modifica la publicación: devuelve la decisión y `ServicioFichaHuerto` la aplica,… | [SVG](v2/diagramas/clases/09_m4_servicios_revision_institucional.svg) |
| IV | [Figura 14](#detalle-piv-fig14) | Entidades persistentes de M4 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/10_entidades_m4.svg) |
| IV | [Figura 15](#detalle-piv-fig15) | El contenido medicinal es de solo lectura para el líder (MSG-28, RF-023) y siempre se atribuye a su fuente y… | [SVG](v2/diagramas/clases/11_m5_servicios_catalogo_y_aprender.svg) |
| IV | [Figura 16](#detalle-piv-fig16) | Entidades persistentes de M5 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/12_entidades_m5.svg) |
| IV | [Figura 17](#detalle-piv-fig17) | M6 no tiene tablas propias: solo lee proyecciones públicas de otros módulos. | [SVG](v2/diagramas/clases/13_m6_servicios_consulta_publica.svg) |
| IV | [Figura 18](#detalle-piv-fig18) | Un solo tipo `Actividad` cubre las ocho etapas del ciclo de la Definición del proyecto y del MSP. | [SVG](v2/diagramas/clases/14_m7_servicios_ciclo_evidencias_y_calendario.svg) |
| IV | [Figura 19](#detalle-piv-fig19) | Entidades persistentes de M7 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/15_entidades_m7.svg) |
| IV | [Figura 20](#detalle-piv-fig20) | El módulo está aislado: si una reducción futura del alcance excluye la agenda y los avisos, se retira… | [SVG](v2/diagramas/clases/16_m8_servicios_agenda_y_avisos.svg) |
| IV | [Figura 21](#detalle-piv-fig21) | Entidades persistentes de M8 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/17_entidades_m8.svg) |
| IV | [Figura 22](#detalle-piv-fig22) | Las categorías siguen la Definición del proyecto: herramientas, semillas, estacas, esquejes, plántulas y… | [SVG](v2/diagramas/clases/18_m9_servicios_bodega_y_lotes.svg) |
| IV | [Figura 23](#detalle-piv-fig23) | Entidades persistentes de M9 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/19_entidades_m9.svg) |
| IV | [Figura 24](#detalle-piv-fig24) | El juego sigue la Definición del proyecto: misiones, puntos, insignias, talentos certificados, niveles… | [SVG](v2/diagramas/clases/20_m10_servicios_juego_progreso_y_ranking.svg) |
| IV | [Figura 25](#detalle-piv-fig25) | Entidades persistentes de M10 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/21_entidades_m10.svg) |
| IV | [Figura 26](#detalle-piv-fig26) | Antes de proponer un aporte, `ServicioForo` comprueba que la persona pertenece a la comunidad y que aceptó… | [SVG](v2/diagramas/clases/22_m11_servicios_foro_y_moderacion.svg) |
| IV | [Figura 27](#detalle-piv-fig27) | Entidades persistentes de M11 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves… | [SVG](v2/diagramas/clases/23_entidades_m11.svg) |
| IV | [Figura 28](#detalle-piv-fig28) | Paquete `comun`, compartido por todos los módulos. | [SVG](v2/diagramas/clases/24_m12_servicios_plataforma_y_continuidad.svg) |
| IV | [Figura 29](#detalle-piv-fig29) | Flujo de la ficha: RF-090, RF-036, RF-091, RF-092, RF-095, RF-015 y RF-142; HU-047 a HU-049 y HU-005. | [SVG](v2/diagramas/secuencias/01_enviar_validar_y_publicar_la_ficha_del_huerto.svg) |
| IV | [Figura 30](#detalle-piv-fig30) | Registro de un hecho: RF-037 a RF-040, RF-044 a RF-047, RF-096 a RF-098, RF-133, RF-134 y RF-140; HU-014,… | [SVG](v2/diagramas/secuencias/02_registrar_una_actividad_con_evidencia_y_condicion_lunar.svg) |
| IV | [Figura 31](#detalle-piv-fig31) | Juego y verificación: RF-070, RF-094, RF-113, RF-128, RF-143, RF-145, RF-150 y RF-159; HU-035, HU-052 y… | [SVG](v2/diagramas/secuencias/03_confirmar_un_hito_verificarlo_y_reflejarlo_en_el_ranking.svg) |
| IV | [Figura 32](#detalle-piv-fig32) | Bodega: RF-055, RF-062 a RF-064, RF-103, RF-104, RF-124 y RF-147; HU-060 a HU-063. | [SVG](v2/diagramas/secuencias/04_empaquetar_un_lote_y_registrar_una_salida_de_bodega.svg) |
| IV | [Figura 33](#detalle-piv-fig33) | Foro: RF-077, RF-079, RF-080, RF-081, RF-115, RF-139, RF-152 y RF-158; HU-038, HU-039 y HU-075. | [SVG](v2/diagramas/secuencias/05_proponer_aprobar_y_retirar_un_aporte_del_foro.svg) |

## Parte I · Línea base, alcance y trazabilidad del diseño de la V2

**Huertos Medicinales Comunitarios · techmOS**  
**Línea base, alcance y trazabilidad del diseño · Versión 2 · 10 de diciembre de 2026**

### Contenido

- [Línea base](#1-línea-base)
- [Inventario técnico y continuidad](#2-inventario-técnico-y-continuidad)
- [Alcance de la V2](#3-alcance-de-la-v2)
- [Trazabilidad funcional](#4-trazabilidad-funcional)
- [Trazabilidad no funcional](#5-trazabilidad-no-funcional)
- [Criterios de cierre de la línea base](#6-criterios-de-cierre-de-la-línea-base)

El documento identifica los activos de V1 que sostienen la V2, la responsabilidad técnica de cada requisito y los puntos de revisión que permiten seguirlo hasta una evidencia. Está dirigido a desarrollo y pruebas. La [línea base y alcance](Arquitectura_y_diseno_resumen_techmOS.md#parte-i--línea-base-y-alcance-del-diseño-de-la-v2) presenta los acuerdos de alcance. La [arquitectura ampliada](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2) justifica las decisiones y documenta los límites entre componentes.

### 1. Línea base

#### 1.1 Fuentes y alcance de cada fuente

| Fuente | Función en el diseño |
| --- | --- |
| Commit de V1 `8108ab28e3901e4f6394a157f24a17481d718e60` | Identifica el código integrado, las migraciones de datos y las herramientas que se usan como punto de partida de la V2. |
| Documento 06 de V1 | Identifica las vistas arquitectónicas, las entidades y los mecanismos de persistencia, acceso, tiempo y consulta que se reutilizan. |
| ERS V2, edición 2.3.1 | Define los requisitos funcionales, restricciones, reglas de negocio, estados y condiciones de alcance de la versión objetivo. |
| Anexo A de V2 | Define historias, criterios de aceptación y casos previstos. Los criterios aportan condiciones de entrada, resultados esperados y situaciones de rechazo. |
| Anexo B de V2 | Establece la selección de calidad según ISO/IEC 25010:2023, los umbrales, los perfiles de evaluación y la continuidad de los requisitos no funcionales de V1. |
| Anexo C de V2 | Mantiene la cobertura de los compromisos de la V2, la historia por requisito, la equivalencia de criterios y el inventario de regresión V1. |
| Definición del proyecto, retroalimentación general y lineamientos del MSP | Aportan contexto sobre el dominio, la procedencia del contenido y las obligaciones de la entrega. La especificación de V2 registra cómo se aplican al producto. |

[Commit de referencia](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/8108ab28e3901e4f6394a157f24a17481d718e60) · [Arquitectura de V1](v1/06_Arquitectura_y_diseno_techmOS.md) · [ERS consolidada de V1](v1/07_ERS_consolidada_techmOS.md)

#### 1.2 Identificadores y control de cambios

Los requisitos funcionales de V1 abarcan `RF-001` a `RF-086`. V2 conserva esos identificadores y añade `RF-087` a `RF-160`. El orden del documento sigue las capacidades del producto. Por eso un requisito de V2 puede aparecer junto a un requisito anterior del mismo flujo.

La traza de diseño se inicia en el `RF`, identifica un componente responsable y termina en una condición que se puede revisar. Para un cambio de criterio, usar la equivalencia de la edición 2.2 en el Anexo C. Un criterio como `CA-01` se referencia junto a su historia, porque se repite en distintas historias. Los identificadores `RC-I2` siguen el Anexo B.

Cada cambio documental posterior debe identificar la regla o requisito afectado, la decisión técnica modificada, el impacto sobre datos o permisos y el caso de regresión correspondiente. El historial de Git conserva la evolución del texto. Una migración, un caso automatizado o una evidencia solo se registra como ejecutado cuando existe un resultado ligado al commit y al entorno.

#### 1.3 Estados de la evidencia

| Estado | Evidencia que lo respalda |
| --- | --- |
| Implementado en V1 | Ruta, método, migración o configuración localizables en la referencia técnica. |
| Previsto para V2 | Requisito y componente asignados en esta matriz y decisión correspondiente en la arquitectura. |
| Revisado en el diseño | Se revisaron los límites del componente, las entradas, la visibilidad y el resultado esperado. |
| Verificado en el candidato | Caso ejecutado con versión, ambiente, datos, resultado, evidencia y responsable. |

La matriz de este documento aporta comprobaciones de diseño y focos de regresión. Los casos ejecutables y sus resultados se llevan en los artefactos de pruebas del equipo.

#### 1.4 Calidad ISO/IEC 25010:2023 y prioridad de las características

El modelo de calidad de producto ISO/IEC 25010:2023 tiene nueve características y cuarenta subcaracterísticas, y el Anexo B clasifica todas ellas. Identifica 15 exigencias explícitas de la retroalimentación, 19 prioridades del proyecto, 3 aplicaciones de alcance acotado y 3 subcaracterísticas fuera del compromiso específico.

Los anexos A y B especifican qué debe cumplir el producto y cómo se comprobará. Los documentos de arquitectura, datos y diseño de software documentan cómo lo soporta la solución, tanto al reutilizar mecanismos de V1 como al diseñar los que hagan falta. La sección 3.4 fija las reglas de dominio que condicionan esa solución. La conformidad se comprobará al ejecutar los casos sobre el candidato de V2.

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

##### 1.4.1 Prioridad de las características (escala de 1 a 5)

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

<a name="detalle-pi-fig1"></a>
![Telaraña de prioridad de calidad según ISO/IEC 25010:2023](v2/img/radar_prioridad_iso25010.svg)

**Figura 1.** Prioridad de las nueve características del modelo ISO/IEC 25010:2023 para la V2.

###### Síntesis de la priorización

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

El soporte de cada una de las 40 subcaracterísticas en la arquitectura se detalla en la [arquitectura detallada, sección 7.1](#71-prioridad-iso-25010-y-tácticas-de-arquitectura).

### 2. Inventario técnico y continuidad

#### 2.1 Piezas ejecutables y herramientas

| Pieza | Base del repositorio | Continuidad que debe verificarse |
| --- | --- | --- |
| Navegador | React y TypeScript, compilados por Vite. Rutas cargadas bajo demanda. Leaflet para el mapa y Three.js con React Three Fiber para el recorrido. | Consulta de mapa, ficha y alternativa de texto. El código del recorrido 3D y del reproductor se solicita cuando corresponda al recorrido. |
| Aplicación Java | Java 21, Spring Boot y Spring Security. Controladores REST, sesión de servidor, servicios transaccionales y respuestas con mensajes de dominio. | Inicio y cierre de sesión, uso del mismo origen en la entrega integrada, validación del recurso y tratamiento uniforme de rechazos. |
| Datos | PostgreSQL 17 en Compose. Repositorios Spring Data JPA y consultas JDBC. Flyway aplica migraciones del esquema y verifica el historial. | Mantener IDs, relaciones y evidencias de V1. Comprobar la actualización mediante una copia y los recorridos que dependen de datos anteriores. |
| Construcción | Maven Wrapper para el servidor, npm y lockfile para la interfaz, Node 22 y Java 21 en la construcción. Imagen Docker con la interfaz y el servidor integrados. | Una persona distinta a quien preparó el entorno puede reconstruirlo desde el repositorio con parámetros propios y reproducir la evidencia. |
| Verificación | CI con pruebas Java, compilación de frontend, recorridos Playwright y construcción de imagen. Testcontainers usa PostgreSQL en pruebas de integración. | Volver a ejecutar regresión de V1 y agregar las pruebas de V2. Asociar reportes de cobertura, navegador y construcción al commit del candidato. |

[Backend](../v2/backend/pom.xml) · [Frontend](../v2/frontend/package.json) · [Docker](../Dockerfile) · [Compose](../docker-compose.yml) · [CI](../.github/workflows/ci.yml)

#### 2.2 Módulos de V1 y punto de extensión

| Paquete de V1 | Responsabilidad utilizable | Extensión prevista |
| --- | --- | --- |
| `acceso` | Sesión, autenticación, protección de escrituras y autorización sobre el huerto. | Registro, aceptaciones, asignaciones, pertenencia, permisos institucionales y de moderación. |
| `actividades` | Una actividad con revisiones, evidencia, idempotencia de envíos y consulta de historial. | Etapas del ciclo, relación entre hechos, checklist y atribución a participantes. |
| `comun` | Reloj inyectable, mensajes de dominio y manejo de respuestas. | Códigos y mensajes para nuevos rechazos y recuperaciones, más correlación de operaciones para diagnóstico. |
| `consulta` | Respuestas públicas de mapa y ficha. | Filtro por publicación y revisión vigente, proyecciones de galería, hitos, ranking y foro. |
| `cultivos` | Ubicación del cultivo y estado dentro de una zona de su huerto. | Integrar el cultivo como referencia de etapa, comparación de evidencias y procedencia de lotes. |
| `fotos` | Validación, huella, persistencia y lectura autorizada de imágenes. | Mantener la política de fotos y aplicar un contrato específico de clip, unido a una revisión del hecho. |
| `huertos` | Datos del huerto, comunidad, zonas, publicación y zona horaria. | Versionar datos bajo revisión y operar con el expediente institucional y la agenda. |
| `luna` | Cálculo astronómico, calendario y evaluación de la práctica inicial. | Separar cálculo de fase y reglas versionadas por etapa. |
| `plantas` | Fichas institucionales precargadas y selección de una ficha con foto propia. | Alta, edición por versiones, desactivación, procedencia y aprendizaje. |
| `retos` | Insignia de la V1 derivada de siembras vigentes. | Campañas, misiones, respaldos, puntos, niveles, talentos y vistas pública y privada. |

Revisión institucional, bodega, agenda y avisos internos y foro agregan responsabilidades dentro del mismo servidor. La arquitectura extendida establece quién escribe sus datos y mediante qué operaciones colaboran. [Paquetes de V1](../backend/src/main/java/ec/epn/huertos) · [Arquitectura ampliada](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2)

#### 2.3 Información y relaciones que deben sobrevivir a una actualización

| Datos de origen | Relación a conservar | Comprobación mínima sobre la copia migrada |
| --- | --- | --- |
| Usuario, comunidad y huerto | Identidad y relación de liderazgo reconocible para resolver la incorporación al modelo de asignaciones. | Comparar los IDs y ubicar el expediente o la acción de incorporación correspondiente en V2. |
| Huerto, zona y cultivo | El cultivo, su zona y su planta corresponden al mismo huerto. | Recuperar un huerto de control y leer los cultivos de la zona correcta mediante la aplicación. |
| Planta seleccionada, ficha MSP y foto propia | Conservar referencias al contenido institucional y a la imagen que registró el huerto. | Consultar una selección previa y comprobar que la foto y la procedencia se resuelven por separado. |
| Siembra y revisiones | Mantener la actividad, la revisión vigente, las revisiones históricas, fotos y motivos. | Abrir la bitácora de control, recuperar la revisión vigente y contrastar su historial y sus archivos. |
| Claves y huellas de envío | Asociar el resultado previo con su operación original. | Reenviar con la misma clave y datos bajo las condiciones admitidas y comprobar que la siembra no se duplica. |
| Datos visibles en V1 | Evaluar visibilidad bajo las reglas de V2 conservando los registros de origen. | Identificar un huerto de control y comprobar su visibilidad según revisión y publicación vigentes en V2. |

Las migraciones de V1 crean el esquema, cargan los datos de demostración, incorporan integridad de envíos y agregan el catálogo institucional. El candidato de V2 aplica migraciones adicionales y valida las relaciones con Flyway. La prueba de actualización se ejecuta sobre una copia representativa y conserva un inventario de control antes de empezar. [Migraciones existentes](../backend/src/main/resources/db/migration) · [Casos de V1](v1/04_Casos_de_prueba_y_resultados_techmOS.md)

### 3. Alcance de la V2

#### 3.1 Identidad, revisión y alcance territorial

El visitante consulta el contenido publicado. El registro crea una cuenta de participante con constancias separadas de términos, tratamiento de datos y reglas del foro. La pertenencia a una comunidad y la autorización de liderazgo se determinan por los registros de asignación y sus vigencias.

La comunidad elige al líder y el MSP registra la autorización que habilita su asignación. El líder habilitado prepara la ficha privada y envía su versión con los datos y respaldos desde la aplicación. El representante del MSP revisa el expediente a distancia y registra si valida u observa. El líder conserva la gestión privada durante la revisión y puede confirmar la publicación cuando recibe una decisión favorable vigente y cumple las demás condiciones. El filtro de visibilidad se aplica a mapa, ficha, galería e indicadores públicos relacionados. El entorno de evaluación usa datos ficticios. Territorio, facultades y tratamiento de datos siguen las reglas de dominio de la [línea base, sección 3.4](#34-reglas-de-dominio-aplicadas-en-el-diseño).

#### 3.2 Evidencia, actividad y planificación

El alcance incorpora los ocho tipos de labores del ciclo y los registros vinculados que establece la ERS, como señalética, baño y ritual de gratitud. El checklist pertenece a una versión del hecho y admite la revisión del líder. La fase astronómica se obtiene a partir de la fecha y la zona del huerto. Una regla de la labor determina la condición cuando corresponde.

La agenda guarda una intención futura que se presenta como planificada. Cuando se realiza la labor, la bitácora incorpora el hecho según su propio flujo de confirmación, con fecha de ocurrencia y evidencia. El aviso interno se deriva de la planificación vigente. El clip amplía la evidencia para quienes pueden abrir el detalle de la actividad. El requisito de galería pública se comprueba con las fotos vigentes que tengan autorización de publicación.

La V2 incorpora **RF-058, RF-144 y RF-083** al alcance del diseño. Se usan respectivamente HU-057, HU-059 y HU-058 junto con sus casos previstos. La regla de aviso y el contrato inicial de carga aparecen en la arquitectura ampliada. La configuración deberá comprobarse con un celular del entorno de evaluación.

#### 3.3 Puntuación, bodega y foro

El líder confirma respaldos para el tablero privado. El representante verifica el respaldo vigente para su consideración en el ranking público. La recompensa se contabiliza una vez por hito y campaña. Si una corrección cambia un respaldo, la revisión se limita a las condiciones afectadas y se considera cualquier respaldo alternativo válido. La acreditación personal sigue su propia relación entre contribución, evidencia y misión.

Bodega registra recursos, lotes, unidades y movimientos. El lote conserva la relación con el empaquetado y la procedencia registrada. La salida se confirma si respeta las existencias de la unidad correspondiente.

El foro expone aportes autorizados, permite revisiones del líder de la comunidad autora y conserva decisiones motivadas. El perfil moderador actúa dentro de su ámbito sobre publicaciones. Los permisos sobre el foro se resuelven junto con la aceptación vigente de sus reglas.

#### 3.4 Reglas de dominio aplicadas en el diseño

| Tema | Aplicación en los documentos de diseño |
| --- | --- |
| Nombre del producto | Usar el nombre del producto en navegación, inicio y título de página. |
| Clips, agenda y avisos | Incluirlos en la V2, en componentes y tablas separables (línea base, sección 5). |
| Responsabilidades | Asociar cada paquete y su revisión con las personas responsables en el plan de trabajo. La matriz asigna responsabilidad técnica por componente. |
| Verificación de hitos | Identificar la versión exacta de los respaldos y registrar una decisión institucional. Las reglas de elegibilidad pública se toman de la ERS 2.2. |
| Calendario lunar | Vincular cada evaluación a la regla, versión y etapa aplicables, con la convención RV2-12. |
| Campaña y recompensas | Configurar campaña, reglas y recompensas por versión, como datos. |
| Permisos, aceptaciones y visibilidad | Representar ámbitos, facultades, aceptación y visibilidad mediante reglas y referencias explícitas. Mantener ficticios los expedientes de la evaluación. |
| Entorno de evaluación | Medir con el perfil de dispositivos y recursos del entorno de evaluación. La arquitectura documenta la configuración inicial de clips. |
| Coordenadas | Usar el control de rango de coordenadas y la revisión territorial del expediente. |

### 4. Trazabilidad funcional

Cada requisito indica las **historias** de usuario del Anexo A que lo concretan. El **responsable técnico** indica quién decide o compone la respuesta. El **foco de revisión** identifica una condición observable para seguir al Anexo A o C. Se agrupan los requisitos con el orden temático de la ERS para que las dependencias de cada flujo puedan revisarse juntas.

#### 4.1 Consulta pública e identidad

- **RF-001 · Mostrar los huertos publicados**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-010
  - **Implicación de diseño** · Unificar el filtro de publicación vigente de lista, contador y mapa.
  - **Foco de revisión** · Después de retirar un huerto, contrastar lista, marcador y acceso directo.

- **RF-002 · Abrir la ficha desde el mapa**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-011
  - **Implicación de diseño** · Resolver la ficha por el identificador durable que devuelve cada marcador.
  - **Foco de revisión** · Abrir dos marcadores distintos y comprobar que conservan la identidad y el contexto.

- **RF-003 · Restringir la consulta pública de un huerto privado**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-011, HU-055, HU-Q-08
  - **Implicación de diseño** · Resolver la visibilidad desde el servidor para la ficha y los recursos relacionados.
  - **Foco de revisión** · Solicitar una ficha privada por su ID con un perfil de visitante.

- **RF-004 · Bloquear la publicación sin ubicación**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-005
  - **Implicación de diseño** · Comprobar ubicación en el servicio que publica, dentro de la misma operación de cambio de visibilidad.
  - **Foco de revisión** · Intentar publicar sin coordenadas y consultar de nuevo la lista pública.

- **RF-005 · Mostrar el mapa sin huertos**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-010
  - **Implicación de diseño** · Distinguir una colección vacía válida de una respuesta fallida.
  - **Foco de revisión** · Abrir el mapa con cero huertos publicados y comprobar el estado vacío.

- **RF-006 · Ofrecer la lista cuando falle el mapa**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-010
  - **Implicación de diseño** · Obtener la lista desde la API del producto, independiente de las teselas externas.
  - **Foco de revisión** · Interrumpir la carga del mapa base y abrir una ficha desde la lista.

- **RF-015 · Publicar la ficha validada del huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-005
  - **Implicación de diseño** · Usar la revisión vigente y el permiso del líder al confirmar la publicación.
  - **Foco de revisión** · Comprobar la transición desde revisión favorable hasta visibilidad pública.

- **RF-116 · Identificar el nombre del producto**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-010
  - **Implicación de diseño** · Unificar el nombre visible en las vistas principales y sus metadatos de navegación.
  - **Foco de revisión** · Comparar inicio, cabecera y título del producto.

#### 4.2 Huerto virtual y cultivos

- **RF-007 · Representar la distribución del huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-012
  - **Implicación de diseño** · Entregar zonas, geometría y atributos de la distribución aprobada en una estructura utilizable por el visor.
  - **Foco de revisión** · Cargar un huerto de referencia y contrastar zonas, plantas y cerca con su ficha.

- **RF-008 · Explorar el huerto virtual**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-012, HU-Q-20
  - **Implicación de diseño** · Cargar la escena bajo demanda y mantener la selección de la zona en la interacción.
  - **Foco de revisión** · Explorar y seleccionar zonas con los controles definidos en el Anexo A.

- **RF-009 · Consultar cultivos por zona**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-013
  - **Implicación de diseño** · Resolver los cultivos por zona dentro del huerto consultado y aplicar la visibilidad de la ficha.
  - **Foco de revisión** · Comparar dos zonas con cultivos diferentes.

- **RF-010 · Ofrecer consulta sin escena disponible**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-012
  - **Implicación de diseño** · Resolver el listado textual a partir de los mismos datos que usa la escena.
  - **Foco de revisión** · Simular que el visor no está disponible y recuperar zonas y cultivos.

- **RF-011 · Configurar la estructura del huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-012, HU-025
  - **Implicación de diseño** · Validar configuración y referencias de las partes del huerto en el servidor.
  - **Foco de revisión** · Guardar una modificación permitida y volver a consultar la distribución.

- **RF-012 · Proteger zonas con cultivos asociados**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-025
  - **Implicación de diseño** · Comprobar referencias antes de retirar una zona y conservar la integridad en base de datos.
  - **Foco de revisión** · Intentar retirar una zona asociada a un cultivo y comprobar ambos registros.

- **RF-016 · Rechazar datos inválidos del huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-003, HU-004
  - **Implicación de diseño** · Validar valores de la ficha antes de sustituir su estado persistido.
  - **Foco de revisión** · Rechazar una coordenada fuera de rango y comprobar la revisión conservada.

- **RF-017 · Guardar características del huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-003, HU-004
  - **Implicación de diseño** · Guardar características bajo el identificador y la revisión del huerto que corresponden.
  - **Foco de revisión** · Reabrir la gestión y revisar la coincidencia con los datos guardados.

- **RF-025 · Registrar un cultivo en su zona**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-008
  - **Implicación de diseño** · Verificar que planta, zona y asignación pertenecen al huerto antes de asociarlas.
  - **Foco de revisión** · Guardar un cultivo en una zona apta y recuperar su ubicación.

- **RF-026 · Actualizar el estado informado de un cultivo**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-009
  - **Implicación de diseño** · Aplicar el conjunto autorizado de estados al cultivo vigente.
  - **Foco de revisión** · Cambiar un estado permitido y volver a consultar el cultivo.

- **RF-027 · Impedir asociaciones de cultivo fuera del huerto**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-008
  - **Implicación de diseño** · Rechazar referencias externas al ámbito de gestión y mantener la restricción de datos.
  - **Foco de revisión** · Intentar combinar identificadores de dos huertos.

- **RF-131 · Mostrar una zona sin cultivos**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-013
  - **Implicación de diseño** · Proyectar una zona válida con una lista de cultivos vacía.
  - **Foco de revisión** · Abrir una zona sin cultivos y comprobar el estado en escena y lista.

- **RF-132 · Rechazar un estado de cultivo inválido**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-009
  - **Implicación de diseño** · Conservar el estado del cultivo cuando el valor solicitado es inválido.
  - **Foco de revisión** · Enviar un estado rechazado y consultar el registro nuevamente.

- **RF-141 · Rechazar un cultivo en una zona no cultivable**
  - **Responsable técnico** · Cultivos.
  - **Historias** · HU-008
  - **Implicación de diseño** · Comprobar si la zona permite cultivos antes de realizar la asociación.
  - **Foco de revisión** · Intentar crear un cultivo en una zona no cultivable.

- **RF-151 · Reflejar los hitos del huerto virtual**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-012
  - **Implicación de diseño** · Proyectar en el huerto virtual los hitos que mantienen elegibilidad pública.
  - **Foco de revisión** · Rectificar un respaldo y comprobar que la escena o ficha refleja el cambio aplicable.

#### 4.3 Comunidad, catálogo y aprendizaje

- **RF-013 · Registrar una comunidad y su huerto**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-023
  - **Implicación de diseño** · Coordinar alta de comunidad, huerto y asignación inicial en una operación autorizada.
  - **Foco de revisión** · Forzar un rechazo de alta y comprobar que no queda un huerto huérfano.

- **RF-014 · Actualizar la ficha de la comunidad**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-083
  - **Implicación de diseño** · Aplicar edición por ámbito y separar información pública de contacto privado.
  - **Foco de revisión** · Actualizar un dato permitido y comparar la ficha de gestión con la pública.

- **RF-018 · Registrar un integrante de la comunidad**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-024
  - **Implicación de diseño** · Representar la relación con la comunidad mediante una pertenencia identificable.
  - **Foco de revisión** · Registrar un integrante y comprobar acceso dentro de su ámbito.

- **RF-019 · Actualizar datos de un integrante**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-045
  - **Implicación de diseño** · Controlar quién modifica campos del integrante y cuáles pueden exponerse.
  - **Foco de revisión** · Actualizar campos autorizados y revisar los omitidos en consultas públicas.

- **RF-020 · Finalizar una pertenencia**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-046
  - **Implicación de diseño** · Finalizar la pertenencia con vigencia y conservar referencias de su participación histórica.
  - **Foco de revisión** · Consultar un aporte anterior tras terminar la relación.

- **RF-021 · Vincular una ficha institucional al huerto**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-006, HU-028
  - **Implicación de diseño** · Vincular una ficha apta con el huerto y conservar la referencia institucional.
  - **Foco de revisión** · Confirmar una selección activa y comprobar la procedencia recuperada.

- **RF-022 · Cambiar la fotografía propia de una especie**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-007
  - **Implicación de diseño** · Actualizar la imagen propia como recurso separado de la ficha institucional.
  - **Foco de revisión** · Cambiar la foto y comparar los datos institucionales antes y después.

- **RF-023 · Impedir al líder editar contenido institucional**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-006, HU-007, HU-Q-17
  - **Implicación de diseño** · Aplicar autorización a la edición institucional y exponer al líder la operación de selección.
  - **Foco de revisión** · Probar una edición institucional bajo la cuenta del líder.

- **RF-024 · Mostrar datos educativos atribuidos**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-011
  - **Implicación de diseño** · Relacionar contenido educativo, versión institucional y fuente visible.
  - **Foco de revisión** · Abrir el detalle público y ubicar la referencia de la información.

- **RF-035 · Confirmar la pertenencia de un participante**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-044
  - **Implicación de diseño** · Resolver la confirmación de vínculo por comunidad y registrar su vigencia.
  - **Foco de revisión** · Comprobar la transición de solicitud a pertenencia confirmada.

- **RF-105 · Incorporar una ficha institucional**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-027
  - **Implicación de diseño** · Permitir alta institucional con fuente y autorización explícita.
  - **Foco de revisión** · Verificar una ficha publicada con procedencia y una solicitud rechazada.

- **RF-106 · Versionar una ficha del catálogo**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-084
  - **Implicación de diseño** · Crear una nueva versión sin sobrescribir la ficha referenciada en registros anteriores.
  - **Foco de revisión** · Consultar un lote previo después de emitir una versión nueva.

- **RF-107 · Desactivar la selección de una ficha**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-085
  - **Implicación de diseño** · Restringir nuevas selecciones de fichas desactivadas y resolver las referencias válidas existentes.
  - **Foco de revisión** · Comparar una vinculación antigua con un intento nuevo después de la desactivación.

- **RF-108 · Consultar las lecciones de Aprender**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-028
  - **Implicación de diseño** · Exponer las lecciones disponibles con su referencia a saberes y prácticas.
  - **Foco de revisión** · Consultar una lección desde el recorrido de aprendizaje.

- **RF-109 · Consultar las fuentes del producto**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-011, HU-028
  - **Implicación de diseño** · Resolver las fuentes publicadas con referencias utilizables para cada contenido.
  - **Foco de revisión** · Seguir la referencia visible desde una ficha o lección.

- **RF-118 · Restringir fichas sin referencia institucional**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-006
  - **Implicación de diseño** · Impedir publicación educativa cuando la ficha carezca de referencia exigida.
  - **Foco de revisión** · Comprobar que una ficha sin fuente no aparece como opción pública.

- **RF-122 · Solicitar vínculo con una comunidad**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-043
  - **Implicación de diseño** · Crear una solicitud vinculada a cuenta y comunidad.
  - **Foco de revisión** · Abrir la solicitud desde la gestión autorizada de la comunidad elegida.

- **RF-129 · Rechazar una selección institucional no disponible**
  - **Responsable técnico** · Catálogo y Aprender.
  - **Historias** · HU-006
  - **Implicación de diseño** · Volver a comprobar disponibilidad de la ficha al confirmar la selección.
  - **Foco de revisión** · Desactivar una ficha entre la consulta y el envío del líder.

- **RF-130 · Conservar la foto de especie ante una sustitución inválida**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-007
  - **Implicación de diseño** · Validar la imagen candidata antes de confirmar su reemplazo.
  - **Foco de revisión** · Enviar un archivo inválido y recuperar la foto vigente.

#### 4.4 Cuenta, autoridad y revisión institucional

- **RF-029 · Iniciar una sesión autorizada**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-001
  - **Implicación de diseño** · Verificar credenciales y crear sesión con la configuración del entorno usado.
  - **Foco de revisión** · Ingresar con una cuenta habilitada y abrir una operación permitida.

- **RF-030 · Rechazar credenciales no admitidas**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-001
  - **Implicación de diseño** · Centralizar el rechazo del inicio de sesión y el control de intentos.
  - **Foco de revisión** · Verificar que un intento rechazado no habilita una operación privada.

- **RF-031 · Invalidar la sesión al salir**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-002
  - **Implicación de diseño** · Invalidar la sesión en el servidor y reflejarlo en la interfaz.
  - **Foco de revisión** · Cerrar sesión y volver a solicitar una consulta privada.

- **RF-032 · Aplicar el permiso por operación y ámbito**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-016, HU-026, HU-041, HU-Q-08
  - **Implicación de diseño** · Evaluar permiso, ámbito y vigencia en cada operación sobre el recurso.
  - **Foco de revisión** · Combinar el mismo perfil con un recurso autorizado y uno fuera de alcance.

- **RF-033 · Registrar la autorización del líder**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-022
  - **Implicación de diseño** · Registrar la autorización emitida para la persona elegida por la comunidad, con referencia, ámbito y vigencia.
  - **Foco de revisión** · Consultar a qué persona y ámbito habilitó la autorización y quién la registró.

- **RF-034 · Revocar una asignación de liderazgo**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-022, HU-089
  - **Implicación de diseño** · Consultar la vigencia de la autorización en cada uso de una sesión existente.
  - **Foco de revisión** · Revocar la asignación durante una sesión y repetir una operación de gestión.

- **RF-036 · Consultar un expediente institucional**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-026
  - **Implicación de diseño** · Componer el expediente digital con datos y respaldos vinculados a la revisión y al ámbito institucional.
  - **Foco de revisión** · Abrir el expediente y sus respaldos desde una cuenta facultada y repetir desde un ámbito ajeno.

- **RF-086 · Consultar la gestión del huerto asignado**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-041
  - **Implicación de diseño** · Resolver el panel privado desde la asignación vigente, incluso mientras el huerto esté en borrador o en revisión.
  - **Foco de revisión** · Abrir la gestión antes de la publicación y comparar el acceso al huerto asignado con uno ajeno.

- **RF-087 · Registrar una cuenta de participante**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-021
  - **Implicación de diseño** · Crear una cuenta de participante con sus constancias en la operación de registro.
  - **Foco de revisión** · Completar el registro y comprobar el perfil inicial.

- **RF-088 · Conservar las aceptaciones del registro**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-021
  - **Implicación de diseño** · Persistir cada aceptación con documento, versión, cuenta e instante.
  - **Foco de revisión** · Recuperar las tres constancias asociadas al registro.

- **RF-089 · Rechazar el registro sin una aceptación**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-021
  - **Implicación de diseño** · Exigir las tres decisiones de aceptación antes de confirmar la cuenta.
  - **Foco de revisión** · Omitir cada aceptación por separado y comprobar que no se confirma el registro.

- **RF-090 · Enviar el huerto a revisión del MSP**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-047
  - **Implicación de diseño** · Recibir en la aplicación la ficha y sus respaldos, y vincular la solicitud a la revisión vigente del huerto.
  - **Foco de revisión** · Abrir el expediente desde la cuenta del representante y comprobar qué versión y respaldos se enviaron.

- **RF-091 · Validar la revisión vigente del huerto**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-048
  - **Implicación de diseño** · Registrar la decisión del representante facultado sobre el expediente enviado tras comprobar ámbito y vigencia.
  - **Foco de revisión** · Confirmar que la decisión habilita la publicación y que la ficha aparece en público cuando el líder publica.

- **RF-092 · Observar una solicitud de huerto**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-049
  - **Implicación de diseño** · Guardar observación, motivo y revisión del expediente.
  - **Foco de revisión** · Verificar que el líder puede consultar la observación de su huerto.

- **RF-093 · Retirar una publicación sin validación vigente**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-003, HU-036, HU-051
  - **Implicación de diseño** · Aplicar la pérdida de visibilidad del huerto a los consumidores públicos desde el mismo cambio.
  - **Foco de revisión** · Consultar marcador, ficha y ranking después de modificar o revocar.

- **RF-094 · Conservar la decisión institucional sobre un respaldo**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-052, HU-053, HU-054
  - **Implicación de diseño** · Registrar la decisión con actor, instante y versiones exactas del respaldo.
  - **Foco de revisión** · Consultar la decisión y comprobar qué evidencias fueron revisadas.

- **RF-095 · Rechazar una revisión institucional desactualizada**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-048, HU-052
  - **Implicación de diseño** · Exigir que la revisión esperada siga vigente al decidir.
  - **Foco de revisión** · Enviar una decisión sobre una versión superada y comprobar MSG-34 y el estado conservado.

- **RF-125 · Solicitar una aceptación actualizada**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-021
  - **Implicación de diseño** · Comprobar la aceptación de la versión vigente al ejecutar la función restringida.
  - **Foco de revisión** · Cambiar la versión exigida y comprobar el nuevo consentimiento requerido.

- **RF-135 · Reenviar una solicitud observada**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-050
  - **Implicación de diseño** · Crear un envío de la revisión subsanada y preservar observaciones de las versiones anteriores.
  - **Foco de revisión** · Consultar la nueva revisión y reconstruir la observación previa.

- **RF-142 · Bloquear la publicación sin revisión vigente**
  - **Responsable técnico** · Comunidad y huerto.
  - **Historias** · HU-005
  - **Implicación de diseño** · Verificar revisión institucional vigente en la propia transacción de publicar.
  - **Foco de revisión** · Intentar publicar con datos válidos y sin revisión vigente.

- **RF-146 · Registrar la revocación de una revisión del huerto**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-051
  - **Implicación de diseño** · Registrar revocación de la revisión exacta, con actor, ámbito, motivo e instante.
  - **Foco de revisión** · Revocar dentro del ámbito y recuperar la decisión y su efecto público.

- **RF-150 · Presentar el respaldo reportado para revisión institucional**
  - **Responsable técnico** · Revisión institucional.
  - **Historias** · HU-026
  - **Implicación de diseño** · Componer la bandeja a partir del respaldo reportado y sus versiones exactas.
  - **Foco de revisión** · Consultar el expediente pendiente desde el ámbito habilitado.

#### 4.5 Ciclo, calendario y lista de chequeo

- **RF-028 · Atribuir la participación en una actividad**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-035
  - **Implicación de diseño** · Identificar al participante y su pertenencia para registrar una atribución trazable.
  - **Foco de revisión** · Revisar una atribución válida y otra procedente de un ámbito distinto.

- **RF-037 · Registrar una siembra con evidencia**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Coordinar hecho, revisión inicial y foto válida en la misma operación.
  - **Foco de revisión** · Verificar que la siembra confirmada aparece con evidencia recuperable.

- **RF-038 · Rechazar una fotografía de actividad inválida**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-014, HU-016, HU-029
  - **Implicación de diseño** · Validar el contenido real, los límites y el tipo de archivo en el servidor.
  - **Foco de revisión** · Rechazar una foto inválida conservando los datos válidos del formulario.

- **RF-039 · Reconocer un reenvío idéntico**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014, HU-016
  - **Implicación de diseño** · Relacionar clave, huella y resultado con la misma intención de escritura.
  - **Foco de revisión** · Repetir los mismos datos y verificar una sola actividad.

- **RF-040 · Conservar el último registro completo si falla el guardado**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Usar una transacción al cambiar la revisión vigente y asociar la evidencia.
  - **Foco de revisión** · Provocar un rechazo antes de confirmar y recuperar la revisión previa.

- **RF-041 · Consultar la bitácora del huerto**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-017
  - **Implicación de diseño** · Entregar la bitácora por huerto y alcance autorizado, con acceso a cada hecho visible.
  - **Foco de revisión** · Comparar la misma consulta entre dos ámbitos.

- **RF-042 · Crear una revisión al corregir un hecho**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-016
  - **Implicación de diseño** · Crear una revisión enlazada a la anterior y controlar cuál está vigente.
  - **Foco de revisión** · Corregir un hecho y recuperar ambas versiones en el historial.

- **RF-043 · Rechazar una corrección sin motivo**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-016
  - **Implicación de diseño** · Validar el motivo antes de persistir la revisión nueva.
  - **Foco de revisión** · Enviar una corrección sin motivo y comprobar que el historial permanece igual.

- **RF-044 · Determinar la fase del hecho**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-015
  - **Implicación de diseño** · Obtener la fase a partir del instante y la zona del huerto.
  - **Foco de revisión** · Comparar resultados controlados en zonas horarias diferentes.

- **RF-045 · Explicar el resultado lunar**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-015
  - **Implicación de diseño** · Exponer el resultado y la regla pertinente junto a la condición calculada.
  - **Foco de revisión** · Consultar casos conforme, no conforme o pendiente según los datos de prueba.

- **RF-046 · Reevaluar una actividad corregida**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-015, HU-016, HU-066
  - **Implicación de diseño** · Aplicar las evaluaciones dependientes a la nueva versión del hecho.
  - **Foco de revisión** · Corregir una fecha y contrastar la condición vigente y la versión anterior.

- **RF-047 · Evaluar las condiciones aplicables a la labor**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-015, HU-030, HU-031
  - **Implicación de diseño** · Seleccionar controles de dominio por tipo de labor y versión de regla.
  - **Foco de revisión** · Comparar una labor sujeta a una regla lunar con una labor sin esa condición.

- **RF-048 · Registrar la preparación del espacio**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-029
  - **Implicación de diseño** · Registrar preparación con ámbito de zona, evidencia y campos de su etapa.
  - **Foco de revisión** · Recuperar la preparación y su evaluación antes de vincular una siembra.

- **RF-049 · Documentar el ritual y la técnica de siembra**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Conservar ritual y técnica en los datos de etapa de la siembra.
  - **Foco de revisión** · Consultar la práctica, la modalidad y la evidencia de un registro identificado.

- **RF-050 · Registrar señalética del cultivo**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-012, HU-042
  - **Implicación de diseño** · Vincular la señalética con el cultivo para mantener su trazabilidad.
  - **Foco de revisión** · Consultar su evidencia desde la ficha de actividad correspondiente.

- **RF-051 · Registrar un cuidado del cultivo**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-076
  - **Implicación de diseño** · Registrar el tipo de cuidado y la referencia del cultivo del mismo huerto.
  - **Foco de revisión** · Consultar distintos cuidados en la bitácora del cultivo.

- **RF-052 · Documentar el baño previo del cultivo**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-077
  - **Implicación de diseño** · Conservar el baño previo como hecho referenciable desde la cosecha.
  - **Foco de revisión** · Consultar la fecha y su relación con el cultivo cosechado.

- **RF-053 · Registrar la cosecha del cultivo**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-030
  - **Implicación de diseño** · Registrar la parte recolectada y las referencias necesarias para evaluar la cosecha.
  - **Foco de revisión** · Comparar una cosecha de hojas con otra de raíces en fechas controladas.

- **RF-054 · Registrar la limpieza de la cosecha**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-079
  - **Implicación de diseño** · Guardar la limpieza vinculada con la cosecha que le dio origen.
  - **Foco de revisión** · Rechazar o impedir una asociación con una cosecha de otro ámbito.

- **RF-055 · Registrar un lote empacado**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-081
  - **Implicación de diseño** · Coordinar la referencia del empaquetado con la creación del lote en bodega.
  - **Foco de revisión** · Verificar que el lote recupera su origen desde el registro de la actividad.

- **RF-056 · Consultar el calendario de hechos**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-032
  - **Implicación de diseño** · Proyectar hechos por fecha local y mantener acceso al detalle autorizado.
  - **Foco de revisión** · Abrir un período con hechos realizados y labores planificadas por separado.

- **RF-057 · Consultar la historia visual publicada**
  - **Responsable técnico** · Consulta pública e interfaz.
  - **Historias** · HU-055
  - **Implicación de diseño** · Componer la galería desde autorizaciones de fotos vigentes en huertos publicables.
  - **Foco de revisión** · Comparar una foto autorizada con otra privada o histórica.

- **RF-058 · Adjuntar un clip a una actividad**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-057
  - **Implicación de diseño** · Separar la carga del clip de la foto y validar contenido, límites y ámbito.
  - **Foco de revisión** · Comprobar aceptación y rechazo del archivo con P-V2-08-05701.

- **RF-083 · Mostrar un aviso de actividad planificada**
  - **Responsable técnico** · Agenda y avisos.
  - **Historias** · HU-058
  - **Implicación de diseño** · Calcular el aviso interno sobre el plan vigente y el destinatario autorizado.
  - **Foco de revisión** · Consultar la bandeja antes y desde la fecha del aviso con P-V2-08-05801.

- **RF-084 · Consultar el calendario lunar**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-019
  - **Implicación de diseño** · Conservar el calendario que usa referencias astronómicas y la zona seleccionada.
  - **Foco de revisión** · Verificar los 30 días iniciales y un cambio de zona o período.

- **RF-085 · Resaltar fechas para una labor**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-020
  - **Implicación de diseño** · Aplicar el criterio de la labor a las fechas que se presentan como referencia.
  - **Foco de revisión** · Cambiar el filtro y contrastar el resaltado con una fase de prueba.

- **RF-096 · Confirmar una actividad con evidencia**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-029, HU-030, HU-076, HU-077, HU-079, HU-080, HU-081
  - **Implicación de diseño** · Confirmar etapa, fecha, ámbito, versión del checklist y foto como unidad del registro.
  - **Foco de revisión** · Comprobar que el hecho almacenado recupera todos sus datos.

- **RF-097 · Rechazar un hecho futuro**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014, HU-016
  - **Implicación de diseño** · Comparar la fecha del hecho con el reloj del servidor y la zona del huerto.
  - **Foco de revisión** · Intentar confirmar una actividad futura con el reloj de prueba fijado.

- **RF-098 · Rechazar un hecho en un cultivo no asignado**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Validar el cultivo contra el ámbito del actor y del huerto del hecho.
  - **Foco de revisión** · Presentar un cultivo ajeno y comprobar que el registro no cambia.

- **RF-099 · Registrar la revisión del checklist**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-031
  - **Implicación de diseño** · Guardar el resultado y motivo de cada ítem asociado a revisión y regla.
  - **Foco de revisión** · Omitir un motivo obligatorio y comprobar que la revisión previa continúa vigente.

- **RF-100 · Comparar fotos de avance del mismo cultivo**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-082
  - **Implicación de diseño** · Comparar fotos de un mismo cultivo a partir de sus fechas y revisiones autorizadas.
  - **Foco de revisión** · Comparar dos fotos del cultivo y verificar el rechazo de una ajena.

- **RF-101 · Relacionar la siembra con su preparación**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-015
  - **Implicación de diseño** · Vincular la siembra con la preparación compatible y trazable de origen.
  - **Foco de revisión** · Abrir ambas actividades y comprobar que la relación permanece visible.

- **RF-102 · Registrar el secado de la cosecha**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-080
  - **Implicación de diseño** · Registrar el secado como etapa vinculada a la cosecha.
  - **Foco de revisión** · Recuperar sus fechas y evidencia desde el origen.

- **RF-117 · Rechazar un período lunar no disponible**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-019
  - **Implicación de diseño** · Acotar las consultas a períodos que el componente puede calcular.
  - **Foco de revisión** · Solicitar un período fuera del rango y comprobar su respuesta explicada.

- **RF-119 · Rechazar el reenvío con datos diferentes**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Rechazar la misma clave con una huella distinta y conservar el resultado original.
  - **Foco de revisión** · Reenviar la clave con datos modificados y revisar que no se cambie el hecho.

- **RF-120 · Rechazar una corrección sobre una revisión superada**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-016
  - **Implicación de diseño** · Comprobar la versión esperada antes de confirmar la corrección.
  - **Foco de revisión** · Usar una versión superada después de otra corrección exitosa.

- **RF-121 · Consultar las revisiones de un hecho**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-017
  - **Implicación de diseño** · Resolver historial por ID y controlar el alcance del usuario.
  - **Foco de revisión** · Comparar la revisión vigente, las previas y sus permisos de consulta.

- **RF-127 · Autorizar una fotografía para la galería pública**
  - **Responsable técnico** · Evidencias.
  - **Historias** · HU-056
  - **Implicación de diseño** · Versionar el alcance de autorización de una foto publicable y validar el estado del huerto.
  - **Foco de revisión** · Publicar una foto vigente y comprobar que sus revisiones previas siguen restringidas.

- **RF-133 · Conservar un hecho con evaluación no conforme**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-015
  - **Implicación de diseño** · Guardar un hecho válido con su evaluación no conforme y separar su acreditación.
  - **Foco de revisión** · Confirmar el hecho y comprobar que se conserva sin recompensa indebida.

- **RF-134 · Recuperar una operación con respuesta incierta**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Reusar la identificación de operación para recuperar un resultado incierto.
  - **Foco de revisión** · Interrumpir la respuesta y repetir la consulta o envío con la misma identidad.

- **RF-140 · Distinguir un nuevo registro de un reintento**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-014
  - **Implicación de diseño** · Asignar una clave nueva a una intención nueva y conservar la anterior en los reintentos.
  - **Foco de revisión** · Comparar dos envíos deliberadamente distintos con una repetición del primero.

- **RF-144 · Planificar un trabajo del huerto**
  - **Responsable técnico** · Agenda y avisos.
  - **Historias** · HU-059
  - **Implicación de diseño** · Guardar fecha futura en la zona del huerto con su identidad de planificación.
  - **Foco de revisión** · Comprobar que aparece como Planificada con P-V2-08-05901.

- **RF-156 · Registrar el ritual de gratitud**
  - **Responsable técnico** · Ciclo agrícola.
  - **Historias** · HU-078
  - **Implicación de diseño** · Referenciar la cosecha desde la declaración y evidencia del ritual de gratitud.
  - **Foco de revisión** · Consultar fecha, evidencia y cosecha asociada al ritual.

- **RF-157 · Aplicar la regla lunar de preparación**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-029
  - **Implicación de diseño** · Resolver la regla de preparación con resultado conforme, no conforme o pendiente.
  - **Foco de revisión** · Usar fases controladas y comprobar MSG-51, MSG-52 y MSG-53.

- **RF-160 · Aplicar la regla lunar de cosecha**
  - **Responsable técnico** · Calendario y reglas lunares.
  - **Historias** · HU-030
  - **Implicación de diseño** · Seleccionar la regla de cosecha por parte recolectada y fase, conservando su versión.
  - **Foco de revisión** · Probar hojas, raíces o semillas y fase indeterminada según el Anexo A.

#### 4.6 Bodega y lotes

- **RF-059 · Registrar un espacio de bodega**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-033
  - **Implicación de diseño** · Crear un espacio bajo el huerto autorizado con identidad propia.
  - **Foco de revisión** · Gestionar los espacios de dos huertos sin mezclar sus recursos.

- **RF-060 · Registrar un recurso almacenado**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-060
  - **Implicación de diseño** · Catalogar el recurso y su unidad dentro del inventario autorizado.
  - **Foco de revisión** · Registrar un recurso y abrirlo desde el inventario del huerto.

- **RF-061 · Registrar condiciones declaradas del espacio**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-033
  - **Implicación de diseño** · Guardar condiciones como datos declarados del espacio.
  - **Foco de revisión** · Modificar un dato permitido y comprobar la procedencia de la declaración.

- **RF-062 · Asignar un lote a su ubicación**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-062
  - **Implicación de diseño** · Comprobar que lote y espacio pertenezcan al ámbito que gestiona el líder.
  - **Foco de revisión** · Asignar una ubicación apta y rechazar una de un huerto distinto.

- **RF-063 · Mostrar existencias por unidad**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-061
  - **Implicación de diseño** · Agrupar cantidades por recurso y unidad registrada.
  - **Foco de revisión** · Consultar dos unidades y verificar que no se agregan entre sí.

- **RF-064 · Registrar un movimiento de bodega**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-061
  - **Implicación de diseño** · Aplicar movimiento y cambio de existencia en una transacción.
  - **Foco de revisión** · Verificar el rastro del movimiento y el saldo posterior.

- **RF-065 · Mostrar la caducidad informada del lote**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-063
  - **Implicación de diseño** · Mantener la fecha informada referenciada al lote.
  - **Foco de revisión** · Consultar lotes con y sin fecha informada.

- **RF-103 · Mostrar la etiqueta con la referencia del lote**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-063
  - **Implicación de diseño** · Componer la etiqueta desde el lote y la versión institucional utilizada.
  - **Foco de revisión** · Comprobar que la referencia de origen permanece en una etiqueta histórica.

- **RF-104 · Rechazar una salida superior a las existencias**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-061
  - **Implicación de diseño** · Validar saldo disponible al confirmar la salida dentro de la transacción.
  - **Foco de revisión** · Ejecutar dos salidas concurrentes que superan en conjunto el saldo.

- **RF-124 · Rechazar un movimiento con cantidad o unidad inválida**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-061
  - **Implicación de diseño** · Validar cantidad positiva y unidad compatible con el recurso.
  - **Foco de revisión** · Enviar cantidades y unidades rechazables y revisar el saldo previo.

- **RF-147 · Evitar movimientos duplicados de bodega**
  - **Responsable técnico** · Bodega.
  - **Historias** · HU-061
  - **Implicación de diseño** · Mantener unicidad de una operación de inventario y asociar su resultado.
  - **Foco de revisión** · Reenviar el movimiento confirmado y comprobar que el saldo cambia una sola vez.

#### 4.7 Juego, progreso y ranking

- **RF-066 · Mostrar el reto Documentación lunar**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-018
  - **Implicación de diseño** · Conservar la lectura pública del reto heredado con su criterio documentado.
  - **Foco de revisión** · Abrir el reto sobre un huerto publicado y verificar su explicación.

- **RF-067 · Mostrar la insignia comunitaria heredada**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-018
  - **Implicación de diseño** · Derivar la insignia de siembras vigentes con foto y condición elegible.
  - **Foco de revisión** · Verificar el caso con una siembra respaldada y el caso sin respaldo.

- **RF-068 · Actualizar la vigencia de la insignia heredada**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-018
  - **Implicación de diseño** · Consultar o recalcular la elegibilidad de la insignia al cambiar la revisión que la sustenta.
  - **Foco de revisión** · Corregir la siembra vigente y contrastar el resultado anterior y el actual.

- **RF-069 · Presentar las condiciones de una misión**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-028, HU-034
  - **Implicación de diseño** · Leer las condiciones desde la versión de campaña aplicable.
  - **Foco de revisión** · Verificar que la interfaz informa prácticas y condiciones de una misión.

- **RF-070 · Reflejar el puntaje reportado por huerto**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-035, HU-066, HU-087
  - **Implicación de diseño** · Calcular el tablero privado de acuerdo con la confirmación del líder.
  - **Foco de revisión** · Confirmar un respaldo y consultar el puntaje privado antes de una decisión MSP.

- **RF-071 · Determinar el nivel del participante**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-037
  - **Implicación de diseño** · Derivar el nivel de reconocimientos personales vigentes y reglas aplicables.
  - **Foco de revisión** · Comparar dos participantes con acreditaciones diferentes.

- **RF-072 · Reconocer un talento del participante**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-069
  - **Implicación de diseño** · Relacionar un talento con la versión de la regla y su evidencia.
  - **Foco de revisión** · Consultar el reconocimiento y la condición que lo sustenta.

- **RF-073 · Clasificar comunidades por sus logros**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-068
  - **Implicación de diseño** · Clasificar comunidades con los huertos elegibles según la regla vigente.
  - **Foco de revisión** · Usar una comunidad con varios huertos para validar su posición.

- **RF-074 · Rectificar el puntaje público al corregir el respaldo**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-066
  - **Implicación de diseño** · Revisar elegibilidad pública de un respaldo cuando se corrige evidencia determinante.
  - **Foco de revisión** · Comparar ranking y ajuste antes y después de la corrección.

- **RF-075 · Consultar el progreso personal**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-037
  - **Implicación de diseño** · Construir la vista personal para el usuario autenticado y su ámbito.
  - **Foco de revisión** · Consultar avances de dos participantes y comprobar su separación.

- **RF-110 · Iniciar una misión**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-034
  - **Implicación de diseño** · Registrar la participación inicial dentro de la misión y campaña aplicables.
  - **Foco de revisión** · Iniciar una misión y verificar su estado en el tablero.

- **RF-111 · Devolver retroalimentación en la actividad educativa**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-064
  - **Implicación de diseño** · Evaluar la actividad educativa desde reglas de la misión y producir respuesta al participante.
  - **Foco de revisión** · Contrastar una respuesta esperada y otra que exige retroalimentación.

- **RF-112 · Mostrar el ranking de huertos**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-036
  - **Implicación de diseño** · Exponer una vista paginada de huertos elegibles según período y orden definido.
  - **Foco de revisión** · Comparar el orden con los datos de ranking fijados por la ERS.

- **RF-113 · Incorporar al ranking un hito verificado**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-052
  - **Implicación de diseño** · Incorporar una recompensa pública única tras validación del respaldo vigente.
  - **Foco de revisión** · Verificar el mismo hito con dos respaldos admisibles.

- **RF-114 · Conservar la recompensa pública con otro respaldo verificado**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-066
  - **Implicación de diseño** · Revisar los respaldos alternativos antes de retirar puntos públicos.
  - **Foco de revisión** · Invalidar uno y comprobar que la recompensa subsiste con otro vigente y verificado.

- **RF-123 · Acreditar la contribución personal a una misión**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-086
  - **Implicación de diseño** · Vincular la acreditación personal con la evidencia y la confirmación correspondientes.
  - **Foco de revisión** · Comprobar el tablero personal tras acreditar una contribución.

- **RF-128 · Explicar un ajuste en el ranking público**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-053, HU-054, HU-067
  - **Implicación de diseño** · Registrar y proyectar un resumen público de variación con la regla usada.
  - **Foco de revisión** · Comparar puntos anterior y actual sin exponer datos del expediente.

- **RF-136 · Mostrar el avance y la acción siguiente**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-034
  - **Implicación de diseño** · Calcular el paso siguiente a partir del estado y controles de la misión.
  - **Foco de revisión** · Consultar el tablero antes y después de cumplir una condición.

- **RF-137 · Aplicar el período a la elegibilidad del hito**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-035
  - **Implicación de diseño** · Evaluar la fecha del hecho determinante contra los límites de la campaña.
  - **Foco de revisión** · Usar un hecho fuera del período y comprobar que se conserva sin recompensa.

- **RF-138 · Reevaluar un talento al cambiar su respaldo**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-069
  - **Implicación de diseño** · Revisar la vigencia del reconocimiento personal cuando cambia su evidencia.
  - **Foco de revisión** · Corregir un respaldo y comprobar la situación del talento.

- **RF-143 · Impedir la acreditación con controles pendientes**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-031, HU-035
  - **Implicación de diseño** · Separar confirmación de un hecho de la acreditación, que exige controles completos.
  - **Foco de revisión** · Intentar acreditar con un ítem pendiente y comprobar el hecho conservado.

- **RF-145 · Suspender la recompensa reportada después de una corrección**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-066
  - **Implicación de diseño** · Retirar la recompensa privada cuando ningún respaldo conserva las condiciones revisadas.
  - **Foco de revisión** · Comparar los puntos tras corregir el último respaldo válido.

- **RF-148 · Solicitar el reconocimiento de una contribución a una misión**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-065
  - **Implicación de diseño** · Registrar solicitud de reconocimiento con participante, misión, huerto y campaña.
  - **Foco de revisión** · Consultar la solicitud pendiente desde la bandeja del líder autorizado.

- **RF-149 · Rectificar la acreditación personal**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-086
  - **Implicación de diseño** · Revisar por separado la acreditación personal cuando pierde evidencia elegible.
  - **Foco de revisión** · Corregir el respaldo de un participante y verificar el ajuste correspondiente.

- **RF-153 · Mostrar los reconocimientos de una misión**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-037
  - **Implicación de diseño** · Exponer reconocimientos vigentes de la campaña con su condición acreditada.
  - **Foco de revisión** · Consultar el tablero de un participante con reconocimiento activo.

- **RF-154 · Rectificar la recompensa pública por decisión del MSP**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-053, HU-054
  - **Implicación de diseño** · Excluir una verificación observada o revocada desde la primera lectura pública posterior.
  - **Foco de revisión** · Comparar el ranking inmediatamente después de la decisión.

- **RF-155 · Mostrar el detalle del ajuste al responsable del huerto**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-087
  - **Implicación de diseño** · Separar el detalle privado del ajuste del resumen público.
  - **Foco de revisión** · Consultar como responsable autorizado y contrastar con la vista pública.

- **RF-159 · Recuperar la acreditación reportada después de una corrección**
  - **Responsable técnico** · Juego y ranking.
  - **Historias** · HU-088
  - **Implicación de diseño** · Restituir una sola acreditación privada tras confirmar un respaldo elegible nuevo.
  - **Foco de revisión** · Reconfirmar después de corregir y comparar con la espera de verificación pública.

#### 4.8 Foro y moderación

- **RF-076 · Consultar el foro publicado**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-070
  - **Implicación de diseño** · Servir temas y respuestas desde la versión aprobada para publicación.
  - **Foco de revisión** · Comparar un tema abierto al público con una versión privada.

- **RF-077 · Proponer un tema en el foro**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-038
  - **Implicación de diseño** · Guardar la propuesta como versión pendiente vinculada a autor y comunidad.
  - **Foco de revisión** · Enviar un tema y abrir la bandeja de quien debe revisarlo.

- **RF-078 · Proponer una respuesta en el foro**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-071
  - **Implicación de diseño** · Vincular la respuesta al tema correspondiente y preservar sus permisos.
  - **Foco de revisión** · Proponer una respuesta en un tema y comprobar su estado inicial.

- **RF-079 · Aprobar un aporte comunitario**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-039
  - **Implicación de diseño** · Verificar que el líder pueda revisar versiones de la comunidad autora.
  - **Foco de revisión** · Aprobar un aporte autorizado y comprobar la versión publicada.

- **RF-080 · Retirar un aporte del foro**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-075
  - **Implicación de diseño** · Aplicar el retiro dentro del ámbito del moderador y registrar el motivo.
  - **Foco de revisión** · Después de retirar, consultar el tema y sus respuestas públicas.

- **RF-081 · Mostrar las reglas del foro**
  - **Responsable técnico** · Identidad y acceso.
  - **Historias** · HU-070
  - **Implicación de diseño** · Entregar las reglas vigentes con una identidad de versión rastreable.
  - **Foco de revisión** · Comparar el texto presentado con la referencia de aceptación.

- **RF-082 · Enviar a revisión una edición del foro**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-074
  - **Implicación de diseño** · Crear una versión pendiente al editar un aporte con versión pública vigente.
  - **Foco de revisión** · Consultar la vista pública y la vista de revisión durante el cambio.

- **RF-115 · Rechazar un aporte del foro**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-073
  - **Implicación de diseño** · Registrar motivo y mantener la versión rechazada fuera de la consulta pública.
  - **Foco de revisión** · Consultar el estado como autor y comprobar su ausencia en la vista pública.

- **RF-139 · Registrar el rechazo de una indicación medicinal sin respaldo**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-073
  - **Implicación de diseño** · Permitir registrar la causa de rechazo por indicación sin respaldo institucional.
  - **Foco de revisión** · Consultar el motivo autorizado y comprobar que el aporte sigue privado.

- **RF-152 · Consultar el estado de un aporte propio**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-072
  - **Implicación de diseño** · Construir la vista del autor desde sus versiones y decisiones autorizadas.
  - **Foco de revisión** · Abrir el historial de un aporte rechazado desde su cuenta.

- **RF-158 · Retirar indicaciones medicinales ya publicadas que carecen de respaldo**
  - **Responsable técnico** · Foro.
  - **Historias** · HU-075
  - **Implicación de diseño** · Aplicar retiro motivado por indicación sin respaldo y ocultar las respuestas dependientes.
  - **Foco de revisión** · Consultar el hilo retirado desde público y la decisión desde moderación.

#### 4.9 Continuidad de los datos

- **RF-126 · Conservar los datos de V1 al actualizar**
  - **Responsable técnico** · Persistencia y despliegue.
  - **Historias** · HU-040, HU-Q-16
  - **Implicación de diseño** · Aplicar migraciones aditivas y comprobar relaciones e identificadores de origen.
  - **Foco de revisión** · Migrar una copia con huertos, fotos e historial y comparar registros de control.

### 5. Trazabilidad no funcional

Los requisitos funcionales se trazan en la sección 4. Esta sección traza la parte no funcional: los requisitos de calidad del Anexo B, las historias de calidad del Anexo A y las restricciones transversales de la ERS. Cada requisito de calidad pertenece a una subcaracterística de ISO/IEC 25010:2023, cuya prioridad está en la [línea base, sección 1.4.1](#141-prioridad-de-las-características-escala-de-1-a-5).

#### 5.1 Requisitos de calidad

RC-I2-01 es el criterio de salida de completitud. RC-I2-02, RC-I2-03 y RC-I2-06 se comprueban dentro de los recorridos funcionales, por eso los trazan historias funcionales. Los demás los trazan historias de calidad (HU-Q).

- **RC-I2-01 · Completitud** · Adecuación funcional · completitud funcional
  - **Historias** · Criterio de salida: cada recorrido funcional aprobado con su historia, criterio y caso ejecutado.
  - **Mecanismo de diseño** · La matriz ampliada liga las capacidades a dueños de componente. [Detalle](#rc-i2-01--completitud)
  - **Foco de revisión** · Revisar cada recorrido funcional acordado junto a su HU, CA, caso de prueba y resultado ejecutado.

- **RC-I2-02 · Correctitud** · Adecuación funcional · correctitud funcional
  - **Historias** · Funcionales: HU-015, HU-029, HU-030, HU-036, HU-048, HU-051, HU-052, HU-053, HU-054, HU-061, HU-066, HU-068, HU-088
  - **Mecanismo de diseño** · Las decisiones de fase, acceso, puntuación y saldo se resuelven en servicios propietarios y comparten las mismas reglas con sus consumidores. [Detalle](#rc-i2-02--correctitud)
  - **Foco de revisión** · Ejecutar los escenarios de referencia del Anexo B y comparar su resultado observable.

- **RC-I2-03 · Pertinencia y contexto** · Adecuación funcional · pertinencia funcional y capacidad de interacción · reconocibilidad de la adecuación
  - **Historias** · Funcionales: HU-011, HU-012, HU-013, HU-028, HU-034
  - **Mecanismo de diseño** · Los enlaces de mapa, ficha, visor y misiones transportan la identidad estable del objeto que inició el recorrido. [Detalle](#rc-i2-03--pertinencia-y-contexto)
  - **Foco de revisión** · Abrir ficha, escena, zona y lección desde su selección original y volver al mismo contexto.

- **RC-I2-04 · Tiempo de consulta y escena** · Eficiencia en el desempeño · comportamiento temporal
  - **Historias** · HU-Q-01, HU-Q-02
  - **Mecanismo de diseño** · Cargas de datos diferenciadas, paginación de listas y separación de recursos del visor. [Detalle](#rc-i2-04--tiempo-de-consulta-y-escena)
  - **Foco de revisión** · En el perfil Q2, medir 100 cargas textuales y 30 aperturas en frío de la escena en el celular físico acordado.

- **RC-I2-05 · Recursos iniciales** · Eficiencia en el desempeño · utilización de recursos
  - **Historias** · HU-Q-21 · funcionales: HU-010
  - **Mecanismo de diseño** · Compilación de producción y módulos de escena y contenido multimedia activados según la ruta o acción. [Detalle](#rc-i2-05--recursos-iniciales)
  - **Foco de revisión** · Medir una apertura directa con caché vacía bajo Q2.

- **RC-I2-06 · Avance y acción de aprendizaje** · Capacidad de interacción · involucramiento del usuario, capacidad de aprendizaje y autodescriptividad
  - **Historias** · Funcionales: HU-034, HU-035, HU-037, HU-064, HU-067, HU-087
  - **Mecanismo de diseño** · El tablero lee condiciones de la campaña, el paso actual y el paso siguiente junto al progreso. [Detalle](#rc-i2-06--avance-y-acción-de-aprendizaje)
  - **Foco de revisión** · Revisar en cada misión prevista el propósito, requisitos, recompensa, progreso y acción.

- **RC-I2-07 · Operación de recorridos** · Capacidad de interacción · facilidad de operación
  - **Historias** · HU-Q-06, HU-Q-20 · funcionales: HU-012
  - **Mecanismo de diseño** · Las acciones críticas usan controles accesibles para consulta, gestión y revisión. [Detalle](#rc-i2-07--operación-de-recorridos)
  - **Foco de revisión** · Completar consulta, registro, misión y revisión en las combinaciones acordadas.

- **RC-I2-08 · Errores y recuperación** · Capacidad de interacción · protección contra errores de usuario, asistencia al usuario y autodescriptividad
  - **Historias** · HU-Q-07 · funcionales: HU-014, HU-016, HU-021, HU-052, HU-061
  - **Mecanismo de diseño** · El cliente conserva valores válidos y la identidad de intención. [Detalle](#rc-i2-08--errores-y-recuperación)
  - **Foco de revisión** · Repetir el envío identificado tras una respuesta interrumpida.

- **RC-I2-09 · Inclusividad** · Capacidad de interacción · inclusividad
  - **Historias** · HU-Q-06, HU-Q-19 · funcionales: HU-010, HU-012, HU-042
  - **Mecanismo de diseño** · Estado y acción con texto además de iconografía. [Detalle](#rc-i2-09--inclusividad)
  - **Foco de revisión** · Revisar teclado y foco visible, texto al 200 %, funcionamiento a 360 y 1280 px CSS, contraste de texto normal de al menos 4,5:1 y opciones equivalentes de consulta.

- **RC-I2-10 · Ausencia de fallos en recorridos** · Fiabilidad · ausencia de fallos y tolerancia a fallos
  - **Historias** · HU-Q-03
  - **Mecanismo de diseño** · Operaciones completas en transacciones apropiadas y estados explícitos para recursos externos. [Detalle](#rc-i2-10--ausencia-de-fallos-en-recorridos)
  - **Foco de revisión** · Ejecutar diez veces cada recorrido previsto, con las variantes de degradación de mapa y escena.

- **RC-I2-11 · Disponibilidad de la evaluación** · Fiabilidad · disponibilidad
  - **Historias** · HU-Q-04
  - **Mecanismo de diseño** · Un candidato identificable en HTTPS y una consulta de referencia que permita comprobar contenido y tiempo de respuesta desde fuera. [Detalle](#rc-i2-11--disponibilidad-de-la-evaluación)
  - **Foco de revisión** · Medir cada cinco minutos durante las 48 horas anteriores a la entrega.

- **RC-I2-12 · Copia y restauración** · Fiabilidad · capacidad de recuperación
  - **Historias** · HU-Q-05
  - **Mecanismo de diseño** · Respaldo de la base con datos, relaciones, historial y objetos binarios. [Detalle](#rc-i2-12--copia-y-restauración)
  - **Foco de revisión** · Usar una copia de hasta 24 horas y restablecer consulta y gestión dentro de cuatro horas de un incidente simulado.

- **RC-I2-13 · Acceso a datos y HTTPS** · Seguridad · confidencialidad
  - **Historias** · HU-Q-08 · funcionales: HU-011, HU-018, HU-055
  - **Mecanismo de diseño** · HTTPS, autorización por recurso y proyecciones públicas de campos explícitos. [Detalle](#rc-i2-13--acceso-a-datos-y-https)
  - **Foco de revisión** · Comprobar certificado, cookies y datos de respuesta por rol.

- **RC-I2-14 · Integridad** · Seguridad · integridad
  - **Historias** · HU-Q-09 · funcionales: HU-014, HU-016, HU-035, HU-061
  - **Mecanismo de diseño** · Transacciones por operación, identidades de intención, comprobación de versión y control de saldo. [Detalle](#rc-i2-14--integridad)
  - **Foco de revisión** · Ejecutar los rechazos y reenvíos previstos, provocar conflictos de concurrencia y comparar los datos previos y posteriores.

- **RC-I2-15 · Identidad y vigencia** · Seguridad · autenticidad y resistencia
  - **Historias** · HU-Q-08 · funcionales: HU-001, HU-002, HU-022, HU-041, HU-089
  - **Mecanismo de diseño** · Sesión en servidor, revisión de permiso en cada operación, política de intentos y expiración por inactividad según el Anexo B. [Detalle](#rc-i2-15--identidad-y-vigencia)
  - **Foco de revisión** · Revocar durante una sesión y comprobar la siguiente solicitud.

- **RC-I2-16 · Autoría** · Seguridad · responsabilidad y rendición de cuentas
  - **Historias** · HU-Q-09 · funcionales: HU-026, HU-051, HU-052, HU-075
  - **Mecanismo de diseño** · Historial de decisión con revisión, actor, instante, resultado y motivo aplicable en catálogo, acceso, hechos, publicación, juego y foro. [Detalle](#rc-i2-16--autoría)
  - **Foco de revisión** · Tomar operaciones admitidas y rechazadas definidas por el Anexo B y reconstruir el estado con su registro de autoría.

- **RC-I2-17 · Modularidad** · Mantenibilidad · modularidad y reusabilidad
  - **Historias** · HU-Q-10
  - **Mecanismo de diseño** · Operaciones por paquete, dependencias explícitas y repositorios propietarios. [Detalle](#rc-i2-17--modularidad)
  - **Foco de revisión** · Revisar importaciones o reglas automatizadas del proyecto.

- **RC-I2-18 · Diagnóstico** · Mantenibilidad · facilidad de analizar
  - **Historias** · HU-Q-11
  - **Mecanismo de diseño** · Códigos de dominio, correlación de solicitudes, identificación del candidato y trazas con información autorizada. [Detalle](#rc-i2-18--diagnóstico)
  - **Foco de revisión** · Reconstruir cada una de las tres incidencias definidas en hasta 15 minutos.

- **RC-I2-19 · Cambio de recompensas** · Mantenibilidad · facilidad de modificar
  - **Historias** · HU-Q-12
  - **Mecanismo de diseño** · La regla se identifica por campaña y versión. [Detalle](#rc-i2-19--cambio-de-recompensas)
  - **Foco de revisión** · Modificar una recompensa en el área correspondiente, consultar una campaña histórica y repetir casos dependientes.

- **RC-I2-20 · Repetibilidad de pruebas** · Mantenibilidad · capacidad para ser probado
  - **Historias** · HU-Q-13
  - **Mecanismo de diseño** · Reloj inyectado, datos de control, reglas versionadas y entorno de pruebas aislado. [Detalle](#rc-i2-20--repetibilidad-de-pruebas)
  - **Foco de revisión** · Repetir una corrida con el mismo commit, reloj, reglas y datos.

- **RC-I2-21 · Dispositivos y navegadores** · Flexibilidad · adaptabilidad
  - **Historias** · HU-Q-14, HU-Q-19, HU-Q-20
  - **Mecanismo de diseño** · Mismas capacidades web, interfaz adaptable y consulta alternativa para la representación 3D. [Detalle](#rc-i2-21--dispositivos-y-navegadores)
  - **Foco de revisión** · Completar los recorridos de las combinaciones acordadas.

- **RC-I2-22 · Capacidad y escalabilidad** · Eficiencia en el desempeño · capacidad y flexibilidad · escalabilidad
  - **Historias** · HU-Q-15
  - **Mecanismo de diseño** · Consultas acotadas al propósito de cada vista, carga separada de binarios y aplicación y base dimensionables. [Detalle](#rc-i2-22--capacidad-y-escalabilidad)
  - **Foco de revisión** · Con Q2, sostener 20 sesiones, p95 de hasta 3 s y hasta 1 % de errores inesperados.

- **RC-I2-23 · Instalación y coexistencia** · Flexibilidad · instalabilidad y compatibilidad · coexistencia
  - **Historias** · HU-Q-16 · funcionales: HU-040
  - **Mecanismo de diseño** · Maven Wrapper, lockfile, imagen reproducible, variables por entorno y datos de prueba separados. [Detalle](#rc-i2-23--instalación-y-coexistencia)
  - **Foco de revisión** · Una segunda persona reconstruye y arranca desde un clon limpio y confirma que puede instalar un ambiente separado.

- **RC-I2-24 · Procedencia** · Protección · restricción operativa, identificación de riesgos, protección ante fallos y advertencia de peligro
  - **Historias** · HU-Q-17 · funcionales: HU-006, HU-011, HU-028, HU-063, HU-073, HU-084
  - **Mecanismo de diseño** · Referencias, versiones y visor público para el contenido institucional. [Detalle](#rc-i2-24--procedencia)
  - **Foco de revisión** · Comparar el dato mostrado con la ficha autorizada y revisar ausencias, advertencias trasladadas y visibilidad del aporte rechazado.

#### 5.2 Historias de calidad

Las 21 historias de calidad expresan las propiedades transversales del producto. Su relación con las clases está en el [diseño de software detallado, sección 7.2](#72-historias-de-calidad-y-requisitos-de-calidad).

| Historia de calidad | Requisitos que traza |
| --- | --- |
| HU-Q-01 · Consultar datos con tiempo acotado | RC-I2-04 |
| HU-Q-02 · Abrir el huerto 3D desde el celular | RC-I2-04 |
| HU-Q-03 · Completar recorridos repetibles | RC-I2-10 |
| HU-Q-04 · Acceder durante la evaluación | RC-I2-11 |
| HU-Q-05 · Recuperar datos y evidencias | RC-I2-12 |
| HU-Q-06 · Operar la web con teclado | RC-I2-07, RC-I2-09 |
| HU-Q-07 · Recuperar un envío con problemas | RC-I2-08 |
| HU-Q-08 · Comprobar el alcance de mis permisos | RF-003, RF-032, RC-I2-13, RC-I2-15 |
| HU-Q-09 · Verificar la integridad de un cambio | RC-I2-14, RC-I2-16 |
| HU-Q-10 · Comprobar las dependencias del diseño | RC-I2-17 |
| HU-Q-11 · Diagnosticar una incidencia de V2 | RC-I2-18 |
| HU-Q-12 · Modificar una recompensa sin alterar el historial | RC-I2-19 |
| HU-Q-13 · Reproducir el resultado de una prueba | RC-I2-20 |
| HU-Q-14 · Usar la web en los dispositivos previstos | RC-I2-21 |
| HU-Q-15 · Mantener capacidad al ampliar recursos | RC-I2-22 |
| HU-Q-16 · Reproducir la instalación | RF-126, RC-I2-23 |
| HU-Q-17 · Consultar contenido educativo atribuible | RF-023, RC-I2-24 |
| HU-Q-18 · Evaluar con datos de demostración aislados |  |
| HU-Q-19 · Leer las vistas con diferentes perfiles de pantalla | RC-I2-09, RC-I2-21 |
| HU-Q-20 · Usar controles táctiles o con ratón | RF-008, RC-I2-07, RC-I2-21 |
| HU-Q-21 · Cargar el ranking en el entorno de referencia | RC-I2-05 |

HU-Q-18 se cubre con la restricción RT-V2-01 de la sección 5.3.

#### 5.3 Restricciones transversales

| ID | Obligación | Aplicación en el diseño | Foco de revisión |
| --- | --- | --- | --- |
| RNF-001 | Textos de navegación, instrucciones, validaciones y estados en español. | El catálogo `Mensaje` (MSG-01 a MSG-55) centraliza los textos que muestra la interfaz. | Recorrer los flujos principales y comprobar HU-Q-07/CA-01. |
| RT-V2-01 | El demostrador usa datos ficticios e identifica la procedencia del contenido. | Conjunto de demostración aislado y datos ficticios por perfil (AD-V2-12). | Inspeccionar datos, avisos y cuentas de prueba (HU-Q-18, P-V2-19). |
| RT-V2-02 | Cada una de las tres aceptaciones tiene identidad propia. | Tabla `aceptacion` con una fila por cuenta y versión de documento, registrada por `ServicioCuentas`. | Registrar una cuenta y publicar una versión nueva de un documento (RF-087 a RF-089, RF-125, HU-021). |
| RT-V2-03 | El contenido medicinal es educativo, atribuido y sin diagnósticos, recetas ni dosis. | Contenido institucional de solo lectura y atribuido en `FichaCatalogoVersion` (RC-I2-24). | Intentar editar contenido medicinal como líder y revisar la fuente visible (RF-023, RF-024). |
| RT-V2-04 | La versión se entrega como aplicación web y la arquitectura registra sus decisiones. | Monolito modular con interfaz web y decisiones AD-V2-01 a AD-V2-12 en la [arquitectura detallada](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2). | Construir la imagen y abrir la URL del candidato (P-V2-19). |

### 6. Criterios de cierre de la línea base

#### 6.1 Cobertura de alcance

- Los 160 IDs de RF de la ERS 2.2 tienen un responsable técnico y un foco de revisión. Los requisitos conservados se pueden rastrear hacia V1 mediante su ID. Los RF nuevos se integran en el mismo mapa de componentes.
- La V2 incluye los requisitos de video, agenda y avisos con sus historias y casos. El calendario lunar, el calendario de hechos y la galería fotográfica conservan sus responsabilidades propias.
- Las vistas de calidad se trazan a RC-I2-01 a RC-I2-24 en la arquitectura ampliada. El Anexo B conserva el detalle de las 40 subcaracterísticas y señala qué requisitos se evalúan con el perfil del proyecto.

#### 6.2 Regresión e incorporación de cambios

- Usar la lista de 82 protocolos del Anexo C para preparar la regresión. Cuando cambie el resultado válido por una regla de V2, identificar el RF que motiva el cambio y registrar la expectativa actualizada.
- Preparar datos de referencia con huertos publicados y privados, revisiones vigentes e históricas, evidencias publicables y privadas, un vínculo finalizado y asignaciones con ámbitos distintos.
- Incorporar casos donde dos acciones concurren sobre el mismo dato, como la publicación y la revocación, dos movimientos sobre el mismo saldo, o dos decisiones sobre la misma revisión.
- Antes de cerrar la implementación, comprobar la actualización sobre una copia V1 y vincular cada evidencia del candidato al commit y al entorno utilizados. Los campos y relaciones detallados se documentan durante el diseño de datos.


## Parte II · Arquitectura detallada de Huertos Medicinales Comunitarios V2

**Huertos Medicinales Comunitarios · techmOS**  
**Arquitectura detallada · Versión 2 · 10 de diciembre de 2026**

### Contenido

- [Propósito, alcance y convenciones](#1-propósito-alcance-y-convenciones)
- [Decisiones de arquitectura](#2-decisiones-de-arquitectura)
- [Vistas C4](#3-vistas-c4)
- [Responsabilidades y contratos de los componentes](#4-responsabilidades-y-contratos-de-los-componentes)
- [Coordinación de operaciones y consistencia](#5-coordinación-de-operaciones-y-consistencia)
- [Acceso, visibilidad y procedencia](#6-acceso-visibilidad-y-procedencia)
- [Calidad y estrategia de verificación](#7-calidad-y-estrategia-de-verificación)
- [Construcción, despliegue y operación](#8-construcción-despliegue-y-operación)
- [Criterios de integración y revisión](#9-criterios-de-integración-y-revisión)

### 1. Propósito, alcance y convenciones

La arquitectura describe cómo se amplía el producto de V1 para incorporar los casos de uso de la ERS 2.2. Presenta los límites de los componentes, las operaciones que deben compartir una transacción, las reglas de acceso a información sensible, la integración con el mapa base y las condiciones de construcción y evaluación. Sirve a quienes implementan un módulo, integran varios módulos, preparan pruebas o reproducen el candidato.

La referencia técnica es el commit `8108ab28e3901e4f6394a157f24a17481d718e60` de `develop`. Se reutilizan la interfaz React y TypeScript, el backend Java con Spring Boot, PostgreSQL y Flyway, las rutas del primer incremento y los mecanismos existentes de sesión, autorización, reloj de prueba, evaluación lunar y versiones de actividades. El catálogo institucional y el mapa base conservan sus fuentes.

La V2 agrega registro y aceptaciones, pertenencia y asignaciones vigentes, expediente institucional, catálogo versionado, aprendizaje, ciclo con checklist, bodega, misiones, rankings, foro, clips, agenda y avisos internos. Estos tres últimos se aíslan en el componente *Agenda y avisos* y en el almacenamiento de clips para poder retirarlos sin afectar al resto (véase la [línea base](Arquitectura_y_diseno_resumen_techmOS.md#acuerdos-para-el-diseño)). La arquitectura especifica el comportamiento que requieren los componentes. El modelo entidad-relación y los campos están en el [modelo de datos](#parte-iii--modelo-de-datos-y-estados-de-huertos-medicinales-comunitarios-v2). El diseño de software se resume en el [resumen, Parte IV](Arquitectura_y_diseno_resumen_techmOS.md#parte-iv--diseño-de-software-de-huertos-medicinales-comunitarios-v2) y se detalla en el [Parte IV](#parte-iv--diseño-de-software-detallado-de-huertos-medicinales-comunitarios-v2), que contiene los módulos, las clases por capa, los patrones, las secuencias y la API.

[Referencia de Git](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/8108ab28e3901e4f6394a157f24a17481d718e60) · [Arquitectura V1](v1/06_Arquitectura_y_diseno_techmOS.md) · [Resumen de arquitectura](Arquitectura_y_diseno_resumen_techmOS.md#parte-ii--arquitectura-de-la-v2) · [Matriz funcional ampliada](#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2)

#### 1.1. Vocabulario de las vistas

| Término | Uso en este documento |
| --- | --- |
| Sistema | Producto web que administra huertos y ofrece recorridos públicos, comunitarios e institucionales. |
| Contenedor C4 | Pieza ejecutable o almacén de datos con una responsabilidad identificable. La interfaz se ejecuta en el navegador y se distribuye dentro de la imagen del servidor. |
| Componente | Conjunto de operaciones con responsabilidad y límites propios dentro del servidor. Un componente puede reunir paquetes existentes cuando la vista necesita mostrar una colaboración. |
| Vista pública | Proyección de datos vigentes que cumplen la política de publicación correspondiente al recurso. |
| Expediente | Datos y evidencias de una revisión específica que se presentan a una autoridad con ámbito vigente. |
| Hecho | Actividad realmente realizada, identificada por su ámbito, etapa, momento y revisión. |
| Planificación | Labor futura registrada en la agenda, con fecha prevista en la zona del huerto. |
| Respaldo | Conjunto identificable de revisiones y controles que sustenta un hito para una misión y campaña. |
| Versión vigente | Versión identificada por el módulo responsable como aplicable a la operación actual. Las versiones anteriores mantienen su referencia para historial. |

#### 1.2. Condiciones que más inciden en el diseño

| Situación | Consecuencia arquitectónica |
| --- | --- |
| El MSP revoca una validación, o cambia un dato que pertenecía a la revisión del huerto. | El mapa, la ficha, el huerto virtual y el ranking consultan una condición de visibilidad común. La retirada se hace visible desde la primera consulta posterior aplicable. |
| Un líder corrige una evidencia tras haberse asignado puntos. | El hecho mantiene su historial. La elegibilidad se resuelve sobre versiones exactas y se actualizan los reconocimientos y vistas afectados. |
| Dos solicitudes intentan modificar la misma revisión o las mismas existencias. | La escritura comprueba su versión o saldo dentro de la transacción y conserva un resultado coherente. |
| El navegador pierde la respuesta después de enviar una actividad. | El servidor puede recuperar el resultado mediante la identidad original de la operación. El cliente conserva lo ingresado para reintentar con esa identidad. |
| El producto se abre desde un teléfono o falla un recurso visual. | Las vistas centrales conservan navegación, texto y rutas alternativas. Las cargas del visor 3D y de archivos multimedia se activan al necesitarlos. |
| Una persona conserva la sesión cuando termina su asignación. | La autorización vuelve a consultar la vigencia para cada operación. La interfaz actualiza el estado cuando la API rechaza una operación ya restringida. |
| La evaluación necesita reproducirse en otro entorno. | El commit, la imagen, las migraciones, el conjunto ficticio y los perfiles de medición acompañan a la evidencia de verificación. |

### 2. Decisiones de arquitectura

#### AD-V2-01 · Mantener el monolito modular

**Decisión.** Mantener una aplicación Spring Boot con módulos por responsabilidad y una base PostgreSQL. Cada módulo posee sus escrituras y publica operaciones para los demás. Los casos de uso entre módulos se coordinan en servicios de aplicación.

**Justificación.** La V1 ya ofrece una compilación integrada, una cadena de seguridad, una interfaz de consulta y una base versionada sobre las que se pueden extender los casos de uso. La V2 añade operaciones que necesitan confirmar varios efectos de forma conjunta. Publicar un huerto depende de una revisión vigente. Corregir un respaldo debe actualizar el puntaje afectado. Empaquetar un lote enlaza el hecho con bodega. En el entorno de evaluación estos cambios pueden confirmarse dentro de una transacción del proceso existente y comprobarse en un solo candidato.

**Consecuencia.** La unidad de despliegue contiene todos los módulos. Sus límites se controlan mediante paquetes, operaciones de aplicación, propiedad de datos y revisión de dependencias. Los componentes se pueden evaluar por separado en pruebas que usen sus contratos y en pruebas de integración que crucen responsabilidades.

**Evidencia esperada.** La lista de dependencias identifica quién invoca a quién. Una revisión detecta ciclos entre módulos y accesos a repositorios que pertenecen a otro módulo. La compilación y los recorridos del candidato reproducen esa separación. RC-I2-17 y RC-I2-20.

#### AD-V2-02 · Conservar el mismo origen web

**Decisión.** Compilar React y servirlo con la API REST desde Spring Boot. La evaluación usa HTTPS. La navegación privada, el acceso a los clips y las mutaciones pasan por este origen.

**Justificación.** La V1 ya empaqueta los recursos web con la aplicación. El mismo origen permite que las rutas de consulta, la sesión y la entrega protegida de evidencias compartan el mismo punto de autenticación. Una construcción identifica las versiones de interfaz y API que se probaron juntas.

**Consecuencia.** El servidor atiende las rutas de la aplicación y separa recursos web, solicitudes de API y archivos de evidencia. La configuración del alojamiento debe mantener el dominio, el esquema externo y los límites multipart que corresponden al candidato.

**Evidencia esperada.** Apertura directa de una ruta interna, inicio y cierre de sesión y reproducción de un clip autorizado en la URL del candidato. RC-I2-13, RC-I2-15 y RC-I2-23.

#### AD-V2-03 · Autorizar por recurso, ámbito y vigencia

**Decisión.** Reutilizar autenticación y sesión de servidor. Cada caso de uso decide el permiso a partir de la persona autenticada, la operación y la relación vigente con el recurso.

**Justificación.** Las funciones de líder, representante del MSP y moderador actúan sobre recursos distintos. La pertenencia, la asignación y la aceptación de documentos pueden cambiar durante una sesión. La autorización en la operación mantiene esas vigencias alineadas con lo que se lee o se confirma.

**Consecuencia.** La interfaz utiliza la sesión para navegar y mostrar acciones. La API vuelve a verificar las condiciones antes de resolver datos restringidos o persistir un cambio. Se usan las mismas políticas para expedientes y archivos de evidencia.

**Evidencia esperada.** Verificación de dos huertos, comunidades y ámbitos institucionales. Se prueba una revocación durante la sesión y el acceso directo a un recurso con alcance ajeno. RF-029 a RF-036, RF-086, RF-125 y RC-I2-15.

#### AD-V2-04 · Migrar datos existentes y mantener referencias históricas

**Decisión.** Ampliar con Flyway el esquema derivado de V1. Conservar IDs, asociaciones y evidencias, y representar revisiones y reglas con identidad durable.

**Justificación.** La continuidad se comprueba con datos de V1 y sus recorridos. Una decisión posterior puede depender de qué versión del huerto, la evidencia, la ficha del catálogo o la campaña estaba vigente en el momento de la operación.

**Consecuencia.** La construcción y la migración son dos verificaciones relacionadas. La aplicación comprueba el esquema esperado. La prueba de actualización compara registros de control, evidencia e historial y verifica las reglas de visibilidad de V2.

**Evidencia esperada.** Copia de V1 migrada en ambiente aislado, con inventario de control y recorridos de lectura y gestión posteriores. RF-106, RF-120, RF-126 y RC-I2-23.

#### AD-V2-05 · Derivar la visibilidad pública de la revisión vigente

**Decisión.** Centralizar la condición de publicación del huerto y entregarla mediante operaciones de consulta. Cada recurso público aplica además su condición específica.

**Justificación.** La validación documental del huerto habilita la publicación. El líder con asignación vigente conserva acceso a la gestión privada mientras el representante revisa el expediente. Una foto requiere autorización propia, un hito requiere elegibilidad pública y un aporte del foro requiere la versión aprobada. Una ficha pública necesita datos que cumplan las condiciones de visibilidad aplicables.

**Consecuencia.** Mapa, ficha, 3D, galería y rankings usan filtros y respuestas coherentes. Un cambio de revisión o una revocación se refleja desde la siguiente lectura aplicable. Las respuestas privadas tienen sus propias proyecciones.

**Evidencia esperada.** Tras revocar, consultar marcador, ficha, galería, ranking y enlace directo al recurso. Incluir casos con foto privada y hito pendiente en un huerto público. RF-003, RF-057, RF-093, RF-127, RF-142 y RF-151.

#### AD-V2-06 · Versionar hechos y respaldos de puntuación

**Decisión.** Guardar cada corrección como revisión. El checklist y la decisión institucional identifican las versiones que evaluaron. La elegibilidad del hito se calcula a partir de respaldos vigentes y de la regla de campaña correspondiente.

**Justificación.** El equipo necesita explicar por qué cambió un puntaje sin perder la evidencia previa. Puede haber varios respaldos del mismo hito con distintos estados. Una revisión relevante debe afectar exactamente las acreditaciones, vistas y recompensas que dependían de ella.

**Consecuencia.** Los selectores de puntaje público, puntaje reportado y acreditación personal consultan relaciones diferenciadas. Una recompensa se cuenta una vez por hito y campaña. Se conserva un respaldo alternativo cuando satisface la regla aplicable.

**Evidencia esperada.** Corregir el único respaldo y repetir con otro respaldo vigente. Verificar las vistas pública y privada, el motivo y la versión de regla aplicada. RF-046, RF-074, RF-094, RF-114, RF-128, RF-145, RF-149 y RF-159.

#### AD-V2-07 · Guardar fotos y clips con sus revisiones

**Decisión.** Usar PostgreSQL para los archivos de evaluación, junto con sus metadatos y la relación a la revisión del hecho. Los clips se solicitan por un recurso de la API y se reproducen bajo demanda.

**Justificación.** La V1 ya guarda la evidencia fotográfica dentro de la base. Un video pequeño con límite de carga permite extender el mecanismo de autorización y mantener la asociación, la recuperación y la copia en un ámbito transaccional conocido. La descarga diferida protege la respuesta de listados y otros recorridos de consulta.

**Consecuencia.** La carga usa una solicitud propia. La aplicación valida los atributos antes de confirmar la asociación. El binario queda fuera de las respuestas iniciales de bitácora y galería. Las copias de seguridad y el cálculo de capacidad incluyen el volumen multimedia.

**Evidencia esperada.** Archivo admitido en el detalle autorizado, archivo rechazado, solicitud fuera de ámbito, lectura parcial y recuperación del clip después de restaurar una copia. RF-058, HU-057, RC-I2-05, RC-I2-12 y RC-I2-13.

#### AD-V2-08 · Persistir la agenda y calcular avisos internos

**Decisión.** Guardar cada planificación con fecha prevista y fecha de aviso en la zona del huerto. La bandeja devuelve los avisos de labores vigentes y del ámbito del destinatario cuando se abre o actualiza.

**Justificación.** RF-083 pide un aviso dentro del producto y RF-144 una planificación separada del hecho. La evaluación puede reproducir ambas funciones con un reloj fijo. Un cambio de fecha se refleja desde la planificación vigente y se evita duplicar el estado del calendario.

**Consecuencia.** El recordatorio inicial se muestra desde el día anterior o desde la programación si ya se alcanzó esa fecha y la labor sigue siendo futura. El enlace abre la labor planificada. La evidencia y el resultado real se incorporan a través de la bitácora.

**Evidencia esperada.** Consultar antes y después del inicio del día de aviso, cambiar la fecha y comparar un usuario autorizado con uno ajeno. RF-056, RF-083, RF-144, HU-058 y HU-059.

#### AD-V2-09 · Separar cálculo astronómico y regla de práctica

**Decisión.** Mantener el cálculo de fase y el reloj inyectado de V1. Aplicar reglas por etapa, zona y versión a partir de la fecha real del hecho.

**Justificación.** La astronomía aporta el contexto temporal. Los requisitos de preparación, siembra y cosecha usan condiciones culturales y criterios distintos. Una regla versionada permite reproducir por qué se consideró conforme, no conforme o pendiente una actividad determinada.

**Consecuencia.** Las funciones de calendario y evaluación comparten la referencia temporal, con salidas específicas. Una ventana futura de planificación sirve de orientación. La evaluación registrada usa el instante del hecho y la regla vigente para ese proceso.

**Evidencia esperada.** Pruebas controladas de límites, zonas horarias, labores distintas y fase indeterminada. RF-044 a RF-047, RF-084, RF-085, RF-117, RF-157, RF-160 y RC-I2-20.

#### AD-V2-10 · Cargar por ruta y mantener alternativas de consulta

**Decisión.** Mantener la carga diferida de la interfaz y la separación de recursos de mapa, 3D y clips. Proveer texto y navegación alternativa cuando la información del producto sigue disponible.

**Justificación.** La aplicación se evaluará con escritorio y equipos móviles. La carga inicial debe servir al objetivo del recorrido y mantener usable la lectura de ficha, bitácora o ranking sin cargar archivos de otra función.

**Consecuencia.** Los estados de carga, vacío, rechazo y recurso externo indisponible se representan de manera específica. Las respuestas públicas llevan metadatos y referencias autorizadas, con paginación donde aumenta el volumen.

**Evidencia esperada.** Medir el perfil Q2, comprobar el listado sin teselas y la ficha textual sin escena, y revisar los recorridos con teclado y tacto. RF-005, RF-006, RF-009, RF-010, RC-I2-04 a RC-I2-09 y RC-I2-21.

#### AD-V2-11 · Identificar reintentos y proteger escrituras concurrentes

**Decisión.** Mantener la clave y huella de la intención en operaciones que pueden reenviarse. Verificar la revisión esperada o el saldo cuando se confirma una escritura concurrente.

**Justificación.** La red puede interrumpirse después de que el servidor confirme un hecho o un movimiento. Es necesario distinguir una intención repetida de otra nueva y evitar que decisiones o correcciones sobre una revisión superada se apliquen a una diferente.

**Consecuencia.** Un reintento idéntico recupera el resultado confirmado. Un contenido distinto con la misma clave y una versión superada se manejan como conflictos. Los cambios asociados se protegen en la misma transacción y deben poder probarse con concurrencia.

**Evidencia esperada.** Enviar dos copias de la misma intención, recuperar una respuesta incierta, ejecutar salidas concurrentes y decidir sobre una revisión superada. RF-039, RF-095, RF-104, RF-119, RF-120, RF-134, RF-140, RF-147 y RC-I2-14.

#### AD-V2-12 · Identificar el candidato y aislar los entornos

**Decisión.** Construir el candidato en CI desde un commit identificable. Separar datos locales, pruebas automatizadas, demostración y restauración.

**Justificación.** La versión se evaluará en un entorno accesible y debe poder reproducirse. Separar los datos reduce interferencias entre pruebas, evita que mecanismos de preparación se expongan en la evaluación y permite restaurar una copia en un ejercicio controlado.

**Consecuencia.** Los parámetros de entorno se mantienen fuera de la imagen. La comprobación relaciona versión, configuración, datos ficticios, matriz de dispositivos y resultados. El equipo evaluador puede verificar la URL y repetir recorridos con cuentas temporales.

**Evidencia esperada.** Construcción limpia, migración, restauración en otro entorno, verificación de perfiles y disponibilidad del candidato. RC-I2-11, RC-I2-12, RC-I2-20 y RC-I2-23.

### 3. Vistas C4

Los diagramas conservan las cuatro vistas del documento breve. La escala cambia de personas y dependencias externas a contenedores y responsabilidades dentro del servidor. Las flechas muestran la dirección de la interacción. La separación entre React, Spring Boot y PostgreSQL corresponde al diseño de V2 y coincide con la base de ejecución identificada en la línea base.

#### 3.1. Nivel 1 · Contexto

La vista identifica quién interviene en el producto y a dónde se dirige la solicitud de cartografía.

<a name="detalle-pii-fig1"></a>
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

#### 3.2. Nivel 2 · Contenedores

El navegador ejecuta la interfaz React, que la aplicación Spring Boot entrega junto a la API. PostgreSQL queda separado como contenedor de datos.

<a name="detalle-pii-fig2"></a>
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

#### 3.3. Nivel 3 · Componentes del servidor

La vista muestra la entrada común, la composición de consultas públicas y los módulos que colaboran en operaciones de aplicación.

<a name="detalle-pii-fig3"></a>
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

#### 3.4. Nivel 3 · Clips, agenda y avisos

El detalle muestra la separación entre registro del hecho, validación de multimedia, planificación, consulta de avisos y persistencia.

<a name="detalle-pii-fig4"></a>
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

#### 3.5. Lectura conjunta de las vistas

En contexto, una persona puede actuar con varias funciones y OpenStreetMap aparece como la dependencia externa de cartografía. En contenedores, es el navegador quien solicita las teselas. La API conserva la responsabilidad de seleccionar huertos publicables y devolver sus coordenadas.

Dentro del servidor, los componentes de consulta y gestión dependen de operaciones públicas de los módulos. La vista de detalle de evidencias explica dónde se aplica la validación del archivo y dónde se resuelve la lectura protegida. PostgreSQL representa una base compartida en el despliegue. La responsabilidad de los datos continúa asignada por módulo.

| Límite | Información que ingresa | Información que sale |
| --- | --- | --- |
| Navegador → API | Solicitudes de lectura, comandos, sesión, token CSRF cuando corresponde y adjuntos separados. | Datos de pantalla, errores de dominio y archivos autorizados. |
| Navegador → mapa base | Teselas necesarias para el área visible. | Imágenes del mapa base con atribución. |
| Controlador → servicio de aplicación | Identidad de persona, recurso, versión o clave de operación y datos validados en su formato. | Resultado del caso de uso o rechazo con causa identificable. |
| Servicio → módulo propietario | Solicitud de consulta o cambio expresada en términos de dominio. | Vista de datos autorizada, versión persistida, decisión o estado vigente. |
| Módulo → PostgreSQL | Consultas y cambios mediante repositorios del módulo. | Datos consistentes con el esquema, relaciones y vigencia. |

### 4. Responsabilidades y contratos de los componentes

#### 4.1. Interfaz web y cliente HTTP

La interfaz reutiliza el enrutamiento React, las consultas de la API y la carga diferida de la V1. Los recorridos públicos y las áreas privadas se organizan por tarea. La navegación mantiene identificado el huerto, la comunidad o la campaña mientras la persona visita una ficha, vuelve a una lista o abre un elemento relacionado.

**Entradas.** Identificadores de recursos, filtros de consulta, estado de la sesión y datos de formularios. La sesión orienta la navegación y la API resuelve el acceso efectivo.

**Salidas.** Solicitudes al mismo origen y vistas que distinguen carga, dato disponible, colección vacía, rechazo de la operación y alternativa ante una falla. Los mensajes se presentan en español con indicación del campo o acción correspondiente.

**Integración.** El cliente conserva la clave de una intención mientras su resultado sea incierto. Las lecturas de ficha, foto y clip se realizan por separado. Al abrir un clip se activa el reproductor; cerrar el detalle evita seguir cargando el archivo. La alternativa textual del 3D conserva zonas y cultivos.

**Revisión.** Desde un teléfono, abrir una ficha sin cargar un video; después navegar al detalle autorizado, reproducir el clip y volver a la misma actividad en la bitácora. Comprobar indicadores de foco y una acción equivalente con teclado para cada recorrido crítico.

[Rutas React](../v2/frontend/src/App.tsx) · [Cliente HTTP](../v2/frontend/src/api/cliente.ts) · [Sesión del cliente](../v2/frontend/src/sesion/ContextoSesion.tsx)

#### 4.2. Identidad, sesión y autorización

Gestiona cuenta, sesión y aceptaciones con sus versiones. Las operaciones que requieren una relación con un huerto, con una comunidad o con un ámbito institucional consultan su vigencia. La autenticación usa la configuración de Spring Security y la sesión del servidor que ya existe en V1.

**Entradas.** Credenciales durante autenticación, cuenta y sus constancias durante registro, permiso solicitado, identidad del recurso y contexto vigente en las operaciones posteriores.

**Salidas.** Sesión y contexto de navegación, resultado de la autorización o rechazo según estado. Un rechazo a una escritura preserva la sesión aplicable al resto de funciones y evita el cambio del recurso.

**Invariantes.**

- El registro solo se confirma con sus tres constancias. Cada constancia identifica documento, versión, cuenta e instante.
- La cuenta se inicia como participante; asignaciones y permisos institucionales se resuelven mediante sus operaciones autorizadas.
- El liderazgo se concede en el ámbito de una comunidad o de un huerto. El permiso de alta de comunidad y primer huerto se concede en un ámbito territorial. Al registrar la comunidad, el servicio registra en la misma transacción la asignación de liderazgo sobre esa comunidad, con la referencia de la autorización que habilitó el alta. Una asignación de comunidad cubre sus huertos. (HU-023, RF-013).
- Cerrar sesión invalida la sesión del servidor. Revocar una asignación afecta la próxima operación que requiera esa vigencia.
- Antes de publicar en el foro, la API comprueba la aceptación exigida para esa función y el vínculo aplicable.

**Revisión.** Realizar un registro completo, rechazar uno sin una constancia, retirar una asignación durante la sesión y comprobar qué operaciones se restringen. RF-029 a RF-035, RF-087 a RF-089 y RF-125.

[Configuración de seguridad V1](../backend/src/main/java/ec/epn/huertos/acceso/SeguridadConfig.java) · [Autorización V1](../backend/src/main/java/ec/epn/huertos/acceso/AutorizacionHuerto.java)

#### 4.3. Comunidad, huerto, zonas y cultivos

Conserva la responsabilidad sobre los datos de gestión de la comunidad y el huerto, su configuración espacial y sus cultivos. Proporciona al expediente una revisión identificable y a la consulta pública una vista de las partes publicables. Los datos de la persona responsable e integrantes se entregan según su ámbito.

**Entradas.** Alta o cambio autorizado, IDs de comunidad, huerto, planta o zona, coordenadas, atributos físicos, estado informado del cultivo y referencia de revisión cuando corresponde.

**Salidas.** Huerto y relaciones guardadas; revisión para el expediente; configuración que pueda consumir el visor; estado de publicación y respuesta de rechazo asociada a la regla aplicada.

**Invariantes.**

- La zona y la planta de un cultivo pertenecen al mismo huerto. Una zona con cultivos asociados conserva las referencias existentes.
- Una zona solo recibe cultivos cuando su clase lo permite. Los estados reconocidos del cultivo se aplican por el servicio.
- Una publicación requiere ubicación apta, permiso de gestión y revisión institucional vigente, además de los requisitos funcionales aplicables.
- Un cambio en un dato sujeto a revisión produce una nueva versión. La consulta anterior se limita conforme a la política de visibilidad de V2.

**Integración.** El módulo de acceso evalúa ámbito y vigencia, el institucional registra la decisión y el huerto administra el resultado sobre su publicación. La interfaz 3D obtiene geometría, zonas, cerca y cultivos como datos.

**Revisión.** Comprobar un cultivo de otro huerto, una zona no cultivable, una zona con referencias que se intenta retirar y un envío a revisión tras modificar la ubicación. RF-004, RF-007 a RF-017, RF-025 a RF-027, RF-131, RF-132 y RF-141.

#### 4.4. Expediente y revisión institucional

El componente registra la autorización emitida para la persona elegida por la comunidad. En una operación distinta, recibe desde la aplicación los expedientes de huertos y los respaldos de hitos reportados por el líder habilitado. La cuenta del representante permite consultar a distancia los datos y respaldos del expediente en su ámbito. Al validar u observar, la persona registra su decisión sobre el objeto y las versiones exactas presentadas. Las decisiones se integran con asignaciones, visibilidad o puntaje mediante el caso de uso correspondiente.

**Entradas.** Identificador de expediente, objeto, revisión esperada, decisión, motivo cuando aplica y autoridad autenticada.

**Salidas.** Expediente consultable en su ámbito, decisión registrada y estado aplicable para el módulo responsable del recurso.

**Invariantes.**

- La revisión esperada se comprueba en la operación que guarda la decisión.
- Autoría, ámbito, instante, revisión y motivo quedan vinculados a la decisión.
- Un reenvío de un huerto observado crea un expediente nuevo que referencia al observado. Ese expediente contiene la revisión subsanada o, si la observación solo afectaba los respaldos, la misma revisión con los respaldos corregidos. La observación anterior sigue consultable.
- La revisión del huerto y la verificación del respaldo identifican objetos distintos. La respuesta pública usa la información pertinente al recurso.

**Revisión.** Con una cuenta de líder, enviar una versión de ficha con sus respaldos y comprobar que la gestión privada sigue accesible mientras se revisa. Con la cuenta institucional, consultar el expediente desde la aplicación, revisar los respaldos y registrar una decisión. Repetir con un ámbito ajeno y con una revisión que cambió desde que se abrió el expediente. Comprobar que las operaciones rechazadas conservan la decisión y el estado vigentes. RF-033, RF-036, RF-086, RF-090 a RF-095, RF-135, RF-142, RF-146 y RF-150.

#### 4.5. Catálogo institucional, aprendizaje y fuentes

El catálogo administra fichas y sus versiones. Las plantas vinculadas por el líder recuperan una referencia institucional y una foto propia del huerto cuando exista. Las lecciones enlazan a prácticas y fuentes consultables.

**Entradas.** Contenido autorizado de ficha, referencia institucional, ámbito de catálogo, selección por huerto o solicitud de lección y fuente.

**Salidas.** Versión identificable, colección de fichas aptas para seleccionar, vistas de detalles y fuentes. La interfaz pública devuelve material con los campos y procedencia válidos.

**Invariantes.**

- Crear, versionar y desactivar fichas requiere el permiso institucional que corresponde.
- La foto propia se gestiona mediante un recurso separado de la ficha institucional.
- Desactivar impide nuevas selecciones. Las relaciones históricas válidas se conservan.
- Las etiquetas de lote y el contenido educativo conservan la referencia de la ficha que se usó.

**Revisión.** Emitir una versión nueva y consultar un lote basado en la anterior. Intentar incorporar una ficha desactivada y verificar que el líder sigue pudiendo gestionar su foto de especie. RF-021 a RF-024, RF-103, RF-105 a RF-109 y RF-118.

#### 4.6. Ciclo agrícola, bitácora y revisión de hechos

La actividad conserva un identificador estable. Sus revisiones registran el momento real, autor, cultivo o zona, tipo de etapa, datos propios, relación con hechos previos y evidencia. El historial permite reconstruir la transición sin sobrescribir la versión inicial.

| Familia | Datos de los que se hace responsable el componente |
| --- | --- |
| Preparación y siembra | Ámbito de la preparación, referencia desde la siembra, práctica reportada, técnica, fecha y evidencia de etapa. |
| Señalética, cuidado y baño | Vínculo con el cultivo, tipo de labor, circunstancia registrada y referencias que utiliza la revisión de cosecha. |
| Ritual y cosecha | Declaración y evidencia del ritual de gratitud, fecha, referencia a la cosecha y parte recolectada para evaluar la regla aplicable. |
| Limpieza, secado y empaquetado | Referencia a la cosecha de origen, datos de etapa y asociación del empaquetado con el lote. |
| Checklist | Identidad de la regla, versión del hecho, resultado de cada control, motivo cuando corresponde y autor de la revisión. |
| Bitácora e historial | Hechos por fecha local, su revisión vigente y acceso a versiones según permisos. |

**Contrato de confirmación.** La actividad válida se persiste con su revisión y foto admitida. El cliente recibe el estado de la evaluación que corresponda. Una evaluación no conforme o indeterminada puede coexistir con un hecho válido. La acreditación del hito sigue su propio caso de uso.

**Contrato de corrección.** El solicitante propone cambios sobre una versión esperada, con motivo. El servicio comprueba vigencia, crea la revisión y reevalúa las condiciones afectadas. Si cambian datos determinantes de un respaldo, la operación coordina la actualización de su elegibilidad.

**Contrato de recuperación.** Un envío con respuesta incierta conserva su clave y contenido. Una misma intención confirmada devuelve el resultado de esa operación. Una intención nueva recibe otra clave.

**Revisión.** Registrar una etapa válida, provocar el rechazo de una evidencia y corregir un hecho con otra revisión ya vigente. Luego recuperar la bitácora y los archivos de control. RF-037 a RF-055, RF-096 a RF-102, RF-119 a RF-121, RF-133, RF-134 y RF-140.

#### 4.7. Calendario lunar y reglas temporales

La fecha de un hecho se interpreta usando la zona del huerto. El servidor conserva el instante y su contexto para reconstruir la fecha local. La implementación parte del reloj inyectado de V1 y del cálculo de fase que usa Commons SunCalc. La presentación de fechas previstas y los avisos usan la misma referencia temporal.

| Vista u operación | Dato temporal que usa | Propósito |
| --- | --- | --- |
| Calendario lunar | Período de consulta, zona y eventos astronómicos. | Orientar la selección de fechas y mostrar el filtro de labores. |
| Evaluación del hecho | Instante real, zona del huerto, labor, parte recolectada cuando aplica y versión de regla. | Registrar una condición conforme, no conforme, pendiente o no aplicable. |
| Agenda | Fecha futura local y fecha de aviso derivada. | Organizar labores y mostrar cuándo corresponde el recordatorio. |
| Bitácora | Fecha local que corresponde al hecho registrado. | Ordenar y recuperar actividades realizadas. |
| Campaña | Período aplicable y fecha del hecho que satisface el criterio. | Resolver la elegibilidad temporal de una acreditación. |

**Revisión.** Usar fechas equivalentes en Ecuador continental y Galápagos, cruzar un límite de día y evaluar preparación y cosecha con el reloj fijo. Si la fase es indeterminada, revisar que la salida conserva el estado pendiente y su mensaje. RF-044 a RF-047, RF-084, RF-085, RF-117, RF-137, RF-157 y RF-160.

[Configuración del reloj V1](../backend/src/main/java/ec/epn/huertos/comun/RelojConfig.java) · [Cálculo lunar V1](../backend/src/main/java/ec/epn/huertos/luna)

#### 4.8. Evidencias fotográficas y clips

Evidencias conserva metadatos y contenido, resuelve su relación con una revisión y aplica el permiso al entregar el archivo. La autorización de una foto de galería se conserva junto a su versión. La reproducción del clip se ofrece desde el detalle autorizado.

| Parámetro | Configuración de diseño |
| --- | --- |
| Cantidad de clip | Un clip por revisión aplicable durante la evaluación. |
| Formato y códec | Contenedor MP4 con pista de video H.264. |
| Duración | Hasta 30 segundos. |
| Tamaño | Hasta 5 MiB por clip. Los topes se configuran en el servidor y se informan en la interfaz. |
| Solicitud de carga | Multipart dedicado para conservar el margen de carga existente cuando el registro de una actividad también requiere la foto. |
| Reproducción | Bajo demanda mediante la API del mismo origen, con comprobación de autorización por solicitud y soporte de lectura parcial. |
| Persistencia | Metadatos, vínculo y archivo en PostgreSQL. La ruta de entrega usa un identificador del archivo, nunca una ruta suministrada por el usuario. |

**Validación antes de asociar.** Comprobar tamaño, formato y pista a partir del contenido real. La verificación de duración se aplica en el servidor y el cliente informa los límites antes de la carga. La resolución de acceso al hecho precede la asociación del archivo.

**Vigencia y rechazo.** Un archivo rechazado conserva la foto y la revisión vigente. Un archivo admitido queda referenciado dentro de la operación autorizada de la revisión aplicable. La entrega de una versión histórica usa su ámbito histórico.

**Recuperación.** Las copias incluyen los binarios y metadatos junto al resto de datos. El ejercicio de restauración comprueba que el archivo recuperado conserva su referencia, puede reproducirse y requiere el permiso esperado.

**Revisión.** Usar archivos de control válidos, de duración y tamaño excedidos y con contenido incompatible. Abrir un clip desde una sesión autorizada y repetir la consulta desde otra cuenta. RF-038, RF-057, RF-058, RF-100, RF-127 y P-V2-08-05701.

#### 4.9. Agenda y avisos internos

La agenda pertenece al huerto. Persiste fechas futuras y dispone de una identidad estable para abrir cada labor desde el calendario y la bandeja. El componente de avisos obtiene los planes vigentes, filtra por destinatario y fecha y ofrece el acceso a la labor.

**Entradas.** Huerto, labor, fecha local prevista y persona autorizada. La fecha de aviso se obtiene a partir de la fecha del plan y la zona del huerto.

**Salidas.** Identidad de la labor, estado visible **Planificada**, fecha prevista, indicación de aviso en su momento y acceso a los detalles autorizados.

| Momento | Resultado en agenda y bandeja |
| --- | --- |
| La labor se confirma para una fecha futura. | Se guarda el plan con su fecha local. La bitácora conserva el conjunto de hechos ya realizados. |
| Comienza el día anterior a la labor. | El aviso es visible al abrir o actualizar la bandeja de la persona autorizada. |
| La planificación se registra después de haber empezado el día de aviso y sigue siendo futura. | El aviso entra en la siguiente consulta autorizada de la bandeja. |
| Se actualiza la fecha prevista. | La bandeja toma la planificación vigente y su nueva fecha de aviso. |
| La persona documenta que realizó la labor. | El flujo de hechos guarda la fecha real, la etapa y su evidencia. |

**Regla de consulta.** La bandeja calcula la visibilidad al abrirse o actualizarse. La programación y cambios se mantienen en la base. La lectura puede reproducirse con reloj fijo y se puede verificar en las dos zonas horarias usadas por el producto.

**Revisión.** Comparar las mismas fechas antes y después de la ventana de aviso y bajo dos ámbitos. Verificar agenda y calendario de hechos al programar y al registrar la labor. RF-056, RF-083, RF-144, P-V2-08-05801 y P-V2-08-05901.

#### 4.10. Bodega, lotes y existencias

El inventario pertenece a un huerto y organiza espacios, recursos y lotes. Un lote conserva el origen de su empaquetado y la versión de catálogo que informa su etiqueta. La coherencia del saldo se resuelve en PostgreSQL dentro de la operación que registra un movimiento.

**Entradas.** Espacio, recurso o lote, huerto, cantidad y unidad, identidad de movimiento y, para empaquetado, la referencia del hecho y la ficha institucional utilizada.

**Salidas.** Recurso o lote con ubicación y procedencia, saldo por unidad y movimiento consultable. Si se informa caducidad, esa fecha acompaña al lote.

**Invariantes.**

- El recurso, lote y espacio corresponden al huerto autorizado.
- Una cantidad válida es positiva y usa la unidad registrada.
- Movimiento y saldo se confirman en la misma transacción. Una salida que excede las existencias se rechaza.
- Una intención de movimiento confirmada se aplica una vez.

**Revisión.** Enviar dos salidas concurrentes, recuperar un movimiento cuyo resultado se perdió y abrir una etiqueta histórica tras actualizar la ficha del catálogo. RF-055, RF-059 a RF-065, RF-103, RF-104, RF-124 y RF-147.

#### 4.11. Juego, misiones y vistas de puntuación

El reto y la insignia de la V1 conservan sus reglas de continuidad. Las campañas de V2 encapsulan período, versión de regla, misiones y recompensas. El módulo acepta solicitudes y confirmaciones de contribución, registra los respaldos y ofrece vistas delimitadas de avance, acreditación y ranking.

| Vista | Unidad de evaluación | Condición de entrada |
| --- | --- | --- |
| Insignia heredada | Comunidad y práctica sustentada en la actividad elegible. | Revisión de siembra vigente, foto y condición lunar compatible con la regla de la insignia. |
| Tablero del huerto | Hito por huerto, misión y campaña. | Respaldo que mantiene los controles revisados y confirmados por el líder. |
| Ranking público de huertos | Huerto elegible y campaña. | Respaldo verificado vigente, elegibilidad del huerto y reglas vigentes de publicación. |
| Ranking público de comunidades | Comunidad y campaña. | El puntaje del mejor huerto elegible dentro de la comunidad, según RF-073 y las reglas de clasificación. |
| Tablero personal | Participante, contribución, misión y campaña. | Acreditación personal conforme a evidencia y confirmación del líder. |

**Condición de unicidad.** Los respaldos de un hito pueden ser múltiples. Las vistas aplican la recompensa una sola vez según el conjunto de respaldos elegibles y la campaña que corresponde.

**Condición de revisión.** Una corrección, observación o revocación activa el cálculo de los resultados afectados. El sistema decide qué respaldo sigue vigente y si existe otro que conserva la recompensa. El historial de ajustes conserva la campaña y la regla aplicadas.

**Condición de explicación.** La vista pública del ajuste usa el resumen autorizado. El responsable del huerto puede consultar el detalle permitido de versiones, actor, instante, motivo y diferencia de puntos. El avance personal muestra el paso siguiente y sus reconocimientos vigentes.

**Revisión.** Combinar dos respaldos del mismo hito con vigencia diferente y luego retirar uno. Comparar puntos públicos, privados y personales, antes y después. RF-066 a RF-075, RF-110 a RF-114, RF-123, RF-128, RF-136 a RF-138, RF-143, RF-145, RF-148, RF-149 y RF-153 a RF-155.

#### 4.12. Foro, revisión comunitaria y moderación

El foro guarda identidad, autoría, comunidad, tema y versiones. El participante envía con vínculo y reglas vigentes. El líder revisa la versión pendiente en el ámbito de su comunidad. El moderador aplica las operaciones de retiro que corresponden a su ámbito.

**Entradas.** Tema o respuesta, versión base en ediciones, estado vigente de la pertenencia y aceptación, y causa cuando la operación exige justificación.

**Salidas.** Versión pendiente, decisión registrada, versión pública o historial autorizado por perfil. Un aporte público deriva de la versión aprobada que conserva vigencia.

**Invariantes.**

- Una edición pendiente puede coexistir con la versión pública anterior.
- Un rechazo conserva la versión privada y habilita la lectura del motivo al autor autorizado.
- Un retiro aplica el efecto sobre el aporte y las respuestas dependientes según la regla vigente.
- Las decisiones quedan asociadas a la versión y al actor. El motivo de contenido medicinal sin fuente autorizada debe poder distinguirse.

**Revisión.** Enviar, aprobar, editar y retirar un hilo de control. Consultar después desde el visitante, el autor, el líder de la comunidad autora y una comunidad diferente. RF-076 a RF-082, RF-115, RF-139, RF-152 y RF-158.

#### 4.13. Consulta pública y composición de datos

La lectura pública compone vistas autorizadas mediante operaciones de lectura de los módulos. La consulta de mapa y ficha comparte el criterio de elegibilidad del huerto. Las vistas de ranking, galería, lecciones y foro agregan su condición de publicación. El servidor construye la respuesta a partir de campos expresamente incluidos.

| Vista pública | Datos suministrados | Relación de visibilidad |
| --- | --- | --- |
| Mapa y lista | Huerto, posición y resumen visible. | La misma elegibilidad para marcador y lista. |
| Ficha y 3D | Datos públicos, geometría autorizada, cultivos y hitos visibles. | La habilitación del huerto precede la visibilidad de áreas y logros. |
| Galería | Fotos vigentes autorizadas, fecha, etapa y zona o cultivo, leídas de Ciclo y evidencias. | Autorización de foto más huerto publicado (RV2-03.1). |
| Aprender y Fuentes | Lecciones, prácticas, referencias institucionales y catálogo apto para consulta. | Procedencia y versión del contenido. |
| Ranking | Período, posición, puntos y resumen aprobado de ajustes. | Elegibilidad vigente del huerto, respaldo y regla de clasificación. |
| Foro publicado | Aporte en versión visible y respuestas públicas aplicables. | Estado de publicación según la revisión comunitaria y la moderación. |

**Revisión.** Seleccionar recursos presentes en pantallas públicas, abrirlos por su identificador y repetir al retirar la autorización del objeto o del huerto. RF-001, RF-003, RF-006, RF-057, RF-073, RF-076, RF-093, RF-112, RF-128 y RF-151.

#### 4.14. Servicios compartidos y dependencias permitidas

| Área compartida | Servicio que puede usar cada módulo | Propiedad que conserva cada módulo |
| --- | --- | --- |
| Tiempo | Reloj actual o fijo del entorno de prueba. | Regla temporal de su caso de uso y zona aplicable. |
| Identidad | Identidad autenticada y verificación de permisos. | Condiciones propias de edición, publicación o consulta de su recurso. |
| Respuestas | Códigos y estructura uniforme del error. | Selección de la causa y los datos que el usuario puede ver. |
| Persistencia | Transacción, conectividad y motor PostgreSQL. | Repositorios, escrituras y relaciones internas del módulo. |
| Diagnóstico | Identificador de operación, ambiente, versión y nivel de registro. | Datos de contexto autorizados para informar una incidencia. |

Las operaciones de aplicación coordinan servicios por capacidad. Los modelos internos y repositorios quedan en el módulo responsable. La revisión de dependencias comprueba que una operación entre módulos utiliza un contrato de aplicación y que un recorrido que falla se puede analizar con su identificador.

### 5. Coordinación de operaciones y consistencia

#### 5.1. Enviar, validar y publicar un huerto

1. El líder con asignación vigente prepara en privado la ficha del huerto, con los datos y respaldos requeridos para su revisión.
2. El líder envía la ficha desde la aplicación. El servidor comprueba la versión esperada y registra el expediente sobre esa versión.
3. Mientras el expediente está en revisión, el líder conserva el acceso a la gestión privada de su huerto.
4. El representante autorizado abre el expediente desde su cuenta, consulta a distancia los datos y respaldos y registra si valida u observa. El servidor comprueba la vigencia de la revisión. Una observación conserva el motivo y la referencia.
5. Con la validación favorable vigente, el líder confirma la publicación. El servidor verifica dentro de esa operación la revisión validada y los demás datos requeridos para hacerla pública.
6. La consulta pública usa el estado resultante para mapa, ficha, escena y vistas que proyectan el huerto.

**Decisión tardía.** Si el expediente cambió mientras estaba abierto, la operación devuelve MSG-34 y conserva los estados vigentes.

**Subsanación.** Ante una observación, el líder consulta el motivo (MSG-33). Si la observación afecta datos de la ficha, crea una revisión nueva y la envía. Si solo afecta los respaldos, reenvía la misma revisión con los respaldos corregidos. En ambos casos se crea un expediente nuevo que referencia al expediente observado, y la observación anterior sigue consultable (RF-135).

**Cambio o revocación.** La operación registra el hecho y el motivo que corresponda, cierra la publicación abierta en la misma transacción y actualiza la elegibilidad pública. Las consultas siguientes evalúan la versión actual, tanto al entrar desde el mapa como al abrir un enlace directo.

**Registros que deben poder reconstruirse.** Huerto, revisión, envío, decisión, actor, ámbito, instante y resultado de publicación.

**Reglas aplicadas.** RV2-01 (autoridad y vigencia del líder y del representante), RV2-03.1 (condición de publicación), RV2-03.2 (pérdida de publicación), RV2-07.1 y RV2-07.2 (datos públicos y reservados del expediente). La secuencia detallada y las rutas de la API figuran en el [diseño de software detallado, sección 5.1 y la sección 6](#51-enviar-validar-y-publicar-la-ficha-del-huerto).

#### 5.2. Confirmar un hecho y recuperar una respuesta incierta

1. El cliente asigna una identidad a la intención y mantiene los valores ingresados.
2. El servidor comprueba ámbito, etapa, fecha y exigencias de evidencia.
3. La operación resuelve si la clave corresponde a una intención nueva o a una ya registrada.
4. Para una intención nueva válida, guarda el hecho, revisión y foto conforme a la consistencia del registro.
5. Para un reintento idéntico confirmado, devuelve el resultado de la operación original.
6. Si el navegador pierde el resultado, muestra el estado incierto y permite recuperar la misma operación.

**Versiones.** Corregir requiere motivo y referencia a la revisión esperada. La escritura de la versión nueva, su evidencia y la posición vigente mantiene el último estado completo si se produce un rechazo.

**Conflicto de identidad.** Volver a usar una clave con otros datos genera el conflicto de la ERS. La interfaz conserva los datos para que el usuario recupere la operación o envíe una intención nueva.

**Alcance temporal.** Los avisos de agenda pueden orientar la fecha futura. La fecha real informada se comprueba en el servidor al confirmar el hecho.

#### 5.3. Adjuntar y consultar un clip

1. Desde el detalle del hecho, la interfaz verifica que la pantalla tenga una acción de adjuntar habilitada y presenta el formato, la duración y el tamaño.
2. La API valida sesión, huerto y revisión sobre la que se solicita la asociación.
3. El módulo de evidencias valida los atributos y decide si puede persistir el archivo.
4. La confirmación enlaza evidencia y revisión en la operación autorizada.
5. El reproductor solicita el recurso de forma separada. El servidor comprueba quién puede leer esa revisión y entrega el contenido o el rechazo aplicable.
6. La consulta del archivo admite lectura parcial para reproducir o avanzar, con la misma autorización.

**Rutas de rechazo.** Un archivo incompatible conserva el hecho y la foto. Si la revisión cambió durante el envío, se aplica la política de versión esperada. Una cuenta ajena queda fuera de la entrega de bytes.

**Datos para evaluar.** Clip admisible, formato incompatible, exceso de límite, acceso fuera del huerto, consulta histórica y restauración de una copia con archivo.

#### 5.4. Programar una labor y consultar el recordatorio

1. El líder abre la agenda del huerto sujeto a su autorización.
2. La interfaz propone una fecha local futura. El servidor resuelve la zona del huerto y valida la fecha.
3. La agenda guarda la planificación y la fecha del recordatorio.
4. Al consultar la bandeja, el servidor vuelve a comprobar el ámbito y compara la fecha de aviso con el reloj.
5. La bandeja presenta el aviso aplicable con enlace al plan y fecha prevista.
6. La bitácora se actualiza mediante la operación de registro del hecho cuando la labor se realiza.

**Cambio de fecha.** La bandeja usa la fecha de aviso derivada del plan vigente. Un recordatorio conserva la referencia a la planificación que puede abrirse con el permiso actual.

**Prueba de límite.** Fijar el reloj justo antes del cambio de fecha local que activa el recordatorio y repetir después. En otra zona el cambio de fecha se calcula con la propia referencia del huerto.

#### 5.5. Confirmar o rectificar una recompensa

1. El líder confirma que el respaldo reúne los controles de su misión.
2. Juego registra el efecto sobre el tablero privado y pone el respaldo vigente a disposición de revisión institucional.
3. El representante verifica, observa o revoca sobre una versión exacta.
4. Juego determina si existe un respaldo vigente verificado, si el huerto es elegible y si ya se cuenta una recompensa del mismo hito.
5. Ante una corrección relevante, revisa los respaldos dependientes y conserva cualquier alternativa que siga cumpliendo.
6. El ranking publica la variación autorizada. El detalle queda en la consulta privada del responsable.

**Comparación de resultados.**

| Condición verificada después de un cambio | Tablero privado | Ranking público |
| --- | --- | --- |
| Respaldo reportado vigente, todavía sin verificación institucional. | Se aplica el puntaje reportado que corresponda. | La recompensa de ese respaldo espera verificación vigente. |
| Respaldo verificado vigente y huerto publicado, con validación vigente y publicación confirmada por el líder. | Se mantiene una recompensa reportada según las condiciones. | Se cuenta una sola recompensa por el hito y campaña. |
| Respaldo verificado vigente, pero el huerto está validado sin publicar, en revisión o revocado. | Se mantiene la recompensa reportada. | No se cuenta. El huerto no figura en el ranking hasta que vuelva a estar publicado. |
| El respaldo pierde su verificación y otro respaldo sigue vigente y verificado para el mismo hito. | Se aplican los controles de reporte vigentes. | Se conserva una sola recompensa por el respaldo alternativo. |
| El MSP observa o revoca el único respaldo verificado y sus controles comunitarios siguen cumplidos. | Se conserva la recompensa reportada, identificada como observada o revocada por el MSP. | Se retira la recompensa con la causa pública «Respaldo observado por el MSP» o «Verificación revocada por el MSP». |
| Una corrección deja el único respaldo pendiente de revisión del líder o con una condición incumplida. | El hito aporta cero puntos hasta una nueva confirmación del líder. | El hito aporta cero puntos hasta una nueva verificación favorable, con la causa «Evidencia corregida». |

Las filas aplican RV2-17.2 a RV2-17.6. La elegibilidad del huerto para el ranking es la de RV2-03.1: revisión vigente validada y publicación confirmada por el líder. Una validación sin publicar no basta.

La elegibilidad personal se resuelve de forma específica para la contribución. La corrección de una evidencia puede cambiar reconocimientos personales aunque se mantenga un respaldo comunitario alternativo.

#### 5.6. Empaquetar y mover un recurso de bodega

1. Ciclo entrega la referencia del hecho de empaquetado y su procedencia.
2. Bodega valida huerto, recurso, lote, espacio y unidad.
3. La confirmación asocia el lote a ese origen y conserva la referencia educativa que identifica la etiqueta.
4. Una entrada o salida válida se aplica y registra dentro de la misma transacción que protege existencias.
5. Ante dos salidas sobre el mismo saldo, la segunda evalúa el saldo vigente y aplica o rechaza su solicitud.
6. Un reenvío con la misma intención confirmada recupera el movimiento registrado.

**Evidencia clave.** Existencias antes y después, unidad implicada, actor, hora, clave de intención y referencia de lote. Las consultas por unidad evitan agregaciones entre mediciones diferentes.

#### 5.7. Revisar, publicar y retirar un aporte

1. El participante presenta un tema o respuesta con su vínculo y aceptación aplicables.
2. El foro crea la versión pendiente y la bandeja la expone al líder de la comunidad autora.
3. El líder aprueba o rechaza esa versión, con motivo cuando se requiere.
4. La consulta pública recupera la versión que conserva autorización de publicación.
5. Una nueva edición queda pendiente hasta resolver su revisión.
6. El moderador puede retirar la publicación dentro de su ámbito, con motivo y efecto sobre respuestas dependientes.

**Evidencia clave.** La versión bajo revisión, el estado de publicación, el rol y ámbito de la decisión y la razón consultable por la persona autorizada.

#### 5.8. Fronteras transaccionales y efectos de un rechazo

| Operación de escritura | Datos que cambian juntos | Condición de conflicto |
| --- | --- | --- |
| Alta inicial de cuenta | Cuenta de participante y tres constancias aplicables. | Registro incompleto o requisito de identidad que el servicio debe rechazar. |
| Envío o reenvío de la ficha a revisión | Expediente digital ligado a la revisión exacta y a sus respaldos, con la referencia al expediente observado cuando se subsana. | La revisión esperada ya no es la vigente, faltan datos o respaldos exigidos, o la asignación del líder perdió vigencia. |
| Decisión MSP sobre la ficha (validar u observar) | Decisión con actor, ámbito, instante y motivo cuando corresponde. | El expediente ya tiene decisión, la revisión cambió desde que se abrió (MSG-34) o la autoridad perdió ámbito. |
| Revocación de la validación | Decisión de revocación y cierre de la publicación abierta con su causa, en la misma transacción. | La validación ya no es la vigente o la autoridad perdió ámbito. |
| Cambio de un dato sujeto a validación | Nueva revisión en borrador y cierre de la publicación abierta con su causa, en la misma transacción. | La revisión base cambió desde que el líder abrió la edición. |
| Corrección del hecho | Nueva revisión, evidencia asociada y efectos sobre las acreditaciones afectadas. | La revisión esperada ya cambió o la evidencia no pasa la validación. |
| Publicación de huerto | Estado de publicación de la revisión habilitada. | La revisión o facultad cambió antes de confirmar. |
| Decisión MSP sobre respaldo | Decisión identificable y cambio de la elegibilidad aplicable. | Se reemplazó el respaldo presentado o la autoridad perdió ámbito. |
| Movimiento de bodega | Identidad de operación, movimiento confirmado y saldo efectivo. | Falta de saldo, unidad inválida o identidad repetida con contenido distinto. |
| Aprobación o retiro en el foro | Decisión y estado visible sobre el aporte, con efecto sobre su hilo según la regla. | Versión superada, causa exigida ausente o ámbito insuficiente. |

Los avisos y las vistas públicas se obtienen de datos vigentes después de la confirmación. La lectura puede proceder de una proyección, siempre que aplique la misma regla de vigencia que el dato que la origina. En V2 se consulta desde la misma base para que una revocación, una corrección o la modificación de la agenda se reflejen en la primera lectura aplicable.

### 6. Acceso, visibilidad y procedencia

#### 6.1. Matriz arquitectónica de permisos

| Recurso u operación | Actor y alcance admitidos | Proyección o control |
| --- | --- | --- |
| Mapa, ficha y huerto virtual | Cualquier persona para huertos en estado publicable. | Datos de ubicación y ficha autorizados. |
| Datos privados de gestión | Líder con asignación vigente en el huerto o permiso específico de consulta institucional. | Campos requeridos por la gestión o expediente, según la operación. |
| Cuenta y progreso | Titular, y autoridades habilitadas para las operaciones concretas que lo requieran. | Datos propios y relaciones autorizadas. |
| Agenda y recordatorios | Personas autorizadas para el huerto y labor según su ámbito. | Nombre de la labor, fecha prevista y detalle aplicable. |
| Actividad y foto vigentes | Líder o autoridad facultada, más la proyección pública que corresponda a la foto autorizada. | Hecho y evidencia por separado. |
| Historial de evidencia y clips | Acceso al detalle o revisión según permiso y ámbito. | Archivo solicitado con verificación del recurso y de la sesión. |
| Expediente | Representante con facultad y alcance vigente, y líder para las partes que puede consultar o subsanar. | Datos vinculados a la revisión exacta y a la operación. |
| Catálogo y lecciones | Consulta de contenido publicable y escritura institucional mediante permiso explícito. | Versión, procedencia y estado de uso. |
| Puntaje público y privado | Visita pública para puestos elegibles. Responsable autorizado para el detalle de su huerto. | Resumen de ajuste público o detalle con actor y versiones, según la vista. |
| Bodega | Líder del huerto y accesos institucionales expresamente autorizados. | Existencias, origen, movimientos y condiciones registradas. |
| Foro y moderación | Público para versiones publicadas. Participación, revisión y retiro con sus condiciones respectivas. | Estado visible del hilo o historial según el actor y la comunidad. |

Cuando una persona cambia de función, las próximas solicitudes se evalúan con las relaciones vigentes. Una URL, un identificador o la pertenencia a otra comunidad no concede facultades sobre el objeto. Las vistas se componen con datos expresamente admitidos para cada operación.

#### 6.2. Sesión, configuración HTTPS y adjuntos

- Usar la sesión de servidor y la configuración de Spring Security del producto como base. Mantener cookie `HttpOnly`, `SameSite=Lax` y atributo `Secure` en el entorno HTTPS.
- Exigir el control CSRF en las escrituras que usan sesión. Documentar las operaciones aplicables y conservar la obtención del token mediante el cliente.
- Verificar credenciales en el servidor, aplicar la política de intentos del Anexo B y presentar un mensaje genérico ante ingreso inválido.
- Aplicar expiración por inactividad conforme al umbral de RC-I2-15. El cierre y la revocación se verifican desde la operación que necesita el permiso.
- Limitar el tamaño de los adjuntos en el alojamiento y en la aplicación. Validar, en el servidor, el contenido antes de guardarlo y resolver el ámbito antes de entregarlo.
- Para archivos privados, usar encabezados acordes a la visibilidad y evitar reutilización de respuestas en cachés compartidas. La interfaz vuelve a consultar el permiso cuando se abre el recurso.

[Configuración inicial de seguridad](../v2/backend/src/main/java/ec/epn/huertos/acceso/SeguridadConfig.java) · [Parámetros del servidor](../v2/backend/src/main/resources/application.yml)

#### 6.3. Autoría y diagnóstico

En las decisiones institucionales, moderación y demás cambios relevantes debe poder determinarse la persona que ejecutó la operación, su ámbito, el recurso, la versión, el instante, el resultado y el motivo cuando la regla lo requiere. El evento de auditoría participa en la confirmación de la acción cuando constituye su evidencia. Los rechazos definidos también conservan un rastro útil para diagnóstico.

| Registro | Uso | Datos visibles según el canal |
| --- | --- | --- |
| Respuesta a la persona | Explicar el estado y la acción que se puede intentar a continuación. | Código de dominio, mensaje en español y campo pertinente. |
| Registro técnico | Seguir una solicitud o diagnosticar un problema de servicio. | Identificador de correlación, decisión, recurso según la política y versión desplegada. |
| Historial autorizado | Reconstruir una modificación o decisión de negocio. | Actor, revisión, regla, instante, estado, motivo y referencia al resultado. |
| Resumen público | Explicar una variación de puntaje o mostrar contenido autorizado. | Solo la causa, el dato y la versión de regla que permite la ERS. |

Los registros distribuidos excluyen credenciales, tokens de sesión y contenido privado. En pruebas se usan cuentas ficticias. Los reportes de diagnóstico conservan el identificador de operación y el ambiente, de modo que pueda compararse el comportamiento antes y después de un cambio.

#### 6.4. Procedencia y protección del contenido

El catálogo y las lecciones identifican su fuente, versión y alcance educativo. El responsable institucional conserva el vínculo con el documento, anexo o página cuando consta. Las etiquetas de lote resuelven los textos y referencias a partir de la versión correspondiente del catálogo. La moderación utiliza el motivo tipificado para indicaciones sin respaldo institucional autorizado.

La referencia al MSP en el producto identifica la fuente del contenido y la función de revisión dentro de la aplicación. Los expedientes del entorno de evaluación indican su carácter ficticio. Las advertencias y ausencias permitidas se presentan con la información disponible según la fuente y la regla vigente.

### 7. Calidad y estrategia de verificación

La ERS 2.2 y el Anexo B definen 24 identificadores de calidad y sus condiciones de aceptación. Esta sección documenta el soporte de la arquitectura, la evidencia que se debe recoger y el lugar donde se verifica. Los resultados se registran sobre un candidato identificado.

#### 7.1. Prioridad ISO 25010 y tácticas de arquitectura

La calidad se especifica con el modelo de producto ISO/IEC 25010:2023: 9 características y 40 subcaracterísticas. La prioridad de 1 a 5 de cada característica y su telaraña están en la [línea base, sección 1.4.1](#141-prioridad-de-las-características-escala-de-1-a-5). La columna **Anexo B** indica cómo clasificó el equipo de requisitos cada subcaracterística:

| Clase | Significado |
| :---: | --- |
| E | Exigencia explícita de la retroalimentación sobre la V1. |
| P | Prioridad del proyecto. |
| A | Cobertura acotada a escenarios concretos. |
| F | Fuera del compromiso específico, con justificación. |

La tabla indica, para cada subcaracterística, qué táctica de arquitectura la soporta y en qué decisión AD-V2 o sección se apoya.

| Característica (prioridad) | Subcaracterística | Anexo B | Táctica en la arquitectura | Decisión | RC |
| --- | --- | :---: | --- | --- | --- |
| Adecuación funcional (5) | Completitud funcional | P | Cada RF tiene un módulo y una clase responsables; la matriz del diseño detallado lo comprueba. | AD-V2-01 | RC-I2-01 |
| Adecuación funcional (5) | Correctitud funcional | P | Las reglas de fase lunar, permiso, puntaje y existencias se resuelven en un único servicio, que comparte el resultado con quien lo consume. | AD-V2-06, AD-V2-09 | RC-I2-02 |
| Adecuación funcional (5) | Pertinencia funcional | P | La navegación conserva el huerto o la misión desde donde se parte; las rutas se organizan por perfil. | AD-V2-10 | RC-I2-03 |
| Eficiencia en el desempeño (3) | Comportamiento temporal | P | Carga por ruta, consultas con campos acotados y escena 3D bajo demanda. | AD-V2-10 | RC-I2-04 |
| Eficiencia en el desempeño (3) | Utilización de recursos | P | La escena y los clips se descargan solo al abrirse; los clips admiten lectura parcial. | AD-V2-07, AD-V2-10 | RC-I2-05 |
| Eficiencia en el desempeño (3) | Capacidad | P | Paginación de listas que crecen y medición con un perfil de carga definido. | AD-V2-01 | RC-I2-22 |
| Compatibilidad (2) | Coexistencia | A | Puertos, base y configuración propios por entorno. | AD-V2-12 | RC-I2-23 |
| Compatibilidad (2) | Interoperabilidad | A | Teselas de OpenStreetMap con atribución, y lista alternativa si fallan. | AD-V2-10 | P-V2-03 |
| Capacidad de interacción (5) | Reconocibilidad de la adecuación | P | Páginas por perfil con propósito visible: mapa, misiones y gestión. | AD-V2-10 | RC-I2-03 |
| Capacidad de interacción (5) | Capacidad de aprendizaje | P | Módulo Aprender, ayuda contextual y ejemplo de la práctica en cada misión. | Sección 4.5, sección 4.11 | RC-I2-06 |
| Capacidad de interacción (5) | Facilidad de operación | E | Controles táctiles y de teclado; la escena 3D tiene una lista equivalente. | AD-V2-10 | RC-I2-07 |
| Capacidad de interacción (5) | Protección contra errores de usuario | E | Validación explicada, valores conservados, `claveOperacion` y `revisionEsperada`. | AD-V2-11 | RC-I2-08 |
| Capacidad de interacción (5) | Involucramiento del usuario | E | Tablero con reto, progreso, recompensa y siguiente paso. | AD-V2-06 | RC-I2-06 |
| Capacidad de interacción (5) | Inclusividad | E | Texto junto a iconos y colores, foco visible, contraste, ampliación y alternativa a la escena. | AD-V2-10 | RC-I2-09 |
| Capacidad de interacción (5) | Asistencia al usuario | P | Cada mensaje MSG indica una acción para continuar. | Sección 4.1 | RC-I2-08 |
| Capacidad de interacción (5) | Autodescriptividad | P | Estado de la ficha, del hecho y del aporte derivado y visible, junto con su procedencia. | AD-V2-05 | RC-I2-06, RC-I2-08 |
| Fiabilidad (4) | Ausencia de fallos | E | Recorridos Playwright por perfil ejecutados en CI sobre el candidato. | AD-V2-12 | RC-I2-10 |
| Fiabilidad (4) | Disponibilidad | E | Candidato HTTPS identificado y monitoreado durante la evaluación. | AD-V2-12 | RC-I2-11 |
| Fiabilidad (4) | Tolerancia a fallos | P | Consulta textual si fallan el mapa o el 3D; los envíos pueden recuperarse. | AD-V2-10, AD-V2-11 | RC-I2-08, RC-I2-10 |
| Fiabilidad (4) | Capacidad de recuperación | P | Copia que incluye base, fotos y clips, y restauración en otro entorno. | AD-V2-07, AD-V2-12 | RC-I2-12 |
| Seguridad (4) | Confidencialidad | E | HTTPS, autorización por recurso y ámbito, y evidencias entregadas solo por canales autorizados. | AD-V2-02, AD-V2-03 | RC-I2-13 |
| Seguridad (4) | Integridad | E | Transacciones por caso de uso, FK compuestas, versión esperada y unicidad de la clave de operación. | AD-V2-04, AD-V2-11 | RC-I2-14 |
| Seguridad (4) | No repudio | F | No se exige prueba criptográfica de autoría ante terceros; la cubre Responsabilidad. | — | — |
| Seguridad (4) | Responsabilidad y rendición de cuentas | P | Decisiones, confirmaciones y movimientos guardan actor, asignación, versión e instante. | AD-V2-03, AD-V2-06 | RC-I2-16 |
| Seguridad (4) | Autenticidad | E | Sesión de servidor; la identidad y la vigencia de la asignación se revalidan en cada operación. | AD-V2-03 | RC-I2-15 |
| Seguridad (4) | Resistencia | P | Retardo progresivo ante intentos fallidos y protección CSRF en las mutaciones. | AD-V2-02 | RC-I2-15 |
| Mantenibilidad (5) | Modularidad | E | Monolito modular con dependencias en un solo sentido y servicios públicos entre módulos. | AD-V2-01 | RC-I2-17 |
| Mantenibilidad (5) | Reusabilidad | A | La validación lunar, los adjuntos y los mensajes se comparten entre módulos. | AD-V2-09 | RC-I2-17 |
| Mantenibilidad (5) | Facilidad de analizar | E | Registros técnicos con identificador de operación y sin datos personales. | Sección 6.3 | RC-I2-18 |
| Mantenibilidad (5) | Facilidad de modificar | E | Recompensas como datos versionados por campaña y reglas lunares intercambiables (patrón Estrategia). | AD-V2-06, AD-V2-09 | RC-I2-19 |
| Mantenibilidad (5) | Capacidad para ser probado | E | Reloj y calendario inyectables, datos ficticios y PostgreSQL real en las pruebas. | AD-V2-09, AD-V2-12 | RC-I2-20 |
| Flexibilidad (3) | Adaptabilidad | E | Una sola interfaz responsiva para escritorio, tableta y celular. | AD-V2-02, AD-V2-10 | RC-I2-21 |
| Flexibilidad (3) | Escalabilidad | E | Se mide la capacidad con una configuración base y con otra con más recursos, bajo el mismo perfil. | AD-V2-01 | RC-I2-22 |
| Flexibilidad (3) | Instalabilidad | P | Imagen Docker única, migraciones Flyway y README desde un clon limpio. | AD-V2-04, AD-V2-12 | RC-I2-23 |
| Flexibilidad (3) | Reemplazabilidad | F | La V2 evoluciona el mismo producto mediante migraciones. | — | — |
| Protección (3) | Restricción operativa | P | El contenido medicinal es de solo lectura para el líder y proviene del catálogo institucional. | Sección 6.4 | RC-I2-24 |
| Protección (3) | Identificación de riesgos | P | Antes de publicar se verifica que haya fuente, autorización y validación. | AD-V2-05 | RC-I2-24 |
| Protección (3) | Protección ante fallos | P | Lo no confirmado queda pendiente y lo ya aprobado se conserva. | AD-V2-05, AD-V2-06 | RC-I2-24 |
| Protección (3) | Advertencia de peligro | P | Las advertencias institucionales se muestran en la ficha, en la lección y en la etiqueta del lote. | Sección 6.4 | RC-I2-24 |
| Protección (3) | Integración segura | F | No se integra con equipos que puedan causar daño físico. | — | — |

**Lectura.** Las tres características con prioridad 5 son la base de calidad de todo producto de techmOS. Entre las tres están detrás de 7 de las 12 decisiones de arquitectura:

| Característica | Decisiones |
| --- | --- |
| Adecuación funcional | AD-V2-01, AD-V2-05, AD-V2-06 y AD-V2-09 |
| Capacidad de interacción | AD-V2-10 y AD-V2-11 |
| Mantenibilidad | AD-V2-01, AD-V2-06, AD-V2-09 y AD-V2-12 |

Seguridad (prioridad 4) aporta 3 de las 15 exigencias explícitas y sostiene AD-V2-02 y AD-V2-03.

Las subsecciones siguientes detallan el soporte y la verificación de cada RC.

#### RC-I2-01 · Completitud

**Soporte.** La matriz ampliada liga las capacidades a dueños de componente. Los recorridos por perfil representan desde una consulta pública hasta una decisión institucional, el trabajo de agenda y el registro de evidencia.

**Verificación.** Revisar cada recorrido funcional acordado junto a su HU, CA, caso de prueba y resultado ejecutado. Verificar las obligaciones de entrega con la matriz CG del Anexo C.

#### RC-I2-02 · Correctitud

**Soporte.** Las decisiones de fase, acceso, puntuación y saldo se resuelven en servicios propietarios y comparten las mismas reglas con sus consumidores.

**Verificación.** Ejecutar los escenarios de referencia del Anexo B y comparar su resultado observable. Incluir casos de borde de fecha, verificación de dos respaldos, autorización por huerto y movimientos por unidad.

#### RC-I2-03 · Pertinencia y contexto

**Soporte.** Los enlaces de mapa, ficha, visor y misiones transportan la identidad estable del objeto que inició el recorrido.

**Verificación.** Abrir ficha, escena, zona y lección desde su selección original y volver al mismo contexto. Registrar las combinaciones probadas.

#### RC-I2-04 · Tiempo de consulta y escena

**Soporte.** Cargas de datos diferenciadas, paginación de listas y separación de recursos del visor. El clip se solicita después de abrir su recurso.

**Verificación.** En el perfil Q2, medir 100 cargas textuales y 30 aperturas en frío de la escena en el celular físico acordado. Aplicar p95 de hasta 3 s en texto y de hasta 8 s en la escena. Registrar fallas por separado y conservar los resultados por ruta.

#### RC-I2-05 · Recursos iniciales

**Soporte.** Compilación de producción y módulos de escena y contenido multimedia activados según la ruta o acción.

**Verificación.** Medir una apertura directa con caché vacía bajo Q2. Contrastar el umbral de 250 KiB por ruta inicial del Anexo B y verificar que la carga inicial carece de recursos propios de la escena y de clips.

#### RC-I2-06 · Avance y acción de aprendizaje

**Soporte.** El tablero lee condiciones de la campaña, el paso actual y el paso siguiente junto al progreso. El motor de aprendizaje vincula la explicación a la práctica.

**Verificación.** Revisar en cada misión prevista el propósito, requisitos, recompensa, progreso y acción. Probar una respuesta errónea y su recuperación.

#### RC-I2-07 · Operación de recorridos

**Soporte.** Las acciones críticas usan controles accesibles para consulta, gestión y revisión. Los controles de la escena están separados del contenido textual.

**Verificación.** Completar consulta, registro, misión y revisión en las combinaciones acordadas. Verificar rotación, zoom y selección donde se admite el 3D.

#### RC-I2-08 · Errores y recuperación

**Soporte.** El cliente conserva valores válidos y la identidad de intención. La API informa un código, el campo pertinente y el estado resultante.

**Verificación.** Repetir el envío identificado tras una respuesta interrumpida. Comprobar resultado recuperable, una sola escritura y datos válidos conservados cuando corresponde.

#### RC-I2-09 · Inclusividad

**Soporte.** Estado y acción con texto además de iconografía. Navegación y alternativas disponibles sin depender de la escena. Controles capaces de recibir foco.

**Verificación.** Revisar teclado y foco visible, texto al 200 %, funcionamiento a 360 y 1280 px CSS, contraste de texto normal de al menos 4,5:1 y opciones equivalentes de consulta.

#### RC-I2-10 · Ausencia de fallos en recorridos

**Soporte.** Operaciones completas en transacciones apropiadas y estados explícitos para recursos externos. Las teselas y el visor pueden fallar por separado.

**Verificación.** Ejecutar diez veces cada recorrido previsto, con las variantes de degradación de mapa y escena. Comprobar consistencia de registros y acceso a la alternativa cuando los datos sigan disponibles.

#### RC-I2-11 · Disponibilidad de la evaluación

**Soporte.** Un candidato identificable en HTTPS y una consulta de referencia que permita comprobar contenido y tiempo de respuesta desde fuera.

**Verificación.** Medir cada cinco minutos durante las 48 horas anteriores a la entrega. El umbral del Anexo B es de 571 respuestas satisfactorias de 576 programadas, dentro de 5 s y con el contenido esperado. Informar por separado la ventana posterior.

#### RC-I2-12 · Copia y restauración

**Soporte.** Respaldo de la base con datos, relaciones, historial y objetos binarios. La imagen y la configuración del candidato se reconstruyen desde una versión identificada.

**Verificación.** Usar una copia de hasta 24 horas y restablecer consulta y gestión dentro de cuatro horas de un incidente simulado. Comprobar fotos, clips, lotes, reconocimientos y revisiones en un ambiente independiente.

#### RC-I2-13 · Acceso a datos y HTTPS

**Soporte.** HTTPS, autorización por recurso y proyecciones públicas de campos explícitos. Los archivos restringidos se sirven mediante la API.

**Verificación.** Comprobar certificado, cookies y datos de respuesta por rol. Inspeccionar que los registros distribuidos excluyen credenciales y sesiones. Repetir con una foto privada y un clip.

#### RC-I2-14 · Integridad

**Soporte.** Transacciones por operación, identidades de intención, comprobación de versión y control de saldo.

**Verificación.** Ejecutar los rechazos y reenvíos previstos, provocar conflictos de concurrencia y comparar los datos previos y posteriores. La evidencia incluye el resultado asociado a cada operación.

#### RC-I2-15 · Identidad y vigencia

**Soporte.** Sesión en servidor, revisión de permiso en cada operación, política de intentos y expiración por inactividad según el Anexo B.

**Verificación.** Revocar durante una sesión y comprobar la siguiente solicitud. Probar expiración tras 30 minutos de inactividad, manejo de intentos y mensaje genérico de ingreso inválido. Ejecutar P-063 sobre HTTPS.

#### RC-I2-16 · Autoría

**Soporte.** Historial de decisión con revisión, actor, instante, resultado y motivo aplicable en catálogo, acceso, hechos, publicación, juego y foro.

**Verificación.** Tomar operaciones admitidas y rechazadas definidas por el Anexo B y reconstruir el estado con su registro de autoría. Comparar el detalle autorizado con el resumen público.

#### RC-I2-17 · Modularidad

**Soporte.** Operaciones por paquete, dependencias explícitas y repositorios propietarios. La regla lunar se comparte mediante el servicio correspondiente.

**Verificación.** Revisar importaciones o reglas automatizadas del proyecto. Registrar cero dependencias fuera de los límites acordados, cero ciclos nuevos y la reutilización de la evaluación lunar.

#### RC-I2-18 · Diagnóstico

**Soporte.** Códigos de dominio, correlación de solicitudes, identificación del candidato y trazas con información autorizada.

**Verificación.** Reconstruir cada una de las tres incidencias definidas en hasta 15 minutos. Registrar el recorrido desde el síntoma hasta la operación y la causa.

#### RC-I2-19 · Cambio de recompensas

**Soporte.** La regla se identifica por campaña y versión. Los consumidores consultan resultados de juego mediante su contrato.

**Verificación.** Modificar una recompensa en el área correspondiente, consultar una campaña histórica y repetir casos dependientes. La evidencia comprueba que la versión anterior mantiene su regla.

#### RC-I2-20 · Repetibilidad de pruebas

**Soporte.** Reloj inyectado, datos de control, reglas versionadas y entorno de pruebas aislado.

**Verificación.** Repetir una corrida con el mismo commit, reloj, reglas y datos. Conservar los dos conjuntos de veredictos y los parámetros que permiten compararlos.

#### RC-I2-21 · Dispositivos y navegadores

**Soporte.** Mismas capacidades web, interfaz adaptable y consulta alternativa para la representación 3D.

**Verificación.** Completar los recorridos de las combinaciones acordadas. Identificar por separado la evidencia de equipo físico y emulación, incluida la cobertura de Safari acordada para la evaluación.

#### RC-I2-22 · Capacidad y escalabilidad

**Soporte.** Consultas acotadas al propósito de cada vista, carga separada de binarios y aplicación y base dimensionables.

**Verificación.** Con Q2, sostener 20 sesiones, p95 de hasta 3 s y hasta 1 % de errores inesperados. Comparar con recursos ampliados bajo los mismos datos y carga para comprobar el incremento mínimo del 25 % según el método del Anexo B.

#### RC-I2-23 · Instalación y coexistencia

**Soporte.** Maven Wrapper, lockfile, imagen reproducible, variables por entorno y datos de prueba separados.

**Verificación.** Una segunda persona reconstruye y arranca desde un clon limpio y confirma que puede instalar un ambiente separado. Incluir la migración de datos de control de V1.

#### RC-I2-24 · Procedencia

**Soporte.** Referencias, versiones y visor público para el contenido institucional. Las reglas de foro permiten registrar indicaciones rechazadas por ausencia de respaldo.

**Verificación.** Comparar el dato mostrado con la ficha autorizada y revisar ausencias, advertencias trasladadas y visibilidad del aporte rechazado.

### 8. Construcción, despliegue y operación

#### 8.1. Secuencia de construcción del candidato

1. Identificar el commit y recuperar las versiones de Java, Node y PostgreSQL acordadas.
2. Resolver las dependencias de la interfaz con `npm ci` y compilar los recursos de producción.
3. Verificar el servidor con Maven Wrapper y las pruebas de integración.
4. Ejecutar los recorridos de navegador con sus datos y reloj declarados.
5. Empaquetar la imagen que sirve la interfaz compilada y la API. Asociar su etiqueta al commit integrado.
6. Preparar la base y comprobar el esquema desde una copia antes de usar el candidato para evaluación.
7. Publicar en el entorno HTTPS acordado, comprobar el dominio, las cuentas de demostración y las políticas de sesión y carga.
8. Guardar la evidencia de construcción y los resultados de las verificaciones de esa imagen.

[Dockerfile](../Dockerfile) · [Compose](../docker-compose.yml) · [CI](../.github/workflows/ci.yml) · [Pruebas de navegador](../v2/frontend/e2e)

#### 8.2. Ambientes y aislamiento

| Entorno | Objetivo | Condición de datos y acceso |
| --- | --- | --- |
| Desarrollo local | Ejecutar el producto y trabajar sobre una función. | Variables propias, puertos configurables y datos de preparación locales. |
| Integración automatizada | Ejecutar pruebas Java, navegador y construcción con datos de control. | Base aislada, reloj fijo cuando aplica y mecanismos de preparación limitados al entorno de prueba. |
| Evaluación del candidato | Publicar el candidato a los perfiles previstos mediante HTTPS. | Base persistente con datos ficticios y cuentas temporales. Acceso a archivos y expedientes por ámbito. |
| Restauración de prueba | Validar la recuperación de la base y los binarios. | Entorno independiente, copia identificada y control de acceso equivalente al escenario probado. |

La configuración local de Compose usa una base PostgreSQL separada y admite ejecutar la imagen completa. El alojamiento de evaluación mantiene el puerto de la aplicación y los parámetros de base como configuración. El acceso externo usa TLS en el punto configurado por el proveedor. El enlace, el candidato y los tiempos observados se registran junto a la entrega.

#### 8.3. Configuración y diagnóstico de arranque

| Configuración | Punto a revisar | Resultado esperado |
| --- | --- | --- |
| Base | URL JDBC, cuenta de aplicación y migraciones compatibles con el candidato. | Arranque con esquema válido y acceso a registros de control. |
| Puerto y HTTPS | Puerto del proveedor, origen público y atributo seguro de la cookie. | Ficha pública y sesión por la misma URL HTTPS. |
| Adjuntos | Límite del alojamiento, límite multipart de la aplicación y política de clips. | Una carga admitida llega a la aplicación. Una carga fuera de límite obtiene el mensaje previsto. |
| Evaluación | Cuentas ficticias, versión de datos, reloj y alcance territorial de control. | Recorrido reproducible en cada perfil con su ámbito. |
| Diagnóstico | Versión de imagen, ambiente, código de evento y correlación. | Se puede localizar el incidente usando la evidencia de la operación. |

Los secretos se suministran en la configuración del entorno, mediante mecanismos del proveedor o variables locales privadas. Los parámetros del ejemplo sirven para reproducir la configuración con valores propios. El proceso de evaluación registra la URL y la versión desplegada sin incorporar credenciales al repositorio.

#### 8.4. Actualizar una base a partir de V1

1. Identificar el esquema de origen y verificar que su historial de migraciones está disponible.
2. Guardar una copia que incluya tablas y binarios, junto a ejemplos de huerto, ficha, foto y actividad que permitan comparar.
3. Preparar un entorno separado y arrancar el candidato para aplicar las migraciones de V2.
4. Comparar identificadores, asociaciones, estado de la revisión y existencia de archivos.
5. Ejecutar recorridos para consultar la bitácora y el catálogo, y validar la visibilidad de los huertos bajo las reglas de V2.
6. Confirmar que la operación es reproducible antes de aplicarla al ambiente de evaluación.

La versión de aplicación que se ejecuta debe ser compatible con el esquema presente. Ante una incidencia de migración, se conserva la evidencia del intento y se prepara la recuperación desde una copia comprobable. La recuperación verifica código y datos juntos.

#### 8.5. Disponibilidad y recuperación de la evaluación

La prueba de disponibilidad se toma desde fuera del entorno y usa una consulta representativa con contenido reconocible. La verificación registra el tiempo de respuesta, el resultado y el identificador del candidato. Los intervalos sin evidencia se contabilizan de acuerdo con el Anexo B.

Para comprobar recuperación, restaurar una copia en un entorno independiente, arrancar la imagen identificada y confirmar la consulta pública y una operación privada. Revisar fotos y clips, un lote, una acreditación y revisiones de control. Medir el tiempo de restauración desde el incidente simulado según el criterio.

#### 8.6. Evidencias que acompañan el despliegue

- Commit, etiqueta de imagen y estado de CI.
- Inventario del perfil de evaluación y guía para reproducir la configuración con valores propios.
- Resultado de migraciones y casos de regresión de datos.
- Salida de pruebas Java, cobertura disponible y recorridos Playwright.
- Registros de dispositivos, tiempos de interacción, carga, disponibilidad y restauración según los criterios aplicables.
- Resultado por recorrido crítico y evidencia del rol que lo ejecutó.

#### 8.7. Herramientas y responsabilidad de uso

| Área | Herramienta que parte del repositorio | Uso y comprobación en V2 |
| --- | --- | --- |
| Interfaz | React, TypeScript, Vite y npm. | Compilación de producción, carga diferida y comprobación en la matriz de navegadores. |
| Cartografía y visualización | Leaflet, OpenStreetMap, Three.js y React Three Fiber. | Mostrar mapa y huerto virtual. Verificar las dos alternativas de consulta en forma independiente. |
| Servidor | Java 21, Maven Wrapper, Spring Boot y Spring Security. | Construcción de API, política de acceso, sesión y operaciones transaccionales. |
| Cálculo temporal | Reloj de Java y Commons SunCalc. | Reproducir el instante de un hecho y verificar zonas y fronteras de la regla lunar. |
| Datos | PostgreSQL 17, Flyway, JPA y JDBC. | Aplicar migraciones, mantener relaciones y verificar concurrencia y recuperación. |
| Pruebas de servidor | Pruebas Java con JUnit y Testcontainers, más reportes de JaCoCo. | Probar reglas, permisos, recuperación del estado y transacciones sobre PostgreSQL. |
| Pruebas de navegador | Playwright. | Ejecutar recorridos por perfil, verificar alternativas y revisar la interfaz desplegada. |
| Entrega técnica | Docker, Docker Compose y GitHub Actions. | Preparar entornos, entregar un candidato identificado y registrar evidencia de CI. |

Las versiones exactas se toman del POM, del archivo de dependencias fijadas de la interfaz y de la imagen que construye el candidato. Los resultados de carga y disponibilidad deben indicar las versiones de sus herramientas y las condiciones del entorno. Una herramienta propuesta en el plan se registra como utilizada cuando aporta evidencia de una ejecución.

[POM y configuración de pruebas](../v2/backend/pom.xml) · [Dependencias de la interfaz](../v2/frontend/package.json) · [Flujo de CI](../.github/workflows/ci.yml)

#### 8.8. Presupuesto de almacenamiento para clips

El tamaño de la base en evaluación depende del número de revisiones conservadas con archivos adjuntos. A modo de cálculo de infraestructura, un conjunto de 500 revisiones con clips en el límite de 5 MiB requiere aproximadamente 2,44 GiB de contenido de video. Esta estimación cubre los binarios. Para asignar el volumen de datos y de copia, sumar fotos, tablas, índices, historial y el espacio temporal requerido al restaurar.

El perfil Q2 del Anexo B fija el volumen de actividades para medir el producto. La corrida que evalúa evidencia debe documentar cuántas revisiones contienen clip, su tamaño representativo y la frecuencia de reproducción. Un candidato con la misma cantidad de actividades pero diferente volumen de archivos puede tener tiempos de recuperación distintos.

La restauración valida tanto que la aplicación localiza el clip como que puede reproducirlo desde la revisión autorizada. El reporte registra el tamaño de la copia, el tiempo de restauración y una verificación de entrega parcial. Estas observaciones permiten ajustar los recursos del entorno con el mismo alcance funcional.

#### 8.9. Parámetros con efecto sobre casos de prueba

| Parámetro de V1 o grupo de configuración | Uso durante la integración | Evidencia que se registra |
| --- | --- | --- |
| `DB_URL` y cuenta de base | Seleccionar la base local, de integración, evaluación o restauración. | Ambiente lógico usado y resultado de Flyway. Las credenciales permanecen en su canal privado. |
| `PORT` y `APP_PORT` en Compose | Configurar el puerto del servidor y, en local, el puerto que se publica desde el contenedor. | Origen o dirección de la instancia sometida a prueba. |
| `COOKIE_SECURE` | Habilitar cookies de sesión seguras en el origen HTTPS de evaluación. | Comprobación de la sesión y sus atributos en el navegador de prueba. |
| `RELOJ_FIJO` | Repetir pruebas de fase lunar y cambios de fecha de la agenda que usan el reloj del dominio. | Instante fijado, zona del huerto y límite temporal comprobado. |
| Configuración multipart y política de clips | Aplicar los umbrales por solicitud y archivo. La política de dominio comprueba tamaño, formato y duración del clip. | Archivo de prueba admitido, valor límite, rechazo esperado y foto vigente conservada. |
| Configuración de datos ficticios | Preparar cuentas, pertenencias y expedientes coherentes con el perfil de evaluación. | Versión del conjunto y matriz de ámbitos. |

Vincular estos parámetros al informe de la corrida permite explicar diferencias entre un resultado local y uno del candidato desplegado. La documentación de ejecución conserva valores reproducibles de prueba y referencias al ambiente correspondiente.

### 9. Criterios de integración y revisión

#### 9.1. Qué debe mostrar una revisión técnica

| Revisión | Pregunta de control | Evidencia mínima |
| --- | --- | --- |
| Límites y dependencias | ¿Cada módulo conserva sus escrituras y usa los contratos de los demás? | Paquetes, operaciones públicas y grafo de dependencias acordados. |
| Seguridad | ¿El servidor decide el permiso actual y restringe los datos y archivos por ámbito? | Casos por perfil, recursos ajenos, revocación y rutas de evidencia. |
| Consistencia | ¿Las operaciones conservan el estado completo durante reintentos, rechazos y concurrencia? | Comparación de versiones, movimientos, archivos y puntos antes y después. |
| Continuidad | ¿Puede recuperarse un registro de V1 con sus relaciones y archivos? | Copia de control, migración y recorridos verificados. |
| Rendimiento y accesibilidad | ¿La persona puede completar el recorrido con los recursos y dispositivos evaluados? | Mediciones Q2 y verificación manual o automatizada de la matriz del Anexo B. |
| Operación | ¿El candidato se puede construir, publicar y recuperar con una versión identificable? | Imagen, configuración, URL, comprobaciones y ejercicio de restauración. |

#### 9.2. Relación con los demás documentos

- El modelo de datos detalla identidades, referencias, cardinalidades y restricciones de revisiones, agenda, evidencia, lotes y juego.
- Los modelos de estados documentan quién inicia cada transición, el cambio aplicado, la vigencia esperada y las alternativas de rechazo o recuperación.
- El diseño de software (Parte IV del resumen y del detalle) desarrolla el diseño interno. Los diagramas de clases describen atributos, operaciones, responsabilidades y relaciones de dominio. Los diagramas de secuencia explican cómo colaboran controladores, servicios, entidades y repositorios. Los contratos HTTP sirven como referencia técnica para las operaciones expuestas.
- La verificación final registrará resultados de implementación frente a requisitos y umbrales. La matriz de trazabilidad permite localizar los RF afectados por cambios posteriores.

#### 9.3. Referencias de trazabilidad

| Insumo | Secciones útiles |
| --- | --- |
| ERS V2, edición 2.2 | Secciones 2.3–2.4 para perfiles y entorno, sección 3 para requisitos, sección 4 para reglas y estados, secciones 5–6 para datos y mensajes, secciones 7–10 para calidad y restricciones. |
| Anexo A | Historias, criterios y casos de cada recorrido funcional y de calidad. |
| Anexo B | RC-I2-01 a RC-I2-24, perfil Q2, matriz de dispositivos y continuidad de requisitos no funcionales. |
| Anexo C | Correspondencia con los compromisos de la entrega, regresión V1, control de cambios y equivalencia de criterios. |
| Línea base y trazabilidad | Historias, responsable técnico y foco de revisión para los 160 RF, los 24 RC y las restricciones transversales. |

[Línea base ampliada](#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2) · [Síntesis de arquitectura y vistas C4](Arquitectura_y_diseno_resumen_techmOS.md#parte-ii--arquitectura-de-la-v2)


## Parte III · Modelo de datos y estados de Huertos Medicinales Comunitarios V2

**Huertos Medicinales Comunitarios · techmOS**  
**Modelo de datos y estados detallado · Versión 2 · 10 de diciembre de 2026**

### Contenido

- [Alcance y decisiones del esquema](#1-alcance-y-decisiones-del-esquema)
- [Diagramas entidad–relación y cardinalidades](#2-diagramas-entidadrelación-y-cardinalidades)
- [Inventario y diccionario físico](#3-inventario-y-diccionario-físico)
- [Estados y transiciones](#4-estados-y-transiciones)
- [Claves, transacciones y consultas derivadas](#5-claves-transacciones-y-consultas-derivadas)
- [Migración desde la V1](#6-migración-desde-la-v1)
- [Verificación y trazabilidad](#7-verificación-y-trazabilidad)

### 1. Alcance y decisiones del esquema

El modelo traduce la ERS 2.2 y el diseño arquitectónico de la V2 al esquema de PostgreSQL. Contiene entidades, cardinalidades, campos, tipos, claves y controles de consistencia. Las migraciones que se enumeran son los cortes de implementación de la V2. La V1 del repositorio se identifica con el commit `8108ab28e3901e4f6394a157f24a17481d718e60` y sus cuatro migraciones existentes.

El [resumen del modelo](Arquitectura_y_diseno_resumen_techmOS.md#parte-iii--modelo-de-datos-y-estados-de-la-v2) permite explicar el modelo lógico y los cambios de V2. La [arquitectura detallada](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2) asigna las responsabilidades de escritura, los controles de acceso y la revisión remota del MSP. La [matriz de trazabilidad](#parte-i--línea-base-alcance-y-trazabilidad-del-diseño-de-la-v2) localiza los requisitos que motivan las decisiones. Los resultados de migración y casos de prueba se obtendrán cuando se construya un candidato con este esquema.

[Migraciones de V1](../backend/src/main/resources/db/migration) · [Reglas de datos de V1](v1/05_Reglas_datos_y_trazabilidad_techmOS.md)

#### 1.1. Convenciones

| Convención | Aplicación |
| --- | --- |
| PK y FK | Clave primaria y clave foránea. UQ indica unicidad. Los identificadores internos nuevos usan `BIGINT` generado por identidad salvo claves naturales o compuestas expresamente indicadas. |
| Nulabilidad | El diccionario usa **Sí** cuando el campo admite nulo. Una condición adicional indica el punto en que un caso de uso debe exigir un valor. |
| Vigencia | Una versión u operación puede ser vigente para una consulta y conservar anteriores para historial. La vigencia se determina en su módulo utilizando los datos actuales del objeto. |
| Tiempo | Instantes de hecho, decisión y registro en `TIMESTAMPTZ`. Fechas de agenda y vencimientos informados en `DATE` con zona horaria identificada. |
| Unidades | Cantidades en tipos decimales. La unidad forma parte de la regla del saldo. La base conserva el importe registrado sin recalcular cantidades entre unidades. |
| Textos y estados | Estados de dominio en valores controlados mediante `CHECK` o referencias de catálogo. Los códigos se mantienen estables para las consultas y el diccionario. |
| JSONB | Se reserva para estructuras variables de valor que permanecen dentro de una revisión, como geometrías y datos declarativos de etapa. Las relaciones, las fechas de cálculo y las claves de alcance se almacenan como campos con tipo. |
| Historial | Revisiones confirmadas, decisiones, constancias y movimientos se preservan. Las FK de historial usan restricción de borrado y las bajas operativas se registran por estado, fin de vigencia o evento. |
| Escrituras | Las reglas de una fila o de una relación usan restricciones declarativas cuando es posible. Los permisos, reglas entre versiones y agregados concurrentes se verifican en la operación transaccional del módulo responsable. |

#### 1.2. Justificación de las decisiones del modelo

| Decisión | Motivo y efecto práctico |
| --- | --- |
| Conservar las diez identidades de tabla de V1 | Las rutas y registros anteriores siguen siendo localizables. Se pueden comparar fotos, huertos e historial antes y después de migrar sin emparejar registros por nombres. |
| Separar huerto, revisión, expediente, decisión y publicación | La ficha sometida es un objeto identificable. La autorización del líder establece quién trabaja y la validación del expediente establece qué versión puede publicar. Una revocación afecta la publicación de la ficha sin retirar la gestión privada del líder autorizado. |
| Usar un expediente digital que se consulta desde la aplicación | Los datos, croquis y respaldos quedan vinculados a la revisión enviada. El representante del MSP puede validar u observar a distancia desde su cuenta. La decisión conserva autor, instante y ámbito. |
| Preservar `actividad_version` de solo inserción | El disparador actual protege el historial. Una tabla complementaria conserva el alcance por revisión y los datos de etapa de V2 sin sobrescribir filas históricas. |
| Identificar foto, clip y control por la versión exacta que respaldan | Una sustitución de evidencia puede cambiar la elegibilidad de un hito. El modelo identifica cuáles decisiones se relacionaron con el dato que cambió. |
| Separar agenda y hecho real | Una planificación admite fecha futura y un recordatorio. El hecho confirmado requiere instante real, etapa y fotografía. Cada cual alimenta un calendario distinto y tiene controles propios. |
| Mantener el saldo de bodega como suma de movimientos por unidad | Se puede reconstruir una existencia y recuperar un reenvío con su identificador. Bloquear el recurso durante una salida protege el saldo frente a concurrencia. |
| Modelar hitos, respaldos y decisiones como niveles distintos | Un hito puede tener varios respaldos. Se acredita una sola recompensa por huerto, misión y campaña, y se puede retener con un respaldo alternativo vigente. |
| Separar aporte, versión, decisión y selección pública | Una edición pasa a revisión mientras la versión anterior autorizada puede seguir visible. El retiro y los rechazos conservan sus razones e historial. |

#### 1.3. Flujo institucional que conserva el modelo

1. La comunidad elige al líder. El representante facultado registra la autorización emitida para la persona elegida, con referencia, ámbito y vigencia.
2. El líder habilitado prepara en privado la ficha del huerto y adjunta los respaldos requeridos. Al enviarlos desde la aplicación, la solicitud queda ligada a esa revisión.
3. El representante consulta a distancia el expediente de su ámbito y registra si valida u observa. El líder sigue usando la gestión privada mientras se resuelve la solicitud.
4. Con una validación vigente y los datos aptos, el líder confirma la publicación. Las vistas públicas aplican la misma condición de elegibilidad. La revisión de hitos se registra mediante expedientes de respaldo independientes.

El flujo aplica RF-033, RF-036, RF-086, RF-090 a RF-095 y RF-142. El acceso a un borrador oficial de huerto usa la asignación vigente. Para la evaluación se identifican como ficticias las cuentas institucionales y las decisiones de demostración.

#### 1.4. Calidad que soporta el esquema

El esquema es el último control de varias subcaracterísticas de ISO/IEC 25010:2023. La prioridad de cada característica viene de la [línea base, sección 1.4.1](#141-prioridad-de-las-características-escala-de-1-a-5).

| Característica (prioridad) | Subcaracterística | Mecanismo en el esquema | RC |
| --- | --- | --- | --- |
| Seguridad (4) | Integridad | FK compuestas entre expediente, decisión y publicación. UQ de `clave_operacion` y del número de revisión. `CHECK` de estados. Disparador de solo inserción en `actividad_version`. | RC-I2-14 |
| Seguridad (4) | Confidencialidad | Fotos, clips y expedientes fuera de las proyecciones públicas. La galería solo lee fotos autorizadas de huertos publicados. | RC-I2-13 |
| Seguridad (4) | Responsabilidad y rendición de cuentas | `decision_msp`, `decision_hito`, `decision_foro`, `confirmacion_respaldo` y `movimiento_bodega` guardan actor, asignación e instante. | RC-I2-16 |
| Seguridad (4) | Autenticidad | La tabla `asignacion` guarda el permiso, el ámbito, la vigencia y la revocación que se consultan en cada operación. | RC-I2-15 |
| Mantenibilidad (5) | Facilidad de modificar | `mision_campana` guarda puntos y versión de regla por campaña. `evaluacion_lunar` conserva la versión de la regla aplicada. | RC-I2-19 |
| Mantenibilidad (5) | Modularidad | Cada tabla pertenece a un único módulo dueño de sus escrituras (sección 5). | RC-I2-17 |
| Fiabilidad (4) | Capacidad de recuperación | Historial preservado con borrado restringido, y binarios en la base, incluidos en la misma copia. | RC-I2-12 |
| Adecuación funcional (5) | Correctitud funcional | Existencias como suma de movimientos por unidad, y una sola recompensa por huerto, misión y campaña (UQ). | RC-I2-02 |
| Protección (3) | Restricción operativa | `ficha_catalogo_version` versionada y atribuida a `fuente`. El líder no puede escribir contenido medicinal. | RC-I2-24 |

### 2. Diagramas entidad–relación y cardinalidades

Los diagramas se dividen por módulos para hacer legibles las relaciones. Una entidad que reaparece mantiene la misma identidad. En cada relación, la cantidad escrita junto a una entidad indica cuántas filas de esa entidad pueden corresponder a una fila del extremo opuesto. `1` significa exactamente uno, `0..1` opcional, `0..N` ninguno o muchos y `1..N` uno o varios. Las tablas de cardinalidad registran además las condiciones de vigencia y las excepciones de migración.

#### Conexiones entre los grupos de tablas

Los seis grupos de esta sección son una sola base de datos. Se conectan por **56 claves foráneas** que salen de un grupo y apuntan a una tabla de otro. Casi todas apuntan al grupo 2.1, porque `usuario`, `comunidad`, `huerto`, `integrante` y `asignacion` son la base de todo el modelo. La otra tabla compartida es `foto` (grupo 2.3): la usan la planta, el expediente del huerto y las referencias de evidencia del juego. Por eso `HUERTO` y `USUARIO` reaparecen en varios diagramas sin sus columnas: sus columnas se muestran solo en el diagrama de su grupo.

<a name="detalle-piii-fig1"></a>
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

| ¿Se conectan? | 2.1 | 2.2 | 2.3 | 2.4 | 2.5 | 2.6 |
| --- | :---: | :---: | :---: | :---: | :---: | :---: |
| [2.1 · Acceso y publicación del huerto](#21-comunidad-autoridad-y-expediente-del-huerto) | — | Sí | Sí | Sí | Sí | Sí |
| [2.2 · Configuración, catálogo y aprendizaje](#22-configuración-catálogo-y-aprendizaje) | Sí | — | Sí | Sí | Sí | No |
| [2.3 · Ciclo, evidencias y agenda](#23-ciclo-checklist-evidencias-y-agenda) | Sí | Sí | — | Sí | Sí | No |
| [2.4 · Bodega y lotes](#24-bodega-y-origen-de-lotes) | Sí | Sí | Sí | — | No | No |
| [2.5 · Juego, puntos y expedientes de hito](#25-juego-puntos-y-expediente-de-hito) | Sí | Sí | Sí | No | — | No |
| [2.6 · Foro](#26-foro-participación-y-versiones-visibles) | Sí | No | No | No | No | — |

La tabla siguiente detalla cada conexión. Dentro de cada diagrama, cada entidad lista sus columnas con el tipo PostgreSQL y su clave (`PK`, `FK`, `UK`). La nulidad, los CHECK y el propósito de cada columna están en la [sección 3](#3-inventario-y-diccionario-físico).

| Desde (tabla hija) | Hacia (tabla referida) | FK | Columnas |
| --- | --- | ---: | --- |
| 2.1 · Acceso y publicación del huerto | 2.3 · Ciclo, evidencias y agenda | 1 | `expediente_huerto_foto.foto_id` → `foto` |
| 2.2 · Configuración, catálogo y aprendizaje | 2.1 · Acceso y publicación del huerto | 6 | `cultivo.huerto_id` → `huerto`, `ficha_catalogo_version.creada_por` → `usuario`, `leccion_version.creada_por` → `usuario`, `planta.huerto_id` → `huerto`, `zona.huerto_id` → `huerto`, `zona_revision_huerto.revision_huerto_id` → `revision_huerto` |
| 2.2 · Configuración, catálogo y aprendizaje | 2.3 · Ciclo, evidencias y agenda | 1 | `planta.foto_id` → `foto` |
| 2.3 · Ciclo, evidencias y agenda | 2.1 · Acceso y publicación del huerto | 13 | `actividad.autor_id` → `usuario`, `actividad.huerto_id` → `huerto`, `actividad_detalle_version.huerto_id` → `huerto`, `actividad_version.autor_id` → `usuario`, `atribucion_actividad.atribuida_por` → `usuario`, `atribucion_actividad.integrante_id` → `integrante`, `clip.subido_por` → `usuario`, `foto_publicacion.autorizada_por` → `usuario`, `labor_planificada.creada_por` → `usuario`, `labor_planificada.huerto_id` → `huerto`, `nota_actividad.autor_id` → `usuario`, `resultado_item.actor_id` → `usuario`, `revision_checklist.revisada_por` → `usuario` |
| 2.3 · Ciclo, evidencias y agenda | 2.2 · Configuración, catálogo y aprendizaje | 4 | `actividad.cultivo_id` → `cultivo`, `actividad_detalle_version.cultivo_id` → `cultivo`, `actividad_detalle_version.zona_id` → `zona`, `regla_lunar_version.fuente_id` → `fuente` |
| 2.4 · Bodega y lotes | 2.1 · Acceso y publicación del huerto | 3 | `espacio_bodega.huerto_id` → `huerto`, `movimiento_bodega.autor_id` → `usuario`, `recurso_bodega.huerto_id` → `huerto` |
| 2.4 · Bodega y lotes | 2.2 · Configuración, catálogo y aprendizaje | 1 | `lote.ficha_version_id` → `ficha_catalogo_version` |
| 2.4 · Bodega y lotes | 2.3 · Ciclo, evidencias y agenda | 2 | `lote.cosecha_version_id` → `actividad_detalle_version`, `lote.empaquetado_version_id` → `actividad_detalle_version` |
| 2.5 · Juego, puntos y expedientes de hito | 2.1 · Acceso y publicación del huerto | 13 | `ajuste_puntaje.actor_id` → `usuario`, `ajuste_puntaje.usuario_id` → `usuario`, `confirmacion_respaldo.confirmada_por` → `usuario`, `contribucion.integrante_id` → `integrante`, `decision_contribucion.actor_id` → `usuario`, `decision_hito.actor_id` → `usuario`, `decision_hito.asignacion_id` → `asignacion`, `expediente_hito.enviado_por` → `usuario`, `hito_huerto.huerto_id` → `huerto`, `progreso_mision.huerto_id` → `huerto`, `progreso_mision.usuario_id` → `usuario`, `respaldo.creado_por` → `usuario`, `talento_reconocimiento.usuario_id` → `usuario` |
| 2.5 · Juego, puntos y expedientes de hito | 2.2 · Configuración, catálogo y aprendizaje | 1 | `mision_campana.leccion_version_id` → `leccion_version` |
| 2.5 · Juego, puntos y expedientes de hito | 2.3 · Ciclo, evidencias y agenda | 5 | `referencia_evidencia.actividad_version_id` → `actividad_version`, `referencia_evidencia.clip_id` → `clip`, `referencia_evidencia.foto_id` → `foto`, `referencia_evidencia.resultado_item_id` → `resultado_item`, `respaldo_version.hecho_completitud_id` → `actividad_version` |
| 2.6 · Foro | 2.1 · Acceso y publicación del huerto | 6 | `aporte.autor_id` → `usuario`, `aporte.comunidad_id` → `comunidad`, `aporte_version.documento_reglas_id` → `documento_version`, `aporte_version.enviada_por` → `usuario`, `decision_foro.actor_id` → `usuario`, `decision_foro.asignacion_id` → `asignacion` |

#### 2.1. Comunidad, autoridad y expediente del huerto

<a name="detalle-piii-fig2"></a>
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

**Figura 2.** Identidad, autorización, revisión y publicación.

| Relación | Cardinalidad en ambos sentidos | Control específico |
| --- | --- | --- |
| Comunidad e integrante | Una comunidad tiene `0..N` integrantes. Cada integrante pertenece a `1` comunidad. | Una cuenta puede vincularse a `0..N` integrantes históricos. Cada integrante admite `0..1` cuenta y cada cuenta tiene como máximo una pertenencia vigente por comunidad. |
| Solicitud y cuenta/comunidad | Una cuenta y una comunidad pueden intervenir en `0..N` solicitudes. Cada solicitud refiere a `1` solicitante y `1` comunidad. | Unicidad de una solicitud pendiente por par. Confirmar la solicitud y activar la pertenencia se resuelve en una transacción. |
| Cuenta, aceptación y documento | Una cuenta y una versión de documento tienen `0..N` aceptaciones. Una aceptación identifica exactamente ambas referencias. | El alta normal confirma tres constancias de tipos distintos. El historial admite nuevas versiones. |
| Cuenta y asignación | Una cuenta tiene `0..N` asignaciones. Cada asignación identifica `1` cuenta y `1` ámbito aplicable. | La autorización del líder tiene período y referencia. El servidor resuelve vigencia y alcance en la siguiente operación protegida. |
| Comunidad y huerto | Una comunidad tiene `0..N` huertos. Cada huerto pertenece a `1` comunidad. | Se conserva el vínculo de V1. La asignación para operar sobre el huerto se evalúa aparte. |
| Huerto y revisión | Un huerto tiene `1..N` revisiones después del alta. Una revisión pertenece a `1` huerto. | La última versión registrada bajo el bloqueo del huerto representa la revisión vigente. |
| Revisión y expediente | Una revisión tiene `0..N` expedientes. Un expediente contiene `1` revisión. | Un reenvío idéntico (misma clave de operación) recupera el expediente ya creado. Solo puede haber un expediente sin decisión por huerto. Si la observación afectó datos de la ficha, la subsanación usa una revisión nueva. Si solo afectó los respaldos, puede reenviar la misma revisión en un expediente nuevo. |
| Expediente y subsanación | Un expediente tiene `0..1` expediente observado al que subsana y es subsanado por `0..1` expediente posterior. | El expediente referido debe ser del mismo huerto y tener una decisión OBSERVADA. Así la observación anterior queda consultable (RF-135). |
| Expediente y decisiones | Un expediente tiene de `0` a `2` decisiones: la primera (validar u observar) y, si fue validación, una posible revocación. Una decisión refiere a `1` expediente. | La decisión inicial y su eventual revocación tienen identidad propia. Las actuaciones referencian la misma solicitud. |
| Revisión, validación y publicación | Una revisión tiene `0..N` confirmaciones históricas de publicación. Una confirmación identifica `1` revisión y `1` validación. | Solo una publicación abierta por huerto. FK compuestas garantizan que la validación pertenece a un expediente de la misma revisión publicada. El servicio exige además que la revisión y la validación sigan vigentes. |

#### 2.2. Configuración, catálogo y aprendizaje

<a name="detalle-piii-fig3"></a>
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

| Relación | Cardinalidad en ambos sentidos | Control específico |
| --- | --- | --- |
| Zona y captura de revisión | Una revisión guarda `0..N` capturas de zona. Una zona puede aparecer en `0..N` revisiones. Cada captura refiere una zona y una revisión del mismo huerto. | PK compuesta por revisión y zona. Las capturas guardan los valores de la configuración sometida. |
| Planta y zona de un cultivo | Una planta y una zona tienen `0..N` cultivos. Cada cultivo tiene `1` planta y `1` zona cultivable. | FK compuestas de V1 conservadas. El servicio verifica el tipo de zona. |
| Ficha y versión institucional | Una ficha disponible tiene `1..N` versiones. Cada versión identifica `1` ficha y `1` fuente de referencia principal. | La ficha original conserva el código. Las versiones históricas siguen recuperables tras desactivar su selección. |
| Versión institucional y planta | Una versión se usa en `0..N` plantas. Una planta nueva tiene `1` versión. Una planta anterior sin correspondencia admite `0..1`. | Se conservan plantas históricas sin conciliación en su ámbito privado. |
| Lección y versión | Una lección publicada tiene `1..N` versiones. Cada versión pertenece a `1` lección. | La misión referencia una versión identificable. |
| Versión de lección y fuente | Una versión publicada cita `1..N` fuentes y una fuente se puede citar desde `0..N` versiones. | La tabla de vinculación señala el pasaje o apartado pertinente. |

#### 2.3. Ciclo, checklist, evidencias y agenda

<a name="detalle-piii-fig4"></a>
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

**Figura 4.** Hechos y versiones, evidencias, controles y planificación.

| Relación | Cardinalidad en ambos sentidos | Control específico |
| --- | --- | --- |
| Actividad y versiones | Un hecho confirmado conserva `1..N` versiones. Una versión pertenece a `1` actividad. | UQ por actividad y número. La corrección lleva revisión esperada y motivo. |
| Versión y detalle de alcance | Una versión tiene `0..1` fila complementaria en el esquema durante la expansión. Cada fila complementaria identifica `1` versión. | Tras la migración, todo hecho utilizado en V2 tiene su detalle. Las nuevas confirmaciones lo guardan en la misma transacción. |
| Versión y foto | Cada versión confirmada requiere `1` foto. Una foto puede respaldar `0..N` versiones. | Si una corrección conserva la misma imagen, se conserva su referencia. |
| Versión y clip | Una versión permite `0..1` clip. Cada clip pertenece a `1` versión. | UQ sobre la versión. El archivo rechazado conserva la foto y la revisión que ya estaban guardadas. |
| Versión y permiso público de foto | Una versión puede tener `0..N` registros de habilitación de su foto, con máximo uno abierto. | El archivo corresponde a la foto de esa versión y la galería exige la publicación vigente del huerto. |
| Versión y versión antecedente | Una versión puede tener `0..N` vínculos de etapa y puede ser referenciada por `0..N` versiones. | Cada vínculo identifica una versión de origen y otra antecedente en el mismo huerto. |
| Lista y revisión del checklist | Una lista contiene `1..N` ítems. Una versión del hecho puede recibir `0..N` revisiones del checklist, cada una con `1` lista. | Una revisión confirmada conserva un resultado por ítem aplicable de su lista. |
| Versión y evaluación lunar | Una versión tiene `0..1` evaluación almacenada. Cada evaluación pertenece a `1` versión. | Un hecho nuevo confirmado registra su condición, incluida `NO_APLICA`. Los hechos migrados se completan según su procedencia y referencia temporal. |
| Huerto y labor planificada | Un huerto tiene `0..N` planes. Cada plan pertenece a `1` huerto. | La fecha de aviso se obtiene de la fecha prevista y la zona guardadas en el plan. |

#### 2.4. Bodega y origen de lotes

<a name="detalle-piii-fig5"></a>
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

**Figura 5.** Espacios y recursos de bodega, origen del lote y movimientos.

| Relación | Cardinalidad en ambos sentidos | Control específico |
| --- | --- | --- |
| Huerto, espacio y recurso | Un huerto tiene `0..N` espacios y recursos. Cada espacio y recurso pertenece a `1` huerto. | Un recurso tiene `0..1` espacio actual. Un espacio contiene `0..N` recursos admitidos. |
| Recurso y lote | Un recurso representa `0..1` lote. Cada lote tiene `1` recurso de inventario. | La misma unidad del recurso se usa para sus movimientos. |
| Versiones de origen y lote | Cada lote refiere a `1` revisión de cosecha y `1` revisión de empaquetado. Una revisión de origen se puede referenciar en varios lotes según su función. | El servicio verifica huerto, relación de etapa y procedencia. |
| Versión de ficha y lote | Una versión de ficha respalda `0..N` lotes. Cada lote conserva `1` versión de ficha. | La etiqueta consulta los datos autorizados de esa versión y la información propia del lote. |
| Recurso y movimiento | Un recurso registra `0..N` movimientos. Cada movimiento afecta a `1` recurso. | UQ por intención. Cantidad positiva y unidad compatible. |

#### 2.5. Juego, puntos y expediente de hito

<a name="detalle-piii-fig6"></a>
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

**Figura 6.** Campañas, respaldos, expedientes de hito y alcance de decisiones institucionales.

| Relación | Cardinalidad en ambos sentidos | Control específico |
| --- | --- | --- |
| Campaña, misión e hito | Una campaña definida tiene `1..N` misiones. Un huerto y una misión pueden tener `0..N` hitos. Cada hito refiere a una de cada uno. | UQ de huerto y misión de campaña. El identificador de misión fija la campaña. |
| Hito, respaldo y versión | Un hito tiene `0..N` respaldos alternativos. Cada respaldo conserva `1..N` versiones. | Una versión pertenece a un respaldo. El cambio de datos determinantes crea otra versión. |
| Evidencias y confirmación | Una versión completa tiene `1..N` referencias de evidencia y admite `0..1` confirmación del líder. | Revisión, archivo y control se consultan por su identidad exacta. Una nota independiente queda fuera de ese conjunto. |
| Expediente y respaldo evaluado | Un hito tiene `0..N` expedientes. Cada expediente sometido identifica `1..N` versiones de respaldo del mismo hito. | Una versión se puede presentar en `0..N` expedientes. La UQ por expediente y versión evita repetirla dentro de la misma solicitud. |
| Expediente y decisión | Un expediente conserva `0..N` actos institucionales históricos. Cada decisión apunta a un expediente y a `1..N` respaldos evaluados de ese expediente. | Un solo acto inicial por revisión sometida. Las observaciones posteriores y revocaciones identifican la decisión previa sobre la que actúan. |
| Progreso y contribución | Una persona tiene `0..N` progresos por misión y huerto. Un progreso tiene `0..N` contribuciones. | La acreditación personal se agrupa por persona y misión de campaña para contar una vez, incluso con más de una contribución. |

#### 2.6. Foro, participación y versiones visibles

<a name="detalle-piii-fig7"></a>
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

Un tema admite `0..N` respuestas. Una respuesta refiere a `1` tema. El tema carece de padre. Cada aporte tiene `1..N` versiones. Una versión puede recibir `0..N` actos registrados en su historial. La comunidad de un aporte se refiere a su autoría. El permiso de revisión se determina sobre esa comunidad, incluso cuando el tema tiene participantes de varias comunidades.

### 3. Inventario y diccionario físico

El inventario distingue las **10 tablas que ya existen en V1** de las **tablas nuevas**. La tabla de historial de Flyway es técnica. Los nombres de los diagramas se emplean en minúsculas con guion bajo en PostgreSQL.

#### 3.1. Tablas existentes y cambios

| Tabla V1 | Clave y relación que se conservan | Extensión prevista y razón |
| --- | --- | --- |
| `usuario` | PK `id`, UQ `usuario`, credencial y estado activo. | Se amplía el registro mediante constancias y asignaciones, con la misma identidad del usuario de V1. |
| `comunidad` | PK `id`, nombre y contacto de responsable. | Incorporar descripción editable y relaciones de integrantes. El contacto sigue reservado. |
| `huerto` | PK `id`, FK a comunidad e identidad histórica de líder. | Los datos sujetos a validación se capturan en `revision_huerto`. La autorización se consulta en `asignacion` y la publicación efectiva se obtiene desde la revisión y confirmación vigentes. |
| `zona` | PK `id`, UQ `(huerto_id,codigo)` y UQ `(id,huerto_id)`. | Incorporar `activa BOOLEAN NOT NULL DEFAULT TRUE`. Guardar en `zona_revision_huerto` la geometría sometida y proteger las referencias históricas. |
| `foto` | PK `id`, `BYTEA`, tipo, tamaño, huella e instante. | Mantener el contrato de archivo y vincular las autorizaciones públicas con la versión concreta de actividad. |
| `planta` | PK `id`, FK a huerto y foto, código de catálogo y UQ `(id,huerto_id)`. | Incorporar `ficha_version_id BIGINT` y FK compuesta `(ficha_version_id,catalogo_codigo)` hacia `ficha_catalogo_version(id,catalogo_codigo)`. Para selecciones nuevas se exigen ambos valores. Se admite ausencia para origen sin correspondencia demostrable. |
| `cultivo` | PK `id` y FK compuestas de planta y zona dentro del mismo huerto. | Incorporar UQ `(id,huerto_id)` para referencias de etapa con alcance comprobable. Los cuatro estados informados se conservan. |
| `actividad` | PK `id`, intención de envío UUID única, autor, instante y huella de V3. | Incorporar `huerto_id BIGINT` y ampliar el conjunto de etapas. La referencia histórica a cultivo queda como compatibilidad. Los datos de la versión se resuelven en el complemento. |
| `actividad_version` | PK `id`, FK a actividad y foto, UQ `(actividad_id,numero)`, clave y huella de corrección, y disparador de solo inserción. | Conservar filas y disparador. Admitir técnica nula en filas nuevas de etapas donde no aplica y mantener su validación de dominio para siembra. La regla de motivo de corrección continúa vigente. |
| `catalogo_planta_msp` | PK natural `codigo` y datos institucionales cargados por V4. | Conservar el código y el estado de selección como raíz. Los nuevos contenidos se registran en `ficha_catalogo_version`. Las columnas de V1 se conservan como origen para la migración. |

#### 3.2. Especificaciones de tablas nuevas

El modelo propone **53 tablas nuevas** con 374 campos especificados en el diccionario. Las tablas de unión representan relaciones o versiones comprobables. Los saldos, rankings, tableros y avisos internos se obtienen de esas relaciones.

#### 3.2.1. Identidad, comunidad y autoridad

##### `integrante`

Mantiene la identidad de una participación comunitaria aunque todavía no se haya asociado una cuenta.

**Reglas.** Cada integrante forma parte de una comunidad. Una cuenta puede vincularse en distintos momentos y comunidades. Una pertenencia terminada conserva su identidad para las atribuciones anteriores.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identificador de integrante. |
| `comunidad_id` | `BIGINT` | No | FK `comunidad(id)` | Comunidad a la que pertenece. |
| `usuario_id` | `BIGINT` | Sí | FK `usuario(id)` | Cuenta vinculada cuando existe. |
| `nombre` | `VARCHAR(150)` | No | CHECK no vacío | Nombre de la persona en el ámbito comunitario. |
| `relacion` | `VARCHAR(80)` | No | CHECK no vacío | Relación declarada con la comunidad. |
| `fecha_nacimiento` | `DATE` | Sí | Dato privado | Fecha según la política aplicable. |
| `genero` | `VARCHAR(60)` | Sí | Dato privado | Dato declarado sujeto a política. |
| `inicio_vigencia` | `TIMESTAMPTZ` | No | Índice por comunidad | Inicio efectivo de la pertenencia. |
| `fin_vigencia` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Fin de la pertenencia. |

##### `solicitud_vinculo`

Registra la petición de una cuenta para incorporarse a una comunidad.

**Reglas.** Estados PENDIENTE, CONFIRMADA y RECHAZADA. UQ parcial de cuenta y comunidad para solicitud pendiente. Al confirmar, la pertenencia resultante debe referir a la misma cuenta y comunidad.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identificador de solicitud. |
| `usuario_id` | `BIGINT` | No | FK `usuario(id)` | Solicitante. |
| `comunidad_id` | `BIGINT` | No | FK `comunidad(id)` | Destino de la petición. |
| `solicitada_en` | `TIMESTAMPTZ` | No | Índice por comunidad y estado | Momento del envío. |
| `estado` | `VARCHAR(20)` | No | CHECK estado | Etapa vigente de la solicitud. |
| `decidida_por` | `BIGINT` | Sí | FK `usuario(id)` | Líder facultado que decide. |
| `decidida_en` | `TIMESTAMPTZ` | Sí | Coherencia con estado | Instante de decisión. |
| `motivo` | `TEXT` | Sí | Obligatorio cuando aplica | Explicación autorizada de la decisión. |
| `integrante_id` | `BIGINT` | Sí | FK `integrante(id)` | Pertenencia que resulta de confirmar. |

##### `documento_version`

Conserva el texto presentado al usuario para cada aceptación.

**Reglas.** Tipos TERMINOS, DATOS_PERSONALES y REGLAS_FORO. UQ de tipo y versión. El servicio garantiza una versión vigente por tipo e inserta un nuevo texto cuando cambia el documento.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identificador de la versión. |
| `tipo` | `VARCHAR(30)` | No | Parte de UQ | Clase de documento. |
| `version` | `VARCHAR(60)` | No | Parte de UQ | Identidad declarada del texto. |
| `contenido` | `TEXT` | No | CHECK no vacío | Texto visible antes de aceptar. |
| `vigente_desde` | `TIMESTAMPTZ` | No | Índice por tipo y vigencia | Inicio de vigencia. |
| `vigente_hasta` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Fin de vigencia. |

##### `aceptacion`

Registra la aceptación expresa de una cuenta para una versión de documento.

**Reglas.** UQ de cuenta y versión de documento. El registro normal inserta las tres aceptaciones vigentes en la transacción de alta. La renovación no reemplaza constancias anteriores.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identificador de constancia. |
| `usuario_id` | `BIGINT` | No | FK `usuario(id)` | Cuenta que acepta. |
| `documento_version_id` | `BIGINT` | No | FK `documento_version(id)` | Texto y versión aceptados. |
| `aceptada_en` | `TIMESTAMPTZ` | No | Índice por usuario | Instante de aceptación. |

##### `asignacion`

Representa un permiso concedido a una cuenta para un ámbito y vigencia.

**Reglas.** Exactamente un ámbito entre huerto, comunidad y código territorial. El servicio valida la combinación con el permiso. Para liderazgo se registra la autorización emitida a la persona elegida por la comunidad. El cierre y revocación conservan autoría y referencia.

**Combinaciones de permiso y ámbito.**

| `permiso` | Ámbito admitido | Facultad |
| --- | --- | --- |
| `ALTA_COMUNIDAD` | Territorial | Registrar una comunidad y su primer huerto (HU-023, RF-013). Al confirmar el alta, el servicio registra en la misma transacción una asignación `LIDERAZGO` sobre la comunidad creada, con la misma referencia de autorización y el mismo autor. |
| `LIDERAZGO` | Comunidad o huerto | Gestionar el huerto, su ficha y sus envíos a revisión. En ámbito de comunidad cubre todos sus huertos, incluidos los registrados después. En ámbito de huerto se limita a ese huerto. |
| `REVISION_MSP` | Territorial | Consultar expedientes y decidir sobre huertos e hitos de su territorio. También autorizar y revocar líderes. |
| `CATALOGO_MSP` | Territorial | Gestionar fichas institucionales (RV2-06). |
| `MODERACION` | Territorial o comunidad | Retirar aportes publicados (RV2-20.4). |

La pertenencia del huerto al ámbito territorial se determina con `provincia` y `parroquia` de la revisión presentada. Si más adelante se adopta un criterio geográfico más preciso, solo cambia esta comprobación.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de la asignación. |
| `usuario_id` | `BIGINT` | No | FK `usuario(id)` | Persona habilitada. |
| `permiso` | `VARCHAR(40)` | No | Dominio de permisos | Operación o grupo de facultades. |
| `huerto_id` | `BIGINT` | Sí | FK `huerto(id)` | Ámbito para liderazgo y gestión del huerto. |
| `comunidad_id` | `BIGINT` | Sí | FK `comunidad(id)` | Ámbito para facultades comunitarias. |
| `ambito_territorial` | `VARCHAR(120)` | Sí | Código de ámbito validado | Ámbito institucional o de moderación conforme a su política. |
| `referencia` | `VARCHAR(250)` | No | CHECK no vacío | Referencia de autorización o concesión. |
| `registrada_por` | `BIGINT` | No | FK `usuario(id)` | Persona facultada que registra. |
| `desde` | `TIMESTAMPTZ` | No | Índice por cuenta, permiso y ámbito | Inicio de vigencia. |
| `hasta` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Fin programado si existe. |
| `revocada_en` | `TIMESTAMPTZ` | Sí | Coherente con autor y motivo | Momento en que se registra la revocación. |
| `revocada_por` | `BIGINT` | Sí | FK `usuario(id)` | Persona facultada que revoca. |
| `motivo_revocacion` | `TEXT` | Sí | Obligatorio al revocar | Motivo que conserva el historial. |

#### 3.2.2. Huerto, configuración, expediente y publicación

##### `revision_huerto`

Captura la versión de ficha que gestiona el líder y puede presentar al MSP.

**Reglas.** UQ de huerto y número. UQ auxiliar de ID y huerto para FK de ámbito. Los valores de ficha y configuración se conservan como instantánea. Se permite que un borrador tenga campos todavía incompletos y se aplican los controles de publicación al confirmar la operación.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de la revisión. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` · parte de UQ | Huerto titular. |
| `numero` | `INTEGER` | No | UQ con huerto · mayor que cero | Secuencia de revisiones. |
| `nombre` | `VARCHAR(150)` | Sí | Obligatorio y no vacío al registrar en V2, presentar y publicar | Nombre de la ficha. El nulo permite capturar un registro de origen de V1 que carezca de nombre. |
| `descripcion` | `TEXT` | Sí | Dato de ficha | Descripción de la versión. |
| `provincia` | `VARCHAR(60)` | Sí | Obligatoria al presentar según política | Referencia territorial. |
| `parroquia` | `VARCHAR(120)` | Sí | Obligatoria al presentar según política | Referencia territorial específica. |
| `direccion` | `VARCHAR(250)` | Sí | Visibilidad según política | Dirección registrada. |
| `latitud` | `NUMERIC(9,6)` | Sí | CHECK entre -90 y 90 | Coordenada requerida para publicar. |
| `longitud` | `NUMERIC(9,6)` | Sí | CHECK entre -180 y 180 | Coordenada requerida para publicar. |
| `zona_horaria` | `VARCHAR(40)` | No | Dominio de zonas del huerto | Referencia continental o Galápagos. |
| `superficie_m2` | `NUMERIC(10,2)` | Sí | CHECK mayor o igual a cero | Superficie declarada. |
| `tipo_huerto` | `VARCHAR(40)` | Sí | Dominio V2 | Tipo de huerto para la configuración. |
| `tipo_cerca` | `VARCHAR(80)` | Sí | Dominio V2 | Tipo de cerca registrada. |
| `croquis` | `JSONB` | Sí | Forma validada por el servicio | Croquis y parámetros de configuración. |
| `caracteristicas` | `JSONB` | Sí | Forma validada por el servicio | Suelo, agua, técnica de riego y abono de la revisión. |
| `creada_por` | `BIGINT` | Sí | FK `usuario(id)` · nulo solo en captura V1 | Autor de la versión cuando consta. |
| `creada_en` | `TIMESTAMPTZ` | No | Índice por huerto y número | Instante de creación. |
| `origen` | `VARCHAR(20)` | No | CHECK V1_MIGRADA o V2 | Distingue la captura de origen de una nueva revisión. |

##### `zona_revision_huerto`

Conserva la geometría y los datos de zona capturados en una revisión del huerto.

**Reglas.** PK compuesta de revisión y zona. Las FK compuestas aseguran que la revisión y la zona correspondan al mismo huerto. Una retirada posterior de zona conserva las capturas anteriores.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `revision_huerto_id` | `BIGINT` | No | PK · FK `revision_huerto(id,huerto_id)` | Revisión de la configuración. |
| `zona_id` | `BIGINT` | No | PK · FK `zona(id,huerto_id)` | Zona del esquema estable. |
| `huerto_id` | `BIGINT` | No | Componente de las FK de ámbito | Huerto común. |
| `codigo` | `VARCHAR(20)` | No | UQ dentro de la revisión | Código capturado para la escena. |
| `nombre` | `VARCHAR(120)` | Sí | Dato capturado | Nombre en la revisión. |
| `tipo` | `VARCHAR(20)` | No | CHECK dominio de zona | Cultivo, camino, cerca o bodega. |
| `geometria` | `JSONB` | No | Forma validada por el servicio | Posición y dimensiones de la revisión. |

##### `expediente_huerto`

Registra el envío digital de la revisión con sus datos y respaldos.

**Reglas.** UQ de revisión y número de envío. UQ auxiliar `(id,revision_huerto_id)` para la FK compuesta de la publicación. Una subsanación que modifica datos de la ficha usa otra revisión y otro expediente. Si la observación solo afecta los respaldos, se admite un expediente nuevo sobre la misma revisión. Todo expediente de subsanación referencia al expediente observado. Los respaldos se fijan al presentar la solicitud y se consultan a distancia dentro de la aplicación. Al enviar, el servicio bloquea el huerto y comprueba que no exista otro expediente sin decisión sobre su revisión vigente. Los expedientes abiertos sobre revisiones superadas siguen sin decisión, y una decisión sobre ellos se rechaza con MSG-34.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del expediente digital. |
| `huerto_id` | `BIGINT` | No | Componente de FK de ámbito | Huerto responsable del envío. |
| `revision_huerto_id` | `BIGINT` | No | Parte de UQ · FK `revision_huerto(id,huerto_id)` | Revisión exacta presentada. |
| `numero_envio` | `INTEGER` | No | Parte de UQ con revisión · mayor que cero | Orden de los envíos de la misma revisión. |
| `subsana_expediente_id` | `BIGINT` | Sí | FK `expediente_huerto(id)` · UQ | Expediente observado que este envío subsana. Nulo en el primer envío. |
| `clave_operacion` | `UUID` | No | UQ | Identidad del envío. Permite recuperarlo ante una respuesta incierta (RV2-09). |
| `enviado_por` | `BIGINT` | No | FK `usuario(id)` | Líder habilitado que presenta. |
| `asignacion_id` | `BIGINT` | No | FK `asignacion(id)` | Asignación de liderazgo vigente con la que presenta. |
| `enviado_en` | `TIMESTAMPTZ` | No | Índice por huerto e instante | Instante de presentación. |

##### `expediente_huerto_foto`

Incluye una foto de respaldo autorizada para la consulta del expediente institucional.

**Reglas.** PK compuesta de expediente y foto. Vincular un respaldo a un expediente habilita su consulta institucional en el ámbito correspondiente. La foto mantiene su política previa de visibilidad pública.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `expediente_huerto_id` | `BIGINT` | No | PK · FK `expediente_huerto(id)` | Expediente que aporta contexto. |
| `foto_id` | `BIGINT` | No | PK · FK `foto(id)` | Foto presentada. |
| `finalidad` | `VARCHAR(80)` | No | CHECK no vacío | Dato revisado que sustenta. |

##### `decision_msp`

Registra validación, observación o revocación relativa a un expediente de huerto.

**Reglas.** La primera decisión acepta VALIDADA u OBSERVADA. Una UQ parcial por expediente con decisión previa nula protege ese primer acto. Una revocación referencia una validación vigente del mismo expediente y el caso de uso solo la registra una vez. El servidor vuelve a comprobar que la revisión sigue vigente al registrar el acto.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con expediente | Identidad del acto. |
| `expediente_huerto_id` | `BIGINT` | No | FK `expediente_huerto(id)` | Expediente consultado. |
| `decision_previa_id` | `BIGINT` | Sí | FK `decision_msp(id,expediente_huerto_id)` | Acto anterior cuando se revoca. |
| `resultado` | `VARCHAR(20)` | No | CHECK resultado | VALIDADA, OBSERVADA o REVOCADA. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Representante facultado. |
| `asignacion_id` | `BIGINT` | No | FK `asignacion(id)` | Ámbito con el que actuó. |
| `motivo` | `TEXT` | Sí | Obligatorio al observar o revocar | Motivo del acto. |
| `decidida_en` | `TIMESTAMPTZ` | No | Índice por expediente e instante | Momento de la decisión. |

##### `publicacion_huerto`

Conserva la confirmación del líder que hace pública una revisión validada.

**Reglas.** UQ parcial de huerto donde retirada_en es nulo. El huerto se expone si la publicación abierta corresponde a la revisión vigente y esta conserva validación favorable. Cambios relevantes y revocaciones cierran la publicación en la misma transacción que los registra. Con las FK compuestas, la validación referenciada pertenece a un expediente de la misma revisión publicada. El servicio comprueba que su resultado sea VALIDADA y que no tenga revocación.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de publicación. |
| `huerto_id` | `BIGINT` | No | Parte de FK y UQ parcial | Huerto que se publica. |
| `revision_huerto_id` | `BIGINT` | No | FK `revision_huerto(id,huerto_id)` | Revisión confirmada. |
| `expediente_huerto_id` | `BIGINT` | No | FK `expediente_huerto(id,revision_huerto_id)` | Expediente de esa revisión que fue validado. |
| `validacion_id` | `BIGINT` | No | FK `decision_msp(id,expediente_huerto_id)` | Acto favorable que habilitó la publicación. |
| `confirmada_por` | `BIGINT` | No | FK `usuario(id)` | Líder que la confirma. |
| `confirmada_en` | `TIMESTAMPTZ` | No | Índice por huerto y vigencia | Instante de publicación. |
| `retirada_en` | `TIMESTAMPTZ` | Sí | Posterior a la confirmación | Cierre de la publicación. |
| `causa_retiro` | `VARCHAR(40)` | Sí | Obligatoria al cerrar | Causa registrada por el caso de uso. |

#### 3.2.3. Procedencia, catálogo y aprendizaje

##### `fuente`

Describe una referencia institucional o bibliográfica consultable desde el producto.

**Reglas.** La cita se presenta donde aporta procedencia. Las referencias institucionales de V4 se migran con su texto original cuando falta una URL o paginación estructurada.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de referencia. |
| `titulo` | `VARCHAR(300)` | No | CHECK no vacío | Título o referencia completa de origen. |
| `institucion` | `VARCHAR(150)` | Sí | Dato de procedencia | Institución responsable. |
| `anio` | `SMALLINT` | Sí | Valor positivo | Año si consta. |
| `localizador` | `VARCHAR(250)` | Sí | Dato de procedencia | Página, anexo o sección. |
| `url` | `TEXT` | Sí | Validada por el servicio | Localización web cuando está disponible. |

##### `ficha_catalogo_version`

Separa la identidad del catálogo del contenido autorizado en cada versión.

**Reglas.** UQ de código y número. UQ auxiliar de ID y código para planta. La escritura institucional se autoriza por permiso de catálogo. La desactivación detiene nuevas selecciones y conserva las referencias anteriores.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con código | Identificador de versión. |
| `catalogo_codigo` | `VARCHAR(40)` | No | FK `catalogo_planta_msp(codigo)` | Raíz de la ficha. |
| `numero` | `INTEGER` | No | UQ con código · mayor que cero | Secuencia de versiones. |
| `version_referencia` | `VARCHAR(60)` | No | Dato de procedencia | Versión institucional identificable. |
| `fuente_id` | `BIGINT` | No | FK `fuente(id)` | Fuente principal autorizada. |
| `nombre_comun` | `VARCHAR(120)` | No | CHECK no vacío | Denominación principal. |
| `nombre_cientifico` | `VARCHAR(150)` | Sí | Dato institucional | Identificación científica si consta. |
| `familia` | `VARCHAR(120)` | Sí | Dato institucional | Familia si consta. |
| `otros_nombres` | `VARCHAR(300)` | Sí | Dato institucional | Nombres alternativos documentados. |
| `altitud` | `VARCHAR(120)` | Sí | Dato institucional | Referencia de altitud. |
| `distribucion` | `VARCHAR(500)` | Sí | Dato institucional | Distribución registrada. |
| `ciclo` | `VARCHAR(10)` | Sí | CHECK ciclo | Corto o largo si consta. |
| `clasificacion` | `VARCHAR(10)` | Sí | CHECK clasificación | Caliente o fría si consta. |
| `descripcion` | `TEXT` | Sí | Dato institucional | Descripción autorizada. |
| `usos` | `TEXT` | Sí | Procedencia obligatoria si se presenta | Contenido de uso autorizado. |
| `advertencias` | `TEXT` | Sí | Procedencia obligatoria si se presenta | Advertencias autorizadas. |
| `dosificacion_etiqueta` | `TEXT` | Sí | Solo desde fuente autorizada | Texto institucional existente cuando se autoriza para la etiqueta. |
| `referencia_contenido` | `TEXT` | Sí | Control de admisión por campo | Localizador del contenido atribuido. |
| `creada_por` | `BIGINT` | Sí | FK `usuario(id)` · nulo en origen V1 | Actor institucional cuando consta. |
| `creada_en` | `TIMESTAMPTZ` | No | Orden por código y número | Instante de persistencia de la versión. |

##### `leccion`

Identifica el contenido educativo a través de sus versiones.

**Reglas.** El código se conserva al actualizar una lección. La disponibilidad pública se controla por su versión vigente y la procedencia exigida.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de lección. |
| `codigo` | `VARCHAR(60)` | No | UQ | Código estable. |
| `disponible` | `BOOLEAN` | No | Valor de publicación | Visibilidad aplicable a la versión vigente. |

##### `leccion_version`

Conserva una edición de la lección usada por aprendizaje y misiones.

**Reglas.** UQ por lección y número. Una edición publicada exige fuentes. La misión de campaña fija la versión que utilizó.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de la versión. |
| `leccion_id` | `BIGINT` | No | FK `leccion(id)` | Lección base. |
| `numero` | `INTEGER` | No | UQ con lección · mayor que cero | Secuencia de versiones. |
| `titulo` | `VARCHAR(160)` | No | CHECK no vacío | Título visible. |
| `contenido` | `TEXT` | No | CHECK no vacío | Texto de la lección. |
| `creada_por` | `BIGINT` | No | FK `usuario(id)` | Autor de registro. |
| `creada_en` | `TIMESTAMPTZ` | No | Índice por lección y número | Fecha e instante de creación. |

##### `leccion_version_fuente`

Relaciona una edición de lección con una o más referencias de procedencia.

**Reglas.** Cada fila identifica una fuente acreditada en una edición. La asociación se conserva para reconstruir la referencia de la lección.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `leccion_version_id` | `BIGINT` | No | PK · FK `leccion_version(id)` | Edición con la cita. |
| `fuente_id` | `BIGINT` | No | PK · FK `fuente(id)` | Fuente citada. |
| `localizador` | `VARCHAR(250)` | Sí | Dato de procedencia | Pasaje pertinente de esa asociación. |

#### 3.2.4. Ciclo agrícola, evaluaciones y agenda

##### `actividad_detalle_version`

Complementa la versión de V1 con los datos y el ámbito exactos de cada revisión.

**Reglas.** La tabla complementaria se guarda con el mismo identificador de versión. UQ auxiliar de versión y huerto. Para V2 el servicio exige el cultivo o la zona según la etapa y verifica el huerto de la actividad base. Durante la migración solo se registran datos comprobables del origen.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `actividad_version_id` | `BIGINT` | No | PK · FK `actividad_version(id)` | Versión que se complementa. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` · parte de UQ | Ámbito del hecho. |
| `cultivo_id` | `BIGINT` | Sí | FK `cultivo(id,huerto_id)` | Cultivo cuando la etapa lo requiere. |
| `zona_id` | `BIGINT` | Sí | FK `zona(id,huerto_id)` | Zona cuando corresponde al hecho. |
| `zona_horaria` | `VARCHAR(40)` | No | Dominio de zonas | Zona identificada para evaluar la fecha local. |
| `lista_version_id` | `BIGINT` | Sí | FK `lista_chequeo_version(id)` | Lista asignada al hecho nuevo. En datos V1 depende de procedencia. |
| `parte_cosechada` | `VARCHAR(25)` | Sí | Dominio de partes | Hojas, flores, frutos, semillas o raíces cuando aplica. |
| `datos_etapa` | `JSONB` | No | Forma validada por etapa | Datos declarados como técnica, cuidado, duración o condiciones. |
| `origen` | `VARCHAR(20)` | No | CHECK V1_MIGRADA o V2 | Distingue alcance recuperado de V1 y registro confirmado en V2. |

##### `vinculo_actividad`

Relaciona versiones exactas de hechos que dan contexto o sustentan una etapa.

**Reglas.** PK de versión origen, antecedente y tipo de vínculo. Las FK compuestas acotan al mismo huerto. El servidor comprueba etapa esperada, sentido, secuencia y ausencia de autorreferencia o ciclos que contradigan el flujo.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `version_origen_id` | `BIGINT` | No | PK · FK `actividad_detalle_version(actividad_version_id,huerto_id)` | Versión que usa el antecedente. |
| `version_antecedente_id` | `BIGINT` | No | PK · FK `actividad_detalle_version(actividad_version_id,huerto_id)` | Revisión exacta del hecho relacionado. |
| `huerto_id` | `BIGINT` | No | Componente de FK de ámbito | Huerto común a los hechos. |
| `tipo` | `VARCHAR(40)` | No | PK · dominio de vínculos | Por ejemplo, preparación usada en siembra o cosecha de origen de secado. |

##### `atribucion_actividad`

Conserva qué integrante participó en una revisión del hecho.

**Reglas.** PK compuesta de versión e integrante. El servicio comprueba pertenencia al ámbito pertinente. Una baja posterior conserva la atribución histórica. La acreditación de juego se registra por su flujo propio.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `actividad_version_id` | `BIGINT` | No | PK · FK `actividad_version(id)` | Revisión a la que se atribuye. |
| `integrante_id` | `BIGINT` | No | PK · FK `integrante(id)` | Participante identificado. |
| `atribuida_por` | `BIGINT` | No | FK `usuario(id)` | Persona que registra. |
| `atribuida_en` | `TIMESTAMPTZ` | No | Instante de registro | Fecha de atribución. |

##### `nota_actividad`

Mantiene un comentario de seguimiento separado de los datos determinantes de la revisión.

**Reglas.** La nota pertenece al hecho y conserva autoría. Un respaldo incluye sus referencias determinantes y deja fuera notas de seguimiento independientes.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de la nota. |
| `actividad_id` | `BIGINT` | No | FK `actividad(id)` | Hecho al que da seguimiento. |
| `contenido` | `TEXT` | No | CHECK no vacío | Nota de seguimiento. |
| `autor_id` | `BIGINT` | No | FK `usuario(id)` | Autoría. |
| `creada_en` | `TIMESTAMPTZ` | No | Índice por hecho e instante | Momento de registro. |

##### `clip`

Guarda un video complementario con metadatos de verificación y referencia exacta a la revisión.

**Reglas.** UQ por versión. Archivo MP4 con H.264, hasta 30 segundos y 5 MiB. El validador inspecciona el contenido. La carga comprueba revisión vigente y autorización. La lectura aplica el permiso al recurso. Sustituir un archivo que forma parte de un respaldo usa una revisión nueva.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del clip. |
| `actividad_version_id` | `BIGINT` | No | UQ · FK `actividad_version(id)` | Versión del hecho. |
| `contenido` | `BYTEA` | No | Consistencia con tamaño | Binario de video. |
| `tipo_mime` | `VARCHAR(40)` | No | CHECK video/mp4 | Formato validado. |
| `codec_video` | `VARCHAR(20)` | No | CHECK H264 | Códec detectado. |
| `tamano_bytes` | `INTEGER` | No | CHECK de 1 a 5242880 | Tamaño del archivo. |
| `duracion_ms` | `INTEGER` | No | CHECK de 1 a 30000 | Duración detectada. |
| `sha256` | `VARCHAR(64)` | No | Longitud y formato | Huella del contenido. |
| `subido_por` | `BIGINT` | No | FK `usuario(id)` | Líder autorizado que carga. |
| `creado_en` | `TIMESTAMPTZ` | No | Control de registro | Instante de persistencia. |

##### `foto_publicacion`

Registra el permiso para incluir la foto de una revisión vigente en la galería pública.

**Reglas.** UQ parcial de versión con retirada_en nulo. El servicio verifica que foto_id sea la foto de la versión indicada. Las versiones anteriores y los huertos privados quedan fuera de la consulta pública.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del permiso público. |
| `actividad_version_id` | `BIGINT` | No | FK `actividad_version(id)` | Revisión autorizada. |
| `foto_id` | `BIGINT` | No | FK `foto(id)` | Foto exacta que puede consultarse. |
| `autorizada_por` | `BIGINT` | No | FK `usuario(id)` | Líder facultado. |
| `autorizada_en` | `TIMESTAMPTZ` | No | Control de vigencia | Momento de la autorización. |
| `retirada_en` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Cierre del permiso si se retira. |

##### `lista_chequeo_version`

Identifica la plantilla por etapa, práctica y versión.

**Reglas.** UQ por etapa, código de práctica y número. Las plantillas usadas se conservan para reproducir los controles. El servicio selecciona la versión aplicable al hecho.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de lista versionada. |
| `etapa` | `VARCHAR(30)` | No | Dominio de etapas | Labor a la que corresponde. |
| `practica_codigo` | `VARCHAR(40)` | No | Parte de UQ | Práctica general o comunitaria identificada. |
| `numero` | `INTEGER` | No | UQ compuesta · mayor que cero | Versión de la plantilla. |
| `vigente_desde` | `TIMESTAMPTZ` | No | Índice por etapa y vigencia | Inicio de aplicación. |
| `vigente_hasta` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Fin de vigencia de la plantilla. |

##### `lista_chequeo_item`

Especifica cada control de una plantilla de checklist.

**Reglas.** UQ por lista e identificador del control. UQ auxiliar de ID y lista. El tipo distingue cálculo automático de revisión humana. La regla se interpreta según la versión asignada.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con lista | Identidad del ítem. |
| `lista_version_id` | `BIGINT` | No | FK `lista_chequeo_version(id)` | Plantilla propietaria. |
| `codigo` | `VARCHAR(40)` | No | UQ con lista | Clave dentro de la lista. |
| `enunciado` | `TEXT` | No | CHECK no vacío | Control que se presenta al líder. |
| `tipo_control` | `VARCHAR(20)` | No | CHECK AUTOMATICO o HUMANO | Modo de evaluación. |
| `orden` | `INTEGER` | No | CHECK mayor que cero | Orden de lectura. |

##### `revision_checklist`

Identifica una revisión de controles sobre una versión concreta del hecho.

**Reglas.** UQ por versión del hecho y número. UQ auxiliar de ID y lista. La lista corresponde a la asignada a la versión del hecho y la confirmación exige un conjunto admisible de resultados.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con lista | Identidad de revisión. |
| `actividad_version_id` | `BIGINT` | No | FK `actividad_version(id)` | Versión sobre la que se revisa. |
| `lista_version_id` | `BIGINT` | No | FK `lista_chequeo_version(id)` | Plantilla empleada. |
| `numero` | `INTEGER` | No | UQ con versión del hecho · mayor que cero | Secuencia de revisiones del checklist. |
| `revisada_por` | `BIGINT` | No | FK `usuario(id)` | Líder autorizado que registra. |
| `revisada_en` | `TIMESTAMPTZ` | No | Índice por versión y número | Instante de revisión. |

##### `resultado_item`

Fija el resultado y motivo de un control en una revisión.

**Reglas.** UQ de revisión e ítem. Las FK compuestas exigen que ambos usen la misma plantilla. NO_CUMPLE y NO_APLICA exigen motivo. Una corrección conserva el historial y genera controles pendientes cuando quedan afectados.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del resultado. |
| `revision_checklist_id` | `BIGINT` | No | FK `revision_checklist(id,lista_version_id)` | Revisión que lo registra. |
| `item_id` | `BIGINT` | No | FK `lista_chequeo_item(id,lista_version_id)` | Control concreto de la plantilla. |
| `lista_version_id` | `BIGINT` | No | Componente de FK | Plantilla común. |
| `resultado` | `VARCHAR(20)` | No | CHECK dominio de resultados | CUMPLE, NO_CUMPLE, PENDIENTE o NO_APLICA. |
| `motivo` | `TEXT` | Sí | CHECK condicionado | Explicación exigida o declarada. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Autor del resultado registrado. |
| `registrado_en` | `TIMESTAMPTZ` | No | Instante de evidencia | Momento del resultado. |

##### `regla_lunar_version`

Identifica la convención y fuente de una evaluación por etapa.

**Reglas.** UQ por código y versión. Se conservan las reglas aplicadas en el historial. Los servicios ejecutan la evaluación y registran su versión y parámetros pertinentes.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identificador de regla. |
| `codigo` | `VARCHAR(40)` | No | Parte de UQ | Regla de la labor. |
| `version` | `INTEGER` | No | Parte de UQ · mayor que cero | Edición de la regla. |
| `etapa` | `VARCHAR(30)` | No | Dominio de etapas | Etapa a la que aplica. |
| `fuente_id` | `BIGINT` | No | FK `fuente(id)` | Referencia de la convención. |
| `criterio` | `TEXT` | No | CHECK no vacío | Condición documentada que aplica el servicio. |
| `vigente_desde` | `TIMESTAMPTZ` | No | Referencia temporal | Inicio de vigencia de la versión. |

##### `evaluacion_lunar`

Preserva el resultado del cálculo para la versión exacta del hecho.

**Reglas.** PK de versión de actividad. Cuando la regla aplica y la fase es indeterminada, el resultado es PENDIENTE. NO_APLICA identifica una etapa sin esa regla. Una corrección usa otra versión de actividad.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `actividad_version_id` | `BIGINT` | No | PK · FK `actividad_version(id)` | Versión evaluada. |
| `regla_lunar_version_id` | `BIGINT` | Sí | FK `regla_lunar_version(id)` | Regla aplicada cuando corresponde. |
| `fase` | `VARCHAR(30)` | Sí | Dominio de fases | Fase disponible para el instante del hecho. |
| `resultado` | `VARCHAR(20)` | No | CHECK dominio | CONFORME, NO_CONFORME, PENDIENTE o NO_APLICA. |
| `codigo_mensaje` | `VARCHAR(20)` | Sí | Catálogo de mensajes | Código que explica el resultado. |
| `evaluada_en` | `TIMESTAMPTZ` | No | Instante de cálculo | Momento de persistencia de la evaluación. |

##### `labor_planificada`

Persiste una labor futura y su fecha efectiva de aviso sin registrarla como hecho realizado.

**Reglas.** Fecha prevista futura al confirmar según la zona guardada. fecha_aviso se calcula como el día anterior en el diseño de V2. La bandeja obtiene planes vigentes del ámbito autorizado. Tras reprogramar usa los valores actuales. Registrar el hecho usa el flujo de actividad con su evidencia.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de planificación. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` | Huerto de la agenda. |
| `labor` | `VARCHAR(150)` | No | CHECK no vacío | Labor que se muestra en la agenda. |
| `fecha_prevista` | `DATE` | No | Índice por huerto y fecha | Día local de la labor. |
| `fecha_aviso` | `DATE` | No | Derivada de la fecha prevista | Día local desde el que corresponde avisar. |
| `zona_horaria` | `VARCHAR(40)` | No | Dominio de zonas | Zona usada al programar. |
| `creada_por` | `BIGINT` | No | FK `usuario(id)` | Líder habilitado. |
| `creada_en` | `TIMESTAMPTZ` | No | Instante de creación | Fecha de registro del plan. |
| `actualizada_en` | `TIMESTAMPTZ` | No | Control de actualización | Momento de la última planificación vigente. |

#### 3.2.5. Bodega, lote y movimientos

##### `espacio_bodega`

Identifica el lugar donde se almacenan recursos o se realizan procesos declarados del huerto.

**Reglas.** UQ de huerto y código. UQ auxiliar de ID y huerto. La finalidad y las categorías se validan antes de asignar un recurso.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con huerto | Identidad del espacio. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` | Huerto responsable. |
| `codigo` | `VARCHAR(40)` | No | UQ con huerto | Código de referencia. |
| `nombre` | `VARCHAR(120)` | No | CHECK no vacío | Nombre usado en bodega. |
| `finalidad` | `VARCHAR(40)` | No | Dominio de finalidades | Bodega, secado o conservación según política. |
| `ubicacion` | `TEXT` | No | CHECK no vacío | Referencia declarada del espacio. |
| `condiciones_declaradas` | `JSONB` | Sí | Forma validada por finalidad | Condiciones observadas o informadas. |

##### `espacio_bodega_categoria`

Define qué categorías puede recibir un espacio.

**Reglas.** PK por espacio y categoría. Se verifica la finalidad en la gestión del espacio antes de admitir un recurso.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `espacio_id` | `BIGINT` | No | PK · FK `espacio_bodega(id)` | Espacio autorizado. |
| `categoria` | `VARCHAR(40)` | No | PK · dominio de recursos | Categoría admitida. |

##### `recurso_bodega`

Representa el recurso inventariable y su unidad única para movimientos.

**Reglas.** UQ auxiliar de ID y unidad, y de ID y huerto. La ubicación puede estar vacía al registrar. Si existe, su FK compuesta exige el mismo huerto. La categoría debe ser admisible para ese espacio. La unidad estable queda protegida por las referencias de movimientos.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de inventario. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` · parte de UQ | Huerto propietario. |
| `espacio_id` | `BIGINT` | Sí | FK `espacio_bodega(id,huerto_id)` | Ubicación actual. |
| `nombre` | `VARCHAR(150)` | No | CHECK no vacío | Nombre del recurso. |
| `categoria` | `VARCHAR(40)` | No | Dominio de categorías | Herramienta, insumo o lote según catálogo de bodega. |
| `unidad` | `VARCHAR(20)` | No | Parte de UQ · dominio | Unidad única del saldo. |
| `registrado_en` | `TIMESTAMPTZ` | No | Índice por huerto y categoría | Fecha de alta en inventario. |

##### `lote`

Conserva el vínculo entre embalaje, cosecha, versión de ficha y unidad de inventario.

**Reglas.** UQ por recurso y por referencia dentro del huerto. El servicio verifica las etapas, el vínculo con la cosecha y la ficha autorizada. La etiqueta se compone desde el lote y la ficha histórica.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de lote. |
| `huerto_id` | `BIGINT` | No | Componente de FK de ámbito | Huerto donde se originó. |
| `recurso_id` | `BIGINT` | No | UQ · FK `recurso_bodega(id,huerto_id)` | Identidad en inventario. |
| `referencia` | `VARCHAR(60)` | No | UQ con huerto | Número o clave visible de lote. |
| `empaquetado_version_id` | `BIGINT` | No | FK `actividad_detalle_version(actividad_version_id,huerto_id)` | Revisión del empaquetado. |
| `cosecha_version_id` | `BIGINT` | No | FK `actividad_detalle_version(actividad_version_id,huerto_id)` | Revisión de la cosecha de origen. |
| `ficha_version_id` | `BIGINT` | No | FK `ficha_catalogo_version(id)` | Versión institucional que respalda etiqueta. |
| `peso_inicial` | `NUMERIC(14,3)` | No | CHECK mayor que cero | Cantidad inicial declarada. |
| `empaquetado_fecha` | `DATE` | No | Fecha local coherente con origen | Fecha que se informa en etiqueta. |
| `caducidad_fecha` | `DATE` | Sí | No anterior a empaquetado si consta | Caducidad informada. |

##### `movimiento_bodega`

Registra una entrada o salida confirmada con identidad reutilizable en un reintento.

**Reglas.** UQ por clave de envío. El recurso se bloquea antes de confirmar saldo y movimiento. La FK compuesta conserva la unidad registrada. Los movimientos confirmados forman el historial y las existencias se derivan de ellos.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del movimiento. |
| `recurso_id` | `BIGINT` | No | FK `recurso_bodega(id,unidad)` | Recurso con su unidad. |
| `tipo` | `VARCHAR(10)` | No | CHECK ENTRADA o SALIDA | Sentido del movimiento. |
| `cantidad` | `NUMERIC(14,3)` | No | CHECK mayor que cero | Unidades que entran o salen. |
| `unidad` | `VARCHAR(20)` | No | Componente de FK de unidad | Unidad del recurso. |
| `clave_envio` | `UUID` | No | UQ | Intención del formulario. |
| `huella_envio` | `VARCHAR(64)` | No | Formato de huella | Permite reconocer el contenido confirmado. |
| `autor_id` | `BIGINT` | No | FK `usuario(id)` | Líder que registra. |
| `confirmado_en` | `TIMESTAMPTZ` | No | Índice por recurso e instante | Instante del movimiento confirmado. |

#### 3.2.6. Campaña, respaldos y progreso

##### `campana`

Identifica el período y la versión de la regla que se usa al acreditar una misión.

**Reglas.** UQ de código y versión de regla. El inicio precede al fin. Los cambios de una campaña ya utilizada se registran mediante una configuración nueva para conservar los resultados históricos.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de campaña. |
| `codigo` | `VARCHAR(60)` | No | Parte de UQ | Código de referencia. |
| `nombre` | `VARCHAR(150)` | No | CHECK no vacío | Nombre visible. |
| `regla_version` | `VARCHAR(60)` | No | Parte de UQ | Edición de regla aplicable. |
| `inicio` | `TIMESTAMPTZ` | No | Extremo incluido | Comienzo del período. |
| `fin` | `TIMESTAMPTZ` | No | Extremo según convención de campaña | Cierre según la regla aprobada. |

##### `mision_campana`

Define las condiciones y recompensa de una misión en un período concreto.

**Reglas.** UQ de campaña y código. Fija la versión de lección y la regla de elegibilidad. Los valores vigentes de una campaña se usan sin reescribir campañas históricas.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de misión de campaña. |
| `campana_id` | `BIGINT` | No | FK `campana(id)` | Período y regla asociada. |
| `codigo` | `VARCHAR(50)` | No | UQ con campaña | Tipo de misión dentro de la campaña. |
| `nombre` | `VARCHAR(150)` | No | CHECK no vacío | Título visible. |
| `leccion_version_id` | `BIGINT` | No | FK `leccion_version(id)` | Lección de referencia. |
| `criterios` | `JSONB` | No | Forma y códigos validados | Configuración versionada de condiciones y retroalimentación. |
| `puntos_huerto` | `INTEGER` | No | CHECK mayor o igual a cero | Valor de la recompensa comunitaria. |
| `puntos_personales` | `INTEGER` | No | CHECK mayor o igual a cero | Valor personal según la regla de campaña. |

##### `hito_huerto`

Identifica el resultado único de un huerto para una misión de campaña.

**Reglas.** UQ de huerto y misión de campaña. Crear varios respaldos nunca crea otro hito para esa combinación. El estado y el puntaje visibles se derivan de vigencia y confirmaciones.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de hito. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` | Huerto acreditado. |
| `mision_campana_id` | `BIGINT` | No | FK `mision_campana(id)` | Misión y campaña aplicables. |
| `creado_en` | `TIMESTAMPTZ` | No | Índice por huerto y misión | Instante de alta del hito. |

##### `respaldo`

Agrupa las versiones de una alternativa de evidencia del mismo hito.

**Reglas.** Un hito admite respaldos alternativos. La diferencia entre alternativas e historial de una misma alternativa se conserva a través de esta identidad.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con hito | Identificador de alternativa. |
| `hito_id` | `BIGINT` | No | FK `hito_huerto(id)` | Hito propietario. |
| `creado_por` | `BIGINT` | No | FK `usuario(id)` | Actor que registra. |
| `creado_en` | `TIMESTAMPTZ` | No | Índice por hito | Instante de registro. |

##### `respaldo_version`

Fija el conjunto determinante de un respaldo en una versión reproducible.

**Reglas.** UQ de alternativa y número. UQ auxiliar de ID y hito. Hito debe coincidir con el del respaldo. La referencia al hecho determinante se usa para la vigencia de campaña. La corrección de datos usados por la regla origina una versión y reevalúa la elegibilidad.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con hito | Identidad de versión de respaldo. |
| `hito_id` | `BIGINT` | No | Componente de control de ámbito | Hito al que corresponde. |
| `respaldo_id` | `BIGINT` | No | FK `respaldo(id,hito_id)` | Alternativa versionada. |
| `numero` | `INTEGER` | No | UQ por respaldo · mayor que cero | Secuencia de la revisión. |
| `hecho_completitud_id` | `BIGINT` | No | FK `actividad_version(id)` | Revisión del hecho que completa el hito. |
| `huella_determinante` | `VARCHAR(64)` | No | Formato de huella | Identificación de versiones y datos usados por la regla. |
| `condicion_calculada` | `VARCHAR(20)` | No | CHECK COMPLETA, PENDIENTE o INCUMPLIDA | Resultado técnico para esa versión. |
| `creada_en` | `TIMESTAMPTZ` | No | Índice por respaldo y número | Momento de incorporación. |

##### `referencia_evidencia`

Registra una referencia precisa a un hecho, sus archivos y controles relevantes en el respaldo.

**Reglas.** UQ por respaldo y posición. La capa de dominio comprueba que el hecho sea del mismo huerto y que cada archivo o resultado corresponda a esa versión. Una referencia histórica conserva la identidad del dato evaluado.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de la referencia. |
| `respaldo_version_id` | `BIGINT` | No | FK `respaldo_version(id)` | Versión que reúne la evidencia. |
| `posicion` | `INTEGER` | No | UQ con versión · mayor que cero | Orden de la referencia. |
| `actividad_version_id` | `BIGINT` | No | FK `actividad_version(id)` | Revisión específica del hecho. |
| `foto_id` | `BIGINT` | Sí | FK `foto(id)` | Foto exacta cuando la regla la utiliza. |
| `clip_id` | `BIGINT` | Sí | FK `clip(id)` | Video cuando forma parte del conjunto revisado. |
| `resultado_item_id` | `BIGINT` | Sí | FK `resultado_item(id)` | Control determinante cuando aplica. |
| `finalidad` | `VARCHAR(80)` | No | CHECK no vacío | Condición de la misión que sustenta. |

##### `confirmacion_respaldo`

Conserva la confirmación comunitaria de una versión completa del respaldo.

**Reglas.** UQ por versión. El líder puede confirmar únicamente cuando los controles exigidos están completos. La confirmación se conserva aunque una corrección posterior cambie su efecto.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de confirmación. |
| `respaldo_version_id` | `BIGINT` | No | UQ · FK `respaldo_version(id)` | Versión exacta confirmada. |
| `confirmada_por` | `BIGINT` | No | FK `usuario(id)` | Líder vigente que confirma. |
| `confirmada_en` | `TIMESTAMPTZ` | No | Instante de confirmación | Inicio del efecto reportado de esa versión. |

##### `expediente_hito`

Identifica la revisión sometida a evaluación institucional para un hito.

**Reglas.** UQ por hito y número. La solicitud incorpora uno o varios respaldos reportados del mismo hito. Se conserva el conjunto sometido aunque aparezca otra revisión posterior.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con hito | Identidad de expediente. |
| `hito_id` | `BIGINT` | No | FK `hito_huerto(id)` | Hito revisado. |
| `numero` | `INTEGER` | No | UQ con hito · mayor que cero | Revisión institucional presentada. |
| `enviado_por` | `BIGINT` | No | FK `usuario(id)` | Líder que presenta. |
| `enviado_en` | `TIMESTAMPTZ` | No | Índice por hito y fecha | Instante de presentación. |

##### `respaldo_evaluado`

Liga el expediente con las versiones exactas de respaldo que contiene.

**Reglas.** UQ de expediente y versión de respaldo. Dos FK compuestas aseguran que expediente y respaldo sean del mismo hito. UQ auxiliar de ID y expediente para los efectos de la decisión.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con expediente | Identidad de la inclusión. |
| `expediente_hito_id` | `BIGINT` | No | FK `expediente_hito(id,hito_id)` | Revisión institucional presentada. |
| `respaldo_version_id` | `BIGINT` | No | FK `respaldo_version(id,hito_id)` | Versión concreta que se evalúa. |
| `hito_id` | `BIGINT` | No | Componente de FK de ámbito | Hito común a las referencias. |

##### `decision_hito`

Registra el acto del MSP para una revisión de expediente y conserva los actos posteriores.

**Reglas.** Una UQ parcial por expediente con decisión previa nula protege el acto inicial. Los actos posteriores de observación o revocación conservan referencia a la decisión previa cuando corresponde. El servicio rechaza una decisión sobre un respaldo superado y conserva las decisiones históricas.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con expediente | Identidad de acto institucional. |
| `expediente_hito_id` | `BIGINT` | No | FK `expediente_hito(id)` | Revisión sometida. |
| `decision_previa_id` | `BIGINT` | Sí | FK `decision_hito(id,expediente_hito_id)` | Acto del mismo expediente al que se refiere. |
| `tipo` | `VARCHAR(20)` | No | CHECK VERIFICADA, OBSERVADA o REVOCADA | Decisión registrada. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Representante facultado. |
| `asignacion_id` | `BIGINT` | No | FK `asignacion(id)` | Ámbito de la decisión. |
| `motivo` | `TEXT` | Sí | Obligatorio al observar o revocar | Causa institucional registrada. |
| `decidida_en` | `TIMESTAMPTZ` | No | Índice por expediente e instante | Momento del acto. |

##### `decision_respaldo`

Determina qué respaldos evaluados quedan afectados por el acto institucional.

**Reglas.** PK por decisión y respaldo evaluado. Ambas FK compuestas acotan al mismo expediente. Esto permite identificar el alcance de una observación o revocación.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `decision_hito_id` | `BIGINT` | No | PK · FK `decision_hito(id,expediente_hito_id)` | Acto registrado. |
| `respaldo_evaluado_id` | `BIGINT` | No | PK · FK `respaldo_evaluado(id,expediente_hito_id)` | Inclusión del respaldo afectado. |
| `expediente_hito_id` | `BIGINT` | No | Componente de FK | Expediente común. |

##### `progreso_mision`

Conserva la participación de una cuenta en una misión de campaña y huerto.

**Reglas.** UQ por cuenta, misión de campaña y huerto. El inicio y la finalización educativa se registran independientemente de la contribución validada por el líder.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de progreso. |
| `usuario_id` | `BIGINT` | No | FK `usuario(id)` | Participante. |
| `mision_campana_id` | `BIGINT` | No | FK `mision_campana(id)` | Lección y regla de campaña aplicadas. |
| `huerto_id` | `BIGINT` | No | FK `huerto(id)` | Huerto que contextualiza el progreso. |
| `iniciada_en` | `TIMESTAMPTZ` | No | Instante de inicio | Comienzo del recorrido. |
| `actividad_educativa_completada_en` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Condición necesaria para acreditar la contribución. |

##### `contribucion`

Identifica la solicitud de reconocimiento de una práctica personal para un hito.

**Reglas.** El servicio exige que el progreso y el hito coincidan en misión y huerto. La cuenta asociada a la pertenencia debe coincidir con la del progreso. El historial de decisión conserva el efecto de las correcciones posteriores.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de contribución solicitada. |
| `progreso_mision_id` | `BIGINT` | No | FK `progreso_mision(id)` | Progreso educativo del participante. |
| `hito_id` | `BIGINT` | No | FK `hito_huerto(id)` | Hito al que contribuye. |
| `integrante_id` | `BIGINT` | No | FK `integrante(id)` | Pertenencia usada para la atribución. |
| `solicitada_en` | `TIMESTAMPTZ` | No | Índice por hito e integrante | Momento de solicitar reconocimiento. |

##### `decision_contribucion`

Conserva aprobación, rechazo o ajuste de una contribución personal.

**Reglas.** Una acreditación debe identificar el respaldo vigente que sostiene la contribución del participante. Su motivo y referencias permiten recalcular los puntos cuando corrige o cambia la evidencia.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del acto personal. |
| `contribucion_id` | `BIGINT` | No | FK `contribucion(id)` | Solicitud sobre la que se actúa. |
| `respaldo_version_id` | `BIGINT` | Sí | FK `respaldo_version(id)` | Respaldo de la práctica personal cuando corresponde. |
| `estado_resultante` | `VARCHAR(25)` | No | Dominio de acreditación | CONFIRMADA, RECHAZADA o RETIRADA. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Líder o actor de la operación que motivó el ajuste. |
| `motivo` | `TEXT` | Sí | Obligatorio conforme a la regla | Causa del rechazo o ajuste. |
| `decidida_en` | `TIMESTAMPTZ` | No | Índice por contribución e instante | Momento del acto. |

##### `talento_reconocimiento`

Identifica un talento y la contribución concreta que lo sostiene.

**Reglas.** La proyección personal considera solo un talento vigente por tipo y campaña. Si una evidencia deja de acreditar la contribución, se revisa el reconocimiento y se conserva su historial.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del reconocimiento. |
| `usuario_id` | `BIGINT` | No | FK `usuario(id)` | Persona reconocida. |
| `campana_id` | `BIGINT` | No | FK `campana(id)` | Campaña de la condición. |
| `codigo_talento` | `VARCHAR(60)` | No | Índice por participante y campaña | Tipo de talento. |
| `decision_contribucion_id` | `BIGINT` | No | FK `decision_contribucion(id)` | Acto que acredita su evidencia. |
| `reconocido_en` | `TIMESTAMPTZ` | No | Inicio de vigencia | Fecha de reconocimiento. |
| `retirado_en` | `TIMESTAMPTZ` | Sí | Posterior al inicio | Cierre de vigencia cuando corresponde. |

##### `ajuste_puntaje`

Explica una variación de puntaje sin actuar como saldo del ranking.

**Reglas.** Cada cambio válido guarda antes, después, ámbito e identidad de la operación. La UQ con nulos equivalentes de operación, hito, ámbito y usuario evita duplicar el ajuste. Para el alcance personal se exige usuario_id. Los demás alcances se identifican por el hito. La regla y campaña se recuperan desde el hito asociado.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad de ajuste. |
| `hito_id` | `BIGINT` | No | FK `hito_huerto(id)` | Regla, huerto y misión afectados. |
| `usuario_id` | `BIGINT` | Sí | FK `usuario(id)` · condicionado al ámbito | Participante en un ajuste personal. |
| `ambito` | `VARCHAR(25)` | No | CHECK alcance | PRIVADO_HUERTO, PUBLICO o PERSONAL. |
| `puntos_antes` | `INTEGER` | No | CHECK mayor o igual a cero | Valor anterior del ámbito. |
| `puntos_despues` | `INTEGER` | No | CHECK mayor o igual a cero | Valor resultante del ámbito. |
| `respaldo_version_id` | `BIGINT` | Sí | FK `respaldo_version(id)` | Versión relacionada cuando corresponde. |
| `decision_hito_id` | `BIGINT` | Sí | FK `decision_hito(id)` | Acto institucional que originó el ajuste si aplica. |
| `causa_publica` | `VARCHAR(50)` | Sí | Catálogo del ordenamiento público | Motivo controlado visible si el huerto sigue siendo elegible. |
| `motivo_privado` | `TEXT` | Sí | Reservado | Contexto disponible para quien gestiona el huerto. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Actor que produjo el evento de origen. |
| `operacion_id` | `UUID` | No | Índice de correlación | Identidad de la operación aplicada. |
| `registrado_en` | `TIMESTAMPTZ` | No | Índice por hito e instante | Momento del cambio. |

#### 3.2.7. Foro y moderación

##### `aporte`

Identidad estable de un tema o respuesta, con puntero a su versión publicada.

**Reglas.** Un tema tiene tema_id nulo y una respuesta apunta a un tema sin padre. El servicio verifica la comunidad autora y la naturaleza del padre. Solo se expone la versión publicada si el aporte y su tema, cuando aplica, siguen visibles.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del aporte. |
| `comunidad_id` | `BIGINT` | No | FK `comunidad(id)` | Comunidad de la persona autora. |
| `autor_id` | `BIGINT` | No | FK `usuario(id)` | Autor del aporte. |
| `tema_id` | `BIGINT` | Sí | FK `aporte(id)` | Tema principal cuando es respuesta. |
| `version_publicada_id` | `BIGINT` | Sí | FK `aporte_version(id,aporte_id)` con id del aporte | Versión visible si la publicación sigue vigente. |
| `creado_en` | `TIMESTAMPTZ` | No | Índice por tema e instante | Momento de inicio del aporte. |
| `retirado_en` | `TIMESTAMPTZ` | Sí | Control de visibilidad | Instante de retiro vigente cuando aplica. |

##### `aporte_version`

Conserva el texto que se envió para revisión, su autoría y las reglas aceptadas.

**Reglas.** UQ por aporte y número. UQ auxiliar de ID y aporte. Una edición se agrega al historial pendiente. La decisión sobre la versión determina si se convierte en la referencia pública.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK · UQ con aporte | Identidad de versión. |
| `aporte_id` | `BIGINT` | No | FK `aporte(id)` | Aporte propietario. |
| `numero` | `INTEGER` | No | UQ con aporte · mayor que cero | Secuencia de edición. |
| `titulo` | `VARCHAR(180)` | Sí | Obligatorio para tema | Título visible cuando aplica. |
| `contenido` | `TEXT` | No | CHECK no vacío | Texto propuesto y enlaces admitidos. |
| `documento_reglas_id` | `BIGINT` | No | FK `documento_version(id)` | Versión aplicable de reglas del foro. |
| `enviada_por` | `BIGINT` | No | FK `usuario(id)` | Persona que envía la versión. |
| `enviada_en` | `TIMESTAMPTZ` | No | Índice por aporte y número | Instante de presentación. |

##### `decision_foro`

Preserva aprobación, rechazo o retiro con fecha, actor, versión y regla aplicable.

**Reglas.** El líder decide sobre una versión pendiente de su comunidad, y el retiro usa el permiso de moderación. Rechazo o retiro exige motivo. La escritura coordinada cambia la visibilidad pública cuando corresponde.

| Campo | Tipo PostgreSQL | Admite nulo | Clave o control | Propósito |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | No | PK | Identidad del acto. |
| `aporte_version_id` | `BIGINT` | No | FK `aporte_version(id)` | Versión exacta que se decide. |
| `tipo` | `VARCHAR(15)` | No | CHECK APROBADA, RECHAZADA o RETIRADA | Resultado. |
| `actor_id` | `BIGINT` | No | FK `usuario(id)` | Persona que toma la decisión. |
| `asignacion_id` | `BIGINT` | No | FK `asignacion(id)` | Permiso y ámbito vigentes al decidir. |
| `regla_aplicada` | `VARCHAR(80)` | No | Identidad de regla | Regla de aprobación, rechazo o retiro. |
| `motivo` | `TEXT` | Sí | Obligatorio al rechazar o retirar | Explicación autorizada. |
| `decidida_en` | `TIMESTAMPTZ` | No | Índice por versión e instante | Momento de la decisión. |

### 4. Estados y transiciones

Cada transición identifica quién la ejecuta, qué versión examina y qué cambia en la primera consulta posterior a su confirmación. Un rechazo de validación o un conflicto de versión devuelve el estado conservado de la operación. El diseño de clases y secuencias de la Parte IV detalla qué objetos colaboran para ejecutar estas transiciones.

#### 4.1. Cuenta, pertenencia y asignación

| Objeto | Estado o situación inicial | Evento y actor | Resultado persistido | Efecto de lectura |
| --- | --- | --- | --- | --- |
| Cuenta | Registro aún sin confirmar | La persona confirma datos y tres textos vigentes. | Usuario y tres aceptaciones en una transacción. | Acceso como participante, sujeto a las operaciones autorizadas de ese perfil. |
| Aceptación | Versión exigida ya aceptada | Entra en vigencia un texto nuevo que requiere renovar la constancia. | Se conserva la constancia anterior. | La función afectada pide la aceptación vigente según la política. |
| Solicitud de vínculo | Pendiente | El líder de la comunidad confirma la solicitud. | Solicitud confirmada y pertenencia con inicio de vigencia. | Se habilitan las operaciones comunitarias aplicables. |
| Solicitud de vínculo | Pendiente | El líder registra un rechazo. | Solicitud rechazada con decisión. | La cuenta conserva los permisos que ya tenía. |
| Pertenencia | Vigente | El responsable autorizado termina la relación. | Se fija el fin de vigencia. | Las operaciones futuras usan la vigencia actual. Las atribuciones históricas se conservan. |
| Autorización de alta | Persona elegida por una comunidad todavía no registrada | El representante facultado registra la autorización emitida con permiso `ALTA_COMUNIDAD` y ámbito territorial. | Asignación con referencia, inicio, territorio y actor. | La persona puede registrar la comunidad y su primer huerto. En esa operación se crea su asignación `LIDERAZGO` sobre la comunidad. |
| Autorización de liderazgo | Persona elegida por la comunidad | El representante facultado registra la autorización emitida. | Asignación con referencia, inicio, ámbito de comunidad o de huerto y actor. | Gestión habilitada sobre los huertos de ese ámbito mientras la asignación siga vigente. |
| Asignación | Vigente | El representante competente la revoca. | Se registra instante, actor y motivo. | La siguiente operación protegida recalcula la facultad, aunque la sesión siga abierta. |

Las tres constancias iniciales se comprueban por tipo y versión vigente. El estado de la cuenta, la sesión y la pertenencia se evalúan separadamente. La renovación afecta únicamente a las funciones que la política vincula con el texto actualizado.

#### 4.2. Revisión del huerto, expediente remoto y publicación

<a name="detalle-piii-fig8"></a>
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

**Figura 8.** Estados observables del huerto, según ERS, sección 4.1, RV2-03.1 y RV2-03.2. Revisar y publicar son operaciones distintas sobre la misma versión. Todas las decisiones se registran dentro de la aplicación. Esta figura es la misma que la Figura 8 de la [síntesis](Arquitectura_y_diseno_resumen_techmOS.md#31-revisión-y-publicación-del-huerto). Un cambio en un dato sujeto a revisión, desde cualquier estado, crea una revisión nueva en borrador y deja superado el expediente abierto.

| Operación | Revisión esperada y actor | Registro que cambia | Resultado observable |
| --- | --- | --- | --- |
| Preparar borrador | Líder con asignación vigente. | Primera revisión o nueva captura de los datos sujetos a revisión. | La ficha de gestión está disponible en privado. |
| Enviar revisión | Líder habilitado, versión vigente y respaldos exigidos. | Expediente digital identificado para esa revisión. | La solicitud aparece en la bandeja institucional. La gestión privada sigue disponible. |
| Observar | Representante con ámbito sobre la versión vigente en revisión. | Decisión con motivo sobre el expediente digital. | El líder consulta el motivo y prepara la revisión subsanada. |
| Subsanar y reenviar | Líder habilitado. | Se crea un expediente nuevo con `subsana_expediente_id` apuntando al observado. Contiene la revisión nueva si cambiaron datos de la ficha, o la misma revisión con los respaldos corregidos. Se conservan el expediente y la observación anteriores. | El representante consulta lo presentado de nuevo junto con la observación previa (RF-135). |
| Validar | Representante con ámbito sobre la versión vigente en revisión. | Decisión favorable con actor, ámbito e instante. | La revisión queda habilitada para que el líder confirme publicar. |
| Publicar | Líder habilitado, revisión vigente validada, nombre y coordenadas aptos. | Se abre `publicacion_huerto` vinculada a revisión y validación. | Mapa, ficha y vistas correspondientes incluyen el huerto si sus filtros se cumplen. |
| Cambiar un dato sujeto a validación | Líder habilitado desde la gestión privada. | Se registra una revisión nueva y se cierra la publicación anterior. | Las vistas públicas retiran la ficha hasta nueva validación y publicación. |
| Revocar | Representante con ámbito sobre la validación vigente. | Se añade la revocación y se cierra la publicación abierta. | El huerto queda privado y el líder conserva su gestión autorizada. |
| Decidir sobre una revisión superada | El actor presenta una versión desactualizada. | La operación se rechaza con MSG-34. | Se conservan decisión, visibilidad y puntajes vigentes. |

**Efecto interno.** El expediente se consulta a distancia con los datos y respaldos que la aplicación habilita para el representante. La validación de ficha es independiente de la verificación de respaldos para puntos públicos y de la autorización de publicación de cada foto.

#### 4.3. Revisión de actividad, evidencia y checklist

<a name="detalle-piii-fig9"></a>
```mermaid
stateDiagram-v2
    state "Versión vigente" as Vigente
    state "Versión histórica" as Historica

    [*] --> Vigente: confirmación de una versión válida
    Vigente --> Historica: se confirma otra versión del hecho
```

**Figura 9.** Ciclo de vida de una versión individual. Al aceptar una corrección, la revisión anterior queda histórica y la nueva empieza como vigente con su propia identidad. Una corrección rechazada conserva la versión vigente. El disparador de V1 protege las filas históricas contra cambios destructivos.

| Elemento | Dominio | Regla de persistencia |
| --- | --- | --- |
| Hecho confirmado | Uno o más registros de versión. | La revisión y su foto se guardan juntas. Al corregir se exige motivo y versión esperada. |
| Cultivo | `SEMBRADO`, `EN_CRECIMIENTO`, `COSECHADO`, `PERDIDO`. | El estado informado del cultivo se cambia mediante su operación propia. Registrar un hecho conserva su identidad y evidencia. |
| Evaluación lunar | `CONFORME`, `NO_CONFORME`, `PENDIENTE`, `NO_APLICA`. | Se fija la referencia de regla y la fase si existe. Un resultado indeterminado con regla aplicable queda pendiente. |
| Resultado de checklist | `CUMPLE`, `NO_CUMPLE`, `PENDIENTE`, `NO_APLICA`. | Los estados no cumple y no aplica exigen motivo. Un envío sin el motivo requerido conserva la revisión previa. |
| Foto de galería | Vigente autorizada, vigente reservada o histórica según revisión y permiso. | La API evalúa actividad, revisión, autorización y publicación del huerto al devolver la foto. |
| Clip | Adjuntado o ausente en la revisión. | Antes de asociar se comprueba estado vigente, autorización y validez del archivo. La carga rechazada conserva la foto y el hecho. |

Una condición lunar desfavorable o pendiente se registra junto al hecho válido. Si el control forma parte de una misión y se corrige un dato determinante, la operación recalcula las condiciones y devuelve a pendiente los controles humanos afectados. La revisión de checklist vigente y sus ítems se identifican por sus propias claves.

#### 4.4. Agenda, avisos, selección de catálogo e inventario

| Flujo | Situación | Efecto en registros |
| --- | --- | --- |
| Programar | El líder registra una fecha local futura. | Labor planificada con fecha prevista, zona, persona y fecha de aviso. |
| Recordar | Se alcanza el día anterior en la zona del huerto, o se programa cuando la fecha de aviso ya llegó y la labor sigue futura. | La bandeja obtiene el aviso desde la labor vigente para el ámbito autorizado. |
| Reprogramar | El líder cambia la fecha de una labor futura. | El plan conserva su ID, se actualizan la fecha prevista y el aviso derivado y se registra el instante de cambio. |
| Registrar lo realizado | El líder documenta un hecho con fecha real, etapa y foto. | El registro de bitácora sigue su flujo y su evidencia. La agenda conserva la planificación que servía de referencia. |
| Emitir una versión del catálogo | El representante autorizado actualiza contenido con fuente. | Se incorpora una nueva versión. Las plantas previas, las etiquetas y el historial mantienen sus referencias válidas. |
| Desactivar ficha | Se restringe su selección institucional. | La elegibilidad de futuras incorporaciones cambia, y el contenido anterior sigue contextualizado por su versión. |
| Asignar lote a un espacio | El líder elige un espacio permitido dentro del huerto. | La ubicación actual cambia sobre el recurso asociado al lote. |
| Confirmar movimiento | Se verifica unidad, cantidad, alcance y saldo de salida. | El movimiento confirmado queda registrado y el saldo derivado se actualiza una sola vez. |

El aviso es un estado derivado de fecha, alcance y vigencia de la planificación. Abrir el aviso mantiene la labor como planificada. Las reglas de galería mantienen separadas la autorización de una fotografía y la validez del clip en el detalle.

#### 4.5. Respaldo comunitario, institucional y acreditación personal

El respaldo tiene dos dimensiones. La primera corresponde a los controles y a la confirmación comunitaria de su versión vigente. La segunda corresponde a la decisión del MSP sobre la revisión sometida. Los saldos privado y público se obtienen de esas dimensiones. Los puntos personales dependen de la contribución de la persona al hito y de su actividad educativa.

| Evento | Dimensión comunitaria | Dimensión institucional | Lectura del puntaje |
| --- | --- | --- | --- |
| Registra hecho válido | Hecho y checklist disponibles. | La revisión del hito todavía no aplica por este hecho. | Los puntos dependen de completar las condiciones de la misión. |
| Control requerido pendiente | Respaldo con revisión pendiente del líder. | Una evaluación anterior queda histórica si cambió un dato determinante. | Sin recompensa por este respaldo. |
| Condición incumplida | El respaldo ya no cumple la condición. | Se conserva la decisión previa como antecedente cuando existía. | Sin recompensa por este respaldo. |
| Líder confirma respaldo completo | Reportado y confirmado. | Disponible en el expediente al presentar la revisión. | Una recompensa en el tablero privado si es elegible. |
| MSP verifica respaldo vigente | Conserva la confirmación del líder. | Verificado. | Una recompensa pública si además el huerto es elegible. |
| MSP observa o revoca | Conserva el reporte si los controles comunitarios siguen cumplidos. | Observado o revocado. Se retira la verificación del respaldo afectado. | Privado conserva los puntos reportados. Público cuenta si existe otra verificación vigente. |
| Una corrección cambia dato determinante | Se registra otra versión de respaldo. La condición queda pendiente o incumplida según el caso. | La decisión anterior se conserva histórica para ese respaldo. | Se recalcula considerando las alternativas válidas. |
| Se agrega nota de seguimiento ajena a la regla | El respaldo continúa vigente. | Se conserva el efecto vigente. | Mantiene la recompensa que ya correspondía. |
| Líder confirma después de subsanar | Nuevo respaldo reportado. | Requiere nueva verificación para efecto público. | Recupera una recompensa privada, con su propio registro. |

**Puntos personales.** La aprobación de una contribución y las condiciones educativas hacen elegible el reconocimiento personal. Si pierde su única evidencia válida, se registra un ajuste. Un respaldo alternativo solo sostiene esos puntos si también acredita la contribución de esa persona. Los niveles y talentos se resuelven con las condiciones de la campaña y reconocimientos vigentes.

**Caso de referencia.** El Anexo C, sección 2.1 parte de 10 puntos públicos y privados y un hito de 20. La confirmación del líder deja 30 privados y 10 públicos. Con verificación vigente, ambos llegan a 30. Si cambia la foto del único respaldo y quedan controles pendientes, ambos retornan a 10. Se conservan el hito, las revisiones y los actos que explican cada resultado.

#### 4.6. Aportes del foro

| Operación | Versión bajo revisión | Versión visible | Evidencia persistida |
| --- | --- | --- | --- |
| Enviar tema o respuesta | Versión pendiente con regla y autor. | Según la versión previamente aprobada, si existe. | Aporte y versión presentados. |
| Aprobar | El líder facultado revisa la versión pendiente de su comunidad. | Se selecciona esa versión si reúne sus condiciones de publicación. | Decisión, autoridad y referencia exacta. |
| Rechazar | La versión queda rechazada. | Continúa la versión previa autorizada que exista. | Motivo y contexto para el autor autorizado. |
| Editar una publicación | Se crea una versión pendiente nueva. | La versión aprobada sigue visible mientras conserva su autorización. | Nueva versión con autor y versión de reglas. |
| Retirar | El moderador actúa sobre la versión publicada de su ámbito. | Se retiran el aporte afectado y sus respuestas dependientes de la consulta pública. | Motivo, regla y versión sobre la que actuó. |

El estado de una versión y la visibilidad del hilo se consultan en conjunto. Una respuesta aprobada queda fuera de una consulta pública cuando se retira su tema principal, aunque conserva su registro y su historial de decisión.

### 5. Claves, transacciones y consultas derivadas

#### 5.1. Restricciones de base de datos y controles del servicio

| Regla | Restricción que sostiene el esquema | Verificación de la operación de dominio |
| --- | --- | --- |
| Huerto coherente en zona, planta y cultivo | FK compuestas de V1 entre cultivo, planta, zona y huerto. | Antes de asociar, verificar tipo cultivable y permiso sobre el huerto. |
| Revisión exacta de huerto y configuración | UQ por huerto y número. FK por `(revision_huerto_id,huerto_id)` en capturas, envío y publicación. | Bloquear el huerto al crear revisión, enviar, decidir o publicar. Releer la versión vigente. |
| Publicación vigente | UQ parcial de `publicacion_huerto` por huerto con `retirada_en IS NULL`. | Confirmar que la decisión favorable pertenece al expediente de esa revisión exacta y sigue vigente. Autorizar nuevamente al líder. |
| Solicitante, cuenta e integrante | PK y FK de identidad. UQ parcial de solicitud pendiente por usuario y comunidad. | Confirmar vínculo en la misma comunidad, con el mismo solicitante. Cerrar el vínculo anterior antes de sustituirlo. |
| Una pertenencia vigente por cuenta y comunidad | UQ parcial de cuenta y comunidad para pertenencia abierta con cuenta vinculada. | Al confirmar, comprobar solapamientos de vigencia y mantener los registros cerrados. |
| Una versión vigente de un documento | UQ por tipo y versión. Índice de consulta de vigencia. | Publicar el texto en una operación que cierre la versión previa y valide intervalos compatibles. |
| Revisión de hecho | UQ existente de actividad y número. Prohibición de modificar o borrar las revisiones confirmadas. | Bloquear la actividad, comparar revisión esperada y confirmar foto, complemento de versión y efectos dependientes. |
| Intento repetido | UQ de clave en actividad y movimiento, y UQ por actividad y clave de corrección en V1. | Comparar huella y contexto autorizado. Recuperar el resultado original para intenciones idénticas. |
| Checklist atribuible | FK compuestas por lista en revisión, ítem y resultado. UQ por revisión e ítem. | Confirmar cobertura de controles, motivo condicionado y versión de actividad vigente. |
| Archivo en el ámbito correcto | FK a la versión, UQ de clip por versión y UQ parcial de autorización pública de foto. | Verificar identidad del archivo, correspondencia con la foto de la versión y permiso de entrega. |
| Lote y movimiento en el huerto correcto | FK compuestas a espacio, recurso y versiones de origen. FK de movimiento en recurso y unidad. | Verificar finalidad, categoría, cosecha y empaquetado. Bloquear el recurso y confirmar saldo. |
| Un hito por huerto y misión de campaña | UQ de huerto y `mision_campana_id`. | Confirmar que el hecho final satisface el período y que el respaldo conserva sus controles vigentes. |
| Expediente y versiones de respaldo del mismo hito | FK compuestas por hito y por expediente en inclusión y decisión. | Verificar autor, versión sometida y alcance de cada verificación u observación. |
| Visibilidad del foro | FK compuesta de `aporte.version_publicada_id` y `aporte.id` hacia la versión del propio aporte. | Resolver versión visible, regla aceptada, autoridad de revisión y estado del tema principal. |

Las FK compuestas usan una PK o UQ correspondiente en la tabla referenciada. Las condiciones por fecha actual, minoría de edad, estado vigente, reglas de campaña y permisos se resuelven en el caso de uso. Las comprobaciones se aplican una vez identificado el recurso y antes de confirmar efectos.

#### 5.2. Fronteras de transacción

| Transacción | Orden de comprobación y escritura | Estado seguro ante conflicto |
| --- | --- | --- |
| Confirmar una pertenencia | Bloquear solicitud, comprobar comunidad y permiso, comprobar relación existente, insertar o activar pertenencia y cerrar solicitud. | La solicitud y el vínculo permanecen en su estado previo. |
| Enviar o reenviar la ficha | Resolver la clave de operación, bloquear el huerto, comprobar la asignación de liderazgo vigente, la revisión esperada, la ausencia de otro expediente sin decisión y los datos y respaldos exigidos. Persistir el expediente, sus fotos y la referencia al expediente subsanado. | Revisión superada o datos incompletos: no se crea expediente. Un reenvío idéntico devuelve el expediente ya creado. |
| Emitir una decisión o publicar un huerto | Bloquear la identidad de huerto, releer revisión vigente y expediente, validar ámbito y persistir decisión o confirmación. | Una decisión desactualizada devuelve MSG-34. Una publicación sin validación vigente conserva el estado privado y devuelve MSG-32. |
| Revocar la validación o cambiar un dato sujeto a revisión | Bloquear el huerto, persistir la revocación o la nueva revisión y cerrar la publicación abierta con `retirada_en` y `causa_retiro`. | Sin efectos parciales. No puede quedar una publicación abierta sobre una validación revocada o una revisión superada. |
| Confirmar o corregir una actividad | Resolver clave y huella, comprobar ámbito, bloquear identidad al corregir, verificar versión base y persistir revisión, foto, detalle y efectos dependientes. | Sin nueva revisión parcial. Repetición idéntica devuelve el resultado confirmado. |
| Adjuntar un clip | Validar formato y límites, bloquear o verificar la versión actual, comprobar permiso y UQ y persistir archivo y metadatos juntos. | Se conserva la foto y la revisión vigente. Un fallo de carga permite revisar el mensaje y reintentar desde el detalle. |
| Registrar una salida | Bloquear el recurso, reconocer primero el reenvío confirmado, verificar unidad y saldo y registrar el movimiento. | El recurso conserva un saldo no negativo. Una repetición confirmada no vuelve a restar. |
| Confirmar o invalidar un respaldo | Bloquear hito tras confirmar el hecho o decisión que lo origina, releer referencias aplicables, recalcular por ámbito y persistir el ajuste de la operación. | La lectura siguiente conserva el conjunto coherente de respaldos y actos vigentes. |
| Aprobar o retirar un aporte | Bloquear identidad del aporte y resolver estado del tema, versión esperada, permiso y decisión. Guardar decisión y referencia visible en la misma operación. | Se conserva la versión visible previa y su historial cuando se rechaza el intento. |

Cuando una operación involucra huerto, actividad, hito y aporte, la implementación debe documentar un orden estable de adquisición de bloqueos por caso de uso. Si un mismo cambio alcanza varios hitos o recursos, se bloquean por ID ordenado dentro de cada grupo para reducir inversión de orden. El candidato debe comprobar concurrencia con conexiones independientes sobre PostgreSQL.

#### 5.3. Identidad de operaciones y tratamiento de huellas

La huella debe representar los datos normalizados que afectan la escritura. Según la operación, incluye el recurso, la versión base, la fecha, la zona, el contenido de la etapa, las cantidades y las huellas de archivo. El reenvío idéntico recupera el resultado de la misma intención. Si se utiliza la misma clave con otros datos, el servicio devuelve conflicto y conserva el resultado original.

Las huellas nulas que admite la migración Flyway `V3` de V1 en datos anteriores conservan su significado de origen. Una migración no genera huellas con información que no puede reconstruirse. La verificación de actualización cubre tanto la recuperación de envíos modernos confirmados como la lectura de registros históricos.

#### 5.4. Consultas derivadas y visibilidad

| Consulta | Datos de origen | Criterio de consumo |
| --- | --- | --- |
| Mapa, ficha y vista 3D pública | `revision_huerto`, expediente, decisión favorable y publicación abierta. | Leer la revisión vigente publicada. La misma condición rige los listados y la consulta directa. |
| Galería pública | Foto de revisión de actividad, permiso abierto y huerto publicado (revisión vigente validada y publicación abierta, RV2-03.1). | Exponer únicamente fotos autorizadas de revisiones vigentes. |
| Agenda y bandeja | `labor_planificada`, zona, fecha de aviso y ámbito de la persona. | La agenda distingue hechos y planes. La bandeja calcula qué planes futuros ya deben mostrar recordatorio. |
| Bitácora | Actividad, revisión vigente, complemento de etapa y evidencia autorizada. | Los listados usan datos estructurados. El servidor entrega fotos y clips al abrir su recurso. |
| Existencia | Movimientos confirmados del recurso, en su unidad. | Saldo igual a entradas menos salidas. El peso declarado del lote es un dato de origen. El ingreso al inventario se cuenta mediante su movimiento confirmado para evitar agregar dos veces la cantidad. |
| Tablero privado | Hito, versión actual de cada respaldo y confirmación del líder. | Contar una recompensa si existe al menos un respaldo reportado vigente que cumple. |
| Ranking de huertos y comunidades | Regla de campaña, huerto elegible, respaldo verificado vigente y ajuste público. | Una recompensa por hito. Posición uno más el número de puntajes superiores. Empates con orden de presentación estable. La comunidad usa los puntos de su mejor huerto elegible. |
| Tablero personal | Progreso educativo, contribución confirmada y respaldo vigente de la persona. | Agrupar por usuario y misión de campaña antes de aplicar la recompensa personal. |
| Foro público | Tema y respuestas con su versión publicada y condición de retiro. | Si se retira el tema, sus respuestas dependientes salen de la consulta pública. |

Las consultas públicas devuelven proyecciones reducidas. El detalle reservado no se incorpora como campos ocultos en una respuesta pública. Las consultas del MSP recuperan respaldos autorizados mediante el expediente y registran el acceso conforme a RF-036. La descarga y la lectura parcial de cada clip vuelven a verificar el acceso al recurso.

#### 5.5. Índices de acceso y alcance

| Ruta de datos | Índice o criterio previsto | Razón |
| --- | --- | --- |
| Expedientes por huerto y orden de envío | `expediente_huerto(huerto_id,enviado_en)` y `decision_msp(expediente_huerto_id,decidida_en)`. | Mostrar solicitudes del ámbito y recuperar decisiones en orden. |
| Revisión actual de ficha y de hecho | UQ correspondiente a padre y número. | Resolver última revisión y conflictos de versión sin ordenar el historial completo. |
| Labor y aviso | `labor_planificada(huerto_id,fecha_prevista)` y `(huerto_id,fecha_aviso)`. | Acotar período de agenda y bandeja del huerto. |
| Evidencia autorizada | UQ parcial sobre permiso abierto y UQ por versión en clip. | Localizar autorización y referencia de video sin cargar el binario en la consulta inicial. |
| Existencia por recurso | `movimiento_bodega(recurso_id,confirmado_en)`. | Agregar o revisar movimientos de un recurso y reconstruir secuencias por fecha. |
| Puntuación por campaña | UQ de hito y misión por huerto, índices de alternativas y versiones, e índice de decisiones por expediente e instante. | Buscar respaldos aplicables a los hitos de campaña y evitar duplicación por filas de alternativa. |
| Foro | `aporte(tema_id,creado_en)` y `decision_foro(aporte_version_id,decidida_en)`. | Ordenar respuestas de un hilo y localizar decisiones sobre una versión exacta. |

El candidato medirá estas consultas sobre el perfil Q2 del Anexo B. Los índices se validarán con el volumen y la paginación previstos. El presupuesto de archivos incluye el contenido de clips, fotos y revisiones históricas en copias y restauración.

### 6. Migración desde la V1

#### 6.1. Preparación del origen

1. Identificar el commit base, las cuatro migraciones aplicadas y el historial de Flyway de la copia de origen.
2. Registrar conteos por tabla y claves de control de usuario, huerto, zona, planta, cultivo, foto, actividad y revisión.
3. Guardar una copia que incluya binarios. Verificar los datos de control con un hash de archivo cuando exista en el origen.
4. Registrar los huertos marcados como publicados y sus relaciones con líderes como datos históricos de V1.
5. Usar un entorno aislado en la primera migración y mantener disponible la copia de origen antes de exponer el candidato a evaluación.

[Esquema inicial](../backend/src/main/resources/db/migration/V1__esquema.sql) · [Integridad de envíos](../backend/src/main/resources/db/migration/V3__integridad_envios.sql) · [Catálogo institucional](../backend/src/main/resources/db/migration/V4__catalogo_institucional_msp.sql)

#### 6.2. Secuencia de cambios Flyway

La migración de V1 a V2 se ejecuta hasta V11. Los cortes V5 a V9 incorporaron los módulos de V2; V10 versiona las listas y referencias de evidencia y V11 incorpora la referencia educativa del catálogo.

| Corte | Cambios | Datos y restricciones a verificar antes del siguiente corte |
| --- | --- | --- |
| V5 · Identidad, expediente y huerto | Agregar integrantes, solicitudes, documentos, aceptaciones y autorizaciones. Capturar la ficha de origen en `revision_huerto`, las zonas y el modelo de expediente y publicación. | Identidades y vínculos presentes. Ningún huerto heredado queda publicado automáticamente con una supuesta validación nueva. |
| V6 · Catálogo y enseñanza | Crear fuentes, versiones de ficha y lecciones. Registrar una versión de origen de cada ficha V4 y vincular plantas conciliadas con la referencia que corresponda. | Las versiones reproducen los valores y citas de origen disponibles. Las plantas sin correspondencia quedan con su ID, ámbito y estado de conciliación recuperables. |
| V7 · Hechos, evidencias y agenda | Añadir `actividad.huerto_id`, incorporar detalle de alcance de versiones, checklist, evaluaciones, clips, relaciones de evidencia y agenda. Ampliar etapas de actividad y validar la técnica por etapa. | Las versiones existentes mantienen sus IDs y el disparador de solo inserción. Los detalles complementarios apuntan a la actividad y al huerto recuperables de V1. |
| V8 · Bodega, juego y foro | Agregar espacios, inventario, lote, movimientos, campañas, respaldos, contribuciones, expedientes de hito y aportes del foro. | UQ y FK cruzadas por huerto y versión. La insignia heredada conserva su regla. Las campañas y ajustes parten de sus propios datos. |
| V9 · Verificación del esquema y datos de demostración | Validar nuevas restricciones sobre los datos consolidados, ajustar índices y cargar datos ficticios identificados mediante la preparación del entorno de evaluación. | Verificar arranque, datos de control, perfiles temporales y consultas de publicación. Se registra la referencia del candidato y del conjunto de evaluación. |
| V10 · Revisión de evidencias | Checklist de siembra y cuidado, referencia de comparación, historial de recálculo e índices de evidencias. | Verificar revalidación conservando datos previos y acceso al expediente. |
| V11 · Referencia educativa | Nueva ficha documental de Cymbopogon citratus. | Preservar las versiones de fichas y lotes anteriores; verificar el localizador MSP. |

#### 6.3. Reglas para transformar datos existentes

| Datos V1 | Conversión o referencia preservada | Tratamiento de información que no consta |
| --- | --- | --- |
| Usuario y comunidad | Mantener IDs, estado de la cuenta y relaciones originales de huerto. | Las cuentas existentes solo reciben constancias de aceptación cuando el usuario acepta el texto aplicable. |
| Líder de huerto | Conservar `huerto.lider_id` como relación de origen mientras se incorpora el esquema de asignaciones. | La relación heredada no se transforma en una autorización del MSP sin evidencia. La demostración puede usar una asignación ficticia expresamente registrada. |
| Huerto marcado como publicado en V1 | Capturar sus datos como origen de la revisión V2. | La publicación V2 se habilita con validación sobre su revisión vigente y confirmación del líder. El estado previo se conserva como antecedente. |
| Zona y cultivo | Conservar IDs, códigos y FK compuestas. Las zonas de la ficha base se capturan en la revisión correspondiente. | Un croquis adicional no entregado conserva ausencia documentada y se solicita al presentar la revisión cuando corresponde. |
| Planta con código de catálogo | Vincular a la versión de origen de la ficha institucional preservando la foto propia. | Una planta sin código o sin correspondencia comprobable conserva sus datos en su ámbito privado. |
| Foto y revisión de siembra | Conservar ID del archivo, bytes, huella, relación, instante y número de versión. | Evitar copiar una foto histórica como una nueva evidencia pública por defecto. |
| Datos de detalle de siembra | Completar el huerto por el cultivo de origen. Agregar fila complementaria por revisión sin actualizar las filas protegidas. | La zona horaria disponible del huerto se conserva como referencia de migración. Cuando no hay evidencia de otra referencia histórica, se identifica su procedencia. |
| Claves y huellas previas | Mantener UUID, estado del envío y huella cuando consta en V3. | Las huellas nulas se conservan. Una comprobación de intención idéntica exige datos de origen suficientes. |
| Evaluación y checklist de V2 | Mantener el hecho histórico consultable y aplicar reglas versionadas cuando se pueda reproducir la evaluación. | Los controles nuevos sin dato conservan su ausencia o quedan pendientes según corresponda. |
| Insignia heredada | Mantenerla como consulta derivada de siembras vigentes elegibles del huerto publicado. | Evitar transformar su reconocimiento en puntos de campaña ni en una decisión institucional. |

#### 6.4. Orden de restricciones y recuperación

El primer paso expande el esquema, el segundo recupera las relaciones comprobables y el tercero valida la migración. Los campos que requieren carga previa admiten nulo durante el corte de expansión y se endurecen una vez que el inventario confirma que existen valores suficientes. Se puede dejar nulo donde la procedencia exige una ausencia explícita, como una planta sin versión institucional conciliada.

La transición de `actividad` completa `huerto_id` desde el cultivo de origen antes de usar la nueva relación como obligatoria. La ampliación del dominio de etapas y la relajación controlada de técnica permiten registrar otras labores. Las nuevas filas de siembra siguen validando su técnica en el servicio. `actividad_version` mantiene su disparador de solo inserción. La información recuperada de filas anteriores se guarda en el complemento.

Si un corte falla, registrar el punto de error y comparar el estado efectivo de la base con el historial de Flyway. En el ejercicio de evaluación, recuperar el entorno desde la copia verificada y repetir el corte en una instancia aislada. La versión de aplicación y el esquema recuperado deben corresponder a la misma entrega. El ensayo confirma lectura de fotos y clips, saldos, historial y permisos.

#### 6.5. Lista de aceptación de la migración

- Los IDs de usuario, comunidad, huerto, zona, planta, cultivo, foto, actividad y versión de V1 se recuperan.
- Las FK compuestas de planta y zona mantienen el aislamiento por huerto.
- Los motivos, autores y números de revisión coinciden con los datos de origen. Las fotos de control conservan sus bytes.
- Las relaciones de ficha y lote recuperan la versión institucional correcta.
- El líder autorizado conserva gestión privada aunque su ficha espere revisión documental.
- Los huertos sin validación vigente de V2 no aparecen en la consulta pública. El expediente y su confirmación explican las nuevas publicaciones.
- Las labores antiguas aparecen como hechos. Los planes de V2 y los avisos conservan su propia fecha local.
- El volumen restaurado permite reproducir binarios, consultas críticas y el historial de decisiones.

### 7. Verificación y trazabilidad

| Grupo | Requisitos | Evidencia de datos y estados |
| --- | --- | --- |
| Cuenta, permiso y vigencia | RF-029 a RF-036, RF-087 a RF-089, RF-125 | Registro con tres aceptaciones, expediente digital dentro de ámbito, asignación vigente y revocación observable con sesión abierta. |
| Huerto y publicación | RF-003, RF-015, RF-086, RF-090 a RF-095, RF-135, RF-142 y RF-146 | Envío digital por versión, revisión remota, gestión privada durante revisión y publicación únicamente con decisión vigente. Repetir con decisión tardía y revocación. |
| Catálogo y procedencia | RF-021 a RF-024, RF-103, RF-105 a RF-109, RF-118 | Cambiar ficha después de crear un lote. Recuperar su referencia previa y comprobar que una ficha desactivada no se ofrece para nuevas incorporaciones. |
| Ciclo e historial | RF-037 a RF-047, RF-096 a RF-102, RF-119 a RF-121, RF-133, RF-134 y RF-140 | Reenvío, conflicto de versión, reintento con resultado incierto y posibilidad de recuperar foto, control y motivo de cada revisión. |
| Evidencias y agenda | RF-056 a RF-058, RF-083, RF-127 y RF-144 | `P-V2-08-05701` para clip, `P-V2-08-05801` para aviso y `P-V2-08-05901` para agenda. Añadir permisos, zona local, foto vigente y reproducción parcial. |
| Bodega | RF-055, RF-059 a RF-065, RF-103, RF-104, RF-124 y RF-147 | Dos salidas concurrentes, cantidad o unidad inválida, reenvío idéntico y línea de procedencia de etiqueta y lote. |
| Juego | RF-066 a RF-075, RF-112 a RF-114, RF-128, RF-143, RF-145 y RF-148 a RF-159 | Confirmar, verificar, corregir y volver a verificar. Repetir con respaldos alternativos y distinguir efecto público, privado y personal. Usar Anexo C, sección 2.1. |
| Foro | RF-076 a RF-082, RF-115, RF-139, RF-152, RF-158 | Proponer tema, aprobar, editar, rechazar o retirar. Contrastar vistas pública, del autor y de moderación. |
| Actualización | RF-126, RC-I2-12, RC-I2-14, RC-I2-16 y RC-I2-23 | Evidencia de la copia V1, inventario de IDs y binarios, migración, restauración y recorridos sobre el candidato. |

#### 7.1. Casos de concurrencia mínimos

| Caso | Preparación | Resultado a comprobar |
| --- | --- | --- |
| Publicar y revocar sobre el mismo huerto | Dos sesiones autorizadas con la misma revisión vigente. | El orden de confirmación se refleja en el expediente. Si la validación queda revocada, el estado final es privado. |
| Decidir tras modificar la ficha | Una sesión mantiene abierto el expediente mientras el líder cambia un dato sujeto a revisión. | La decisión tardía falla con MSG-34 y la nueva revisión conserva su estado. |
| Corregir una actividad desde dos sesiones | Las dos correcciones presentan el mismo número base. | Se confirma una revisión nueva y la otra recibe el conflicto previsto. La foto original y las versiones históricas siguen recuperables. |
| Dos salidas sobre las mismas existencias | Saldo inicial de 10 unidades y dos salidas concurrentes de 7. | Se confirma solo una salida admisible. El saldo termina en 3 y el rechazo no genera otro movimiento confirmado. |
| Reintento por interrupción de respuesta | El servidor confirma un envío y el navegador no recibe el resultado. | La misma clave y huella localizan un único registro y recuperan el resultado previo. |
| Modificar un respaldo verificado con alternativa | El hito cuenta con dos respaldos y se altera solo uno. | Se conserva una sola recompensa pública si el otro respaldo sigue completo, vigente y verificado. El ajuste conserva el motivo autorizado. |

El informe de evaluación debe indicar estado inicial, operación, orden de confirmación, estado final, commit, entorno y evidencia por rol. Los números y condiciones de aceptación se contrastan con los anexos A, B y C cuando se preparen y ejecuten los casos del candidato.


## Parte IV · Diseño de software detallado de Huertos Medicinales Comunitarios V2

**Huertos Medicinales Comunitarios · techmOS**  
**Módulos, clases, patrones, secuencias e interfaces · Versión 2 · 10 de diciembre de 2026**

Este documento detalla el diseño de software que resume el [resumen, Parte IV](Arquitectura_y_diseno_resumen_techmOS.md#parte-iv--diseño-de-software-de-huertos-medicinales-comunitarios-v2). Parte de la [arquitectura detallada](#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2), del [modelo de datos](#parte-iii--modelo-de-datos-y-estados-de-huertos-medicinales-comunitarios-v2) y del código de V1 en el commit `8108ab28e3901e4f6394a157f24a17481d718e60`. Las clases y rutas que ya existen en V1 conservan su nombre. Las nuevas son el diseño objetivo de V2, y su funcionamiento se comprobará con los casos P-V2 sobre el candidato.

### Contenido

- [1. Vista de módulos](#1-vista-de-módulos)
- [2. Delimitación de interfaz web, servidor y herramientas](#2-delimitación-de-interfaz-web-servidor-y-herramientas)
- [3. Principios SOLID y patrones de diseño](#3-principios-solid-y-patrones-de-diseño)
- [4. Diagramas de clases detallados por módulo](#4-diagramas-de-clases-detallados-por-módulo)
- [5. Diagramas de secuencia de los cinco flujos principales](#5-diagramas-de-secuencia-de-los-cinco-flujos-principales)
- [6. Contrato de la API](#6-contrato-de-la-api)
- [7. Trazabilidad y cobertura de requisitos](#7-trazabilidad-y-cobertura-de-requisitos)

### 1. Vista de módulos

La V2 es un **monolito modular** (AD-V2-01): una sola aplicación Spring Boot cuyo código se divide en paquetes Java por capacidad, dentro de `ec.epn.huertos`. La interfaz web repite esa misma división en sus carpetas de páginas. Cada módulo es dueño de sus tablas y repositorios. Otro módulo solo lo usa a través de sus servicios públicos, nunca accediendo directo a su repositorio (RC-I2-17).

<a name="detalle-piv-fig1"></a>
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

**Figura 1.** Módulos de la interfaz web y del servidor. Las flechas continuas son dependencias permitidas, es decir, llamadas a servicios públicos de otro módulo. Las discontinuas son lecturas de información publicable. Todos los módulos usan `M12 comun` (reloj, errores, mensajes), así que esas flechas no se dibujan. **No se admiten ciclos**: por ejemplo, `M4 institucional` no llama a `M3 huertos`. Devuelve su decisión y es el servicio de ficha del módulo `M3` el que la aplica a la publicación.

| Módulo | Paquete Java | Responsabilidad | Base en V1 | RF |
| --- | --- | --- | --- | ---: |
| M1 · Identidad y acceso | `acceso` | Sesión, registro, aceptaciones, asignaciones y comprobación de permiso por ámbito. | `SeguridadConfig`, `AutorizacionHuerto`, `SesionController`, `Usuario` | 8 |
| M2 · Comunidades y pertenencia | `comunidades` | Comunidad, integrantes, solicitudes de vínculo y bajas. | `Comunidad` (en `huertos`) | 7 |
| M3 · Huerto, ficha y cultivos | `huertos`, `cultivos` | Revisiones de la ficha, configuración y zonas, cultivos, envío a revisión y publicación. | `Huerto`, `Zona`, `ServicioHuertos`, `Cultivo`, `ServicioCultivos` | 16 |
| M4 · Revisión institucional | `institucional` | Autorización de líderes, expedientes de huerto y de hito, decisiones del MSP. | Nuevo | 9 |
| M5 · Catálogo y Aprender | `plantas`, `aprender` | Fichas institucionales versionadas, plantas del huerto, lecciones y fuentes. | `CatalogoMsp`, `Planta`, `ServicioPlantas` | 12 |
| M6 · Consulta pública | `consulta` | Fachada de lectura para mapa, ficha, 3D, galería, ranking y foro publicados. | `ServicioConsultaPublica`, `FichaPublica` | 12 |
| M7 · Ciclo, evidencias y calendario | `actividades`, `luna`, `fotos` | Hechos por etapa con revisiones, checklist, evaluación lunar, fotos, clips y calendarios. | `ServicioActividades`, `CalculadoraFase`, `ServicioFotos` | 42 |
| M8 · Agenda y avisos | `agenda` | Labores planificadas y avisos internos. | Nuevo | 2 |
| M9 · Bodega y lotes | `bodega` | Espacios, recursos, lotes, movimientos y existencias. | Nuevo | 12 |
| M10 · Juego, progreso y ranking | `retos`, `juego` | Insignia heredada, campañas, misiones, respaldos, puntajes, niveles y talentos. | `ServicioRetos`, `ElegibilidadInsignia` | 28 |
| M11 · Foro y moderación | `foro` | Temas, respuestas, versiones, aprobación y retiro. | Nuevo | 11 |
| M12 · Plataforma y continuidad | `comun`, migraciones | Reloj, errores y mensajes MSG, configuración y migración de los datos de V1. | `RelojConfig`, `ManejadorErrores`, `Mensaje`, Flyway V1 a V4 | 1 |

**Capas dentro de cada módulo.** Todos los módulos siguen la misma estructura de cuatro capas. Así los diagramas de clases se leen igual en cualquier módulo:

| Capa | Clases típicas | Regla |
| --- | --- | --- |
| Entrada HTTP | `*Controller`, DTO `record` | Traduce JSON a comandos y la respuesta a HTTP. No contiene reglas de negocio. |
| Aplicación | `Servicio*` | Autoriza con `AutorizacionAmbito`, abre la transacción, coordina el caso de uso y llama a servicios públicos de otros módulos. |
| Dominio | Entidades JPA, objetos de valor, interfaces de regla | Protege las invariantes del objeto, como vigencia, aptitud para presentar o existencias. |
| Persistencia | `*Repositorio` (Spring Data JPA) | Solo lo usa el servicio de su propio módulo. |

**Comunicación entre módulos.** Los módulos no comparten tablas ni repositorios. Un servicio de un módulo se comunica con otro de tres maneras, todas dentro de la misma aplicación y como llamadas Java:

1. **Servicio público.** Llama a una operación de aplicación del otro módulo, por ejemplo `ServicioPuntaje` consulta la decisión vigente en `ServicioRevisionInstitucional`.
2. **Interfaz de consulta.** Usa una interfaz pequeña de solo lectura (`Consulta*`) que implementa el módulo dueño de los datos. Así el consumidor no ve operaciones de escritura ajenas.
3. **Evento de dominio.** Cuando el módulo que origina un cambio no puede depender del que reacciona, publica un evento y el otro lo escucha. `ServicioRevisionInstitucional` publica `DecisionHitoRegistrada` y `ServicioPuntaje` recalcula el hito, sin que M4 dependa de M10.

`AutorizacionAmbito` (M1) la usan todos los servicios que reciben operaciones protegidas, y `M12 comun` todos los módulos; por claridad, esas relaciones no se dibujan.

El mapa siguiente resume esas relaciones a nivel de módulo, con lo que cada uno pide al otro. La Figura 3 baja el mismo mapa a las clases concretas.

<a name="detalle-piv-fig2"></a>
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

**Figura 2.** Mapa de comunicación entre módulos. La flecha continua es una llamada a un servicio público del otro módulo, la discontinua es una lectura por una interfaz de consulta (`Consulta*`) y la gruesa es un evento de dominio: M4 publica la decisión y M10 la escucha sin que M4 dependa de M10. Todos los módulos usan `M12 Plataforma` (reloj, errores y mensajes), y los servicios protegidos usan `AutorizacionAmbito` de M1; esas flechas no se dibujan. No hay ciclos.

<a name="detalle-piv-fig3"></a>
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

**Figura 3.** Comunicación entre módulos a nivel de clases. Cada caja agrupa las clases de un módulo. `-->` es una llamada a un servicio público, `..|>` indica que el servicio implementa la interfaz de consulta, y `..>` indica que la usa o que publica o escucha un evento. Las relaciones siguen las dependencias de la Figura 1, sin ciclos. El orden de las llamadas en casos concretos está en las secuencias de la sección 5.

### 2. Delimitación de interfaz web, servidor y herramientas

#### 2.1. Qué hace cada lado

<a name="detalle-piv-fig4"></a>
```mermaid
flowchart LR
    u["Persona<br/>navegador de escritorio, tableta o celular"] --> f
    subgraph f["Interfaz web · se ejecuta en el navegador"]
        f1["Rutas y navegación por perfil"]
        f2["Formularios con validación de ayuda"]
        f3["Mapa Leaflet y escena 3D bajo demanda"]
        f4["Clave de operación y reintento"]
    end
    f -->|"HTTPS, mismo origen"| b
    subgraph b["Servidor · Spring Boot"]
        b1["Autenticación y permiso por ámbito"]
        b2["Reglas de negocio y transacciones"]
        b3["Cálculo lunar y de puntajes"]
        b4["Entrega protegida de fotos y clips"]
    end
    b --> d[("PostgreSQL<br/>restricciones e historial")]
    f3 -->|"teselas"| osm["OpenStreetMap"]
```

**Figura 4.** Delimitación entre la interfaz web, el servidor y la base. La interfaz nunca decide un permiso ni una regla. El servidor es la única autoridad, y la base protege las invariantes que se pueden expresar como restricciones.

| Asunto | Interfaz web (React) | Servidor (Spring Boot) | Base (PostgreSQL) |
| --- | --- | --- | --- |
| Permisos | Muestra u oculta acciones según la sesión (`ContextoSesion`, rutas protegidas). | Decide cada operación con `AutorizacionAmbito`: permiso, ámbito y vigencia. | Guarda asignaciones con vigencia y autoría. |
| Validación | Ayuda inmediata: campos obligatorios, formato y tamaño de foto. | Validación definitiva con mensajes MSG. | `CHECK`, FK compuestas y UQ. |
| Reintentos | Genera la `claveOperacion` (`api/clave.ts` de V1) y conserva lo ingresado. | Distingue reintento idéntico, conflicto (MSG-24) y operación nueva. | UQ de la clave por operación. |
| Concurrencia | Envía la `revisionEsperada` que abrió. | Bloquea el registro y compara versiones (MSG-25, MSG-34, MSG-50). | Bloqueo de fila y UQ de número de revisión. |
| Reglas lunar y de puntaje | Muestra el resultado y su explicación. | `EvaluadorLunar`, `ServicioPuntaje`. | Guarda evaluaciones, respaldos y ajustes. |
| Archivos | Elige el archivo y reproduce el clip bajo demanda. | Valida el contenido y entrega los bytes autorizados, con lectura parcial. | Guarda binarios y metadatos ligados a la revisión. |
| Textos | Presenta en español los mensajes recibidos. | Catálogo `Mensaje` con MSG-01 a MSG-55. | — |

#### 2.2. Herramientas

| Capa | Herramienta y versión de la línea base | Uso en V2 |
| --- | --- | --- |
| Interfaz | Node 22, React 19, TypeScript 5.9, Vite 8, React Router 8 | Interfaz de una sola página con carga por ruta (AD-V2-10). |
| Interfaz | Leaflet 1.9 con React Leaflet 5, Three 0.187 con React Three Fiber 9 | Mapa del Ecuador y escena 3D esquemática con lista alternativa. |
| Servidor | Java 21, Maven Wrapper 3.10.0, Spring Boot 4.1.2 (Web MVC, Security, Data JPA, Validation), Lombok | API REST, sesión, autorización y persistencia. |
| Servidor | commons-suncalc | Cálculo astronómico de la fase lunar detrás de `CalculadoraFase`. |
| Datos | PostgreSQL 17, Flyway | Esquema versionado: V1 a V4 heredadas y V5 a V11 nuevas (ver [modelo, sección 6](#6-migración-desde-la-v1)). |
| Pruebas | JUnit con Spring Boot Test, Testcontainers PostgreSQL, JaCoCo | Pruebas unitarias y de integración sobre PostgreSQL real, con medición de cobertura. |
| Pruebas | Playwright | Recorridos de extremo a extremo por perfil. |
| Entrega | Docker (imagen única), Docker Compose, GitHub Actions | Construcción del candidato, base local y CI: `mvn verify`, compilación web y recorridos (AD-V2-12). |

### 3. Principios SOLID y patrones de diseño

#### 3.1. SOLID aplicado a clases concretas

Los principios SOLID y los dos patrones son la forma en que el diseño de clases atiende la **Mantenibilidad** (prioridad 5 en ISO/IEC 25010:2023), en particular la modularidad, la facilidad de modificar y la capacidad para ser probado (RC-I2-17, RC-I2-19 y RC-I2-20).

| Principio | Dónde se aplica | Cómo se comprueba |
| --- | --- | --- |
| **S** · Responsabilidad única | `ServicioFichaHuerto` gestiona la ficha y su publicación. `ServicioRevisionInstitucional` solo registra decisiones. `ServicioVisibilidadPublica` es el único que abre o cierra una publicación. | Al cambiar los campos que valida el MSP solo cambian `RevisionHuerto` y `ServicioFichaHuerto`. |
| **O** · Abierto/cerrado | `ReglaLunarPorEtapa`: una etapa nueva con regla lunar se agrega como otra implementación, sin modificar `EvaluadorLunar`. Las recompensas se configuran como datos de `MisionCampana` (RC-I2-19). | Cambiar puntos de una campaña nueva no altera clases ni campañas previas (HU-Q-12). |
| **L** · Sustitución de Liskov | `ServicioFaseLunar` y `CalendarioControladoCalT` implementan `CalculadoraFase` (V1). Las reglas por etapa cumplen el mismo contrato: devuelven `CONFORME`, `NO_CONFORME`, `PENDIENTE` o `NO_APLICA`. | Las pruebas ejecutan la misma evaluación con el calendario controlado o con el real (RC-I2-20). |
| **I** · Segregación de interfaces | `ConsultaAgenda` expone solo lecturas a `ServicioAvisos`. `ConsultaRespaldos` expone a juego solo lo que necesita del ciclo. | Ningún módulo consumidor ve operaciones de escritura ajenas. |
| **D** · Inversión de dependencias | Los servicios reciben `Clock`, `CalculadoraFase` y las interfaces de consulta por inyección de Spring. | Las pruebas sustituyen reloj y calendario (`RELOJ_FIJO`). |

#### 3.2. Patrones de diseño adoptados

Se eligieron **dos patrones sencillos** que resuelven problemas reales del producto. Además, Spring ya aporta Repository, DTO e inyección de dependencias. Esos se usan como convención del framework y no cuentan como decisiones propias del diseño.

**Patrón 1 · Estrategia (Strategy) para las reglas lunares por etapa.** Preparación, siembra y cosecha usan criterios lunares distintos (RV2-12.1 a RV2-12.3), y el piloto puede afinarlos. Cada criterio es una clase que implementa `ReglaLunarPorEtapa`. `EvaluadorLunar` (el contexto) elige la estrategia según la etapa del hecho. Si una etapa no tiene estrategia, el resultado es `NO_APLICA` (RV2-11.2).

<a name="detalle-piv-fig5"></a>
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

**Figura 5.** Estrategia lunar. `ReglaPreparacion` exige luna oscura. `ReglaSiembra` (ya existe en V1) exige creciente o llena. `ReglaCosecha` exige creciente o llena para hojas, flores y frutos, y menguante para semillas y raíces. Cada regla devuelve su versión, que se guarda en la evaluación (RV2-12.4). `EvaluadorLunar` toma la zona del huerto y el instante del hecho del `ContextoEvaluacion`, pide la fase a `CalculadoraFase` y aplica la regla de la etapa. Si la etapa no tiene regla, devuelve `NO_APLICA` sin consultar la fase; si la regla aplica y no hay fase disponible, la regla responde `PENDIENTE` (MSG-17). `CondicionLunar`, `FaseLunar`, `CalculadoraFase`, `ServicioFaseLunar`, `CalendarioControladoCalT` y `ReglaSiembra` vienen de V1; la V2 agrega el resultado `NO_APLICA`, el contexto de evaluación y las reglas de preparación y cosecha.

**Patrón 2 · Fachada (Facade) para la consulta pública.** El mapa, la ficha, el 3D, la galería, el ranking y el foro necesitan datos de cinco módulos, y todos deben aplicar la misma condición de publicación (AD-V2-05, RV2-03.1). `ServicioConsultaPublica` es la fachada: la interfaz web pide una sola vista, y la fachada obtiene de cada módulo solo las proyecciones públicas. Así la regla de visibilidad queda en un único lugar y los módulos no exponen sus entidades a la interfaz.

<a name="detalle-piv-fig6"></a>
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

**Figura 6.** Fachada de consulta pública. Toda vista pública pasa primero por `ServicioVisibilidadPublica.esPublico`. Si un huerto pierde su validación, desaparece de todas las vistas en la siguiente lectura (RF-093).

**Patrones descartados por simplicidad.** No se usan eventos asíncronos (Observer entre módulos), CQRS ni microservicios. Las correcciones que afectan puntajes se coordinan dentro de una transacción del caso de uso (AD-V2-01). Así una revocación o una corrección se refleja de inmediato y se puede probar de forma determinista.

### 4. Diagramas de clases detallados por módulo

Cada diagrama muestra las cuatro capas del módulo. `-` indica atributos privados y `+` operaciones públicas. Los atributos completos de las entidades están en el [diccionario de datos](#3-inventario-y-diccionario-físico). En los diagramas, `:id` indica un parámetro de ruta.

#### 4.1. M1 · Identidad y acceso

<a name="detalle-piv-fig7"></a>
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

**Figura 7.** `AutorizacionAmbito` amplía la `AutorizacionHuerto` de V1 y la usan todos los módulos para las operaciones protegidas (RF-032). `PoliticaReintentos` aplica el retardo progresivo de RC-I2-15 (MSG-49). El registro guarda la cuenta y las tres aceptaciones en una sola transacción (RF-087 a RF-089).


##### Entidades y repositorios de M1

<a name="detalle-piv-fig8"></a>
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

**Figura 8.** Entidades persistentes de M1 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `UsuarioRepositorio`, `DocumentoVersionRepositorio`, `AceptacionRepositorio`, `AsignacionRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.2. M2 · Comunidades y pertenencia

<a name="detalle-piv-fig9"></a>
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

**Figura 9.** El alta de comunidad exige `ALTA_COMUNIDAD`. En la misma transacción crea el primer huerto mediante `ServicioFichaHuerto` y la asignación `LIDERAZGO` sobre la comunidad. Una baja conserva la identidad del integrante y sus atribuciones históricas (RV2-02).


##### Entidades y repositorios de M2

<a name="detalle-piv-fig10"></a>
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

**Figura 10.** Entidades persistentes de M2 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ComunidadRepositorio`, `IntegranteRepositorio`, `SolicitudVinculoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.3. M3 · Huerto, ficha y cultivos

<a name="detalle-piv-fig11"></a>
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

**Figura 11.** `EstadoFicha` no se guarda: se deriva de la revisión vigente, de su último expediente y decisión, y de la publicación abierta (ERS, sección 4.1). Si `difiereEnDatosRevisados` es verdadero, `guardarCambio` crea una revisión nueva y cierra la publicación (RV2-03.2). Los tipos `TipoHuerto` y `TipoCerca` corresponden a la configuración implementada: el huerto puede ser en tierra, vertical, colgante o en recipientes, y la cerca viva, malla, madera o sin cerca (RV2-04); su correspondencia con los materiales de la definición inicial se ratifica en la aceptación.

**Regla de derivación de `EstadoFicha`.**

| Condición sobre la revisión vigente | Estado |
| --- | --- |
| Tiene una publicación abierta cuya validación sigue vigente. | `PUBLICADO` |
| Su último expediente tiene una validación sin revocar y no hay publicación abierta. | `VALIDADO` |
| Su último expediente tiene una validación revocada. | `REVOCADO` |
| Su último expediente está observado. | `OBSERVADO` |
| Su último expediente no tiene decisión. | `EN_REVISION` |
| No tiene expediente. | `BORRADOR` |


##### Entidades y repositorios de M3

<a name="detalle-piv-fig12"></a>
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

**Figura 12.** Entidades persistentes de M3 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `HuertoRepositorio`, `RevisionHuertoRepositorio`, `ZonaRepositorio`, `ZonaRevisionHuertoRepositorio`, `CultivoRepositorio`, `PublicacionHuertoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.4. M4 · Revisión institucional

<a name="detalle-piv-fig13"></a>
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

**Figura 13.** El módulo institucional no modifica la publicación: devuelve la decisión y `ServicioFichaHuerto` la aplica, sin crear un ciclo entre módulos. Un expediente tiene a lo sumo dos decisiones: la primera (validar u observar) y una revocación si fue validación. Las decisiones sobre hitos identifican los respaldos exactos que evaluaron (RV2-17.3).


##### Entidades y repositorios de M4

<a name="detalle-piv-fig14"></a>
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

**Figura 14.** Entidades persistentes de M4 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ExpedienteHuertoRepositorio`, `ExpedienteHuertoFotoRepositorio`, `DecisionMspRepositorio`, `ExpedienteHitoRepositorio`, `RespaldoEvaluadoRepositorio`, `DecisionHitoRepositorio`, `DecisionRespaldoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.5. M5 · Catálogo y Aprender

<a name="detalle-piv-fig15"></a>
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

**Figura 15.** El contenido medicinal es de solo lectura para el líder (MSG-28, RF-023) y siempre se atribuye a su fuente y versión institucional (RV2-06, RT-V2-03). Los campos siguen la Definición del proyecto: nombres, familia, altitud, distribución por provincias, ciclo corto o largo, cualidad caliente o fría y usos. Un dato sin respaldo se presenta como no informado (MSG-41).


##### Entidades y repositorios de M5

<a name="detalle-piv-fig16"></a>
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

**Figura 16.** Entidades persistentes de M5 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `CatalogoPlantaMspRepositorio`, `FichaCatalogoVersionRepositorio`, `FuenteRepositorio`, `PlantaRepositorio`, `LeccionRepositorio`, `LeccionVersionRepositorio`, `LeccionVersionFuenteRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.6. M6 · Consulta pública

<a name="detalle-piv-fig17"></a>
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

**Figura 17.** M6 no tiene tablas propias: solo lee proyecciones públicas de otros módulos. Las respuestas son *records* inmutables sin contactos, integrantes ni fotos no autorizadas (RV2-07.1 y RV2-07.2); por eso la interfaz web nunca recibe una entidad. `AprendizajePublicoController` sirve catálogo, lecciones, fuentes, campaña y calendario con las interfaces de consulta de M5, M7 y M10.

El detalle de la fachada está en la [Figura 6](#32-patrones-de-diseño-adoptados). La interfaz pública tiene alternativas para cuando algo falla: si el mapa no carga, `PaginaMapa` muestra la lista (MSG-43, RF-006), y si la escena no carga, `Recorrido3D` muestra la lista de zonas y cultivos (MSG-13, RF-010). Así se mantiene la consulta textual cuando un recurso externo falla.

#### 4.7. M7 · Ciclo, evidencias y calendario

<a name="detalle-piv-fig18"></a>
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

**Figura 18.** Un solo tipo `Actividad` cubre las ocho etapas del ciclo de la Definición del proyecto y del MSP. Lo que cambia entre etapas va en `DetalleEtapa.datosEtapa`, que guarda por ejemplo: `ServicioCalendario` viene de V1: arma el calendario lunar público y resalta las fechas que sirven para una labor, y rechaza un período fuera del rango calculable, de 30 días por defecto y hasta 60 (RF-084, RF-085 y RF-117).
- la técnica y el tipo de propagación (semilla, estaca, esqueje o plántula);
- el ritual de siembra o de gratitud;
- el riego con manguera o regadera;
- la parte cosechada;
- la duración del secado frente a la referencia de 10 a 15 días.

La evaluación lunar usa la estrategia de la Figura 5. `ValidadorImagen` viene de V1 y admite JPEG o PNG de hasta 5 MiB (MSG-07).


##### Entidades y repositorios de M7

<a name="detalle-piv-fig19"></a>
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

**Figura 19.** Entidades persistentes de M7 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `ActividadRepositorio`, `ActividadVersionRepositorio`, `DetalleEtapaRepositorio`, `VinculoActividadRepositorio`, `AtribucionActividadRepositorio`, `NotaActividadRepositorio`, `FotoRepositorio`, `FotoPublicacionRepositorio`, `ClipRepositorio`, `ListaChequeoVersionRepositorio`, `ListaChequeoItemRepositorio`, `RevisionChecklistRepositorio`, `ResultadoItemRepositorio`, `ReglaLunarVersionRepositorio`, `EvaluacionLunarRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.8. M8 · Agenda y avisos

<a name="detalle-piv-fig20"></a>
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

**Figura 20.** El módulo está aislado: si una reducción futura del alcance excluye la agenda y los avisos, se retira completo sin afectar a los demás. Una labor planificada no es un hecho: lo que realmente ocurrió se registra en M7 con su fecha real y su foto (RF-144).


##### Entidades y repositorios de M8

<a name="detalle-piv-fig21"></a>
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

**Figura 21.** Entidades persistentes de M8 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `LaborPlanificadaRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.9. M9 · Bodega y lotes

<a name="detalle-piv-fig22"></a>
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

**Figura 22.** Las categorías siguen la Definición del proyecto: herramientas, semillas, estacas, esquejes, plántulas y abonos. La finalidad del espacio distingue bodega, secado y conservación (MSP, pp. 24–25). `existencias()` es la suma de entradas menos salidas confirmadas en la misma unidad (RV2-15). La etiqueta toma sus datos medicinales de la ficha institucional del lote (RV2-14).


##### Entidades y repositorios de M9

<a name="detalle-piv-fig23"></a>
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

**Figura 23.** Entidades persistentes de M9 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `EspacioBodegaRepositorio`, `EspacioBodegaCategoriaRepositorio`, `RecursoBodegaRepositorio`, `LoteRepositorio`, `MovimientoBodegaRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.10. M10 · Juego, progreso y ranking

<a name="detalle-piv-fig24"></a>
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

**Figura 24.** El juego sigue la Definición del proyecto: misiones, puntos, insignias, talentos certificados, niveles (aprendiz, oficial, maestro) y ranking. `ServicioPuntaje` aplica RV2-17. El tablero privado cuenta los respaldos confirmados por el líder. El ranking público exige verificación del MSP y huerto publicado. Cada hito aporta una sola recompensa por campaña, y un respaldo alternativo verificado la conserva. La insignia de V1 mantiene su propia regla en `ServicioRetos` (RV2-19).


##### Entidades y repositorios de M10

<a name="detalle-piv-fig25"></a>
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

**Figura 25.** Entidades persistentes de M10 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `CampanaRepositorio`, `MisionCampanaRepositorio`, `HitoHuertoRepositorio`, `RespaldoRepositorio`, `RespaldoVersionRepositorio`, `ReferenciaEvidenciaRepositorio`, `ConfirmacionRespaldoRepositorio`, `ProgresoMisionRepositorio`, `ContribucionRepositorio`, `DecisionContribucionRepositorio`, `TalentoReconocimientoRepositorio`, `AjustePuntajeRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.11. M11 · Foro y moderación

<a name="detalle-piv-fig26"></a>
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

**Figura 26.** Antes de proponer un aporte, `ServicioForo` comprueba que la persona pertenece a la comunidad y que aceptó las reglas vigentes del foro (MSG-45). El líder de la comunidad autora aprueba o rechaza. El moderador retira lo ya publicado, junto con sus respuestas dependientes. Una indicación medicinal sin fuente institucional se rechaza o retira con motivo (RF-139, RF-158).


##### Entidades y repositorios de M11

<a name="detalle-piv-fig27"></a>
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

**Figura 27.** Entidades persistentes de M11 con todos sus campos y su tipo Java, y las relaciones que derivan de sus claves foráneas. Las clases marcadas con otro módulo pertenecen a ese módulo y solo se referencian por su identificador. Cada entidad tiene su repositorio Spring Data: `AporteRepositorio`, `AporteVersionRepositorio`, `DecisionForoRepositorio`. La nulidad, las claves y las reglas de cada campo están en el [modelo de datos detallado, sección 3](#3-inventario-y-diccionario-físico).

#### 4.12. M12 · Plataforma y continuidad

<a name="detalle-piv-fig28"></a>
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

**Figura 28.** Paquete `comun`, compartido por todos los módulos. Los servicios lanzan `ErrorNegocio` con un `Mensaje` (MSG-01 a MSG-55) y `ManejadorErrores` lo convierte en `RespuestaError` con el estado HTTP del mensaje; ninguna excepción técnica llega a la interfaz. Todo servicio recibe el `Clock` de `RelojConfig`, y las pruebas lo sustituyen con `RELOJ_FIJO`. `SpaConfig` sirve la interfaz web desde el mismo origen que la API. `RestauracionE2eController` solo existe con el perfil `e2e`.

#### 4.13. Tipos de apoyo: enumerados, datos de entrada y vistas

Los diagramas anteriores usan como tipo de atributo, parámetro o retorno varias clases que no son entidades ni servicios. Esta sección las define para que cada firma pueda implementarse tal como aparece. Los enumerados se guardan como texto (`@Enumerated(EnumType.STRING)`) en la columna `VARCHAR` indicada, con su `CHECK` en la migración. Los objetos de valor se guardan en la columna `JSONB` indicada mediante un convertidor de JPA. Los datos de entrada y las vistas son `record` de Java sin persistencia propia.

##### Enumerados

| Tipo | Módulo | Valores | Columna o uso |
| --- | --- | --- | --- |
| `TipoHuerto` | M3 | `TIERRA`, `VERTICAL`, `COLGANTE`, `RECIPIENTES` | `revision_huerto.tipo_huerto` (RV2-04). |
| `TipoCerca` | M3 | `CERCA_VIVA`, `MALLA`, `MADERA`, `SIN_CERCA` | `revision_huerto.tipo_cerca`. Son las opciones que ya ofrece la interfaz de V1. |
| `CausaRetiro` | M3 | `CAMBIO_DATO_REVISADO`, `VALIDACION_REVOCADA` | `publicacion_huerto.causa_retiro`. Se registra al cerrar la publicación abierta. |
| `EstadoSolicitud` | M2 | `PENDIENTE`, `CONFIRMADA`, `RECHAZADA` | `solicitud_vinculo.estado`. |
| `TipoDecisionHito` | M4 | `VERIFICADA`, `OBSERVADA`, `REVOCADA` | `decision_hito.tipo`. |
| `ResultadoControl` | M7 | `CUMPLE`, `NO_CUMPLE`, `PENDIENTE`, `NO_APLICA` | `resultado_item.resultado`. `NO_CUMPLE` y `NO_APLICA` exigen motivo. |
| `FinalidadEspacio` | M9 | `BODEGA`, `SECADO`, `CONSERVACION` | `espacio_bodega.finalidad` (RV2-15). |
| `TipoMovimiento` | M9 | `ENTRADA`, `SALIDA` | `movimiento_bodega.tipo`. |
| `AmbitoPuntaje` | M10 | `PRIVADO_HUERTO`, `PUBLICO`, `PERSONAL` | `ajuste_puntaje.ambito`. |
| `CausaAjuste` | M10 | `RESPALDO_CONFIRMADO`, `RESPALDO_VERIFICADO`, `EVIDENCIA_CORREGIDA`, `RESPALDO_OBSERVADO_MSP`, `VERIFICACION_REVOCADA_MSP` | Causa que recibe `ServicioPuntaje.recalcular`. Las cuatro últimas son las causas públicas de RV2-17.6 que se guardan en `ajuste_puntaje.causa_publica`. La primera solo cambia el tablero privado (RV2-17.2). |
| `EstadoContribucion` | M10 | `PENDIENTE`, `CONFIRMADA`, `RECHAZADA`, `RETIRADA` | Se deriva: `PENDIENTE` si la contribución no tiene decisión, si no el `estado_resultante` de su última `decision_contribucion`. |
| `TipoDecisionForo` | M11 | `APROBADA`, `RECHAZADA`, `RETIRADA` | `decision_foro.tipo`. |
| `EstadoAporte` | M11 | `PENDIENTE`, `PUBLICADA`, `RECHAZADA`, `RETIRADA` | Se deriva de la última `decision_foro` de la versión. Lo consulta el autor (RF-152). |

##### Objetos de valor guardados en JSONB

| Tipo | Módulo | Campos | Columna |
| --- | --- | --- | --- |
| `Caracteristicas` | M3 | `tipoSuelo`, `fuenteAgua`, `tecnicaRiego`, `tipoAbono` (texto) | `revision_huerto.caracteristicas` |
| `Croquis` | M3 | `plantilla` (texto), `partes` (lista de parte con `tipo`, `zonaId`, `x`, `y`, `ancho`, `largo`) | `revision_huerto.croquis` |
| `DatosEtapa` | M7 | `tecnica`, `cuidado`, `duracionMinutos`, `condiciones` (opcionales según la etapa) | `actividad_detalle_version.datos_etapa` |
| `CondicionesDeclaradas` | M9 | `temperatura`, `humedad`, `ventilacion`, `observaciones` (texto, según la finalidad) | `espacio_bodega.condiciones_declaradas` |

##### Datos de entrada

Todas las operaciones que pueden reenviarse incluyen `UUID claveOperacion`, y las que modifican una revisión incluyen `int revisionEsperada` (sección 6.1).

| Tipo | Módulo | Campos | Lo recibe |
| --- | --- | --- | --- |
| `Credenciales` | M1 | `usuario`, `contrasena` | `ServicioSesion.iniciar` |
| `RegistroCuenta` | M1 | `usuario`, `contrasena`, `nombre`, `List<Long> documentosAceptados` | `ServicioCuentas.registrar` |
| `AltaComunidad` | M2 | `nombre`, `descripcion`, `contactoResponsable`, `nombreHuerto`, `provincia`, `parroquia`, `Long liderUsuarioId` | `ServicioComunidades.registrarConHuerto` |
| `DatosIntegrante` | M2 | `comunidadId`, `nombre`, `relacion`, `LocalDate fechaNacimiento`, `genero`, `Long usuarioId` (opcional) | `ServicioComunidades.registrarIntegrante` |
| `DatosFicha` | M3 | `nombre`, `descripcion`, `provincia`, `parroquia`, `direccion`, `latitud`, `longitud`, `zonaHoraria`, `superficieM2`, `TipoHuerto`, `TipoCerca`, `Caracteristicas`, `Croquis` | `ServicioFichaHuerto.guardarCambio` |
| `EnvioFicha` | M3 | `huertoId`, `revisionEsperada`, `List<FotoExpediente> fotos` (`fotoId`, `finalidad`), `subsanaExpedienteId`, `claveOperacion` | `ServicioFichaHuerto.enviar` y `ServicioRevisionInstitucional.recibir` |
| `NuevoCultivo` | M3 | `huertoId`, `plantaId`, `zonaId` | `ServicioCultivos.registrar` |
| `AutorizacionEmitida` | M4 | `usuarioId`, `huertoId`, `referencia`, `LocalDate desde` | `ServicioAutorizacionLider.autorizar` |
| `SolicitudDecision` | M4 | `expedienteId`, `ResultadoDecision resultado` (`VALIDADA` u `OBSERVADA`), `motivo`, `revisionEsperada` | `ServicioRevisionInstitucional.decidir` |
| `SolicitudDecisionHito` | M4 | `expedienteHitoId`, `TipoDecisionHito tipo`, `motivo`, `decisionPreviaId` | `ServicioRevisionInstitucional.decidirHito` |
| `Ambito` | M1 | `huertoId`, `comunidadId`, `ambitoTerritorial` (exactamente uno) | `AutorizacionAmbito.exigir`, `Asignacion.cubre` y `ConsultaAgenda` |
| `NuevaFicha` | M5 | Los campos de contenido de `ficha_catalogo_version`: `nombreComun`, `nombreCientifico`, `familia`, `otrosNombres`, `altitud`, `distribucion`, `ciclo`, `clasificacion`, `descripcion`, `usos`, `advertencias`, `dosificacionEtiqueta`, `fuenteId`, `versionReferencia` | `ServicioCatalogo.incorporar` y `versionar` |
| `RegistroActividad` | M7 | `huertoId`, `Etapa etapa`, `cultivoId`, `zonaId`, `Instant fechaHecho`, `descripcion`, `parteCosechada`, `DatosEtapa`, `Long fotoId`, `List<VinculoSolicitado> antecedentes`, `claveOperacion` | `ServicioActividades.registrar` |
| `CorreccionActividad` | M7 | `actividadId`, `int versionEsperada`, los campos corregibles de `RegistroActividad`, `motivo`, `claveOperacion` | `ServicioActividades.corregir` |
| `Archivo` | M5, M7 | `nombre`, `tipoMime`, `long tamanoBytes`, `InputStream contenido` | Carga de foto de planta, foto de evidencia y clip |
| `NuevaLabor` | M8 | `huertoId`, `Etapa labor`, `LocalDate fechaPrevista` | `ServicioAgenda.programar` |
| `NuevoEspacio` | M9 | `huertoId`, `codigo`, `nombre`, `FinalidadEspacio`, `ubicacion`, `CondicionesDeclaradas` | `ServicioBodega.registrarEspacio` |
| `NuevoLote` | M9 | `referencia`, `cosechaVersionId`, `fichaVersionId`, `BigDecimal pesoInicial`, `unidad`, `LocalDate empaquetadoFecha`, `LocalDate caducidadFecha` | `ServicioBodega.registrarLote` |
| `SolicitudMovimiento` | M9 | `recursoId`, `TipoMovimiento tipo`, `BigDecimal cantidad`, `unidad`, `claveOperacion` | `ServicioBodega.registrarMovimiento` |
| `Respuesta` | M10 | `List<String> opcionesElegidas` | `ServicioMisiones.responder` |
| `NuevoAporte` | M11 | `comunidadId`, `Long temaId` (nulo para un tema nuevo), `titulo`, `contenido` | `ServicioForo.proponer` |
| `EdicionAporte` | M11 | `titulo`, `contenido`, `int versionEsperada` | `ServicioForo.editar` |
| `DecisionSolicitada` | M11 | `TipoDecisionForo tipo` (`APROBADA` o `RECHAZADA`), `motivo` | `ServicioForo.decidir` |
| `RetiroForo` | M11 | `motivo`, `reglaAplicada` | `ServicioForo.retirar` |
| `Rango` | M7 | `long inicio`, `long fin` (bytes, de la cabecera `Range`) | `ServicioEvidencias.entregar` |
| `Pagina` | M6, M11 | `int numero`, `int tamano` (máximo 50) | Consultas públicas paginadas |

##### Vistas y resultados

| Tipo | Módulo | Contenido | Lo devuelve |
| --- | --- | --- | --- |
| `ContextoSesion` | M1 | `usuarioId`, `nombre`, `List<Asignacion> asignacionesVigentes`, `List<DocumentoVersion> pendientesDeAceptar` | `ServicioSesion.iniciar` |
| `Sesion` | M1 | Identificador de la sesión de servidor de V1 | `ServicioSesion.cerrar` |
| `ExpedienteVista` | M4 | Expediente, revisión enviada, fotos, decisiones previas y diferencias con la revisión validada anterior | `ServicioRevisionInstitucional.consultar` |
| `LeccionVista` | M5 | `leccionId`, `titulo`, `contenido`, `version`, `List<Fuente> fuentes` | `ServicioAprender.lecciones` |
| `ResultadoRegistro` | M7 | `ActividadVersion version`, `CondicionLunar condicion`, `List<ResultadoItem> controlesPendientes` | `ServicioActividades.registrar` |
| `Contenido` | M7 | `tipoMime`, `long tamanoTotal`, `Rango rango`, `InputStream datos` | `ServicioEvidencias.entregar` |
| `Calendario` | M7 | `List<DiaLunar>` con `fecha`, `FaseLunar fase` y labores recomendadas | `ServicioCalendario.calendario` |
| `Aviso` | M8 | `laborId`, `Etapa labor`, `LocalDate fechaPrevista`, `huertoId` | `ServicioAvisos.avisosDe` |
| `Etiqueta` | M9 | Referencia del lote, nombre común y científico, fecha de empaquetado, caducidad, advertencias y dosificación de la ficha | `ServicioBodega.etiqueta` |
| `Retroalimentacion` | M10 | `boolean correcta`, `explicacion`, `leccionId` | `ServicioMisiones.responder` |
| `Tablero` | M10 | Hitos del huerto con estado (`REPORTADO`, `VERIFICADO`, `PENDIENTE`), puntos privados, objetivo de la campaña y pasos siguientes | `ServicioPuntaje.tableroPrivado` |
| `RetoVista` | M10 | `record` de V1 con huerto, comunidad, reto, explicación, fuente, alcance, `Insignia` (nombre y `Sustento`: siembra, planta, zona, fecha local, foto, fase y condición) y mensaje | `ServicioRetos.insigniaDocumentacionLunar` |

##### Componentes técnicos y repositorios

| Tipo | Módulo | Responsabilidad |
| --- | --- | --- |
| `PoliticaReintentos` | M1 | Nueva en V2. Cuenta los intentos fallidos de inicio de sesión por usuario y exige una espera creciente antes del siguiente intento. |
| `ValidadorImagen` | M7 | Comprueba tipo MIME, tamaño y huella antes de guardar una foto (V1). |
| `FuenteFaseLunar` | M7 | Interfaz de V1 con `eventosEntre(Instant desde, Instant hasta) List<EventoFase>`: entrega los cambios de fase de un periodo. Su implementación es `EfemeridesSuncalc`. La usan `ServicioFaseLunar` y `ServicioCalendario`. |
| `*Repositorio` | Todos | Interfaz Spring Data `JpaRepository<Entidad, Long>` de cada entidad, nombrada en el pie de cada diagrama de entidades. |

### 5. Diagramas de secuencia de los cinco flujos principales

Los cinco flujos cubren la publicación del huerto, el registro de la práctica agrícola, el juego, la bodega y el foro. Cada uno muestra la autorización, la transacción y los rechazos con su mensaje.

#### 5.1. Enviar, validar y publicar la ficha del huerto

<a name="detalle-piv-fig29"></a>
```mermaid
sequenceDiagram
    actor L as Líder
    actor R as Representante MSP
    participant W as Interfaz web
    participant FH as ServicioFichaHuerto
    participant RI as ServicioRevisionInstitucional
    participant EP as ServicioVisibilidadPublica
    participant AA as AutorizacionAmbito
    participant DB as PostgreSQL

    L->>W: Enviar ficha con respaldos
    W->>FH: POST /api/huertos/:id/expedientes (revisionEsperada, fotos, claveOperacion)
    FH->>AA: exigir(LIDERAZGO, huerto)
    FH->>DB: bloquear huerto y releer revisión vigente
    alt revisión distinta de la esperada
        FH-->>W: 409 MSG-34
    else datos o respaldos incompletos
        FH-->>W: 422 MSG-04 o MSG-21
    else válido
        FH->>RI: recibir(envío)
        RI->>DB: INSERT expediente_huerto y fotos
        FH-->>W: 201 EN_REVISION
    end
    Note over L,W: El líder sigue gestionando el huerto en privado (RF-086)

    R->>W: Abrir expediente desde la bandeja
    W->>RI: GET /api/msp/expedientes/:id
    RI->>AA: exigir(REVISION_MSP, territorio del huerto)
    RI->>DB: leer revisión y respaldos, registrar acceso (RF-036)
    R->>W: Validar u observar
    W->>RI: POST /api/msp/expedientes/:id/decisiones (resultado, motivo, revisionEsperada)
    RI->>DB: bloquear huerto y releer revisión vigente
    alt revisión superada o expediente ya decidido
        RI-->>W: 409 MSG-34
    else válido
        RI->>DB: INSERT decision_msp
        RI-->>W: 201 VALIDADO u OBSERVADO (MSG-33 al líder)
    end

    L->>W: Confirmar publicación
    W->>FH: POST /api/huertos/:id/publicacion (revisionEsperada)
    FH->>RI: validacionVigente(revisión)
    alt sin validación vigente
        FH-->>W: 409 MSG-32
    else validada y con ubicación apta
        FH->>EP: abrir(revisión, validación)
        EP->>DB: INSERT publicacion_huerto
        FH-->>W: 200 PUBLICADO
    end
```

**Figura 29.** Flujo de la ficha: RF-090, RF-036, RF-091, RF-092, RF-095, RF-015 y RF-142; HU-047 a HU-049 y HU-005. Si se revoca la validación (RF-146) o cambia un dato revisado (RF-093), `ServicioVisibilidadPublica.cerrar` se ejecuta en la misma transacción que registra ese hecho. El huerto desaparece de mapa, ficha, 3D, galería y ranking, y el líder conserva su gestión.

#### 5.2. Registrar una actividad con evidencia y condición lunar

<a name="detalle-piv-fig30"></a>
```mermaid
sequenceDiagram
    actor L as Líder
    participant W as Interfaz web
    participant SA as ServicioActividades
    participant AA as AutorizacionAmbito
    participant SE as ServicioEvidencias
    participant EL as EvaluadorLunar
    participant DB as PostgreSQL

    L->>W: Completar etapa, fecha, foto y datos
    W->>W: generar claveOperacion y conservar lo ingresado
    W->>SA: POST /api/huertos/:id/actividades (multipart)
    SA->>DB: buscar actividad por claveOperacion
    alt misma clave y misma huella
        SA-->>W: 200 resultado original (RF-039)
    else misma clave y otros datos
        SA-->>W: 409 MSG-24 (RF-119)
    else operación nueva
        SA->>AA: exigir(LIDERAZGO, huerto del cultivo)
        alt cultivo de otro huerto o fecha futura
            SA-->>W: 422 MSG-19 o MSG-08
        else válido
            SA->>SE: guardarFoto(archivo)
            alt foto no admitida
                SE-->>W: 422 MSG-07 (se conservan los datos)
            else foto válida
                SA->>EL: evaluar(etapa, instante, zona, parte)
                EL-->>SA: CONFORME, NO_CONFORME, PENDIENTE o NO_APLICA
                SA->>DB: INSERT actividad, versión, detalle, foto y evaluación
                SA-->>W: 201 con resultado lunar (MSG-15 a MSG-17 o MSG-51 a MSG-53)
            end
        end
    end
    Note over W,SA: Si se pierde la respuesta, la interfaz muestra MSG-44 y reintenta con la misma clave (RF-134)
```

**Figura 30.** Registro de un hecho: RF-037 a RF-040, RF-044 a RF-047, RF-096 a RF-098, RF-133, RF-134 y RF-140; HU-014, HU-029 y HU-030. Un hecho con evaluación no conforme se conserva igual en la bitácora (RF-133).

#### 5.3. Confirmar un hito, verificarlo y reflejarlo en el ranking

<a name="detalle-piv-fig31"></a>
```mermaid
sequenceDiagram
    actor L as Líder
    actor R as Representante MSP
    participant SP as ServicioPuntaje
    participant CR as ConsultaRespaldos
    participant RI as ServicioRevisionInstitucional
    participant EP as ServicioVisibilidadPublica
    participant DB as PostgreSQL

    L->>SP: POST /api/hitos/:id/respaldos/:rid/confirmacion
    SP->>CR: revisiones vigentes y checklist del respaldo
    alt hay controles pendientes o incumplidos
        SP-->>L: 422 MSG-38 (RF-143)
    else controles cumplidos
        SP->>DB: INSERT confirmacion_respaldo y ajuste privado
        SP-->>L: 201 MSG-39 · puntaje privado +20
    end
    R->>RI: POST /api/msp/expedientes-hito/:id/decisiones (VERIFICADO)
    RI->>DB: bloquear hito y comprobar versión del respaldo
    alt respaldo cambió
        RI-->>R: 409 MSG-34
    else vigente
        RI->>DB: INSERT decision_hito y decision_respaldo
        RI--)SP: evento DecisionHitoRegistrada(hito, VERIFICADO)
        SP->>EP: esPublico(huerto)
        alt huerto publicado
            SP->>DB: INSERT ajuste público «Respaldo verificado»
        else no publicado
            SP->>DB: sin ajuste público
        end
    end
    Note over SP: Si después se corrige la foto del único respaldo, recalcular deja el hito en cero en ambas vistas hasta una nueva confirmación y verificación (Anexo C, sección 2.1)
```

**Figura 31.** Juego y verificación: RF-070, RF-094, RF-113, RF-128, RF-143, RF-145, RF-150 y RF-159; HU-035, HU-052 y HU-068. `ServicioRevisionInstitucional` no llama a juego: publica `DecisionHitoRegistrada` y `ServicioPuntaje` lo escucha para recalcular, así M4 no depende de M10. El caso numérico de referencia es el del Anexo C, sección 2.1: de 10/10 pasa a 30/10 al confirmar, a 30/30 al verificar y vuelve a 10/10 tras la corrección.

#### 5.4. Empaquetar un lote y registrar una salida de bodega

<a name="detalle-piv-fig32"></a>
```mermaid
sequenceDiagram
    actor L as Líder
    participant SA as ServicioActividades
    participant SB as ServicioBodega
    participant CC as ConsultaCatalogo
    participant DB as PostgreSQL

    L->>SA: Registrar empaquetado (cosecha de origen, peso, fechas)
    SA->>DB: INSERT actividad EMPAQUETADO con foto
    SA->>SB: registrarLote(versión de empaquetado, datos)
    SB->>CC: fichaVigente(planta del cultivo)
    SB->>DB: INSERT lote y movimiento de ENTRADA
    SB-->>L: Lote con etiqueta y procedencia (RF-055, RF-103)

    L->>SB: POST /api/huertos/:id/movimientos (SALIDA, cantidad, unidad, claveOperacion)
    SB->>DB: bloquear recurso
    alt clave ya confirmada
        SB-->>L: 200 movimiento original (RF-147)
    else unidad distinta o cantidad no positiva
        SB-->>L: 422 MSG-55 o MSG-37
    else supera existencias
        SB-->>L: 409 MSG-35 (RF-104)
    else válido
        SB->>DB: INSERT movimiento SALIDA
        SB-->>L: 201 existencias actualizadas
    end
```

**Figura 32.** Bodega: RF-055, RF-062 a RF-064, RF-103, RF-104, RF-124 y RF-147; HU-060 a HU-063. El bloqueo del recurso evita que dos salidas simultáneas dejen existencias negativas.

#### 5.5. Proponer, aprobar y retirar un aporte del foro

<a name="detalle-piv-fig33"></a>
```mermaid
sequenceDiagram
    actor P as Participante
    actor L as Líder de su comunidad
    actor M as Moderador
    participant SF as ServicioForo
    participant AA as AutorizacionAmbito
    participant SC as ServicioCuentas
    participant DB as PostgreSQL

    P->>SF: POST /api/foro/temas (título, contenido)
    SF->>AA: exigirPertenencia(comunidad)
    SF->>SC: aceptacionPendiente(REGLAS_FORO)
    alt reglas no aceptadas en su versión vigente
        SF-->>P: 403 MSG-45
    else habilitado
        SF->>DB: INSERT aporte y versión PENDIENTE
        SF-->>P: 201 MSG-40
    end
    L->>SF: POST /api/foro/aportes/:id/decision (aprobar o rechazar, motivo)
    SF->>AA: exigir(LIDERAZGO, comunidad autora)
    alt rechazo
        SF->>DB: INSERT decision_foro con motivo
        SF-->>P: MSG-46 con el motivo
    else aprobación
        SF->>DB: INSERT decision_foro y fijar versión publicada
    end
    M->>SF: POST /api/foro/aportes/:id/retiro (regla, motivo)
    SF->>AA: exigir(MODERACION, ámbito)
    SF->>DB: INSERT decision_foro RETIRO y marcar retirado
    Note over SF,DB: Las respuestas del tema retirado salen de la consulta pública (RV2-20.4)
```

**Figura 33.** Foro: RF-077, RF-079, RF-080, RF-081, RF-115, RF-139, RF-152 y RF-158; HU-038, HU-039 y HU-075.

### 6. Contrato de la API

#### 6.1. Convenciones

| Aspecto | Regla |
| --- | --- |
| Autenticación | Sesión de servidor de V1 (`/api/sesion`). Las mutaciones exigen la protección de solicitud de V1. Si la sesión no es válida se responde MSG-26 o MSG-02. |
| Autorización | Cada operación exige permiso y ámbito vigentes. Fuera de ámbito se responde `403` con MSG-47, o MSG-03 si se intenta modificar un huerto ajeno. |
| Concurrencia | Las mutaciones sobre revisiones envían `revisionEsperada`. Si no coincide con la vigente se responde `409` con MSG-25, MSG-34 o MSG-50, según el recurso. |
| Reintentos | Las operaciones que pueden reenviarse llevan `claveOperacion`. Un reenvío idéntico responde con el resultado original. La misma clave con otros datos responde `409` MSG-24. |
| Errores | Estructura `RespuestaError` de V1: código de mensaje, texto y campo. `422` para validación y `404` MSG-14 para un huerto no público. |
| Consulta pública | Las rutas bajo `/api/publico/` no exigen sesión y devuelven solo proyecciones públicas. |

#### 6.2. Rutas por módulo

| Módulo | Método y ruta | Perfil y ámbito | Requisitos |
| --- | --- | --- | --- |
| M1 | `POST/GET/DELETE /api/sesion` | Cualquiera | RF-029 a RF-031 (V1) |
| M1 | `GET /api/documentos/vigentes` · `POST /api/cuentas` · `POST /api/cuentas/yo/aceptaciones` | Visitante; cuenta propia | RF-087 a RF-089, RF-125 |
| M2 | `POST /api/comunidades` · `PUT /api/comunidades/{id}` | `ALTA_COMUNIDAD`; `LIDERAZGO` | RF-013, RF-014 |
| M2 | `GET/POST /api/comunidades/{id}/integrantes` · `PUT /api/integrantes/{id}` · `POST /api/integrantes/{id}/baja` | `LIDERAZGO` comunidad | RF-018 a RF-020 |
| M2 | `POST /api/comunidades/{id}/solicitudes` · `POST /api/solicitudes/{id}/decision` | Participante; `LIDERAZGO` | RF-122, RF-035 |
| M3 | `GET /api/huertos/{id}` · `PUT /api/huertos/{id}/ficha` | `LIDERAZGO` | RF-004, RF-011, RF-012, RF-016, RF-017, RF-086 |
| M3 | `POST /api/huertos/{id}/expedientes` · `POST /api/huertos/{id}/publicacion` | `LIDERAZGO` | RF-015, RF-090, RF-135, RF-142 |
| M3 | `GET/POST /api/huertos/{id}/cultivos` · `PATCH /api/cultivos/{id}/estado` | `LIDERAZGO` | RF-025 a RF-027, RF-132, RF-141 |
| M4 | `POST /api/msp/asignaciones` · `POST /api/msp/asignaciones/{id}/revocacion` | `REVISION_MSP` | RF-033, RF-034 |
| M4 | `GET /api/msp/expedientes` · `GET /api/msp/expedientes/{id}` · `POST /api/msp/expedientes/{id}/decisiones` · `POST /api/msp/huertos/{id}/revocacion` | `REVISION_MSP` | RF-036, RF-091 a RF-093, RF-095, RF-146 |
| M4 | `GET /api/msp/hitos` · `POST /api/msp/expedientes-hito/{id}/decisiones` | `REVISION_MSP` | RF-094, RF-150 |
| M5 | `GET /api/publico/catalogo-plantas` · `POST/PUT /api/msp/fichas` · `POST /api/msp/fichas/{codigo}/desactivacion` | Público; `CATALOGO_MSP` | RF-024, RF-105 a RF-107, RF-118 |
| M5 | `GET/POST /api/huertos/{id}/plantas` · `PUT /api/plantas/{id}/foto` · `GET /api/publico/lecciones` · `GET /api/publico/fuentes` | `LIDERAZGO`; público | RF-021 a RF-023, RF-108, RF-109, RF-129, RF-130 |
| M6 | `GET /api/publico/huertos` · `/{id}` · `/{id}/galeria` | Visitante | RF-001 a RF-003, RF-007 a RF-009, RF-057, RF-131, RF-151 |
| M7 | `POST /api/huertos/{id}/actividades` · `POST /api/actividades/{id}/correcciones` · `GET /api/actividades/{id}/revisiones` · `GET /api/cultivos/{id}/bitacora` | `LIDERAZGO` | RF-028, RF-037 a RF-054, RF-096 a RF-102, RF-119 a RF-121, RF-133, RF-134, RF-140, RF-156, RF-157, RF-160 |
| M7 | `PUT /api/actividades/{id}/checklist` · `POST /api/actividades/{id}/clip` · `GET /api/clips/{id}` · `GET /api/fotos/{id}` · `PUT /api/fotos/{id}/publicacion` | `LIDERAZGO`; según visibilidad | RF-038, RF-058, RF-099, RF-100, RF-127 |
| M7 | `GET /api/publico/calendario-lunar` · `GET /api/huertos/{id}/calendario-hechos` | Público; `LIDERAZGO` | RF-056, RF-084, RF-085, RF-117 |
| M8 | `GET/POST /api/huertos/{id}/agenda` · `PUT /api/agenda/{id}` · `GET /api/avisos` | `LIDERAZGO` | RF-083, RF-144 |
| M9 | `GET/POST /api/huertos/{id}/espacios` · `POST /api/huertos/{id}/recursos` · `POST /api/huertos/{id}/movimientos` · `GET /api/huertos/{id}/lotes` · `GET /api/lotes/{id}/etiqueta` | `LIDERAZGO` | RF-055, RF-059 a RF-065, RF-103, RF-104, RF-124, RF-147 |
| M10 | `GET /api/publico/campanas/vigente` · `POST /api/misiones/{id}/inicio` · `POST /api/misiones/{id}/respuesta` | Participante | RF-069, RF-110, RF-111, RF-136, RF-153 |
| M10 | `POST /api/hitos/{id}/respaldos/{rid}/confirmacion` · `POST /api/hitos/{id}/contribuciones` · `GET /api/huertos/{id}/tablero` · `GET /api/yo/progreso` | `LIDERAZGO`; participante | RF-070 a RF-072, RF-075, RF-123, RF-138, RF-143, RF-145, RF-148, RF-149, RF-155, RF-159 |
| M10 | `GET /api/publico/ranking` · `GET /api/publico/huertos/{id}/reto` (V1) | Visitante | RF-066 a RF-068, RF-073, RF-074, RF-112 a RF-114, RF-128, RF-137, RF-154 |
| M11 | `GET /api/publico/foro` · `POST /api/foro/temas` · `POST /api/foro/temas/{id}/respuestas` · `PUT /api/foro/aportes/{id}` · `GET /api/foro/pendientes` · `POST /api/foro/aportes/{id}/decision` · `POST /api/foro/aportes/{id}/retiro` | Visitante; participante; `LIDERAZGO`; `MODERACION` | RF-076 a RF-082, RF-115, RF-139, RF-152, RF-158 |

Las rutas `PaginaMapa` y `Recorrido3D` de la interfaz cubren RF-002, RF-005, RF-006, RF-008 y RF-010 sin rutas propias en el servidor. RF-116 corresponde al nombre del producto en la interfaz, y RF-126 a las migraciones Flyway V5 a V11.

#### 6.3. Cuerpos y respuestas del flujo de ficha

| Operación | Cuerpo | Respuesta correcta | Respuestas de rechazo |
| --- | --- | --- | --- |
| `PUT /api/huertos/{id}/ficha` | `revisionEsperada`, datos de ficha y croquis | `200` con la revisión nueva, estado `BORRADOR` y aviso de retiro si el huerto estaba publicado | `409` MSG-25, `422` MSG-04, MSG-05 o MSG-06, `403` MSG-03 |
| `POST /api/huertos/{id}/expedientes` | `revisionEsperada`, `fotos[] {fotoId, finalidad}`, `claveOperacion`, `subsanaExpedienteId?` | `201` con el expediente y estado `EN_REVISION` | `409` MSG-34, MSG-24 o expediente abierto; `422` MSG-04 o MSG-21 |
| `POST /api/msp/expedientes/{id}/decisiones` | `resultado` (`VALIDADA` u `OBSERVADA`), `motivo?`, `revisionEsperada` | `201` con la decisión | `409` MSG-34, `422` MSG-04, `403` MSG-47 |
| `POST /api/huertos/{id}/publicacion` | `revisionEsperada` | `200` con estado `PUBLICADO` | `409` MSG-32, `422` MSG-21 o MSG-06 |
| `POST /api/msp/huertos/{id}/revocacion` | `validacionEsperada`, `motivo` | `201` con la revocación y estado `REVOCADO` | `409` MSG-34, `422` MSG-04, `403` MSG-47 |

### 7. Trazabilidad y cobertura de requisitos

#### 7.1. Cómo se mide la cobertura

Un RF está **cubierto por el diseño** cuando cumple tres condiciones:

1. tiene un módulo y una clase responsable;
2. una operación de esa clase o una ruta de la API lo ejecuta;
3. sus historias de usuario quedan alcanzables a través de él.

Esta medida es documental: la ejecución real se registrará con los casos P-V2 sobre el candidato de V2.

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

**Lectura.** Los 160 RF de la ERS 2.2 tienen clase y operación responsables, así que la cobertura del diseño es del **100 %**. Las 89 historias funcionales quedan alcanzadas mediante sus RF. Las reglas de dominio que fijan ese comportamiento están en la [línea base, sección 3.4](#34-reglas-de-dominio-aplicadas-en-el-diseño); las que el piloto podría afinar quedan en datos versionados o en reglas intercambiables.

#### 7.2. Historias de calidad y requisitos de calidad

El Anexo B define 24 identificadores RC-I2: RC-I2-01 es el criterio de salida de completitud y RC-I2-02 a RC-I2-24 son los 23 requisitos de calidad. Las 21 historias de calidad trazan 20 de ellos. RC-I2-02 (correctitud), RC-I2-03 (pertinencia) y RC-I2-06 (aprendizaje e involucramiento) se trazan desde las historias funcionales del Anexo A, porque se comprueban dentro de cada recorrido funcional. RC-I2-01 se comprueba al cierre, cuando cada recorrido aprobado tiene historia, criterio y caso ejecutado; en el diseño lo sostiene la matriz de la [sección 7.3](#73-matriz-completa-de-requisitos-funcionales). Cada RC pertenece a una subcaracterística de ISO/IEC 25010:2023. La prioridad de cada característica y su telaraña están en la [línea base, sección 1.4.1](#141-prioridad-de-las-características-escala-de-1-a-5), y la táctica de cada subcaracterística en la [arquitectura detallada, sección 7.1](#71-prioridad-iso-25010-y-tácticas-de-arquitectura). Los mecanismos de arquitectura de cada RC están en la [arquitectura detallada, sección 7](#7-calidad-y-estrategia-de-verificación). En el diseño de clases se reflejan así:

| RC | Subcaracterística ISO/IEC 25010 | Mecanismo en el diseño de clases |
| --- | --- | --- |
| RC-I2-08 y RC-I2-14 | Protección contra errores de usuario · Integridad | `claveOperacion`, `revisionEsperada` y bloqueos dentro de los servicios (Figuras 29, 30 y 32). |
| RC-I2-13 y RC-I2-15 | Confidencialidad · Autenticidad · Resistencia | `AutorizacionAmbito` en cada servicio, y `PoliticaReintentos` para el inicio de sesión. |
| RC-I2-16 | Responsabilidad y rendición de cuentas | Las decisiones, confirmaciones y movimientos guardan actor, asignación e instante. |
| RC-I2-17 | Modularidad · Reusabilidad | Vista de módulos sin ciclos y servicios públicos entre módulos (sección 1). |
| RC-I2-19 | Facilidad de modificar | Recompensas como datos de `MisionCampana` versionados por campaña. |
| RC-I2-20 | Capacidad para ser probado | `Clock` y `CalculadoraFase` inyectados (`RELOJ_FIJO`, `CalendarioControladoCalT`). |
| RC-I2-24 | Restricción operativa · Advertencia de peligro | Contenido medicinal de solo lectura y atribuido en `FichaCatalogoVersion`. |

| Historia de calidad | Requisitos que traza |
| --- | --- |
| HU-Q-01 · Consultar datos con tiempo acotado | RC-I2-04 |
| HU-Q-02 · Abrir el huerto 3D desde el celular | RC-I2-04 |
| HU-Q-03 · Completar recorridos repetibles | RC-I2-10 |
| HU-Q-04 · Acceder durante la evaluación | RC-I2-11 |
| HU-Q-05 · Recuperar datos y evidencias | RC-I2-12 |
| HU-Q-06 · Operar la web con teclado | RC-I2-07, RC-I2-09 |
| HU-Q-07 · Recuperar un envío con problemas | RC-I2-08 |
| HU-Q-08 · Comprobar el alcance de mis permisos | RF-003, RF-032, RC-I2-13, RC-I2-15 |
| HU-Q-09 · Verificar la integridad de un cambio | RC-I2-14, RC-I2-16 |
| HU-Q-10 · Comprobar las dependencias del diseño | RC-I2-17 |
| HU-Q-11 · Diagnosticar una incidencia de V2 | RC-I2-18 |
| HU-Q-12 · Modificar una recompensa sin alterar el historial | RC-I2-19 |
| HU-Q-13 · Reproducir el resultado de una prueba | RC-I2-20 |
| HU-Q-14 · Usar la web en los dispositivos previstos | RC-I2-21 |
| HU-Q-15 · Mantener capacidad al ampliar recursos | RC-I2-22 |
| HU-Q-16 · Reproducir la instalación | RF-126, RC-I2-23 |
| HU-Q-17 · Consultar contenido educativo atribuible | RF-023, RC-I2-24 |
| HU-Q-18 · Evaluar con datos de demostración aislados |  |
| HU-Q-19 · Leer las vistas con diferentes perfiles de pantalla | RC-I2-09, RC-I2-21 |
| HU-Q-20 · Usar controles táctiles o con ratón | RF-008, RC-I2-07, RC-I2-21 |
| HU-Q-21 · Cargar el ranking en el entorno de referencia | RC-I2-05 |

HU-Q-18 no lista requisitos en el Anexo A. Se cubre con RT-V2-01 de la ERS, sección 8: datos ficticios identificados y conjunto de demostración aislado (AD-V2-12).

#### 7.3. Matriz completa de requisitos funcionales

| RF | Obligación | Módulo | Clase responsable | Historias |
| --- | --- | --- | --- | --- |
| RF-001 | Mostrar los huertos publicados | M6 | `ServicioConsultaPublica` | HU-010 |
| RF-002 | Abrir la ficha desde el mapa | M6 | `PaginaMapa (web)` | HU-011 |
| RF-003 | Restringir la consulta pública de un huerto privado | M6 | `ServicioConsultaPublica` | HU-011, HU-055, HU-Q-08 |
| RF-004 | Bloquear la publicación sin ubicación | M3 | `ServicioFichaHuerto` | HU-005 |
| RF-005 | Mostrar el mapa sin huertos | M6 | `PaginaMapa (web)` | HU-010 |
| RF-006 | Ofrecer la lista cuando falle el mapa | M6 | `PaginaMapa (web)` | HU-010 |
| RF-007 | Representar la distribución del huerto | M6 | `ServicioConsultaPublica` | HU-012 |
| RF-008 | Explorar el huerto virtual | M6 | `Recorrido3D (web)` | HU-012, HU-Q-20 |
| RF-009 | Consultar cultivos por zona | M6 | `ServicioConsultaPublica` | HU-013 |
| RF-010 | Ofrecer consulta sin escena disponible | M6 | `Recorrido3D (web)` | HU-012 |
| RF-011 | Configurar la estructura del huerto | M3 | `ServicioFichaHuerto` | HU-012, HU-025 |
| RF-012 | Proteger zonas con cultivos asociados | M3 | `ServicioFichaHuerto` | HU-025 |
| RF-013 | Registrar una comunidad y su huerto | M2 | `ServicioComunidades` | HU-023 |
| RF-014 | Actualizar la ficha de la comunidad | M2 | `ServicioComunidades` | HU-083 |
| RF-015 | Publicar la ficha validada del huerto | M3 | `ServicioFichaHuerto` | HU-005 |
| RF-016 | Rechazar datos inválidos del huerto | M3 | `ServicioFichaHuerto` | HU-003, HU-004 |
| RF-017 | Guardar características del huerto | M3 | `ServicioFichaHuerto` | HU-003, HU-004 |
| RF-018 | Registrar un integrante de la comunidad | M2 | `ServicioComunidades` | HU-024 |
| RF-019 | Actualizar datos de un integrante | M2 | `ServicioComunidades` | HU-045 |
| RF-020 | Finalizar una pertenencia | M2 | `ServicioComunidades` | HU-046 |
| RF-021 | Vincular una ficha institucional al huerto | M5 | `ServicioPlantas` | HU-006, HU-028 |
| RF-022 | Cambiar la fotografía propia de una especie | M5 | `ServicioPlantas` | HU-007 |
| RF-023 | Impedir al líder editar contenido institucional | M5 | `ServicioPlantas` | HU-006, HU-007, HU-Q-17 |
| RF-024 | Mostrar datos educativos atribuidos | M5 | `ServicioCatalogo` | HU-011 |
| RF-025 | Registrar un cultivo en su zona | M3 | `ServicioCultivos` | HU-008 |
| RF-026 | Actualizar el estado informado de un cultivo | M3 | `ServicioCultivos` | HU-009 |
| RF-027 | Impedir asociaciones de cultivo fuera del huerto | M3 | `ServicioCultivos` | HU-008 |
| RF-028 | Atribuir la participación en una actividad | M7 | `ServicioActividades` | HU-035 |
| RF-029 | Iniciar una sesión autorizada | M1 | `ServicioSesion` | HU-001 |
| RF-030 | Rechazar credenciales no admitidas | M1 | `ServicioSesion` | HU-001 |
| RF-031 | Invalidar la sesión al salir | M1 | `ServicioSesion` | HU-002 |
| RF-032 | Aplicar el permiso por operación y ámbito | M1 | `AutorizacionAmbito` | HU-016, HU-026, HU-041, HU-Q-08 |
| RF-033 | Registrar la autorización del líder | M4 | `ServicioAutorizacionLider` | HU-022 |
| RF-034 | Revocar una asignación de liderazgo | M4 | `ServicioAutorizacionLider` | HU-022, HU-089 |
| RF-035 | Confirmar la pertenencia de un participante | M2 | `ServicioComunidades` | HU-044 |
| RF-036 | Consultar un expediente institucional | M4 | `ServicioRevisionInstitucional` | HU-026 |
| RF-037 | Registrar una siembra con evidencia | M7 | `ServicioActividades` | HU-014 |
| RF-038 | Rechazar una fotografía de actividad inválida | M7 | `ServicioEvidencias` | HU-014, HU-016, HU-029 |
| RF-039 | Reconocer un reenvío idéntico | M7 | `ServicioActividades` | HU-014, HU-016 |
| RF-040 | Conservar el último registro completo si falla el guardado | M7 | `ServicioActividades` | HU-014 |
| RF-041 | Consultar la bitácora del huerto | M7 | `ServicioActividades` | HU-017 |
| RF-042 | Crear una revisión al corregir un hecho | M7 | `ServicioActividades` | HU-016 |
| RF-043 | Rechazar una corrección sin motivo | M7 | `ServicioActividades` | HU-016 |
| RF-044 | Determinar la fase del hecho | M7 | `EvaluadorLunar` | HU-015 |
| RF-045 | Explicar el resultado lunar | M7 | `EvaluadorLunar` | HU-015 |
| RF-046 | Reevaluar una actividad corregida | M7 | `EvaluadorLunar` | HU-015, HU-016, HU-066 |
| RF-047 | Evaluar las condiciones aplicables a la labor | M7 | `EvaluadorLunar` | HU-015, HU-030, HU-031 |
| RF-048 | Registrar la preparación del espacio | M7 | `ServicioActividades` | HU-029 |
| RF-049 | Documentar el ritual y la técnica de siembra | M7 | `ServicioActividades` | HU-014 |
| RF-050 | Registrar señalética del cultivo | M7 | `ServicioActividades` | HU-012, HU-042 |
| RF-051 | Registrar un cuidado del cultivo | M7 | `ServicioActividades` | HU-076 |
| RF-052 | Documentar el baño previo del cultivo | M7 | `ServicioActividades` | HU-077 |
| RF-053 | Registrar la cosecha del cultivo | M7 | `ServicioActividades` | HU-030 |
| RF-054 | Registrar la limpieza de la cosecha | M7 | `ServicioActividades` | HU-079 |
| RF-055 | Registrar un lote empacado | M9 | `ServicioBodega` | HU-081 |
| RF-056 | Consultar el calendario de hechos | M7 | `ServicioActividades` | HU-032 |
| RF-057 | Consultar la historia visual publicada | M7 | `ServicioEvidencias` | HU-055 |
| RF-058 | Adjuntar un clip a una actividad | M7 | `ServicioEvidencias` | HU-057 |
| RF-059 | Registrar un espacio de bodega | M9 | `ServicioBodega` | HU-033 |
| RF-060 | Registrar un recurso almacenado | M9 | `ServicioBodega` | HU-060 |
| RF-061 | Registrar condiciones declaradas del espacio | M9 | `ServicioBodega` | HU-033 |
| RF-062 | Asignar un lote a su ubicación | M9 | `ServicioBodega` | HU-062 |
| RF-063 | Mostrar existencias por unidad | M9 | `ServicioBodega` | HU-061 |
| RF-064 | Registrar un movimiento de bodega | M9 | `ServicioBodega` | HU-061 |
| RF-065 | Mostrar la caducidad informada del lote | M9 | `ServicioBodega` | HU-063 |
| RF-066 | Mostrar el reto Documentación lunar | M10 | `ServicioRetos` | HU-018 |
| RF-067 | Mostrar la insignia comunitaria heredada | M10 | `ServicioRetos` | HU-018 |
| RF-068 | Actualizar la vigencia de la insignia heredada | M10 | `ServicioRetos` | HU-018 |
| RF-069 | Presentar las condiciones de una misión | M10 | `ServicioMisiones` | HU-028, HU-034 |
| RF-070 | Reflejar el puntaje reportado por huerto | M10 | `ServicioPuntaje` | HU-035, HU-066, HU-087 |
| RF-071 | Determinar el nivel del participante | M10 | `ServicioProgreso` | HU-037 |
| RF-072 | Reconocer un talento del participante | M10 | `ServicioProgreso` | HU-069 |
| RF-073 | Clasificar comunidades por sus logros | M10 | `ServicioPuntaje` | HU-068 |
| RF-074 | Rectificar el puntaje público al corregir el respaldo | M10 | `ServicioPuntaje` | HU-066 |
| RF-075 | Consultar el progreso personal | M10 | `ServicioProgreso` | HU-037 |
| RF-076 | Consultar el foro publicado | M11 | `ServicioForo` | HU-070 |
| RF-077 | Proponer un tema en el foro | M11 | `ServicioForo` | HU-038 |
| RF-078 | Proponer una respuesta en el foro | M11 | `ServicioForo` | HU-071 |
| RF-079 | Aprobar un aporte comunitario | M11 | `ServicioForo` | HU-039 |
| RF-080 | Retirar un aporte del foro | M11 | `ServicioForo` | HU-075 |
| RF-081 | Mostrar las reglas del foro | M11 | `ServicioForo` | HU-070 |
| RF-082 | Enviar a revisión una edición del foro | M11 | `ServicioForo` | HU-074 |
| RF-083 | Mostrar un aviso de actividad planificada | M8 | `ServicioAvisos` | HU-058 |
| RF-084 | Consultar el calendario lunar | M7 | `ServicioCalendario` | HU-019 |
| RF-085 | Resaltar fechas para una labor | M7 | `ServicioCalendario` | HU-020 |
| RF-086 | Consultar la gestión del huerto asignado | M3 | `ServicioFichaHuerto` | HU-041 |
| RF-087 | Registrar una cuenta de participante | M1 | `ServicioCuentas` | HU-021 |
| RF-088 | Conservar las aceptaciones del registro | M1 | `ServicioCuentas` | HU-021 |
| RF-089 | Rechazar el registro sin una aceptación | M1 | `ServicioCuentas` | HU-021 |
| RF-090 | Enviar el huerto a revisión del MSP | M3 | `ServicioFichaHuerto` | HU-047 |
| RF-091 | Validar la revisión vigente del huerto | M4 | `ServicioRevisionInstitucional` | HU-048 |
| RF-092 | Observar una solicitud de huerto | M4 | `ServicioRevisionInstitucional` | HU-049 |
| RF-093 | Retirar una publicación sin validación vigente | M3 | `ServicioVisibilidadPublica` | HU-003, HU-036, HU-051 |
| RF-094 | Conservar la decisión institucional sobre un respaldo | M4 | `ServicioRevisionInstitucional` | HU-052, HU-053, HU-054 |
| RF-095 | Rechazar una revisión institucional desactualizada | M4 | `ServicioRevisionInstitucional` | HU-048, HU-052 |
| RF-096 | Confirmar una actividad con evidencia | M7 | `ServicioActividades` | HU-029, HU-030, HU-076, HU-077, HU-079, HU-080, HU-081 |
| RF-097 | Rechazar un hecho futuro | M7 | `ServicioActividades` | HU-014, HU-016 |
| RF-098 | Rechazar un hecho en un cultivo no asignado | M7 | `ServicioActividades` | HU-014 |
| RF-099 | Registrar la revisión del checklist | M7 | `ServicioChecklist` | HU-031 |
| RF-100 | Comparar fotos de avance del mismo cultivo | M7 | `ServicioEvidencias` | HU-082 |
| RF-101 | Relacionar la siembra con su preparación | M7 | `ServicioActividades` | HU-015 |
| RF-102 | Registrar el secado de la cosecha | M7 | `ServicioActividades` | HU-080 |
| RF-103 | Mostrar la etiqueta con la referencia del lote | M9 | `ServicioBodega` | HU-063 |
| RF-104 | Rechazar una salida superior a las existencias | M9 | `ServicioBodega` | HU-061 |
| RF-105 | Incorporar una ficha institucional | M5 | `ServicioCatalogo` | HU-027 |
| RF-106 | Versionar una ficha del catálogo | M5 | `ServicioCatalogo` | HU-084 |
| RF-107 | Desactivar la selección de una ficha | M5 | `ServicioCatalogo` | HU-085 |
| RF-108 | Consultar las lecciones de Aprender | M5 | `ServicioAprender` | HU-028 |
| RF-109 | Consultar las fuentes del producto | M5 | `ServicioAprender` | HU-011, HU-028 |
| RF-110 | Iniciar una misión | M10 | `ServicioMisiones` | HU-034 |
| RF-111 | Devolver retroalimentación en la actividad educativa | M10 | `ServicioMisiones` | HU-064 |
| RF-112 | Mostrar el ranking de huertos | M10 | `ServicioPuntaje` | HU-036 |
| RF-113 | Incorporar al ranking un hito verificado | M10 | `ServicioPuntaje` | HU-052 |
| RF-114 | Conservar la recompensa pública con otro respaldo verificado | M10 | `ServicioPuntaje` | HU-066 |
| RF-115 | Rechazar un aporte del foro | M11 | `ServicioForo` | HU-073 |
| RF-116 | Identificar el nombre del producto | M6 | `Interfaz web` | HU-010 |
| RF-117 | Rechazar un período lunar no disponible | M7 | `ServicioCalendario` | HU-019 |
| RF-118 | Restringir fichas sin referencia institucional | M5 | `ServicioCatalogo` | HU-006 |
| RF-119 | Rechazar el reenvío con datos diferentes | M7 | `ServicioActividades` | HU-014 |
| RF-120 | Rechazar una corrección sobre una revisión superada | M7 | `ServicioActividades` | HU-016 |
| RF-121 | Consultar las revisiones de un hecho | M7 | `ServicioActividades` | HU-017 |
| RF-122 | Solicitar vínculo con una comunidad | M2 | `ServicioComunidades` | HU-043 |
| RF-123 | Acreditar la contribución personal a una misión | M10 | `ServicioProgreso` | HU-086 |
| RF-124 | Rechazar un movimiento con cantidad o unidad inválida | M9 | `ServicioBodega` | HU-061 |
| RF-125 | Solicitar una aceptación actualizada | M1 | `ServicioCuentas` | HU-021 |
| RF-126 | Conservar los datos de V1 al actualizar | M12 | `MigracionV1aV2 (Flyway)` | HU-040, HU-Q-16 |
| RF-127 | Autorizar una fotografía para la galería pública | M7 | `ServicioEvidencias` | HU-056 |
| RF-128 | Explicar un ajuste en el ranking público | M10 | `ServicioPuntaje` | HU-053, HU-054, HU-067 |
| RF-129 | Rechazar una selección institucional no disponible | M5 | `ServicioPlantas` | HU-006 |
| RF-130 | Conservar la foto de especie ante una sustitución inválida | M5 | `ServicioPlantas` | HU-007 |
| RF-131 | Mostrar una zona sin cultivos | M6 | `ServicioConsultaPublica` | HU-013 |
| RF-132 | Rechazar un estado de cultivo inválido | M3 | `ServicioCultivos` | HU-009 |
| RF-133 | Conservar un hecho con evaluación no conforme | M7 | `ServicioActividades` | HU-015 |
| RF-134 | Recuperar una operación con respuesta incierta | M7 | `ServicioActividades` | HU-014 |
| RF-135 | Reenviar una solicitud observada | M3 | `ServicioFichaHuerto` | HU-050 |
| RF-136 | Mostrar el avance y la acción siguiente | M10 | `ServicioMisiones` | HU-034 |
| RF-137 | Aplicar el período a la elegibilidad del hito | M10 | `ServicioPuntaje` | HU-035 |
| RF-138 | Reevaluar un talento al cambiar su respaldo | M10 | `ServicioProgreso` | HU-069 |
| RF-139 | Registrar el rechazo de una indicación medicinal sin respaldo | M11 | `ServicioForo` | HU-073 |
| RF-140 | Distinguir un nuevo registro de un reintento | M7 | `ServicioActividades` | HU-014 |
| RF-141 | Rechazar un cultivo en una zona no cultivable | M3 | `ServicioCultivos` | HU-008 |
| RF-142 | Bloquear la publicación sin revisión vigente | M3 | `ServicioFichaHuerto` | HU-005 |
| RF-143 | Impedir la acreditación con controles pendientes | M10 | `ServicioPuntaje` | HU-031, HU-035 |
| RF-144 | Planificar un trabajo del huerto | M8 | `ServicioAgenda` | HU-059 |
| RF-145 | Suspender la recompensa reportada después de una corrección | M10 | `ServicioPuntaje` | HU-066 |
| RF-146 | Registrar la revocación de una revisión del huerto | M4 | `ServicioRevisionInstitucional` | HU-051 |
| RF-147 | Evitar movimientos duplicados de bodega | M9 | `ServicioBodega` | HU-061 |
| RF-148 | Solicitar el reconocimiento de una contribución a una misión | M10 | `ServicioProgreso` | HU-065 |
| RF-149 | Rectificar la acreditación personal | M10 | `ServicioProgreso` | HU-086 |
| RF-150 | Presentar el respaldo reportado para revisión institucional | M4 | `ServicioRevisionInstitucional` | HU-026 |
| RF-151 | Reflejar los hitos del huerto virtual | M6 | `ServicioConsultaPublica` | HU-012 |
| RF-152 | Consultar el estado de un aporte propio | M11 | `ServicioForo` | HU-072 |
| RF-153 | Mostrar los reconocimientos de una misión | M10 | `ServicioMisiones` | HU-037 |
| RF-154 | Rectificar la recompensa pública por decisión del MSP | M10 | `ServicioPuntaje` | HU-053, HU-054 |
| RF-155 | Mostrar el detalle del ajuste al responsable del huerto | M10 | `ServicioPuntaje` | HU-087 |
| RF-156 | Registrar el ritual de gratitud | M7 | `ServicioActividades` | HU-078 |
| RF-157 | Aplicar la regla lunar de preparación | M7 | `EvaluadorLunar` | HU-029 |
| RF-158 | Retirar indicaciones medicinales ya publicadas que carecen de respaldo | M11 | `ServicioForo` | HU-075 |
| RF-159 | Recuperar la acreditación reportada después de una corrección | M10 | `ServicioPuntaje` | HU-088 |
| RF-160 | Aplicar la regla lunar de cosecha | M7 | `EvaluadorLunar` | HU-030 |

## Actualización de integración V2

Para el candidato corregido se aplica el [anexo de actualización de diseño y requisitos](v2/Correcciones_V2_techmOS.md).
