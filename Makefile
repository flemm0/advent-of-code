# Shortcuts for running each year's build from the repo root.
# Each year is a standalone project, so these only call its own build tool.
#
# The test-* and run-* targets take an optional question and part:
#   make run-2026            every question
#   make run-2026 q=1        both parts of question 1
#   make run-2026 q=1 p=2    only part 2 of question 1

.DEFAULT_GOAL := help

.PHONY: help test test-2025 test-2026 run run-2025 run-2026 clean clean-2025 clean-2026

q ?=
p ?=

ifneq ($(p),)
  ifeq ($(q),)
    $(error p=$(p) needs a question too, e.g. q=1 p=$(p))
  endif
  ifeq ($(filter 1 2,$(p)),)
    $(error p must be 1 or 2, got p=$(p))
  endif
endif

# 2025 (sbt): tests are classes named Q<n>Test, with "part <n>" in each test's name.
SBT_TEST_2025 := $(if $(q),testOnly Q$(q)Test$(if $(p), -- -z "part $(p)"),test)

# 2026 (Maven): tests are classes named DayNNSolverTest, with PartOne/PartTwo in each method's name.
HASH := \#
DAY_2026 := $(if $(q),$(shell printf '%02d' $(q)))
PART_2026 := $(if $(filter 1,$(p)),One,Two)
MVN_TEST_2026 := $(if $(q),-Dtest='Day$(DAY_2026)SolverTest$(if $(p),$(HASH)*Part$(PART_2026)*)')
MVN_ARGS_2026 := $(if $(q),-Dexec.args="$(strip $(q) $(p))")

help: ## Show this help
	@grep -hE '^[a-z0-9-]+:.*## ' $(MAKEFILE_LIST) | awk -F ':.*## ' '{printf "  %-12s %s\n", $$1, $$2}'
	@echo
	@echo "  test-* and run-* take an optional q=<question> and p=<part>, e.g. make run-2026 q=1 p=2"

test: test-2025 test-2026 ## Run the tests for every year

test-2025: ## Run the 2025 tests (Scala)
	cd 2025 && sbt -batch '$(SBT_TEST_2025)'

test-2026: ## Run the 2026 tests (Java)
	cd 2026 && mvn test $(MVN_TEST_2026)

run: run-2025 run-2026 ## Run the solutions for every year

run-2025: ## Run the 2025 solutions
	cd 2025 && sbt -batch 'run $(q) $(p)'

run-2026: ## Run the 2026 solutions
	cd 2026 && mvn -q compile exec:java -Dexec.mainClass=aoc2026.Main $(MVN_ARGS_2026)

clean: clean-2025 clean-2026 ## Delete build output for every year

clean-2025: ## Delete the 2025 build output
	cd 2025 && sbt -batch clean

clean-2026: ## Delete the 2026 build output
	cd 2026 && mvn clean
