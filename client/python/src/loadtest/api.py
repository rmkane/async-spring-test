"""HTTP API: POST /runner/run, same contract as the Node runner."""

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import Response

from loadtest.batch import run_batch
from loadtest.config import Settings
from loadtest.models import ErrorResponse, HealthResponse, RunRequest, RunResult


def _validation_message(exc: RequestValidationError) -> str:
    # loc is ("body", "field", ...); drop "body" for a readable message.
    return "; ".join(f"{'.'.join(map(str, e['loc'][1:]))}: {e['msg']}" for e in exc.errors())


def create_app(settings: Settings | None = None) -> FastAPI:
    settings = settings or Settings()
    app = FastAPI(title="loadtest (Python runner)")
    app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])

    @app.exception_handler(RequestValidationError)
    async def validation_error(_: Request, exc: RequestValidationError) -> Response:
        # Match the Node runner: 400 with {"error": "..."}.
        body = ErrorResponse(error=_validation_message(exc))
        return Response(body.to_json(), status_code=400, media_type="application/json")

    @app.get("/health")
    async def health() -> HealthResponse:
        return HealthResponse(status="ok")

    @app.post(
        "/runner/run",
        response_model_exclude_none=True,
        responses={400: {"model": ErrorResponse}},
    )
    async def run(request: RunRequest) -> RunResult:
        return await run_batch(request, settings.base_url_for(request.target))

    return app
