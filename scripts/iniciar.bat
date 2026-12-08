@echo off
rem Abre el Sistema de Reserva de Laboratorios y Equipos.
rem Debe estar en la misma carpeta que reserva-laboratorios-0.1.0.jar y db.properties.
cd /d "%~dp0"
java -version >nul 2>&1
if errorlevel 1 (
    echo No se encontro Java. Instala el JDK 21 y vuelve a abrir este archivo.
    pause
    exit /b 1
)
java -jar reserva-laboratorios-0.1.0.jar
if errorlevel 1 pause
