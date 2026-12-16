---
name: Huertos Medicinales Comunitarios
description: Raíces vivas. Tierra, luna y comunidad en una aplicación educativa que cita su fuente.
colors:
  marfil: "#f7f5ed"
  blanco-calido: "#fffdf8"
  salvia: "#dce8d5"
  bosque: "#183d2b"
  verde: "#38734d"
  tierra: "#b76e42"
  tierra-texto: "#8e4f2a"
  oro: "#d9ab49"
  navy: "#173650"
  papel: "#fffdf8"
  fondo: "#f7f5ed"
  banda: "#eef1e7"
  banda-fuerte: "#dce8d5"
  borde: "#e2e3d6"
  tinta: "#202c25"
  tinta-titulo: "#183d2b"
  tinta-suave: "#45524a"
  accion: "#38734d"
  accion-hover: "#2e5f40"
  enlace: "#2e5f40"
  sello-caliente: "#b4320f"
  sello-fria: "#046c4e"
  sello-neutro: "#56605a"
  sello-ambar: "#8a4b06"
  error: "#a3200f"
  error-fondo: "#fbeae4"
  exito: "#2e5f40"
  exito-fondo: "#e3eedd"
  info: "#173650"
  info-fondo: "#e4ebf2"
  campo-borde: "#7d8c80"
  anillo: "#2e5f40"
typography:
  display:
    fontFamily: "Lora Variable, Lora, Georgia, serif"
    fontSize: "clamp(2.25rem, 5.2vw, 4rem)"
    fontWeight: 600
    lineHeight: 1.08
  headline:
    fontFamily: "Lora Variable, Lora, Georgia, serif"
    fontSize: "clamp(1.75rem, 2.8vw, 2.5rem)"
    fontWeight: 600
    lineHeight: 1.08
  title:
    fontFamily: "Lora Variable, Lora, Georgia, serif"
    fontSize: "1.25rem"
    fontWeight: 600
    lineHeight: 1.2
  lead:
    fontFamily: "Inter Variable, Inter, system-ui, sans-serif"
    fontSize: "1.125rem"
    fontWeight: 400
    lineHeight: 1.55
  body:
    fontFamily: "Inter Variable, Inter, system-ui, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.55
    fontFeature: "'tnum' 1"
  label:
    fontFamily: "Inter Variable, Inter, system-ui, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 700
    lineHeight: 1.3
  overline:
    fontFamily: "Inter Variable, Inter, system-ui, sans-serif"
    fontSize: "0.8125rem"
    fontWeight: 700
    letterSpacing: "0.05em"
    textTransform: "uppercase"
rounded:
  control: "8px"
  tarjeta: "14px"
  portada: "16px"
  pildora: "999px"
spacing:
  "1": "4px"
  "2": "8px"
  "3": "12px"
  "4": "16px"
  "5": "24px"
  "6": "32px"
  "7": "48px"
  "8": "64px"
components:
  button-primary:
    backgroundColor: "{colors.accion}"
    textColor: "#ffffff"
    typography: "{typography.label}"
    rounded: "{rounded.control}"
    padding: "8px 24px"
    height: "48px"
  button-primary-hover:
    backgroundColor: "{colors.accion-hover}"
  button-secondary:
    backgroundColor: "transparent"
    textColor: "{colors.enlace}"
    rounded: "{rounded.control}"
    height: "48px"
  button-small:
    rounded: "{rounded.control}"
    height: "44px"
    padding: "4px 16px"
  input:
    backgroundColor: "{colors.papel}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.control}"
    height: "48px"
    padding: "8px 12px"
  card:
    backgroundColor: "{colors.papel}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.tarjeta}"
    padding: "24px"
  seal:
    textColor: "currentColor"
    rounded: "{rounded.pildora}"
    padding: "3px 8px"
  chip-index:
    backgroundColor: "{colors.papel}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.pildora}"
    height: "40px"
---

# Design System: Huertos Medicinales Comunitarios

## Overview

**Creative North Star: «Raíces vivas».** La aplicación se ve como un cuaderno de campo de una comunidad andina:
fotografía real de huertos, semillas y cosechas; titulares editoriales en serif; datos y controles en una sans
clara; y la luna como hilo del calendario. Lo humano y lo vivo van en la portada; la exactitud (fuente, fase,
versión y estado) va en cada registro.

El producto es educativo y lo usa el MSP como cliente. Por eso no lleva logotipos ni sellos oficiales, cita la
fuente de cada práctica y rotula como «Imagen ilustrativa» toda foto que no proviene del huerto. Las pantallas
públicas son editoriales y de lectura; las de trabajo (líder, MSP y moderación) son sobrias, densas y operables
con teclado.

Esta dirección reemplaza a «La etiqueta de la planta seca» (I1). Se decidió el 14/12/2026 combinando
`docs/v2/Guia_UX_UI_techmOS_V2.md` (qué) y `docs/v2/REDISENO_HUERTOS_CLAUDE_CODE.md` (cómo); donde chocan, manda
REDISENO. El piso de accesibilidad viene de ui-ux-pro-max (WCAG 2.2 AA, RC-I2-09) y el movimiento, de
emil-design-eng.

