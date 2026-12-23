import type { RunnerKind } from '../shared/model.ts';
import { resolveSelection, SELECTIONS, type Selection, type Server, type Target } from '../shared/targets.ts';
import { $ } from './dom.ts';
import { RUNNERS } from './runners.ts';

export interface FormValues {
  requests: number;
  timeoutMs: number;
  runner: RunnerKind;
  targets: Target[];
  browserUrls: Record<Server, string>;
}

/** Fills the select options and defaults, and keeps the runner hint in sync. */
export function initForm(form: HTMLFormElement): void {
  const targetSelect = field<HTMLSelectElement>(form, 'target');
  for (const { value, label } of SELECTIONS) targetSelect.append(new Option(label, value));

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
  const selection = field<HTMLSelectElement>(form, 'target').value as Selection;
  return {
    requests: Number(field<HTMLInputElement>(form, 'requests').value),
    timeoutMs: Number(field<HTMLInputElement>(form, 'timeoutMs').value),
    runner: field<HTMLSelectElement>(form, 'runner').value as RunnerKind,
    targets: resolveSelection(selection),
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

