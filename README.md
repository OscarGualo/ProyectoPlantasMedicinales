# Huertos Medicinales Comunitarios

Aplicación web educativa con gamificación para los huertos medicinales comunitarios del Ecuador
(ISWD652 Calidad de Software, EPN, período 2026-B).

| Versión | Código | Documentos | Estado |
|---|---|---|---|
| **V2** | [`v2/`](v2) | [`docs/v2/`](docs/v2) | Candidato integrado para la evaluación. Es la versión que construyen el `Dockerfile` y el CI. |
| V1 | [`backend/`](backend) y [`frontend/`](frontend) | [`docs/v1/`](docs/v1) | Entregada el 13/11/2026 (HU-001 a HU-020). Se conserva sin cambios y se reconstruye desde el tag `v1.0`. |

Funcionalidad de la V2:

- Registro y revisión versionada de las ocho etapas, comparación de avance y galería bajo autorización.
- Misiones, aprendizaje, recompensas verificadas por el MSP, ranking, foro y bodega.
- Agenda, avisos internos y clips educativos y de evidencias.
- Participantes, líderes comunitarios, moderadores y personal del MSP con facultades, además de visitantes.

Funcionalidad heredada de V1:

- **Visitante (sin cuenta):** mapa de huertos, ficha pública, recorrido 3D, calendario lunar y reto
  *Documentación lunar*.
- **Líder de huerto:** ubicación, características y publicación del huerto; plantas, cultivos, bitácora de siembras
  con fotografía, condición lunar, corrección e historial.

## Contenido

