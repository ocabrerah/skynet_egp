# Cambios de la interfaz 1.1

## Cambios visuales acotados

frontend/src/styles/global.css: paleta tinta/papel/menta, tarjetas, acceso, filtros, botones y adaptación móvil. Conserva clases existentes para evitar rehacer formularios.

frontend/src/components/Layout.jsx: navegación clara, iconos, cierre del menú móvil mediante fondo y Escape, enlace para saltar al contenido. Mantiene comprobaciones de permisos.

frontend/src/components/Icono.jsx: iconos vectoriales de trazo uniforme sin nuevas dependencias.

frontend/src/paginas/Panel.jsx: cabecera de operación con datos del endpoint existente y enlace a la agenda. Conserva indicadores y consultas.

frontend/src/paginas/Login.jsx: composición visual y textos; cuentas de demostración solo en documentación. Mantiene autenticación.

frontend/vite.config.js: servidor de desarrollo y preview limitados a loopback.

## Sin cambios de negocio

No cambian clases Java, permisos, contratos API ni tablas SQL. Se conservaron versiones mayores de dependencias.

## Archivos de operación nuevos

compose.yaml, deploy, .env.example, scripts de compilación Linux/Windows e integración y .gitlab-ci.yml. El repositorio puede construir los ejecutables y una instalación local sin guardar datos reales en Git.

## Documentos

Manuales de usuario, instalación y GitLab actualizados con capturas de la versión entregada. El informe distingue pruebas ejecutadas de configuraciones todavía no ejecutadas remotamente.
