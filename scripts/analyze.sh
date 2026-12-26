#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
[ "$#" -eq 2 ] || { echo "Usage: scripts/analyze.sh input.wav output.json" >&2; exit 1; }
java -cp target/offline-classes com.ivorama.sound.experiment.ExperimentRunner config/experiment.yml "$1" "$2" config/advanced.yml config/pattern.yml config/perception-info.yml config/dynamics.yml config/hybrid.yml
