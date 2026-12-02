package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;


class Day01Input {
    List<Integer> idList;
 
    public Day01Input(List<Integer> idList) {
        this.idList = idList;
    }

    public Day01Input(String inputFileName) {
        try (InputStream in = Day01Input.class.getResourceAsStream("/" + inputFileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + inputFileName);
            }
            this.idList = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                .lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(Integer::parseInt)
                .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day01Solver {

    private static final String INPUT_FILE = "Day01_Input.txt";

    public static long solvePartOne() {
        return solvePartOne(new Day01Input(INPUT_FILE));
    }

    static long solvePartOne(Day01Input input) {
        List<Integer> idList = input.idList;
        Map<Integer, Integer> idCounts = new HashMap<>();
        for (int i: idList) {
            if (idCounts.get(i) == null) {
                idCounts.put(i, 1);
            } else {
                idCounts.put(i, idCounts.get(i) + 1);
            }
        }
        return idCounts.entrySet().stream()
            .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
            .limit(3)
            .map(Map.Entry::getKey)
            .reduce(1, (a, b) -> a * b);
    }

    public static long solvePartTwo() {
        return solvePartTwo(new Day01Input(INPUT_FILE));
    }

    static long solvePartTwo(Day01Input input) {
        List<Integer> idList = input.idList;
        Map<Integer, Integer> idCounts = new HashMap<>();
        for (int i: idList) {
            if (idCounts.get(i) == null) {
                idCounts.put(i, 1);
            } else {
                idCounts.put(i, idCounts.get(i) + 1);
            }
        }
        return idCounts.entrySet().stream()
            .sorted(Map.Entry.<Integer, Integer>comparingByValue())
            .limit(3)
            .map(Map.Entry::getKey)
            .reduce(1, (a, b) -> a * b);
    }
}
