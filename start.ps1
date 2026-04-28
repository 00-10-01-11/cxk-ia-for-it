# ============================================================
# Script de démarrage – AssuRDirect Habitation Service
# Windows PowerShell (recommandé sur Win 10/11)
# Usage : .\start.ps1 [-Docker] [-Latence <ms>]
# ============================================================

param(
    [switch]$Docker,
    [int]$Latence = 300
)

$ESC = [char]27
function Write-Color($text, $color) {
    $codes = @{ Red = "31"; Green = "32"; Yellow = "33"; Blue = "34"; Cyan = "36" }
    Write-Host "${ESC}[$($codes[$color])m${text}${ESC}[0m"
}

Write-Host ""
Write-Color "╔══════════════════════════════════════════════════════╗" "Blue"
Write-Color "║   AssuRDirect - Habitation Service (Serious Game)    ║" "Blue"
Write-Color "╚══════════════════════════════════════════════════════╝" "Blue"
Write-Host ""

# ---- Mode Docker ------------------------------------------------
if ($Docker) {
    Write-Color "► Mode Docker Compose" "Yellow"
    Write-Host ""

    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        Write-Color "ERREUR : Docker n'est pas installé." "Red"
        Write-Host "  Installez Docker Desktop : https://www.docker.com/products/docker-desktop"
        exit 1
    }

    try { docker info | Out-Null } catch {
        Write-Color "ERREUR : Docker n'est pas démarré. Lancez Docker Desktop." "Red"
        exit 1
    }

    Write-Host "  Latence AS400 simulée : ${Latence}ms"
    Write-Host ""

    $env:AS400_LATENCY_MS = $Latence
    docker compose up --build
    exit $LASTEXITCODE
}

# ---- Mode Java + Maven Wrapper ----------------------------------
Write-Color "► Mode Java (Maven Wrapper)" "Yellow"
Write-Host ""

# Vérification Java
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Color "ERREUR : Java n'est pas installé." "Red"
    Write-Host ""
    Write-Host "  Installez JDK 17 depuis : https://adoptium.net"
    Write-Host "  Cochez 'Add to PATH' lors de l'installation,"
    Write-Host "  puis relancez PowerShell."
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

# Vérification version Java
$javaVersion = (java -version 2>&1 | Select-String '"(\d+)').Matches.Groups[1].Value
if ([int]$javaVersion -lt 17) {
    Write-Color "ERREUR : Java 17+ requis (version détectée : $javaVersion)." "Red"
    Write-Host "  Installez JDK 17 depuis : https://adoptium.net"
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

Write-Color "  Java détecté : OK (version $javaVersion+)" "Green"
Write-Host "  Latence AS400 simulée : ${Latence}ms"
Write-Host ""
Write-Color "► Compilation et démarrage..." "Blue"
Write-Host ""

.\mvnw.cmd spring-boot:run `
    "-Dspring-boot.run.jvmArguments=-Das400.simulated-latency-ms=$Latence" `
    --no-transfer-progress

Write-Host ""
Write-Color "✅  Service disponible sur http://localhost:8080" "Green"
Write-Host "   Console H2   : http://localhost:8080/h2-console"
Write-Host "   Health check : http://localhost:8080/actuator/health"
Write-Host "   API Contrats : http://localhost:8080/api/contrats"
