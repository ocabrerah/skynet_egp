import { useCallback, useEffect, useState } from 'react';
import { visitasApi } from '../api/servicios.js';
import { descargarArchivo, mensajeDeError } from '../api/client.js';
import { useToast } from '../components/Toast.jsx';
import { Campo, Cargando, EstadoBadge, Modal, TituloPagina, Vacio } from '../components/UI.jsx';
import Mapa from '../components/Mapa.jsx';
import { fechaHora, hora } from '../utils/formato.js';

/** Obtiene la ubicacion del tecnico con el GPS del dispositivo (RF-08). */
function obtenerUbicacion() {
  return new Promise((resolver, rechazar) => {
    if (!navigator.geolocation) {
      rechazar(new Error('Este dispositivo no permite obtener la ubicacion'));
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => resolver({ latitud: pos.coords.latitude, longitud: pos.coords.longitude }),
      () => rechazar(new Error('No fue posible obtener la ubicacion. Verifique los permisos del navegador')),
      { enableHighAccuracy: true, timeout: 12000, maximumAge: 0 },
    );
  });
}

/** Bandeja del tecnico: agenda del dia, marcacion de ingreso/egreso y evidencias. */
export default function MisVisitas() {
  const toast = useToast();
  const [visitas, setVisitas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [filtro, setFiltro] = useState('hoy');
  const [marcando, setMarcando] = useState(null);
  const [dialogo, setDialogo] = useState(null);
  const [comentario, setComentario] = useState('');
  const [trabajo, setTrabajo] = useState('');
  const [evidencias, setEvidencias] = useState([]);
  const [archivo, setArchivo] = useState(null);

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const hoy = new Date();
      const params = {};
      if (filtro === 'hoy') {
        const dos = (n) => String(n).padStart(2, '0');
        const iso = `${hoy.getFullYear()}-${dos(hoy.getMonth() + 1)}-${dos(hoy.getDate())}`;
        params.desde = iso;
        params.hasta = iso;
      }
      const lista = await visitasApi.misVisitas(params);
      setVisitas(lista || []);
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [filtro, toast]);

  useEffect(() => {
    document.title = 'Mis visitas | SkyNet S.A.';
    cargar();
  }, [cargar]);

  const marcar = async (visita, tipo) => {
    setMarcando(visita.id + tipo);
    try {
      const ubicacion = await obtenerUbicacion();
      const cuerpo = { ...ubicacion, comentario: tipo === 'egreso' ? trabajo || comentario || null : comentario || null };
      if (tipo === 'ingreso') await visitasApi.ingreso(visita.id, cuerpo);
      else await visitasApi.egreso(visita.id, cuerpo);
      toast.exito(tipo === 'ingreso' ? 'Ingreso registrado con su ubicacion' : 'Egreso registrado. Se generara el reporte.');
      setDialogo(null);
      setComentario('');
      setTrabajo('');
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setMarcando(null);
    }
  };

  const abrirEvidencias = (visita) => {
    setEvidencias(visita.evidencias || []);
    setComentario('');
    setArchivo(null);
    setDialogo({ tipo: 'evidencias', visita });
  };

  const agregarComentario = async () => {
    if (!comentario.trim()) return;
    try {
      const nueva = await visitasApi.evidenciaComentario(dialogo.visita.id, comentario.trim());
      setEvidencias((prev) => [...prev, nueva]);
      setComentario('');
      toast.exito('Comentario agregado');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const subirArchivo = async () => {
    if (!archivo) {
      toast.error('Seleccione una imagen de hasta 5 MB');
      return;
    }
    try {
      const nueva = await visitasApi.evidenciaArchivo(dialogo.visita.id, archivo);
      setEvidencias((prev) => [...prev, nueva]);
      setArchivo(null);
      toast.exito('Fotografia adjuntada a la visita');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const descargarPdf = async (visita) => {
    try {
      await descargarArchivo(`/reportes/visitas/${visita.id}/pdf`, `visita-${visita.id}.pdf`);
      toast.exito('Reporte descargado');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const pendientes = visitas.filter((v) => v.estado === 'Pendiente').length;
  const finalizadas = visitas.filter((v) => v.estado === 'Finalizada').length;

  return (
    <>
      <TituloPagina
        titulo="Mis visitas"
        descripcion="Registre su llegada al sitio, las evidencias del trabajo y la salida. El reporte se genera automaticamente."
        requisito="RF-08 · VISITA_EJECUTAR"
        acciones={
          <div className="segmentado">
            <button type="button" className={filtro === 'hoy' ? 'activo' : ''} onClick={() => setFiltro('hoy')}>Hoy</button>
            <button type="button" className={filtro === 'todas' ? 'activo' : ''} onClick={() => setFiltro('todas')}>Todas</button>
          </div>
        }
      />

      <div className="resumen-linea">
        <span><strong>{visitas.length}</strong> asignadas</span>
        <span><strong>{pendientes}</strong> pendientes</span>
        <span><strong>{finalizadas}</strong> finalizadas</span>
      </div>

      {cargando ? (
        <Cargando />
      ) : visitas.length === 0 ? (
        <Vacio titulo="Sin visitas asignadas" mensaje="No tiene visitas para el periodo consultado." />
      ) : (
        <div className="rejilla-visitas">
          {visitas.map((v) => (
            <article key={v.id} className="tarjeta-visita">
              <header>
                <div>
                  <span className="visita-hora">{hora(v.fechaProgramada)}</span>
                  <h3>{v.clienteNombre}</h3>
                </div>
                <EstadoBadge estado={v.estado} />
              </header>
              <div className="tarjeta-visita-cuerpo">
                <p><span>Tipo</span>{v.tipoVisita}</p>
                <p><span>Direccion</span>{v.clienteDireccion || 'Sin direccion'}</p>
                <p><span>Fecha</span>{fechaHora(v.fechaProgramada)}</p>
                {v.registro?.fechaIngreso && <p><span>Ingreso</span>{fechaHora(v.registro.fechaIngreso)}</p>}
                {v.registro?.fechaEgreso && <p><span>Egreso</span>{fechaHora(v.registro.fechaEgreso)}</p>}
                {v.observaciones && <p className="observacion">{v.observaciones}</p>}
              </div>
              <footer>
                {v.estado === 'Pendiente' && (
                  <button type="button" className="btn btn-primario" disabled={marcando === `${v.id}ingreso`} onClick={() => setDialogo({ tipo: 'ingreso', visita: v })}>
                    {marcando === `${v.id}ingreso` ? 'Registrando...' : 'Marcar ingreso'}
                  </button>
                )}
                {v.estado === 'En curso' && (
                  <>
                    <button type="button" className="btn btn-secundario" onClick={() => abrirEvidencias(v)}>Evidencias</button>
                    <button type="button" className="btn btn-exito" disabled={marcando === `${v.id}egreso`} onClick={() => setDialogo({ tipo: 'egreso', visita: v })}>
                      {marcando === `${v.id}egreso` ? 'Registrando...' : 'Marcar egreso'}
                    </button>
                  </>
                )}
                {v.estado === 'Finalizada' && (
                  <button type="button" className="btn btn-secundario" onClick={() => descargarPdf(v)}>Descargar reporte PDF</button>
                )}
              </footer>
            </article>
          ))}
        </div>
      )}

      <Modal
        abierto={dialogo?.tipo === 'ingreso' || dialogo?.tipo === 'egreso'}
        titulo={dialogo?.tipo === 'ingreso' ? 'Registrar ingreso' : 'Registrar egreso'}
        subtitulo={dialogo?.visita?.clienteNombre}
        onCerrar={() => setDialogo(null)}
        ancho={520}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setDialogo(null)}>Cancelar</button>
            <button
              type="button"
              className="btn btn-primario"
              disabled={Boolean(marcando)}
              onClick={() => marcar(dialogo.visita, dialogo.tipo)}
            >
              {marcando ? 'Registrando...' : 'Confirmar y enviar ubicacion'}
            </button>
          </>
        }
      >
        <p className="texto-confirmar">
          Se solicitara permiso al navegador para tomar su ubicacion actual. Esta se guarda como evidencia de la
          atencion en el sitio.
        </p>
        {dialogo?.tipo === 'egreso' && (
          <Campo etiqueta="Trabajo realizado" ayuda="Resumen de las actividades ejecutadas">
            <textarea rows={3} value={trabajo} onChange={(e) => setTrabajo(e.target.value)} maxLength={1000} />
          </Campo>
        )}
        <Campo etiqueta="Comentario (opcional)">
          <textarea rows={2} value={comentario} onChange={(e) => setComentario(e.target.value)} maxLength={1000} />
        </Campo>
        {dialogo?.visita && (
          <Mapa
            altura={200}
            marcadores={[{ id: 'sitio', lat: dialogo.visita.clienteLatitud, lng: dialogo.visita.clienteLongitud, titulo: dialogo.visita.clienteNombre, direccion: dialogo.visita.clienteDireccion, estado: dialogo.visita.estado }]}
          />
        )}
      </Modal>

      <Modal abierto={dialogo?.tipo === 'evidencias'} titulo="Evidencias de la visita" subtitulo={dialogo?.visita?.clienteNombre} onCerrar={() => setDialogo(null)} ancho={560}>
        <Campo etiqueta="Comentario">
          <textarea rows={2} value={comentario} onChange={(e) => setComentario(e.target.value)} maxLength={2000} placeholder="Detalle del trabajo realizado" />
        </Campo>
        <button type="button" className="btn btn-secundario" onClick={agregarComentario}>Agregar comentario</button>
        <hr className="separador" />
        <Campo etiqueta="Fotografia" ayuda="Formatos de imagen, maximo 5 MB">
          <input type="file" accept="image/*" onChange={(e) => setArchivo(e.target.files?.[0] || null)} />
        </Campo>
        <button type="button" className="btn btn-secundario" onClick={subirArchivo}>Subir archivo</button>
        <hr className="separador" />
        <ul className="lista-evidencias">
          {evidencias.length === 0 && <li className="subtexto">Aun no hay evidencias registradas.</li>}
          {evidencias.map((ev) => (
            <li key={ev.id}>
              <strong>{ev.tipo}</strong>
              {ev.tipo === 'URL' ? (
                <a href={ev.urlOComentario} target="_blank" rel="noreferrer">{ev.urlOComentario}</a>
              ) : ev.tipo === 'ARCHIVO' ? (
                <a href={`/api/evidencias/${ev.urlOComentario}`} target="_blank" rel="noreferrer">Ver archivo</a>
              ) : (
                ev.urlOComentario
              )}
            </li>
          ))}
        </ul>
      </Modal>
    </>
  );
}
