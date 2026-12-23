.PHONY: up down build logs ps test lint dev-webmvc dev-webflux dev-client-node dev-client-python loadtest

CLIENTS := client/node client/python

# Docker: full stack (both servers + both clients)
up:
	docker compose up --build -d
	@echo "Web UI: http://localhost:4173   Python API: http://localhost:8000/docs   WebMVC: :8080   WebFlux: :8081"

down:
	docker compose down

build:
	docker compose build

logs:
	docker compose logs -f

ps:
	docker compose ps

# Tests and checks for every module
test:
	$(MAKE) -C server test
	$(foreach c,$(CLIENTS),$(MAKE) -C $(c) test &&) true

lint:
	$(MAKE) -C client/node typecheck
	$(MAKE) -C client/python lint

# Local, without Docker (run each in its own terminal)
dev-webmvc:
	$(MAKE) -C server run-webmvc

dev-webflux:
	$(MAKE) -C server run-webflux

dev-client-node:
	$(MAKE) -C client/node dev

dev-client-python:
	$(MAKE) -C client/python serve

# One-off batch from the Python CLI against the running stack:
#   make loadtest TARGET=webflux REQUESTS=5000 DELAY=1000
loadtest:
	$(MAKE) -C client/python run
