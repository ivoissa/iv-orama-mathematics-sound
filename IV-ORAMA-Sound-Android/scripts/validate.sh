#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
java scripts/Compile.java
java -cp target/offline-classes com.ivorama.sound.experiment.ValidationSuite

java -cp target/offline-classes com.ivorama.sound.lab.LabValidation
java -cp target/offline-classes com.ivorama.sound.lab.ResearchValidation
