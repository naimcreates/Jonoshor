import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Production: the built SPA is copied into Spring Boot's static folder and
// served same-origin, so the API base is simply "/api".
// Development: Vite proxies /api to the Spring Boot app on :8080.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
