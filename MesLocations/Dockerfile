# syntax=docker/dockerfile:1
# ============================================================
#  Front Angular Mes Locations (port 8080 dans le conteneur)
# ============================================================

# --- Etape 1 : construction du bundle Angular ----------------
FROM node:22-alpine AS build
WORKDIR /workspace

# Les dependances sont mises en cache tant que le package-lock ne change pas.
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

# --- Etape 2 : image d'execution nginx ----------------------
# Variante "unprivileged" : nginx tourne avec l'utilisateur non root (UID 101).
FROM nginxinc/nginx-unprivileged:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist/MesLocations/browser /usr/share/nginx/html

USER 101
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=10s --retries=5 \
  CMD wget -qO- http://127.0.0.1:8080/healthz >/dev/null || exit 1
