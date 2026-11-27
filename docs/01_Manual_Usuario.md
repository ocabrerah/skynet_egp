# Manual de usuario

SkyNet S.A. — Gestión de clientes y visitas técnicas. Edición de interfaz 1.1, noviembre de 2026.

## 1. Antes de empezar

La aplicación permite registrar clientes, organizar visitas, asignar técnicos, marcar el ingreso y el egreso, adjuntar evidencias y consultar reportes. Las opciones visibles dependen de los permisos de su cuenta, no solo del nombre de su rol. Una opción que no aparece debe solicitarse al administrador.

Abra la dirección indicada por soporte. En la instalación local descrita en este manual es http://localhost:5173. No utilice las credenciales de demostración en una instalación pública.

## 2. Acceder y cerrar sesión

Escriba su usuario y contraseña y pulse **Entrar al sistema**. El botón **Ver** permite comprobar temporalmente la contraseña; **Ocultar** vuelve a cubrirla. Si el acceso falla, revise los datos antes de volver a intentar. Pida al administrador ayuda para restablecer una contraseña olvidada.

![Pantalla de acceso de la versión 1.1](img/login.png)

| Rol de demostración | Usuario | Contraseña |
|---|---|---|
| Administrador | admin | Admin2026! |
| Supervisor | supervisor | Super2026! |
| Técnico | tecnico1 | Tecnico2026! |

Cambie las contraseñas desde **Mi perfil** antes del uso real. Estas cuentas se crean con el archivo de datos iniciales; no se muestran en la pantalla de acceso.

Para salir, abra **Cerrar sesión** en la parte inferior del menú y confirme. No basta con cerrar una pestaña en un equipo compartido.

## 3. Orientarse en la interfaz

El menú lateral reúne los módulos disponibles. La opción activa se muestra en negro; el contenido central utiliza tarjetas blancas, botones de trazo suave y estados con texto y color. La barra superior muestra la cuenta y su rol. La cabecera negra del tablero contiene un acceso real a la agenda, no una acción decorativa.

En el celular pulse el botón de tres líneas para abrir el menú. Puede cerrarlo seleccionando una opción, tocando el fondo exterior o pulsando Escape en un teclado. Las tablas anchas se desplazan horizontalmente para no ocultar sus botones. Los controles de fecha mantienen su funcionamiento habitual.

![Tablero con datos reales de la base de demostración](img/panel.png)

![Navegación móvil](img/menu-movil.png)

## 4. Consultar el tablero

Entre a **Tablero**. Cambie las fechas inicial y final para consultar otro periodo; utilice **Actualizar** para repetir la consulta. Las tarjetas muestran visitas del periodo, pendientes, en curso, finalizadas, visitas de hoy y clientes activos. Los gráficos reflejan visitas por día, distribución por estado y productividad por técnico.

Los contadores de **hoy** y **mes** son indicadores del calendario actual; no deben interpretarse como equivalentes al total del rango. Si no existen registros para esas fechas, ver cero es normal. Los datos iniciales contienen fechas de ejemplo: planifique visitas actuales si desea demostrar el flujo del día.

## 5. Clientes: registrar, buscar y mantener

1. Abra **Clientes** y use la búsqueda o el filtro de estado para localizar registros.
2. Pulse **Nuevo cliente**.
3. Complete nombre o razón social, NIT, tipo y datos de contacto. Los campos marcados con asterisco son obligatorios.
4. Añada dirección y coordenadas cuando conozca la ubicación.
5. Pulse **Guardar**. Si un campo es inválido, corríjalo según el mensaje; no cierre el formulario hasta confirmar el resultado.

![Listado de clientes](img/clientes.png)

![Formulario de cliente](img/cliente-formulario.png)

Use **Editar** para modificar un cliente y **Dar de baja** para desactivarlo. La baja es lógica: conserva el historial. El botón **Mapa** permite consultar ubicaciones; sin llave de Google se usa una representación de referencia identificada como demostración, no cartografía real.

Registre un correo válido si desea enviar reportes al cliente. El correo no se envía realmente cuando el servicio está configurado en modo simulado.

## 6. Visitas: planificar y supervisar

