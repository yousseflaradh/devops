# Projet DevOps : chaîne CI/CD complète

**Module :** DevOps (DEVOPS__4SSA7), ESPRIT UP ASI, 2026-2027
**Étudiant :** Youssef Laradh (GitHub `yousseflaradh`)
**Dépôt :** https://github.com/yousseflaradh/devops
**Projet de base :** https://github.com/Alaa-Rami/DevOps-AppGestionDesProjets (Spring Boot 4 + Angular 22 + MySQL)

Ce document montre, atelier par atelier, ce qui a été mis en place et comment le vérifier.
Les captures d'écran sont dans [`docs/screenshots/`](docs/screenshots/).

---

## 0. Architecture

```
            GitHub (yousseflaradh/devops)
                      │  pollSCM H/5
                      ▼
 ┌──────────────── Jenkins (WSL Ubuntu 22.04, :8080) ────────────────┐
 │ GIT → Build → Tests → SonarQube → Quality Gate → Package          │
 │     → Docker Build → Docker Push → Deploy (Compose) → Smoke test  │
 └──────┬───────────────────────┬──────────────────────┬────────────┘
        │ analyse + webhook     │ push images          │ docker compose up
        ▼                       ▼                      ▼
  SonarQube :9000       Registry localhost:5000   MySQL :3307 ─► Backend :8089 ─► Frontend :4200
                                                       (volume)     (Spring Boot)    (Nginx + Angular)
                                                                        │ /actuator/prometheus
                                                                        ▼
                                                        Prometheus :9090 ─► Grafana :3000
```

| Service | URL (depuis Windows) |
|---|---|
| Jenkins | http://localhost:8080 |
| SonarQube | http://localhost:9000 |
| Application (Angular) | http://localhost:4200 |
| API Spring Boot | http://localhost:8089/projet/all |
| Adminer (MySQL) | http://localhost:8082 (serveur `mysql-db`, user `devops`, base `devops_db`) |
| Registry Docker | http://localhost:5000/v2/_catalog |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (dashboard *DevOps → DevOps - Gestion des Projets*) |

> Jenkins utilise déjà le port 8080, donc le backend est publié sur **8089**. Le frontend n'appelle plus
> `http://localhost:8080` : il utilise des URL relatives, et **Nginx** les relaie vers le conteneur `backend`.

---

## 1. Atelier 1 : environnement (WSL Ubuntu 22.04)

Fait le 8 décembre (preuve déjà remise sur Blackboard) : WSL 2 + Ubuntu 22.04.
Outils vérifiés dans Ubuntu 22.04 :

| Outil | Version |
|---|---|
| OpenJDK | 21.0.13 |
| Maven | 3.6.3 |
| Git | 2.34.1 |
| Docker Engine + Compose | 29.10.1 / v5.8.1 (script [`install_devops_tools.sh`](scripts/install_devops_tools.sh)) |
| Jenkins LTS | 2.580.3 (service systemd, démarrage automatique) |

## 2. Atelier 2 : découverte de Jenkins

