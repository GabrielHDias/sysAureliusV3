#!/bin/bash
# Script de build para o Sistema de Fechamento de Caixa
# Requisito: Java JDK 17+ instalado

set -e
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$PROJECT_DIR/src/main/java"
OUT_DIR="$PROJECT_DIR/out"
JAR_NAME="fechamento-caixa.jar"

mkdir -p "$OUT_DIR"

echo "Compilando fontes Java..."
find "$SRC_DIR" -name "*.java" | xargs javac -encoding UTF-8 -d "$OUT_DIR"

echo "Empacotando JAR..."
cd "$OUT_DIR"
jar cfm "$PROJECT_DIR/$JAR_NAME" "$PROJECT_DIR/MANIFEST.MF" .

echo ""
echo "Build concluído! Execute com:"
echo "  ./executar.sh       (Linux/Mac)"
echo "  executar.bat        (Windows)"
