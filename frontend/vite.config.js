import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Proxy /api calls to the Spring Boot backend during local dev, so the
// frontend never needs CORS configuration on the backend - the browser
// only ever talks to localhost:5173, and Vite forwards /api/* server-side.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
