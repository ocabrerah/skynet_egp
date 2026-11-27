import { useCallback, useEffect, useState } from 'react';
import { clientesApi, usuariosApi, visitasApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Campo, Cargando, Confirmar, EstadoBadge, Modal, Paginacion, TituloPagina, Vacio } from '../components/UI.jsx';
import { fechaHora, paraInputFechaHora } from '../utils/formato.js';

const VACIO = { clienteId: '', tecnicoId: '', tipoVisitaId: '', fechaProgramada: '', observaciones: '' };

/** Planificacion y seguimiento de visitas (RF-04, RF-07, RF-08). */
export default function Visitas() {
  const { puede, esTecnico } = useAuth();
  const toast = useToast();
  const [filtros, setFiltros] = useState({ desde: '', hasta: '', estadoId: '', tecnicoId: '', texto: '' });
  const [pagina, setPagina] = useState(0);
  const [datos, setDatos] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [catalogos, setCatalogos] = useState({ estados: [], tipos: [], tecnicos: [], clientes: [] });
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [guardando, setGuardando] = useState(false);
  const [detalle, setDetalle] = useState(null);
  const [porCancelar, setPorCancelar] = useState(null);
  const [motivo, setMotivo] = useState('');

  const cargar = useCallback(async () => {
    setCargando(true);
    setError('');
    try {
      const params = { pagina, tamano: 10 };
      Object.entries(filtros).forEach(([k, v]) => {
        if (v !== '' && v != null) params[k] = v;
      });
      setDatos(await visitasApi.listar(params));
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [filtros, pagina]);

  useEffect(() => {
    document.title = 'Visitas | SkyNet S.A.';
    Promise.all([
      visitasApi.estados().catch(() => []),
      visitasApi.tipos(true).catch(() => []),
      usuariosApi.tecnicos().catch(() => []),
      clientesApi.listar({ activo: true, pagina: 0, tamano: 100 }).then((r) => r.contenido || []).catch(() => []),
    ]).then(([estados, tipos, tecnicos, clientes]) => setCatalogos({ estados, tipos, tecnicos, clientes }));
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const abrir = (visita) => {
    setErrores({});
    if (visita) {
      setForm({
        id: visita.id,
        clienteId: String(visita.clienteId),
        tecnicoId: String(visita.tecnicoId),
        tipoVisitaId: String(visita.tipoVisitaId),
        fechaProgramada: paraInputFechaHora(visita.fechaProgramada),
        observaciones: visita.observaciones || '',
      });
      setModal('editar');
    } else {
      const manana = new Date();
      manana.setDate(manana.getDate() + 1);
      manana.setHours(9, 0, 0, 0);
      setForm({
        ...VACIO,
        tecnicoId: catalogos.tecnicos[0]?.id ? String(catalogos.tecnicos[0].id) : '',
        tipoVisitaId: catalogos.tipos[0]?.id ? String(catalogos.tipos[0].id) : '',
        fechaProgramada: paraInputFechaHora(manana),
      });
      setModal('nuevo');
    }
  };

  const validar = () => {
    const e = {};
    if (!form.clienteId) e.clienteId = 'Seleccione el cliente';
    if (!form.tecnicoId) e.tecnicoId = 'Seleccione el tecnico';
    if (!form.tipoVisitaId) e.tipoVisitaId = 'Seleccione el tipo de visita';
    if (!form.fechaProgramada) e.fechaProgramada = 'Indique fecha y hora';
    setErrores(e);
    return Object.keys(e).length === 0;
  };

  const guardar = async () => {
    if (!validar()) return;
    setGuardando(true);
    try {
      const cuerpo = {
        clienteId: Number(form.clienteId),
        tecnicoId: Number(form.tecnicoId),
        tipoVisitaId: Number(form.tipoVisitaId),
        fechaProgramada: `${form.fechaProgramada}:00`,
        observaciones: form.observaciones || null,
      };
      if (modal === 'nuevo') {
        await visitasApi.crear(cuerpo);
        toast.exito('Visita planificada correctamente');
      } else {
        await visitasApi.actualizar(form.id, cuerpo);
        toast.exito('Visita actualizada');
      }
      setModal(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  };

  const cancelar = async () => {
    if (!motivo.trim()) {
      toast.error('Indique el motivo de la cancelacion');
      return;
    }
    try {
      await visitasApi.cancelar(porCancelar.id, motivo.trim());
      toast.exito('Visita cancelada');
      setPorCancelar(null);
      setMotivo('');
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const abrirDetalle = async (id) => {
    try {
      setDetalle(await visitasApi.obtener(id));
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const cambiar = (campo, valor) => setForm((f) => ({ ...f, [campo]: valor }));
  const lista = datos?.contenido || [];
  const puedeCrear = puede('VISITA_CREAR');
  const puedeEditar = puede('VISITA_EDITAR');
  const puedeCancelar = puede('VISITA_CANCELAR');

  return (
    <>
      <TituloPagina
        titulo="Visitas tecnicas"
        descripcion="Agenda de visitas: planifique, reprograme y consulte el estado de cada servicio."
        requisito="RF-04 · RF-07"
        acciones={
          puedeCrear && (
            <button type="button" className="btn btn-primario" onClick={() => abrir(null)}>
              + Planificar visita
            </button>
          )
        }
      />

      <div className="barra-filtros">
        <input
          type="search"
          placeholder="Buscar por cliente o tecnico"
          value={filtros.texto}
          onChange={(e) => {
            setPagina(0);
            setFiltros({ ...filtros, texto: e.target.value });
          }}
        />
        <input type="date" value={filtros.desde} onChange={(e) => { setPagina(0); setFiltros({ ...filtros, desde: e.target.value }); }} aria-label="Desde" />
        <input type="date" value={filtros.hasta} onChange={(e) => { setPagina(0); setFiltros({ ...filtros, hasta: e.target.value }); }} aria-label="Hasta" />
        <select value={filtros.estadoId} onChange={(e) => { setPagina(0); setFiltros({ ...filtros, estadoId: e.target.value }); }}>
          <option value="">Todos los estados</option>
          {catalogos.estados.map((e) => (
            <option key={e.id} value={e.id}>{e.nombre}</option>
          ))}
        </select>
        {!esTecnico && (
          <select value={filtros.tecnicoId} onChange={(e) => { setPagina(0); setFiltros({ ...filtros, tecnicoId: e.target.value }); }}>
            <option value="">Todos los tecnicos</option>
            {catalogos.tecnicos.map((t) => (
              <option key={t.id} value={t.id}>{t.nombre}</option>
            ))}
          </select>
        )}
      </div>

      {error && <div className="alerta alerta-error">{error}</div>}
      {cargando ? (
        <Cargando />
      ) : lista.length === 0 ? (
        <Vacio titulo="Sin visitas" mensaje="No hay visitas que coincidan con los filtros aplicados." />
      ) : (
        <div className="tabla-contenedor">
          <table className="tabla">
            <thead>
              <tr>
                <th>#</th>
                <th>Cliente</th>
                <th>Tecnico</th>
                <th>Tipo</th>
                <th>Programada</th>
                <th>Estado</th>
                <th className="col-acciones">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {lista.map((v) => (
                <tr key={v.id}>
                  <td className="mono">{v.id}</td>
                  <td>
                    <strong>{v.clienteNombre}</strong>
                    <div className="subtexto">{v.clienteDireccion || ''}</div>
                  </td>
                  <td>{v.tecnicoNombre}</td>
                  <td>{v.tipoVisita}</td>
                  <td>{fechaHora(v.fechaProgramada)}</td>
                  <td><EstadoBadge estado={v.estado} /></td>
                  <td className="col-acciones">
                    <button type="button" className="btn btn-mini" onClick={() => abrirDetalle(v.id)}>Detalle</button>
                    {puedeEditar && v.estado === 'Pendiente' && (
                      <button type="button" className="btn btn-mini" onClick={() => abrir(v)}>Reprogramar</button>
                    )}
                    {puedeCancelar && (v.estado === 'Pendiente' || v.estado === 'En curso') && (
                      <button type="button" className="btn btn-mini btn-peligro-suave" onClick={() => setPorCancelar(v)}>Cancelar</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <Paginacion
            pagina={datos?.pagina || 0}
            totalPaginas={datos?.totalPaginas || 0}
            totalElementos={datos?.totalElementos || 0}
            onChange={setPagina}
          />
        </div>
      )}

      <Modal
        abierto={modal === 'nuevo' || modal === 'editar'}
        titulo={modal === 'nuevo' ? 'Planificar visita' : 'Reprogramar visita'}
        subtitulo="Seleccione cliente, tecnico y fecha de atencion"
        onCerrar={() => setModal(null)}
        ancho={680}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setModal(null)}>Cancelar</button>
            <button type="button" className="btn btn-primario" disabled={guardando} onClick={guardar}>
              {guardando ? 'Guardando...' : 'Guardar visita'}
            </button>
          </>
        }
      >
        <div className="formulario-dos-columnas">
          <Campo etiqueta="Cliente" requerido error={errores.clienteId}>
            <select value={form.clienteId} onChange={(e) => cambiar('clienteId', e.target.value)}>
              <option value="">Seleccione...</option>
              {catalogos.clientes.map((c) => (
                <option key={c.id} value={c.id}>{c.nombreRazonSocial}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Tecnico responsable" requerido error={errores.tecnicoId}>
            <select value={form.tecnicoId} onChange={(e) => cambiar('tecnicoId', e.target.value)}>
              <option value="">Seleccione...</option>
              {catalogos.tecnicos.map((t) => (
                <option key={t.id} value={t.id}>{t.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Tipo de visita" requerido error={errores.tipoVisitaId}>
            <select value={form.tipoVisitaId} onChange={(e) => cambiar('tipoVisitaId', e.target.value)}>
              <option value="">Seleccione...</option>
              {catalogos.tipos.map((t) => (
                <option key={t.id} value={t.id}>{t.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Fecha y hora" requerido error={errores.fechaProgramada}>
            <input type="datetime-local" value={form.fechaProgramada} onChange={(e) => cambiar('fechaProgramada', e.target.value)} />
          </Campo>
        </div>
        <div className="formulario-ancho">
          <Campo etiqueta="Observaciones" ayuda="Maximo 1000 caracteres">
            <textarea rows={3} value={form.observaciones} onChange={(e) => cambiar('observaciones', e.target.value)} maxLength={1000} />
          </Campo>
        </div>
      </Modal>

      <Modal abierto={Boolean(detalle)} titulo={`Visita #${detalle?.id ?? ''}`} subtitulo={detalle?.clienteNombre} onCerrar={() => setDetalle(null)} ancho={680}>
        {detalle && (
          <div className="detalle-visita">
            <div className="detalle-grid">
              <div><span>Estado</span><EstadoBadge estado={detalle.estado} /></div>
              <div><span>Tipo</span><strong>{detalle.tipoVisita}</strong></div>
              <div><span>Tecnico</span><strong>{detalle.tecnicoNombre}</strong></div>
              <div><span>Programada</span><strong>{fechaHora(detalle.fechaProgramada)}</strong></div>
              <div><span>Direccion</span><strong>{detalle.clienteDireccion || '—'}</strong></div>
              <div><span>Telefono</span><strong>{detalle.clienteTelefono || '—'}</strong></div>
            </div>
            {detalle.observaciones && (
              <div className="bloque-observacion"><span>Observaciones</span><p>{detalle.observaciones}</p></div>
            )}
            {detalle.registro && (
              <div className="detalle-grid">
                <div><span>Ingreso</span><strong>{fechaHora(detalle.registro.fechaIngreso)}</strong></div>
                <div><span>Egreso</span><strong>{fechaHora(detalle.registro.fechaEgreso)}</strong></div>
                <div className="ancho-total"><span>Trabajo realizado</span><strong>{detalle.registro.trabajoRealizado || '—'}</strong></div>
              </div>
            )}
            {detalle.motivoCancelacion && (
              <div className="alerta alerta-error">Motivo de cancelacion: {detalle.motivoCancelacion}</div>
            )}
            <div className="chips-estado">
              <span className={detalle.reporteGenerado ? 'chip ok' : 'chip'}>Reporte generado</span>
              <span className={detalle.reporteEnviado ? 'chip ok' : 'chip'}>Reporte enviado</span>
            </div>
            {detalle.evidencias?.length > 0 && (
              <div className="bloque-observacion">
                <span>Evidencias ({detalle.evidencias.length})</span>
                <ul className="lista-evidencias">
                  {detalle.evidencias.map((ev) => (
                    <li key={ev.id}>{ev.tipo === 'URL' ? <a href={ev.urlOComentario} target="_blank" rel="noreferrer">{ev.urlOComentario}</a> : ev.urlOComentario}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}
      </Modal>

      <Modal
        abierto={Boolean(porCancelar)}
        titulo="Cancelar visita"
        subtitulo={`Visita #${porCancelar?.id ?? ''} — ${porCancelar?.clienteNombre || ''}`}
        onCerrar={() => setPorCancelar(null)}
        ancho={480}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setPorCancelar(null)}>Volver</button>
            <button type="button" className="btn btn-peligro" onClick={cancelar}>Confirmar cancelacion</button>
          </>
        }
      >
        <Campo etiqueta="Motivo" requerido>
          <textarea rows={3} value={motivo} onChange={(e) => setMotivo(e.target.value)} maxLength={250} placeholder="Explique el motivo de la cancelacion" />
        </Campo>
      </Modal>

      <Confirmar abierto={false} onCancelar={() => {}} />
    </>
  );
}
