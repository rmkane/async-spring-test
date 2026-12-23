import type { Connect } from 'vite';
import { runBatch } from '../shared/batch.ts';
import { validateRunRequest, type RunRequest } from '../shared/model.ts';
import { TARGETS } from '../shared/targets.ts';
import { serverUrls } from './config.ts';
import { readJson, sendJson } from './http.ts';

export const RUN_PATH = '/runner/run';

/**
 * POST /runner/run {target, requests, timeoutMs}
 *
 * Runs the batch from Node. Browsers allow about six HTTP/1.1 connections per
 * origin, which caps concurrency; Node's fetch has no such limit.
 */
export const runnerMiddleware: Connect.NextHandleFunction = (req, res, next) => {
  if (req.url !== RUN_PATH) return next();
  if (req.method !== 'POST') return sendJson(res, 405, { error: 'POST only' });

  readJson(req)
    .then(async (body) => {
      const error = validateRunRequest(body);
      if (error) return sendJson(res, 400, { error });
      const request = body as unknown as RunRequest;
      const result = await runBatch(request, serverUrls[TARGETS[request.target].server], 'node');
      sendJson(res, 200, result);
    })
    .catch((e) => sendJson(res, 500, { error: String(e) }));
};
