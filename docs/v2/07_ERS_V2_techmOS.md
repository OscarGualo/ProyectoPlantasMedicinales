# Especificación de requisitos de software · Versión 2

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
ERS 2.3 · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza

## 0. Control del documento

| Campo | Valor |
| --- | --- |
| Edición | 2.3 · Revisión de presentación y actualización de evidencias |
| Edición original | 15 de diciembre de 2026 |
| Autoría | Equipo techmOS |
| Revisión y validación | Incorpora las decisiones de diseño y la evidencia disponible para el candidato. El Anexo C registra la inspección y el §10.1 identifica las decisiones y verificaciones pendientes de cierre. |
| Línea base técnica V1 | `develop` en `8108ab28e3901e4f6394a157f24a17481d718e60` |
| Código de referencia V2 | `develop` en [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [GitHub Actions](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) |
| Plan de referencia | [Plan de la iteración 2, edición 2.2](Plan_de_iteracion_2_techmOS.md), actualización del plan 2.1 del 8 de diciembre de 2026. |

La revisión de V1 registra 94 pruebas Java y 21 recorridos en la CI del commit identificado. Los 82 protocolos del informe de V1 son un inventario adicional para regresión. Los requisitos de este documento describen el producto objetivo. La comprobación del candidato de V2 y sus brechas de aceptación constan en la [Auditoría de la V2](Auditoria_V2_techmOS.md). [Commit de V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/8108ab28e3901e4f6394a157f24a17481d718e60) · [CI de V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/43440381941).

| Edición | Cambio |
| --- | --- |
| V1, edición documental 2.2.1 | ERS de partida con RF-001 a RF-086 y RNF-001 a RNF-021. Define el primer incremento y capacidades posteriores. |
| V2, edición documental 2.0 | Consolida el alcance V2. Separa obligaciones, reglas, datos y diseño. Incorpora revisión institucional, checklist, juego, foro, catálogo y criterios de calidad verificables. |
| V2, edición documental 2.1 | Precisa el recálculo de puntos y las reglas lunares, divide historias por objetivo y actor y registra la inspección de requisitos. |
| V2, edición documental 2.2 | Alinea el flujo de campaña con las reglas vigentes, renumera los criterios por historia, recupera la concordancia del historial de RF y detalla las tareas para estimar por historia. |
| V2, edición documental 2.3 | Incorpora clips, agenda y avisos al alcance. Precisa reglas y permisos del diseño, contrasta el candidato y registra brechas de conformidad y evidencias de entrega. |
| Revisión del 17 de diciembre | Conserva el alcance de la edición 2.3. Actualiza la referencia técnica, las pruebas y el seguimiento de las misiones de siembra y cosecha. |

**Contenido.** [Introducción](#1-introducción) · [Descripción general](#2-descripción-general) · [Requisitos funcionales](#3-requisitos-funcionales) · [Reglas de negocio](#4-reglas-de-negocio) · [Datos](#5-requisitos-de-datos) · [Interfaces y mensajes](#6-interfaces-externas-y-mensajes) · [Calidad](#7-requisitos-de-calidad) · [Restricciones](#8-restricciones-y-obligaciones-transversales) · [Verificación](#9-verificación-y-trazabilidad) · [Decisiones y glosario](#10-decisiones-glosario-y-cambios).

## 1. Introducción

### 1.1 Propósito y lectores

Especificar los comportamientos y condiciones de aceptación de la aplicación web educativa de huertos medicinales comunitarios. La profesora y el equipo evaluador pueden identificar el valor y los límites del producto. Análisis, diseño, desarrollo y pruebas comparten los mismos términos, reglas, estados y resultados esperados.

### 1.2 Alcance de la V2

La V2 conserva la consulta en el mapa del Ecuador, ficha y recorrido 3D, plantas atribuidas a su fuente, calendario lunar, gestión autorizada, registro de siembras y correcciones con historial. Amplía estos recorridos con gestión de comunidades y participantes, aceptaciones al registrarse, validación institucional, catálogo general, Aprender y Fuentes, configuración del huerto, ciclo completo con evidencias, bodega, misiones, puntos, niveles, talentos, ranking y foro moderado.

El producto funciona en la web y en español. La representación 3D es esquemática y configurable mediante plantillas. El juego usa una campaña y las misiones del plan. El foro admite temas y un nivel de respuestas. La bodega registra espacios, lotes y movimientos. La V2 incluye la agenda, los avisos internos y la opción de adjuntar un clip a la evidencia de un hecho. Cada hecho confirmado conserva su foto obligatoria. Aplicaciones móviles nativas, edición libre de geometría, mensajería privada y avisos externos quedan fuera de esta entrega.

### 1.3 Convenciones

- Un **RF** expresa una obligación funcional observable. La ficha incluye identificador, título, enunciado, prioridad, alcance, estabilidad, fuente, estado, revisión y forma de verificación. El título usa un verbo en infinitivo.
- **Prioridad alta** ordena primero dependencias, recorridos indispensables y riesgos de pérdida de datos, permisos o puntajes. **Media** ordena resultados de apoyo, refinamientos y capacidades que pueden integrarse después de sus dependencias. El campo **Alcance** identifica las obligaciones incluidas. La prioridad de una capacidad ordena su trabajo y la obligatoriedad de un dato se indica en su regla. La implementación de los talentos puede simplificarse dentro del mínimo del plan, que exige reconocimiento interno con criterio y evidencia.
- **Estabilidad** indica si el comportamiento está definido. **Estado** describe la madurez del requisito. Las decisiones de diseño citadas en la fuente precisan el comportamiento. La evidencia y el resultado de ejecución se registran por separado.
- **Revisión** identifica el cambio en la obligación. V1 señala continuidad sin cambio material. V2 señala una obligación nueva, modificada o precisada. Se conservan los IDs de V1 y los nuevos se asignan desde RF-087.
- Una **regla de negocio (RV2)** expresa una política o una derivación de negocio. Los RF consumen esas reglas. Una **HU** expresa la meta de un perfil y sus **CA** describen resultados comprobables. **P-V2** identifica una familia de pruebas prevista.
- Los identificadores **OB**, **RP** y **CG** proceden del plan. La matriz de obligaciones y sus trazas se puede consultar por [fuente o por requisito](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md).

### 1.4 Fuentes

| ID | Referencia y uso |
| --- | --- |
| V1 | [ERS de referencia](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/8108ab28e3901e4f6394a157f24a17481d718e60/docs/ERS-TechmOS.md), [visión y alcance](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/8108ab28e3901e4f6394a157f24a17481d718e60/docs/v1/01_Vision_y_alcance_techmOS.md) y [protocolos ejecutados](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/8108ab28e3901e4f6394a157f24a17481d718e60/docs/v1/Casos_de_prueba_ejecutados_I1_v1.md). |
| DEF | EPN, *Definición del proyecto Huertos Medicinales Comunitarios*, período 2026B, pp. 1–2. Define perfiles, huertos, ciclo, bodega, juego y foro. |
| OB | EPN, *Retroalimentación general versión 1*, p. 1. Enumera 15 obligaciones funcionales y 15 subcaracterísticas de calidad explícitas. |
| RP | Recomendaciones de la profesora comunicadas por el equipo tras la demostración de V1. |
| CG | Consigna *Producto Completo Versión 2* del aula virtual, puntos 1–7. |
| PLAN | [Plan de la iteración 2 de techmOS](Plan_de_iteracion_2_techmOS.md), edición 2.2. Las referencias §2 a §10 identifican sus secciones. |
| DIS | Gabriel Vinueza, *Ajustes a la ERS para alinearla con el diseño de la V2*, y [diseño detallado](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Diseno_V2_detalle_techmOS.md), revisión fijada al candidato. |
| MSP | Ministerio de Salud Pública del Ecuador, [Lineamientos de huertos medicinales](https://www.salud.gob.ec/wp-content/uploads/2022/09/MSP-Lineamientos-implementaci%D0%B2n-huertos-medicinales-PNA-2017-2.pdf), 2017. Bodega y secado, pp. impresas 24–25. Poscosecha, pp. 50–52. Anexos para plantas y saberes. |
| LEY | Ecuador, Ley Orgánica de Protección de Datos Personales, [Registro Oficial 459](https://www.registroficial.gob.ec/quinto-suplemento-al-registro-oficial-no-459/). |
| CAL | [ISO/IEC/IEEE 29148:2018](https://www.iso.org/standard/72089.html), [ISO/IEC 25010:2023](https://www.iso.org/standard/78176.html), [ISO/IEC 25030:2019](https://www.iso.org/standard/72116.html) e [ISO/IEC 25019:2023](https://www.iso.org/standard/78177.html). Orientan la redacción, selección, medición y validación. |
| FOR | EPN, ejemplo académico *Examen 2B - G3*, y plantillas del aula de Historias de Usuario y Casos de Prueba. Referencias de estructura, redacción y formato. |

## 2. Descripción general

### 2.1 Perspectiva del producto

La comunidad realiza actividades en el huerto real. La aplicación conserva lo que se observa y documenta, muestra información autorizada a la ciudadanía y permite seguir el progreso del huerto virtual. El calendario apoya la planificación y las reglas aprobadas permiten verificar la condición lunar de un hecho. Los roles del MSP en la demostración actúan sobre datos ficticios identificados. Su revisión en esa instancia representa el procedimiento del producto.

```mermaid
flowchart LR
    C[Comunidad y huerto real] --> L[Líder autorizado]
    P[Participante] --> S[Huertos Medicinales Comunitarios]
    L --> S
    M[Representante MSP] --> S
    F[Moderador] --> S
    V[Visitante] --> S
    S --> B[Mapa base]
    D[Fuentes institucionales y referencia lunar] --> S
```

### 2.2 Capacidades y paquetes

| Capacidad | Resultado para el usuario | Paquete del plan |
| --- | --- | --- |
| C1. Consulta pública | Encontrar huertos publicados, su ficha, fuentes y alternativas de consulta. | I2-03, I2-08 |
| C2. Huerto virtual | Configurar y explorar la distribución, la cerca y los cultivos por zona. | I2-03 |
| C3. Comunidades, catálogo y cultivos | Gestionar comunidad, miembros y huertos. Consultar y seleccionar fichas institucionales y lecciones. | I2-01, I2-02, I2-03 |
| C4. Autoridad y acceso | Registrar personas, guardar aceptaciones, autorizar líderes y revisar huertos e hitos. | I2-01, I2-02 |
| C5. Calendario, ciclo y saberes | Registrar cada etapa con evidencia, revisar el checklist y consultar la evolución. | I2-04 |
| C6. Bodega | Identificar espacios, recursos, movimientos y lotes con su origen. | I2-05 |
| C7. Juego | Aprender, iniciar misiones, documentar avances y consultar puntos, niveles, insignias, talentos y ranking. | I2-06, I2-08 |
| C8. Foro | Intercambiar experiencias con aprobación y moderación trazables. | I2-07 |

### 2.3 Perfiles y permisos

El líder es escogido por la comunidad y autorizado por el MSP. El registro de una cuenta normal concede acceso de participante. El ejercicio de facultades sobre una comunidad o un huerto requiere su vínculo o asignación. Si una persona tiene varios perfiles, cada operación se evalúa según el permiso aplicable y su ámbito vigente.

| Operación | Visitante | Participante | Líder | Representante MSP | Moderador |
| --- | --- | --- | --- | --- | --- |
| Consultar mapa, huertos públicos, Aprender, Fuentes, ranking y foro publicado | Sí | Sí | Sí | Sí | Sí |
| Gestionar cuenta y solicitar vínculo | Registro inicial | Propia cuenta | Según su perfil de usuario | Según su perfil de usuario | Según su perfil de usuario |
| Gestionar comunidad, huerto, plantas y cultivos | — | — | Asignación vigente | Consultar dentro de su ámbito para revisar | — |
| Revisar vínculo comunitario, registrar actividad, validar checklist y gestionar bodega | — | Solicitar vínculo y atribución | Asignación vigente | Consultar evidencias pertinentes a la revisión | — |
| Habilitar o revocar autorización del líder y decidir sobre huertos o hitos | — | — | Presentar o subsanar | Permiso y ámbito de revisión | — |
| Gestionar catálogo institucional | — | — | Seleccionar y vincular fichas | Permiso explícito de catálogo | — |
| Iniciar misión y consultar progreso | Consulta pública | Propio y su comunidad según función | Propio y huertos asignados | Consulta autorizada de hitos | — |
| Enviar temas o respuestas | — | Vínculo y reglas vigentes | Con su perfil de participante | Con su perfil de participante | Con su perfil de participante |
| Aprobar o rechazar aportes pendientes | — | — | Comunidad autora | — | — |
| Retirar un aporte publicado | — | — | — | — | Ámbito de moderación |

La matriz delimita funciones. Los perfiles de revisión acceden a los datos pertinentes de su expediente. La consulta de un huerto publicado o la comparación en el ranking no concede acceso a contactos, datos de miembros, archivos privados o versiones históricas.

### 2.4 Entorno, supuestos y dependencias

El entorno de evaluación es una aplicación web publicada por HTTPS con datos de demostración y cuentas temporales. Se verifican los recorridos acordados en escritorio, laptop, tableta y celular según la matriz del [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md). El producto depende de fichas con fuentes avaladas, datos de croquis, convenciones lunares aprobadas para las prácticas, mapa base y disponibilidad del entorno. El servicio cartográfico y la escena pueden fallar de manera independiente. En esos casos se conserva la consulta textual cuando los datos del producto estén disponibles.

## 3. Requisitos funcionales

Cada ficha describe una obligación. Los vínculos de historia, criterio y caso abren el escenario que la concreta. «Prueba» indica una ejecución prevista, «Inspección» una revisión de artefactos y «Demostración» un recorrido observable. La ejecución se registra por caso y versión del producto.

| Área funcional | Requisitos |
| --- | ---: |
| [3.1 Consulta pública e identidad](#31-consulta-pública-e-identidad) | 8 |
| [3.2 Huerto virtual y cultivos](#32-huerto-virtual-y-cultivos) | 15 |
| [3.3 Comunidad, catálogo y aprendizaje](#33-comunidad-catálogo-y-aprendizaje) | 19 |
| [3.4 Cuenta, autoridad y revisión institucional](#34-cuenta-autoridad-y-revisión-institucional) | 22 |
| [3.5 Ciclo, calendario y lista de chequeo](#35-ciclo-calendario-y-lista-de-chequeo) | 45 |
| [3.6 Bodega y lotes](#36-bodega-y-lotes) | 11 |
| [3.7 Juego, progreso y ranking](#37-juego-progreso-y-ranking) | 28 |
| [3.8 Foro y moderación](#38-foro-y-moderación) | 11 |
| [3.9 Continuidad de los datos](#39-continuidad-de-los-datos) | 1 |

### 3.1 Consulta pública e identidad

Localizar huertos de Ecuador y consultar su información pública en español.

**Capacidad y paquete.** C1 · I2-03 e I2-08.

<a name="rf-001"></a>

#### RF-001 · Mostrar los huertos publicados

Al abrir el mapa del Ecuador, el sistema debe mostrar un marcador identificable por cada huerto elegible para consulta pública según RV2-03.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-010/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-01).  
**Verificación prevista.** Prueba · [P-V2-03-01001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01001).

<a name="rf-002"></a>

#### RF-002 · Abrir la ficha desde el mapa

Cuando una persona seleccione un marcador, el sistema debe abrir la ficha pública del mismo huerto, con acceso a su escena y cultivos.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-011/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-01).  
**Verificación prevista.** Prueba · [P-V2-03-01101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01101).

<a name="rf-003"></a>

#### RF-003 · Restringir la consulta pública de un huerto privado

Ante una consulta pública a una ficha fuera del ámbito de RV2-03.1 y RV2-03.2, el sistema debe devolver MSG-14 sin revelar la ficha ni la razón de su indisponibilidad.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-011/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-02), [HU-055/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055-ca-01), [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02).  
**Verificación prevista.** Prueba · [P-V2-15-01102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-01102).

<a name="rf-004"></a>

#### RF-004 · Bloquear la publicación sin ubicación

Cuando el líder solicite publicar un huerto sin coordenadas registradas, el sistema debe conservarlo privado y señalar la ubicación por completar con MSG-21.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-005/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-02).  
**Verificación prevista.** Prueba · [P-V2-03-00502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-00502).

<a name="rf-005"></a>

#### RF-005 · Mostrar el mapa sin huertos

Cuando no haya huertos elegibles para el mapa y la consulta esté disponible, el sistema debe mostrar el estado vacío MSG-42 sin marcadores de huertos.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-010/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-02).  
**Verificación prevista.** Prueba · [P-V2-03-01002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01002).

<a name="rf-006"></a>

#### RF-006 · Ofrecer la lista cuando falle el mapa

Cuando el mapa base falle y los datos del producto sigan disponibles, el sistema debe mostrar MSG-43 y una lista enlazada de los huertos elegibles.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-010/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-03).  
**Verificación prevista.** Prueba · [P-V2-03-01003](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01003).

<a name="rf-015"></a>

#### RF-015 · Publicar la ficha validada del huerto

Cuando el líder confirme la publicación de un huerto elegible conforme a RV2-03, el sistema debe habilitar la consulta pública de su revisión vigente y de los contenidos autorizados de ese huerto.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-02, OB-08, RP-06, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-005/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-00501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-00501).

<a name="rf-116"></a>

#### RF-116 · Identificar el nombre del producto

Al abrir una vista de la aplicación, el sistema debe identificar Huertos Medicinales Comunitarios en su cabecera o zona de identidad y en el título de la pestaña.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-01, PLAN §2.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-010/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-04).  
**Verificación prevista.** Inspección · [P-V2-03-01004](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01004).

### 3.2 Huerto virtual y cultivos

Publicar una representación del croquis que permita identificar zonas, especies y cultivos.

**Capacidad y paquete.** C2 · I2-03.

<a name="rf-007"></a>

#### RF-007 · Representar la distribución del huerto

Al abrir la escena disponible de un huerto publicado, el sistema debe representar su tipo, cerca, zonas, caminos, bodega registrada y cultivos por zona según la configuración validada de RV2-04.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, RP-04, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01).  
**Verificación prevista.** Demostración · [P-V2-04-01201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01201).

<a name="rf-008"></a>

#### RF-008 · Explorar el huerto virtual

Durante el recorrido 3D, el sistema debe permitir variar el punto de vista y la distancia del huerto mediante los controles del dispositivo de la matriz admitida.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-012/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-02), [HU-Q-20/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-01202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01202).

<a name="rf-009"></a>

#### RF-009 · Consultar cultivos por zona

Cuando la persona seleccione una zona de cultivo publicada, el sistema debe mostrar exclusivamente sus cultivos autorizados para consulta pública con especie, estado informado y fecha de actualización.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-013/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-01301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01301).

<a name="rf-010"></a>

#### RF-010 · Ofrecer consulta sin escena disponible

Si el recorrido 3D no se puede abrir y la ficha sigue disponible, el sistema debe mostrar MSG-13 y la lista de zonas y cultivos publicados de ese huerto.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-012/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-03).  
**Verificación prevista.** Prueba · [P-V2-04-01203](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01203).

<a name="rf-011"></a>

#### RF-011 · Configurar la estructura del huerto

Cuando el líder autorizado confirme una configuración según RV2-04, el sistema debe conservar las partes, tipos y posiciones como una versión del huerto para revisión.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, DEF. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-025/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-025-ca-01), [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-02501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-02501).

<a name="rf-012"></a>

#### RF-012 · Proteger zonas con cultivos asociados

Cuando el líder retire una zona con cultivos que quedarían sin ubicación, el sistema debe rechazar el cambio con MSG-31 hasta que estén reasignados a zonas cultivables del mismo huerto.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-025/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-025-ca-02), [HU-025/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-025-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-02502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-02502).

