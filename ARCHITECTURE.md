# Architecture — Mes Locations (projet-soa)

Document de référence : vue d'ensemble, composants, réseau, données, images,
chaîne CI/CD et procédure de retour arrière. La fiche d'une page
([`docs/fiche-devops.md`](docs/fiche-devops.md)) en est le résumé pour la
soutenance.

## 1. Vue d'ensemble

```
                              navigateur
                                  │
                                  │  http://localhost:4200  (une seule origine)
                                  ▼
        ┌──────────────────────────────────────────────────────┐
        │  frontend — nginx unprivileged (UID 101)             │
        │  écoute 8080 dans le conteneur, publié sur 4200      │
        │                                                      │
        │  /                    → bundle Angular (SPA)         │
        │  /healthz             → 200 ok                       │
        │  /users/*             → proxy users-microservice:8081│
        │  /locationvoiture/*   → proxy locationvoiture:8082   │
        └───────────────┬──────────────────────┬───────────────┘
                        │                      │
          réseau Docker │ projet-soa-backend   │
                        ▼                      ▼
        ┌───────────────────────┐  ┌───────────────────────────┐
        │ users-microservice    │  │ locationvoiture           │
        │ Spring Boot, UID 100  │  │ Spring Boot, UID 100      │
        │ 8081, contexte /users │  │ 8082, contexte            │
        │ /users/health         │  │ /locationvoiture          │
        │ JWT (login)           │  │ /locationvoiture/health   │
        └───────────┬───────────┘  └─────────────┬─────────────┘
                    │                            │
                    └──────────────┬─────────────┘
                                   │  mysql:3306 (expose, jamais publié)
                                   ▼
                    ┌─────────────────────────────────┐
                    │ mysql:8.4                       │
                    │ bases users_db + locationvoiture_db
                    │ volume projet-soa-mysql-data    │
                    └─────────────────────────────────┘
```

Principe : le navigateur ne connaît qu'une origine (4200). nginx route les
chemins d'API vers les conteneurs **par leur nom de service**. Aucune URL
`localhost` n'est figée dans le bundle Angular : le même artefact fonctionne en
développement (proxy Angular) et en conteneur (proxy nginx).

## 2. Composants

| Composant | Technologie | Port (conteneur → hôte) | Utilisateur | Sonde | Rôle |
|---|---|---|---|---|---|
| `frontend` | Angular 20 compilé, nginx 1.27 unprivileged | 8080 → **4200** | `nginx` UID 101 | `GET /healthz` | Sert l'application et proxy les API |
| `users-microservice` | Spring Boot, Java 17 | 8081 → **8081** | `app` UID 100 | `GET /users/health` | Authentification JWT, comptes et rôles |
| `locationvoiture` | Spring Boot, Java 17 | 8082 → **8082** | `app` UID 100 | `GET /locationvoiture/health` | API REST voitures et agences |
| `mysql` | MySQL 8.4 | 3306 (interne uniquement) | image officielle | `mysqladmin ping` | Base de données partagée |

## 3. Flux principaux

### 3.1 Connexion (JWT)

```
navigateur ──POST /users/login──► nginx ──► users-microservice:8081
                                              │ vérifie le mot de passe BCrypt
                                              │ signe un JWT (JWT_SECRET)
             ◄── 200 + Authorization: Bearer …┘
navigateur ──GET /users/profile (Bearer) ──► nginx ──► users-microservice
```

Le token est conservé côté navigateur (`localStorage`) et ajouté par
l'intercepteur Angular. Le secret de signature vient de l'environnement
(`JWT_SECRET`), jamais du dépôt.

### 3.2 Catalogue

```
navigateur ──GET /locationvoiture/api/voitures──► nginx ──► locationvoiture:8082
                                                              │ JPA
                                                              ▼
                                                        mysql:3306
```

### 3.3 Contrôle de santé

Chaque conteneur possède un `HEALTHCHECK` qui interroge sa propre route depuis
l'intérieur (`127.0.0.1`). Compose attend `service_healthy` avant de démarrer
le composant suivant : base → API → front. Un déploiement est refusé si l'une
des trois routes ne répond pas 200.

## 4. Réseau et ports

| Élément | Valeur | Pourquoi |
|---|---|---|
| Réseau | `projet-soa-backend` (bridge dédié) | Isolation ; résolution DNS par nom de service |
| Hôte → front | `4200:8080` | Point d'entrée unique pour l'utilisateur |
| Hôte → API | `8081:8081`, `8082:8082` | Débogage et Postman |
| MySQL | `expose: 3306`, pas de `ports:` | La base n'est pas joignable depuis l'hôte |
| Volume | `projet-soa-mysql-data` | Les données survivent aux recréations de conteneurs |

