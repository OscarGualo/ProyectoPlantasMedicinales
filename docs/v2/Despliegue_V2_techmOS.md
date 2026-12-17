# Despliegue de la versión 2 · Huertos Medicinales Comunitarios

Guía para desarrolladores. Explica qué se desplegó, con qué arquitectura, cómo se configuró, cómo funciona después de
cada cambio y qué hacer cuando algo falla.

| Dato | Valor |
|---|---|
| Rama desplegada | `develop` |
| Proveedor | Railway, plan **Free** |
| Forma | Un contenedor Docker con la aplicación + una base PostgreSQL administrada en el mismo proyecto |
| Fecha de la primera puesta en marcha | 17/12/2026 |
| Decisiones de diseño que aplica | Diseño V2 §8 (Construcción, despliegue y operación), AD-V2-12, RT-V2-01, RT-V2-04 |

> No se guardan aquí URL privadas de la base, claves ni datos de cuentas. Los secretos viven solo en las variables del
> servicio en Railway (diseño V2 §8.3).

---

## 1. Qué se desplegó

La versión 2 es **un monolito modular**: un solo proceso Spring Boot atiende la API y también sirve la interfaz React
compilada. Por eso se despliega **una única imagen Docker** y **una base PostgreSQL**. No hay servidor de archivos ni
almacenamiento externo: las fotos y los clips de las actividades se guardan dentro de PostgreSQL (columnas `BYTEA`).

| Pieza | Tecnología | Dónde vive en el repositorio |
|---|---|---|
| Interfaz | React 19 + TypeScript + Vite 8 | `v2/frontend` |
| Servidor | Java 21, Spring Boot 4, Spring Security, JPA (`ddl-auto: validate`) | `v2/backend` |
| Esquema y datos de demostración | Flyway, migraciones `V1` a `V11` (16 archivos) | `v2/backend/src/main/resources/db/migration` |
| Imagen | `Dockerfile` de la raíz, en tres etapas | `Dockerfile` |
| Integración continua | GitHub Actions | `.github/workflows/ci.yml` |

---

## 2. Arquitectura del despliegue

```mermaid
flowchart LR
    dev["Desarrollador<br/>merge / push a develop"] --> gh["GitHub<br/>repositorio"]
    gh -- "webhook" --> build["Railway · construcción<br/>docker build (Dockerfile raíz)"]
    gh -- "push / PR" --> ci["GitHub Actions<br/>backend · frontend · Playwright · imagen"]
    build --> app

    subgraph railway["Proyecto Railway (plan Free)"]
        edge["Borde HTTPS de Railway<br/>dominio *.up.railway.app + certificado"]
        app["Servicio web<br/>contenedor Spring Boot<br/>PORT=8080 · 1 réplica"]
        db[("Servicio Postgres<br/>volumen 0,5 GB")]
        edge -- "HTTP interno :8080" --> app
        app -- "JDBC por red privada<br/>*.railway.internal:5432" --> db
    end

    user["Usuarios<br/>navegador"] -- "HTTPS" --> edge
```

Cómo se lee el diagrama:

- **El navegador solo habla con el borde HTTPS de Railway.** Railway termina el TLS y reenvía la petición al contenedor
  por HTTP en el puerto 8080. Por eso la cookie de sesión puede ir marcada como `Secure` (`COOKIE_SECURE=true`).
- **La aplicación habla con la base por la red privada del proyecto** (`*.railway.internal`). La base no queda expuesta
  a internet.
- **Railway construye su propia imagen** desde el `Dockerfile` cada vez que cambia `develop`. La imagen que construye
  GitHub Actions es solo una verificación: no se publica ni se usa para desplegar.
- **Una sola réplica.** La sesión HTTP vive en la memoria del servidor; con dos copias, una petición podría caer en la
  que no conoce la sesión. Coincide con la decisión del diseño V2 de mantener un solo despliegue y escalar ampliando
  los recursos de esa instancia.

### 2.1 La imagen

El `Dockerfile` tiene tres etapas:

| Etapa | Imagen base | Qué hace |
|---|---|---|
| `frontend` | `node:22-alpine` | `npm ci` y `npm run build` de `v2/frontend` → genera `dist/` |
| `backend` | `eclipse-temurin:21-jdk` | Copia `dist/` a `src/main/resources/static`, y `mvnw package -DskipTests` genera `huertos-medicinales.jar` |
| ejecución | `eclipse-temurin:21-jre` | Solo el JRE y el `.jar`, usuario sin privilegios `huertos`, `COOKIE_SECURE=true`, `EXPOSE 8080` |

