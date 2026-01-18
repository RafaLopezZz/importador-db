@echo off
echo ====================================
echo   ImportadorDB - Excel to Database
echo ====================================
echo.

REM Configurar Java 25
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-25.0.1.8-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM Verificar versión de Java
echo Verificando Java...
java -version 2>&1 | findstr "25" >nul
if %ERRORLEVEL% NEQ 0 (
    echo ADVERTENCIA: No se detectó Java 25. Verifique la instalación.
    echo Se continuará con la versión detectada...
)
echo.

REM Verificar si Maven está instalado
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven no está instalado o no está en el PATH
    echo Por favor instale Maven desde https://maven.apache.org/
    pause
    exit /b 1
)

echo Compilando proyecto...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: La compilación falló
    pause
    exit /b 1
)

echo.
echo Iniciando aplicación...
echo.

call mvn javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: La aplicación falló al iniciar
    pause
    exit /b 1
)

echo.
echo Aplicación cerrada
pause
