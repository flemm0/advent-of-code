package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Day10SolverTest {

    private static final String REGION_ONE = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################""";

    private static final String REGION_TWO = """
        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################""";

    private static final String REGION_THREE = """
        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################""";

    private static final String EXAMPLE = REGION_ONE + "\n\n" + REGION_TWO + "\n\n" + REGION_THREE;

    // A single region's product is just its own minimum instruction count.
    @Test
    void testPartOneRegionOne() {
        assertEquals(28L, Day10Solver.solvePartOne(Day10Input.fromString(REGION_ONE)));
    }

    @Test
    void testPartOneRegionTwo() {
        assertEquals(36L, Day10Solver.solvePartOne(Day10Input.fromString(REGION_TWO)));
    }

    @Test
    void testPartOneRegionThree() {
        assertEquals(48L, Day10Solver.solvePartOne(Day10Input.fromString(REGION_THREE)));
    }

    @Test
    void testPartOneFullExample() {
        assertEquals(48384L, Day10Solver.solvePartOne(Day10Input.fromString(EXAMPLE)));
    }

    @Test
    void testPartTwoRegionOne() {
        assertEquals(21L, Day10Solver.solvePartTwo(Day10Input.fromString(REGION_ONE)));
    }

    @Test
    void testPartTwoRegionTwo() {
        assertEquals(16L, Day10Solver.solvePartTwo(Day10Input.fromString(REGION_TWO)));
    }

    @Test
    void testPartTwoRegionThree() {
        assertEquals(34L, Day10Solver.solvePartTwo(Day10Input.fromString(REGION_THREE)));
    }

    @Test
    void testPartTwoFullExample() {
        assertEquals(11424L, Day10Solver.solvePartTwo(Day10Input.fromString(EXAMPLE)));
    }
}
