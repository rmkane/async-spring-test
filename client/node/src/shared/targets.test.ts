import { describe, expect, it } from 'vitest';
import { isTarget, resolveSelection, TARGET_IDS, TARGETS, targetUrl } from './targets.ts';

describe('targets', () => {
  it('covers every strategy on every server', () => {
    expect(TARGET_IDS).toEqual([
      'webmvc-blocking',
      'webmvc-virtual-threads',
      'webmvc-non-blocking',
      'webflux-blocking',
      'webflux-virtual-threads',
      'webflux-non-blocking',
    ]);
  });

  it('marks one default per server', () => {
    expect(TARGET_IDS.filter((t) => TARGETS[t].isDefault)).toEqual(['webmvc-blocking', 'webflux-non-blocking']);
    expect(TARGETS['webflux-non-blocking'].label).toBe('WebFlux · non-blocking (default)');
  });

  it('builds the URL from the strategy path', () => {
    expect(targetUrl('webmvc-virtual-threads', 'http://h:8080/')).toBe('http://h:8080/api/delay/virtual-threads');
  });

  it('resolves selections', () => {
    expect(resolveSelection('all')).toHaveLength(6);
    expect(resolveSelection('webflux')).toEqual(['webflux-blocking', 'webflux-virtual-threads', 'webflux-non-blocking']);
    expect(resolveSelection('webmvc-non-blocking')).toEqual(['webmvc-non-blocking']);
  });

  it('validates ids', () => {
    expect(isTarget('webflux-blocking')).toBe(true);
    expect(isTarget('webflux')).toBe(false);
  });
});