<a name="rf-016"></a>

#### RF-016 · Rechazar datos inválidos del huerto

Cuando un dato de ficha incumpla la regla de dominio correspondiente en §5, el sistema debe conservar los datos previos y señalar el campo con MSG-04, MSG-05 o MSG-06 según la causa.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, V1, DIS (D-09). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-004/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-004-ca-02), [HU-003/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-02).  
**Verificación prevista.** Prueba · [P-V2-12-00402](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-00402).

<a name="rf-017"></a>

#### RF-017 · Guardar características del huerto

Cuando el líder actualice la ficha con valores válidos, el sistema debe conservar nombre, descripción, provincia, parroquia, dirección, posición, área, diseño, cerca, suelo, fuente de agua, técnica de riego y abono según §5.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-004/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-004-ca-01), [HU-003/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-01).  
**Verificación prevista.** Prueba · [P-V2-03-00401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-00401).

<a name="rf-025"></a>

#### RF-025 · Registrar un cultivo en su zona

Cuando el líder registre una especie vinculada de su huerto en una zona cultivable válida, el sistema debe identificar el nuevo cultivo y conservar su zona, estado inicial sembrado y fechas de registro y actualización.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, DEF, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-008/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-00801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-00801).

<a name="rf-026"></a>

#### RF-026 · Actualizar el estado informado de un cultivo

Cuando el líder guarde un estado del conjunto de RV2-05, el sistema debe actualizar exclusivamente el cultivo seleccionado y mostrar la fecha del cambio.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, DEF, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-009/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-009-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-00901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-00901).

<a name="rf-027"></a>

#### RF-027 · Impedir asociaciones de cultivo fuera del huerto

Cuando se intente relacionar un cultivo con zona o especie fuera de su huerto, el sistema debe rechazar esa asociación y mantener la anterior según RV2-05.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-008/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-02).  
**Verificación prevista.** Prueba · [P-V2-15-00802](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00802).

<a name="rf-131"></a>

#### RF-131 · Mostrar una zona sin cultivos

Cuando una persona seleccione una zona de cultivo sin registros publicados, el sistema debe mostrar el estado vacío MSG-22 sin listar cultivos de otras zonas.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-013/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-02).  
**Verificación prevista.** Prueba · [P-V2-04-01302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01302).

<a name="rf-132"></a>

#### RF-132 · Rechazar un estado de cultivo inválido

Cuando el líder envíe un estado fuera del conjunto de RV2-05, el sistema debe conservar el estado anterior y mostrar MSG-10.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-009/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-009-ca-02).  
**Verificación prevista.** Prueba · [P-V2-12-00902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-00902).

<a name="rf-141"></a>

#### RF-141 · Rechazar un cultivo en una zona no cultivable

Cuando se seleccione una zona de bodega, camino o cerca para un cultivo, el sistema debe impedir la asociación y mostrar MSG-29.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-008/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-03).  
**Verificación prevista.** Prueba · [P-V2-04-00803](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-00803).

<a name="rf-151"></a>

#### RF-151 · Reflejar los hitos del huerto virtual

Cuando cambie la elegibilidad pública de un hito de un huerto publicado, el sistema debe mostrar en su huerto virtual los hitos de la campaña que conservan visibilidad pública conforme a RV2-17.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, OB-07, DEF, PLAN §4, DIS (D-04, D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-012/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-04).  
**Verificación prevista.** Prueba · [P-V2-04-01204](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01204).

### 3.3 Comunidad, catálogo y aprendizaje

Distinguir la información comunitaria del contenido educativo de fuente institucional.

**Capacidad y paquete.** C3 · I2-01 e I2-02.

<a name="rf-013"></a>

#### RF-013 · Registrar una comunidad y su huerto

Cuando un líder habilitado con autorización para el alta registre una comunidad y un huerto de la comunidad, el sistema debe crear identidades propias vinculadas y dejar el huerto en borrador según RV2-01 y RV2-03.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §2.3, DIS (D-07.3). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-023/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-023-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-02301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02301).

<a name="rf-014"></a>

#### RF-014 · Actualizar la ficha de la comunidad

Cuando el líder facultado guarde datos válidos de la comunidad asignada, el sistema debe conservar nombre, descripción y contacto del responsable con la visibilidad del diccionario de datos.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-083/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-083-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-08301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-08301).

<a name="rf-018"></a>

#### RF-018 · Registrar un integrante de la comunidad

Cuando el líder registre un integrante dentro de su ámbito, el sistema debe conservar su ficha y su relación con la comunidad sin exigir una cuenta de acceso, conforme a RV2-02.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §3.1, DIS (D-07.3). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-024/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-024-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-02401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02401).

<a name="rf-019"></a>

#### RF-019 · Actualizar datos de un integrante

Cuando el líder corrija datos de un integrante de su comunidad, el sistema debe mantener su identidad y registrar el cambio con autor y fecha.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §3.1, DIS (D-07.3). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-045/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-045-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-04501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04501).

<a name="rf-020"></a>

#### RF-020 · Finalizar una pertenencia

Cuando se confirme la baja de un integrante, el sistema debe dejar su pertenencia inactiva para nuevas atribuciones con su historial conservado según RV2-02.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-046/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-046-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-04601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04601).

<a name="rf-021"></a>

#### RF-021 · Vincular una ficha institucional al huerto

Cuando el líder incorpore una especie, el sistema debe vincular el huerto a una ficha activa del catálogo con su referencia institucional, conforme a RV2-06.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-006/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-01), [HU-006/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-02), [HU-028/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-01).  
**Verificación prevista.** Prueba · [P-V2-05-00601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00601).

<a name="rf-022"></a>

#### RF-022 · Cambiar la fotografía propia de una especie

Cuando el líder guarde una fotografía admitida para una especie vinculada a su huerto, el sistema debe sustituir solo la foto de ese vínculo y conservar el contenido institucional.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-007/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-01), [HU-007/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-03).  
**Verificación prevista.** Prueba · [P-V2-05-00701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00701).

<a name="rf-023"></a>

#### RF-023 · Impedir al líder editar contenido institucional

Cuando el líder solicite guardar datos educativos del catálogo, el sistema debe rechazar el cambio con MSG-28 y conservar la ficha institucional.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-05, OB-10, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03), [HU-007/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-01), [HU-Q-17/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-17-ca-01).  
**Verificación prevista.** Prueba · [P-V2-05-00603](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00603).

<a name="rf-024"></a>

#### RF-024 · Mostrar datos educativos atribuidos

Al consultar una ficha visible, el sistema debe mostrar los datos autorizados disponibles y la referencia de cada dato crítico de RV2-06. El estado de los datos ausentes se muestra con MSG-41.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-05, OB-15, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-011/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-03).  
**Verificación prevista.** Prueba · [P-V2-05-01103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-01103).

<a name="rf-035"></a>

#### RF-035 · Confirmar la pertenencia de un participante

Cuando el líder confirme una solicitud de vínculo válida dentro de su comunidad, el sistema debe activar la relación de la cuenta con el integrante correspondiente, manteniendo su identidad y reconocimientos previos.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-044/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-044-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-04401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04401).

<a name="rf-105"></a>

#### RF-105 · Incorporar una ficha institucional

Cuando el representante con permiso de catálogo confirme una ficha nueva con fuente verificable, el sistema debe incorporarla con código, versión y datos autorizados según RV2-06.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-05, OB-10, OB-15, PLAN §3.3, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-027/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-027-ca-01).  
**Verificación prevista.** Prueba · [P-V2-05-02701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-02701).

<a name="rf-106"></a>

#### RF-106 · Versionar una ficha del catálogo

Cuando el representante facultado actualice contenido autorizado, el sistema debe emitir una nueva versión y conservar las referencias anteriores de los lotes y registros históricos.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, OB-15, PLAN §3.3, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-084/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-084-ca-01).  
**Verificación prevista.** Prueba · [P-V2-05-08401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-08401).

<a name="rf-107"></a>

#### RF-107 · Desactivar la selección de una ficha

Cuando el representante facultado desactive una ficha, el sistema debe impedir nuevas incorporaciones de esa ficha y conservar las referencias válidas que ya existían según RV2-06.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, PLAN §2.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-085/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-085-ca-01).  
**Verificación prevista.** Prueba · [P-V2-05-08501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-08501).

<a name="rf-108"></a>

#### RF-108 · Consultar las lecciones de Aprender

Cuando una persona abra Aprender, el sistema debe permitir consultar sin cuenta las prácticas educativas de la entrega con sus pasos, condición aplicable y referencia, según RV2-06 y RV2-12.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-05, OB-15, RP-01, PLAN §2.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-028/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-01).  
**Verificación prevista.** Demostración · [P-V2-20-02801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-02801).

<a name="rf-109"></a>

#### RF-109 · Consultar las fuentes del producto

Cuando una persona abra Fuentes, el sistema debe presentar las referencias utilizadas en fichas, lecciones, reglas y cartografía, con identificación y acceso a la referencia disponible.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-15, PLAN §2.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-028/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-02), [HU-011/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-03).  
**Verificación prevista.** Inspección · [P-V2-20-02802](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-02802).

<a name="rf-118"></a>

#### RF-118 · Restringir fichas sin referencia institucional

Cuando una ficha anterior carezca de fuente institucional conciliada, el sistema debe mantenerla en gestión privada y excluirla de nuevas asociaciones de cultivos hasta que se regularice según RV2-06.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, OB-15, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-006/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-04).  
**Verificación prevista.** Prueba · [P-V2-05-00604](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00604).

<a name="rf-122"></a>

#### RF-122 · Solicitar vínculo con una comunidad

Cuando una cuenta de participante solicite pertenecer a una comunidad disponible, el sistema debe registrar la solicitud para su líder y mantener el vínculo sin activar hasta la decisión.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §3.1, DIS (D-07.3). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-043/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-043-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-04301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04301).

<a name="rf-129"></a>

#### RF-129 · Rechazar una selección institucional no disponible

Cuando el líder seleccione una ficha inexistente o inactiva para una nueva incorporación, el sistema debe rechazarla con MSG-36 sin crear el vínculo.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-006/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-02).  
**Verificación prevista.** Prueba · [P-V2-05-00602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00602).

<a name="rf-130"></a>

#### RF-130 · Conservar la foto de especie ante una sustitución inválida

Cuando el líder intente sustituir la foto de una especie con un archivo que incumpla §5, el sistema debe mostrar MSG-07 y preservar la foto previa.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-10, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-007/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-02).  
**Verificación prevista.** Prueba · [P-V2-07-00702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-00702).

### 3.4 Cuenta, autoridad y revisión institucional

Aplicar los permisos de pertenencia, autorización y revisión en cada ámbito.

**Capacidad y paquete.** C4 · I2-01 e I2-02.

<a name="rf-029"></a>

#### RF-029 · Iniciar una sesión autorizada

Cuando una cuenta activa entregue credenciales válidas y pueda acceder según RC-I2-15, el sistema debe iniciar una sesión en el ámbito de sus perfiles vigentes.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-001/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-01).  
**Verificación prevista.** Prueba · [P-V2-15-00101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00101).

<a name="rf-030"></a>

#### RF-030 · Rechazar credenciales no admitidas

Cuando las credenciales no permitan ingresar, el sistema debe rechazar el inicio de sesión con MSG-01 sin diferenciar si la cuenta existe.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-001/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-02).  
**Verificación prevista.** Prueba · [P-V2-15-00102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00102).

<a name="rf-031"></a>

#### RF-031 · Invalidar la sesión al salir

Cuando se confirme el cierre de sesión, el sistema debe invalidar la autorización de esa sesión para operaciones protegidas posteriores.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-002/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-01), [HU-002/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-02).  
**Verificación prevista.** Prueba · [P-V2-15-00201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00201).

<a name="rf-032"></a>

#### RF-032 · Aplicar el permiso por operación y ámbito

Ante una operación protegida, el sistema debe permitirla únicamente cuando la sesión, el perfil y la pertenencia o asignación vigente cumplan la matriz de §2.3 y RV2-01.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, V1, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-041/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-02), [HU-016/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-03), [HU-026/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026-ca-01), [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02), [HU-Q-08/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-03).  
**Verificación prevista.** Prueba · [P-V2-15-04102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-04102).

<a name="rf-033"></a>

#### RF-033 · Registrar la autorización del líder

Cuando el representante facultado registre una autorización emitida para la persona elegida por la comunidad, el sistema debe conservar la asignación con persona, ámbito, vigencia, referencia y autor del registro.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, DEF, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-022/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-02201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02201).

