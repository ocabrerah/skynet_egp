import axios from 'axios';

/**
 * Cliente HTTP unico de la aplicacion.
 * RNF-02: ninguna pantalla llama directamente a un microservicio; todo pasa por el API Gateway.
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

const TOKEN_KEY = 'skynet.token';
const SESION_KEY = 'skynet.sesion';

export const sesion = {
  token: () => localStorage.getItem(TOKEN_KEY),
  guardar: (token, usuario) => {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(SESION_KEY, JSON.stringify(usuario || null));
  },
  usuario: () => {
    try {
      return JSON.parse(localStorage.getItem(SESION_KEY) || 'null');
    } catch {
      return null;
    }
  },
  limpiar: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(SESION_KEY);
  },
};

// Adjunta el token JWT en cada peticion autenticada.
api.interceptors.request.use((config) => {
  const token = sesion.token();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

/** Error normalizado para mostrar mensajes en espanol al usuario. */
export class ErrorApi extends Error {
  constructor(mensaje, estado, detalles) {
    super(mensaje);
    this.estado = estado;
    this.detalles = detalles || [];
  }
}

// Traduce las respuestas de error del backend a mensajes entendibles.
api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const estado = error.response?.status || 0;
    const cuerpo = error.response?.data;
    let mensaje = cuerpo?.mensaje || cuerpo?.message || error.message;
    const detalles = [];

    if (Array.isArray(cuerpo?.errores)) {
      cuerpo.errores.forEach((e) => detalles.push(e.mensaje || e.mensajeError || String(e)));
    }
    if (!mensaje || typeof mensaje !== 'string') mensaje = 'Ocurrio un error inesperado';

    if (estado === 401) mensaje = 'Su sesion expiro o las credenciales no son validas';
    if (estado === 403) mensaje = cuerpo?.mensaje || 'No tiene permisos para realizar esta accion';
    if (estado === 0) mensaje = 'No fue posible comunicarse con el servidor';
    if (estado === 502 || estado === 503) mensaje = 'El servicio no esta disponible en este momento';

    if (estado === 401 && !window.location.pathname.startsWith('/login')) {
      sesion.limpiar();
      window.dispatchEvent(new Event('skynet:sesion-expirada'));
    }

    return Promise.reject(new ErrorApi(mensaje, estado, detalles));
  },
);

/** Descarga un archivo binario (PDF/Excel) conservando el nombre que envia el servidor. */
export async function descargarArchivo(ruta, nombreSugerido, params) {
  const respuesta = await api.get(ruta, { params, responseType: 'blob' });
  const disposicion = respuesta.headers['content-disposition'] || '';
  let nombre = nombreSugerido;
  const coincidencia = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(disposicion);
  if (coincidencia) nombre = decodeURIComponent(coincidencia[1]);

  const url = window.URL.createObjectURL(new Blob([respuesta.data]));
  const enlace = document.createElement('a');
  enlace.href = url;
  enlace.download = nombre;
  document.body.appendChild(enlace);
  enlace.click();
  enlace.remove();
  window.URL.revokeObjectURL(url);
  return nombre;
}

export function mensajeDeError(error) {
  if (!error) return 'Error desconocido';
  return error.detalles?.length ? `${error.message}: ${error.detalles.join(', ')}` : error.message;
}

export default api;
