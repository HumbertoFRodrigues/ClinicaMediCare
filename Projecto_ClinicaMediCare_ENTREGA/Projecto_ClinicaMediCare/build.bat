@echo off
echo Compilando Sistema Clinica...
echo.
echo Opcao 1: Maven (recomendado) - mvn clean package
echo Opcao 2: Manual - javac direto
echo.
set /p choice="Escolha (1 ou 2): "

if "%choice%"=="1" (
    mvn clean package
    if %errorlevel% equ 0 (
        echo.
        echo Compilacao com Maven concluida!
        echo Para executar: java -cp target/clinic-system-1.0.jar clinic.ui.GuiApp
    )
) else (
    if not exist out mkdir out
    javac -d out src\clinic\model\*.java src\clinic\service\*.java src\clinic\ui\*.java src\clinic\*.java
    if %errorlevel% equ 0 (
        echo Compilacao manual concluida com sucesso!
    ) else (
        echo Erro na compilacao.
    )
)
pause

