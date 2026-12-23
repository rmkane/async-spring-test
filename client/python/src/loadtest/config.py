"""Runtime settings, read from the environment."""

import os
from dataclasses import dataclass, field

from loadtest.targets import TARGETS, Server, Target


def _server_urls_from_env() -> dict[Server, str]:
    return {
        Server.WEBMVC: os.environ.get("WEBMVC_URL", "http://localhost:8080"),
        Server.WEBFLUX: os.environ.get("WEBFLUX_URL", "http://localhost:8081"),
    }


@dataclass(frozen=True)
class Settings:
    server_urls: dict[Server, str] = field(default_factory=_server_urls_from_env)

    def base_url_for(self, target: Target) -> str:
        return self.server_urls[TARGETS[target].server]
