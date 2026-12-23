import type { RunResult } from '../../shared/model.ts';
import { TARGETS } from '../../shared/targets.ts';
import { el } from '../dom.ts';
import { ms } from '../format.ts';
import { RUNNERS } from '../runners.ts';

export function renderHistoryRow(run: RunResult): HTMLTableRowElement {
  const s = run.summary;
  const row = el('tr');
  const cells = [
    new Date(run.startedAt).toLocaleTimeString(),
    TARGETS[run.target].label,
    RUNNERS[run.runner].label,
    String(run.requests),
    ms(run.timeoutMs),
    ms(run.totalMs),
    ms(s.p50Ms),
    ms(s.p95Ms),
    ms(s.maxMs),
    String(s.failed),
    String(s.distinctThreads),
  ];
  row.append(...cells.map((text) => el('td', { text })));
  return row;
}
