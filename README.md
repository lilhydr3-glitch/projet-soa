# Mes Locations - Location de voitures (Spring Boot + Angular)

Projet full stack simple : une API REST pour gérer des voitures et des agences de location,
un microservice d'authentification JWT, et une petite application Angular.

## Structure

```
projet-soa/
├── locationvoiture/        API REST    - port 8082 - contexte /locationvoiture
├── users-microservice/     Auth JWT    - port 8081 - contexte /users
├── MesLocations/           App Angular - port 4200 (nginx 8080 dans le conteneur)
├── locationvoiture_db.sql  Script de la base + données de démo
├── postman/                Collection Postman
├── docker-compose.yml      Pile complète : MySQL + 2 services + front
├── docker-compose.deploy.yml  Surcouche : images publiées (GHCR)
├── scripts/                check.sh, deploy.sh, rollback.sh, wait-for-health.sh
└── .github/workflows/      ci.yml, release.yml, rollback.yml
```

Chaque composant est conteneurisé : deux images Spring Boot (utilisateur non root,
`HEALTHCHECK`) et une image nginx non privilégiée pour le front Angular.

### locationvoiture (couches)

```
entities/       Agence, Voiture
repo/           AgenceRepository, VoitureRepository (JpaRepository)
service/        AgenceService, VoitureService + implémentations
restcontrollers/AgenceRESTController, VoitureRESTController
config/         WebConfig (CORS)
```

### MesLocations (Angular)

```
model/                 voiture.model, agence.model, user.model
services/              voiture.service, auth.service, token.interceptor
voitures/              liste des voitures (CRUD admin)
add-voiture/           formulaire d'ajout (admin)
update-voiture/        formulaire de modification (admin)
recherche-par-nom/     recherche en tapant (pipe searchFilter)
recherche-par-categorie/ recherche par catégorie (SUV, Sport, ...)
login/ register/       authentification
forbidden/             page "non autorisé"
search-filter.pipe.ts  filtre par nom
voiture.guard.ts       accès admin
auth.guard.ts          accès connecté
```

### Pages Angular

| Route | Accès | Description |
|-------|-------|-------------|
| `/login` | public | première page |
| `/register` | public | créer un compte USER |
| `/voitures` | connecté | liste des voitures |
| `/add-voiture` | ADMIN | ajouter une voiture |
| `/updateVoiture/:id` | ADMIN | modifier une voiture |
| `/rechercheParNom` | connecté | recherche par nom (pipe) |
| `/rechercheParCategorie` | connecté | recherche par catégorie (SUV, Sport, ...) |
| `/app-forbidden` | public | accès refusé |

## Prérequis

- Java 17+
- Node.js 20+ et Angular CLI (`npm install` dans `MesLocations`)
- MySQL / MariaDB (XAMPP par exemple)
- Postman (optionnel)
- Docker + Docker Compose (pour la pile conteneurisée)

## Chaîne DevOps

Toute la chaîne (contrôle local, images, pile, CI/CD, retour arrière) est décrite
en détail dans [`docs/fiche-devops.md`](docs/fiche-devops.md).

### Démarrer la pile complète en une commande

```bash
docker compose up -d --build
```

- Application : http://localhost:4200
- API voitures : http://localhost:8082/locationvoiture/api/voitures
- Auth : http://localhost:8081/users/login
- Santé : http://localhost:4200/healthz, http://localhost:8081/users/health
  et http://localhost:8082/locationvoiture/health

Le front nginx sert l'application et route `/users` et `/locationvoiture` vers les
services par leur **nom de service** : aucun `localhost` n'est codé en dur dans le bundle.

MySQL n'est **pas** exposé sur l'hôte : les services le joignent par le nom de service
`mysql` sur un réseau interne, et les données sont persistées dans le volume
`projet-soa-mysql-data`. Le démarrage des services attend que la base soit saine
(`depends_on: condition: service_healthy`), et le front attend que les deux APIs soient
saines.

### Contrôle local (script Bash)

```bash
bash scripts/check.sh      # 0 = tout est vert, 1 = échec
```

Le script exécute les tests des deux services, vérifie qu'aucun fichier `.env` ni secret
n'est versionné et valide les deux fichiers Compose. Il fonctionne sous Linux, macOS et
Git Bash (Windows) ; sous WSL, utiliser un JDK Linux ou lancer les tests avec `mvnw.cmd`.

### Pipelines GitHub Actions

| Workflow | Déclencheur | Contenu |
|----------|-------------|---------|
| `ci.yml` | pull request, push sur `main`, manuel | script `check.sh`, tests sur JDK 17 et 21 (matrice), rapports surefire en artefact, puis construction des images des 3 composants (`needs: [controle, tests]`) |
| `release.yml` | tag `vX.Y.Z` | vérification, publication des images sur GHCR avec le tag de version, puis mise en service de ce tag sans reconstruction et contrôle de santé |
| `rollback.yml` | manuel (`workflow_dispatch`) | remise en service d'une version publiée antérieure |

Les secrets de l'environnement de test sont générés à chaque exécution
(`openssl rand`) : aucun mot de passe ni clé JWT n'est stocké dans le dépôt.

### Livrer une version / revenir en arrière

```bash
git tag -a v1.0.0 -m "Version 1.0.0"
git push origin v1.0.0          # déclenche Release (images + mise en service)

bash scripts/rollback.sh v0.9.0 # retour arrière local vers une version publiée
```

En local, pour déployer une version publiée :

