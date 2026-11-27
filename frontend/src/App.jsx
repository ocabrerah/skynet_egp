import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext.jsx';
import Layout from './components/Layout.jsx';
import { Cargando } from './components/UI.jsx';
import Login from './paginas/Login.jsx';
import Perfil from './paginas/Perfil.jsx';
import Panel from './paginas/Panel.jsx';
import Clientes from './paginas/Clientes.jsx';
import Visitas from './paginas/Visitas.jsx';
import MisVisitas from './paginas/MisVisitas.jsx';
import Reportes from './paginas/Reportes.jsx';
import Catalogos from './paginas/Catalogos.jsx';
import Usuarios from './paginas/Usuarios.jsx';
import Parametros from './paginas/Parametros.jsx';
import Auditoria from './paginas/Auditoria.jsx';

/** Ruta protegida: exige sesion valida y, opcionalmente, un permiso concreto. */
function Protegida({ children, permiso }) {
  const { autenticado, cargando, puedeAlguno } = useAuth();
  if (cargando) return <Cargando texto="Validando sesion..." />;
  if (!autenticado) return <Navigate to="/login" replace />;
  if (permiso && !puedeAlguno(permiso)) {
    return (
      <div className="sin-acceso">
        <h2>Acceso restringido</h2>
        <p>Su rol no tiene el permiso necesario para abrir esta pantalla.</p>
      </div>
    );
  }
  return children;
}

/** Pantalla inicial segun los permisos del usuario. */
function Inicio() {
  const { puede } = useAuth();
  if (puede('DASHBOARD_VER')) return <Navigate to="/panel" replace />;
  if (puede('VISITA_EJECUTAR')) return <Navigate to="/mis-visitas" replace />;
  return <Navigate to="/clientes" replace />;
}

export default function App() {
  const { autenticado } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={autenticado ? <Navigate to="/" replace /> : <Login />} />
      <Route
        path="/"
        element={
          <Protegida>
            <Layout />
          </Protegida>
        }
      >
        <Route index element={<Inicio />} />
        <Route path="perfil" element={<Perfil />} />
        <Route path="panel" element={<Protegida permiso="DASHBOARD_VER"><Panel /></Protegida>} />
        <Route path="clientes" element={<Protegida permiso="CLIENTE_VER"><Clientes /></Protegida>} />
        <Route path="visitas" element={<Protegida permiso={['VISITA_VER_TODAS', 'VISITA_EJECUTAR']}><Visitas /></Protegida>} />
        <Route path="mis-visitas" element={<Protegida permiso="VISITA_EJECUTAR"><MisVisitas /></Protegida>} />
        <Route path="reportes" element={<Protegida permiso="REPORTE_VER"><Reportes /></Protegida>} />
        <Route path="catalogos" element={<Protegida permiso={['CATALOGO_VER', 'CATALOGO_GESTIONAR']}><Catalogos /></Protegida>} />
        <Route path="usuarios" element={<Protegida permiso="USUARIO_VER"><Usuarios /></Protegida>} />
        <Route path="parametros" element={<Protegida permiso={['PARAMETRO_VER', 'PARAMETRO_GESTIONAR']}><Parametros /></Protegida>} />
        <Route path="auditoria" element={<Protegida permiso="AUDITORIA_VER"><Auditoria /></Protegida>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
