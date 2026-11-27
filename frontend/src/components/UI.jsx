import { colorEstado } from '../utils/formato.js';

/* =========================== Etiquetas de estado =========================== */
export function EstadoBadge({ estado }) {
  const c = colorEstado(estado);
  return (
    <span className="badge" style={{ color: c.texto, background: c.fondo }}>
      <i className="badge-punto" style={{ background: c.punto }} />
      {estado || 'Sin estado'}
    </span>
  );
}

export function Badge({ children, tono = 'neutro' }) {
  return <span className={`badge badge-${tono}`}>{children}</span>;
}

/* =========================== Indicadores de carga =========================== */
export function Cargando({ texto = 'Cargando informacion...' }) {
  return (
    <div className="cargando">
      <span className="spinner" />
      <span>{texto}</span>
    </div>
  );
}

export function Vacio({ titulo = 'Sin resultados', mensaje, accion }) {
  return (
    <div className="vacio">
      <div className="vacio-icono">∅</div>
      <h4>{titulo}</h4>
      {mensaje && <p>{mensaje}</p>}
      {accion}
    </div>
  );
}

/* =========================== Tarjeta de indicador =========================== */
export function Tarjeta({ titulo, valor, detalle, color = '#0f4c81', icono }) {
  return (
    <div className="tarjeta" style={{ borderTopColor: color }}>
      <div className="tarjeta-cabecera">
        <span className="tarjeta-titulo">{titulo}</span>
        {icono && <span className="tarjeta-icono" style={{ color }}>{icono}</span>}
      </div>
      <div className="tarjeta-valor">{valor}</div>
      {detalle && <div className="tarjeta-detalle">{detalle}</div>}
    </div>
  );
}

/* =========================== Modal =========================== */
export function Modal({ abierto, titulo, subtitulo, onCerrar, children, pie, ancho = 560 }) {
  if (!abierto) return null;
  return (
    <div className="modal-fondo" onMouseDown={(e) => e.target === e.currentTarget && onCerrar?.()}>
      <div className="modal" style={{ maxWidth: ancho }} role="dialog" aria-modal="true" aria-label={titulo}>
        <header className="modal-cabecera">
          <div>
            <h3>{titulo}</h3>
            {subtitulo && <p>{subtitulo}</p>}
          </div>
          <button type="button" className="btn-icono" onClick={onCerrar} aria-label="Cerrar">×</button>
        </header>
        <div className="modal-cuerpo">{children}</div>
        {pie && <footer className="modal-pie">{pie}</footer>}
      </div>
    </div>
  );
}

/* =========================== Confirmacion =========================== */
export function Confirmar({ abierto, titulo = 'Confirmar accion', mensaje, onConfirmar, onCancelar, textoBoton = 'Confirmar', peligro }) {
  return (
    <Modal
      abierto={abierto}
      titulo={titulo}
      onCerrar={onCancelar}
      ancho={440}
      pie={
        <>
          <button type="button" className="btn btn-secundario" onClick={onCancelar}>
            Cancelar
          </button>
          <button type="button" className={`btn ${peligro ? 'btn-peligro' : 'btn-primario'}`} onClick={onConfirmar}>
            {textoBoton}
          </button>
        </>
      }
    >
      <p className="texto-confirmar">{mensaje}</p>
    </Modal>
  );
}

/* =========================== Paginacion =========================== */
export function Paginacion({ pagina, totalPaginas, totalElementos, onChange }) {
  if (!totalPaginas) return null;
  return (
    <div className="paginacion">
      <span className="paginacion-info">
        {totalElementos} registro{totalElementos === 1 ? '' : 's'} · pagina {pagina + 1} de {totalPaginas}
      </span>
      <div className="paginacion-botones">
        <button type="button" className="btn btn-mini" disabled={pagina <= 0} onClick={() => onChange(pagina - 1)}>
          Anterior
        </button>
        <button
          type="button"
          className="btn btn-mini"
          disabled={pagina + 1 >= totalPaginas}
          onClick={() => onChange(pagina + 1)}
        >
          Siguiente
        </button>
      </div>
    </div>
  );
}

/* =========================== Encabezado de pagina =========================== */
export function TituloPagina({ titulo, descripcion, requisito, acciones }) {
  return (
    <div className="titulo-pagina">
      <div>
        <h1>{titulo}</h1>
        {descripcion && <p>{descripcion}</p>}
        {requisito && <span className="chip-requisito">{requisito}</span>}
      </div>
      {acciones && <div className="titulo-acciones">{acciones}</div>}
    </div>
  );
}

/* =========================== Campo de formulario =========================== */
export function Campo({ etiqueta, requerido, error, ayuda, children }) {
  return (
    <label className={`campo ${error ? 'campo-error' : ''}`}>
      <span className="campo-etiqueta">
        {etiqueta}
        {requerido && <b aria-hidden="true"> *</b>}
      </span>
      {children}
      {error && <span className="campo-mensaje">{error}</span>}
      {!error && ayuda && <span className="campo-ayuda">{ayuda}</span>}
    </label>
  );
}
