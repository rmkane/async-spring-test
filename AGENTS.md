# AGENTS.md

Rules for anyone, human or agent, changing this repository.

## Project

This repo compares Spring MVC and Spring WebFlux under concurrent load. Each request asks the
server to wait N ms, so the comparison is between blocking and non-blocking waits.

```
server/                Maven multi-module (Spring Boot 4, Java 25)
  core-service/        shared library: model/, service/, web/
  api-webmvc/          servlet server, port 8080
  api-webflux/         reactive server, port 8081
client/
  node/                Vite web UI + Node runner (TypeScript, pnpm)
    src/shared/        domain code that runs in the browser and in Node
    src/server/        Node-only: config, HTTP helpers, Vite plugin
    src/ui/            browser-only: form, runners, render/
  python/              uv package "loadtest": CLI + FastAPI runner
compose.yaml           full stack (includes each module's compose.yaml)
stack.env              container-to-container URLs for the full stack
```

## Commands

Run these from the repo root. Each module also has its own Makefile with the same target names.
Run `make` (or `make help`) in any directory to list its targets and variables.

| Task | Command |
|---|---|
| Start the full stack in Docker | `make up` / `make down` |
| Run every test suite | `make test` |
| Lint and type-check | `make lint` |
| Run one part locally | `make dev-webmvc`, `make dev-webflux`, `make dev-client-node`, `make dev-client-python` |
| One-off load test (Python CLI) | `make loadtest TARGET=webflux REQUESTS=5000 DELAY=1000` |

Use each module's own package manager: Maven in `server/`, pnpm (not npm or yarn) in
`client/node/`, uv (not pip or poetry) in `client/python/`. Add dependencies with
`pnpm add` / `uv add` so the lockfiles stay in sync.

**Makefiles** include `mk/help.mk` first, so `help` is the default goal. Document every
target with a trailing `## description` comment and every setting with `VAR ?= value ## description`.
Group targets under `##@ Section` headers. Shared targets belong in `mk/` (for example
`mk/compose.mk`), not copied into each Makefile.

## Code organization

- **Organize code by domain.** Each module or package owns one concern. Don't create
  catch-all `utils` or `helpers` files. Name a module after what it is about: `stats`,
  `targets`, `batch`, `render/timeline`.
- **Keep layers separate:**
  - Domain logic (models, validation, statistics, the batch runner) must not import
    framework, transport or UI code.
  - HTTP handlers, CLI entry points and UI wiring stay thin: parse input, call the domain
    code, format output.
  - In `client/node`, `shared/` must not import from `server/` or `ui/`. `server/` and
    `ui/` must not import from each other.
  - In `server/`, the `core-service` module holds everything both servers share. The two
    server modules contain only what is specific to MVC or WebFlux.
- **Don't repeat yourself.** If logic would appear twice in one module, extract it. Shared
  server behaviour (models, service, error handling, API paths) belongs in `core-service`.
- **Keep files small and focused.** Split a file once it mixes concerns. Length alone is
  not the test.

## Typing

- **Python:** every JSON body sent or received is a Pydantic model. Use `CamelModel` from
  `loadtest.camel`. Don't pass a bare `dict`, `**kwargs` built from a dict, or
  `res.json()` with `.get()` lookups. Typed mappings such as `dict[Target, TargetInfo]`
  are fine.
- **TypeScript:** no `any`. Model every JSON body with an interface or type. `tsc` must
  pass.
- **Java:** use records for request and response models.

## Java boilerplate and logging

- **Lombok handles boilerplate.** The parent pom sets it up for every module: it is
  compile-time only and excluded from the server jars.
  - Inject dependencies through `private final` fields and `@RequiredArgsConstructor`. Don't
    write constructors by hand.
  - Use `@NoArgsConstructor(access = AccessLevel.PRIVATE)` on classes that only hold
    constants.
  - Use `@Getter`, `@Data`, `@Builder` and so on for mutable or builder-style classes.
- **Records stay records.** Immutable data (models, `@ConfigurationProperties`) uses Java
  records, not `@Data` or `@Value`.
