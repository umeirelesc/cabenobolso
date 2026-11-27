@echo off
start "" javaw -jar "%~dp0CabeNoBolso.jar"
if errorlevel 1 (
  echo.
  echo Nao foi possivel abrir. Verifique se o Java esta instalado: https://adoptium.net
  pause
)
