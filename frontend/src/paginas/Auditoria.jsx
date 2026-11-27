import { useCallback, useEffect, useState } from 'react';
import { auditoriaApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { Cargando, Paginacion, TituloPagina, Vacio } from '../components/UI.jsx';
import { fechaHora } from '../utils/formato.js';

function tonoAccion(accion) {
  const a = (accion || '').toUpperCase();
  if (a.includes('CREAR') || a.includes('INSERT') || a.includes('LOGIN')) return 'exito';
  if (a.includes('ELIMINAR') || a.includes('CANCELAR') || a.includes('BAJA')) return 'peligro';
  if (a.includes('ACTUALIZAR') || a.includes('EDITAR')) return 'info';
  return 'neutro';
}

/** Consulta de bitacoras de auditoria y de inicios de sesion (RF-12). */
export default function Auditoria() {
  const [pestana, setPestana] = useState('auditoria');
  const [pagina, setPagina] = useState(0);
  const [datos, setDatos] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  const cargar = useCallback(async () => {
    setCargando(true);
    setError('');
    try {
      const api = pestana === 'auditoria' ? auditoriaApi.listar : auditoriaApi.logins;
      setDatos(await api({ pagina, tamano: 15 }));
    } catch (e) {
      setError(mensajeDeError(e));
      setDatos(null);
    } finally {
      setCargando(false);
    }
  }, [pestana, pagina]);

  useEffect(() => {
    document.title = 'Auditoria | SkyNet S.A.';
    cargar();
  }, [cargar]);

  const lista = datos?.contenido || [];

  return (
    <>
      <TituloPagina
        titulo="Bitacoras del sistema"
        descripcion="Rastro de cada operacion realizada y de los intentos de inicio de sesion."
        requisito="RF-12 · AUDITORIA_VER"
        acciones={
          <div className="segmentado">
            <button type="button" className={pestana === 'auditoria' ? 'activo' : ''} onClick={() => { setPagina(0); setPestana('auditoria'); }}>
              Operaciones
            </button>
            <button type="button" className={pestana === 'logins' ? 'activo' : ''} onClick={() => { setPagina(0); setPestana('logins'); }}>
              Inicios de sesion
            </button>
          </div>
        }
      />

      {error && <div className="alerta alerta-error">{error}</div>}
      {cargando ? (
        <Cargando />
      ) : lista.length === 0 ? (
        <Vacio titulo="Sin registros" mensaje="La bitacora no tiene movimientos para mostrar." />
      ) : (
        <div className="tabla-contenedor">
          <table className="tabla tabla-compacta">
            <thead>
              {pestana === 'auditoria' ? (
                <tr>
                  <th>Fecha y hora</th>
                  <th>Usuario</th>
                  <th>Accion</th>
                  <th>Entidad</th>
                  <th>Detalle</th>
                  <th>IP</th>
                </tr>
              ) : (
                <tr>
                  <th>Fecha y hora</th>
                  <th>Usuario</th>
                  <th>Rol</th>
                  <th>Resultado</th>
                  <th>IP</th>
                </tr>
              )}
            </thead>
            <tbody>
              {lista.map((r) => (
                <tr key={r.id}>
                  <td className="mono">{fechaHora(r.fechaHora)}</td>
                  <td>{r.usuario || r.username || '—'}</td>
                  {pestana === 'auditoria' ? (
                    <>
                      <td><span className={`badge badge-${tonoAccion(r.accion)}`}>{r.accion}</span></td>
                      <td>{r.entidad}{r.entidadId ? ` #${r.entidadId}` : ''}</td>
                      <td className="detalle-celda">{r.detalle || '—'}</td>
                      <td className="mono subtexto">{r.ip || '—'}</td>
                    </>
                  ) : (
                    <>
                      <td>{r.rol || '—'}</td>
                      <td>{r.exitoso === false ? <span className="badge badge-peligro">Fallido</span> : <span className="badge badge-exito">Exitoso</span>}</td>
                      <td className="mono subtexto">{r.ip || '—'}</td>
                    </>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
          <Paginacion pagina={datos?.pagina || 0} totalPaginas={datos?.totalPaginas || 0} totalElementos={datos?.totalElementos || 0} onChange={setPagina} />
        </div>
      )}
    </>
  );
}
