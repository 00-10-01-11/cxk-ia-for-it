# Guide d'utilisation – AssuRDirect Habitation Service

Ce document explique comment démarrer et utiliser le micro-service localement  
dans le cadre du **Serious Game IA – 3 ateliers d'acculturation**.

---

## Table des matières

1. [Prérequis](#1-prérequis)
2. [Démarrer le service](#2-démarrer-le-service)
3. [Vérifier que le service fonctionne](#3-vérifier-que-le-service-fonctionne)
4. [Utiliser l'API — exemples par persona](#4-utiliser-lapi--exemples-par-persona)
5. [Console H2 — voir la base de données](#5-console-h2--voir-la-base-de-données)
6. [Scénarios par atelier](#6-scénarios-par-atelier)
7. [Arrêter le service](#7-arrêter-le-service)
8. [Dépannage](#8-dépannage)

---

## 1. Prérequis

Choisissez **une** des deux options selon ce qui est installé sur votre poste :

| Option | Ce qu'il faut | Commande de vérification |
|--------|---------------|--------------------------|
| **A — Docker** | Docker Desktop démarré | `docker --version` |
| **B — Java** | JDK 17 minimum | `java -version` |

> **Pas sûr ?** Ouvrez un terminal et tapez `java -version`.  
> Si vous obtenez `java version "17..."` ou supérieur → Option B.  
> Sinon → Option A (Docker).

---

## 2. Démarrer le service

Ouvrez un terminal dans le dossier `habitation-service/`.

### Option A — Docker (aucun Java requis)

```bash
# Linux / macOS
./start.sh --docker

# Windows — PowerShell
.\start.ps1 -Docker

# Windows — Invite de commandes
start.bat --docker
```

> Le premier lancement télécharge l'image Java et compile le projet (~2 minutes).  
> Les lancements suivants démarrent en quelques secondes.

---

### Option B — Java 17 + Maven Wrapper

```bash
# Linux / macOS
./start.sh

# Windows — PowerShell
.\start.ps1

# Windows — Invite de commandes
start.bat
```

> Maven est téléchargé automatiquement au premier lancement si absent.

---

### Paramètre optionnel : latence AS400

Par défaut la latence simulée est de **300 ms**.  
Pour l'**Atelier 3 (DevOps)**, augmentez-la à 2500 ms pour déclencher les alertes :

```bash
# Linux
./start.sh --latence 2500

# Windows PowerShell
.\start.ps1 -Latence 2500

# Docker directement
AS400_LATENCY_MS=2500 docker compose up
```

---

## 3. Vérifier que le service fonctionne

Une fois démarré, ouvrez votre navigateur ou un terminal et vérifiez :

**Navigateur :**
```
http://localhost:8080/actuator/health
```

Réponse attendue :
```json
{ "status": "UP" }
```

**Terminal (curl) :**
```bash
curl http://localhost:8080/actuator/health
```

---

## 4. Utiliser l'API — exemples par persona

### Créer un contrat (tunnel de souscription)

```bash
curl -X POST http://localhost:8080/api/contrats \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "CLI-007",
    "typeBien": "APPARTEMENT",
    "primeAnnuelle": 380.0,
    "valeurBien": 160000.0,
    "sourceAppel": "PORTAIL"
  }'
```

Réponse :
```json
{
  "contractId": "HAB-1714900512345",
  "clientId": "CLI-007",
  "typeBien": "APPARTEMENT",
  "primeAnnuelle": 380.0,
  "statut": "EN_COURS",
  "dateCreation": "2025-04-28T10:15:30",
  "message": "Contrat créé avec succès."
}
```

Valeurs acceptées :
- `typeBien` : `APPARTEMENT`, `MAISON`, `STUDIO`
- `sourceAppel` : `PORTAIL`, `COURTIER`, `CONSEILLER`
- `primeAnnuelle` : entre 50 et 10 000
- `valeurBien` : minimum 10 000

---

### Récupérer un contrat

```bash
curl http://localhost:8080/api/contrats/HAB-1714900512345
```

---

### Lister tous les contrats

```bash
curl http://localhost:8080/api/contrats
```

---

### Lister les contrats d'un client

```bash
curl http://localhost:8080/api/contrats/client/CLI-004
```

---

### Mettre à jour le statut d'un contrat

```bash
curl -X PATCH \
  "http://localhost:8080/api/contrats/HAB-1714900512345/statut?statut=VALIDE"
```

Valeurs possibles : `EN_COURS`, `VALIDE`, `REFUSE`, `ANNULE`

---

### Rapport de doublons — Atelier 2 (Business Analyst)

```bash
curl http://localhost:8080/api/contrats/diagnostic/doublons
```

Réponse (exemple avec doublons pré-chargés) :
```json
{
  "nbGroupesDoublons": 3,
  "doublons": [
    { "clientId": "CLI-004", "typeBien": "APPARTEMENT", "prime": 410.0, "occurrences": 2 },
    { "clientId": "CLI-005", "typeBien": "MAISON",      "prime": 615.0, "occurrences": 2 },
    { "clientId": "CLI-006", "typeBien": "STUDIO",      "prime": 95.0,  "occurrences": 2 }
  ]
}
```

---

### Simuler une charge concurrente — Atelier 3 (QA / DevOps)

```bash
curl -X POST \
  "http://localhost:8080/api/contrats/test/charge?nbRequetes=100&clientId=CLI-TEST"
```

Réponse (bug en action) :
```json
{
  "nbRequetes": 100,
  "succes": 97,
  "erreurs": 3,
  "doublonsDetectes": 3,
  "message": "⚠️ Race condition détectée ! 3 doublon(s) produit(s)."
}
```

---

## 5. Console H2 — voir la base de données

La base de données H2 (qui simule l'AS400) est accessible via une interface web :

**URL :** `http://localhost:8080/h2-console`

Paramètres de connexion :

| Champ | Valeur |
|-------|--------|
| JDBC URL | `jdbc:h2:mem:habitation_db` |
| User Name | `sa` |
| Password | *(laisser vide)* |

**Requête utile — voir tous les doublons :**
```sql
SELECT CLIENT_ID, TYPE_BIEN, PRIME_ANNUELLE, COUNT(*) AS nb
FROM CONTRAT_HAB
GROUP BY CLIENT_ID, TYPE_BIEN, PRIME_ANNUELLE
HAVING COUNT(*) > 1
ORDER BY nb DESC;
```

**Requête utile — voir tous les contrats :**
```sql
SELECT * FROM CONTRAT_HAB ORDER BY DATE_CREATION DESC;
```

> **Important :** la base est **en mémoire**. Elle se réinitialise à chaque redémarrage du service.

---

## 6. Scénarios par atelier

### Atelier 1 — ASSISTER

Le service tourne. Demandez à l'IA de générer les documents de support  
en lui fournissant le contexte du README comme base de connaissances.

**Exemple de prompt (Développeur) :**
> *"Voici le README de notre micro-service Java. Génère-moi un ticket Jira Epic structuré en Markdown pour signaler le bug de race condition documenté ligne 55 de ContratService.java."*

---

### Atelier 2 — ANALYSER

**Étape 1 — Constater les doublons en base :**
```bash
curl http://localhost:8080/api/contrats/diagnostic/doublons
```

**Étape 2 — Lire les logs du service** (dans le terminal où il tourne)  
Cherchez les lignes contenant `DOUBLON DÉTECTÉ` ou `SLOW QUERY ALERT`.

**Étape 3 — Coller le code bugué dans l'IA :**  
Ouvrez [`ContratService.java`](src/main/java/com/assurdirect/habitation/service/ContratService.java)  
et soumettez les lignes 40 à 70 à l'IA avec ce prompt :

> *"Analyse ce code Java. Identifie le risque de race condition étape par étape,  
> puis liste les biais possibles de ton analyse."*

---

### Atelier 3 — AUGMENTER

**Déclencher le bug de race condition :**
```bash
# 100 souscriptions simultanées
curl -X POST "http://localhost:8080/api/contrats/test/charge?nbRequetes=100"
```

**Déclencher les alertes slow-query :**
```bash
# Redémarrer avec latence 2500ms (Linux)
./start.sh --latence 2500

# Puis appeler n'importe quel endpoint et observer les logs :
# [INTERCEPTEUR] 🔴 SLOW REQUEST | POST /api/contrats | durée=2347ms > seuil=2000ms
```

**Demander à l'IA le correctif :**
> *"Voici notre ContratService.java. La ligne `String contractId = "HAB-" + System.currentTimeMillis()` provoque des doublons sous charge. Génère le code corrigé de façon sécurisée."*

---

## 7. Arrêter le service

**Maven (Linux/Windows) :** `Ctrl + C` dans le terminal

**Docker :**
```bash
# Arrêt propre
docker compose down

# Arrêt + suppression des volumes
docker compose down -v
```

---

## 8. Dépannage

### Le port 8080 est déjà utilisé

```bash
# Linux — trouver le processus sur le port 8080
lsof -i :8080

# Windows
netstat -ano | findstr :8080
```

Modifiez le port dans [`application.properties`](src/main/resources/application.properties) :
```properties
server.port=9090
```

Ou via la ligne de commande :
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

---

### `java: command not found` (Linux)

```bash
sudo apt install openjdk-17-jdk        # Ubuntu / Debian
sudo dnf install java-17-openjdk-devel # Fedora / RHEL
```

Vérifiez ensuite : `java -version`

---

### `java` non reconnu (Windows)

1. Installez JDK 17 depuis [https://adoptium.net](https://adoptium.net)
2. Pendant l'installation, cochez **"Add to PATH"** et **"Set JAVA_HOME"**
3. Fermez et rouvrez votre terminal
4. Vérifiez : `java -version`

---

### Docker : `Cannot connect to the Docker daemon`

Docker Desktop n'est pas démarré. Lancez-le depuis le menu Démarrer (Windows)  
ou depuis Applications (macOS), attendez l'icône de baleine dans la barre système.

---

### Maven Wrapper : `permission denied: ./mvnw`

```bash
chmod +x mvnw
```

---

### La base H2 est vide au démarrage

Vérifiez dans les logs du service la ligne :

```
spring.sql.init.mode=always
```

Si absente, ajoutez-la dans `application.properties`. La base se peuple  
automatiquement depuis [`data.sql`](src/main/resources/data.sql) à chaque démarrage.

---

*Document généré pour le Serious Game IA – DSI AssuRDirect*
