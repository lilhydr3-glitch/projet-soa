# Fiche DevOps - Mes Locations (projet-soa)

## 1. Architecture

```
                     GitHub (lilhydr3-glitch/projet-soa)
                        │  pull request ──► ci.yml
                        │  tag vX.Y.Z  ──► release.yml
                        ▼
              GitHub Actions (ubuntu-latest)
      check.sh ──► tests JDK 17/21 ──► images Docker ──► GHCR
                                              │
                        release.yml : pull ───┘
                                │
                                ▼
              ┌────────────────────────────────────────────┐
              │  Environnement de test (Docker Compose)    │
              │                                            │
              │  :4200  frontend (nginx non root)          │
              │           │ /users        │ /locationvoiture│
              │           ▼               ▼                │
              │  users-microservice   locationvoiture      │
              │     :8081                 :8082            │
              │           └───────┬───────┘                │
              │          réseau interne backend            │
              │                   │ 3306 (non publié)      │
              │                mysql:8.4                   │
              │        volume projet-soa-mysql-data        │
              └────────────────────────────────────────────┘
```

- **frontend** : Angular 20 compilé, servi par `nginx-unprivileged` (UID 101) sur 8080,
  publié sur 4200. Il route `/users` et `/locationvoiture` vers les services par leur
  nom de service ; aucune URL `localhost` n'est figée dans le bundle.
- **users-microservice** : auth JWT, port 8081, contexte `/users`.
- **locationvoiture** : API REST, port 8082, contexte `/locationvoiture`.
- **mysql** : MySQL 8.4, base partagée (`users_db`, `locationvoiture_db`), jamais exposée
  sur l'hôte, volume persistant.
- Chaque conteneur expose une sonde : `/healthz` (front), `/users/health`,
  `/locationvoiture/health`, utilisée par `HEALTHCHECK` et par le contrôle de déploiement.

## 2. Chaîne

| Étape | Outil | Fichier |
|-------|-------|---------|
| Git propre | commits conventionnels, branches, `.gitignore`, `.gitattributes` | `.gitignore`, `.gitattributes` |
| Contrôle local | script Bash, code retour 0/1 | `scripts/check.sh` |
| Image | Dockerfile multi-étapes, tag explicite, utilisateur non root, HEALTHCHECK | `users-microservice/Dockerfile`, `locationvoiture/Dockerfile`, `MesLocations/Dockerfile` |
| Pile | Compose, nom de service, port base non publié, volume, `service_healthy` | `docker-compose.yml` |
| CI | `check.sh` + tests matrice JDK 17/21, artefact surefire, images après `needs` | `.github/workflows/ci.yml` |
| Livraison | tag → images GHCR (`vX.Y.Z`, `sha-…`) → mise en service `--no-build` → santé | `.github/workflows/release.yml`, `scripts/deploy.sh` |
| Retour arrière | redéploiement d'un tag déjà publié, sans reconstruction | `.github/workflows/rollback.yml`, `scripts/rollback.sh` |

Bonus en place :

- **Matrice de versions** : JDK 17 et 21 sur les deux services Spring.
- **Déploiement automatique sur tag** : `release.yml` publie puis met en service et
  contrôle la santé.
- **Protection de `main`** : à activer une fois dans GitHub (Settings → Branches → Add
  branch protection rule → *Require status checks to pass* → sélectionner les jobs CI).
  Équivalent CLI :

```bash
gh api -X PUT repos/lilhydr3-glitch/projet-soa/branches/main/protection \
  -F required_status_checks.strict=true \
  -F 'required_status_checks.contexts[]=Controle (script Bash)' \
  -F 'required_status_checks.contexts[]=Tests users-microservice (JDK 17)' \
  -F 'required_status_checks.contexts[]=Tests locationvoiture (JDK 17)' \
  -F enforce_admins=false -F required_pull_request_reviews=null -F restrictions=null
```

## 3. Version mise en service

| Élément | Valeur |
|---------|--------|
| Version | `v1.0.0` |
| Images | `ghcr.io/lilhydr3-glitch/projet-soa/{frontend,users-microservice,locationvoiture}:v1.0.0` |
| Santé attendue | `200` sur `/healthz`, `/users/health` et `/locationvoiture/health` |
| Exécution de pipeline réussie | à renseigner après le premier run (onglet Actions → CI) |
| Exécution de pipeline en échec | provoquer une PR rouge (casser un test) puis copier le lien du job |

Aucun secret n'est versionné : en CI, `MYSQL_ROOT_PASSWORD` et `JWT_SECRET` sont générés
à chaque exécution (`openssl rand`). En local, ils viennent de `.env` (ignoré par git).

L'environnement `staging` de `release.yml` est le runner GitHub : la pile y est démarrée,
contrôlée puis détruite avec le runner. Pour un environnement de test persistant, lancer
les mêmes scripts `deploy.sh` / `rollback.sh` sur la machine cible (runner auto-hébergé
ou serveur de test).

## 4. Déroulé du retour arrière

1. La version `v1.0.1` est en service (`.deployed-version` = `v1.0.1`).
2. Défaut détecté en test → on relance `v1.0.0`, déjà publiée :
   `bash scripts/rollback.sh v1.0.0` (ou Actions → *Rollback* → saisir `v1.0.0`).
3. Le script fixe `IMAGE_TAG=v1.0.0`, tire les images du registre
   (`docker compose pull`), redémarre **sans reconstruction** (`up -d --no-build`).
4. `wait-for-health.sh` interroge les trois routes toutes les 3 s pendant au plus 180 s ;
   un échec renvoie un code non nul et le déploiement est refusé.
5. En cas de succès, `.deployed-version` repasse à `v1.0.0`.

Sans argument, `scripts/rollback.sh` reprend le tag Git précédent
(`git describe --tags --abbrev=0 v1.0.1^`).
