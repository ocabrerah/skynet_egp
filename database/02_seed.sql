-- =====================================================================
-- PROYECTO EGP - SKYNET S.A.  |  Datos iniciales y de prueba
-- Contrasenas (BCrypt): Admin2026! / Super2026! / Tecnico2026!
-- =====================================================================

-- ------------------------- Roles -------------------------
INSERT INTO seg.rol (id, nombre, descripcion, activo) VALUES
 (1, 'ADMINISTRADOR', 'Acceso total: usuarios, catalogos, parametros, reportes y auditoria', TRUE),
 (2, 'SUPERVISOR',    'Planifica visitas, consulta tablero y reportes de su equipo',           TRUE),
 (3, 'TECNICO',       'Consulta sus visitas del dia, registra ingreso/egreso y reporte',       TRUE);

-- ------------------------- Permisos -------------------------
INSERT INTO seg.permiso (id, codigo, descripcion) VALUES
 (1,  'USUARIO_VER',         'Consultar usuarios'),
 (2,  'USUARIO_GESTIONAR',   'Crear, editar y desactivar usuarios'),
 (3,  'ROL_VER',             'Consultar roles'),
 (4,  'CLIENTE_VER',         'Consultar clientes'),
 (5,  'CLIENTE_CREAR',       'Crear clientes'),
 (6,  'CLIENTE_EDITAR',      'Editar clientes'),
 (7,  'CLIENTE_ELIMINAR',    'Dar de baja logica a clientes'),
 (8,  'CATALOGO_VER',        'Consultar catalogos'),
 (9,  'CATALOGO_GESTIONAR',  'Administrar catalogos'),
 (10, 'VISITA_VER_TODAS',    'Consultar todas las visitas'),
 (11, 'VISITA_CREAR',        'Planificar visitas'),
 (12, 'VISITA_EDITAR',       'Modificar visitas'),
 (13, 'VISITA_CANCELAR',     'Cancelar visitas'),
 (14, 'VISITA_EJECUTAR',     'Registrar ingreso, egreso y evidencias'),
 (15, 'DASHBOARD_VER',       'Consultar tablero de control'),
 (16, 'REPORTE_VER',         'Consultar y generar reportes'),
 (17, 'REPORTE_EXPORTAR',    'Exportar reportes a PDF y Excel'),
 (18, 'AUDITORIA_VER',       'Consultar bitacoras'),
 (19, 'PARAMETRO_VER',       'Consultar parametros del sistema'),
 (20, 'PARAMETRO_GESTIONAR', 'Modificar parametros del sistema');

-- ------------------------- Rol - Permiso -------------------------
-- ADMINISTRADOR: todos
INSERT INTO seg.rol_permiso (rol_id, permiso_id)
SELECT 1, id FROM seg.permiso;

-- SUPERVISOR
INSERT INTO seg.rol_permiso (rol_id, permiso_id) VALUES
 (2,1),(2,4),(2,5),(2,6),(2,8),(2,10),(2,11),(2,12),(2,13),
 (2,15),(2,16),(2,17),(2,19);

-- TECNICO
INSERT INTO seg.rol_permiso (rol_id, permiso_id) VALUES
 (3,4),(3,14),(3,16);

-- ------------------------- Usuarios -------------------------
INSERT INTO seg.usuario (id, nombre, email, username, password_hash, rol_id, supervisor_id, activo, fecha_creacion, debe_cambiar_password) VALUES
 (1, 'Omar Enrique Cabrera', 'admin@skynet.com.gt',      'admin',      '$2b$10$TyL4oOuqwqmzVhnaVp8lveUClV0XHngzKDbuRDMRyQFG32x0rVQfO', 1, NULL, TRUE, NOW(), FALSE),
 (2, 'Karla Méndez Ruiz',    'supervisor@skynet.com.gt', 'supervisor', '$2b$10$w6Vwh3rrEgeZWI4NhBphWOfQs.M9ub3FVX9BIvBcTs9o0U1mGvGZ.', 2, NULL, TRUE, NOW(), FALSE),
 (3, 'Juan Pablo Ixchop',    'tecnico1@skynet.com.gt',   'tecnico1',   '$2b$10$Y2nl0BldsNyFRMAcsRe8l.TR2DHQr.m.wVaef91CUiSUCEVeH73lq', 3, 2,    TRUE, NOW(), FALSE),
 (4, 'María José Aguilar',   'tecnico2@skynet.com.gt',   'tecnico2',   '$2b$10$Y2nl0BldsNyFRMAcsRe8l.TR2DHQr.m.wVaef91CUiSUCEVeH73lq', 3, 2,    TRUE, NOW(), FALSE),
 (5, 'Carlos Estuardo Lima', 'tecnico3@skynet.com.gt',   'tecnico3',   '$2b$10$Y2nl0BldsNyFRMAcsRe8l.TR2DHQr.m.wVaef91CUiSUCEVeH73lq', 3, 2,    FALSE,NOW(), FALSE);

