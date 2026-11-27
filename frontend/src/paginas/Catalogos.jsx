import { useEffect, useState } from 'react';
import { clientesApi, visitasApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Badge, Campo, Cargando, Modal, TituloPagina } from '../components/UI.jsx';

/** Administracion de catalogos: tipos de cliente, tipos de visita y estados (RF-09). */
export default function Catalogos() {
  const { puede } = useAuth();
  const toast = useToast();
  const gestionar = puede('CATALOGO_GESTIONAR');
  const [tiposCliente, setTiposCliente] = useState([]);
  const [tiposVisita, setTiposVisita] = useState([]);
  const [estados, setEstados] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [modal, setModal] = useState(null);
  const [nombre, setNombre] = useState('');
  const [activo, setActivo] = useState(true);
  const [guardando, setGuardando] = useState(false);

  const cargar = async () => {
    setCargando(true);
    try {
      const [tc, tv, es] = await Promise.all([clientesApi.tipos(), visitasApi.tipos(false), visitasApi.estados()]);
      setTiposCliente(tc || []);
      setTiposVisita(tv || []);
      setEstados(es || []);
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    document.title = 'Catalogos | SkyNet S.A.';
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const abrir = (tipo, registro) => {
    setModal({ tipo, registro });
    setNombre(registro?.nombre || '');
    setActivo(registro ? registro.activo !== false : true);
  };

  const guardar = async () => {
    if (!nombre.trim()) {
      toast.error('El nombre es obligatorio');
      return;
    }
    setGuardando(true);
    try {
      const esCliente = modal.tipo === 'tipoCliente';
      const api = esCliente ? clientesApi : visitasApi;
      const datos = { nombre: nombre.trim(), activo };
      if (modal.registro) {
        await (esCliente ? api.actualizarTipo(modal.registro.id, datos) : api.actualizarTipo(modal.registro.id, datos));
        toast.exito('Registro actualizado');
      } else {
        await api.crearTipo(datos);
        toast.exito('Registro creado');
      }
      setModal(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  };

  const alternar = async (tipo, registro) => {
    try {
      if (tipo === 'tipoCliente') await clientesApi.estadoTipo(registro.id, !registro.activo);
      else await visitasApi.actualizarTipo(registro.id, { nombre: registro.nombre, activo: !registro.activo });
      toast.exito('Estado actualizado');
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  if (cargando) return <Cargando texto="Cargando catalogos..." />;

  const TablaCatalogo = ({ titulo, tipo, datos }) => (
    <section className="panel-tarjeta">
      <header>
        <h3>{titulo}</h3>
        <span>{datos.length} registro(s)</span>
      </header>
      <table className="tabla tabla-compacta">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Estado</th>
            {gestionar && <th className="col-acciones">Acciones</th>}
          </tr>
        </thead>
        <tbody>
          {datos.map((r) => (
            <tr key={r.id}>
              <td>{r.nombre}</td>
              <td>{r.activo === false ? <Badge tono="peligro">Inactivo</Badge> : <Badge tono="exito">Activo</Badge>}</td>
              {gestionar && (
                <td className="col-acciones">
                  <button type="button" className="btn btn-mini" onClick={() => abrir(tipo, r)}>Editar</button>
                  <button type="button" className="btn btn-mini" onClick={() => alternar(tipo, r)}>
                    {r.activo === false ? 'Activar' : 'Desactivar'}
                  </button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
      {gestionar && (
        <button type="button" className="btn btn-secundario btn-mini mt-8" onClick={() => abrir(tipo, null)}>
          + Agregar a {titulo.toLowerCase()}
        </button>
      )}
    </section>
  );

  return (
    <>
      <TituloPagina
        titulo="Catalogos"
        descripcion="Tipos de cliente, tipos de visita y estados utilizados en todo el sistema."
        requisito="RF-09 · CATALOGO_VER"
      />
      <div className="rejilla-doble">
        <TablaCatalogo titulo="Tipos de cliente" tipo="tipoCliente" datos={tiposCliente} />
        <TablaCatalogo titulo="Tipos de visita" tipo="tipoVisita" datos={tiposVisita} />
      </div>
      <section className="panel-tarjeta">
        <header>
          <h3>Estados de visita</h3>
          <span>Definen el flujo de trabajo (no editables)</span>
        </header>
        <div className="chips-estado">
          {estados.map((e) => (
            <span key={e.id} className="chip">{e.nombre}</span>
          ))}
        </div>
      </section>

      <Modal
        abierto={Boolean(modal)}
        titulo={`${modal?.registro ? 'Editar' : 'Nuevo'} ${modal?.tipo === 'tipoCliente' ? 'tipo de cliente' : 'tipo de visita'}`}
        onCerrar={() => setModal(null)}
        ancho={440}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setModal(null)}>Cancelar</button>
            <button type="button" className="btn btn-primario" disabled={guardando} onClick={guardar}>Guardar</button>
          </>
        }
      >
        <Campo etiqueta="Nombre" requerido>
          <input value={nombre} onChange={(e) => setNombre(e.target.value)} maxLength={60} />
        </Campo>
        <Campo etiqueta="Estado">
          <select value={String(activo)} onChange={(e) => setActivo(e.target.value === 'true')}>
            <option value="true">Activo</option>
            <option value="false">Inactivo</option>
          </select>
        </Campo>
      </Modal>
    </>
  );
}
