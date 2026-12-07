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

// Coordinate record is defined in Day03Solver already

public class Day06Solver {
    private static final String INPUT_FILE = "Day06_Input.txt";
    private static final Coordinate TRUE_P1 = new Coordinate(47, 30);
    private static final Coordinate TRUE_P2 = new Coordinate(29, 59);
    private static final Coordinate TRUE_P3 = new Coordinate(56, 35);
    private static final int TARGET_ID = 2026;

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

    public static String solvePartTwo() {
        return solvePartTwo(Day06Input.fromResource(INPUT_FILE), TRUE_P1, TRUE_P2, TRUE_P3, TARGET_ID);
    }

    static String solvePartTwo(Day06Input input, Coordinate t1, Coordinate t2, Coordinate t3, int targetId) {
        Map<Integer, Set<Integer>> lightConnections = createAllLightConnections(input.manual);
        Map<Integer, Coordinate> pointCoordinates = new HashMap<Integer, Coordinate>();
        
        // find a corner to start
        Integer origin = lightConnections.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();

        // setup
        List<Integer> previousRow = new ArrayList<>();
        pointCoordinates.put(origin, new Coordinate(0, 0));
        previousRow.add(origin);

        // construct the edge
        boolean edgeConstructed = false;
        Integer currentPoint = origin;
        while (!edgeConstructed) {
            // picking the unassigned neighbor thats on the edge (< 4 connections)
            Integer next = null;
            for (Integer n : lightConnections.get(currentPoint)) {
                if (lightConnections.get(n).size() < 4 && !pointCoordinates.containsKey(n)) {
                    next = n;
                    break;
                }
            }
            pointCoordinates.put(next, new Coordinate(0, previousRow.size()));
            previousRow.add(next);

            edgeConstructed = lightConnections.get(next).size() == 2;
            currentPoint = next;
        }

        // assign coordinates to the other rows
        int rowNum = 1;
        while(pointCoordinates.size() < lightConnections.size()) {
            List<Integer> nextRow = new ArrayList<>();
            for (int y = 0; y < previousRow.size(); y++) {
                Integer next = null;
                Set<Integer> neighbors = lightConnections.get(previousRow.get(y));
                for (Integer n : neighbors) {
                    if (!pointCoordinates.containsKey(n)) {
                        next = n;
                        break;
                    }
                }
                pointCoordinates.put(next, new Coordinate(rowNum, y));
                nextRow.add(next);
            }
            previousRow = nextRow;
            rowNum++;
        }

        // find proper transformation between my point assignments and true point assignments
        Coordinate g1 = pointCoordinates.get(1);
        Coordinate g2 = pointCoordinates.get(2);
        Coordinate g3 = pointCoordinates.get(3);

        int[][] transformations = {
            { 1, 0,  0, 1},   // (x, y)
            { 0,-1,  1, 0},   // (-y, x)
            {-1, 0,  0,-1},   // (-x, -y)
            { 0, 1, -1, 0},   // (y, -x)
            { 0, 1,  1, 0},   // (y, x)
            {-1, 0,  0, 1},   // (-x, y)
            { 0,-1, -1, 0},   // (-y, -x)
            { 1, 0,  0,-1},   // (x, -y)
        };
        for (int[] t : transformations) {
            Coordinate rotatedG1 = transformCoordinate(t, new int[]{0, 0}, g1);
            int[] offset = { t1.x() - rotatedG1.x(), t1.y() - rotatedG1.y() };

            if (transformCoordinate(t, offset, g2).equals(t2)
                    && transformCoordinate(t, offset, g3).equals(t3)) {
                Coordinate result = transformCoordinate(t, offset, pointCoordinates.get(targetId));
                return result.x() + "," + result.y();
            }
        }
        throw new IllegalStateException("No transformation matches the given reference points");
    }

    private static Coordinate transformCoordinate(int[] transformation, int[] offset, Coordinate coordinate) {
        return new Coordinate(
            transformation[0] * coordinate.x() + transformation[1] * coordinate.y() + offset[0],
            transformation[2] * coordinate.x() + transformation[3] * coordinate.y() + offset[1]
        );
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
