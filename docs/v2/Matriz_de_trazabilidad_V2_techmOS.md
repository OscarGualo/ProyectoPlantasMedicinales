# Matriz de trazabilidad de la V2

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · Ingeniería de Software · ISWD652 Calidad de Software · Período 2026B\
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza\
**Matriz de trazabilidad · Versión 2 · 12 de diciembre de 2026**

Fuentes: ERS 2.3.1 (RF, RV2, RNF y RT-V2), Anexo A (HU, HU-Q, CA y P-V2), Anexo B (RC-I2) y el documento detallado de diseño de la V2 (Partes I, II y IV).

**Contenido**

- [1. Resumen de cobertura](#1-resumen-de-cobertura)
- [2. Matriz de requisitos funcionales](#2-matriz-de-requisitos-funcionales)
- [3. Matriz de historias de usuario funcionales](#3-matriz-de-historias-de-usuario-funcionales)
- [4. Matriz de historias de calidad](#4-matriz-de-historias-de-calidad)
- [5. Matriz de requisitos de calidad](#5-matriz-de-requisitos-de-calidad)
- [6. Matriz ISO/IEC 25010](#6-matriz-isoiec-25010)
- [7. Matriz de reglas de negocio](#7-matriz-de-reglas-de-negocio)
- [8. Matriz de restricciones transversales](#8-matriz-de-restricciones-transversales)

## 1. Resumen de cobertura

| Elemento | Total | Con módulo y clase | Con historia | Con caso de prueba | Con regla de negocio |
| --- | ---: | ---: | ---: | ---: | ---: |
| Requisitos funcionales (RF) | 160 | 160 | 160 | 160 | 75 |
| Historias funcionales (HU) | 89 | 89 | — | 89 | 58 |
| Historias de calidad (HU-Q) | 21 | — | — | 21 | — |
| Requisitos de calidad (RC-I2) | 24 | 24 | 24 | 23 | — |
| Subcaracterísticas ISO/IEC 25010 | 40 | 40 | — | — | — |
| Reglas de negocio (RV2) | 42 | 40 | — | — | — |
| Restricciones transversales (RNF y RT-V2) | 5 | 5 | — | 5 | — |

## 2. Matriz de requisitos funcionales

| RF | Requisito | Historias | Criterios | Casos de prueba | Reglas | RC | Módulo | Clase responsable |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| RF-001 | Mostrar los huertos publicados | HU-010 | HU-010/CA-01 | P-V2-03-01001 | RV2-03.1, RV2-03.2 | RC-I2-05, RC-I2-09 | M6 | `ServicioConsultaPublica` |
| RF-002 | Abrir la ficha desde el mapa | HU-011 | HU-011/CA-01 | P-V2-03-01101 | — | RC-I2-03, RC-I2-13, RC-I2-24 | M6 | `PaginaMapa (web)` |
| RF-003 | Restringir la consulta pública de un huerto privado | HU-011, HU-055, HU-Q-08 | HU-011/CA-02, HU-055/CA-01, HU-Q-08/CA-02 | P-V2-15-01102 | RV2-03.1, RV2-03.2 | RC-I2-03, RC-I2-13, RC-I2-15, RC-I2-24 | M6 | `ServicioConsultaPublica` |
| RF-004 | Bloquear la publicación sin ubicación | HU-005 | HU-005/CA-02 | P-V2-03-00502 | — | — | M3 | `ServicioFichaHuerto` |
| RF-005 | Mostrar el mapa sin huertos | HU-010 | HU-010/CA-02 | P-V2-03-01002 | — | RC-I2-05, RC-I2-09 | M6 | `PaginaMapa (web)` |
| RF-006 | Ofrecer la lista cuando falle el mapa | HU-010 | HU-010/CA-03 | P-V2-03-01003 | — | RC-I2-05, RC-I2-09 | M6 | `PaginaMapa (web)` |
| RF-007 | Representar la distribución del huerto | HU-012 | HU-012/CA-01 | P-V2-04-01201 | RV2-04 | RC-I2-03, RC-I2-07, RC-I2-09 | M6 | `ServicioConsultaPublica` |
| RF-008 | Explorar el huerto virtual | HU-012, HU-Q-20 | HU-012/CA-02, HU-Q-20/CA-01 | P-V2-04-01202 | — | RC-I2-03, RC-I2-07, RC-I2-09, RC-I2-21 | M6 | `Recorrido3D (web)` |
| RF-009 | Consultar cultivos por zona | HU-013 | HU-013/CA-01 | P-V2-04-01301 | — | RC-I2-03 | M6 | `ServicioConsultaPublica` |
| RF-010 | Ofrecer consulta sin escena disponible | HU-012 | HU-012/CA-03 | P-V2-04-01203 | — | RC-I2-03, RC-I2-07, RC-I2-09 | M6 | `Recorrido3D (web)` |
| RF-011 | Configurar la estructura del huerto | HU-012, HU-025 | HU-025/CA-01, HU-012/CA-01 | P-V2-04-02501 | RV2-04 | RC-I2-03, RC-I2-07, RC-I2-09 | M3 | `ServicioFichaHuerto` |
| RF-012 | Proteger zonas con cultivos asociados | HU-025 | HU-025/CA-02, HU-025/CA-01 | P-V2-04-02502 | — | — | M3 | `ServicioFichaHuerto` |
| RF-013 | Registrar una comunidad y su huerto | HU-023 | HU-023/CA-01 | P-V2-01-02301 | RV2-01, RV2-03.1, RV2-03.2 | — | M2 | `ServicioComunidades` |
| RF-014 | Actualizar la ficha de la comunidad | HU-083 | HU-083/CA-01 | P-V2-01-08301 | — | — | M2 | `ServicioComunidades` |
| RF-015 | Publicar la ficha validada del huerto | HU-005 | HU-005/CA-01 | P-V2-02-00501 | RV2-03.1, RV2-03.2 | — | M3 | `ServicioFichaHuerto` |
| RF-016 | Rechazar datos inválidos del huerto | HU-003, HU-004 | HU-004/CA-02, HU-003/CA-02 | P-V2-12-00402 | — | — | M3 | `ServicioFichaHuerto` |
| RF-017 | Guardar características del huerto | HU-003, HU-004 | HU-004/CA-01, HU-003/CA-01 | P-V2-03-00401 | — | — | M3 | `ServicioFichaHuerto` |
| RF-018 | Registrar un integrante de la comunidad | HU-024 | HU-024/CA-01 | P-V2-01-02401 | RV2-02 | — | M2 | `ServicioComunidades` |
| RF-019 | Actualizar datos de un integrante | HU-045 | HU-045/CA-01 | P-V2-01-04501 | — | — | M2 | `ServicioComunidades` |
| RF-020 | Finalizar una pertenencia | HU-046 | HU-046/CA-01 | P-V2-01-04601 | RV2-02 | — | M2 | `ServicioComunidades` |
| RF-021 | Vincular una ficha institucional al huerto | HU-006, HU-028 | HU-006/CA-01, HU-006/CA-02, HU-028/CA-01 | P-V2-05-00601 | RV2-06 | RC-I2-03, RC-I2-24 | M5 | `ServicioPlantas` |
| RF-022 | Cambiar la fotografía propia de una especie | HU-007 | HU-007/CA-01, HU-007/CA-03 | P-V2-05-00701 | — | — | M5 | `ServicioPlantas` |
| RF-023 | Impedir al líder editar contenido institucional | HU-006, HU-007, HU-Q-17 | HU-006/CA-03, HU-007/CA-01, HU-Q-17/CA-01 | P-V2-05-00603 | — | RC-I2-24 | M5 | `ServicioPlantas` |
| RF-024 | Mostrar datos educativos atribuidos | HU-011 | HU-011/CA-03 | P-V2-05-01103 | RV2-06 | RC-I2-03, RC-I2-13, RC-I2-24 | M5 | `ServicioCatalogo` |
| RF-025 | Registrar un cultivo en su zona | HU-008 | HU-008/CA-01 | P-V2-04-00801 | — | — | M3 | `ServicioCultivos` |
| RF-026 | Actualizar el estado informado de un cultivo | HU-009 | HU-009/CA-01 | P-V2-04-00901 | RV2-05 | — | M3 | `ServicioCultivos` |
| RF-027 | Impedir asociaciones de cultivo fuera del huerto | HU-008 | HU-008/CA-02 | P-V2-15-00802 | RV2-05 | — | M3 | `ServicioCultivos` |
| RF-028 | Atribuir la participación en una actividad | HU-035 | HU-035/CA-03 | P-V2-10-03503 | — | RC-I2-06, RC-I2-14 | M7 | `ServicioActividades` |
| RF-029 | Iniciar una sesión autorizada | HU-001 | HU-001/CA-01 | P-V2-15-00101 | — | RC-I2-15 | M1 | `ServicioSesion` |
| RF-030 | Rechazar credenciales no admitidas | HU-001 | HU-001/CA-02 | P-V2-15-00102 | — | RC-I2-15 | M1 | `ServicioSesion` |
| RF-031 | Invalidar la sesión al salir | HU-002 | HU-002/CA-01, HU-002/CA-02 | P-V2-15-00201 | — | RC-I2-15 | M1 | `ServicioSesion` |
| RF-032 | Aplicar el permiso por operación y ámbito | HU-016, HU-026, HU-041, HU-Q-08 | HU-041/CA-02, HU-016/CA-03, HU-026/CA-01, HU-Q-08/CA-02, HU-Q-08/CA-03 | P-V2-15-04102 | RV2-01 | RC-I2-08, RC-I2-13, RC-I2-14, RC-I2-15, RC-I2-16 | M1 | `AutorizacionAmbito` |
| RF-033 | Registrar la autorización del líder | HU-022 | HU-022/CA-01 | P-V2-02-02201 | — | RC-I2-15 | M4 | `ServicioAutorizacionLider` |
| RF-034 | Revocar una asignación de liderazgo | HU-022, HU-089 | HU-089/CA-01, HU-022/CA-02 | P-V2-02-08901 | — | RC-I2-15 | M4 | `ServicioAutorizacionLider` |
| RF-035 | Confirmar la pertenencia de un participante | HU-044 | HU-044/CA-01 | P-V2-01-04401 | — | — | M2 | `ServicioComunidades` |
| RF-036 | Consultar un expediente institucional | HU-026 | HU-026/CA-01 | P-V2-02-02601 | — | RC-I2-16 | M4 | `ServicioRevisionInstitucional` |
| RF-037 | Registrar una siembra con evidencia | HU-014 | HU-014/CA-01 | P-V2-06-01401 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-038 | Rechazar una fotografía de actividad inválida | HU-014, HU-016, HU-029 | HU-014/CA-03, HU-016/CA-04, HU-029/CA-03 | P-V2-07-01403 | RV2-08.1, RV2-08.2 | RC-I2-02, RC-I2-08, RC-I2-14 | M7 | `ServicioEvidencias` |
| RF-039 | Reconocer un reenvío idéntico | HU-014, HU-016 | HU-014/CA-02, HU-016/CA-08 | P-V2-07-01402 | RV2-09.1, RV2-09.2 | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-040 | Conservar el último registro completo si falla el guardado | HU-014 | HU-014/CA-06 | P-V2-07-01406 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-041 | Consultar la bitácora del huerto | HU-017 | HU-017/CA-01 | P-V2-08-01701 | — | — | M7 | `ServicioActividades` |
| RF-042 | Crear una revisión al corregir un hecho | HU-016 | HU-016/CA-01 | P-V2-07-01601 | RV2-10.1, RV2-10.2 | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-043 | Rechazar una corrección sin motivo | HU-016 | HU-016/CA-02 | P-V2-07-01602 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-044 | Determinar la fase del hecho | HU-015 | HU-015/CA-01 | P-V2-06-01501 | RV2-11.1, RV2-11.2 | RC-I2-02 | M7 | `EvaluadorLunar` |
| RF-045 | Explicar el resultado lunar | HU-015 | HU-015/CA-02 | P-V2-06-01502 | RV2-11.1, RV2-11.2, RV2-12.1, RV2-12.2, RV2-12.3, RV2-12.4 | RC-I2-02 | M7 | `EvaluadorLunar` |
| RF-046 | Reevaluar una actividad corregida | HU-015, HU-016, HU-066 | HU-016/CA-07, HU-015/CA-02, HU-066/CA-06 | P-V2-07-01607 | RV2-10.2, RV2-13.3 | RC-I2-02, RC-I2-08, RC-I2-14 | M7 | `EvaluadorLunar` |
| RF-047 | Evaluar las condiciones aplicables a la labor | HU-015, HU-030, HU-031 | HU-031/CA-01, HU-015/CA-01, HU-015/CA-02, HU-015/CA-05, HU-030/CA-01 | P-V2-06-03101 | RV2-11.1, RV2-11.2, RV2-12.1, RV2-12.4, RV2-13.1, RV2-13.2, RV2-13.3 | RC-I2-02 | M7 | `EvaluadorLunar` |
| RF-048 | Registrar la preparación del espacio | HU-029 | HU-029/CA-01 | P-V2-06-02901 | — | RC-I2-02 | M7 | `ServicioActividades` |
| RF-049 | Documentar el ritual y la técnica de siembra | HU-014 | HU-014/CA-01 | P-V2-06-01401 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-050 | Registrar señalética del cultivo | HU-012, HU-042 | HU-042/CA-01, HU-012/CA-01 | P-V2-04-04201 | RV2-05 | RC-I2-03, RC-I2-07, RC-I2-09 | M7 | `ServicioActividades` |
| RF-051 | Registrar un cuidado del cultivo | HU-076 | HU-076/CA-01 | P-V2-06-07601 | — | — | M7 | `ServicioActividades` |
| RF-052 | Documentar el baño previo del cultivo | HU-077 | HU-077/CA-01 | P-V2-06-07701 | — | — | M7 | `ServicioActividades` |
| RF-053 | Registrar la cosecha del cultivo | HU-030 | HU-030/CA-01 | P-V2-06-03001 | — | RC-I2-02 | M7 | `ServicioActividades` |
| RF-054 | Registrar la limpieza de la cosecha | HU-079 | HU-079/CA-01 | P-V2-06-07901 | — | — | M7 | `ServicioActividades` |
| RF-055 | Registrar un lote empacado | HU-081 | HU-081/CA-01 | P-V2-09-08101 | — | — | M9 | `ServicioBodega` |
| RF-056 | Consultar el calendario de hechos | HU-032 | HU-032/CA-01, HU-032/CA-02 | P-V2-08-03201 | — | — | M7 | `ServicioActividades` |
| RF-057 | Consultar la historia visual publicada | HU-055 | HU-055/CA-01 | P-V2-08-05501 | — | RC-I2-13 | M7 | `ServicioEvidencias` |
| RF-058 | Adjuntar un clip a una actividad | HU-057 | HU-057/CA-01 | P-V2-08-05701 | — | — | M7 | `ServicioEvidencias` |
| RF-059 | Registrar un espacio de bodega | HU-033 | HU-033/CA-01 | P-V2-09-03301 | RV2-15 | — | M9 | `ServicioBodega` |
| RF-060 | Registrar un recurso almacenado | HU-060 | HU-060/CA-01 | P-V2-09-06001 | — | — | M9 | `ServicioBodega` |
| RF-061 | Registrar condiciones declaradas del espacio | HU-033 | HU-033/CA-01 | P-V2-09-03301 | RV2-15 | — | M9 | `ServicioBodega` |
| RF-062 | Asignar un lote a su ubicación | HU-062 | HU-062/CA-01 | P-V2-09-06201 | — | — | M9 | `ServicioBodega` |
| RF-063 | Mostrar existencias por unidad | HU-061 | HU-061/CA-01 | P-V2-09-06101 | RV2-15 | RC-I2-02, RC-I2-08, RC-I2-14 | M9 | `ServicioBodega` |
| RF-064 | Registrar un movimiento de bodega | HU-061 | HU-061/CA-01 | P-V2-09-06101 | RV2-15 | RC-I2-02, RC-I2-08, RC-I2-14 | M9 | `ServicioBodega` |
| RF-065 | Mostrar la caducidad informada del lote | HU-063 | HU-063/CA-01 | P-V2-09-06301 | RV2-14 | RC-I2-24 | M9 | `ServicioBodega` |
| RF-066 | Mostrar el reto Documentación lunar | HU-018 | HU-018/CA-01 | P-V2-10-01801 | RV2-19 | RC-I2-13 | M10 | `ServicioRetos` |
| RF-067 | Mostrar la insignia comunitaria heredada | HU-018 | HU-018/CA-01, HU-018/CA-03, HU-018/CA-04 | P-V2-10-01801 | RV2-19 | RC-I2-13 | M10 | `ServicioRetos` |
| RF-068 | Actualizar la vigencia de la insignia heredada | HU-018 | HU-018/CA-02 | P-V2-10-01802 | RV2-19 | RC-I2-13 | M10 | `ServicioRetos` |
| RF-069 | Presentar las condiciones de una misión | HU-028, HU-034 | HU-034/CA-01, HU-028/CA-03, HU-034/CA-03 | P-V2-10-03401 | RV2-16.1, RV2-16.2 | RC-I2-03, RC-I2-06, RC-I2-24 | M10 | `ServicioMisiones` |
| RF-070 | Reflejar el puntaje reportado por huerto | HU-035, HU-066, HU-087 | HU-035/CA-03, HU-087/CA-02, HU-066/CA-04 | P-V2-10-03503 | RV2-16.2, RV2-17.2 | RC-I2-02, RC-I2-06, RC-I2-14 | M10 | `ServicioPuntaje` |
| RF-071 | Determinar el nivel del participante | HU-037 | HU-037/CA-02 | P-V2-10-03702 | RV2-18.1, RV2-18.2 | RC-I2-06 | M10 | `ServicioProgreso` |
| RF-072 | Reconocer un talento del participante | HU-069 | HU-069/CA-01 | P-V2-10-06901 | — | — | M10 | `ServicioProgreso` |
| RF-073 | Clasificar comunidades por sus logros | HU-068 | HU-068/CA-01 | P-V2-10-06801 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-074 | Rectificar el puntaje público al corregir el respaldo | HU-066 | HU-066/CA-01 | P-V2-10-06601 | RV2-17.4 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-075 | Consultar el progreso personal | HU-037 | HU-037/CA-01 | P-V2-10-03701 | — | RC-I2-06 | M10 | `ServicioProgreso` |
| RF-076 | Consultar el foro publicado | HU-070 | HU-070/CA-01 | P-V2-11-07001 | RV2-20.1, RV2-20.2, RV2-20.3, RV2-20.4 | — | M11 | `ServicioForo` |
| RF-077 | Proponer un tema en el foro | HU-038 | HU-038/CA-01 | P-V2-11-03801 | — | — | M11 | `ServicioForo` |
| RF-078 | Proponer una respuesta en el foro | HU-071 | HU-071/CA-01 | P-V2-11-07101 | — | — | M11 | `ServicioForo` |
| RF-079 | Aprobar un aporte comunitario | HU-039 | HU-039/CA-01 | P-V2-11-03901 | — | — | M11 | `ServicioForo` |
| RF-080 | Retirar un aporte del foro | HU-075 | HU-075/CA-01, HU-075/CA-02 | P-V2-11-07501 | RV2-20.1, RV2-20.2, RV2-20.3, RV2-20.4 | RC-I2-16 | M11 | `ServicioForo` |
| RF-081 | Mostrar las reglas del foro | HU-070 | HU-070/CA-02 | P-V2-11-07002 | — | — | M11 | `ServicioForo` |
| RF-082 | Enviar a revisión una edición del foro | HU-074 | HU-074/CA-01 | P-V2-11-07401 | — | — | M11 | `ServicioForo` |
| RF-083 | Mostrar un aviso de actividad planificada | HU-058 | HU-058/CA-01 | P-V2-08-05801 | — | — | M8 | `ServicioAvisos` |
| RF-084 | Consultar el calendario lunar | HU-019 | HU-019/CA-01 | P-V2-08-01901 | RV2-11.1, RV2-11.2 | — | M7 | `ServicioCalendario` |
| RF-085 | Resaltar fechas para una labor | HU-020 | HU-020/CA-01, HU-020/CA-02 | P-V2-08-02001 | — | — | M7 | `ServicioCalendario` |
| RF-086 | Consultar la gestión del huerto asignado | HU-041 | HU-041/CA-01 | P-V2-02-04101 | — | RC-I2-15 | M3 | `ServicioFichaHuerto` |
| RF-087 | Registrar una cuenta de participante | HU-021 | HU-021/CA-01 | P-V2-01-02101 | RV2-02 | RC-I2-08 | M1 | `ServicioCuentas` |
| RF-088 | Conservar las aceptaciones del registro | HU-021 | HU-021/CA-02 | P-V2-01-02102 | — | RC-I2-08 | M1 | `ServicioCuentas` |
| RF-089 | Rechazar el registro sin una aceptación | HU-021 | HU-021/CA-03 | P-V2-01-02103 | — | RC-I2-08 | M1 | `ServicioCuentas` |
| RF-090 | Enviar el huerto a revisión del MSP | HU-047 | HU-047/CA-01 | P-V2-02-04701 | RV2-03.1, RV2-03.2 | — | M3 | `ServicioFichaHuerto` |
| RF-091 | Validar la revisión vigente del huerto | HU-048 | HU-048/CA-01 | P-V2-02-04801 | RV2-03.1, RV2-03.2 | RC-I2-02 | M4 | `ServicioRevisionInstitucional` |
| RF-092 | Observar una solicitud de huerto | HU-049 | HU-049/CA-01 | P-V2-02-04901 | — | — | M4 | `ServicioRevisionInstitucional` |
| RF-093 | Retirar una publicación sin validación vigente | HU-003, HU-036, HU-051 | HU-051/CA-02, HU-003/CA-03, HU-036/CA-02 | P-V2-02-05102 | RV2-03.2, RV2-17.6 | RC-I2-02, RC-I2-16 | M3 | `ServicioVisibilidadPublica` |
| RF-094 | Conservar la decisión institucional sobre un respaldo | HU-052, HU-053, HU-054 | HU-052/CA-01, HU-053/CA-01, HU-054/CA-01 | P-V2-02-05201 | RV2-17.3 | RC-I2-02, RC-I2-08, RC-I2-16 | M4 | `ServicioRevisionInstitucional` |
| RF-095 | Rechazar una revisión institucional desactualizada | HU-048, HU-052 | HU-052/CA-04, HU-048/CA-02 | P-V2-02-05204 | — | RC-I2-02, RC-I2-08, RC-I2-16 | M4 | `ServicioRevisionInstitucional` |
| RF-096 | Confirmar una actividad con evidencia | HU-029, HU-030, HU-076, HU-077, HU-079, HU-080, HU-081 | HU-029/CA-02, HU-029/CA-01, HU-076/CA-01, HU-077/CA-01, HU-030/CA-01, HU-079/CA-01, HU-080/CA-01, HU-081/CA-01 | P-V2-07-02902 | RV2-08.1, RV2-08.2 | RC-I2-02 | M7 | `ServicioActividades` |
| RF-097 | Rechazar un hecho futuro | HU-014, HU-016 | HU-014/CA-04, HU-016/CA-05 | P-V2-06-01404 | RV2-08.2 | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-098 | Rechazar un hecho en un cultivo no asignado | HU-014 | HU-014/CA-05 | P-V2-15-01405 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-099 | Registrar la revisión del checklist | HU-031 | HU-031/CA-02, HU-031/CA-04 | P-V2-07-03102 | RV2-13.2 | — | M7 | `ServicioChecklist` |
| RF-100 | Comparar fotos de avance del mismo cultivo | HU-082 | HU-082/CA-01 | P-V2-07-08201 | RV2-13.1 | — | M7 | `ServicioEvidencias` |
| RF-101 | Relacionar la siembra con su preparación | HU-015 | HU-015/CA-03 | P-V2-06-01503 | RV2-12.1 | RC-I2-02 | M7 | `ServicioActividades` |
| RF-102 | Registrar el secado de la cosecha | HU-080 | HU-080/CA-01 | P-V2-06-08001 | — | — | M7 | `ServicioActividades` |
| RF-103 | Mostrar la etiqueta con la referencia del lote | HU-063 | HU-063/CA-02 | P-V2-09-06302 | RV2-14 | RC-I2-24 | M9 | `ServicioBodega` |
| RF-104 | Rechazar una salida superior a las existencias | HU-061 | HU-061/CA-02 | P-V2-09-06102 | — | RC-I2-02, RC-I2-08, RC-I2-14 | M9 | `ServicioBodega` |
| RF-105 | Incorporar una ficha institucional | HU-027 | HU-027/CA-01 | P-V2-05-02701 | RV2-06 | — | M5 | `ServicioCatalogo` |
| RF-106 | Versionar una ficha del catálogo | HU-084 | HU-084/CA-01 | P-V2-05-08401 | — | RC-I2-24 | M5 | `ServicioCatalogo` |
| RF-107 | Desactivar la selección de una ficha | HU-085 | HU-085/CA-01 | P-V2-05-08501 | RV2-06 | — | M5 | `ServicioCatalogo` |
| RF-108 | Consultar las lecciones de Aprender | HU-028 | HU-028/CA-01 | P-V2-20-02801 | RV2-06, RV2-12.1, RV2-12.2, RV2-12.3, RV2-12.4 | RC-I2-03, RC-I2-24 | M5 | `ServicioAprender` |
| RF-109 | Consultar las fuentes del producto | HU-011, HU-028 | HU-028/CA-02, HU-011/CA-03 | P-V2-20-02802 | — | RC-I2-03, RC-I2-13, RC-I2-24 | M5 | `ServicioAprender` |
| RF-110 | Iniciar una misión | HU-034 | HU-034/CA-02 | P-V2-10-03402 | RV2-16.1, RV2-16.2 | RC-I2-03, RC-I2-06 | M10 | `ServicioMisiones` |
| RF-111 | Devolver retroalimentación en la actividad educativa | HU-064 | HU-064/CA-01 | P-V2-10-06401 | — | RC-I2-06 | M10 | `ServicioMisiones` |
| RF-112 | Mostrar el ranking de huertos | HU-036 | HU-036/CA-01, HU-036/CA-02 | P-V2-10-03601 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-113 | Incorporar al ranking un hito verificado | HU-052 | HU-052/CA-02, HU-052/CA-03 | P-V2-10-05202 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | RC-I2-02, RC-I2-08, RC-I2-16 | M10 | `ServicioPuntaje` |
| RF-114 | Conservar la recompensa pública con otro respaldo verificado | HU-066 | HU-066/CA-02, HU-066/CA-04, HU-066/CA-05 | P-V2-10-06602 | RV2-17.5 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-115 | Rechazar un aporte del foro | HU-073 | HU-073/CA-01 | P-V2-11-07301 | — | RC-I2-24 | M11 | `ServicioForo` |
| RF-116 | Identificar el nombre del producto | HU-010 | HU-010/CA-04 | P-V2-03-01004 | — | RC-I2-05, RC-I2-09 | M6 | `Interfaz web` |
| RF-117 | Rechazar un período lunar no disponible | HU-019 | HU-019/CA-02 | P-V2-08-01902 | — | — | M7 | `ServicioCalendario` |
| RF-118 | Restringir fichas sin referencia institucional | HU-006 | HU-006/CA-04 | P-V2-05-00604 | RV2-06 | RC-I2-24 | M5 | `ServicioCatalogo` |
| RF-119 | Rechazar el reenvío con datos diferentes | HU-014 | HU-014/CA-08 | P-V2-07-01408 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-120 | Rechazar una corrección sobre una revisión superada | HU-016 | HU-016/CA-06 | P-V2-07-01606 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-121 | Consultar las revisiones de un hecho | HU-017 | HU-017/CA-02 | P-V2-07-01702 | — | — | M7 | `ServicioActividades` |
| RF-122 | Solicitar vínculo con una comunidad | HU-043 | HU-043/CA-01 | P-V2-01-04301 | — | — | M2 | `ServicioComunidades` |
| RF-123 | Acreditar la contribución personal a una misión | HU-086 | HU-086/CA-02, HU-086/CA-01 | P-V2-10-08602 | RV2-18.1 | — | M10 | `ServicioProgreso` |
| RF-124 | Rechazar un movimiento con cantidad o unidad inválida | HU-061 | HU-061/CA-03, HU-061/CA-05 | P-V2-09-06103 | — | RC-I2-02, RC-I2-08, RC-I2-14 | M9 | `ServicioBodega` |
| RF-125 | Solicitar una aceptación actualizada | HU-021 | HU-021/CA-04 | P-V2-01-02104 | RV2-02 | RC-I2-08 | M1 | `ServicioCuentas` |
| RF-126 | Conservar los datos de V1 al actualizar | HU-040, HU-Q-16 | HU-040/CA-01, HU-Q-16/CA-01 | P-V2-18-04001 | — | RC-I2-23 | M12 | `MigracionV1aV2 (Flyway)` |
| RF-127 | Autorizar una fotografía para la galería pública | HU-056 | HU-056/CA-01 | P-V2-08-05601 | RV2-03.1, RV2-03.2 | — | M7 | `ServicioEvidencias` |
| RF-128 | Explicar un ajuste en el ranking público | HU-053, HU-054, HU-067 | HU-067/CA-01, HU-053/CA-01, HU-054/CA-01 | P-V2-10-06701 | RV2-17.6 | RC-I2-02, RC-I2-06 | M10 | `ServicioPuntaje` |
| RF-129 | Rechazar una selección institucional no disponible | HU-006 | HU-006/CA-02 | P-V2-05-00602 | — | RC-I2-24 | M5 | `ServicioPlantas` |
| RF-130 | Conservar la foto de especie ante una sustitución inválida | HU-007 | HU-007/CA-02 | P-V2-07-00702 | — | — | M5 | `ServicioPlantas` |
| RF-131 | Mostrar una zona sin cultivos | HU-013 | HU-013/CA-02 | P-V2-04-01302 | — | RC-I2-03 | M6 | `ServicioConsultaPublica` |
| RF-132 | Rechazar un estado de cultivo inválido | HU-009 | HU-009/CA-02 | P-V2-12-00902 | RV2-05 | — | M3 | `ServicioCultivos` |
| RF-133 | Conservar un hecho con evaluación no conforme | HU-015 | HU-015/CA-04 | P-V2-06-01504 | — | RC-I2-02 | M7 | `ServicioActividades` |
| RF-134 | Recuperar una operación con respuesta incierta | HU-014 | HU-014/CA-07 | P-V2-12-01407 | RV2-09.1, RV2-09.2 | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-135 | Reenviar una solicitud observada | HU-050 | HU-050/CA-01 | P-V2-02-05001 | — | — | M3 | `ServicioFichaHuerto` |
| RF-136 | Mostrar el avance y la acción siguiente | HU-034 | HU-034/CA-03, HU-034/CA-01 | P-V2-10-03403 | — | RC-I2-03, RC-I2-06 | M10 | `ServicioMisiones` |
| RF-137 | Aplicar el período a la elegibilidad del hito | HU-035 | HU-035/CA-04 | P-V2-10-03504 | RV2-16.1 | RC-I2-06, RC-I2-14 | M10 | `ServicioPuntaje` |
| RF-138 | Reevaluar un talento al cambiar su respaldo | HU-069 | HU-069/CA-02 | P-V2-10-06902 | RV2-18.2 | — | M10 | `ServicioProgreso` |
| RF-139 | Registrar el rechazo de una indicación medicinal sin respaldo | HU-073 | HU-073/CA-02 | P-V2-11-07302 | RV2-20.2 | RC-I2-24 | M11 | `ServicioForo` |
| RF-140 | Distinguir un nuevo registro de un reintento | HU-014 | HU-014/CA-09 | P-V2-07-01409 | — | RC-I2-08, RC-I2-14 | M7 | `ServicioActividades` |
| RF-141 | Rechazar un cultivo en una zona no cultivable | HU-008 | HU-008/CA-03 | P-V2-04-00803 | — | — | M3 | `ServicioCultivos` |
| RF-142 | Bloquear la publicación sin revisión vigente | HU-005 | HU-005/CA-03 | P-V2-02-00503 | — | — | M3 | `ServicioFichaHuerto` |
| RF-143 | Impedir la acreditación con controles pendientes | HU-031, HU-035 | HU-035/CA-01, HU-031/CA-03 | P-V2-10-03501 | — | RC-I2-06, RC-I2-14 | M10 | `ServicioPuntaje` |
| RF-144 | Planificar un trabajo del huerto | HU-059 | HU-059/CA-01 | P-V2-08-05901 | — | — | M8 | `ServicioAgenda` |
| RF-145 | Suspender la recompensa reportada después de una corrección | HU-066 | HU-066/CA-01, HU-066/CA-03, HU-066/CA-04, HU-066/CA-06 | P-V2-10-06601 | RV2-17.4, RV2-17.5 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-146 | Registrar la revocación de una revisión del huerto | HU-051 | HU-051/CA-01 | P-V2-02-05101 | — | RC-I2-02, RC-I2-16 | M4 | `ServicioRevisionInstitucional` |
| RF-147 | Evitar movimientos duplicados de bodega | HU-061 | HU-061/CA-04 | P-V2-09-06104 | RV2-09.1, RV2-09.2 | RC-I2-02, RC-I2-08, RC-I2-14 | M9 | `ServicioBodega` |
| RF-148 | Solicitar el reconocimiento de una contribución a una misión | HU-065 | HU-065/CA-01 | P-V2-10-06501 | — | — | M10 | `ServicioProgreso` |
| RF-149 | Rectificar la acreditación personal | HU-086 | HU-086/CA-03 | P-V2-10-08603 | RV2-18.1, RV2-18.2 | — | M10 | `ServicioProgreso` |
| RF-150 | Presentar el respaldo reportado para revisión institucional | HU-026 | HU-026/CA-02 | P-V2-02-02602 | — | RC-I2-16 | M4 | `ServicioRevisionInstitucional` |
| RF-151 | Reflejar los hitos del huerto virtual | HU-012 | HU-012/CA-04 | P-V2-04-01204 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | RC-I2-03, RC-I2-07, RC-I2-09 | M6 | `ServicioConsultaPublica` |
| RF-152 | Consultar el estado de un aporte propio | HU-072 | HU-072/CA-01 | P-V2-11-07201 | — | — | M11 | `ServicioForo` |
| RF-153 | Mostrar los reconocimientos de una misión | HU-037 | HU-037/CA-03 | P-V2-10-03703 | RV2-18.1, RV2-18.2 | RC-I2-06 | M10 | `ServicioMisiones` |
| RF-154 | Rectificar la recompensa pública por decisión del MSP | HU-053, HU-054 | HU-053/CA-01, HU-054/CA-01 | P-V2-02-05301 | RV2-17.3, RV2-17.5 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-155 | Mostrar el detalle del ajuste al responsable del huerto | HU-087 | HU-087/CA-01 | P-V2-10-08701 | — | RC-I2-06 | M10 | `ServicioPuntaje` |
| RF-156 | Registrar el ritual de gratitud | HU-078 | HU-078/CA-01 | P-V2-06-07801 | — | — | M7 | `ServicioActividades` |
| RF-157 | Aplicar la regla lunar de preparación | HU-029 | HU-029/CA-04, HU-029/CA-05, HU-029/CA-06 | P-V2-06-02904 | RV2-11.2, RV2-12.1 | RC-I2-02 | M7 | `EvaluadorLunar` |
| RF-158 | Retirar indicaciones medicinales ya publicadas que carecen de respaldo | HU-075 | HU-075/CA-02 | P-V2-11-07502 | RV2-20.4 | RC-I2-16 | M11 | `ServicioForo` |
| RF-159 | Recuperar la acreditación reportada después de una corrección | HU-088 | HU-088/CA-01 | P-V2-10-08801 | RV2-17.4 | RC-I2-02 | M10 | `ServicioPuntaje` |
| RF-160 | Aplicar la regla lunar de cosecha | HU-030 | HU-030/CA-01, HU-030/CA-02, HU-030/CA-03 | P-V2-06-03001 | RV2-12.2, RV2-12.3 | RC-I2-02 | M7 | `EvaluadorLunar` |

## 3. Matriz de historias de usuario funcionales

| HU | Historia | RF | RC | Reglas | Criterios | Casos de prueba |
| --- | --- | --- | --- | --- | --- | --- |
| HU-001 | Iniciar sesión | RF-029, RF-030 | RC-I2-15 | — | CA-01, CA-02 | P-V2-15-00101, P-V2-15-00102 |
| HU-002 | Cerrar la sesión | RF-031 | RC-I2-15 | — | CA-01, CA-02 | P-V2-15-00201, P-V2-12-00202 |
| HU-003 | Actualizar la ubicación | RF-016, RF-017, RF-093 | — | RV2-03.1, RV2-03.2, RV2-17.6 | CA-01, CA-02, CA-03 | P-V2-03-00301, P-V2-03-00302, P-V2-02-00303 |
| HU-004 | Actualizar las características del huerto | RF-016, RF-017 | — | — | CA-01, CA-02 | P-V2-03-00401, P-V2-12-00402 |
| HU-005 | Publicar la ficha validada | RF-004, RF-015, RF-142 | — | RV2-03.1, RV2-03.2 | CA-01, CA-02, CA-03 | P-V2-02-00501, P-V2-03-00502, P-V2-02-00503 |
| HU-006 | Seleccionar especies institucionales | RF-021, RF-023, RF-118, RF-129 | RC-I2-24 | RV2-06 | CA-01, CA-02, CA-03, CA-04 | P-V2-05-00601, P-V2-05-00602, P-V2-05-00603, P-V2-05-00604 |
| HU-007 | Gestionar la foto propia de una especie | RF-022, RF-023, RF-130 | — | — | CA-01, CA-02, CA-03 | P-V2-05-00701, P-V2-07-00702, P-V2-15-00703 |
| HU-008 | Registrar un cultivo | RF-025, RF-027, RF-141 | — | RV2-05 | CA-01, CA-02, CA-03 | P-V2-04-00801, P-V2-15-00802, P-V2-04-00803 |
| HU-009 | Actualizar el estado de un cultivo | RF-026, RF-132 | — | RV2-05 | CA-01, CA-02 | P-V2-04-00901, P-V2-12-00902 |
| HU-010 | Encontrar huertos en el mapa | RF-001, RF-005, RF-006, RF-116 | RC-I2-05, RC-I2-09 | RV2-03.1, RV2-03.2 | CA-01, CA-02, CA-03, CA-04, CA-05 | P-V2-03-01001, P-V2-03-01002, P-V2-03-01003, P-V2-03-01004, P-V2-13-01005 |
| HU-011 | Consultar una ficha pública | RF-002, RF-003, RF-024, RF-109 | RC-I2-03, RC-I2-13, RC-I2-24 | RV2-03.1, RV2-03.2, RV2-06 | CA-01, CA-02, CA-03 | P-V2-03-01101, P-V2-15-01102, P-V2-05-01103 |
| HU-012 | Recorrer el huerto en 3D | RF-007, RF-008, RF-010, RF-011, RF-050, RF-151 | RC-I2-03, RC-I2-07, RC-I2-09 | RV2-04, RV2-05, RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | CA-01, CA-02, CA-03, CA-04 | P-V2-04-01201, P-V2-04-01202, P-V2-04-01203, P-V2-04-01204 |
| HU-013 | Consultar los cultivos de una zona | RF-009, RF-131 | RC-I2-03 | — | CA-01, CA-02 | P-V2-04-01301, P-V2-04-01302 |
| HU-014 | Registrar una siembra | RF-037, RF-038, RF-039, RF-040, RF-049, RF-097, RF-098, RF-119, RF-134, RF-140 | RC-I2-08, RC-I2-14 | RV2-08.1, RV2-08.2, RV2-09.1, RV2-09.2 | CA-01, CA-02, CA-03, CA-04, CA-05, CA-06, CA-07, CA-08, CA-09 | P-V2-06-01401, P-V2-07-01402, P-V2-07-01403, P-V2-06-01404, P-V2-15-01405, P-V2-07-01406, P-V2-12-01407, P-V2-07-01408, P-V2-07-01409 |
| HU-015 | Consultar la condición lunar | RF-044, RF-045, RF-046, RF-047, RF-101, RF-133 | RC-I2-02 | RV2-10.2, RV2-11.1, RV2-11.2, RV2-12.1, RV2-12.2, RV2-12.3, RV2-12.4, RV2-13.1, RV2-13.2, RV2-13.3 | CA-01, CA-02, CA-03, CA-04, CA-05 | P-V2-06-01501, P-V2-06-01502, P-V2-06-01503, P-V2-06-01504, P-V2-06-01505 |
| HU-016 | Corregir una actividad | RF-032, RF-038, RF-039, RF-042, RF-043, RF-046, RF-097, RF-120 | RC-I2-08, RC-I2-14 | RV2-01, RV2-08.1, RV2-08.2, RV2-09.1, RV2-09.2, RV2-10.1, RV2-10.2, RV2-13.3 | CA-01, CA-02, CA-03, CA-04, CA-05, CA-06, CA-07, CA-08 | P-V2-07-01601, P-V2-07-01602, P-V2-15-01603, P-V2-07-01604, P-V2-06-01605, P-V2-07-01606, P-V2-07-01607, P-V2-07-01608 |
| HU-017 | Consultar la bitácora | RF-041, RF-121 | — | — | CA-01, CA-02 | P-V2-08-01701, P-V2-07-01702 |
| HU-018 | Consultar Documentación lunar | RF-066, RF-067, RF-068 | RC-I2-13 | RV2-19 | CA-01, CA-02, CA-03, CA-04 | P-V2-10-01801, P-V2-10-01802, P-V2-15-01803, P-V2-10-01804 |
| HU-019 | Consultar el calendario lunar | RF-084, RF-117 | — | RV2-11.1, RV2-11.2 | CA-01, CA-02 | P-V2-08-01901, P-V2-08-01902 |
| HU-020 | Filtrar el calendario por actividad | RF-085 | — | — | CA-01, CA-02 | P-V2-08-02001, P-V2-08-02002 |
| HU-021 | Registrar una cuenta de participante | RF-087, RF-088, RF-089, RF-125 | RC-I2-08 | RV2-02 | CA-01, CA-02, CA-03, CA-04 | P-V2-01-02101, P-V2-01-02102, P-V2-01-02103, P-V2-01-02104 |
| HU-022 | Registrar la autorización de un líder | RF-033, RF-034 | RC-I2-15 | — | CA-01, CA-02 | P-V2-02-02201, P-V2-02-02202 |
| HU-023 | Registrar una comunidad y su huerto inicial | RF-013 | — | RV2-01, RV2-03.1, RV2-03.2 | CA-01 | P-V2-01-02301 |
| HU-024 | Registrar integrantes | RF-018 | — | RV2-02 | CA-01 | P-V2-01-02401 |
| HU-025 | Configurar la distribución del huerto | RF-011, RF-012 | — | RV2-04 | CA-01, CA-02 | P-V2-04-02501, P-V2-04-02502 |
| HU-026 | Consultar un expediente institucional | RF-032, RF-036, RF-150 | RC-I2-16 | RV2-01 | CA-01, CA-02 | P-V2-02-02601, P-V2-02-02602 |
| HU-027 | Incorporar una ficha institucional | RF-105 | — | RV2-06 | CA-01 | P-V2-05-02701 |
| HU-028 | Consultar una práctica documentada | RF-021, RF-069, RF-108, RF-109 | RC-I2-03, RC-I2-24 | RV2-06, RV2-12.1, RV2-12.2, RV2-12.3, RV2-12.4, RV2-16.1, RV2-16.2 | CA-01, CA-02, CA-03 | P-V2-20-02801, P-V2-20-02802, P-V2-20-02803 |
| HU-029 | Registrar la preparación del suelo | RF-038, RF-048, RF-096, RF-157 | RC-I2-02 | RV2-08.1, RV2-08.2, RV2-11.2, RV2-12.1 | CA-01, CA-02, CA-03, CA-04, CA-05, CA-06 | P-V2-06-02901, P-V2-07-02902, P-V2-07-02903, P-V2-06-02904, P-V2-06-02905, P-V2-06-02906 |
| HU-030 | Registrar una cosecha | RF-047, RF-053, RF-096, RF-160 | RC-I2-02 | RV2-08.1, RV2-08.2, RV2-11.1, RV2-11.2, RV2-12.1, RV2-12.2, RV2-12.3, RV2-12.4, RV2-13.1, RV2-13.2, RV2-13.3 | CA-01, CA-02, CA-03 | P-V2-06-03001, P-V2-06-03002, P-V2-06-03003 |
| HU-031 | Revisar la práctica con la lista de chequeo | RF-047, RF-099, RF-143 | — | RV2-11.1, RV2-11.2, RV2-12.1, RV2-12.4, RV2-13.1, RV2-13.2, RV2-13.3 | CA-01, CA-02, CA-03, CA-04 | P-V2-06-03101, P-V2-07-03102, P-V2-10-03103, P-V2-07-03104 |
| HU-032 | Consultar el calendario de hechos | RF-056 | — | — | CA-01, CA-02 | P-V2-08-03201, P-V2-08-03202 |
| HU-033 | Configurar espacios de bodega | RF-059, RF-061 | — | RV2-15 | CA-01 | P-V2-09-03301 |
| HU-034 | Iniciar una misión | RF-069, RF-110, RF-136 | RC-I2-03, RC-I2-06 | RV2-16.1, RV2-16.2 | CA-01, CA-02, CA-03 | P-V2-10-03401, P-V2-10-03402, P-V2-10-03403 |
| HU-035 | Confirmar un hito reportado | RF-028, RF-070, RF-137, RF-143 | RC-I2-06, RC-I2-14 | RV2-16.1, RV2-16.2, RV2-17.2 | CA-01, CA-02, CA-03, CA-04 | P-V2-10-03501, P-V2-10-03502, P-V2-10-03503, P-V2-10-03504 |
| HU-036 | Consultar el ranking público de huertos | RF-093, RF-112 | RC-I2-02 | RV2-03.2, RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | CA-01, CA-02 | P-V2-10-03601, P-V2-10-03602 |
| HU-037 | Consultar mi progreso | RF-071, RF-075, RF-153 | RC-I2-06 | RV2-18.1, RV2-18.2 | CA-01, CA-02, CA-03 | P-V2-10-03701, P-V2-10-03702, P-V2-10-03703 |
| HU-038 | Proponer un tema del foro | RF-077 | — | — | CA-01 | P-V2-11-03801 |
| HU-039 | Aprobar un aporte pendiente | RF-079 | — | — | CA-01 | P-V2-11-03901 |
| HU-040 | Continuar desde los datos de V1 | RF-126 | RC-I2-23 | — | CA-01 | P-V2-18-04001 |
| HU-041 | Seleccionar un huerto de gestión | RF-032, RF-086 | RC-I2-15 | RV2-01 | CA-01, CA-02 | P-V2-02-04101, P-V2-15-04102 |
| HU-042 | Registrar la señalética de un cultivo | RF-050 | RC-I2-09 | RV2-05 | CA-01 | P-V2-04-04201 |
| HU-043 | Solicitar pertenencia a una comunidad | RF-122 | — | — | CA-01 | P-V2-01-04301 |
| HU-044 | Confirmar la pertenencia de un participante | RF-035 | — | — | CA-01 | P-V2-01-04401 |
| HU-045 | Actualizar la ficha de un integrante | RF-019 | — | — | CA-01 | P-V2-01-04501 |
| HU-046 | Registrar una baja de pertenencia | RF-020 | — | RV2-02 | CA-01 | P-V2-01-04601 |
| HU-047 | Enviar una ficha a revisión | RF-090 | — | RV2-03.1, RV2-03.2 | CA-01 | P-V2-02-04701 |
| HU-048 | Validar la ficha de un huerto | RF-091, RF-095 | RC-I2-02 | RV2-03.1, RV2-03.2 | CA-01, CA-02 | P-V2-02-04801, P-V2-02-04802 |
| HU-049 | Observar una ficha de huerto | RF-092 | — | — | CA-01 | P-V2-02-04901 |
| HU-050 | Reenviar una ficha subsanada | RF-135 | — | — | CA-01 | P-V2-02-05001 |
| HU-051 | Revocar la validación del huerto | RF-093, RF-146 | RC-I2-02, RC-I2-16 | RV2-03.2, RV2-17.6 | CA-01, CA-02 | P-V2-02-05101, P-V2-02-05102 |
| HU-052 | Verificar el respaldo de un hito | RF-094, RF-095, RF-113 | RC-I2-02, RC-I2-08, RC-I2-16 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | CA-01, CA-02, CA-03, CA-04 | P-V2-02-05201, P-V2-10-05202, P-V2-10-05203, P-V2-02-05204 |
| HU-053 | Observar el respaldo de un hito | RF-094, RF-128, RF-154 | RC-I2-02 | RV2-17.3, RV2-17.5, RV2-17.6 | CA-01 | P-V2-02-05301 |
| HU-054 | Revocar la verificación de un hito | RF-094, RF-128, RF-154 | RC-I2-02 | RV2-17.3, RV2-17.5, RV2-17.6 | CA-01 | P-V2-02-05401 |
| HU-055 | Consultar la galería de un huerto | RF-003, RF-057 | RC-I2-13 | RV2-03.1, RV2-03.2 | CA-01 | P-V2-08-05501 |
| HU-056 | Publicar una fotografía de avance | RF-127 | — | RV2-03.1, RV2-03.2 | CA-01 | P-V2-08-05601 |
| HU-057 | Adjuntar un clip opcional | RF-058 | — | — | CA-01 | P-V2-08-05701 |
| HU-058 | Consultar un aviso opcional | RF-083 | — | — | CA-01 | P-V2-08-05801 |
| HU-059 | Agendar una labor opcional | RF-144 | — | — | CA-01 | P-V2-08-05901 |
| HU-060 | Registrar un recurso de bodega | RF-060 | — | — | CA-01 | P-V2-09-06001 |
| HU-061 | Registrar movimientos de bodega | RF-063, RF-064, RF-104, RF-124, RF-147 | RC-I2-02, RC-I2-08, RC-I2-14 | RV2-09.1, RV2-09.2, RV2-15 | CA-01, CA-02, CA-03, CA-04, CA-05 | P-V2-09-06101, P-V2-09-06102, P-V2-09-06103, P-V2-09-06104, P-V2-09-06105 |
| HU-062 | Ubicar un lote en bodega | RF-062 | — | — | CA-01 | P-V2-09-06201 |
| HU-063 | Consultar el estado de un lote | RF-065, RF-103 | RC-I2-24 | RV2-14 | CA-01, CA-02 | P-V2-09-06301, P-V2-09-06302 |
| HU-064 | Resolver la actividad educativa | RF-111 | RC-I2-06 | — | CA-01 | P-V2-10-06401 |
| HU-065 | Solicitar la atribución de mi contribución | RF-148 | — | — | CA-01 | P-V2-10-06501 |
| HU-066 | Rectificar mi hito al corregir su evidencia | RF-046, RF-070, RF-074, RF-114, RF-145 | RC-I2-02 | RV2-10.2, RV2-13.3, RV2-16.2, RV2-17.2, RV2-17.4, RV2-17.5 | CA-01, CA-02, CA-03, CA-04, CA-05, CA-06 | P-V2-10-06601, P-V2-10-06602, P-V2-10-06603, P-V2-10-06604, P-V2-10-06605, P-V2-10-06606 |
| HU-067 | Entender un ajuste de puntos públicos | RF-128 | RC-I2-06 | RV2-17.6 | CA-01 | P-V2-10-06701 |
| HU-068 | Comparar comunidades en el ranking | RF-073 | RC-I2-02 | RV2-17.1, RV2-17.2, RV2-17.3, RV2-17.4, RV2-17.5, RV2-17.6, RV2-17.7 | CA-01 | P-V2-10-06801 |
| HU-069 | Reconocer un talento | RF-072, RF-138 | — | RV2-18.2 | CA-01, CA-02 | P-V2-10-06901, P-V2-10-06902 |
| HU-070 | Consultar el foro publicado | RF-076, RF-081 | — | RV2-20.1, RV2-20.2, RV2-20.3, RV2-20.4 | CA-01, CA-02 | P-V2-11-07001, P-V2-11-07002 |
| HU-071 | Responder un tema | RF-078 | — | — | CA-01 | P-V2-11-07101 |
| HU-072 | Consultar el estado de mi aporte del foro | RF-152 | — | — | CA-01 | P-V2-11-07201 |
| HU-073 | Rechazar un aporte pendiente | RF-115, RF-139 | RC-I2-24 | RV2-20.2 | CA-01, CA-02 | P-V2-11-07301, P-V2-11-07302 |
| HU-074 | Editar un aporte propio | RF-082 | — | — | CA-01 | P-V2-11-07401 |
| HU-075 | Retirar un aporte publicado | RF-080, RF-158 | RC-I2-16 | RV2-20.1, RV2-20.2, RV2-20.3, RV2-20.4 | CA-01, CA-02 | P-V2-11-07501, P-V2-11-07502 |
| HU-076 | Registrar un cuidado | RF-051, RF-096 | — | RV2-08.1, RV2-08.2 | CA-01 | P-V2-06-07601 |
| HU-077 | Registrar el baño previo a la cosecha | RF-052, RF-096 | — | RV2-08.1, RV2-08.2 | CA-01 | P-V2-06-07701 |
| HU-078 | Registrar el ritual de gratitud | RF-156 | — | — | CA-01 | P-V2-06-07801 |
| HU-079 | Registrar la limpieza | RF-054, RF-096 | — | RV2-08.1, RV2-08.2 | CA-01 | P-V2-06-07901 |
| HU-080 | Registrar el secado | RF-096, RF-102 | — | RV2-08.1, RV2-08.2 | CA-01 | P-V2-06-08001 |
| HU-081 | Identificar un lote empacado | RF-055, RF-096 | — | RV2-08.1, RV2-08.2 | CA-01 | P-V2-09-08101 |
| HU-082 | Consultar fotos de un cultivo | RF-100 | — | RV2-13.1 | CA-01 | P-V2-07-08201 |
| HU-083 | Actualizar una ficha comunitaria | RF-014 | — | — | CA-01 | P-V2-01-08301 |
| HU-084 | Actualizar una ficha del catálogo | RF-106 | RC-I2-24 | — | CA-01 | P-V2-05-08401 |
| HU-085 | Desactivar una selección del catálogo | RF-107 | — | RV2-06 | CA-01 | P-V2-05-08501 |
| HU-086 | Confirmar una contribución a la misión | RF-123, RF-149 | — | RV2-18.1, RV2-18.2 | CA-01, CA-02, CA-03 | P-V2-10-08601, P-V2-10-08602, P-V2-10-08603 |
| HU-087 | Consultar el resultado privado del hito | RF-070, RF-155 | RC-I2-06 | RV2-16.2, RV2-17.2 | CA-01, CA-02 | P-V2-10-08701, P-V2-02-08702 |
| HU-088 | Confirmar el hito después de una corrección | RF-159 | RC-I2-02 | RV2-17.4 | CA-01 | P-V2-10-08801 |
| HU-089 | Revocar la autorización de un líder | RF-034 | RC-I2-15 | — | CA-01 | P-V2-02-08901 |

## 4. Matriz de historias de calidad

| HU-Q | Historia de calidad | RC | RF relacionados | Criterios | Casos de prueba |
| --- | --- | --- | --- | --- | --- |
| HU-Q-01 | Consultar datos con tiempo acotado | RC-I2-04 | — | CA-01 | P-V2-13-Q0101 |
| HU-Q-02 | Abrir el huerto 3D desde el celular | RC-I2-04 | — | CA-01 | P-V2-13-Q0201 |
| HU-Q-03 | Completar recorridos repetibles | RC-I2-10 | — | CA-01, CA-02 | P-V2-14-Q0301, P-V2-12-Q0302 |
| HU-Q-04 | Acceder durante la evaluación | RC-I2-11 | — | CA-01, CA-02, CA-03 | P-V2-14-Q0401, P-V2-14-Q0402, P-V2-19-Q0403 |
| HU-Q-05 | Recuperar datos y evidencias | RC-I2-12 | — | CA-01, CA-02 | P-V2-14-Q0501, P-V2-14-Q0502 |
| HU-Q-06 | Operar la web con teclado | RC-I2-07, RC-I2-09 | — | CA-01 | P-V2-12-Q0601 |
| HU-Q-07 | Recuperar un envío con problemas | RC-I2-08 | — | CA-01, CA-02, CA-03 | P-V2-12-Q0701, P-V2-12-Q0702, P-V2-12-Q0703 |
| HU-Q-08 | Comprobar el alcance de mis permisos | RC-I2-13, RC-I2-15 | RF-003, RF-032 | CA-01, CA-02, CA-03, CA-04, CA-05, CA-06 | P-V2-15-Q0801, P-V2-15-Q0802, P-V2-15-Q0803, P-V2-15-Q0804, P-V2-15-Q0805, P-V2-15-Q0806 |
| HU-Q-09 | Verificar la integridad de un cambio | RC-I2-14, RC-I2-16 | — | CA-01, CA-02 | P-V2-15-Q0901, P-V2-15-Q0902 |
| HU-Q-10 | Comprobar las dependencias del diseño | RC-I2-17 | — | CA-01 | P-V2-16-Q1001 |
| HU-Q-11 | Diagnosticar una incidencia de V2 | RC-I2-18 | — | CA-01 | P-V2-16-Q1101 |
| HU-Q-12 | Modificar una recompensa sin alterar el historial | RC-I2-19 | — | CA-01 | P-V2-16-Q1201 |
| HU-Q-13 | Reproducir el resultado de una prueba | RC-I2-20 | — | CA-01 | P-V2-16-Q1301 |
| HU-Q-14 | Usar la web en los dispositivos previstos | RC-I2-21 | — | CA-01 | P-V2-17-Q1401 |
| HU-Q-15 | Mantener capacidad al ampliar recursos | RC-I2-22 | — | CA-01, CA-02 | P-V2-13-Q1501, P-V2-13-Q1502 |
| HU-Q-16 | Reproducir la instalación | RC-I2-23 | RF-126 | CA-01 | P-V2-16-Q1601 |
| HU-Q-17 | Consultar contenido educativo atribuible | RC-I2-24 | RF-023 | CA-01, CA-02 | P-V2-20-Q1701, P-V2-15-Q1702 |
| HU-Q-18 | Evaluar con datos de demostración aislados | RT-V2-01 | — | CA-01, CA-02, CA-03, CA-04 | P-V2-19-Q1801, P-V2-19-Q1802, P-V2-19-Q1803, P-V2-19-Q1804 |
| HU-Q-19 | Leer las vistas con diferentes perfiles de pantalla | RC-I2-09, RC-I2-21 | — | CA-01, CA-02 | P-V2-17-Q1901, P-V2-12-Q1902 |
| HU-Q-20 | Usar controles táctiles o con ratón | RC-I2-07, RC-I2-21 | RF-008 | CA-01 | P-V2-17-Q2001 |
| HU-Q-21 | Cargar el ranking en el entorno de referencia | RC-I2-05 | — | CA-01 | P-V2-13-Q2101 |

## 5. Matriz de requisitos de calidad

| RC | Requisito de calidad | Característica · subcaracterística | Historias de calidad | Historias funcionales | Decisiones de arquitectura | Casos de prueba |
| --- | --- | --- | --- | --- | --- | --- |
| RC-I2-01 | Completitud | Adecuación funcional · Completitud funcional | Criterio de salida | — | AD-V2-01 | — |
| RC-I2-02 | Correctitud | Adecuación funcional · Correctitud funcional | — | HU-015, HU-029, HU-030, HU-036, HU-048, HU-051, HU-052, HU-053, HU-054, HU-061, HU-066, HU-068, HU-088 | AD-V2-06, AD-V2-09 | P-V2-06-01501, P-V2-06-01502, P-V2-06-03001, P-V2-02-04801, P-V2-02-05102, P-V2-09-06101, P-V2-09-06102, P-V2-10-03601, P-V2-10-06601, P-V2-10-06602, P-V2-10-06801, P-V2-06-02904, P-V2-06-02905, P-V2-06-02906, P-V2-06-03002, P-V2-06-03003, P-V2-02-05301, P-V2-02-05401, P-V2-10-08801, P-V2-10-05203, P-V2-10-06604 |
| RC-I2-03 | Pertinencia y contexto | Adecuación funcional · Pertinencia funcional, Capacidad de interacción · Reconocibilidad de la adecuación | — | HU-011, HU-012, HU-013, HU-028, HU-034 | AD-V2-10 | P-V2-03-01101, P-V2-04-01201, P-V2-04-01301, P-V2-20-02803, P-V2-10-03401 |
| RC-I2-04 | Tiempo de consulta y escena | Eficiencia en el desempeño · Comportamiento temporal | HU-Q-01, HU-Q-02 | — | AD-V2-10 | P-V2-13-Q0101, P-V2-13-Q0201 |
| RC-I2-05 | Recursos iniciales | Eficiencia en el desempeño · Utilización de recursos | HU-Q-21 | HU-010 | AD-V2-07, AD-V2-10 | P-V2-13-01005, P-V2-13-Q2101 |
| RC-I2-06 | Avance y acción de aprendizaje | Capacidad de interacción · Capacidad de aprendizaje, Capacidad de interacción · Involucramiento del usuario, Capacidad de interacción · Autodescriptividad | — | HU-034, HU-035, HU-037, HU-064, HU-067, HU-087 | AD-V2-06, AD-V2-05 | P-V2-10-03401, P-V2-10-06401, P-V2-10-03403, P-V2-10-03503, P-V2-10-06701, P-V2-10-03701, P-V2-10-08701 |
| RC-I2-07 | Operación de recorridos | Capacidad de interacción · Facilidad de operación | HU-Q-06, HU-Q-20 | HU-012 | AD-V2-10 | P-V2-04-01202, P-V2-12-Q0601, P-V2-17-Q2001 |
| RC-I2-08 | Errores y recuperación | Capacidad de interacción · Protección contra errores de usuario, Capacidad de interacción · Asistencia al usuario, Capacidad de interacción · Autodescriptividad, Fiabilidad · Tolerancia a fallos | HU-Q-07 | HU-014, HU-016, HU-021, HU-052, HU-061 | AD-V2-11, AD-V2-05, AD-V2-10 | P-V2-07-01403, P-V2-12-01407, P-V2-07-01606, P-V2-01-02103, P-V2-02-05204, P-V2-09-06102, P-V2-12-Q0701, P-V2-12-Q0702, P-V2-12-Q0703 |
| RC-I2-09 | Inclusividad | Capacidad de interacción · Inclusividad | HU-Q-06, HU-Q-19 | HU-010, HU-012, HU-042 | AD-V2-10 | P-V2-03-01003, P-V2-04-01203, P-V2-04-04201, P-V2-12-Q0601, P-V2-17-Q1901, P-V2-12-Q1902 |
| RC-I2-10 | Ausencia de fallos en recorridos | Fiabilidad · Ausencia de fallos, Fiabilidad · Tolerancia a fallos | HU-Q-03 | — | AD-V2-12, AD-V2-10, AD-V2-11 | P-V2-14-Q0301, P-V2-12-Q0302 |
| RC-I2-11 | Disponibilidad de la evaluación | Fiabilidad · Disponibilidad | HU-Q-04 | — | AD-V2-12 | P-V2-14-Q0401, P-V2-14-Q0402, P-V2-19-Q0403 |
| RC-I2-12 | Copia y restauración | Fiabilidad · Capacidad de recuperación | HU-Q-05 | — | AD-V2-07, AD-V2-12 | P-V2-14-Q0501, P-V2-14-Q0502 |
| RC-I2-13 | Acceso a datos y HTTPS | Seguridad · Confidencialidad | HU-Q-08 | HU-011, HU-018, HU-055 | AD-V2-02, AD-V2-03 | P-V2-15-01102, P-V2-15-01803, P-V2-08-05501, P-V2-15-Q0801, P-V2-15-Q0802, P-V2-15-Q0805 |
| RC-I2-14 | Integridad | Seguridad · Integridad | HU-Q-09 | HU-014, HU-016, HU-035, HU-061 | AD-V2-04, AD-V2-11 | P-V2-07-01402, P-V2-07-01406, P-V2-07-01408, P-V2-07-01606, P-V2-07-01608, P-V2-09-06104, P-V2-10-03502, P-V2-15-Q0901 |
| RC-I2-15 | Identidad y vigencia | Seguridad · Autenticidad, Seguridad · Resistencia | HU-Q-08 | HU-001, HU-002, HU-022, HU-041, HU-089 | AD-V2-03, AD-V2-02 | P-V2-15-00101, P-V2-15-00102, P-V2-15-04102, P-V2-15-00201, P-V2-02-08901, P-V2-02-02202, P-V2-15-Q0803, P-V2-15-Q0804, P-V2-15-Q0806 |
| RC-I2-16 | Autoría | Seguridad · Responsabilidad y rendición de cuentas | HU-Q-09 | HU-026, HU-051, HU-052, HU-075 | AD-V2-03, AD-V2-06 | P-V2-02-02601, P-V2-02-05201, P-V2-02-05101, P-V2-11-07501, P-V2-15-Q0902 |
| RC-I2-17 | Modularidad | Mantenibilidad · Modularidad, Mantenibilidad · Reusabilidad | HU-Q-10 | — | AD-V2-01, AD-V2-09 | P-V2-16-Q1001 |
| RC-I2-18 | Diagnóstico | Mantenibilidad · Facilidad de analizar | HU-Q-11 | — | — | P-V2-16-Q1101 |
| RC-I2-19 | Cambio de recompensas | Mantenibilidad · Facilidad de modificar | HU-Q-12 | — | AD-V2-06, AD-V2-09 | P-V2-16-Q1201 |
| RC-I2-20 | Repetibilidad de pruebas | Mantenibilidad · Capacidad para ser probado | HU-Q-13 | — | AD-V2-09, AD-V2-12 | P-V2-16-Q1301 |
| RC-I2-21 | Dispositivos y navegadores | Flexibilidad · Adaptabilidad | HU-Q-14, HU-Q-19, HU-Q-20 | — | AD-V2-02, AD-V2-10 | P-V2-17-Q1401, P-V2-17-Q1901, P-V2-17-Q2001 |
| RC-I2-22 | Capacidad y escalabilidad | Eficiencia en el desempeño · Capacidad, Flexibilidad · Escalabilidad | HU-Q-15 | — | AD-V2-01 | P-V2-13-Q1501, P-V2-13-Q1502 |
| RC-I2-23 | Instalación y coexistencia | Compatibilidad · Coexistencia, Flexibilidad · Instalabilidad | HU-Q-16 | HU-040 | AD-V2-12, AD-V2-04 | P-V2-18-04001, P-V2-16-Q1601 |
| RC-I2-24 | Procedencia | Protección · Restricción operativa, Protección · Identificación de riesgos, Protección · Protección ante fallos, Protección · Advertencia de peligro | HU-Q-17 | HU-006, HU-011, HU-028, HU-063, HU-073, HU-084 | AD-V2-05, AD-V2-06 | P-V2-05-00603, P-V2-05-01103, P-V2-05-08401, P-V2-20-02801, P-V2-09-06302, P-V2-11-07302, P-V2-20-Q1701, P-V2-15-Q1702 |

## 6. Matriz ISO/IEC 25010

| Característica (prioridad) | Subcaracterística | Clase en el Anexo B | RC | Historias de calidad | Decisión o sección de arquitectura |
| --- | --- | :---: | --- | --- | --- |
| Adecuación funcional (5) | Completitud funcional | P | RC-I2-01 | — | AD-V2-01 |
| Adecuación funcional (5) | Correctitud funcional | P | RC-I2-02 | — | AD-V2-06, AD-V2-09 |
| Adecuación funcional (5) | Pertinencia funcional | P | RC-I2-03 | — | AD-V2-10 |
| Eficiencia en el desempeño (3) | Comportamiento temporal | P | RC-I2-04 | HU-Q-01, HU-Q-02 | AD-V2-10 |
| Eficiencia en el desempeño (3) | Utilización de recursos | P | RC-I2-05 | HU-Q-21 | AD-V2-07, AD-V2-10 |
| Eficiencia en el desempeño (3) | Capacidad | P | RC-I2-22 | HU-Q-15 | AD-V2-01 |
| Compatibilidad (2) | Coexistencia | A | RC-I2-23 | HU-Q-16 | AD-V2-12 |
| Compatibilidad (2) | Interoperabilidad | A | P-V2-03 | — | AD-V2-10 |
| Capacidad de interacción (5) | Reconocibilidad de la adecuación | P | RC-I2-03 | — | AD-V2-10 |
| Capacidad de interacción (5) | Capacidad de aprendizaje | P | RC-I2-06 | — | Sección 4.5, sección 4.11 |
| Capacidad de interacción (5) | Facilidad de operación | E | RC-I2-07 | HU-Q-06, HU-Q-20 | AD-V2-10 |
| Capacidad de interacción (5) | Protección contra errores de usuario | E | RC-I2-08 | HU-Q-07 | AD-V2-11 |
| Capacidad de interacción (5) | Involucramiento del usuario | E | RC-I2-06 | — | AD-V2-06 |
| Capacidad de interacción (5) | Inclusividad | E | RC-I2-09 | HU-Q-06, HU-Q-19 | AD-V2-10 |
| Capacidad de interacción (5) | Asistencia al usuario | P | RC-I2-08 | HU-Q-07 | Sección 4.1 |
| Capacidad de interacción (5) | Autodescriptividad | P | RC-I2-06, RC-I2-08 | HU-Q-07 | AD-V2-05 |
| Fiabilidad (4) | Ausencia de fallos | E | RC-I2-10 | HU-Q-03 | AD-V2-12 |
| Fiabilidad (4) | Disponibilidad | E | RC-I2-11 | HU-Q-04 | AD-V2-12 |
| Fiabilidad (4) | Tolerancia a fallos | P | RC-I2-08, RC-I2-10 | HU-Q-07, HU-Q-03 | AD-V2-10, AD-V2-11 |
| Fiabilidad (4) | Capacidad de recuperación | P | RC-I2-12 | HU-Q-05 | AD-V2-07, AD-V2-12 |
| Seguridad (4) | Confidencialidad | E | RC-I2-13 | HU-Q-08 | AD-V2-02, AD-V2-03 |
| Seguridad (4) | Integridad | E | RC-I2-14 | HU-Q-09 | AD-V2-04, AD-V2-11 |
| Seguridad (4) | No repudio | F | — | — | — |
| Seguridad (4) | Responsabilidad y rendición de cuentas | P | RC-I2-16 | HU-Q-09 | AD-V2-03, AD-V2-06 |
| Seguridad (4) | Autenticidad | E | RC-I2-15 | HU-Q-08 | AD-V2-03 |
| Seguridad (4) | Resistencia | P | RC-I2-15 | HU-Q-08 | AD-V2-02 |
| Mantenibilidad (5) | Modularidad | E | RC-I2-17 | HU-Q-10 | AD-V2-01 |
| Mantenibilidad (5) | Reusabilidad | A | RC-I2-17 | HU-Q-10 | AD-V2-09 |
| Mantenibilidad (5) | Facilidad de analizar | E | RC-I2-18 | HU-Q-11 | Sección 6.3 |
| Mantenibilidad (5) | Facilidad de modificar | E | RC-I2-19 | HU-Q-12 | AD-V2-06, AD-V2-09 |
| Mantenibilidad (5) | Capacidad para ser probado | E | RC-I2-20 | HU-Q-13 | AD-V2-09, AD-V2-12 |
| Flexibilidad (3) | Adaptabilidad | E | RC-I2-21 | HU-Q-14, HU-Q-19, HU-Q-20 | AD-V2-02, AD-V2-10 |
| Flexibilidad (3) | Escalabilidad | E | RC-I2-22 | HU-Q-15 | AD-V2-01 |
| Flexibilidad (3) | Instalabilidad | P | RC-I2-23 | HU-Q-16 | AD-V2-04, AD-V2-12 |
| Flexibilidad (3) | Reemplazabilidad | F | — | — | — |
| Protección (3) | Restricción operativa | P | RC-I2-24 | HU-Q-17 | Sección 6.4 |
| Protección (3) | Identificación de riesgos | P | RC-I2-24 | HU-Q-17 | AD-V2-05 |
| Protección (3) | Protección ante fallos | P | RC-I2-24 | HU-Q-17 | AD-V2-05, AD-V2-06 |
| Protección (3) | Advertencia de peligro | P | RC-I2-24 | HU-Q-17 | Sección 6.4 |
| Protección (3) | Integración segura | F | — | — | — |

## 7. Matriz de reglas de negocio

| Regla | Nombre | RF que la aplican | Historias | Módulos | Clases responsables | Documentos de diseño que la citan |
| --- | --- | --- | --- | --- | --- | --- |
| RV2-01 | Autoridad y ámbito | RF-013, RF-032 | HU-016, HU-023, HU-026, HU-041, HU-Q-08 | M1, M2 | `ServicioComunidades`, `AutorizacionAmbito` | 04 |
| RV2-02 | Cuenta, aceptaciones y pertenencia | RF-018, RF-020, RF-087, RF-125 | HU-021, HU-024, HU-046 | M1, M2 | `ServicioComunidades`, `ServicioCuentas` | 08 |
| RV2-03.1 | Publicación de la revisión vigente | RF-001, RF-003, RF-013, RF-015, RF-090, RF-091, RF-127 | HU-003, HU-005, HU-010, HU-011, HU-023, HU-047, HU-048, HU-055, HU-056, HU-Q-08 | M2, M3, M4, M6, M7 | `ServicioConsultaPublica`, `ServicioComunidades`, `ServicioFichaHuerto`, `ServicioRevisionInstitucional`, `ServicioEvidencias` | 04, 06, 08 |
| RV2-03.2 | Pérdida de publicación | RF-001, RF-003, RF-013, RF-015, RF-090, RF-091, RF-093, RF-127 | HU-003, HU-005, HU-010, HU-011, HU-023, HU-036, HU-047, HU-048, HU-051, HU-055, HU-056, HU-Q-08 | M2, M3, M4, M6, M7 | `ServicioConsultaPublica`, `ServicioComunidades`, `ServicioFichaHuerto`, `ServicioRevisionInstitucional`, `ServicioVisibilidadPublica`, `ServicioEvidencias` | 04, 06, 08 |
| RV2-04 | Estructura 3D | RF-007, RF-011 | HU-012, HU-025 | M3, M6 | `ServicioConsultaPublica`, `ServicioFichaHuerto` | 08 |
| RV2-05 | Especies y cultivos | RF-026, RF-027, RF-050, RF-132 | HU-008, HU-009, HU-012, HU-042 | M3, M7 | `ServicioCultivos`, `ServicioActividades` | — |
| RV2-06 | Procedencia institucional | RF-021, RF-024, RF-105, RF-107, RF-108, RF-118 | HU-006, HU-011, HU-027, HU-028, HU-085 | M5 | `ServicioPlantas`, `ServicioCatalogo`, `ServicioAprender` | 06, 08 |
| RV2-07.1 | Información pública | — | — | — | — | 04 |
| RV2-07.2 | Información reservada | — | — | — | — | 04 |
| RV2-08.1 | Evidencia fotográfica | RF-038, RF-096 | HU-014, HU-016, HU-029, HU-030, HU-076, HU-077, HU-079, HU-080, HU-081 | M7 | `ServicioEvidencias`, `ServicioActividades` | — |
| RV2-08.2 | Fecha del hecho | RF-038, RF-096, RF-097 | HU-014, HU-016, HU-029, HU-030, HU-076, HU-077, HU-079, HU-080, HU-081 | M7 | `ServicioEvidencias`, `ServicioActividades` | — |
| RV2-09.1 | Reenvío de una operación | RF-039, RF-134, RF-147 | HU-014, HU-016, HU-061 | M7, M9 | `ServicioActividades`, `ServicioBodega` | — |
| RV2-09.2 | Identidad de la operación | RF-039, RF-134, RF-147 | HU-014, HU-016, HU-061 | M7, M9 | `ServicioActividades`, `ServicioBodega` | — |
| RV2-10.1 | Corrección e historial | RF-042 | HU-016 | M7 | `ServicioActividades` | — |
| RV2-10.2 | Efectos de la corrección | RF-042, RF-046 | HU-015, HU-016, HU-066 | M7 | `ServicioActividades`, `EvaluadorLunar` | — |
| RV2-11.1 | Instante y zona de evaluación | RF-044, RF-045, RF-047, RF-084 | HU-015, HU-019, HU-030, HU-031 | M7 | `EvaluadorLunar`, `ServicioCalendario` | — |
| RV2-11.2 | Regla o fase ausente | RF-044, RF-045, RF-047, RF-084, RF-157 | HU-015, HU-019, HU-029, HU-030, HU-031 | M7 | `EvaluadorLunar`, `ServicioCalendario` | 08 |
| RV2-12.1 | Preparación y siembra | RF-045, RF-047, RF-101, RF-108, RF-157 | HU-015, HU-028, HU-029, HU-030, HU-031 | M5, M7 | `EvaluadorLunar`, `ServicioActividades`, `ServicioAprender` | 08 |
| RV2-12.2 | Cosecha de hojas, flores y frutos | RF-045, RF-108, RF-160 | HU-015, HU-028, HU-030 | M5, M7 | `EvaluadorLunar`, `ServicioAprender` | — |
| RV2-12.3 | Cosecha de semillas y raíces | RF-045, RF-108, RF-160 | HU-015, HU-028, HU-030 | M5, M7 | `EvaluadorLunar`, `ServicioAprender` | 08 |
| RV2-12.4 | Hechos y aplicación de la regla | RF-045, RF-047, RF-108 | HU-015, HU-028, HU-030, HU-031 | M5, M7 | `EvaluadorLunar`, `ServicioAprender` | 08 |
| RV2-13.1 | Lista aplicable | RF-047, RF-100 | HU-015, HU-030, HU-031, HU-082 | M7 | `EvaluadorLunar`, `ServicioEvidencias` | — |
| RV2-13.2 | Resultado y motivo | RF-047, RF-099 | HU-015, HU-030, HU-031 | M7 | `EvaluadorLunar`, `ServicioChecklist` | — |
| RV2-13.3 | Efecto sobre el respaldo | RF-046, RF-047 | HU-015, HU-016, HU-030, HU-031, HU-066 | M7 | `EvaluadorLunar` | — |
| RV2-14 | Lote y etiqueta | RF-065, RF-103 | HU-063 | M9 | `ServicioBodega` | 08 |
| RV2-15 | Bodega y existencias | RF-059, RF-061, RF-063, RF-064 | HU-033, HU-061 | M9 | `ServicioBodega` | 08 |
| RV2-16.1 | Vigencia de campaña | RF-069, RF-110, RF-137 | HU-028, HU-034, HU-035 | M10 | `ServicioMisiones`, `ServicioPuntaje` | — |
| RV2-16.2 | Recompensa del huerto | RF-069, RF-070, RF-110 | HU-028, HU-034, HU-035, HU-066, HU-087 | M10 | `ServicioMisiones`, `ServicioPuntaje` | — |
| RV2-17.1 | Vigencia del respaldo | RF-073, RF-112, RF-113, RF-151 | HU-012, HU-036, HU-052, HU-068 | M6, M10 | `ServicioPuntaje`, `ServicioConsultaPublica` | — |
| RV2-17.2 | Puntos del tablero privado | RF-070, RF-073, RF-112, RF-113, RF-151 | HU-012, HU-035, HU-036, HU-052, HU-066, HU-068, HU-087 | M6, M10 | `ServicioPuntaje`, `ServicioConsultaPublica` | 04 |
| RV2-17.3 | Verificación institucional y puntos públicos | RF-073, RF-094, RF-112, RF-113, RF-151, RF-154 | HU-012, HU-036, HU-052, HU-053, HU-054, HU-068 | M4, M6, M10 | `ServicioPuntaje`, `ServicioRevisionInstitucional`, `ServicioConsultaPublica` | 08 |
| RV2-17.4 | Cambio y recuperación | RF-073, RF-074, RF-112, RF-113, RF-145, RF-151, RF-159 | HU-012, HU-036, HU-052, HU-066, HU-068, HU-088 | M6, M10 | `ServicioPuntaje`, `ServicioConsultaPublica` | — |
| RV2-17.5 | Respaldos alternativos y decisión desfavorable | RF-073, RF-112, RF-113, RF-114, RF-145, RF-151, RF-154 | HU-012, HU-036, HU-052, HU-053, HU-054, HU-066, HU-068 | M6, M10 | `ServicioPuntaje`, `ServicioConsultaPublica` | — |
| RV2-17.6 | Explicación del puntaje | RF-073, RF-093, RF-112, RF-113, RF-128, RF-151 | HU-003, HU-012, HU-036, HU-051, HU-052, HU-053, HU-054, HU-067, HU-068 | M3, M6, M10 | `ServicioPuntaje`, `ServicioVisibilidadPublica`, `ServicioConsultaPublica` | 04 |
| RV2-17.7 | Posición y orden | RF-073, RF-112, RF-113, RF-151 | HU-012, HU-036, HU-052, HU-068 | M6, M10 | `ServicioPuntaje`, `ServicioConsultaPublica` | — |
| RV2-18.1 | Acreditación individual | RF-071, RF-123, RF-149, RF-153 | HU-037, HU-086 | M10 | `ServicioProgreso`, `ServicioMisiones` | — |
| RV2-18.2 | Nivel y talento | RF-071, RF-138, RF-149, RF-153 | HU-037, HU-069, HU-086 | M10 | `ServicioProgreso`, `ServicioMisiones` | — |
| RV2-19 | Insignia heredada | RF-066, RF-067, RF-068 | HU-018 | M10 | `ServicioRetos` | 08 |
| RV2-20.1 | Participación | RF-076, RF-080 | HU-070, HU-075 | M11 | `ServicioForo` | — |
| RV2-20.2 | Revisión de una versión pendiente | RF-076, RF-080, RF-139 | HU-070, HU-073, HU-075 | M11 | `ServicioForo` | — |
| RV2-20.3 | Edición | RF-076, RF-080 | HU-070, HU-075 | M11 | `ServicioForo` | — |
| RV2-20.4 | Retiro de una publicación | RF-076, RF-080, RF-158 | HU-070, HU-075 | M11 | `ServicioForo` | 06, 08 |

## 8. Matriz de restricciones transversales

| ID | Obligación | Aplicación en el diseño | Foco de revisión |
| --- | --- | --- | --- |
| RNF-001 | Textos de navegación, instrucciones, validaciones y estados en español. | El catálogo `Mensaje` (MSG-01 a MSG-55) centraliza los textos que muestra la interfaz. | Recorrer los flujos principales y comprobar HU-Q-07/CA-01. |
| RT-V2-01 | El demostrador usa datos ficticios e identifica la procedencia del contenido. | Conjunto de demostración aislado y datos ficticios por perfil (AD-V2-12). | Inspeccionar datos, avisos y cuentas de prueba (HU-Q-18, P-V2-19). |
| RT-V2-02 | Cada una de las tres aceptaciones tiene identidad propia. | Tabla `aceptacion` con una fila por cuenta y versión de documento, registrada por `ServicioCuentas`. | Registrar una cuenta y publicar una versión nueva de un documento (RF-087 a RF-089, RF-125, HU-021). |
| RT-V2-03 | El contenido medicinal es educativo, atribuido y sin diagnósticos, recetas ni dosis. | Contenido institucional de solo lectura y atribuido en `FichaCatalogoVersion` (RC-I2-24). | Intentar editar contenido medicinal como líder y revisar la fuente visible (RF-023, RF-024). |
| RT-V2-04 | La versión se entrega como aplicación web y la arquitectura registra sus decisiones. | Monolito modular con interfaz web y decisiones AD-V2-01 a AD-V2-12 en la [arquitectura detallada](Diseno_V2_detalle_techmOS.md#parte-ii--arquitectura-detallada-de-huertos-medicinales-comunitarios-v2). | Construir la imagen y abrir la URL del candidato (P-V2-19). |

## Actualización de integración V2

La revisión del candidato del 16 de diciembre de 2026 actualiza las condiciones de las misiones, sus evidencias, la privacidad y los criterios de recuperación. Véase [Correcciones V2](Correcciones_V2_techmOS.md), con su trazabilidad a los requisitos y observaciones.
