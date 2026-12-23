"""Plain-text output for the CLI."""

from loadtest.models import RunResult
from loadtest.targets import TARGETS

_COLUMNS = ("Target", "Total", "p50", "p95", "Max", "OK", "Failed", "Threads")


def _ms(value: float) -> str:
    return f"{round(value):,} ms"


def _row(run: RunResult) -> tuple[str, ...]:
    s = run.summary
    return (
        TARGETS[run.target].label,
        _ms(run.total_ms),
        _ms(s.p50_ms),
        _ms(s.p95_ms),
        _ms(s.max_ms),
        str(s.ok),
        str(s.failed),
        str(s.distinct_threads),
    )


def format_table(runs: list[RunResult]) -> str:
    rows = [_COLUMNS, *(_row(r) for r in runs)]
    widths = [max(len(row[i]) for row in rows) for i in range(len(_COLUMNS))]

    def line(row: tuple[str, ...]) -> str:
        first, *rest = (
            cell.ljust(w) if i == 0 else cell.rjust(w)
            for i, (cell, w) in enumerate(zip(row, widths, strict=True))
        )
        return "  ".join([first, *rest])

    return "\n".join([line(rows[0]), "  ".join("-" * w for w in widths), *map(line, rows[1:])])