1. Abra **Visitas** y pulse **Nueva visita**.
2. Seleccione cliente activo, técnico y tipo de visita.
3. Indique la fecha y la hora programadas y las instrucciones del trabajo.
4. Guarde y confirme que la visita aparece en el listado.
5. Use filtros por fecha, estado, cliente o técnico para localizarla.

![Listado de visitas](img/visitas.png)

Las acciones disponibles dependen de permisos y estado. Use **Ver** para consultar el detalle. La edición y la cancelación están limitadas por las reglas del servicio. Toda cancelación requiere un motivo; una visita finalizada no puede cancelarse ni volver a un estado anterior. No sustituya estas reglas editando directamente la base.

## 7. Técnico: ejecutar el trabajo del día

Entre a **Mis visitas**. Se muestran las visitas asignadas a su cuenta para la jornada correspondiente. Si la lista está vacía, solicite al supervisor una asignación para hoy; no significa que falte la base de datos.

![Mis visitas con la cuenta de técnico](img/mis-visitas.png)

Al llegar, use **Marcar ingreso** y confirme. El servicio registra la hora real; cuando el navegador lo permite puede incluir ubicación. No se permite marcar ingreso dos veces ni operar una visita ajena.

Después del ingreso, abra el detalle para adjuntar las evidencias del trabajo cuando la acción esté habilitada. El límite configurado es 5 MB por archivo. Las fotografías se almacenan fuera de la base; el mantenimiento debe respaldar ambos elementos.

Al terminar, utilice **Marcar egreso**, describa el trabajo y confirme. No puede registrar egreso sin ingreso. El cierre cambia la visita a finalizada y permite consultar su constancia. Si pierde conexión, compruebe primero el estado al regresar antes de repetir una marcación.

## 8. Generar reportes

En **Reportes** seleccione el rango, el estado o el técnico y descargue el listado de visitas en **PDF** o **Excel**. En el mismo bloque puede exportar clientes. Para el reporte individual localice la visita en la tabla de últimas visitas y pulse **PDF** en su fila. El botón **Enviar por correo** aparece para visitas finalizadas cuando su cuenta tiene permiso de exportación; usa los datos del cliente y la configuración del servidor.

![Pantalla de reportes](img/reportes.png)

Revise el mensaje después de enviar: **simulado** no significa que el destinatario haya recibido el correo. Para envío real se necesita SMTP configurado y una prueba externa. No reenvíe repetidamente si aparece un fallo sin comprobar el resultado con soporte.

## 9. Administración y perfil

**Usuarios:** crear cuentas, asignar roles, editar o dar de baja y restablecer claves. No comparta usuarios entre personas; las acciones quedan atribuidas a la cuenta.

**Catálogos:** mantener tipos de cliente, tipos de visita y estados. Evite desactivar valores que necesita la operación.

**Parámetros:** ajustar datos de la empresa, plantilla de correo y llave del mapa. Guarde cada cambio y compruebe su efecto en un reporte posterior. La llave de Google Maps debe restringirse por dominio en Google Cloud.

**Auditoría:** consultar bitácoras de accesos y operaciones, aplicando los filtros disponibles. La ausencia de un permiso no debe resolverse mostrando botones ocultos.

**Mi perfil:** consultar datos de la cuenta y cambiar la contraseña usando la actual y la nueva. Use una clave personal y no copie las claves iniciales.

## 10. Preguntas frecuentes

| Situación | Qué hacer |
|---|---|
| No aparece un módulo | Consultar permisos con el administrador. |
| No aparecen visitas de hoy | Revisar fecha y técnico de la asignación. |
| No se permite egreso | Confirmar ingreso previo y estado en curso. |
| El mapa es una cuadrícula | Configurar llave de Google Maps en Parámetros. |
| El correo está simulado | Configurar SMTP y realizar una prueba real. |
| Una tabla no cabe en el celular | Desplazar horizontalmente el contenedor de tabla. |
| La sesión venció | Iniciar sesión nuevamente; no repetir cambios a ciegas. |

Marque los tiempos en el momento real, describa los trabajos con claridad y cierre sesión en equipos compartidos. La herramienta conserva la trazabilidad; no reemplaza la coordinación con el supervisor.
