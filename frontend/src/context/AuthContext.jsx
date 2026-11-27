import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/servicios.js';
import { sesion } from '../api/client.js';

const AuthContext = createContext(null);

/**
 * Manejo central de la sesion y de los permisos del usuario autenticado.
 * RF-02 / RNF-03: la interfaz oculta las opciones que el rol no puede usar,
 * pero el control definitivo siempre lo aplica el backend.
 */
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => sesion.usuario());
  const [cargando, setCargando] = useState(Boolean(sesion.token()));

  const cerrarSesionLocal = useCallback(() => {
    sesion.limpiar();
    setUsuario(null);
  }, []);

  // Revalida la sesion guardada al iniciar la aplicacion.
  useEffect(() => {
    let activo = true;
    if (!sesion.token()) {
      setCargando(false);
      return undefined;
    }
    authApi
      .yo()
      .then((datos) => {
        if (!activo) return;
        sesion.guardar(sesion.token(), datos);
        setUsuario(datos);
      })
      .catch(() => activo && cerrarSesionLocal())
      .finally(() => activo && setCargando(false));
    return () => {
      activo = false;
    };
  }, [cerrarSesionLocal]);

  // Si el backend responde 401 en cualquier pantalla, se cierra la sesion.
  useEffect(() => {
    const manejador = () => cerrarSesionLocal();
    window.addEventListener('skynet:sesion-expirada', manejador);
    return () => window.removeEventListener('skynet:sesion-expirada', manejador);
  }, [cerrarSesionLocal]);

  const iniciarSesion = useCallback(async (username, password) => {
    const datos = await authApi.login(username, password);
    sesion.guardar(datos.token, datos.usuario);
    setUsuario(datos.usuario);
    return datos.usuario;
  }, []);

  const cerrarSesion = useCallback(async () => {
    await authApi.logout();
    cerrarSesionLocal();
  }, [cerrarSesionLocal]);

  const puede = useCallback(
    (permiso) => {
      if (!permiso) return true;
      if (usuario?.rol === 'ADMINISTRADOR') return true;
      return Boolean(usuario?.permisos?.includes(permiso));
    },
    [usuario],
  );

  const puedeAlguno = useCallback(
    (lista) => (Array.isArray(lista) ? lista.some((p) => puede(p)) : puede(lista)),
    [puede],
  );

  const valor = useMemo(
    () => ({
      usuario,
      cargando,
      autenticado: Boolean(usuario),
      iniciarSesion,
      cerrarSesion,
      puede,
      puedeAlguno,
      esTecnico: usuario?.rol === 'TECNICO',
      esAdmin: usuario?.rol === 'ADMINISTRADOR',
      esSupervisor: usuario?.rol === 'SUPERVISOR',
      recargar: () => authApi.yo().then((d) => { sesion.guardar(sesion.token(), d); setUsuario(d); return d; }),
    }),
    [usuario, cargando, iniciarSesion, cerrarSesion, puede, puedeAlguno],
  );

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const contexto = useContext(AuthContext);
  if (!contexto) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return contexto;
}
