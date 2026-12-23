"""Contract of the Spring servers' delay endpoints (mirrors core-service's model package)."""

from datetime import datetime

from loadtest.camel import CamelModel


class DelayRequest(CamelModel):
    """Body of POST /api/delay/{strategy}."""

    timeout_ms: int


class DelayResponse(CamelModel):
    """Response of POST /api/delay/{strategy}."""

    requested_timeout_ms: int
    time_in: datetime
    time_out: datetime
    processing_time_ms: int
    thread: str
