# Análisis de alcance y alineación · Rediseño «Raíces vivas» frente a la V2

**Pregunta:** ¿el rediseño se limitó a la interfaz gráfica, sin tocar el backend, y se mantiene alineado con la V2
documentada en `docs/v2/`?
**Base de comparación:** `develop` en cc6b8df (V2 integrada, F0–F9) contra el árbol de trabajo de
`ui/v2-raices-vivas`.
**Fecha:** 16/12/2026.

## 1. Conclusión

1. **El backend de la V2 no cambió en su lógica.** El único archivo tocado bajo `v2/backend/` es
   `src/main/resources/application.yml`: seis líneas que activan la compresión HTTP de las respuestas de texto. No
   cambian Java, migraciones Flyway, datos, seguridad, endpoints, contratos ni pruebas. Las 226 pruebas del backend
   pasan (`./mvnw verify`, código 0).
2. **El frontend usa solo endpoints que ya existían.** La capa `src/api/` (cliente y tipos) está intacta.
3. **No se cambió ningún mensaje del catálogo MSG** (0 definiciones `MSG_` alteradas). MSG-13, MSG-41, MSG-42 y
   MSG-43 coinciden palabra por palabra con el ERS.
4. **Se encontraron y corrigieron tres desviaciones que el propio rediseño había introducido:**
   - HU-028/CA-01: Aprender dejó de mostrar pasos y referencia en el índice;
   - el subtítulo del paso 5 resumía la lección V6 con otras palabras;
   - la ficha identificaba la especie por el nombre común cuando la fuente no da el nombre científico (MSG-41).
5. **Quedan para ratificar** cuatro decisiones y una observación de pruebas que no contradicen requisitos, pero que conviene que el equipo vea (§5).

## 2. El backend

### 2.1 Evidencia

| Comprobación | Resultado |
|---|---|
| `git diff --stat develop -- v2/backend` | 1 archivo, `application.yml`, +6 líneas |
| Archivos nuevos sin seguimiento bajo `v2/backend` | Ninguno |
| Java (`src/main/java`), pruebas (`src/test`), migraciones (`db/migration`) | Sin cambios |
| Commits de la rama sobre `develop` | 0 (todo está en el árbol de trabajo, revisable) |
| `./mvnw verify` con Testcontainers (postgres:17-alpine) | Código 0 · 226 pruebas en 30 clases, 0 fallos, 0 errores |

### 2.2 El cambio en `application.yml`

```yaml
server:
  # RC-I2-05: JS, CSS, JSON y subtítulos viajan comprimidos (JS+CSS ≤ 250 KiB transferidos por ruta). Imágenes y
  # video ya llegan comprimidos en su formato y no se recomprimen.
  compression:
    enabled: true
    min-response-size: 1KB
    mime-types: text/html,text/css,text/plain,text/vtt,application/javascript,text/javascript,application/json,image/svg+xml
```

- **Qué es:** configuración del contenedor web embebido. Comprime en gzip las respuestas de texto cuando el
  navegador lo acepta.
- **Qué no es:**
  - no cambia ninguna respuesta, código de estado, cabecera de seguridad ni regla de acceso;
  - el JSON que llega al cliente es el mismo una vez descomprimido.
- **Por qué:** RC-I2-05 limita lo que se transfiere en las vistas iniciales. Sin compresión, `/` transfiere unos
  605 KiB de JS+CSS; con ella, 197 KiB (umbral 250, meta 200). La compresión no altera el contenido, solo cómo viaja.
- **Reversión:** basta con borrar el bloque. Se puede llevar aparte, como un cambio de configuración de RC-I2-05, si
  el equipo prefiere que esta rama no toque nada bajo `v2/backend`.

### 2.3 Archivos sucios que no son de este trabajo

El árbol de trabajo tiene tres cambios ajenos al rediseño, anteriores a la rama. **No deben entrar en su commit**:

- `backend/src/main/java/ec/epn/huertos/plantas/CatalogoMsp.java`: es **V1**, no V2; solo tiene un espacio antes de
  `package`.
- `frontend/package-lock.json`: es **V1**.
- `docs/Plantilla.Casos de Prueba.docx`: plantilla sin seguimiento.

### 2.4 El contrato con el servidor

Rutas `/api` que llama el código nuevo o modificado, todas existentes en `develop`:

| Ruta | Controlador | Uso en el rediseño |
|---|---|---|
| `GET /api/publico/lecciones` | `aprender/AprenderController:18` | Índice y detalle de Aprender (texto, pasos, condición y fuente) |
| `GET /api/publico/entorno` | `comun/EntornoController:22` | Pie: entorno y versión (AD-V2-12) |
| `GET /api/huertos/{id}/agenda` | `agenda/AgendaController:26` | Tarjeta «Próxima labor» del resumen |
| `GET /api/huertos/{huertoId}/cultivos` | `cultivos/CultivoController:24` | Tarjeta «Lo que crece» |
| `GET /api/huertos/{id}/zonas` | `huertos/HuertoGestionController:37` | Tarjeta «Lo que crece» |

