"""Command line: `loadtest run ...` for a one-off batch, `loadtest serve` for the HTTP API."""

import argparse
import asyncio
import json

from loadtest.batch import run_batch
from loadtest.config import Settings
from loadtest.models import MAX_REQUESTS, MAX_TIMEOUT_MS, RunRequest, RunResult
from loadtest.report import format_table
from loadtest.targets import ALL, SELECTIONS, Target, resolve_selection


def _parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(prog="loadtest", description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)

    run = commands.add_parser("run", help="send one batch per target and print a summary")
    run.add_argument(
        "-t",
        "--target",
        choices=SELECTIONS,
        default=ALL,
        help="'all', a server (every strategy on it) or one target",
    )
    run.add_argument("-n", "--requests", type=int, default=1000, help=f"1-{MAX_REQUESTS}")
    run.add_argument(
        "-d", "--delay", type=int, default=1000, help=f"delay per request, ms (0-{MAX_TIMEOUT_MS})"
    )
    run.add_argument("--json", action="store_true", help="print full results as JSON")

    serve = commands.add_parser("serve", help="start the HTTP API")
    serve.add_argument("--host", default="127.0.0.1")
    serve.add_argument("--port", type=int, default=8000)
    return parser


async def _run_targets(targets: list[Target], requests: int, delay: int) -> list[RunResult]:
    settings = Settings()
    runs = []
    # Sequential on purpose: concurrent batches would compete for the client's resources.
    for target in targets:
        request = RunRequest(target=target, requests=requests, timeout_ms=delay)
        runs.append(await run_batch(request, settings.base_url_for(target)))
    return runs


def main(argv: list[str] | None = None) -> None:
    args = _parser().parse_args(argv)

    if args.command == "serve":
        import uvicorn

        from loadtest.api import create_app

        uvicorn.run(create_app(), host=args.host, port=args.port)
        return

    targets = resolve_selection(args.target)
    runs = asyncio.run(_run_targets(targets, args.requests, args.delay))
    if args.json:
        print(json.dumps([r.model_dump(by_alias=True, exclude_none=True) for r in runs], indent=2))
    else:
        print(f"{args.requests} requests x {args.delay} ms per target\n")
        print(format_table(runs))
