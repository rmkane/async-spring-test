"""Fires a batch of concurrent requests at one target with asyncio + aiohttp."""

import asyncio
import time
from datetime import UTC, datetime

import aiohttp

from loadtest.models import MAX_TIMEOUT_MS, RequestResult, RunRequest, RunResult
from loadtest.server_api import DelayRequest, DelayResponse
from loadtest.stats import summarize
from loadtest.targets import target_url

# Generous per-request ceiling: the longest allowed delay plus queueing time.
_REQUEST_TIMEOUT = aiohttp.ClientTimeout(total=MAX_TIMEOUT_MS / 1000 + 120)
_JSON_HEADERS = {"Content-Type": "application/json"}


class _Clock:
    """Milliseconds since the batch started."""

    def __init__(self) -> None:
        self._t0 = time.perf_counter()

    def now_ms(self) -> float:
        return (time.perf_counter() - self._t0) * 1000


def _result(
    index: int,
    sent_ms: float,
    clock: _Clock,
    *,
    status: int,
    response: DelayResponse | None = None,
    error: str | None = None,
) -> RequestResult:
    done_ms = clock.now_ms()
    return RequestResult(
        index=index,
        ok=response is not None,
        status=status,
        sent_ms=sent_ms,
        done_ms=done_ms,
        latency_ms=done_ms - sent_ms,
        server_processing_ms=response.processing_time_ms if response else None,
        thread=response.thread if response else None,
        error=error,
    )


async def _send_one(
    session: aiohttp.ClientSession, url: str, body: DelayRequest, index: int, clock: _Clock
) -> RequestResult:
    sent_ms = clock.now_ms()
    try:
        async with session.post(url, data=body.to_json(), headers=_JSON_HEADERS) as res:
            raw = await res.read()
            if res.status >= 400:
                error = raw.decode(errors="replace") or res.reason or "error"
                return _result(index, sent_ms, clock, status=res.status, error=error)
            response = DelayResponse.model_validate_json(raw)
            return _result(index, sent_ms, clock, status=res.status, response=response)
    except Exception as e:  # noqa: BLE001 - every failure becomes a result row
        return _result(index, sent_ms, clock, status=0, error=repr(e))


async def run_batch(request: RunRequest, server_base_url: str) -> RunResult:
    url = target_url(request.target, server_base_url)
    body = DelayRequest(timeout_ms=request.timeout_ms)
    started_at = datetime.now(UTC).isoformat()

    # limit=0: no cap on concurrent connections, unlike a browser.
    connector = aiohttp.TCPConnector(limit=0)
    async with aiohttp.ClientSession(connector=connector, timeout=_REQUEST_TIMEOUT) as session:
        clock = _Clock()
        results = await asyncio.gather(
            *(_send_one(session, url, body, i, clock) for i in range(request.requests))
        )
        total_ms = clock.now_ms()

    return RunResult(
        target=request.target,
        requests=request.requests,
        timeout_ms=request.timeout_ms,
        runner="python",
        url=url,
        started_at=started_at,
        total_ms=total_ms,
        summary=summarize(results),
        results=list(results),
    )
