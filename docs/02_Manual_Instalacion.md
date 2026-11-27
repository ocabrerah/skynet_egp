# Instalación, compilación y mantenimiento

Guía técnica para la versión de interfaz 1.1. Existen dos caminos: instalación nativa y entorno Docker Compose. El backend conserva Java 17 y sus cinco microservicios; los cambios de interfaz no modifican las reglas de negocio ni las tablas.

## 1. Qué incluye el paquete

Código fuente completo de backend y frontend, la compilación estática del frontend, los scripts SQL, configuración de contenedores, archivos de GitLab CI y documentación editable. No se incluyen node_modules ni una base con información personal. Los datos de ejemplo se crean ejecutando los scripts SQL.

Los JAR se generan al compilar; no se incluyen en el ZIP para evitar duplicar más de 200 MB de dependencias. El frontend/dist sí se incluye para comodidad, pero .gitignore evita subirlo a GitLab. El repositorio puede reconstruirlos desde las fuentes y el archivo package-lock.json.

## 2. Requisitos

| Componente | Versión de referencia | Necesidad |
|---|---|---|
| JDK | 17 | Compilar y ejecutar servicios. |
| Maven | 3.9.x | Compilar backend y ejecutar pruebas. |
| PostgreSQL | 16 | Base relacional; servicio activo. |
| Node.js | 20.19 o compatible | Compilar frontend con Vite 5. |
| npm | Incluido con Node | Instalar desde package-lock.json. |
| Git | Actual | Publicar y clonar el repositorio. |
| Docker + Compose | Compose v2 | Solo para el camino con contenedores. |

Verifique desde una terminal:

```bash
java -version
mvn -version
node --version
npm --version
psql --version
git --version
```

En Windows instale JDK, Maven, Node y PostgreSQL y agregue sus ejecutables a PATH. Abra una terminal nueva después de instalar. Docker Desktop es opcional y requiere el motor activo.

## 3. Instalación nativa: base de datos

Descomprima el paquete y abra una terminal en la carpeta skynet-egp. Inicie PostgreSQL antes de crear la base. La configuración de demostración utiliza usuario postgres y contraseña postgres; reemplácelos en cualquier entorno real.

```bash
createdb -U postgres skynet_egp
psql -v ON_ERROR_STOP=1 -U postgres -d skynet_egp -f database/01_schema.sql
psql -v ON_ERROR_STOP=1 -U postgres -d skynet_egp -f database/02_seed.sql
psql -U postgres -d skynet_egp -c "SELECT username, activo FROM seg.usuario;"
```

Ejecute primero estructura y luego datos. **01_schema.sql contiene DROP SCHEMA ... CASCADE: elimina las tablas y sus datos existentes.** Úselo solo en una base nueva o descartable. 02_seed.sql no está diseñado como migración repetible: volver a ejecutarlo puede producir conflictos por claves existentes.

Los esquemas son seg (seguridad), cli (clientes) y vis (visitas). Los servicios usan validación de estructura, no creación automática. Para un entorno ya poblado, haga respaldo y diseñe una migración; no reinicialice la base para corregir un error de interfaz.

## 4. Compilar todo

En Linux o macOS, desde la raíz:

```bash
bash scripts/compilar.sh
```

En Windows PowerShell, desde la raíz:

```powershell
powershell -File scripts/compilar.ps1
```

Si las políticas locales impiden ejecutar el archivo, solicite autorización al área de sistemas o use los comandos individuales; no necesita desactivar controles del equipo.

Comandos equivalentes, válidos desde la raíz:

```bash
mvn -B -f backend/pom.xml clean verify
npm --prefix frontend ci
npm --prefix frontend run build
```

Maven produce un JAR ejecutable por servicio dentro de su target. Los scripts compilar.sh y compilar.ps1 además los copian a backend/binarios. Vite produce frontend/dist. Las pruebas automáticas se ejecutan en verify; no se omiten en la compilación normal.

## 5. Configurar el backend nativo

Estas variables se aplican a cada terminal donde arranque un servicio. Para una demostración local, los valores por defecto coinciden con la base del paso anterior.

