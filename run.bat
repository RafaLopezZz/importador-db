@echo off
echo ====================================
echo   ImportadorDB - Excel to Database
echo ====================================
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
