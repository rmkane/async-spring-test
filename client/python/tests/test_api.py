from fastapi.testclient import TestClient

from loadtest.api import create_app
from loadtest.config import Settings
from loadtest.targets import Server


def _client(base_url: str) -> TestClient:
    return TestClient(create_app(Settings(server_urls={s: base_url for s in Server})))


def test_run_returns_camel_case_contract(fake_server_url):
    res = _client(fake_server_url).post(
        "/runner/run", json={"target": "webmvc-blocking", "requests": 5, "timeoutMs": 1}
    )

    assert res.status_code == 200
    body = res.json()
    assert body["runner"] == "python"
    assert body["timeoutMs"] == 1
    assert body["summary"]["ok"] == 5
    assert {"totalMs", "startedAt", "results"} <= body.keys()
    assert "error" not in body["results"][0]


def test_validation_errors_use_node_runner_shape():
    res = _client("http://unused").post("/runner/run", json={"target": "nope", "requests": 0, "timeoutMs": 1})

    assert res.status_code == 400
    assert "target" in res.json()["error"]
    assert "requests" in res.json()["error"]