```bash
export MYSQL_ROOT_PASSWORD='...' JWT_SECRET='...'
docker login ghcr.io
bash scripts/deploy.sh v1.0.0
```

Les variables attendues en local sont décrites dans `.env.example` (fichier `.env`
ignoré par git). Aucun secret n'est versionné.

## Démarrage

### 1. Base de données

```bash
mysql -u root --default-character-set=utf8mb4 -e "source locationvoiture_db.sql"
```

### 2. Microservice d'authentification (port 8081)

```bash
cd users-microservice
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

La base `users_db` est créée automatiquement avec 3 comptes : `admin`, `hayder`, `yassine`
(mot de passe `123`).

### 3. API locationvoiture (port 8082)

```bash
cd locationvoiture
./mvnw spring-boot:run
```

### 4. Application Angular (port 4200)

```bash
cd MesLocations
npm install
npm start          # ng serve + proxy.conf.json vers 8081 et 8082
```

Ouvrir http://localhost:4200. Le proxy de développement (`proxy.conf.json`) route
`/users` vers 8081 et `/locationvoiture` vers 8082 : les services Angular utilisent
des URLs relatives, identiques en développement et dans le conteneur nginx.

La première page est la **connexion**. Le catalogue et la recherche
ne sont accessibles qu'après authentification (guards Angular).

| Rôle | Droits |
|------|--------|
| USER | voir les voitures, rechercher par nom et par catégorie |
| ADMIN | tout ce qui précède + ajouter/modifier/supprimer des voitures, liste des utilisateurs |

## API

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/locationvoiture/api/voitures` | Liste des voitures |
| GET | `/locationvoiture/api/voitures/{id}` | Une voiture |
| GET | `/locationvoiture/api/voitures/search?mc=clio` | Recherche par nom |
| GET | `/locationvoiture/api/voitures/categorie/{categorie}` | Voitures d'une catégorie (SUV, Sport, ...) |
| GET | `/locationvoiture/api/voitures/agence/{id}` | Voitures de l'agence (une seule agence) |
| POST | `/locationvoiture/api/voitures` | Ajouter une voiture |
| PUT | `/locationvoiture/api/voitures/{id}` | Modifier une voiture |
| DELETE | `/locationvoiture/api/voitures/{id}` | Supprimer une voiture |
| GET | `/locationvoiture/api/agences` | Agence unique |
| GET | `/locationvoiture/api/agences/{id}` | Une agence |
| POST | `/locationvoiture/api/agences` | Ajouter une agence |
| PUT | `/locationvoiture/api/agences/{id}` | Modifier une agence |
| DELETE | `/locationvoiture/api/agences/{id}` | Supprimer une agence |
| POST | `/users/login` | Connexion, renvoie le JWT |
| GET | `/users/profile` | Profil de l'utilisateur connecté |
| GET | `/users/health` | Sonde de santé du microservice |
| GET | `/locationvoiture/health` | Sonde de santé de l'API |
| GET | `/healthz` | Sonde de santé du front (nginx) |

## Scénario de démonstration (soutenance)

1. **Pipeline vert** : ouvrir une pull request ; `ci.yml` exécute `check.sh`, la matrice
   JDK 17/21, puis construit les 3 images. Tous les jobs sont verts.
2. **Pipeline rouge** : dans une seconde branche, casser volontairement un test
   (par exemple une assertion avec une valeur fausse), ouvrir une PR. Le job
   `Tests …` échoue ; le journal montre la première assertion en erreur et le job
   `Image …` est bloqué par `needs`.
3. **Mise en service** : fusionner la PR verte, créer et pousser le tag `v1.0.0`.
   `release.yml` publie les images `v1.0.0` sur GHCR puis déploie ce tag
   (`--no-build`) et vérifie les trois routes de santé.
4. **Retour arrière** : pousser `v1.0.1`, puis lancer le workflow *Rollback* avec
   `v1.0.0` (ou `bash scripts/rollback.sh v1.0.0`). Les images `v1.0.0` sont tirées
   du registre et remises en service, sans reconstruction, avec contrôle de santé.

## Livrables

- Dépôt Git avec README (démarrage en une commande : `docker compose up -d --build`).
- Exécution de pipeline réussie et exécution en échec : onglet **Actions** du dépôt.
- Fiche d'une page : [`docs/fiche-devops.md`](docs/fiche-devops.md).

## Mettre le dépôt en ligne

```bash
git push origin feature/app-catalogue feature/devops-chain
git push origin main
git push origin v1.0.0          # déclenche Release
```

Pour tirer les images GHCR en local, utiliser un jeton GitHub personnel avec le droit
`read:packages` :

```bash
echo "$GHCR_TOKEN" | docker login ghcr.io -u <utilisateur> --password-stdin
```

Pour la soutenance, créer une branche de démonstration à partir de `main`, pousser la
branche et ouvrir une pull request : c'est le scénario « pipeline vert / pipeline rouge »
décrit plus haut. L'environnement `staging` de `release.yml` est le runner GitHub
(éphémère) ; sur un hôte persistant, exécuter les mêmes scripts `deploy.sh` /
`rollback.sh` sur la machine cible.

## Comptes de test

| Utilisateur | Mot de passe | Rôles |
|-------------|--------------|-------|
| admin | 123 | ADMIN, USER |
| hayder | 123 | USER |
| yassine | 123 | USER |

## Postman

Importer `postman/MesLocations.postman_collection.json`, lancer **1.1 Connexion**
(le token est enregistré automatiquement), puis les requêtes Voitures et Agences.
