#!/bin/bash
# ─────────────────────────────────────────────────────────────────────────────
#  Clínica MediCare — Lançador para Linux
#  Verifica Java, instala se possível, e abre a aplicação GUI
# ─────────────────────────────────────────────────────────────────────────────

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$SCRIPT_DIR/ClinicaMediCare.jar"

echo "======================================"
echo "  Clínica MediCare — Sistema de Gestão"
echo "======================================"

# Verificar se o JAR existe
if [ ! -f "$JAR" ]; then
    echo ""
    echo "ERRO: Ficheiro ClinicaMediCare.jar não encontrado!"
    echo "Certifique-se de que o script está na mesma pasta que o JAR."
    echo ""
    read -p "Prima Enter para sair..." dummy
    exit 1
fi

# Verificar se Java está instalado
if command -v java &>/dev/null; then
    JAVA_VER=$(java -version 2>&1 | head -1)
    echo ""
    echo "Java encontrado: $JAVA_VER"
    echo "A abrir a aplicação..."
    echo ""
    java -jar "$JAR"
    exit $?
fi

# Java não encontrado — tentar instalar automaticamente
echo ""
echo "Java não encontrado no sistema."
echo ""

# Detectar distribuição Linux
if command -v apt-get &>/dev/null; then
    echo "Sistema Debian/Ubuntu detectado."
    echo "A instalar Java automaticamente (pode pedir senha)..."
    sudo apt-get update -qq && sudo apt-get install -y default-jre
    if command -v java &>/dev/null; then
        echo "Java instalado com sucesso! A abrir a aplicação..."
        java -jar "$JAR"
        exit 0
    fi
elif command -v dnf &>/dev/null; then
    echo "Sistema Fedora/RHEL detectado."
    echo "A instalar Java automaticamente (pode pedir senha)..."
    sudo dnf install -y java-21-openjdk
    if command -v java &>/dev/null; then
        echo "Java instalado com sucesso! A abrir a aplicação..."
        java -jar "$JAR"
        exit 0
    fi
elif command -v pacman &>/dev/null; then
    echo "Sistema Arch Linux detectado."
    echo "A instalar Java automaticamente (pode pedir senha)..."
    sudo pacman -S --noconfirm jre-openjdk
    if command -v java &>/dev/null; then
        echo "Java instalado com sucesso! A abrir a aplicação..."
        java -jar "$JAR"
        exit 0
    fi
fi

# Instalação automática falhou — instrucções manuais
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Instale Java manualmente e tente de novo:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "  Ubuntu/Debian:  sudo apt install default-jre"
echo "  Fedora:         sudo dnf install java-21-openjdk"
echo "  Arch Linux:     sudo pacman -S jre-openjdk"
echo "  Outro:          https://adoptium.net/temurin/releases/"
echo ""
echo "  Depois execute:  java -jar ClinicaMediCare.jar"
echo ""
read -p "Prima Enter para sair..." dummy
exit 1