<a name="rf-034"></a>

#### RF-034 · Revocar una asignación de liderazgo

Cuando el representante facultado confirme una revocación en su ámbito, el sistema debe dejar la asignación inactiva para la siguiente operación protegida y conservar la autoría registrada hasta entonces.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, DEF, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-089/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-089-ca-01), [HU-022/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022-ca-02).  
**Verificación prevista.** Prueba · [P-V2-02-08901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-08901).

<a name="rf-036"></a>

#### RF-036 · Consultar un expediente institucional

Cuando el representante del MSP consulte un expediente de su ámbito, el sistema debe mostrar los datos de la revisión y evidencias que autorizan esa operación, registrando el acceso restringido.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, DEF, PLAN §3.1, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-026/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-02601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02601).

<a name="rf-086"></a>

#### RF-086 · Consultar la gestión del huerto asignado

Cuando un líder autenticado seleccione un huerto de su asignación vigente, el sistema debe mostrar su ficha y los recursos de gestión autorizados aunque esté en borrador o sin publicar.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §3.1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-041/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-04101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04101).

<a name="rf-087"></a>

#### RF-087 · Registrar una cuenta de participante

Cuando la persona confirme el registro con datos válidos y las aceptaciones de RV2-02, el sistema debe crear la cuenta con el perfil normal de participante.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-12, OB-13, OB-14, PLAN §3.1, DIS (D-07.4). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-021/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-01).  
**Verificación prevista.** Prueba · [P-V2-01-02101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02101).

<a name="rf-088"></a>

#### RF-088 · Conservar las aceptaciones del registro

Al confirmar un registro válido, el sistema debe conservar por separado cada aceptación con la cuenta, el documento, su versión y el instante de aceptación.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-12, OB-13, OB-14, PLAN §3.1, DIS (D-07.4). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-021/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-02).  
**Verificación prevista.** Prueba · [P-V2-01-02102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02102).

<a name="rf-089"></a>

#### RF-089 · Rechazar el registro sin una aceptación

Si falta cualquiera de las tres aceptaciones vigentes, el sistema debe impedir el alta e identificar la aceptación faltante con MSG-30.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-12, OB-13, OB-14, PLAN §3.1, DIS (D-07.4). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-021/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-03).  
**Verificación prevista.** Prueba · [P-V2-01-02103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02103).

<a name="rf-090"></a>

#### RF-090 · Enviar el huerto a revisión del MSP

Cuando el líder envíe una ficha con los datos y respaldos de revisión requeridos, el sistema debe asociar la solicitud a esa versión y marcarla en revisión según RV2-03.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-047/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-047-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-04701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04701).

<a name="rf-091"></a>

#### RF-091 · Validar la revisión vigente del huerto

Cuando el representante facultado valide la solicitud vigente de un huerto de su ámbito, el sistema debe registrar la decisión y habilitar a su líder a publicar esa revisión si cumple RV2-03.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-048/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-04801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04801).

<a name="rf-092"></a>

#### RF-092 · Observar una solicitud de huerto

Cuando el representante registre una observación con motivo, el sistema debe mostrar ese motivo al líder y mantener la solicitud observada hasta el reenvío de una revisión.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-049/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-049-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-04901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04901).

<a name="rf-093"></a>

#### RF-093 · Retirar una publicación sin validación vigente

Cuando se revoque la validación o cambie un dato comprendido en la revisión, el sistema debe retirar el huerto de las consultas públicas, incluidos el marcador y su posición y resúmenes de ranking, según RV2-03.2 y RV2-17.6.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-051/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-02), [HU-003/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-03), [HU-036/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036-ca-02).  
**Verificación prevista.** Prueba · [P-V2-02-05102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05102).

<a name="rf-094"></a>

#### RF-094 · Conservar la decisión institucional sobre un respaldo

Cuando el representante facultado decida sobre un hito, el sistema debe registrar el resultado de esa decisión, el actor, el instante y las revisiones exactas del expediente. La observación y revocación conservan su motivo conforme a RV2-17.3.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-052/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-01), [HU-053/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053-ca-01), [HU-054/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-05201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05201).

<a name="rf-095"></a>

#### RF-095 · Rechazar una revisión institucional desactualizada

Si cambió la revisión de huerto o el respaldo sobre el cual se intenta decidir, el sistema debe rechazar la decisión con MSG-34 y conservar las decisiones, visibilidad y puntajes vigentes.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-052/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-04), [HU-048/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048-ca-02).  
**Verificación prevista.** Prueba · [P-V2-02-05204](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05204).

<a name="rf-125"></a>

#### RF-125 · Solicitar una aceptación actualizada

Cuando un texto vigente requiera nueva aceptación para una función, el sistema debe presentar esa versión con MSG-45 y mantener la función restringida hasta que se registre la aceptación según RV2-02.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-12, OB-13, OB-14, PLAN §3.1, DIS (D-07.4). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-021/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-04).  
**Verificación prevista.** Prueba · [P-V2-01-02104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02104).

<a name="rf-135"></a>

#### RF-135 · Reenviar una solicitud observada

Cuando el líder confirme el reenvío de un huerto subsanado, el sistema debe poner su revisión actual en revisión institucional y conservar las observaciones anteriores.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-050/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-050-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-05001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05001).

<a name="rf-142"></a>

#### RF-142 · Bloquear la publicación sin revisión vigente

Cuando el líder solicite publicar un huerto con datos válidos y sin validación vigente, el sistema debe mantenerlo privado e indicar MSG-32.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-005/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-03).  
**Verificación prevista.** Prueba · [P-V2-02-00503](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-00503).

<a name="rf-146"></a>

#### RF-146 · Registrar la revocación de una revisión del huerto

Cuando el representante facultado revoque la validación vigente dentro de su ámbito, el sistema debe registrar la revisión afectada, el actor, el motivo y la fecha de revocación.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-07.1). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-051/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-05101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05101).

<a name="rf-150"></a>

#### RF-150 · Presentar el respaldo reportado para revisión institucional

Cuando el líder confirme un respaldo elegible, el sistema debe ponerlo en la bandeja del representante facultado con la revisión pendiente y las versiones exactas de las evidencias.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-08, RP-06, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-026/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026-ca-02).  
**Verificación prevista.** Prueba · [P-V2-02-02602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02602).

### 3.5 Ciclo, calendario y lista de chequeo

Documentar los hechos agrícolas según el calendario lunar, la lista de chequeo y las evidencias de cada etapa.

**Capacidad y paquete.** C5 · I2-04.

<a name="rf-028"></a>

#### RF-028 · Atribuir la participación en una actividad

Cuando el líder confirme la contribución de un integrante en una actividad del huerto asignado, el sistema debe conservar quién participó y su papel como datos separados de la autoría del registro.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, RP-01, PLAN §4. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-035/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-03503](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03503).

<a name="rf-037"></a>

#### RF-037 · Registrar una siembra con evidencia

Cuando el líder confirme una siembra válida en un cultivo asignado, el sistema debe registrar la actividad con los datos, evidencia y autoría de RF-096 y §5.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-01401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01401).

<a name="rf-038"></a>

#### RF-038 · Rechazar una fotografía de actividad inválida

Cuando la fotografía de una actividad nueva o una corrección incumpla RV2-08.1 y RV2-08.2, el sistema debe rechazar el guardado con MSG-07 y conservar los valores válidos del formulario de la persona autorizada.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-03), [HU-016/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-04), [HU-029/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-03).  
**Verificación prevista.** Prueba · [P-V2-07-01403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01403).

<a name="rf-039"></a>

#### RF-039 · Reconocer un reenvío idéntico

Al recibir un reenvío de la misma operación y contenido, el sistema debe recuperar su resultado previo sin duplicar el efecto, conforme a RV2-09.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-02), [HU-016/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-08).  
**Verificación prevista.** Prueba · [P-V2-07-01402](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01402).

<a name="rf-040"></a>

#### RF-040 · Conservar el último registro completo si falla el guardado

Cuando falle el guardado de una fotografía o de los datos obligatorios de la actividad, el sistema debe conservar el último estado íntegro e informar que el registro no se confirmó, mediante MSG-11 o MSG-27 según la causa.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-06).  
**Verificación prevista.** Prueba · [P-V2-07-01406](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01406).

<a name="rf-041"></a>

#### RF-041 · Consultar la bitácora del huerto

Al abrir la bitácora de un huerto asignado, el sistema debe mostrar sus actividades por fecha del hecho, con fecha de registro, estado vigente y acceso a la evidencia autorizada.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-017/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-017-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-01701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-01701).

<a name="rf-042"></a>

#### RF-042 · Crear una revisión al corregir un hecho

Cuando el líder confirme una corrección válida de la revisión vigente, el sistema debe conservar una nueva revisión con motivo, autor y fecha, vinculada al mismo hecho según RV2-10.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-016/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-01).  
**Verificación prevista.** Prueba · [P-V2-07-01601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01601).

<a name="rf-043"></a>

#### RF-043 · Rechazar una corrección sin motivo

Cuando una corrección carezca de motivo, el sistema debe conservar la revisión vigente y mostrar MSG-12.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-016/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-02).  
**Verificación prevista.** Prueba · [P-V2-07-01602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01602).

<a name="rf-044"></a>

#### RF-044 · Determinar la fase del hecho

Cuando una actividad tenga una regla lunar aplicable, el sistema debe determinar la fase en su fecha y hora reales mediante la zona horaria del huerto y la convención vigente de RV2-11.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-015/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-01501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01501).

<a name="rf-045"></a>

#### RF-045 · Explicar el resultado lunar

Cuando se consulte la evaluación de una labor, el sistema debe mostrar el resultado lunar y su explicación con la regla y fuente de RV2-11 y RV2-12.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02).  
**Verificación prevista.** Prueba · [P-V2-06-01502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01502).

<a name="rf-046"></a>

#### RF-046 · Reevaluar una actividad corregida

Cuando una revisión cambie datos o evidencia de los que depende una condición, el sistema debe volver a calcular la condición automática afectada y dejar pendiente el control humano afectado de acuerdo con RV2-10.2 y RV2-13.3.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-016/CA-07](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-07), [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02), [HU-066/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-06).  
**Verificación prevista.** Prueba · [P-V2-07-01607](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01607).

<a name="rf-047"></a>

#### RF-047 · Evaluar las condiciones aplicables a la labor

Para una labor registrada, el sistema debe presentar cada condición aplicable con su origen, versión, resultado y distinción entre cálculo y declaración según RV2-11.1 y RV2-11.2, RV2-12.1 a RV2-12.4 y RV2-13.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, DEF, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-031/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-01), [HU-015/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-01), [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02), [HU-015/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-05), [HU-030/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-03101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03101).

<a name="rf-048"></a>

#### RF-048 · Registrar la preparación del espacio

Cuando el líder registre una preparación válida, el sistema debe conservar zona, instante, manejo de maleza, remoción, disposición del terreno y abono cuando corresponda, junto con la foto y la versión de la lista aplicable.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-029/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-02901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02901).

<a name="rf-049"></a>

#### RF-049 · Documentar el ritual y la técnica de siembra

Al documentar una siembra, el sistema debe conservar la realización declarada del ritual, su horario informado, la técnica y el origen del material de propagación.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-01401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01401).

<a name="rf-050"></a>

#### RF-050 · Registrar señalética del cultivo

Cuando el líder registre la señalética del cultivo, el sistema debe asociarla a la especie con nombre autorizado, cualidad tradicional y representación textual del color según RV2-05.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-03, OB-06, DEF, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-042/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-042-ca-01), [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01).  
**Verificación prevista.** Prueba · [P-V2-04-04201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-04201).

<a name="rf-051"></a>

#### RF-051 · Registrar un cuidado del cultivo

Cuando el líder registre un cuidado, el sistema debe vincularlo con el cultivo y conservar tipo, fecha, técnica, descripción y fotografía. El riego distingue fuente de agua y medio de aplicación.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-076/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-076-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-07601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07601).

<a name="rf-052"></a>

#### RF-052 · Documentar el baño previo del cultivo

Cuando el líder documente un baño previo, el sistema debe conservar cultivo, fecha y foto. Al vincular el baño a la cosecha, el sistema debe comprobar que ambos hechos corresponden al mismo cultivo y que el baño no es posterior. El criterio humano revisa la anterioridad de la práctica según §4.2.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-077/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-077-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-07701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07701).

<a name="rf-053"></a>

#### RF-053 · Registrar la cosecha del cultivo

Cuando el líder confirme una cosecha válida, el sistema debe registrar el cultivo, parte recolectada, fecha, condiciones observadas y evidencias asociadas.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-030/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-03001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03001).

<a name="rf-054"></a>

#### RF-054 · Registrar la limpieza de la cosecha

Cuando el líder confirme la limpieza, el sistema debe vincularla a la cosecha de origen con el procedimiento, lugar, fechas y fotografía.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-079/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-079-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-07901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07901).

<a name="rf-055"></a>

#### RF-055 · Registrar un lote empacado

Cuando el líder confirme un empaquetado válido, el sistema debe identificar el lote y conservar cosecha de origen, fecha, peso, unidad y caducidad informada, con referencia a su ficha institucional.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, OB-11, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-081/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-081-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-08101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-08101).

<a name="rf-056"></a>

#### RF-056 · Consultar el calendario de hechos

Cuando la persona autorizada elija un huerto y período, el sistema debe mostrar las actividades realizadas por fecha local del hecho, con acceso al detalle permitido.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-032/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-032-ca-01), [HU-032/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-032-ca-02).  
**Verificación prevista.** Prueba · [P-V2-08-03201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-03201).

<a name="rf-057"></a>

#### RF-057 · Consultar la historia visual publicada

Cuando una persona abra la galería pública de un huerto, el sistema debe mostrar solo fotos vigentes autorizadas para publicación, identificadas por fecha, etapa y cultivo o zona.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, PLAN §3.3, DIS (D-07.5). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-055/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-05501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05501).

<a name="rf-058"></a>

#### RF-058 · Adjuntar un clip a una actividad

Cuando el líder adjunte un clip válido a su actividad, el sistema debe asociarlo a la versión del hecho. Se admite un clip MP4 con video H.264, hasta 30 segundos y 5 MiB. Ante un archivo no admitido, el sistema muestra MSG-04 en `clip` y conserva la evidencia ya registrada. La consulta pública del clip sigue la visibilidad de la foto vigente del hecho.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §6.4, DIS (D-02, D-08). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-057/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-057-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-05701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05701).

<a name="rf-083"></a>

#### RF-083 · Mostrar un aviso de actividad planificada

El sistema debe mostrar al líder autorizado de un huerto un aviso interno de cada labor planificada, desde el día local anterior hasta la fecha prevista inclusive. El aviso identifica la labor y enlaza a la agenda del huerto.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §6.4, DIS (D-02). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-058/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-058-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-05801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05801).

<a name="rf-084"></a>

#### RF-084 · Consultar el calendario lunar

Cuando la persona abra el calendario lunar, el sistema debe mostrar 30 días por defecto con fase diaria, actividades de referencia y eventos astronómicos en la zona identificada de RV2-11.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-019/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-019-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-01901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-01901).

<a name="rf-085"></a>

#### RF-085 · Resaltar fechas para una labor

Cuando la persona elija una labor del filtro, el sistema debe resaltar las fechas correspondientes a las recomendaciones de la regla vigente. Al retirar el filtro se recupera la vista general.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-020/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-01), [HU-020/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-02).  
**Verificación prevista.** Prueba · [P-V2-08-02001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-02001).

<a name="rf-096"></a>

#### RF-096 · Confirmar una actividad con evidencia

Cuando el líder confirme un hecho válido del ciclo, el sistema debe conservar una actividad de la etapa seleccionada con su ámbito, momento, foto admitida, datos de etapa y versión de checklist según RV2-08.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-029/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-02), [HU-029/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-01), [HU-076/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-076-ca-01), [HU-077/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-077-ca-01), [HU-030/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-01), [HU-079/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-079-ca-01), [HU-080/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-080-ca-01), [HU-081/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-081-ca-01).  
**Verificación prevista.** Prueba · [P-V2-07-02902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-02902).