Las pruebas no se ejecutan dentro de la imagen; las corre GitHub Actions con Testcontainers y Playwright.

Para saber qué rama construyó Railway, mira los **Build Logs**:

| Línea en el registro | Rama |
|---|---|
| `COPY v2/backend/src src` | `develop` (versión 2) ✔ |
| `COPY backend/src src` | `main` (versión 1) ✘ |

### 2.2 Arranque

1. Spring Boot lee las variables de entorno (sección 4).
2. **Flyway** se conecta a la base y aplica las migraciones que falten. En una base vacía aplica las 16 y, de paso, crea
   las cuentas de demostración con la clave de `DEMO_PASSWORD`.
3. Hibernate **valida** que las entidades coinciden con el esquema (`ddl-auto: validate`): no crea ni altera tablas.
4. Tomcat empieza a escuchar en `PORT` y Railway hace la comprobación de salud en `/api/publico/huertos`.

Tiempos y memoria medidos con la imagen real, limitada a 512 MB:

| Recursos | Arranque | Memoria en uso |
|---|---|---|
| 1 vCPU, 512 MB (lo que da el plan Free de Railway) | ~23 s | ~270 MiB |
| 0,1 vCPU, 512 MB (plan Free de Render, descartado) | ~230 s | ~270 MiB |

---

## 3. Por qué Railway

Se compararon opciones gratuitas en diciembre de 2026:

| Opción | Resultado |
|---|---|
| **Railway Free** | **Elegida.** $0 al mes con $5 de uso mensual, sin tarjeta, construye el `Dockerfile` desde GitHub, PostgreSQL en el mismo proyecto y 1 vCPU por servicio (arranque en ~25 s). |
| Render Free + Neon | Alternativa sin tarjeta. Render da 0,1 CPU: cada despertar tarda ~4 min. Su PostgreSQL gratuito caduca a los 30 días, por eso se combinaría con Neon. |
| Google Cloud Run + Neon | Viable, pero pide tarjeta y lleva más configuración. |
| Oracle Cloud Always Free | Más potente, pero hay que administrar la máquina, el HTTPS y las copias; además suele faltar capacidad. |
| Azure for Students | $100 de crédito por 12 meses; el crédito se agota. |
| AWS Amplify | **No sirve tal como está.** Amplify Hosting publica sitios estáticos o SSR; no ejecuta un contenedor Java. Separar la interfaz obligaría a cambiar CORS y cookies en el backend. Las cuentas nuevas de AWS ya no tienen un año gratis de EC2/RDS, sino créditos por 6 meses. |

---

## 4. Configuración del servicio web

Todas las variables van en el **servicio del repositorio** (no en `Postgres`), pestaña **Variables**:

```
DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
DB_USER=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
DEMO_PASSWORD=<clave nueva, solo en Railway>
DEMOSTRACION=true
APP_VERSION=${{RAILWAY_GIT_COMMIT_SHA}}
PORT=8080
JAVA_TOOL_OPTIONS=-XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1 -XX:MaxMetaspaceSize=160m
```

| Variable | Para qué | Notas |
|---|---|---|
| `DB_URL` | URL JDBC de la base | `${{Postgres.X}}` es una **referencia**: Railway la sustituye por la variable `X` del servicio `Postgres`. El nombre entre llaves debe coincidir exactamente con el del recuadro de la base. Si falta, Spring usa el valor por defecto `localhost:5433` y el arranque falla. |
| `DB_USER`, `DB_PASSWORD` | Credenciales de la base | También son referencias; nunca se escriben en el repositorio. |
| `DEMO_PASSWORD` | Clave de las cuentas de demostración | **Se aplica una sola vez**, cuando Flyway crea las cuentas en una base vacía. Cambiarla después no cambia las cuentas. |
| `DEMOSTRACION` | Aviso de datos ficticios en el pie (RT-V2-01) | `true` en este entorno. |
| `APP_VERSION` | Versión visible en el pie (AD-V2-12) | El commit desplegado. Puede ser un texto fijo si se prefiere. |
| `PORT` | Puerto de escucha | `application.yml` usa `${PORT:8080}`. Se fija para que coincida con el puerto de destino del dominio. |
| `JAVA_TOOL_OPTIONS` | Ajuste de la JVM a 512 MB | Recolector serial, pilas de hilo más pequeñas, compilación rápida y tope de metaspace. Con esto la aplicación usa ~270 MiB. |

