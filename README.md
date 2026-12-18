# Huertos Medicinales Comunitarios

**Versión 2 · techmOS · Escuela Politécnica Nacional**  
ISWD652 Calidad de Software · 2026B · 17 de diciembre de 2026

Aplicación educativa para gestionar huertos comunitarios en Ecuador. Permite explorar huertos en 3D, consultar plantas y saberes con fuentes, registrar actividades con evidencia, gestionar la bodega y participar en misiones y foros moderados.

[Documentación del producto](docs/v2/README.md) · [Repositorio](https://github.com/OscarGualo/ProyectoPlantasMedicinales) · [Código evaluado](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) · [Auditoría](docs/v2/Auditoria_V2_techmOS.md)

| Referencia | Alcance |
| --- | --- |
| Versión 2 | Rama `develop` · commit [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [backend](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend) y [frontend](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend) |
| Versión 1 | [Etiqueta v1.0](https://github.com/OscarGualo/ProyectoPlantasMedicinales/releases/tag/v1.0) · [backend](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/backend) y [frontend](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/frontend) |

## Perfiles y funciones

| Perfil | Funciones principales |
| --- | --- |
| Visitante | Consultar el mapa, el huerto 3D, el calendario, las fuentes, el ranking y el foro público. |
| Participante | Registrarse, solicitar vinculación, completar misiones educativas y participar en el foro. |
| Líder | Gestionar el huerto, registrar evidencias, revisar la lista de chequeo, administrar la bodega y confirmar hitos. |
| Representante del MSP | Revisar expedientes y respaldos según su ámbito, gestionar el catálogo si tiene permiso y verificar hitos para su publicación. |
| Moderador | Retirar aportes publicados del foro y registrar la regla aplicada y el motivo. |

La demostración emplea datos ficticios. El perfil institucional simula el procedimiento de revisión con fines académicos.

## Contenido

1. [Estructura](#estructura)
2. [Preparación](#preparación-del-repositorio) y [Opción A: todo con Docker](#opción-a-todo-con-docker)
3. [Opción B: entorno de desarrollo](#opción-b-entorno-de-desarrollo)
4. [Pruebas](#pruebas)
5. [Despliegue](#despliegue)
6. [Variables de entorno](#variables-de-entorno)
7. [Solución de problemas](#solución-de-problemas)
8. [Documentación](#documentación)

## Estructura

```text
v2/backend/          V2 · Spring Boot 4 (Java 21): API REST, seguridad, reglas de negocio y cálculo lunar
v2/frontend/         V2 · React 19 + Vite + TypeScript: mapa (Leaflet), 3D (three.js), calendario, reto y gestión
backend/, frontend/  V1 entregada
docs/v1/, docs/v2/   Documentación de cada versión
docker/initdb/       Script que crea la base de las pruebas en navegador (huertos_e2e)
docker-compose.yml   PostgreSQL local y, con el perfil app, la aplicación completa
Dockerfile           Imagen única de la V2: compila v2/frontend y lo sirve desde v2/backend
.github/workflows/   CI de la V2: pruebas del backend, build del frontend e imagen Docker
```

La aplicación es un monolito modular. Una imagen sirve la API bajo `/api/**` y la interfaz React en el resto de las rutas. Flyway aplica las migraciones al iniciar. PostgreSQL conserva los datos y las relaciones entre versiones. V10 incorpora controles de evidencia y V11 agrega una referencia educativa versionada.

## Preparación del repositorio

Se necesita Git y un entorno Docker con Compose. Para desarrollar fuera de los contenedores se requieren también JDK 21 y Node.js 22. En Windows se puede usar Git Bash para los bloques de Bash. Cada bloque que inicia una tarea independiente parte de la raíz del clon.

```bash
git clone --branch develop --single-branch https://github.com/OscarGualo/ProyectoPlantasMedicinales.git
cd ProyectoPlantasMedicinales
git switch --detach cfee2ff9cb57b6454088504f27ec984a94fcaecc
git rev-parse HEAD
```

La última orden debe mostrar el identificador del commit de la CI #77. Para trabajar sobre la rama activa se puede omitir el cambio a la revisión fija. Al iniciar un cambio desde esa revisión, crea una rama de trabajo con `git switch -c nombre-de-rama`.

## Opción A: todo con Docker

Copia la configuración local y sustituye el valor de `DEMO_PASSWORD` antes del primer arranque. Si ya existe un archivo `.env`, conserva su configuración. En PowerShell, la copia se realiza con `Copy-Item .env.example .env`.

```bash
cp -n .env.example .env
```

Después de editar `.env`, ejecuta el siguiente bloque en Bash.

```bash
APP_VERSION=$(git rev-parse HEAD) docker compose --profile app up -d --build
docker compose --profile app ps
```

Abre [la aplicación local](http://localhost:8080) o [la pantalla de ingreso](http://localhost:8080/ingresar). El visitante navega sin cuenta. Las demás cuentas usan la clave de demostración configurada al inicializar la base.

| Cuenta | Perfil | Qué puede recorrer |
|---|---|---|
| `lider.demo1` | Líder de Sumak Kawsay | Gestión del huerto, comunidad, misiones y la revisión de un aporte pendiente del foro |
| `lider.demo2`, `lider.demo3` | Líderes de Hampi y Jambi Muyu | Gestión de su huerto. Jambi Muyu queda sin enviar al MSP |
| `participante.demo` | Integrante de Sumak Kawsay | Mis misiones, foro (un tema publicado con respuesta y uno pendiente) |
| `msp.demo` | Representante del MSP | Panel de expedientes y catálogo institucional |
| `moderador.demo` | Moderación nacional del foro | Retiro de aportes publicados con regla y motivo |

Las migraciones de demostración preparan huertos y datos ficticios. Con `DEMOSTRACION=true`, el pie de página identifica la instancia académica. La ruta `/api/publico/entorno` informa la versión y el modo de demostración.

| Acción | Comando |
|---|---|
| Ver el registro de la aplicación | `docker compose --profile app logs -f app` |
| Detener todo | `docker compose --profile app down` |
| Volver a construir tras cambiar código | `docker compose --profile app up -d --build` |
| Borrar los datos y empezar de cero | `docker compose --profile app down -v` |
| Usar otro puerto (8080 ocupado) | `APP_PORT=8090` en `.env` |

> **Datos locales.** La clave inicial se aplica al crear la base. La opción `down -v` elimina los volúmenes y sus datos. Úsala únicamente en un entorno desechable o después de disponer de un respaldo comprobado.

## Opción B: entorno de desarrollo

En una primera terminal, inicia PostgreSQL y el servidor con el JDK 21. Sustituye la clave de ejemplo por la configurada localmente.

```bash
docker compose up -d --wait postgres
cd v2/backend
DEMO_PASSWORD=una-clave-local DEMOSTRACION=true ./mvnw spring-boot:run
```

En PowerShell, desde `v2/backend`, se puede iniciar el mismo servicio así.

```powershell
$env:DEMO_PASSWORD = "una-clave-local"
$env:DEMOSTRACION = "true"
.\mvnw.cmd spring-boot:run
```

En otra terminal, desde la raíz, inicia la interfaz con Node.js 22.

```bash
cd v2/frontend
npm ci
npm run dev
```

Vite sirve la interfaz en [localhost:5173](http://localhost:5173) y reenvía las solicitudes de la API al puerto 8080. Si la aplicación completa está activa en Compose, detén su servicio con `docker compose --profile app stop app` antes de iniciar el servidor local con el mismo puerto.

La base del contenedor usa el puerto **5433** del equipo para no chocar con un PostgreSQL instalado localmente.

## Pruebas

### Backend y cobertura

```bash
cd v2/backend
./mvnw verify                        # unitarias + integración de API (requiere Docker en ejecución)
```

Testcontainers crea una instancia temporal de PostgreSQL. Surefire guarda los resultados en `v2/backend/target/surefire-reports/`. JaCoCo publica el informe HTML en `v2/backend/target/site/jacoco/index.html` y los contadores en `jacoco.xml` dentro de la misma carpeta.

Si se utiliza una instancia externa, debe ser una base desechable exclusiva para pruebas. La suite limpia y repuebla sus tablas antes de cada caso. El perfil externo utiliza `huertos_test` en `127.0.0.1:55432` con las credenciales locales de prueba `huertos`. Ejecuta solo la variante de tu terminal desde `v2/backend`.

```bash
./mvnw verify -Dhuertos.pruebas.postgres-externo=true
```

```powershell
.\mvnw.cmd '-Dhuertos.pruebas.postgres-externo=true' verify
```

### Interfaz y recorridos en Chromium

```bash
docker compose up -d --wait postgres
cd v2/frontend
npm ci
npm run build
npx playwright install chromium
npx playwright test
npx playwright show-report
```

El reporte queda en `v2/frontend/playwright-report/index.html`. En una instalación Linux que requiera dependencias del sistema, la CI usa `npx playwright install --with-deps chromium`.

Playwright levanta el backend con el perfil `e2e` en el puerto 8081,
utiliza la base aislada `huertos_e2e` y ejecuta Vite en el puerto 5174.
Los datos se restauran antes de cada caso.

En el candidato integrado, P-055 incluye un recorrido con CAL-T y otro
con fechas reales fuera de su tramo controlado. P-050 compara los eventos
lunares de noviembre de 2026 con
[USNO](https://aa.usno.navy.mil/calculated/moon/phases?year=2026).
El ensayo de navegación usa Chromium con el proyecto `escritorio`.

### Resultados de referencia

La [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) registra **236 pruebas Java y 57 recorridos de navegador aprobados**. La cobertura de líneas Java es del **93,16 %**. Los [artefactos](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612#artifacts) contienen los XML de Surefire y JaCoCo en `reportes-backend` y el HTML de navegador en `reporte-playwright`. El [análisis estático](docs/v2/Auditoria_V2_techmOS.md#43-análisis-estático) se documenta por separado.

## Despliegue

La aplicación se despliega como **un contenedor** construido con el `Dockerfile` más **una base PostgreSQL
administrada**. Sirve cualquier servicio que construya imágenes desde un repositorio de GitHub y
ofrezca PostgreSQL, por ejemplo Render, Railway o Fly.io.

### 1. Construir y probar la imagen en tu equipo

El ejemplo supone que PostgreSQL está activo en Docker Desktop y que el puerto 8080 está libre. Usa la misma clave local con la que inicializaste la base.

```bash
docker build --build-arg APP_VERSION=$(git rev-parse HEAD) -t huertos-medicinales .

docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5433/huertos \
  -e DB_USER=huertos -e DB_PASSWORD=huertos \
  -e DEMO_PASSWORD=una-clave-local -e DEMOSTRACION=true \
  -e COOKIE_SECURE=false \
  huertos-medicinales
```

`host.docker.internal` apunta al PostgreSQL de `docker compose up -d`. `COOKIE_SECURE=false` solo se usa en local,
porque `http://localhost` no es HTTPS.

### 2. Crear la base PostgreSQL en el servicio

Para reproducir la versión usada en Compose, crea una base PostgreSQL 17 y copia sus datos de conexión. Los servicios suelen entregar una URL del tipo
`postgres://usuario:clave@servidor:5432/base`. Spring necesita esos datos **por separado y en formato JDBC**:

| Dato del servicio | Variable de la aplicación |
|---|---|
| `servidor`, puerto y `base` | `DB_URL=jdbc:postgresql://servidor:5432/base?sslmode=require` |
| `usuario` | `DB_USER=usuario` |
| `clave` | `DB_PASSWORD=clave` |

Agrega `?sslmode=require` si el servicio exige conexión cifrada (la mayoría de los planes administrados lo exigen).
Si la base está en la misma red privada del servicio, puede no hacer falta.

### 3. Crear el servicio web desde el repositorio

1. Conecta el repositorio, selecciona `develop` como origen del candidato y registra el commit que se va a desplegar. Elige **Docker** para construir con el `Dockerfile` de la raíz.
2. Configura `DB_URL`, `DB_USER`, `DB_PASSWORD` y `DEMO_PASSWORD` (una clave **nueva**,
   distinta de la de tu equipo). Establece `DEMOSTRACION=true` para la evaluación académica y fija `APP_VERSION` al commit desplegado. La imagen activa `COOKIE_SECURE=true`.
3. La aplicación escucha en `PORT`. Si el servicio solicita el puerto del contenedor, indica `8080`.
4. Usa `/api/publico/huertos` para la comprobación de salud del servicio.
5. Despliega. En el primer arranque Flyway crea las tablas y carga los datos de demostración.

### 4. Comprobar el despliegue

1. Abre la URL HTTPS del servicio desde una red externa y verifica el mapa.
2. Consulta `/api/publico/entorno` y comprueba que el modo de demostración y la versión correspondan a la entrega.
3. Consulta `/api/publico/huertos` y verifica la respuesta y los huertos publicados.
4. Ingresa con las cuentas temporales de evaluación y comprueba los permisos de cada perfil. El perfil `e2e` se reserva para pruebas aisladas.
5. Registra la URL, el commit, la hora y el dispositivo. El [Anexo B](docs/v2/Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-11) define el monitoreo de disponibilidad.

La [guía de alojamiento](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Despliegue_V2_techmOS.md) amplía el procedimiento de configuración y diagnóstico.

### Integración continua

`.github/workflows/ci.yml` ejecuta las pruebas del backend, compila la interfaz, ejecuta Playwright con PostgreSQL y construye la imagen Docker.

El flujo se activa en cada pull request y en los cambios enviados a `main` o `develop`.
La imagen se construye después de que los otros tres trabajos terminen
correctamente. Los reportes de pruebas y cobertura se publican como
artefactos en GitHub Actions.

El [flujo de CI](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/.github/workflows/ci.yml) identifica los directorios, las versiones de Java y Node.js y los artefactos de cada trabajo.

## Variables de entorno

| Variable | Valor por defecto | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/huertos` | Conexión JDBC a PostgreSQL |
| `DB_USER` | `huertos` | Usuario de la base |
| `DB_PASSWORD` | `huertos` | Clave de la base |
| `DEMO_PASSWORD` | vacía | Clave de las cuentas de demostración. Si está vacía, se impide el acceso |
| `DEMOSTRACION` | `false` (`true` en `docker-compose.yml`) | Muestra en el pie el aviso de datos ficticios (RT-V2-01) |
| `APP_VERSION` | `desarrollo` | Versión del candidato que muestra el pie. La CI la fija al commit al construir la imagen |
| `COOKIE_SECURE` | `false` (`true` en la imagen) | La cookie de sesión solo viaja por HTTPS |
| `CLIP_MAX_BYTES` | `5242880` | Límite de 5 MiB por clip |
| `CLIP_MAX_DURACION_MS` | `30000` | Duración máxima de 30 segundos |
| `APP_PORT` | `8080` | Puerto del equipo anfitrión con Compose |
| `PORT` | `8080` | Puerto HTTP de la aplicación |

Mantén las credenciales fuera del repositorio. Git ignora `.env` y el archivo `.env.example` contiene valores de muestra.

## Solución de problemas

| Síntoma | Causa y solución |
|---|---|
| `Could not find a valid Docker environment` al correr pruebas | Docker Desktop no está abierto. Ábrelo y espera a que diga *Engine running*. |
| El backend no conecta a la base o falla la autenticación | Otro PostgreSQL ocupa el puerto. El proyecto usa **5433**. Revisa `DB_URL`. |
| No puedo ingresar con `lider.demo1` | La base se creó sin `DEMO_PASSWORD` o con otra clave. Comprueba la clave inicial. Si la base es desechable, puedes reinicializarla según la advertencia de la opción A. |
| Playwright falla al restaurar los datos | Falta la base `huertos_e2e` en un volumen anterior. Para crearla, ejecuta `docker compose exec postgres psql -U huertos -c "CREATE DATABASE huertos_e2e;"` |
| `port is already allocated` | El puerto 8080 o 5433 está ocupado. Cambia `APP_PORT` en `.env` o detén el otro proceso. |
| Tras desplegar, el ingreso no mantiene la sesión | El sitio no está en HTTPS y `COOKIE_SECURE=true`. Usa la URL `https://` del servicio. |

## Documentación

- [Índice de los documentos de V2](docs/v2/README.md) con la especificación, los anexos y los enlaces al diseño.
- [Auditoría de la versión](docs/v2/Auditoria_V2_techmOS.md) con métricas, versiones de herramientas y alcance de la comprobación.
- [Configuración de SonarQube](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/sonar-project.properties) y [script de análisis](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/scripts/Analizar-SonarQube.ps1).
- [Documentación de la V1](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v1) como referencia histórica.

## Forma de trabajo

1. Crea una rama por historia y cita su identificador en los commits.
2. Actualiza la regla, la prueba y la documentación afectadas por el cambio.
3. Solicita revisión a otra persona y comprueba el resultado de la integración continua.
4. Verifica los [criterios de cierre](docs/v2/Plan_de_iteracion_2_techmOS.md#10-definición-de-terminado) antes de declarar terminada la entrega.
