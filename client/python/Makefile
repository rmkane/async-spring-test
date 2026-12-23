include ../../mk/help.mk

##@ Develop

.PHONY: install serve clean
install: ## Install dependencies into .venv
	uv sync

serve: install ## Run the HTTP API on :8000
	uv run loadtest serve --port 8000

clean: ## Remove .venv and tool caches
	rm -rf .venv .pytest_cache .ruff_cache

##@ Load test

TARGET ?= all ## all, a server (webmvc, webflux) or one target
REQUESTS ?= 1000 ## Concurrent requests per target
DELAY ?= 1000 ## Delay per request, ms

.PHONY: run
run: install ## Run one batch per target and print a table
	uv run loadtest run -t $(strip $(TARGET)) -n $(strip $(REQUESTS)) -d $(strip $(DELAY))

##@ Checks

.PHONY: test lint format
test: install ## Run pytest
	uv run pytest

lint: install ## Check lint and formatting with ruff
	uv run ruff check src tests
	uv run ruff format --check src tests

format: install ## Fix lint and formatting with ruff
	uv run ruff check --fix src tests
	uv run ruff format src tests

##@ Docker (Python client only)
include ../../mk/compose.mk
