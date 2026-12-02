# Advent of Code

My solutions to [Advent of Code](https://adventofcode.com). Each year is a
standalone project in its own folder, with its own language and build tool.

| Year | Language | Build tool |
|---|---|---|
| [2025](2025/) | Scala 3 | sbt |
| [2026](2026/) | Java 21 | Maven |

## Usage

Run these from the repo root, or use the build tool directly in a year's folder:

```bash
make                     # list all commands
make test                # run the tests for every year
make test-2026           # run one year's tests
make test-2026 q=1       # run the tests for one question
make test-2026 q=1 p=2   # run the tests for one part of a question
make run                 # run every year's solutions
make run-2025            # run all 2025 solutions
make run-2025 q=3 p=2    # run one part of one 2025 question
```

`q` and `p` work on every `test-*` and `run-*` target. `p` needs `q`.

## Puzzle inputs

Puzzle inputs aren't committed, because Advent of Code asks people not to share
them. Put yours in that year's `src/main/resources/` folder. Some tests also
need sample inputs, which go in `src/main/resources/` or `src/test/resources/`.

## Adding a year

1. Create a folder named after the year, with its own build and `.gitignore`.
2. Make sure its puzzle inputs are ignored. The root `.gitignore` only covers
   `.txt` files under `src/main/resources/` and `src/test/resources/`.
3. Add the year to the table above and its commands to the `Makefile`.