<a name="rf-097"></a>

#### RF-097 · Rechazar un hecho futuro

Si el instante del hecho es posterior al instante actual, el sistema debe impedir guardar el alta o corrección con MSG-08 según RV2-08.2.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-04), [HU-016/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-05).  
**Verificación prevista.** Prueba · [P-V2-06-01404](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01404).

<a name="rf-098"></a>

#### RF-098 · Rechazar un hecho en un cultivo no asignado

Si el cultivo al que se atribuye un hecho pertenece a un huerto fuera de la asignación vigente, el sistema debe rechazar el registro con MSG-19.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-05).  
**Verificación prevista.** Prueba · [P-V2-15-01405](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-01405).

<a name="rf-099"></a>

#### RF-099 · Registrar la revisión del checklist

Cuando el líder revise un hecho de su ámbito, el sistema debe conservar el resultado y motivo aplicable de cada ítem, con autor, instante y versión, conforme a RV2-13.2. La falta de motivo obligatorio muestra MSG-54 y conserva la revisión anterior.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** RP-03, OB-06, PLAN §3.2, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-031/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-02), [HU-031/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-04).  
**Verificación prevista.** Prueba · [P-V2-07-03102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-03102).

<a name="rf-100"></a>

#### RF-100 · Comparar fotos de avance del mismo cultivo

Cuando el líder consulte el avance de un cultivo, el sistema debe permitirle comparar dos registros autorizados de ese cultivo, con foto, etapa y fecha conforme a RV2-13.1.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, PLAN §3.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-082/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-082-ca-01).  
**Verificación prevista.** Prueba · [P-V2-07-08201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-08201).

<a name="rf-101"></a>

#### RF-101 · Relacionar la siembra con su preparación

Al vincular la siembra a la preparación de su zona, el sistema debe presentar el intervalo observado y su resultado conforme a RV2-12.1.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-015/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-03).  
**Verificación prevista.** Prueba · [P-V2-06-01503](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01503).

<a name="rf-102"></a>

#### RF-102 · Registrar el secado de la cosecha

Cuando el líder registre el secado, el sistema debe conservar la cosecha de origen, lugar, fechas, condiciones declaradas, fotografía y duración frente a la referencia aplicable.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-080/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-080-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-08001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-08001).

<a name="rf-117"></a>

#### RF-117 · Rechazar un período lunar no disponible

Si se solicita un período fuera de los doce meses anteriores o posteriores a la fecha actual de referencia, el sistema debe conservar la vista consultable e indicar sus fechas límite mediante MSG-20.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-019/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-019-ca-02).  
**Verificación prevista.** Prueba · [P-V2-08-01902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-01902).

<a name="rf-119"></a>

#### RF-119 · Rechazar el reenvío con datos diferentes

Si se reenvía una operación ya identificada con contenido distinto, el sistema debe preservar el resultado anterior y mostrar MSG-24.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-08).  
**Verificación prevista.** Prueba · [P-V2-07-01408](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01408).

<a name="rf-120"></a>

#### RF-120 · Rechazar una corrección sobre una revisión superada

Si otra corrección ya sustituyó la revisión que abrió el líder, el sistema debe conservar la revisión actual y mostrar el mensaje de conflicto previsto en MSG-25 o MSG-50, según el tipo de actividad.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-016/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-06).  
**Verificación prevista.** Prueba · [P-V2-07-01606](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01606).

<a name="rf-121"></a>

#### RF-121 · Consultar las revisiones de un hecho

Cuando el líder consulte el historial de una actividad asignada, el sistema debe identificar la revisión vigente y sus anteriores con motivo, actor, fecha y evidencia permitida.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, PLAN §3.2. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-017/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-017-ca-02).  
**Verificación prevista.** Prueba · [P-V2-07-01702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01702).

<a name="rf-127"></a>

#### RF-127 · Autorizar una fotografía para la galería pública

Cuando el líder habilite la publicación de una fotografía vigente permitida y el huerto cumpla RV2-03, el sistema debe permitir mostrarla en la galería sin exponer las versiones anteriores.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, PLAN §3.3, DIS (D-07.5). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-056/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-056-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-05601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05601).

<a name="rf-133"></a>

#### RF-133 · Conservar un hecho con evaluación no conforme

Si un hecho válido da un resultado no conforme, pendiente o no aplicable, el sistema debe conservarlo en la bitácora con el resultado correspondiente y aplicar por separado su elegibilidad de juego.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §3.3, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-015/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-04).  
**Verificación prevista.** Prueba · [P-V2-06-01504](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01504).

<a name="rf-134"></a>

#### RF-134 · Recuperar una operación con respuesta incierta

Cuando la conexión se interrumpa antes de confirmar la respuesta de una operación, el sistema debe informar el estado incierto con MSG-44 y permitir recuperar el resultado de esa misma operación según RV2-09.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-07](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-07).  
**Verificación prevista.** Prueba · [P-V2-12-01407](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-01407).

<a name="rf-140"></a>

#### RF-140 · Distinguir un nuevo registro de un reintento

Cuando el líder confirme una actividad nueva, el sistema debe conservarla como un hecho independiente aunque coincida en fecha y especie con otra actividad, si cumple las reglas de registro.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, V1, PLAN §5.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-014/CA-09](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-09).  
**Verificación prevista.** Prueba · [P-V2-07-01409](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01409).

<a name="rf-144"></a>

#### RF-144 · Planificar un trabajo del huerto

Cuando el líder confirme una labor de su huerto con un nombre válido y una fecha posterior al día local de ese huerto, el sistema debe conservarla en la agenda como una planificación independiente de la bitácora de hechos y de la puntuación.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §6.4, DIS (D-02). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-059/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-059-ca-01).  
**Verificación prevista.** Prueba · [P-V2-08-05901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05901).

<a name="rf-156"></a>

#### RF-156 · Registrar el ritual de gratitud

Cuando el líder documente el ritual de gratitud, el sistema debe conservar su declaración en la versión de la cosecha a la que corresponde. El instante y la foto de esa cosecha identifican el contexto de la declaración.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, DEF, MSP, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-078/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-078-ca-01).  
**Verificación prevista.** Prueba · [P-V2-06-07801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07801).

<a name="rf-157"></a>

#### RF-157 · Aplicar la regla lunar de preparación

Al evaluar una preparación, el sistema debe indicar conforme en luna oscura con MSG-51, no conforme en otra fase disponible con MSG-52 o pendiente si la fase es indeterminada con MSG-53, según RV2-11.2 y RV2-12.1.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, PLAN §3.3, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-029/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-04), [HU-029/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-05), [HU-029/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-06).  
**Verificación prevista.** Prueba · [P-V2-06-02904](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02904).

<a name="rf-160"></a>

#### RF-160 · Aplicar la regla lunar de cosecha

Al evaluar una cosecha, el sistema debe indicar conforme, no conforme o pendiente según la parte recolectada y la fase de RV2-12.2 y RV2-12.3, con MSG-51, MSG-52 o MSG-53. El resultado conserva la referencia de la regla evaluada.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, RP-03, PLAN §3.3, DIS (D-05). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-030/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-01), [HU-030/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-02), [HU-030/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-03).  
**Verificación prevista.** Prueba · [P-V2-06-03001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03001).

### 3.6 Bodega y lotes

Recuperar la procedencia, cantidad y ubicación de los recursos y lotes.

**Capacidad y paquete.** C6 · I2-05.

<a name="rf-059"></a>

#### RF-059 · Registrar un espacio de bodega

Cuando el líder registre un espacio válido de su huerto, el sistema debe conservar su ubicación, finalidad y categorías admitidas según RV2-15.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-033/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-033-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-03301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-03301).

<a name="rf-060"></a>

#### RF-060 · Registrar un recurso almacenado

Cuando el líder incorpore un recurso válido, el sistema debe conservar nombre, categoría, descripción, espacio y unidad, identificando herramientas, implementos, material de propagación o abonos.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-060/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-060-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-06001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06001).

<a name="rf-061"></a>

#### RF-061 · Registrar condiciones declaradas del espacio

Cuando el líder actualice condiciones de una bodega, área de secado o espacio de conservación, el sistema debe conservar los datos aplicables a su finalidad según RV2-15.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-033/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-033-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-03301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-03301).

<a name="rf-062"></a>

#### RF-062 · Asignar un lote a su ubicación

Cuando el líder asigne un lote vigente a un espacio admitido de su huerto, el sistema debe permitir recuperar ese lote, su procedencia y su etiqueta a partir del espacio.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-062/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-062-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-06201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06201).

<a name="rf-063"></a>

#### RF-063 · Mostrar existencias por unidad

Al consultar un recurso o lote cuantificado, el sistema debe mostrar sus existencias según las entradas y salidas confirmadas de la misma unidad conforme a RV2-15.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-061/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-06101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06101).

<a name="rf-064"></a>

#### RF-064 · Registrar un movimiento de bodega

Cuando el líder confirme un movimiento admisible, el sistema debe conservar recurso o lote, espacio, cantidad, unidad, tipo, fecha, autor y motivo según RV2-15.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-061/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-06101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06101).

<a name="rf-065"></a>

#### RF-065 · Mostrar la caducidad informada del lote

Al consultar un lote, el sistema debe mostrar la fecha registrada y si ya transcurrió, o MSG-48 cuando esa fecha no conste, según RV2-14.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, DEF, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-063/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063-ca-01).  
**Verificación prevista.** Prueba · [P-V2-09-06301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06301).

<a name="rf-103"></a>

#### RF-103 · Mostrar la etiqueta con la referencia del lote

Al consultar la etiqueta de un lote, el sistema debe presentar los datos del lote y la información de su versión institucional de referencia según RV2-14.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-06, OB-11, OB-15, MSP. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-063/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063-ca-02).  
**Verificación prevista.** Inspección · [P-V2-09-06302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06302).

<a name="rf-104"></a>

#### RF-104 · Rechazar una salida superior a las existencias

Cuando la cantidad a retirar exceda las existencias de la unidad registrada, el sistema debe rechazar la salida con MSG-35 y conservar las existencias anteriores.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-061/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-02).  
**Verificación prevista.** Prueba · [P-V2-09-06102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06102).

<a name="rf-124"></a>

#### RF-124 · Rechazar un movimiento con cantidad o unidad inválida

Si un movimiento tiene cantidad no positiva o unidad distinta de la registrada, el sistema debe conservar las existencias anteriores y señalar la causa con MSG-37 para cantidad o MSG-55 para unidad.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, PLAN §2.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-061/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-03), [HU-061/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-05).  
**Verificación prevista.** Prueba · [P-V2-09-06103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06103).

<a name="rf-147"></a>

#### RF-147 · Evitar movimientos duplicados de bodega

Cuando el líder reenvíe un movimiento confirmado con los mismos datos, el sistema debe conservar una sola aplicación del movimiento a las existencias según RV2-09.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-11, PLAN §2.3 y §5.3. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-061/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-04).  
**Verificación prevista.** Prueba · [P-V2-09-06104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06104).

### 3.7 Juego, progreso y ranking

Convertir la práctica respaldada en progreso, reconocimientos y puntaje de campaña.

**Capacidad y paquete.** C7 · I2-06 e I2-08.

<a name="rf-066"></a>

#### RF-066 · Mostrar el reto Documentación lunar

Al consultar el reto heredado, el sistema debe mostrar su objetivo y la regla estable de elegibilidad de RV2-19.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, V1. **Estado.** Especificado para V2. **Revisión.** V1.  
**HU y CA.** [HU-018/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-01801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-01801).

<a name="rf-067"></a>

#### RF-067 · Mostrar la insignia comunitaria heredada

Al consultar Documentación lunar, el sistema debe mostrar una sola insignia activa si subsiste una siembra elegible conforme a RV2-19, o MSG-18 si la comunidad carece de siembras elegibles.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-018/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-01), [HU-018/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-03), [HU-018/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-04).  
**Verificación prevista.** Prueba · [P-V2-10-01801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-01801).

<a name="rf-068"></a>

#### RF-068 · Actualizar la vigencia de la insignia heredada

Cuando cambien las siembras elegibles o su visibilidad, el sistema debe mostrar la insignia solo si subsiste al menos un respaldo elegible de RV2-19.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, V1. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-018/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-02).  
**Verificación prevista.** Prueba · [P-V2-10-01802](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-01802).

<a name="rf-069"></a>

#### RF-069 · Presentar las condiciones de una misión

Cuando un participante consulte una misión de su campaña, el sistema debe mostrar propósito, lección, período, criterios, evidencia, recompensa y siguiente acción según RV2-16.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, DEF, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-034/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-01), [HU-028/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-03), [HU-034/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-03401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03401).

<a name="rf-070"></a>

#### RF-070 · Reflejar el puntaje reportado por huerto

Cuando el líder confirme un respaldo elegible de una misión, el sistema debe reflejar una sola recompensa del hito en el tablero privado del huerto conforme a RV2-16.2 y RV2-17.2.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, DEF, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-035/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-03), [HU-087/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-087-ca-02), [HU-066/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-04).  
**Verificación prevista.** Prueba · [P-V2-10-03503](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03503).

<a name="rf-071"></a>

#### RF-071 · Determinar el nivel del participante

Cuando cambie una condición que sustenta el progreso personal, el sistema debe mostrar el nivel y la razón del cambio según RV2-18.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, DEF, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-037/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-02).  
**Verificación prevista.** Prueba · [P-V2-10-03702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03702).

<a name="rf-072"></a>

#### RF-072 · Reconocer un talento del participante

Cuando el líder facultado confirme la evidencia de un talento, el sistema debe registrar el reconocimiento interno, su criterio, evidencia, evaluador y fecha.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** DEF, PLAN §4 y §6.4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-069/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-069-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06901).

<a name="rf-073"></a>

#### RF-073 · Clasificar comunidades por sus logros

Cuando se consulte el ranking por comunidad, el sistema debe ordenar las comunidades con huertos elegibles por el puntaje de su mejor huerto según RV2-17.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, RP-02, DEF, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-068/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-068-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06801).

<a name="rf-074"></a>

#### RF-074 · Rectificar el puntaje público al corregir el respaldo

Cuando se confirme una corrección que deja un hito sin respaldo completo vigente con verificación válida, el sistema debe excluir sus puntos del ranking público desde la primera consulta posterior al cambio, conforme a RV2-17.4.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-08, RP-02, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-066/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06601).

<a name="rf-075"></a>

#### RF-075 · Consultar el progreso personal

Cuando un participante consulte su progreso, el sistema debe mostrar sus misiones, contribuciones acreditadas, puntos, insignias, nivel y talentos con la condición que respalda cada resultado.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, DEF, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-037/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-03701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03701).

<a name="rf-110"></a>

#### RF-110 · Iniciar una misión

Cuando un participante vinculado seleccione una misión disponible del huerto de su comunidad, el sistema debe conservar su inicio para la campaña correspondiente según RV2-16.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-034/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-02).  
**Verificación prevista.** Prueba · [P-V2-10-03402](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03402).

<a name="rf-111"></a>

#### RF-111 · Devolver retroalimentación en la actividad educativa

Cuando un participante responda la pregunta de aplicación, el sistema debe presentar la explicación de la respuesta y permitir reintentar si es incorrecta.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-05, OB-07, RP-01, PLAN §4. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-064/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-064-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06401).

<a name="rf-112"></a>

#### RF-112 · Mostrar el ranking de huertos

Cuando una persona consulte una campaña, el sistema debe mostrar los huertos elegibles ordenados por puntaje verificado, su posición, período y criterio de empate de RV2-17.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-08, RP-02, PLAN §4, DIS (D-04, D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-036/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036-ca-01), [HU-036/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036-ca-02).  
**Verificación prevista.** Prueba · [P-V2-10-03601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03601).

<a name="rf-113"></a>

#### RF-113 · Incorporar al ranking un hito verificado

Cuando el MSP verifique el respaldo vigente de un hito de un huerto publicado elegible, el sistema debe incluir una sola vez su recompensa en el ranking público según RV2-17.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-08, RP-02, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-052/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-02), [HU-052/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-05202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-05202).

<a name="rf-114"></a>

#### RF-114 · Conservar la recompensa pública con otro respaldo verificado