-- ------------------------- Parametros -------------------------
INSERT INTO seg.parametro_sistema (clave, valor, descripcion) VALUES
 ('empresa_nombre',   'SkyNet S.A.', 'Nombre comercial que aparece en reportes'),
 ('empresa_direccion','5a. Avenida 12-34, Zona 4, Ciudad de Guatemala', 'Direccion en encabezados'),
 ('empresa_telefono', '+502 2222-3344', 'Telefono de contacto'),
 ('correo_remitente', 'reportes@skynet.com.gt', 'Remitente de los reportes automaticos'),
 ('horario_inicio',   '08:00', 'Inicio de la jornada laboral (RF-13)'),
 ('horario_fin',      '17:00', 'Fin de la jornada laboral (RF-13)'),
 ('dias_laborales',   'LUN,MAR,MIE,JUE,VIE', 'Dias laborales configurados'),
 ('zona_horaria',     'America/Guatemala', 'Zona horaria del sistema'),
 ('google_maps_api_key', '', 'API key de Google Maps (RF-06). Vacia = modo demostracion'),
 ('plantilla_correo_visita',
$html$<div style="font-family:Arial,Helvetica,sans-serif;color:#1f2937;max-width:600px">
  <h2 style="color:#0f4c81;margin-bottom:4px">Reporte de visita tecnica</h2>
  <p style="margin-top:0;color:#6b7280">{{empresa}}</p>
  <p>Estimado(a) <strong>{{cliente}}</strong>:</p>
  <p>Le informamos que la visita tecnica programada para el <strong>{{fecha}}</strong>
     fue atendida por <strong>{{tecnico}}</strong> en horario {{hora_ingreso}} - {{hora_egreso}}.</p>
  <p><strong>Tipo de visita:</strong> {{tipo_visita}}<br/>
     <strong>Direccion:</strong> {{direccion}}</p>
  <p><strong>Detalle del servicio:</strong><br/>{{observaciones}}</p>
  <p>Adjuntamos el reporte en formato PDF para su archivo.</p>
  <p style="margin-top:24px">Atentamente,<br/><strong>{{empresa}}</strong><br/>{{telefono}}</p>
</div>$html$, 'Plantilla HTML del correo de reporte (RF-11)');

-- ------------------------- Catalogos -------------------------
INSERT INTO cli.tipo_cliente (id, nombre, activo) VALUES
 (1,'Corporativo',TRUE),(2,'Comercial',TRUE),(3,'Residencial',TRUE),(4,'Industrial',TRUE);

INSERT INTO vis.tipo_visita (id, nombre, activo) VALUES
 (1,'Mantenimiento preventivo',TRUE),(2,'Mantenimiento correctivo',TRUE),
 (3,'Instalacion',TRUE),(4,'Consultoria',TRUE);

INSERT INTO vis.estado_visita (id, nombre) VALUES
 (1,'Pendiente'),(2,'En curso'),(3,'Finalizada'),(4,'Cancelada');

