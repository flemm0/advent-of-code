package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

class Day06Input {
    final List<String> manual;

    public Day06Input(String rawText) {
        this.manual = rawText
            .lines()
            .map(String::strip)
            .filter(line -> !line.isEmpty())
            .toList();
    }

    static Day06Input fromString(String rawText) {
        return new Day06Input(rawText);
    }

    static Day06Input fromResource(String fileName) {
        try (InputStream in = Day06Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day06Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day06Solver {
    private static final String INPUT_FILE = "Day06_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day06Input.fromResource(INPUT_FILE));
    }

    static Long solvePartOne(Day06Input input) {
        Map<Integer, Set<Integer>> lightConnections = createAllLightConnections(input.manual);
        Set<Integer> currentEdge = new HashSet<>();
        Set<Integer> nextEdge = new HashSet<>();
        for (int key: lightConnections.keySet()) {
            if (lightConnections.get(key).size() < 4) {
                currentEdge.add(key);
            }
        }
        while (currentEdge.size() > 1) {
            for (int point: currentEdge) {
                Set<Integer> connections = lightConnections.get(point);
                for (int connection: connections) {
                    if (!currentEdge.contains(connection) && lightConnections.containsKey(connection)) {
                        nextEdge.add(connection);
                    }
                }
                lightConnections.remove(point);
            }
            currentEdge = nextEdge;
            nextEdge = new HashSet<>();
        }

        return Long.valueOf(currentEdge.iterator().next());
    }

    private static Map<Integer, Set<Integer>> createAllLightConnections(
        List<String> instructions) {
            Map<Integer, Set<Integer>> allLightConnections = new HashMap<>();
            for (String instruction: instructions) {
                String[] parts = instruction.split("-");
                int key = Integer.parseInt(parts[0]);
                Set<Integer> values = Arrays.stream(parts[1].split(","))
                    .map(Integer::parseInt)
                    .collect(Collectors.toSet());
                allLightConnections.computeIfAbsent(key, k -> new HashSet<>()).addAll(values);
                for (int v: values) {
                    allLightConnections.computeIfAbsent(v, k -> new HashSet<>()).add(key);
                }
            }
            return allLightConnections;
        }
}