| Variable | Uso |
|---|---|
| DB_URL | jdbc:postgresql://localhost:5432/skynet_egp |
| DB_USER / DB_PASSWORD | Usuario y clave de la base. |
| JWT_SECRET | Firma JWT; misma clave larga en los cinco servicios. |
| INTERNAL_KEY | Clave común para peticiones internas. |
| MS_SEGURIDAD_URL | Dirección de seguridad, puerto 8081. |
| MS_CLIENTES_URL | Dirección de clientes, puerto 8082. |
| MS_VISITAS_URL | Dirección de visitas, puerto 8083. |
| MS_REPORTES_URL | Dirección de reportes, puerto 8084. |
| SERVER_ADDRESS | Use 127.0.0.1 para arranque local nativo. |
| MAIL_ENABLED | false para simulación; true para SMTP real. |
| EVIDENCIAS_DIR | Directorio de archivos, por defecto ./storage/evidencias. |
| FRONTEND_URL / CORS_ORIGINS | Origen del navegador permitido. |

Ejemplo Linux/macOS (repetir configuración en cada terminal):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/skynet_egp
export DB_USER=postgres
export DB_PASSWORD=postgres
export SERVER_ADDRESS=127.0.0.1
```

Ejemplo Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/skynet_egp"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
$env:SERVER_ADDRESS="127.0.0.1"
```

En producción defina secretos propios, usuarios de base restringidos y una política de HTTPS. No almacene secretos en el repositorio. Cambiar JWT_SECRET invalida sesiones existentes.

## 6. Arrancar servicios y frontend

Abra cinco terminales desde la raíz y ejecute **un comando por terminal**, en este orden. Espere salud UP antes de utilizar la app.

```bash
java -jar backend/binarios/ms-seguridad-1.0.0.jar
java -jar backend/binarios/ms-clientes-1.0.0.jar
java -jar backend/binarios/ms-visitas-1.0.0.jar
java -jar backend/binarios/ms-reportes-1.0.0.jar
java -jar backend/binarios/api-gateway-1.0.0.jar
```

Si compiló sin el script auxiliar, use el JAR correspondiente en backend/NOMBRE/target/NOMBRE-1.0.0.jar. No ejecute los cinco comandos en una terminal bloqueada por el primero.

En una sexta terminal:

```bash
npm --prefix frontend ci
npm --prefix frontend run dev
```

Visite http://localhost:5173 e ingrese con una cuenta de demostración. El servidor de desarrollo se limita a loopback. El proxy de Vite dirige /api al gateway; nunca apunte el navegador directamente a los servicios internos.

