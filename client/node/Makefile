.PHONY: install dev build typecheck test preview docker-build up down logs clean

install:
	pnpm install

dev: install
	pnpm dev

build: install
	pnpm build

typecheck: install
	pnpm typecheck

test: install
	pnpm test

preview: build
	pnpm preview

docker-build:
	docker compose build

up:
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

clean:
	rm -rf dist node_modules
