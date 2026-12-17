# Informe final · Rediseño visual V2 «Raíces vivas»

**Producto:** Huertos Medicinales Comunitarios · V2 (candidata integrada en `develop`, cc6b8df)
**Rama del rediseño:** `ui/v2-raices-vivas` (desde `develop`; cambios sin commit, sin push)
**Fecha de cierre:** 16/12/2026
**Documentos guía:** `docs/v2/Guia_UX_UI_techmOS_V2.md` (qué) y `docs/v2/REDISENO_HUERTOS_CLAUDE_CODE.md` (cómo);
donde chocan, manda REDISENO.
**Sistema de diseño resultante:** `DESIGN.md` (raíz) y `.impeccable/design.json`.
**Análisis de alcance y alineación:** [`analisis_alcance_y_alineacion_v2.md`](analisis_alcance_y_alineacion_v2.md).

## 1. Resumen

La V2 funcionaba, pero se veía plana: la misma bolsa verde en cada vista, ninguna fotografía ni video, Aprender como
una lista larga, un panel del MSP que decía «0 pendientes» al lado de fichas validadas y una subnavegación que cortaba
«Comunidad». El rediseño cambia solo la capa de presentación del cliente web. El resultado:

- Una dirección única, «Raíces vivas», con dos tipografías (Lora e Inter), paleta marfil, bosque y verde, y modo
  oscuro diseñado aparte.
- Tres estructuras: pública editorial, trabajo con lateral agrupado e institucional con acento navy.
- 13 fotografías reales de bancos libres y 2 videos (56,5 s y 26 s), con créditos, pies, subtítulos y transcripción.
  Todo se carga diferido y el video solo al pulsar.
- Pantallas de trabajo reordenadas: primero lo que hay y después lo que se registra, sin formularios en pestañas.
- Un único cambio fuera del frontend: la compresión HTTP en `application.yml`. RC-I2-05 la necesita y no toca la
  lógica.

## 2. Qué se hizo en cada fase

### F0 · Línea base y análisis

- Se levantó una instancia aislada para capturas (`huertos-capturas`, :8095, BD propia en :5434) y se pobló con datos
  de todos los módulos.