Variables que **no** se definen:

- `COOKIE_SECURE`: la imagen ya trae `true`, y Railway sirve por HTTPS.
- `RELOJ_FIJO`: solo para pruebas.
- `CLIP_MAX_BYTES`, `CLIP_MAX_DURACION_MS`: se usan los valores del diseño.

Otros ajustes del servicio:

| Ajuste | Valor | Dónde |
|---|---|---|
| Rama | `develop` | Settings → Source |
| Dominio público | generado por Railway, puerto de destino `8080` | Settings → Networking → Public Networking → Generate Domain |
| Healthcheck Path | `/api/publico/huertos` | Settings → Deploy |
| Réplicas | 1 | Settings → Deploy |
| Wait for CI (opcional) | activado para no desplegar si fallan las pruebas | Settings → Source |

`/api/publico/huertos` sirve como comprobación de salud porque es pública y consulta la base: si responde 200, Spring
arrancó, Flyway terminó y la conexión a PostgreSQL funciona.

---

## 5. Cómo se hizo, paso a paso

1. **Cuenta y proyecto.** Registro en Railway con GitHub. *New Project → Deploy from GitHub repo* →
   `OscarGualo/ProyectoPlantasMedicinales`.
2. **Base de datos.** *+ New → Database → PostgreSQL*. El recuadro se llama `Postgres`.
3. **Servicio web.**
   - Settings → Source: rama `develop`.
   - Variables: el bloque de la sección 4.
   - **Deploy** para aplicar los cambios pendientes.
4. **Red y salud.**
   - Generate Domain con puerto 8080.
   - Healthcheck Path `/api/publico/huertos`.
   - 1 réplica.
5. **Comprobación.**
   - En los *Deploy Logs* aparecen las 16 migraciones aplicadas y `Started HuertosApplication`.
   - El sitio abre por `https://` con el mapa de la versión 2.
   - Se ingresa con `lider.demo1` y la `DEMO_PASSWORD`.

Comprobación rápida desde una terminal:

```powershell
curl.exe -s https://<dominio>/api/publico/entorno
# {"demostracion":true,"version":"<commit>"}
curl.exe -s -o NUL -w "%{http_code}`n" https://<dominio>/api/publico/huertos
# 200
```

---

## 6. Qué pasó durante la primera puesta en marcha

Se documentan porque son los errores más probables al repetir el despliegue.

### 6.1 El servicio se caía con `Connection to localhost:5433 refused`

- **Causa:** el contenedor no recibía `DB_URL`, así que Spring usó el valor por defecto de desarrollo local
  (`localhost:5433`). Dentro del contenedor no hay base en esa dirección.
- **Solución:** definir las variables `DB_*` en el servicio del repositorio, con el nombre exacto y las referencias
  correctas, y pulsar **Deploy** para aplicar los cambios pendientes.

### 6.2 La comprobación de salud devolvía 404

- **Causa:** Railway estaba construyendo la rama **`main`**, que tiene la versión 1. El registro mostraba
  `COPY backend/src src`. La versión 1 no tiene `/api/publico/huertos`.
- **Solución:** Settings → Source → rama `develop`.

### 6.3 La base quedó con el esquema de la versión 1

- **Causa:** antes de corregir la rama, la versión 1 alcanzó a arrancar y aplicó sus migraciones `V1__esquema.sql` y
  `V2__demo.sql`. Esos archivos tienen **el mismo número pero distinto contenido** en `develop`. Flyway compara una suma
  de verificación y la versión 2 no arrancaría (*Migration checksum mismatch*).
- **Solución:**
  1. Borrar el servicio `Postgres`, que solo tenía datos de demostración recién creados.
  2. Crear uno nuevo con el mismo nombre `Postgres` para que las referencias sigan funcionando.
  3. Redesplegar. En la base vacía, la versión 2 aplica sus 16 migraciones y crea las cuentas de demostración.

### 6.4 «Looks like something went wrong!» en el panel

- **Causa:** es un error de la interfaz web de Railway, no de la aplicación.
- **Solución:** recargar o abrir en incógnito sin extensiones. Si persiste, usar la CLI (`railway variables --set ...`).

---

## 7. Qué pasa después de cada cambio en `develop`

Railway tiene activado el **despliegue automático** de la rama `develop`:

```mermaid
sequenceDiagram
    participant D as Desarrollador
    participant G as GitHub (develop)
    participant R as Railway
    participant N as Versión nueva
    participant A as Versión anterior
    D->>G: merge de PR o push
    G->>R: aviso de commit nuevo
    R->>R: docker build (reutiliza capas en caché)
    R->>N: arranca el contenedor
    N->>N: Flyway aplica solo migraciones nuevas
    R->>N: healthcheck /api/publico/huertos (hasta 5 min)
    alt responde 2xx
        R->>N: recibe el tráfico
        R->>A: se detiene
    else no responde
        R-->>A: sigue atendiendo, despliegue marcado como fallido
    end
