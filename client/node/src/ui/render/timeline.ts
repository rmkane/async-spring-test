import type { RunResult } from '../../shared/model.ts';
import { el } from '../dom.ts';
import { ms } from '../format.ts';

const MAX_HEIGHT_PX = 240;
const MAX_ROW_PX = 8;

/** One bar per request, positioned from send time to response time. */
export function renderTimeline(run: RunResult): HTMLElement {
  const container = el('div', { className: 'timeline' });
  const rowHeight = Math.max(1, Math.min(MAX_ROW_PX, MAX_HEIGHT_PX / run.results.length));
  const barHeight = Math.max(1, rowHeight > 3 ? rowHeight - 1 : rowHeight);
  container.style.height = `${rowHeight * run.results.length}px`;

  for (const r of run.results) {
    const bar = el('div', { className: r.ok ? 'bar' : 'bar failed' });
    Object.assign(bar.style, {
      top: `${r.index * rowHeight}px`,
      height: `${barHeight}px`,
      left: `${(r.sentMs / run.totalMs) * 100}%`,
      width: `${Math.max(0.2, (r.latencyMs / run.totalMs) * 100)}%`,
    });
    bar.title = `#${r.index} ${r.ok ? ms(r.latencyMs) : r.error} ${r.thread ?? ''}`;
    container.append(bar);
  }
  return container;
}
