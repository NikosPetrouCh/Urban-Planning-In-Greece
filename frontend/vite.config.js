import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  base: '/react-explore/',
  build: {
    outDir: '../src/main/resources/static/react-explore',
    emptyOutDir: true,
    rollupOptions: {
      output: {
        entryFileNames: 'explore.js',
        chunkFileNames: 'chunk.js',
        assetFileNames: 'explore[extname]'
      }
    }
  }
});
