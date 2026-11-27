#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
mvn -B -f "$RAIZ/backend/pom.xml" clean verify
mkdir -p "$RAIZ/backend/binarios"
for servicio in api-gateway ms-seguridad ms-clientes ms-visitas ms-reportes; do
  cp "$RAIZ/backend/$servicio/target/$servicio-1.0.0.jar" "$RAIZ/backend/binarios/"
done
(cd "$RAIZ/frontend" && npm ci && npm run build)
echo "Compilación finalizada: backend/binarios y frontend/dist."
