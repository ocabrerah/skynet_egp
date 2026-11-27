import { useCallback, useEffect, useMemo, useState } from 'react';
import { clientesApi } from '../api/servicios.js';
import { descargarArchivo, mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Badge, Campo, Cargando, Confirmar, Modal, Paginacion, TituloPagina, Vacio } from '../components/UI.jsx';
import Mapa from '../components/Mapa.jsx';
import { fecha } from '../utils/formato.js';

const VACIO = {
  nombreRazonSocial: '',
  nit: '',
  direccion: '',
  telefono: '',
  email: '',
  latitud: '14.6349',
  longitud: '-90.5069',
  tipoClienteId: '',
  departamento: '',
  municipio: '',
  activo: true,
};

/** Gestion de clientes (RF-03). Incluye mapa de ubicaciones (RF-06) y baja logica (RF-05). */
export default function Clientes() {
  const { puede } = useAuth();
  const toast = useToast();
  const [filtros, setFiltros] = useState({ texto: '', tipoClienteId: '', activo: '', departamento: '' });
  const [pagina, setPagina] = useState(0);
  const [datos, setDatos] = useState(null);
  const [tipos, setTipos] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [guardando, setGuardando] = useState(false);
  const [porEliminar, setPorEliminar] = useState(null);
  const [verMapa, setVerMapa] = useState(false);
  const [marcadores, setMarcadores] = useState([]);

  const cargar = useCallback(async () => {
    setCargando(true);
    setError('');
    try {
      const params = { pagina, tamano: 10 };
      if (filtros.texto) params.texto = filtros.texto;
      if (filtros.tipoClienteId) params.tipoClienteId = filtros.tipoClienteId;
      if (filtros.activo !== '') params.activo = filtros.activo;
      if (filtros.departamento) params.departamento = filtros.departamento;
      const r = await clientesApi.listar(params);
      setDatos(r);
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [filtros, pagina]);

  useEffect(() => {
    document.title = 'Clientes | SkyNet S.A.';
    clientesApi.tipos().then(setTipos).catch(() => setTipos([]));
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const abrirMapa = async () => {
    setVerMapa(true);
    try {
      const lista = await clientesApi.mapa();
      setMarcadores(
        (lista || []).map((c) => ({ id: c.id, lat: c.latitud, lng: c.longitud, titulo: c.nombre, direccion: c.direccion })),
      );
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const abrirFormulario = (cliente) => {
    setErrores({});
    if (cliente) {
      setForm({
        id: cliente.id,
        nombreRazonSocial: cliente.nombreRazonSocial || '',
        nit: cliente.nit || '',
        direccion: cliente.direccion || '',
        telefono: cliente.telefono || '',
        email: cliente.email || '',
        latitud: String(cliente.latitud ?? ''),
        longitud: String(cliente.longitud ?? ''),
        tipoClienteId: String(cliente.tipoClienteId ?? ''),
        departamento: cliente.departamento || '',
        municipio: cliente.municipio || '',
        activo: cliente.activo,
      });
      setModal('editar');
    } else {
      setForm({ ...VACIO, tipoClienteId: tipos[0]?.id ? String(tipos[0].id) : '' });
      setModal('nuevo');
    }
  };

  const validar = () => {
    const e = {};
    if (!form.nombreRazonSocial.trim()) e.nombreRazonSocial = 'El nombre o razon social es obligatorio';
    if (!form.nit.trim()) e.nit = 'El NIT es obligatorio';
    else if (!/^(CF|[0-9]{4,10}-?[0-9kK])$/.test(form.nit.trim())) e.nit = 'Formato invalido (ej. 1234567-8 o CF)';
    if (form.telefono && !/^[0-9+()\-\s]{8,25}$/.test(form.telefono)) e.telefono = 'Telefono invalido';
    if (form.email && !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(form.email)) e.email = 'Correo invalido';
    if (form.latitud === '' || Number.isNaN(Number(form.latitud)) || Math.abs(Number(form.latitud)) > 90)
      e.latitud = 'Latitud entre -90 y 90';
    if (form.longitud === '' || Number.isNaN(Number(form.longitud)) || Math.abs(Number(form.longitud)) > 180)
      e.longitud = 'Longitud entre -180 y 180';
    if (!form.tipoClienteId) e.tipoClienteId = 'Seleccione el tipo de cliente';
    setErrores(e);
    return Object.keys(e).length === 0;
  };

  const guardar = async () => {
    if (!validar()) return;
    setGuardando(true);
    try {
      const cuerpo = {
        nombreRazonSocial: form.nombreRazonSocial.trim(),
        nit: form.nit.trim(),
        direccion: form.direccion || null,
        telefono: form.telefono || null,
        email: form.email || null,
        latitud: Number(form.latitud),
        longitud: Number(form.longitud),
        tipoClienteId: Number(form.tipoClienteId),
        departamento: form.departamento || null,
        municipio: form.municipio || null,
        activo: form.activo,
      };
      if (modal === 'nuevo') {
        await clientesApi.crear(cuerpo);
        toast.exito('Cliente registrado correctamente');
      } else {
        await clientesApi.actualizar(form.id, cuerpo);
        toast.exito('Cliente actualizado correctamente');
      }
      setModal(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async () => {
    try {
      await clientesApi.eliminar(porEliminar.id);
      toast.exito('Cliente dado de baja. El historial se conserva.');
      setPorEliminar(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const reactivar = async (cliente) => {
    try {
      await clientesApi.reactivar(cliente.id);
      toast.exito('Cliente reactivado');
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const exportar = async (tipo) => {
    try {
      const ruta = tipo === 'pdf' ? '/reportes/clientes/pdf' : '/reportes/clientes/excel';
      await descargarArchivo(ruta, `clientes.${tipo === 'pdf' ? 'pdf' : 'xlsx'}`, { soloActivos: true });
      toast.exito(`Reporte de clientes generado en ${tipo.toUpperCase()}`);
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const cambiar = (campo, valor) => setForm((f) => ({ ...f, [campo]: valor }));
  const lista = datos?.contenido || [];
  const puedeEditar = puede('CLIENTE_EDITAR');
  const puedeCrear = puede('CLIENTE_CREAR');
  const puedeEliminar = puede('CLIENTE_ELIMINAR');

  return (
    <>
      <TituloPagina
        titulo="Clientes"
        descripcion="Cartera de clientes con ubicacion geografica, datos de contacto y estado."
        requisito="RF-03 · RF-05 · RF-06"
        acciones={
          <>
            <button type="button" className="btn btn-secundario" onClick={abrirMapa}>Ver mapa</button>
            {puede('REPORTE_VER') && (
              <>
                <button type="button" className="btn btn-secundario" onClick={() => exportar('pdf')}>PDF</button>
                <button type="button" className="btn btn-secundario" onClick={() => exportar('excel')}>Excel</button>
              </>
            )}
            {puedeCrear && (
              <button type="button" className="btn btn-primario" onClick={() => abrirFormulario(null)}>
                + Nuevo cliente
              </button>
            )}
          </>
        }
      />

      <div className="barra-filtros">
        <input
          type="search"
          placeholder="Buscar por nombre, NIT o municipio"
          value={filtros.texto}
          onChange={(e) => {
            setPagina(0);
            setFiltros({ ...filtros, texto: e.target.value });
          }}
        />
        <select
          value={filtros.tipoClienteId}
          onChange={(e) => {
            setPagina(0);
            setFiltros({ ...filtros, tipoClienteId: e.target.value });
          }}
        >
          <option value="">Todos los tipos</option>
          {tipos.map((t) => (
            <option key={t.id} value={t.id}>{t.nombre}</option>
          ))}
        </select>
        <select
          value={filtros.activo}
          onChange={(e) => {
            setPagina(0);
            setFiltros({ ...filtros, activo: e.target.value });
          }}
        >
          <option value="">Todos los estados</option>
          <option value="true">Activos</option>
          <option value="false">Dados de baja</option>
        </select>
      </div>

      {error && <div className="alerta alerta-error">{error}</div>}
      {cargando ? (
        <Cargando />
      ) : lista.length === 0 ? (
        <Vacio titulo="No hay clientes" mensaje="Pruebe con otros filtros o registre un cliente nuevo." />
      ) : (
        <div className="tabla-contenedor">
          <table className="tabla">
            <thead>
              <tr>
                <th>Cliente</th>
                <th>NIT</th>
                <th>Tipo</th>
                <th>Contacto</th>
                <th>Ubicacion</th>
                <th>Estado</th>
                <th>Alta</th>
                <th className="col-acciones">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {lista.map((c) => (
                <tr key={c.id}>
                  <td>
                    <strong>{c.nombreRazonSocial}</strong>
                    <div className="subtexto">{c.direccion || 'Sin direccion'}</div>
                  </td>
                  <td className="mono">{c.nit}</td>
                  <td>{c.tipoCliente}</td>
                  <td>
                    <div>{c.telefono || '—'}</div>
                    <div className="subtexto">{c.email || 'Sin correo'}</div>
                  </td>
                  <td>
                    <div>{[c.municipio, c.departamento].filter(Boolean).join(', ') || '—'}</div>
                    <div className="subtexto mono">
                      {c.latitud != null ? `${Number(c.latitud).toFixed(4)}, ${Number(c.longitud).toFixed(4)}` : ''}
                    </div>
                  </td>
                  <td>{c.activo ? <Badge tono="exito">Activo</Badge> : <Badge tono="peligro">Baja</Badge>}</td>
                  <td className="subtexto">{fecha(c.fechaCreacion)}</td>
                  <td className="col-acciones">
                    {puedeEditar && (
                      <button type="button" className="btn btn-mini" onClick={() => abrirFormulario(c)}>
                        Editar
                      </button>
                    )}
                    {c.activo && puedeEliminar && (
                      <button type="button" className="btn btn-mini btn-peligro-suave" onClick={() => setPorEliminar(c)}>
                        Baja
                      </button>
                    )}
                    {!c.activo && puedeEditar && (
                      <button type="button" className="btn btn-mini" onClick={() => reactivar(c)}>
                        Reactivar
                      </button>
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
        titulo={modal === 'nuevo' ? 'Nuevo cliente' : 'Editar cliente'}
        subtitulo="Los campos marcados con * son obligatorios"
        onCerrar={() => setModal(null)}
        ancho={720}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setModal(null)}>Cancelar</button>
            <button type="button" className="btn btn-primario" disabled={guardando} onClick={guardar}>
              {guardando ? 'Guardando...' : 'Guardar cliente'}
            </button>
          </>
        }
      >
        <div className="formulario-dos-columnas">
          <Campo etiqueta="Nombre o razon social" requerido error={errores.nombreRazonSocial}>
            <input value={form.nombreRazonSocial} onChange={(e) => cambiar('nombreRazonSocial', e.target.value)} maxLength={150} />
          </Campo>
          <Campo etiqueta="NIT" requerido error={errores.nit} ayuda="Formato 1234567-8 o CF">
            <input value={form.nit} onChange={(e) => cambiar('nit', e.target.value)} maxLength={15} />
          </Campo>
          <Campo etiqueta="Tipo de cliente" requerido error={errores.tipoClienteId}>
            <select value={form.tipoClienteId} onChange={(e) => cambiar('tipoClienteId', e.target.value)}>
              <option value="">Seleccione...</option>
              {tipos.filter((t) => t.activo !== false).map((t) => (
                <option key={t.id} value={t.id}>{t.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Telefono" error={errores.telefono}>
            <input value={form.telefono} onChange={(e) => cambiar('telefono', e.target.value)} placeholder="2222-3344" />
          </Campo>
          <Campo etiqueta="Correo electronico" error={errores.email}>
            <input type="email" value={form.email} onChange={(e) => cambiar('email', e.target.value)} />
          </Campo>
          <Campo etiqueta="Estado">
            <select value={String(form.activo)} onChange={(e) => cambiar('activo', e.target.value === 'true')}>
              <option value="true">Activo</option>
              <option value="false">Inactivo</option>
            </select>
          </Campo>
          <Campo etiqueta="Departamento">
            <input value={form.departamento} onChange={(e) => cambiar('departamento', e.target.value)} />
          </Campo>
          <Campo etiqueta="Municipio">
            <input value={form.municipio} onChange={(e) => cambiar('municipio', e.target.value)} />
          </Campo>
          <Campo etiqueta="Latitud" requerido error={errores.latitud} ayuda="Ejemplo: 14.6349">
            <input value={form.latitud} onChange={(e) => cambiar('latitud', e.target.value)} />
          </Campo>
          <Campo etiqueta="Longitud" requerido error={errores.longitud} ayuda="Ejemplo: -90.5069">
            <input value={form.longitud} onChange={(e) => cambiar('longitud', e.target.value)} />
          </Campo>
        </div>
        <div className="formulario-ancho">
          <Campo etiqueta="Direccion" ayuda="Calle, avenida, numero y zona">
            <input value={form.direccion} onChange={(e) => cambiar('direccion', e.target.value)} maxLength={250} />
          </Campo>
        </div>
      </Modal>

      <Modal abierto={verMapa} titulo="Mapa de clientes" subtitulo="Ubicacion de la cartera activa" onCerrar={() => setVerMapa(false)} ancho={860}>
        <Mapa marcadores={marcadores} altura={480} />
      </Modal>

      <Confirmar
        abierto={Boolean(porEliminar)}
        titulo="Dar de baja al cliente"
        mensaje={`Se dara de baja logica a "${porEliminar?.nombreRazonSocial || ''}". El historial de visitas se conserva y el registro puede reactivarse despues.`}
        textoBoton="Dar de baja"
        peligro
        onConfirmar={eliminar}
        onCancelar={() => setPorEliminar(null)}
      />
    </>
  );
}
