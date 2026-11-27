import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Configuracion del servidor de desarrollo.
// Todo el trafico va al API Gateway (puerto 8080) para no saltarse el control de seguridad.
export default defineConfig({
  plugins: [react()],
  server: {
    host: '127.0.0.1',
    port: 5173,
    proxy: {
      '/api': {
        target: process.env.VITE_PROXY_TARGET || 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  preview: { host: '127.0.0.1' },
  build: {
    outDir: 'dist',
    sourcemap: false,
  },
});
