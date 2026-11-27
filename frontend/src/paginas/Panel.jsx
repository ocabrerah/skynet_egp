import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
  PieChart, Pie, Cell, LineChart, Line,
} from 'recharts';
import { dashboardApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { Cargando, Tarjeta, TituloPagina, Vacio } from '../components/UI.jsx';
import Mapa from '../components/Mapa.jsx';
import { aIsoFecha, colorEstado, fecha, minutosAHoras } from '../utils/formato.js';

const COLORES_ESTADO = ['#f59e0b', '#647d74', '#427862', '#ef4444', '#727b74'];

/** Tu operación, de un vistazo (RF-11). Indicadores, graficos y mapa del dia. */
export default function Panel() {
  const { usuario, puedeAlguno } = useAuth();
  const [rango, setRango] = useState(() => {
    const fin = new Date();
    const inicio = new Date();
    inicio.setDate(inicio.getDate() - 29);
    return { desde: aIsoFecha(inicio), hasta: aIsoFecha(fin) };
  });
  const [datos, setDatos] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  const cargar = useCallback(async () => {
    setCargando(true);
    setError('');
    try {
      const r = await dashboardApi.resumen(rango.desde, rango.hasta);
      setDatos(r);
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, [rango]);

  useEffect(() => {
    document.title = 'Tablero | SkyNet S.A.';
    cargar();
  }, [cargar]);

  const marcadores = useMemo(
    () =>
      (datos?.mapa || []).map((v) => ({
        id: v.id,
        lat: v.latitud,
        lng: v.longitud,
        titulo: v.cliente,
        direccion: v.direccion,
        estado: v.estado,
      })),
    [datos],
  );

  const porDia = useMemo(
    () =>
      (datos?.porDia || []).map((d) => ({
        dia: fecha(d.fecha).slice(0, 5),
        Programadas: d.total,
        Finalizadas: d.finalizadas,
      })),
    [datos],
  );

  const porEstado = useMemo(
    () => (datos?.porEstado || []).map((e) => ({ nombre: e.estado, valor: e.total })),
    [datos],
  );

  const porTecnico = useMemo(
    () =>
      (datos?.porTecnico || []).map((t) => ({
        nombre: t.nombre?.split(' ')[0] || 'Tecnico',
        Total: t.total,
        Finalizadas: t.finalizadas,
        Pendientes: t.pendientes,
      })),
    [datos],
  );

  if (cargando && !datos) return <Cargando texto="Calculando indicadores..." />;

  return (
    <>
      <section className="bienvenida">
        <div>
          <span className="bienvenida-kicker">SKYNET / OPERACIÓN</span>
          <h2>Todo listo para una<br />buena jornada.</h2>
          <p>{usuario?.nombre?.split(' ')[0] || 'Bienvenido'}, aquí tienes el pulso de tu equipo y las visitas de tu operación.</p>
          {puedeAlguno(['VISITA_VER_TODAS', 'VISITA_EJECUTAR']) && <Link className="btn btn-menta" to="/visitas">Consultar la agenda <span aria-hidden="true">↗</span></Link>}
        </div>
        <div className="bienvenida-resumen"><span>AGENDA DE HOY</span><strong>{datos?.visitasHoy ?? 0}</strong><p>visitas programadas</p><span className="bienvenida-linea">Clientes · Equipo · Seguimiento</span></div>
      </section>
      <TituloPagina
        titulo="Tu operación, de un vistazo"
        descripcion="Resumen operativo de visitas tecnicas, cumplimiento del equipo y ubicacion de clientes."
        requisito="RF-11 · DASHBOARD_VER"
        acciones={
          <div className="filtro-rango">
            <input
              type="date"
              value={rango.desde}
              max={rango.hasta}
              onChange={(e) => setRango({ ...rango, desde: e.target.value })}
              aria-label="Desde"
            />
            <span>a</span>
            <input
              type="date"
              value={rango.hasta}
              min={rango.desde}
              onChange={(e) => setRango({ ...rango, hasta: e.target.value })}
              aria-label="Hasta"
            />
            <button type="button" className="btn btn-secundario" onClick={cargar}>
              Actualizar
            </button>
          </div>
        }
      />

      {error && <div className="alerta alerta-error">{error}</div>}

      <div className="rejilla-tarjetas">
        <Tarjeta titulo="Visitas del periodo" valor={datos?.totalVisitas ?? 0} detalle={`${rango.desde} a ${rango.hasta}`} color="#202824" icono="▣" />
        <Tarjeta titulo="Pendientes" valor={datos?.pendientes ?? 0} detalle="Por atender" color="#f59e0b" icono="◷" />
        <Tarjeta titulo="En curso" valor={datos?.enCurso ?? 0} detalle="Tecnico en el sitio" color="#647d74" icono="➜" />
        <Tarjeta titulo="Finalizadas" valor={datos?.finalizadas ?? 0} detalle={`Cumplimiento ${datos?.cumplimiento ?? 0}%`} color="#427862" icono="✓" />
        <Tarjeta titulo="Visitas de hoy" valor={datos?.visitasHoy ?? 0} detalle="Agenda del dia" color="#727b74" icono="◉" />
        <Tarjeta titulo="Clientes activos" valor={datos?.clientesActivos ?? 0} detalle="Cartera vigente" color="#647d74" icono="◍" />
      </div>

      <div className="rejilla-doble">
        <section className="panel-tarjeta">
          <header>
            <h3>Visitas por dia</h3>
            <span>Programadas frente a finalizadas</span>
          </header>
          <div style={{ height: 280 }}>
            {porDia.length ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={porDia} margin={{ top: 8, right: 8, left: -18, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis dataKey="dia" tick={{ fontSize: 11 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Legend />
                  <Bar dataKey="Programadas" fill="#bdd8cf" radius={[4, 4, 0, 0]} />
                  <Bar dataKey="Finalizadas" fill="#427862" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <Vacio titulo="Sin visitas en el rango" mensaje="Ajuste las fechas para ver informacion." />
            )}
          </div>
        </section>

        <section className="panel-tarjeta">
          <header>
            <h3>Distribucion por estado</h3>
            <span>Composicion de la agenda</span>
          </header>
          <div style={{ height: 280 }}>
            {porEstado.length ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={porEstado} dataKey="valor" nameKey="nombre" innerRadius={55} outerRadius={95} paddingAngle={3}>
                    {porEstado.map((e, i) => (
                      <Cell key={e.nombre} fill={colorEstado(e.nombre).punto || COLORES_ESTADO[i % COLORES_ESTADO.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend verticalAlign="bottom" iconType="circle" />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <Vacio titulo="Sin datos" mensaje="No hay visitas registradas en el rango." />
            )}
          </div>
        </section>
      </div>

      <div className="rejilla-doble">
        <section className="panel-tarjeta">
          <header>
            <h3>Productividad por tecnico</h3>
            <span>Visitas asignadas y finalizadas</span>
          </header>
          <div style={{ height: 280 }}>
            {porTecnico.length ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={porTecnico} layout="vertical" margin={{ top: 8, right: 16, left: 8, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                  <XAxis type="number" allowDecimals={false} tick={{ fontSize: 11 }} />
                  <YAxis type="category" dataKey="nombre" width={80} tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Legend />
                  <Bar dataKey="Finalizadas" stackId="a" fill="#427862" radius={[0, 4, 4, 0]} />
                  <Bar dataKey="Pendientes" stackId="a" fill="#f59e0b" radius={[0, 4, 4, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <Vacio titulo="Sin asignaciones" mensaje="No hay tecnicos con visitas en el rango." />
            )}
          </div>
        </section>

        <section className="panel-tarjeta">
          <header>
            <h3>Ubicacion de las visitas</h3>
            <span>{marcadores.length} punto(s) en el mapa</span>
          </header>
          <Mapa marcadores={marcadores} altura={280} />
        </section>
      </div>

      <div className="rejilla-tarjetas tres">
        <Tarjeta titulo="Promedio de atencion" valor={minutosAHoras(datos?.promedioMinutos)} detalle="Duracion entre ingreso y egreso" color="#202824" icono="◷" />
        <Tarjeta titulo="Visitas del mes" valor={datos?.visitasMes ?? 0} detalle="Mes calendario en curso" color="#647d74" icono="⌾" />
        <Tarjeta titulo="Tecnicos activos" valor={datos?.tecnicosActivos ?? 0} detalle="Personal disponible" color="#727b74" icono="⚇" />
      </div>

      {datos && (
        <section className="panel-tarjeta">
          <header>
            <h3>Tendencia de cumplimiento</h3>
            <span>Relacion porcentual diaria</span>
          </header>
          <div style={{ height: 200 }}>
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={porDia} margin={{ top: 8, right: 16, left: -18, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="dia" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Line type="monotone" dataKey="Finalizadas" stroke="#202824" strokeWidth={2} dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </section>
      )}
    </>
  );
}
