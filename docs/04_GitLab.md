# GitLab: repositorio, base de datos y ejecución

Esta sección es independiente de la guía de uso. GitLab almacena las fuentes y puede ejecutar compilaciones y pruebas en un Runner. **El repositorio por sí solo no mantiene una aplicación ni una base funcionando.** GitLab Pages solo publica contenido estático: no ejecuta Java ni PostgreSQL.

## 1. Crear el repositorio

En GitLab cree un proyecto vacío, preferiblemente privado, llamado skynet-egp. No inicialice un README remoto si va a subir esta carpeta como primer commit. Use la dirección de clonación que GitLab muestra; los textos GRUPO y USUARIO de los ejemplos son marcadores que debe sustituir.

Desde la carpeta descomprimida:

```bash
git init
git branch -M main
git config user.name "SU NOMBRE"
git config user.email "SU CORREO"
git add .
git status
git commit -m "Interfaz SkyNet y entorno reproducible"
git remote add origin git@gitlab.com:GRUPO/skynet-egp.git
git push -u origin main
```

Configure una llave SSH mediante las opciones de su cuenta de GitLab. Si prefiere HTTPS, copie la URL HTTPS de GitLab y utilice un token personal cuando el servidor lo solicite; no escriba el token en la URL ni en archivos del proyecto.

Antes del commit compruebe git status: no deben aparecer .env, node_modules, target, frontend/dist, backend/binarios, storage, respaldos ni claves privadas. El archivo .env.example sí se incluye como plantilla. package-lock.json sí se versiona para npm ci.

## 2. Qué archivos necesita GitLab

| Archivo o carpeta | Función |
|---|---|
| .gitlab-ci.yml | Define etapas de compilación e integración. |
| backend/pom.xml y módulos | Construcción Maven del backend. |
| frontend/package-lock.json | Instalación reproducible del frontend. |
| database/01_schema.sql | Estructura de la base de prueba. |
| database/02_seed.sql | Datos y cuentas de demostración. |
| scripts/smoke-ci.sh | Inicia servicios y prueba salud y login. |
| compose.yaml y deploy | Ejecución local desde el clon. |
| .gitignore / .dockerignore | Excluyen secretos, cachés y binarios. |

GitLab no requiere un formato especial para los scripts SQL. Se guardan como texto y se ejecutan en PostgreSQL cuando corresponde. No suba una copia de la base real ni fotografías de clientes como datos de prueba.

## 3. Habilitar un Runner

En **Settings > CI/CD > Runners** compruebe que exista un Runner compatible con contenedores y disponible para el proyecto. Según edición e idioma de GitLab, los nombres de menús pueden variar. Si los ejecutores compartidos están deshabilitados, pida uno al administrador.

El pipeline usa imágenes de Java/Maven, Node y PostgreSQL. Requiere salida a los repositorios de dependencias y memoria suficiente para cinco procesos Java en integración; se sugiere al menos 4 GB para el job. No necesita Docker-in-Docker ni ejecutor privilegiado: el servicio PostgreSQL se proporciona con la función services de GitLab.

Use **CI/CD > Editor > Validate** o la opción equivalente para validar la configuración en su instancia. La validación YAML local no sustituye el validador de GitLab ni la disponibilidad de los Runner.

## 4. Compilar y probar en el pipeline

Al subir un commit, GitLab ejecuta estas tareas:

1. **backend:** mvn clean verify desde el POM padre. Compila todos los servicios y ejecuta sus pruebas. Publica los cinco JAR como artefactos y reportes JUnit.
2. **frontend:** npm ci y npm run build. Publica frontend/dist como artefacto.
3. **integracion:** descarga los JAR, usa PostgreSQL 16 efímero, crea esquemas y datos, inicia los cinco servicios y comprueba sus endpoints de salud y un login de administrador a través del gateway.

La base de CI es descartable y contiene solo demostración. Sus credenciales ci-only no deben reutilizarse en producción. El script no guarda el token de acceso en los logs. La prueba de integración comprueba arranque y autenticación, no sustituye pruebas completas de todos los formularios ni SMTP.

