# async-spring-test

This project compares Spring MVC and Spring WebFlux when many requests wait at the same
time.

Each request asks a server to wait N milliseconds and then return timing details. Both
servers expose the same three endpoints, which differ only in *how* they wait:

| Endpoint | WebMVC (`api-webmvc`, :8080) | WebFlux (`api-webflux`, :8081) |
|---|---|---|
| `POST /api/delay/blocking` | **default:** `Thread.sleep` on the Tomcat request thread | `Thread.sleep` moved to a `boundedElastic` thread |
| `POST /api/delay/virtual-threads` | servlet async; `Thread.sleep` on a virtual thread | `Mono.fromFuture`; `Thread.sleep` on a virtual thread |
| `POST /api/delay/non-blocking` | servlet async; a timer completes a `CompletableFuture` | **default:** `Mono.delay` |

"Default" marks the usual style for each framework. The other two endpoints show the
alternatives. The waiting code lives in `core-service` (`DelayService`), so both servers
run exactly the same wait.

Two load-test clients (Node and Python) send a batch of concurrent requests and measure
how long the whole batch takes.

## Results

These numbers are from the Python CLI against the Docker stack, with 1000 ms of delay
per request:

| Target | 1,000 requests | 5,000 requests | Server threads used |
|---|---|---|---|
| WebMVC · blocking (default) | 5.2 s | 25.8 s | 200 |
| WebMVC · virtual threads | 1.2 s | 2.1 s | one per request |
| WebMVC · non-blocking | 1.1 s | 2.1 s | 1 (the timer) |
| WebFlux · blocking | 11.2 s | 39.9 s | 140 |
| WebFlux · virtual threads | 1.2 s | 2.1 s | one per request |
| WebFlux · non-blocking (default) | 1.2 s | 2.0 s | 14 |

The results:

- **Blocking a pooled thread is the bottleneck, not the framework.** A blocking wait holds
  its thread for the whole delay, so a pool serves only as many requests at once as it
  has threads. Tomcat's default pool has 200 threads. `boundedElastic` is capped at 10
  per CPU core. Requests beyond the cap wait for a free thread, so they finish in waves.
- **Non-blocking is just as fast on MVC as on WebFlux.** Servlet async releases the Tomcat
  thread, and a single timer thread completes all 5,000 requests.
- **Virtual threads let blocking code scale.** Each sleep still occupies a thread, but
  virtual threads are cheap enough to run one per request.

WebFlux's real advantages appear when the whole call chain is non-blocking (WebClient,
R2DBC), along with backpressure and lower memory per request. A sleep test like this
one cannot show those.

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
make loadtest TARGET=all REQUESTS=2000 DELAY=1000   # or TARGET=webflux, TARGET=webmvc-virtual-threads
```

You can also call a server directly:

```sh
curl -s -X POST localhost:8081/api/delay/non-blocking \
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

Each module has its own Makefile. Run `make` in any directory to list its targets. From
the root, `make test` runs every test suite and `make lint` runs every linter and
type-checker.

## Contributing

See [AGENTS.md](AGENTS.md) for the code organization, typing and commit rules.
