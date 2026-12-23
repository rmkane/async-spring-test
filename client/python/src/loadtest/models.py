"""JSON contract shared with the Node runner (camelCase on the wire)."""

from typing import Literal

from pydantic import Field

from loadtest.camel import CamelModel
from loadtest.targets import Target

MAX_REQUESTS = 5000
MAX_TIMEOUT_MS = 60_000

RunnerKind = Literal["browser", "node", "python"]


class RunRequest(CamelModel):
    target: Target
    requests: int = Field(ge=1, le=MAX_REQUESTS)
    timeout_ms: int = Field(ge=0, le=MAX_TIMEOUT_MS)


class RequestResult(CamelModel):
    index: int
    ok: bool
    status: int
    sent_ms: float
    done_ms: float
    latency_ms: float
    server_processing_ms: float | None = None
    thread: str | None = None
    error: str | None = None


class RunSummary(CamelModel):
    ok: int
    failed: int
    min_ms: float
    avg_ms: float
    p50_ms: float
    p95_ms: float
    max_ms: float
    distinct_threads: int


class ErrorResponse(CamelModel):
    """Error body, same shape as the Node runner's."""

    error: str


class HealthResponse(CamelModel):
    status: str


class RunResult(RunRequest):
    runner: RunnerKind
    url: str
    started_at: str
    total_ms: float
    summary: RunSummary
    results: list[RequestResult]
