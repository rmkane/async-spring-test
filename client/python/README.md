# loadtest (Python client)

Sends concurrent requests at the MVC and WebFlux servers with asyncio + aiohttp.

```sh
uv sync
uv run loadtest run -t all -n 1000 -d 1000   # one-off batch, prints a table
uv run loadtest serve --port 8000            # HTTP API: POST /runner/run
uv run pytest
```

`WEBMVC_URL` / `WEBFLUX_URL` set the servers (defaults `http://localhost:8080` / `:8081`).
The API speaks the same JSON contract as the Node runner, so the web UI can use it as a runner.
