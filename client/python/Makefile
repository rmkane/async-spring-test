.PHONY: install serve run test lint format docker-build up down logs clean

REQUESTS ?= 1000
DELAY ?= 1000
TARGET ?= all

install:
	uv sync

serve: install
	uv run loadtest serve --port 8000

# make run TARGET=webflux REQUESTS=5000 DELAY=1000
run: install
	uv run loadtest run -t $(TARGET) -n $(REQUESTS) -d $(DELAY)

test: install
	uv run pytest

lint: install
	uv run ruff check src tests
	uv run ruff format --check src tests

format: install
	uv run ruff check --fix src tests
	uv run ruff format src tests

docker-build:
	docker compose build

up:
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

clean:
	rm -rf .venv .pytest_cache .ruff_cache