- Las operaciones de escritura (decisiones del MSP, movimientos de bodega, registros de bitácora, partes del
  croquis) siguen usando las mismas llamadas, con los mismos cuerpos.
- `src/api/cliente.ts` y `src/api/tipos.ts` no cambian.
- Los medios nuevos son archivos estáticos en `v2/frontend/public/medios/`. La SPA los empaqueta y `SpaConfig` los
  sirve como cualquier recurso; no hay ruta nueva en el servidor.

## 3. El frontend: qué se tocó

| Área | Archivos |
|---|---|
| Estilos | `src/estilos.css` (tokens, componentes y modo oscuro) |
| Estructura y navegación | `App.tsx` (ruta `/aprender/:practica`), `componentes/Diseno.tsx`, `paginas/gestion/Gestion.tsx` |
| Componentes nuevos | `componentes/Foto.tsx`, `VideoBajoDemanda.tsx`, `EnEstaPagina.tsx`, `paginas/gestion/ResumenHuerto.tsx` |
| Datos de presentación | `datos/medios.ts`, `datos/practicas.ts` (foto, etapa y resumen por práctica), `datos/laminas.ts` |
| Pantallas | Mapa, FichaHuerto, Escena3D (solo la tipografía del rótulo), Aprender, Fuentes, Foro, Ranking, MiProgreso, las 10 pantallas de gestión y las 4 institucionales |
| Dependencias | `package.json`: se cambia `@fontsource-variable/archivo` por `inter` y `lora` |
| Pruebas e2e | Dos selectores: «Foro» pasa a «Revisar aportes» en la gestión, y la prueba de Aprender sigue el enlace a su detalle |
| Medios | `public/medios/`: 13 fotos en 3 formatos y 3 anchos, 2 videos en MP4 y WebM con portada y `.vtt`, y `credits.json` |

No se cambió ninguna regla de negocio en el cliente:

- validaciones, permisos por perfil, cálculos lunares y estados siguen viniendo del servidor;
- `datos/practicas.ts` solo aporta foto, etapa y un resumen de una línea, verificado contra el texto V6;
- los pasos, la condición y la fuente se leen siempre de la API.

## 4. Alineación con la documentación V2

| Referencia (ERS, Anexos A y B, Diseño) | Qué pide | Estado tras el rediseño | Evidencia |
|---|---|---|---|
| RF-116 | Identificar «Huertos Medicinales Comunitarios» en la cabecera y en la pestaña | **Cumple** (antes decía «Huertos Medicinales») | Cabecera de `Diseno.tsx` y `<title>` de `index.html` |
| HU-010 · RF-005 · RF-006 | Mapa con huertos, MSG-42 sin resultados, MSG-43 y lista si falla el mapa | **Cumple** | Textos literales en `Mapa.tsx:29-30`; la lista sigue enlazada desde el aviso |
| RF-002 | Abrir la ficha desde el mapa | **Cumple** | Marcadores y lista enlazan a `/huertos/:id` |
| RF-008 · RF-010 · MSG-13 | Recorrido 3D voluntario y alternativa en lista | **Cumple** | `Recorrido3D.tsx` sin cambios de lógica; solo la fuente del rótulo 3D |
| HU-028/CA-01 · RF-108 | Al abrir Aprender sin sesión, cada lección presenta pasos, condición y referencia | **Cumple, tras corregirse.** El índice rediseñado mostraba solo título y condición. Cada tarjeta muestra ahora condición, pasos numerados y fuente con localizador; el detalle suma el video | `Aprender.tsx`; e2e `catalogo-aprender` |
| Fidelidad del contenido (lección V6, fuente MSP 2017) | El texto educativo es el de la fuente | **Cumple, tras corregirse.** El paso 5 del `.vtt` y de la transcripción decía otra cosa que la lección; ahora la reproduce. Los rótulos grabados en el video solo llevan el título y la fuente | `preparar-suelo.vtt`, `medios.ts` |
| MSG-41 | Un campo que la fuente no informa no se completa | **Cumple, tras corregirse.** La ficha deducía la especie (lámina o foto con nombre científico) a partir del nombre común. Ahora solo se usa el nombre científico informado | `laminas.ts`, `medios.ts` |
| RF-127 · HU-056 | La galería pública solo muestra fotos vigentes autorizadas | **Cumple** | La galería del huerto no cambió. Las fotos de banco se usan como figura de especie o de práctica, siempre con «Imagen ilustrativa · autor · licencia» |
| RC-I2-03 | Conservar el contexto del mapa a un huerto y de una misión a su lección | **Cumple, mejorado** | Mi progreso y Ranking enlazan a `/aprender/:practica`; el ancla antigua `/aprender#codigo` sigue existiendo |
| RC-I2-05 | Diferir escena y clips y limitar JS+CSS iniciales | **Cumple** | Tabla del informe, §3: todas las rutas por debajo de 250 KiB y `/` en 197 KiB. Ningún video ni escena antes de pulsar |
| RC-I2-06 | Misión con propósito, condición, estado, recompensa y siguiente paso | **Cumple, reforzado** | Las tarjetas de misión no pierden contenido; se suma la lista de tareas con el avance |
| RC-I2-07 · RC-I2-10 | Recorridos operables en la matriz de dispositivos, sin fallos | **Cumple, con una observación:** P-055 falla de forma intermitente por un 401 concurrente del servidor (ver la decisión 5 de §5) | e2e completo, con perfiles a 360, 1024 y 1280 px; el lateral son enlaces y el selector de módulo es un botón nativo con `aria-expanded` |
| RC-I2-08 | Reconocer el error y continuar | **Cumple** | Errores junto al campo sin cambios; el saldo de bodega se anuncia antes de confirmar; el alta de bitácora muestra sus tres pasos a la vista, con un resumen antes de confirmar |
| RC-I2-09 | Lectura, operación y equivalencia textual | **Cumple** | Contraste medido en claro y oscuro (corregido un par de 1,01:1); fotos con `alt` o decorativas; video sin sonido con subtítulos, transcripción y descripción; estados con texto |
| RC-I2-17 | Respetar límites de módulos | **Cumple** | Ningún módulo del servidor tocado; en el cliente, componentes de presentación sin dependencias nuevas entre módulos |
| AD-V2-12 · RT-V2-01 | Identificar entorno y versión | **Cumple** | El pie muestra «Demostración académica (EPN)» y la versión desde `/api/publico/entorno` |
| Perfiles y permisos (HU-001 a HU-011 y siguientes) | Cada perfil ve sus destinos | **Cumple** | Los destinos salen de `componentes/destinos.ts`, igual que en develop; solo cambia cómo se agrupan y rotulan |

