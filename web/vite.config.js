import { defineConfig } from 'vite';

export default defineConfig({
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'https://server-hi-speed-iran.info',
        changeOrigin: true,
        secure: false,
        followRedirects: true
      }
    }
  }
});
