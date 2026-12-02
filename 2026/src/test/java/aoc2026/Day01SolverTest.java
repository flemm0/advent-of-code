package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class Day01SolverTest {
    
    @Test
    void testPartOneSolution() {
        var input = new Day01Input(List.of(
            57, 57, 55, 57, 76, 78, 57,
            45, 43, 78, 43, 76, 43, 78,
            57, 45, 57, 76, 43, 43, 76));

        assertEquals(186276, Day01Solver.solvePartOne(input));
    }
    
    @Test
    void testPartTwoSolution() {
        var input = new Day01Input(List.of(
            57, 57, 55, 57, 76, 78, 57,
            45, 43, 78, 43, 76, 43, 78,
            57, 45, 57, 76, 43, 43, 76));

        assertEquals(193050, Day01Solver.solvePartTwo(input));
    }
}
