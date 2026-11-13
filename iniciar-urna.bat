@echo off
setlocal
pushd "%~dp0"
call verificar-java.bat
if errorlevel 1 goto falha
if not exist "urna-cidada-desktop\target\urna-cidada-desktop-1.0.0-SNAPSHOT.jar" (echo ERRO: execute compilar-java.bat primeiro. & goto falha)
if not defined URNA_API_BASE_URL set URNA_API_BASE_URL=http://127.0.0.1:8081
echo O backend deve estar iniciado em outra janela. A urna nao simula confirmacoes de registro.
java -jar "urna-cidada-desktop\target\urna-cidada-desktop-1.0.0-SNAPSHOT.jar"
if errorlevel 1 goto falha
popd
exit /b 0
:falha
echo Nao foi possivel abrir a urna. Consulte README.md.
popd
exit /b 1