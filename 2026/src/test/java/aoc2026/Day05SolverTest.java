package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Day05SolverTest {

    @Test
    void testPartOneSolution() {
        String buttons = "[9] [*9] [/2] [1->9] [oct] [bksp]";
        assertEquals(4268L, Day05Solver.solvePartOne(Day05Input.fromString(buttons)));
    }
}