## 5. Decisiones para ratificar

No contradicen ningún requisito, pero son elecciones del rediseño que el equipo debería conocer:

1. **Compresión en `application.yml`** (§2.2). Mantenerla o llevarla aparte.
2. **Textos visibles que cambiaron y no son MSG:**
   - la gestión rotula «Revisar aportes» donde decía «Foro»;
   - el aviso al verificar un hito pasa de «Respaldo verificado.» a «huerto · misión: respaldo verificado.»;
   - el enlace de la bandeja dice «Abrir expediente» o «Ver expediente validado».
   - La causa pública «Respaldo verificado» del ranking (ERS) sale del servidor y no cambia.
3. **Fotografías de banco** con pie «Imagen ilustrativa» en la portada, Aprender, Fuentes y como figura de la
   especie. RF-127 regula solo la galería del huerto. Aun así, la guía UX pide que lo ilustrativo nunca se confunda
   con lo real, y por eso cada pieza lleva su rótulo.
4. **Subtítulos servidos desde el cliente con tipo `text/vtt`:** el servidor no declara ese tipo para `.vtt`. La
   alternativa sería añadir el tipo en el servidor, que es otro cambio de configuración.
5. **401 intermitente con la sesión activa.** En una corrida completa, una de cuatro lecturas simultáneas de
   `/api/huertos/2/zonas`, con la misma cookie de L2, recibió MSG-02 y las otras tres, 200. El servidor no cambió en
   esta rama, así que la carrera es anterior. Las tres lecturas que suman las tarjetas del resumen la hacen más
   probable. Corregirla en el servidor queda fuera del alcance de un cambio de interfaz. En el cliente se puede
   reducir la concurrencia reutilizando las zonas ya cargadas.

## 6. Método

- `git diff` contra `develop` por carpeta. Se rastrearon todas las rutas `/api` del código añadido y se ubicó cada una
  en su controlador.
- Lectura del ERS (RF-116, RF-127, catálogo MSG), del Anexo A (HU-010, HU-028, HU-056), del Anexo B (RC-I2-03 a
  RC-I2-17) y del Diseño (`PaginaMapa`, `Recorrido3D`, matriz RF→módulo).
- Ejecución de `./mvnw verify`, `npx tsc -b`, `npm run build` y Playwright completo contra un backend e2e aislado.
- Sondas en el navegador: video diferido, pista de subtítulos activa, desbordamiento a 360 px y medición de
  transferencia por ruta.

## Integración del rediseño

El rediseño se integró en develop mediante el PR 19. La referencia auditada es bf69c25a588706ceb8c7eceefa104b09aaf10df3. Las cifras originales describen las mediciones del rediseño y los criterios de calidad se verifican en el entorno de entrega definido por el Anexo B.
