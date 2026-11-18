# Mes Locations - Location de voitures (Spring Boot + Angular)

Projet full stack simple : une API REST pour gérer des voitures et des agences de location,
un microservice d'authentification JWT, et une petite application Angular.

## Structure

```
projet-soa/
├── locationvoiture/        API REST   - port 8082 - contexte /locationvoiture
├── users-microservice/     Auth JWT   - port 8081 - contexte /users
├── MesLocations/           App Angular - port 4200
├── locationvoiture_db.sql  Script de la base + données de démo
└── postman/                Collection Postman
```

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
recherche-par-categorie/ filtre par agence
liste-agences/         gestion des catégories (agences)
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
| `/rechercheParCategorie` | connecté | recherche par agence |
| `/listeAgences` | connecté | liste + gestion des agences |
| `/app-forbidden` | public | accès refusé |

## Prérequis

- Java 17+
- Node.js 20+ et Angular CLI (`npm install` dans `MesLocations`)
- MySQL / MariaDB (XAMPP par exemple)
- Postman (optionnel)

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
ng serve
```

Ouvrir http://localhost:4200

La première page est la **connexion**. Le catalogue, les agences et la recherche
ne sont accessibles qu'après authentification (guards Angular).

| Rôle | Droits |
|------|--------|
| USER | voir les voitures, rechercher par nom et par catégorie, consulter les agences |
| ADMIN | tout ce qui précède + ajouter/modifier/supprimer voitures et agences, liste des utilisateurs |

## API

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/locationvoiture/api/voitures` | Liste des voitures |
| GET | `/locationvoiture/api/voitures/{id}` | Une voiture |
| GET | `/locationvoiture/api/voitures/search?mc=clio` | Recherche par nom |
| GET | `/locationvoiture/api/voitures/agence/{id}` | Voitures d'une catégorie (agence) |
| POST | `/locationvoiture/api/voitures` | Ajouter une voiture |
| PUT | `/locationvoiture/api/voitures/{id}` | Modifier une voiture |
| DELETE | `/locationvoiture/api/voitures/{id}` | Supprimer une voiture |
| GET | `/locationvoiture/api/agences` | Liste des agences |
| GET | `/locationvoiture/api/agences/{id}` | Une agence |
| POST | `/locationvoiture/api/agences` | Ajouter une agence |
| PUT | `/locationvoiture/api/agences/{id}` | Modifier une agence |
| DELETE | `/locationvoiture/api/agences/{id}` | Supprimer une agence |
| POST | `/users/login` | Connexion, renvoie le JWT |
| GET | `/users/profile` | Profil de l'utilisateur connecté |

## Comptes de test

| Utilisateur | Mot de passe | Rôles |
|-------------|--------------|-------|
| admin | 123 | ADMIN, USER |
| hayder | 123 | USER |
| yassine | 123 | USER |

## Postman

Importer `postman/MesLocations.postman_collection.json`, lancer **1.1 Connexion**
(le token est enregistré automatiquement), puis les requêtes Voitures et Agences.
