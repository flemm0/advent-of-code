package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Day08SolverTest {

    private static final String EXAMPLE = """
        Seed: abcde
        Password start: 60
        Password length: 8""";

    @Test
    void testPartOneSolution() {
        assertEquals("dceacbed", Day08Solver.solvePartOne(Day08Input.fromString(EXAMPLE)));
    }

    @Test
    void testPartTwoSolution() {
        assertEquals("edebcaac", Day08Solver.solvePartTwo(Day08Input.fromString(EXAMPLE)));
    }
}
