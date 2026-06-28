#!/bin/bash
# =============================================================================
# run-linux.sh — Lançador para Linux (Ubuntu, Debian, Fedora, Arch, etc.)
#
# Como usar:
#   1. Abrir terminal na pasta do projeto
#   2. Dar permissão de execução (só na primeira vez):
#        chmod +x run-linux.sh
#   3. Executar:
#        ./run-linux.sh
#
# Requisito: Java 11 ou superior instalado
#   Ubuntu/Debian: sudo apt install default-jdk
#   Fedora:        sudo dnf install java-17-openjdk
#   Arch:          sudo pacman -S jdk-openjdk
# =============================================================================

# Pasta onde este script está localizado
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$DIR/target/ClinicaMediCare.jar"

# Verificar se Java está instalado
if ! command -v java &> /dev/null; then
    echo ""
    echo "ERRO: Java não encontrado."
    echo "Instale Java com:"
    echo "  Ubuntu/Debian: sudo apt install default-jdk"
    echo "  Fedora:        sudo dnf install java-17-openjdk"
    echo ""
    exit 1
fi

# Verificar se o JAR existe
if [ ! -f "$JAR" ]; then
    echo ""
    echo "ERRO: Ficheiro JAR não encontrado em: $JAR"
    echo "Compile primeiro com: mvn clean package"
    echo ""
    exit 1
fi

echo "A iniciar Clínica MediCare..."
java -Dfile.encoding=UTF-8 -jar "$JAR"
