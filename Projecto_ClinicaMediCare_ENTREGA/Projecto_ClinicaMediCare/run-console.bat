@echo off
echo Executando Sistema Clinica (Console)...
echo.

if exist target\clinic-system-1.0.jar (
    echo Usando Maven build...
    java -cp target/clinic-system-1.0.jar clinic.Main
) else if exist out (
    echo Usando compilacao manual...
    java -cp out clinic.Main
) else (
    echo Erro: projeto nao foi compilado.
    echo Execute build.bat primeiro.
)
pause
