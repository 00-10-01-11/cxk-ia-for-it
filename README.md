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

| Méthode | URL                                        | Description                          |
|---------|--------------------------------------------|--------------------------------------|
| POST    | `/api/contrats`                            | Créer un contrat                     |
| GET     | `/api/contrats`                            | Lister tous les contrats             |
| GET     | `/api/contrats/{id}`                       | Récupérer un contrat                 |
| GET     | `/api/contrats/client/{clientId}`          | Contrats d'un client                 |
| PATCH   | `/api/contrats/{id}/statut?statut=VALIDE`  | Mettre à jour le statut              |
| GET     | `/api/contrats/diagnostic`                 | Rapport d'analyse des contrats       |
| POST    | `/api/contrats/test/charge?nbRequetes=50`  | Simuler une charge concurrent        |

Outils de debug :
- **Console H2** : http://localhost:8080/h2-console (JDBC URL : `jdbc:h2:mem:habitation_db`)
- **Actuator Health** : http://localhost:8080/actuator/health

---

## Structure du projet

```
habitation-service/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/assurdirect/habitation/
    │   │   ├── HabitationApplication.java
    │   │   ├── controller/ContratController.java
    │   │   ├── service/ContratService.java
    │   │   ├── model/
    │   │   │   ├── Contrat.java
    │   │   │   ├── ContratRequest.java
    │   │   │   └── ContratResponse.java
    │   │   ├── repository/
    │   │   │   ├── ContratRepository.java
    │   │   │   └── AS400Repository.java
    │   │   ├── config/
    │   │   │   └── AS400SlowQueryInterceptor.java
    │   │   └── exception/
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       ├── application.properties
    │       └── data.sql
    └── test/
        └── java/com/assurdirect/habitation/
```