**Rechaza:** paralaje, contadores animados, carruseles automáticos, video con reproducción automática, vidrio,
degradados decorativos, íconos en cuadros teñidos y fotos de catálogo sin crédito.

## Colors

Estrategia **Restrained con acentos de tierra**. La superficie es marfil y blanco cálido; el bosque da
titulares, marca y pie; el verde es la única acción; la tierra y el oro solo acompañan.

### Primary

- **Bosque** (`#183d2b`): marca, barra superior, pie y titulares (`--tinta-titulo`).
- **Verde** (`#38734d`): única acción primaria (botón lleno, foco de selección). 5,4:1 con texto blanco.
- **Verde enlace** (`#2e5f40`): enlaces y botón secundario. 6,6:1 sobre marfil.

### Secondary

- **Tierra** (`#b76e42`): solo bordes y detalles; 3,5:1, nunca texto. Para texto se usa **tierra-texto**
  (`#8e4f2a`, 6,0:1): rótulos en versalitas («MI HUERTO», «PRÓXIMA LABOR», «PENDIENTES DE DECISIÓN»).
- **Oro** (`#d9ab49`): decorativo (hoja de la marca y del pie, filete de la pestaña activa, parte elegida del
  croquis y foco sobre la portada de video).
- **Navy** (`#173650`): variante institucional (MSP) y aviso de moderación (`--info`).

### Neutral

- **Marfil** (`#f7f5ed`) fondo de página; **blanco cálido** (`#fffdf8`) superficie de lectura y formularios.
- **Banda** (`#eef1e7`) agrupa dentro de una tarjeta; **salvia** (`#dce8d5`) marca la selección suave.
- **Tinta** (`#202c25`) texto; **tinta suave** (`#45524a`, 8,2:1) texto secundario. Nunca gris claro.

### Estados (sellos)

Caliente `#b4320f`, fría `#046c4e`, neutro `#56605a`, ámbar `#8a4b06`, error `#a3200f`. El rojo de «caliente»
y el verde azulado de «fría» son fijos: las pruebas P-030 los comprueban.

### Modo oscuro

Se diseña junto al claro, no se invierte: papel `#18241d`, fondo `#111a15`, tinta `#efece2`, acción `#7cc394`,
tierra-texto `#e5a67f`. La variante institucional usa `#9cc3e6` como acción y enlace. Cada par nuevo se midió en
ambos modos (ver «Contraste comprobado»).

### Named Rules

**La regla del sello.** Todo estado se dice con texto dentro de un sello o una frase; el color solo lo refuerza.
«Hoy», «Venció hace 2 días», «Verificado por el MSP», «Superada por otra revisión».

**La regla de la tinta llena.** El texto corrido va en tinta o tinta suave. La tierra y el oro no llevan texto.

**La regla de la foto honesta.** Una foto que no es del huerto lleva pie «Imagen ilustrativa · autor · licencia».
La galería del huerto solo muestra fotos autorizadas por su líder (RF-127).

## Typography

**Titulares:** Lora (variable, serif editorial). **Interfaz y datos:** Inter (variable). Ambas se sirven desde el
propio sitio (`@fontsource-variable`, subconjunto latino, `font-display: swap`) con Georgia y system-ui como
respaldo. Se retiró Archivo.

### Hierarchy

- **Display** (Lora 600, 36–64 px, 1,08): titular de portada pública.
- **Headline** (Lora 600, 28–40 px): título de sección y de pantalla de trabajo.
- **Title** (Lora 600, 20 px, 1,2): nombre de tarjeta (práctica, huerto, valor de resumen).
- **Lead** (Inter 400, 18 px, 1,55): bajada bajo el titular.
- **Body** (Inter 400, 16 px, 1,55): texto y valores; cifras tabulares.
- **Label** (Inter 700, 15 px): nombres de campo y botones.
- **Overline** (Inter 700, 13 px, versalitas, 0,05 em): contexto sobre un título y subtítulos de bandeja.

### Named Rules

**La regla del espacio de Lora.** `body` usa cifras tabulares; Lora con `tnum` ensancha el espacio entre
palabras. Todo titular y todo texto de varias palabras en Lora declara `font-variant-numeric: normal`.

## Layout

- **Pública editorial:** contenido hasta 1280 px con márgenes de 16–72 px (`--margen`). Portada 6+6 (texto y foto
  de poca altura), secciones con aire de 48–64 px.
- **Trabajo (líder):** cabecera clara con contexto «MI HUERTO», nombre y estado; lateral agrupado de 208 px desde
  1024 px (Huerto · Trabajo de campo · Comunidad). Por debajo, un selector «Módulo» con `aria-expanded`.
- **Institucional (MSP):** la misma estructura de trabajo con acento navy; el expediente va en dos columnas desde
  1024 px (lo enviado a la izquierda; decisión, revocación e historial fijos a la derecha).