## 5. Données et persistance

- `MYSQL_DATABASE=users_db` crée la base d'authentification au premier
  démarrage.
- `locationvoiture_db.sql` est monté en lecture seule dans
  `/docker-entrypoint-initdb.d/` : il crée `locationvoiture_db`, ses tables et
  les données de démonstration, une seule fois (volume vide).
- Le schéma applicatif est ensuite maintenu par Hibernate
  (`spring.jpa.hibernate.ddl-auto=update`).
- Sauvegarde : `docker compose exec mysql mysqldump …` ; restauration dans un
  volume vide. Le volume n'est jamais supprimé par `docker compose down`
  (seulement par `down -v`).

## 6. Images et conteneurs

Trois images, toutes construites en **multi-étapes** avec un utilisateur non
root et un `HEALTHCHECK`.

| Image | Étapes | Base finale | Taille typique |
|---|---|---|---|
| `projet-soa/users-microservice` | Maven + JRE | `eclipse-temurin:17-jre-alpine` | ~200 Mo |
| `projet-soa/locationvoiture` | Maven + JRE | `eclipse-temurin:17-jre-alpine` | ~200 Mo |
| `projet-soa/frontend` | Node 22 + nginx | `nginxinc/nginx-unprivileged:1.27-alpine` | ~60 Mo |

Décisions :

- dépendances téléchargées avant le code source (`pom.xml` / `package-lock.json`
  copiés en premier) pour réutiliser le cache de couches ;
- `USER app` / `USER 101` : le processus ne tourne pas en root ;
- `exec java …` en `ENTRYPOINT` : Java est PID 1 et reçoit `SIGTERM` ;
- `EXPOSE` documente le port, il ne le publie pas ;
- `.dockerignore` par composant : contexte minimal (`target/`, `node_modules/`,
  `dist/`, `.git/`).

## 7. Compose : base et surcouche

| Fichier | Usage | Particularité |
|---|---|---|
| `docker-compose.yml` | Développement / démonstration locale | Construit les images (`build:`), valeurs par défaut pour les secrets |
| `docker-compose.deploy.yml` | CI et machine cible | Remplace les images par celles de GHCR, rend les secrets obligatoires (`:?`), utilisé avec `--no-build` |

```bash
# développement
docker compose up -d --build

# déploiement d'une version publiée
IMAGE_TAG=v1.0.0 MYSQL_ROOT_PASSWORD=… JWT_SECRET=… \
  docker compose -f docker-compose.yml -f docker-compose.deploy.yml \
  up -d --no-build --wait
```

## 8. Chaîne CI/CD

```
   pull request                    tag vX.Y.Z
        │                              │
        ▼                              ▼
 ┌──────────────┐              ┌──────────────────┐
 │ ci.yml       │              │ release.yml      │
 │              │              │                  │
 │ controle     │              │ verify (check.sh)│
 │ tests 17/21  │              │        │         │
 │   │          │              │        ▼         │
 │   └─ needs ─►│ images ×3    │ publish GHCR ×3  │
 │ (push:false) │              │  vX.Y.Z + sha-…  │
 └──────────────┘              │        │         │
                               │        ▼         │
                               │ deploy --no-build│
                               │ health check     │
                               └──────────────────┘

 rollback.yml (manuel) ──► scripts/rollback.sh vX.Y.Z ──► pull + up --no-build
```

