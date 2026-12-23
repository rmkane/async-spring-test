"""Servers, wait strategies, and the targets (one strategy on one server) to load-test."""

from dataclasses import dataclass
from enum import StrEnum


class Server(StrEnum):
    WEBMVC = "webmvc"
    WEBFLUX = "webflux"


class Strategy(StrEnum):
    """How an endpoint waits. Every server exposes every strategy at the same path."""

    BLOCKING = "blocking"
    VIRTUAL_THREADS = "virtual-threads"
    NON_BLOCKING = "non-blocking"


class Target(StrEnum):
    """`<server>-<strategy>`; tests check this covers every combination."""

    WEBMVC_BLOCKING = "webmvc-blocking"
    WEBMVC_VIRTUAL_THREADS = "webmvc-virtual-threads"
    WEBMVC_NON_BLOCKING = "webmvc-non-blocking"
    WEBFLUX_BLOCKING = "webflux-blocking"
    WEBFLUX_VIRTUAL_THREADS = "webflux-virtual-threads"
    WEBFLUX_NON_BLOCKING = "webflux-non-blocking"


SERVER_LABELS: dict[Server, str] = {Server.WEBMVC: "WebMVC", Server.WEBFLUX: "WebFlux"}

STRATEGY_LABELS: dict[Strategy, str] = {
    Strategy.BLOCKING: "blocking",
    Strategy.VIRTUAL_THREADS: "virtual threads",
    Strategy.NON_BLOCKING: "non-blocking",
}

#: The idiomatic style for each server.
DEFAULT_STRATEGY: dict[Server, Strategy] = {
    Server.WEBMVC: Strategy.BLOCKING,
    Server.WEBFLUX: Strategy.NON_BLOCKING,
}


@dataclass(frozen=True)
class TargetInfo:
    server: Server
    strategy: Strategy

    @property
    def path(self) -> str:
        return f"/api/delay/{self.strategy}"

    @property
    def is_default(self) -> bool:
        return DEFAULT_STRATEGY[self.server] is self.strategy

    @property
    def label(self) -> str:
        suffix = " (default)" if self.is_default else ""
        return f"{SERVER_LABELS[self.server]} · {STRATEGY_LABELS[self.strategy]}{suffix}"


TARGETS: dict[Target, TargetInfo] = {
    Target(f"{server}-{strategy}"): TargetInfo(server, strategy) for server in Server for strategy in Strategy
}

ALL = "all"

#: What a user can pick: everything, one server's targets, or one target.
SELECTIONS: list[str] = [ALL, *Server, *Target]


def resolve_selection(selection: str) -> list[Target]:
    if selection == ALL:
        return list(TARGETS)
    if selection in Server:
        return [t for t, info in TARGETS.items() if info.server == selection]
    return [Target(selection)]


def target_url(target: Target, server_base_url: str) -> str:
    return server_base_url.rstrip("/") + TARGETS[target].path
