@echo off
cd /d "%~dp0"
cls
echo ================================================
echo   CINE UNIROMANA - SISTEMA DE GESTION
echo ================================================
echo.
echo Credenciales para probar:
echo   Admin:  usuario=admin    contrasena=admin
echo   Cajero: usuario=cajero1  contrasena=1234
echo.
echo Sugerencia: en el menu escoge 2 para abrir la GUI
echo ------------------------------------------------
echo.

REM Compilar si no existe la carpeta out
if not exist "out" (
    echo Compilando proyecto por primera vez...
    mkdir out
    dir /s /b src\*.java > sources.txt
    javac -cp "libs\gson-2.10.1.jar" -d out @sources.txt
    del sources.txt
    echo Compilacion completa.
    echo.
)

REM Ejecutar el programa
java -cp "out;libs\gson-2.10.1.jar" Main

echo.
pause