- Capturas «antes» por perfil, a 360 y 1280 px, en `C:\Users\Oscar\Documents\ImagenesHuerto\antes\`.
- Diagnóstico en `docs/diseno/analisis_visual_v2.md`: brechas con la guía y con REDISENO, y el patrón tomado de cada
  referencia (Kew POWO, GOV.UK Task list, iNaturalist, NHS y web.dev).

### F1 · Base y navegación

- **Tokens nuevos en `estilos.css`:** paleta Raíces vivas, espacio de 4 a 64 px, radios de 8, 14 y 16 px, dos
  sombras y curvas de 120 a 180 ms. El modo oscuro se definió par por par.
- **Tipografía:** Lora y Inter servidas por el propio sitio. Se retiró Archivo.
- **`Diseno.tsx`:**
  - la cabecera dice «Huertos Medicinales Comunitarios» (RF-116);
  - el pie quedó contenido, con identidad, aviso de demostración, versión y créditos;
  - desapareció el titular de 96 px.
- **`Gestion.tsx`:**
  - un lateral agrupado desde 1024 px: Huerto · Trabajo de campo · Comunidad;
  - por debajo de ese ancho, un selector «Módulo»;
  - «Foro» pasa a llamarse «Revisar aportes» dentro de la gestión.
- **Componentes de medios nuevos:**
  - `Foto`: `<picture>` AVIF, WebP y JPG en 480, 800 y 1280 px, con dimensiones reservadas, carga diferida y pie de
    crédito;
  - `VideoBajoDemanda`: portada ligera y el `<video>` montado solo al pulsar, con subtítulos y transcripción;
  - catálogos `datos/medios.ts` y `public/medios/credits.json`.

### F2 · Consulta pública

- **Inicio (`Mapa.tsx`):** portada editorial 6+6 con «Explorar huertos» y «Conocer el proyecto» (video de
  presentación), mapa y lista con alternancia en móvil, y acceso a las prácticas. MSG-42 y MSG-43 se mantienen
  literales.
- **Aprender:**
  - índice por etapa con filtros;
  - ruta nueva `/aprender/:practica` con condición lunar, pasos numerados, video y fuente con localizador.
  - Los textos salen de `/api/publico/lecciones`, sin copias.
- **Ficha pública:**
  - la planta muestra, por orden de prioridad, su foto propia, la lámina de Köhler o una foto «Imagen ilustrativa»
    con su crédito;
  - la galería del huerto no cambia.
- **Fuentes:** procedencia de cada medio. Ranking y Mi progreso enlazan cada lección con su práctica.
- **Producción de medios:**
  - ffmpeg por Docker, fuera de las dependencias del proyecto;
  - portadas AVIF de 180 KB o menos;
  - videos 720p H.264 y WebM de 4 MB o menos;
  - `.vtt` en español.

### F3 · Trabajo del líder y del participante

| Pantalla | Cambio |
|---|---|
| Ficha del huerto | `ResumenHuerto` con tres tarjetas (Ficha, Próxima labor, Lo que crece) y sus acciones. Índice «En esta página». |
| Distribución | Una parte abierta a la vez («Editar» / «Listo»). Clic en el plano para elegir la parte. Rejilla por `@container`. |
| Agenda | Las labores primero, ordenadas, con «Venció / Hoy / Mañana / En N días» en texto e ícono. Después, el formulario. |
| Misiones | Lista de tareas al estilo GOV.UK: «N de 4 hitos verificados por el MSP», barra de avance y enlace a cada tarjeta. |
| Bodega | Cabecera «Bodega comunal» con cifras. Saldo resultante anunciado antes de confirmar. |
| Bitácora | Primero el calendario y el registro. El alta, en tres pasos con un resumen final. |
| Plantas | Rótulo «Sin foto» en lugar de un cuadro vacío. |
| Comunidad | Índice «En esta página». |

### F4 · MSP y moderación

| Pantalla | Cambio |
|---|---|
| Panel MSP | Bandejas «Pendientes de decisión» e «Historial» con contadores del mismo filtro. Enlace «Ver expediente validado». |
| Hitos | Pendientes / Historial y un aviso de éxito con nombre: «huerto · misión: respaldo verificado.» |
| Expediente | Dos columnas desde 1024 px: lo enviado a la izquierda; decisión o «Decisión registrada», revocación e historial a la derecha. |
| Catálogo | Búsqueda por nombre o código sin distinguir tildes, filtro por estado, conteo y miniatura de la especie. |
| Moderación | La cola del líder dice «Revisión previa»; el foro del moderador muestra «Moderación posterior». |

### Cierre (esta entrega)

- **Aprender:** cada tarjeta presenta ya sus **pasos, condición y referencia** (HU-028/CA-01; ver el análisis, §4).
- **Subtítulos del video:**
  - el `.vtt` se sirve al reproductor con tipo `text/vtt` desde el cliente, porque el servidor no declara ese tipo y
    algunos navegadores descartan la pista;
  - el paso 5 del `.vtt` y de la transcripción se corrigió para que diga lo mismo que la lección V6.
- **Contraste:** el número de paso en modo oscuro (1,01:1) pasa a `--tinta-titulo` (10,33:1).
- **MSG-41:** la lámina o la foto de una especie solo se muestran cuando la ficha trae su nombre científico. Las
  fichas del catálogo MSP sin ese dato (manzanilla, toronjil, ruda) ya no reciben una figura que nombre la especie.
- **`DESIGN.md` y `.impeccable/design.json` reescritos** a partir del código publicado.

## 3. Mediciones

### Pruebas

| Comprobación | Resultado |
|---|---|
| `npx tsc -b` | Sin errores |
| `npm run build` | Correcto |
| `./mvnw verify` (backend con Testcontainers) | Código 0 · 226 pruebas, 0 fallos, 0 errores |
| Playwright completo (escritorio, móvil y perfiles a 360, 1024 y 1280 px) | 54 de 55 en cada una de las dos corridas finales; el fallo fue siempre P-055 y, repetida sola, pasa 4 de 4. Ver la nota siguiente |
| Sonda de video | 0 solicitudes de `.mp4`, `.webm` o `.vtt` antes de pulsar; pista en modo `showing` con 8 subtítulos después |

**Nota sobre P-055 (recorrido integrado).** Falló de forma intermitente en las dos corridas completas finales.
Las F3 y F4 habían dado 55 de 55.

- **Primera corrida:** tras «Cerrar sesión», el enlace «Ingresar» no apareció en 5 s.
- **Segunda corrida:** la guarda de consola detectó un 401. La traza muestra que, **con la sesión de L2 activa y la
  misma cookie**, una de cuatro lecturas simultáneas de `GET /api/huertos/2/zonas` respondió 401 (MSG-02) y las otras
  tres, 200.

Es una carrera del servidor con lecturas concurrentes de una misma sesión. El rediseño no tocó la sesión ni el
servidor. Sí suma tres lecturas al abrir la gestión (las tarjetas de `ResumenHuerto`), y el modo estricto de React
las duplica en desarrollo, así que hace la carrera más probable. Opciones, a decidir con el equipo:

- investigarla en el servidor, fuera de esta rama;
- reducir en el cliente las lecturas repetidas: el resumen podría reutilizar las zonas que ya carga la distribución.

### RC-I2-05 · Recursos de las vistas iniciales

Compilación de producción, carga directa de cada ruta y caché vacía. El tamaño es gzip calculado sobre los archivos
que pidió cada ruta. Umbral: 250 KiB de JS+CSS; meta: 200.

| Ruta | JS + CSS (KiB) | Imágenes (KiB) | Clips o escena 3D |
|---|---|---|---|
| `/` | 197,3 | 209,6 | No |
| `/ranking` | 144,3 | — | No |
| `/aprender` | 146,7 | 222,7 | No |
| `/aprender/preparar-el-suelo` | 146,7 | 109,1 (portada del video) | No (el video espera el clic) |
| `/calendario` | 142,4 | — | No |
| `/foro` | 151,1 | — | No |
| `/huertos/1` | 144,5 | 27,2 | No |
| `/fuentes` | 144,3 | 454,9 | No |

- Las fuentes suman 84,1 KiB por ruta.
- Las imágenes se cuentan aparte, porque RC-I2-05 limita JS y CSS.
- `/fuentes` muestra en miniatura cada medio acreditado (455 KiB, diferidos y en AVIF). Es la única ruta pesada en
  imágenes y queda como posible ajuste si se mide con red Q2.
- `/huertos/1` bajó de 857 a 27 KiB al dejar de deducir la especie por el nombre común (análisis, §4, MSG-41).
- Sin la compresión de `application.yml`, `/` transferiría unos 605 KiB.

### RC-I2-09 · Contraste de los pares nuevos (claro / oscuro)

| Par | Claro | Oscuro |
|---|---|---|
| Tierra-texto sobre papel | 6,26 | 7,71 |
| Tinta suave sobre banda | 7,18 | 8,08 |
| Error sobre banda | 6,63 | 7,91 |
| Cifra en píldora | 9,50 | 10,33 |
| Enlace institucional sobre su cabecera | 10,58 | 8,29 |
| Número de paso de la bitácora (corregido) | 9,50 | 10,33 (antes 1,01) |

Todos los objetivos táctiles nuevos miden 40 px o más (los chips del índice); botones y campos, 44–48 px. No hay
desbordamiento horizontal a 360 px en las rutas revisadas.

## 4. Medios y licencias

| Tipo | Cantidad | Licencias | Estado |
|---|---|---|---|
| Fotografías (Wikimedia Commons) | 13 | CC BY-SA 4.0 (7), CC BY-SA 3.0 (4), CC BY 2.0 (1), CC BY-SA 2.0 (1) | Autor, licencia, enlace y fecha de revisión en `credits.json`; pie visible y créditos en Fuentes |
| Videos (montajes propios con clips de Pexels) | 2 | Licencia de Pexels | **Falta transcribir el autor de cada clip**: está en la página de Pexels y en `credits.json` figura `creator: null` |
| Láminas botánicas (Köhler, 1887) | Las ya existentes | Dominio público | Sin cambios |

- Ninguna pieza fue generada con IA (`ia: false`).
- No se usa ningún logotipo ni sello del MSP o del Ministerio de Educación.
- Toda foto que no es del huerto se rotula «Imagen ilustrativa».

## 5. Pendientes

1. **P-055 intermitente:** un 401 concurrente con la sesión activa (ver la nota de §3). Decidir si se investiga en el
   servidor o se reducen las lecturas repetidas del resumen.
2. **Autores de los clips de Pexels:** transcribir el nombre de cada autor en `credits.json` y en el pie del video.
   Son 6 clips distintos.
3. **Pruebas con personas** (CU-V2-01/02): el rediseño no las sustituye.
4. **Medir RC-I2-05 con red Q2 y en el contenedor** (`docker compose --profile app`). Aquí se midió con vite preview
   y gzip local.
5. **Commit:** nada está confirmado. La rama tiene además archivos sucios de V1 que no son de este trabajo y no deben
   entrar (ver el análisis, §2.3).
6. **Mejoras posibles, fuera de alcance:**
   - View Transitions entre vistas;
   - declarar `text/vtt` en el servidor (hoy lo resuelve el cliente);
   - recortar las miniaturas de `/fuentes`.

## Integración del rediseño

El rediseño se integró en develop mediante el PR 19. La referencia auditada es bf69c25a588706ceb8c7eceefa104b09aaf10df3. Las cifras originales describen las mediciones del rediseño y los criterios de calidad se verifican en el entorno de entrega definido por el Anexo B.
