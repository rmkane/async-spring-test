import { isTarget, type Target } from './targets.ts';

/** Who sent the requests. */
export type RunnerKind = 'browser' | 'node' | 'python';

/** Body of POST /runner/run (same contract in the Node and Python runners). */
export interface RunRequest {
  target: Target;
  requests: number;
  timeoutMs: number;
}

export interface RequestResult {
  index: number;
  ok: boolean;
  status: number;
  /** When the request was sent, ms after the batch started. */
  sentMs: number;
  /** When the response was read, ms after the batch started. */
  doneMs: number;
  latencyMs: number;
  serverProcessingMs?: number;
  thread?: string;
  error?: string;
}

export interface RunSummary {
  ok: number;
  failed: number;
  minMs: number;
  avgMs: number;
  p50Ms: number;
  p95Ms: number;
  maxMs: number;
  distinctThreads: number;
}

export interface RunResult extends RunRequest {
  runner: RunnerKind;
  url: string;
  startedAt: string;
  /** Wall-clock time from the first request sent to the last response read. */
  totalMs: number;
  summary: RunSummary;
  results: RequestResult[];
}

export const MAX_REQUESTS = 5000;
export const MAX_TIMEOUT_MS = 60_000;

/** Returns an error message, or null when the request is valid. */
export function validateRunRequest(body: Partial<Record<keyof RunRequest, unknown>>): string | null {
  if (!isTarget(body.target)) return `unknown target ${String(body.target)}`;
  const { requests, timeoutMs } = body;
  if (!Number.isInteger(requests) || (requests as number) < 1 || (requests as number) > MAX_REQUESTS) {
    return `requests must be an integer from 1 to ${MAX_REQUESTS}`;
  }
  if (!Number.isInteger(timeoutMs) || (timeoutMs as number) < 0 || (timeoutMs as number) > MAX_TIMEOUT_MS) {
    return `timeoutMs must be an integer from 0 to ${MAX_TIMEOUT_MS}`;
  }
  return null;
}
