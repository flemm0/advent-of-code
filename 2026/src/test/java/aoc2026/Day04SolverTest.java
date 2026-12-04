package aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Day04SolverTest {

    @Test
    void testPartOneSolution() {
        String barcodes = """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???""";
        assertEquals(16, Day04Solver.solvePartOne(Day04Input.fromString(barcodes)));
    }

    @Test
    void testPartTwoSolution() {
        String document = """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r""";
        assertEquals(16, Day04Solver.solvePartTwo(Day04Input.fromString(document)));
    }
}
