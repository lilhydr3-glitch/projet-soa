#!/usr/bin/env bash
# ============================================================
#  Controle local du projet Mes Locations.
#  Code retour : 0 = tout est vert, 1 = au moins un controle echoue.
#  Utilise par le pipeline CI et par le developpeur avant un commit.
#
#  Controles :
#    1. tests unitaires des deux services Spring Boot
#    2. aucun fichier .env versionne
#    3. aucune cle privee / jeton en clair dans le depot
#    4. docker-compose.yml et la surcouche de deploiement valides
# ============================================================
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FAILURES=0

info() { printf '\n\033[1;34m==> %s\033[0m\n' "$*"; }
ok()   { printf '\033[1;32m  OK\033[0m %s\n' "$*"; }
ko()   { printf '\033[1;31m  ECHEC\033[0m %s\n' "$*"; FAILURES=$((FAILURES + 1)); }

# Le wrapper Maven exige JAVA_HOME : on le deduit du java du PATH si besoin.
if [ -z "${JAVA_HOME:-}" ] && command -v java >/dev/null 2>&1; then
  JAVA_HOME="$(java -XshowSettings:properties -version 2>&1 \
    | grep 'java.home' | head -n 1 | cut -d= -f2- | sed 's/^ *//; s/ *$//')"
  # Sous Git Bash / MSYS, JAVA_HOME doit etre un chemin de type Unix.
  if command -v cygpath >/dev/null 2>&1; then
    JAVA_HOME="$(cygpath -u "$JAVA_HOME")"
  fi
  export JAVA_HOME
fi

run_tests() {
  local name="$1"
  local dir="$2"
  info "Tests unitaires - $name"
  # Le wrapper doit etre en LF, y compris sur un poste Windows.
  if grep -q $'\r' "$ROOT_DIR/$dir/mvnw" 2>/dev/null; then
    sed -i 's/\r$//' "$ROOT_DIR/$dir/mvnw"
  fi
  if (cd "$ROOT_DIR/$dir" && sh ./mvnw -B test 2>&1 | tail -n 30); then
    ok "tests $name"
  else
    ko "tests $name"
  fi
}

run_tests "locationvoiture" "locationvoiture"
run_tests "users-microservice" "users-microservice"

info "Fichiers sensibles"
if [ -f "$ROOT_DIR/.env" ]; then
  if git -C "$ROOT_DIR" check-ignore -q .env 2>/dev/null; then
    ok ".env present mais ignore par git"
  else
    ko ".env present et non ignore par git"
  fi
else
  ok "aucun fichier .env dans le depot"
fi

info "Recherche de secrets en clair"
if grep -RIlE "BEGIN (RSA|OPENSSH|EC) PRIVATE KEY|AKIA[0-9A-Z]{16}|ghp_[A-Za-z0-9]{20,}" \
    "$ROOT_DIR" \
    --exclude-dir=.git --exclude-dir=target --exclude-dir=node_modules \
    --exclude-dir=dist --exclude-dir=.angular --exclude-dir=.mvn \
    >/dev/null 2>&1; then
  ko "cle privee ou jeton detecte dans le depot"
else
  ok "aucune cle privee ni jeton detecte"
fi

info "Validation des fichiers Compose"
if command -v docker >/dev/null 2>&1; then
  if (cd "$ROOT_DIR" && docker compose -f docker-compose.yml config -q 2>&1); then
    ok "docker-compose.yml valide"
  else
    ko "docker-compose.yml invalide"
  fi
  if (cd "$ROOT_DIR" \
      && MYSQL_ROOT_PASSWORD=check JWT_SECRET=check IMAGE_TAG=v0.0.0 \
         docker compose -f docker-compose.yml -f docker-compose.deploy.yml config -q 2>&1); then
    ok "docker-compose.deploy.yml valide"
  else
    ko "docker-compose.deploy.yml invalide"
  fi
else
  printf '  docker introuvable : controles Compose ignores\n'
fi

printf '\n------------------------------------------------------------\n'
if [ "$FAILURES" -eq 0 ]; then
  printf '\033[1;32mCONTROLE REUSSI\033[0m - aucun echec\n'
  exit 0
fi
printf '\033[1;31mCONTROLE ECHOUE\033[0m - %d echec(s)\n' "$FAILURES"
exit 1