1. [Estructura](#estructura)
2. [Opción A: todo con Docker](#opción-a-todo-con-docker) (la forma más rápida de verla funcionando)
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

Arquitectura: monolito modular (doc 06, AD-01). Una sola imagen sirve la API en `/api/**` y la aplicación React en
el resto de rutas. La base es PostgreSQL y el esquema lo crea Flyway al arrancar.

La versión integrada de I1 añade la migración `V3__integridad_envios.sql`,
el control de contenido de los reenvíos y los campos `versionBase` y
`claveEnvio` para las correcciones. Estos contratos se completan al reunir
los aportes del equipo, actualizando frontend y backend juntos.

Antes de aplicar V3 sobre información existente, se verifica en una copia
de la base que se conservan las siembras, versiones y fotografías previas.

## Opción A: todo con Docker

Solo necesitas [Docker Desktop](https://www.docker.com/products/docker-desktop/) abierto.

```bash
git clone --branch develop --single-branch https://github.com/OscarGualo/ProyectoPlantasMedicinales.git
cd ProyectoPlantasMedicinales

cp .env.example .env          # PowerShell: Copy-Item .env.example .env
#   Edita .env y cambia DEMO_PASSWORD por una clave tuya.

docker compose --profile app up -d --build
```

La primera construcción tarda unos minutos (descarga dependencias de Node y Maven). Luego abre
**http://localhost:8080**.

- Ingresa en **http://localhost:8080/ingresar** con una cuenta de demostración por perfil y la clave que pusiste en
  `DEMO_PASSWORD`:

  | Cuenta | Perfil | Qué puede recorrer |
  |---|---|---|
  | `lider.demo1` | Líder de Sumak Kawsay | Gestión del huerto, comunidad, misiones y la revisión de un aporte pendiente del foro |
  | `lider.demo2`, `lider.demo3` | Líderes de Hampi y Jambi Muyu | Gestión de su huerto; Jambi Muyu queda sin enviar al MSP |
  | `participante.demo` | Integrante de Sumak Kawsay | Mis misiones, foro (un tema publicado con respuesta y uno pendiente) |
  | `msp.demo` | Representante del MSP | Panel de expedientes y catálogo institucional |
  | `moderador.demo` | Moderación nacional del foro | Retiro de aportes publicados con regla y motivo |

- Todos los datos son ficticios (migraciones `V2__demo.sql` y `V9__verificacion_demo.sql`): dos huertos publicados
  en el mapa con una validación ficticia del MSP. El pie de cada pantalla lo avisa cuando `DEMOSTRACION=true` y
  muestra la versión del candidato (`APP_VERSION`).

| Acción | Comando |
|---|---|
| Ver el registro de la aplicación | `docker compose --profile app logs -f app` |
| Detener todo | `docker compose --profile app down` |
| Volver a construir tras cambiar código | `docker compose --profile app up -d --build` |
| Borrar los datos y empezar de cero | `docker compose --profile app down -v` |
| Usar otro puerto (8080 ocupado) | `APP_PORT=8090` en `.env` |

> `DEMO_PASSWORD` se aplica **solo la primera vez que se crea la base**. Si la cambias después, borra los datos con
> `docker compose --profile app down -v` y vuelve a levantar.

## Opción B: entorno de desarrollo

Requisitos: JDK 21 o superior, Node.js 22 LTS y Docker Desktop.

```bash
docker compose up -d                 # solo PostgreSQL, en localhost:5433 (usuario y clave: huertos)

cd v2/backend
DEMO_PASSWORD=una-clave-local ./mvnw spring-boot:run      # API en http://localhost:8080
#   PowerShell: $env:DEMO_PASSWORD="una-clave-local"; .\mvnw.cmd spring-boot:run

cd v2/frontend                       # en otra terminal, desde la raíz
npm install
npm run dev                          # http://localhost:5173 (envía /api al backend)
```

La base del contenedor usa el puerto **5433** del equipo para no chocar con un PostgreSQL instalado localmente.

## Pruebas

```bash
cd v2/backend
./mvnw verify                        # unitarias + integración de API (requiere Docker en ejecución)
```

Las pruebas de integración usan Testcontainers: cada ejecución levanta un PostgreSQL efímero, con el reloj fijado en
31/10/2026 12:00 y los datos de prueba del documento 05 §7. El reporte de cobertura queda en
`v2/backend/target/site/jacoco/index.html`.

Si Docker no está disponible, se puede usar un PostgreSQL local desechable
en `127.0.0.1:55432`, base `huertos_test` y usuario y contraseña de prueba
`huertos`. La alternativa se activa desde la carpeta v2/backend con:

./mvnw verify -Dhuertos.pruebas.postgres-externo=true

En PowerShell:

.\mvnw.cmd '-Dhuertos.pruebas.postgres-externo=true' verify

La suite borra y repuebla las tablas de esa base antes de cada caso.
Esta instancia se reserva exclusivamente para pruebas.

```bash
docker compose up -d                 # la base debe estar arriba
cd v2/frontend
npx playwright install chromium      # solo la primera vez
npx playwright test                  # recorridos en navegador, incluido P-055 (demostración completa)
```

Playwright levanta el backend con el perfil `e2e` en el puerto 8081,
utiliza la base aislada `huertos_e2e` y ejecuta Vite en el puerto 5174.
Los datos se restauran antes de cada caso.

En el candidato integrado, P-055 incluye un recorrido con CAL-T y otro
con fechas reales fuera de su tramo controlado. P-050 compara los eventos
lunares de noviembre de 2026 con
[USNO](https://aa.usno.navy.mil/calculated/moon/phases?year=2026).
Estas verificaciones se comprueban al integrar los aportes correspondientes.



## Despliegue

La aplicación se despliega como **un contenedor** construido con el `Dockerfile` más **una base PostgreSQL
administrada** (doc 06 §14). Sirve cualquier servicio que construya imágenes desde un repositorio de GitHub y
ofrezca PostgreSQL, por ejemplo Render, Railway o Fly.io.

### 1. Construir y probar la imagen en tu equipo

```bash
docker build -t huertos-medicinales .

docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5433/huertos \
  -e DB_USER=huertos -e DB_PASSWORD=huertos \
  -e DEMO_PASSWORD=una-clave-local \
  -e COOKIE_SECURE=false \
  huertos-medicinales
```

`host.docker.internal` apunta al PostgreSQL de `docker compose up -d`. `COOKIE_SECURE=false` solo se usa en local,
porque `http://localhost` no es HTTPS.

### 2. Crear la base PostgreSQL en el servicio

Crea una base PostgreSQL 15 o superior y copia sus datos de conexión. Los servicios suelen entregar una URL del tipo
`postgres://usuario:clave@servidor:5432/base`. Spring necesita esos datos **por separado y en formato JDBC**:

| Dato del servicio | Variable de la aplicación |
|---|---|
| `servidor`, puerto y `base` | `DB_URL=jdbc:postgresql://servidor:5432/base?sslmode=require` |
| `usuario` | `DB_USER=usuario` |
| `clave` | `DB_PASSWORD=clave` |

Agrega `?sslmode=require` si el servicio exige conexión cifrada (la mayoría de los planes administrados lo exigen).
Si la base está en la misma red privada del servicio, puede no hacer falta.

### 3. Crear el servicio web desde el repositorio

1. Conecta el repositorio de GitHub y elige el tipo **Docker** (el servicio detecta el `Dockerfile` de la raíz).
2. Configura las variables de entorno: `DB_URL`, `DB_USER`, `DB_PASSWORD` y `DEMO_PASSWORD` (una clave **nueva**,
   distinta de la de tu equipo). La imagen ya trae `COOKIE_SECURE=true`.
3. El puerto: la aplicación escucha en `PORT` (8080 si no existe). Si el servicio asigna `PORT` solo, no hagas nada;
   si pide el puerto del contenedor, indica `8080`.
4. Ruta de verificación de salud (si la pide): `/api/publico/huertos`.
5. Despliega. En el primer arranque Flyway crea las tablas y carga los datos de demostración.

### 4. Comprobar el despliegue

- `https://<tu-servicio>/` muestra el mapa con los dos huertos publicados de demostración.
- `https://<tu-servicio>/huertos/1/reto` carga el reto (las rutas de la aplicación las resuelve el backend).
- Ingresa con `lider.demo1` y la `DEMO_PASSWORD` del servicio.

> Algunos planes gratuitos suspenden la aplicación tras un rato sin visitas y el primer acceso tarda en
> despertarla. **Ábrela unos minutos antes de la demostración** (doc 06 §14).

### Integración continua

`.github/workflows/ci.yml` configura cuatro trabajos: pruebas del backend,
compilación del frontend, recorridos Playwright con PostgreSQL y
construcción de la imagen Docker.

El flujo se activa en cada pull request y en los cambios enviados a `main` o `develop`.
La imagen se construye después de que los otros tres trabajos terminen
correctamente. Los reportes de pruebas y cobertura se publican como
artefactos en GitHub Actions.

El resultado de cada ejecución se verifica en la pestaña Actions del
repositorio.

## Variables de entorno

| Variable | Valor por defecto | Uso |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/huertos` | Conexión JDBC a PostgreSQL |
| `DB_USER` | `huertos` | Usuario de la base |
| `DB_PASSWORD` | `huertos` | Clave de la base |
| `DEMO_PASSWORD` | vacía | Clave de las cuentas de demostración; vacía = nadie puede ingresar |
| `DEMOSTRACION` | `false` (`true` en `docker-compose.yml`) | Muestra en el pie el aviso de datos ficticios (RT-V2-01) |
| `APP_VERSION` | `desarrollo` | Versión del candidato que muestra el pie; CI la fija al commit al construir la imagen |
| `COOKIE_SECURE` | `false` (`true` en la imagen) | La cookie de sesión solo viaja por HTTPS |
| `PORT` | `8080` | Puerto HTTP de la aplicación |

Las credenciales reales nunca se guardan en el repositorio: `.env` está en `.gitignore` y `.env.example` solo trae
valores de ejemplo.

## Solución de problemas

| Síntoma | Causa y solución |
|---|---|
| `Could not find a valid Docker environment` al correr pruebas | Docker Desktop no está abierto. Ábrelo y espera a que diga *Engine running*. |
| El backend no conecta a la base o falla la autenticación | Otro PostgreSQL ocupa el puerto. El proyecto usa **5433**; revisa `DB_URL`. |
| No puedo ingresar con `lider.demo1` | La base se creó sin `DEMO_PASSWORD` o con otra clave. Borra los datos (`down -v`) y vuelve a levantar con la variable. |
| Playwright falla al restaurar los datos | Falta la base `huertos_e2e` en un volumen creado antes: `docker compose exec postgres psql -U huertos -c "CREATE DATABASE huertos_e2e;"` |
| `port is already allocated` | El puerto 8080 o 5433 está ocupado. Cambia `APP_PORT` en `.env` o detén el otro proceso. |
| Tras desplegar, el ingreso no mantiene la sesión | El sitio no está en HTTPS y `COOKIE_SECURE=true`. Usa la URL `https://` del servicio. |

## Documentación

| Documento | Contenido |
|---|---|
| [Diseño V2 · resumen](docs/v2/Diseno_V2_resumen_techmOS.md) | Línea base, arquitectura C4, modelo de datos y diseño de software |
| [Diseño V2 · detalle](docs/v2/Diseno_V2_detalle_techmOS.md) | Las mismas partes con todo el detalle |
| [Matriz de trazabilidad V2](docs/v2/Matriz_de_trazabilidad_V2_techmOS.md) | Requisitos y su diseño |
| [Diagramas V2 en SVG](docs/v2/diagramas) | C4, clases, datos, conexiones, estados y secuencias |
| [Documentación de la V1](docs/v1/README.md) | Documentos entregados con la V1 |

Estado del trabajo y siguientes pasos: [`SIGUIENTES_PASOS.md`](SIGUIENTES_PASOS.md).

## Forma de trabajo

- Una rama por historia (`hu-014-registrar-siembra`) y un pull request revisado por otro integrante.
- Mensajes de commit que citan la historia: `HU-014: valida el tamaño de la fotografía`.
- Una historia está terminada cuando cumple la definición de terminado del documento 02 §6.

## Corrección de autoridad y catálogo institucional (12/11/2026)

La comunidad escoge al líder y el MSP lo autoriza. El líder incorpora fichas del catálogo institucional de lectura y gestiona fotografías, cultivos y evidencias; no redacta información medicinal. La carga inicial contiene cuatro fichas trazadas a los anexos MSP, sin dosis ni usos terapéuticos incorporados. V4 conserva relaciones y registros operativos, sustituye el contenido educativo coincidente por su referencia institucional y mantiene privados los registros sin correspondencia.

La documentación de la V1 está en [docs/v1](docs/v1/README.md). La evidencia de V1 conserva sus resultados históricos. Para el producto actual, véanse el índice V2, los resultados de la nueva regresión y el flujo CI. No usar datos o contraseñas de demostración como acreditación de autorización real.

## Documentación vigente de V2

El código V2 se encuentra en v2/backend y v2/frontend. [Índice V2](docs/v2/README.md) · [Correcciones y criterios de aceptación](docs/v2/Correcciones_V2_techmOS.md). Los registros de V1 se conservan en los directorios de la primera iteración.
