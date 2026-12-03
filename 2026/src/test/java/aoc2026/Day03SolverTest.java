package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Day03SolverTest {

    static Stream<Arguments> partOneExamples() {
        return Stream.of(
            // one square each
            Arguments.of("large corners", """
                #...#
                .....
                .....
                .....
                #...#""", 1),
            Arguments.of("offset square", """
                .#..#
                .....
                .....
                .#..#
                .....""", 1),
            Arguments.of("2x2 block", """
                .....
                .....
                .##..
                .##..
                .....""", 1),
            Arguments.of("noisy single", """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#""", 1),

            // two squares each
            Arguments.of("nested", """
                #..#
                .##.
                .##.
                #..#""", 2),
            Arguments.of("shared corner", """
                #...#
                .....
                ..#.#
                .....
                #.#.#""", 2),
            Arguments.of("overlapping, 7x7 grid", """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#""", 2),
            Arguments.of("noisy two", """
                .##..
                .##.#
                .....
                #.##.
                ..##.""", 2),

            // larger counts
            Arguments.of("3x3 lattice", """
                #.#.#
                .....
                #.#.#
                .....
                #.#.#""", 5),
            Arguments.of("full 5x5", """
                #####
                #####
                #####
                #####
                #####""", 30)
        );
    }

    @ParameterizedTest(name = "{0} -> {2}")
    @MethodSource("partOneExamples")
    void testPartOneSolution(String label, String map, long expected) {
        assertEquals(expected, Day03Solver.solvePartOne(Day03Input.fromString(map)));
    }
}
