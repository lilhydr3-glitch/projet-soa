#!/usr/bin/env bash
# ============================================================
#  Mise en service d'une version deja publiee.
#  L'image n'est JAMAIS reconstruite ici : on tire le tag du registre.
#
#  Usage : scripts/deploy.sh v1.0.0
#  Variables :
#    IMAGE_PREFIX        (defaut ghcr.io/lilhydr3-glitch/projet-soa)
#    MYSQL_ROOT_PASSWORD (obligatoire)
#    JWT_SECRET          (obligatoire)
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="${1:-}"

if [ -z "$VERSION" ]; then
  printf 'Usage : scripts/deploy.sh vX.Y.Z\n' >&2
  exit 2
fi

: "${MYSQL_ROOT_PASSWORD:?MYSQL_ROOT_PASSWORD est requis}"
: "${JWT_SECRET:?JWT_SECRET est requis}"

export IMAGE_TAG="$VERSION"

COMPOSE=(docker compose -f "$ROOT_DIR/docker-compose.yml" -f "$ROOT_DIR/docker-compose.deploy.yml")

printf '==> Recuperation des images %s\n' "$VERSION"
if [ "${PULL:-1}" = "1" ]; then
  "${COMPOSE[@]}" pull mysql users-microservice locationvoiture frontend
else
  printf '    pull ignore (PULL=0) : images locales\n'
fi

printf '==> Demarrage sans reconstruction (--no-build)\n'
"${COMPOSE[@]}" up -d --no-build --remove-orphans --wait --wait-timeout 180

printf '==> Controle de sante\n'
bash "$ROOT_DIR/scripts/wait-for-health.sh"

printf '%s\n' "$VERSION" > "$ROOT_DIR/.deployed-version"
printf '==> Version %s en service\n' "$VERSION"