Cuando un respaldo pierda su verificación vigente, el sistema debe conservar una sola recompensa pública si otro respaldo completo, vigente y verificado sustenta el mismo hito de un huerto elegible, conforme a RV2-17.5.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-08, RP-02, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-066/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-02), [HU-066/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-04), [HU-066/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-05).  
**Verificación prevista.** Prueba · [P-V2-10-06602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06602).

<a name="rf-123"></a>

#### RF-123 · Acreditar la contribución personal a una misión

Cuando un participante complete la actividad educativa y su contribución a un hito elegible quede confirmada conforme a RV2-18.1, el sistema debe reconocer sus puntos personales una vez por misión y campaña.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, DEF, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-086/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-086-ca-02), [HU-086/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-086-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-08602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08602).

<a name="rf-128"></a>

#### RF-128 · Explicar un ajuste en el ranking público

Cuando cambie el puntaje público de un huerto elegible, el sistema debe mostrar en el ranking el hito, los puntos antes y después, la variación, el instante, la regla de campaña y la causa pública conforme a RV2-17.6.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, RP-02, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-067/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-067-ca-01), [HU-053/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053-ca-01), [HU-054/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06701).

<a name="rf-136"></a>

#### RF-136 · Mostrar el avance y la acción siguiente

Cuando cambie el estado de una misión, el sistema debe mostrar los hitos completados y el requisito pendiente que determina la siguiente acción de su participante.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-034/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-03), [HU-034/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-03403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03403).

<a name="rf-137"></a>

#### RF-137 · Aplicar el período a la elegibilidad del hito

Cuando el hecho que completa el hito quede fuera de la campaña, el sistema debe conservar el hecho y excluirlo de la recompensa de ese período conforme a RV2-16.1.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-07, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-035/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-04).  
**Verificación prevista.** Prueba · [P-V2-10-03504](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03504).

<a name="rf-138"></a>

#### RF-138 · Reevaluar un talento al cambiar su respaldo

Cuando una corrección afecte la evidencia de un talento, el sistema debe actualizar su vigencia conforme a RV2-18.2 y conservar la explicación del ajuste.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, DEF, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-069/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-069-ca-02).  
**Verificación prevista.** Prueba · [P-V2-10-06902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06902).

<a name="rf-143"></a>

#### RF-143 · Impedir la acreditación con controles pendientes

Cuando el líder intente acreditar un hito con un control exigido todavía pendiente, el sistema debe conservar la actividad sin agregar la recompensa e indicar MSG-38.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-03, PLAN §3.2 y §4, DIS (D-05, D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-035/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-01), [HU-031/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-03501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03501).

<a name="rf-145"></a>

#### RF-145 · Suspender la recompensa reportada después de una corrección

Cuando una corrección deje un hito sin respaldo vigente que mantenga las condiciones revisadas por el líder, el sistema debe retirar sus puntos del tablero y señalar si el respaldo queda pendiente de revisión o tiene condiciones incumplidas conforme a RV2-17.4 y RV2-17.5.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, RP-02, PLAN §3.2 y §4, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-066/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-01), [HU-066/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-03), [HU-066/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-04), [HU-066/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-06).  
**Verificación prevista.** Prueba · [P-V2-10-06601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06601).

<a name="rf-148"></a>

#### RF-148 · Solicitar el reconocimiento de una contribución a una misión

Cuando un participante vinculado con actividad educativa completada solicite acreditar su contribución a la misión, el sistema debe dejar su solicitud pendiente de revisión del líder, con identificación del participante, la misión, el huerto y la campaña.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-065/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-065-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-06501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06501).

<a name="rf-149"></a>

#### RF-149 · Rectificar la acreditación personal

Cuando una corrección deje una contribución sin respaldo elegible para su misión y campaña, el sistema debe retirar la acreditación personal hasta que exista una contribución elegible, según RV2-18.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, DEF, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-086/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-086-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-08603](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08603).

<a name="rf-153"></a>

#### RF-153 · Mostrar los reconocimientos de una misión

Cuando un participante obtenga un reconocimiento vigente de la campaña, el sistema debe mostrar en su tablero el tipo de reconocimiento, la misión y la condición acreditada según RV2-18.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-07, RP-01, DEF, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-037/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-03).  
**Verificación prevista.** Prueba · [P-V2-10-03703](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03703).

<a name="rf-154"></a>

#### RF-154 · Rectificar la recompensa pública por decisión del MSP

Cuando el MSP observe un respaldo previamente verificado o revoque su verificación vigente, el sistema debe excluir esa verificación del cálculo público desde la primera consulta posterior a la decisión, conforme a RV2-17.3 y RV2-17.5.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-08, RP-02, RP-06, PLAN §3.2, DIS (D-04). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-053/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053-ca-01), [HU-054/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054-ca-01).  
**Verificación prevista.** Prueba · [P-V2-02-05301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05301).

<a name="rf-155"></a>

#### RF-155 · Mostrar el detalle del ajuste al responsable del huerto

Cuando el líder autorizado consulte el ajuste de su huerto, el sistema debe mostrar versiones afectadas, motivo registrado, actor, instante y puntajes anterior y actual.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, RP-02, PLAN §4, DIS (D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-087/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-087-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-08701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08701).

<a name="rf-159"></a>

#### RF-159 · Recuperar la acreditación reportada después de una corrección

Cuando el líder confirme el nuevo respaldo tras revisar los controles afectados y comprobar que cumple la regla de misión, el sistema debe acreditar el hito una sola vez en el tablero privado. Su nueva recompensa pública depende de verificación vigente según RV2-17.4.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-04, OB-07, RP-02, PLAN §4, DIS (D-04, D-06). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-088/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-088-ca-01).  
**Verificación prevista.** Prueba · [P-V2-10-08801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08801).

### 3.8 Foro y moderación

Compartir experiencias del foro bajo revisión por versión y ámbito.

**Capacidad y paquete.** C8 · I2-07.

<a name="rf-076"></a>

#### RF-076 · Consultar el foro publicado

Al consultar el foro, el sistema debe mostrar los temas y respuestas vigentes y publicados, con autor visible, comunidad y fecha según RV2-20.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, DEF, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-070/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-070-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-07001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07001).

<a name="rf-077"></a>

#### RF-077 · Proponer un tema en el foro

Cuando un participante habilitado envíe un tema válido, el sistema debe conservarlo como pendiente de decisión del líder de su comunidad.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, DEF, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-038/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-038-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-03801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-03801).

<a name="rf-078"></a>

#### RF-078 · Proponer una respuesta en el foro

Cuando un participante habilitado responda a un tema publicado, el sistema debe conservar la respuesta pendiente enlazada a ese tema.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, DEF, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-071/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-071-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-07101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07101).

<a name="rf-079"></a>

#### RF-079 · Aprobar un aporte comunitario

Cuando el líder autorice la versión pendiente de un aporte de su comunidad, el sistema debe habilitar su publicación y conservar la decisión registrada.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, DEF, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-039/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-039-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-03901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-03901).

<a name="rf-080"></a>

#### RF-080 · Retirar un aporte del foro

Cuando el moderador facultado retire un aporte publicado en su ámbito, el sistema debe excluirlo de la vista pública con decisión, motivo y regla registrados según RV2-20.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, DEF, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-075/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-01), [HU-075/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-02).  
**Verificación prevista.** Prueba · [P-V2-11-07501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07501).

<a name="rf-081"></a>

#### RF-081 · Mostrar las reglas del foro

Antes de registrarse o enviar un aporte, la persona debe poder consultar el texto vigente de las reglas y el rol responsable de moderarlo.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-14, DEF, DIS (D-07.4). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-070/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-070-ca-02).  
**Verificación prevista.** Demostración · [P-V2-11-07002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07002).

<a name="rf-082"></a>

#### RF-082 · Enviar a revisión una edición del foro

Cuando el autor edite un aporte publicado, el sistema debe conservar una nueva versión pendiente con la publicación anterior visible hasta una decisión que habilite su sustitución.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, DEF, PLAN §2.3, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-074/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-074-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-07401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07401).

<a name="rf-115"></a>

#### RF-115 · Rechazar un aporte del foro

Cuando el líder de la comunidad autora rechace una versión pendiente con motivo, el sistema debe mantener esa versión fuera de consulta pública y mostrar al autor la decisión registrada.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, RP-05, PLAN §3.1, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-073/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-07301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07301).

<a name="rf-139"></a>

#### RF-139 · Registrar el rechazo de una indicación medicinal sin respaldo

Cuando el líder facultado rechace una versión pendiente de su comunidad por contener una indicación medicinal sin fuente institucional autorizada, el sistema debe registrar esa causa y mantener la versión privada conforme a RV2-20.2.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, OB-05, PLAN §3.3, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-073/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-02).  
**Verificación prevista.** Prueba · [P-V2-11-07302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07302).

<a name="rf-152"></a>

#### RF-152 · Consultar el estado de un aporte propio

Cuando un participante consulte sus aportes al foro, el sistema debe mostrar el estado vigente de sus versiones y el motivo registrado de un rechazo dentro de su ámbito autorizado.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, DEF, PLAN §3.1, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-072/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-072-ca-01).  
**Verificación prevista.** Prueba · [P-V2-11-07201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07201).

<a name="rf-158"></a>

#### RF-158 · Retirar indicaciones medicinales ya publicadas que carecen de respaldo

Cuando el moderador facultado retire un aporte público de su ámbito por contener una indicación medicinal sin fuente institucional autorizada, el sistema debe ocultar el aporte y sus respuestas dependientes de la consulta pública y registrar la causa y la regla aplicada según RV2-20.4.

**Prioridad.** Media. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** OB-09, OB-05, RP-05, DIS (D-07.2). **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-075/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-02).  
**Verificación prevista.** Prueba · [P-V2-11-07502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07502).

### 3.9 Continuidad de los datos

Conservar identidades, evidencias e historial al actualizar los datos de V1.

**Capacidad y paquete.** Transversal · I2-00, I2-09 e I2-11.

<a name="rf-126"></a>

#### RF-126 · Conservar los datos de V1 al actualizar

Al actualizar una instalación desde V1, el producto debe permitir recuperar los identificadores, relaciones, registros, fotografías e historial existentes bajo las reglas de visibilidad de V2.

**Prioridad.** Alta. **Alcance.** Incluido en V2. **Estabilidad.** Definida.  
**Fuente.** CG-5, V1, PLAN §7. **Estado.** Especificado para V2. **Revisión.** V2.  
**HU y CA.** [HU-040/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-040-ca-01), [HU-Q-16/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-16-ca-01).  
**Verificación prevista.** Prueba · [P-V2-18-04001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-18-04001).

## 4. Reglas de negocio

Cada regla tiene revisión documental V2. «Base» indica que la fuente establece el principio que se conserva. El registro D identifica la decisión de diseño o el acuerdo operativo aplicable. La conformidad se comprueba mediante el caso asociado a cada requisito. Las reglas anteriores de V1 permanecen consultables mediante su commit de referencia.

