# Advent of Code 2026

Java 21, built with Maven and tested with JUnit 5.

## Usage

Run these from this folder:

```bash
mvn test                                              # run all tests
mvn test -Dtest=Q1Test                                # run one test class
mvn -q compile exec:java -Dexec.mainClass=aoc2026.Q1  # run one solution
```

## Layout

| What | Where |
|---|---|
| Solutions | `src/main/java/aoc2026/` |
| Tests | `src/test/java/aoc2026/` |
| Puzzle inputs | `src/main/resources/` |
| Sample inputs for tests | `src/test/resources/` |

Each solution class needs a `main` method to be run with the command above.

Git ignores `.txt` files in both resources folders, because Advent of Code asks
people not to share puzzle inputs. After a fresh clone, you need to add your own.
