package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Day09SolverTest {

    @Test
    void testPartOneSmallExample() {
        String board = """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..""";
        assertEquals(290521L, Day09Solver.solvePartOne(Day09Input.fromString(board)));
    }

    @Test
    void testPartOneTinyExample() {
        String board = """
            F-7
            |#|
            L-J""";
        assertEquals(50104L, Day09Solver.solvePartOne(Day09Input.fromString(board)));
    }

    @Test
    void testPartOneLargeExample() {
        String board = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........""";
        assertEquals(1853455L, Day09Solver.solvePartOne(Day09Input.fromString(board)));
    }
}
