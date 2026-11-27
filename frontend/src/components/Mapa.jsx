import { useEffect, useMemo, useState } from 'react';
import { GoogleMap, LoadScript, Marker, InfoWindow } from '@react-google-maps/api';
import { parametrosApi } from '../api/servicios.js';
import { colorEstado } from '../utils/formato.js';

const CENTRO_GUATEMALA = { lat: 14.6349, lng: -90.5069 };
const ESTILO_CONTENEDOR = { width: '100%', height: '100%' };
const OPCIONES = {
  streetViewControl: false,
  mapTypeControl: false,
  fullscreenControl: true,
  zoomControl: true,
};

/**
 * Mapa de clientes y visitas (RF-06).
 * Si no hay clave de Google Maps configurada, se muestra un mapa esquematico
 * de demostracion para que el sistema siga siendo util sin servicios externos.
 */
export default function Mapa({ marcadores = [], altura = 420, alSeleccionar }) {
  const [clave, setClave] = useState(null);
  const [seleccionado, setSeleccionado] = useState(null);

  useEffect(() => {
    let activo = true;
    parametrosApi
      .listar()
      .then((lista) => {
        if (!activo) return;
        const p = (lista || []).find((x) => x.clave === 'google_maps_api_key');
        setClave(p?.valor || '');
      })
      .catch(() => activo && setClave(''));
    return () => {
      activo = false;
    };
  }, []);

  const centro = useMemo(() => {
    const puntos = marcadores.filter((m) => m.lat != null && m.lng != null);
    if (!puntos.length) return CENTRO_GUATEMALA;
    return {
      lat: puntos.reduce((s, m) => s + Number(m.lat), 0) / puntos.length,
      lng: puntos.reduce((s, m) => s + Number(m.lng), 0) / puntos.length,
    };
  }, [marcadores]);

  const icono = (m) => {
    const c = colorEstado(m.estado || 'Pendiente');
    if (!window.google?.maps) return undefined;
    return {
      path: window.google.maps.SymbolPath.CIRCLE,
      fillColor: c.punto,
      fillOpacity: 1,
      strokeColor: '#ffffff',
      strokeWeight: 2,
      scale: 9,
    };
  };

  if (clave === null) {
    return <div className="mapa-cargando">Preparando el mapa...</div>;
  }

  if (!clave) {
    // Modo demostracion: mapa esquematico proporcional a las coordenadas reales.
    const lats = marcadores.map((m) => Number(m.lat)).filter((n) => !Number.isNaN(n));
    const lngs = marcadores.map((m) => Number(m.lng)).filter((n) => !Number.isNaN(n));
    const minLa = Math.min(...lats, centro.lat - 0.05);
    const maxLa = Math.max(...lats, centro.lat + 0.05);
    const minLo = Math.min(...lngs, centro.lng - 0.05);
    const maxLo = Math.max(...lngs, centro.lng + 0.05);
    return (
      <div className="mapa-demo" style={{ height: altura }}>
        <div className="mapa-demo-cuadricula" />
        <span className="mapa-demo-aviso">Modo demostracion · configure la clave de Google Maps en Parametros para ver el mapa real</span>
        {marcadores.map((m, i) => {
          if (m.lat == null || m.lng == null) return null;
          const x = ((Number(m.lng) - minLo) / (maxLo - minLo || 1)) * 100;
          const y = 100 - ((Number(m.lat) - minLa) / (maxLa - minLa || 1)) * 100;
          const c = colorEstado(m.estado || 'Pendiente');
          return (
            <button
              type="button"
              key={m.id || i}
              className="mapa-demo-punto"
              style={{ left: `${Math.min(Math.max(x, 4), 96)}%`, top: `${Math.min(Math.max(y, 6), 94)}%`, background: c.punto }}
              title={`${m.titulo || m.nombre || 'Punto'} — ${m.direccion || ''}`}
              onClick={() => (alSeleccionar ? alSeleccionar(m) : setSeleccionado(seleccionado === i ? null : i))}
            >
              {seleccionado === i && (
                <span className="mapa-demo-globo">
                  <strong>{m.titulo || m.nombre}</strong>
                  <em>{m.direccion}</em>
                  {m.estado && <small>{m.estado}</small>}
                </span>
              )}
            </button>
          );
        })}
      </div>
    );
  }

  return (
    <div style={{ height: altura }}>
      <LoadScript googleMapsApiKey={clave} language="es" region="GT">
        <GoogleMap mapContainerStyle={ESTILO_CONTENEDOR} center={centro} zoom={marcadores.length ? 12 : 11} options={OPCIONES}>
          {marcadores.map((m, i) =>
            m.lat == null || m.lng == null ? null : (
              <Marker
                key={m.id || i}
                position={{ lat: Number(m.lat), lng: Number(m.lng) }}
                icon={icono(m)}
                title={m.titulo || m.nombre}
                onClick={() => {
                  setSeleccionado(i);
                  alSeleccionar?.(m);
                }}
              />
            ),
          )}
          {seleccionado != null && marcadores[seleccionado] && (
            <InfoWindow
              position={{ lat: Number(marcadores[seleccionado].lat), lng: Number(marcadores[seleccionado].lng) }}
              onCloseClick={() => setSeleccionado(null)}
            >
              <div className="mapa-globo">
                <strong>{marcadores[seleccionado].titulo || marcadores[seleccionado].nombre}</strong>
                <div>{marcadores[seleccionado].direccion}</div>
                {marcadores[seleccionado].estado && <div>{marcadores[seleccionado].estado}</div>}
              </div>
            </InfoWindow>
          )}
        </GoogleMap>
      </LoadScript>
    </div>
  );
}
