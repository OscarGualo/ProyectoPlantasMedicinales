# Plan de la iteración 2 · Producto completo

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
Plan 2.2 · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza  
La planificación conserva los rangos de esfuerzo de la edición 2.1. Esta revisión del plan 2.2 incorpora el seguimiento técnico de la [auditoría](Auditoria_V2_techmOS.md) sin convertir las previsiones de esfuerzo en horas ejecutadas.

[Alcance](#2-línea-base-retroalimentación-y-alcance) · [Calidad](#51-priorización-de-las-40-subcaracterísticas) · [Responsabilidades](#63-roles-y-responsabilidades) · [Pruebas](#7-garantía-de-calidad-y-pruebas) · [Entrega](#8-repositorio-documentación-y-entrega) · [Criterios de cierre](#10-definición-de-terminado)

## 0. Resumen

| Aspecto | Contenido |
| --- | --- |
| Objetivo | Entregar la V2 con las 15 funcionalidades y las 15 subcaracterísticas de calidad exigidas en la retroalimentación general, más las 7 recomendaciones de la demostración de V1. |
| Alcance | Mapa y huerto virtual 3D, comunidades y cuentas con tres aceptaciones, validación del MSP, catálogo, enseñanza de saberes con fuentes, ciclo agrícola completo con lista de chequeo, bodega, misiones con puntos y ranking, y foro moderado. |
| Cumplimiento | En la matriz de la sección 2.2, cada obligación tiene paquete, historia o requisito de calidad y familia de casos. |
| Calidad | ISO/IEC 25010:2023 completa (9 características, 40 subcaracterísticas). 23 requisitos de calidad se especifican como criterios de aceptación o historias de calidad independientes. RC-I2-01 es un criterio de salida (sección 5.2). |
| Esfuerzo y capacidad | 413–563 h-persona, con referencia central de 490. Con 6 personas a 20 h semanales, 4 semanas aportan 480. Se requieren las horas efectivas del equipo para estimar el esfuerzo restante de pruebas, operación y entrega. |
| Regla clave del juego | Los puntos suman en el tablero al confirmarlos el líder y cuentan en el ranking público solo cuando el MSP verifica la versión vigente de la evidencia (3.2). |
| Fechas | 20 jornadas relativas planificadas. La fecha oficial de entrega procede del aula virtual y determina el inicio de la ventana de medición de 48 h. |
| Riesgos principales | Capacidad insuficiente, reglas lunares sin validar, autovalidación del líder en el ranking, hosting inestable durante la evaluación y desalineación entre documentos y código. |

**Seguimiento técnico del 17 de diciembre.** La [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) del commit [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) completó la verificación de Java, la compilación de la interfaz, las pruebas en Chromium y la construcción de la imagen Docker. Las pruebas de siembra y cosecha se detallan en el [seguimiento de las misiones](Auditoria_V2_techmOS.md#seguimiento). La [matriz de regresión](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#22-regresión-de-v1) distingue los casos automatizados de las mediciones que requieren otro entorno.

## 1. Objetivo de la iteración

Entregar una aplicación educativa web en español que permita a las comunidades **aprender una práctica ancestral, aplicarla en su huerto, documentarla y recibir reconocimiento por su avance**.

**Funciones por perfil**

- **El visitante** descubre huertos validados, entiende su distribución en 3D, aprende saberes y usos medicinales con sus fuentes y consulta el ranking.
- **El participante** se registra, se vincula a una comunidad, sigue misiones, consulta su nivel y participa en el foro.
- **El líder** gestiona su huerto, registra las actividades con evidencia, completa la lista de chequeo de saberes y mantiene la bodega.
- **El representante del MSP** valida la información del huerto y los hitos que cuentan en el ranking público, y gestiona el catálogo institucional dentro de sus permisos.
- **El moderador** retira contribuciones del foro con motivo registrado.

El recorrido de aceptación está completo cuando una comunidad pasa del registro a la participación, completa una misión con evidencias revisadas, ve el cambio explicado en el ranking y comprueba el efecto de una corrección. La demostración usa escenarios ficticios identificados como tales para cubrir el ciclo completo con sus intervalos.

## 2. Línea base, retroalimentación y alcance

### 2.1 Línea base

Se parte de `develop` en el commit [`8108ab28e3901e4f6394a157f24a17481d718e60`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/8108ab28e3901e4f6394a157f24a17481d718e60). La primera entrega incluía las siguientes capacidades.

- Mapa y fichas públicas.
- Recorrido 3D esquemático.
- Sesión y autorización del líder por huerto.
- Plantas vinculadas con un catálogo inicial de cuatro fichas.
- Cultivos por zona y calendario lunar.
- Siembras con fotografía y correcciones con historial.
- El reto e insignia «Documentación lunar».

La [ejecución de CI del 13/11/2026](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/43440381941) sobre ese commit registra **94 pruebas Java**, **21 recorridos de navegador** y una cobertura de instrucciones de **93,61 %** (JaCoCo). Es la evidencia citable de la línea base. Una reproducción local del 8/12/2026 obtuvo los mismos conteos. Si se cita, debe acompañarse de su propio reporte. El informe de V1 registra además 82 protocolos. Son inventarios distintos y ambos se usan para la regresión. [Casos ejecutados de V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/8108ab28e3901e4f6394a157f24a17481d718e60/docs/v1/Casos_de_prueba_ejecutados_I1_v1.md).

El paquete I2-00 partió de cuatro necesidades de configuración. Las ramas `main` y `develop` habían divergido en la revisión inicial, con 17 commits exclusivos de `main`. También se identificaron enlaces rotos, referencias a una integración ya realizada y la necesidad de etiquetar la primera entrega. La [etiqueta v1.0](https://github.com/OscarGualo/ProyectoPlantasMedicinales/releases/tag/v1.0) identifica la V1 y la referencia técnica de la segunda iteración es [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc).

### 2.2 Retroalimentación recibida y matriz de cumplimiento

El alcance reúne tres fuentes.

- **Consigna «Producto completo versión 2» (CG)** · los siete puntos de la tarea.
- **Retroalimentación general de la versión 1 (OB)** · 15 funcionalidades y 15 subcaracterísticas de calidad declaradas indispensables.
- **Recomendaciones de la profesora en la demostración de V1 (RP)** · siete mejoras específicas para el equipo.

Los paquetes `I2-xx` se describen en la sección 6.1. Las familias de casos `P-V2-xx`, en la sección 7. Al actualizar la ERS V2 (I2-10, J2), la matriz se completa con los identificadores concretos de RF, HU y criterios de aceptación de cada fila.

**Funcionalidades indispensables (retroalimentación general)**

| ID | Obligación | Paquete | Cómo se cumple | Casos |
| --- | --- | --- | --- | --- |
| OB-01 | Nombre del software | I2-08 | El nombre se muestra en la cabecera, el título de la pestaña y la página de inicio de todas las vistas. D-01 mantiene «Huertos Medicinales Comunitarios» como nombre del producto. | P-V2-03 |
| OB-02 | Mapa del Ecuador con los huertos | I2-03 | Mapa con huertos validados y publicados, lista alternativa si el mapa no carga. | P-V2-03 |
| OB-03 | Huerto virtual con tipo de huerto, tipo de cerca y plantas sembradas | I2-03 | Configurador por plantillas con diseño (en tierra, vertical, colgante, en recipientes), cerca del dominio, caminos, bodega y cultivos por zona. | P-V2-04 |
| OB-04 | Visualización de rankings | I2-06 | Ranking de huertos y de comunidades con período, puntos, posición y regla de elegibilidad visibles. | P-V2-10 |
| OB-05 | Enseñanza de saberes ancestrales y usos medicinales | I2-02, I2-06 | La sección pública **Aprender** incluye una lección por práctica con pasos, condición lunar, señalética y fuente · usos medicinales tomados del catálogo autorizado. Las misiones enlazan a esas lecciones y agregan una pregunta de aplicación. | P-V2-20, P-V2-05 |
| OB-06 | Registro de actividades con evidencias, según calendario lunar y conocimientos ancestrales | I2-04 | El registro abarca preparación, siembra, cuidados, baño, cosecha, limpieza, secado y empaquetado. Todas llevan foto y lista de chequeo de saberes. La fase lunar se evalúa en las labores que tienen una regla aprobada (preparación, siembra y cosecha). En las demás figura como «no aplica». | P-V2-06, P-V2-07, P-V2-08 |
| OB-07 | Gamificación con misiones, retos o puntos | I2-06 | Cuatro misiones con puntos, actividad educativa, niveles, insignias y talentos. | P-V2-10 |
| OB-08 | Validación de la veracidad de la información por el MSP | I2-02 | Revisión de la versión del huerto y de los hitos que cuentan en el ranking público (regla 3.2). | P-V2-02 |
| OB-09 | Foro con moderación | I2-07 | Temas y respuestas, aprobación previa, retiro motivado e historial de ediciones. | P-V2-11 |
| OB-10 | Gestión del catálogo general de plantas | I2-02 | Alta, actualización y desactivación de fichas por el perfil MSP habilitado, con código, versión y fuente. | P-V2-05 |
| OB-11 | Bodega con herramientas, implementos, semillas y abonos | I2-05 | Espacios, recursos por categoría, entradas y salidas, y lotes de plantas empacadas. | P-V2-09 |
| OB-12 | Aceptación de términos y condiciones al registrarse | I2-01 | Casilla independiente, sin marcar, con el texto disponible antes de aceptar. | P-V2-01 |
| OB-13 | Aceptación del uso de datos personales al registrarse | I2-01 | Igual que OB-12, con su propio texto y versión. | P-V2-01 |
| OB-14 | Aceptación de las reglas del foro al registrarse | I2-01, I2-07 | Igual que OB-12. Las reglas también se consultan desde el foro. | P-V2-01, P-V2-11 |
| OB-15 | Visualización de fuentes de información | I2-02, I2-03 | Fuente visible en fichas, lecciones, etiquetas y mapa base, más una página **Fuentes** con todas las referencias usadas. | P-V2-03, P-V2-05, P-V2-20 |

Las **15 subcaracterísticas de calidad indispensables** están marcadas con **E** en la tabla 5.1 y tienen requisito y caso en la tabla 5.3.

**Recomendaciones de la demostración de V1**

| ID | Recomendación | Paquete | Cómo se cumple | Casos |
| --- | --- | --- | --- | --- |
| RP-01 | Incorporar gamificación (retos, puntajes) | I2-06 | Misiones, puntos, niveles e insignias (sección 4). | P-V2-10 |
| RP-02 | Incorporar rankings de huertos | I2-06 | Ranking público con regla de empate y explicación de cada cambio. | P-V2-10 |
| RP-03 | Lista de chequeo del uso de saberes ancestrales | I2-04 | Lista versionada por tipo de actividad, revisada por el líder (regla 3.2). | P-V2-07 |
| RP-04 | Mejorar la UX con imágenes e iconografía | I2-08 | Iconos y etiquetas por etapa y estado, imágenes con procedencia y tablero con acción siguiente. | P-V2-12, P-V2-17 |
| RP-05 | Incorporar un foro | I2-07 | Igual que OB-09. | P-V2-11 |
| RP-06 | Incorporar validaciones del MSP | I2-02 | Igual que OB-08. | P-V2-02 |
| RP-07 | Actualizar la documentación a la par del desarrollo | I2-10 | Ningún cambio se integra sin actualizar su historia, criterio, arquitectura o caso (definición de terminado, sección 10). | P-V2-16 |

**Consigna de la tarea**

| ID | Punto de la consigna | Dónde se atiende |
| --- | --- | --- |
| CG-1 | Planificar la iteración, priorizar ISO 25010 y especificar los requisitos de calidad como HU, casos de uso o criterios | Este plan · secciones 5.1 a 5.3 · ERS V2. |
| CG-2 | Nuevas versiones de la documentación | `docs/v2/` (sección 8) · paquete I2-10. |
| CG-3 | Garantía de calidad por roles en HU, arquitectura, herramientas, refactorización, más casos y reejecución completa | Roles (6.3), herramientas (6.5), pruebas y refactorización (sección 7). |
| CG-4 | Repositorio con carpeta de código V2, carpeta de documentos V2 y README para desarrolladores | I2-00 e I2-10 · sección 8. |
| CG-5 | Producto desplegado y revisable desde cualquier navegador y dispositivo | I2-11. RC-I2-11 y RC-I2-21. |
| CG-6 | Video de 5 a 10 minutos | I2-11 · sección 8.3. |
| CG-7 | Informe `Proyecto-Version2-techmOS.pdf` con declaración de IA, aprendizajes, enlaces y referencias | I2-11 · sección 8, incluida la guía para el equipo evaluador. |

### 2.3 Alcance funcional por capacidad

| Capacidad y paquete | Entrega mínima completa en V2 | Evidencia de aceptación |
| --- | --- | --- |
| **C1/C2 · Mapa, ficha y huerto virtual** `I2-03`, `I2-08` | Consulta pública del mapa y la ficha. El líder configura la distribución del huerto a partir de su croquis con un formulario de partes y posiciones. El 3D distingue diseño, cerca, caminos, bodega y cultivos por zona. | Un evaluador contrasta dos configuraciones con sus croquis, repite la consulta en un celular y usa la vista textual si la escena falla. `P-V2-03`, `P-V2-04`. |
| **C3/C4 · Comunidades, cuentas y permisos** `I2-01` | Alta y gestión de comunidades, huertos y miembros. Registro de cuenta normal con las tres aceptaciones. Vínculo confirmado con una comunidad. Habilitación y revocación del líder autorizado por el MSP. | El visitante consulta sin cuenta. Una aceptación omitida bloquea el alta. Un líder revocado pierde sus facultades en la siguiente operación. `P-V2-01`, `P-V2-02`. |
| **C3/C4 · Validación MSP, catálogo y enseñanza** `I2-02` | Bandeja de revisión de huertos y de hitos, decisiones motivadas con historial, catálogo general con fuentes y sección Aprender con lecciones por práctica. | Un líder atiende una observación y reenvía. El MSP valida y habilita la publicación. Una ficha se actualiza con fuente y versión. Una lección muestra su fuente. `P-V2-02`, `P-V2-05`, `P-V2-20`. |
| **C5 · Ciclo agrícola completo** `I2-04` | Las ocho etapas con evidencia, lista de chequeo, vínculos entre actividades, correcciones con historial, calendario de hechos y galería de avance. Incluye agenda, avisos internos y clips según D-02. | Se sigue un cultivo desde la preparación hasta su lote, con la procedencia de cada resultado lunar. `P-V2-06` a `P-V2-08`. |
| **C6 · Bodega** `I2-05` | Espacios, recursos por categoría, existencias por entradas y salidas, y lotes con origen, condiciones y caducidad registrada. | Una salida mayor que la existencia se rechaza y deja la existencia intacta. `P-V2-09`. |
| **C7 · Juego, aprendizaje y ranking** `I2-06`, `I2-08` | Misiones guiadas con actividad educativa, puntos, insignias, niveles, talentos y ranking de huertos y comunidades. | Se ve qué hacer, por qué se ganó un punto, cómo varía el ranking y qué ocurre al corregir una evidencia. `P-V2-10`. |
| **C8 · Foro moderado** `I2-07` | Temas y respuestas, reglas consultables, aprobación previa por el líder de la comunidad autora, retiro por moderador e historial de ediciones. | Una contribución pendiente solo aparece al aprobarse. Se prueba una respuesta de otra comunidad y un retiro motivado. `P-V2-11`. |

**Profundidad acordada**

- Configurador 3D por plantillas.
- Una sola campaña de juego configurable.
- Contenido educativo solo de fuentes aprobadas.
- Foro con un nivel de respuestas y solo texto con vínculos autorizados.
- Bodega con un conjunto simple de movimientos.

Quedan fuera de la V2 la biblioteca multimedia extensa, editor 3D libre, mensajería privada y notificaciones externas.

Cada obligación nueva se registra en la ERS V2 con su fuente y su paquete. Las HU de V1 se actualizan cuando cambia su criterio. Por ejemplo, la publicación de un huerto ahora exige la validación del MSP.

| Paquete | Requisitos de continuidad y extensiones |
| --- | --- |
| I2-01 · Identidad y comunidad | RF-013 a RF-014, RF-018 a RF-020, RF-029 a RF-035 y RF-086. Añadir registro público, tres aceptaciones y vínculo con comunidad. |
| I2-02 · MSP, catálogo y enseñanza | RF-015, RF-021 a RF-024 y RF-033 a RF-036. Añadir revisión de versión del huerto, validación de hitos, administración del catálogo y sección Aprender. |
| I2-03 · Mapa y 3D | RF-001 a RF-012, RF-016 a RF-017 y RF-025 a RF-027. Precisar tipo de huerto, cerca y cultivos. |
| I2-04 · Ciclo y saberes | RF-028, RF-037 a RF-058 y RF-083 a RF-085. Precisar lista de chequeo, evolución fotográfica y agenda. |
| I2-05 · Bodega | RF-059 a RF-065 y vínculo con RF-055. |
| I2-06 · Juego y ranking | RF-066 a RF-075. Precisar actividad educativa, reglas de puntaje y vistas por huerto y comunidad. |
| I2-07 · Foro | RF-076 a RF-082 y vínculo con la aceptación de reglas de I2-01. |
| I2-08 a I2-11 · Calidad y entrega | Requisitos RC-I2, pruebas, documentos y entregables (secciones 5 a 8). |

**Identificadores**

- **ERS** · especificación de requisitos de software.
- **RF y RNF** · requisitos funcionales y no funcionales.
- **HU y CA** · historia de usuario y criterio de aceptación.
- **HU-Q** · historia de calidad independiente.
- **RC-I2** · requisito de calidad de la segunda iteración.
- **P-V2** · familia de casos de prueba.
- **OB, RP y CG** · obligación de la retroalimentación general, recomendación de la demostración y punto de la consigna.

## 3. Reglas del producto

### 3.1 Roles del producto y autoridad

| Perfil | Facultades en la V2 | Límite que se verifica |
| --- | --- | --- |
| Visitante | Consultar mapa, ficha, escena, ranking, lecciones, fuentes y los temas publicados del foro. | Solo ve información validada y publicada. |
| Participante | Registrar su cuenta, solicitar vínculo con una comunidad, seguir misiones, ver su progreso y proponer temas o respuestas. | El líder confirma el vínculo. El registro solo concede el perfil normal. |
| Líder de huerto | Escogido por la comunidad y **autorizado por el MSP**. Gestiona huertos y miembros, selecciona fichas, sube fotos, registra hechos, atribuye participantes, completa la lista de chequeo y aprueba los aportes de su comunidad al foro. | Actúa solo en los huertos de su asignación vigente. No edita campos educativos ni medicinales del catálogo. |
| Representante del MSP | Registra la autorización del líder con referencia y vigencia, revisa la información del huerto y los hitos del ranking, y consulta su ámbito. El permiso de catálogo se concede por separado. | Cada decisión afecta solo la versión y el ámbito asignados. |
| Moderador del foro | Retira contribuciones publicadas registrando regla, motivo y decisión. | Modera solo en su ámbito. Esta facultad es independiente de las del MSP y del juego. |

El registro exige aceptar por separado términos y condiciones, tratamiento de datos personales y reglas de participación en el foro. Los textos están disponibles antes de aceptar, las casillas empiezan sin marcar y cada aceptación guarda documento, versión, instante y cuenta. Si un texto cambia y requiere nueva aceptación, la interfaz la solicita antes de permitir la función correspondiente.

La gestión de miembros contempla nombre, fecha de nacimiento, género, nivel y talentos. La demostración usa datos ficticios. Antes de recopilar datos reales en un piloto, se acuerdan finalidad, accesos y tratamiento conforme a la LOPDP, en especial para menores. En las vistas públicas solo aparecen nombres de presentación autorizados.

### 3.2 Tres verificaciones con consecuencias distintas

1. **El sistema comprueba datos.** Calcula lo que puede derivarse de fechas, zona horaria, fase lunar, tipo de labor y secuencia. Cada resultado indica si es un control automático, una declaración del líder o un aspecto sin datos.
2. **El líder confirma la práctica con la lista de chequeo de saberes.** La lista está versionada por tipo de actividad. El líder ve las fotos con fecha, etapa, cultivo o zona, y puede comparar la evidencia anterior y posterior del mismo cultivo. Cada ítem admite «cumple», «no cumple», «pendiente» o «no aplica», con motivo cuando corresponda. Se registra quién revisó qué versión y cuándo.
3. **El MSP valida la veracidad.** La revisión distingue dos ámbitos.
   - **La información del huerto**, mediante una solicitud con datos, croquis y evidencias de respaldo. Los estados posibles son borrador, en revisión, observado, validado o revocado. El líder recibe el motivo de una observación, la subsana y reenvía. Solo un huerto con validación vigente y coordenadas válidas puede publicarse y aparecer en el ranking. Un cambio en datos verificados, como la ubicación o la configuración, deja el huerto privado hasta la siguiente validación. Una decisión sobre una versión anterior se rechaza y una revocación retira la publicación.
   - **Los hitos que suman puntos en el ranking público.** El líder no puede ser la única garantía de los puntos de su propio huerto. Para la entrega académica, la **decisión vigente del MSP corresponde a cada hito y revisión sometida** (D-04). La decisión afecta al puntaje de la siguiente manera.
     - Un hito confirmado por el líder suma de inmediato en el tablero privado como **reportado**.
     - Cuenta en el ranking público cuando el MSP **verifica la versión vigente** de su evidencia.
     - Si una corrección invalida ese respaldo, los puntos públicos se retiran hasta que el MSP verifique la nueva versión, salvo que otra evidencia vigente ya verificada siga sustentando el hito.
     - Si en el futuro se adopta verificación por muestreo, antes hay que definir qué puntos se muestran como verificados y cuáles como reportados.

La migración conserva registros, fotos, relaciones y versiones de V1. Los huertos de V1 necesitan una validación nueva para publicarse en V2. Los huertos de demostración tienen decisiones simuladas identificadas como tales.

### 3.3 Calendario, evidencias y almacenamiento

El calendario lunar orienta la planificación. El calendario de actividades muestra los hechos realizados y distingue la agenda de labores futuras. La evaluación usa el instante del hecho en la zona horaria del huerto, la versión de la regla y los datos de la etapa.

Todas las etapas exigen foto y lista de chequeo, pero la **fase lunar solo se evalúa donde existe una regla aprobada** para preparación (luna oscura), siembra (creciente o llena) y cosecha (según la parte recolectada). En cuidados, baño, limpieza, secado y empaquetado el resultado lunar es «no aplica», salvo que se apruebe una regla nueva.

La evaluación de V2 conserva la convención de intervalos lunares de V1. La espera se calcula desde la fecha local de la preparación y cumple a partir de 15 días calendario locales. El baño se vincula al mismo cultivo y se revisa su anterioridad a la cosecha en la lista de chequeo. La duración cultural de referencia se conserva en las fuentes y se valida con las comunidades antes de un piloto con datos reales. Ver D-05 de la ERS.

| Etapa | Datos, control y evidencia |
| --- | --- |
| Preparación | Zona, fecha, disposición del terreno, retiro y tratamiento de maleza, remoción y abono. Condiciones observadas y fase aplicable. Espera de al menos 15 días calendario locales contrastada al vincular la siembra. |
| Siembra y señalética | Fecha y hora, ritual declarado, forma de propagación, técnica y foto. Fase creciente o llena según la regla. Señalética con nombre, cualidad y texto equivalente al color. |
| Cuidados y baño | Deshierbe, replante, aporque y riego con su medio y fuente. Baño vinculado al ciclo de la planta y a la cosecha. Evidencia de evolución del cultivo. |
| Cosecha | Parte recolectada, condiciones, declaración de gratitud y evidencia en la revisión de la cosecha. Creciente o llena para hojas, flores y frutos · menguante para semillas y raíces. |
| Limpieza y secado | Relación con la cosecha, lugar, procedimiento y fechas. Duración observada frente al intervalo de 10 a 15 días. |
| Empaquetado y almacenamiento | Lote, origen, peso, unidad, fecha de empaquetado, caducidad si existe y espacio asignado. La etiqueta usa la ficha aprobada con su versión y fuente. Los datos faltantes se señalan como tales. |

Cada actividad requiere una foto JPEG o PNG de hasta 5 MiB. La fecha del hecho y la de carga se guardan por separado. Un hecho bien formado con resultado lunar desfavorable se conserva en la bitácora. Si falta un dato indispensable o la evidencia exigida, el registro no se confirma. Si faltan datos para evaluar una regla, la evaluación queda pendiente. Una corrección conserva el historial y devuelve a revisión los ítems afectados. El progreso se recalcula con la versión vigente.

La bodega registra ubicación, seguridad, ambiente seco, luz natural y espacio para plantas empacadas. El espacio de secado registra sombra, techo y ventilación. La pantalla responde **qué se guarda, dónde, cuánto y de qué lote proviene**. El 3D solo referencia la ubicación de la bodega. [Lineamientos del MSP, bodega, secado y almacenaje](https://www.salud.gob.ec/wp-content/uploads/2022/09/MSP-Lineamientos-implementaci%D0%B2n-huertos-medicinales-PNA-2017-2.pdf).

En el catálogo, la persona habilitada del MSP incorpora o actualiza fichas con código, versión y fuente por dato crítico. El líder busca fichas activas y las selecciona para su huerto. La ficha muestra nombre común, nombre científico, otros nombres, familia, altitud, distribución, ciclo, cualidad, usos y fotografía, según los datos aprobados. Usos, contraindicaciones y dosificación solo se presentan en los términos de la fuente institucional. El foro muestra experiencias atribuidas y enlaza a las fichas para la información medicinal de referencia.

## 4. Gamificación y experiencia de usuario

El participante entra al tablero, escoge una misión y abre la lección de la práctica con su fuente. Responde una pregunta de aplicación. Si se equivoca, recibe una explicación y vuelve a intentar. Luego conoce qué evidencias preparar y pide al líder que confirme su participación. El líder registra el hecho, vincula la contribución y completa la lista de chequeo. La aplicación refleja el avance, explica la recompensa o el criterio pendiente y propone el siguiente paso.

El flujo de juego sigue las transiciones de la [ERS §4.3](07_ERS_V2_techmOS.md#43-misiones-de-la-campaña) y los [escenarios de recálculo](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#transiciones-de-puntaje). La confirmación del líder aporta el puntaje reportado. La verificación del MSP aporta el puntaje público. Una decisión desfavorable puede retirar el puntaje público mientras la confirmación comunitaria sigue vigente.

| Misión | Hito verificable | Puntos |
| --- | --- | ---: |
| Preparar el espacio | Preparación documentada con condiciones revisadas y foto. | 10 |
| Sembrar con saberes | Siembra y señalética documentadas, con condición lunar y secuencia evaluadas. | 20 |
| Cuidar y mostrar avance | Un cuidado y su evolución frente al registro anterior del mismo cultivo, revisados por el líder. | 20 |
| Cosechar y conservar | Cosecha, cuidados previos, limpieza, secado y lote identificado en bodega. | 30 |

**Reglas de puntaje de la campaña R1** (D-06)

- La campaña R1 indica su período y permite hasta **80 puntos por huerto** y **40 por participante**. La ERS §4.3 registra sus fechas, fronteras y valores por misión.
- Cada combinación de huerto, misión y campaña se acredita una sola vez, con las versiones vigentes de las evidencias.
- El hecho que completa el hito debe caer dentro de la campaña. Los antecedentes vinculados pueden ser anteriores.
- Los reintentos y las fotos adicionales no suman puntos.
- Una corrección puede revertir o restituir una acreditación. Toda rectificación queda en el historial.
- La regla de la campaña no cambia durante la campaña.

**Ranking**

- Muestra período, puntos verificados, posición y criterio de elegibilidad.
- Los empates comparten posición y el siguiente puesto salta (1, 1, 3). El orden visual dentro del empate es estable.
- Para el ranking por comunidad se usa su mejor huerto elegible, de modo que comunidades de cualquier tamaño compiten con el mismo máximo.
- Antes de retirar una recompensa por una evidencia corregida, se comprueba si otra evidencia vigente sigue sustentando el hito.

**Niveles del participante**

- **Aprendiz** al empezar.
- **Oficial** tras dos tipos de misión acreditados.
- **Maestro** tras las cuatro misiones y un talento reconocido.

El líder registra el talento con competencia, evidencia, fecha y evaluador, y el sistema lo reevalúa si cambia su respaldo. Los puntos personales se acreditan una vez por misión y campaña. El puntaje del huerto no depende de cuántos participantes contribuyeron. La insignia de V1 se conserva con su regla histórica.

**Interfaz.** El trabajo se concentra en el tablero de misiones, el registro y la revisión de evidencia, el ranking, la sección Aprender y la ficha pública. Cada etapa y estado tiene icono y etiqueta de texto, avance visible y una acción siguiente clara. Las imágenes indican su procedencia. Las acciones funcionan con teclado, en el celular y sin depender del color.

## 5. Calidad del producto · ISO/IEC 25010:2023

### 5.1 Priorización de las 40 subcaracterísticas

El modelo de 2023 contiene 9 características y 40 subcaracterísticas. El equipo priorizó 34 de ellas. Las fichas del [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) reúnen las medidas y los umbrales.

- **E (15)** · Exigida en la retroalimentación general. Todas tienen requisito y caso.
- **P (19)** · Priorizada por los objetivos o riesgos de la V2.
- **A (3)** · Comprobación acotada sobre una capacidad existente.
- **F (3)** · Sin compromiso específico en la V2, con su justificación.

[ISO/IEC 25010:2023](https://www.iso.org/standard/78176.html).

| Característica | Subcaracterística | Prioridad | Aplicación y requisito |
| --- | --- | :---: | --- |
| Adecuación funcional | Completitud funcional | P | Cubrir las capacidades y perfiles comprometidos. RC-I2-01. |
| Adecuación funcional | Correctitud funcional | P | Fase lunar, permisos, puntos, orden y existencias correctos. RC-I2-02. |
| Adecuación funcional | Pertinencia funcional | P | Llegar desde el huerto o la misión a la acción conservando el contexto. RC-I2-03. |
| Eficiencia en el desempeño | Comportamiento temporal | P | Tiempo hasta la consulta y hasta el 3D interactivo. RC-I2-04. |
| Eficiencia en el desempeño | Utilización de recursos | P | Carga diferida de la escena y la multimedia. RC-I2-05. |
| Eficiencia en el desempeño | Capacidad | P | Sesiones simultáneas y volumen de datos de prueba. RC-I2-22. |
| Compatibilidad | Coexistencia | A | Aplicación y base de prueba con puertos y configuración propios. RC-I2-23. |
| Compatibilidad | Interoperabilidad | A | Coordenadas y teselas del mapa base, con atribución y prueba de indisponibilidad. P-V2-03. |
| Capacidad de interacción | Reconocibilidad de la adecuación | P | La persona identifica el propósito del mapa, las misiones y la gestión al entrar. RC-I2-03. |
| Capacidad de interacción | Capacidad de aprendizaje | P | Lecciones, ayuda contextual y ejemplo de la práctica en las misiones. RC-I2-06. |
| Capacidad de interacción | Facilidad de operación | E | Acciones táctiles, teclado y controles 3D operables. RC-I2-07. |
| Capacidad de interacción | Protección contra errores de usuario | E | Validación explicada, valores conservados y reintento seguro. RC-I2-08. |
| Capacidad de interacción | Involucramiento del usuario | E | Tablero con reto, progreso, recompensa y siguiente paso. RC-I2-06. |
| Capacidad de interacción | Inclusividad | E | Texto, foco, ampliación, contraste y alternativa al color y a la escena. RC-I2-09. |
| Capacidad de interacción | Asistencia al usuario | P | Orientación para corregir errores y retomar una tarea. RC-I2-08. |
| Capacidad de interacción | Autodescriptividad | P | Estados, acciones y procedencia legibles sin instrucciones externas. RC-I2-06, RC-I2-08. |
| Fiabilidad | Ausencia de fallos | E | Recorridos repetidos sin fallos ni estados inconsistentes. RC-I2-10. |
| Fiabilidad | Disponibilidad | E | Monitoreo continuo del producto desplegado. RC-I2-11. |
| Fiabilidad | Tolerancia a fallos | P | Consulta textual si fallan el mapa o el 3D · envío recuperable. RC-I2-08, RC-I2-10. |
| Fiabilidad | Capacidad de recuperación | P | Restaurar una copia con evidencias e historial en otro entorno. RC-I2-12. |
| Seguridad | Confidencialidad | E | HTTPS y separación de datos personales, evidencias e historial según permisos. RC-I2-13. |
| Seguridad | Integridad | E | Guardados coherentes, cambios versionados y reintentos sin duplicación. RC-I2-14. |
| Seguridad | No repudio | F | No se exige prueba criptográfica de autoría ante terceros. La trazabilidad de quién hizo cada operación se cubre en Responsabilidad (RC-I2-16). |
| Seguridad | Responsabilidad y rendición de cuentas | P | Registrar quién hizo o autorizó una operación, sobre qué versión y con qué resultado. RC-I2-16. |
| Seguridad | Autenticidad | E | Identidad y asignación vigente comprobadas en cada operación. RC-I2-15. |
| Seguridad | Resistencia | P | Control de intentos de acceso y protección de las operaciones que modifican datos. RC-I2-15. |
| Mantenibilidad | Modularidad | E | Límites explícitos entre módulos y dependencias revisadas. RC-I2-17. |
| Mantenibilidad | Reusabilidad | A | Reusar la validación lunar, los adjuntos y los mensajes. RC-I2-17. |
| Mantenibilidad | Facilidad de analizar | E | Localizar la regla y el registro relacionados con un fallo. RC-I2-18. |
| Mantenibilidad | Facilidad de modificar | E | Cambiar misiones o reglas versionadas con impacto localizado. RC-I2-19. |
| Mantenibilidad | Capacidad para ser probado | E | Datos y reloj reproducibles, casos automatizables y estados observables. RC-I2-20. |
| Flexibilidad | Adaptabilidad | E | Operación en escritorio, laptop, tableta y celular. RC-I2-21. |
| Flexibilidad | Escalabilidad | E | Medir el aumento de capacidad al ampliar los recursos. RC-I2-22. |
| Flexibilidad | Instalabilidad | P | Construir y arrancar desde un clon limpio con el README. RC-I2-23. |
| Flexibilidad | Reemplazabilidad | F | La V2 evoluciona el mismo producto con migraciones · no reemplaza otro sistema. |
| Protección | Restricción operativa | P | Limitar fichas y etiquetas al contenido educativo autorizado. RC-I2-24. |
| Protección | Identificación de riesgos | P | Detectar faltantes de fuente, autorización o revisión antes de publicar. RC-I2-24. |
| Protección | Protección ante fallos | P | Mantener como pendiente lo no confirmado y conservar lo ya aprobado. RC-I2-24. |
| Protección | Advertencia de peligro | P | Mostrar las advertencias institucionales y el alcance educativo. RC-I2-24. |
| Protección | Integración segura | F | El producto no se integra con equipos ni sistemas que puedan causar daño físico. Las reglas de protección actúan sobre el contenido publicado. |

### 5.2 Forma de especificación de los requisitos de calidad

La consigna permite especificar la calidad en historias independientes, casos de uso o criterios de aceptación de historias funcionales. El equipo emplea historias de calidad (HU-Q) para condiciones transversales y criterios de aceptación (CA) para acciones concretas. Algunas propiedades requieren las dos formas. RC-I2-01 establece la condición de salida.

| Requisito y ficha de calidad | Forma | Historias vinculadas |
| --- | --- | --- |
| [RC-I2-01 · Alcance completo](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-01) | Criterio de salida | [Matriz de obligaciones](#22-retroalimentación-recibida-y-matriz-de-cumplimiento) y [definición de terminado](#10-definición-de-terminado). |
| [RC-I2-02 · Asegurar resultados funcionales correctos](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02) | CA funcional | [HU-015](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015), [HU-029](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029), [HU-030](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030), [HU-036](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036), [HU-048](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048), [HU-051](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051), [HU-052](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052), [HU-053](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053), [HU-054](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054), [HU-061](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061), [HU-066](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066), [HU-068](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-068), [HU-088](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-088) |
| [RC-I2-03 · Mantener el contexto de consulta y gestión](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03) | CA funcional | [HU-011](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011), [HU-012](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012), [HU-013](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013), [HU-028](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028), [HU-034](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034) |
| [RC-I2-04 · Acotar el tiempo de consulta y 3D](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-04) | HU-Q | [HU-Q-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-01), [HU-Q-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-02) |
| [RC-I2-05 · Limitar los recursos de las vistas iniciales](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-05) | CA funcional y HU-Q | [HU-010](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010), [HU-Q-21](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-21) |
| [RC-I2-06 · Explicar el avance y la acción de aprendizaje](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06) | CA funcional | [HU-034](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034), [HU-035](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035), [HU-037](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037), [HU-064](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-064), [HU-067](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-067), [HU-087](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-087) |
| [RC-I2-07 · Permitir operar los recorridos](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07) | CA funcional y HU-Q | [HU-012](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012), [HU-Q-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-06), [HU-Q-20](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20) |
| [RC-I2-08 · Proteger frente a errores y respuesta incierta](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08) | CA funcional y HU-Q | [HU-014](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014), [HU-016](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016), [HU-021](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021), [HU-052](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052), [HU-061](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061), [HU-Q-07](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-07) |
| [RC-I2-09 · Hacer inclusivas las vistas críticas](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09) | CA funcional y HU-Q | [HU-010](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010), [HU-012](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012), [HU-042](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-042), [HU-Q-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-06), [HU-Q-19](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19) |
| [RC-I2-10 · Completar los recorridos sin fallos inesperados](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-10) | HU-Q | [HU-Q-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-03) |
| [RC-I2-11 · Comprobar la disponibilidad de la evaluación](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-11) | HU-Q | [HU-Q-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-04) |
| [RC-I2-12 · Recuperar aplicación y registros](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-12) | HU-Q | [HU-Q-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-05) |
| [RC-I2-13 · Restringir el acceso y proteger el transporte](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13) | CA funcional y HU-Q | [HU-011](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011), [HU-018](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018), [HU-055](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055), [HU-Q-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08) |
| [RC-I2-14 · Conservar operaciones íntegras](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14) | CA funcional y HU-Q | [HU-014](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014), [HU-016](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016), [HU-035](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035), [HU-061](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061), [HU-Q-09](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-09) |
| [RC-I2-15 · Comprobar identidad, permiso y vigencia](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15) | CA funcional y HU-Q | [HU-001](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001), [HU-002](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002), [HU-022](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022), [HU-041](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041), [HU-089](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-089), [HU-Q-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08) |
| [RC-I2-16 · Mantener autoría de operaciones relevantes](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16) | CA funcional y HU-Q | [HU-026](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026), [HU-051](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051), [HU-052](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052), [HU-075](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075), [HU-Q-09](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-09) |
| [RC-I2-17 · Mantener límites de módulos](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-17) | HU-Q | [HU-Q-10](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-10) |
| [RC-I2-18 · Facilitar el análisis de incidencias](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-18) | HU-Q | [HU-Q-11](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-11) |
| [RC-I2-19 · Facilitar cambio de recompensas](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-19) | HU-Q | [HU-Q-12](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-12) |
| [RC-I2-20 · Hacer repetible la verificación](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-20) | HU-Q | [HU-Q-13](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-13) |
| [RC-I2-21 · Adaptar los recorridos al dispositivo](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-21) | HU-Q | [HU-Q-14](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-14), [HU-Q-19](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19), [HU-Q-20](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20) |
| [RC-I2-22 · Comprobar capacidad y escalabilidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-22) | HU-Q | [HU-Q-15](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-15) |
| [RC-I2-23 · Instalar y reproducir el entorno](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-23) | CA funcional y HU-Q | [HU-040](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-040), [HU-Q-16](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-16) |
| [RC-I2-24 · Mantener la procedencia del contenido](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24) | CA funcional y HU-Q | [HU-006](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006), [HU-011](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011), [HU-028](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028), [HU-063](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063), [HU-073](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073), [HU-084](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-084), [HU-Q-17](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-17) |

**Ejemplo 1 · Disponibilidad durante la evaluación**

La [HU-Q-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-04) especifica el acceso al producto durante la evaluación. De las 576 consultas programadas, al menos 571 deben entregar el contenido esperado en un máximo de cinco segundos. Una consulta sin respuesta o sin registro cuenta como insatisfactoria. El monitoreo continúa durante la evaluación.

**Ejemplo 2 · Protección contra errores e integridad**

En la [HU-014](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014), el líder documenta una siembra. Si adjunta un archivo inválido, el sistema muestra MSG-07, conserva los demás datos válidos y evita crear un registro. Si reenvía una operación ya confirmada, recupera el resultado sin duplicar la siembra. Los criterios [CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-03) y [CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-02) corresponden a estos dos escenarios.

**Ejemplo 3 · Diagnóstico de incidencias**

La [HU-Q-11](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-11) requiere que una persona ajena a la implementación identifique el módulo y la causa de tres incidencias de referencia. Se registra el tiempo de cada diagnóstico. La meta es de 10 minutos y el límite de aceptación es de 15 minutos por incidencia.

### 5.3 Requisitos de calidad y criterios de aceptación

Cada requisito define condición, medida y resultado exigible. Las medidas y umbrales del Anexo B se evalúan con datos y condiciones registradas en D-08. Los umbrales de V1 se conservan al repetir sus protocolos. La ERS V2 relaciona cada requisito con su RNF, su fuente y su caso. La estructura sigue el marco de [ISO/IEC 25030:2019](https://www.iso.org/standard/72116.html).

**Condiciones comunes de medición**

- **Q1-I1** · conserva los datos de V1 (5 huertos, 50 cultivos, 100 actividades, 5 sesiones) con red controlada de 5 Mbps y 100 ms.
- **Q2** · el perfil de V2 incluye 100 huertos, 1 000 cultivos, 5 000 actividades, 500 contribuciones de foro y 1 000 movimientos de bodega. Incluye dos diseños, dos tipos de cerca, siembras de V1, fotos de referencia y ambas zonas horarias. Las mediciones de interfaz usan la misma red controlada de **5 Mbps y 100 ms**.
- **Vista interactiva** · una vista se considera interactiva cuando su contenido principal está visible y su primera acción responde. Por ejemplo, la primera fila del ranking aparece y su enlace abre el huerto. El tiempo se mide en el navegador con marcas de rendimiento registradas por Playwright, no con herramientas de carga.

Cada medición debe incluir los siguientes datos.

- Tamaño de la escena y de los archivos.
- Versiones, memoria, CPU, navegador y dispositivo.
- Muestra, percentiles, valores máximos y fallos.

| ID y vínculo | Criterio para aceptar la V2 | Verificación |
| --- | --- | --- |
| **RC-I2-01 · Alcance completo** | Se completa el 100 % de los recorridos de la matriz 2.2 con el perfil previsto. Cada obligación tiene criterio y caso ejecutado. | Revisar la matriz y ejecutar P-V2-01 a P-V2-11 y P-V2-20. |
| **RC-I2-02 · Resultados correctos** | El 100 % de los escenarios de referencia devuelve la fase, regla, visibilidad, existencia y puntaje esperados, incluidas fronteras, empates y correcciones. | Datos con resultados esperados revisados antes de ejecutar. P-V2-02, P-V2-06 a P-V2-10. |
| **RC-I2-03 · Acción en contexto** | Desde el mapa se abren la ficha, la escena y el cultivo del mismo huerto. Desde el tablero se ve el propósito y los requisitos de la misión y se accede a su acción conservando la selección. | Recorrido de visitante y participante con dos huertos. P-V2-03, P-V2-10. |
| **RC-I2-04 · Tiempo de respuesta** · RNF-007/008 | En Q2, percentil 95 de hasta **3 s** hasta interactuar con el contenido textual, y de hasta **8 s** para abrir en frío la escena de referencia en el celular físico designado. | Medir en el navegador 25 cargas por vista (ficha, catálogo, bitácora y ranking) tras 10 de preparación, y 30 aperturas de la escena con caché vacía. Repetir P-066/P-067 en su perfil original. P-V2-13. |
| **RC-I2-05 · Carga de recursos** | El mapa y el ranking no cargan la escena 3D ni los videos hasta abrir su vista. Meta de 200 KiB de JS y CSS transferidos por ruta con caché vacía · límite de 250 KiB. | Medir el paquete de producción separando JS y CSS de imágenes, teselas y fuentes. P-V2-13. |
| **RC-I2-06 · Experiencia de juego** | Toda misión muestra propósito, criterio, estado, avance, recompensa y siguiente acción. Una respuesta incorrecta recibe explicación y permite reintentar. Cada resultado permite consultar su evidencia y el motivo de los puntos. | Revisar las cuatro misiones con respuesta errónea, revisión pendiente y recompensa. P-V2-10, P-V2-17. |
| **RC-I2-07 · Operación** · RNF-003/005 | Los recorridos se completan con controles táctiles o ratón y con teclado en formularios y vista textual. Rotar, acercar y seleccionar en 3D funcionan en los dispositivos con WebGL. | Consulta, registro, misión y revisión en la matriz de navegadores. P-V2-12, P-V2-17. |
| **RC-I2-08 · Errores y recuperación** · RNF-001/002/018 | Cada rechazo explica en español el problema y la acción siguiente, señala el campo y conserva los datos válidos no sensibles. Un envío con resultado incierto se consulta o reintenta sin un segundo efecto. | Errores de formulario, archivo, estado obsoleto, permiso, publicación, reintento y caída del mapa o 3D. P-V2-12. |
| **RC-I2-09 · Inclusividad** · RNF-003/004/005 | En las vistas críticas se conservan lectura, foco visible y acciones al 200 % de ampliación y en anchos de 360 a 1280 px. Los estados no dependen solo del color. Contraste de texto de al menos **4,5:1**. Las imágenes informativas tienen texto alternativo y la escena tiene consulta textual equivalente. | Recorrido con teclado, ampliación, revisión de contraste y texto alternativo con herramienta automática y revisión manual. P-V2-12, P-V2-17. [WCAG 2.2](https://www.w3.org/TR/WCAG22/). |
| **RC-I2-10 · Fiabilidad del recorrido** | Los recorridos críticos completan **10 de 10** repeticiones sin excepciones inesperadas ni estados parciales. Con el mapa o el 3D caídos, los datos publicados siguen disponibles en lista o vista textual. | Publicación, registro con foto, puntos, bodega y moderación con datos reiniciables. P-V2-12, P-V2-14. |
| **RC-I2-11 · Disponibilidad** | **Exigible** · meta de **100 %** y umbral de **99 %** de comprobaciones satisfactorias en las 48 horas previas a la entrega, con al menos 571 de 576 consultas cada 5 minutos, respondidas en hasta 5 s. **Informado** · el monitoreo continúa durante la ventana de evaluación y su resultado se reporta tal como se observó, sin presentarlo como criterio cumplido. | Monitor externo con horario, URL, estado y tiempo. Las consultas sin resultado cuentan como fallidas. Acceso de todos los perfiles comprobado antes y durante la evaluación. P-V2-14, P-V2-19. |
| **RC-I2-12 · Recuperación de datos** · RNF-016/017 | Existe una copia con antigüedad máxima de **24 h**. La restauración de aplicación y datos en un entorno independiente tarda **hasta 4 h**, con las referencias entre fotos, versiones, revisiones, lotes y puntajes íntegras. | Restaurar una copia y ejecutar una consulta y una operación de gestión. P-V2-14. |
| **RC-I2-13 · Confidencialidad** · RNF-009/010/013 | En HTTPS con certificado válido, cada caso de la matriz de permisos entrega solo los datos previstos. Contraseñas y secretos no aparecen en respuestas, registros ni archivos de entrega. | Revisar el enlace publicado y la cookie · comparar consultas autorizadas y restringidas con datos ficticios. P-V2-15. |
| **RC-I2-14 · Integridad** · RNF-015/018 | En el 100 % de los escenarios de rechazo, interrupción, reenvío idéntico y concurrencia se conserva el estado esperado, sin duplicar evidencias, puntos ni movimientos. | Pruebas de integración con base de datos, correcciones y concurrencia. P-V2-06, P-V2-09, P-V2-10, P-V2-15, P-V2-18. |
| **RC-I2-15 · Autenticidad y control de acceso** · RNF-010/011/012 | El servidor verifica sesión, rol, asignación y token de protección en cada operación aplicable. La revocación surte efecto en la siguiente operación. Sesión cerrada tras 30 min de inactividad. Tras cinco intentos fallidos en 15 min se aplica un **retardo progresivo por cuenta y dirección IP**, con una espera de 2 s antes del sexto intento, y luego el doble en cada fallo hasta un tope de 60 s. El contador vuelve a cero con un ingreso correcto o tras 15 min sin fallos. Así un error de un evaluador no deja inutilizable una cuenta. El mensaje de acceso inválido no revela si la cuenta existe. | Matriz, cierre, revocación, secuencia de retardos, tope y vuelta a cero con reloj controlado y cuentas ficticias. Repetir P-063 en el dominio HTTPS. P-V2-15. |
| **RC-I2-16 · Rendición de cuentas** · RNF-014 | Cada operación crítica (catálogo, habilitación, validación de huerto y de hito, evidencia, puntaje y moderación) deja registro consultable del actor, objeto, versión, instante, decisión y motivo. | Comparar historial y resultado en alta, corrección, observación, aprobación, retiro y revocación. P-V2-15. |
| **RC-I2-17 · Modularidad** | Los módulos respetan las dependencias del diseño, sin ciclos nuevos ni cálculo lunar duplicado. Puntos y ranking consumen el resultado vigente del ciclo y de la validación MSP por contratos documentados. | Inspección del código frente al diagrama, con herramienta de reglas de arquitectura. P-V2-16. |
| **RC-I2-18 · Facilidad de analizar** | Una persona que no implementó la función localiza el módulo y la causa en tres incidencias predefinidas, con una meta de **10 min** y límite de **15 min** cada una. | Error de regla lunar, rectificación de puntaje y validación MSP rechazada. Registrar guía, trazas y tiempo. P-V2-16. |
| **RC-I2-19 · Facilidad de modificar** | Cambiar la recompensa de una misión para una campaña futura solo modifica su configuración o su módulo. La campaña anterior conserva su regla y los demás recorridos sus resultados. | Preparar la variante, revisar el cambio y ejecutar la regresión del juego. P-V2-16. |
| **RC-I2-20 · Capacidad para ser probado** | Los casos críticos de roles, fases, evidencia, bodega, puntaje y moderación tienen preparación repetible. Dos ejecuciones idénticas con reloj y datos controlados dan los mismos veredictos. | Dos corridas sobre el mismo commit y comparación de resultados. P-V2-16. |
| **RC-I2-21 · Adaptabilidad** · RNF-019 | Los recorridos asignados a cada clase de dispositivo se completan en el producto desplegado. Se registra versión y motor de cada navegador. | Chrome o Edge y Firefox en escritorio y laptop · Chrome en Android físico. WebKit emulado en Playwright cubre el motor de Safari y los tamaños de tableta y celular. Safari en iPhone o iPad físico es una comprobación separada que se ejecuta si el equipo dispone de los dispositivos (D-08). Si no, se declara como no ejecutada. P-V2-17. |
| **RC-I2-22 · Capacidad y escalabilidad** | **Capacidad** · la configuración de evaluación sostiene **20 sesiones simultáneas** con hasta 3 s en p95 y hasta 1 % de errores inesperados. **Escalabilidad** · se mide el límite de sesiones que cumple esos valores en dos configuraciones con recursos distintos. El límite de la mayor es al menos **25 %** superior al de la base. Si no se alcanza el límite de una configuración, se informa como capacidad probada hasta el último escalón, sin afirmar el porcentaje. | k6 con los mismos datos Q2 y la misma secuencia de cuatro consultas en ambas configuraciones, a una solicitud por sesión cada 5 s, en escalones de 10 min desde 5 sesiones hasta superar los límites. Registrar CPU, memoria, latencia y errores por escalón. P-V2-13. |
| **RC-I2-23 · Instalación y coexistencia** · RNF-020 | Una persona reconstruye el candidato desde un clon limpio con el README, verifica las migraciones y arranca la aplicación y sus pruebas sin interferir con otra instancia local. | Variables, nombres y puertos independientes. P-V2-16, P-V2-18. |
| **RC-I2-24 · Procedencia educativa** · RNF-021 | El 100 % del contenido medicinal publicado en fichas, lecciones y etiquetas coincide con una versión autorizada y muestra su fuente. Si falta información autorizada, se muestra ese estado. El foro aplica sus reglas ante indicaciones medicinales sin respaldo. | Ficha sin referencia en un campo, lección con fuente y contribución rechazada por su contenido. P-V2-02, P-V2-05, P-V2-11, P-V2-20. |

### 5.4 Validación de la experiencia en uso

Se conserva RNF-006 como prueba de uso, según el [modelo de calidad en uso ISO/IEC 25019:2023](https://www.iso.org/standard/78177.html).

- **Consulta y participación** · cinco personas que representen esos perfiles localizan un huerto, abren un cultivo y explican un reconocimiento. La meta es que al menos cuatro lo logren sin ayuda.
- **Gestión** · dos personas que representen a líderes registran una actividad con foto, completan la lista de chequeo y recuperan un envío interrumpido. La meta es que las dos lo logren.

Se documenta quién representa cada perfil, las ayudas, los errores, el resultado, el dispositivo y la red. El aprendizaje y la sostenibilidad en comunidades reales siguen siendo objetivos del piloto.

## 6. Plan de trabajo, roles y capacidad

### 6.1 Paquetes de trabajo

La base técnica sigue siendo el monolito modular de V1 con Spring Boot con Java 21, React y TypeScript, PostgreSQL 17, Flyway, Leaflet y Three.js. Los módulos nuevos (comunidad, validación MSP, actividades, bodega, juego y foro) se integran mediante contratos pequeños acordados en J1–J2 sobre permisos, identificadores, versiones y eventos de negocio. Mientras se integra la lógica, cada frente construye sus pantallas y pruebas con datos preparados. El motor lunar, las declaraciones, la validación y el motor de puntajes siguen siendo independientes.

| Paquete | Trabajo y resultado revisable | Dependencia | Esfuerzo (h-persona) |
| --- | --- | --- | ---: |
| `I2-00` Base y repositorio | Conservar V1 en `v1.0`. El candidato integrado reside en `develop` y separa `v2/backend/` y `v2/frontend/`. CI y Dockerfile construyen desde `v2/`. Para la entrega, identificar el commit en el repositorio, revisar el README y probar el entorno HTTPS con PostgreSQL persistente. | Inicio. | 22–30 |
| `I2-01` Identidad y comunidad | Participantes, comunidades, huertos, aceptaciones, roles y asignaciones. | Contrato de permisos de I2-00. | 30–40 |
| `I2-02` MSP, catálogo y enseñanza | Validación de huertos y de hitos, habilitación del líder, catálogo con fuentes, sección Aprender con lecciones y página de Fuentes. | I2-01 y material autorizado. | 40–52 |
| `I2-03` Huerto público y 3D | Mapa, ficha, tipo de huerto y cerca, configuración de zonas y vínculo con cultivos. | Croquis y publicación de I2-02. | 24–32 |
| `I2-04` Actividades y saberes | Las ocho etapas, lista de chequeo, calendario y evidencia · historial visual. Agenda, avisos y clips según la sección 6.4. | Reglas RF-047 a RF-058, catálogo y permisos. | 55–73 |
| `I2-05` Bodega | Espacios, movimientos y lote desde la cosecha hasta el almacenamiento. | Lote de I2-04 y permisos de I2-01. | 18–26 |
| `I2-06` Juego y ranking | Misiones, actividad educativa, puntos reportados y verificados, niveles, talentos, insignias y ranking. | Actividad vigente, lista de chequeo, lote y validación de I2-02. | 36–50 |
| `I2-07` Foro | Temas, respuestas, moderación, reglas y versionado de publicaciones. | I2-01 para pertenencia, aceptación y permisos. | 22–32 |
| `I2-08` Experiencia visual | Nombre del producto, tablero, acción siguiente, estados, iconos, imágenes y adaptación de recorridos. | Diseño inicial con datos preparados · integración con cada paquete. | 16–24 |
| `I2-09` Garantía de calidad | Regresión completa, pruebas de calidad, revisión cruzada y refactorización de puntos de riesgo, accesibilidad, datos y rendimiento. | Transversal · pruebas finales sobre el candidato integrado. | 56–76 |
| `I2-10` Documentación y repositorio | Especificaciones, evidencias, arquitectura, herramientas, trazabilidad y README reproducible, actualizados junto con cada cambio. | Transversal · validar contra la versión etiquetada. | 18–24 |
| `I2-11` Despliegue y entrega | Liberación, monitoreo durante la evaluación, cuentas de evaluación por perfil, restauración programada de datos de demostración, guía para evaluadores, video e informe. | Entorno temprano de I2-00 y pruebas de cierre de I2-09. | 22–30 |
| **Subtotal** | | | **359–489** |
| **Reserva** | 15 % para defectos e incertidumbre, redondeado hacia arriba. | | **54–74** |
| **Estimación total** | Esfuerzo previsto con reserva. | | **413–563** |

Frente a la versión anterior del plan, el total sube 16–21 h por tres trabajos adicionales.

- La sección Aprender y la página de Fuentes (I2-02, +6–8 h).
- La separación e integración de las versiones (I2-00, +4 h en el cálculo inicial).
- La preparación para el equipo evaluador y el monitoreo extendido (I2-11, +4–6 h).

Los paquetes funcionales incluyen su diseño, implementación y pruebas propias. I2-09 cubre la calidad transversal y la regresión formal. I2-10 e I2-11, la documentación y la entrega integrada.

### 6.2 Capacidad

La referencia central es de **490 h-persona**. Se consideran dos escenarios de capacidad.

- **Cuatro semanas, 6 personas a 20 h efectivas por semana** · 480 h-persona. Queda dentro del rango, 10 h por debajo de la referencia central. El esfuerzo residual se estima con los responsables en D-03.
- **Tres semanas a 18 h por semana** · 324 h-persona, 89 por debajo del extremo inferior. La cifra es un escenario de planificación inicial. Las tareas de cierre se reestiman según el estado del candidato y se acuerdan los cambios de compromiso con la profesora.

Las estimaciones por historia y el esfuerzo de cierre se registran con sus responsables en D-03.

La estimación de V1 (225 h-persona) sirve como antecedente. El avance de V2 se mide por trabajo terminado y verificado.

### 6.3 Roles y responsabilidades

La consigna exige trabajar **en estricto apego a los roles**. Cada persona tiene un rol principal, y la revisión de la funcionalidad crítica la hace siempre alguien distinto de su autor.

| Rol | Responsabilidad | Asignación registrada en la coordinación |
| --- | --- | --- |
| Gestión del proyecto | Alcance, capacidad, coordinación con la profesora e informe final. | D-03 registra el responsable de la entrega. |
| Análisis y requisitos | ERS, HU, criterios, reglas y trazabilidad. | Mauricio López coordina la adaptación a diseño. |
| Arquitectura y diseño | Arquitectura, contratos, datos y coherencia de diseño con el candidato. | Gabriel Vinueza coordina el diseño. |
| Desarrollo | Código de `v2/`, integración y correcciones funcionales. | Oscar Gualotuña y Dhalin Avila coordinan el trabajo de código indicado por el equipo. |
| Garantía de calidad | Inspección independiente, regresión, mediciones y evidencia por caso. | D-03 registra al responsable y al revisor de cada paquete. |
| Operación | Alojamiento, artefacto, HTTPS, recuperación, monitoreo y cuentas de evaluación. | D-03 registra al responsable de despliegue. |

La asignación de paquetes, los responsables restantes, la revisión cruzada y las horas por tarea e historia se registran en D-03. La revisión de cada paquete corresponde a una persona distinta de su autora.

En cada revisión se registran el trabajo pendiente, la capacidad restante, los criterios aprobados, los fallos abiertos y las dependencias. Cada cambio integrado lleva la revisión de otro integrante y la actualización de su criterio, arquitectura o prueba.

### 6.4 Gestión de cambios de alcance

El candidato ya incorpora clips, agenda y avisos internos conforme a D-02. El plan original evaluó su recorte por capacidad. Si se propone cambiar el compromiso después de esta revisión, el gestor registra el motivo, los RF afectados, la conformidad de la profesora y los casos que deben repetirse. El equipo puede ajustar el detalle visual preservando los estados, acciones, iconos y etiquetas de aceptación.

QA registra las diferencias entre la muestra o el entorno efectivamente usados y el umbral de cada caso. Las condiciones de rendimiento, carga, disponibilidad, inclusión y uso se evalúan con los valores del [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md).

### 6.5 Herramientas de calidad

El [listado técnico del candidato](Auditoria_V2_techmOS.md#5-herramientas-y-reproducción) identifica las versiones de construcción y verificación. La tabla recoge las herramientas previstas para las actividades restantes.

| Necesidad | Herramienta y alcance | Requisito |
| --- | --- | --- |
| Pruebas unitarias y de integración | JUnit Jupiter 6.0.3, Spring Boot Test, Testcontainers | RC-I2-02, RC-I2-14, RC-I2-20 |
| Recorridos de navegador | Playwright con Chromium en CI. Firefox y WebKit forman parte de la matriz prevista | RC-I2-07, RC-I2-10, RC-I2-21 |
| Accesibilidad | axe-core integrado en Playwright y Lighthouse | RC-I2-09 |
| Tiempo hasta vista interactiva y apertura del 3D | Playwright con marcas de rendimiento del navegador | RC-I2-04 |
| Carga y escalabilidad | k6 | RC-I2-22 |
| Tamaño de los recursos | Reporte de compilación de Vite y DevTools del navegador | RC-I2-05 |
| Monitoreo de disponibilidad | Servicio externo de monitoreo con comprobación cada 5 minutos | RC-I2-11 |
| Respaldo y restauración | `pg_dump` y `pg_restore` con procedimiento documentado | RC-I2-12 |
| Reglas de arquitectura | ArchUnit | RC-I2-17 |
| Análisis estático | SonarQube, con métricas archivadas por separado | RC-I2-17 a RC-I2-19 |
| Cobertura | JaCoCo | RC-I2-20 |
| Integración continua | GitHub Actions | RC-I2-20, RC-I2-23 |

### 6.6 Calendario

El plan original usa **20 jornadas** relativas con disponibilidad parcial del equipo. Para cerrar la entrega, el gestor registra la fecha del aula, la ventana de evaluación y las horas disponibles.

| Tramo | Fechas | Trabajo principal | Resultado para pasar al siguiente tramo |
| --- | --- | --- | --- |
| **J1–J2 · Acordar la base** | Inicio | Definir contratos de permisos, evidencias y puntuación. Separar el código V2 y adaptar compilación y CI. | La separación y el diseño constan en el candidato. |
| **J3–J7 · Recorrido vertical** | Desarrollo inicial | Integrar identidad, una actividad, validación y una misión. Preparar mapa, catálogo y foro en paralelo. | El repositorio conserva los módulos y sus pruebas. |
| **J8–J12 · Completar e integrar** | Integración | Incorporar ciclo, bodega, juego, ranking, foro y UX por perfil. | El candidato está integrado. La auditoría identifica los casos de conformidad pendientes. |
| **J13–J16 · Evaluar el candidato** | Antes de liberar | Ejecutar regresión trazada y casos nuevos. Comprobar dispositivos, rendimiento y restauración. | Suites de CI verificadas. QA completa la evidencia por caso y entorno. |
| **J17–J20 · Liberar y entregar** | Según fecha del aula | Identificar candidato, publicar HTTPS, medir 48 h, verificar perfiles, grabar video y preparar informe. | El gestor verifica los enlaces y registra la entrega. |

El camino crítico va de autorización y registro de actividad a lista de chequeo, validación, puntaje y publicación. El acceso al hosting, las fuentes aprobadas y las reglas culturales se resuelven primero porque condicionan la aceptación.

## 7. Garantía de calidad y pruebas

El plan exige repetir los **82 protocolos de V1** sobre la V2. La [matriz de regresión](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#22-regresión-de-v1) indica el respaldo disponible por protocolo. Cuando una regla cambia de forma aprobada, el protocolo conserva su identidad y se vincula a su versión vigente o a su caso sucesor. Por ejemplo, la publicación ahora exige validación del MSP. También se ejecutan las suites completas de Java y navegador, el build y la construcción Docker. Un caso fallido, bloqueado o sin ejecutar se registra con ese estado y su motivo.

Las familias siguientes se detallan en la plantilla de casos del aula.

| Familia | Recorridos y verificaciones |
| --- | --- |
| P-V2-01 · Registro y comunidad | Tres aceptaciones por separado, registro incompleto rechazado, sin autoasignación de privilegios, vínculo, baja y privacidad. |
| P-V2-02 · MSP y roles | Habilitar y revocar líder · observar, subsanar y validar huerto · validar y observar hitos · versión desactualizada, ámbito distinto y visibilidad. |
| P-V2-03 · Mapa, ficha, nombre y fuentes | Huertos validados, georreferencia, nombre del producto visible, lista alternativa, fuente visible y mapa disponible o caído. |
| P-V2-04 · Estructura 3D | Tipos de huerto y cerca, cultivos por zona, tacto y teclado en la alternativa, dos croquis contrastados, reasignación o rechazo de borrado de zona. |
| P-V2-05 · Catálogo institucional | Alta, actualización y desactivación con procedencia · usos autorizados y dato ausente · selección y foto del huerto · protección de lotes previos. |
| P-V2-06 · Ciclo y reglas | Etapas, espera, baño, parte cosechada, secado, señalética, dos zonas horarias, fechas frontera, datos pendientes y hechos no conformes. |
| P-V2-07 · Evidencias y lista de chequeo | Foto por actividad, evidencia inválida, comparación de avance, ítems de la lista con motivo y autor, versiones, corrección y acceso a fotos. |
| P-V2-08 · Calendario e historia | Fases y actividades del calendario lunar, hechos realizados, agenda, aviso interno, clips y galería de avance. |
| P-V2-09 · Bodega y lote | Categorías, condiciones, movimientos, salida mayor a la existencia, unidades, doble envío, lote, caducidad y etiqueta conforme a su fuente. |
| P-V2-10 · Juego y ranking | Misiones, reintento educativo, evidencia no elegible, reenvío, fecha fuera de campaña, puntos reportados y verificados, empate, cambio de posición, nivel, talento y rectificación. |
| P-V2-11 · Foro moderado | Reglas, propuesta, aprobación o rechazo con motivo, respuestas entre comunidades, edición con versión anterior y retiro registrado. |
| P-V2-12 · Interacción y mensajes | Catálogo completo de mensajes de error, estados vacíos, teclado y ampliación, recuperación del envío, mapa y WebGL no disponibles. |
| P-V2-13 · Rendimiento y escalabilidad | Perfiles anotados, carga textual y 3D, recursos, carga concurrente y comparación de configuraciones. |
| P-V2-14 · Fiabilidad y recuperación | Repetición de flujos, monitoreo del entorno HTTPS, copia y restauración independiente. |
| P-V2-15 · Seguridad y trazabilidad | Matriz por rol y huerto, sesiones, revocación, retardo progresivo, transporte, privacidad y decisiones trazables. |
| P-V2-16 · Mantenimiento e instalación | Límites de módulos, análisis de incidencias, cambio de regla aislado, repetición determinista y arranque reproducible. |
| P-V2-17 · Dispositivos y uso | Matriz física y emulada por separado, y prueba de uso con personas de referencia. |
| P-V2-18 · Migraciones | Instalación limpia y actualización desde copia V1, conservando identidades, cultivos, fotos, referencias e historiales. |
| P-V2-19 · Verificación de entrega | URL y video con los permisos del evaluador, recorridos públicos y protegidos, versión servida y persistencia tras reinicio. |
| P-V2-20 · Enseñanza de saberes | Lecciones por práctica con pasos, condición lunar y fuente · usos medicinales desde el catálogo · acceso del visitante sin cuenta · enlace desde las misiones. |

**Escenario integrado de juego.** Se parte de dos huertos validados. El primero tiene 10 por preparación y el segundo 20 por siembra. La secuencia registra cada estado intermedio.

| Paso | Tablero del huerto 1 | Ranking público del huerto 1 | Posición |
| --- | --- | --- | --- |
| 1. El líder confirma «Sembrar con saberes» | 30 (20 reportados) | 10 | Segundo |
| 2. Se reenvía el mismo registro | 30 | 10 | Segundo |
| 3. El MSP verifica la evidencia vigente | 30 | 30 | Primero |
| 4. El líder corrige la evidencia y confirma que sigue cumpliendo | 30 (20 reportados) | 10 | Segundo |
| 5. El MSP verifica la versión corregida | 30 | 30 | Primero |
| 6. Otra corrección deja el hito sin respaldo | 10 | 10 | Segundo |

En la variante con respaldo alternativo, si en el paso 4 o en el 6 otra evidencia vigente ya verificada sustenta el hito, el ranking conserva los 30. La evidencia del caso incluye motivo, versión revisada y clasificación antes y después de cada paso.

Cada ejecución registra requisito y criterio, código de caso, commit y ambiente, datos, pasos, resultado esperado y real, fecha, ejecutor, veredicto y evidencia. P-027 se complementa con croquis de referencia y dispositivo físico, P-063 se repite en HTTPS, P-066 y P-067 conservan su procedimiento y P-068 se completa con una restauración independiente.

**Refactorización.** En cada revisión de código se comprueban nombres, sangría, duplicación y manejo de excepciones. Los comentarios explican decisiones de dominio que el código no aclara. Cada refactorización registra su motivo y ejecuta la regresión de lo que toca.

**Severidad para el cierre**

- **Críticos** · pérdida de registros, publicación de datos privados y decisiones que habiliten a un actor indebido.
- **Altos** · defectos que impiden completar un recorrido obligatorio o dan resultados incorrectos de publicación, condición lunar, evidencias, bodega o puntaje.

## 8. Repositorio, documentación y entrega

### 8.1 Entregables

| Entregable | Resultado verificable |
| --- | --- |
| **Carpeta de código V2** | `v2/backend/` y `v2/frontend/` con código y pruebas. El Dockerfile y el flujo CI se mantienen en la raíz y construyen desde `v2/`. La V1 conserva la etiqueta `v1.0`. La entrega V2 identifica el commit del candidato y registra su referencia de liberación. |
| **Carpeta documental V2** | `docs/v2/` con índice, visión y alcance, este plan, ERS con glosario y reglas, HU y HU-Q con criterios, especificación de calidad, matriz de cumplimiento, arquitectura y diseño, herramientas con versiones, casos y resultados, manual de operación y guía para evaluadores. |
| **README para desarrolladores** | El documento de la raíz describe producto, estructura, versiones, configuración, instalación, migraciones, datos ficticios, ejecución, pruebas, diagnóstico y despliegue. La aceptación requiere reproducir el entorno desde un clon limpio y verificar los índices de V1 y V2. |
| **Aplicación desplegada** | URL HTTPS accesible desde fuera de la red del equipo, base persistente con respaldo, datos de demostración, cuentas por perfil y restauración ensayada. Sin ayudas exclusivas de prueba activas. |
| **Video de 5 a 10 minutos** | Demostración funcional de todos los perfiles en el producto desplegado · luego documentación y organización del ambiente de desarrollo. |
| **Informe** | `Proyecto-Version2-techmOS.pdf` en la plantilla oficial de Word con aprendizajes, declaración de uso de IA por herramienta y finalidad, enlaces a GitHub, producto y video, guía para evaluadores y referencias. El gestor comprueba los accesos y lo sube al aula. |

### 8.2 Preparación para el equipo evaluador

El informe se entrega al equipo que evaluará la calidad del producto, así que debe permitirle probar todo con autonomía.

- **Cuentas por perfil** · participante, líder, representante MSP con permiso de catálogo y moderador. Varias cuentas por perfil (por ejemplo, `lider.evaluador1` a `lider.evaluador3`).
- **Datos aislados por evaluador** · cada cuenta de líder gestiona su propio huerto de demostración, y cada cuenta de MSP y de moderador revisa un ámbito con datos propios. Así dos evaluadores no modifican el mismo huerto.
- **Restauración sin pérdidas** · se restaura el conjunto de datos de un evaluador cuando lo pide o entre sesiones, sin tocar los datos de otros evaluadores ni las evidencias de pruebas en curso.
- **Credenciales temporales** · son ficticias, válidas solo durante la ventana de evaluación y se entregan al equipo evaluador junto con la guía. Se desactivan al cerrar la evaluación.
- **Guía de recorridos** · qué probar con cada perfil, qué datos de demostración usar y qué limitaciones conocidas tiene la V2.
- **Monitoreo durante la evaluación** · el registro de disponibilidad (RC-I2-11) se mantiene durante toda la ventana publicada por el curso.

### 8.3 Video

El video dura entre 5 y 10 minutos. Para la duración máxima se propone la siguiente distribución.

- **De 0:00 a 6:00** · Visitante con mapa, 3D, sección Aprender y ranking · registro y misión del participante · lista de chequeo y evidencias del líder · bodega · validación del MSP y cambio en el ranking · moderación del foro.
- **De 6:00 a 10:00** · Recorrido por `v2/` y `docs/v2/`, requisitos, arquitectura, casos de calidad, resultados y README.

La exposición de requisitos de calidad ocupa dos minutos del segundo bloque e incluye el Anexo B, JaCoCo, Playwright y GitHub Actions. Se preparan cultivos y evidencias en distintas etapas para mostrar el ciclo completo dentro del tiempo del video.

## 9. Riesgos y decisiones de inicio

| Riesgo | Respuesta |
| --- | --- |
| Capacidad insuficiente | Estimar el trabajo restante, revisar el avance por entregable y aplicar el control de cambios de §6.4. Todo cambio a un compromiso se refleja en la ERS y se decide con la profesora. |
| Reglas lunares interpretadas de forma distinta | Revisar fuentes y variantes, acordar el criterio, versionarlo y preparar casos de frontera. Distinguir fase calculada de validación cultural. |
| Fuente medicinal o croquis incompletos | Acordar en J1–J2 un conjunto verificable de fichas, usos y croquis, con estado explícito de los faltantes. |
| Puntaje inflado o autovalidado | Puntos públicos solo con verificación del MSP · fotos con fecha, etapa y cultivo · límites por hito y bloqueo de duplicados. |
| Confusión entre autoridad del líder y validación del MSP | Aprobar la matriz de permisos y los estados de publicación antes de implementar. |
| Exposición de datos, archivos o contenido del foro | Separar datos públicos y privados, moderar antes de publicar, atribuir fuentes y usar identidades ficticias. |
| Hosting, mapa o 3D inestables durante la evaluación | Verificar el alojamiento en J1–J2, revisar sus límites de uso, medir con recursos declarados y mantener la consulta textual. |
| Ramas y documentos desalineados | Publicar la referencia exacta de entrega, actualizar las trazas cuando cambie una regla y resolver los criterios críticos antes de liberar. |

**Decisiones y evidencia de cierre**

La [ERS §10.1](07_ERS_V2_techmOS.md#101-registro-de-decisiones) es el registro vigente de D-01 a D-09. D-02, D-04 a D-06 y D-07.1 a D-09 precisan el comportamiento académico de V2. El equipo registra por separado el calendario, la asignación y las horas de D-03, las condiciones de un eventual piloto y la evidencia de evaluación.

## 10. Definición de terminado

Una historia está terminada cuando el perfil autorizado completa su recorrido, se cumplen sus criterios funcionales y de calidad, el cambio está revisado e integrado, sus pruebas tienen resultados y la documentación describe el comportamiento vigente.

El equipo considera terminada la V2 cuando se satisfacen las siguientes condiciones.

1. Cada obligación funcional (OB y RP de producto) se puede demostrar por perfil en la versión desplegada. La refactorización, la documentación y los demás entregables (CG) se verifican con sus propias evidencias.
2. Se ejecutaron los 82 protocolos de V1 con su trazabilidad vigente, todos los casos nuevos y las suites completas. Los criterios obligatorios tienen evidencia satisfactoria y no quedan defectos críticos ni altos abiertos.
3. Se cumplieron los requisitos de calidad acordados, con evidencias de permisos, fuentes, migraciones, restauración, HTTPS y dispositivos. Si el artefacto cambió después de medir, se repitieron los casos afectados y la ventana de disponibilidad.
4. El repositorio identifica la rama o referencia de entrega V2 y su código y documentación. Un integrante registra la reconstrucción del candidato siguiendo el README. El commit coincide con la URL, la evidencia y el informe.
5. El enlace, las cuentas de evaluación, la guía, el video y el PDF fueron comprobados por el equipo, y el gestor presentó la entrega en la fecha del aula.

## Fuentes del plan

- Escuela Politécnica Nacional. *Definición del proyecto Huertos Medicinales Comunitarios*, *Retroalimentación general versión 1* y consigna «Producto completo versión 2». ISWD652, período 2026B. Recomendaciones de la demostración de V1 comunicadas al equipo.
- techmOS. [Versión 1 integrada](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/8108ab28e3901e4f6394a157f24a17481d718e60) · Visión y alcance, ERS, historias, arquitectura, plan y resultados.
- Ministerio de Salud Pública del Ecuador. [Lineamientos para la implementación de huertos medicinales](https://www.salud.gob.ec/wp-content/uploads/2022/09/MSP-Lineamientos-implementaci%D0%B2n-huertos-medicinales-PNA-2017-2.pdf). 2017. Bodega y secado en pp. impresas 24–25, poscosecha en pp. 50–52 y fuentes de plantas y prácticas en los anexos.
- [ISO/IEC 25010:2023](https://www.iso.org/standard/78176.html) · [ISO/IEC 25030:2019](https://www.iso.org/standard/72116.html) · [ISO/IEC 25019:2023](https://www.iso.org/standard/78177.html) · [WCAG 2.2](https://www.w3.org/TR/WCAG22/).

## Seguimiento del 17 de diciembre de 2026

Se actualizan la referencia de integración, las herramientas comprobadas y la distribución sugerida del video. Las fechas relativas y los rangos del plan conservan su carácter de estimaciones.

## Cambios de la edición 2.2

- Se fija el candidato revisado en `develop`, con código V2 separado y CI asociada al commit.
- Se integran las decisiones de diseño de la ERS 2.3 y el alcance de agenda, avisos y clips.
- Se actualizan los responsables identificados, la evidencia por obtener y las condiciones de liberación.

## Cambios de la versión 2.1

- La línea base se cita con la ejecución de CI del 13/11/2026. I2-00 incluye revisar los 17 commits solo presentes en `main`, etiquetar la V1 y mover el código en un PR separado con CI verificada.
- Los puntos públicos quedan ligados a la versión verificada por el MSP, con el escenario integrado desglosado paso a paso.
- La fase lunar solo se evalúa en las labores con regla aprobada. Las demás figuran como «no aplica».
- Se corrigen los RF del orden de recorte (clips en RF-058, avisos en RF-083 · RF-056 se conserva) y los talentos se simplifican en vez de retirarse.
- Se precisan la red de Q2, la definición de vista interactiva, la medición en navegador frente a k6, el límite de ambas configuraciones para escalabilidad, WebKit emulado como comprobación separada de Safari físico, y qué parte de la disponibilidad es exigible.
- El retardo progresivo tiene duración, tope y vuelta a cero definidos. Los evaluadores tienen datos aislados y credenciales temporales.
- Se fijan revisores distintos del autor por paquete y se ajusta la definición de terminado.

## Cambios de la versión 2

- Se agregan el resumen (sección 0) y la matriz de cumplimiento con las 15 obligaciones, las 7 recomendaciones y los 7 puntos de la consigna (2.2).
- Se hace explícita la enseñanza de saberes (sección Aprender, P-V2-20) y la página de Fuentes. El nombre del software pasa a ser la decisión D-01.
- Se resuelve la forma de especificar los requisitos de calidad (CA o HU-Q) con tres ejemplos en la plantilla del aula (5.2).
- El MSP verifica los hitos que cuentan en el ranking público, para que el líder no sea la única garantía de sus propios puntos (3.2 y sección 4).
- RC-I2-15 cambia el bloqueo de 15 minutos por un retardo progresivo. RC-I2-11 extiende el monitoreo a la ventana de evaluación. RC-I2-21 declara la alternativa emulada para Safari.
- Se agregan roles con propuesta de asignación (6.3), orden de recorte (6.4), herramientas de calidad (6.5), fechas por fijar (6.6), preparación para el equipo evaluador (8.2) y decisiones de inicio (sección 9).
- I2-00 incorpora la propuesta de etiquetar V1, separar el código V2 y corregir enlaces. La estimación sube de 397–542 a 413–563 h-persona.
- Se corrige la justificación de No repudio y se aclara la facultad del visitante en el foro.
