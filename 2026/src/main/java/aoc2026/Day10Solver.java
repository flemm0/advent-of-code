package aoc2026;

import aoc2026.common.Coordinate;
import aoc2026.common.Direction;
import java.util.*;
import java.util.function.ToIntFunction;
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

record Robot(int[][] moves, boolean[] shelter) {}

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

    public static Long solvePartTwo() {
        return solvePartTwo(Day10Input.fromResource(INPUT_FILE));
    }

    static Long solvePartTwo(Day10Input input) {
        char[][][] grids = input.grids;
        long[] totalDistances = new long[grids.length];
        for (int i = 0; i < grids.length; i++) {
            char[][] grid = grids[i];
            Map<String, Coordinate> locations = findRobotsAndShelters(grid);
            List<Coordinate> robotPositions = locations.entrySet().stream()
                .filter(e -> e.getKey().startsWith("R"))
                .map(Map.Entry::getValue)
                .toList();
            totalDistances[i] = findBroadcastedPathsAStar(grid, robotPositions);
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

    private static Coordinate moveCoordinate(char[][] grid, Coordinate start, int dr, int dc) {
        Coordinate newCoordinate = new Coordinate(start.x() + dr, start.y() + dc);
        return grid[newCoordinate.x()][newCoordinate.y()] != '#' ? newCoordinate : start;
    }

    private static Robot buildRobot(char[][] grid, Coordinate start) {
        Map<Coordinate, Integer> index = new HashMap<>(Map.of(start, 0));
        List<Coordinate> cells = new ArrayList<>(List.of(start));
        for (int i = 0; i < cells.size(); i++) { // cells doubles as the queue
            for (Direction d : Direction.values()) {
                Coordinate next = moveCoordinate(grid, cells.get(i), d.dr, d.dc);
                if (index.putIfAbsent(next, cells.size()) == null) cells.add(next);
            }
        }
        Direction[] dirs = Direction.values();
        int[][] moves = new int[cells.size()][dirs.length];
        boolean[] shelter = new boolean[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            Coordinate c = cells.get(i);
            shelter[i] = grid[c.x()][c.y()] == 'S';
            for (int d = 0; d < dirs.length; d++) {
                moves[i][d] = index.get(moveCoordinate(grid, c, dirs[d].dr, dirs[d].dc));
            }
        }
        return new Robot(moves, shelter);
    }

    // Solves the broadcast puzzle for robots a and b alone
    // dist[cellA][cellB] is the fewest instructions that put both in shelters
    // Start at 0 where both are already in shelters, then
    // keep setting dist = 1 + the best neighbour's dist until no value changes
    private static int[][] pairDistances(Robot a, Robot b) {
        int na = a.moves().length, nb = b.moves().length;
        int[][] dist = new int[na][nb];
        for (int i = 0; i < na; i++)
            for (int j = 0; j < nb; j++)
                dist[i][j] = a.shelter()[i] && b.shelter()[j] ? 0 : Integer.MAX_VALUE;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < na; i++)
                for (int j = 0; j < nb; j++)
                    for (int d = 0; d < Direction.values().length; d++) {
                        int next = dist[a.moves()[i][d]][b.moves()[j][d]];
                        if (next != Integer.MAX_VALUE && next + 1 < dist[i][j]) {
                            dist[i][j] = next + 1;
                            changed = true;
                        }
                    }
        }
        return dist;
    }

    // One A* search node
    // cells.get(i) = robot i's current cell index (refer to buildRobot)
    // g = instructions sent so far, f = g + heuristic (the queue's sort key)
    private record Node(List<Integer> cells, int g, int f) {}

    private static long findBroadcastedPathsAStar(char[][] grid, List<Coordinate> starts) {
        Robot[] robots = starts.stream().map(s -> buildRobot(grid, s)).toArray(Robot[]::new);
        int k = robots.length;
        int[][][][] pair = new int[k][k][][];
        for (int i = 0; i < k; i++)
            for (int j = i + 1; j < k; j++)
                pair[i][j] = pairDistances(robots[i], robots[j]);

        // The whole group needs at least as many instructions as its slowest pair
        // so the max over pairs never overestimates the remaining cost
        // A* needs that to return the minimum
        ToIntFunction<List<Integer>> heuristic = cells -> {
            int h = 0;
            for (int i = 0; i < k; i++)
                for (int j = i + 1; j < k; j++)
                    h = Math.max(h, pair[i][j][cells.get(i)][cells.get(j)]);
            return h;
        };

        List<Integer> start = Collections.nCopies(k, 0);   // every robot starts at its cell 0
        Map<List<Integer>, Integer> bestG = new HashMap<>(Map.of(start, 0));
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::f));
        open.add(new Node(start, 0, heuristic.applyAsInt(start)));
        while (!open.isEmpty()) {
            Node node = open.poll();
            if (node.g() > bestG.get(node.cells())) continue;  // already found a shorter way here

            boolean allSheltered = true;
            for (int i = 0; i < k; i++)
                allSheltered &= robots[i].shelter()[node.cells().get(i)];
            if (allSheltered) return node.g();

            for (int d = 0; d < Direction.values().length; d++) {
                List<Integer> next = new ArrayList<>(k);
                for (int i = 0; i < k; i++)
                    next.add(robots[i].moves()[node.cells().get(i)][d]);
                int g = node.g() + 1;
                if (g >= bestG.getOrDefault(next, Integer.MAX_VALUE)) continue;
                bestG.put(next, g);
                open.add(new Node(next, g, g + heuristic.applyAsInt(next)));
            }
        }
        throw new IllegalStateException("No broadcast sequence gets all robots into shelters");
    }
}
