import { useEffect, useState } from 'react';
import { clientesApi, reportesApi, usuariosApi, visitasApi } from '../api/servicios.js';
import { descargarArchivo, mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Campo, EstadoBadge, TituloPagina } from '../components/UI.jsx';
import { aIsoFecha, fechaHora } from '../utils/formato.js';

/** Generacion de reportes (RF-10): PDF/Excel y envio por correo de la visita. */
export default function Reportes() {
  const toast = useToast();
  const { puede } = useAuth();
  const [filtros, setFiltros] = useState(() => {
    const fin = new Date();
    const inicio = new Date();
    inicio.setMonth(inicio.getMonth() - 1);
    return { desde: aIsoFecha(inicio), hasta: aIsoFecha(fin), estadoId: '', tecnicoId: '', clienteId: '' };
  });
  const [catalogos, setCatalogos] = useState({ estados: [], tecnicos: [], clientes: [] });
  const [visitas, setVisitas] = useState([]);
  const [generando, setGenerando] = useState(false);

  useEffect(() => {
    document.title = 'Reportes | SkyNet S.A.';
    Promise.all([
      visitasApi.estados().catch(() => []),
      usuariosApi.tecnicos().catch(() => []),
      clientesApi.listar({ pagina: 0, tamano: 100 }).then((r) => r.contenido || []).catch(() => []),
    ]).then(([estados, tecnicos, clientes]) => setCatalogos({ estados, tecnicos, clientes }));
    visitasApi
      .listar({ pagina: 0, tamano: 10 })
      .then((r) => setVisitas(r.contenido || []))
      .catch(() => setVisitas([]));
  }, []);

  const params = () => {
    const p = {};
    if (filtros.desde) p.desde = filtros.desde;
    if (filtros.hasta) p.hasta = filtros.hasta;
    if (filtros.estadoId) p.estadoId = filtros.estadoId;
    if (filtros.tecnicoId) p.tecnicoId = filtros.tecnicoId;
    if (filtros.clienteId) p.clienteId = filtros.clienteId;
    return p;
  };

  const generar = async (tipo, ruta, nombre) => {
    setGenerando(true);
    try {
      const archivo = await descargarArchivo(ruta, nombre, params());
      toast.exito(`Archivo generado: ${archivo}`);
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGenerando(false);
    }
  };

  const enviarCorreo = async (visita) => {
    try {
      const r = await reportesApi.enviarCorreo(visita.id);
      toast.exito(r?.mensaje || 'Reporte enviado por correo');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const descargarVisita = async (visita) => {
    try {
      await descargarArchivo(reportesApi.visitaPdf(visita.id), `visita-${visita.id}.pdf`);
      toast.exito('Reporte de la visita descargado');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  return (
    <>
      <TituloPagina
        titulo="Reportes"
        descripcion="Genere listados en PDF o Excel con los filtros aplicados y reenvie el reporte de una visita por correo."
        requisito="RF-10 · REPORTE_VER / REPORTE_EXPORTAR"
      />

      <section className="panel-tarjeta">
        <header>
          <h3>Filtros del reporte</h3>
          <span>Deje un campo vacio para incluir todos los valores</span>
        </header>
        <div className="formulario-tres-columnas">
          <Campo etiqueta="Desde">
            <input type="date" value={filtros.desde} onChange={(e) => setFiltros({ ...filtros, desde: e.target.value })} />
          </Campo>
          <Campo etiqueta="Hasta">
            <input type="date" value={filtros.hasta} onChange={(e) => setFiltros({ ...filtros, hasta: e.target.value })} />
          </Campo>
          <Campo etiqueta="Estado">
            <select value={filtros.estadoId} onChange={(e) => setFiltros({ ...filtros, estadoId: e.target.value })}>
              <option value="">Todos</option>
              {catalogos.estados.map((x) => (
                <option key={x.id} value={x.id}>{x.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Tecnico">
            <select value={filtros.tecnicoId} onChange={(e) => setFiltros({ ...filtros, tecnicoId: e.target.value })}>
              <option value="">Todos</option>
              {catalogos.tecnicos.map((t) => (
                <option key={t.id} value={t.id}>{t.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Cliente">
            <select value={filtros.clienteId} onChange={(e) => setFiltros({ ...filtros, clienteId: e.target.value })}>
              <option value="">Todos</option>
              {catalogos.clientes.map((c) => (
                <option key={c.id} value={c.id}>{c.nombreRazonSocial}</option>
              ))}
            </select>
          </Campo>
        </div>
        <div className="acciones-reporte">
          <button type="button" className="btn btn-primario" disabled={generando} onClick={() => generar('pdf', reportesApi.visitasPdf, 'reporte-visitas.pdf')}>
            Reporte de visitas (PDF)
          </button>
          <button type="button" className="btn btn-secundario" disabled={generando} onClick={() => generar('excel', reportesApi.visitasExcel, 'reporte-visitas.xlsx')}>
            Reporte de visitas (Excel)
          </button>
          <button type="button" className="btn btn-secundario" disabled={generando} onClick={() => generar('pdf', reportesApi.clientesPdf, 'reporte-clientes.pdf')}>
            Clientes (PDF)
          </button>
          <button type="button" className="btn btn-secundario" disabled={generando} onClick={() => generar('excel', reportesApi.clientesExcel, 'reporte-clientes.xlsx')}>
            Clientes (Excel)
          </button>
        </div>
      </section>

      <section className="panel-tarjeta">
        <header>
          <h3>Reenvio de reportes por correo</h3>
          <span>Ultimas visitas registradas</span>
        </header>
        {visitas.length === 0 ? (
          <p className="subtexto">No hay visitas disponibles.</p>
        ) : (
          <div className="tabla-contenedor">
            <table className="tabla">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Cliente</th>
                  <th>Tecnico</th>
                  <th>Programada</th>
                  <th>Estado</th>
                  <th className="col-acciones">Acciones</th>
                </tr>
              </thead>
              <tbody>
                {visitas.map((v) => (
                  <tr key={v.id}>
                    <td className="mono">{v.id}</td>
                    <td>{v.clienteNombre}</td>
                    <td>{v.tecnicoNombre}</td>
                    <td>{fechaHora(v.fechaProgramada)}</td>
                    <td><EstadoBadge estado={v.estado} /></td>
                    <td className="col-acciones">
                      <button type="button" className="btn btn-mini" onClick={() => descargarVisita(v)}>PDF</button>
                      {puede('REPORTE_EXPORTAR') && v.estado === 'Finalizada' && (
                        <button type="button" className="btn btn-mini" onClick={() => enviarCorreo(v)}>Enviar por correo</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
