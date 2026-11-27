const ZONA = 'America/Guatemala';

/** Formatea una fecha y hora ISO en formato guatemalteco. */
export function fechaHora(valor) {
  if (!valor) return '—';
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) return '—';
  return fecha.toLocaleString('es-GT', {
    timeZone: ZONA,
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function fecha(valor) {
  if (!valor) return '—';
  const f = valor.length <= 10 ? new Date(`${valor}T12:00:00`) : new Date(valor);
  if (Number.isNaN(f.getTime())) return '—';
  return f.toLocaleDateString('es-GT', { timeZone: ZONA, day: '2-digit', month: '2-digit', year: 'numeric' });
}

export function hora(valor) {
  if (!valor) return '';
  const f = new Date(valor);
  if (Number.isNaN(f.getTime())) return '';
  return f.toLocaleTimeString('es-GT', { timeZone: ZONA, hour: '2-digit', minute: '2-digit' });
}

/** Convierte un Date local a la cadena que espera el backend (sin zona horaria). */
export function aIsoLocal(fechaObj) {
  if (!fechaObj) return null;
  const d = new Date(fechaObj);
  const dos = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${dos(d.getMonth() + 1)}-${dos(d.getDate())}T${dos(d.getHours())}:${dos(d.getMinutes())}:00`;
}

export function aIsoFecha(fechaObj) {
  if (!fechaObj) return '';
  const d = new Date(fechaObj);
  const dos = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${dos(d.getMonth() + 1)}-${dos(d.getDate())}`;
}

/** Valor para <input type="datetime-local">. */
export function paraInputFechaHora(valor) {
  if (!valor) return '';
  const d = new Date(valor);
  if (Number.isNaN(d.getTime())) return '';
  const dos = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${dos(d.getMonth() + 1)}-${dos(d.getDate())}T${dos(d.getHours())}:${dos(d.getMinutes())}`;
}

export function hoyIso() {
  return aIsoFecha(new Date());
}

export function minutosAHoras(minutos) {
  if (!minutos || minutos <= 0) return '—';
  const h = Math.floor(minutos / 60);
  const m = Math.round(minutos % 60);
  return h > 0 ? `${h} h ${m} min` : `${m} min`;
}

/** Color semantico de cada estado de visita (usado en tablas, etiquetas y mapa). */
export function colorEstado(estado) {
  switch ((estado || '').toLowerCase()) {
    case 'pendiente':
      return { texto: '#92400e', fondo: '#fef3c7', punto: '#f59e0b' };
    case 'en curso':
    case 'en_curso':
      return { texto: '#1e40af', fondo: '#dbeafe', punto: '#3b82f6' };
    case 'finalizada':
      return { texto: '#065f46', fondo: '#d1fae5', punto: '#10b981' };
    case 'cancelada':
      return { texto: '#991b1b', fondo: '#fee2e2', punto: '#ef4444' };
    default:
      return { texto: '#374151', fondo: '#f3f4f6', punto: '#9ca3af' };
  }
}

export function capitalizar(texto) {
  if (!texto) return '';
  return texto.charAt(0).toUpperCase() + texto.slice(1);
}
