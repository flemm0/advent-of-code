package aoc2026;

import aoc2026.common.Coordinate;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

class Day07Input {

    final List<String> instructions;

    public Day07Input(String rawText) {
        this.instructions = rawText
            .lines()
            .map(String::strip)
            .filter(line -> !line.isEmpty())
            .toList();
    }

    static Day07Input fromString(String rawText) {
        return new Day07Input(rawText);
    }

    static Day07Input fromResource(String fileName) {
        try (InputStream in = Day07Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day07Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

record Node(Coordinate coordinates, String left, String right, Integer dx, Integer dy) { }

public class Day07Solver {
    private static final String INPUT_FILE = "Day07_Input.txt";

    public static String solvePartOne() {
        return solvePartOne(Day07Input.fromResource(INPUT_FILE));
    }

    static String solvePartOne(Day07Input input) {
        Map<String, Node> graph = buildGraph(input.instructions);
        return findCoordinatesDfs(graph, graph.get("SHOVEL")).toString();
    }

    private static Map<String, Node> buildGraph(List<String> instructions) {
        Map<String, Node> graph = new HashMap<>();
        for (String instruction : instructions) {
            String[] parts = instruction.split(" ");
            String nodeId = parts[0];
            Node node;
            if (instruction.contains("is at")) {
                node = new Node(
                    new Coordinate(Integer.parseInt(parts[3].split(",")[0]), Integer.parseInt(parts[3].split(",")[1])),
                    null,
                    null,
                    null,
                    null
                );
            } else if (instruction.contains("from")) {
                node = new Node(
                    null,
                    parts[parts.length - 1],
                    null,
                    Integer.parseInt(parts[2].split(",")[0]),
                    Integer.parseInt(parts[2].split(",")[1])
                );
            } else if (instruction.contains("between")) {
                node = new Node(
                    null,
                    parts[parts.length - 3],
                    parts[parts.length - 1],
                    null,
                    null
                );
            } else {
                throw new IllegalArgumentException("Invalid instruction: " + instruction);
            }
            graph.put(nodeId, node);
        }
        return graph;
    }

    private static Coordinate findCoordinatesDfs(Map<String, Node> graph, Node startNode) {
        if (startNode.right() != null) {
            Coordinate left = findCoordinatesDfs(graph, graph.get(startNode.left()));
            Coordinate right = findCoordinatesDfs(graph, graph.get(startNode.right()));
            return midpoint(left, right);
        } else if (startNode.left() != null) {
            Coordinate left = findCoordinatesDfs(graph, graph.get(startNode.left()));
            return shift(left, startNode.dx(), startNode.dy());
        } else {
            return startNode.coordinates();
        }
    }

    private static Coordinate midpoint(Coordinate a, Coordinate b) {
        return new Coordinate(
            (a.x() + b.x()) / 2,
            (a.y() + b.y()) / 2
        );
    }

    private static Coordinate shift(Coordinate coordinate, Integer dx, Integer dy) {
        return new Coordinate(coordinate.x() + dx, coordinate.y() + dy);
    }
}
