from loadtest.batch import run_batch
from loadtest.models import RunRequest
from loadtest.targets import Target


async def test_runs_every_request(fake_server_url):
    request = RunRequest(target=Target.WEBFLUX_NON_BLOCKING, requests=20, timeout_ms=5)
    run = await run_batch(request, fake_server_url)

    assert run.runner == "python"
    assert run.url == f"{fake_server_url}/api/delay/non-blocking"
    assert run.summary.ok == 20
    assert run.summary.failed == 0
    assert {r.index for r in run.results} == set(range(20))
    assert run.results[0].thread == "fake-non-blocking"


async def test_uses_target_path(fake_server_url):
    run = await run_batch(
        RunRequest(target=Target.WEBMVC_VIRTUAL_THREADS, requests=1, timeout_ms=0), fake_server_url
    )
    assert run.url.endswith("/api/delay/virtual-threads")


async def test_unreachable_server_becomes_failed_results():
    run = await run_batch(
        RunRequest(target=Target.WEBMVC_BLOCKING, requests=3, timeout_ms=0), "http://127.0.0.1:1"
    )
    assert run.summary.failed == 3
    assert all(r.status == 0 and r.error for r in run.results)
