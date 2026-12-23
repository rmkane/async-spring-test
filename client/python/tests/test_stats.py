from loadtest.models import RequestResult
from loadtest.stats import percentile, summarize


def _result(index: int, latency: float, ok: bool = True) -> RequestResult:
    return RequestResult(
        index=index,
        ok=ok,
        status=200 if ok else 500,
        sent_ms=0,
        done_ms=latency,
        latency_ms=latency,
        thread=f"t{index % 2}" if ok else None,
    )


def test_percentile_uses_nearest_rank():
    values = [10, 20, 30, 40, 50, 60, 70, 80, 90, 100]
    assert percentile(values, 50) == 50
    assert percentile(values, 95) == 100
    assert percentile([], 50) == 0


def test_summarize_ignores_failures_in_latency():
    s = summarize([_result(0, 100), _result(1, 300), _result(2, 9999, ok=False)])
    assert (s.ok, s.failed, s.min_ms, s.max_ms, s.avg_ms, s.distinct_threads) == (2, 1, 100, 300, 200, 2)
