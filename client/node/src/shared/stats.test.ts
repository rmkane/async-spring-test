import { describe, expect, it } from 'vitest';
import type { RequestResult } from './model.ts';
import { percentile, summarize } from './stats.ts';

const result = (index: number, latencyMs: number, ok = true, thread = `t${index % 2}`): RequestResult => ({
  index,
  ok,
  status: ok ? 200 : 500,
  sentMs: 0,
  doneMs: latencyMs,
  latencyMs,
  thread: ok ? thread : undefined,
});

describe('percentile', () => {
  it('uses nearest rank', () => {
    const sorted = [10, 20, 30, 40, 50, 60, 70, 80, 90, 100];
    expect(percentile(sorted, 50)).toBe(50);
    expect(percentile(sorted, 95)).toBe(100);
  });

  it('returns 0 for no values', () => expect(percentile([], 50)).toBe(0));
});

describe('summarize', () => {
  it('counts failures and ignores them in latency stats', () => {
    const s = summarize([result(0, 100), result(1, 300), result(2, 9999, false)]);
    expect(s).toMatchObject({ ok: 2, failed: 1, minMs: 100, maxMs: 300, avgMs: 200, distinctThreads: 2 });
  });
});
