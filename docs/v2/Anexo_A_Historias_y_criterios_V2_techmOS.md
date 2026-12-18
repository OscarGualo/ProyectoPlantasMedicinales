# Anexo A · Historias de usuario y criterios de aceptación

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
ERS 2.3 · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

[Esfuerzo por paquete](#esfuerzo-por-paquete) · [Índice de historias](#índice-de-historias) · [Historias funcionales](#1-historias-funcionales) · [Historias de calidad](#2-historias-de-calidad) · [Validación de uso](#3-validación-de-uso)

Cada historia identifica un actor, una meta y el valor de alcanzarla. La numeración CA corresponde a esta edición. La [equivalencia de criterios](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#equivalencia-ca) identifica los traslados y renumeraciones y la matriz de regresión conserva los 82 protocolos de V1. Los casos se especifican para el candidato de V2. Los resultados localizados y sus límites están en la [Auditoría de la V2](Auditoria_V2_techmOS.md).

## Esfuerzo por paquete

El [plan de iteración](Plan_de_iteracion_2_techmOS.md#61-paquetes-de-trabajo) estima entre 359 y 489 horas-persona de trabajo base y entre 413 y 563 con la reserva. Los rangos corresponden a paquetes completos. Cada historia identifica su paquete y detalla las tareas de diseño, implementación, validación y prueba. La decisión [D-03](07_ERS_V2_techmOS.md#101-registro-de-decisiones) reserva al equipo la estimación y la revisión por tarea. No se dispone de un desglose individual aprobado.

| Paquete | Trabajo según el plan V2.2 | Rango (h-persona) |
| --- | --- | --- |
| I2-00 | Base y repositorio | 22–30 |
| I2-01 | Identidad y comunidad | 30–40 |
| I2-02 | MSP, catálogo y enseñanza | 40–52 |
| I2-03 | Huerto público y 3D | 24–32 |
| I2-04 | Actividades y saberes | 55–73 |
| I2-05 | Bodega | 18–26 |
| I2-06 | Juego y ranking | 36–50 |
| I2-07 | Foro | 22–32 |
| I2-08 | Experiencia visual | 16–24 |
| I2-09 | Garantía de calidad | 56–76 |
| I2-10 | Documentación y repositorio | 18–24 |
| I2-11 | Despliegue y entrega | 22–30 |

## Índice de historias

Cada criterio reúne la condición inicial, la acción y el resultado esperado. Los enlaces **Java** y **Chromium** llevan a las pruebas que citan su identificador en la [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612). Una misma prueba puede cubrir varios criterios. La ausencia de enlace indica que no se identificó una referencia explícita por este método. El [Anexo C](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md#vinculos-ci) explica el alcance de la relación.

### Historias funcionales

| Historia | Título | CA |
| --- | --- | --- |
| [HU-001](#hu-001) | Iniciar sesión | 2 |
| [HU-002](#hu-002) | Cerrar la sesión | 2 |
| [HU-003](#hu-003) | Actualizar la ubicación | 3 |
| [HU-004](#hu-004) | Actualizar las características del huerto | 2 |
| [HU-005](#hu-005) | Publicar la ficha validada | 3 |
| [HU-006](#hu-006) | Seleccionar especies institucionales | 4 |
| [HU-007](#hu-007) | Gestionar la foto propia de una especie | 3 |
| [HU-008](#hu-008) | Registrar un cultivo | 3 |
| [HU-009](#hu-009) | Actualizar el estado de un cultivo | 2 |
| [HU-010](#hu-010) | Encontrar huertos en el mapa | 5 |
| [HU-011](#hu-011) | Consultar una ficha pública | 3 |
| [HU-012](#hu-012) | Recorrer el huerto en 3D | 4 |
| [HU-013](#hu-013) | Consultar los cultivos de una zona | 2 |
| [HU-014](#hu-014) | Registrar una siembra | 9 |
| [HU-015](#hu-015) | Consultar la condición lunar | 5 |
| [HU-016](#hu-016) | Corregir una actividad | 8 |
| [HU-017](#hu-017) | Consultar la bitácora | 2 |
| [HU-018](#hu-018) | Consultar Documentación lunar | 4 |
| [HU-019](#hu-019) | Consultar el calendario lunar | 2 |
| [HU-020](#hu-020) | Filtrar el calendario por actividad | 2 |
| [HU-021](#hu-021) | Registrar una cuenta de participante | 4 |
| [HU-022](#hu-022) | Registrar la autorización de un líder | 2 |
| [HU-023](#hu-023) | Registrar una comunidad y su huerto inicial | 1 |
| [HU-024](#hu-024) | Registrar integrantes | 1 |
| [HU-025](#hu-025) | Configurar la distribución del huerto | 2 |
| [HU-026](#hu-026) | Consultar un expediente institucional | 2 |
| [HU-027](#hu-027) | Incorporar una ficha institucional | 1 |
| [HU-028](#hu-028) | Consultar una práctica documentada | 3 |
| [HU-029](#hu-029) | Registrar la preparación del suelo | 6 |
| [HU-030](#hu-030) | Registrar una cosecha | 3 |
| [HU-031](#hu-031) | Revisar la práctica con la lista de chequeo | 4 |
| [HU-032](#hu-032) | Consultar el calendario de hechos | 2 |
| [HU-033](#hu-033) | Configurar espacios de bodega | 1 |
| [HU-034](#hu-034) | Iniciar una misión | 3 |
| [HU-035](#hu-035) | Confirmar un hito reportado | 4 |
| [HU-036](#hu-036) | Consultar el ranking público de huertos | 2 |
| [HU-037](#hu-037) | Consultar mi progreso | 3 |
| [HU-038](#hu-038) | Proponer un tema del foro | 1 |
| [HU-039](#hu-039) | Aprobar un aporte pendiente | 1 |
| [HU-040](#hu-040) | Continuar desde los datos de V1 | 1 |
| [HU-041](#hu-041) | Seleccionar un huerto de gestión | 2 |
| [HU-042](#hu-042) | Registrar la señalética de un cultivo | 1 |
| [HU-043](#hu-043) | Solicitar pertenencia a una comunidad | 1 |
| [HU-044](#hu-044) | Confirmar la pertenencia de un participante | 1 |
| [HU-045](#hu-045) | Actualizar la ficha de un integrante | 1 |
| [HU-046](#hu-046) | Registrar una baja de pertenencia | 1 |
| [HU-047](#hu-047) | Enviar una ficha a revisión | 1 |
| [HU-048](#hu-048) | Validar la ficha de un huerto | 2 |
| [HU-049](#hu-049) | Observar una ficha de huerto | 1 |
| [HU-050](#hu-050) | Reenviar una ficha subsanada | 1 |
| [HU-051](#hu-051) | Revocar la validación del huerto | 2 |
| [HU-052](#hu-052) | Verificar el respaldo de un hito | 4 |
| [HU-053](#hu-053) | Observar el respaldo de un hito | 1 |
| [HU-054](#hu-054) | Revocar la verificación de un hito | 1 |
| [HU-055](#hu-055) | Consultar la galería de un huerto | 1 |
| [HU-056](#hu-056) | Publicar una fotografía de avance | 1 |
| [HU-057](#hu-057) | Adjuntar un clip de seguimiento | 1 |
| [HU-058](#hu-058) | Consultar un aviso de la agenda | 1 |
| [HU-059](#hu-059) | Agendar una labor futura | 1 |
| [HU-060](#hu-060) | Registrar un recurso de bodega | 1 |
| [HU-061](#hu-061) | Registrar movimientos de bodega | 5 |
| [HU-062](#hu-062) | Ubicar un lote en bodega | 1 |
| [HU-063](#hu-063) | Consultar el estado de un lote | 2 |
| [HU-064](#hu-064) | Resolver la actividad educativa | 1 |
| [HU-065](#hu-065) | Solicitar la atribución de mi contribución | 1 |
| [HU-066](#hu-066) | Rectificar mi hito al corregir su evidencia | 6 |
| [HU-067](#hu-067) | Entender un ajuste de puntos públicos | 1 |
| [HU-068](#hu-068) | Comparar comunidades en el ranking | 1 |
| [HU-069](#hu-069) | Reconocer un talento | 2 |
| [HU-070](#hu-070) | Consultar el foro publicado | 2 |
| [HU-071](#hu-071) | Responder un tema | 1 |
| [HU-072](#hu-072) | Consultar el estado de mi aporte del foro | 1 |
| [HU-073](#hu-073) | Rechazar un aporte pendiente | 2 |
| [HU-074](#hu-074) | Editar un aporte propio | 1 |
| [HU-075](#hu-075) | Retirar un aporte publicado | 2 |
| [HU-076](#hu-076) | Registrar un cuidado | 1 |
| [HU-077](#hu-077) | Registrar el baño previo a la cosecha | 1 |
| [HU-078](#hu-078) | Registrar el ritual de gratitud | 1 |
| [HU-079](#hu-079) | Registrar la limpieza | 1 |
| [HU-080](#hu-080) | Registrar el secado | 1 |
| [HU-081](#hu-081) | Identificar un lote empacado | 1 |
| [HU-082](#hu-082) | Consultar fotos de un cultivo | 1 |
| [HU-083](#hu-083) | Actualizar una ficha comunitaria | 1 |
| [HU-084](#hu-084) | Actualizar una ficha del catálogo | 1 |
| [HU-085](#hu-085) | Desactivar una selección del catálogo | 1 |
| [HU-086](#hu-086) | Confirmar una contribución a la misión | 3 |
| [HU-087](#hu-087) | Consultar el resultado privado del hito | 2 |
| [HU-088](#hu-088) | Confirmar el hito después de una corrección | 1 |
| [HU-089](#hu-089) | Revocar la autorización de un líder | 1 |

### Historias de calidad

| Historia | Título | CA |
| --- | --- | --- |
| [HU-Q-01](#hu-q-01) | Consultar datos con tiempo acotado | 1 |
| [HU-Q-02](#hu-q-02) | Abrir el huerto 3D desde el celular | 1 |
| [HU-Q-03](#hu-q-03) | Completar recorridos repetibles | 2 |
| [HU-Q-04](#hu-q-04) | Acceder durante la evaluación | 3 |
| [HU-Q-05](#hu-q-05) | Recuperar datos y evidencias | 2 |
| [HU-Q-06](#hu-q-06) | Operar la web con teclado | 1 |
| [HU-Q-07](#hu-q-07) | Recuperar un envío con problemas | 3 |
| [HU-Q-08](#hu-q-08) | Comprobar el alcance de mis permisos | 6 |
| [HU-Q-09](#hu-q-09) | Verificar la integridad de un cambio | 2 |
| [HU-Q-10](#hu-q-10) | Comprobar las dependencias del diseño | 1 |
| [HU-Q-11](#hu-q-11) | Diagnosticar una incidencia de V2 | 1 |
| [HU-Q-12](#hu-q-12) | Modificar una recompensa sin alterar el historial | 1 |
| [HU-Q-13](#hu-q-13) | Reproducir el resultado de una prueba | 1 |
| [HU-Q-14](#hu-q-14) | Usar la web en los dispositivos previstos | 1 |
| [HU-Q-15](#hu-q-15) | Mantener capacidad al ampliar recursos | 2 |
| [HU-Q-16](#hu-q-16) | Reproducir la instalación | 1 |
| [HU-Q-17](#hu-q-17) | Consultar contenido educativo atribuible | 2 |
| [HU-Q-18](#hu-q-18) | Evaluar con datos de demostración aislados | 4 |
| [HU-Q-19](#hu-q-19) | Leer las vistas con diferentes tamaños de pantalla | 2 |
| [HU-Q-20](#hu-q-20) | Usar controles táctiles o con ratón | 1 |
| [HU-Q-21](#hu-q-21) | Cargar el ranking en el entorno de referencia | 1 |

## 1. Historias funcionales

<a name="hu-001"></a>

### HU-001 · Iniciar sesión

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como persona con cuenta activa, quiero iniciar sesión con mis credenciales para acceder a las funciones de mi perfil.  
**Trazabilidad.** [RF-029](07_ERS_V2_techmOS.md#rf-029), [RF-030](07_ERS_V2_techmOS.md#rf-030), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-001-ca-01"></a>
<a name="p-v2-15-00101"></a>

#### CA-01 · Acceso válido

**Escenario ideal**  
**Dada** una cuenta activa con una asignación vigente,  
**cuando** la persona envía sus credenciales válidas,  
**entonces** se inicia la sesión y la interfaz muestra las funciones de su perfil.  
**Verificación prevista.** Prueba · **P-V2-15-00101**.

<a name="hu-001-ca-02"></a>
<a name="p-v2-15-00102"></a>

#### CA-02 · Credenciales no admitidas

**Escenario excepcional o problemático**  
**Dada** una cuenta inexistente o credenciales erróneas,  
**cuando** la persona intenta ingresar,  
**entonces** no hay sesión y se muestra MSG-01 con el mismo contenido en ambos casos.  
**Verificación prevista.** Prueba · **P-V2-15-00102**.

**Tareas de implementación y verificación**

- **Diseño.** Delimitar el acceso inicial de cada perfil según la matriz de permisos.
- **Implementación.** Reutilizar el ingreso de V1 al incorporar las cuentas de participante y MSP.
- **Validaciones.** Comprobar que el ingreso inválido tenga una respuesta común y que el ámbito se compruebe al operar.
- **Pruebas.** Ejecutar el ingreso válido y las variantes de credenciales inválidas del caso.

<a name="hu-002"></a>

### HU-002 · Cerrar la sesión

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como persona autenticada, quiero salir de mi cuenta para proteger mis funciones de gestión después de usar el dispositivo.  
**Trazabilidad.** [RF-031](07_ERS_V2_techmOS.md#rf-031), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-002-ca-01"></a>
<a name="p-v2-15-00201"></a>

#### CA-01 · Cierre confirmado

**Escenario ideal**  
**Dada** una sesión válida,  
**cuando** se confirma el cierre,  
**entonces** la siguiente operación protegida con esa sesión se rechaza con MSG-02.  
**Verificación prevista.** Prueba · **P-V2-15-00201**.

<a name="hu-002-ca-02"></a>
<a name="p-v2-12-00202"></a>

#### CA-02 · Respuesta de cierre interrumpida

**Escenario excepcional o problemático**  
**Dada** una sesión abierta y un cierre cuya respuesta no se confirma,  
**cuando** la red se interrumpe,  
**entonces** la pantalla informa el estado incierto y permite comprobar o reintentar el cierre antes de afirmar que se cerró.  
**Verificación prevista.** Prueba · **P-V2-12-00202**.

**Tareas de implementación y verificación**

- **Diseño.** Definir cuándo la interfaz puede confirmar el cierre de sesión.
- **Implementación.** Vincular el cierre al estado de sesión mostrado y a las operaciones protegidas.
- **Validaciones.** Comprobar el rechazo con la sesión invalidada y la recuperación de un cierre sin respuesta.
- **Pruebas.** Reproducir el cierre ordinario y la pérdida de conexión durante su confirmación.

<a name="hu-003"></a>

### HU-003 · Actualizar la ubicación

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero ubicar mi huerto para mantener su referencia territorial y cartográfica.  
**Trazabilidad.** [RF-016](07_ERS_V2_techmOS.md#rf-016), [RF-017](07_ERS_V2_techmOS.md#rf-017), [RF-093](07_ERS_V2_techmOS.md#rf-093)

<a name="hu-003-ca-01"></a>
<a name="p-v2-03-00301"></a>

#### CA-01 · Ubicación guardada

**Escenario ideal**  
**Dado** un huerto asignado y posición válida,  
**cuando** el líder confirma el cambio,  
**entonces** la ficha privada conserva coordenadas y ámbito territorial, y aplica la nueva revisión según RV2-03.  
**Verificación prevista.** Prueba · **P-V2-03-00301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L58)

<a name="hu-003-ca-02"></a>
<a name="p-v2-03-00302"></a>

#### CA-02 · Coordenadas fuera de rango

**Escenario excepcional o problemático**  
**Dado** un huerto con ubicación previa,  
**cuando** se propone latitud 91 o longitud 181,  
**entonces** no se cambia la ubicación y se muestra MSG-06.  
**Verificación prevista.** Prueba · **P-V2-03-00302**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L84)

<a name="hu-003-ca-03"></a>
<a name="p-v2-02-00303"></a>

#### CA-03 · Cambio de ubicación validada

**Escenario excepcional o problemático**  
**Dado** un huerto publicado con posición revisada y visible,  
**cuando** el líder confirma otra posición válida,  
**entonces** el cambio queda en borrador y la ficha, marcador, 3D, galería y ranking del huerto quedan privados hasta una nueva revisión y publicación.  
**Verificación prevista.** Prueba · **P-V2-02-00303**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L97) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L28)

**Tareas de implementación y verificación**

- **Diseño.** Identificar qué datos de ubicación forman parte de la revisión del huerto.
- **Implementación.** Guardar la nueva posición e iniciar la revisión que corresponda si cambia una ubicación validada.
- **Validaciones.** Comprobar rangos, pertenencia al ámbito y retirada de las vistas públicas aplicables.
- **Pruebas.** Usar una ubicación válida, extremos fuera de rango y una posición publicada que cambia.

<a name="hu-004"></a>

### HU-004 · Actualizar las características del huerto

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero mantener los datos físicos del huerto para presentar su configuración y características reales.  
**Trazabilidad.** [RF-016](07_ERS_V2_techmOS.md#rf-016), [RF-017](07_ERS_V2_techmOS.md#rf-017)

<a name="hu-004-ca-01"></a>
<a name="p-v2-03-00401"></a>

#### CA-01 · Ficha válida

**Escenario ideal**  
**Dado** un huerto propio y datos válidos del diccionario,  
**cuando** se confirma la ficha,  
**entonces** los datos guardados se recuperan en la ficha privada del mismo huerto.  
**Verificación prevista.** Prueba · **P-V2-03-00401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L109)

<a name="hu-004-ca-02"></a>
<a name="p-v2-12-00402"></a>

#### CA-02 · Datos rechazados

**Escenario excepcional o problemático**  
**Dado** un huerto con ficha guardada,  
**cuando** se omite el nombre, se ingresa superficie negativa o se indican coordenadas fuera de rango,  
**entonces** el campo recibe MSG-04, MSG-05 o MSG-06 según la variante y la ficha anterior queda íntegra.  
**Verificación prevista.** Prueba · **P-V2-12-00402**.  
**Evidencia de CI** · [Java 1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L136) · [Java 2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L150)

**Tareas de implementación y verificación**

- **Diseño.** Revisar el diccionario de ficha y los campos que valida el MSP.
- **Implementación.** Actualizar los datos admitidos de la ficha manteniendo la revisión anterior consultable.
- **Validaciones.** Comprobar los errores por nombre, superficie y coordenadas con la ficha previa conservada.
- **Pruebas.** Probar una ficha completa y cada variante inválida por separado.

<a name="hu-005"></a>

### HU-005 · Publicar la ficha validada

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como líder autorizado, quiero habilitar la consulta pública de mi huerto revisado para dar a conocer el huerto y su progreso con la identificación correcta.  
**Trazabilidad.** [RF-004](07_ERS_V2_techmOS.md#rf-004), [RF-015](07_ERS_V2_techmOS.md#rf-015), [RF-142](07_ERS_V2_techmOS.md#rf-142)

<a name="hu-005-ca-01"></a>
<a name="p-v2-02-00501"></a>

#### CA-01 · Publicación habilitada

**Escenario ideal**  
**Dado** un huerto con revisión vigente validada, nombre y coordenadas válidos,  
**cuando** el líder confirma publicar,  
**entonces** la revisión aparece por ficha, mapa y consulta 3D, con las restricciones de visibilidad definidas.  
**Verificación prevista.** Prueba · **P-V2-02-00501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L201) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L28)

<a name="hu-005-ca-02"></a>
<a name="p-v2-03-00502"></a>

#### CA-02 · Ubicación ausente

**Escenario excepcional o problemático**  
**Dado** un huerto sin coordenadas publicables,  
**cuando** se solicita publicarlo,  
**entonces** se muestra MSG-21 y el huerto permanece privado.  
**Verificación prevista.** Prueba · **P-V2-03-00502**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L233)

<a name="hu-005-ca-03"></a>
<a name="p-v2-02-00503"></a>

#### CA-03 · Revisión institucional ausente

**Escenario excepcional o problemático**  
**Dado** un huerto con ubicación válida y sin validación vigente,  
**cuando** el líder solicita publicar,  
**entonces** se muestra MSG-32 y no se expone ficha, marcador ni ranking.  
**Verificación prevista.** Prueba · **P-V2-02-00503**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/huertos/HuertoGestionPruebaIntegracion.java#L219)

**Tareas de implementación y verificación**

- **Diseño.** Definir las transiciones entre validado, privado y publicado.
- **Implementación.** Conectar la confirmación del líder con las vistas públicas de la revisión aprobada.
- **Validaciones.** Comprobar que el estado público exija ubicación y validación de la versión vigente.
- **Pruebas.** Recorrer el acceso por ficha, mapa y 3D con y sin las precondiciones.

<a name="hu-006"></a>

### HU-006 · Seleccionar especies institucionales

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como líder autorizado, quiero vincular una ficha del MSP a mi huerto para publicar información educativa atribuida.  
**Trazabilidad.** [RF-021](07_ERS_V2_techmOS.md#rf-021), [RF-023](07_ERS_V2_techmOS.md#rf-023), [RF-118](07_ERS_V2_techmOS.md#rf-118), [RF-129](07_ERS_V2_techmOS.md#rf-129), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-006-ca-01"></a>
<a name="p-v2-05-00601"></a>

#### CA-01 · Ficha activa vinculada

**Escenario ideal**  
**Dada** una ficha institucional activa y un huerto asignado,  
**cuando** el líder selecciona esa ficha y confirma,  
**entonces** se crea el vínculo con su versión y referencia. Una foto propia es opcional.  
**Verificación prevista.** Prueba · **P-V2-05-00601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L66) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L42)

<a name="hu-006-ca-02"></a>
<a name="p-v2-05-00602"></a>

#### CA-02 · Ficha no disponible

**Escenario excepcional o problemático**  
**Dado** un código inexistente o una ficha inactiva,  
**cuando** se intenta incorporar,  
**entonces** se muestra MSG-36 y no se crea vínculo.  
**Verificación prevista.** Prueba · **P-V2-05-00602**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L80)

<a name="hu-006-ca-03"></a>
<a name="p-v2-05-00603"></a>

#### CA-03 · Cambio institucional rechazado

**Escenario excepcional o problemático**  
**Dada** una ficha vinculada,  
**cuando** el líder solicita modificar un dato educativo,  
**entonces** la ficha institucional queda igual y se informa MSG-28.  
**Verificación prevista.** Prueba · **P-V2-05-00603**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L92)

<a name="hu-006-ca-04"></a>
<a name="p-v2-05-00604"></a>

#### CA-04 · Registro heredado privado

**Escenario excepcional o problemático**  
**Dada** una ficha de V1 sin procedencia conciliada,  
**cuando** se consulta en público o se intenta registrar un cultivo nuevo con ella,  
**entonces** la ficha continúa disponible para la gestión permitida y queda excluida de la publicación y de nuevas asociaciones.  
**Verificación prevista.** Prueba · **P-V2-05-00604**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L103)

**Tareas de implementación y verificación**

- **Diseño.** Definir qué datos proceden del catálogo y qué pertenece al vínculo del huerto.
- **Implementación.** Incorporar el selector de fichas activas con su versión y fuente.
- **Validaciones.** Comprobar el rechazo de escritura local, la ficha inactiva y el registro heredado sin fuente.
- **Pruebas.** Probar una selección válida y las variantes inactiva, inexistente y con procedencia pendiente.

<a name="hu-007"></a>

### HU-007 · Gestionar la foto propia de una especie

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como líder autorizado, quiero actualizar la foto local de la especie vinculada para mostrar una imagen representativa de mi huerto.  
**Trazabilidad.** [RF-022](07_ERS_V2_techmOS.md#rf-022), [RF-023](07_ERS_V2_techmOS.md#rf-023), [RF-130](07_ERS_V2_techmOS.md#rf-130)

<a name="hu-007-ca-01"></a>
<a name="p-v2-05-00701"></a>

#### CA-01 · Foto sustituida

**Escenario ideal**  
**Dados** dos huertos que vinculan la misma especie,  
**cuando** su líder guarda una foto admitida en H1,  
**entonces** solo cambia la fotografía de H1, y la referencia institucional y H2 permanecen iguales.  
**Verificación prevista.** Prueba · **P-V2-05-00701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L115)

<a name="hu-007-ca-02"></a>
<a name="p-v2-07-00702"></a>

#### CA-02 · Foto no admitida

**Escenario excepcional o problemático**  
**Dada** una foto guardada de la especie, un PDF, una imagen dañada y dos JPEG válidos de 5 242 880 y 5 242 881 bytes,  
**cuando** el líder intenta sustituir la foto con cada archivo desde el mismo estado inicial,  
**entonces** se admite el JPEG de 5 242 880 bytes. En las otras variantes se muestra MSG-07 y se conserva la foto anterior y la procedencia de la ficha.  
**Verificación prevista.** Prueba · **P-V2-07-00702**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L128)

<a name="hu-007-ca-03"></a>
<a name="p-v2-15-00703"></a>

#### CA-03 · Fotografía de otro huerto

**Escenario excepcional o problemático**  
**Dado** un líder asignado a H1 y una foto de una ficha vinculada a H2,  
**cuando** el líder intenta sustituir la foto de H2,  
**entonces** se informa MSG-03, ambas fotos conservan su estado y el vínculo institucional permanece vigente.  
**Verificación prevista.** Prueba · **P-V2-15-00703**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L148)

**Tareas de implementación y verificación**

- **Diseño.** Delimitar la foto propia de cada vínculo y el límite de archivo.
- **Implementación.** Aplicar la sustitución de la foto al vínculo elegido por su líder.
- **Validaciones.** Comprobar formato, contenido, tamaño y pertenencia antes de aplicar el cambio.
- **Pruebas.** Probar las fronteras en bytes y la protección de la foto de otro huerto.

<a name="hu-008"></a>

### HU-008 · Registrar un cultivo

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero ubicar un cultivo de una especie en su zona para seguir sus actividades de manera individual.  
**Trazabilidad.** [RF-025](07_ERS_V2_techmOS.md#rf-025), [RF-027](07_ERS_V2_techmOS.md#rf-027), [RF-141](07_ERS_V2_techmOS.md#rf-141)

<a name="hu-008-ca-01"></a>
<a name="p-v2-04-00801"></a>

#### CA-01 · Cultivo independiente

**Escenario ideal**  
**Dada** una especie vinculada y una zona cultivable del huerto,  
**cuando** se registran dos cultivos de la misma especie,  
**entonces** cada uno tiene identidad, zona, fechas y estado inicial sembrado.  
**Verificación prevista.** Prueba · **P-V2-04-00801**.

<a name="hu-008-ca-02"></a>
<a name="p-v2-15-00802"></a>

#### CA-02 · Asociación ajena

**Escenario excepcional o problemático**  
**Dado** un cultivo y una zona o ficha de otro huerto,  
**cuando** se solicita su asociación,  
**entonces** se mantiene la asociación anterior y se informa el dato fuera de ámbito, con MSG-09 para la zona.  
**Verificación prevista.** Prueba · **P-V2-15-00802**.

<a name="hu-008-ca-03"></a>
<a name="p-v2-04-00803"></a>

#### CA-03 · Zona no cultivable

**Escenario excepcional o problemático**  
**Dada** una zona de bodega, camino o cerca,  
**cuando** se intenta registrar en ella un cultivo,  
**entonces** se muestra MSG-29 y no se registra el cultivo.  
**Verificación prevista.** Prueba · **P-V2-04-00803**.

**Tareas de implementación y verificación**

- **Diseño.** Definir la identidad del cultivo y las zonas que admiten siembra.
- **Implementación.** Registrar ocurrencias distintas de una misma especie en las zonas del huerto.
- **Validaciones.** Comprobar pertenencia y tipo de zona antes de asociar el cultivo.
- **Pruebas.** Probar dos cultivos de la misma especie, un vínculo ajeno y una zona de circulación.

<a name="hu-009"></a>

### HU-009 · Actualizar el estado de un cultivo

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero informar el estado observado de un cultivo para mostrar su avance a quienes consultan el huerto.  
**Trazabilidad.** [RF-026](07_ERS_V2_techmOS.md#rf-026), [RF-132](07_ERS_V2_techmOS.md#rf-132)

<a name="hu-009-ca-01"></a>
<a name="p-v2-04-00901"></a>

#### CA-01 · Estado guardado

**Escenario ideal**  
**Dados** dos cultivos de la misma especie,  
**cuando** se cambia el primero a en crecimiento,  
**entonces** solo el primero cambia de estado y fecha de actualización.  
**Verificación prevista.** Prueba · **P-V2-04-00901**.

<a name="hu-009-ca-02"></a>
<a name="p-v2-12-00902"></a>

#### CA-02 · Estado fuera de catálogo

**Escenario excepcional o problemático**  
**Dado** un cultivo con estado previo,  
**cuando** se presenta un valor fuera de RV2-05,  
**entonces** se muestra MSG-10 y se conserva el estado previo.  
**Verificación prevista.** Prueba · **P-V2-12-00902**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar el catálogo vigente de estados informados del cultivo.
- **Implementación.** Guardar el cambio de estado del cultivo seleccionado con su fecha.
- **Validaciones.** Comprobar que un estado inválido conserve el anterior y no altere cultivos vecinos.
- **Pruebas.** Cambiar uno de dos cultivos de referencia y presentar un estado fuera del catálogo.

<a name="hu-010"></a>

### HU-010 · Encontrar huertos en el mapa

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como visitante, quiero localizar los huertos publicados de Ecuador para decidir qué ficha abrir.  
**Trazabilidad.** [RF-001](07_ERS_V2_techmOS.md#rf-001), [RF-005](07_ERS_V2_techmOS.md#rf-005), [RF-006](07_ERS_V2_techmOS.md#rf-006), [RF-116](07_ERS_V2_techmOS.md#rf-116), [RC-I2-05](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-05), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09)

<a name="hu-010-ca-01"></a>
<a name="p-v2-03-01001"></a>

#### CA-01 · Marcadores visibles

**Escenario ideal**  
**Dados** dos huertos publicados con validación vigente y un huerto privado,  
**cuando** se abre el mapa,  
**entonces** aparecen dos marcadores identificados, asociados a las fichas correspondientes.  
**Verificación prevista.** Prueba · **P-V2-03-01001**.

<a name="hu-010-ca-02"></a>
<a name="p-v2-03-01002"></a>

#### CA-02 · Consulta vacía

**Escenario excepcional o problemático**  
**Dado que** el producto está disponible y no tiene huertos públicos,  
**cuando** se abre el mapa,  
**entonces** se muestra MSG-42 y no hay marcadores de huertos.  
**Verificación prevista.** Prueba · **P-V2-03-01002**.

<a name="hu-010-ca-03"></a>
<a name="p-v2-03-01003"></a>

#### CA-03 · Cartografía indisponible

**Escenario excepcional o problemático**  
**Dado que** las teselas no se pueden cargar y el producto sigue disponible,  
**cuando** se consulta la ubicación de los huertos,  
**entonces** MSG-43 informa el fallo y se pueden abrir fichas mediante la lista.  
**Verificación prevista.** Prueba · **P-V2-03-01003**.

<a name="hu-010-ca-04"></a>
<a name="p-v2-03-01004"></a>

#### CA-04 · Identidad visible

**Escenario ideal**  
**Dadas** las vistas de consulta y gestión de la aplicación,  
**cuando** se abre una de ellas,  
**entonces** su identidad visible y el título del navegador muestran el nombre de RF-116.  
**Verificación prevista.** Inspección · **P-V2-03-01004**.

<a name="hu-010-ca-05"></a>
<a name="p-v2-13-01005"></a>

#### CA-05 · Carga de la ruta del mapa

**Escenario ideal**  
**Dada** la compilación de producción en Q2 y caché vacía,  
**cuando** se abre el mapa sin solicitar 3D o videos,  
**entonces** se cargan solo los recursos propios de la ruta, se difieren la escena y los clips y la transferencia de JavaScript y CSS cumple RC-I2-05.  
**Verificación prevista.** Prueba · **P-V2-13-01005**.

**Tareas de implementación y verificación**

- **Diseño.** Definir la navegación entre listado, marcador y ficha con la identidad visible.
- **Implementación.** Representar huertos elegibles y conservar el acceso a fichas si fallan las teselas.
- **Validaciones.** Comprobar visibilidad, estado vacío y carga diferida del 3D.
- **Pruebas.** Ejecutar el mapa con huertos visibles, sin huertos y sin cartografía.

<a name="hu-011"></a>

### HU-011 · Consultar una ficha pública

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como visitante, quiero abrir la ficha de un huerto publicado para conocer su estructura y la procedencia de sus plantas.  
**Trazabilidad.** [RF-002](07_ERS_V2_techmOS.md#rf-002), [RF-003](07_ERS_V2_techmOS.md#rf-003), [RF-024](07_ERS_V2_techmOS.md#rf-024), [RF-109](07_ERS_V2_techmOS.md#rf-109), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-011-ca-01"></a>
<a name="p-v2-03-01101"></a>

#### CA-01 · Ficha del mismo huerto

**Escenario ideal**  
**Dado** un marcador para H1,  
**cuando** se abre su ficha,  
**entonces** aparecen los datos públicos del mismo H1 y los accesos a su escena, cultivos y fuentes.  
**Verificación prevista.** Prueba · **P-V2-03-01101**.

<a name="hu-011-ca-02"></a>
<a name="p-v2-15-01102"></a>

#### CA-02 · Huerto privado o inexistente

**Escenario excepcional o problemático**  
**Dado** un huerto privado y un identificador inexistente,  
**cuando** se intenta consultar ambos públicamente,  
**entonces** se obtiene MSG-14 en ambos casos y no se exponen datos ni archivos de gestión.  
**Verificación prevista.** Prueba · **P-V2-15-01102**.

<a name="hu-011-ca-03"></a>
<a name="p-v2-05-01103"></a>

#### CA-03 · Procedencia y dato ausente

**Escenario excepcional o problemático**  
**Dada** una ficha con fuente institucional y un dato de altitud ausente,  
**cuando** se abre esa ficha,  
**entonces** los datos autorizados muestran su referencia y la altitud indica MSG-41.  
**Verificación prevista.** Prueba · **P-V2-05-01103**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar la proyección de datos públicos de un huerto y sus fuentes.
- **Implementación.** Vincular el marcador a la ficha correcta y distinguir campos institucionales ausentes.
- **Validaciones.** Comprobar que las referencias privadas no expongan archivos ni datos de gestión.
- **Pruebas.** Comparar un huerto publicado, uno privado y otro inexistente.

<a name="hu-012"></a>

### HU-012 · Recorrer el huerto en 3D

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como visitante, quiero explorar el huerto virtual para ubicar sus tipos de zona y sus cultivos.  
**Trazabilidad.** [RF-007](07_ERS_V2_techmOS.md#rf-007), [RF-008](07_ERS_V2_techmOS.md#rf-008), [RF-010](07_ERS_V2_techmOS.md#rf-010), [RF-011](07_ERS_V2_techmOS.md#rf-011), [RF-050](07_ERS_V2_techmOS.md#rf-050), [RF-151](07_ERS_V2_techmOS.md#rf-151), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03), [RC-I2-07](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09)

<a name="hu-012-ca-01"></a>
<a name="p-v2-04-01201"></a>

#### CA-01 · Correspondencia con el croquis

**Escenario ideal**  
**Dados** dos huertos publicados con croquis, diseños y cercas diferentes,  
**cuando** se abren sus escenas,  
**entonces** cada escena muestra su tipo, cerca, partes presentes y cultivos correspondientes en las zonas asociadas.  
**Verificación prevista.** Demostración · **P-V2-04-01201**.

<a name="hu-012-ca-02"></a>
<a name="p-v2-04-01202"></a>

#### CA-02 · Controles del recorrido

**Escenario ideal**  
**Dado** un navegador admitido con la escena disponible,  
**cuando** se usa rotación, acercamiento, alejamiento y selección,  
**entonces** los controles responden y se puede identificar la zona seleccionada.  
**Verificación prevista.** Prueba · **P-V2-04-01202**.

<a name="hu-012-ca-03"></a>
<a name="p-v2-04-01203"></a>

#### CA-03 · Alternativa textual

**Escenario excepcional o problemático**  
**Dada** una ficha consultable y una escena que no carga,  
**cuando** se abre el recorrido,  
**entonces** se muestra MSG-13 y la persona consulta las zonas y cultivos en lista.  
**Verificación prevista.** Prueba · **P-V2-04-01203**.

<a name="hu-012-ca-04"></a>
<a name="p-v2-04-01204"></a>

#### CA-04 · Avance del huerto virtual

**Escenario ideal**  
**Dado** un huerto publicado con dos cultivos y un hito verificado de la campaña,  
**cuando** se rectifica la verificación del hito,  
**entonces** el recorrido conserva los cultivos visibles y refleja los hitos que siguen siendo públicos. Las fotos privadas mantienen su visibilidad restringida.  
**Verificación prevista.** Prueba · **P-V2-04-01204**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar controles, representación del croquis y alternativa textual.
- **Implementación.** Asociar las zonas visibles a los cultivos y hitos públicos correspondientes.
- **Validaciones.** Comprobar la alternativa de consulta cuando la escena no carga.
- **Pruebas.** Usar dos croquis y un fallo simulado de escena con la ficha disponible.

<a name="hu-013"></a>

### HU-013 · Consultar los cultivos de una zona

**Prioridad.** Media. **Paquete.** I2-03.  
**Historia.** Como visitante, quiero consultar los cultivos de la zona seleccionada para ubicarlos dentro del huerto virtual.  
**Trazabilidad.** [RF-009](07_ERS_V2_techmOS.md#rf-009), [RF-131](07_ERS_V2_techmOS.md#rf-131), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03)

<a name="hu-013-ca-01"></a>
<a name="p-v2-04-01301"></a>

#### CA-01 · Zona seleccionada

**Escenario ideal**  
**Dada** una escena con cultivos distintos en Z1 y Z2,  
**cuando** se selecciona Z1,  
**entonces** se presentan sus especies, estados y fechas sin datos de Z2.  
**Verificación prevista.** Prueba · **P-V2-04-01301**.

<a name="hu-013-ca-02"></a>
<a name="p-v2-04-01302"></a>

#### CA-02 · Zona vacía

**Escenario excepcional o problemático**  
**Dada** una zona cultivable publicada sin cultivos,  
**cuando** se selecciona esa zona,  
**entonces** aparece MSG-22 y la lista de cultivos está vacía.  
**Verificación prevista.** Prueba · **P-V2-04-01302**.

**Tareas de implementación y verificación**

- **Diseño.** Delimitar los datos de cultivo que aparecen al seleccionar una zona.
- **Implementación.** Recuperar su lista de especies, fechas y estados desde la escena.
- **Validaciones.** Comprobar que la consulta de una zona vacía muestre MSG-22.
- **Pruebas.** Comparar dos zonas pobladas y una zona sin cultivos.

<a name="hu-014"></a>

### HU-014 · Registrar una siembra

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero registrar una siembra con su evidencia para sustentar la evaluación de la práctica.  
**Trazabilidad.** [RF-037](07_ERS_V2_techmOS.md#rf-037), [RF-038](07_ERS_V2_techmOS.md#rf-038), [RF-039](07_ERS_V2_techmOS.md#rf-039), [RF-040](07_ERS_V2_techmOS.md#rf-040), [RF-049](07_ERS_V2_techmOS.md#rf-049), [RF-097](07_ERS_V2_techmOS.md#rf-097), [RF-098](07_ERS_V2_techmOS.md#rf-098), [RF-119](07_ERS_V2_techmOS.md#rf-119), [RF-134](07_ERS_V2_techmOS.md#rf-134), [RF-140](07_ERS_V2_techmOS.md#rf-140), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14)

<a name="hu-014-ca-01"></a>
<a name="p-v2-06-01401"></a>

#### CA-01 · Siembra válida

**Escenario ideal**  
**Dado** un cultivo propio, fecha real, técnica, datos de ritual declarado y foto válida,  
**cuando** se confirma el formulario,  
**entonces** se conserva una siembra con autor, fecha de registro, datos de etapa y evidencia recuperable.  
**Verificación prevista.** Prueba · **P-V2-06-01401**.

<a name="hu-014-ca-02"></a>
<a name="p-v2-07-01402"></a>

#### CA-02 · Reenvío idéntico

**Escenario excepcional o problemático**  
**Dada** una siembra confirmada,  
**cuando** el líder reenvía los mismos datos de esa operación, también en simultáneo,  
**entonces** recupera el mismo resultado y queda una sola actividad con su evidencia.  
**Verificación prevista.** Prueba · **P-V2-07-01402**.

<a name="hu-014-ca-03"></a>
<a name="p-v2-07-01403"></a>

#### CA-03 · Archivo inválido

**Escenario excepcional o problemático**  
**Dado** un formulario con datos de siembra válidos,  
**cuando** se adjunta un PDF, una imagen dañada o una imagen de 5 242 881 bytes en variantes separadas,  
**entonces** se muestra MSG-07 junto a la foto, los demás datos válidos quedan disponibles y no aparece una siembra nueva. Una imagen válida de 5 242 880 bytes se admite en la variante de frontera.  
**Verificación prevista.** Prueba · **P-V2-07-01403**.

<a name="hu-014-ca-04"></a>
<a name="p-v2-06-01404"></a>

#### CA-04 · Hecho futuro

**Escenario excepcional o problemático**  
**Dado** un reloj y una zona del huerto definidos,  
**cuando** se indica una hora posterior al instante actual,  
**entonces** se muestra MSG-08 y no cambia la bitácora.  
**Verificación prevista.** Prueba · **P-V2-06-01404**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L202)

<a name="hu-014-ca-05"></a>
<a name="p-v2-15-01405"></a>

#### CA-05 · Cultivo ajeno

**Escenario excepcional o problemático**  
**Dado** un líder de H1 y un cultivo vigente de H2,  
**cuando** se intenta registrar la siembra sobre H2,  
**entonces** se muestra MSG-19 y ningún huerto gana una actividad por ese intento.  
**Verificación prevista.** Prueba · **P-V2-15-01405**.

<a name="hu-014-ca-06"></a>
<a name="p-v2-07-01406"></a>

#### CA-06 · Fallo de guardado

**Escenario excepcional o problemático**  
**Dada** una siembra con datos y foto válidos,  
**cuando** falla el guardado de la foto o de los datos de la actividad,  
**entonces** se informa el fallo confirmado con MSG-11 o MSG-27 y no queda registro parcial ni puntaje.  
**Verificación prevista.** Prueba · **P-V2-07-01406**.

<a name="hu-014-ca-07"></a>
<a name="p-v2-12-01407"></a>

#### CA-07 · Respuesta incierta

**Escenario excepcional o problemático**  
**Dada** una siembra conservada cuya respuesta se pierde por corte de red,  
**cuando** se reabre su estado o se reintenta el mismo envío,  
**entonces** MSG-44 identifica la incertidumbre hasta recuperar el resultado. La bitácora conserva una siembra y un solo efecto.  
**Verificación prevista.** Prueba · **P-V2-12-01407**.

<a name="hu-014-ca-08"></a>
<a name="p-v2-07-01408"></a>

#### CA-08 · Clave con contenido distinto

**Escenario excepcional o problemático**  
**Dada** una operación con resultado confirmado,  
**cuando** se reenvía cambiando la fecha o foto de esa operación,  
**entonces** aparece MSG-24 y permanecen el hecho original y su resultado.  
**Verificación prevista.** Prueba · **P-V2-07-01408**.

<a name="hu-014-ca-09"></a>
<a name="p-v2-07-01409"></a>

#### CA-09 · Registro nuevo legítimo

**Escenario ideal**  
**Dada** una siembra válida ya confirmada,  
**cuando** se inicia y confirma otra operación válida con especie y fecha coincidentes,  
**entonces** se registran dos actividades identificables.  
**Verificación prevista.** Prueba · **P-V2-07-01409**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar los datos de siembra, el archivo exigido y la identidad del envío.
- **Implementación.** Guardar el hecho, la foto y su revisión como una operación indivisible.
- **Validaciones.** Comprobar ámbito, fecha, archivo, reenvío y recuperación de un fallo parcial.
- **Pruebas.** Probar siembra válida, reintento simultáneo, corte de respuesta y nuevo envío legítimo.

<a name="hu-015"></a>

### HU-015 · Consultar la condición lunar

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero interpretar la regla de una actividad para entender qué está conforme, pendiente o fuera de la regla.  
**Trazabilidad.** [RF-044](07_ERS_V2_techmOS.md#rf-044), [RF-045](07_ERS_V2_techmOS.md#rf-045), [RF-046](07_ERS_V2_techmOS.md#rf-046), [RF-047](07_ERS_V2_techmOS.md#rf-047), [RF-101](07_ERS_V2_techmOS.md#rf-101), [RF-133](07_ERS_V2_techmOS.md#rf-133), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-015-ca-01"></a>
<a name="p-v2-06-01501"></a>

#### CA-01 · Instante de la fase

**Escenario excepcional o problemático**  
**Dado** un caso de referencia con frontera y datos continental y Galápagos,  
**cuando** se calcula la fase con el instante de cada hecho,  
**entonces** el resultado usa la zona de cada huerto y distingue el instante previo, el límite y el posterior según la convención de D-05.  
**Verificación prevista.** Prueba · **P-V2-06-01501**.

<a name="hu-015-ca-02"></a>
<a name="p-v2-06-01502"></a>

#### CA-02 · Resultado de la siembra

**Escenario excepcional o problemático**  
**Dadas** tres siembras válidas con fase creciente, menguante y fase no calculable, respectivamente,  
**cuando** el líder consulta sus evaluaciones,  
**entonces** la primera indica conforme con MSG-15, la segunda no conforme con MSG-16 y la tercera pendiente con MSG-17. Cada una muestra fuente y versión.  
**Verificación prevista.** Prueba · **P-V2-06-01502**.

<a name="hu-015-ca-03"></a>
<a name="p-v2-06-01503"></a>

#### CA-03 · Espera observada

**Escenario ideal**  
**Dada** una siembra y su preparación vinculada a la misma zona,  
**cuando** se comparan los intervalos de 14, 15 y 16 días calendario según las fechas locales del huerto,  
**entonces** se muestra el intervalo con su fuente y versión. El de 14 días queda no conforme y los de 15 y 16 quedan conformes.  
**Verificación prevista.** Prueba · **P-V2-06-01503**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L167) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ciclo.spec.ts#L22)

<a name="hu-015-ca-04"></a>
<a name="p-v2-06-01504"></a>

#### CA-04 · Hecho no conforme

**Escenario excepcional o problemático**  
**Dado** un hecho válido con condición no conforme, pendiente o no aplicable,  
**cuando** se confirma el registro,  
**entonces** el hecho se conserva con su resultado y el juego evalúa por separado si reúne sus condiciones.  
**Verificación prevista.** Prueba · **P-V2-06-01504**.

<a name="hu-015-ca-05"></a>
<a name="p-v2-06-01505"></a>

#### CA-05 · Etapa sin regla lunar

**Escenario excepcional o problemático**  
**Dado** un cuidado válido registrado en el calendario del huerto,  
**cuando** el líder consulta la evaluación,  
**entonces** la condición lunar figura no aplica aunque haya una fase calculable.  
**Verificación prevista.** Prueba · **P-V2-06-01505**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L190)

**Tareas de implementación y verificación**

- **Diseño.** Definir la entrada local al cálculo astronómico y los resultados de cada regla.
- **Implementación.** Mostrar fase, regla, fuente y resultado de la evaluación de la labor.
- **Validaciones.** Distinguir fase ausente, condición desfavorable y etapa sin regla.
- **Pruebas.** Probar límites horario-luna en continente y Galápagos y el intervalo entre preparación y siembra.

<a name="hu-016"></a>

### HU-016 · Corregir una actividad

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero corregir un hecho que documenté para mantener la versión vigente y el historial explicable.  
**Trazabilidad.** [RF-032](07_ERS_V2_techmOS.md#rf-032), [RF-038](07_ERS_V2_techmOS.md#rf-038), [RF-039](07_ERS_V2_techmOS.md#rf-039), [RF-042](07_ERS_V2_techmOS.md#rf-042), [RF-043](07_ERS_V2_techmOS.md#rf-043), [RF-046](07_ERS_V2_techmOS.md#rf-046), [RF-097](07_ERS_V2_techmOS.md#rf-097), [RF-120](07_ERS_V2_techmOS.md#rf-120), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14)

<a name="hu-016-ca-01"></a>
<a name="p-v2-07-01601"></a>

#### CA-01 · Revisión nueva

**Escenario ideal**  
**Dada** una actividad vigente de un huerto propio,  
**cuando** se corrige con motivo, datos y evidencia admitidos,  
**entonces** se conserva la revisión anterior y se identifica la nueva con motivo, fecha y autor.  
**Verificación prevista.** Prueba · **P-V2-07-01601**.

<a name="hu-016-ca-02"></a>
<a name="p-v2-07-01602"></a>

#### CA-02 · Motivo ausente

**Escenario excepcional o problemático**  
**Dada** una actividad vigente,  
**cuando** se confirma una corrección sin motivo,  
**entonces** se muestra MSG-12 y sigue vigente la revisión anterior.  
**Verificación prevista.** Prueba · **P-V2-07-01602**.

<a name="hu-016-ca-03"></a>
<a name="p-v2-15-01603"></a>

#### CA-03 · Corrección sin permiso

**Escenario excepcional o problemático**  
**Dado** un líder de H1 y una actividad de H2,  
**cuando** se intenta corregir la actividad de H2,  
**entonces** se rechaza el cambio y se conservan su revisión, evaluación y reconocimientos.  
**Verificación prevista.** Prueba · **P-V2-15-01603**.

<a name="hu-016-ca-04"></a>
<a name="p-v2-07-01604"></a>

#### CA-04 · Foto inválida en la corrección

**Escenario excepcional o problemático**  
**Dada** una actividad con evidencia vigente,  
**cuando** se intenta corregir con foto no admitida,  
**entonces** se aplica MSG-07 y permanecen revisión y evaluación previas.  
**Verificación prevista.** Prueba · **P-V2-07-01604**.

<a name="hu-016-ca-05"></a>
<a name="p-v2-06-01605"></a>

#### CA-05 · Fecha futura en una corrección

**Escenario excepcional o problemático**  
**Dada** una actividad de un huerto con zona identificada,  
**cuando** se corrige con instante posterior al reloj de referencia,  
**entonces** se muestra MSG-08 y se conserva la versión vigente.  
**Verificación prevista.** Prueba · **P-V2-06-01605**.

<a name="hu-016-ca-06"></a>
<a name="p-v2-07-01606"></a>

#### CA-06 · Versión superada

**Escenario excepcional o problemático**  
**Dado que** dos personas autorizadas abren la misma revisión,  
**cuando** se confirma un cambio y luego se intenta otro sobre la revisión anterior,  
**entonces** se muestra MSG-25 para siembra o MSG-50 para otro hecho y se conserva el primer cambio.  
**Verificación prevista.** Prueba · **P-V2-07-01606**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L223)

<a name="hu-016-ca-07"></a>
<a name="p-v2-07-01607"></a>

#### CA-07 · Controles afectados

**Escenario excepcional o problemático**  
**Dada** una actividad vigente con una foto comprobada y otros controles aprobados,  
**cuando** el líder sustituye la foto mediante una corrección,  
**entonces** el ítem que revisa la foto queda pendiente, se conserva el historial y se mantienen los controles independientes. El respaldo anterior deja de habilitar el puntaje que dependía de esa evidencia.  
**Verificación prevista.** Prueba · **P-V2-07-01607**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L280)

<a name="hu-016-ca-08"></a>
<a name="p-v2-07-01608"></a>

#### CA-08 · Recuperación de una revisión confirmada

**Escenario excepcional o problemático**  
**Dada** una corrección guardada con respuesta interrumpida,  
**cuando** se reenvía esa operación,  
**entonces** se recupera la misma revisión y se conserva un único evento de corrección.  
**Verificación prevista.** Prueba · **P-V2-07-01608**.

**Tareas de implementación y verificación**

- **Diseño.** Separar el dato corregible, la evidencia y los controles que dependen de ambos.
- **Implementación.** Conservar la revisión previa y reevaluar las condiciones que cambian.
- **Validaciones.** Comprobar permisos, motivo, revisiones obsoletas, archivo y reenvío.
- **Pruebas.** Probar una corrección completa, una foto sustituida y una confirmación concurrente.

<a name="hu-017"></a>

### HU-017 · Consultar la bitácora

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero consultar el historial de mi huerto para entender el avance documentado.  
**Trazabilidad.** [RF-041](07_ERS_V2_techmOS.md#rf-041), [RF-121](07_ERS_V2_techmOS.md#rf-121)

<a name="hu-017-ca-01"></a>
<a name="p-v2-08-01701"></a>

#### CA-01 · Detalle cronológico

**Escenario ideal**  
**Dadas** tres actividades de dos fechas en un huerto propio,  
**cuando** se consulta la bitácora,  
**entonces** se presentan por fecha del hecho, con fecha de registro y acceso al detalle autorizado.  
**Verificación prevista.** Prueba · **P-V2-08-01701**.

<a name="hu-017-ca-02"></a>
<a name="p-v2-07-01702"></a>

#### CA-02 · Historial permitido

**Escenario ideal**  
**Dada** una actividad corregida y una siembra sin correcciones,  
**cuando** se consulta su historial autorizado,  
**entonces** la primera muestra revisión vigente y anteriores con actor, fecha, motivo y respaldo. La siembra sin cambios muestra MSG-23.  
**Verificación prevista.** Prueba · **P-V2-07-01702**.

**Tareas de implementación y verificación**

- **Diseño.** Definir el orden por momento del hecho y el alcance del historial.
- **Implementación.** Presentar las revisiones autorizadas y el acceso al respaldo vigente.
- **Validaciones.** Comprobar que el historial distinga la fecha de ocurrencia de la de registro.
- **Pruebas.** Probar fechas cruzadas, una actividad corregida y una siembra sin correcciones.

<a name="hu-018"></a>

### HU-018 · Consultar Documentación lunar

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero consultar el reto Documentación lunar para conocer la vigencia de la insignia de mi comunidad.  
**Trazabilidad.** [RF-066](07_ERS_V2_techmOS.md#rf-066), [RF-067](07_ERS_V2_techmOS.md#rf-067), [RF-068](07_ERS_V2_techmOS.md#rf-068), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13)

<a name="hu-018-ca-01"></a>
<a name="p-v2-10-01801"></a>

#### CA-01 · Una insignia por comunidad

**Escenario ideal**  
**Dadas** dos siembras elegibles de huertos publicados de una comunidad,  
**cuando** se consulta el reto,  
**entonces** se muestran su propósito y condiciones y una sola insignia sustentada en una siembra vigente pública.  
**Verificación prevista.** Prueba · **P-V2-10-01801**.

<a name="hu-018-ca-02"></a>
<a name="p-v2-10-01802"></a>

#### CA-02 · Elegibilidad rectificada

**Escenario excepcional o problemático**  
**Dada** una insignia con una única siembra elegible,  
**cuando** una corrección deja sin sustento esa siembra,  
**entonces** se retira la insignia. Si otra siembra elegible permanece, la insignia se conserva y se muestra su sustento autorizado.  
**Verificación prevista.** Prueba · **P-V2-10-01802**.

<a name="hu-018-ca-03"></a>
<a name="p-v2-15-01803"></a>

#### CA-03 · Respaldo privado

**Escenario excepcional o problemático**  
**Dada** una siembra elegible a efectos lunares en un huerto privado, sin otras siembras elegibles,  
**cuando** se consulta la insignia pública,  
**entonces** no aparece una insignia basada en esa siembra ni se revela su huerto.  
**Verificación prevista.** Prueba · **P-V2-15-01803**.

<a name="hu-018-ca-04"></a>
<a name="p-v2-10-01804"></a>

#### CA-04 · Sin siembras elegibles

**Escenario excepcional o problemático**  
**Dada** una comunidad sin siembras vigentes conformes con foto en un huerto publicado,  
**cuando** el líder consulta Documentación lunar,  
**entonces** no se concede insignia y se muestra MSG-18.  
**Verificación prevista.** Prueba · **P-V2-10-01804**.

**Tareas de implementación y verificación**

- **Diseño.** Ubicar la regla heredada de elegibilidad y su unidad por comunidad.
- **Implementación.** Mostrar la insignia de Documentación lunar y su respaldo permitido.
- **Validaciones.** Comprobar que cambios de visibilidad o conformidad ajusten el resultado.
- **Pruebas.** Probar comunidad con dos siembras, con huerto privado y sin siembra elegible.

<a name="hu-019"></a>

### HU-019 · Consultar el calendario lunar

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como visitante, quiero ver fases y labores de referencia para planificar una actividad informada.  
**Trazabilidad.** [RF-084](07_ERS_V2_techmOS.md#rf-084), [RF-117](07_ERS_V2_techmOS.md#rf-117)

<a name="hu-019-ca-01"></a>
<a name="p-v2-08-01901"></a>

#### CA-01 · Período predeterminado

**Escenario ideal**  
**Dado** el reloj de referencia y el calendario de V1 incluidos en la regresión,  
**cuando** se abre sin filtro,  
**entonces** se muestran los próximos 30 días con eventos, fases al mediodía continental y zona horaria identificada.  
**Verificación prevista.** Prueba · **P-V2-08-01901**.

<a name="hu-019-ca-02"></a>
<a name="p-v2-08-01902"></a>

#### CA-02 · Límite del calendario

**Escenario excepcional o problemático**  
**Dadas** las fechas mínima y máxima de doce meses calculadas para el reloj de prueba,  
**cuando** se consulta dentro y luego un día fuera de cada extremo,  
**entonces** las fechas del rango se admiten y cada fecha fuera de él devuelve MSG-20 con los límites reales.  
**Verificación prevista.** Prueba · **P-V2-08-01902**.

**Tareas de implementación y verificación**

- **Diseño.** Definir la ventana, los eventos y la zona mostrada por el calendario.
- **Implementación.** Presentar las fechas de referencia con el período inicial de V1.
- **Validaciones.** Comprobar la admisión de ambos extremos y el rechazo al salir del intervalo.
- **Pruebas.** Verificar los 30 días iniciales y utilizar casos de frontera con reloj controlado.

<a name="hu-020"></a>

### HU-020 · Filtrar el calendario por actividad

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como visitante, quiero resaltar las fechas recomendadas para una labor para consultar una práctica específica.  
**Trazabilidad.** [RF-085](07_ERS_V2_techmOS.md#rf-085)

<a name="hu-020-ca-01"></a>
<a name="p-v2-08-02001"></a>

#### CA-01 · Elección y retiro del filtro

**Escenario ideal**  
**Dado que** el calendario muestra siembra y cosecha de raíces como opciones,  
**cuando** la persona elige cada opción y retira el filtro,  
**entonces** el resaltado sigue la práctica elegida y se quita al retirar el filtro.  
**Verificación prevista.** Prueba · **P-V2-08-02001**.

<a name="hu-020-ca-02"></a>
<a name="p-v2-08-02002"></a>

#### CA-02 · Última elección vigente

**Escenario excepcional o problemático**  
**Dadas** dos selecciones seguidas con respuestas recibidas en orden inverso,  
**cuando** llega después la respuesta de la primera selección,  
**entonces** el calendario conserva el resaltado de la última elección.  
**Verificación prevista.** Prueba · **P-V2-08-02002**.

**Tareas de implementación y verificación**

- **Diseño.** Definir el comportamiento del filtro y el regreso a la vista sin selección.
- **Implementación.** Sincronizar el resaltado con la última preferencia del visitante.
- **Validaciones.** Comprobar que la respuesta anterior pierda vigencia al cambiar el filtro.
- **Pruebas.** Probar siembra, cosecha de raíces, retiro y orden inverso de respuestas.

<a name="hu-021"></a>

### HU-021 · Registrar una cuenta de participante

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como persona interesada, quiero crear mi cuenta con las aceptaciones requeridas para participar con permisos definidos.  
**Trazabilidad.** [RF-087](07_ERS_V2_techmOS.md#rf-087), [RF-088](07_ERS_V2_techmOS.md#rf-088), [RF-089](07_ERS_V2_techmOS.md#rf-089), [RF-125](07_ERS_V2_techmOS.md#rf-125), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08)

<a name="hu-021-ca-01"></a>
<a name="p-v2-01-02101"></a>

#### CA-01 · Alta del perfil normal

**Escenario ideal**  
**Dados** datos válidos y los tres textos consultables con casillas desmarcadas inicialmente,  
**cuando** la persona acepta cada texto y confirma el registro,  
**entonces** se crea una cuenta de participante sin facultades administrativas.  
**Verificación prevista.** Prueba · **P-V2-01-02101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/IdentidadPruebaIntegracion.java#L47) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/identidad-comunidad.spec.ts#L22)

<a name="hu-021-ca-02"></a>
<a name="p-v2-01-02102"></a>

#### CA-02 · Evidencia de las aceptaciones

**Escenario ideal**  
**Dados** tres textos vigentes con versiones diferenciadas,  
**cuando** se confirma un alta válida,  
**entonces** se recuperan tres constancias separadas de cuenta, documento, versión e instante.  
**Verificación prevista.** Prueba · **P-V2-01-02102**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/IdentidadPruebaIntegracion.java#L67)

<a name="hu-021-ca-03"></a>
<a name="p-v2-01-02103"></a>

#### CA-03 · Aceptación ausente

**Escenario excepcional o problemático**  
**Dado que** las variantes omiten términos, tratamiento de datos o reglas del foro, una a la vez,  
**cuando** se intenta confirmar el alta,  
**entonces** MSG-30 identifica el documento faltante y no se crean cuenta ni aceptaciones parciales.  
**Verificación prevista.** Prueba · **P-V2-01-02103**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/IdentidadPruebaIntegracion.java#L87) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/identidad-comunidad.spec.ts#L22)

<a name="hu-021-ca-04"></a>
<a name="p-v2-01-02104"></a>

#### CA-04 · Nueva versión exigida

**Escenario excepcional o problemático**  
**Dado que** una cuenta aceptó una versión que requiere renovación según D-07.4,  
**cuando** el participante intenta usar la función afectada,  
**entonces** MSG-45 permite consultar la versión vigente. La función sigue restringida hasta registrar su nueva aceptación.  
**Verificación prevista.** Prueba · **P-V2-01-02104**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/IdentidadPruebaIntegracion.java#L108)

**Tareas de implementación y verificación**

- **Diseño.** Identificar los tres textos requeridos y sus identificadores de versión.
- **Implementación.** Registrar la cuenta normal y las aceptaciones individuales.
- **Validaciones.** Comprobar la ausencia de registros parciales y la exigencia de reaceptación aplicable.
- **Pruebas.** Probar alta válida, omisión de cada texto y renovación de uno solo.

<a name="hu-022"></a>

### HU-022 · Registrar la autorización de un líder

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como representante del MSP, quiero registrar la autorización de la persona elegida por la comunidad para habilitar su gestión durante la vigencia y en el ámbito asignado.  
**Trazabilidad.** [RF-033](07_ERS_V2_techmOS.md#rf-033), [RF-034](07_ERS_V2_techmOS.md#rf-034), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-022-ca-01"></a>
<a name="p-v2-02-02201"></a>

#### CA-01 · Autorización registrada

**Escenario ideal**  
**Dada** una persona elegida por su comunidad, una referencia de autorización y un representante facultado,  
**cuando** el representante registra ámbito y vigencia,  
**entonces** la asignación identifica a la persona, huerto o ámbito, referencia, vigencia y actor.  
**Verificación prevista.** Prueba · **P-V2-02-02201**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/AutorizacionLiderPruebaIntegracion.java#L30)

<a name="hu-022-ca-02"></a>
<a name="p-v2-02-02202"></a>

#### CA-02 · Vigencia finalizada

**Escenario excepcional o problemático**  
**Dada** una asignación con fin de vigencia y una sesión abierta,  
**cuando** el líder intenta operar después del fin,  
**entonces** la asignación no habilita la operación y los registros anteriores conservan su actor.  
**Verificación prevista.** Prueba · **P-V2-02-02202**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/AutorizacionLiderPruebaIntegracion.java#L58)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la referencia, el ámbito y la vigencia de la autorización MSP.
- **Implementación.** Registrar la asignación de la persona elegida por su comunidad.
- **Validaciones.** Comprobar la actuación del representante en su territorio y el fin de vigencia.
- **Pruebas.** Probar autorización válida y una sesión abierta al vencer la asignación.

<a name="hu-023"></a>

### HU-023 · Registrar una comunidad y su huerto inicial

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como líder con facultad de alta, quiero registrar una comunidad con su primer huerto para identificar el ámbito que represento.  
**Trazabilidad.** [RF-013](07_ERS_V2_techmOS.md#rf-013)

<a name="hu-023-ca-01"></a>
<a name="p-v2-01-02301"></a>

#### CA-01 · Alta vinculada

**Escenario ideal**  
**Dado** un líder con facultad de alta en el ámbito acordado,  
**cuando** registra la comunidad y su huerto,  
**entonces** quedan identificados por separado, vinculados y con huerto en borrador. Registrar otro huerto autorizado conserva ambos vínculos.  
**Verificación prevista.** Prueba · **P-V2-01-02301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L44)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el permiso de alta inicial de comunidad y de huerto en D-07.3.
- **Implementación.** Identificar y vincular la comunidad y su huerto en borrador.
- **Validaciones.** Comprobar que un segundo huerto propio conserve los dos vínculos autorizados.
- **Pruebas.** Probar el alta inicial y su asociación posterior con otro huerto.

<a name="hu-024"></a>

### HU-024 · Registrar integrantes

**Prioridad.** Media. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero registrar a una persona de mi comunidad para atribuirle actividades aunque todavía carezca de cuenta.  
**Trazabilidad.** [RF-018](07_ERS_V2_techmOS.md#rf-018)

<a name="hu-024-ca-01"></a>
<a name="p-v2-01-02401"></a>

#### CA-01 · Integrante sin cuenta

**Escenario ideal**  
**Dado** un huerto de demostración con su líder,  
**cuando** registra a una persona de la comunidad con los datos acordados,  
**entonces** el integrante queda vinculado sin cuenta de acceso.  
**Verificación prevista.** Prueba · **P-V2-01-02401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L92)

**Tareas de implementación y verificación**

- **Diseño.** Separar la ficha de integrante de su cuenta de acceso.
- **Implementación.** Registrar integrantes de una comunidad aunque todavía carezcan de cuenta.
- **Validaciones.** Comprobar el ámbito de alta y los datos de integrante aprobados para el piloto.
- **Pruebas.** Preparar una comunidad con altas con y sin cuenta vinculada.

<a name="hu-025"></a>

### HU-025 · Configurar la distribución del huerto

**Prioridad.** Alta. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero indicar las partes y posiciones de mi croquis para mostrar una escena que represente la estructura registrada.  
**Trazabilidad.** [RF-011](07_ERS_V2_techmOS.md#rf-011), [RF-012](07_ERS_V2_techmOS.md#rf-012)

<a name="hu-025-ca-01"></a>
<a name="p-v2-04-02501"></a>

#### CA-01 · Nueva configuración

**Escenario ideal**  
**Dado** un líder de un huerto con croquis y tipos disponibles,  
**cuando** guarda el tipo, la cerca y las partes válidas mediante el configurador,  
**entonces** se conserva una versión que representa las partes y deja sin cambios las asociaciones de zonas mantenidas.  
**Verificación prevista.** Prueba · **P-V2-04-02501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L120)

<a name="hu-025-ca-02"></a>
<a name="p-v2-04-02502"></a>

#### CA-02 · Zona referenciada

**Escenario excepcional o problemático**  
**Dada** una zona con cultivo relacionado,  
**cuando** se intenta retirar sin reasignar,  
**entonces** aparece MSG-31 y la configuración anterior permanece. Tras reasignar a una zona propia cultivable puede guardarse la retirada.  
**Verificación prevista.** Prueba · **P-V2-04-02502**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L149) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L104)

**Tareas de implementación y verificación**

- **Diseño.** Identificar en el croquis tipos, cerca, partes y zonas que se deben conservar.
- **Implementación.** Guardar una versión configurable del huerto a partir de sus partes.
- **Validaciones.** Impedir que una zona con referencias se retire sin reasignar sus cultivos.
- **Pruebas.** Probar un croquis nuevo y la retirada de una zona con reasignación.

<a name="hu-026"></a>

### HU-026 · Consultar un expediente institucional

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero consultar el expediente de mi ámbito para obtener los datos pertinentes para evaluarlo.  
**Trazabilidad.** [RF-032](07_ERS_V2_techmOS.md#rf-032), [RF-036](07_ERS_V2_techmOS.md#rf-036), [RF-150](07_ERS_V2_techmOS.md#rf-150), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16)

<a name="hu-026-ca-01"></a>
<a name="p-v2-02-02601"></a>

#### CA-01 · Expediente en ámbito

**Escenario ideal**  
**Dado** un representante facultado para el territorio de H1 y no para H2,  
**cuando** consulta ambos expedientes,  
**entonces** ve datos y adjuntos pertinentes de H1, se registra el acceso y el expediente de H2 queda restringido.  
**Verificación prevista.** Prueba · **P-V2-02-02601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L241)

<a name="hu-026-ca-02"></a>
<a name="p-v2-02-02602"></a>

#### CA-02 · Resultado del reenvío para revisión de hitos

**Escenario ideal**  
**Dado** un respaldo vigente reportado de un huerto asignado a un ámbito,  
**cuando** el representante de ese ámbito abre su bandeja,  
**entonces** se muestra el respaldo pendiente con las revisiones de sus actividades y del checklist.  
**Verificación prevista.** Prueba · **P-V2-02-02602**.

**Tareas de implementación y verificación**

- **Diseño.** Definir qué datos y adjuntos forman el expediente de huerto e hito.
- **Implementación.** Recuperar expedientes vigentes del territorio y su bandeja de revisión.
- **Validaciones.** Comprobar alcance y trazabilidad de la consulta institucional.
- **Pruebas.** Probar un representante con acceso a H1 y con H2 fuera de su ámbito.

<a name="hu-027"></a>

### HU-027 · Incorporar una ficha institucional

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP con permiso de catálogo, quiero incorporar una ficha con su fuente y versión para ofrecer información institucional seleccionable.  
**Trazabilidad.** [RF-105](07_ERS_V2_techmOS.md#rf-105)

<a name="hu-027-ca-01"></a>
<a name="p-v2-05-02701"></a>

#### CA-01 · Alta con respaldo

**Escenario ideal**  
**Dada** una ficha con datos autorizados, código y referencias localizables,  
**cuando** el representante facultado confirma la incorporación,  
**entonces** la ficha activa tiene versión y fuente para cada dato crítico y puede seleccionarse.  
**Verificación prevista.** Prueba · **P-V2-05-02701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L157) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L42)

**Tareas de implementación y verificación**

- **Diseño.** Determinar los campos del catálogo que requieren una referencia institucional.
- **Implementación.** Incorporar fichas con código, procedencia y versión seleccionable.
- **Validaciones.** Comprobar que la publicación refleje los campos autorizados por su fuente.
- **Pruebas.** Comparar una ficha de prueba con su documento y selección por líder.

<a name="hu-028"></a>

### HU-028 · Consultar una práctica documentada

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como visitante, quiero leer una lección sobre el ciclo del huerto para conocer la práctica y su procedencia.  
**Trazabilidad.** [RF-021](07_ERS_V2_techmOS.md#rf-021), [RF-069](07_ERS_V2_techmOS.md#rf-069), [RF-108](07_ERS_V2_techmOS.md#rf-108), [RF-109](07_ERS_V2_techmOS.md#rf-109), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-028-ca-01"></a>
<a name="p-v2-20-02801"></a>

#### CA-01 · Lección pública

**Escenario ideal**  
**Dadas** las prácticas seleccionadas para la entrega con fuente registrada,  
**cuando** se abre Aprender sin iniciar sesión,  
**entonces** cada lección presenta sus pasos, condición aplicable y referencia. Los usos medicinales proceden de su ficha autorizada.  
**Verificación prevista.** Demostración · **P-V2-20-02801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L230) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L20)

<a name="hu-028-ca-02"></a>
<a name="p-v2-20-02802"></a>

#### CA-02 · Fuente localizable

**Escenario ideal**  
**Dada** una ficha, una lección, una regla y la cartografía utilizadas,  
**cuando** se consulta Fuentes,  
**entonces** cada referencia identifica documento u origen, versión si existe y acceso a la referencia disponible.  
**Verificación prevista.** Inspección · **P-V2-20-02802**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L250) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L20)

<a name="hu-028-ca-03"></a>
<a name="p-v2-20-02803"></a>

#### CA-03 · Enlace desde la misión

**Escenario ideal**  
**Dada** una misión vinculada a una lección,  
**cuando** el participante abre su recurso de aprendizaje,  
**entonces** se muestra la lección correspondiente y puede volver al estado de esa misma misión.  
**Verificación prevista.** Prueba · **P-V2-20-02803**.

**Tareas de implementación y verificación**

- **Diseño.** Seleccionar las lecciones y sus referencias de las fuentes del proyecto.
- **Implementación.** Presentar Aprender y Fuentes con navegación desde las misiones.
- **Validaciones.** Comprobar acceso sin cuenta y trazabilidad de cada ejemplo educativo.
- **Pruebas.** Seguir una lección desde consulta pública y desde su misión.

<a name="hu-029"></a>

### HU-029 · Registrar la preparación del suelo

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar la preparación de la zona para conservar la evidencia de la labor inicial.  
**Trazabilidad.** [RF-038](07_ERS_V2_techmOS.md#rf-038), [RF-048](07_ERS_V2_techmOS.md#rf-048), [RF-096](07_ERS_V2_techmOS.md#rf-096), [RF-157](07_ERS_V2_techmOS.md#rf-157), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-029-ca-01"></a>
<a name="p-v2-06-02901"></a>

#### CA-01 · Preparación de la zona

**Escenario ideal**  
**Dada** una zona válida, una fecha, foto y datos de preparación,  
**cuando** se confirma el hecho,  
**entonces** se conserva la zona, disposición, manejo de maleza, remoción y demás datos aplicables con acceso a revisión.  
**Verificación prevista.** Prueba · **P-V2-06-02901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L75) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ciclo.spec.ts#L22)

<a name="hu-029-ca-02"></a>
<a name="p-v2-07-02902"></a>

#### CA-02 · Condición común de registro

**Escenario ideal**  
**Dada** una variante válida por cada una de las ocho etapas,  
**cuando** se confirma cada hecho,  
**entonces** cada uno conserva ámbito, momento, autor, foto y versión del checklist aplicable. La evaluación lunar distingue aplica de no aplica.  
**Verificación prevista.** Prueba · **P-V2-07-02902**.  
**Evidencia de CI** · [Java 1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L109) · [Java 2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/luna/EstrategiaLunarTest.java#L176)

<a name="hu-029-ca-03"></a>
<a name="p-v2-07-02903"></a>

#### CA-03 · Foto no admitida en el ciclo

**Escenario excepcional o problemático**  
**Dada** una actividad nueva o corrección con foto de formato, contenido o tamaño inválidos,  
**cuando** se intenta confirmar,  
**entonces** se muestra MSG-07 y no se crea ni reemplaza la revisión.  
**Verificación prevista.** Prueba · **P-V2-07-02903**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L202)

<a name="hu-029-ca-04"></a>
<a name="p-v2-06-02904"></a>

#### CA-04 · Preparación conforme

**Escenario ideal**  
**Dada** una preparación de terreno con fase de prueba oscura,  
**cuando** el líder consulta la evaluación,  
**entonces** el resultado es conforme y muestra MSG-51 con la fase y versión de la regla.  
**Verificación prevista.** Prueba · **P-V2-06-02904**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/luna/EstrategiaLunarTest.java#L45)

<a name="hu-029-ca-05"></a>
<a name="p-v2-06-02905"></a>

#### CA-05 · Preparación no conforme

**Escenario excepcional o problemático**  
**Dada** una preparación válida con fase de prueba llena,  
**cuando** el líder consulta la evaluación,  
**entonces** el resultado es no conforme y muestra MSG-52 con luna oscura como fase admitida. El hecho permanece registrado.  
**Verificación prevista.** Prueba · **P-V2-06-02905**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/luna/EstrategiaLunarTest.java#L55)

<a name="hu-029-ca-06"></a>
<a name="p-v2-06-02906"></a>

#### CA-06 · Preparación pendiente

**Escenario excepcional o problemático**  
**Dada** una preparación válida cuya fase no puede obtenerse,  
**cuando** el líder consulta la evaluación,  
**entonces** se muestra pendiente con MSG-53. El hecho queda en la bitácora y el control lunar no habilita el hito.  
**Verificación prevista.** Prueba · **P-V2-06-02906**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/luna/EstrategiaLunarTest.java#L65)

**Tareas de implementación y verificación**

- **Diseño.** Precisar datos, evidencia y reglas de fase de preparación con D-05.
- **Implementación.** Registrar la preparación en su zona y exponer el resultado lunar de la versión vigente.
- **Validaciones.** Comprobar los datos y foto del hecho y los estados de luna oscura, fase desfavorable o fase ausente.
- **Pruebas.** Ejecutar los casos de MSG-51 a MSG-53 con fases controladas.

<a name="hu-030"></a>

### HU-030 · Registrar una cosecha

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar la cosecha según la parte recolectada para identificar su procedencia y condición lunar.  
**Trazabilidad.** [RF-047](07_ERS_V2_techmOS.md#rf-047), [RF-053](07_ERS_V2_techmOS.md#rf-053), [RF-096](07_ERS_V2_techmOS.md#rf-096), [RF-160](07_ERS_V2_techmOS.md#rf-160), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-030-ca-01"></a>
<a name="p-v2-06-03001"></a>

#### CA-01 · Cosecha en la fase esperada por parte

**Escenario ideal**  
**Dada** una variante por cada parte recolectada con la fase controlada de referencia,  
**cuando** se consulta cada cosecha,  
**entonces** hojas en creciente, flores en llena y frutos en creciente indican conforme. Semillas y raíces en menguante indican conforme. En todos se presenta MSG-51 con la parte y fase evaluadas.  
**Verificación prevista.** Prueba · **P-V2-06-03001**.

<a name="hu-030-ca-02"></a>
<a name="p-v2-06-03002"></a>

#### CA-02 · Cosecha en fase desfavorable

**Escenario excepcional o problemático**  
**Dadas** hojas, flores y frutos recolectados en menguante, y semillas y raíces recolectadas en llena,  
**cuando** se consulta cada variante,  
**entonces** las cinco indican no conforme con MSG-52. Las tres primeras recomiendan creciente o llena y las dos últimas menguante. Cada hecho válido permanece en la bitácora.  
**Verificación prevista.** Prueba · **P-V2-06-03002**.

<a name="hu-030-ca-03"></a>
<a name="p-v2-06-03003"></a>

#### CA-03 · Cosecha con fase pendiente

**Escenario excepcional o problemático**  
**Dada** una cosecha válida de raíces en una fecha sin fase disponible,  
**cuando** se consulta su evaluación,  
**entonces** se conserva la cosecha, se muestra pendiente con MSG-53 y el control exigido no habilita el hito.  
**Verificación prevista.** Prueba · **P-V2-06-03003**.

**Tareas de implementación y verificación**

- **Diseño.** Revisar la tabla que relaciona cada parte recolectada con las fases admitidas.
- **Implementación.** Guardar la cosecha y asociar la evaluación con la parte y el instante registrados.
- **Validaciones.** Comprobar resultados conformes, desfavorables y pendientes con el hecho conservado.
- **Pruebas.** Ejecutar las cinco partes de cosecha con casos válidos y desfavorables.

<a name="hu-031"></a>

### HU-031 · Revisar la práctica con la lista de chequeo

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero registrar mi evaluación de la práctica para identificar los controles que cumple y los que requieren atención.  
**Trazabilidad.** [RF-047](07_ERS_V2_techmOS.md#rf-047), [RF-099](07_ERS_V2_techmOS.md#rf-099), [RF-143](07_ERS_V2_techmOS.md#rf-143)

<a name="hu-031-ca-01"></a>
<a name="p-v2-06-03101"></a>

#### CA-01 · Condiciones interpretables

**Escenario ideal**  
**Dada** una actividad con condición calculada, observada y pendiente de insumo,  
**cuando** se consulta su evaluación,  
**entonces** cada resultado se distingue por origen, estado, versión y fuente.  
**Verificación prevista.** Prueba · **P-V2-06-03101**.

<a name="hu-031-ca-02"></a>
<a name="p-v2-07-03102"></a>

#### CA-02 · Revisión registrada

**Escenario ideal**  
**Dada** una versión vigente con estados cumple, no cumple, pendiente y no aplica,  
**cuando** el líder confirma la revisión con los motivos exigidos,  
**entonces** se guarda el resultado versionado por ítem con autor e instante.  
**Verificación prevista.** Prueba · **P-V2-07-03102**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L245)

<a name="hu-031-ca-03"></a>
<a name="p-v2-10-03103"></a>

#### CA-03 · Checklist incompleto

**Escenario excepcional o problemático**  
**Dado** un hito que requiere un ítem todavía pendiente,  
**cuando** el líder intenta confirmar el hito,  
**entonces** se muestra MSG-38 y no se añade la recompensa reportada.  
**Verificación prevista.** Prueba · **P-V2-10-03103**.

<a name="hu-031-ca-04"></a>
<a name="p-v2-07-03104"></a>

#### CA-04 · Motivo del control ausente

**Escenario excepcional o problemático**  
**Dada** una revisión guardada y un ítem que el líder intenta marcar no cumple o no aplica,  
**cuando** el líder confirma sin motivo en cada variante,  
**entonces** se muestra MSG-54 asociado al ítem y continúa vigente la revisión anterior.  
**Verificación prevista.** Prueba · **P-V2-07-03104**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L245) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ciclo.spec.ts#L22)

**Tareas de implementación y verificación**

- **Diseño.** Definir ítems automáticos y observados y cuándo requieren motivo.
- **Implementación.** Guardar la revisión por ítem con versión, autor, resultado e instante.
- **Validaciones.** Comprobar que los ítems pendientes bloqueen la acreditación que los exige y que falte motivo no cambie la revisión.
- **Pruebas.** Probar los cuatro estados y la ausencia de motivo con MSG-54.

<a name="hu-032"></a>

### HU-032 · Consultar el calendario de hechos

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero consultar los hechos de mi huerto por período para seguir el ciclo en el orden en que ocurrió.  
**Trazabilidad.** [RF-056](07_ERS_V2_techmOS.md#rf-056)

<a name="hu-032-ca-01"></a>
<a name="p-v2-08-03201"></a>

#### CA-01 · Calendario de hechos

**Escenario ideal**  
**Dadas** actividades realizadas de un huerto con fechas diferentes,  
**cuando** una persona autorizada elige el período,  
**entonces** solo se presentan los hechos de ese período, en su fecha local y con acceso permitido.  
**Verificación prevista.** Prueba · **P-V2-08-03201**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L312) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ciclo.spec.ts#L70)

<a name="hu-032-ca-02"></a>
<a name="p-v2-08-03202"></a>

#### CA-02 · Fechas diferenciadas

**Escenario ideal**  
**Dada** una actividad histórica registrada en una fecha posterior,  
**cuando** se consultan el calendario y el detalle,  
**entonces** el evento aparece en la fecha del hecho con fecha de registro diferenciada.  
**Verificación prevista.** Prueba · **P-V2-08-03202**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L312)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la diferencia entre fecha del hecho y fecha de registro.
- **Implementación.** Listar actividades de un período en la hora de su huerto.
- **Validaciones.** Comprobar el filtro temporal y el acceso autorizado al detalle.
- **Pruebas.** Usar dos períodos y una actividad cargada después de su fecha real.

<a name="hu-033"></a>

### HU-033 · Configurar espacios de bodega

**Prioridad.** Media. **Paquete.** I2-05.  
**Historia.** Como líder autorizado, quiero documentar las áreas de almacenamiento y secado para conocer las condiciones declaradas de cada espacio.  
**Trazabilidad.** [RF-059](07_ERS_V2_techmOS.md#rf-059), [RF-061](07_ERS_V2_techmOS.md#rf-061)

<a name="hu-033-ca-01"></a>
<a name="p-v2-09-03301"></a>

#### CA-01 · Espacios y condiciones

**Escenario ideal**  
**Dado** un huerto con espacio de bodega, secado y conservación,  
**cuando** el líder registra la finalidad y sus condiciones,  
**entonces** se recuperan por separado seguridad, humedad, luz, techo y ventilación donde correspondan.  
**Verificación prevista.** Prueba · **P-V2-09-03301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L84) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L17)

**Tareas de implementación y verificación**

- **Diseño.** Definir qué condiciones se registran para bodega, secado y conservación.
- **Implementación.** Guardar ubicación, finalidad y características de cada espacio.
- **Validaciones.** Comprobar que los campos exigidos correspondan al tipo de espacio.
- **Pruebas.** Registrar espacios de referencia con condiciones diferenciadas.

<a name="hu-034"></a>

### HU-034 · Iniciar una misión

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como participante vinculado, quiero iniciar una misión de mi comunidad para conocer el primer paso de la práctica.  
**Trazabilidad.** [RF-069](07_ERS_V2_techmOS.md#rf-069), [RF-110](07_ERS_V2_techmOS.md#rf-110), [RF-136](07_ERS_V2_techmOS.md#rf-136), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06)

<a name="hu-034-ca-01"></a>
<a name="p-v2-10-03401"></a>

#### CA-01 · Misión comprensible

**Escenario ideal**  
**Dada** una campaña disponible con sus misiones,  
**cuando** se abre una misión,  
**entonces** se ven propósito, lección, vigencia, requisitos, recompensa y acción siguiente.  
**Verificación prevista.** Prueba · **P-V2-10-03401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658)

<a name="hu-034-ca-02"></a>
<a name="p-v2-10-03402"></a>

#### CA-02 · Misión iniciada

**Escenario ideal**  
**Dado** un participante activo en la comunidad del huerto,  
**cuando** elige iniciar una misión disponible,  
**entonces** se registra el inicio para ese huerto y campaña y se indica el siguiente paso.  
**Verificación prevista.** Prueba · **P-V2-10-03402**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

<a name="hu-034-ca-03"></a>
<a name="p-v2-10-03403"></a>

#### CA-03 · Avance visible

**Escenario ideal**  
**Dada** una misión iniciada con un hito todavía pendiente,  
**cuando** se consulta el tablero antes y después de completar la condición,  
**entonces** el estado, progreso y la acción siguiente reflejan los hechos respaldados, con icono y texto.  
**Verificación prevista.** Prueba · **P-V2-10-03403**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar el estado inicial de una misión y los datos que explican el avance.
- **Implementación.** Registrar el inicio por participante, huerto y campaña y mostrar el siguiente paso.
- **Validaciones.** Comprobar pertenencia, vigencia y condición pendiente del hito.
- **Pruebas.** Abrir e iniciar una misión disponible y consultar su avance posterior.

<a name="hu-035"></a>

### HU-035 · Confirmar un hito reportado

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero acreditar un hito que cumple sus condiciones para reconocer la práctica de mi huerto.  
**Trazabilidad.** [RF-028](07_ERS_V2_techmOS.md#rf-028), [RF-070](07_ERS_V2_techmOS.md#rf-070), [RF-137](07_ERS_V2_techmOS.md#rf-137), [RF-143](07_ERS_V2_techmOS.md#rf-143), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14)

<a name="hu-035-ca-01"></a>
<a name="p-v2-10-03501"></a>

#### CA-01 · Hito pendiente

**Escenario excepcional o problemático**  
**Dado** un hecho con foto válida y checklist incompleto,  
**cuando** se intenta acreditar como completado,  
**entonces** se conserva el hecho y se muestra MSG-38 sin asignar puntos.  
**Verificación prevista.** Prueba · **P-V2-10-03501**. Las variantes de «Cosechar y conservar» y «Sembrar con saberes» exigen el respaldo de §4.3 de la ERS. Ver [CF-01 y CF-02](Auditoria_V2_techmOS.md#seguimiento).  
**Evidencia de CI** · [Java 1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L223) · [Java 2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L313)

<a name="hu-035-ca-02"></a>
<a name="p-v2-10-03502"></a>

#### CA-02 · Reintento de acreditación

**Escenario excepcional o problemático**  
**Dado** un hito reportado para la misma misión, huerto y campaña,  
**cuando** se repite la confirmación,  
**entonces** permanece una sola recompensa reportada y la evidencia conservada.  
**Verificación prevista.** Prueba · **P-V2-10-03502**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

<a name="hu-035-ca-03"></a>
<a name="p-v2-10-03503"></a>

#### CA-03 · Hito reportado

**Escenario ideal**  
**Dado** H1 elegible con 10 puntos verificados y respaldo conforme para un nuevo hito de 20 puntos,  
**cuando** el líder confirma la acreditación,  
**entonces** el tablero pasa a 30 con 20 reportados y muestra MSG-39. El ranking conserva 10.  
**Verificación prevista.** Prueba · **P-V2-10-03503**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L62)

<a name="hu-035-ca-04"></a>
<a name="p-v2-10-03504"></a>

#### CA-04 · Fuera de vigencia

**Escenario excepcional o problemático**  
**Dado** un hecho que completa el hito fuera del período aprobado,  
**cuando** el líder revisa su respaldo,  
**entonces** el hecho permanece registrado y no da puntos en esa campaña.  
**Verificación prevista.** Prueba · **P-V2-10-03504**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L577)

**Tareas de implementación y verificación**

- **Diseño.** Relacionar la confirmación comunitaria con la versión de campaña y el puntaje reportado.
- **Implementación.** Aplicar la recompensa única al tablero cuando exista respaldo conforme.
- **Validaciones.** Comprobar controles pendientes, período y unicidad de la acreditación.
- **Pruebas.** Probar confirmación, reenvío idéntico y hecho que termina fuera del período.

<a name="hu-036"></a>

### HU-036 · Consultar el ranking público de huertos

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como visitante, quiero consultar la posición verificada de los huertos para comparar su avance en la misma campaña.  
**Trazabilidad.** [RF-093](07_ERS_V2_techmOS.md#rf-093), [RF-112](07_ERS_V2_techmOS.md#rf-112), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-036-ca-01"></a>
<a name="p-v2-10-03601"></a>

#### CA-01 · Ranking elegible

**Escenario ideal**  
**Dados** huertos publicados con puntajes verificados iguales, otro con puntaje inferior y uno privado,  
**cuando** se consulta el período,  
**entonces** se muestran solo los elegibles con puntos verificados, posiciones 1, 1 y 3, período y criterio de empate.  
**Verificación prevista.** Prueba · **P-V2-10-03601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L612) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L62)

<a name="hu-036-ca-02"></a>
<a name="p-v2-10-03602"></a>

#### CA-02 · Resumen de un huerto que deja de ser elegible

**Escenario excepcional o problemático**  
**Dado** un huerto elegible con ajustes públicos registrados,  
**cuando** el visitante consulta el ranking después de retirarse la validación vigente del huerto,  
**entonces** la fila del huerto y los resúmenes asociados quedan fuera de la consulta pública.  
**Verificación prevista.** Prueba · **P-V2-10-03602**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L612)

**Tareas de implementación y verificación**

- **Diseño.** Definir elegibilidad, desempates y periodo visible del ranking de huertos.
- **Implementación.** Ordenar por puntaje verificado y retirar las filas y resúmenes de huertos sin publicación vigente.
- **Validaciones.** Comprobar que dos empates en primer lugar den paso a la tercera posición.
- **Pruebas.** Probar las posiciones 1, 1 y 3 junto con un huerto privado o revocado.

<a name="hu-037"></a>

### HU-037 · Consultar mi progreso

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como participante vinculado, quiero consultar mi tablero para entender mis reconocimientos vigentes y los antecedentes.  
**Trazabilidad.** [RF-071](07_ERS_V2_techmOS.md#rf-071), [RF-075](07_ERS_V2_techmOS.md#rf-075), [RF-153](07_ERS_V2_techmOS.md#rf-153), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06)

<a name="hu-037-ca-01"></a>
<a name="p-v2-10-03701"></a>

#### CA-01 · Progreso propio

**Escenario ideal**  
**Dado** un participante con misiones, puntos y un talento interno,  
**cuando** consulta su tablero,  
**entonces** se presentan sus estados, nivel, recompensas, talentos y razón, sin progreso privado de otras personas.  
**Verificación prevista.** Prueba · **P-V2-10-03701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

<a name="hu-037-ca-02"></a>
<a name="p-v2-10-03702"></a>

#### CA-02 · Nivel vigente

**Escenario ideal**  
**Dados** participantes de prueba con cero, dos y cuatro tipos de misión acreditados, con y sin talento vigente,  
**cuando** se consulta su nivel,  
**entonces** se aplica Aprendiz, Oficial o Maestro según RV2-18 y se muestra el criterio de asignación.  
**Verificación prevista.** Prueba · **P-V2-10-03702**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/NivelTest.java#L11)

<a name="hu-037-ca-03"></a>
<a name="p-v2-10-03703"></a>

#### CA-03 · Reconocimiento vigente visible

**Escenario ideal**  
**Dado** un participante con un premio de misión acreditado según la campaña,  
**cuando** consulta su tablero,  
**entonces** el reconocimiento se muestra con la misión y el criterio que lo acredita. Cuando pierde vigencia, se distingue el antecedente histórico.  
**Verificación prevista.** Prueba · **P-V2-10-03703**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658)

**Tareas de implementación y verificación**

- **Diseño.** Definir qué progreso y antecedentes se muestran al titular del tablero.
- **Implementación.** Presentar nivel, misiones y reconocimientos derivados de condiciones vigentes.
- **Validaciones.** Comprobar límites de Aprendiz, Oficial y Maestro con sus evidencias.
- **Pruebas.** Preparar participantes con cero, dos y cuatro misiones y variantes de talento.

<a name="hu-038"></a>

### HU-038 · Proponer un tema del foro

**Prioridad.** Alta. **Paquete.** I2-07.  
**Historia.** Como participante con vínculo vigente, quiero enviar un tema para compartir una experiencia sujeta a revisión.  
**Trazabilidad.** [RF-077](07_ERS_V2_techmOS.md#rf-077)

<a name="hu-038-ca-01"></a>
<a name="p-v2-11-03801"></a>

#### CA-01 · Tema enviado

**Escenario ideal**  
**Dado** un participante habilitado con reglas vigentes aceptadas,  
**cuando** envía un tema válido,  
**entonces** se registra pendiente y se muestra MSG-40. El tema no aparece en consulta pública.  
**Verificación prevista.** Prueba · **P-V2-11-03801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L109) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L36)

**Tareas de implementación y verificación**

- **Diseño.** Delimitar qué participante puede enviar un tema y qué información verá el líder.
- **Implementación.** Crear el tema como versión pendiente de la comunidad autora.
- **Validaciones.** Comprobar pertenencia, reglas aceptadas y exclusión de la consulta pública.
- **Pruebas.** Enviar un tema válido y consultar antes de que el líder decida.

<a name="hu-039"></a>

### HU-039 · Aprobar un aporte pendiente

**Prioridad.** Alta. **Paquete.** I2-07.  
**Historia.** Como líder autorizado, quiero aprobar una versión pendiente de mi comunidad para publicar la experiencia revisada.  
**Trazabilidad.** [RF-079](07_ERS_V2_techmOS.md#rf-079)

<a name="hu-039-ca-01"></a>
<a name="p-v2-11-03901"></a>

#### CA-01 · Aprobación en ámbito

**Escenario ideal**  
**Dado** un aporte pendiente de C1,  
**cuando** su líder facultado lo aprueba,  
**entonces** la versión pasa a consulta pública con actor e instante en el historial.  
**Verificación prevista.** Prueba · **P-V2-11-03901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L109) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L36)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la transición de una versión pendiente a aprobada.
- **Implementación.** Publicar la versión que aprueba el líder de la comunidad autora.
- **Validaciones.** Comprobar el ámbito de aprobación y conservar la autoría de la decisión.
- **Pruebas.** Aprobar un aporte pendiente y comparar su visibilidad antes y después.

<a name="hu-040"></a>

### HU-040 · Continuar desde los datos de V1

**Prioridad.** Alta. **Paquete.** I2-00.  
**Historia.** Como persona encargada de operación, quiero actualizar la versión conservando los datos del huerto para seguir operando con fotografías e historial trazables.  
**Trazabilidad.** [RF-126](07_ERS_V2_techmOS.md#rf-126), [RC-I2-23](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-23)

<a name="hu-040-ca-01"></a>
<a name="p-v2-18-04001"></a>

#### CA-01 · Actualización comprobada

**Escenario ideal**  
**Dada** una copia de V1 con cultivos, actividades, fotos, historiales y fichas con y sin origen institucional,  
**cuando** se actualiza y se recuperan las consultas autorizadas,  
**entonces** coinciden identidades, relaciones, fotos e historial. Rigen las nuevas condiciones para publicar y las fichas no conciliadas quedan privadas.  
**Verificación prevista.** Prueba · **P-V2-18-04001**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar la correspondencia de registros, fotos y referencias de V1 a V2.
- **Implementación.** Preparar la actualización y mantener recuperable el historial previo.
- **Validaciones.** Conciliar identidades, asociaciones y contenidos con la copia de origen.
- **Pruebas.** Actualizar una copia con fichas conciliadas y sin fuente y revisar los archivos y consultas.

<a name="hu-041"></a>

### HU-041 · Seleccionar un huerto de gestión

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero abrir un huerto de mi ámbito para gestionar sus datos dentro de mi asignación.  
**Trazabilidad.** [RF-032](07_ERS_V2_techmOS.md#rf-032), [RF-086](07_ERS_V2_techmOS.md#rf-086), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-041-ca-01"></a>
<a name="p-v2-02-04101"></a>

#### CA-01 · Huerto propio privado

**Escenario ideal**  
**Dado** un líder vigente con dos huertos asignados, uno en borrador,  
**cuando** selecciona el huerto privado,  
**entonces** se muestran su ficha, zonas, especies y cultivos de gestión y el huerto permanece fuera del mapa público.  
**Verificación prevista.** Prueba · **P-V2-02-04101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/AutorizacionLiderPruebaIntegracion.java#L75)

<a name="hu-041-ca-02"></a>
<a name="p-v2-15-04102"></a>

#### CA-02 · Ámbito ajeno

**Escenario excepcional o problemático**  
**Dado** un líder con asignación a H1 y un huerto H2 ajeno,  
**cuando** intenta consultar o modificar H2 en gestión,  
**entonces** se rechaza la operación y se mantiene H2 sin cambios con MSG-03 al modificar o MSG-47 al consultar.  
**Verificación prevista.** Prueba · **P-V2-15-04102**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/AutorizacionLiderPruebaIntegracion.java#L91)

**Tareas de implementación y verificación**

- **Diseño.** Precisar qué huertos debe poder seleccionar un líder con asignación vigente.
- **Implementación.** Cargar la ficha de gestión del huerto elegido aunque esté privado.
- **Validaciones.** Comprobar que el alcance de gestión excluya huertos ajenos.
- **Pruebas.** Abrir dos huertos asignados y probar consulta y cambio en uno ajeno.

<a name="hu-042"></a>

### HU-042 · Registrar la señalética de un cultivo

**Prioridad.** Media. **Paquete.** I2-03.  
**Historia.** Como líder autorizado, quiero registrar la cualidad y señalética del cultivo para mostrar su identificación en el huerto virtual.  
**Trazabilidad.** [RF-050](07_ERS_V2_techmOS.md#rf-050), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09)

<a name="hu-042-ca-01"></a>
<a name="p-v2-04-04201"></a>

#### CA-01 · Señalética registrada

**Escenario ideal**  
**Dado** un cultivo propio con cualidad institucional disponible,  
**cuando** el líder confirma su señalética,  
**entonces** la zona presenta la cualidad y el color admitidos con texto equivalente y referencia.  
**Verificación prevista.** Prueba · **P-V2-04-04201**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar el vínculo de cualidad institucional con su representación textual.
- **Implementación.** Guardar la señalética de la especie en el cultivo del huerto.
- **Validaciones.** Comprobar que nombre, cualidad y color sean coherentes con la referencia.
- **Pruebas.** Consultar en la misma zona cultivos de señalética caliente y fría.

<a name="hu-043"></a>

### HU-043 · Solicitar pertenencia a una comunidad

**Prioridad.** Media. **Paquete.** I2-01.  
**Historia.** Como participante registrado, quiero solicitar mi pertenencia para participar en las misiones y el foro de mi comunidad.  
**Trazabilidad.** [RF-122](07_ERS_V2_techmOS.md#rf-122)

<a name="hu-043-ca-01"></a>
<a name="p-v2-01-04301"></a>

#### CA-01 · Solicitud de vínculo

**Escenario ideal**  
**Dada** una cuenta normal con aceptaciones y una comunidad habilitada,  
**cuando** la persona solicita incorporarse a ella,  
**entonces** el vínculo queda pendiente y el líder correspondiente puede revisarlo.  
**Verificación prevista.** Prueba · **P-V2-01-04301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L108) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/identidad-comunidad.spec.ts#L42)

**Tareas de implementación y verificación**

- **Diseño.** Definir los datos mínimos y el estado inicial de una solicitud de pertenencia.
- **Implementación.** Crear la solicitud del participante dirigida a la comunidad correspondiente.
- **Validaciones.** Comprobar que la solicitud pendiente carezca de los permisos del vínculo activo.
- **Pruebas.** Enviar una solicitud y verificar su estado en la bandeja del líder.

<a name="hu-044"></a>

### HU-044 · Confirmar la pertenencia de un participante

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero confirmar una solicitud de mi comunidad para habilitar al participante con su identidad existente.  
**Trazabilidad.** [RF-035](07_ERS_V2_techmOS.md#rf-035)

<a name="hu-044-ca-01"></a>
<a name="p-v2-01-04401"></a>

#### CA-01 · Vínculo confirmado

**Escenario ideal**  
**Dada** una solicitud de cuenta asociable a un integrante existente,  
**cuando** el líder de esa comunidad confirma la pertenencia,  
**entonces** se activa el vínculo de la misma persona y sus reconocimientos no se duplican.  
**Verificación prevista.** Prueba · **P-V2-01-04401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L126) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/identidad-comunidad.spec.ts#L42)

**Tareas de implementación y verificación**

- **Diseño.** Definir cómo se reconoce un integrante existente al confirmar la solicitud.
- **Implementación.** Activar el vínculo de la misma identidad al decidir su líder.
- **Validaciones.** Comprobar continuidad de atribuciones y restricciones por comunidad.
- **Pruebas.** Confirmar una solicitud asociada a un integrante con historial.

<a name="hu-045"></a>

### HU-045 · Actualizar la ficha de un integrante

**Prioridad.** Media. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero corregir los datos de un integrante para mantener su identidad y atribuciones históricas.  
**Trazabilidad.** [RF-019](07_ERS_V2_techmOS.md#rf-019)

<a name="hu-045-ca-01"></a>
<a name="p-v2-01-04501"></a>

#### CA-01 · Actualización del integrante

**Escenario ideal**  
**Dado** un integrante con actividades atribuidas,  
**cuando** el líder autorizado corrige su ficha,  
**entonces** su identidad y relaciones previas se conservan. El cambio identifica actor e instante.  
**Verificación prevista.** Prueba · **P-V2-01-04501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L163)

**Tareas de implementación y verificación**

- **Diseño.** Distinguir los datos corregibles de la identidad persistente del integrante.
- **Implementación.** Actualizar la ficha de la persona con registro del cambio.
- **Validaciones.** Comprobar que las atribuciones previas permanezcan vinculadas a su identidad.
- **Pruebas.** Modificar un integrante con actividades y revisar el historial antes y después.

<a name="hu-046"></a>

### HU-046 · Registrar una baja de pertenencia

**Prioridad.** Alta. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero registrar la salida de un integrante para actualizar sus facultades conservando el historial.  
**Trazabilidad.** [RF-020](07_ERS_V2_techmOS.md#rf-020)

<a name="hu-046-ca-01"></a>
<a name="p-v2-01-04601"></a>

#### CA-01 · Baja de pertenencia

**Escenario excepcional o problemático**  
**Dado** un integrante con un reconocimiento previo,  
**cuando** se confirma su baja y luego se intenta atribuirle una actividad nueva,  
**entonces** la atribución nueva no se admite y el historial permanece recuperable.  
**Verificación prevista.** Prueba · **P-V2-01-04601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/comunidades/ComunidadPruebaIntegracion.java#L179)

**Tareas de implementación y verificación**

- **Diseño.** Definir qué facultades pierde un integrante al salir y qué historial conserva.
- **Implementación.** Registrar la baja de su pertenencia conservando las relaciones previas.
- **Validaciones.** Bloquear nuevas atribuciones a partir de la baja.
- **Pruebas.** Probar una baja con recompensa anterior e intento de atribución nueva.

<a name="hu-047"></a>

### HU-047 · Enviar una ficha a revisión

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como líder autorizado, quiero enviar la revisión vigente de mi huerto para solicitar la validación antes de publicarla.  
**Trazabilidad.** [RF-090](07_ERS_V2_techmOS.md#rf-090)

<a name="hu-047-ca-01"></a>
<a name="p-v2-02-04701"></a>

#### CA-01 · Solicitud enviada

**Escenario ideal**  
**Dado** un huerto borrador con datos y respaldo requeridos,  
**cuando** el líder autorizado lo envía a revisión,  
**entonces** se muestra en revisión con la revisión de huerto exacta asociada.  
**Verificación prevista.** Prueba · **P-V2-02-04701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L185) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L28)

**Tareas de implementación y verificación**

- **Diseño.** Precisar los datos de la ficha que debe reunir una solicitud institucional.
- **Implementación.** Someter la revisión vigente del huerto a evaluación del MSP.
- **Validaciones.** Comprobar que la asociación de la solicitud corresponda a la revisión enviada.
- **Pruebas.** Enviar un huerto borrador y cotejar su expediente con el origen.

<a name="hu-048"></a>

### HU-048 · Validar la ficha de un huerto

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero validar una revisión de mi ámbito para habilitar la publicación de los datos comprobados.  
**Trazabilidad.** [RF-091](07_ERS_V2_techmOS.md#rf-091), [RF-095](07_ERS_V2_techmOS.md#rf-095), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-048-ca-01"></a>
<a name="p-v2-02-04801"></a>

#### CA-01 · Aceptación de revisión

**Escenario ideal**  
**Dada** una solicitud vigente con ubicación válida,  
**cuando** el representante de su ámbito valida,  
**entonces** se registra actor, decisión e instante y el líder queda habilitado para publicar esa revisión.  
**Verificación prevista.** Prueba · **P-V2-02-04801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L270) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L28)

<a name="hu-048-ca-02"></a>
<a name="p-v2-02-04802"></a>

#### CA-02 · Ficha superada

**Escenario excepcional o problemático**  
**Dado que** el representante abrió una revisión de huerto y el líder confirmó una revisión posterior,  
**cuando** el MSP intenta validar la revisión anterior,  
**entonces** aparece MSG-34 y no se habilita la publicación de la nueva revisión.  
**Verificación prevista.** Prueba · **P-V2-02-04802**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L296)

**Tareas de implementación y verificación**

- **Diseño.** Definir la decisión favorable sobre la revisión vigente del huerto.
- **Implementación.** Registrar la validación y habilitar al líder para solicitar la publicación.
- **Validaciones.** Comprobar que una decisión sobre una revisión superada no habilite la actual.
- **Pruebas.** Probar aprobación vigente y revisión obsoleta con MSG-34.

<a name="hu-049"></a>

### HU-049 · Observar una ficha de huerto

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero registrar una observación motivada para comunicar qué debe subsanarse en la ficha.  
**Trazabilidad.** [RF-092](07_ERS_V2_techmOS.md#rf-092)

<a name="hu-049-ca-01"></a>
<a name="p-v2-02-04901"></a>

#### CA-01 · Observación registrada

**Escenario excepcional o problemático**  
**Dada** una ficha en revisión con un dato por subsanar,  
**cuando** el representante de su ámbito observa con motivo,  
**entonces** la solicitud queda observada con revisión, actor, motivo e instante y el líder recibe MSG-33.  
**Verificación prevista.** Prueba · **P-V2-02-04901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L317) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L68)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el estado observado y el motivo disponible para el líder.
- **Implementación.** Registrar la observación de la ficha y mostrar MSG-33 en gestión.
- **Validaciones.** Comprobar ámbito, vigencia y conservación del motivo.
- **Pruebas.** Observar una ficha en revisión y abrir el resultado como su líder.

<a name="hu-050"></a>

### HU-050 · Reenviar una ficha subsanada

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como líder autorizado, quiero reenviar la revisión corregida para obtener respuesta sobre los datos actualizados.  
**Trazabilidad.** [RF-135](07_ERS_V2_techmOS.md#rf-135)

<a name="hu-050-ca-01"></a>
<a name="p-v2-02-05001"></a>

#### CA-01 · Subsanación reenviada

**Escenario excepcional o problemático**  
**Dada** una solicitud observada con causa y una revisión de huerto subsanada,  
**cuando** el líder confirma el reenvío de la revisión vigente,  
**entonces** queda en revisión con la nueva versión identificada y la observación anterior sigue accesible en el expediente.  
**Verificación prevista.** Prueba · **P-V2-02-05001**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L337) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ficha-revision.spec.ts#L68)

**Tareas de implementación y verificación**

- **Diseño.** Identificar qué revisión subsanada corresponde a cada observación.
- **Implementación.** Reenviar la versión corregida al expediente de revisión.
- **Validaciones.** Comprobar que las observaciones previas sigan consultables.
- **Pruebas.** Subsanar un huerto observado y verificar la nueva versión en la bandeja.

<a name="hu-051"></a>

### HU-051 · Revocar la validación del huerto

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero revocar una validación de mi ámbito para retirar el aval de una ficha que ya no corresponde.  
**Trazabilidad.** [RF-093](07_ERS_V2_techmOS.md#rf-093), [RF-146](07_ERS_V2_techmOS.md#rf-146), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16)

<a name="hu-051-ca-01"></a>
<a name="p-v2-02-05101"></a>

#### CA-01 · Revocación trazable

**Escenario excepcional o problemático**  
**Dado** un huerto con validación vigente y un representante facultado para su ámbito,  
**cuando** el representante revoca con un motivo,  
**entonces** queda una decisión de revocación vinculada a la revisión validada con actor, motivo e instante.  
**Verificación prevista.** Prueba · **P-V2-02-05101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/RevisionFichaPruebaIntegracion.java#L368)

<a name="hu-051-ca-02"></a>
<a name="p-v2-02-05102"></a>

#### CA-02 · Visibilidad tras revocación

**Escenario excepcional o problemático**  
**Dado** un huerto publicado con un hito visible,  
**cuando** el MSP revoca la validación de su revisión vigente,  
**entonces** el huerto queda privado y desaparece de mapa, ficha pública, 3D, galería y ranking. El líder conserva su gestión.  
**Verificación prevista.** Prueba · **P-V2-02-05102**.

**Tareas de implementación y verificación**

- **Diseño.** Definir el efecto de revocación sobre publicación, acceso privado y expedientes.
- **Implementación.** Registrar revocación motivada y retirar las vistas públicas del huerto.
- **Validaciones.** Comprobar que el líder conserve gestión y que el historial identifique la versión afectada.
- **Pruebas.** Revocar un huerto con marcador, galería, 3D y puntos visibles.

<a name="hu-052"></a>

### HU-052 · Verificar el respaldo de un hito

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero verificar el respaldo vigente que me corresponde para incorporar la recompensa al ranking si el huerto es elegible.  
**Trazabilidad.** [RF-094](07_ERS_V2_techmOS.md#rf-094), [RF-095](07_ERS_V2_techmOS.md#rf-095), [RF-113](07_ERS_V2_techmOS.md#rf-113), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16)

<a name="hu-052-ca-01"></a>
<a name="p-v2-02-05201"></a>

#### CA-01 · Decisión vigente del hito

**Escenario ideal**  
**Dado** un respaldo reportado de 20 puntos, identificado por las versiones de actividad, evidencia, checklist y regla,  
**cuando** el representante facultado lo verifica,  
**entonces** queda registrada la decisión con actor, instante y referencias revisadas. Sus efectos cuantitativos se comprueban en la misma historia.  
**Verificación prevista.** Prueba · **P-V2-02-05201**.

<a name="hu-052-ca-02"></a>
<a name="p-v2-10-05202"></a>

#### CA-02 · Verificación pública inicial

**Escenario ideal**  
**Dado que** H1 tiene 10 puntos públicos y 30 privados, con 20 reportados en un hito cuyo respaldo ya revisó el líder,  
**cuando** el MSP verifica ese respaldo vigente,  
**entonces** el tablero y el ranking muestran 30 verificados y la recompensa se cuenta una vez.  
**Verificación prevista.** Prueba · **P-V2-10-05202**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

<a name="hu-052-ca-03"></a>
<a name="p-v2-10-05203"></a>

#### CA-03 · Nueva verificación del respaldo corregido

**Escenario ideal**  
**Dado que** H1 tiene 10 públicos, 30 privados con 20 reportados y las revisiones actuales del respaldo confirmado por el líder,  
**cuando** el MSP verifica el nuevo respaldo,  
**entonces** el ranking y el tablero suben a 30 verificados, con una sola acreditación y el resumen público de +20.  
**Verificación prevista.** Prueba · **P-V2-10-05203**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

<a name="hu-052-ca-04"></a>
<a name="p-v2-02-05204"></a>

#### CA-04 · Respaldo superado

**Escenario excepcional o problemático**  
**Dado** un MSP que abrió una solicitud de hito y un líder que ya cambió el respaldo revisado,  
**cuando** el representante intenta decidir sobre el respaldo anterior,  
**entonces** aparece MSG-34 y se conservan los estados y puntajes vigentes, sin una nueva decisión efectiva.  
**Verificación prevista.** Prueba · **P-V2-02-05204**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

**Tareas de implementación y verificación**

- **Diseño.** Definir cómo se identifica el respaldo que revisa el MSP.
- **Implementación.** Verificar las revisiones vigentes y aplicar la recompensa pública una vez.
- **Validaciones.** Comprobar el rechazo de la versión desactualizada y la ausencia de duplicados.
- **Pruebas.** Comparar verificación inicial, nueva verificación tras corrección y decisión obsoleta.

<a name="hu-053"></a>

### HU-053 · Observar el respaldo de un hito

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero registrar una observación de un hito de mi ámbito para indicar al líder qué evidencia debe revisar.  
**Trazabilidad.** [RF-094](07_ERS_V2_techmOS.md#rf-094), [RF-128](07_ERS_V2_techmOS.md#rf-128), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-053-ca-01"></a>
<a name="p-v2-02-05301"></a>

#### CA-01 · Observación de un respaldo previamente verificado

**Escenario excepcional o problemático**  
**Dado** H1 elegible con 30 puntos públicos, 20 del hito cuya única verificación corresponde al respaldo vigente, y controles del líder todavía conformes,  
**cuando** el MSP observa con motivo ese respaldo,  
**entonces** el tablero conserva 30 de los cuales 20 son reportados y distingue la observación con MSG-33. El ranking queda en 10 y registra el ajuste de 30 a 10 con la causa pública «Respaldo observado por el MSP».  
**Verificación prevista.** Prueba · **P-V2-02-05301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L510)

**Tareas de implementación y verificación**

- **Diseño.** Precisar cómo se conserva el motivo de observación y qué vista puede exponerlo.
- **Implementación.** Registrar la observación y actualizar la elegibilidad pública del respaldo observado.
- **Validaciones.** Comprobar que se mantengan los puntos privados cuando sigue vigente la confirmación comunitaria.
- **Pruebas.** Observar un respaldo único con 30 puntos públicos iniciales y verificar que el ranking quede en 10.

<a name="hu-054"></a>

### HU-054 · Revocar la verificación de un hito

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero revocar una verificación de mi ámbito para retirar los puntos públicos cuyo respaldo deja de estar verificado.  
**Trazabilidad.** [RF-094](07_ERS_V2_techmOS.md#rf-094), [RF-128](07_ERS_V2_techmOS.md#rf-128), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-054-ca-01"></a>
<a name="p-v2-02-05401"></a>

#### CA-01 · Revocación de la verificación de un hito

**Escenario excepcional o problemático**  
**Dado** H1 elegible con 30 puntos públicos, 20 del hito con una sola verificación, y respaldo aún conforme para el líder,  
**cuando** el MSP revoca con motivo esa verificación,  
**entonces** el tablero conserva 30 de los cuales 20 son reportados y distingue la revocación. El ranking queda en 10 y registra el ajuste de 30 a 10 con la causa pública «Verificación revocada por el MSP».  
**Verificación prevista.** Prueba · **P-V2-02-05401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L535)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el alcance de una revocación sobre el respaldo y su decisión histórica.
- **Implementación.** Registrar la revocación y excluir la verificación del cálculo público.
- **Validaciones.** Comprobar que el ajuste público use la causa prevista y respete el detalle restringido.
- **Pruebas.** Revocar una verificación vigente y comparar los 30 puntos privados con los 10 públicos esperados.

<a name="hu-055"></a>

### HU-055 · Consultar la galería de un huerto

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como visitante, quiero abrir su galería pública para conocer el avance con las evidencias autorizadas.  
**Trazabilidad.** [RF-003](07_ERS_V2_techmOS.md#rf-003), [RF-057](07_ERS_V2_techmOS.md#rf-057), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13)

<a name="hu-055-ca-01"></a>
<a name="p-v2-08-05501"></a>

#### CA-01 · Galería pública

**Escenario excepcional o problemático**  
**Dado** un huerto publicado con una foto autorizada, una privada y otra de una revisión histórica,  
**cuando** una persona sin sesión abre la galería e intenta consultar los archivos restringidos,  
**entonces** solo la foto vigente autorizada aparece con su contexto y las demás siguen restringidas.  
**Verificación prevista.** Prueba · **P-V2-08-05501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L346)

**Tareas de implementación y verificación**

- **Diseño.** Definir qué foto y contexto son públicos para un huerto elegible.
- **Implementación.** Consultar en galería las evidencias vigentes autorizadas.
- **Validaciones.** Comprobar que archivos privados e históricos sigan restringidos.
- **Pruebas.** Abrir una galería con fotos pública, privada e histórica y comprobar sus accesos.

<a name="hu-056"></a>

### HU-056 · Publicar una fotografía de avance

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero habilitar la visibilidad de una foto vigente para mostrar evidencia del huerto a visitantes.  
**Trazabilidad.** [RF-127](07_ERS_V2_techmOS.md#rf-127)

<a name="hu-056-ca-01"></a>
<a name="p-v2-08-05601"></a>

#### CA-01 · Publicación de evidencia

**Escenario ideal**  
**Dada** una foto vigente privada de un huerto público,  
**cuando** el líder autorizado cambia su visibilidad,  
**entonces** solo esa foto se incorpora a la galería. Las revisiones históricas y otras fotos no cambian.  
**Verificación prevista.** Prueba · **P-V2-08-05601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L346) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/ciclo.spec.ts#L22)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la facultad para habilitar una foto y su relación con la revisión actual.
- **Implementación.** Modificar solo la visibilidad de la evidencia seleccionada.
- **Validaciones.** Comprobar que el historial de fotos y las demás evidencias conserven sus permisos.
- **Pruebas.** Autorizar una foto vigente y comparar su galería con el estado anterior.

<a name="hu-057"></a>

### HU-057 · Adjuntar un clip de seguimiento

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero adjuntar un clip admitido a una actividad para ilustrar su práctica con una evidencia adicional.  
**Trazabilidad.** [RF-058](07_ERS_V2_techmOS.md#rf-058)

<a name="hu-057-ca-01"></a>
<a name="p-v2-08-05701"></a>

#### CA-01 · Clip válido y rechazo de un archivo inválido

**Escenario excepcional o problemático**  
**Dada** una actividad con foto de un huerto que el líder puede gestionar,  
**cuando** adjunta un MP4 con video H.264 de hasta 30 s y 5 MiB y en la variante negativa intenta adjuntar un archivo inválido,  
**entonces** el válido queda asociado a la revisión del hecho con la visibilidad de su evidencia. El archivo inválido produce MSG-04 en `clip` y se conserva la evidencia registrada.  
**Verificación prevista.** Prueba · **P-V2-08-05701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/agenda/AgendaClipPruebaIntegracion.java#L91) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/agenda-clip.spec.ts#L74)

**Tareas de implementación y verificación**

- **Diseño.** Aplicar los límites de formato, duración, tamaño y visibilidad de RF-058.
- **Implementación.** Vincular el clip admitido a la actividad conservando la visibilidad acordada.
- **Validaciones.** Comprobar rechazo de archivos fuera de límite.
- **Pruebas.** Probar un clip válido, contenedor o códec inválidos, fronteras de duración y tamaño y acceso público según el estado de la foto.

<a name="hu-058"></a>

### HU-058 · Consultar un aviso de la agenda

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero consultar un aviso de la agenda de mi huerto para recordar cuándo debo realizar la labor.  
**Trazabilidad.** [RF-083](07_ERS_V2_techmOS.md#rf-083)

<a name="hu-058-ca-01"></a>
<a name="p-v2-08-05801"></a>

#### CA-01 · Aviso en la víspera y el día de la labor

**Escenario ideal**  
**Dada** una labor registrada en la agenda de un huerto,  
**cuando** su líder consulta los avisos el día local anterior o el día previsto,  
**entonces** ve la labor, la fecha y un enlace a su agenda. Fuera de ese período o para un líder sin autorización en ese huerto, el aviso queda fuera de la vista.  
**Verificación prevista.** Prueba · **P-V2-08-05801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/agenda/AgendaClipPruebaIntegracion.java#L151) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/agenda-clip.spec.ts#L36)

**Tareas de implementación y verificación**

- **Diseño.** Definir la ventana del aviso por fecha local del huerto y el enlace a la agenda.
- **Implementación.** Presentar el aviso de la agenda a su destinatario autorizado.
- **Validaciones.** Comprobar que el aviso preserve la distinción entre plan y actividad realizada.
- **Pruebas.** Controlar el reloj y comprobar antes, durante y después de la ventana, incluida la variante en Galápagos.

<a name="hu-059"></a>

### HU-059 · Agendar una labor futura

**Prioridad.** Media. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero planificar una labor futura para distinguirla de los hechos realizados.  
**Trazabilidad.** [RF-144](07_ERS_V2_techmOS.md#rf-144)

<a name="hu-059-ca-01"></a>
<a name="p-v2-08-05901"></a>

#### CA-01 · Planificación diferenciada

**Escenario ideal**  
**Dado** un líder autorizado y una labor con nombre válido y fecha posterior al día local de su huerto,  
**cuando** confirma la fecha prevista,  
**entonces** la labor aparece como planificada en la agenda. La bitácora de hechos y el puntaje conservan sus valores previos.  
**Verificación prevista.** Prueba · **P-V2-08-05901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/agenda/AgendaClipPruebaIntegracion.java#L130) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/agenda-clip.spec.ts#L36)

**Tareas de implementación y verificación**

- **Diseño.** Precisar los campos de labor y fecha prevista y sus validaciones.
- **Implementación.** Registrar una planificación diferenciada de la bitácora.
- **Validaciones.** Comprobar pertenencia al huerto y ausencia de efectos en evidencias o puntaje.
- **Pruebas.** Agendar una labor y comparar agenda, bitácora y puntaje. Comprobar el rechazo de la fecha de hoy y de fechas anteriores.

<a name="hu-060"></a>

### HU-060 · Registrar un recurso de bodega

**Prioridad.** Media. **Paquete.** I2-05.  
**Historia.** Como líder autorizado, quiero identificar un recurso y su unidad para localizarlo en el espacio asignado.  
**Trazabilidad.** [RF-060](07_ERS_V2_techmOS.md#rf-060)

<a name="hu-060-ca-01"></a>
<a name="p-v2-09-06001"></a>

#### CA-01 · Recurso guardado

**Escenario ideal**  
**Dado** un espacio que admite semillas y material de propagación,  
**cuando** se agrega un recurso permitido,  
**entonces** se puede identificar por nombre, categoría, ubicación y unidad.  
**Verificación prevista.** Prueba · **P-V2-09-06001**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L127) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L17)

**Tareas de implementación y verificación**

- **Diseño.** Definir categorías, unidad y espacio de un recurso de bodega.
- **Implementación.** Identificar el recurso almacenado y su ubicación.
- **Validaciones.** Comprobar que la categoría corresponda al espacio y la unidad quede registrada.
- **Pruebas.** Crear un recurso de propagación en un espacio admitido y consultar su ficha.

<a name="hu-061"></a>

### HU-061 · Registrar movimientos de bodega

**Prioridad.** Alta. **Paquete.** I2-05.  
**Historia.** Como líder autorizado, quiero confirmar un movimiento de existencias para mantener actualizada la cantidad del recurso en su unidad.  
**Trazabilidad.** [RF-063](07_ERS_V2_techmOS.md#rf-063), [RF-064](07_ERS_V2_techmOS.md#rf-064), [RF-104](07_ERS_V2_techmOS.md#rf-104), [RF-124](07_ERS_V2_techmOS.md#rf-124), [RF-147](07_ERS_V2_techmOS.md#rf-147), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14)

<a name="hu-061-ca-01"></a>
<a name="p-v2-09-06101"></a>

#### CA-01 · Existencias y movimientos

**Escenario ideal**  
**Dado** un recurso con 10 unidades de entrada confirmadas,  
**cuando** se confirma una salida de 3 unidades,  
**entonces** el historial muestra ambos movimientos con actor y motivo y las existencias quedan en 7 unidades.  
**Verificación prevista.** Prueba · **P-V2-09-06101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L149) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L17)

<a name="hu-061-ca-02"></a>
<a name="p-v2-09-06102"></a>

#### CA-02 · Existencia insuficiente

**Escenario excepcional o problemático**  
**Dado** un recurso con 7 unidades disponibles,  
**cuando** se solicita retirar 8 unidades,  
**entonces** aparece MSG-35 y las existencias continúan en 7 sin nueva salida. Una salida de 7 deja cero en el caso de frontera.  
**Verificación prevista.** Prueba · **P-V2-09-06102**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L149) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L17)

<a name="hu-061-ca-03"></a>
<a name="p-v2-09-06103"></a>

#### CA-03 · Cantidad no admitida

**Escenario excepcional o problemático**  
**Dado** un recurso con unidad definida y existencias de 7 unidades,  
**cuando** el líder intenta confirmar una cantidad de cero o negativa en su unidad,  
**entonces** se muestra MSG-37 junto a la cantidad y las existencias siguen en 7 sin nuevo movimiento.  
**Verificación prevista.** Prueba · **P-V2-09-06103**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L149)

<a name="hu-061-ca-04"></a>
<a name="p-v2-09-06104"></a>

#### CA-04 · Movimiento repetido

**Escenario excepcional o problemático**  
**Dada** una salida confirmada cuya respuesta no llegó,  
**cuando** se reintenta y se consulta las existencias,  
**entonces** se recupera el resultado anterior y no se aplica una segunda salida.  
**Verificación prevista.** Prueba · **P-V2-09-06104**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L179)

<a name="hu-061-ca-05"></a>
<a name="p-v2-09-06105"></a>

#### CA-05 · Unidad no admitida

**Escenario excepcional o problemático**  
**Dado** un recurso con existencias de 7 kg y cantidad positiva en el formulario,  
**cuando** el líder solicita un movimiento en litros,  
**entonces** se muestra MSG-55 junto a la unidad, permanecen los 7 kg y no se registra un movimiento.  
**Verificación prevista.** Prueba · **P-V2-09-06105**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L149) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L17)

**Tareas de implementación y verificación**

- **Diseño.** Precisar las reglas de cantidad, unidad y consistencia de las existencias.
- **Implementación.** Registrar entradas y salidas confirmadas con trazabilidad y reintento único.
- **Validaciones.** Comprobar que una salida excesiva o inválida conserve el historial y las existencias.
- **Pruebas.** Probar frontera cero resultante, unidad distinta, cantidad inválida y reenvío.

<a name="hu-062"></a>

### HU-062 · Ubicar un lote en bodega

**Prioridad.** Alta. **Paquete.** I2-05.  
**Historia.** Como líder autorizado, quiero asociar el lote al espacio adecuado para encontrar su origen y etiqueta desde su ubicación.  
**Trazabilidad.** [RF-062](07_ERS_V2_techmOS.md#rf-062)

<a name="hu-062-ca-01"></a>
<a name="p-v2-09-06201"></a>

#### CA-01 · Lote ubicado

**Escenario ideal**  
**Dado** un lote identificado y un espacio de conservación propio,  
**cuando** se vincula el lote a ese espacio,  
**entonces** se puede consultar desde la ubicación con su cosecha de origen y etiqueta.  
**Verificación prevista.** Prueba · **P-V2-09-06201**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L243)

**Tareas de implementación y verificación**

- **Diseño.** Definir la asociación entre lote vigente, espacio de conservación y huerto.
- **Implementación.** Vincular la ubicación del lote con su cosecha y etiqueta.
- **Validaciones.** Comprobar ámbito, finalidad del espacio y procedencia del lote.
- **Pruebas.** Ubicar un lote válido y comprobar el acceso a su etiqueta desde el espacio.

<a name="hu-063"></a>

### HU-063 · Consultar el estado de un lote

**Prioridad.** Alta. **Paquete.** I2-05.  
**Historia.** Como líder autorizado, quiero consultar la fecha y estado informado del lote para priorizar la revisión de sus existencias.  
**Trazabilidad.** [RF-065](07_ERS_V2_techmOS.md#rf-065), [RF-103](07_ERS_V2_techmOS.md#rf-103), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-063-ca-01"></a>
<a name="p-v2-09-06301"></a>

#### CA-01 · Caducidad registrada o ausente

**Escenario excepcional o problemático**  
**Dados** dos lotes de referencia, uno con fecha transcurrida y otro sin fecha,  
**cuando** se consulta cada lote,  
**entonces** el primero muestra la fecha y estado correspondientes y el segundo muestra MSG-48.  
**Verificación prevista.** Prueba · **P-V2-09-06301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L285) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L76)

<a name="hu-063-ca-02"></a>
<a name="p-v2-09-06302"></a>

#### CA-02 · Etiqueta atribuida y estable

**Escenario ideal**  
**Dado** un lote vinculado a una versión de ficha y otro campo que esa fuente omite,  
**cuando** se consulta la etiqueta antes y después de una actualización de catálogo,  
**entonces** los datos mostrados coinciden con la referencia del lote, el campo ausente indica MSG-41 y su versión previa se mantiene.  
**Verificación prevista.** Inspección · **P-V2-09-06302**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L303) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L76)

**Tareas de implementación y verificación**

- **Diseño.** Definir la consulta de fecha informada, caducidad y referencia de etiqueta.
- **Implementación.** Mostrar fecha, estado y versión de la ficha asignada al lote.
- **Validaciones.** Comprobar fecha faltante y preservación de etiquetas tras actualizar el catálogo.
- **Pruebas.** Preparar un lote con fecha transcurrida, otro sin fecha y una actualización de ficha.

<a name="hu-064"></a>

### HU-064 · Resolver la actividad educativa

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como participante vinculado, quiero responder la pregunta de la misión para comprender el criterio antes de documentar mi práctica.  
**Trazabilidad.** [RF-111](07_ERS_V2_techmOS.md#rf-111), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06)

<a name="hu-064-ca-01"></a>
<a name="p-v2-10-06401"></a>

#### CA-01 · Retroalimentación educativa

**Escenario excepcional o problemático**  
**Dada** una pregunta de aplicación con referencia,  
**cuando** el participante elige una opción incorrecta y vuelve a intentar,  
**entonces** se explica el criterio correcto y puede responder otra vez.  
**Verificación prevista.** Prueba · **P-V2-10-06401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la pregunta de aplicación, la referencia y su criterio de respuesta.
- **Implementación.** Presentar la explicación y habilitar el reintento educativo.
- **Validaciones.** Comprobar que errar la pregunta permita continuar aprendiendo sin acreditar el hito.
- **Pruebas.** Seleccionar una respuesta errada, leer su explicación y volver a intentar.

<a name="hu-065"></a>

### HU-065 · Solicitar la atribución de mi contribución

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como participante vinculado, quiero solicitar que se reconozca mi contribución a una misión para dejar mi práctica disponible para revisión.  
**Trazabilidad.** [RF-148](07_ERS_V2_techmOS.md#rf-148)

<a name="hu-065-ca-01"></a>
<a name="p-v2-10-06501"></a>

#### CA-01 · Solicitud de atribución

**Escenario ideal**  
**Dado** un participante vinculado con actividad educativa completada de una misión del huerto,  
**cuando** solicita que el líder confirme su aporte,  
**entonces** la solicitud identifica a la persona, misión y huerto, queda pendiente y no añade puntos personales.  
**Verificación prevista.** Prueba · **P-V2-10-06501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

**Tareas de implementación y verificación**

- **Diseño.** Delimitar quién puede solicitar reconocimiento de una contribución y a qué misión.
- **Implementación.** Crear la solicitud con identidad, huerto, campaña y revisión pendiente.
- **Validaciones.** Comprobar pertenencia y actividad educativa completada.
- **Pruebas.** Solicitar reconocimiento y revisar que todavía se conserve el puntaje personal anterior.

<a name="hu-066"></a>

### HU-066 · Rectificar mi hito al corregir su evidencia

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero corregir el respaldo de un hito para mantener los puntajes coherentes con las prácticas acreditadas.  
**Trazabilidad.** [RF-046](07_ERS_V2_techmOS.md#rf-046), [RF-070](07_ERS_V2_techmOS.md#rf-070), [RF-074](07_ERS_V2_techmOS.md#rf-074), [RF-114](07_ERS_V2_techmOS.md#rf-114), [RF-145](07_ERS_V2_techmOS.md#rf-145), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-066-ca-01"></a>
<a name="p-v2-10-06601"></a>

#### CA-01 · Corrección del único respaldo verificado

**Escenario excepcional o problemático**  
**Dado que** H1 tiene 30 verificados en tablero y ranking, 20 de un hito cuyo único respaldo incluye una foto revisada,  
**cuando** el líder confirma el reemplazo de esa foto,  
**entonces** el control de foto y el respaldo quedan pendientes, el tablero indica hito pendiente de revisión y ambos puntajes bajan a 10 desde la primera consulta tras el cambio. La verificación anterior queda en historial.  
**Verificación prevista.** Prueba · **P-V2-10-06601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

<a name="hu-066-ca-02"></a>
<a name="p-v2-10-06602"></a>

#### CA-02 · Respaldo alternativo verificado

**Escenario excepcional o problemático**  
**Dado que** H1 tiene 30 verificados y dos respaldos completos, vigentes y ya verificados que acreditan el mismo hito de 20,  
**cuando** el líder corrige una evidencia de uno de los respaldos,  
**entonces** el otro sostiene 30 verificados en tablero y ranking con una sola recompensa.  
**Verificación prevista.** Prueba · **P-V2-10-06602**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L479)

<a name="hu-066-ca-03"></a>
<a name="p-v2-10-06603"></a>

#### CA-03 · Único respaldo que deja de cumplir

**Escenario excepcional o problemático**  
**Dado que** H1 tiene 30 verificados y el hito de 20 solo se sustenta en una siembra elegible,  
**cuando** el líder cambia su instante a una fase no conforme mediante una corrección confirmada,  
**entonces** los puntajes privado y público quedan en 10, el hito indica condición incumplida y la versión previa queda en historial.  
**Verificación prevista.** Prueba · **P-V2-10-06603**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

<a name="hu-066-ca-04"></a>
<a name="p-v2-10-06604"></a>

#### CA-04 · Respaldo alternativo solo reportado

**Escenario excepcional o problemático**  
**Dado que** H1 tiene 30 verificados con un respaldo de 20 y otro respaldo completo confirmado por el líder sin verificación MSP para ese mismo hito,  
**cuando** el líder corrige el respaldo verificado,  
**entonces** el tablero conserva 30, con 20 reportados por el respaldo alternativo, y el ranking muestra 10.  
**Verificación prevista.** Prueba · **P-V2-10-06604**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L494)

<a name="hu-066-ca-05"></a>
<a name="p-v2-10-06605"></a>

#### CA-05 · Nota ajena a las condiciones revisadas

**Escenario excepcional o problemático**  
**Dado** un hito verificado de 20 con respaldo vigente y una nota de seguimiento independiente,  
**cuando** se actualiza la nota sin cambiar los datos, foto, controles ni vínculos del respaldo,  
**entonces** continúan los 20 verificados y se conserva la decisión vigente. La nota queda en su historial.  
**Verificación prevista.** Prueba · **P-V2-10-06605**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L549)

<a name="hu-066-ca-06"></a>
<a name="p-v2-10-06606"></a>

#### CA-06 · Cambio de un dato aplicado a la elegibilidad

**Escenario excepcional o problemático**  
**Dado** un hito de siembra verificado con un cultivo y una fecha vinculados a la regla vigente,  
**cuando** se corrige la fecha a otro día conforme dentro de la campaña,  
**entonces** el cálculo sigue conforme, la verificación anterior queda histórica y el tablero y ranking pierden los 20 hasta las nuevas revisiones que correspondan.  
**Verificación prevista.** Prueba · **P-V2-10-06606**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L562)

**Tareas de implementación y verificación**

- **Diseño.** Identificar los campos que cambian un respaldo y modelar la transición por cada revisión corregida.
- **Implementación.** Recalcular tablero y ranking según las versiones vigentes al corregir foto o dato de elegibilidad.
- **Validaciones.** Comprobar controles afectados, vigencia de verificaciones, respaldos alternativos y una sola recompensa por hito.
- **Pruebas.** Ejecutar la secuencia de 30 a 10, los dos tipos de respaldo alternativo, el cambio de fecha conforme y la nota independiente.

<a name="hu-067"></a>

### HU-067 · Entender un ajuste de puntos públicos

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como visitante, quiero consultar el resumen público de un cambio de puntaje para comprender la nueva posición del huerto.  
**Trazabilidad.** [RF-128](07_ERS_V2_techmOS.md#rf-128), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06)

<a name="hu-067-ca-01"></a>
<a name="p-v2-10-06701"></a>

#### CA-01 · Resumen público del ajuste

**Escenario ideal**  
**Dado** un huerto elegible con el ajuste de 30 a 10 del hito de siembra,  
**cuando** un visitante consulta el historial público del período,  
**entonces** ve el hito, el motivo público «Evidencia corregida», el instante, la regla, los puntos 30 y 10 y la variación de −20. Los motivos privados y archivos están restringidos.  
**Verificación prevista.** Prueba · **P-V2-10-06701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L444) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L62)

**Tareas de implementación y verificación**

- **Diseño.** Definir los datos permitidos del resumen público de un ajuste.
- **Implementación.** Mostrar el antes, después, variación, instante, regla y causa pública en el ranking.
- **Validaciones.** Comprobar que el detalle del motivo y los archivos queden en su ámbito.
- **Pruebas.** Consultar como visitante el ajuste de 30 a 10 y contrastar con el expediente privado.

<a name="hu-068"></a>

### HU-068 · Comparar comunidades en el ranking

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como visitante, quiero consultar el ranking comunitario para comparar los resultados de las comunidades bajo la misma regla.  
**Trazabilidad.** [RF-073](07_ERS_V2_techmOS.md#rf-073), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-068-ca-01"></a>
<a name="p-v2-10-06801"></a>

#### CA-01 · Ranking comunitario

**Escenario ideal**  
**Dada** una comunidad con huertos de 10 y 30 puntos verificados y otra con un huerto de 20, todos elegibles,  
**cuando** se consulta el ranking del mismo período por comunidad,  
**entonces** la primera se clasifica con 30 puntos, la segunda con 20 y se indica la regla del mejor huerto.  
**Verificación prevista.** Prueba · **P-V2-10-06801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L612)

**Tareas de implementación y verificación**

- **Diseño.** Definir el uso del mejor huerto y la regla de posición de comunidades.
- **Implementación.** Calcular el ranking comunitario solo con huertos elegibles del período.
- **Validaciones.** Comprobar que una comunidad no sume recompensas de varios huertos para su posición.
- **Pruebas.** Comparar una comunidad con huertos de 10 y 30 puntos frente a otra con 20.

<a name="hu-069"></a>

### HU-069 · Reconocer un talento

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero acreditar un talento con su evidencia para reconocer una habilidad demostrada por un integrante.  
**Trazabilidad.** [RF-072](07_ERS_V2_techmOS.md#rf-072), [RF-138](07_ERS_V2_techmOS.md#rf-138)

<a name="hu-069-ca-01"></a>
<a name="p-v2-10-06901"></a>

#### CA-01 · Talento reconocido

**Escenario ideal**  
**Dado** un integrante y una evidencia que satisface el criterio acordado de un talento,  
**cuando** el líder confirma el reconocimiento,  
**entonces** se conserva talento interno, criterio, evidencia, evaluador y fecha.  
**Verificación prevista.** Prueba · **P-V2-10-06901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

<a name="hu-069-ca-02"></a>
<a name="p-v2-10-06902"></a>

#### CA-02 · Pérdida de sustento

**Escenario excepcional o problemático**  
**Dado** un talento y un nivel que dependen de una evidencia corregida,  
**cuando** la revisión deja de sostener el reconocimiento,  
**entonces** se recalcula su vigencia y el nivel que dependa de él. La vista explica el ajuste.  
**Verificación prevista.** Prueba · **P-V2-10-06902**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el criterio mínimo y la evidencia de un talento interno.
- **Implementación.** Guardar la evaluación y su autor y actualizar su vigencia si cambia la evidencia.
- **Validaciones.** Comprobar el efecto sobre el nivel que dependa de ese talento.
- **Pruebas.** Certificar un talento de prueba y corregir después su único respaldo.

<a name="hu-070"></a>

### HU-070 · Consultar el foro publicado

**Prioridad.** Alta. **Paquete.** I2-07.  
**Historia.** Como visitante, quiero leer los aportes públicos del foro para conocer experiencias de otras comunidades.  
**Trazabilidad.** [RF-076](07_ERS_V2_techmOS.md#rf-076), [RF-081](07_ERS_V2_techmOS.md#rf-081)

<a name="hu-070-ca-01"></a>
<a name="p-v2-11-07001"></a>

#### CA-01 · Lectura pública

**Escenario ideal**  
**Dado** un tema publicado con respuestas aprobadas y pendientes,  
**cuando** un visitante sin cuenta abre el foro,  
**entonces** ve solo las versiones publicadas con identidad visible, comunidad y fecha admitidas.  
**Verificación prevista.** Prueba · **P-V2-11-07001**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L109) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L36)

<a name="hu-070-ca-02"></a>
<a name="p-v2-11-07002"></a>

#### CA-02 · Reglas accesibles

**Escenario ideal**  
**Dada** una persona en registro o en el foro,  
**cuando** consulta las reglas de participación,  
**entonces** puede leer el texto vigente y saber quién tiene la facultad de moderar.  
**Verificación prevista.** Demostración · **P-V2-11-07002**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L309)

**Tareas de implementación y verificación**

- **Diseño.** Definir la vista pública de temas, respuestas y reglas de participación.
- **Implementación.** Presentar las versiones aprobadas con identidad y contexto autorizados.
- **Validaciones.** Comprobar que las versiones pendientes y sus decisiones sigan restringidas.
- **Pruebas.** Abrir como visitante un tema con respuestas públicas y pendientes.

<a name="hu-071"></a>

### HU-071 · Responder un tema

**Prioridad.** Alta. **Paquete.** I2-07.  
**Historia.** Como participante con vínculo vigente, quiero enviar una respuesta a un tema público para contribuir a una conversación de la comunidad.  
**Trazabilidad.** [RF-078](07_ERS_V2_techmOS.md#rf-078)

<a name="hu-071-ca-01"></a>
<a name="p-v2-11-07101"></a>

#### CA-01 · Respuesta entre comunidades

**Escenario ideal**  
**Dado** un tema público de C1 y un participante activo de C2,  
**cuando** envía una respuesta,  
**entonces** queda pendiente asociada al tema para revisión del líder de C2.  
**Verificación prevista.** Prueba · **P-V2-11-07101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L146)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el vínculo de una respuesta con el tema y la comunidad autora.
- **Implementación.** Registrar la versión pendiente para la comunidad del participante.
- **Validaciones.** Comprobar a qué líder corresponde decidir la publicación.
- **Pruebas.** Responder desde C2 en un tema publicado por C1 y revisar su destino.

<a name="hu-072"></a>

### HU-072 · Consultar el estado de mi aporte del foro

**Prioridad.** Media. **Paquete.** I2-07.  
**Historia.** Como participante con vínculo vigente, quiero consultar el estado de mi versión enviada para saber si requiere cambios para publicarse.  
**Trazabilidad.** [RF-152](07_ERS_V2_techmOS.md#rf-152)

<a name="hu-072-ca-01"></a>
<a name="p-v2-11-07201"></a>

#### CA-01 · Estado del aporte propio

**Escenario excepcional o problemático**  
**Dado** un participante con un tema rechazado, una respuesta pendiente y otra publicada,  
**cuando** consulta sus aportes,  
**entonces** ve los estados de las versiones y el motivo del rechazo aplicable, con el expediente privado de otras personas restringido.  
**Verificación prevista.** Prueba · **P-V2-11-07201**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L180) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L78)

**Tareas de implementación y verificación**

- **Diseño.** Identificar los estados y motivos que puede consultar el autor del aporte.
- **Implementación.** Presentar su historial de versiones y la decisión aplicable.
- **Validaciones.** Comprobar alcance por autor y restricción de expedientes ajenos.
- **Pruebas.** Consultar aportes propios en estados publicado, pendiente y rechazado.

<a name="hu-073"></a>

### HU-073 · Rechazar un aporte pendiente

**Prioridad.** Media. **Paquete.** I2-07.  
**Historia.** Como líder autorizado, quiero rechazar con motivo una versión pendiente de mi comunidad para indicar a su autor qué regla debe atender.  
**Trazabilidad.** [RF-115](07_ERS_V2_techmOS.md#rf-115), [RF-139](07_ERS_V2_techmOS.md#rf-139), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-073-ca-01"></a>
<a name="p-v2-11-07301"></a>

#### CA-01 · Rechazo motivado

**Escenario excepcional o problemático**  
**Dado** un aporte pendiente que requiere cambios,  
**cuando** su líder lo rechaza con motivo,  
**entonces** continúa privado y el autor ve MSG-46 con la decisión.  
**Verificación prevista.** Prueba · **P-V2-11-07301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L180) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L78)

<a name="hu-073-ca-02"></a>
<a name="p-v2-11-07302"></a>

#### CA-02 · Indicación medicinal sin respaldo

**Escenario excepcional o problemático**  
**Dada** una versión pendiente de mi comunidad con una indicación medicinal sin fuente institucional autorizada,  
**cuando** el líder autorizado aplica la regla de revisión y registra su rechazo,  
**entonces** la versión permanece privada y el autor ve MSG-46 con el motivo.  
**Verificación prevista.** Prueba · **P-V2-11-07302**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L180)

**Tareas de implementación y verificación**

- **Diseño.** Precisar causas de rechazo y texto visible para el autor según la regla del foro.
- **Implementación.** Guardar motivo y regla del rechazo de una versión pendiente.
- **Validaciones.** Comprobar que la versión siga privada tras la decisión del líder de su comunidad.
- **Pruebas.** Rechazar un aporte genérico y otro con indicación medicinal sin fuente autorizada.

<a name="hu-074"></a>

### HU-074 · Editar un aporte propio

**Prioridad.** Media. **Paquete.** I2-07.  
**Historia.** Como participante con vínculo vigente, quiero enviar una edición de mi aporte para actualizar mi experiencia mediante la revisión correspondiente.  
**Trazabilidad.** [RF-082](07_ERS_V2_techmOS.md#rf-082)

<a name="hu-074-ca-01"></a>
<a name="p-v2-11-07401"></a>

#### CA-01 · Edición pendiente

**Escenario excepcional o problemático**  
**Dado** un tema publicado que su autor edita,  
**cuando** se envía la edición y se consulta el foro antes de su aprobación,  
**entonces** se mantiene la versión aprobada y el cambio queda pendiente.  
**Verificación prevista.** Prueba · **P-V2-11-07401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L228) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L78)

**Tareas de implementación y verificación**

- **Diseño.** Definir la separación entre la edición pendiente y la versión aprobada.
- **Implementación.** Guardar el cambio del autor para una nueva revisión.
- **Validaciones.** Comprobar que la publicación anterior continúe visible antes de la decisión.
- **Pruebas.** Editar un aporte publicado y consultar como visitante antes de aprobar.

<a name="hu-075"></a>

### HU-075 · Retirar un aporte publicado

**Prioridad.** Alta. **Paquete.** I2-07.  
**Historia.** Como moderador facultado, quiero retirar de mi ámbito un aporte publicado que incumple las reglas para proteger la consulta pública del foro.  
**Trazabilidad.** [RF-080](07_ERS_V2_techmOS.md#rf-080), [RF-158](07_ERS_V2_techmOS.md#rf-158), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16)

<a name="hu-075-ca-01"></a>
<a name="p-v2-11-07501"></a>

#### CA-01 · Retiro del foro

**Escenario excepcional o problemático**  
**Dado** un aporte publicado y un moderador de ámbito válido,  
**cuando** el moderador retira con regla y motivo,  
**entonces** desaparece de consulta pública junto con respuestas dependientes y se conserva su historial autorizado.  
**Verificación prevista.** Prueba · **P-V2-11-07501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L260) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/foro.spec.ts#L36)

<a name="hu-075-ca-02"></a>
<a name="p-v2-11-07502"></a>

#### CA-02 · Indicación medicinal publicada sin respaldo

**Escenario excepcional o problemático**  
**Dado** un aporte publicado con indicación medicinal que carece de fuente institucional autorizada,  
**cuando** el moderador facultado registra el retiro bajo la regla aplicable,  
**entonces** desaparecen esa versión y sus respuestas dependientes de la consulta pública. El historial autorizado conserva actor, regla y motivo.  
**Verificación prevista.** Prueba · **P-V2-11-07502**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/foro/ForoPruebaIntegracion.java#L260)

**Tareas de implementación y verificación**

- **Diseño.** Definir el efecto del retiro de un aporte sobre sus respuestas.
- **Implementación.** Registrar el retiro motivado y excluir el contenido afectado de la vista pública.
- **Validaciones.** Comprobar el ámbito del moderador y la conservación del historial.
- **Pruebas.** Retirar un tema publicado y un aporte con indicación medicinal sin respaldo.

<a name="hu-076"></a>

### HU-076 · Registrar un cuidado

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar un cuidado del cultivo para conservar la evidencia de su avance.  
**Trazabilidad.** [RF-051](07_ERS_V2_techmOS.md#rf-051), [RF-096](07_ERS_V2_techmOS.md#rf-096)

<a name="hu-076-ca-01"></a>
<a name="p-v2-06-07601"></a>

#### CA-01 · Cuidado del cultivo

**Escenario ideal**  
**Dado** un cultivo propio y un riego, deshierbe, replante o aporque documentado,  
**cuando** se guarda un cuidado,  
**entonces** la bitácora registra tipo, momento, evidencia y técnica. Para riego, se distinguen fuente de agua y medio.  
**Verificación prevista.** Prueba · **P-V2-06-07601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L190)

**Tareas de implementación y verificación**

- **Diseño.** Precisar los datos por tipo de cuidado y la procedencia del agua en riego.
- **Implementación.** Guardar el cuidado del cultivo y su evidencia cronológica.
- **Validaciones.** Comprobar pertenencia y datos exigidos según el tipo de cuidado.
- **Pruebas.** Probar riego, deshierbe, replante y aporque con los datos aplicables.

<a name="hu-077"></a>

### HU-077 · Registrar el baño previo a la cosecha

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar el baño previo del cultivo para comprobar su lugar en la secuencia del ciclo.  
**Trazabilidad.** [RF-052](07_ERS_V2_techmOS.md#rf-052), [RF-096](07_ERS_V2_techmOS.md#rf-096)

<a name="hu-077-ca-01"></a>
<a name="p-v2-06-07701"></a>

#### CA-01 · Baño previo vinculado

**Escenario ideal**  
**Dado** un cultivo y evidencia del baño realizado,  
**cuando** el líder confirma el registro,  
**entonces** se guardan fecha, cultivo y foto del baño. Al vincularlo a una cosecha, se comprueban el cultivo y el orden de los hechos. El líder revisa en el checklist si el baño ocurrió antes de esa cosecha.  
**Verificación prevista.** Prueba · **P-V2-06-07701**.

**Tareas de implementación y verificación**

- **Diseño.** Conservar la regla de secuencia del mismo cultivo y la comprobación humana de anterioridad de D-05.
- **Implementación.** Registrar baño, instante, foto y vínculo con su cosecha.
- **Validaciones.** Comprobar que el hecho y su relación permitan verificar la secuencia.
- **Pruebas.** Probar un vínculo válido, un baño posterior y un baño de otro cultivo. Comprobar la revisión humana de anterioridad.

<a name="hu-078"></a>

### HU-078 · Registrar el ritual de gratitud

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar el ritual de gratitud vinculado a la cosecha para conservar el contexto de la práctica.  
**Trazabilidad.** [RF-156](07_ERS_V2_techmOS.md#rf-156)

<a name="hu-078-ca-01"></a>
<a name="p-v2-06-07801"></a>

#### CA-01 · Ritual de gratitud vinculado

**Escenario ideal**  
**Dada** una cosecha y los datos declarados de su ritual de gratitud,  
**cuando** el líder confirma la cosecha con la declaración de gratitud,  
**entonces** se conserva esa declaración como parte de la versión del hecho, identificable con su fecha y foto de cosecha.  
**Verificación prevista.** Prueba · **P-V2-06-07801**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar cómo se registra la declaración del ritual y su relación con la cosecha.
- **Implementación.** Conservar la declaración de gratitud junto a los datos versionados del hecho de cosecha.
- **Validaciones.** Comprobar que la declaración del líder quede distinguida de los cálculos automáticos.
- **Pruebas.** Registrar una cosecha con su declaración de gratitud y consultar la declaración con la fecha y foto de su revisión.

<a name="hu-079"></a>

### HU-079 · Registrar la limpieza

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar la limpieza vinculada a la cosecha para preservar la trazabilidad de la poscosecha.  
**Trazabilidad.** [RF-054](07_ERS_V2_techmOS.md#rf-054), [RF-096](07_ERS_V2_techmOS.md#rf-096)

<a name="hu-079-ca-01"></a>
<a name="p-v2-06-07901"></a>

#### CA-01 · Limpieza vinculada

**Escenario ideal**  
**Dada** una cosecha registrada y el procedimiento declarado,  
**cuando** se confirma la limpieza con foto,  
**entonces** queda accesible el hecho y su cosecha de origen con fecha y lugar.  
**Verificación prevista.** Prueba · **P-V2-06-07901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L385)

**Tareas de implementación y verificación**

- **Diseño.** Precisar los datos de limpieza y la cosecha que determina su procedencia.
- **Implementación.** Registrar procedimiento, lugar, fecha y foto del hecho de limpieza.
- **Validaciones.** Comprobar la pertenencia de la cosecha y la trazabilidad de origen.
- **Pruebas.** Registrar una limpieza y recuperar el hecho y la cosecha relacionada.

<a name="hu-080"></a>

### HU-080 · Registrar el secado

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero documentar las fechas y condiciones de secado para compararlas con la práctica de referencia.  
**Trazabilidad.** [RF-096](07_ERS_V2_techmOS.md#rf-096), [RF-102](07_ERS_V2_techmOS.md#rf-102)

<a name="hu-080-ca-01"></a>
<a name="p-v2-06-08001"></a>

#### CA-01 · Secado documentado

**Escenario ideal**  
**Dada** una cosecha y sus fechas de secado,  
**cuando** se registra lugar, condiciones y foto,  
**entonces** queda accesible el intervalo de secado frente a su referencia, sin convertirlo en una validación automática de calidad física.  
**Verificación prevista.** Prueba · **P-V2-06-08001**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L385)

**Tareas de implementación y verificación**

- **Diseño.** Definir desde qué fechas y condiciones se compara el secado.
- **Implementación.** Guardar cosecha, intervalo, lugar, condiciones y foto.
- **Validaciones.** Comprobar la duración informada frente a la referencia sin atribuir al cálculo una inspección física.
- **Pruebas.** Probar un intervalo dentro de referencia y consultar su evidencia.

<a name="hu-081"></a>

### HU-081 · Identificar un lote empacado

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero registrar el lote empacado con su evidencia para conservar su origen hasta la bodega.  
**Trazabilidad.** [RF-055](07_ERS_V2_techmOS.md#rf-055), [RF-096](07_ERS_V2_techmOS.md#rf-096)

<a name="hu-081-ca-01"></a>
<a name="p-v2-09-08101"></a>

#### CA-01 · Lote identificado

**Escenario ideal**  
**Dada** una cosecha con empaquetado, peso y unidad informados,  
**cuando** se confirma con su evidencia,  
**entonces** el lote tiene identidad, origen, referencia de ficha y fechas reportadas recuperables desde su historial.  
**Verificación prevista.** Prueba · **P-V2-09-08101**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/bodega/BodegaPruebaIntegracion.java#L243) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/bodega.spec.ts#L76)

**Tareas de implementación y verificación**

- **Diseño.** Precisar identidad de lote, origen, peso, unidad y fuente de la etiqueta.
- **Implementación.** Registrar empaquetado y asociar el lote con su cosecha y evidencia.
- **Validaciones.** Comprobar que la versión institucional del lote se recupere desde su historial.
- **Pruebas.** Crear un lote y cotejar su origen y los campos de la etiqueta.

<a name="hu-082"></a>

### HU-082 · Consultar fotos de un cultivo

**Prioridad.** Alta. **Paquete.** I2-04.  
**Historia.** Como líder autorizado, quiero comparar las evidencias de mi cultivo por fecha para comprobar su avance documentado.  
**Trazabilidad.** [RF-100](07_ERS_V2_techmOS.md#rf-100)

<a name="hu-082-ca-01"></a>
<a name="p-v2-07-08201"></a>

#### CA-01 · Comparación histórica

**Escenario ideal**  
**Dadas** dos evidencias de fechas diferentes del mismo cultivo y una de otro cultivo,  
**cuando** se consulta el avance,  
**entonces** se muestran las fotos autorizadas de ese cultivo con etapa y fecha y se excluye el registro ajeno.  
**Verificación prevista.** Prueba · **P-V2-07-08201**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CicloPruebaIntegracion.java#L330)

**Tareas de implementación y verificación**

- **Diseño.** Definir el contexto mínimo de dos evidencias comparables.
- **Implementación.** Mostrar fotos del cultivo por fecha y etapa en el recorrido de gestión.
- **Validaciones.** Comprobar exclusión de evidencias de otro cultivo.
- **Pruebas.** Comparar dos fotos del mismo cultivo y un registro ajeno preparado.

<a name="hu-083"></a>

### HU-083 · Actualizar una ficha comunitaria

**Prioridad.** Media. **Paquete.** I2-01.  
**Historia.** Como líder autorizado, quiero actualizar los datos de mi comunidad para mantener vigente su identificación y contacto.  
**Trazabilidad.** [RF-014](07_ERS_V2_techmOS.md#rf-014)

<a name="hu-083-ca-01"></a>
<a name="p-v2-01-08301"></a>

#### CA-01 · Ficha comunitaria actualizada

**Escenario ideal**  
**Dada** una comunidad asignada con un responsable,  
**cuando** el líder cambia nombre, descripción y contacto con valores admitidos,  
**entonces** la ficha privada refleja lo guardado, y la consulta pública omite el contacto.  
**Verificación prevista.** Prueba · **P-V2-01-08301**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L264) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L90)

**Tareas de implementación y verificación**

- **Diseño.** Definir los datos actualizables de la ficha y su proyección pública.
- **Implementación.** Guardar los datos de la comunidad desde su ámbito.
- **Validaciones.** Comprobar que el contacto de gestión permanezca privado.
- **Pruebas.** Actualizar nombre, descripción y contacto y consultar ambas vistas.

<a name="hu-084"></a>

### HU-084 · Actualizar una ficha del catálogo

**Prioridad.** Media. **Paquete.** I2-02.  
**Historia.** Como representante del MSP con permiso de catálogo, quiero registrar una versión institucional posterior para mantener actualizada la fuente conservando las versiones ya usadas.  
**Trazabilidad.** [RF-106](07_ERS_V2_techmOS.md#rf-106), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-084-ca-01"></a>
<a name="p-v2-05-08401"></a>

#### CA-01 · Nueva versión de ficha

**Escenario ideal**  
**Dada** una ficha usada por un lote existente,  
**cuando** se confirma una actualización autorizada,  
**entonces** la revisión nueva se identifica por separado y el lote anterior conserva su referencia original.  
**Verificación prevista.** Prueba · **P-V2-05-08401**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L183)

**Tareas de implementación y verificación**

- **Diseño.** Precisar la diferencia entre revisión activa y referencia histórica de una ficha.
- **Implementación.** Publicar una revisión posterior del catálogo con su procedencia.
- **Validaciones.** Comprobar que un lote existente conserve la revisión que seleccionó.
- **Pruebas.** Actualizar una ficha usada y contrastar el lote previo con el catálogo vigente.

<a name="hu-085"></a>

### HU-085 · Desactivar una selección del catálogo

**Prioridad.** Media. **Paquete.** I2-02.  
**Historia.** Como representante del MSP con permiso de catálogo, quiero desactivar una ficha para impedir nuevas selecciones y conservar su uso en el historial.  
**Trazabilidad.** [RF-107](07_ERS_V2_techmOS.md#rf-107)

<a name="hu-085-ca-01"></a>
<a name="p-v2-05-08501"></a>

#### CA-01 · Selección desactivada

**Escenario excepcional o problemático**  
**Dada** una ficha activa vinculada a un cultivo,  
**cuando** se desactiva en el catálogo,  
**entonces** se impide incorporar nuevas vinculaciones y se conservan las referencias válidas existentes.  
**Verificación prevista.** Prueba · **P-V2-05-08501**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/CatalogoPruebaIntegracion.java#L210) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts#L42)

**Tareas de implementación y verificación**

- **Diseño.** Definir cómo afecta la inactivación a los vínculos nuevos e históricos.
- **Implementación.** Aplicar el cambio de vigencia de la ficha para nuevas selecciones.
- **Validaciones.** Comprobar que se mantengan las referencias existentes permitidas.
- **Pruebas.** Inactivar una ficha vinculada y probar la consulta histórica y una nueva selección.

<a name="hu-086"></a>

### HU-086 · Confirmar una contribución a la misión

**Prioridad.** Media. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero acreditar la contribución elegible de un integrante para atribuir el reconocimiento a quien realizó la práctica.  
**Trazabilidad.** [RF-123](07_ERS_V2_techmOS.md#rf-123), [RF-149](07_ERS_V2_techmOS.md#rf-149)

<a name="hu-086-ca-01"></a>
<a name="p-v2-10-08601"></a>

#### CA-01 · Contribución acreditada

**Escenario ideal**  
**Dada** una solicitud de un integrante activo que completó la actividad educativa, con contribución demostrada al hito,  
**cuando** el líder confirma esa contribución,  
**entonces** queda registrada a nombre del integrante y con el responsable de confirmación identificado. Los puntos del huerto siguen la regla independiente del hito.  
**Verificación prevista.** Prueba · **P-V2-10-08601**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L101)

<a name="hu-086-ca-02"></a>
<a name="p-v2-10-08602"></a>

#### CA-02 · Puntos personales

**Escenario ideal**  
**Dada** una persona con la actividad educativa completada y aporte confirmado a un hito,  
**cuando** se consulta tras confirmar la contribución y luego repetirla,  
**entonces** se acredita la recompensa una vez por persona, misión y campaña.  
**Verificación prevista.** Prueba · **P-V2-10-08602**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658)

<a name="hu-086-ca-03"></a>
<a name="p-v2-10-08603"></a>

#### CA-03 · Puntos personales rectificados

**Escenario excepcional o problemático**  
**Dado** un participante con una única contribución acreditada de una misión y campaña,  
**cuando** la evidencia se corrige y queda fuera de las condiciones de esa misión,  
**entonces** se retira esa recompensa personal, se vuelve a determinar el nivel según RV2-18 y el historial explica el ajuste.  
**Verificación prevista.** Prueba · **P-V2-10-08603**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L658)

**Tareas de implementación y verificación**

- **Diseño.** Distinguir la acreditación personal del puntaje del huerto.
- **Implementación.** Registrar la contribución del integrante y recalcular su crédito al cambiar la evidencia.
- **Validaciones.** Comprobar actividad educativa, atribución y unicidad por persona, misión y campaña.
- **Pruebas.** Acreditar, repetir y rectificar una única contribución personal.

<a name="hu-087"></a>

### HU-087 · Consultar el resultado privado del hito

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero consultar el tablero de mi huerto para entender qué se reportó y qué necesita una nueva revisión.  
**Trazabilidad.** [RF-070](07_ERS_V2_techmOS.md#rf-070), [RF-155](07_ERS_V2_techmOS.md#rf-155), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06)

<a name="hu-087-ca-01"></a>
<a name="p-v2-10-08701"></a>

#### CA-01 · Detalle del ajuste en gestión

**Escenario ideal**  
**Dado** un hito de H1 con cambio registrado de puntaje y una corrección motivada,  
**cuando** el líder de H1 consulta su historial,  
**entonces** ve puntos antes y después, motivo completo, versiones afectadas, actor e instante. Un líder ajeno no accede a ese detalle.  
**Verificación prevista.** Prueba · **P-V2-10-08701**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L444)

<a name="hu-087-ca-02"></a>
<a name="p-v2-02-08702"></a>

#### CA-02 · Pendiente de decisión MSP

**Escenario ideal**  
**Dado** un hito reportado que cumple los controles comunitarios,  
**cuando** el líder consulta su tablero,  
**entonces** el hito indica pendiente de verificación, muestra el respaldo remitido y conserva el puntaje privado permitido.  
**Verificación prevista.** Prueba · **P-V2-02-08702**.

**Tareas de implementación y verificación**

- **Diseño.** Definir el detalle que el líder necesita para revisar el ajuste de su huerto.
- **Implementación.** Mostrar los puntos antes y después y el resultado de su respaldo.
- **Validaciones.** Comprobar acceso al motivo completo y versiones solo dentro del ámbito.
- **Pruebas.** Consultar el mismo ajuste desde el líder del huerto y desde un líder ajeno.

<a name="hu-088"></a>

### HU-088 · Confirmar el hito después de una corrección

**Prioridad.** Alta. **Paquete.** I2-06.  
**Historia.** Como líder autorizado, quiero confirmar el respaldo actualizado cuando cumpla los controles para recuperar su acreditación reportada.  
**Trazabilidad.** [RF-159](07_ERS_V2_techmOS.md#rf-159), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02)

<a name="hu-088-ca-01"></a>
<a name="p-v2-10-08801"></a>

#### CA-01 · Nueva confirmación comunitaria

**Escenario ideal**  
**Dado** H1 con tablero y ranking en 10, un hito de 20 pendiente tras corregir su único respaldo y los ítems afectados ya revisados y conformes,  
**cuando** el líder vuelve a confirmar la acreditación de ese respaldo,  
**entonces** el tablero pasa a 30 con 20 reportados y muestra MSG-39. El ranking permanece en 10 hasta la decisión del MSP.  
**Verificación prevista.** Prueba · **P-V2-10-08801**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/juego/JuegoPruebaIntegracion.java#L381)

**Tareas de implementación y verificación**

- **Diseño.** Definir las condiciones que debe cumplir el nuevo respaldo tras corregir una actividad.
- **Implementación.** Restituir el puntaje reportado al confirmar los controles afectados.
- **Validaciones.** Comprobar que el ranking siga en el valor anterior hasta una verificación favorable.
- **Pruebas.** Ejecutar la reconfirmación que deja 30 privados y 10 públicos.

<a name="hu-089"></a>

### HU-089 · Revocar la autorización de un líder

**Prioridad.** Alta. **Paquete.** I2-02.  
**Historia.** Como representante del MSP, quiero registrar la revocación de una asignación para retirar las facultades de gestión que perdieron vigencia.  
**Trazabilidad.** [RF-034](07_ERS_V2_techmOS.md#rf-034), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-089-ca-01"></a>
<a name="p-v2-02-08901"></a>

#### CA-01 · Revocación efectiva en una sesión abierta

**Escenario excepcional o problemático**  
**Dado** un líder con sesión abierta y una autorización vigente,  
**cuando** el representante del MSP de su ámbito revoca con motivo,  
**entonces** el siguiente acceso protegido queda restringido y los registros previos mantienen su autoría.  
**Verificación prevista.** Prueba · **P-V2-02-08901**.  
**Evidencia de CI** · [Java](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/institucional/AutorizacionLiderPruebaIntegracion.java#L105) · [Chromium](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/identidad-comunidad.spec.ts#L60)

**Tareas de implementación y verificación**

- **Diseño.** Precisar el alcance de la revocación de liderazgo y su efecto sobre sesiones abiertas.
- **Implementación.** Registrar la revocación de la asignación sin borrar la autoría previa.
- **Validaciones.** Comprobar la pérdida de facultades en la siguiente operación protegida.
- **Pruebas.** Revocar al líder durante una sesión y revisar sus registros anteriores.

## 2. Historias de calidad

<a name="hu-q-01"></a>

### HU-Q-01 · Consultar datos con tiempo acotado

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como persona usuaria de la web, quiero abrir una ficha, catálogo, bitácora o ranking en condiciones de red conocidas para realizar mis consultas con una espera previsible.  
**Trazabilidad.** [RC-I2-04](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-04)

<a name="hu-q-01-ca-01"></a>
<a name="p-v2-13-q0101"></a>

#### CA-01 · Tiempos de las vistas textuales

**Escenario ideal**  
**Dado** el entorno Q2, caché preparada y una sesión autorizada cuando corresponde,  
**cuando** se miden 25 cargas por vista después de 10 cargas de preparación en el conjunto,  
**entonces** el p95 de las 100 cargas hasta interacción es de hasta 3 s. Quedan registrados máximo, muestra y tiempos por vista. Una vista no utilizable cuenta como fallo.  
**Verificación prevista.** Prueba · **P-V2-13-Q0101**.

**Tareas de implementación y verificación**

- **Diseño.** Fijar el conjunto de consultas, la red de referencia y la inicialización de caché.
- **Implementación.** Preparar la toma de tiempos de consulta por recurso definido.
- **Validaciones.** Comprobar la muestra y el p95 bajo el contexto de RC-I2-03.
- **Pruebas.** Ejecutar las consultas del perfil Q2 y conservar su distribución.

<a name="hu-q-02"></a>

### HU-Q-02 · Abrir el huerto 3D desde el celular

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como visitante, quiero abrir la escena de un huerto con mi dispositivo de referencia para explorar sus zonas dentro del tiempo previsto.  
**Trazabilidad.** [RC-I2-04](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-04)

<a name="hu-q-02-ca-01"></a>
<a name="p-v2-13-q0201"></a>

#### CA-01 · Aperturas con recursos fríos

**Escenario ideal**  
**Dado** Q2, el celular físico y la escena de referencia declarados, y caché de la escena vacía en cada apertura,  
**cuando** se realizan 30 aperturas,  
**entonces** el p95 hasta seleccionar una zona y ver su detalle es de hasta 8 s y se registran errores y máximo. Cada apertura fallida se informa como fallo separado.  
**Verificación prevista.** Prueba · **P-V2-13-Q0201**.

**Tareas de implementación y verificación**

- **Diseño.** Fijar la escena, dispositivo físico y condiciones frías de cada apertura.
- **Implementación.** Preparar la medición del tiempo hasta la primera interacción 3D.
- **Validaciones.** Comprobar caché, repeticiones y acciones que cuentan como interacción.
- **Pruebas.** Ejecutar las aperturas del perfil Q2 desde el dispositivo acordado.

<a name="hu-q-03"></a>

### HU-Q-03 · Completar recorridos repetibles

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como equipo evaluador, quiero realizar los recorridos críticos desde los datos de referencia para obtener un resultado completo y consistente en cada intento.  
**Trazabilidad.** [RC-I2-10](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-10)

<a name="hu-q-03-ca-01"></a>
<a name="p-v2-14-q0301"></a>

#### CA-01 · Diez ejecuciones por recorrido

**Escenario ideal**  
**Dados** los flujos de publicar, registrar actividad, verificar un hito, mover un recurso y moderar con datos reiniciables,  
**cuando** se repite cada flujo diez veces,  
**entonces** las diez ejecuciones por flujo concluyen sin excepción inesperada ni registro parcial. Se registra cada resultado.  
**Verificación prevista.** Prueba · **P-V2-14-Q0301**.

<a name="hu-q-03-ca-02"></a>
<a name="p-v2-12-q0302"></a>

#### CA-02 · Degradación de recursos visuales

**Escenario excepcional o problemático**  
**Dado** recurso cartográfico o WebGL indisponible y datos públicos recuperables,  
**cuando** se consulta un huerto en cada variante,  
**entonces** se informa el fallo del recurso y la lista asociada permite continuar la consulta de los datos publicados.  
**Verificación prevista.** Prueba · **P-V2-12-Q0302**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar los recorridos críticos y los recursos visuales que pueden fallar.
- **Implementación.** Preparar estados de referencia reiniciables y variantes de cartografía y 3D.
- **Validaciones.** Comprobar finalización sin datos parciales y disponibilidad de la alternativa textual.
- **Pruebas.** Repetir cada recorrido según la muestra de RC-I2-10 y simular ambos fallos visuales.

<a name="hu-q-04"></a>

### HU-Q-04 · Acceder durante la evaluación

**Prioridad.** Alta. **Paquete.** I2-11.  
**Historia.** Como evaluador de calidad, quiero encontrar la aplicación desplegada disponible para revisar el producto sin depender de una sesión del equipo.  
**Trazabilidad.** [RC-I2-11](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-11)

<a name="hu-q-04-ca-01"></a>
<a name="p-v2-14-q0401"></a>

#### CA-01 · Disponibilidad antes de entrega

**Escenario ideal**  
**Dado** el candidato publicado y una ficha de referencia acordada,  
**cuando** un monitor externo la consulta 576 veces programadas cada cinco minutos en 48 h previas a la entrega,  
**entonces** al menos 571 consultas devuelven la ficha esperada en hasta 5 s. La meta es 576 y cada resultado se registra.  
**Verificación prevista.** Prueba · **P-V2-14-Q0401**.

<a name="hu-q-04-ca-02"></a>
<a name="p-v2-14-q0402"></a>

#### CA-02 · Resultado ausente

**Escenario excepcional o problemático**  
**Dada** una comprobación programada que falla, excede 5 s o carece de resultado,  
**cuando** se calcula la proporción de disponibilidad,  
**entonces** la comprobación cuenta en el total y fuera de las satisfactorias con su instante.  
**Verificación prevista.** Análisis · **P-V2-14-Q0402**.

<a name="hu-q-04-ca-03"></a>
<a name="p-v2-19-q0403"></a>

#### CA-03 · Ventana posterior

**Escenario ideal**  
**Dado que** la evaluación del curso está abierta,  
**cuando** se mantiene el monitoreo y se comprueban accesos por perfil,  
**entonces** se reportan las mediciones observadas durante la ventana y las incidencias, separadas del umbral previo a entrega.  
**Verificación prevista.** Demostración · **P-V2-19-Q0403**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar ventana de observación, ficha de referencia e intervalo de comprobación.
- **Implementación.** Preparar el registro periódico de disponibilidad y tiempos.
- **Validaciones.** Contar como fallidas las comprobaciones ausentes o fuera del límite previsto.
- **Pruebas.** Medir la ventana previa a la entrega y conservar la evidencia durante la evaluación.

<a name="hu-q-05"></a>

### HU-Q-05 · Recuperar datos y evidencias

**Prioridad.** Alta. **Paquete.** I2-11.  
**Historia.** Como responsable de operación, quiero restaurar una copia verificable del entorno para retomar las consultas y la gestión cuando falle la instalación.  
**Trazabilidad.** [RC-I2-12](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-12)

<a name="hu-q-05-ca-01"></a>
<a name="p-v2-14-q0501"></a>

#### CA-01 · Copia utilizable

**Escenario ideal**  
**Dado que** la instalación de evaluación opera con datos representativos,  
**cuando** se revisa la última copia disponible y sus dependencias,  
**entonces** la copia tiene una antigüedad de hasta 24 h y contiene lo necesario para recuperar datos, fotos y relaciones.  
**Verificación prevista.** Inspección · **P-V2-14-Q0501**.

<a name="hu-q-05-ca-02"></a>
<a name="p-v2-14-q0502"></a>

#### CA-02 · Restauración independiente

**Escenario excepcional o problemático**  
**Dado que** el incidente simulado se declara y la copia válida está disponible,  
**cuando** se restaura la aplicación y sus datos en un entorno separado,  
**entonces** en hasta 4 h funcionan una consulta y una gestión de referencia y coinciden las relaciones entre fotos, revisiones, lotes y reconocimientos.  
**Verificación prevista.** Prueba · **P-V2-14-Q0502**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar qué datos, fotos e historial debe recuperar una copia.
- **Implementación.** Preparar una restauración en una instalación independiente del entorno original.
- **Validaciones.** Comparar relaciones, integridad de archivos y operación posterior.
- **Pruebas.** Restaurar desde la copia de referencia y consultar un caso con revisiones y evidencia.

<a name="hu-q-06"></a>

### HU-Q-06 · Operar la web con teclado

**Prioridad.** Alta. **Paquete.** I2-08.  
**Historia.** Como persona usuaria de teclado, quiero recorrer con el teclado las vistas críticas para completar mis tareas con foco y controles identificables.  
**Trazabilidad.** [RC-I2-07](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09)

<a name="hu-q-06-ca-01"></a>
<a name="p-v2-12-q0601"></a>

#### CA-01 · Teclado y foco

**Escenario ideal**  
**Dados** formularios, navegación, tablero y consulta textual de mapa y zonas disponibles,  
**cuando** se recorren las tareas acordadas con teclado,  
**entonces** las acciones se completan, el foco es visible y cada control permite continuar o salir del grupo.  
**Verificación prevista.** Demostración · **P-V2-12-Q0601**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar acciones críticas y secuencia esperada de foco.
- **Implementación.** Ajustar el orden, los nombres y la operación de controles con teclado.
- **Validaciones.** Comprobar indicación de foco, retorno y operación completa sin ratón.
- **Pruebas.** Recorrer formularios, tablero y alternativa textual de mapa y zonas.

<a name="hu-q-07"></a>

### HU-Q-07 · Recuperar un envío con problemas

**Prioridad.** Alta. **Paquete.** I2-08.  
**Historia.** Como persona usuaria de la web, quiero recuperar el estado de un envío para continuar mi tarea con los datos válidos disponibles.  
**Trazabilidad.** [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08)

<a name="hu-q-07-ca-01"></a>
<a name="p-v2-12-q0701"></a>

#### CA-01 · Mensajes con acción

**Escenario excepcional o problemático**  
**Dado** el catálogo de mensajes y los recorridos de formulario, vacío, permisos, rutas visuales y errores,  
**cuando** se activa cada condición aplicable,  
**entonces** el mensaje en español identifica el problema, la acción siguiente y el campo cuando corresponde, sin mostrar trazas ni credenciales.  
**Verificación prevista.** Inspección · **P-V2-12-Q0701**.

<a name="hu-q-07-ca-02"></a>
<a name="p-v2-12-q0702"></a>

#### CA-02 · Datos del formulario conservados

**Escenario excepcional o problemático**  
**Dado** un formulario con valores válidos no sensibles y un dato inválido,  
**cuando** se rechaza la confirmación,  
**entonces** se señala el dato rechazado y permanecen los demás valores para corregir.  
**Verificación prevista.** Prueba · **P-V2-12-Q0702**.

<a name="hu-q-07-ca-03"></a>
<a name="p-v2-12-q0703"></a>

#### CA-03 · Resultado incierto

**Escenario excepcional o problemático**  
**Dada** una operación que se envió pero cuya respuesta se interrumpió,  
**cuando** la persona consulta o reintenta esa operación,  
**entonces** la interfaz mantiene la incertidumbre hasta confirmar el resultado y el reintento no aplica un segundo efecto.  
**Verificación prevista.** Prueba · **P-V2-12-Q0703**.

**Tareas de implementación y verificación**

- **Diseño.** Clasificar mensajes de validación, fallo confirmado y resultado incierto.
- **Implementación.** Mantener valores válidos y recuperar el resultado al reintentar.
- **Validaciones.** Comprobar idioma, causa, acción disponible, ámbito y ausencia de duplicados.
- **Pruebas.** Inspeccionar mensajes y reproducir un campo inválido y un corte de respuesta.

<a name="hu-q-08"></a>

### HU-Q-08 · Comprobar el alcance de mis permisos

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como persona con cuenta, quiero operar dentro de las facultades vigentes de mi sesión para proteger la información de cada perfil.  
**Trazabilidad.** [RF-003](07_ERS_V2_techmOS.md#rf-003), [RF-032](07_ERS_V2_techmOS.md#rf-032), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15)

<a name="hu-q-08-ca-01"></a>
<a name="p-v2-15-q0801"></a>

#### CA-01 · Transporte protegido

**Escenario ideal**  
**Dado** el candidato en el dominio de entrega,  
**cuando** se comprueban ingreso, consulta y cambios desde fuera de la red del equipo,  
**entonces** las operaciones y la sesión se transmiten por HTTPS con certificado válido. La evidencia registra el dominio y el perfil de cookie del entorno.  
**Verificación prevista.** Inspección · **P-V2-15-Q0801**.

<a name="hu-q-08-ca-02"></a>
<a name="p-v2-15-q0802"></a>

#### CA-02 · Privacidad por recurso y perfil

**Escenario excepcional o problemático**  
**Dados** huertos y ámbitos distintos con fotos privadas y públicas, cuentas y aportes de prueba,  
**cuando** se prueban las operaciones y consultas autorizadas y restringidas de la matriz,  
**entonces** cada perfil obtiene únicamente los campos y recursos permitidos, incluso accediendo de manera directa.  
**Verificación prevista.** Prueba · **P-V2-15-Q0802**.

<a name="hu-q-08-ca-03"></a>
<a name="p-v2-15-q0803"></a>

#### CA-03 · Vigencia de sesión y rol

**Escenario excepcional o problemático**  
**Dada** una sesión fuera de su ámbito, revocada, inactiva 30 min en la variante o una operación sin validación de cambio,  
**cuando** se intenta la operación protegida,  
**entonces** cada variante se rechaza con su mensaje y el recurso conserva el estado previo. Se verifica acceso válido justo antes del límite de inactividad.  
**Verificación prevista.** Prueba · **P-V2-15-Q0803**.

<a name="hu-q-08-ca-04"></a>
<a name="p-v2-15-q0804"></a>

#### CA-04 · Control de intentos fallidos

**Escenario excepcional o problemático**  
**Dadas** cuentas ficticias existentes y desconocidas con pruebas aisladas y reloj controlado,  
**cuando** se comprueban cinco fallos en 15 min, la espera inicial, las esperas siguientes y el restablecimiento de §4 del Anexo B,  
**entonces** la espera empieza en 2 s, sigue la progresión hasta un máximo de 60 s y muestra MSG-49 con el tiempo restante sin identificar si la cuenta existe. Al terminar la espera se admite la siguiente comprobación de credenciales. Un acceso correcto o 15 min sin fallos admitidos restablecen el contador.  
**Verificación prevista.** Prueba · **P-V2-15-Q0804**.  
**Evidencia de CI** · [Java 1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/IdentidadPruebaIntegracion.java#L152) · [Java 2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/PoliticaReintentosTest.java#L37) · [Java 3](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/PoliticaReintentosTest.java#L56) · [Java 4](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/acceso/PoliticaReintentosTest.java#L68)

<a name="hu-q-08-ca-05"></a>
<a name="p-v2-15-q0805"></a>

#### CA-05 · Datos sensibles omitidos

**Escenario ideal**  
**Dada** una ejecución con credenciales y datos de prueba distinguibles,  
**cuando** se revisan las salidas, almacenamiento y registros correspondientes,  
**entonces** las contraseñas no son recuperables en texto legible y las respuestas y registros distribuidos omiten secretos y sesiones completas.  
**Verificación prevista.** Inspección · **P-V2-15-Q0805**.

<a name="hu-q-08-ca-06"></a>
<a name="p-v2-15-q0806"></a>

#### CA-06 · Validación de la operación protegida

**Escenario excepcional o problemático**  
**Dada** una sesión válida y un recurso con estado inicial conocido,  
**cuando** se confirma una operación protegida sin una validación de solicitud vigente,  
**entonces** se muestra MSG-26 y se conserva el estado inicial. Con una solicitud válida se admite la operación del perfil facultado.  
**Verificación prevista.** Prueba · **P-V2-15-Q0806**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar la matriz de ámbito, las condiciones de sesión y los datos que se pueden mostrar.
- **Implementación.** Aplicar las restricciones de cuenta, transporte y operación protegida de RC-I2-13 y RC-I2-15.
- **Validaciones.** Revisar exposición de secretos, tiempos de sesión y espera con cuentas ficticias.
- **Pruebas.** Verificar permisos, revocación, expiración, MSG-26 y MSG-49 en el entorno de pruebas.

<a name="hu-q-09"></a>

### HU-Q-09 · Verificar la integridad de un cambio

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como responsable de gestión, quiero consultar el resultado íntegro de una operación para conservar datos y decisiones atribuibles.  
**Trazabilidad.** [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16)

<a name="hu-q-09-ca-01"></a>
<a name="p-v2-15-q0901"></a>

#### CA-01 · Consistencia bajo rechazo y concurrencia

**Escenario excepcional o problemático**  
**Dados** casos de alta, corrección, bodega y puntos con estado previo conocido,  
**cuando** se simulan rechazo, interrupción, reenvío y confirmaciones concurrentes,  
**entonces** cada caso conserva el estado esperado sin duplicar fotos, movimientos, revisiones ni recompensas.  
**Verificación prevista.** Prueba · **P-V2-15-Q0901**.

<a name="hu-q-09-ca-02"></a>
<a name="p-v2-15-q0902"></a>

#### CA-02 · Decisiones auditables

**Escenario ideal**  
**Dadas** operaciones de prueba de alta, observación, aprobación, retiro y revocación,  
**cuando** se consulta su historial con permiso pertinente,  
**entonces** cada operación prevista muestra actor, objeto, versión, decisión, instante y motivo cuando aplica. Los accesos y rechazos definidos quedan registrados sin secretos.  
**Verificación prevista.** Prueba · **P-V2-15-Q0902**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar cambios que requieren preservación atómica e historial atribuible.
- **Implementación.** Asegurar la consistencia al confirmar la revisión y sus efectos.
- **Validaciones.** Comprobar estado anterior y posterior ante reenvío, fallo y concurrencia.
- **Pruebas.** Verificar con hechos, evidencias, movimientos, decisiones y puntos de prueba.

<a name="hu-q-10"></a>

### HU-Q-10 · Comprobar las dependencias del diseño

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como responsable de diseño, quiero localizar las dependencias entre módulos para preparar cambios con límites identificados.  
**Trazabilidad.** [RC-I2-17](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-17)

<a name="hu-q-10-ca-01"></a>
<a name="p-v2-16-q1001"></a>

#### CA-01 · Límites de módulos

**Escenario ideal**  
**Dado** el candidato y el diagrama de dependencias actualizados,  
**cuando** se inspeccionan módulos modificados y sus relaciones,  
**entonces** las relaciones cumplen el diseño, no hay ciclos nuevos y la evaluación lunar se reutiliza.  
**Verificación prevista.** Inspección · **P-V2-16-Q1001**.

**Tareas de implementación y verificación**

- **Diseño.** Fijar las dependencias entre módulos permitidas por el diseño.
- **Implementación.** Actualizar el diagrama de dependencias y el registro de cambios de responsabilidad.
- **Validaciones.** Comprobar reutilización de la evaluación lunar y ausencia de ciclos nuevos.
- **Pruebas.** Revisar las dependencias del candidato frente a RC-I2-17.

<a name="hu-q-11"></a>

### HU-Q-11 · Diagnosticar una incidencia de V2

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como responsable de mantenimiento, quiero localizar la causa de una incidencia para orientar su corrección al componente responsable.  
**Trazabilidad.** [RC-I2-18](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-18)

<a name="hu-q-11-ca-01"></a>
<a name="p-v2-16-q1101"></a>

#### CA-01 · Diagnóstico en tiempo medido

**Escenario ideal**  
**Dadas** tres incidencias preparadas sobre evaluación lunar, puntaje y una decisión MSP,  
**cuando** una persona ajena a esos cambios las analiza con las guías y datos autorizados,  
**entonces** identifica módulo y causa en hasta 15 min por caso. Se registran tiempos y la meta de 10 min por caso.  
**Verificación prevista.** Demostración · **P-V2-16-Q1101**.

**Tareas de implementación y verificación**

- **Diseño.** Preparar tres incidencias de evaluación lunar, puntaje y decisión MSP.
- **Implementación.** Habilitar datos de diagnóstico con la información autorizada.
- **Validaciones.** Comprobar que otro integrante encuentre responsable y causa en el tiempo definido.
- **Pruebas.** Cronometrar el diagnóstico de las tres incidencias y registrar sus veredictos.

<a name="hu-q-12"></a>

### HU-Q-12 · Modificar una recompensa sin alterar el historial

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como integrante de mantenimiento, quiero ajustar la regla de una campaña futura para preservar los resultados de campañas previas.  
**Trazabilidad.** [RC-I2-19](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-19)

<a name="hu-q-12-ca-01"></a>
<a name="p-v2-16-q1201"></a>

#### CA-01 · Cambio localizado

**Escenario ideal**  
**Dada** una campaña histórica y una futura con sus verificaciones de referencia,  
**cuando** se cambia en un entorno aislado la recompensa futura prevista en RC-I2-19,  
**entonces** el cambio queda en la configuración o módulo de juego, la campaña histórica conserva su regla y pasan los recorridos dependientes.  
**Verificación prevista.** Prueba · **P-V2-16-Q1201**.

**Tareas de implementación y verificación**

- **Diseño.** Definir qué regla queda fija en la campaña histórica y qué recompensa se puede cambiar.
- **Implementación.** Encapsular el cambio de recompensa de campaña futura en el lugar previsto por el diseño.
- **Validaciones.** Comprobar que el histórico y sus resultados conserven su propia regla.
- **Pruebas.** Probar el cambio futuro y repetir los recorridos que dependen de la campaña anterior.

<a name="hu-q-13"></a>

### HU-Q-13 · Reproducir el resultado de una prueba

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como persona de pruebas, quiero repetir los casos críticos con el mismo estado inicial para comparar veredictos entre ejecuciones.  
**Trazabilidad.** [RC-I2-20](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-20)

<a name="hu-q-13-ca-01"></a>
<a name="p-v2-16-q1301"></a>

#### CA-01 · Veredictos reproducibles

**Escenario ideal**  
**Dado** el mismo commit, reloj, datos iniciales y versión de reglas,  
**cuando** se ejecutan dos veces los casos críticos acordados de acceso, fase, evidencia, bodega, juego y foro,  
**entonces** coinciden los resultados esperados y los veredictos de ambas ejecuciones.  
**Verificación prevista.** Prueba · **P-V2-16-Q1301**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar qué variables deben quedar fijas entre ejecuciones.
- **Implementación.** Preparar el reinicio de datos, reloj y reglas de las pruebas críticas.
- **Validaciones.** Comprobar que dos ejecuciones de la misma versión produzcan veredictos comparables.
- **Pruebas.** Repetir permisos, fase, evidencia, bodega, juego y foro con el mismo estado inicial.

<a name="hu-q-14"></a>

### HU-Q-14 · Usar la web en los dispositivos previstos

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como persona evaluadora, quiero completar tareas desde distintos dispositivos y navegadores para revisar el producto en el equipo disponible.  
**Trazabilidad.** [RC-I2-21](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-21)

<a name="hu-q-14-ca-01"></a>
<a name="p-v2-17-q1401"></a>

#### CA-01 · Matriz desplegada

**Escenario ideal**  
**Dado** el candidato en HTTPS, datos de prueba y la matriz acordada,  
**cuando** se ejecutan los recorridos asignados a cada combinación,  
**entonces** se completan los recorridos aplicables y se identifica navegador, versión, dispositivo y resultado. WebKit emulado y Safari físico se registran como ejecuciones distintas.  
**Verificación prevista.** Demostración · **P-V2-17-Q1401**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar la matriz de equipos, navegador y recorridos para la evaluación.
- **Implementación.** Preparar el candidato HTTPS y los perfiles de datos para cada recorrido.
- **Validaciones.** Registrar diferencias entre navegadores físicos y perfiles emulados.
- **Pruebas.** Ejecutar los recorridos asignados y conservar equipo, versión y evidencia.

<a name="hu-q-15"></a>

### HU-Q-15 · Mantener capacidad al ampliar recursos

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como responsable de operación, quiero conocer cuántas sesiones soporta el producto para dimensionar el servicio de evaluación con evidencia.  
**Trazabilidad.** [RC-I2-22](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-22)

<a name="hu-q-15-ca-01"></a>
<a name="p-v2-13-q1501"></a>

#### CA-01 · Capacidad inicial

**Escenario ideal**  
**Dado** Q2 y los recursos de la configuración de evaluación declarados,  
**cuando** 20 sesiones ejecutan la mezcla de consultas durante un escalón de 10 min,  
**entonces** el p95 de respuesta bajo carga es de hasta 3 s y los errores inesperados son como máximo 1 %.  
**Verificación prevista.** Prueba · **P-V2-13-Q1501**.

<a name="hu-q-15-ca-02"></a>
<a name="p-v2-13-q1502"></a>

#### CA-02 · Incremento al cambiar recursos

**Escenario ideal**  
**Dadas** dos configuraciones con recursos identificados y la misma carga Q2,  
**cuando** se determina el máximo escalón admisible de cada una con los límites acordados,  
**entonces** la de mayor capacidad atiende al menos 25 % más sesiones admisibles. Un máximo que no se logró acotar se registra como límite inferior observado.  
**Verificación prevista.** Análisis · **P-V2-13-Q1502**.

**Tareas de implementación y verificación**

- **Diseño.** Fijar la mezcla de consultas, escalones y recursos del entorno Q2.
- **Implementación.** Preparar el registro de carga, tiempos y errores de dos configuraciones.
- **Validaciones.** Comprobar límite admisible y aumento medido, con el alcance observado de cada prueba.
- **Pruebas.** Medir el escalón inicial de 20 sesiones y la comparación de recursos.

<a name="hu-q-16"></a>

### HU-Q-16 · Reproducir la instalación

**Prioridad.** Alta. **Paquete.** I2-10.  
**Historia.** Como persona desarrolladora, quiero reconstruir el entorno desde un clon limpio para ejecutar la versión identificada con sus datos de referencia.  
**Trazabilidad.** [RF-126](07_ERS_V2_techmOS.md#rf-126), [RC-I2-23](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-23)

<a name="hu-q-16-ca-01"></a>
<a name="p-v2-16-q1601"></a>

#### CA-01 · Instalación desde el README

**Escenario ideal**  
**Dado** un clon limpio y las versiones de herramientas indicadas,  
**cuando** una persona distinta de quien preparó las instrucciones construye, aplica migraciones y arranca,  
**entonces** se obtiene una instalación y pruebas reproducibles con versión identificada y los recursos del proyecto de prueba no interfieren con la otra instalación local.  
**Verificación prevista.** Demostración · **P-V2-16-Q1601**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar versiones y pasos mínimos para reconstruir el producto desde el repositorio.
- **Implementación.** Actualizar el README de desarrollo y los datos de referencia del clon.
- **Validaciones.** Comprobar la migración y el aislamiento de sus recursos locales.
- **Pruebas.** Pedir a otro integrante que instale, ejecute y verifique la versión desde un clon limpio.

<a name="hu-q-17"></a>

### HU-Q-17 · Consultar contenido educativo atribuible

**Prioridad.** Media. **Paquete.** I2-09.  
**Historia.** Como visitante, quiero consultar fichas, lecciones y etiquetas con su procedencia para comprender de dónde provienen los datos publicados.  
**Trazabilidad.** [RF-023](07_ERS_V2_techmOS.md#rf-023), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24)

<a name="hu-q-17-ca-01"></a>
<a name="p-v2-20-q1701"></a>

#### CA-01 · Datos de la fuente vigente

**Escenario ideal**  
**Dada** una ficha o lección autorizada, un lote histórico y un dato sin fuente,  
**cuando** se comparan las vistas con las referencias de esos registros,  
**entonces** cada dato medicinal mostrado corresponde a la versión asignada, indica su fuente y muestra MSG-41 en los campos que carecen de dato autorizado.  
**Verificación prevista.** Inspección · **P-V2-20-Q1701**.

<a name="hu-q-17-ca-02"></a>
<a name="p-v2-15-q1702"></a>

#### CA-02 · Alcance de publicación

**Escenario excepcional o problemático**  
**Dado** un huerto privado, un aporte de foro rechazado por falta de respaldo y una galería con foto privada,  
**cuando** se consulta como visitante,  
**entonces** se excluyen los datos privados y el aporte rechazado. Solo se presenta el alcance educativo y de revisión autorizado.  
**Verificación prevista.** Prueba · **P-V2-15-Q1702**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar campos educativos trazables y qué corresponde a cada versión institucional.
- **Implementación.** Presentar fuente y faltantes en ficha, lección y etiqueta utilizando su versión autorizada.
- **Validaciones.** Comprobar que contenido privado o rechazado quede fuera de la consulta pública.
- **Pruebas.** Contrastar una ficha vigente, un lote histórico y un dato ausente.

<a name="hu-q-18"></a>

### HU-Q-18 · Evaluar con datos de demostración aislados

**Prioridad.** Alta. **Paquete.** I2-11.  
**Historia.** Como integrante del equipo evaluador, quiero usar mis perfiles y datos de prueba recuperables para completar recorridos sin interferir con otras evaluaciones.  
**Trazabilidad.** RT-V2-01 y CG-5, con alcance de operación de datos ficticios.

<a name="hu-q-18-ca-01"></a>
<a name="p-v2-19-q1801"></a>

#### CA-01 · Conjuntos aislados

**Escenario ideal**  
**Dados** dos conjuntos de evaluación ficticios y sus accesos de líder, representante y moderador restringidos,  
**cuando** cada evaluador modifica o revisa su propio conjunto,  
**entonces** las modificaciones se reflejan en su ámbito y se conservan los datos y evidencias del otro.  
**Verificación prevista.** Prueba · **P-V2-19-Q1801**.

<a name="hu-q-18-ca-02"></a>
<a name="p-v2-19-q1802"></a>

#### CA-02 · Recuperación entre sesiones

**Escenario excepcional o problemático**  
**Dado** un conjunto de evaluación modificado y la evidencia de una prueba en otro conjunto,  
**cuando** la persona encargada restaura el primero fuera de las pruebas en curso,  
**entonces** vuelven los datos de referencia del primer conjunto y permanecen intactos los datos y evidencias del segundo.  
**Verificación prevista.** Prueba · **P-V2-19-Q1802**.

<a name="hu-q-18-ca-03"></a>
<a name="p-v2-19-q1803"></a>

#### CA-03 · Acceso de evaluación acotado

**Escenario excepcional o problemático**  
**Dadas** las credenciales temporales entregadas para la ventana del curso,  
**cuando** se comprueba el acceso autorizado dentro de la ventana y luego de la desactivación prevista,  
**entonces** los perfiles pueden ejecutar los recorridos durante la ventana y pierden el acceso al desactivar sus cuentas temporales.  
**Verificación prevista.** Prueba · **P-V2-19-Q1803**.

<a name="hu-q-18-ca-04"></a>
<a name="p-v2-19-q1804"></a>

#### CA-04 · Correspondencia de la entrega

**Escenario ideal**  
**Dado** el candidato, el informe y los enlaces de producto y video,  
**cuando** una persona con los permisos del evaluador abre los enlaces y coteja las versiones,  
**entonces** los enlaces se pueden consultar, la versión del producto y el repositorio coinciden con la identificada en el informe y el video muestra esa entrega.  
**Verificación prevista.** Inspección · **P-V2-19-Q1804**.

**Tareas de implementación y verificación**

- **Diseño.** Definir conjuntos de datos ficticios y facultades de sus cuentas temporales.
- **Implementación.** Preparar los conjuntos aislados, su recuperación y la guía de evaluación.
- **Validaciones.** Comprobar que un conjunto mantenga su estado cuando se restaura otro.
- **Pruebas.** Verificar aislamiento, credenciales acotadas y correspondencia del candidato entregado.

<a name="hu-q-19"></a>

### HU-Q-19 · Leer las vistas con diferentes tamaños de pantalla

**Prioridad.** Alta. **Paquete.** I2-08.  
**Historia.** Como persona usuaria de la web, quiero consultar las vistas críticas con mi tamaño de pantalla o ampliación para interpretar sus estados y acciones.  
**Trazabilidad.** [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09), [RC-I2-21](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-21)

<a name="hu-q-19-ca-01"></a>
<a name="p-v2-17-q1901"></a>

#### CA-01 · Ampliación y ajuste de pantalla

**Escenario ideal**  
**Dadas** las vistas críticas en los anchos de prueba de 360 y 1280 px CSS y sus perfiles de ampliación,  
**cuando** se prueban los anchos y la ampliación al 200 % según la matriz,  
**entonces** texto, estados, campos y acciones necesarios siguen legibles y operables.  
**Verificación prevista.** Demostración · **P-V2-17-Q1901**.

<a name="hu-q-19-ca-02"></a>
<a name="p-v2-12-q1902"></a>

#### CA-02 · Contraste y equivalentes

**Escenario ideal**  
**Dadas** vistas con iconos, fotos informativas y señalética por colores,  
**cuando** se inspeccionan texto, contraste y alternativas,  
**entonces** el contraste de texto normal es al menos 4,5:1. Cada imagen informativa tiene texto alternativo y cada estado por color tiene equivalente textual.  
**Verificación prevista.** Inspección · **P-V2-12-Q1902**.

**Tareas de implementación y verificación**

- **Diseño.** Precisar perfiles de ancho, ampliación, contraste y equivalentes textuales.
- **Implementación.** Ajustar las vistas críticas para conservar contenido y acciones visibles.
- **Validaciones.** Comprobar contraste y que la señalética conserve un significado textual.
- **Pruebas.** Revisar ambas anchuras y la ampliación al 200 % con datos representativos.

<a name="hu-q-20"></a>

### HU-Q-20 · Usar controles táctiles o con ratón

**Prioridad.** Media. **Paquete.** I2-08.  
**Historia.** Como persona usuaria de la web, quiero operar los controles con el dispositivo admitido para completar la consulta y sus interacciones.  
**Trazabilidad.** [RF-008](07_ERS_V2_techmOS.md#rf-008), [RC-I2-07](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07), [RC-I2-21](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-21)

<a name="hu-q-20-ca-01"></a>
<a name="p-v2-17-q2001"></a>

#### CA-01 · Operación por dispositivo

**Escenario ideal**  
**Dada** una combinación admitida de dispositivo y navegador,  
**cuando** la persona completa los recorridos táctiles o con ratón y usa el 3D cuando WebGL está disponible,  
**entonces** los controles permiten terminar la tarea y seleccionar, rotar y cambiar distancia en el perfil donde se exige escena 3D.  
**Verificación prevista.** Demostración · **P-V2-17-Q2001**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar las interacciones y controles que requieren pantalla táctil o ratón.
- **Implementación.** Ajustar los controles para seleccionar, rotar y cambiar la distancia cuando aplique.
- **Validaciones.** Comprobar que el dispositivo admitido permita completar la tarea de consulta.
- **Pruebas.** Ejecutar los gestos y acciones previstos en el dispositivo de referencia.

<a name="hu-q-21"></a>

### HU-Q-21 · Cargar el ranking en el entorno de referencia

**Prioridad.** Alta. **Paquete.** I2-09.  
**Historia.** Como visitante, quiero abrir el ranking sin transferir recursos de otras vistas para consultar la clasificación con una espera previsible.  
**Trazabilidad.** [RC-I2-05](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-05)

<a name="hu-q-21-ca-01"></a>
<a name="p-v2-13-q2101"></a>

#### CA-01 · Carga de la ruta del ranking

**Escenario ideal**  
**Dada** la compilación de producción en Q2 y caché vacía,  
**cuando** se abre el ranking sin solicitar 3D o videos,  
**entonces** se difieren los recursos propios de esas vistas y la transferencia de JavaScript y CSS cumple RC-I2-05.  
**Verificación prevista.** Prueba · **P-V2-13-Q2101**.

**Tareas de implementación y verificación**

- **Diseño.** Identificar qué recursos del ranking se requieren antes de la primera consulta.
- **Implementación.** Diferir la carga de 3D y video al abrir el ranking por separado.
- **Validaciones.** Comprobar el volumen transferido de JavaScript y CSS según RC-I2-05.
- **Pruebas.** Medir la primera carga con caché vacía en Q2 sin visitar la escena.

## 3. Validación de uso

Los casos de uso con personas de referencia se especifican como CU-V2-01 y CU-V2-02 en el Anexo B. Su registro por persona y tarea conserva las condiciones de evaluación.
