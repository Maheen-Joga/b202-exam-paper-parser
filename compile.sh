#!/bin/bash
# Compiles the project into build/ (requires JDK 11+).
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

CP=""
for jar in lib/*.jar; do
    [ -f "$jar" ] && CP="$CP:$jar"
done
CP="${CP:1}"

mkdir -p build
javac --release 11 -d build -cp "$CP" $(find src -name "*.java") && echo "Compiled to build/"