-- ------------------------- Clientes -------------------------
INSERT INTO cli.cliente (id, nombre_razon_social, nit, direccion, telefono, email, latitud, longitud, tipo_cliente_id, departamento, municipio, activo) VALUES
 (1,'Grupo Financiero del Valle, S.A.','1234567-8','6a. Avenida 9-20, Zona 9, Ciudad de Guatemala','2220-1122','contacto@gfvalle.com.gt',14.606100,-90.518700,1,'Guatemala','Guatemala',TRUE),
 (2,'Comercial La Bendición','8765432-1','4a. Calle 15-40, Zona 1, Quetzaltenango','7761-3344','compras@labendicion.com.gt',14.834700,-91.518300,2,'Quetzaltenango','Quetzaltenango',TRUE),
 (3,'Textiles del Sur, S.A.','5566778-9','Km. 62 Carretera a Escuintla, Escuintla','7888-2211','planta@textilesdelsur.com',14.305000,-90.785000,4,'Escuintla','Escuintla',TRUE),
 (4,'Hotel Casa Santo Domingo','4455667-2','3a. Calle Oriente 28, Antigua Guatemala','7832-0140','reservas@casasanto.com.gt',14.556700,-90.733300,1,'Sacatepéquez','Antigua Guatemala',TRUE),
 (5,'Cooperativa Agrícola de Cobán','3344556-4','1a. Calle 4-10, Zona 2, Cobán','7952-1177','admin@coopcoban.com.gt',15.470000,-90.370000,4,'Alta Verapaz','Cobán',TRUE),
 (6,'Supermercados del Atlántico','2233445-6','11 Calle 12-05, Puerto Barrios','7948-5566','gerencia@superatlantico.com',15.727800,-88.594400,2,'Izabal','Puerto Barrios',TRUE),
 (7,'Clínica Integral Mazateca','1122334-8','5a. Avenida 8-30, Mazatenango','7872-9900','recepcion@clinimaz.com',14.533300,-91.500000,1,'Suchitepéquez','Mazatenango',TRUE),
 (8,'Constructora Chiquimula','9988776-5','Km. 2 Carretera a Esquipulas, Chiquimula','7942-3311','proyectos@constchiqui.com',14.800000,-89.545000,4,'Chiquimula','Chiquimula',TRUE),
 (9,'Distribuidora Huehueteca','8877665-3','3a. Calle 6-15, Zona 1, Huehuetenango','7764-8822','ventas@distrihuehue.com',15.319700,-91.470800,2,'Huehuetenango','Huehuetenango',TRUE),
 (10,'Bodegas Zacapa','7766554-1','Km. 1 Carretera al Atlántico, Zacapa','7941-6677','logistica@bodegaszacapa.com',14.970000,-89.528600,4,'Zacapa','Zacapa',FALSE);

