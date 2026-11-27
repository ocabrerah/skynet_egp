$ErrorActionPreference = "Stop"
$raiz = Split-Path $PSScriptRoot -Parent
mvn -B -f "$raiz/backend/pom.xml" clean verify
if ($LASTEXITCODE -ne 0) { throw "Falló Maven" }
New-Item -ItemType Directory -Force "$raiz/backend/binarios" | Out-Null
foreach ($servicio in @("api-gateway","ms-seguridad","ms-clientes","ms-visitas","ms-reportes")) {
  Copy-Item "$raiz/backend/$servicio/target/$servicio-1.0.0.jar" "$raiz/backend/binarios/"
}
Push-Location "$raiz/frontend"
try {
  npm ci
  if ($LASTEXITCODE -ne 0) { throw "Falló npm ci" }
  npm run build
  if ($LASTEXITCODE -ne 0) { throw "Falló Vite" }
} finally { Pop-Location }
