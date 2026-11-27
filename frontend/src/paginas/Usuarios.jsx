import { useCallback, useEffect, useState } from 'react';
import { usuariosApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Badge, Campo, Cargando, Modal, Paginacion, TituloPagina, Vacio } from '../components/UI.jsx';
import { fechaHora } from '../utils/formato.js';

const VACIO = { nombre: '', email: '', username: '', rolId: '', supervisorId: '', password: '', activo: true };

/** Administracion de usuarios y sus roles (RF-02, RF-14). */
export default function Usuarios() {
  const { puede } = useAuth();
  const toast = useToast();
  const [texto, setTexto] = useState('');
  const [pagina, setPagina] = useState(0);
  const [datos, setDatos] = useState(null);
  const [roles, setRoles] = useState([]);
  const [supervisores, setSupervisores] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [guardando, setGuardando] = useState(false);
  const [reset, setReset] = useState(null);
  const [nuevaClave, setNuevaClave] = useState('');

  const gestionar = puede('USUARIO_GESTIONAR');

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      const params = { pagina, tamano: 10 };
      if (texto) params.texto = texto;
      setDatos(await usuariosApi.listar(params));
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [pagina, texto, toast]);

  useEffect(() => {
    document.title = 'Usuarios | SkyNet S.A.';
    usuariosApi.roles().then(setRoles).catch(() => setRoles([]));
    usuariosApi.listar({ pagina: 0, tamano: 100 }).then((r) => setSupervisores(r.contenido || [])).catch(() => []);
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const abrir = (usuario) => {
    setErrores({});
    if (usuario) {
      setForm({
        id: usuario.id,
        nombre: usuario.nombre,
        email: usuario.email,
        username: usuario.username,
        rolId: String(usuario.rolId || ''),
        supervisorId: usuario.supervisorId ? String(usuario.supervisorId) : '',
        password: '',
        activo: usuario.activo,
      });
      setModal('editar');
    } else {
      setForm(VACIO);
      setModal('nuevo');
    }
  };

  const validar = () => {
    const e = {};
    if (!form.nombre.trim()) e.nombre = 'El nombre es obligatorio';
    if (!form.email.trim()) e.email = 'El correo es obligatorio';
    else if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(form.email)) e.email = 'Correo invalido';
    if (!/^[a-zA-Z0-9._-]{4,50}$/.test(form.username)) e.username = 'De 4 a 50 caracteres alfanumericos';
    if (!form.rolId) e.rolId = 'Seleccione el rol';
    if (modal === 'nuevo' && !form.password) e.password = 'La contraseña inicial es obligatoria';
    if (form.password && form.password.length < 8) e.password = 'Minimo 8 caracteres';
    setErrores(e);
    return Object.keys(e).length === 0;
  };

  const guardar = async () => {
    if (!validar()) return;
    setGuardando(true);
    try {
      const cuerpo = {
        nombre: form.nombre.trim(),
        email: form.email.trim(),
        username: form.username.trim(),
        rolId: Number(form.rolId),
        supervisorId: form.supervisorId ? Number(form.supervisorId) : null,
        activo: form.activo,
      };
      if (form.password) cuerpo.password = form.password;
      if (modal === 'nuevo') {
        await usuariosApi.crear(cuerpo);
        toast.exito('Usuario creado. Se recomienda solicitar el cambio de contraseña.');
      } else {
        await usuariosApi.actualizar(form.id, cuerpo);
        toast.exito('Usuario actualizado');
      }
      setModal(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  };

  const alternarEstado = async (usuario) => {
    try {
      await usuariosApi.estado(usuario.id, !usuario.activo);
      toast.exito('Estado del usuario actualizado');
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const restablecer = async () => {
    if (nuevaClave.length < 8) {
      toast.error('La contraseña debe tener al menos 8 caracteres');
      return;
    }
    try {
      await usuariosApi.resetPassword(reset.id, nuevaClave, true);
      toast.exito('Contraseña restablecida. El usuario debera cambiarla al ingresar.');
      setReset(null);
      setNuevaClave('');
    } catch (e) {
      toast.error(mensajeDeError(e));
    }
  };

  const lista = datos?.contenido || [];

  return (
    <>
      <TituloPagina
        titulo="Usuarios"
        descripcion="Personal del sistema, rol asignado y estado de la cuenta."
        requisito="RF-02 · USUARIO_VER"
        acciones={
          gestionar && (
            <button type="button" className="btn btn-primario" onClick={() => abrir(null)}>+ Nuevo usuario</button>
          )
        }
      />

      <div className="barra-filtros">
        <input
          type="search"
          placeholder="Buscar por nombre, usuario o correo"
          value={texto}
          onChange={(e) => {
            setPagina(0);
            setTexto(e.target.value);
          }}
        />
      </div>

      {cargando ? (
        <Cargando />
      ) : lista.length === 0 ? (
        <Vacio titulo="Sin usuarios" mensaje="No se encontraron usuarios con ese criterio." />
      ) : (
        <div className="tabla-contenedor">
          <table className="tabla">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Usuario</th>
                <th>Correo</th>
                <th>Rol</th>
                <th>Ultimo acceso</th>
                <th>Estado</th>
                {gestionar && <th className="col-acciones">Acciones</th>}
              </tr>
            </thead>
            <tbody>
              {lista.map((u) => (
                <tr key={u.id}>
                  <td>
                    <strong>{u.nombre}</strong>
                    {u.debeCambiarPassword && <div className="subtexto">Debe cambiar contraseña</div>}
                  </td>
                  <td className="mono">{u.username}</td>
                  <td>{u.email}</td>
                  <td><Badge tono={u.rol === 'ADMINISTRADOR' ? 'info' : u.rol === 'SUPERVISOR' ? 'neutro' : 'exito'}>{u.rol}</Badge></td>
                  <td className="subtexto">{u.ultimoAcceso ? fechaHora(u.ultimoAcceso) : 'Nunca'}</td>
                  <td>{u.activo ? <Badge tono="exito">Activo</Badge> : <Badge tono="peligro">Inactivo</Badge>}</td>
                  {gestionar && (
                    <td className="col-acciones">
                      <button type="button" className="btn btn-mini" onClick={() => abrir(u)}>Editar</button>
                      <button type="button" className="btn btn-mini" onClick={() => setReset(u)}>Clave</button>
                      <button type="button" className="btn btn-mini btn-peligro-suave" onClick={() => alternarEstado(u)}>
                        {u.activo ? 'Desactivar' : 'Activar'}
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
          <Paginacion pagina={datos?.pagina || 0} totalPaginas={datos?.totalPaginas || 0} totalElementos={datos?.totalElementos || 0} onChange={setPagina} />
        </div>
      )}

      <Modal
        abierto={modal === 'nuevo' || modal === 'editar'}
        titulo={modal === 'nuevo' ? 'Nuevo usuario' : 'Editar usuario'}
        subtitulo="Los campos marcados con * son obligatorios"
        onCerrar={() => setModal(null)}
        ancho={640}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setModal(null)}>Cancelar</button>
            <button type="button" className="btn btn-primario" disabled={guardando} onClick={guardar}>
              {guardando ? 'Guardando...' : 'Guardar usuario'}
            </button>
          </>
        }
      >
        <div className="formulario-dos-columnas">
          <Campo etiqueta="Nombre completo" requerido error={errores.nombre}>
            <input value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} maxLength={120} />
          </Campo>
          <Campo etiqueta="Usuario" requerido error={errores.username} ayuda="4 a 50 caracteres, sin espacios">
            <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} maxLength={50} />
          </Campo>
          <Campo etiqueta="Correo electronico" requerido error={errores.email}>
            <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </Campo>
          <Campo etiqueta="Rol" requerido error={errores.rolId}>
            <select value={form.rolId} onChange={(e) => setForm({ ...form, rolId: e.target.value })}>
              <option value="">Seleccione...</option>
              {roles.map((r) => (
                <option key={r.id} value={r.id}>{r.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta="Supervisor" ayuda="Opcional, para asignacion de visitas">
            <select value={form.supervisorId} onChange={(e) => setForm({ ...form, supervisorId: e.target.value })}>
              <option value="">Sin supervisor</option>
              {supervisores.filter((s) => s.id !== form.id).map((s) => (
                <option key={s.id} value={s.id}>{s.nombre}</option>
              ))}
            </select>
          </Campo>
          <Campo etiqueta={modal === 'nuevo' ? 'Contraseña inicial' : 'Nueva contraseña'} requerido={modal === 'nuevo'} error={errores.password} ayuda="Minimo 8 caracteres">
            <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} autoComplete="new-password" />
          </Campo>
          <Campo etiqueta="Estado">
            <select value={String(form.activo)} onChange={(e) => setForm({ ...form, activo: e.target.value === 'true' })}>
              <option value="true">Activo</option>
              <option value="false">Inactivo</option>
            </select>
          </Campo>
        </div>
      </Modal>

      <Modal
        abierto={Boolean(reset)}
        titulo="Restablecer contraseña"
        subtitulo={reset?.nombre}
        onCerrar={() => setReset(null)}
        ancho={440}
        pie={
          <>
            <button type="button" className="btn btn-secundario" onClick={() => setReset(null)}>Cancelar</button>
            <button type="button" className="btn btn-primario" onClick={restablecer}>Restablecer</button>
          </>
        }
      >
        <Campo etiqueta="Nueva contraseña" requerido ayuda="El usuario debera cambiarla al iniciar sesion">
          <input type="password" value={nuevaClave} onChange={(e) => setNuevaClave(e.target.value)} autoComplete="new-password" />
        </Campo>
      </Modal>
    </>
  );
}
