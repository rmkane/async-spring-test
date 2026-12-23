include mk/help.mk

CLIENTS := client/node client/python
UP_MESSAGE := Web UI: http://localhost:4173   Python API: http://localhost:8000/docs   WebMVC: :8080   WebFlux: :8081

##@ Docker: full stack (both servers + both clients)
include mk/compose.mk

##@ Checks (every module)

.PHONY: test lint
test: ## Run every test suite
	$(MAKE) -C server test
	$(foreach c,$(CLIENTS),$(MAKE) -C $(c) test &&) true

lint: ## Run every linter and type-checker
	$(MAKE) -C client/node typecheck
	$(MAKE) -C client/python lint

##@ Local, without Docker (run each in its own terminal)

.PHONY: dev-webmvc dev-webflux dev-client-node dev-client-python
dev-webmvc: ## Run the WebMVC server on :8080
	$(MAKE) -C server run-webmvc

dev-webflux: ## Run the WebFlux server on :8081
	$(MAKE) -C server run-webflux

dev-client-node: ## Run the web UI + Node runner on :5173
	$(MAKE) -C client/node dev

dev-client-python: ## Run the Python client API on :8000
	$(MAKE) -C client/python serve

##@ Load test (Python CLI against running servers)

TARGET ?= all ## all, a server (webmvc, webflux) or one target
REQUESTS ?= 1000 ## Concurrent requests per target
DELAY ?= 1000 ## Delay per request, ms

.PHONY: loadtest
loadtest: ## Run one batch per target and print a table
	$(MAKE) -C client/python run TARGET=$(strip $(TARGET)) REQUESTS=$(strip $(REQUESTS)) DELAY=$(strip $(DELAY))
