# Análisis visual de la V2 · línea base antes de «Raíces vivas»

**Fecha:** 14/12/2026 · **Rama:** `ui/v2-raices-vivas` (desde `develop` cc6b8df)

**Fuentes del análisis:**
- 76 capturas en `C:\Users\Oscar\Documents\ImagenesHuerto\antes\`: 5 perfiles × 38 pantallas, a 360 y 1280 px. Su
  índice está en `indice.md`.
- El detector `impeccable detect` y el inspector `taste-skill` (auditoría F9).
- Contraste con `docs/v2/Guia_UX_UI_techmOS_V2.md` y `docs/v2/REDISENO_HUERTOS_CLAUDE_CODE.md`.

**Datos de las capturas:** instancia aislada en :8095 con la base `huertos_capturas`. Contiene:
- las semillas de V9;
- un ciclo completo de 8 etapas en Sumak Kawsay;
- el lote L-SUM-01, una bodega con 3 recursos y 3 labores en la agenda;
- dos hitos (uno verificado por el MSP), un aporte confirmado con su talento;
- una solicitud de pertenencia y un expediente pendiente de Jambi Muyu.

**Nota de lectura:** en las capturas de página completa a 360 px, la barra inferior fija aparece a media altura. Es
un efecto de la captura, no un defecto de la interfaz.

## 1. Diagnóstico general

| Síntoma observado | Efecto en la persona | Principio que lo corrige |
|---|---|---|
| La bolsa verde, el contenido verde pálido (#E7EFE8 y #F4F8F3) y la banda verde se repiten en todas las vistas. | Una guía, una cola de trabajo y un formulario pesan lo mismo; nada orienta la mirada. | REDISENO §2 pide una jerarquía por tarea: portada editorial, resumen del líder, bandeja institucional. |
| El pie abre con «Huertos Medicinales Comunitarios» a 96 px (escritorio) y 36 px (móvil). | En vistas breves, como Ingresar o Más, el pie ocupa más que el contenido. | El pie pasa a ser una franja contenida (REDISENO §2). |
| La cabecera dice «Huertos Medicinales». | Incumple RF-116, que exige el nombre completo (brecha HU-010/CA-04). | Nombre completo en cabecera y pestaña. |
| Solo hay una familia tipográfica: Archivo condensado al 62 % en los títulos. | Se lee como un rótulo técnico, no como contenido educativo. Los títulos largos se apiñan. | Lora en los titulares editoriales e Inter en la interfaz (Guía §6, REDISENO §4). |
| No hay fotografía ni video. Las únicas imágenes son 3 láminas de Köhler. | No hay forma de reconocer la tarea de un vistazo (preparar ≠ cosechar), ni anclas emocionales o culturales. | Guía §4.6 y REDISENO §6 piden fotografía documental, miniaturas por práctica y video a demanda. |
| Las esquinas recortadas, los controles de 2 px y la ausencia de sombras hacen que todo se vea plano. | No se distingue la superficie de lectura de la de captura. | Radios de 8 px en controles y 12–16 px en tarjetas, con una sombra suave solo en lo elevado. |
| La paleta tiene más de 40 hex sueltos, aunque casi todos están tokenizados. | La deriva de color complica las variantes (MSP, noche lunar). | Tokens semánticos de Raíces vivas: marfil, salvia, bosque, verde, tierra, dorado, navy y tinta. |
| `impeccable detect` encuentra 3 bordes laterales de acento (líneas 2319, 2513 y 2673). | Es un patrón de plantilla. | Fondo de estado más etiqueta, sin la franja lateral. |

## 2. Hallazgos por perfil y pantalla

### Visitante
- **Inicio (`/`).**
  - La bolsa ocupa ~69 % del primer pantallazo y el titular («Huertos medicinales del Ecuador») mide 96 px.
  - El mapa queda montado bajo el borde de la bolsa. La lista de huertos solo aparece tras el pie del mapa y no está
    enlazada a la selección.
  - En móvil, el mapa llena dos pantallas antes de la lista.
  - No hay imagen ni invitación a aprender o participar.
- **Ficha pública (`/huertos/1`).** Etiqueta de datos sin foto de portada. El acceso al 3D compite con el texto.
- **Aprender (`/aprender`).**
  - Las cuatro lecciones van encadenadas en una sola columna: unos 5100 px en móvil.
  - La cita bibliográfica se repite en cada tarjeta y no hay enlace propio por práctica.
  - En escritorio sobra una franja vacía a la derecha.
  - Para llegar a «Cuidar» hay que atravesar las demás. Es el caso de cierre «Aprender» de REDISENO §8.
- **Calendario.** Útil pero monocromo. La guía §4.4 sugiere un tema nocturno controlado.
- **Ranking, Foro, Más y Fuentes.** Listas correctas pero sin ritmo ni imagen. En el foro público aparecían dos
  subrayados de destino (REDISENO §2).
- **Ingresar y Registro.** Formulario centrado correcto, pero el botón primario deshabilitado usa un verde pálido de
  bajo contraste, y el pie gigante domina la pantalla.

### Participante
- **Mi progreso.** Las misiones están en una lista sin estado visual de avance (semilla → crecimiento → sabiduría,
  Guía §4.5).
- **Mi cuenta.** Mezcla cuenta, pertenencia y aceptaciones sin agrupar.

### Líder
- **Navegación.**
  - Hay una segunda barra horizontal con 9 destinos que a 1280 px roza el borde; en anchos intermedios corta
    «Comunidad».
  - No agrupa Huerto / Trabajo de campo / Comunidad (REDISENO §3).
- **Resumen (`/gestion`).**
  - Es un solo formulario largo (~4300 px) con Ubicación, Características, croquis y diez filas de coordenadas.
  - Falta el resumen operativo: próxima labor, «Registrar actividad» y estado.
  - El plano y la lista de piezas no están sincronizados; para editar B1 se pierde de vista el plano.
- **Bitácora.** El alta muestra todos los campos de una vez y el historial queda debajo. No hay pasos.
- **Bodega.**
  - En una sola tarjeta conviven tres recursos con tres botones cada uno, el alta de recurso, los lotes y el alta de
    espacio.
  - La cabecera «Recursos y existencias» es genérica (REDISENO §4 pide «Bodega comunal»).
- **Plantas y cultivos.** El ícono de cámara aparece incluso en lectura. Falta el estado «Sin fotografía».
- **Agenda, Misiones, Comunidad y Revisar aportes.** Se entienden, pero todos tienen el mismo peso visual. Las
  misiones no siguen el patrón de lista de tareas.

### MSP
- **Panel.**
  - «Fichas por revisar · 1 pendiente» lista también las 2 validadas, cada una con «Abrir expediente».
  - «Hitos por verificar · 0 pendientes» muestra el hito ya verificado con «Observar…» y «Revocar…».
  - Los liderazgos repiten «Revocar…» en cada fila.
  - Es el caso de cierre MSP de REDISENO §8: se confunde historial con trabajo pendiente.
- **Expediente.** Es una columna única. La evidencia de respaldo es una foto sin visor y la decisión queda al final.
- **Catálogo.** Formulario y lista en la misma superficie, sin filtros visibles.

### Moderador
- **Foro.** Las herramientas de retiro se mezclan en el mismo listado público. Falta separar «publicado» de «revisado
  por mí».

## 3. Brecha con la Guía UX/UI y con REDISENO

| Apartado | Estado actual | Acción (fase) |
|---|---|---|
| Tokens Raíces vivas (REDISENO §4) | No existen. | Fase 1 |
| Lora + Inter | Archivo condensado. | Fase 1 |
| Tres estructuras: pública, trabajo e institucional (REDISENO §7) | Una sola, con subnavegación horizontal. | Fase 1 |
| Destino activo único y `aria-current` (REDISENO §3) | Doble marca en el foro. | Fase 1 |
| Pie contenido | Titular de 96 px. | Fase 1 |
| Fotografía con procedencia y estados (REDISENO §6) | Ninguna. | Fases 1–2 |
| Video bajo demanda con subtítulos (REDISENO §6) | Ninguno. | Fase 2 |
| Mapa y lista enlazados; «Ver lista / Ver mapa» (REDISENO §5) | Lista no enlazada. | Fase 2 |
| Índice y detalle de Aprender (REDISENO §5) | Lista encadenada. | Fase 2 |
| Bitácora en 3 pasos; bodega en Existencias, Movimientos y Lotes | Formularios únicos. | Fase 3 |
| Plano, lista e inspector sincronizados | Plano y diez filas sueltas. | Fase 3 |
| Bandeja MSP Pendientes / Historial | Mezcladas. | Fase 4 |
| RC-I2-05 ≤ 250 KiB por ruta | `/` 605 KiB sin compresión. | Fase 1 (`server.compression`) |

## 4. Referencias y qué se toma de cada una

| Referencia | Patrón adoptado |
|---|---|
| Kew · Plants of the World Online | Ficha de especie con foto acreditada, nombre común y científico, y procedencia por dato. |
| iNaturalist | Mapa y lista sincronizados; en móvil, alternar «lista / mapa» conservando filtros. |
| GOV.UK Task list | Misiones y revisión del MSP como lista de tareas con estado textual («Completo», «Pendiente», «No iniciado»). |
| NHS Design System | Formularios por pasos, errores junto al campo y resumen de errores enfocable. |
| web.dev (video y LCP) | Póster ligero, `preload="none"`, el `<video>` se monta al pulsar y la imagen dominante lleva prioridad. |
| PNUD Ecuador, FAO | Fotografía documental de comunidades andinas trabajando la tierra; las manos protagonizan, sin poses. |

## 5. Medición

- **`impeccable detect`:** 3 avisos (bordes laterales).
- **Inspector `taste`** (auditoría F9):
  - `/`: 1 FAIL (texto cubierto a 768 px), dispersión de color del 69 % y h1 de 96 px.
  - `/mas`: hero vacío y lienzo sin usar.
- **Transferencia JS+CSS sin compresión:**

  | Ruta | KiB |
  |---|---|
  | `/` | 605 |
  | `/foro` | 476 |
  | `/ranking` | 452 |
  | `/aprender` | 441 |

## Integración del rediseño

El rediseño se integró en develop mediante el PR 19. La referencia auditada es bf69c25a588706ceb8c7eceefa104b09aaf10df3. Las cifras originales describen las mediciones del rediseño y los criterios de calidad se verifican en el entorno de entrega definido por el Anexo B.
