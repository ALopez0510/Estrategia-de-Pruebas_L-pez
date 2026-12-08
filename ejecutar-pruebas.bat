@echo off
REM Ejecuta todas las pruebas (unitarias, integracion, contratos y PIT) y guarda la salida en resultado-mvn-verify.txt
REM Si una descarga de Maven se corta, reintenta hasta 4 veces.
cd /d "%~dp0"
set LOG=%~dp0resultado-mvn-verify.txt
set MVN_RED=-Daether.connector.http.retryHandler.count=10 -Daether.connector.http.retryHandler.requestSentEnabled=true -Daether.connector.requestTimeout=300000 -Daether.connector.connectTimeout=60000

if not defined JAVA_HOME (
  for /d %%D in ("%USERPROFILE%\.jdks\*21*") do set "JAVA_HOME=%%~fD"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn >nul 2>&1
if errorlevel 1 (
  for /d %%M in ("%USERPROFILE%\maven\*") do if exist "%%~fM\bin\mvn.cmd" set "PATH=%%~fM\bin;%PATH%"
)

set INTENTO=0
:reintentar
set /a INTENTO+=1
echo Intento %INTENTO% de 4: ejecutando mvn verify... la salida se guarda en resultado-mvn-verify.txt
(
  echo ===== Intento %INTENTO% =====
  echo JAVA_HOME=%JAVA_HOME%
  java -version
  call mvn -v
  docker version --format "Docker {{.Server.Version}}"
  echo ===== mvn verify =====
  call mvn -B -U %MVN_RED% verify
  call echo ===== Codigo de salida: %%ERRORLEVEL%% =====
) > "%LOG%" 2>&1

findstr /C:"Could not transfer artifact" /C:"Premature end of Content-Length" "%LOG%" >nul
if not errorlevel 1 if %INTENTO% LSS 4 (
  echo Se corto una descarga. Reintentando...
  goto reintentar
)

type "%LOG%" | findstr /C:"Tests run:" /C:"BUILD" /C:">> Generated" /C:"[ERROR]"
echo.
echo Listo. Ya puedes volver al chat.
pause
