# Docker Compose targets for the compose.yaml next to the including Makefile.
# Set UP_MESSAGE before including to print something after `make up`.

.PHONY: docker-build up down logs ps

docker-build: ## Build the Docker images
	docker compose build

up: ## Build and start the containers
	docker compose up --build -d
	$(if $(UP_MESSAGE),@echo "$(UP_MESSAGE)")

down: ## Stop and remove the containers
	docker compose down

logs: ## Follow container logs
	docker compose logs -f

ps: ## List the containers
	docker compose ps
