# async-spring-test

This project compares Spring MVC and Spring WebFlux when many requests wait at the same
time.

Each request asks a server to wait N milliseconds and then return timing details. The
endpoints differ only in *how* they wait:

| Target | Server | Endpoint | How it waits |
|---|---|---|---|
| WebMVC (blocking sleep) | `api-webmvc` :8080 | `POST /api/delay` | `Thread.sleep` on a Tomcat thread |
| WebFlux (blocking sleep) | `api-webflux` :8081 | `POST /api/delay/blocking` | `Thread.sleep` on a `boundedElastic` thread |
| WebFlux (`Mono.delay`) | `api-webflux` :8081 | `POST /api/delay` | a timer; no thread held |

Two load-test clients (Node and Python) send a batch of concurrent requests and measure
how long the whole batch takes.

## Results

These numbers are from the Docker stack, with 1000 ms of delay per request:

| Target | 1,000 requests | 5,000 requests | Server threads used |
|---|---|---|---|
| WebMVC (blocking sleep) | 5.1 s | 25.3 s | 200 |
| WebFlux (blocking sleep) | 8.1 s | 36.3 s | 140 |
| WebFlux (`Mono.delay`) | **1.1 s** | **1.5 s** | **14** |

A blocking wait holds a thread for the whole delay, so a thread pool can serve only as
many requests at once as it has threads. Tomcat's default pool has 200 threads.
`boundedElastic` is capped at 10 per CPU core. Requests beyond the cap wait for the next
free thread, so they finish in waves. `Mono.delay` holds no thread while it waits, so all
5,000 requests finish in about one delay period.

Your numbers will vary with the machine's CPU count.

## Quick start

You need Docker with Compose.

```sh
make up      # build and start both servers and both clients
make down
```

| Service | URL |
|---|---|
| Web UI (Node client) | http://localhost:4173 |
| Python client API docs | http://localhost:8000/docs |
| WebMVC server (Swagger UI) | http://localhost:8080/swagger-ui.html |
| WebFlux server (Swagger UI) | http://localhost:8081/swagger-ui.html |

In the web UI, choose the number of requests, the delay, the target and the runner:

- **Node** (default) and **Python** send the requests server-side, with no limit on
  connections.
- **Browser** sends them from the page. Browsers open only about 6 connections per
  server, so the batch finishes in waves no matter which server you test.

From the terminal:

```sh
make loadtest TARGET=all REQUESTS=2000 DELAY=1000
```

You can also call a server directly:

```sh
curl -s -X POST localhost:8081/api/delay \
  -H 'Content-Type: application/json' -d '{"timeoutMs": 1000}'
```

```json
{"requestedTimeoutMs":1000,"timeIn":"…","timeOut":"…","processingTimeMs":1001,"thread":"parallel-3"}
```

## Running without Docker

You need Java 25+, Maven, Node 24+ with pnpm, and uv. Start each part in its own
terminal:

```sh
make dev-webmvc          # :8080
make dev-webflux         # :8081
make dev-client-python   # :8000
make dev-client-node     # :5173
```

## Layout

```
server/          Maven multi-module: core-service (shared), api-webmvc, api-webflux
client/node/     Vite web UI + Node runner (TypeScript, pnpm)
client/python/   uv package "loadtest": CLI + FastAPI runner
compose.yaml     full stack; each module also has its own compose.yaml
```

Each module has its own Makefile. From the root, `make test` runs every test suite and
`make lint` runs every linter and type-checker.

## Contributing

See [AGENTS.md](AGENTS.md) for the code organization, typing and commit rules.
