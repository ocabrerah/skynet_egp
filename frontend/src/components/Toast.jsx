import { createContext, useCallback, useContext, useMemo, useState } from 'react';

const ToastContext = createContext(null);

/** Avisos flotantes de exito / error / informacion. */
export function ToastProvider({ children }) {
  const [avisos, setAvisos] = useState([]);

  const quitar = useCallback((id) => setAvisos((prev) => prev.filter((a) => a.id !== id)), []);

  const mostrar = useCallback(
    (mensaje, tipo = 'exito') => {
      const id = Date.now() + Math.random();
      setAvisos((prev) => [...prev, { id, mensaje: String(mensaje), tipo }]);
      setTimeout(() => quitar(id), 4500);
    },
    [quitar],
  );

  const valor = useMemo(
    () => ({
      exito: (m) => mostrar(m, 'exito'),
      error: (m) => mostrar(m, 'error'),
      info: (m) => mostrar(m, 'info'),
    }),
    [mostrar],
  );

  return (
    <ToastContext.Provider value={valor}>
      {children}
      <div className="toast-contenedor" role="status" aria-live="polite">
        {avisos.map((a) => (
          <div key={a.id} className={`toast toast-${a.tipo}`}>
            <span className="toast-icono">{a.tipo === 'error' ? '!' : a.tipo === 'info' ? 'i' : 'OK'}</span>
            <span>{a.mensaje}</span>
            <button type="button" className="toast-cerrar" onClick={() => quitar(a.id)} aria-label="Cerrar aviso">
              ×
            </button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const contexto = useContext(ToastContext);
  if (!contexto) throw new Error('useToast debe usarse dentro de ToastProvider');
  return contexto;
}
