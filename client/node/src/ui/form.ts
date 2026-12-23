import type { RunnerKind } from '../shared/model.ts';
import { TARGET_IDS, TARGETS, type Server, type Target } from '../shared/targets.ts';
import { $ } from './dom.ts';
import { RUNNERS } from './runners.ts';

export interface FormValues {
  requests: number;
  timeoutMs: number;
  runner: RunnerKind;
  targets: Target[];
  browserUrls: Record<Server, string>;
}

const ALL = 'all';

/** Fills the select options and defaults, and keeps the runner hint in sync. */
export function initForm(form: HTMLFormElement): void {
  const targetSelect = field<HTMLSelectElement>(form, 'target');
  targetSelect.append(new Option('All three (one after the other)', ALL));
  for (const id of TARGET_IDS) targetSelect.append(new Option(TARGETS[id].label, id));

  const runnerSelect = field<HTMLSelectElement>(form, 'runner');
  for (const [id, info] of Object.entries(RUNNERS)) runnerSelect.append(new Option(info.label, id));

  field<HTMLInputElement>(form, 'webmvcUrl').value = import.meta.env.VITE_WEBMVC_URL ?? 'http://localhost:8080';
  field<HTMLInputElement>(form, 'webfluxUrl').value = import.meta.env.VITE_WEBFLUX_URL ?? 'http://localhost:8081';

  const hint = $<HTMLElement>('#runner-hint', form);
  const showHint = () => (hint.textContent = RUNNERS[runnerSelect.value as RunnerKind].hint);
  runnerSelect.addEventListener('change', showHint);
  showHint();
}

export function readForm(form: HTMLFormElement): FormValues {
  const target = field<HTMLSelectElement>(form, 'target').value;
  return {
    requests: Number(field<HTMLInputElement>(form, 'requests').value),
    timeoutMs: Number(field<HTMLInputElement>(form, 'timeoutMs').value),
    runner: field<HTMLSelectElement>(form, 'runner').value as RunnerKind,
    targets: target === ALL ? TARGET_IDS : [target as Target],
    browserUrls: {
      webmvc: field<HTMLInputElement>(form, 'webmvcUrl').value,
      webflux: field<HTMLInputElement>(form, 'webfluxUrl').value,
    },
  };
}

function field<T extends HTMLInputElement | HTMLSelectElement>(form: HTMLFormElement, name: string): T {
  const node = form.elements.namedItem(name);
  if (!node) throw new Error(`Missing form field ${name}`);
  return node as T;
}

