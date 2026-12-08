@echo off
REM Corrida de PIT SOLO con las pruebas iniciales (CommissionServiceTest) para ver los mutantes que sobreviven.
REM El informe queda en target\pit-inicial\index.html; el informe final (todas las pruebas) en target\pit-reports.
cd /d "%~dp0"
set LOG=%~dp0resultado-pit-inicial.txt
if not defined JAVA_HOME (
  for /d %%D in ("%USERPROFILE%\.jdks\*21*") do set "JAVA_HOME=%%~fD"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where mvn >nul 2>&1
if errorlevel 1 (
  for /d %%M in ("%USERPROFILE%\maven\*") do if exist "%%~fM\bin\mvn.cmd" set "PATH=%%~fM\bin;%PATH%"
)
echo Ejecutando PIT con las pruebas iniciales...
call mvn -B -o test-compile org.pitest:pitest-maven:mutationCoverage -Dpit.targetTests=ec.udla.pruebas.commission.CommissionServiceTest -Dpit.threshold=0 -Dpit.reports=target/pit-inicial > "%LOG%" 2>&1
type "%LOG%" | findstr /C:">> " /C:"BUILD"
echo.
echo Listo. Ya puedes volver al chat.
pause
