# Notas para el equipo de desarrollo · Estrategia lunar de M7

Rama `i2/m7-estrategia-lunar`, creada sobre `i2/estructura-v2` (que copia el código de la V1 a `v2/`). Todo el código está en `v2/backend`. Implementa en Java el patrón Estrategia de la condición lunar, tal como está en el diagrama `docs/v2/diagramas/clases/01_patron_estrategia_lunar.svg` (detalle, Parte IV, Figura 5). No agrega SQL, rutas ni pantallas, y el registro de siembras de V1 funciona igual que antes.

## Qué quedó hecho

| Commit | Clases |
| --- | --- |
| 1 | `actividades.Etapa` con las ocho etapas de la V2. |
| 2 | `CondicionLunar.Resultado` admite `NO_APLICA`. Nuevo record `luna.ContextoEvaluacion`. |
| 3 | Interfaz `luna.ReglaLunarPorEtapa`: `etapa()`, `codigo()`, `version()` y `evaluar(fase, contexto)`. |
| 4 | `ReglaSiembra` implementa la interfaz (código `LUNA_SIEMBRA`, versión 1). Conserva `evaluar(Optional<FaseLunar>)`, que usa `ServicioActividades` de V1. |
| 5 | `ReglaPreparacion` (luna oscura, `LUNA_PREPARACION`). Mensajes MSG-51, MSG-52 y MSG-53 de la ERS V2 en `Mensaje`. `MensajeTest` ahora cuenta 32 mensajes. |
| 6 | `ReglaCosecha` (`LUNA_COSECHA`): creciente o llena para hojas, flores y frutos; menguante para semillas y raíces. Sin parte cosechada responde MSG-04. |
| 7 | `EvaluadorLunar` (elige la regla por etapa y devuelve `NO_APLICA` si la etapa no tiene regla) y `EvaluacionLunar` con los campos de su tabla. |

Compila, y `MensajeTest` y `LunaTest` pasan (18 pruebas). Faltan las pruebas propias de las clases nuevas.

## Pendiente que depende de SQL

1. **Tablas `regla_lunar_version` y `evaluacion_lunar`.** Van en la migración del ciclo (V7 del plan del modelo de datos). Las columnas están en el detalle, Parte III, grupo 2.3.
2. **`EvaluacionLunar` como entidad.** Hoy es una clase sin JPA, porque `ddl-auto: validate` haría fallar el arranque sin su tabla. Cuando exista, agregar `@Entity`, `@Table(name = "evaluacion_lunar")`, `@Id` en `actividadVersionId` y `@Enumerated(EnumType.STRING)` en `fase` y `resultado`, más `EvaluacionLunarRepositorio`.
3. **`reglaLunarVersionId`.** Hoy queda en `null`. Hay que sembrar en `regla_lunar_version` una fila por regla (`LUNA_PREPARACION`, `LUNA_SIEMBRA` y `LUNA_COSECHA`, versión 1, con su etapa, fuente y criterio) y que `EvaluadorLunar` busque el `id` por `codigo()` y `version()` de la regla aplicada.
4. **Dominios de las columnas.** El `CHECK` de `evaluacion_lunar.resultado` debe incluir `NO_APLICA`. El de `actividad_detalle_version.parte_cosechada` debe usar `HOJAS`, `FLORES`, `FRUTOS`, `SEMILLAS` y `RAICES`, que son los valores que reconoce `ReglaCosecha`. La ampliación de etapas de `actividad.tipo` debe usar los nombres de `Etapa`.

## Pendiente que no depende de SQL

- Conectar `EvaluadorLunar` en el registro de hechos V2 de `ServicioActividades` (todavía no se usa en ningún flujo).
- Escribir las pruebas unitarias de las tres reglas y del evaluador, con fases fijas y sin base de datos, igual que `LunaTest`.
- Cuando la API exponga `NO_APLICA`, agregarlo al tipo `ResultadoLunar` de `v2/frontend/src/api/tipos.ts` y su etiqueta en `Bitacora.tsx`.
- Agregar los demás mensajes V2 (MSG-30 a MSG-50, MSG-54 y MSG-55) a medida que se implementen sus módulos, y ajustar el conteo de `MensajeTest`.

## Diferencias menores con el diagrama

- `Resultado` sigue anidado en `CondicionLunar`, como en V1; en el diagrama aparece como clase aparte.
- Cada regla tiene además constantes `REGLA`, `CODIGO` y `VERSION`, y `ReglaSiembra` conserva su método de V1.
