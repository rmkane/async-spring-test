import { describe, expect, it } from 'vitest';
import { MAX_REQUESTS, validateRunRequest } from './model.ts';

describe('validateRunRequest', () => {
  it('accepts a valid request', () => {
    expect(validateRunRequest({ target: 'webflux-non-blocking', requests: 10, timeoutMs: 100 })).toBeNull();
  });

  it.each([
    [{ target: 'nope', requests: 10, timeoutMs: 100 }, 'unknown target'],
    [{ target: 'webmvc-blocking', requests: 0, timeoutMs: 100 }, 'requests'],
    [{ target: 'webmvc-blocking', requests: MAX_REQUESTS + 1, timeoutMs: 100 }, 'requests'],
    [{ target: 'webmvc-blocking', requests: 10, timeoutMs: -1 }, 'timeoutMs'],
  ])('rejects %o', (body, message) => {
    expect(validateRunRequest(body)).toContain(message);
  });
});