- **Móvil:** barra inferior de cinco destinos hasta 1024 px; «Más» reúne el resto con nombres completos.
- Puntos de quiebre: 560, 640, 720, 900, 1024 y 1280 px; la rejilla de partes del croquis responde al ancho de su
  contenedor (`@container`), no a la ventana.

### Named Rules

**La regla de nada escondido.** Ningún formulario va detrás de pestañas. Las pantallas largas se orientan con el
índice «En esta página» (anclas con su cifra) y con el orden: primero lo que hay, después lo que se registra.

## Elevation & Depth

Dos sombras suaves teñidas de bosque: `--sombra-1` para tarjetas en reposo y `--sombra-2` para lo que flota
(globo del mapa, menú). En modo oscuro las sombras se oscurecen en vez de teñirse. No hay vidrio ni desenfoque.

## Shapes

Controles y botones de 8 px; tarjetas de 14 px; portadas de 16 px; sellos, chips e índices en píldora.

## Motion

- Curvas: `cubic-bezier(0.23, 1, 0.32, 1)` para entradas y presión; duraciones de 120 (presión), 140 (estado) y
  180 ms (entrada), con un escalón de 40 ms en listas.
- Presión: `:active { transform: scale(0.97) }`. El hover solo existe con puntero fino.
- Cambio de vista: el mapa vuela al huerto elegido con `flyTo` de 0,6 s (`setView` con movimiento reducido). No se
  usan View Transitions: quedan como mejora posible.
- `prefers-reduced-motion` reduce todo a fundidos o a nada. No hay reproducción automática al cargar.

## Media

- **Fotos:** bancos libres (Wikimedia Commons). `<picture>` AVIF/WebP/JPG a 480, 800 y 1280 px, con dimensiones
  reservadas y carga diferida salvo la portada. Créditos en `v2/frontend/public/medios/credits.json` y en Fuentes.
- **Video:** se descarga solo al pulsar «Ver video · m:ss». Sin sonido, con subtítulos en español (`.vtt`
  servido como `text/vtt` desde el cliente), transcripción y descripción de lo que se ve.
- **Láminas botánicas:** Köhler (1887, dominio público) junto a la planta cuando la especie la tiene.
- **Figura de especie:** la lámina o la foto de una especie solo aparece si la ficha trae su nombre científico. Nunca
  se deduce del nombre común, porque el pie nombra la especie y la fuente no la informó (MSG-41).

## Components

### Buttons

Primario lleno en verde (48 px, radio 8, peso 700). Secundario con borde y texto en verde enlace. Pequeño de
44 px para filas. Peligro en rojo de error y separado de las acciones normales. Uno solo primario por bloque.

### Tarjetas

Blanco cálido, borde `#e2e3d6`, radio 14 y `--sombra-1`. Tarjeta de resumen: rótulo en overline, valor en Title
y un enlace de acción al pie. Tarjeta de lección: foto 16:7, etapa, título enlazado, condición lunar en banda,
pasos numerados y fuente.

### Sellos

Píldora con borde y fondo de `currentColor` al 8 %; su texto nombra el estado.

### Índice «En esta página»

Chips en píldora de 40 px con la cifra del apartado; anclas a títulos con `scroll-margin-top`.

### Bandejas

Contador en el título y dos listas: «Pendientes de decisión» arriba y «Historial» debajo, más tenue. El contador
usa el mismo filtro que la lista. Si no hay pendientes, una línea punteada lo dice.

### Lista de tareas (misiones)

Patrón GOV.UK: «N de 4 hitos verificados por el MSP», barra de avance y una fila por misión con su sello; cada fila
enlaza a su tarjeta.

### Inputs / Fields

48 px, borde de 2 px `#7d8c80` (3,5:1), etiqueta visible encima, ayuda debajo y error junto al campo. Foco:
anillo de 3 px con 3 px de separación.

### Navigation

Una sola marca activa por nivel (`aria-current="page"`): filete dorado en la barra superior, filete en la
barra inferior y fondo salvia en el lateral.

## Contraste comprobado (RC-I2-09)

Pares nuevos medidos el 16/12/2026, claro / oscuro: tierra-texto sobre papel 6,26 / 7,71; tinta suave sobre banda
7,18 / 8,08; error sobre banda 6,63 / 7,91; cifra en píldora 9,50 / 10,33; enlace institucional sobre su cabecera
10,58 / 8,29. El número de paso de la bitácora daba 1,01 en oscuro y se corrigió a `--tinta-titulo`.

## Do's and Don'ts

### Do:

- Mostrar fotografía real con su crédito y rotularla «Imagen ilustrativa» cuando no es del huerto.
- Citar la fuente (organismo, año, documento y localizador) junto a cada práctica.
- Decir cada estado con texto e ícono, además del color.
- Poner primero lo que hay (historial, existencias, labores) y después el formulario.
- Diseñar claro y oscuro a la vez y medir el contraste de cada par nuevo.

### Don't:

- Logotipos o sellos oficiales del MSP o del Ministerio de Educación.
- Paralaje, contadores animados, carruseles automáticos o video que arranca solo.
- Esconder formularios en pestañas o depender del hover.
- Usar la tierra o el oro para texto.
- Texto en Lora con cifras tabulares.
