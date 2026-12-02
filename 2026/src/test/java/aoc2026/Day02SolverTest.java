package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class Day02SolverTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "roygbv, 11",
        "vbgyor, 30",
        "vvvvvv, 35"
    })
    void testPartOneSolution(String program, long expected) {
        assertEquals(expected, Day02Solver.solvePartOne(Day02Input.fromString(program)));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "vrvbvg, 33",
        "groovyyoyo, 55",
        "roygbvroygbvroygbv, 103"
    })
    void testPartTwoSolution(String program, long expected) {
        assertEquals(expected, Day02Solver.solvePartTwo(Day02Input.fromString(program)));
    }
}
