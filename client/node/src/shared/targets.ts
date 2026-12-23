/** The two Spring servers. */
export type Server = 'webmvc' | 'webflux';

/** An endpoint to load-test: a server plus a path. */
export type Target = 'webmvc' | 'webflux' | 'webflux-blocking';

export interface TargetInfo {
  server: Server;
  path: string;
  label: string;
}

export const TARGETS: Record<Target, TargetInfo> = {
  webmvc: { server: 'webmvc', path: '/api/delay', label: 'WebMVC (blocking sleep)' },
  'webflux-blocking': { server: 'webflux', path: '/api/delay/blocking', label: 'WebFlux (blocking sleep)' },
  webflux: { server: 'webflux', path: '/api/delay', label: 'WebFlux (Mono.delay)' },
};

export const TARGET_IDS = Object.keys(TARGETS) as Target[];

export const isTarget = (value: unknown): value is Target =>
  typeof value === 'string' && value in TARGETS;

/** Full endpoint URL for a target, given its server's base URL. */
export const targetUrl = (target: Target, serverBaseUrl: string): string =>
  `${serverBaseUrl.replace(/\/+$/, '')}${TARGETS[target].path}`;
