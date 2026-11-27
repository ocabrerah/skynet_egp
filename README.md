# SkyNet S.A. — Clientes y visitas técnicas

Interfaz 1.1 · Noviembre de 2026 · Proyecto EGP.

Aplicación de gestión con cinco servicios Java 17/Spring Boot, frontend React y PostgreSQL. Interfaz de tinta, papel y menta: tarjetas limpias, menú claro y tablas desplazables en móvil. Se conserva la lógica existente de permisos, clientes, visitas, reportes y auditoría.

## Primera instalación local

1. Instale JDK 17, Maven 3.9, PostgreSQL 16 y Node 20.19.
2. Cree la base y ejecute database/01_schema.sql y database/02_seed.sql, en ese orden. El primero es destructivo: solo en base nueva.
3. Compile con bash scripts/compilar.sh o scripts/compilar.ps1 en Windows.
4. Ejecute los cinco JAR de backend/binarios en terminales independientes.
5. Ejecute npm --prefix frontend ci y npm --prefix frontend run dev.
6. Abra http://localhost:5173.

Alternativa Docker: copie .env.example a .env, cambie sus claves y ejecute docker compose up -d --build. Los volúmenes conservan base y evidencias; no use down -v si quiere conservar datos.

## Documentación

- docs/01_Manual_Usuario.md: uso de la nueva interfaz.
- docs/02_Manual_Instalacion.md: instalación nativa, Windows, Compose, respaldo y diagnóstico.
- docs/04_GitLab.md: publicación del repo, Runner, CI, base efímera y ejecución persistente.
- docs/03_Informe_Pruebas.md: resultados y limitaciones de esta revisión.
- docs/05_Cambios.md: archivos modificados y alcance.

## Cuentas de demostración

admin / Admin2026!, supervisor / Super2026!, tecnico1 / Tecnico2026!. Cambiar antes de uso real. El login no publica estas cuentas.

## Arquitectura y puertos

Gateway 8080; seguridad 8081; clientes 8082; visitas 8083; reportes 8084. Base skynet_egp con esquemas seg, cli y vis. El navegador usa /api a través del gateway. Desarrollo en 5173. El despliegue local Compose solo publica frontend/gateway en loopback.

## GitLab

.gitlab-ci.yml compila backend y frontend y prueba arranque/login con PostgreSQL efímero. No es despliegue público automático. GitLab Pages no ejecuta Java ni PostgreSQL. .gitignore excluye secretos, datos, cachés y binarios; las fuentes SQL y package-lock.json sí se versionan.

## Estado y precauciones

Consulte el informe de pruebas. Correo simulado por defecto, mapa de referencia sin llave. No se verificó SMTP externo, carga, Docker ni ejecución remota GitLab. Hay avisos npm heredados que requieren una actualización planificada antes de publicación externa. No usar credenciales de demostración ni scripts destructivos contra datos reales.
