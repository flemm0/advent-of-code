package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import aoc2026.common.Coordinate;
import org.junit.jupiter.api.Test;

class Day06SolverTest {

    @Test
    void testPartOneSolution() {
        String manual = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3""";
        assertEquals(6L, Day06Solver.solvePartOne(Day06Input.fromString(manual)));
    }

    /*
     * Hand-built 5x5 grid, each wire listed once, lines shuffled:
     *
     *   10--3--17--22--5
     *    |  |   |   |  |
     *    8--14--1--19--25
     *    |  |   |   |  |
     *    2--21--13--7--11
     *    |  |   |   |  |
     *   16--4--24--9--20
     *    |  |   |   |  |
     *    6--18--12--23--15
     */
    @Test
    void testPartOneSolutionFiveByFive() {
        String manual = """
            13-7,24
            10-3,8
            6-18
            19-25,7
            2-21,16
            22-5,19
            4-24,18
            18-12
            8-14,2
            17-22,1
            9-20,23
            5-25
            23-15
            21-13,4
            14-1,21
            1-19,13
            16-4,6
            3-17,14
            12-23
            25-11
            7-11,9
            11-20
            24-9,12
            20-15""";
        assertEquals(13L, Day06Solver.solvePartOne(Day06Input.fromString(manual)));
    }

    @Test
    void testPartTwoSolution() {
        String manual = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3""";
        assertEquals("12,22", Day06Solver.solvePartTwo(
            Day06Input.fromString(manual),
            new Coordinate(11, 20), new Coordinate(10, 22), new Coordinate(12, 20),
            7));
    }

    /*
     * Same 5x5 grid as above, rotated 90 degrees (no flip) and placed so
     * light 1 lands at 100,100. Light 15 (bottom-right corner) then ends up
     * at 97,102.
     */
    @Test
    void testPartTwoSolutionFiveByFive() {
        String manual = """
            13-7,24
            10-3,8
            6-18
            19-25,7
            2-21,16
            22-5,19
            4-24,18
            18-12
            8-14,2
            17-22,1
            9-20,23
            5-25
            23-15
            21-13,4
            14-1,21
            1-19,13
            16-4,6
            3-17,14
            12-23
            25-11
            7-11,9
            11-20
            24-9,12
            20-15""";
        assertEquals("97,102", Day06Solver.solvePartTwo(
            Day06Input.fromString(manual),
            new Coordinate(100, 100), new Coordinate(99, 98), new Coordinate(101, 99),
            15));
    }
}