| Workflow | Déclencheur | Jobs |
|---|---|---|
| `ci.yml` | pull request, push sur `main`, manuel | `controle` (check.sh + artefact), `tests` (matrice JDK 17/21 × 2 services), `images` (`needs: [controle, tests]`, 3 builds sans publication) |
| `release.yml` | tag `v*.*.*` | `verify`, `publish` (GHCR, tags version + sha, labels OCI), `deploy-staging` (secrets éphémères, `deploy.sh`, résumé) |
| `rollback.yml` | manuel (`workflow_dispatch`, input `version`) | `rollback` (pull d'une version publiée, `rollback.sh`) |

Le job `images` est **ignoré** (skipped) dès qu'un test échoue : c'est le
comportement demandé par le sujet (« construction seulement si les tests
passent »).

### Exécutions de référence

| Exécution | Résultat | Lien |
|---|---|---|
| CI sur `main` | ✅ succès | https://github.com/lilhydr3-glitch/projet-soa/actions/runs/46370414787 |
| Release `v1.0.0` | ✅ succès (publication + déploiement + santé) | https://github.com/lilhydr3-glitch/projet-soa/actions/runs/46370429235 |
| PR verte (architecture) | ✅ succès | à compléter après le run |
| PR rouge (échec volontaire) | ❌ échec attendu | à compléter après le run |

## 9. Environnements

| Environnement | Où | Base | Secrets | Durée de vie |
|---|---|---|---|---|
| Développement | poste de l'étudiant | conteneur MySQL local | `.env` (ignoré) | persistante |
| CI | runner GitHub `ubuntu-latest` | services mockés / tests unitaires | aucun | le temps du job |
| Staging | runner GitHub | conteneur MySQL | générés par `openssl rand` | éphémère (détruit avec le runner) |
| Cible réelle | serveur ou runner auto-hébergé | conteneur MySQL + volume | fournis par l'environnement | persistante |

Limite assumée : le job `deploy-staging` valide la chaîne sur un runner
éphémère. Pour un staging persistant, exécuter les mêmes scripts
(`deploy.sh` / `rollback.sh`) sur un hôte dédié.

## 10. Sécurité

- Aucun secret versionné : `.env` et `.deployed-version` sont ignorés,
  `.env.example` ne contient que des placeholders, `check.sh` recherche clés
  privées et jetons.
- Secrets obligatoires en déploiement (`:?` dans la surcouche Compose) : le
  démarrage échoue si `MYSQL_ROOT_PASSWORD` ou `JWT_SECRET` manque.
- Conteneurs non root (UID 100/101).
- MySQL non publié sur l'hôte.
- Le mot de passe de démonstration `admin/123` est documenté et n'est pas un
  secret de production.
- Le token JWT n'est jamais renvoyé dans le corps de la réponse de login
  (en-tête `Authorization` uniquement).

## 11. Santé, supervision et diagnostic

| Vérification | Commande |
|---|---|
| État des services | `docker compose ps` |
| Santé applicative | `bash scripts/wait-for-health.sh` |
| Journaux | `docker compose logs -f users-microservice` |
| Utilisateur effectif | `docker compose exec locationvoiture id` |
| Sonde déclarée | `docker image inspect projet-soa/frontend:dev --format '{{json .Config.Healthcheck}}'` |
| Ports publiés | `docker port projet-soa-mysql` (vide attendu) |

## 12. Retour arrière

```
version en service : v1.0.1
        │  défaut détecté
        ▼
bash scripts/rollback.sh v1.0.0
        │  (ou Actions → Rollback → v1.0.0)
        ├─ IMAGE_TAG=v1.0.0
        ├─ docker compose pull      (image déjà publiée, jamais reconstruite)
        ├─ up -d --no-build --wait  (santé obligatoire)
        ├─ wait-for-health.sh       (3 routes, 200 attendu)
        └─ .deployed-version = v1.0.0
```

Sans argument, le script reprend le tag Git précédent
(`git describe --tags --abbrev=0 <version>^`). Le workflow `rollback.yml` n'a
que `packages: read` : il peut restaurer une image, pas en publier.

## 13. Arborescence

```
projet-soa/
├── ARCHITECTURE.md              ce document
├── README.md                    démarrage, chaîne, scénario de démonstration
├── docker-compose.yml           pile de développement
├── docker-compose.deploy.yml    surcouche images GHCR + secrets obligatoires
├── .env.example                 variables attendues (placeholders)
├── .gitignore / .gitattributes  secrets, LF/CRLF
├── docs/fiche-devops.md         fiche d'une page pour la soutenance
├── scripts/
│   ├── check.sh                 contrôle : 0 succès, 1 échec
│   ├── deploy.sh                pull + up --no-build + santé
│   ├── rollback.sh              remise en service d'une version publiée
│   └── wait-for-health.sh       attente des 3 routes
├── .github/workflows/           ci.yml, release.yml, rollback.yml
├── users-microservice/          API auth + Dockerfile + .dockerignore + tests
├── locationvoiture/             API métier + Dockerfile + .dockerignore + tests
└── MesLocations/                Angular + nginx.conf + Dockerfile + .dockerignore
```

## 14. Limites connues et pistes

- Staging éphémère sur runner GitHub (voir §9).
- Rollback local démontré avec `PULL=0` en l'absence de registre accessible ;
  en conditions réelles, `docker compose pull` récupère l'image GHCR.
- Pas de tests unitaires Angular (les 13 tests couvrent les deux backends).
- Pas de TLS, de limite de ressources ni de politique de sauvegarde
  automatisée : hors périmètre du module.
