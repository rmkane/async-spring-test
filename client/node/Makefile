include ../../mk/help.mk

##@ Develop

.PHONY: install dev build preview clean
install: ## Install dependencies
	pnpm install

dev: install ## Run the dev server on :5173
	pnpm dev

build: install ## Type-check and build to dist/
	pnpm build

preview: build ## Serve the build on :4173
	pnpm preview

clean: ## Remove dist/ and node_modules/
	rm -rf dist node_modules

##@ Checks

.PHONY: typecheck test
typecheck: install ## Type-check with tsc
	pnpm typecheck

test: install ## Run vitest
	pnpm test

##@ Docker (Node client only)
include ../../mk/compose.mk
