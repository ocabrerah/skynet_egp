import { useEffect, useState } from 'react';
import { parametrosApi } from '../api/servicios.js';
import { mensajeDeError } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../components/Toast.jsx';
import { Cargando, TituloPagina, Vacio } from '../components/UI.jsx';
import { fechaHora } from '../utils/formato.js';

/** Parametros del sistema: horarios, datos de la empresa, clave de mapas y plantilla de correo (RF-13). */
export default function Parametros() {
  const { puede } = useAuth();
  const toast = useToast();
  const gestionar = puede('PARAMETRO_GESTIONAR');
  const [items, setItems] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [edicion, setEdicion] = useState(null);
  const [valor, setValor] = useState('');
  const [guardando, setGuardando] = useState(false);

  const cargar = async () => {
    setCargando(true);
    try {
      setItems((await parametrosApi.listar()) || []);
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    document.title = 'Parametros | SkyNet S.A.';
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const editar = (p) => {
    setEdicion(p.clave);
    setValor(p.valor || '');
  };

  const guardar = async (clave) => {
    setGuardando(true);
    try {
      await parametrosApi.actualizar(clave, valor);
      toast.exito('Parametro actualizado');
      setEdicion(null);
      cargar();
    } catch (e) {
      toast.error(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  };

  if (cargando) return <Cargando texto="Cargando parametros..." />;

  return (
    <>
      <TituloPagina
        titulo="Parametros del sistema"
        descripcion="Valores de configuracion usados por los reportes, el correo y el mapa."
        requisito="RF-13 · PARAMETRO_VER"
      />

      {items.length === 0 ? (
        <Vacio titulo="Sin parametros" mensaje="No se encontraron parametros configurados." />
      ) : (
        <div className="lista-parametros">
          {items.map((p) => (
            <div key={p.clave} className="parametro">
              <div className="parametro-info">
                <code>{p.clave}</code>
                <p>{p.descripcion}</p>
                {p.actualizadoEn && <span className="subtexto">Actualizado: {fechaHora(p.actualizadoEn)}</span>}
              </div>
              <div className="parametro-valor">
                {edicion === p.clave ? (
                  <>
                    <input value={valor} onChange={(e) => setValor(e.target.value)} autoFocus />
                    <button type="button" className="btn btn-mini btn-primario" disabled={guardando} onClick={() => guardar(p.clave)}>
                      Guardar
                    </button>
                    <button type="button" className="btn btn-mini" onClick={() => setEdicion(null)}>Cancelar</button>
                  </>
                ) : (
                  <>
                    <span className="valor-actual">{p.valor || <em>(vacio)</em>}</span>
                    {gestionar && (
                      <button type="button" className="btn btn-mini" onClick={() => editar(p)}>Editar</button>
                    )}
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </>
  );
}
