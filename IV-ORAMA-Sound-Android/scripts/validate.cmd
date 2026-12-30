@echo off
setlocal
cd /d "%~dp0.."
java scripts/Compile.java || exit /b 1
java -cp target/offline-classes com.ivorama.sound.experiment.ValidationSuite || exit /b 1
java -cp target/offline-classes com.ivorama.sound.lab.LabValidation || exit /b 1

java -cp target/offline-classes com.ivorama.sound.lab.ResearchValidation
if errorlevel 1 exit /b 1
