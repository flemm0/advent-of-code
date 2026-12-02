package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class Day02Input {
    final List<String> lines;

    public Day02Input(String rawText) {
        this.lines = rawText.lines()
            .map(String::strip)
            .filter(line -> !line.isEmpty())
            .toList();
    }

    static Day02Input fromString(String rawText) {
        return new Day02Input(rawText);
    }

    static Day02Input fromResource(String fileName) {
        try (InputStream in = Day02Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day02Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

record Move(String startPos, String endPos) {}

public class Day02Solver {
    
    private static final String INPUT_FILE = "Day02_Input.txt";

    public static long solvePartOne() {
        return solvePartOne(Day02Input.fromResource(INPUT_FILE));
    }

    static long solvePartOne(Day02Input input) {
        return totalDistance(parseProgram(input));
    }

    public static long solvePartTwo() {
        return solvePartTwo(Day02Input.fromResource(INPUT_FILE));
    }

    static long solvePartTwo(Day02Input input) {
        // reorder the input string with r -> v -> b -> g -> y -> o
        List<String> program = parseProgram(input);
        List<String> pattern = new ArrayList<>(List.of("r", "v", "b", "g", "y", "o"));
        Map<String, Long> counts = program.stream()
            .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        List<String> optimizedProgram = pattern.stream()
            .flatMap(c -> Collections.nCopies(counts.getOrDefault(c, 0L).intValue(), c).stream())
            .toList();
        return totalDistance(optimizedProgram);
    }

    private static List<String> parseProgram(Day02Input input) {
        List<String> program = new ArrayList<>();
        program.add("r");
        for (String line : input.lines) {
            for (char c : line.toCharArray()) {
                program.add(String.valueOf(c));
            }
        }
        return program;
    }

    private static long totalDistance(List<String> program) {
        // compute pairwise distances for all possible paths
        List<String> pattern = new ArrayList<>(List.of("r", "o", "y", "g", "b", "v"));
        pattern.addAll(pattern);
        Map<Move, Integer> pairwiseDistances = new HashMap<>();
        Integer startPos = 0, endPos = 1;
        while (startPos <= 5 && endPos <= 11) {
            pairwiseDistances.put(new Move(pattern.get(startPos), pattern.get(endPos)), endPos - startPos);
            endPos++;
            if (endPos - startPos > 6) {
                startPos++;
                endPos = startPos + 1;
            }
        }
        return IntStream.range(0, program.size() - 1)
            .mapToObj(i -> new Move(program.get(i), program.get(i + 1)))
            .mapToLong(pairwiseDistances::get)
            .sum();
    }
}