Abra **Build > Pipelines** o **CI/CD > Pipelines**, seleccione el pipeline y consulte los jobs. Si aparece pending, revise Runner disponibles; si falla, abra el log del job. Los artefactos se conservan siete días en esta configuración y no equivalen a un backup.

**Estado de esta entrega:** se ejecutó Maven y la compilación del frontend localmente; se inició PostgreSQL desde ambos scripts y los cinco servicios respondieron. No se ha enviado el proyecto a una cuenta GitLab ni ejecutado el pipeline remoto. Su estado solo puede confirmarse después del primer push en su instancia.

## 5. Descargar artefactos o ejecutar desde un clon

Para descargar, abra un job exitoso y use **Artifacts / Download**. Los JAR quedan en backend/NOMBRE/target; el frontend queda en frontend/dist. La integración no deja servicios permanentes al terminar.

Para ejecutar la aplicación en su equipo desde el repositorio:

```bash
git clone git@gitlab.com:GRUPO/skynet-egp.git
cd skynet-egp
cp .env.example .env
# Editar .env antes de continuar.
docker compose up -d --build
```

En Windows sustituya cp por Copy-Item. Abra http://localhost:5173 y siga el manual de usuario. Para la instalación nativa siga la sección anterior: los binarios no se suben a GitLab y deben reconstruirse o descargarse como artefactos.

Si no tiene Docker:

```bash
mvn -B -f backend/pom.xml clean verify
npm --prefix frontend ci
npm --prefix frontend run build
```

Luego inicialice PostgreSQL y ejecute los JAR en cinco terminales. Use npm run dev para desarrollo; para una instalación estable publique dist con un servidor que reenvíe /api al gateway.

## 6. Base persistente frente a base de CI

**CI:** PostgreSQL se crea para el job, se inicializa con SQL y se elimina al terminar. Está pensada para validar compatibilidad de esquemas y arranque.

**Compose local:** datos-postgres y evidencias son volúmenes persistentes. docker compose down conserva ambos. docker compose down -v los destruye. Los SQL de inicialización solo se ejecutan al crear una base vacía.

**Producción:** use una base persistente administrada, backups y migraciones revisadas. Nunca apunte el job integracion a una base real: su script ejecuta DROP SCHEMA. Mantenga separado el entorno de pruebas del de clientes.

## 7. Secretos, ramas y cambios

Si posteriormente añade despliegue a un servidor, almacene claves en **Settings > CI/CD > Variables**, con protección y enmascaramiento cuando proceda. No use las contraseñas de demostración como secretos del servidor ni las publique en logs.

Trabaje en ramas y solicite revisión:

```bash
git switch -c mejora-interfaz
git add frontend/src
git commit -m "Ajuste de interfaz"
git push -u origin mejora-interfaz
```

Cree un Merge Request hacia main y compruebe el pipeline. Si cambia fuentes o configuración, regenere el PDF del código para que corresponda al commit entregado. Si cambia el esquema, acompañe el cambio con una migración y procedimiento de respaldo, no con una reinicialización destructiva.

## 8. Actualización controlada y límites

Tras aprobar un cambio, haga respaldo, actualice el clon y reconstruya:

```bash
git pull --ff-only
docker compose up -d --build
```

Una reversión de Git no revierte automáticamente cambios de base de datos. Conserve la versión anterior y una estrategia de restauración. No existe en este paquete un job de despliegue público automático: requiere servidor, dominio y credenciales que no han sido proporcionados. La ejecución en GitLab incluida es la prueba efímera de integración; la ejecución persistente se realiza en su equipo o servidor.

El análisis npm de esta entrega detectó cuatro avisos de seguridad heredados en la cadena Vite/React Router. Se conservaron las versiones mayores para evitar una migración funcional no solicitada. Antes de publicar externamente, planifique su actualización y repita las pruebas; no considere esta entrega una auditoría de seguridad completa.