| Regla | Tipo, fuente y estado | Enunciado y efecto observable |
| --- | --- | --- |
| RV2-01. Autoridad y ámbito | Restricción. DEF, aclaración de V1 y PLAN §3.1. D-07.1. | La comunidad escoge al líder. El MSP registra su autorización con vigencia y ámbito. Al perder vigencia una asignación se retira la facultad en la siguiente operación protegida. Las acciones pasadas conservan su autoría. El permiso de catálogo se concede explícitamente. |
| RV2-02. Cuenta, aceptaciones y pertenencia | Restricción. OB-12 a OB-14, DEF y PLAN §3.1. D-07.3 a D-07.5. | El alta requiere tres aceptaciones separadas de textos vigentes disponibles antes de escoger. La cuenta nueva tiene perfil normal. La pertenencia se activa por confirmación del líder. Puede registrarse un integrante sin crearle una cuenta. La baja conserva atribuciones históricas. Cuando cambie un texto, se aplica la nueva aceptación en las funciones afectadas por la política acordada. |
| RV2-03.1 Publicación de la revisión vigente | Restricción. OB-02, OB-08, RP-06 y PLAN §3.2. | Un huerto es público si su revisión vigente está validada, tiene nombre y coordenadas válidos y el líder confirma su publicación. |
| RV2-03.2 Pérdida de publicación | Transición. OB-08, RP-06 y PLAN §3.2. D-07.1. | Cambiar un dato objeto de revisión o revocar la validación retira la revisión de mapa, ficha pública, 3D público, galería y ranking. El líder conserva la gestión. Una actividad ordinaria sigue las reglas de visibilidad de su evidencia. |
| RV2-04. Estructura 3D | Restricción. OB-03, DEF y PLAN §2.3, DIS. | La escena corresponde a un croquis de referencia y una configuración versionada. El tipo de huerto pertenece a tierra, vertical, colgante o en recipientes. La cerca admite cerca viva, malla, madera o sin cerca. Las partes ubicables incluyen cultivo, circulación, cerca y bodega cuando existan. Retirar una zona requiere resolver sus asociaciones en la misma gestión del huerto. |
| RV2-05. Especies y cultivos | Hecho y restricción. DEF, V1 y PLAN §2.3. Base. | El cultivo identifica una ocurrencia concreta de una especie del catálogo vinculada al huerto. Solo ocupa una zona cultivable de ese mismo huerto. Sus estados informados son sembrado, en crecimiento, cosechado y perdido. La señalética de la V1 usa rojo para caliente y verde para fría, con texto equivalente. Las condiciones lunares de las prácticas se detallan en D-05 y §4.2. Registrar una actividad y actualizar el estado informado son acciones distintas. |
| RV2-06. Procedencia institucional | Restricción. OB-05, OB-10, OB-15, MSP y PLAN §3.3. D-07.1. | El catálogo lo gestiona el perfil MSP facultado. Una ficha distingue su código, versión, estado y fuente con referencia específica para el contenido medicinal. El líder vincula fichas y gestiona sus fotos. Los campos sin respaldo quedan sin dato. Desactivar una versión o ficha impide nuevas selecciones según corresponda y mantiene referencias históricas autorizadas. El material educativo y las etiquetas usan contenido trazado de solo lectura. |
| RV2-07.1 Información pública | Restricción. V1, LEY y PLAN §3.1–3.3. D-07.5. | La ficha pública muestra datos autorizados de la revisión del huerto, plantas, cultivos y las fotos vigentes que el líder autorice. Los hitos y puntajes públicos se rigen por RV2-17.3. |
| RV2-07.2 Información reservada | Restricción. V1, LEY y PLAN §3.1–3.3. D-07.5. | Contactos privados, datos de integrantes, fotos sin publicación y revisiones anteriores se consultan solo en sus ámbitos autorizados. El MSP puede verificar una evidencia según sus facultades y la foto mantiene su visibilidad previa. |
| RV2-08.1 Evidencia fotográfica | Restricción. OB-06, RP-03, V1 y PLAN §3.3. | Cada hecho confirmado incluye foto JPEG o PNG de contenido válido de hasta 5 MiB, equivalentes a 5 242 880 bytes. Borradores e intentos fallidos quedan fuera de los hechos confirmados. |
| RV2-08.2 Fecha del hecho | Restricción. OB-06, V1 y PLAN §3.3. | Se distinguen el instante del hecho y el de registro. La fecha del hecho puede ser histórica y tiene como límite el instante actual. Los cálculos usan la ocurrencia real. |
| RV2-09.1 Reenvío de una operación | Restricción. V1 y PLAN §5.3, RC-I2-08 y RC-I2-14. | El reenvío idéntico recupera el resultado de la misma operación sin duplicar su registro ni sus efectos en movimientos o puntos. |
| RV2-09.2 Identidad de la operación | Restricción. V1 y PLAN §5.3, RC-I2-08 y RC-I2-14. | Reusar la identidad de un envío confirmado con datos diferentes produce un conflicto. Un envío iniciado deliberadamente como operación nueva conserva identidad propia. |
| RV2-10.1 Corrección e historial | Restricción. V1, OB-06 y PLAN §3.3. | La corrección parte de la revisión vigente, exige motivo y conserva la revisión anterior. |
| RV2-10.2 Efectos de la corrección | Transición. OB-06, RP-03 y PLAN §3.3. | La corrección reevalúa las condiciones afectadas. Una decisión cuyo respaldo perdió vigencia se conserva en el historial. Los efectos en hito, insignia y talento se rigen por RV2-17 a RV2-19. |
| RV2-11.1 Instante y zona de evaluación | Derivación. DEF, MSP, referencia lunar V1, PLAN §3.3. D-05. | Se emplea el instante del hecho en su zona horaria, continental o Galápagos. El calendario general de V1 identifica la referencia diaria de las 12:00 de la zona continental. La V2 conserva los cortes por puntos medios entre eventos como convención del calendario. El comienzo de cada intervalo se incluye y el instante de su término corresponde a la fase siguiente. |
| RV2-11.2 Regla o fase ausente | Derivación. DEF, MSP y PLAN §3.3. D-05. | Un hecho con regla aplicable y fase indeterminada queda pendiente. Una etapa sin regla lunar aplicable se evalúa como no aplica. |
| RV2-12.1 Preparación y siembra | Regla del ciclo. DEF, MSP, OB-06 y PLAN §3.3. D-05. | Preparar el suelo se considera conforme en luna oscura. Sembrar se considera conforme en creciente o llena. La espera se calcula en días calendario entre las fechas locales de la preparación y la siembra en el mismo huerto. Cumple a partir de 15 días. |
| RV2-12.2 Cosecha de hojas, flores y frutos | Regla del ciclo. DEF, MSP, OB-06 y PLAN §3.3. D-05. | Estas partes cumplen la condición lunar de cosecha en creciente o llena. |
| RV2-12.3 Cosecha de semillas y raíces | Regla del ciclo. DEF, MSP, OB-06 y PLAN §3.3. D-05. | Estas partes cumplen la condición lunar de cosecha en menguante. |
| RV2-12.4 Hechos y aplicación de la regla | Restricción. DEF, MSP, OB-06 y PLAN §3.3. | Las condiciones de cada etapa figuran en §4.2. Un hecho válido con condición desfavorable o pendiente se conserva en bitácora. Cada evaluación muestra lo calculado y lo declarado con su fuente y versión, que se usan en la lista de chequeo y las misiones. |
| RV2-13.1 Lista aplicable | Restricción de revisión. RP-03, OB-06 y PLAN §3.2. D-05. | La lista se identifica por etapa, versión y práctica comunitaria cuando corresponda. La revisión distingue comprobaciones automáticas de observaciones declaradas y permite comparar registros del mismo cultivo con etapa y fecha. |
| RV2-13.2 Resultado y motivo | Restricción de revisión. RP-03 y PLAN §3.2. | Cada ítem registra cumple, no cumple, pendiente o no aplica con autor, versión e instante. Los estados no cumple y no aplica requieren motivo. La omisión muestra MSG-54 y conserva la revisión vigente. |
| RV2-13.3 Efecto sobre el respaldo | Restricción de revisión. RP-03, OB-06 y PLAN §3.2. | La corrección devuelve a pendiente cada control humano cuyos datos o evidencia cambiaron. Un control aplicable pendiente o incumplido impide confirmar el respaldo del hito que lo exige. |
| RV2-14. Lote y etiqueta | Restricción. OB-06, OB-11, MSP y DEF. Base. | El lote se vincula a su cosecha y a la versión institucional que respalda la etiqueta. El líder registra cantidades, fechas y condiciones del lote. Los datos medicinales, incluidas las advertencias o dosificaciones si la fuente autorizada las aporta para la etiqueta, son de solo lectura y mantienen su procedencia. La caducidad se presenta si se registró y su comparación usa la fecha local del huerto. La ausencia de dato se indica expresamente. |
| RV2-15. Bodega y existencias | Restricción y cálculo. OB-11, MSP y PLAN §2.3. | Se distinguen las condiciones de bodega, secado y conservación. Cada espacio admite los recursos de su finalidad, entre ellos herramientas, implementos, semillas, estacas, esquejes, plántulas, abonos y lotes empacados. Las existencias resultan de restar las salidas confirmadas de las entradas confirmadas de la misma unidad. Solo se admiten cantidades positivas en la unidad registrada. Una salida que exceda las existencias se rechaza. |
| RV2-16.1 Vigencia de campaña | Restricción. OB-07, RP-01, DEF y PLAN §4. D-06. | La campaña tiene inicio, fin y regla fija. El hecho que completa el hito debe pertenecer al período. Los antecedentes válidos pueden ser anteriores. |
| RV2-16.2 Recompensa del huerto | Restricción. OB-07, RP-01 y PLAN §4. D-06. | Cada combinación de huerto, misión y campaña acredita una única recompensa. La práctica y sus evidencias sustentan el hito. La pregunta educativa orienta el aprendizaje individual. |
| RV2-17.1 Vigencia del respaldo | Derivación. OB-04, OB-08 y PLAN §3.2. D-04. | Cada respaldo reúne las revisiones de actividades, evidencias y controles y la regla de campaña que permiten acreditar el hito por sí solas. Un cambio modifica el respaldo si cambia un hecho o vínculo que la regla usa, incluidos instante, cultivo o zona, parte cosechada o antecedente exigido, o si cambia una foto o declaración revisada. También cambia al sustituir el resultado de un control exigido. Una nota de seguimiento independiente mantiene intacta la vigencia si conserva los datos y revisiones de respaldo. |
| RV2-17.2 Puntos del tablero privado | Derivación. OB-04, OB-07, RP-02 y PLAN §3.2. D-04 y D-06. | Si existe al menos un respaldo completo vigente confirmado por el líder, el tablero cuenta una recompensa y distingue si está reportada o tiene verificación MSP vigente. Si ningún respaldo conserva la confirmación del líder y hay controles afectados por revisar, el hito figura pendiente de revisión y aporta cero puntos. Si todos los respaldos disponibles incumplen alguna condición de la regla, el tablero indica el incumplimiento y el hito aporta cero puntos. |
| RV2-17.3 Verificación institucional y puntos públicos | Restricción. OB-08, RP-06 y PLAN §3.2. D-04. | El expediente tiene a lo sumo una decisión vigente del MSP por hito y revisión sometida, con identificación exacta de los respaldos evaluados. Una decisión posterior sustituye a la vigente y conserva los actos previos en el historial. El ranking cuenta la recompensa una vez si el huerto está publicado y existe al menos un respaldo completo vigente con verificación favorable. Las decisiones históricas permanecen en el expediente. La observación o revocación registra su motivo y retira la verificación afectada del cálculo público. |
| RV2-17.4 Cambio y recuperación | Transición. OB-04, OB-08, RP-02 y PLAN §3.2–4. D-04. | Al cambiar el respaldo, la verificación previa queda histórica para los datos afectados. Tras la corrección se recalcula según los respaldos todavía vigentes. Una nueva confirmación del líder devuelve la recompensa al tablero cuando se completan los controles afectados. Solo una nueva verificación favorable permite que el respaldo corregido vuelva a contar en el ranking. |
| RV2-17.5 Respaldos alternativos y decisión desfavorable | Derivación. OB-04, RP-02 y PLAN §3.2–4. D-04. | Otro respaldo completo vigente y ya verificado mantiene la recompensa pública. Otro respaldo completo vigente que solo confirme el líder mantiene la recompensa reportada en el tablero. Una observación o revocación MSP por sí sola conserva esa recompensa privada si los controles comunitarios siguen cumplidos. El tablero distingue esa decisión de la revisión pendiente del líder. |
| RV2-17.6 Explicación del puntaje | Restricción. RP-02, PLAN §4 y RV2-07.2. | El ranking del huerto elegible muestra hito, regla de campaña, instante, puntajes anterior y actual, variación y causa pública. Las causas públicas son «Respaldo verificado», «Evidencia corregida», «Respaldo observado por el MSP» o «Verificación revocada por el MSP» según el evento. Si el huerto deja de ser elegible, se retiran de consulta su fila y sus resúmenes. El líder del huerto consulta el motivo completo y las versiones en gestión. |
| RV2-17.7 Posición y orden | Derivación. OB-04, RP-02 y PLAN §4. D-06. | Los huertos elegibles se ordenan por puntos verificados de mayor a menor. Su posición es uno más el número de puntajes superiores. Los empates comparten posición con orden visual estable. En el ranking comunitario cuenta el puntaje del mejor huerto elegible de cada comunidad. |
| RV2-18.1 Acreditación individual | Derivación. DEF, OB-07 y PLAN §4. D-06. | La acreditación personal exige la actividad educativa completada y una contribución confirmada al hito de su comunidad. Cada misión y campaña da puntos al participante una vez. La corrección rectifica sus puntos si invalida su única contribución elegible. Otro respaldo del hito conserva esos puntos únicamente si también acredita la contribución de esa persona. |
| RV2-18.2 Nivel y talento | Derivación. DEF, OB-07 y PLAN §4. D-06. | Se asigna el mayor nivel cuyas condiciones se cumplen. Aprendiz al inicio, Oficial con al menos dos tipos de misión acreditados y Maestro con cuatro tipos y un talento vigente. El talento es un reconocimiento interno. Su vigencia se reevalúa al corregir la evidencia que lo sostiene. |
| RV2-19. Insignia heredada | Derivación. V1 RN-08 y PLAN §4. Base. | «Documentación lunar» es una insignia única por comunidad, sustentada por al menos una siembra vigente, conforme, con fotografía y perteneciente a un huerto publicado. Se mantiene mientras exista otro respaldo elegible. Su regla es independiente de los puntos de campaña y de la verificación de hitos de V2. |
| RV2-20.1 Participación | Restricción. OB-09, OB-14, RP-05 y DEF. D-07.2 y D-07.4. | El vínculo vigente y la aceptación de las reglas habilitan el envío de texto y enlaces admitidos. Las experiencias se atribuyen a sus autores con la identidad permitida. |
| RV2-20.2 Revisión de una versión pendiente | Transición. OB-09, RP-05 y PLAN §3.1. D-07.2. | El líder facultado de la comunidad autora aprueba o rechaza la versión pendiente de un tema o respuesta de su ámbito. Una indicación medicinal sin fuente institucional se rechaza con motivo registrado y la versión sigue privada. |
| RV2-20.3 Edición | Transición. OB-09 y PLAN §3.1. | Una edición de su autor queda pendiente de revisión. La versión aprobada conserva la visibilidad que tenga al iniciar la edición. |
| RV2-20.4 Retiro de una publicación | Transición. OB-09, RP-05 y PLAN §3.1. D-07.2. | El moderador facultado retira de consulta el aporte publicado que incumple la regla aplicable y sus respuestas dependientes. Registra motivo, regla y versión afectada. Incluye indicaciones medicinales sin fuente institucional que ya fueran públicas. |

### 4.1 Estados y transiciones

| Objeto | Evento y responsable | Estado resultante y criterio de consulta |
| --- | --- | --- |
| Huerto | Alta por líder autorizado | Borrador, privado. |
| Huerto | Envío por líder de una revisión válida | En revisión, con revisión identificada. |
| Huerto | Observación del MSP con motivo | Observado, el líder consulta motivo y prepara su reenvío. |
| Huerto | Validación por MSP de la versión vigente | Validado, listo para que el líder confirme publicación si cumple RV2-03. |
| Huerto | Publicación del líder | Validado y publicado para consultas de RV2-03. |
| Huerto | Cambio de dato objeto de validación | Nueva revisión en borrador y visibilidad privada hasta nueva validación y publicación. |
| Huerto | Revocación de la validación por MSP | Revocado y privado. El historial conserva la decisión. |
| Evidencia | Registro de un hecho válido | Actividad vigente, con lista de chequeo disponible para revisión. |
| Respaldo del hito | Checklist y condiciones cumplidos, confirmados por líder | Reportado. Habilita la recompensa privada y su revisión por el MSP. |
| Respaldo del hito | Verificación vigente por MSP | Verificado. Habilita la recompensa pública si el huerto resulta elegible. |
| Respaldo del hito | Observación o revocación motivada por MSP | El respaldo deja de habilitar puntos públicos. Sigue habilitando la recompensa privada mientras se mantengan los controles comunitarios. |
| Respaldo del hito | Corrección de dato o evidencia determinante | Pendiente de revisión si falta comprobar un control afectado, o condición incumplida si la regla ya falla. Retira el respaldo del cálculo de ambos puntajes hasta su revisión. |
| Aporte | Envío del autor | Pendiente. Acceso del autor y responsable de revisión. |
| Aporte | Decisión del líder de su comunidad | Aprobado para publicación o rechazado con motivo. |
| Aporte | Edición del autor o retiro por moderador | Edición pendiente con versión publicada preservada, o retiro de publicación con efecto sobre sus respuestas. |

El estado de revisión institucional del huerto y su visibilidad son dimensiones distintas. Una decisión válida habilita publicar. La confirmación del líder hace visible el huerto. Un resultado de checklist, la verificación del hito y la publicación de una fotografía tienen alcances propios.

<a name="estados-del-respaldo"></a>

El diagrama sigue un respaldo a través de sus revisiones. Los puntos del hito se agregan una vez considerando todos sus respaldos, incluida la alternativa de RV2-17.5.

```mermaid
stateDiagram-v2
    state "Pendiente de revisión del líder" as Pendiente
    state "Condición incumplida" as Incumplido
    state "Reportado" as Reportado
    state "Verificado" as Verificado
    state "Observado o revocado por MSP" as Retirado
    [*] --> Pendiente
    Pendiente --> Reportado: líder confirma controles y elegibilidad
    Pendiente --> Incumplido: comprueba condición incumplida
    Reportado --> Verificado: MSP verifica versión vigente
    Reportado --> Retirado: MSP observa
    Verificado --> Retirado: MSP observa o revoca
    Reportado --> Pendiente: corrección que requiere revisión
    Verificado --> Pendiente: corrección que requiere revisión
    Verificado --> Incumplido: corrección que invalida la condición
    Retirado --> Pendiente: subsanación cambia el respaldo
    Retirado --> Verificado: nueva decisión favorable sobre respaldo vigente
    Incumplido --> Pendiente: nueva corrección permite otra revisión
```

En el expediente del huerto, el MSP evalúa identificación, ubicación, jurisdicción y estructura 3D documentada, según D-07.1. La decisión identifica la revisión evaluada. La bitácora, las fotografías y el estado del cultivo tienen su revisión y visibilidad propias.

### 4.2 Condiciones del ciclo y control de evidencias

| Etapa | Regla lunar de referencia | Condiciones y evidencias que se revisan |
| --- | --- | --- |
| Preparación | Luna oscura, según RV2-12.1. | Zona, retiro y tratamiento de maleza, remoción, abono si aplica y disposición. Contrastar al menos 15 días calendario locales entre la preparación y la siembra según RV2-12.1. Los mensajes de evaluación son MSG-51, MSG-52 y MSG-53. |
| Siembra | Creciente o llena. | Cultivo, propagación y técnica. Ritual y horario declarados, referencia de salida del sol y horario de siembra de la definición. La señalética registra nombre, cualidad y texto equivalente. |
| Cuidados | No aplica en el alcance V2 de evaluación del hecho. | Deshierbe, replante, aporque o riego. Revisar fecha, tipo, técnica y evidencias de avance del mismo cultivo. |
| Baño previo | No aplica en el alcance V2 de evaluación del hecho. | Baño del mismo cultivo que la cosecha. El vínculo comprueba que el baño no sea posterior, y el líder revisa la anterioridad en el checklist. DEF indica dos días y MSP indica uno a dos. La aplicación académica conserva esas referencias y la revisión humana del intervalo. |
| Cosecha | Creciente o llena para hojas, flores y frutos. Menguante para semillas y raíces. RV2-12.2 y RV2-12.3. | Parte recolectada, ritual de gratitud y condiciones declaradas. El cálculo lunar usa la parte y el instante del hecho. MSG-51, MSG-52 y MSG-53 comunican su resultado. |
| Limpieza | No aplica. | Cosecha de origen, procedimiento y condiciones declaradas. |
| Secado | No aplica. | Cosecha, fechas, lugar, sombra, techo y ventilación. Mostrar la duración frente a la referencia de 10 a 15 días. La referencia orienta el seguimiento. |
| Empaquetado | No aplica. | Lote, origen, peso, unidad, fechas informadas y ubicación. La etiqueta usa la fuente del lote. |

