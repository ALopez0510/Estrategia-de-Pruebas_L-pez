@echo off
REM Sube el proyecto al repositorio de GitHub con tu usuario de Git en este equipo.
cd /d "%~dp0"
set REPO=https://github.com/ALopez0510/Estrategia-de-Pruebas_L-pez.git
where git >nul 2>&1
if errorlevel 1 (
  echo No se encontro Git en este equipo. Instalalo desde https://git-scm.com y vuelve a intentar.
  pause
  exit /b 1
)
if not exist .git git init
git checkout -B main
git remote remove origin >nul 2>&1
git remote add origin %REPO%
git add -A
git commit -m "Estrategia de pruebas: ejercicios A (unitarias + PIT), B (integracion H2/Postgres con Testcontainers) y C (Pact + WireMock), informe y capturas"
git push -u origin main
echo.
if errorlevel 1 (
  echo Hubo un problema al subir. Copia lo que dice arriba y pegalo en el chat.
) else (
  echo Listo. El proyecto ya esta en %REPO%
)
pause
