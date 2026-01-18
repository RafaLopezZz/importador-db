@echo off
setlocal enabledelayedexpansion
echo ========================================
echo   ImportadorDB - Build JAR Ejecutable
echo ========================================
echo.

REM Configurar Java 25
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-25.0.1.8-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM Verificar versión de Java
echo Verificando Java...
java -version 2>&1 | findstr "25" >nul
if !ERRORLEVEL! NEQ 0 (
    echo ADVERTENCIA: No se detectó Java 25. Verifique la instalación.
)
echo.

REM Verificar Maven
where mvn >nul 2>nul
if !ERRORLEVEL! NEQ 0 (
    echo ERROR: Maven no encontrado en PATH
    pause
    exit /b 1
)

echo Construyendo JAR ejecutable...
echo.

REM Ejecutar Maven (sin modo silencioso para ver errores)
call mvn clean package -DskipTests
set BUILD_RESULT=!ERRORLEVEL!

if !BUILD_RESULT! NEQ 0 (
    echo.
    echo ERROR: La construcción falló
    pause
    exit /b 1
)

REM Limpiar archivo temporal
if exist "dependency-reduced-pom.xml" del "dependency-reduced-pom.xml" >nul 2>nul

REM Verificar que el JAR existe
if not exist "target\importador-db-1.0.0.jar" (
    echo.
    echo ERROR: No se encontró el JAR generado
    pause
    exit /b 1
)

REM Mostrar información del JAR
echo.
echo ========================================
echo   JAR CONSTRUIDO EXITOSAMENTE
echo ========================================
echo.
for %%F in (target\importador-db-1.0.0.jar) do (
    echo Archivo: %%~nxF
    echo Tamanio: %%~zF bytes
    echo Ruta:    %%~dpnxF
)
echo.
echo Para ejecutar: java -jar target\importador-db-1.0.0.jar
echo.
pause
endlocal
