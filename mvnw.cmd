@REM ----------------------------------------------------------------------------
@REM Maven Wrapper Script (Windows)
@REM Généré pour le Serious Game AssuRDirect – habitation-service
@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one or more
@REM contributor license agreements.  Licensed under the Apache License, v2.0
@REM ----------------------------------------------------------------------------
@echo off
setlocal enableextensions enabledelayedexpansion

set MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
if not "%MAVEN_PROJECTBASEDIR%" == "" goto endDetect

set EXEC_DIR=%CD%
set WDIR=%EXEC_DIR%
:findBaseDir
if exist "%WDIR%\.mvn" goto baseDirFound
cd ..
if "%WDIR%" == "%CD%" goto baseDirNotFound
set WDIR=%CD%
goto findBaseDir

:baseDirFound
set MAVEN_PROJECTBASEDIR=%WDIR%
cd "%EXEC_DIR%"
goto endDetect

:baseDirNotFound
set MAVEN_PROJECTBASEDIR=%EXEC_DIR%
cd "%EXEC_DIR%"

:endDetect

set WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar
set WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties

@REM Lecture de la wrapperUrl depuis les properties
for /f "usebackq tokens=1,2 delims==" %%a in ("%WRAPPER_PROPERTIES%") do (
    if "%%a"=="wrapperUrl" set WRAPPER_URL=%%b
)

@REM Téléchargement du wrapper jar si absent
if not exist "%WRAPPER_JAR%" (
    echo Téléchargement du Maven Wrapper...
    where curl >nul 2>&1
    if !errorlevel! equ 0 (
        curl -fsSL -o "%WRAPPER_JAR%" "%WRAPPER_URL%"
    ) else (
        powershell -Command "Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'" 2>nul
    )
    if not exist "%WRAPPER_JAR%" (
        echo ERREUR : impossible de télécharger le Maven Wrapper.
        echo Vérifiez votre connexion internet ou installez Maven manuellement.
        pause
        exit /b 1
    )
)

@REM Détection de Java
if defined JAVA_HOME (
    set JAVACMD=%JAVA_HOME%\bin\java.exe
) else (
    where java >nul 2>&1
    if errorlevel 1 (
        echo ERREUR : Java non trouvé.
        echo Installez JDK 17 depuis https://adoptium.net puis relancez ce script.
        echo.
        echo Conseil : après installation, relancez votre terminal ou redémarrez.
        pause
        exit /b 1
    )
    set JAVACMD=java
)

@REM Vérification version Java
for /f tokens^=2-5^ delims^=.-_+^" %%j in ('"%JAVACMD%" -fullversion 2^>^&1') do set "JAVA_VERSION_MAJOR=%%j"
if !JAVA_VERSION_MAJOR! LSS 17 (
    echo ERREUR : Java 17+ requis ^(version détectée : !JAVA_VERSION_MAJOR!^).
    echo Installez JDK 17 depuis https://adoptium.net
    pause
    exit /b 1
)

@REM Lancement de Maven via le wrapper
"%JAVACMD%" ^
  %JAVA_OPTS% ^
  -classpath "%WRAPPER_JAR%" ^
  "-Dmaven.home=%M2_HOME%" ^
  "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" ^
  org.apache.maven.wrapper.MavenWrapperMain %*

if errorlevel 1 exit /b 1
