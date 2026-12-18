<#
.SYNOPSIS
    Analiza la versión 2 con SonarQube (perfil Sonar way comprehensive) usando contenedores Docker.

.DESCRIPTION
    Compila y verifica el backend (JaCoCo y Surefire), compila el frontend y ejecuta SonarScanner en un contenedor
    conectado a la red del servidor techmos-sonarqube. La configuración de análisis vive en sonar-project.properties
    (raíz del repositorio). El token se guarda fuera del repositorio, protegido con DPAPI, en
    %LOCALAPPDATA%\techmos-sonarqube\analysis-token.dpapi, y solo se entrega al scanner durante el análisis.
    Ver docs/v2/Calidad_SonarQube_V2_techmOS.md §5.

.PARAMETER Repositorio
    Raíz del clon que contiene v2/ y sonar-project.properties. Por defecto, la carpeta actual.

.PARAMETER ReutilizarReportes
    Omite "mvnw clean verify" si target/ ya tiene clases y reportes de la misma revisión (inspección rápida).
#>
param(
    [string]$Repositorio = (Get-Location).Path,
    [switch]$ReutilizarReportes
)

# Los comandos nativos (mvnw, npm, docker) escriben avisos en stderr: se evalúa su código de salida.
$ErrorActionPreference = 'Continue'
$raizSonar = Join-Path $env:LOCALAPPDATA 'techmos-sonarqube'
$tokenRuta = Join-Path $raizSonar 'analysis-token.dpapi'
$red = 'techmos-sonar'
$Repositorio = (Resolve-Path -LiteralPath $Repositorio).Path
if (!(Test-Path -LiteralPath (Join-Path $Repositorio 'sonar-project.properties'))) {
    throw 'Indica la raíz del repositorio (con sonar-project.properties y la carpeta v2).'
}
if (!(Test-Path -LiteralPath $tokenRuta)) {
    throw "Falta el token de análisis en $tokenRuta. Configura primero el servidor (guía §5)."
}
if (!$env:JAVA_HOME) {
    $env:JAVA_HOME = Join-Path $env:USERPROFILE '.jdks\openjdk-21.0.2'
}

# Servidor disponible y en una red compartida con el scanner.
if ((docker inspect --format '{{.State.Running}}' techmos-sonarqube) -ne 'true') {
    docker start techmos-sonarqube | Out-Null
}
if ((docker network ls --format '{{.Name}}') -notcontains $red) { docker network create $red | Out-Null }
$conectado = docker inspect --format '{{json .NetworkSettings.Networks}}' techmos-sonarqube
if ($conectado -notmatch $red) { docker network connect $red techmos-sonarqube }
for ($i = 0; $i -lt 60; $i++) {
    try {
        if ((Invoke-RestMethod 'http://127.0.0.1:9000/api/system/status' -TimeoutSec 4).status -eq 'UP') { break }
    } catch {
        # El servidor todavía se está iniciando.
    }
    Start-Sleep -Seconds 3
}

$commit = (git -C $Repositorio rev-parse HEAD).Trim()
$backend = Join-Path $Repositorio 'v2\backend'
$frontend = Join-Path $Repositorio 'v2\frontend'
$m2 = Join-Path $env:USERPROFILE '.m2\repository'

Push-Location $backend
try {
    if ($ReutilizarReportes) {
        .\mvnw.cmd -B -q '-DskipTests' test-compile
    } else {
        .\mvnw.cmd -B clean verify
    }
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación o verificación Java.' }
    .\mvnw.cmd -B -q '-DincludeScope=test' '-Dmdep.pathSeparator=,' '-Dmdep.outputFile=target/sonar-dependencias.txt' dependency:build-classpath
    if ($LASTEXITCODE -ne 0) { throw 'No se pudieron resolver las dependencias Java.' }
    # Rutas del repositorio Maven vistas desde el contenedor (/m2).
    $bibliotecas = (Get-Content 'target\sonar-dependencias.txt' -Raw).Trim().Replace($m2, '/m2').Replace('\', '/')
} finally { Pop-Location }

Push-Location $frontend
try {
    npm.cmd ci --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'Falló la instalación de dependencias web.' }
    npm.cmd run build
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación web.' }
} finally { Pop-Location }

# En un worktree, .git es un archivo que apunta a una ruta de Windows que el contenedor no ve:
# se analiza sin SCM (la revisión se informa igual con sonar.scm.revision).
$opcionesScm = @()
if (Test-Path -LiteralPath (Join-Path $Repositorio '.git') -PathType Leaf) {
    $opcionesScm = @('-Dsonar.scm.disabled=true')
}

$seguro = (Get-Content -LiteralPath $tokenRuta -Raw).Trim() | ConvertTo-SecureString
$env:SONAR_TOKEN = [Net.NetworkCredential]::new('sonar', $seguro).Password
try {
    docker run --rm --network $red `
        -e SONAR_HOST_URL=http://techmos-sonarqube:9000 -e SONAR_TOKEN `
        -e SONAR_SCANNER_OPTS='-Xmx2048m' `
        -v "${Repositorio}:/usr/src" -v "${m2}:/m2:ro" `
        sonarsource/sonar-scanner-cli:latest `
        "-Dsonar.projectVersion=$($commit.Substring(0, 7))" "-Dsonar.scm.revision=$commit" `
        "-Dsonar.java.libraries=$bibliotecas" "-Dsonar.java.test.libraries=$bibliotecas" `
        '-Dsonar.javascript.node.maxspace=4096' '-Dsonar.qualitygate.wait=true' '-Dsonar.qualitygate.timeout=600' `
        @opcionesScm
    if ($LASTEXITCODE -ne 0) { throw 'El análisis terminó con error o el Quality Gate no se aprobó.' }
} finally {
    Remove-Item Env:SONAR_TOKEN -ErrorAction SilentlyContinue
}
Write-Host "Análisis de $commit publicado en http://localhost:9000/dashboard?id=techmos-v2"
