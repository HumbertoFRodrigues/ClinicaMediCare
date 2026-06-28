@echo off
REM ============================================================================
REM SETUP.bat - Instalador Automático do Clínica System
REM Instala Java, Maven e compila o projeto automaticamente
REM ============================================================================

setlocal enabledelayedexpansion

cls
color 0A
echo.
echo ╔══════════════════════════════════════════════════════════════════════════╗
echo ║                                                                          ║
echo ║                  CLÍNICA SYSTEM - INSTALADOR AUTOMÁTICO                 ║
echo ║                                                                          ║
echo ╚══════════════════════════════════════════════════════════════════════════╝
echo.

REM Verificar se Java está instalado
echo [1/4] Verificando Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java NÃO está instalado!
    echo.
    echo Transferindo Java 11 (pode demorar alguns minutos)...
    echo.
    
    REM Download Java (versão portável)
    cd /d %temp%
    powershell -Command "Invoke-WebRequest -Uri 'https://github.com/AdoptOpenJDK/openjdk11-binaries/releases/download/jdk-11.0.13+8/OpenJDK11U-jdk_x64_windows_hotspot_11.0.13_8.zip' -OutFile 'java.zip' -ErrorAction SilentlyContinue"
    
    if exist java.zip (
        echo Descompactando Java...
        powershell -Command "Expand-Archive -Path java.zip -DestinationPath . -ErrorAction SilentlyContinue"
        set JAVA_HOME=%temp%\jdk-11.0.13+8
        set PATH=!JAVA_HOME!\bin;!PATH!
    ) else (
        echo.
        echo ⚠️  Não consegui instalar automaticamente.
        echo.
        echo Instale Java manualmente:
        echo 👉 https://www.oracle.com/java/technologies/javase-jdk11-downloads.html
        echo.
        echo Depois volte a executar SETUP.bat
        pause
        exit /b 1
    )
) else (
    echo ✅ Java encontrado!
)

REM Verificar Maven
echo [2/4] Verificando Maven...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven NÃO está instalado!
    echo.
    echo Transferindo Maven (pode demorar)...
    
    cd /d %temp%
    powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.8.1/binaries/apache-maven-3.8.1-bin.zip' -OutFile 'maven.zip' -ErrorAction SilentlyContinue"
    
    if exist maven.zip (
        echo Descompactando Maven...
        powershell -Command "Expand-Archive -Path maven.zip -DestinationPath . -ErrorAction SilentlyContinue"
        set M2_HOME=%temp%\apache-maven-3.8.1
        set PATH=!M2_HOME!\bin;!PATH!
    ) else (
        echo.
        echo ⚠️  Não consegui instalar Maven automaticamente.
        echo Instale manualmente: https://maven.apache.org/download.cgi
        pause
        exit /b 1
    )
) else (
    echo ✅ Maven encontrado!
)

REM Voltar para projeto
cd /d "%~dp0"

REM Compilar projeto
echo.
echo [3/4] Compilando projeto...
echo (Isto pode demorar 2-3 minutos na primeira vez)
echo.

mvn clean package -DskipTests >nul 2>&1

if %errorlevel% neq 0 (
    echo.
    echo ❌ Erro na compilação!
    echo.
    echo Tente manualmente:
    echo   mvn clean package
    echo.
    pause
    exit /b 1
) else (
    echo ✅ Compilação concluída com sucesso!
)

REM Criar atalhos
echo.
echo [4/4] Criando atalhos...

REM Criar atalho para GUI
powershell -Command "
$WshShell = New-Object -ComObject WScript.Shell
$Shortcut = $WshShell.CreateShortcut('%~dp0ClinicSystem.lnk')
$Shortcut.TargetPath = 'java'
$Shortcut.Arguments = '-cp target\clinic-system-1.0.jar clinic.ui.GuiApp'
$Shortcut.WorkingDirectory = '%~dp0'
$Shortcut.IconLocation = 'C:\Windows\System32\imageres.dll,3'
$Shortcut.Save()
" 2>nul

echo ✅ Atalho criado: ClinicSystem.lnk

REM Sucesso
cls
color 0A
echo.
echo ╔══════════════════════════════════════════════════════════════════════════╗
echo ║                                                                          ║
echo ║                    ✅ INSTALAÇÃO CONCLUÍDA COM SUCESSO!                ║
echo ║                                                                          ║
echo ╚══════════════════════════════════════════════════════════════════════════╝
echo.
echo 🎉 Agora pode executar:
echo.
echo   1. Double-click em: run-gui.bat
echo   2. Ou double-click em: ClinicSystem.lnk
echo.
echo 📝 Login padrão:
echo   Utilizador: admin
echo   Senha: admin
echo.
echo 📚 Documentação:
echo   - README.FIRST.md (comece aqui)
echo   - COMO_EXECUTAR.md (instruções detalhadas)
echo   - RELATORIO.md (relatório técnico)
echo.
pause
