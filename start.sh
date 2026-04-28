#!/bin/bash
# ============================================================
# Script de démarrage – AssuRDirect Habitation Service
# Linux / macOS
# Usage : ./start.sh [--docker] [--latence <ms>]
# ============================================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

LATENCE=300
MODE="java"

# Parsing des arguments
while [[ $# -gt 0 ]]; do
  case $1 in
    --docker)   MODE="docker" ; shift ;;
    --latence)  LATENCE="$2"  ; shift 2 ;;
    --help|-h)
      echo "Usage : ./start.sh [--docker] [--latence <ms>]"
      echo ""
      echo "  --docker         Démarre via Docker Compose (recommandé si pas de Java)"
      echo "  --latence <ms>   Latence simulée AS400 en ms (défaut: 300)"
      echo "                   Mettre 2500 pour déclencher les alertes slow-query (Atelier 3)"
      exit 0
      ;;
    *) echo "Option inconnue : $1" ; exit 1 ;;
  esac
done

echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   AssuRDirect – Habitation Service (Serious Game)    ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════╝${NC}"
echo ""

if [ "$MODE" = "docker" ]; then
  # ---- Mode Docker ------------------------------------------------
  echo -e "${YELLOW}► Mode Docker${NC}"

  if ! command -v docker &> /dev/null; then
    echo -e "${RED}ERREUR : Docker n'est pas installé.${NC}"
    echo "  Installez Docker Desktop : https://www.docker.com/products/docker-desktop"
    exit 1
  fi

  if ! docker info &> /dev/null; then
    echo -e "${RED}ERREUR : Docker n'est pas démarré. Lancez Docker Desktop.${NC}"
    exit 1
  fi

  echo "  Latence AS400 simulée : ${LATENCE}ms"
  echo ""

  AS400_LATENCY_MS=$LATENCE docker compose up --build

else
  # ---- Mode Java + Maven Wrapper ----------------------------------
  echo -e "${YELLOW}► Mode Java (Maven Wrapper)${NC}"

  # Vérification Java
  if ! command -v java &> /dev/null; then
    echo -e "${RED}ERREUR : Java n'est pas installé.${NC}"
    echo ""
    echo "  Installez JDK 17 :"
    echo "    Ubuntu/Debian : sudo apt install openjdk-17-jdk"
    echo "    Fedora/RHEL   : sudo dnf install java-17-openjdk-devel"
    echo "    Adoptium      : https://adoptium.net"
    exit 1
  fi

  JAVA_VER=$(java -version 2>&1 | head -1 | sed 's/.*version "\([0-9]*\).*/\1/')
  if [ "$JAVA_VER" -lt 17 ] 2>/dev/null; then
    echo -e "${RED}ERREUR : Java 17+ requis (version détectée : $JAVA_VER).${NC}"
    echo "  Installez JDK 17 : sudo apt install openjdk-17-jdk"
    exit 1
  fi

  echo -e "  Java détecté : ${GREEN}$(java -version 2>&1 | head -1)${NC}"
  echo "  Latence AS400 simulée : ${LATENCE}ms"
  echo ""

  # Rendre mvnw exécutable si nécessaire
  chmod +x mvnw

  echo -e "${BLUE}► Compilation et démarrage...${NC}"
  echo ""
  ./mvnw spring-boot:run \
    -Dspring-boot.run.jvmArguments="-Das400.simulated-latency-ms=${LATENCE}" \
    --no-transfer-progress
fi

echo ""
echo -e "${GREEN}✅  Service disponible sur http://localhost:8080${NC}"
echo -e "   Console H2   : ${BLUE}http://localhost:8080/h2-console${NC}"
echo -e "   Health check : ${BLUE}http://localhost:8080/actuator/health${NC}"
echo -e "   API Contrats : ${BLUE}http://localhost:8080/api/contrats${NC}"
