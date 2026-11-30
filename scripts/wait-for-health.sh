#!/usr/bin/env bash
# ============================================================
#  Attend que le front et les deux services repondent 200 sur /health.
#  Code retour non nul si un service ne repond pas a temps.
# ============================================================
set -uo pipefail

ATTEMPTS="${ATTEMPTS:-60}"
PAUSE="${PAUSE:-3}"
URLS=(
  "${FRONTEND_HEALTH_URL:-http://127.0.0.1:4200/healthz}"
  "${USERS_HEALTH_URL:-http://127.0.0.1:8081/users/health}"
  "${LOCATIONVOITURE_HEALTH_URL:-http://127.0.0.1:8082/locationvoiture/health}"
)

fail=0
for url in "${URLS[@]}"; do
  printf '==> Controle de sante %s\n' "$url"
  healthy=0
  for attempt in $(seq 1 "$ATTEMPTS"); do
    if curl --fail --silent --show-error --max-time 5 "$url" >/dev/null 2>&1; then
      printf '    OK apres %d tentative(s)\n' "$attempt"
      healthy=1
      break
    fi
    sleep "$PAUSE"
  done
  if [ "$healthy" -eq 0 ]; then
    printf '    ECHEC : %s ne repond pas apres %d tentatives\n' "$url" "$ATTEMPTS"
    fail=1
  fi
done

if [ "$fail" -ne 0 ]; then
  printf '\nControle de sante en echec - deploiement refuse.\n'
  exit 1
fi
printf '\nLe front et les deux services sont sains.\n'
