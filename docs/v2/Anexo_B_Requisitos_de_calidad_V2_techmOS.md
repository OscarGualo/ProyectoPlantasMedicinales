# Anexo B · Requisitos de calidad

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
ERS 2.3 · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

[Selección y prioridad](#1-selección-y-prioridad) · [Requisitos de calidad y forma de aceptación](#2-requisitos-de-calidad-y-forma-de-aceptación) · [Perfiles y medidas](#3-perfiles-y-medidas) · [Política de acceso de referencia para RC-I2-15](#4-política-de-acceso-de-referencia-para-rc-i2-15) · [Calidad en uso y calidad de datos](#5-calidad-en-uso-y-calidad-de-datos) · [Continuidad con los requisitos de calidad de V1](#6-continuidad-con-los-requisitos-de-calidad-de-v1)

## 1. Selección y prioridad

El equipo revisó las nueve características y las cuarenta subcaracterísticas de ISO/IEC 25010:2023. Las 15 exigidas y las 19 seleccionadas por el equipo suman **34 prioridades**. La clasificación expresa el alcance acordado. El grado de verificación se documenta en cada ficha y en la [auditoría](Auditoria_V2_techmOS.md#4-calidad-y-evidencia).

| Código | Criterio de selección | Cantidad |
| --- | --- | ---: |
| E | Exigencia explícita de la retroalimentación de V1 | 15 |
| P | Prioridad por los objetivos o riesgos del producto | 19 |
| A | Comprobación acotada a una función existente | 3 |
| F | Fuera del compromiso específico de V2, con justificación | 3 |
| **Total** | **Subcaracterísticas revisadas** | **40** |

| Característica | Subcaracterística | Prioridad | Aplicación y referencia |
| --- | --- | --- | --- |
| Adecuación funcional | Completitud funcional | P | Cubrir las capacidades y perfiles comprometidos. [RC-I2-01](#rc-i2-01). |
| Adecuación funcional | Correctitud funcional | P | Fase lunar, permisos, puntos, orden y existencias correctos. [RC-I2-02](#rc-i2-02). |
| Adecuación funcional | Pertinencia funcional | P | Llegar desde el huerto o la misión a la acción conservando el contexto. [RC-I2-03](#rc-i2-03). |
| Eficiencia en el desempeño | Comportamiento temporal | P | Tiempo hasta la consulta y hasta el 3D interactivo. [RC-I2-04](#rc-i2-04). |
| Eficiencia en el desempeño | Utilización de recursos | P | Carga diferida de la escena y la multimedia. [RC-I2-05](#rc-i2-05). |
| Eficiencia en el desempeño | Capacidad | P | Sesiones simultáneas y volumen de datos de prueba. [RC-I2-22](#rc-i2-22). |
| Compatibilidad | Coexistencia | A | Aplicación y base de prueba con puertos y configuración propios. [RC-I2-23](#rc-i2-23). |
| Compatibilidad | Interoperabilidad | A | Coordenadas y teselas del mapa base, con atribución y prueba de indisponibilidad. P-V2-03. |
| Capacidad de interacción | Reconocibilidad de la adecuación | P | La persona identifica el propósito del mapa, las misiones y la gestión al entrar. [RC-I2-03](#rc-i2-03). |
| Capacidad de interacción | Capacidad de aprendizaje | P | Lecciones, ayuda contextual y ejemplo de la práctica en las misiones. [RC-I2-06](#rc-i2-06). |
| Capacidad de interacción | Facilidad de operación | E | Acciones táctiles, teclado y controles 3D operables. [RC-I2-07](#rc-i2-07). |
| Capacidad de interacción | Protección contra errores de usuario | E | Validación explicada, valores conservados y reintento seguro. [RC-I2-08](#rc-i2-08). |
| Capacidad de interacción | Involucramiento del usuario | E | Tablero con reto, progreso, recompensa y siguiente paso. [RC-I2-06](#rc-i2-06). |
| Capacidad de interacción | Inclusividad | E | Texto, foco, ampliación, contraste y alternativa al color y a la escena. [RC-I2-09](#rc-i2-09). |
| Capacidad de interacción | Asistencia al usuario | P | Orientación para corregir errores y retomar una tarea. [RC-I2-08](#rc-i2-08). |
| Capacidad de interacción | Autodescriptividad | P | Estados, acciones y procedencia legibles sin instrucciones externas. [RC-I2-06](#rc-i2-06), [RC-I2-08](#rc-i2-08). |
| Fiabilidad | Ausencia de fallos | E | Recorridos repetidos sin fallos ni estados inconsistentes. [RC-I2-10](#rc-i2-10). |
| Fiabilidad | Disponibilidad | E | Monitoreo continuo del producto desplegado. [RC-I2-11](#rc-i2-11). |
| Fiabilidad | Tolerancia a fallos | P | Consulta textual si fallan el mapa o el 3D. Envío recuperable. [RC-I2-08](#rc-i2-08), [RC-I2-10](#rc-i2-10). |
| Fiabilidad | Capacidad de recuperación | P | Restaurar una copia con evidencias e historial en otro entorno. [RC-I2-12](#rc-i2-12). |
| Seguridad | Confidencialidad | E | HTTPS y separación de datos personales, evidencias e historial según permisos. [RC-I2-13](#rc-i2-13). |
| Seguridad | Integridad | E | Guardados coherentes, cambios versionados y reintentos sin duplicación. [RC-I2-14](#rc-i2-14). |
| Seguridad | No repudio | F | No se exige prueba criptográfica de autoría ante terceros. La trazabilidad de quién hizo cada operación se cubre en Responsabilidad ([RC-I2-16](#rc-i2-16)). |
| Seguridad | Responsabilidad y rendición de cuentas | P | Registrar quién hizo o autorizó una operación, sobre qué versión y con qué resultado. [RC-I2-16](#rc-i2-16). |
| Seguridad | Autenticidad | E | Identidad y asignación vigente comprobadas en cada operación. [RC-I2-15](#rc-i2-15). |
| Seguridad | Resistencia | P | Control de intentos de acceso y protección de las operaciones que modifican datos. [RC-I2-15](#rc-i2-15). |
| Mantenibilidad | Modularidad | E | Límites explícitos entre módulos y dependencias revisadas. [RC-I2-17](#rc-i2-17). |
| Mantenibilidad | Reusabilidad | A | Reusar la validación lunar, los adjuntos y los mensajes. [RC-I2-17](#rc-i2-17). |
| Mantenibilidad | Facilidad de analizar | E | Localizar la regla y el registro relacionados con un fallo. [RC-I2-18](#rc-i2-18). |
| Mantenibilidad | Facilidad de modificar | E | Cambiar misiones o reglas versionadas con impacto localizado. [RC-I2-19](#rc-i2-19). |
| Mantenibilidad | Capacidad para ser probado | E | Datos y reloj reproducibles, casos automatizables y estados observables. [RC-I2-20](#rc-i2-20). |
| Flexibilidad | Adaptabilidad | E | Operación en escritorio, laptop, tableta y celular. [RC-I2-21](#rc-i2-21). |
| Flexibilidad | Escalabilidad | E | Medir el aumento de capacidad al ampliar los recursos. [RC-I2-22](#rc-i2-22). |
| Flexibilidad | Instalabilidad | P | Construir y arrancar desde un clon limpio con el README. [RC-I2-23](#rc-i2-23). |
| Flexibilidad | Reemplazabilidad | F | La V2 evoluciona el mismo producto con migraciones. La evaluación se centra en la instalación y continuidad. |
| Protección | Restricción operativa | P | Limitar fichas y etiquetas al contenido educativo autorizado. [RC-I2-24](#rc-i2-24). |
| Protección | Identificación de riesgos | P | Detectar faltantes de fuente, autorización o revisión antes de publicar. [RC-I2-24](#rc-i2-24). |
| Protección | Protección ante fallos | P | Mantener como pendiente lo no confirmado y conservar lo ya aprobado. [RC-I2-24](#rc-i2-24). |
| Protección | Advertencia de peligro | P | Mostrar las advertencias institucionales y el alcance educativo. [RC-I2-24](#rc-i2-24). |
| Protección | Integración segura | F | El producto no se integra con equipos ni sistemas que puedan causar daño físico. Las reglas de protección actúan sobre el contenido publicado. |

## 2. Requisitos de calidad y forma de aceptación

Cada ficha identifica la propiedad, el origen en el plan y el caso que la comprueba. La **meta** orienta el resultado buscado y el **umbral** permite decidir si el caso se cumple. Si ambos coinciden se conserva una condición única de aceptación. D-06, D-07 y D-08 fijan el comportamiento de referencia. La [Auditoría de la V2](Auditoria_V2_techmOS.md) identifica las comprobaciones localizadas y las que requieren el entorno de evaluación. QA registra quién, cuándo, en qué versión, con qué datos y qué resultado obtuvo. El resultado de una prueba de entorno se atribuye a las condiciones medidas.

<a name="rc-i2-01"></a>

### RC-I2-01 · Completitud del alcance

**Criterio de salida.** El 100 % de los recorridos funcionales aprobados tiene una historia, criterio y caso ejecutado con el resultado esperado. Las obligaciones de documentación y entrega se comprueban mediante las evidencias de la [matriz CG](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#13-consigna-y-evidencia-de-entrega).

**Resultado documentado.** Se registran 228 criterios y 293 pruebas automatizadas aprobadas. Una prueba puede verificar varios criterios y un criterio puede requerir varias pruebas. La aceptación del alcance completo exige revisar las equivalencias, la evidencia manual y los entregables de la [matriz de verificación](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#vinculos-ci).

<a name="rc-i2-02"></a>

### RC-I2-02 · Asegurar resultados funcionales correctos

En los escenarios de referencia, el sistema debe aplicar la regla vigente correspondiente a la fase, visibilidad, decisión, posición y existencias.

| Campo | Especificación |
| --- | --- |
| Propiedad | Adecuación funcional · correctitud funcional |
| Fuente y continuidad | PLAN §5.3, RC-I2-02. Propiedad explicitada para V2. |
| Contexto | Datos de frontera y casos normales de ciclo, publicación MSP, inventario y juego. |
| Medida | Escenarios con todos los resultados esperados divididos entre los ejecutados del conjunto de referencia. |
| Meta | 100 %. |
| Umbral de aceptación | 100 % de los escenarios definidos ejecutados y con resultado esperado. |
| Método y evidencia | Prueba de integración y comparación de las salidas esperadas por el equipo de pruebas. |
| Forma | CA funcional |
| Evidencia y alcance | La CI cubre reglas lunares, inventario, publicación y puntajes. La [auditoría de las dos misiones](Auditoria_V2_techmOS.md#seguimiento) detalla los resultados de los casos corregidos. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-015/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-01) | [P-V2-06-01501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01501) |
| [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02) | [P-V2-06-01502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-01502) |
| [HU-030/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-01) | [P-V2-06-03001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03001) |
| [HU-048/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048-ca-01) | [P-V2-02-04801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04801) |
| [HU-051/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-02) | [P-V2-02-05102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05102) |
| [HU-061/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-01) | [P-V2-09-06101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06101) |
| [HU-061/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-02) | [P-V2-09-06102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06102) |
| [HU-036/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036-ca-01) | [P-V2-10-03601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03601) |
| [HU-066/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-01) | [P-V2-10-06601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06601) |
| [HU-066/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-02) | [P-V2-10-06602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06602) |
| [HU-068/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-068-ca-01) | [P-V2-10-06801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06801) |
| [HU-029/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-04) | [P-V2-06-02904](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02904) |
| [HU-029/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-05) | [P-V2-06-02905](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02905) |
| [HU-029/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-06) | [P-V2-06-02906](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02906) |
| [HU-030/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-02) | [P-V2-06-03002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03002) |
| [HU-030/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-03) | [P-V2-06-03003](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03003) |
| [HU-053/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053-ca-01) | [P-V2-02-05301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05301) |
| [HU-054/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054-ca-01) | [P-V2-02-05401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05401) |
| [HU-088/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-088-ca-01) | [P-V2-10-08801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08801) |
| [HU-052/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-03) | [P-V2-10-05203](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-05203) |
| [HU-066/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-04) | [P-V2-10-06604](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06604) |

<a name="rc-i2-03"></a>

### RC-I2-03 · Mantener el contexto de consulta y gestión

Cuando una persona navegue del mapa a un huerto o de una misión a su lección, el sistema debe mantener la selección que originó la acción.

| Campo | Especificación |
| --- | --- |
| Propiedad | Adecuación funcional · pertinencia funcional y capacidad de interacción · reconocibilidad de la adecuación |
| Fuente y continuidad | PLAN §5.3, RC-I2-03. Propiedad explicitada para V2. |
| Contexto | Dos huertos publicados distintos, una misión y perfiles de visitante y participante. |
| Medida | Recorridos con identidad y contexto correctos respecto de los recorridos previstos. |
| Meta | Todos los recorridos previstos conservan contexto. |
| Umbral de aceptación | Ficha, escena, zona y lección accesibles desde la selección original sin cambiar de huerto o misión. |
| Método y evidencia | Demostración y prueba de rutas completas por QA. |
| Forma | CA funcional |
| Evidencia y alcance | Playwright comprueba la navegación de ficha a escena y la selección de zonas y cultivos. La aceptación abarca también el retorno al contexto original de la misión. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-011/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-01) | [P-V2-03-01101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01101) |
| [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01) | [P-V2-04-01201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01201) |
| [HU-013/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-01) | [P-V2-04-01301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01301) |
| [HU-028/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-03) | [P-V2-20-02803](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-02803) |
| [HU-034/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-01) | [P-V2-10-03401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03401) |

<a name="rc-i2-04"></a>

### RC-I2-04 · Acotar el tiempo de consulta y 3D

En Q2, el producto debe mostrar las consultas textuales y la escena 3D de referencia en los límites de interacción acordados.

| Campo | Especificación |
| --- | --- |
| Propiedad | Eficiencia en el desempeño · comportamiento temporal |
| Fuente y continuidad | PLAN §5.3, RC-I2-04. RNF-007, RNF-008 |
| Contexto | Q2, 25 cargas por ficha, catálogo, bitácora y ranking tras 10 de preparación. Escena de referencia con caché fría en celular físico acordado. |
| Medida | p95 de segundos hasta vista interactiva, por conjunto de consultas textuales y por conjunto de aperturas de escena. |
| Meta | Hasta 3 s para texto y 8 s para escena. |
| Umbral de aceptación | p95 de hasta 3 s en 100 cargas textuales y p95 de hasta 8 s en 30 aperturas frías de escena. Registrar tiempos por ruta y todos los fallos. |
| Método y evidencia | Medición en navegador desde la acción hasta interacción. Separar tiempos y errores. Registrar datos, ambiente y recurso de escena. |
| Forma | Historia de calidad |
| Evidencia y alcance | El reporte registra duraciones de pruebas completas. Faltan las muestras por ruta del perfil Q2 para calcular el p95 de interacción. |
| Criterios y casos previstos | [HU-Q-01/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-01-ca-01) · [P-V2-13-Q0101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q0101). [HU-Q-02/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-02-ca-01) · [P-V2-13-Q0201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q0201). |

<a name="rc-i2-05"></a>

### RC-I2-05 · Limitar los recursos de las vistas iniciales

Al abrir el mapa o ranking sin seleccionar una escena ni clip, el producto debe diferir esos recursos y conservar las transferencias iniciales dentro del límite.

| Campo | Especificación |
| --- | --- |
| Propiedad | Eficiencia en el desempeño · utilización de recursos |
| Fuente y continuidad | PLAN §5.3, RC-I2-05. Propiedad explicitada para V2. |
| Contexto | Compilación de producción, carga directa de cada ruta, caché vacía y perfil de red Q2. |
| Medida | KiB de JavaScript y CSS efectivamente transferidos por cada ruta, más comprobación de recursos diferidos. |
| Meta | Hasta 200 KiB por ruta. |
| Umbral de aceptación | Hasta 250 KiB por ruta y no se descargan recursos propios de escena o clips en la consulta inicial. |
| Método y evidencia | Medir con el navegador, separar teselas, imágenes, fuentes y otros recursos, y guardar el reporte por ruta. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | El servidor tiene compresión habilitada. La comprobación de 250 KiB y de la carga diferida requiere medir la transferencia con caché vacía. |
| Criterios y casos previstos | [HU-010/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-05) · [P-V2-13-01005](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-01005). [HU-Q-21/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-21-ca-01) · [P-V2-13-Q2101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q2101). |

<a name="rc-i2-06"></a>

### RC-I2-06 · Explicar el avance y la acción de aprendizaje

Cuando el participante consulte o avance en una misión, el sistema debe hacer comprensibles el propósito, la condición, el estado, la recompensa y el siguiente paso.

| Campo | Especificación |
| --- | --- |
| Propiedad | Capacidad de interacción · involucramiento del usuario, capacidad de aprendizaje y autodescriptividad |
| Fuente y continuidad | PLAN §5.3, RC-I2-06. Propiedad explicitada para V2. |
| Contexto | Misión inicial, en curso, pendiente de revisión y acreditada, con información autorizada según perfil. |
| Medida | Misiones revisadas con estado y acción correctos y variantes de respuesta errónea que ofrecen explicación y nuevo intento. |
| Meta | 4 de 4 misiones con recorrido comprensible. |
| Umbral de aceptación | Las cuatro misiones previstas muestran propósito, requisitos, progreso, recompensa y acción. La variante errónea explica y permite reintentar, y se puede identificar qué sustenta el resultado. |
| Método y evidencia | Prueba de escenarios y validación de comprensión separada conforme a §5. |
| Forma | CA funcional |
| Evidencia y alcance | Las pruebas de juego verifican puntos, misiones y rectificaciones. La comprensión del avance por personas usuarias requiere la validación de uso de la sección 5. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-034/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-01) | [P-V2-10-03401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03401) |
| [HU-064/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-064-ca-01) | [P-V2-10-06401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06401) |
| [HU-034/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-03) | [P-V2-10-03403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03403) |
| [HU-035/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-03) | [P-V2-10-03503](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03503) |
| [HU-067/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-067-ca-01) | [P-V2-10-06701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06701) |
| [HU-037/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-01) | [P-V2-10-03701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03701) |
| [HU-087/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-087-ca-01) | [P-V2-10-08701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08701) |

<a name="rc-i2-07"></a>

### RC-I2-07 · Permitir operar los recorridos

Los recorridos críticos deben poder operarse con los controles de la combinación de dispositivo y navegador admitida.

| Campo | Especificación |
| --- | --- |
| Propiedad | Capacidad de interacción · facilidad de operación |
| Fuente y continuidad | PLAN §5.3, RC-I2-07. RNF-003, RNF-005 |
| Contexto | Matriz de dispositivos de §3 y perfiles con y sin WebGL cuando aplique. |
| Medida | Recorridos completados y controles que responden por combinación. |
| Meta | 100 % en la matriz acordada. |
| Umbral de aceptación | Consulta, registro, misión y revisión completables. En las combinaciones con 3D admitido, los controles de rotación, zoom y selección funcionan. |
| Método y evidencia | Demostración y ejecución por dispositivo, registrando controles usados y alternativa consultada. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | Los 15 recorridos de perfiles verifican navegación y acceso al foro en tres anchos. Se requiere además comprobar teclado, controles 3D y las combinaciones físicas. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-012/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-02) | [P-V2-04-01202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01202) |
| [HU-Q-06/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-06-ca-01) | [P-V2-12-Q0601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0601) |
| [HU-Q-20/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20-ca-01) | [P-V2-17-Q2001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q2001) |

<a name="rc-i2-08"></a>

### RC-I2-08 · Proteger frente a errores y respuesta incierta

Al rechazar una entrada o perder la confirmación de una operación, el sistema debe permitir reconocer el estado y continuar conforme al caso.

| Campo | Especificación |
| --- | --- |
| Propiedad | Capacidad de interacción · protección contra errores de usuario, asistencia al usuario y autodescriptividad |
| Fuente y continuidad | PLAN §5.3, RC-I2-08. RNF-001, RNF-002, RNF-018 |
| Contexto | Formularios, evidencia inválida, perfil sin permiso, estado vacío, fallo visual, versión obsoleta y corte de respuesta. |
| Medida | Condiciones previstas con mensaje, campo y acción correctos, preservación de valores válidos y recuperación del resultado único. |
| Meta | 100 % de los escenarios del catálogo aplicable. |
| Umbral de aceptación | Cada caso previsto conserva los datos válidos no sensibles cuando procede. El reintento de un envío incierto recupera su resultado una vez. |
| Método y evidencia | Inspección de mensajes y pruebas de la interfaz y estado persistido por QA. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | La CI cubre reintentos de envíos, validación de imágenes y recuperación de la agenda tras un error 503. La conservación de datos se evalúa por formulario. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-014/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-03) | [P-V2-07-01403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01403) |
| [HU-014/CA-07](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-07) | [P-V2-12-01407](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-01407) |
| [HU-016/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-06) | [P-V2-07-01606](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01606) |
| [HU-021/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-03) | [P-V2-01-02103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02103) |
| [HU-052/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-04) | [P-V2-02-05204](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05204) |
| [HU-061/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-02) | [P-V2-09-06102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06102) |
| [HU-Q-07/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-07-ca-01) | [P-V2-12-Q0701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0701) |
| [HU-Q-07/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-07-ca-02) | [P-V2-12-Q0702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0702) |
| [HU-Q-07/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-07-ca-03) | [P-V2-12-Q0703](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0703) |

<a name="rc-i2-09"></a>

### RC-I2-09 · Hacer inclusivas las vistas críticas

En las vistas críticas, la interfaz debe preservar lectura, operación y equivalencia textual de sus recursos y estados.

| Campo | Especificación |
| --- | --- |
| Propiedad | Capacidad de interacción · inclusividad |
| Fuente y continuidad | PLAN §5.3, RC-I2-09. RNF-003, RNF-004, RNF-005 |
| Contexto | Consulta, registro, misión, ranking, foro, bodega y revisión. La ampliación y los anchos se prueban e identifican en la matriz acordada. |
| Medida | Tareas con teclado y ampliación, contraste de texto normal y presencia de alternativas por vista. |
| Meta | Todas las tareas y controles acordados. |
| Umbral de aceptación | Acciones con teclado y foco visible, controles legibles al 200 %, vistas operables a 360 y 1280 px CSS, contraste de texto normal de al menos 4,5:1, alternativas de texto y consulta de zonas. |
| Método y evidencia | Revisión manual y comprobaciones automáticas de criterios seleccionados de WCAG 2.2. Informar por criterio. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | P-028 y P-076 verifican alternativas ante fallos de la escena y el mapa. Faltan mediciones de contraste, foco, teclado y ampliación al 200 %. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-010/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-03) | [P-V2-03-01003](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01003) |
| [HU-012/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-03) | [P-V2-04-01203](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01203) |
| [HU-042/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-042-ca-01) | [P-V2-04-04201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-04201) |
| [HU-Q-06/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-06-ca-01) | [P-V2-12-Q0601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0601) |
| [HU-Q-19/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19-ca-01) | [P-V2-17-Q1901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q1901) |
| [HU-Q-19/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19-ca-02) | [P-V2-12-Q1902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q1902) |

<a name="rc-i2-10"></a>

### RC-I2-10 · Completar los recorridos sin fallos inesperados

En los recorridos críticos, el producto debe conservar el resultado esperado de cada ejecución y ofrecer su alternativa al fallar un recurso visual independiente.

| Campo | Especificación |
| --- | --- |
| Propiedad | Fiabilidad · ausencia de fallos y tolerancia a fallos |
| Fuente y continuidad | PLAN §5.3, RC-I2-10. RNF-015, RNF-018 y RNF-I1-06 |
| Contexto | Publicación, actividad con foto, verificación de hito, bodega y moderación. Definir las variantes de mapa base y WebGL. |
| Medida | Finalizaciones correctas por recorrido y disponibilidad de la alternativa en cada fallo de recurso. |
| Meta | 10 de 10 por recorrido y alternativa consultable. |
| Umbral de aceptación | 10 de 10 ejecuciones por recorrido sin excepción inesperada ni estados parciales. Con mapa o escena indisponibles y datos recuperables, su alternativa sigue accesible. |
| Método y evidencia | Prueba con datos reiniciables y fallos de recurso controlados. Registrar estados y versión. |
| Forma | Historia de calidad |
| Evidencia y alcance | La CI #77 terminó sin fallos. El umbral exige diez repeticiones por recorrido bajo las mismas condiciones de referencia. |
| Criterios y casos previstos | [HU-Q-03/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-03-ca-01) · [P-V2-14-Q0301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-14-q0301). [HU-Q-03/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-03-ca-02) · [P-V2-12-Q0302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q0302). |

<a name="rc-i2-11"></a>

### RC-I2-11 · Comprobar la disponibilidad de la evaluación

En el candidato desplegado, la consulta externa de referencia debe mantener la disponibilidad mínima del período previo a entrega.

| Campo | Especificación |
| --- | --- |
| Propiedad | Fiabilidad · disponibilidad |
| Fuente y continuidad | PLAN §5.3, RC-I2-11. Propiedad explicitada para V2. |
| Contexto | Un monitor externo cada 5 min durante las 48 h previas a la entrega en dominio HTTPS. Ventana de evaluación posterior informada por separado. |
| Medida | Consultas satisfactorias divididas entre las 576 programadas en 48 h, en porcentaje y unidades de muestra. |
| Meta | 100 %, 576 de 576. |
| Umbral de aceptación | Al menos 99 %, equivalente a 571 de 576 comprobaciones de hasta 5 s con contenido esperado. Las ausentes cuentan como no satisfactorias. |
| Método y evidencia | Monitorizar la URL de referencia, documentar hora, contenido, estado y tiempo. Comprobar perfiles antes y durante evaluación. |
| Forma | Historia de calidad |
| Evidencia y alcance | La medición requiere el registro externo de 48 horas con marca de tiempo, respuesta, contenido y duración. Los reportes de CI no contienen esa serie. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-Q-04/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-04-ca-01) | [P-V2-14-Q0401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-14-q0401) |
| [HU-Q-04/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-04-ca-02) | [P-V2-14-Q0402](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-14-q0402) |
| [HU-Q-04/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-04-ca-03) | [P-V2-19-Q0403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-19-q0403) |

<a name="rc-i2-12"></a>

### RC-I2-12 · Recuperar aplicación y registros

En caso de pérdida del entorno de evaluación, la versión debe poder recuperar sus registros y continuar una consulta y una gestión de referencia.

| Campo | Especificación |
| --- | --- |
| Propiedad | Fiabilidad · capacidad de recuperación |
| Fuente y continuidad | PLAN §5.3, RC-I2-12. RNF-016, RNF-017 |
| Contexto | Entorno independiente de recuperación, copia representativa del candidato y datos de control identificados. |
| Medida | Antigüedad de copia, tiempo de restauración e integridad de las relaciones recuperadas. |
| Meta | Copia vigente y recuperación dentro de los límites. |
| Umbral de aceptación | Copia de hasta 24 h. Consulta y gestión restablecidas en hasta 4 h desde incidente simulado con copia disponible. Fotos, lotes, reconocimientos y revisiones coherentes. |
| Método y evidencia | Inspección de copia y prueba de restauración con tiempos y comparación de relaciones por QA y operación. |
| Forma | Historia de calidad |
| Evidencia y alcance | Las siete pruebas de migración verifican continuidad entre versiones. Para medir la recuperación se requiere restaurar una copia independiente y registrar su antigüedad y el tiempo de recuperación. |
| Criterios y casos previstos | [HU-Q-05/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-05-ca-01) · [P-V2-14-Q0501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-14-q0501). [HU-Q-05/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-05-ca-02) · [P-V2-14-Q0502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-14-q0502). |

<a name="rc-i2-13"></a>

### RC-I2-13 · Restringir el acceso y proteger el transporte

En la entrega publicada, el sistema debe mantener privados los datos restringidos y transmitir operaciones y sesiones mediante el canal protegido acordado.

| Campo | Especificación |
| --- | --- |
| Propiedad | Seguridad · confidencialidad |
| Fuente y continuidad | PLAN §5.3, RC-I2-13. RNF-009, RNF-010, RNF-013 |
| Contexto | Dominio desplegado, huertos y ámbitos distintos, expediente, miembros, fotos vigentes y anteriores, foro y datos sintéticos. |
| Medida | Operaciones verificadas por perfil y recurso, HTTPS válido y ausencia de secretos en las salidas inspeccionadas. |
| Meta | 100 % de operaciones y casos de la matriz. |
| Umbral de aceptación | Solo campos y archivos autorizados en cada caso. HTTPS con certificado válido y sin credenciales o sesiones expuestas en salidas ni registros distribuidos. |
| Método y evidencia | Revisar el transporte, la política de cookies y salidas de la aplicación. Comparar resultados permitidos y rechazados según matriz. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | Las pruebas verifican la restricción de archivos del expediente según el perfil. El certificado, el transporte y la protección de la sesión se comprueban en el dominio de evaluación. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-011/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-02) | [P-V2-15-01102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-01102) |
| [HU-018/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-03) | [P-V2-15-01803](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-01803) |
| [HU-055/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055-ca-01) | [P-V2-08-05501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05501) |
| [HU-Q-08/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-01) | [P-V2-15-Q0801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0801) |
| [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02) | [P-V2-15-Q0802](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0802) |
| [HU-Q-08/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-05) | [P-V2-15-Q0805](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0805) |

<a name="rc-i2-14"></a>

### RC-I2-14 · Conservar operaciones íntegras

Para cada cambio que afecte estado o evidencias, el sistema debe conservar el último estado íntegro cuando la operación no sea admisible o ya esté aplicada.

| Campo | Especificación |
| --- | --- |
| Propiedad | Seguridad · integridad |
| Fuente y continuidad | PLAN §5.3, RC-I2-14. RNF-015, RNF-018 |
| Contexto | Actividad, revisión, archivo, hito, movimiento y actualización desde V1. |
| Medida | Casos esperados sin efectos parciales o duplicados respecto del total previsto. |
| Meta | 100 %. |
| Umbral de aceptación | Todas las variantes previstas de rechazo, reenvío, concurrencia y fallo de guardado conservan el estado esperado sin duplicación. |
| Método y evidencia | Prueba de integración y comparación de estados antes y después. Registro de la corrida por commit. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | Las nueve pruebas de IntegridadEnviosPruebaIntegracion cubren reenvíos, conflictos, reversión y acceso al historial. Bodega incluye una prueba de salidas concurrentes. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-014/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-02) | [P-V2-07-01402](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01402) |
| [HU-014/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-06) | [P-V2-07-01406](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01406) |
| [HU-014/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-08) | [P-V2-07-01408](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01408) |
| [HU-016/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-06) | [P-V2-07-01606](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01606) |
| [HU-016/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-08) | [P-V2-07-01608](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-01608) |
| [HU-061/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-04) | [P-V2-09-06104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06104) |
| [HU-035/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-02) | [P-V2-10-03502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03502) |
| [HU-Q-09/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-09-ca-01) | [P-V2-15-Q0901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0901) |

<a name="rc-i2-15"></a>

### RC-I2-15 · Comprobar identidad, permiso y vigencia

Cuando se solicite una operación protegida o un ingreso, el producto debe aplicar la política vigente de sesión, ámbito y límites de intentos especificada en §4.

| Campo | Especificación |
| --- | --- |
| Propiedad | Seguridad · autenticidad y resistencia |
| Fuente y continuidad | PLAN §5.3, RC-I2-15. RNF-010, RNF-011, RNF-012 |
| Contexto | HTTPS y reloj controlado. Cuentas ficticias, sesión abierta al revocar, ámbitos distintos y operaciones de consulta y cambio. |
| Medida | Resultados de acceso por perfil, vigencia de sesión y segundos de espera por intento. |
| Meta | Todas las decisiones coinciden con la política acordada. |
| Umbral de aceptación | Revocación efectiva en la siguiente operación y rechazo tras 30 min de inactividad. Secuencia de retardo, tope y recuperación según §4. Resultado de ingreso inválido genérico. |
| Método y evidencia | Pruebas de permisos, guardas, cierre, inactividad y política de intento. Repetir el protocolo P-063 en HTTPS. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | PoliticaReintentosTest verifica la progresión, el límite y el reinicio del contador. La sesión está configurada para 30 minutos. La expiración efectiva debe comprobarse en el servicio publicado. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-001/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-01) | [P-V2-15-00101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00101) |
| [HU-001/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-02) | [P-V2-15-00102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00102) |
| [HU-041/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-02) | [P-V2-15-04102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-04102) |
| [HU-002/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-01) | [P-V2-15-00201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-00201) |
| [HU-089/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-089-ca-01) | [P-V2-02-08901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-08901) |
| [HU-022/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022-ca-02) | [P-V2-02-02202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02202) |
| [HU-Q-08/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-03) | [P-V2-15-Q0803](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0803) |
| [HU-Q-08/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-04) | [P-V2-15-Q0804](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0804) |
| [HU-Q-08/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-06) | [P-V2-15-Q0806](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0806) |

<a name="rc-i2-16"></a>

### RC-I2-16 · Mantener autoría de operaciones relevantes

Cuando una operación de la lista de auditoría se realice o se rechace, el sistema debe conservar el registro autorizado de su actor, objeto, revisión, instante y resultado.

| Campo | Especificación |
| --- | --- |
| Propiedad | Seguridad · responsabilidad y rendición de cuentas |
| Fuente y continuidad | PLAN §5.3, RC-I2-16. RNF-014 |
| Contexto | Expedientes y operaciones preparadas con permisos y datos ficticios. Incluir cambios de hechos y acceso no satisfactorio según D-07.1 y D-07.5. |
| Medida | Tipos de operación con evidencia de auditoría recuperable y apropiada. |
| Meta | 100 % de tipos acordados. |
| Umbral de aceptación | Catálogo, habilitación, accesos restringidos, hechos, validación, puntaje y moderación registran actor y decisión, con motivo donde corresponde. Rechazos definidos trazables. |
| Método y evidencia | Prueba de auditoría de resultados y revisión de sus campos por QA. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | La CI verifica historial, revocaciones, decisiones y ajustes. La inspección completa debe incluir rechazos y distinguir actos humanos de reevaluaciones automáticas. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-026/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026-ca-01) | [P-V2-02-02601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02601) |
| [HU-052/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-01) | [P-V2-02-05201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05201) |
| [HU-051/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-01) | [P-V2-02-05101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05101) |
| [HU-075/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-01) | [P-V2-11-07501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07501) |
| [HU-Q-09/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-09-ca-02) | [P-V2-15-Q0902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q0902) |

<a name="rc-i2-17"></a>

### RC-I2-17 · Mantener límites de módulos

Los módulos de V2 deben respetar sus responsabilidades y dependencias declaradas cuando se incorporen ciclo, bodega, revisión y puntajes.

| Campo | Especificación |
| --- | --- |
| Propiedad | Mantenibilidad · modularidad y reusabilidad |
| Fuente y continuidad | PLAN §5.3, RC-I2-17. Propiedad explicitada para V2. |
| Contexto | Código de la revisión candidata y diseño actualizado, con módulos y contratos identificados. |
| Medida | Dependencias que incumplen el diseño, ciclos nuevos y cálculos de fase duplicados. |
| Meta | Cero de cada tipo. |
| Umbral de aceptación | Cero dependencias fuera del diseño acordado, cero ciclos nuevos y una responsabilidad de evaluación lunar reutilizada. |
| Método y evidencia | Inspección del grafo y código. Las reglas automatizadas se enlazan a la arquitectura y su resultado. |
| Forma | Historia de calidad |
| Evidencia y alcance | Las cuatro pruebas ArchUnit comprueban dependencias permitidas, pertenencia a módulos, acceso a repositorios y ausencia de ciclos. La revisión de la lógica lunar complementa estas reglas. |
| Criterios y casos previstos | [HU-Q-10/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-10-ca-01) · [P-V2-16-Q1001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-16-q1001). |

<a name="rc-i2-18"></a>

### RC-I2-18 · Facilitar el análisis de incidencias

Los datos de diagnóstico y las guías deben permitir a otro integrante localizar la regla y el módulo causantes de casos de prueba de V2.

| Campo | Especificación |
| --- | --- |
| Propiedad | Mantenibilidad · facilidad de analizar |
| Fuente y continuidad | PLAN §5.3, RC-I2-18. Propiedad explicitada para V2. |
| Contexto | Una persona por caso ajena a su implementación y guías disponibles. Usar regla lunar, rectificación de puntaje y revisión MSP rechazada. |
| Medida | Minutos por incidencia hasta identificar correctamente módulo y causa. |
| Meta | Hasta 10 min por incidencia. |
| Umbral de aceptación | Hasta 15 min en cada una de tres incidencias predefinidas. |
| Método y evidencia | Demostración cronometrada, registro de diagnóstico y revisión de aciertos. |
| Forma | Historia de calidad |
| Evidencia y alcance | Las pruebas y el historial permiten identificar componentes. Falta un registro cronometrado para las tres incidencias de referencia. |
| Criterios y casos previstos | [HU-Q-11/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-11-ca-01) · [P-V2-16-Q1101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-16-q1101). |

<a name="rc-i2-19"></a>

### RC-I2-19 · Facilitar cambio de recompensas

Un cambio de recompensa para una campaña futura debe quedar localizado en la configuración o módulo de juego y conservar la regla de campañas anteriores.

| Campo | Especificación |
| --- | --- |
| Propiedad | Mantenibilidad · facilidad de modificar |
| Fuente y continuidad | PLAN §5.3, RC-I2-19. Propiedad explicitada para V2. |
| Contexto | Variante aislada de una regla aprobada, con datos de una campaña pasada y una futura. |
| Medida | Ámbito del cambio, invariantes históricas y recorridos dependientes con resultado previo. |
| Meta | Cambio localizado con regresión satisfactoria. |
| Umbral de aceptación | El cambio se limita al área de juego, la campaña histórica conserva su regla y pasan las verificaciones dependientes. |
| Método y evidencia | Inspección de cambios y regresión del juego y sus contratos por mantenimiento y QA. |
| Forma | Historia de calidad |
| Evidencia y alcance | Las reglas de juego conservan una versión de campaña. La aceptación requiere documentar el cambio controlado de recompensa y comprobar la campaña histórica. |
| Criterios y casos previstos | [HU-Q-12/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-12-ca-01) · [P-V2-16-Q1201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-16-q1201). |

<a name="rc-i2-20"></a>

### RC-I2-20 · Hacer repetible la verificación

Los recorridos críticos deben disponer de datos y condiciones de inicio reproducibles que permitan comparar veredictos de dos corridas iguales.

| Campo | Especificación |
| --- | --- |
| Propiedad | Mantenibilidad · capacidad para ser probado |
| Fuente y continuidad | PLAN §5.3, RC-I2-20. Propiedad explicitada para V2. |
| Contexto | Matriz acordada de roles, fases, evidencia, bodega, juego y foro. |
| Medida | Casos críticos repetibles y discrepancias de resultado entre corridas. |
| Meta | 100 % de casos y cero discrepancias. |
| Umbral de aceptación | Dos ejecuciones del mismo commit, reloj, reglas y datos de referencia producen los mismos veredictos. |
| Método y evidencia | Preparar y repetir las dos corridas. Registrar datos, ambiente y resultados por ejecución. |
| Forma | Historia de calidad |
| Evidencia y alcance | La CI usa datos aislados, reloj de prueba y reportes reproducibles. Se requiere una segunda ejecución equivalente del mismo commit para confirmar la repetibilidad. |
| Criterios y casos previstos | [HU-Q-13/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-13-ca-01) · [P-V2-16-Q1301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-16-q1301). |

<a name="rc-i2-21"></a>

### RC-I2-21 · Adaptar los recorridos al dispositivo

En las combinaciones aceptadas, los recorridos asignados deben completarse en escritorio, laptop, tableta y celular con los controles y contenido definidos.

| Campo | Especificación |
| --- | --- |
| Propiedad | Flexibilidad · adaptabilidad |
| Fuente y continuidad | PLAN §5.3, RC-I2-21. RNF-019 |
| Contexto | Chrome o Edge y Firefox en escritorio y laptop, Chrome en Android físico y WebKit emulado de tamaño tablet y celular. Safari en iPhone o iPad físico cuando se disponga. |
| Medida | Combinaciones y recorridos ejecutados por dispositivo, navegador, motor y versión. |
| Meta | Todos los recorridos de la matriz física y la comprobación emulada. |
| Umbral de aceptación | Cada combinación acordada completa sus recorridos. La evidencia emulada tiene su propio rótulo. La ausencia de Safari físico se consigna con su alcance y aceptación en D-08. |
| Método y evidencia | Ejecutar sobre HTTPS y registrar matriz. Comprobar la vista textual aparte de la interacción 3D. |
| Forma | Historia de calidad |
| Evidencia y alcance | Playwright aprobó cinco perfiles a 360, 1024 y 1280 px en Chromium. La matriz de dispositivos físicos y otros navegadores se registra por separado. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-Q-14/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-14-ca-01) | [P-V2-17-Q1401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q1401) |
| [HU-Q-19/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19-ca-01) | [P-V2-17-Q1901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q1901) |
| [HU-Q-20/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20-ca-01) | [P-V2-17-Q2001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q2001) |

<a name="rc-i2-22"></a>

### RC-I2-22 · Comprobar capacidad y escalabilidad

Con los recursos de evaluación, el producto debe sostener la capacidad inicial del Q2. La comparación entre configuraciones debe permitir comprobar el aumento de capacidad previsto.

| Campo | Especificación |
| --- | --- |
| Propiedad | Eficiencia en el desempeño · capacidad y flexibilidad · escalabilidad |
| Fuente y continuidad | PLAN §5.3, RC-I2-22. Propiedad explicitada para V2. |
| Contexto | Q2, mismos registros, consultas y sesiones en ambas configuraciones. Escalones de 10 min desde 5 sesiones, una solicitud por sesión cada 5 s. |
| Medida | Límite de sesiones admisibles por configuración, p95 de respuesta bajo carga y errores inesperados como porcentaje. |
| Meta | 20 sesiones iniciales y al menos 25 % de incremento con recursos ampliados. |
| Umbral de aceptación | 20 sesiones con p95 de hasta 3 s y errores inesperados de hasta 1 %. La configuración ampliada tiene un límite al menos 25 % superior con las mismas condiciones. |
| Método y evidencia | Pruebas de carga y cálculo del incremento comparando límites observados. Si no se acota el límite, registrar capacidad probada en vez de dar por demostrado el porcentaje. |
| Forma | Historia de calidad |
| Evidencia y alcance | La CI funcional no incluye dos configuraciones de recursos ni escalones de carga. La aceptación exige medir el límite de ambas en Q2. |
| Criterios y casos previstos | [HU-Q-15/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-15-ca-01) · [P-V2-13-Q1501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q1501). [HU-Q-15/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-15-ca-02) · [P-V2-13-Q1502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q1502). |

<a name="rc-i2-23"></a>

### RC-I2-23 · Instalar y reproducir el entorno

Una instalación del candidato debe construirse y arrancar mediante su documentación, manteniendo separado el ambiente de pruebas de otra instalación local.

| Campo | Especificación |
| --- | --- |
| Propiedad | Flexibilidad · instalabilidad y compatibilidad · coexistencia |
| Fuente y continuidad | PLAN §5.3, RC-I2-23. RNF-020 |
| Contexto | Versiones fijadas, parámetros propios, datos ficticios, dos instancias de alcance separado y una copia base de V1 para la migración. |
| Medida | Arranque completo, migraciones verificadas, versión identificada y ausencia de interferencia en el segundo ambiente. |
| Meta | Una reconstrucción independiente satisfactoria. |
| Umbral de aceptación | Una persona distinta de quien preparó el README puede reproducir el arranque y las pruebas en un clon limpio sin interferencia. |
| Método y evidencia | Demostración desde README y prueba de actualización. Evidencia del commit y ambiente registrado. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | La CI construyó la imagen Docker y ejecutó las pruebas con base separada. Queda fuera de su alcance la reproducción independiente por otro integrante con el README. |
| Criterios y casos previstos | [HU-040/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-040-ca-01) · [P-V2-18-04001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-18-04001). [HU-Q-16/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-16-ca-01) · [P-V2-16-Q1601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-16-q1601). |

<a name="rc-i2-24"></a>

### RC-I2-24 · Mantener la procedencia del contenido

El contenido medicinal mostrado debe corresponder a su referencia institucional autorizada y conservar su procedencia en ficha, lección y etiqueta.

| Campo | Especificación |
| --- | --- |
| Propiedad | Protección · restricción operativa, identificación de riesgos, protección ante fallos y advertencia de peligro |
| Fuente y continuidad | PLAN §5.3, RC-I2-24. RNF-021 |
| Contexto | Fichas trazables, etiquetas históricas, lecciones, contribuciones y datos controlados para información ausente. |
| Medida | Datos exhibidos con referencia coincidente, faltantes identificados y publicación conforme a la regla. |
| Meta | 100 % de datos medicinales de la entrega revisados. |
| Umbral de aceptación | Todo dato mostrado coincide con su versión autorizada. Ausencias se identifican, advertencias disponibles se trasladan según su fuente y un aporte rechazado sigue privado. |
| Método y evidencia | Inspección de procedencia y prueba de publicación según perfil y estado. Registro de referencia exacta por campo crítico. |
| Forma | CA funcional y Historia de calidad |
| Evidencia y alcance | V11 incorpora una referencia educativa versionada para hierba luisa. Las pruebas cubren catálogo y fuentes. La revisión de procedencia debe abarcar todas las fichas, lecciones y etiquetas. |

| Historia y criterio | Caso previsto |
| --- | --- |
| [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03) | [P-V2-05-00603](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-00603) |
| [HU-011/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-03) | [P-V2-05-01103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-01103) |
| [HU-084/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-084-ca-01) | [P-V2-05-08401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-08401) |
| [HU-028/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-01) | [P-V2-20-02801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-02801) |
| [HU-063/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063-ca-02) | [P-V2-09-06302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06302) |
| [HU-073/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-02) | [P-V2-11-07302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07302) |
| [HU-Q-17/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-17-ca-01) | [P-V2-20-Q1701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-q1701) |
| [HU-Q-17/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-17-ca-02) | [P-V2-15-Q1702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-q1702) |

## 3. Perfiles y medidas

| Perfil o medida | Condición de ejecución y cálculo |
| --- | --- |
| Q1-I1 | 5 huertos, 50 cultivos, 100 actividades, 5 sesiones y red emulada de 5 Mbps con 100 ms de latencia. Se conserva para ejecutar P-066 y P-067 con sus propias muestras e indicadores de V1. |
| Q2 | 100 huertos, 1 000 cultivos, 5 000 actividades, 500 contribuciones al foro y 1 000 movimientos de bodega. Incluir dos tipos de huerto y cerca, casos de ambas zonas horarias, escenas y fotos de referencia. La evaluación de interfaz usa red controlada de 5 Mbps y 100 ms de latencia. Cualquier ajuste de volumen se registra como cambio del perfil. |
| Tiempo hasta interacción | Desde que se solicita la vista hasta que su dato representativo se muestra y su primera acción responde. Ficha a escena, catálogo a detalle, bitácora a actividad, ranking a ficha. Para 3D, hasta que se pueda seleccionar una zona y ver su información. Registrar dispositivo, navegador, recursos de escena, caché y herramienta. |
| Percentil 95 | Ordenar las duraciones y tomar la posición entera superior de 0,95 por el tamaño de la muestra. Con 100 cargas es la posición 95 y con 30 aperturas es la 29. Registrar aparte cualquier solicitud fallida y su efecto en el criterio. Una corrida que no completa la muestra no acredita el percentil del perfil. |
| Capacidad bajo carga | Usar mezcla de ficha, catálogo, bitácora y ranking a una consulta por sesión cada 5 s. Registrar el ritmo efectivo, duración de escalón, usuarios, p95 de tiempo de respuesta de las solicitudes y porcentaje de errores inesperados. La medición de protocolo es distinta del tiempo de interacción en navegador. |
| Escalabilidad | Comparar dos configuraciones con los mismos datos y carga. Registrar CPU, memoria, entorno, escalones y límites de aceptación. Calcular 100 × (límite ampliado − límite base) / límite base. Si solo se observa un límite inferior, informar lo observado por configuración. |
| Disponibilidad | Registrar 576 comprobaciones externas cada cinco minutos durante 48 h previas. Es satisfactoria la que entrega el contenido esperado en hasta 5 s. Dividir el número de comprobaciones satisfactorias entre las programadas. Mantener un registro separado durante el período de evaluación. |
| Matriz de dispositivos | Chrome o Edge y Firefox en escritorio y laptop. Chrome en Android físico. WebKit emulado para tamaños de tablet y celular. Probar Safari físico en iPad o iPhone cuando se disponga y documentar cualquier ausencia en D-08. La interacción 3D, el fallo de escena y el acceso a la alternativa tienen resultados separados. |
| Accesibilidad | Recorridos de consulta, misión, registro, revisión, foro y bodega. Comprobaciones manuales de teclado, ampliación y controles, además de inspección y medición de los criterios seleccionados de [WCAG 2.2](https://www.w3.org/TR/WCAG22/). |

El plan propone Playwright para comportamiento e interacción medida en navegador, k6 para carga, herramientas de inspección de accesibilidad y revisión manual. La herramienta concreta, su versión, los datos y los resultados se registran en el diseño de pruebas. La arquitectura documenta la solución que da soporte a los umbrales.

## 4. Política de acceso de referencia para RC-I2-15

La política de aceptación exige cerrar sesiones tras 30 minutos de inactividad y aplicar un retardo progresivo. El contador de referencia distingue la cuenta presentada y la dirección de origen. Cinco fallos dentro de 15 minutos activan una espera de 2 s antes del sexto intento. Cada fallo admitido posterior duplica la espera hasta 60 s. MSG-49 indica cuánto esperar. Un intento durante ese período mantiene la hora de fin de espera. Un acceso correcto o 15 minutos sin fallos admitidos reinician el contador. Las cuentas ficticias existentes y desconocidas reciben el mismo comportamiento con credenciales inválidas. El alcance de permisos se establece en D-07.1 y su aplicación se comprueba por ámbito y operación.

La [política de reintentos](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/java/ec/epn/huertos/acceso/PoliticaReintentos.java) aplica la espera por combinación de cuenta y origen. La [configuración de sesión](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/main/resources/application.yml) fija el límite de inactividad. Los [casos automatizados](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/PoliticaReintentosTest.java) usan un reloj controlado.

Se prueban el quinto fallo, el primer intento afectado, los tiempos justo antes y después de cada límite, el tope, la recuperación y la revocación. El criterio de identidad y autorización se comprueba por operación autorizada o rechazada. Las credenciales de evaluación son ficticias, temporales y separadas por ámbito. El retardo no reemplaza la validación de permiso ni las comprobaciones en el entorno desplegado.

## 5. Calidad en uso y calidad de datos

| ID | Usuario, contexto y necesidad | Medida y aceptación propuesta | Caso |
| --- | --- | --- | --- |
| CU-V2-01 | Personas representativas de visita y participación, con acceso al producto desplegado. Deben poder localizar un huerto, abrir un cultivo y explicar el significado del reconocimiento en una tarea de referencia. | Al menos 4 de 5 completan las tareas y explican el resultado sin ayuda directa. Se registran por persona los pasos, dispositivo, red y ayudas. Condición de evaluación de RNF-006 pendiente de confirmar si se cambia la muestra. | P-V2-17, caso de validación de uso 01. |
| CU-V2-02 | Personas representativas del líder, con huerto y foto de ejemplo, deben poder completar el registro, el checklist y recuperar un envío interrumpido. | Al menos 2 de 2 completan el recorrido con condiciones y datos definidos. Se registran errores, ayudas y resultado individual. | P-V2-17, caso de validación de uso 02. |
| CD-V2-01 | Los datos educativos deben conservar la relación entre valor, referencia y revisión institucional. | Todos los campos medicinales mostrados del conjunto de entrega tienen fuente y versión comprobable. La ausencia de dato se identifica. | RF-024, RV2-06, RC-I2-24 y HU-Q-17/CA-01. |
| CD-V2-02 | La evidencia y las decisiones deben poder relacionarse con el hecho, revisión, ámbito y campaña que las originaron. | El conjunto de actualización y de restauración conserva las relaciones previstas de fotos, revisiones, lotes, puntuación y autoría. | RF-126, RC-I2-12 y HU-Q-05/CA-02. |

La muestra de uso evalúa resultados de tareas concretas en el contexto de prueba. El aprendizaje sostenido y la sostenibilidad del huerto se observan mediante indicadores del piloto y requieren seguimiento posterior. La efectividad de un control del producto y la experiencia de una persona se informan con sus evidencias respectivas.

## 6. Continuidad con los requisitos de calidad de V1

Los IDs RNF-001 a RNF-021 se conservan como referencia. Si dos criterios de V1 se integran en una propiedad transversal, se mantiene la relación entre la condición anterior y los CA nuevos. En V2 se verifican las condiciones vigentes y se conservan separados los protocolos históricos que usan Q1-I1. RC-I2-15 registra el cambio de RNF-012 y RC-I2-21 mantiene separada la comprobación física de la emulada.

| Requisito histórico | Continuidad o revisión en V2 |
| --- | --- |
| RNF-001 · Idioma de la interfaz | [RC-I2-08](#rc-i2-08) HU-Q-07/CA-01. Idioma de interfaz y mensajes. |
| RNF-002 · Errores comprensibles | [RC-I2-08](#rc-i2-08) |
| RNF-003 · Acceso mediante teclado | [RC-I2-07](#rc-i2-07), [RC-I2-09](#rc-i2-09) |
| RNF-004 · Ampliación del contenido | [RC-I2-09](#rc-i2-09) |
| RNF-005 · Adaptación al ancho de pantalla | [RC-I2-07](#rc-i2-07), [RC-I2-09](#rc-i2-09) |
| RNF-006 · Validación de comprensión de las tareas | CU-V2-01 y CU-V2-02. Validación de uso. |
| RNF-007 · Tiempo de consultas textuales | [RC-I2-04](#rc-i2-04) |
| RNF-008 · Carga inicial de una escena | [RC-I2-04](#rc-i2-04) |
| RNF-009 · Protección de la comunicación | [RC-I2-13](#rc-i2-13) |
| RNF-010 · Protección de secretos | [RC-I2-13](#rc-i2-13), [RC-I2-15](#rc-i2-15) |
| RNF-011 · Inactividad de sesión | [RC-I2-15](#rc-i2-15) |
| RNF-012 · Limitación de intentos fallidos | [RC-I2-15](#rc-i2-15) Retardo progresivo definido en el plan 2.2, con fronteras en §4. |
| RNF-013 · Separación de información pública y privada | [RC-I2-13](#rc-i2-13) |
| RNF-014 · Registro de operaciones relevantes | [RC-I2-16](#rc-i2-16) |
| RNF-015 · Consistencia de una modificación | [RC-I2-10](#rc-i2-10), [RC-I2-14](#rc-i2-14) |
| RNF-016 · Copias de recuperación | [RC-I2-12](#rc-i2-12) |
| RNF-017 · Restauración comprobable | [RC-I2-12](#rc-i2-12) |
| RNF-018 · Resultado incierto por pérdida de conexión | [RC-I2-08](#rc-i2-08), [RC-I2-10](#rc-i2-10), [RC-I2-14](#rc-i2-14) |
| RNF-019 · Compatibilidad acordada | [RC-I2-21](#rc-i2-21) |
| RNF-020 · Configuración reproducible | [RC-I2-23](#rc-i2-23) |
| RNF-021 · Alcance de la información presentada | [RC-I2-24](#rc-i2-24) |
| RNF-I1-01 · Interfaz, instrucciones y errores en español. | HU-Q-07/CA-01 y [RC-I2-09](#rc-i2-09). Verificar interfaz, instrucciones y mensajes en español. |
| RNF-I1-02 · Autorización de huerto en el servidor y protección CSRF de modificaciones. | [RC-I2-13](#rc-i2-13) y [RC-I2-15](#rc-i2-15). Mantener autorización de servidor y protección CSRF. Repetir P-003, P-005, P-056 y P-063. |
| RNF-I1-03 · Datos privados y fotografías históricas con visibilidad restringida. | [RC-I2-13](#rc-i2-13) y [RC-I2-24](#rc-i2-24). Mantener la restricción de datos privados y fotos históricas en P-026, P-061 y P-064. |
| RNF-I1-04 · Guardado atómico de actividad, versión y evidencia. | [RC-I2-14](#rc-i2-14). Repetir P-037 y P-065 con guardado indivisible de actividad, versión y foto. |
| RNF-I1-05 · Reintento idéntico sin duplicados y corrección sin sobrescribir el historial. | [RC-I2-08](#rc-i2-08), [RC-I2-14](#rc-i2-14) y [RC-I2-16](#rc-i2-16). Repetir P-033, P-058 a P-060 y P-069 con reintento sin duplicados e historial. |
| RNF-I1-06 · Consulta alternativa textual cuando la escena no pueda cargarse. | [RC-I2-07](#rc-i2-07) y [RC-I2-10](#rc-i2-10). Conservar en P-028 el recorrido textual cuando la escena no carga. |
| RNF-I1-07 · Evidencia JPEG o PNG válida con tamaño máximo de 5 242 880 bytes. | RF-038 y RF-119. Repetir P-015 y P-034 con JPEG o PNG válido y el máximo de 5 242 880 bytes. |
| RNF-I1-08 · Percentil 95 de 100 consultas textuales, después de diez de preparación, de hasta tres segundos en Q1-I1. | [RC-I2-03](#rc-i2-03). Repetir P-067 en Q1-I1 con 100 consultas tras 10 de preparación, p95 de hasta 3 s y cero errores funcionales. Medir Q2 por separado. |
| RNF-I1-09 · Nueve de diez aperturas frías con interacción 3D en hasta ocho segundos en Q1-I1. | [RC-I2-04](#rc-i2-04). Repetir P-066 en Q1-I1 con 9 de 10 aperturas frías hasta la interacción en un máximo de 8 s. Medir Q2 por separado. |
| RNF-I1-10 · Recuperar datos, fotos e historial desde una copia en un entorno independiente. | [RC-I2-12](#rc-i2-12). Repetir P-068 y comprobar datos, fotos e historial tras restaurar en un entorno independiente. |