Comprobación (en PowerShell puede usar curl.exe):

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8080/actuator/health
```

Cada respuesta debe indicar status UP. Para detener la instalación nativa, use Ctrl+C en cada terminal.

## 7. Camino alternativo: Docker Compose

El archivo compose.yaml construye los cinco servicios y el frontend, inicia PostgreSQL 16 e inicializa la base **solo cuando el volumen está vacío**. Necesita internet para descargar imágenes y dependencias. No necesita instalar Java, Maven, Node ni PostgreSQL en el host.

Linux/macOS:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Edite .env: cambie al menos DB_PASSWORD, JWT_SECRET e INTERNAL_KEY. La plantilla contiene valores de demostración, no secretos de producción. Luego:

```bash
docker compose config
docker compose up -d --build
docker compose ps
docker compose logs --tail=80
```

Abra http://localhost:5173. Los puertos del frontend y gateway se publican solo en 127.0.0.1; PostgreSQL y los servicios internos no se publican en el host. No ejecute a la vez la instalación nativa en los mismos puertos.

La primera construcción puede tardar varios minutos. depends_on espera salud de PostgreSQL, pero solo inicio de los otros procesos: si la pantalla aún no permite acceder, revise los logs y espere a que los servicios terminen de iniciar.

Para detener sin perder datos:

```bash
docker compose down
```

**No agregue -v**: esa opción elimina los volúmenes de base y evidencias. Cambiar los scripts SQL después de crear el volumen no modifica la base existente. Cambiar DB_PASSWORD en .env tampoco cambia automáticamente la contraseña de un usuario PostgreSQL ya creado.

Esta configuración se validó estructuralmente; su construcción completa y arranque en Docker deben probarse en el equipo de destino. La verificación ejecutada para esta entrega fue nativa, con PostgreSQL y los cinco JAR.

## 8. Publicar la compilación estática

frontend/dist contiene archivos estáticos, no los servicios Java. El servidor web debe resolver las rutas de React hacia index.html y reenviar /api al gateway. El contenedor del frontend incluye esa configuración en deploy/nginx.conf.

No use npm run dev como servidor de producción ni GitLab Pages como sustituto del backend. Para publicación externa configure HTTPS, dominio, firewall y copias de seguridad. La configuración local entregada no es un despliegue público endurecido.

## 9. SMTP y Google Maps

En reportes, configure MAIL_ENABLED=true, MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_AUTH=true y MAIL_STARTTLS=true para un proveedor que use STARTTLS, normalmente puerto 587. El puerto 465 con TLS implícito requiere configuración específica de JavaMail; no basta con cambiar el número del puerto.

MAIL_FROM define el remitente y MAIL_CC la copia. Realice una prueba a una dirección autorizada y confirme recepción. La entrega no verifica una conexión SMTP externa.

Para mapa real configure google_maps_api_key en **Parámetros**. El frontend recibe esta configuración del servicio de seguridad; no se promete lectura de una variable GOOGLE_MAPS_API_KEY que no figure enlazada en la aplicación. Habilite Maps JavaScript API y restrinja la llave al dominio. Sin llave, el mapa de referencia conserva un aviso visible.

## 10. Respaldar y restaurar

Respalde la base y los archivos de evidencias; uno sin el otro puede dejar referencias sin archivo. Para instalación nativa:

```bash
pg_dump -U postgres -Fc -f respaldo_skynet.dump skynet_egp
createdb -U postgres skynet_restaurada
pg_restore -U postgres -d skynet_restaurada respaldo_skynet.dump
```

Restaure primero en una base nueva y compruebe datos y permisos antes de cambiar DB_URL. Archive también la carpeta EVIDENCIAS_DIR y restaure sus archivos con permisos de lectura/escritura para el servicio de visitas.

Para Compose, usando el nombre de usuario configurado (postgres en la plantilla):

```bash
docker compose exec -T postgres pg_dump -U postgres -Fc -f /tmp/respaldo.dump skynet_egp
docker compose cp postgres:/tmp/respaldo.dump ./respaldo_skynet.dump
```

El volcado se copia sin redirección binaria de PowerShell. Respalde además el volumen de evidencias. No suba respaldos de clientes reales a GitLab ni a los artefactos de CI.

## 11. Diagnóstico y comprobación final

| Síntoma | Comprobación |
|---|---|
| Java no reconocido | Revisar JDK 17 y PATH. |
| npm ci falla | Comprobar Node 20.19, conexión y package-lock.json. |
| Tabla inexistente | Crear base nueva y ejecutar SQL en orden; no usar DROP sobre producción. |
| Connection refused | Verificar PostgreSQL y DB_URL. |
| Puerto ocupado | Detener la instalación anterior; no duplicar servicios. |
| Error 401 | Revisar cuenta, token y JWT_SECRET común. |
| Error 502 | Gateway o servicio aún no iniciado; revisar salud y logs. |
| Recarga de ruta devuelve 404 | Configurar fallback a index.html en servidor web. |
| No aparece correo | Revisar modo simulado, SMTP y correo del cliente. |

Antes de aceptar la instalación: verificar los cinco UP, acceso con cada rol, alta de cliente de prueba, visita para hoy, ingreso y egreso, descarga de PDF y Excel, respaldo y restauración de prueba. Cambiar credenciales y secretos antes del uso real. No se han ejecutado pruebas de carga, compatibilidad exhaustiva de navegadores ni un despliegue de producción.
