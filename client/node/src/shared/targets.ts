/** The two Spring servers. */
export type Server = 'webmvc' | 'webflux';

/** How an endpoint waits. Every server exposes every strategy at the same path. */
export type Strategy = 'blocking' | 'virtual-threads' | 'non-blocking';

/** An endpoint to load-test: one strategy on one server. */
export type Target = `${Server}-${Strategy}`;

export interface TargetInfo {
  server: Server;
  strategy: Strategy;
  path: string;
  label: string;
  /** The idiomatic style for that server. */
  isDefault: boolean;
}

export const SERVERS: Record<Server, { label: string; defaultStrategy: Strategy }> = {
  webmvc: { label: 'WebMVC', defaultStrategy: 'blocking' },
  webflux: { label: 'WebFlux', defaultStrategy: 'non-blocking' },
};

export const STRATEGIES: Record<Strategy, { label: string }> = {
  blocking: { label: 'blocking' },
  'virtual-threads': { label: 'virtual threads' },
  'non-blocking': { label: 'non-blocking' },
};

const SERVER_IDS = Object.keys(SERVERS) as Server[];
const STRATEGY_IDS = Object.keys(STRATEGIES) as Strategy[];

function describe(server: Server, strategy: Strategy): TargetInfo {
  const isDefault = SERVERS[server].defaultStrategy === strategy;
  return {
    server,
    strategy,
    path: `/api/delay/${strategy}`,
    label: `${SERVERS[server].label} · ${STRATEGIES[strategy].label}${isDefault ? ' (default)' : ''}`,
    isDefault,
  };
}

/** Every target, grouped by server, in strategy order. */
export const TARGET_IDS: Target[] = SERVER_IDS.flatMap((s) => STRATEGY_IDS.map((st): Target => `${s}-${st}`));

export const TARGETS = Object.fromEntries(
  SERVER_IDS.flatMap((s) => STRATEGY_IDS.map((st) => [`${s}-${st}`, describe(s, st)])),
) as Record<Target, TargetInfo>;

export const isTarget = (value: unknown): value is Target =>
  typeof value === 'string' && value in TARGETS;

/** Full endpoint URL for a target, given its server's base URL. */
export const targetUrl = (target: Target, serverBaseUrl: string): string =>
  `${serverBaseUrl.replace(/\/+$/, '')}${TARGETS[target].path}`;

/** What a user can pick: everything, one server's targets, or one target. */
export type Selection = 'all' | Server | Target;

export const SELECTIONS: { value: Selection; label: string }[] = [
  { value: 'all', label: 'Everything (one after the other)' },
  ...SERVER_IDS.map((s) => ({ value: s, label: `All ${SERVERS[s].label} strategies` })),
  ...TARGET_IDS.map((t) => ({ value: t, label: TARGETS[t].label })),
];

export function resolveSelection(selection: Selection): Target[] {
  if (selection === 'all') return TARGET_IDS;
  if (selection in SERVERS) return TARGET_IDS.filter((t) => TARGETS[t].server === selection);
  return [selection as Target];
}
