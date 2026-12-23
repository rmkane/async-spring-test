import type { RequestResult, RunSummary } from './model.ts';

/** Nearest-rank percentile of an ascending array. */
export function percentile(sorted: number[], p: number): number {
  if (sorted.length === 0) return 0;
  const rank = Math.ceil((p / 100) * sorted.length);
  return sorted[Math.min(sorted.length - 1, Math.max(0, rank - 1))];
}

export function summarize(results: RequestResult[]): RunSummary {
  const ok = results.filter((r) => r.ok);
  const latencies = ok.map((r) => r.latencyMs).sort((a, b) => a - b);
  return {
    ok: ok.length,
    failed: results.length - ok.length,
    minMs: latencies[0] ?? 0,
    avgMs: latencies.length ? latencies.reduce((a, b) => a + b, 0) / latencies.length : 0,
    p50Ms: percentile(latencies, 50),
    p95Ms: percentile(latencies, 95),
    maxMs: latencies.at(-1) ?? 0,
    distinctThreads: new Set(ok.map((r) => r.thread)).size,
  };
}
