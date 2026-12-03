package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.IntStream;

class Day03Input {

    final List<List<Character>> grid;

    public Day03Input(String rawText) {
        this.grid = rawText
            .lines()
            .map(String::strip)
            .filter(line -> !line.isEmpty())
            .map(line -> line.chars()
                .mapToObj(c -> (char) c)
                .toList())
            .toList();
    }

    static Day03Input fromString(String rawText) {
        return new Day03Input(rawText);
    }

    static Day03Input fromResource(String fileName) {
        try (InputStream in = Day03Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day03Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day03Solver {

    private static final String INPUT_FILE = "Day03_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day03Input.fromResource(INPUT_FILE));
    }

    static Long solvePartOne(Day03Input input) {
        List<List<Character>> grid = input.grid;
        Map<Integer, List<List<Integer>>> treePairRowMap = new HashMap<>();
        for (int row = 0; row <= grid.size() - 1; row++) {
            List<Character> currentRow = grid.get(row);
            // get all tree positions in current row
            List<Integer> treePositions = IntStream.range(0, currentRow.size())
                .filter(i -> currentRow.get(i).equals('#'))
                .boxed()
                .toList();
            List<List<Integer>> pairs = IntStream.range(0, treePositions.size())
                .boxed()
                .flatMap(i -> IntStream.range(i + 1, treePositions.size())
                    .mapToObj(j -> List.of(treePositions.get(i), treePositions.get(j))))
                .toList();
            treePairRowMap.put(row, pairs);
        }
        Set<List<List<Integer>>> squares = new HashSet<>();
        for (int row = 0; row < grid.size(); row++) {
            List<List<Integer>> currentRow = treePairRowMap.get(row);
            for (List<Integer> pair: currentRow) {
                int distance = Math.abs(pair.get(0) - pair.get(1));
                if (treePairRowMap.containsKey(row + distance)
                        && treePairRowMap.get(row + distance).contains(pair)) {
                    squares.add(List.of(
                        List.of(row, pair.get(0)),
                        List.of(row, pair.get(1)),
                        List.of(row + distance, pair.get(0)),
                        List.of(row + distance, pair.get(1))
                    ));
                }
            }
        }
        return (long) squares.size();
    }
}

/**
 * approach:
 * for each row, check every pair of '#' characters to see if another row
 * has the same pair of '#' characters evenly spaced apart where that row
 * is x rows away from the distance between the pair of '#' characters
 */