import { useEffect, useState } from 'react';
import { authApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Badge, Campo, TituloPagina } from '../components/UI.jsx';
import { fechaHora } from '../utils/formato.js';

/** Datos del usuario y cambio de contraseña (RF-14). */
export default function Perfil() {
  const { usuario, recargar } = useAuth();
  const toast = useToast();
  const [form, setForm] = useState({ actual: '', nueva: '', confirmar: '' });
  const [errores, setErrores] = useState({});
  const [guardando, setGuardando] = useState(false);

  useEffect(() => {
    document.title = 'Mi perfil | SkyNet S.A.';
  }, []);

  const cambiarClave = async (evento) => {
    evento.preventDefault();
    const e = {};
    if (!form.actual) e.actual = 'Ingrese su contraseña actual';
    if (form.nueva.length < 8) e.nueva = 'La nueva contraseña debe tener al menos 8 caracteres';
    if (form.nueva !== form.confirmar) e.confirmar = 'Las contraseñas no coinciden';
    if (form.nueva && form.nueva === form.actual) e.nueva = 'La nueva contraseña debe ser diferente';
    setErrores(e);
    if (Object.keys(e).length) return;

    setGuardando(true);
    try {
      await authApi.cambiarPassword(form.actual, form.nueva);
      toast.exito('Contraseña actualizada correctamente');
      setForm({ actual: '', nueva: '', confirmar: '' });
      await recargar();
    } catch (err) {
      toast.error(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  };

  return (
    <>
      <TituloPagina titulo="Mi perfil" descripcion="Datos de su cuenta y seguridad de acceso." requisito="RF-14" />
      <div className="rejilla-doble">
        <section className="panel-tarjeta">
          <header>
            <h3>Datos de la cuenta</h3>
            <span>Informacion registrada en el sistema</span>
          </header>
          <dl className="lista-datos">
            <div><dt>Nombre</dt><dd>{usuario?.nombre}</dd></div>
            <div><dt>Usuario</dt><dd className="mono">{usuario?.username}</dd></div>
            <div><dt>Correo</dt><dd>{usuario?.email}</dd></div>
            <div><dt>Rol</dt><dd><Badge tono="info">{usuario?.rol}</Badge></dd></div>
            <div><dt>Ultimo acceso</dt><dd>{usuario?.ultimoAcceso ? fechaHora(usuario.ultimoAcceso) : '—'}</dd></div>
            <div><dt>Estado</dt><dd>{usuario?.activo ? <Badge tono="exito">Activo</Badge> : <Badge tono="peligro">Inactivo</Badge>}</dd></div>
          </dl>
          {usuario?.debeCambiarPassword && (
            <div className="alerta alerta-aviso">
              Por seguridad debe cambiar su contraseña inicial antes de continuar operando.
            </div>
          )}
          <div className="permisos-lista">
            <span className="campo-etiqueta">Permisos asignados</span>
            <div className="chips-estado">
              {(usuario?.permisos || []).map((p) => (
                <span key={p} className="chip">{p}</span>
              ))}
            </div>
          </div>
        </section>

        <section className="panel-tarjeta">
          <header>
            <h3>Cambiar contraseña</h3>
            <span>Minimo 8 caracteres, con mayusculas, minusculas y numeros</span>
          </header>
          <form onSubmit={cambiarClave} className="formulario-columna" noValidate>
            <Campo etiqueta="Contraseña actual" requerido error={errores.actual}>
              <input type="password" autoComplete="current-password" value={form.actual} onChange={(e) => setForm({ ...form, actual: e.target.value })} />
            </Campo>
            <Campo etiqueta="Nueva contraseña" requerido error={errores.nueva}>
              <input type="password" autoComplete="new-password" value={form.nueva} onChange={(e) => setForm({ ...form, nueva: e.target.value })} />
            </Campo>
            <Campo etiqueta="Confirmar nueva contraseña" requerido error={errores.confirmar}>
              <input type="password" autoComplete="new-password" value={form.confirmar} onChange={(e) => setForm({ ...form, confirmar: e.target.value })} />
            </Campo>
            <button type="submit" className="btn btn-primario" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Actualizar contraseña'}
            </button>
          </form>
        </section>
      </div>
    </>
  );
}
