# Verificación de la entrega 1.1

Noviembre de 2026. Resultados de esta entrega; no sustituyen validaciones de producción.

## Compilación y pruebas

Backend: Maven verify completado para los cinco módulos. 25 pruebas ejecutadas, 0 fallos, 0 errores, 0 omitidas. Frontend: npm ci y npm run build completados. Vite emitió aviso de paquete JavaScript grande; no es un fallo de compilación.

## Base y arranque

Se creó una base UTF-8 nueva, se ejecutaron 01_schema.sql y 02_seed.sql con parada ante errores y se iniciaron los cinco JAR con validación del esquema. Las cinco comprobaciones de salud devolvieron HTTP 200.

## Navegación

Se verificó acceso de administrador, tablero y navegación a Clientes, Visitas, Reportes, Catálogos, Usuarios, Parámetros, Auditoría y Mi perfil sin avisos de error de la aplicación. Se abrió y canceló el formulario Nuevo cliente. Se verificó acceso de técnico y Mis visitas. No se ejecutó un flujo exhaustivo de mutación de todos los formularios en esta revisión.

## Adaptación móvil

En ancho 390 px se abrió el menú, se cerró con Escape y se comprobó que el ancho del documento permaneciera en 390 px. Las tablas anchas conservan columnas y acciones en un contenedor desplazable. Se revisaron capturas de acceso, tablero, clientes, visitas, reportes, formulario, técnico y vistas móviles.

## Limitaciones declaradas

No se probó SMTP externo, cartografía real con llave, carga concurrente, recuperación ante desastres, despliegue Docker ni pipeline remoto GitLab. Docker Compose y CI se comprobaron estructuralmente; requieren validación en el entorno de destino. Correo simulado y mapa de demostración mantienen avisos visibles.

npm audit informó cuatro avisos heredados: tres moderados y uno alto en la cadena Vite/React Router. Una actualización mayor exige planificación y regresión; no se ejecutó una actualización automática forzada. No se certifica esta entrega como lista para publicación pública sin endurecimiento.

## Alcance de los cambios

Se modificaron estilos, Layout, Panel, Login y Vite; se añadió Icono. No se modificó código Java, contratos API ni scripts SQL. Se añadieron documentación de instalación/GitLab, contenedores y auxiliares de compilación/CI. Las explicaciones de código conservan comentarios originales y añaden una descripción por archivo.
