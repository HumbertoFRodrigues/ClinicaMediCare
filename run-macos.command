#!/bin/bash
# =============================================================================
# run-macos.command — Lançador para macOS (duplo clique no Finder)
#
# Como usar:
#   Opção A — Duplo clique directamente no Finder
#   Opção B — Terminal:
#     chmod +x run-macos.command
#     ./run-macos.command
#
# Se o macOS bloquear ("não pode ser aberto"), vá a:
#   Preferências do Sistema → Segurança e Privacidade → "Abrir mesmo assim"
#
# Requisito: Java 11 ou superior
#   Instalar via Homebrew: brew install openjdk
#   Ou descarregar em:     https://adoptium.net
# =============================================================================

# Mudar para a pasta do script (necessário para duplo clique no Finder)
cd "$(dirname "$0")"
JAR="target/ClinicaMediCare.jar"

# Verificar Java
if ! command -v java &> /dev/null; then
    osascript -e 'display dialog "Java não encontrado.\n\nInstale via Homebrew:\n  brew install openjdk\n\nOu em: https://adoptium.net" buttons {"OK"} default button "OK" with icon stop'
    exit 1
fi

# Verificar JAR
if [ ! -f "$JAR" ]; then
    osascript -e 'display dialog "Ficheiro JAR não encontrado.\nCompile primeiro com:\n  mvn clean package" buttons {"OK"} default button "OK" with icon stop'
    exit 1
fi

echo "A iniciar Clínica MediCare..."
java -Dfile.encoding=UTF-8 -jar "$JAR"
