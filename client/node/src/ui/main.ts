import './style.css';
import { TARGETS } from '../shared/targets.ts';
import { $ } from './dom.ts';
import { initForm, readForm } from './form.ts';
import { renderHistoryRow } from './render/historyRow.ts';
import { renderResultCard } from './render/resultCard.ts';
import { RUNNERS, execute } from './runners.ts';

const form = $<HTMLFormElement>('#form');
const runButton = $<HTMLButtonElement>('#run');
const statusEl = $<HTMLElement>('#status');
const resultsEl = $<HTMLElement>('#results');
const historyBody = $<HTMLTableSectionElement>('#history tbody');

initForm(form);

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const { requests, timeoutMs, runner, targets, browserUrls } = readForm(form);

  runButton.disabled = true;
  resultsEl.replaceChildren();
  try {
    // Sequential on purpose: running targets at once would make them compete for the client's resources.
    for (const target of targets) {
      statusEl.textContent = `Running ${requests} × ${timeoutMs} ms against ${TARGETS[target].label} (${RUNNERS[runner].label})…`;
      const run = await execute(runner, { target, requests, timeoutMs }, browserUrls);
      resultsEl.append(renderResultCard(run));
      historyBody.prepend(renderHistoryRow(run));
    }
    statusEl.textContent = '';
  } catch (e) {
    statusEl.textContent = `Error: ${e instanceof Error ? e.message : String(e)}`;
  } finally {
    runButton.disabled = false;
  }
});
