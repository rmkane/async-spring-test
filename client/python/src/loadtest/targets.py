"""Servers and the endpoints on them that can be load-tested."""

from dataclasses import dataclass
from enum import StrEnum


class Server(StrEnum):
    WEBMVC = "webmvc"
    WEBFLUX = "webflux"


class Target(StrEnum):
    WEBMVC = "webmvc"
    WEBFLUX_BLOCKING = "webflux-blocking"
    WEBFLUX = "webflux"


@dataclass(frozen=True)
class TargetInfo:
    server: Server
    path: str
    label: str


TARGETS: dict[Target, TargetInfo] = {
    Target.WEBMVC: TargetInfo(Server.WEBMVC, "/api/delay", "WebMVC (blocking sleep)"),
    Target.WEBFLUX_BLOCKING: TargetInfo(Server.WEBFLUX, "/api/delay/blocking", "WebFlux (blocking sleep)"),
    Target.WEBFLUX: TargetInfo(Server.WEBFLUX, "/api/delay", "WebFlux (Mono.delay)"),
}


def target_url(target: Target, server_base_url: str) -> str:
    return server_base_url.rstrip("/") + TARGETS[target].path
