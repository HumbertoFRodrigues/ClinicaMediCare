#!/bin/bash
# ─────────────────────────────────────────────────────────────────────────────
#  Clínica MediCare — Lançador para macOS
#  Duplo-clique neste ficheiro para abrir a aplicação
#  (se pedido, aprovar em: Preferências → Segurança → "Abrir mesmo assim")
# ─────────────────────────────────────────────────────────────────────────────

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAR="$SCRIPT_DIR/ClinicaMediCare.jar"

# Verificar se o JAR existe
if [ ! -f "$JAR" ]; then
    osascript -e 'display dialog "Ficheiro ClinicaMediCare.jar não encontrado!\n\nCertifique-se de que este ficheiro está na mesma pasta que o JAR." buttons {"OK"} default button "OK" with icon stop with title "Clínica MediCare — Erro"'
    exit 1
fi

# Verificar Java (Temurin, Oracle, OpenJDK, Homebrew, SDKMAN)
JAVA_CMD=""
for candidate in \
    "/usr/bin/java" \
    "/usr/local/bin/java" \
    "$JAVA_HOME/bin/java" \
    "$(/usr/libexec/java_home 2>/dev/null)/bin/java" \
    "$(brew --prefix 2>/dev/null)/opt/openjdk/bin/java"
do
    if [ -x "$candidate" ]; then
        JAVA_CMD="$candidate"
        break
    fi
done

# Fallback: procurar em PATH
if [ -z "$JAVA_CMD" ] && command -v java &>/dev/null; then
    JAVA_CMD="java"
fi

if [ -n "$JAVA_CMD" ]; then
    # Java encontrado — abrir aplicação
    "$JAVA_CMD" -jar "$JAR"
    exit $?
fi

# Java não encontrado — mostrar diálogo com opções
RESPOSTA=$(osascript <<EOF
button returned of (display dialog "Java não está instalado neste Mac.\n\nA aplicação Clínica MediCare necessita de Java 11 ou superior para funcionar.\n\nDeseja abrir a página de download do Java?" buttons {"Cancelar", "Abrir Download"} default button "Abrir Download" with icon caution with title "Clínica MediCare — Java Necessário")
EOF
)

if [ "$RESPOSTA" = "Abrir Download" ]; then
    # Tentar Homebrew primeiro (mais fácil para developers)
    if command -v brew &>/dev/null; then
        osascript -e 'display dialog "Homebrew detectado!\n\nExecute no Terminal:\n\n  brew install --cask temurin\n\nDepois abra novamente este ficheiro." buttons {"OK"} with title "Instalar Java via Homebrew"'
    else
        open "https://adoptium.net/temurin/releases/?os=mac"
    fi
fi

exit 1
