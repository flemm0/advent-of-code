# Shortcuts for running each year's build from the repo root.
# Each year is a standalone project, so these only call its own build tool.

.DEFAULT_GOAL := help

.PHONY: help test test-2025 test-2026 run-2025 run-2026 clean clean-2025 clean-2026

help: ## Show this help
	@grep -hE '^[a-z0-9-]+:.*## ' $(MAKEFILE_LIST) | awk -F ':.*## ' '{printf "  %-12s %s\n", $$1, $$2}'

test: test-2025 test-2026 ## Run the tests for every year

test-2025: ## Run the 2025 tests (Scala)
	cd 2025 && sbt -batch test

test-2026: ## Run the 2026 tests (Java)
	cd 2026 && mvn test

run-2025: ## Run all 2025 solutions
	cd 2025 && sbt -batch run

run-2026: ## Run one 2026 solution, e.g. make run-2026 Q=1
	@test -n "$(Q)" || { echo "Choose a question, e.g. make run-2026 Q=1"; exit 1; }
	cd 2026 && mvn -q compile exec:java -Dexec.mainClass=aoc2026.Q$(Q)

clean: clean-2025 clean-2026 ## Delete build output for every year

clean-2025: ## Delete the 2025 build output
	cd 2025 && sbt -batch clean

clean-2026: ## Delete the 2026 build output
	cd 2026 && mvn clean
