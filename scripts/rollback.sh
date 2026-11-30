#!/usr/bin/env bash
# ============================================================
#  Retour arriere : remet en service une version precedente deja publiee.
#
#  Usage :
#    scripts/rollback.sh            # revient au tag Git precedent
#    scripts/rollback.sh v1.0.0     # revient a une version precise
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CURRENT="$(cat "$ROOT_DIR/.deployed-version" 2>/dev/null || true)"
VERSION="${1:-}"

if [ -z "$VERSION" ]; then
  if [ -n "$CURRENT" ]; then
    VERSION="$(git -C "$ROOT_DIR" describe --tags --abbrev=0 "${CURRENT}^" 2>/dev/null || true)"
  else
    VERSION="$(git -C "$ROOT_DIR" describe --tags --abbrev=0 'HEAD^' 2>/dev/null || true)"
  fi
fi

if [ -z "$VERSION" ]; then
  printf 'Aucune version precedente trouvee.\nUsage : scripts/rollback.sh vX.Y.Z\n' >&2
  exit 2
fi

if [ "$VERSION" = "$CURRENT" ]; then
  printf 'La version %s est deja en service.\n' "$VERSION" >&2
  exit 2
fi

printf '==> Retour arriere : %s -> %s\n' "${CURRENT:-inconnue}" "$VERSION"
exec bash "$ROOT_DIR/scripts/deploy.sh" "$VERSION"
