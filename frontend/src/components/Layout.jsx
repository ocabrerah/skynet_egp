import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import Icono from './Icono.jsx';
import { Confirmar } from './UI.jsx';

/**
 * Estructura general: barra lateral de navegacion + area de contenido.
 * Cada opcion declara el permiso que la habilita (RBAC, RF-02).
 */
const MENU = [
  { ruta: '/panel', etiqueta: 'Tablero', icono: 'panel', permiso: 'DASHBOARD_VER' },
  { ruta: '/clientes', etiqueta: 'Clientes', icono: 'clientes', permiso: 'CLIENTE_VER' },
  { ruta: '/visitas', etiqueta: 'Visitas', icono: 'visitas', permiso: ['VISITA_VER_TODAS', 'VISITA_EJECUTAR'] },
  { ruta: '/mis-visitas', etiqueta: 'Mis visitas', icono: 'check', permiso: 'VISITA_EJECUTAR', soloTecnico: true },
  { ruta: '/reportes', etiqueta: 'Reportes', icono: 'reportes', permiso: 'REPORTE_VER' },
  { ruta: '/catalogos', etiqueta: 'Catálogos', icono: 'catalogos', permiso: ['CATALOGO_VER', 'CATALOGO_GESTIONAR'] },
  { ruta: '/usuarios', etiqueta: 'Usuarios', icono: 'usuarios', permiso: 'USUARIO_VER' },
  { ruta: '/parametros', etiqueta: 'Parámetros', icono: 'ajustes', permiso: ['PARAMETRO_VER', 'PARAMETRO_GESTIONAR'] },
  { ruta: '/auditoria', etiqueta: 'Auditoría', icono: 'reloj', permiso: 'AUDITORIA_VER' },
];

export default function Layout() {
  const { usuario, cerrarSesion, puedeAlguno, esTecnico } = useAuth();
  const [menuAbierto, setMenuAbierto] = useState(false);
  const [confirmarSalida, setConfirmarSalida] = useState(false);
  const navegar = useNavigate();
  useEffect(() => {
    const cerrarConEscape = (e) => { if (e.key === 'Escape') setMenuAbierto(false); };
    window.addEventListener('keydown', cerrarConEscape);
    return () => window.removeEventListener('keydown', cerrarConEscape);
  }, []);

  const salir = async () => {
    setConfirmarSalida(false);
    await cerrarSesion();
    navegar('/login', { replace: true });
  };

  const iniciales = (usuario?.nombre || '?')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0])
    .join('')
    .toUpperCase();

  return (
    <div className="app">
      <a className="saltar-contenido" href="#contenido-principal">Saltar al contenido</a>
      {menuAbierto && <button className="menu-velo" aria-label="Cerrar menú" onClick={() => setMenuAbierto(false)} />}
      <aside id="navegacion-principal" className={`lateral ${menuAbierto ? 'lateral-abierta' : ''}`}>
        <div className="marca">
  <img src="/logo_black.png" alt="SkyNet S.A." className="marca-logo-lateral" />
</div>

        <nav className="menu" aria-label="Navegación principal">
          <span className="menu-seccion">ESPACIO DE TRABAJO</span>
          {MENU.filter((opcion) => {
            if (opcion.soloTecnico && !esTecnico) return false;
            return puedeAlguno(opcion.permiso);
          }).map((opcion) => (
            <NavLink
              key={opcion.ruta}
              to={opcion.ruta}
              className={({ isActive }) => `menu-item ${isActive ? 'activo' : ''}`}
              onClick={() => setMenuAbierto(false)}
            >
              <span className="menu-icono"><Icono nombre={opcion.icono} /></span>
              {opcion.etiqueta}
            </NavLink>
          ))}
        </nav>

        <div className="lateral-pie">
          <NavLink to="/perfil" className="menu-item" onClick={() => setMenuAbierto(false)}>
            <span className="menu-icono"><Icono nombre="usuarios" /></span>
            Mi perfil
          </NavLink>
          <button type="button" className="menu-item" onClick={() => setConfirmarSalida(true)}>
            <span className="menu-icono"><Icono nombre="salir" /></span>
            Cerrar sesión
          </button>
        </div>
      </aside>

      <div className="contenido">
        <header className="topbar">
          <button type="button" className="btn-icono solo-movil" onClick={() => setMenuAbierto((v) => !v)} aria-label="Abrir menú" aria-expanded={menuAbierto} aria-controls="navegacion-principal">
            <Icono nombre="menu" />
          </button>
          <div className="topbar-titulo">SkyNet <span className="topbar-separador">/</span> Clientes y visitas técnicas</div>
          <div className="topbar-usuario">
            <div className="avatar">{iniciales}</div>
            <div className="topbar-datos">
              <strong>{usuario?.nombre}</strong>
              <span>{usuario?.rol}</span>
            </div>
          </div>
        </header>

        <main id="contenido-principal" className="principal" tabIndex={-1}>
          <Outlet />
        </main>
      </div>

      <Confirmar
        abierto={confirmarSalida}
        titulo="Cerrar sesión"
        mensaje="Se cerrará su sesión en este equipo. ¿Desea continuar?"
        textoBoton="Cerrar sesión"
        onConfirmar={salir}
        onCancelar={() => setConfirmarSalida(false)}
      />
    </div>
  );
}
