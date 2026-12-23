import socket
import threading
from collections.abc import Iterator
from datetime import UTC, datetime

import pytest
import uvicorn
from fastapi import FastAPI, HTTPException

from loadtest.server_api import DelayRequest, DelayResponse


def _fake_delay_server() -> FastAPI:
    """Stands in for the Spring servers: answers instantly with the same shape."""
    app = FastAPI()

    @app.post("/api/delay")
    @app.post("/api/delay/blocking")
    async def delay(body: DelayRequest) -> DelayResponse:
        if body.timeout_ms < 0:
            raise HTTPException(400, "negative")
        now = datetime.now(UTC)
        return DelayResponse(
            requested_timeout_ms=body.timeout_ms,
            time_in=now,
            time_out=now,
            processing_time_ms=body.timeout_ms,
            thread="fake-1",
        )

    return app


@pytest.fixture(scope="session")
def fake_server_url() -> Iterator[str]:
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        port = s.getsockname()[1]
    server = uvicorn.Server(uvicorn.Config(_fake_delay_server(), port=port, log_level="warning"))
    thread = threading.Thread(target=server.run, daemon=True)
    thread.start()
    while not server.started:
        pass
    yield f"http://127.0.0.1:{port}"
    server.should_exit = True
    thread.join()
