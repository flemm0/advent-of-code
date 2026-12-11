package aoc2026;

import aoc2026.common.Coordinate;
import aoc2026.common.Direction;
import java.util.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

class Day10Input {
    final char[][][] grids;

    public Day10Input(String rawText) {
        this.grids = Arrays.stream(rawText.strip().split("\\R\\s*\\R"))
            .map(block -> Arrays.stream(block.split("\\R"))
                .map(String::toCharArray)
                .toArray(char[][]::new))
            .toArray(char[][][]::new);
    }


    static Day10Input fromString(String rawText) {
        return new Day10Input(rawText);
    }

    static Day10Input fromResource(String fileName) {
        try (InputStream in = Day10Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day10Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day10Solver {
    private static final String INPUT_FILE = "Day10_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day10Input.fromResource(INPUT_FILE));
    }

    static Long solvePartOne(Day10Input input) {
        char[][][] grids = input.grids;
        long[] totalDistances = new long[grids.length];
        for (int i = 0; i < grids.length; i++) {
            char[][] grid = grids[i];
            Map<String, Coordinate> locations = findRobotsAndShelters(grid);
            Map<String, Map<String, Long>> paths = findAllShortestPaths(grid, locations);
            totalDistances[i] = minAssignmentCost(paths);
        }
        return Arrays.stream(totalDistances).reduce(1L, (a, b) -> a * b);
    }

    private static Map<String, Coordinate> findRobotsAndShelters(char[][] grid) {
        Map<String, Coordinate> locations = new HashMap<>();
        int robotId = 1;
        int shelterId = 1;
        for (int r = 1; r < grid.length - 1; r++) {
            for (int c = 1; c < grid[r].length - 1; c++) {
                if (grid[r][c] == '@') {
                    locations.put("R" + robotId++, new Coordinate(r, c));
                } else if (grid[r][c] == 'S') {
                    locations.put("S" + shelterId++, new Coordinate(r, c));
                }
            }
        }
        return locations;
    }

    private static Map<Coordinate, Long> findPathsBfs(char[][] grid, Coordinate start) {
        Map<Coordinate, Long> distances = new HashMap<>(Map.of(start, 0L));
        Queue<Coordinate> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            Coordinate current = queue.poll();
            for (Direction d : Direction.values()) {
                Coordinate next = new Coordinate(current.x() + d.dr, current.y() + d.dc);
                if (distances.containsKey(next) || grid[next.x()][next.y()] == '#') continue;
                distances.put(next, distances.get(current) + 1L);
                queue.add(next);
            }
        }
        return distances;
    }

    private static Map<String, Map<String, Long>> findAllShortestPaths(char[][] grid, Map<String, Coordinate> locations) {
        Map<String, Map<String, Long>> paths = new HashMap<>();
        for (String robotId : locations.keySet()) {
            if (!robotId.startsWith("R")) continue;
            Map<Coordinate, Long> distances = findPathsBfs(grid, locations.get(robotId));
            Map<String, Long> shelterDistances = new HashMap<>();
            for (String shelterId : locations.keySet()) {
                if (!shelterId.startsWith("S")) continue;
                Long distance = distances.get(locations.get(shelterId));
                if (distance != null) shelterDistances.put(shelterId, distance);
            }
            paths.put(robotId, shelterDistances);
        }
        return paths;
    }

    private static long minAssignmentCost(Map<String, Map<String, Long>> paths) {
        return minAssignmentCost(new ArrayList<>(paths.values()), 0, new HashSet<>());
    }

    private static long minAssignmentCost(List<Map<String, Long>> robotDistances, int index, Set<String> usedShelters) {
        if (index == robotDistances.size()) return 0L;
        long best = Long.MAX_VALUE;
        for (var entry : robotDistances.get(index).entrySet()) {
            if (!usedShelters.add(entry.getKey())) continue;
            long rest = minAssignmentCost(robotDistances, index + 1, usedShelters);
            if (rest != Long.MAX_VALUE) best = Math.min(best, entry.getValue() + rest);
            usedShelters.remove(entry.getKey());
        }
        return best;
    }
}
