/** Iconos de trazo uniforme, sin dependencias adicionales. */
const TRAZOS = {
  panel: 'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
  clientes: 'M12 3a5 5 0 1 0 0 10a5 5 0 1 0 0-10 M4 21v-2a8 6 0 0 1 16 0v2',
  visitas: 'M5 5h14v16H5z M8 3v4 M16 3v4 M5 10h14 M9 14h2 M13 17h2',
  check: 'M5 12l4 4L19 6',
  reportes: 'M6 3h9l4 4v14H6z M14 3v5h5 M9 12h7 M9 16h7',
  catalogos: 'M4 5h16 M4 12h16 M4 19h16',
  usuarios: 'M9 4a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M2 21v-2a7 5 0 0 1 14 0v2 M17 4a4 4 0 0 1 0 8 M18 15a5 4 0 0 1 4 4v2',
  ajustes: 'M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M12 2v3 M12 19v3 M2 12h3 M19 12h3 M5 5l2 2 M17 17l2 2 M5 19l2-2 M17 7l2-2',
  reloj: 'M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0-20 M12 6v6l4 2',
  salir: 'M9 3H4v18h5 M9 12h12 M17 8l4 4-4 4',
  menu: 'M3 5h18 M3 12h18 M3 19h18',
};
export default function Icono({ nombre }) {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={TRAZOS[nombre] || TRAZOS.panel} /></svg>;
}
