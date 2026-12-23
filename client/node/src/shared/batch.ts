// Fires a batch of concurrent requests at one target. Runs in the browser and
// in Node, so it only uses fetch and performance, which both provide.
import type { RequestResult, RunnerKind, RunRequest, RunResult } from './model.ts';
import { summarize } from './stats.ts';
import { targetUrl } from './targets.ts';

interface DelayResponse {
  processingTimeMs: number;
  thread: string;
}

async function sendOne(url: string, body: string, index: number, t0: number): Promise<RequestResult> {
  const sentMs = performance.now() - t0;
  const timing = () => {
    const doneMs = performance.now() - t0;
    return { index, sentMs, doneMs, latencyMs: doneMs - sentMs };
  };
  try {
    const res = await fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body });
    const text = await res.text();
    const base = { ...timing(), status: res.status };
    if (!res.ok) return { ...base, ok: false, error: text || res.statusText };
    const data = JSON.parse(text) as DelayResponse;
    return { ...base, ok: true, serverProcessingMs: data.processingTimeMs, thread: data.thread };
  } catch (e) {
    return { ...timing(), ok: false, status: 0, error: String(e) };
  }
}

export async function runBatch(
  request: RunRequest,
  serverBaseUrl: string,
  runner: RunnerKind,
): Promise<RunResult> {
  const url = targetUrl(request.target, serverBaseUrl);
  const body = JSON.stringify({ timeoutMs: request.timeoutMs });
  const startedAt = new Date().toISOString();
  const t0 = performance.now();

  const results = await Promise.all(
    Array.from({ length: request.requests }, (_, i) => sendOne(url, body, i, t0)),
  );

  return {
    ...request,
    runner,
    url,
    startedAt,
    totalMs: performance.now() - t0,
    summary: summarize(results),
    results,
  };
}
