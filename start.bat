@echo off
setlocal enabledelayedexpansion
REM ============================================================
REM Script de démarrage – AssuRDirect Habitation Service
REM Windows (Invite de commandes)
REM Usage : start.bat [--docker] [--latence <ms>]
REM ============================================================

set LATENCE=300
set MODE=java

:parse_args
if "%1"=="--docker"  (set MODE=docker & shift & goto parse_args)
if "%1"=="--latence" (set LATENCE=%2 & shift & shift & goto parse_args)
if "%1"=="--help"    goto show_help
if "%1"=="-h"        goto show_help
if not "%1"=="" (echo Option inconnue : %1 & exit /b 1)
goto start

:show_help
echo.
echo Usage : start.bat [--docker] [--latence ms]
echo.
echo   --docker         Démarre via Docker Compose (recommandé si Java absent)
echo   --latence ms     Latence simulée AS400 en ms (défaut: 300)
echo                    Mettre 2500 pour les alertes slow-query (Atelier 3)
exit /b 0

:start
echo.
echo  ╔══════════════════════════════════════════════════════╗
echo  ║   AssuRDirect - Habitation Service (Serious Game)    ║
echo  ╚══════════════════════════════════════════════════════╝
echo.

if "%MODE%"=="docker" goto docker_mode

REM ---- Mode Java + Maven Wrapper --------------------------------
echo  Mode : Java (Maven Wrapper)
echo.

REM Vérification Java
where java >nul 2>&1
if errorlevel 1 (
    echo  ERREUR : Java n'est pas installe.
    echo.
    echo  Installez JDK 17 depuis : https://adoptium.net
    echo.
    echo  Conseil : cochez "Add to PATH" lors de l'installation,
    echo            puis relancez ce terminal.
    pause
    exit /b 1
)

REM Vérification version Java
for /f tokens^=2-5^ delims^=.-_+^" %%j in ('java -fullversion 2^>^&1') do set JAVA_MAJOR=%%j
if !JAVA_MAJOR! LSS 17 (
    echo  ERREUR : Java 17+ requis ^(version detectee : !JAVA_MAJOR!^)
    echo  Installez JDK 17 depuis : https://adoptium.net
    pause
    exit /b 1
)

echo  Java detecte : OK (version !JAVA_MAJOR!+^)
echo  Latence AS400 simulee : %LATENCE%ms
echo.
echo  Compilation et demarrage...
echo.

call mvnw.cmd spring-boot:run ^
    -Dspring-boot.run.jvmArguments="-Das400.simulated-latency-ms=%LATENCE%" ^
    --no-transfer-progress

goto end_message

REM ---- Mode Docker ----------------------------------------------
:docker_mode
echo  Mode : Docker Compose
echo.

where docker >nul 2>&1
if errorlevel 1 (
    echo  ERREUR : Docker n'est pas installe.
    echo  Installez Docker Desktop : https://www.docker.com/products/docker-desktop
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo  ERREUR : Docker n'est pas demarre.
    echo  Lancez Docker Desktop puis relancez ce script.
    pause
    exit /b 1
)

echo  Latence AS400 simulee : %LATENCE%ms
echo.
set AS400_LATENCY_MS=%LATENCE%
docker compose up --build

:end_message
echo.
echo  Service disponible sur http://localhost:8080
echo  Console H2   : http://localhost:8080/h2-console
echo  Health check : http://localhost:8080/actuator/health
echo  API Contrats : http://localhost:8080/api/contrats
echo.
pause