El ritual de producción se documenta con la siembra y el de gratitud con la cosecha. La señalética se vincula al cultivo de la siembra. Todas las etapas tienen evidencia fotográfica. Una recomendación mostrada en el calendario lunar orienta la práctica y su incorporación como condición de validación se registra en la regla aprobada. Los casos de D-05 verifican días calendario locales y los instantes anterior, exacto y posterior a la transición. [Referencia lunar de V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/8108ab28e3901e4f6394a157f24a17481d718e60/docs/Referencia_lunar-TechmOS.md).

### 4.3 Misiones de la campaña

| Misión | Respaldo mínimo del hito | Puntos del huerto | Puntos personales |
| --- | --- | ---: | ---: |
| Preparar el espacio | Preparación con foto y condiciones aplicables revisadas. | 10 | 5 |
| Sembrar con saberes | Siembra, señalética y condiciones de secuencia y fase satisfechas. | 20 | 10 |
| Cuidar y mostrar avance | Cuidado y comparación de dos evidencias del mismo cultivo, con revisión del líder. | 20 | 10 |
| Cosechar y conservar | Cosecha, cuidados previos aplicables, limpieza, secado, empaquetado y lote identificado en bodega. | 30 | 15 |

La campaña `CAMPANA-2026-2027`, regla `R1`, empieza el 1 de septiembre de 2026 a las 00:00 y finaliza el 1 de marzo de 2027 a las 00:00, con desfase UTC−05:00. El inicio es inclusivo y el fin exclusivo. El máximo por campaña es 80 puntos por huerto y 40 por participante. La persona participante abre la lección de la misión. El líder documenta la práctica con foto y confirma el respaldo cuando cumple los controles de la lista de chequeo. El tablero indica el objetivo, el paso pendiente y la recompensa. La confirmación incorpora la recompensa al tablero y la decisión favorable del MSP la incorpora al ranking de huertos elegibles.

