@echo off
setlocal
cd /d "%~dp0.."
if "%~2"=="" (
  echo Usage: scripts\analyze.cmd input.wav output.json
  exit /b 1
)
java -cp target/offline-classes com.ivorama.sound.experiment.ExperimentRunner config/experiment.yml "%~1" "%~2" config/advanced.yml config/pattern.yml config/perception-info.yml config/dynamics.yml config/hybrid.yml
exit /b %errorlevel%
