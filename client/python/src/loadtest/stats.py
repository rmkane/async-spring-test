"""Latency statistics for a batch."""

from collections.abc import Sequence

from loadtest.models import RequestResult, RunSummary


def percentile(sorted_values: Sequence[float], p: float) -> float:
    """Nearest-rank percentile of an ascending sequence."""
    if not sorted_values:
        return 0.0
    rank = -(-p * len(sorted_values) // 100)  # ceil without floats drifting
    return sorted_values[min(len(sorted_values) - 1, max(0, int(rank) - 1))]


def summarize(results: Sequence[RequestResult]) -> RunSummary:
    ok = [r for r in results if r.ok]
    latencies = sorted(r.latency_ms for r in ok)
    return RunSummary(
        ok=len(ok),
        failed=len(results) - len(ok),
        min_ms=latencies[0] if latencies else 0.0,
        avg_ms=sum(latencies) / len(latencies) if latencies else 0.0,
        p50_ms=percentile(latencies, 50),
        p95_ms=percentile(latencies, 95),
        max_ms=latencies[-1] if latencies else 0.0,
        distinct_threads=len({r.thread for r in ok}),
    )
