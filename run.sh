#!/bin/bash
# Exam Paper Parser & Generator
# Requires: Java 11+. PDF import works best with poppler's pdftotext
# (Mac: brew install poppler / Debian-Ubuntu: apt install poppler-utils).

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

CP="$SCRIPT_DIR/build"
for jar in "$SCRIPT_DIR/lib"/*.jar; do
    [ -f "$jar" ] && CP="$CP:$jar"
done

cd "$SCRIPT_DIR"
java -cp "$CP" com.papersetter.cli.Main "$@"
