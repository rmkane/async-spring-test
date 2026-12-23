# Self-documenting help, shared by every Makefile in the repo.
#
#   target: deps ## Description      -> listed under the current section
#   VAR ?= value ## Description      -> listed with its default; use $(strip $(VAR))
#   ##@ Section name                 -> starts a section
#
# Include this first so `help` is the default goal.

.DEFAULT_GOAL := help
HELP_AWK := $(dir $(lastword $(MAKEFILE_LIST)))help.awk

.PHONY: help
help: ## Show this help
	@if [ -t 1 ] && [ -z "$$NO_COLOR" ]; then color=1; else color=0; fi; \
	awk -v file="$(firstword $(MAKEFILE_LIST))" -v color=$$color -f "$(HELP_AWK)"
