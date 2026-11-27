-- =====================================================================
-- PROYECTO EGP - SKYNET S.A.
-- Base de datos: PostgreSQL 14+  |  Esquema por microservicio
-- Ejecutar con:  psql -U postgres -d skynet_egp -f 01_schema.sql
-- =====================================================================
-- NOTA: los DROP permiten reinicializar el entorno de desarrollo.
--       En produccion, ejecute solo la parte CREATE.
DROP SCHEMA IF EXISTS vis CASCADE;
DROP SCHEMA IF EXISTS cli CASCADE;
DROP SCHEMA IF EXISTS seg CASCADE;

CREATE SCHEMA seg;   -- ms-seguridad  (usuarios, roles, bitacoras, parametros)
CREATE SCHEMA cli;   -- ms-clientes   (clientes y catalogos de cliente)
CREATE SCHEMA vis;   -- ms-visitas    (visitas, registros, evidencias)

-- =====================================================================
-- ESQUEMA seg
-- =====================================================================
CREATE TABLE seg.rol (
    id           BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(50)  NOT NULL UNIQUE,
    descripcion  VARCHAR(200),
    activo       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE seg.permiso (
    id           BIGSERIAL PRIMARY KEY,
    codigo       VARCHAR(60)  NOT NULL UNIQUE,
    descripcion  VARCHAR(200)
);

CREATE TABLE seg.rol_permiso (
    rol_id       BIGINT NOT NULL REFERENCES seg.rol(id) ON DELETE CASCADE,
    permiso_id   BIGINT NOT NULL REFERENCES seg.permiso(id) ON DELETE CASCADE,
    PRIMARY KEY (rol_id, permiso_id)
);

CREATE TABLE seg.usuario (
    id                    BIGSERIAL PRIMARY KEY,
    nombre                VARCHAR(120) NOT NULL,
    email                 VARCHAR(120) NOT NULL UNIQUE,
    username              VARCHAR(50)  NOT NULL UNIQUE,
    password_hash         VARCHAR(100) NOT NULL,
    rol_id                BIGINT       NOT NULL REFERENCES seg.rol(id),
    supervisor_id         BIGINT       REFERENCES seg.usuario(id),
    activo                BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion        TIMESTAMP    NOT NULL DEFAULT NOW(),
    ultimo_acceso         TIMESTAMP,
    debe_cambiar_password BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_usuario_rol ON seg.usuario(rol_id);
CREATE INDEX idx_usuario_supervisor ON seg.usuario(supervisor_id);

CREATE TABLE seg.bitacora_login (
    id           BIGSERIAL PRIMARY KEY,
    usuario_id   BIGINT,
    username     VARCHAR(50) NOT NULL,
    rol          VARCHAR(50),
    ip           VARCHAR(45),
    fecha_hora   TIMESTAMP   NOT NULL DEFAULT NOW(),
    exitoso      BOOLEAN     NOT NULL,
    detalle      VARCHAR(200)
);
CREATE INDEX idx_bitacora_login_fecha ON seg.bitacora_login(fecha_hora DESC);
CREATE INDEX idx_bitacora_login_usuario ON seg.bitacora_login(usuario_id);

CREATE TABLE seg.bitacora_auditoria (
    id              BIGSERIAL PRIMARY KEY,
    usuario_id      BIGINT,
    usuario_nombre  VARCHAR(120),
    accion          VARCHAR(30) NOT NULL,
    entidad         VARCHAR(50) NOT NULL,
    entidad_id      BIGINT,
    detalle         TEXT,
    fecha_hora      TIMESTAMP   NOT NULL DEFAULT NOW(),
    ip              VARCHAR(45)
);
CREATE INDEX idx_auditoria_fecha ON seg.bitacora_auditoria(fecha_hora DESC);
CREATE INDEX idx_auditoria_entidad ON seg.bitacora_auditoria(entidad, entidad_id);
CREATE INDEX idx_auditoria_usuario ON seg.bitacora_auditoria(usuario_id);

CREATE TABLE seg.parametro_sistema (
    id              BIGSERIAL PRIMARY KEY,
    clave           VARCHAR(60) NOT NULL UNIQUE,
    valor           TEXT,
    descripcion     VARCHAR(200),
    actualizado_en  TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- ESQUEMA cli
-- =====================================================================
CREATE TABLE cli.tipo_cliente (
    id      BIGSERIAL PRIMARY KEY,
    nombre  VARCHAR(60) NOT NULL UNIQUE,
    activo  BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE cli.cliente (
    id                 BIGSERIAL PRIMARY KEY,
    nombre_razon_social VARCHAR(150) NOT NULL,
    nit                VARCHAR(20)  NOT NULL UNIQUE,
    direccion          VARCHAR(250),
    telefono           VARCHAR(25),
    email              VARCHAR(120),
    latitud            NUMERIC(9,6) NOT NULL,
    longitud           NUMERIC(9,6) NOT NULL,
    tipo_cliente_id    BIGINT       NOT NULL REFERENCES cli.tipo_cliente(id),
    departamento       VARCHAR(60),
    municipio          VARCHAR(60),
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion     TIMESTAMP    NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_cliente_latitud  CHECK (latitud  BETWEEN -90  AND 90),
    CONSTRAINT chk_cliente_longitud CHECK (longitud BETWEEN -180 AND 180)
);
CREATE INDEX idx_cliente_activo ON cli.cliente(activo);
CREATE INDEX idx_cliente_email ON cli.cliente(email);
CREATE INDEX idx_cliente_tipo ON cli.cliente(tipo_cliente_id);
CREATE INDEX idx_cliente_departamento ON cli.cliente(departamento);

-- =====================================================================
-- ESQUEMA vis
-- =====================================================================
CREATE TABLE vis.tipo_visita (
    id      BIGSERIAL PRIMARY KEY,
    nombre  VARCHAR(60) NOT NULL UNIQUE,
    activo  BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE vis.estado_visita (
    id      BIGSERIAL PRIMARY KEY,
    nombre  VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE vis.visita (
    id                  BIGSERIAL PRIMARY KEY,
    cliente_id          BIGINT      NOT NULL,
    tecnico_id          BIGINT      NOT NULL,
    supervisor_id       BIGINT,
    tipo_visita_id      BIGINT      NOT NULL REFERENCES vis.tipo_visita(id),
    estado_id           BIGINT      NOT NULL REFERENCES vis.estado_visita(id),
    fecha_programada    TIMESTAMP   NOT NULL,
    observaciones       TEXT,
    fecha_creacion      TIMESTAMP   NOT NULL DEFAULT NOW(),
    fecha_actualizacion TIMESTAMP   NOT NULL DEFAULT NOW(),
    reporte_generado    BOOLEAN     NOT NULL DEFAULT FALSE,
    reporte_enviado     BOOLEAN     NOT NULL DEFAULT FALSE,
    reporte_fecha       TIMESTAMP,
    motivo_cancelacion  VARCHAR(250)
);
CREATE INDEX idx_visita_fecha ON vis.visita(fecha_programada);
CREATE INDEX idx_visita_tecnico ON vis.visita(tecnico_id);
CREATE INDEX idx_visita_estado ON vis.visita(estado_id);
CREATE INDEX idx_visita_cliente ON vis.visita(cliente_id);
CREATE INDEX idx_visita_tecnico_fecha ON vis.visita(tecnico_id, fecha_programada);

CREATE TABLE vis.registro_visita (
    id                  BIGSERIAL PRIMARY KEY,
    visita_id           BIGINT NOT NULL UNIQUE REFERENCES vis.visita(id) ON DELETE CASCADE,
    ingreso_fecha_hora  TIMESTAMP,
    ingreso_lat         NUMERIC(9,6),
    ingreso_lng         NUMERIC(9,6),
    egreso_fecha_hora   TIMESTAMP,
    egreso_lat          NUMERIC(9,6),
    egreso_lng          NUMERIC(9,6),
    comentario          TEXT
);

CREATE TABLE vis.evidencia (
    id                BIGSERIAL PRIMARY KEY,
    visita_id         BIGINT      NOT NULL REFERENCES vis.visita(id) ON DELETE CASCADE,
    tipo              VARCHAR(20) NOT NULL,
    url_o_comentario  TEXT,
    nombre_archivo    VARCHAR(200),
    fecha_hora        TIMESTAMP   NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_evidencia_visita ON vis.evidencia(visita_id);