```

| Elemento | Qué pasa al desplegar |
|---|---|
| Datos (huertos, fotos, cuentas) | Se conservan: viven en el servicio `Postgres`. |
| Migraciones | Flyway aplica solo las nuevas (por ejemplo, una futura `V12__…`). |
| Sesiones abiertas | **Se pierden.** Todos vuelven a iniciar sesión. |
| Variables cambiadas en Railway | Quedan pendientes hasta pulsar **Deploy**; un push no las aplica. |
| Otras ramas | No despliegan nada. |

**Reglas para el equipo**

1. **No modificar una migración ya aplicada** (`V1` a `V11`). Todo cambio de esquema va en una migración nueva con el
   siguiente número. Si no, el despliegue falla por suma de verificación.
2. **No hacer merge a `develop` durante una demostración:** el despliegue cierra todas las sesiones.
3. **Volver atrás:** Deployments → un despliegue anterior que funcionaba → ⋮ → **Redeploy**. Esto no deshace las
   migraciones ya aplicadas en la base.
4. **Pausar los despliegues** (por ejemplo, durante una evaluación): desactivar el despliegue automático en
   Settings → Source y desplegar a mano desde Deployments.

---

## 8. Plan Free: límites y consumo

| Concepto | Valor |
|---|---|
| Costo | $0 al mes, sin tarjeta |
| Uso incluido | $5 al mes, se renueva cada ciclo y no se acumula |
| Límites | 1 proyecto, hasta 3 servicios, 1 vCPU y 0,5 GB de RAM por servicio, 1 volumen de 0,5 GB |
| Reposo | El servicio se duerme tras 5–10 min sin tráfico de salida y despierta con la siguiente petición |
| Si se acaba el crédito | Los servicios se detienen hasta el siguiente ciclo. Los datos se conservan. |
| Cuentas nuevas | Empiezan con una prueba de 30 días (crédito único de $5) y luego pasan al plan Free |

Estimación de consumo de este despliegue si estuviera encendido todo el mes. Usa tarifas aproximadas: hay que
confirmarlas en *Usage*.

| Recurso | Consumo | Costo aproximado al mes |
|---|---|---|
| RAM de la aplicación | ~270 MB | ~$2,70 |
| RAM de PostgreSQL | ~80–120 MB | ~$1,00 |
| CPU en reposo | ~0,02 vCPU | ~$0,40 |
| Disco y tráfico | ~12 MB de base, menos de 1 GB de salida | ~$0,05 |
| **Total** | | **~$4,15** |

- Con uso ligero el crédito alcanza para todo el mes, aunque con poco margen.
- Si la memoria de la JVM crece hacia ~450 MB, el crédito se agotaría hacia el día 25–28.
- La medida real está en **Workspace → Usage**, que muestra lo gastado y una proyección a fin de mes. Si la proyección
  pasa de $5 hay dos salidas:
  - limitar la memoria con `-Xmx300m` en `JAVA_TOOL_OPTIONS`;
  - pasar al plan Hobby, que cuesta $5 al mes con $5 de uso incluidos.

El volumen de 0,5 GB admite unas 90–100 fotos de 5 MB además de los datos actuales. Su tamaño se revisa en el servicio
`Postgres`.

---

## 9. Operación

### 9.1 Dónde mirar

| Necesito ver… | Lugar |
|---|---|
| Si la construcción tomó la rama correcta | Deployments → despliegue → Build Logs (`COPY v2/backend/src src`) |
| Errores de arranque | Deployments → despliegue → Deploy Logs: primera línea con `ERROR` o `Caused by` |
| Memoria y CPU | Servicio → Metrics |
| Consumo del crédito | Workspace → Usage |
| Versión publicada | Pie de la aplicación o `GET /api/publico/entorno` |

### 9.2 Copia de seguridad de la base

El plan Free no garantiza copias. Antes de una evaluación conviene guardar una:

1. En el servicio `Postgres`, habilitar el acceso público: Settings → Networking. Esto crea `DATABASE_PUBLIC_URL`.
2. Desde un equipo con Docker, ejecutar la copia y luego volver a deshabilitar el acceso público:

```powershell
docker run --rm postgres:17-alpine pg_dump "<DATABASE_PUBLIC_URL>" --no-owner > respaldo_huertos.sql
```

Para restaurar en una base vacía:

```powershell
Get-Content respaldo_huertos.sql | docker run --rm -i postgres:17-alpine psql "<URL de la base destino>"
```

El archivo de respaldo contiene datos y hashes de claves: no se sube al repositorio.

---

## 10. Solución de problemas

| Síntoma | Causa | Solución |
|---|---|---|
| `Connection to localhost:5433 refused` | Falta `DB_URL` o no se aplicó | Sección 6.1 |
| Healthcheck con 404 | Se construyó `main` (versión 1) | Rama `develop`. Ver sección 6.2. |
| `Migration checksum mismatch` | La base tiene migraciones de otra versión, o se editó una migración aplicada | Base nueva (sección 6.3) o revertir la edición de la migración |
| `UnknownHostException …railway.internal` | Red privada solo IPv6 en entornos antiguos | Agregar ` -Djava.net.preferIPv6Addresses=true` a `JAVA_TOOL_OPTIONS` |
| `password authentication failed` | La referencia `${{…}}` apunta a otro servicio | Corregir el nombre del servicio en la referencia |
| «Application failed to respond» | El puerto de destino del dominio no coincide con `PORT` | Ambos en 8080 |
| No se puede ingresar con las cuentas de demostración | La base se creó sin `DEMO_PASSWORD` o con otra clave | Base nueva con la variable definida antes del primer arranque |
| El ingreso no se mantiene | Se entró por `http://` y la cookie es `Secure` | Usar la URL `https://` |
| Reinicios con `OOMKilled` | La JVM supera 512 MB | Revisar `JAVA_TOOL_OPTIONS`; agregar `-Xmx300m` |
| La primera visita tarda ~25 s | El servicio estaba dormido | Es normal en el plan Free. Abrir la URL antes de una demostración. |
| Servicios detenidos a fin de mes | Se agotaron los $5 | Esperar el nuevo ciclo o pasar a Hobby |

