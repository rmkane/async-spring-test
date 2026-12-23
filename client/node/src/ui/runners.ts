import { runBatch } from '../shared/batch.ts';
import type { RunnerKind, RunRequest, RunResult } from '../shared/model.ts';
import { TARGETS, type Server } from '../shared/targets.ts';

interface RunnerInfo {
  label: string;
  hint: string;
  /** Endpoint for runners that send the requests server-side. */
  endpoint?: string;
}

export const RUNNERS: Record<RunnerKind, RunnerInfo> = {
  node: {
    label: 'Node (Vite server)',
    endpoint: '/runner/run',
    hint: 'Node runner: the Vite server sends the requests with no per-host connection limit, using WEBMVC_URL / WEBFLUX_URL from its environment.',
  },
  python: {
    label: 'Python (aiohttp)',
    endpoint: '/python/runner/run',
    hint: 'Python runner: the Python client sends the requests with asyncio + aiohttp, using its own WEBMVC_URL / WEBFLUX_URL.',
  },
  browser: {
    label: 'Browser',
    hint: 'Browser runner: the browser sends the requests to the URLs above, but allows only ~6 HTTP/1.1 connections per origin, so total time grows in steps of the delay.',
  },
};

export async function execute(
  runner: RunnerKind,
  request: RunRequest,
  browserUrls: Record<Server, string>,
): Promise<RunResult> {
  const { endpoint } = RUNNERS[runner];
  if (!endpoint) return runBatch(request, browserUrls[TARGETS[request.target].server], runner);

  const res = await fetch(endpoint, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  const body = await res.json().catch(() => ({ error: `${res.status} ${res.statusText}` }));
  if (!res.ok) throw new Error(body.error ?? body.detail ?? res.statusText);
  return body as RunResult;
}
