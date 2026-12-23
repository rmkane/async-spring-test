import type { Server } from '../shared/targets.ts';

// Runtime settings for the Node side. Inside Docker the servers are reached
// by service name, so URLs come from the environment.

export const serverUrls: Record<Server, string> = {
  webmvc: process.env.WEBMVC_URL ?? 'http://localhost:8080',
  webflux: process.env.WEBFLUX_URL ?? 'http://localhost:8081',
};

/** The Python client's API, proxied at /python so the browser needs no CORS. */
export const pythonRunnerUrl = process.env.PYTHON_RUNNER_URL ?? 'http://localhost:8000';
