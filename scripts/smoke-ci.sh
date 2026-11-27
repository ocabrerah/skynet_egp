#!/usr/bin/env bash
# Prueba efímera: inicializa la base CI, arranca cinco procesos y prueba el acceso.
set -euo pipefail
mkdir -p ci-logs
psql -v ON_ERROR_STOP=1 -h postgres -U postgres -d skynet_egp -f database/01_schema.sql
psql -v ON_ERROR_STOP=1 -h postgres -U postgres -d skynet_egp -f database/02_seed.sql
export DB_URL=jdbc:postgresql://postgres:5432/skynet_egp DB_USER=postgres DB_PASSWORD="$PGPASSWORD"
export SERVER_ADDRESS=127.0.0.1 MAIL_ENABLED=false
export MS_SEGURIDAD_URL=http://127.0.0.1:8081 MS_CLIENTES_URL=http://127.0.0.1:8082
export MS_VISITAS_URL=http://127.0.0.1:8083 MS_REPORTES_URL=http://127.0.0.1:8084
PIDS=()
trap 'kill "${PIDS[@]}" 2>/dev/null || true' EXIT
for servicio in ms-seguridad ms-clientes ms-visitas ms-reportes api-gateway; do
  java -Xmx256m -jar "backend/$servicio/target/$servicio-1.0.0.jar" >"ci-logs/$servicio.log" 2>&1 &
  PIDS+=("$!")
done
for puerto in 8081 8082 8083 8084 8080; do
  listo=false
  for intento in $(seq 1 90); do
    if curl -fsS "http://127.0.0.1:$puerto/actuator/health" >"ci-logs/salud-$puerto.json"; then listo=true; break; fi
    sleep 2
  done
  if [ "$listo" != true ]; then echo "Servicio $puerto no disponible"; exit 1; fi
done
respuesta=$(curl -fsS -H 'Content-Type: application/json' -d '{"username":"admin","password":"Admin2026!"}' http://127.0.0.1:8080/api/auth/login)
# No imprimir ni guardar el token en los artefactos de CI.
if ! printf '%s' "$respuesta" | grep -q '"token"'; then echo "Login no devolvió token"; exit 1; fi
echo "Cinco servicios activos y autenticación correcta."
