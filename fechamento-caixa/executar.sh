#!/bin/bash
# Executa o Sistema de Fechamento de Caixa
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "$SCRIPT_DIR/fechamento-caixa.jar"
