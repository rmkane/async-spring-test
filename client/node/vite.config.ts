import { defineConfig } from 'vite';
import { nodeRunner, pythonRunnerProxy } from './src/server/plugin.ts';

export default defineConfig({
  plugins: [nodeRunner()],
  server: { host: true, port: 5173, proxy: pythonRunnerProxy },
  preview: { host: true, port: 4173, proxy: pythonRunnerProxy },
});
