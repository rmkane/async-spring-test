import { describe, expect, it } from 'vitest';
import { MAX_REQUESTS, validateRunRequest } from './model.ts';

describe('validateRunRequest', () => {
  it('accepts a valid request', () => {
    expect(validateRunRequest({ target: 'webflux', requests: 10, timeoutMs: 100 })).toBeNull();
  });

  it.each([
    [{ target: 'nope', requests: 10, timeoutMs: 100 }, 'unknown target'],
    [{ target: 'webmvc', requests: 0, timeoutMs: 100 }, 'requests'],
    [{ target: 'webmvc', requests: MAX_REQUESTS + 1, timeoutMs: 100 }, 'requests'],
    [{ target: 'webmvc', requests: 10, timeoutMs: -1 }, 'timeoutMs'],
  ])('rejects %o', (body, message) => {
    expect(validateRunRequest(body)).toContain(message);
  });
});
