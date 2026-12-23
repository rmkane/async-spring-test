include ../mk/help.mk

##@ Build

.PHONY: build test clean
build: ## Build all modules (skip tests)
	mvn -B package -DskipTests

test: ## Build and run all tests
	mvn -B verify

clean: ## Remove build output
	mvn -B -q clean

##@ Run locally

.PHONY: run-webmvc run-webflux
run-webmvc: ## Run the WebMVC server on :8080
	mvn -B -q install -DskipTests -pl core-service
	mvn -B -pl api-webmvc spring-boot:run

run-webflux: ## Run the WebFlux server on :8081
	mvn -B -q install -DskipTests -pl core-service
	mvn -B -pl api-webflux spring-boot:run

##@ Docker (both servers)
include ../mk/compose.mk