---

## 11. Riesgos y pendientes

- **Sesión en memoria:** un despliegue, un reinicio o el reposo cierran las sesiones. No se puede escalar a más de una
  réplica sin mover la sesión a un almacén compartido, lo que sería un cambio de backend.
- **Sin copias automáticas:** hay que hacerlas a mano (sección 9.2).
- **Crédito justo:** el consumo estimado (~$4,15) está cerca del límite de $5. Hay que vigilar Usage el primer mes.
- **Dos construcciones de imagen:** GitHub Actions construye la imagen para verificar, pero Railway construye la suya.
  Con *Wait for CI* activado, Railway solo despliega commits que pasaron las pruebas.
- **Evidencias del diseño V2 §8.6:** por cada candidato publicado deben registrarse URL, commit, estado de CI y
  resultado de las migraciones. Se registran en la tabla siguiente.

| Fecha | Commit | URL pública | CI | Migraciones | Observaciones |
|---|---|---|---|---|---|
| 17/12/2026 | `98f49ec` | _(completar)_ | _(completar)_ | _(completar)_ | Primera puesta en marcha en Railway |

---

## 12. Referencias

- [Diseño V2 · detalle, §8 Construcción, despliegue y operación](Diseno_V2_detalle_techmOS.md#8-construcción-despliegue-y-operación)
- [README · Despliegue y variables de entorno](../../README.md#despliegue)
- [`Dockerfile`](../../Dockerfile) · [`docker-compose.yml`](../../docker-compose.yml) · [`ci.yml`](../../.github/workflows/ci.yml)
- Railway: [plan Free](https://docs.railway.com/pricing/free-plan) · [variables](https://docs.railway.com/guides/variables) ·
  [PostgreSQL](https://docs.railway.com/databases/postgresql) · [Dockerfiles](https://docs.railway.com/builds/dockerfiles) ·
  [despliegue automático](https://docs.railway.com/guides/github-autodeploys) ·
  [healthchecks](https://docs.railway.com/guides/healthchecks) ·
  [red privada](https://docs.railway.com/networking/private-networking)