-- ------------------------- Visitas -------------------------
INSERT INTO vis.visita (id, cliente_id, tecnico_id, supervisor_id, tipo_visita_id, estado_id, fecha_programada, observaciones, fecha_creacion, fecha_actualizacion, reporte_generado, reporte_enviado, reporte_fecha) VALUES
 (1, 1, 3, 2, 1, 3, CURRENT_DATE - 6 + TIME '09:00', 'Revision de servidores y respaldos.', NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 6 + TIME '11:00'),
 (2, 2, 4, 2, 2, 3, CURRENT_DATE - 6 + TIME '14:00', 'Cambio de switch de red.',           NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 6 + TIME '16:00'),
 (3, 3, 3, 2, 1, 3, CURRENT_DATE - 5 + TIME '08:30', 'Mantenimiento preventivo de planta.',NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 5 + TIME '10:30'),
 (4, 4, 4, 2, 3, 3, CURRENT_DATE - 5 + TIME '15:00', 'Instalacion de access point.',       NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 5 + TIME '17:00'),
 (5, 5, 3, 2, 1, 3, CURRENT_DATE - 4 + TIME '09:00', 'Limpieza de equipos de red.',        NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 4 + TIME '11:00'),
 (6, 6, 4, 2, 2, 4, CURRENT_DATE - 4 + TIME '13:00', 'Cancelada por el cliente.',          NOW(), NOW(), FALSE, FALSE, NULL),
 (7, 7, 3, 2, 2, 3, CURRENT_DATE - 3 + TIME '10:00', 'Reparacion de impresora fiscal.',    NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 3 + TIME '12:00'),
 (8, 8, 4, 2, 1, 3, CURRENT_DATE - 3 + TIME '14:00', 'Revision de cableado estructurado.', NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 3 + TIME '16:30'),
 (9, 9, 3, 2, 1, 3, CURRENT_DATE - 2 + TIME '09:30', 'Configuracion de firewall.',         NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 2 + TIME '11:30'),
 (10,1, 4, 2, 4, 3, CURRENT_DATE - 2 + TIME '15:00', 'Asesoria de migracion a la nube.',   NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 2 + TIME '17:00'),
 (11,2, 3, 2, 1, 3, CURRENT_DATE - 1 + TIME '08:00', 'Mantenimiento de UPS.',              NOW(), NOW(), TRUE,  TRUE,  CURRENT_DATE - 1 + TIME '10:00'),
 (12,3, 4, 2, 2, 1, CURRENT_DATE - 1 + TIME '16:00', 'Pendiente de reprogramacion.',       NOW(), NOW(), FALSE, FALSE, NULL),
 (13,4, 3, 2, 3, 2, CURRENT_DATE     + TIME '08:00', 'Instalacion de camaras IP.',         NOW(), NOW(), FALSE, FALSE, NULL),
 (14,5, 3, 2, 1, 1, CURRENT_DATE     + TIME '11:00', 'Revision de equipo de computo.',     NOW(), NOW(), FALSE, FALSE, NULL),
 (15,6, 4, 2, 2, 1, CURRENT_DATE     + TIME '14:00', 'Soporte a punto de venta.',          NOW(), NOW(), FALSE, FALSE, NULL),
 (16,7, 3, 2, 4, 1, CURRENT_DATE     + TIME '16:00', 'Consultoria de infraestructura.',    NOW(), NOW(), FALSE, FALSE, NULL),
 (17,8, 4, 2, 1, 1, CURRENT_DATE + 1 + TIME '09:00', 'Visita programada manana.',          NOW(), NOW(), FALSE, FALSE, NULL);

-- Registros de ingreso/egreso de visitas finalizadas
INSERT INTO vis.registro_visita (visita_id, ingreso_fecha_hora, ingreso_lat, ingreso_lng, egreso_fecha_hora, egreso_lat, egreso_lng, comentario) VALUES
 (1, CURRENT_DATE - 6 + TIME '08:58', 14.606100,-90.518700, CURRENT_DATE - 6 + TIME '10:55', 14.606150,-90.518650, 'Servidores actualizados, respaldos verificados.'),
 (2, CURRENT_DATE - 6 + TIME '13:55', 14.834700,-91.518300, CURRENT_DATE - 6 + TIME '15:50', 14.834720,-91.518280, 'Switch sustituido y configurado.'),
 (3, CURRENT_DATE - 5 + TIME '08:25', 14.305000,-90.785000, CURRENT_DATE - 5 + TIME '10:20', 14.305010,-90.785010, 'Mantenimiento completo a 12 equipos.'),
 (4, CURRENT_DATE - 5 + TIME '14:58', 14.556700,-90.733300, CURRENT_DATE - 5 + TIME '16:50', 14.556690,-90.733310, 'Access point instalado y probado.'),
 (5, CURRENT_DATE - 4 + TIME '09:05', 15.470000,-90.370000, CURRENT_DATE - 4 + TIME '10:50', 15.470010,-90.370010, 'Limpieza y actualizacion de firmware.'),
 (7, CURRENT_DATE - 3 + TIME '09:55', 14.533300,-91.500000, CURRENT_DATE - 3 + TIME '11:45', 14.533310,-91.500010, 'Impresora reparada, prueba de impresion OK.'),
 (8, CURRENT_DATE - 3 + TIME '13:58', 14.800000,-89.545000, CURRENT_DATE - 3 + TIME '16:20', 14.800020,-89.545020, 'Cableado certificado en 3 areas.'),
 (9, CURRENT_DATE - 2 + TIME '09:28', 15.319700,-91.470800, CURRENT_DATE - 2 + TIME '11:25', 15.319710,-91.470790, 'Firewall configurado con reglas nuevas.'),
 (10,CURRENT_DATE - 2 + TIME '14:55', 14.606100,-90.518700, CURRENT_DATE - 2 + TIME '16:55', 14.606090,-90.518710, 'Plan de migracion entregado.'),
 (11,CURRENT_DATE - 1 + TIME '07:58', 14.834700,-91.518300, CURRENT_DATE - 1 + TIME '09:50', 14.834690,-91.518290, 'UPS con baterias nuevas.'),
 (13,CURRENT_DATE + TIME '07:55', 14.556700,-90.733300, NULL, NULL, NULL, NULL);

