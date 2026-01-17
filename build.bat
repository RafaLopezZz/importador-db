@echo off
echo ========================================
echo   ImportadorDB - Build JAR Ejecutable
echo ========================================
echo.

REM Verificar si Maven está instalado
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven no está instalado o no está en el PATH
    echo Por favor instale Maven desde https://maven.apache.org/
    pause
    exit /b 1
)

echo Limpiando proyecto anterior...
call mvn clean

echo.
echo Ejecutando tests...
call mvn test

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ADVERTENCIA: Algunos tests fallaron
    echo ¿Desea continuar con la construcción del JAR? (S/N)
    set /p continuar=
    if /i not "%continuar%"=="S" (
        echo Construcción cancelada
        pause
        exit /b 1
    )
)

echo.
echo Construyendo JAR ejecutable...
call mvn package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: La construcción del JAR falló
    pause
    exit /b 1
)

echo.
echo ========================================
echo   JAR CONSTRUIDO EXITOSAMENTE
echo ========================================
echo.
echo El archivo JAR se encuentra en:
echo   target\importador-db-1.0.0.jar
echo.
echo Para ejecutar:
echo   java -jar target\importador-db-1.0.0.jar
echo.
pause
