@echo off
setlocal
pushd "%~dp0"
call verificar-java.bat
if errorlevel 1 goto falha
where mvn >nul 2>&1
if errorlevel 1 (echo ERRO: instale Maven e adicione ao PATH. & goto falha)
call mvn clean verify
if errorlevel 1 goto falha
echo Compilacao e testes padrao aprovados. Testes graficos e emulador exigem os perfis do README.
popd
exit /b 0
:falha
popd
exit /b 1