-- Evidencias
INSERT INTO vis.evidencia (visita_id, tipo, url_o_comentario, nombre_archivo, fecha_hora) VALUES
 (1,'COMENTARIO','Respaldo verificado y documentado en bitacora interna.',NULL,CURRENT_DATE - 6 + TIME '10:40'),
 (3,'URL','https://drive.google.com/file/d/evidencia-planta-ejemplo',NULL,CURRENT_DATE - 5 + TIME '10:10'),
 (8,'COMENTARIO','Certificacion de cableado entregada al cliente.',NULL,CURRENT_DATE - 3 + TIME '16:10');

-- ------------------------- Bitacoras de ejemplo -------------------------
INSERT INTO seg.bitacora_login (usuario_id, username, rol, ip, fecha_hora, exitoso, detalle) VALUES
 (1,'admin','ADMINISTRADOR','192.168.1.10', NOW() - INTERVAL '2 days', TRUE, 'Inicio de sesion correcto'),
 (2,'supervisor','SUPERVISOR','192.168.1.25', NOW() - INTERVAL '1 day', TRUE, 'Inicio de sesion correcto'),
 (3,'tecnico1','TECNICO','190.111.22.33', NOW() - INTERVAL '1 day', TRUE, 'Inicio de sesion correcto'),
 (NULL,'desconocido',NULL,'190.111.22.99', NOW() - INTERVAL '1 day', FALSE, 'Usuario o contrasena invalidos'),
 (3,'tecnico1','TECNICO','190.111.22.33', NOW() - INTERVAL '3 hours', TRUE, 'Inicio de sesion correcto');

INSERT INTO seg.bitacora_auditoria (usuario_id, usuario_nombre, accion, entidad, entidad_id, detalle, fecha_hora, ip) VALUES
 (2,'Karla Méndez Ruiz','CREAR','VISITA',13,'Visita planificada para Cliente 4 / tecnico Juan Pablo Ixchop', NOW() - INTERVAL '1 day', '192.168.1.25'),
 (3,'Juan Pablo Ixchop','INGRESO','VISITA',13,'Ingreso registrado con geolocalizacion', NOW() - INTERVAL '4 hours', '190.111.22.33'),
 (1,'Omar Enrique Cabrera','EDITAR','CLIENTE',2,'Actualizacion de telefono y correo', NOW() - INTERVAL '2 days', '192.168.1.10');

-- Ajuste de secuencias
SELECT setval(pg_get_serial_sequence('seg.rol','id'), (SELECT MAX(id) FROM seg.rol));
SELECT setval(pg_get_serial_sequence('seg.permiso','id'), (SELECT MAX(id) FROM seg.permiso));
SELECT setval(pg_get_serial_sequence('seg.usuario','id'), (SELECT MAX(id) FROM seg.usuario));
SELECT setval(pg_get_serial_sequence('cli.tipo_cliente','id'), (SELECT MAX(id) FROM cli.tipo_cliente));
SELECT setval(pg_get_serial_sequence('cli.cliente','id'), (SELECT MAX(id) FROM cli.cliente));
SELECT setval(pg_get_serial_sequence('vis.tipo_visita','id'), (SELECT MAX(id) FROM vis.tipo_visita));
SELECT setval(pg_get_serial_sequence('vis.estado_visita','id'), (SELECT MAX(id) FROM vis.estado_visita));
SELECT setval(pg_get_serial_sequence('vis.visita','id'), (SELECT MAX(id) FROM vis.visita));
SELECT setval(pg_get_serial_sequence('vis.registro_visita','id'), (SELECT MAX(id) FROM vis.registro_visita));
SELECT setval(pg_get_serial_sequence('vis.evidencia','id'), (SELECT MAX(id) FROM vis.evidencia));