Job **`MonPremierJob`** (Freestyle, script shell qui affiche les variables d'environnement Jenkins),
config : [`jenkins/MonPremierJob.xml`](jenkins/MonPremierJob.xml).
Les trois déclencheurs ont été testés, comme on le voit à la première ligne de la Console Output :

| Build | Déclencheur | Console Output |
|---|---|---|
| #1 | Manuel | `Started by user …` |
| #2, #3… | Périodique `* * * * *` | `Started by timer` |
| dernier | À distance, `…/job/MonPremierJob/build?token=youssef` | `Started by remote host 127.0.0.1` |

## 3. Atelier 3 : installation et configuration de Jenkins

- Jenkins installé depuis les dépôts officiels, déverrouillé, plugins suggérés installés, compte `admin`.
- Plugins ajoutés : SonarQube Scanner, Docker Pipeline, Blue Ocean, Pipeline Stage View, JaCoCo, Coverage, Prometheus metrics.
- **Administrer Jenkins → Tools** :
  - JDK `JAVA_HOME` = `/usr/lib/jvm/java-21-openjdk-amd64` (sans installation automatique)
  - Maven `M2_HOME` = `/usr/share/maven` (sans installation automatique)
  - Git : installation par défaut
  - SonarQube Scanner `SonarScanner`

## 4. Projet : commandes Maven, Git

```bash
cd backend
mvn clean        # nettoie target/
mvn compile      # compile
mvn test         # 27 tests JUnit 5 / Mockito + couverture JaCoCo
mvn package      # produit target/backend-1.0.0.jar
mvn install      # installe l'artefact dans ~/.m2
```

Modifications apportées au code (toutes commitées sur GitHub) :

1. **Suppression du dossier `backend/backend`** : copie identique du backend (vérifiée avec `diff -r`), ajoutée par erreur.
2. **Tests** : profil de test sur **H2 en mémoire** (`src/test/resources/application.properties`), donc `mvn test`
   n'a plus besoin de MySQL. 27 tests : services (Mockito), contrôleurs, test d'intégration Spring Boot.
3. **JaCoCo** : rapport de couverture `target/site/jacoco/jacoco.xml`, lu par SonarQube et par Jenkins.
4. **Configuration par variables d'environnement** (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`) pour Docker.
5. **Actuator + Micrometer Prometheus** (`/actuator/health`, `/actuator/prometheus`) pour le monitoring.
6. **Corrections signalées par SonarQube** (voir §5) : DTO pour les `@RequestBody`, CORS restreint,
   `orElseThrow` au lieu de `orElse(null)` dans les méthodes `assign…`, `@Builder.Default` sur les listes.

## 5. Atelier 5 : SonarQube dans Jenkins

1. SonarQube lancé avec le script du cours :
   `docker run -d --name sonarqube -p 9000:9000 -p 9092:9092 sonarqube`
   (relance avec `docker start sonarqube`, jamais un nouveau `docker run`).
2. Mot de passe `admin` changé, projet **`devops-gestion-projets`** créé, token d'analyse généré.
3. Dans Jenkins : serveur **SonarQube** `http://localhost:9000` avec l'option *Enable injection of SonarQube
   server configuration as build environment variables* cochée, token stocké en credential `sonar-token`
   (jamais dans le `pom.xml`).
4. Webhook SonarQube → `http://host.docker.internal:8080/sonarqube-webhook/` pour le stage *Quality Gate*.
5. Job **`Pipeline-SonarQube`** (Pipeline Script, [`jenkins/Pipeline-SonarQube.Jenkinsfile`](jenkins/Pipeline-SonarQube.Jenkinsfile)) :
   `GIT → Build → Tests → SonarQube → Quality Gate → Package`.

### Partie 5 : interprétation des résultats

SONAR_RESULTS_PLACEHOLDER

## 6. Atelier 4 : Docker et livraison continue

- [`backend/Dockerfile`](backend/Dockerfile) : build Maven multi-stage, puis image d'exécution **JRE Alpine** avec un utilisateur non-root.
- [`frontend/Dockerfile`](frontend/Dockerfile) : build Angular (node:24-alpine), puis **nginx:alpine** avec [`nginx.conf`](frontend/nginx.conf) (reverse proxy vers l'API).
- [`docker-compose.yml`](docker-compose.yml), avec les contraintes de l'atelier :
  - `backend` **depends_on** `mysql-db` (condition `service_healthy`)
  - `frontend` **depends_on** `backend` (condition `service_healthy`)
  - volume persistant **`mysql-data`** pour la base
  - réseau Docker dédié **`devops-net`**
  - Adminer sur le port 8082 (comme dans le cours)
- Nom des images au format du cours `nomprenom-classe-nomProjet` (en minuscules, comme Docker l'exige) :
  `localhost:5000/yousseflaradh-4ssa7-gestionprojets-backend` et `…-frontend`, avec le tag = numéro de build + `latest`.
- **Push** : vers un registry Docker local (`registry:2` sur le port 5000), sans compte Docker Hub.

## 7. Pipeline CI/CD complet (`Jenkinsfile`)

Job **`devops-CI-CD`** = *Pipeline script from SCM* sur ce dépôt ([`Jenkinsfile`](Jenkinsfile)), déclenché par **pollSCM** toutes les 5 minutes.

| # | Stage | Ce qu'il fait |
|---|---|---|
| 1 | GIT | `checkout scm` |
| 2 | Build | `mvn clean compile` |
| 3 | Tests | `mvn test`, puis rapport JUnit + couverture JaCoCo dans Jenkins |
| 4 | SonarQube | `mvn sonar:sonar` via `withSonarQubeEnv('SonarQube')` |
| 5 | Quality Gate | `waitForQualityGate abortPipeline: true` |
| 6 | Package | `mvn package -DskipTests` + archivage du `.jar` |
| 7 | Docker Build | images backend + frontend |
| 8 | Docker Push | push vers `localhost:5000` |
| 9 | Deploy | `docker compose up -d` |
| 10 | Smoke test | `/actuator/health` = UP, frontend HTTP 200, `/projet/all` via Nginx |

PIPELINE_RESULTS_PLACEHOLDER

## 8. Monitoring continu : Prometheus + Grafana

[`monitoring/docker-compose.yml`](monitoring/docker-compose.yml) (sur le réseau `devops-net`) :
- **Prometheus** collecte `backend:8080/actuator/prometheus` et les métriques Jenkins (`/prometheus/`).
- **Grafana** reçoit sa datasource et son dashboard par provisioning : *DevOps - Gestion des Projets (Spring Boot)*
  (backend UP, uptime, heap JVM, threads, requêtes HTTP/s, latence, CPU, connexions Hikari, file Jenkins).

```bash
cd monitoring && docker compose up -d
```

## 9. Relancer tout après un redémarrage du PC

```bash
# dans Ubuntu 22.04 (WSL)
sudo systemctl start docker jenkins
docker start registry sonarqube
cd /mnt/c/YL/4eme/Devops/devops && docker compose up -d
cd monitoring && docker compose up -d
```

## 10. Améliorations réalisées (bonus de l'énoncé)

- Monitoring Grafana (Prometheus + dashboard provisionné)
- Registry Docker privé local
- Smoke tests automatiques après le déploiement
- Healthchecks Docker et démarrage ordonné (`depends_on` + `condition: service_healthy`)