El [diagrama de estados](#estados-del-respaldo) muestra qué ocurre cuando se corrige la evidencia o cambia la decisión del MSP. Si la corrección del único respaldo deja controles pendientes, el hito aporta cero puntos hasta una nueva confirmación del líder. Los demás hitos conservan sus puntos según sus propios respaldos. El [Anexo C §2.1](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#transiciones-de-puntaje) muestra la secuencia con los puntajes de ambas vistas. El nivel inicial es Aprendiz. Oficial requiere al menos dos tipos de misión acreditados. Maestro requiere acreditar los cuatro tipos y contar con un talento vigente. La [Auditoría de la V2](Auditoria_V2_techmOS.md) registra las diferencias observadas en los respaldos de «Cosechar y conservar» y «Sembrar con saberes».

## 5. Requisitos de datos

**Obligatoriedad.** Un campo obligatorio se exige al confirmar la operación correspondiente. Los campos educativos ausentes se presentan como no informados. Los textos y el tratamiento de datos reales se rigen por D-07.4 y D-07.5. La demostración usa datos ficticios.

| Concepto o campo | Formato y regla de admisión | Obligatorio | Visibilidad y conservación |
| --- | --- | --- | --- |
| Cuenta | Identificador único, nombre de presentación, credenciales y estado. Los datos de acceso se protegen por RC-I2-13 y RC-I2-15. | Identidad y credenciales al crear cuenta. | Privada. Nombre de presentación visible donde esté autorizado. |
| Aceptación | Cuenta, documento, versión e instante. Tipos independientes para términos, tratamiento de datos y reglas del foro. | Tres al confirmar el alta. | Privada, con historial de versiones aceptadas. |
| Comunidad e integrante | Identidad, nombre de comunidad, descripción y contacto del responsable. Integrante con nombre y relación, fecha de nacimiento y género según política. Nivel y talentos derivados. | Nombre e identificación de la relación. Otros campos según D-07.5. | Nombre y datos autorizados de la comunidad en público. Contacto e información personal de integrantes restringidos. |
| Asignación y solicitud | Persona, comunidad o huerto, permiso, referencia de autorización, ámbito, vigencia y decisión. | Para operar como líder o representante con alcance restringido. | Acceso por perfil. Las decisiones previas conservan su autoría. |
| Huerto y ubicación | Nombre con al menos un carácter no blanco. Rango numérico de latitud de −90 a 90 y longitud de −180 a 180, extremos inclusivos. Provincia y parroquia para identidad territorial. El representante del MSP revisa la ubicación y su jurisdicción en el expediente según D-09. Área numérica en m² mayor o igual a cero si se reporta. | Nombre al registrar. Ubicación apta para revisión antes de publicar. | Publicación según RV2-03. Dirección y contacto según D-07.5. |
| Configuración | Tipo de huerto y de cerca de RV2-04, croquis, partes y posición en la distribución. Identidad de zona en un huerto. | Datos de la parte al agregarla. Croquis de referencia para la revisión. | Versión aprobada pública en huerto publicado. Borradores privados. |
| Especie y ficha | Código, versión y fuente. Nombre común, científico y otros nombres, familia, altitud, distribución, ciclo, cualidad, usos, advertencias y foto donde corresponda. | Código, nombre común y procedencia al publicar una ficha. Datos críticos requieren su fuente. | Información institucional aprobada pública. Datos no conciliados privados. |
| Cultivo | Identidad, ficha vinculada, zona cultivable, estado informado y fechas de registro y actualización. | Para un cultivo registrado. | Dentro de la vista del huerto autorizada. |
| Actividad | Identidad, tipo, cultivo o zona según etapa, momento real no futuro, zona del huerto, datos de etapa, foto, autor e instante de registro. | En la confirmación del hecho según RV2-08 y §4.2. | Registro e historial privados salvo evidencia vigente autorizada en la galería. |
| Foto de especie o evidencia | JPEG/PNG de contenido válido, máximo 5 242 880 bytes. La foto se asocia a una ficha propia o revisión de actividad. | Actividad confirmada. Opcional en ficha de especie. | Visibilidad según §2.3 y RV2-07. Las fotos históricas quedan restringidas. |
| Clip de seguimiento | MP4 con video H.264, hasta 30 segundos y 5 242 880 bytes. Un clip por versión del hecho. | Adjuntar es voluntario. La foto del hecho es obligatoria. | Solo gestión autorizada y consulta pública si la foto vigente del hecho y el huerto son públicos. |
| Labor planificada | Huerto, nombre de la labor y fecha posterior al día local. El período de aviso comprende el día anterior y el día previsto. | Nombre y fecha al confirmar. | Agenda y avisos del líder autorizado, con registro independiente de los hechos. |
| Evaluación y checklist | Identificadores de revisión de actividad y regla, tipo de control, resultado, motivo aplicable, autor e instante. | Versión de lista al registrar el hecho. Decisión humana al confirmar la revisión. | Acceso a través de la actividad y expediente autorizado. |
| Decisión institucional | Objeto, versión o conjunto de revisiones, decisión, actor, ámbito, motivo e instante. | Al verificar, observar o revocar. | Expediente restringido. Estado público de verificación cuando proceda. |
| Campaña y hito | Período, versión de regla, misión, recompensa y huerto. Cada respaldo identifica las revisiones de actividades, evidencias y controles de los que depende. Cada ajuste identifica evento, instante, puntos anteriores y actuales y causa pública cuando corresponda. | Al confirmar el respaldo o rectificar el puntaje. | Ranking muestra puntos verificados y el resumen público de RV2-17.6. El acceso a expedientes y motivos completos depende del ámbito. |
| Bodega, movimiento y lote | Espacio, categoría y finalidad. Para movimientos, cantidad positiva en unidad registrada e identidad del recurso o lote. El lote conserva origen, peso y unidad, etiqueta, fecha de empaquetado y caducidad si se informa. | Identificación, unidad y cantidad en movimientos. Origen y fecha al empaquetar. | Gestión privada. Referencia de bodega en el 3D cuando exista. |
| Tema y aporte | Texto, autor, comunidad, fecha, reglas aplicadas y versión. Una respuesta tiene un tema principal. | En el envío. Motivo para rechazo o retiro. | Solo versión autorizada pública. Pendientes e historial restringidos. |

Durante la evaluación, cada registro histórico conserva su relación con la evidencia y la decisión que lo originó. Para el piloto con datos reales, D-07.5 define finalidad, conservación, acceso, retiro y tratamiento de datos de menores.

## 6. Interfaces externas y mensajes

| Interfaz | Requisito de interacción |
| --- | --- |
| Usuario y navegador | La navegación distingue consulta pública, participación y gestión. Los pasos críticos presentan estado, acción siguiente y mensajes en español. La iconografía y los colores se acompañan de texto. Los criterios de teclado, contraste, ampliación y dispositivos están en el Anexo B. |
| Mapa base | Identifica su fuente y permite ubicar los huertos publicados. Si el mapa falla y el producto conserva sus datos, se ofrece la lista correspondiente. |
| Referencia lunar | El resultado identifica el alcance de la regla y su versión. Las pruebas contrastan los eventos astronómicos con la referencia y prueban por separado las fronteras de la convención cultural. |
| Fuentes del MSP | Cada referencia identifica documento, anexo o página cuando consta. El contenido autorizado puede consultarse desde la ficha o lección. La revisión institucional de la V2 se realiza con usuarios de la aplicación. |
| Transporte y archivos | La aplicación publicada se accede mediante HTTPS. La persona conoce el formato y tamaño admitidos al adjuntar una foto. Para clips se informa el contenedor, el códec, la duración y el tamaño máximo de RF-058. |

### 6.1 Catálogo de mensajes

Los mensajes tienen identificador estable. Los textos heredados se mantienen donde la semántica coincide con V1. La revisión de interfaz mantiene en un mismo catálogo el texto, su circunstancia y su relación con el criterio. Los parámetros entre llaves se reemplazan por el dato autorizado del caso. Varias causas pueden compartir mensaje si indican la misma acción correctiva y los casos de prueba discriminan sus efectos.

| ID | Mensaje visible | Situación |
| --- | --- | --- |
| MSG-01 | Usuario o contraseña incorrectos. | Acceso inválido. |
| MSG-02 | Tu sesión ha finalizado. Inicia sesión para continuar. | Sesión inválida o vencida. |
| MSG-03 | No tienes permiso para modificar la información de este huerto. | Modificación ajena. |
| MSG-04 | Completa el campo obligatorio: {campo}. | Dato obligatorio ausente. |
| MSG-05 | La superficie debe ser un número mayor o igual a 0. | Área inválida. |
| MSG-06 | Las coordenadas no son válidas: la latitud debe estar entre -90 y 90 y la longitud entre -180 y 180. | Coordenadas fuera de rango. |
| MSG-07 | La imagen debe estar en formato JPEG o PNG y pesar como máximo 5 MiB. | Formato, contenido o tamaño no admitido. Texto V2 alineado con el límite heredado en bytes. |
| MSG-08 | La fecha y hora de la actividad no pueden ser posteriores al momento actual. | Hecho futuro. |
| MSG-09 | La zona seleccionada no pertenece a este huerto. | Zona de otro huerto. |
| MSG-10 | Selecciona un estado válido: sembrado, en crecimiento, cosechado o perdido. | Estado inválido de cultivo. |
| MSG-11 | No se pudo guardar la fotografía. La actividad no se registró. Inténtalo nuevamente. | Fallo al guardar foto con operación confirmada como fallida. |
| MSG-12 | Indica el motivo de la corrección. | Motivo ausente. |
| MSG-13 | No se pudo cargar la vista 3D del huerto. Puedes consultar sus zonas y cultivos en la lista. | Escena indisponible con datos en lista. |
| MSG-14 | El huerto solicitado no existe o no está publicado. | Ficha pública indisponible. |
| MSG-15 | Conforme con la condición lunar: la siembra se realizó en {fase}. | Siembra conforme. |
| MSG-16 | No conforme con la condición lunar: la siembra se realizó en {fase}. La práctica indica luna creciente o luna llena. | Siembra no conforme. |
| MSG-17 | Pendiente de comprobación: no hay información de fase lunar para la fecha de la siembra. | Regla de siembra aplicable sin fase calculable. |
| MSG-18 | Tu comunidad aún no tiene la insignia Documentación lunar: se necesita al menos una siembra con fotografía realizada en luna creciente o luna llena. | Reto heredado sin respaldo elegible. |
| MSG-19 | El cultivo seleccionado no pertenece a tu huerto. | Cultivo fuera de la asignación. |
| MSG-20 | El calendario lunar está disponible desde {fecha inicial} hasta {fecha final}. | Período lunar fuera de rango. |
| MSG-21 | El huerto no tiene ubicación registrada y no puede publicarse en el mapa. | Falta ubicación publicable. |
| MSG-22 | Esta zona no tiene cultivos registrados. | Zona sin cultivos públicos. |
| MSG-23 | Esta siembra no tiene correcciones registradas. | Historial de siembra sin correcciones. |
| MSG-24 | Este envío ya se registró con otros datos. Revisa el resultado antes de realizar un nuevo envío. | Reenvío con datos distintos. |
| MSG-25 | La siembra cambió desde que abriste la corrección. Revisa la versión vigente e inténtalo nuevamente. | Conflicto de revisión de siembra. |
| MSG-26 | No se pudo validar la solicitud. Actualiza la página e inténtalo nuevamente. | Operación protegida con validación de sesión no aceptada. |
| MSG-27 | No se pudo guardar la actividad. Los cambios no se registraron. Inténtalo nuevamente. | Guardado rechazado o revertido. |
| MSG-28 | La información educativa proviene del catálogo del MSP. Selecciona una ficha institucional. El contenido educativo es de lectura. | Intento de edición de contenido institucional por líder. |
| MSG-29 | La zona seleccionada no es una zona de cultivo. | Zona sin aptitud para registrar un cultivo. |
| MSG-30 | Revisa y acepta {documento} para continuar el registro. | Aceptación obligatoria ausente. |
| MSG-31 | Reasigna los cultivos de esta zona antes de retirarla. | Zona con cultivos asociados. |
| MSG-32 | El MSP debe validar la versión actual del huerto antes de publicarla. | Publicación sin revisión válida. |
| MSG-33 | Revisa la observación del MSP: {motivo}. | Huerto o hito observado. |
| MSG-34 | La versión que abriste ya cambió. Revisa la versión vigente antes de decidir. | Decisión institucional sobre respaldo obsoleto. |
| MSG-35 | La cantidad supera las existencias disponibles de {recurso}. Revisa la cantidad que deseas retirar. | Salida superior a las existencias. |
| MSG-36 | La ficha seleccionada no está disponible. Elige otra ficha activa del catálogo. | Selección inexistente o inactiva. |
| MSG-37 | Ingresa una cantidad mayor que cero. | Cantidad no positiva. |
| MSG-38 | Completa los ítems pendientes del checklist antes de confirmar el hito. | Revisión obligatoria incompleta. |
| MSG-39 | Hito reportado. Sus puntos aparecerán en el ranking cuando el MSP verifique el respaldo vigente. | Hito del líder pendiente de verificación pública. |
| MSG-40 | Tu aporte está pendiente de revisión por el líder de tu comunidad. | Aporte enviado o editado. |
| MSG-41 | Dato no informado en la fuente autorizada. | Campo educativo sin dato. |
| MSG-42 | Aún no hay huertos publicados para mostrar. | Consulta disponible sin resultados. |
| MSG-43 | El mapa no está disponible. Puedes consultar los huertos en la lista. | Indisponibilidad del mapa base. |
| MSG-44 | No se ha confirmado el resultado del envío. Consulta el estado o reintenta el mismo envío. | Respuesta interrumpida. |
| MSG-45 | Revisa y acepta la versión vigente de {documento} para usar esta función. | Renovación de aceptación exigida. |
| MSG-46 | Tu aporte requiere cambios: {motivo}. | Aporte rechazado. |
| MSG-47 | No tienes permiso para realizar esta acción. | Operación protegida fuera de ámbito. |
| MSG-48 | Caducidad no informada. | Lote sin fecha registrada. |
| MSG-49 | No pudimos iniciar la sesión. Espera {segundos} segundos antes de volver a intentar. | Retardo de autenticación aplicable según RC-I2-15. |
| MSG-50 | La actividad cambió desde que abriste la corrección. Revisa la versión vigente. | Conflicto de revisión en otra etapa. |
| MSG-51 | Condición lunar conforme para {labor}: fase {fase}. | Preparación o cosecha en fase admitida. En cosecha, la labor identifica la parte. |
| MSG-52 | Condición lunar no conforme para {labor}: fase {fase}. Consulta las fases de referencia: {fases admitidas}. | Preparación o cosecha en fase distinta de la admitida. |
| MSG-53 | Condición lunar pendiente para {labor}. Falta información de fase para la fecha del hecho. Comprueba su evaluación antes de acreditar el hito. | Preparación o cosecha con regla aplicable y fase indeterminada. |
| MSG-54 | Indica por qué marcaste «{resultado}» en «{ítem}» antes de guardar la revisión. | Falta el motivo de un ítem no cumple o no aplica. |
| MSG-55 | Registra el movimiento en {unidad}, que es la unidad de {recurso}. | Unidad distinta de la registrada. |

MSG-07, MSG-11, MSG-16, MSG-27 y MSG-28 mantienen su identidad y ajustan el texto en V2. Sus casos históricos se vinculan a la versión actual del mensaje en §9. MSG-30 a MSG-55 corresponden a los recorridos ampliados. Cada verificación comprueba el mensaje y el estado del registro antes y después.

## 7. Requisitos de calidad

La selección de calidad de producto considera las 9 características y 40 subcaracterísticas de ISO/IEC 25010:2023. Las 15 exigidas por la retroalimentación tienen una traza explícita. El plan conserva 23 asuntos de calidad con IDs RC-I2-02 a RC-I2-24 y usa RC-I2-01 como criterio de salida de completitud. La especificación divide condiciones comprobables en CA cuando una fila del plan agrupa más de una medida o una consecuencia.

- Las condiciones locales, como conservar los datos válidos ante un archivo rechazado, pertenecen a la historia funcional correspondiente.
- Las propiedades transversales, como disponibilidad, rendimiento, adaptabilidad o modularidad, se expresan en historias de calidad. La capacidad de modificar una recompensa se mide como mantenimiento de una regla y sus campañas previas.
- La medición de resultados con personas se especifica por separado bajo calidad en uso. El alcance observado depende de las tareas, muestra y entorno efectivamente evaluados.

Consultar [Anexo B. Modelo, medidas y umbrales](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) y [Anexo A. Historias y criterios](Anexo_A_Historias_y_criterios_V2_techmOS.md).

## 8. Restricciones y obligaciones transversales

| ID | Obligación | Fuente y verificación |
| --- | --- | --- |
| RNF-001, revisión V2 | Los textos de navegación, instrucciones, confirmaciones, validaciones y estados se presentan en español. Los nombres botánicos y tradicionales se conservan como datos. | V1 y acuerdo de idioma. Inspección de recorridos y Anexo A, HU-Q-07/CA-01. |
| RT-V2-01 | El demostrador público utiliza datos ficticios e identifica el carácter académico de los expedientes y la procedencia del contenido. Los datos reales se rigen por D-07.5. | PLAN §3 y §8, LEY. Inspección de datos, aviso y accesos de prueba. HU-Q-18 y P-V2-19. |
| RT-V2-02 | La aceptación de cada uno de los tres documentos tiene identidad propia y se rige por RV2-02. | OB-12 a OB-14. Consultar RF-087 a RF-089, RF-125 y HU-021 para el comportamiento exigido. |
| RT-V2-03 | El contenido medicinal tiene alcance educativo, permanece atribuido a la versión institucional y excluye diagnósticos, recetas y cálculo de dosis personalizadas. | MSP, OB-05, OB-10, OB-15, RNF-021. RF-023, RF-024, RF-103, RV2-06, RV2-14 y RC-I2-24. |
| RT-V2-04 | La versión se entrega como aplicación web. La arquitectura registra las decisiones sobre tecnología, persistencia, rutas e interfaces entre componentes de la solución que parte de V1. | PLAN §6.1 y CG-4/5. Anexo C y verificación de entrega P-V2-19. |

## 9. Verificación y trazabilidad

Las fichas de §3 permiten seguir cada RF hacia su historia, criterio y forma de verificación. A partir de un criterio se obtiene el resultado esperado. La prueba aporta datos, procedimiento, ambiente, resultado real y evidencia. Los casos concretos previstos para V2 tienen un identificador estable dentro de cada familia. Se conserva la regresión de P-001 a P-082 de V1, ajustando la expectativa cuando una regla o mensaje haya cambiado con trazabilidad. El informe de resultados distingue el estado de cada caso y su versión.

El [Anexo C](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) reúne las obligaciones del curso, sus requisitos y pruebas. El [diseño detallado](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Diseno_V2_detalle_techmOS.md) y la [Auditoría de la V2](Auditoria_V2_techmOS.md) relacionan los resultados disponibles con el commit y el ambiente de ejecución. Se conserva la distinción entre cobertura documental, caso preparado y resultado de ejecución.

En la versión [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc), el registro de siembra incluye el origen del material y la hora del ritual. La acreditación de la siembra requiere señalética y la de cosecha comprueba los antecedentes del cultivo. La [auditoría de misiones](Auditoria_V2_techmOS.md#seguimiento) identifica las pruebas y los límites de la comprobación de RF-049, RF-050 y RF-143.

## 10. Decisiones, glosario y cambios

### 10.1 Registro de decisiones

J1 y J2 corresponden a las jornadas del plan original. El estado «Definida en diseño» registra el comportamiento de la V2. La revisión académica, las condiciones del piloto y las evidencias de ejecución se registran con su propio estado.

| ID | Estado | Decisión | Trazabilidad y seguimiento |
| --- | --- | --- | --- |
| D-01 | Definida en el plan | Usar Huertos Medicinales Comunitarios. Se reabre si la profesora pide otro nombre. | Gestor. RF-116 y consulta pública. |
| D-02 | Definida en diseño para alcance | Clips de seguimiento, agenda y avisos internos forman parte de la V2. | RF-058, RF-083, RF-144 y diseño, Parte IV, Figura 20. El gestor registra la fecha oficial y la capacidad del equipo. |
| D-03 | Acuerdo interno sin acta adjunta | Confirmar responsables por paquete, asignar revisores distintos de los autores y estimar las tareas y el total de cada historia en horas-persona. Contrastar los totales con el plan y con la capacidad de D-02. | Gestor y equipo. Registrar los responsables, la estimación acordada y el resultado de la inspección cruzada. |
| D-04 | Definida en diseño | Una decisión vigente del MSP por hito y por versión sometida, con el resultado de cada respaldo evaluado. Observar o revocar agrega un acto al historial. La publicación del huerto exige validación vigente de su revisión. | RF-074, RF-094, RF-095, RF-112 a RF-114, RF-154 y RF-159. Diseño, Parte IV, M4 y M10. |
| D-05 | Definida en diseño | Preparación en luna oscura, siembra en creciente o llena y cosecha según la parte. Se usan las fechas e instantes locales del huerto y un mínimo de 15 días calendario de preparación a siembra. La anterioridad del baño se revisa en el checklist. | §4.2, diseño, Parte IV, Patrón 1. La variante cultural del intervalo del baño para un piloto se acuerda con las comunidades. |
| D-06 | Definida en diseño | Cuatro misiones y puntajes de §4.3 para el huerto y la persona. Campaña R1, con fronteras explícitas, tres niveles y talento vigente para Maestro. | §4.3 y diseño, Parte IV, M10. La cobertura de los respaldos se registra por caso. |
| D-07.1 | Definida en diseño | `REVISION_MSP` y `CATALOGO_MSP` son permisos territoriales distintos. La comunidad escoge al líder. El MSP registra su autorización y vigencia y revisa expedientes en su ámbito. | RF-033, RF-034, RF-093 a RF-095 y RF-106, RV2-01, RV2-03 y RV2-06. Diseño, Parte II, §6. |
| D-07.2 | Definida en diseño | El líder decide sobre la versión pendiente de su comunidad. El permiso `MODERACION` permite retirar publicaciones en su territorio o comunidad asignados, con motivo y regla. | RF-077 a RF-082, RF-115, RF-139, RF-152 y RV2-20. Diseño, Parte II, §6. |
| D-07.3 | Definida en diseño | `ALTA_COMUNIDAD` habilita el alta de la comunidad y su primer huerto en el territorio asignado. `LIDERAZGO` se circunscribe a la comunidad o al huerto. El líder revisa el vínculo de participantes. | RF-029, RF-090, RF-091, RF-105 y RV2-01 y RV2-02. Diseño, Parte II, §6. |
| D-07.4 | Definida en diseño | Tres textos independientes y versionados. Se registran términos, tratamiento de datos y reglas del foro. Al cambiar una versión, se comprueba la aceptación vigente en la función afectada y se conserva la constancia anterior. | RF-087 a RF-089, RF-125, HU-021 y RV2-02. Diseño, Parte II, §6. |
| D-07.5 | Definida para la evaluación académica | Consulta pública limitada a datos y evidencia autorizados. Datos personales, expedientes e historial según permisos. Se usan cuentas y datos ficticios en la evaluación. | RV2-07, RF-031, RC-I2-13 y diseño, Parte II, §6. La política de retención y el tratamiento de datos reales se validan antes de un piloto. |
| D-08 | Definida en diseño | Imagen Docker, acceso de evaluación por HTTPS, interfaz responsiva y clips MP4 con video H.264 de hasta 30 s y 5 MiB. | RF-058, Anexo B y diseño, Parte II, §8. Integración registra alojamiento y URL. QA registra dispositivos, navegador y resultados de medición. |
| D-09 | Definida en diseño | Validar el rango numérico al guardar y revisar la ubicación y jurisdicción mediante el expediente del MSP, incluidas las ubicaciones insulares. | RF-016, RF-092 y §5. Diseño, Parte III. La verificación territorial corresponde al expediente. |

### 10.2 Glosario

| Término | Significado en la ERS |
| --- | --- |
| Actividad o hecho | Labor realizada en una fecha y hora de un cultivo o espacio del huerto. |
| Aporte del foro | Tema o respuesta de un participante con versiones y estado de publicación propios. |
| Adscripción o pertenencia | Vínculo vigente de un integrante con una comunidad, confirmado por quien tiene la facultad. |
| Ámbito | Huerto, comunidad o territorio para el que una cuenta tiene una facultad concreta. |
| Campaña | Período identificado con una versión de reglas de misiones y ranking. |
| Checklist | Lista versionada de comprobaciones y declaraciones aplicables a la práctica registrada. |
| Condición lunar | Resultado de contrastar el instante del hecho con la regla lunar aplicable, o su estado pendiente o no aplicable. |
| Contribución a una misión | Participación de un integrante en la práctica de un hito, atribuida con evidencia y confirmación del líder. |
| Cultivo | Instancia de una especie vinculada, en una zona concreta de un huerto. |
| Evidencia vigente | Evidencia asociada a la revisión actual del hecho. Su visibilidad y revisión son atributos separados. |
| Existencias | Cantidad disponible de un recurso o lote en su unidad registrada, calculada a partir de movimientos confirmados. |
| Expediente | Conjunto de revisiones, evidencias y decisiones que un perfil facultado consulta para evaluar un huerto o hito. |
| Ficha institucional | Descripción de una especie con procedencia y versión administradas por el perfil autorizado. |
| Hito | Resultado de una misión para un huerto en una campaña, respaldado por actividades y revisiones identificadas. |
| Hito reportado | Hito que cumple condiciones revisadas por el líder y puede reflejarse en el tablero privado. |
| Hito verificado | Hito cuyo respaldo vigente recibió la decisión favorable del perfil MSP. Su publicación depende de la elegibilidad del huerto. |
| Huerto validado y huerto publicado | El primero tiene una revisión vigente aceptada por el MSP. El segundo, además, tiene la confirmación de visibilidad del líder y cumple RV2-03. |
| Insignia | Distinción por un resultado comprobado, como Documentación lunar, con regla de asignación propia. |
| Integrante y cuenta | El integrante es una persona vinculada a la comunidad. La cuenta identifica a quien ingresa al producto. Pueden vincularse según RV2-02. |
| Lote | Conjunto identificado de material empacado con origen, cantidad, fechas y etiqueta de referencia. |
| Misión | Actividad guiada con objetivo educativo, condiciones, evidencias y recompensa. |
| Nivel | Reconocimiento del progreso individual derivado de misiones acreditadas y el talento vigente cuando corresponda. |
| No aplica | Estado de una condición que no corresponde a la etapa o situación. |
| Pendiente | Estado de una condición aplicable que requiere datos o revisión antes de concluir. |
| Rango aceptable | Resultado mínimo, máximo o intervalo que permite aprobar un criterio bajo las condiciones descritas. |
| Respaldo | Conjunto completo e identificado de revisiones de actividades, fotos, controles y regla que, considerado por sí solo, permite evaluar la acreditación de un hito. |
| Revisión de un registro | Versión identificada de sus datos y evidencias. La revisión vigente es la que describe el estado actual. |
| Talento | Reconocimiento interno respaldado por competencia y evidencia evaluadas. |
| Tablero | Vista privada del huerto o del participante con estados, puntajes y pasos siguientes según su perfil. |
| Zona cultivable | Parte delimitada del huerto declarada apta para asociar cultivos en su configuración vigente. |

| Sigla o prefijo | Significado |
| --- | --- |
| CA | Criterio de aceptación. Se identifica dentro de su HU. |
| CG | Punto de la consigna del curso. |
| CI | Integración continua. |
| ERS | Especificación de requisitos de software. |
| HU, HU-Q | Historia de usuario e historia de calidad. |
| MSP | Ministerio de Salud Pública del Ecuador. |
| OB, RP | Obligación de la retroalimentación general y recomendación de la demostración. |
| P, P-V2 | Protocolo histórico de V1 y familia de pruebas V2. |
| p95 | Percentil 95, definido para cada muestra de medición. |
| RC-I2 | Requisito de calidad identificado en el plan de iteración 2. RC-I2-01 identifica su criterio de salida. |
| RF, RNF | Requisito funcional y requisito no funcional. |
| RT | Restricción transversal del producto. |
| RV2 | Regla de negocio de esta especificación de V2. |
| MiB, KiB | Mebibyte, 1 048 576 bytes, y kibibyte, 1 024 bytes. |

### 10.3 Cambios relevantes respecto de V1

| Referencia | Cambio de alcance o precisión |
| --- | --- |
| RF-015, RF-032 a RF-036 | La publicación requiere validación vigente. Se especifican el alta, ámbito y revocación de quien administra, con rol comunitario separado del MSP. |
| RF-038 | Se especializa en el rechazo de fotografía de actividad y se extiende a todas las etapas. Los casos de fecha futura y cultivo ajeno pasan a RF-097 y RF-098, con resultados diferenciados. |
| RF-043 | Se conserva para motivo ausente. El ámbito, la foto, la fecha y el conflicto de versión quedan en requisitos independientes. |
| RF-046, RF-074 | La revisión recalcula condiciones del hecho. El ranking público se rectifica por las reglas específicas de evidencia verificada. Los efectos en la acreditación del hito y de la persona se detallan en RF-145 y RF-149. |
| RF-053 a RF-055 | La cosecha, limpieza y empaquetado tienen registro propio. RF-102 explicita secado y RF-103 la etiqueta vinculada a la referencia del lote. |
| RF-056, RF-058 y RF-083 | Calendario de hechos conservado. Clips y avisos tienen condiciones de alcance separadas. |
| RF-084 | Calendario en RF-084 y fechas fuera de rango en RF-117. |
| RF-086 | Gestión privada descrita por la facultad de la persona y el ámbito del huerto. |
| RNF-012 | RC-I2-15 y el Anexo B definen el retardo progresivo y las fronteras que se verifican en V2. El historial conserva la política anterior de V1. |
| RF-087 en adelante | Nuevas obligaciones o divisiones trazables de obligaciones de V1. Los identificadores históricos conservan su significado o su relación de continuidad. |
