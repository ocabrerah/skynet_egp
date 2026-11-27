import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { mensajeDeError } from '../api/client.js';

/** Pantalla de acceso (RF-01). */
export default function Login() {
  const { iniciarSesion } = useAuth();
  const navegar = useNavigate();
  const [form, setForm] = useState({ username: '', password: '' });
  const [verClave, setVerClave] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    document.title = 'Ingreso | SkyNet S.A.';
  }, []);

  const enviar = async (evento) => {
    evento.preventDefault();
    setError('');
    if (!form.username.trim() || !form.password) {
      setError('Ingrese su usuario y su contraseña');
      return;
    }
    setEnviando(true);
    try {
      await iniciarSesion(form.username.trim(), form.password);
      navegar('/', { replace: true });
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="login">
      <section className="login-arte">
        <div className="login-marca">
          <img src="/logo.png" alt="SkyNet S.A." className="marca-logo-img" />
        </div>
        <h1>El trabajo en campo, bien conectado.</h1>
        <p>
          Planifique visitas, registre el ingreso y egreso de los tecnicos en campo y obtenga reportes en PDF y
          Excel con un solo clic.
        </p>
        <ul className="login-lista">
          <li>Control de acceso por roles</li>
          <li>Bitacora de auditoria de cada operacion</li>
          <li>Reportes automaticos por correo electronico</li>
          <li>Mapa de clientes y visitas del dia</li>
        </ul>
        <span className="login-pie">SkyNet S.A. · Gestión de visitas técnicas</span>
      </section>

      <section className="login-formulario">
        <form onSubmit={enviar} className="login-caja" noValidate>
          <h2>Bienvenido de nuevo</h2>
          <p className="login-sub">Ingrese sus credenciales corporativas para continuar.</p>

          {error && <div className="alerta alerta-error">{error}</div>}

          <label className="campo">
            <span className="campo-etiqueta">Usuario</span>
            <input
              type="text"
              autoComplete="username"
              autoFocus
              value={form.username}
              onChange={(e) => setForm({ ...form, username: e.target.value })}
              placeholder="usuario"
            />
          </label>

          <label className="campo">
            <span className="campo-etiqueta">Contraseña</span>
            <div className="campo-clave">
              <input
                type={verClave ? 'text' : 'password'}
                autoComplete="current-password"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="••••••••"
              />
              <button type="button" className="btn-ojo" onClick={() => setVerClave((v) => !v)}>
                {verClave ? 'Ocultar' : 'Ver'}
              </button>
            </div>
          </label>

          <button type="submit" className="btn btn-primario btn-bloque" disabled={enviando}>
            {enviando ? 'Validando...' : 'Entrar al sistema'}
          </button>

          <div className="login-ayuda"><strong>Acceso privado</strong><span>¿Necesitas una cuenta? Contacta al administrador de SkyNet.</span></div>
        </form>
      </section>
    </div>
  );
}
