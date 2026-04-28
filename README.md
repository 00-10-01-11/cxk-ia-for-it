# AssuRDirect – Habitation Service

Micro-service Spring Boot de souscription d'assurance habitation.  
Conçu comme support pour le **Serious Game IA** – 3 ateliers d'acculturation à l'IA générative.

---

## Stack technique

| Composant       | Version       |
|-----------------|---------------|
| Java            | 17            |
| Spring Boot     | 3.4.5         |
| Base de données | H2 (in-memory, simule AS400/DB2) |
| Build           | Maven         |

---

## Démarrage rapide

Deux méthodes selon l'équipement du poste :

### Option A — Docker (aucun Java requis)

> Prérequis : [Docker Desktop](https://www.docker.com/products/docker-desktop) installé et démarré.

**Linux / macOS :**
```bash
cd habitation-service
./start.sh --docker
```

**Windows (PowerShell) :**
```powershell
cd habitation-service
.\start.ps1 -Docker
```

**Windows (Invite de commandes) :**
```bat
cd habitation-service
start.bat --docker
```

**Directement avec Docker Compose :**
```bash
docker compose up --build
```

---

### Option B — Java + Maven Wrapper (sans Maven installé)

> Prérequis : [JDK 17](https://adoptium.net) installé.  
> Le script télécharge Maven automatiquement si absent.

**Linux / macOS :**
```bash
cd habitation-service
chmod +x mvnw start.sh
./start.sh
```

**Windows (PowerShell) :**
```powershell
cd habitation-service
.\start.ps1
```

**Windows (Invite de commandes) :**
```bat
cd habitation-service
start.bat
```

**Directement avec le wrapper :**
```bash
# Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

---

### Simuler la saturation AS400 (Atelier 3 – DevOps)

Passer la latence à 2500ms pour déclencher les alertes de l'intercepteur :

```bash
# Linux
./start.sh --latence 2500

# Windows PowerShell
.\start.ps1 -Latence 2500

# Docker
AS400_LATENCY_MS=2500 docker compose up
```

---

L'application démarre sur **http://localhost:8080**

---

## Endpoints API

| Méthode | URL                                        | Description                             |
|---------|--------------------------------------------|-----------------------------------------|
| POST    | `/api/contrats`                            | Créer un contrat (tunnel souscription)  |
| GET     | `/api/contrats`                            | Lister tous les contrats                |
| GET     | `/api/contrats/{id}`                       | Récupérer un contrat                    |
| GET     | `/api/contrats/client/{clientId}`          | Contrats d'un client                    |
| PATCH   | `/api/contrats/{id}/statut?statut=VALIDE`  | Mettre à jour le statut                 |
| GET     | `/api/contrats/diagnostic/doublons`        | Rapport doublons **(Atelier 2 – BA)**   |
| POST    | `/api/contrats/test/charge?nbRequetes=50`  | Simuler la charge **(Atelier 3 – QA)**  |

Outils de debug :
- **Console H2** : http://localhost:8080/h2-console (JDBC URL : `jdbc:h2:mem:habitation_db`)
- **Actuator Health** : http://localhost:8080/actuator/health

---

## Exemple de requête de création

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

---

## Bug intentionnel – Race Condition

**Fichier** : `ContratService.java`, ligne 55  
**Code bugué** :
```java
String contractId = "HAB-" + System.currentTimeMillis();
```

**Problème** : Sous forte charge (50+ requêtes simultanées), plusieurs threads obtiennent  
la même valeur en millisecondes → même `contractId` → doublon en base AS400.

**Déclencher le bug** :
```bash
curl -X POST "http://localhost:8080/api/contrats/test/charge?nbRequetes=100"
```

**Correction** (Atelier 3 – Développeur) :
```java
String contractId = "HAB-" + UUID.randomUUID().toString();
```

---

## Paramétrage de la latence AS400

Dans `application.properties` :
```properties
# Latence simulée AS400 en ms (défaut: 300ms)
# Passer à 2500 pour déclencher les alertes slow query (Atelier 3)
as400.simulated-latency-ms=300
```

---

## Structure du projet

```
habitation-service/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/assurdirect/habitation/
    │   │   ├── HabitationApplication.java
    │   │   ├── controller/ContratController.java      ← Endpoints REST
    │   │   ├── service/ContratService.java            ← ⚠️ BUG ICI
    │   │   ├── model/
    │   │   │   ├── Contrat.java                       ← Entité JPA (table AS400)
    │   │   │   ├── ContratRequest.java                ← DTO requête
    │   │   │   └── ContratResponse.java               ← DTO réponse
    │   │   ├── repository/
    │   │   │   ├── ContratRepository.java             ← Spring Data JPA
    │   │   │   └── AS400Repository.java               ← Adaptateur AS400 (latence simulée)
    │   │   ├── config/
    │   │   │   └── AS400SlowQueryInterceptor.java     ← Solution Atelier 3 Développeur
    │   │   └── exception/
    │   │       └── GlobalExceptionHandler.java        ← Gestion erreurs HTTP
    │   └── resources/
    │       ├── application.properties
    │       └── data.sql                               ← Données initiales avec doublons
    └── test/
        └── java/com/assurdirect/habitation/
            └── ContratServiceRaceConditionTest.java   ← Test Atelier 3 – QA
```
