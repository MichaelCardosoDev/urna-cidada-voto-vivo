@echo off
where java >nul 2>&1
if errorlevel 1 (echo ERRO: instale Java 21 e adicione ao PATH. & exit /b 1)
java -version 2>&1 | findstr /r /c:"version \"21\." >nul
if errorlevel 1 (echo ERRO: esta entrega exige Java 21. Confira java -version. & exit /b 1)
exit /b 0