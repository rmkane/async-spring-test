import type { RunResult } from '../../shared/model.ts';
import { TARGETS } from '../../shared/targets.ts';
import { el } from '../dom.ts';
import { ms } from '../format.ts';
import { RUNNERS } from '../runners.ts';
import { renderTimeline } from './timeline.ts';

function stat(label: string, value: string, note?: string, big = false): HTMLElement {
  const node = el('div', { className: big ? 'stat big' : 'stat' });
  node.append(el('span', { text: label }), el('strong', { text: value }));
  if (note) node.append(el('small', { text: note }));
  return node;
}

export function renderResultCard(run: RunResult): HTMLElement {
  const s = run.summary;
  const { server, strategy } = TARGETS[run.target];
  const card = el('article', { className: `card ${server} ${strategy}` });

  const title = el('h2', { text: TARGETS[run.target].label });
  title.append(
    el('span', {
      className: 'muted',
      text: ` · ${RUNNERS[run.runner].label} · ${run.requests} × ${run.timeoutMs} ms`,
    }),
  );

  const stats = el('div', { className: 'stats' });
  stats.append(
    stat('Total', ms(run.totalMs), `+${ms(run.totalMs - run.timeoutMs)} over delay`, true),
    stat('OK / failed', `${s.ok} / ${s.failed}`),
    stat('Min', ms(s.minMs)),
    stat('Avg', ms(s.avgMs)),
    stat('p50', ms(s.p50Ms)),
    stat('p95', ms(s.p95Ms)),
    stat('Max', ms(s.maxMs)),
    stat('Server threads', String(s.distinctThreads)),
  );

  card.append(
    title,
    stats,
    el('p', { className: 'muted', text: 'Timeline: one row per request, from send to response.' }),
    renderTimeline(run),
  );

  const firstError = run.results.find((r) => !r.ok)?.error;
  if (firstError) card.append(el('p', { className: 'error', text: `First error: ${firstError}` }));
  return card;
}