- **Logging:** use `@Slf4j` and `log.info("... {}", arg)` placeholders. Never build log
  messages by concatenating strings, and never use `System.out`.
  - Anything logged per request is DEBUG. Load tests send thousands of requests, so the
    default level (`org.acme.common: info`) must stay quiet on the request path.
  - INFO is for startup and shutdown events.

## Configuration

- **Java:** bind settings to a `@ConfigurationProperties` record (for example,
  `OpenApiProperties` for `app.openapi.*`, `CorsProperties` for `app.cors.*`) and inject
  the record. Don't use `@Value` or `${...}` placeholders in annotations. Put defaults on
  the record with `@DefaultValue`, and list every setting in `application.yml`.
- **Clients:** read environment variables in one config module (`src/server/config.ts`,
  `loadtest/config.py`), not throughout the code.

## Contracts that must stay in sync

The same contracts exist in more than one language. If you change one copy, change every
copy in the same commit:

- **Server API.** Both servers expose `POST /api/delay/{blocking,virtual-threads,non-blocking}`.
  These are defined in `core-service` (`model/`, `web/ApiPaths`, `service/DelayService`).
  Their mirrors are:
  - `client/node/src/shared/batch.ts`
  - `client/python/src/loadtest/server_api.py`

  Errors are RFC 9457 problem details (`application/problem+json`), built by
  `web/ApiExceptionHandler`. The OpenAPI docs both servers share (`@Schema` on the
  models, `web/openapi/`) must be updated in the same commit.
- **Runner API.** `POST /runner/run` takes `{target, requests, timeoutMs}` and returns a
  `RunResult`. A bad request gets a 400 with `{"error": "..."}`. It is defined in:
  - `client/node/src/shared/model.ts`
  - `client/python/src/loadtest/models.py`
- **Targets** are every server × strategy pair (`<server>-<strategy>`), plus each server's
  default strategy. They are defined in:
  - `client/node/src/shared/targets.ts`
  - `client/python/src/loadtest/targets.py`

## Tests

- Every change to domain logic needs a test in the same module:
  - `server/`: JUnit
  - `client/node`: vitest (`*.test.ts` next to the code)
  - `client/python`: pytest (in `tests/`)
- Tests must not need the real servers. Use the Spring test clients, or the fake delay
  server in `client/python/tests/conftest.py`.
- Run `make test` and `make lint` before committing. Both must pass.

## Commits

Use [Conventional Commits](https://www.conventionalcommits.org/) and the 50/72 rule:

```
<type>(<scope>): <summary>

<body>
```

- **Subject line:** 50 characters or fewer, imperative mood ("add", not "added"), no
  period at the end.
- **Types:** `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `build`, `ci`, `chore`.
- **Scope:** the area changed: `core`, `webmvc`, `webflux`, `client-node`,
  `client-python`, `docker`, `make`.
- **Body:** optional. Separate it from the subject with a blank line and wrap it at 72
  columns. Explain *what* changed and *why*. The diff already shows *how*.
- **Breaking changes:** add `!` after the type or scope, and describe the break in the body.
- **No trailers or attribution.** The message ends with the subject or the body. Don't add
  footers such as `Co-Authored-By:`, `Signed-off-by:` or `BREAKING CHANGE:`, and don't add
  "Generated with" lines, tool names or emoji. This applies to pull request descriptions
  too.
- **One logical change per commit.** A contract change goes in one commit together with
  every copy it touches.

Example:

```
feat(webflux): add non-blocking delay endpoint

The blocking endpoint holds a boundedElastic thread for the whole
delay, capping throughput at 10 x CPU cores. Mono.delay schedules a
timer instead, so thousands of requests share a few threads.

The blocking variant moves to /api/delay/blocking for comparison.
```

## Don'ts

- Don't commit build output or local environments: `target/`, `dist/`, `node_modules/`,
  `.venv/`.
- Don't commit secrets or `.env` files. `stack.env` holds only container URLs.
- Don't change a published port (8080, 8081, 4173, 8000) without updating the compose
  files, the Makefiles and this file.
