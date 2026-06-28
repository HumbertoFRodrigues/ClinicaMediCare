@echo off
REM ============================================================================
REM EXECUTAR.bat - Abre direto a Clinica System (sem menu)
REM ============================================================================

echo.
echo Iniciando Clinica System...
echo.

REM Executar a aplicacao GUI
call run-gui.bat

echo.
echo Aplicacao fechada.
echo.

exit /b 0
