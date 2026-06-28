@echo off
REM ============================================================================
REM run-gui.bat - Executa a interface gráfica da Clínica MediCare
REM Gerado por: mvn clean package  (JAR em target/ClinicaMediCare.jar)
REM ============================================================================

setlocal

REM Caminho do Java (Temurin 21 instalado no sistema)
set JAVA_EXE="C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot\bin\javaw.exe"

REM Se java estiver no PATH, usar directamente
where java >nul 2>&1
if %errorlevel% equ 0 set JAVA_EXE=javaw

REM Verificar que o JAR existe
if not exist "%~dp0target\ClinicaMediCare.jar" (
    echo.
    echo  ERRO: JAR nao encontrado em target\ClinicaMediCare.jar
    echo  Por favor compile primeiro com:
    echo    C:\Programas\Apache\Maven\apache-maven-3.9.16\bin\mvn.cmd clean package
    echo.
    pause
    exit /b 1
)

REM Iniciar a aplicacao (javaw nao abre janela de consola)
start "" %JAVA_EXE% -jar "%~dp0target\ClinicaMediCare.jar"

exit /b 0
