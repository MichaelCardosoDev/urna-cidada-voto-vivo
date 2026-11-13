@echo off
setlocal
pushd "%~dp0"
call verificar-java.bat
if errorlevel 1 goto falha
if not exist "urna-cidada-backend\target\urna-cidada-backend-1.0.0-SNAPSHOT.jar" (echo ERRO: execute compilar-java.bat primeiro. & goto falha)
if "%~1"=="emulador" goto emulador
if not defined FIREBASE_PROJECT_ID (echo ERRO: configure FIREBASE_PROJECT_ID e ADC conforme README. & goto falha)
if defined FIRESTORE_EMULATOR_HOST (echo ERRO: para testes use iniciar-backend.bat emulador. & goto falha)
echo Firebase real. Protecao App Check segue a configuracao definida pelo operador.
goto executar
:emulador
set FIREBASE_PROJECT_ID=demo-urna-cidada
set FIRESTORE_EMULATOR_HOST=127.0.0.1:8085
set FIREBASE_APP_CHECK_REQUIRED=false
echo AMBIENTE DE TESTES: inicie o Firestore Emulator antes. Nenhuma nuvem real sera usada.
:executar
java -jar "urna-cidada-backend\target\urna-cidada-backend-1.0.0-SNAPSHOT.jar"
if errorlevel 1 goto falha
popd
exit /b 0
:falha
echo Backend nao iniciado. Consulte README.md.
popd
exit /b 1