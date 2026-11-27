import api from './client.js';

/* ===================== Autenticacion y seguridad ===================== */
export const authApi = {
  login: (username, password) => api.post('/auth/login', { username, password }).then((r) => r.data),
  logout: () => api.post('/auth/logout').catch(() => null),
  yo: () => api.get('/auth/me').then((r) => r.data),
  cambiarPassword: (actual, nueva) => api.post('/auth/cambiar-password', { actual, nueva }).then((r) => r.data),
  configuracionPublica: () => api.get('/configuracion/publica').then((r) => r.data),
};

/* ===================== Usuarios, roles y permisos ===================== */
export const usuariosApi = {
  listar: (params) => api.get('/usuarios', { params }).then((r) => r.data),
  obtener: (id) => api.get(`/usuarios/${id}`).then((r) => r.data),
  crear: (datos) => api.post('/usuarios', datos).then((r) => r.data),
  actualizar: (id, datos) => api.put(`/usuarios/${id}`, datos).then((r) => r.data),
  estado: (id, activo) => api.patch(`/usuarios/${id}/estado`, { activo }).then((r) => r.data),
  resetPassword: (id, nueva, forzarCambio = true) =>
    api.post(`/usuarios/${id}/reset-password`, { nueva, forzarCambio }).then((r) => r.data),
  tecnicos: () => api.get('/usuarios/tecnicos').then((r) => r.data),
  roles: () => api.get('/roles').then((r) => r.data),
  permisos: () => api.get('/permisos').then((r) => r.data),
};

/* ===================== Clientes ===================== */
export const clientesApi = {
  listar: (params) => api.get('/clientes', { params }).then((r) => r.data),
  obtener: (id) => api.get(`/clientes/${id}`).then((r) => r.data),
  crear: (datos) => api.post('/clientes', datos).then((r) => r.data),
  actualizar: (id, datos) => api.put(`/clientes/${id}`, datos).then((r) => r.data),
  eliminar: (id) => api.delete(`/clientes/${id}`).then((r) => r.data),
  reactivar: (id) => api.patch(`/clientes/${id}/reactivar`).then((r) => r.data),
  mapa: () => api.get('/clientes/mapa').then((r) => r.data),
  tipos: () => api.get('/tipos-cliente').then((r) => r.data),
  crearTipo: (datos) => api.post('/tipos-cliente', datos).then((r) => r.data),
  actualizarTipo: (id, datos) => api.put(`/tipos-cliente/${id}`, datos).then((r) => r.data),
  estadoTipo: (id, activo) => api.patch(`/tipos-cliente/${id}/estado`, { activo }).then((r) => r.data),
};

/* ===================== Visitas ===================== */
export const visitasApi = {
  listar: (params) => api.get('/visitas', { params }).then((r) => r.data),
  obtener: (id) => api.get(`/visitas/${id}`).then((r) => r.data),
  crear: (datos) => api.post('/visitas', datos).then((r) => r.data),
  actualizar: (id, datos) => api.put(`/visitas/${id}`, datos).then((r) => r.data),
  cancelar: (id, motivo) => api.patch(`/visitas/${id}/cancelar`, { motivo }).then((r) => r.data),
  ingreso: (id, marcacion) => api.post(`/visitas/${id}/ingreso`, marcacion).then((r) => r.data),
  egreso: (id, marcacion) => api.post(`/visitas/${id}/egreso`, marcacion).then((r) => r.data),
  misVisitas: (params) => api.get('/visitas/mis-visitas', { params }).then((r) => r.data),
  evidenciaComentario: (id, urlOComentario) =>
    api.post(`/visitas/${id}/evidencias`, { tipo: 'COMENTARIO', urlOComentario }).then((r) => r.data),
  evidenciaUrl: (id, urlOComentario) =>
    api.post(`/visitas/${id}/evidencias`, { tipo: 'URL', urlOComentario }).then((r) => r.data),
  evidenciaArchivo: (id, archivo) => {
    const datos = new FormData();
    datos.append('archivo', archivo);
    return api
      .post(`/visitas/${id}/evidencias/archivo`, datos, { headers: { 'Content-Type': 'multipart/form-data' } })
      .then((r) => r.data);
  },
  reenviarReporte: (id) => api.post(`/visitas/${id}/reporte/reenviar`).then((r) => r.data),
  tipos: (soloActivos = false) => api.get('/tipos-visita', { params: { soloActivos } }).then((r) => r.data),
  crearTipo: (datos) => api.post('/tipos-visita', datos).then((r) => r.data),
  actualizarTipo: (id, datos) => api.put(`/tipos-visita/${id}`, datos).then((r) => r.data),
  estados: () => api.get('/estados-visita').then((r) => r.data),
};

/* ===================== Tablero ===================== */
export const dashboardApi = {
  resumen: (desde, hasta) => api.get('/dashboard/resumen', { params: { desde, hasta } }).then((r) => r.data),
};

/* ===================== Reportes ===================== */
export const reportesApi = {
  visitasPdf: '/reportes/visitas/pdf',
  visitasExcel: '/reportes/visitas/excel',
  clientesPdf: '/reportes/clientes/pdf',
  clientesExcel: '/reportes/clientes/excel',
  visitaPdf: (id) => `/reportes/visitas/${id}/pdf`,
  enviarCorreo: (id) => api.post(`/reportes/visitas/${id}/correo`).then((r) => r.data),
};

/* ===================== Auditoria y parametros ===================== */
export const auditoriaApi = {
  listar: (params) => api.get('/auditoria', { params }).then((r) => r.data),
  logins: (params) => api.get('/auditoria/logins', { params }).then((r) => r.data),
};

export const parametrosApi = {
  listar: () => api.get('/parametros').then((r) => r.data),
  actualizar: (clave, valor) => api.put(`/parametros/${clave}`, { valor }).then((r) => r.data),
};
