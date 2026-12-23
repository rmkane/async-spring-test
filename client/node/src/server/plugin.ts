import type { Plugin, ProxyOptions } from 'vite';
import { pythonRunnerUrl } from './config.ts';
import { runnerMiddleware } from './runnerMiddleware.ts';

/** Serves the Node runner endpoint in both `vite` (dev) and `vite preview`. */
export function nodeRunner(): Plugin {
  return {
    name: 'node-runner',
    configureServer: (server) => void server.middlewares.use(runnerMiddleware),
    configurePreviewServer: (server) => void server.middlewares.use(runnerMiddleware),
  };
}

/** Forwards /python/* to the Python client, so the UI can use it as a runner. */
export const pythonRunnerProxy: Record<string, ProxyOptions> = {
  '/python': {
    target: pythonRunnerUrl,
    changeOrigin: true,
    rewrite: (path) => path.replace(/^\/python/, ''),
  },
};
