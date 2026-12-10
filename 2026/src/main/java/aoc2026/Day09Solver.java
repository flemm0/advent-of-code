package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

class Day09Input {
    final char[][] grid;

    public Day09Input(String rawText) {
        this.grid = Arrays.stream(rawText.split("\n"))
            .map(String::toCharArray)
            .toArray(char[][]::new);
    }

    static Day09Input fromString(String rawText) {
        return new Day09Input(rawText);
    }

    static Day09Input fromResource(String fileName) {
        try (InputStream in = Day09Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day09Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

enum Direction {
    UP(-1, 0), RIGHT(0, 1), DOWN(1, 0), LEFT(0, -1);

    final int dr, dc;

    Direction(int dr, int dc) { this.dr = dr; this.dc = dc; }

    Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
        };
    }
}

enum Shape {
    VERTICAL('|', 2, Direction.UP, Direction.DOWN),
    HORIZONTAL('-', 3, Direction.RIGHT, Direction.LEFT),
    F('F', 5, Direction.DOWN, Direction.RIGHT),
    SEVEN('7', 7, Direction.DOWN, Direction.LEFT),
    J('J', 13, Direction.UP, Direction.LEFT),
    L('L', 11, Direction.UP, Direction.RIGHT);

    final char symbol;
    final int cost;
    final Set<Direction> connections;

    Shape(char symbol, int cost, Direction a, Direction b) {
        this.symbol = symbol;
        this.cost = cost;
        this.connections = EnumSet.of(a, b);
    }

    boolean connects(Direction d) { return connections.contains(d); }

    static Shape fromChar(char c) {
        for (Shape s : Shape.values()) if (s.symbol == c) return s;
        throw new IllegalArgumentException("Unknown shape: " + c);
    }
}

public class Day09Solver {
    private static final String INPUT_FILE = "Day09_Input.txt";

    public static long solvePartOne() {
        return solvePartOne(Day09Input.fromResource(INPUT_FILE));
    }

    static long solvePartOne(Day09Input input) {
        EnumSet<Shape>[][] candidates = initCandidates(input.grid);
        propagate(input.grid, candidates);
        return score(candidates);
    }

    public static long solvePartTwo() {
        return solvePartTwo(Day09Input.fromResource(INPUT_FILE));
    }

    static long solvePartTwo(Day09Input input) {
        EnumSet<Shape>[][] solved = solve(input.grid, initCandidates(input.grid));
        if (solved == null) throw new IllegalStateException("No single-loop solution found");
        return score(solved);
    }

    @SuppressWarnings("unchecked")
    private static EnumSet<Shape>[][] initCandidates(char[][] grid) {
        EnumSet<Shape>[][] candidates = new EnumSet[grid.length][];
        for (int r = 0; r < grid.length; r++) {
            candidates[r] = new EnumSet[grid[r].length];
            for (int c = 0; c < grid[r].length; c++) {
                char ch = grid[r][c];
                candidates[r][c] = switch (ch) {
                    case '#' -> EnumSet.noneOf(Shape.class);
                    case '.' -> EnumSet.allOf(Shape.class);
                    default -> EnumSet.of(Shape.fromChar(ch));
                };
            }
        }
        return candidates;
    }

    private static boolean propagate(char[][] grid, EnumSet<Shape>[][] candidates) {
        int maxRows = grid.length, maxCols = grid[0].length;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < maxRows; r++) {
                for (int c = 0; c < maxCols; c++) {
                    if (grid[r][c] != '.') continue;
                    EnumSet<Shape> current = candidates[r][c];
                    for (Direction d : Direction.values()) {
                        int nr = r + d.dr, nc = c + d.dc; // checking all four neighbors
                        Set<Shape> incomingTraces = Set.of();
                        if (nr >= 0 && nr < maxRows && nc >= 0 && nc < maxCols) {
                            incomingTraces = candidates[nr][nc];
                        }
                        boolean canConnect = incomingTraces.stream().anyMatch(s -> s.connects(d.opposite()));
                        boolean canAvoid = incomingTraces.isEmpty() || incomingTraces.stream().anyMatch(s -> !s.connects(d.opposite()));
                        boolean removedAny = current.removeIf(s -> {
                            if (s.connects(d)) return !canConnect;
                            else return !canAvoid;
                        });
                        if (removedAny) {
                            changed = true;
                        }
                    }
                    if (current.isEmpty()) return false;   // new: contradiction
                }
            }
        }
        return true;
    }

    private static long score(EnumSet<Shape>[][] candidates) {
        long total = 0;
        for (int r = 0; r < candidates.length; r++) {
            for (int c = 0; c < candidates[r].length; c++) {
                EnumSet<Shape> set = candidates[r][c];
                if (set.size() == 1) {
                    total += (long) set.iterator().next().cost * (1 + r + 1000L * c);
                }
            }
        }
        return total;
    }

    private static EnumSet<Shape>[][] solve(char[][] grid, EnumSet<Shape>[][] candidates) {
        if (!propagate(grid, candidates)) return null;
        if (hasPrematureLoop(grid, candidates)) return null;
        int[] cell = pickUnresolved(candidates);
        if (cell == null) return candidates;
        for (Shape s : candidates[cell[0]][cell[1]]) {
            EnumSet<Shape>[][] copy = deepCopy(candidates);
            copy[cell[0]][cell[1]] = EnumSet.of(s);
            EnumSet<Shape>[][] result = solve(grid, copy);
            if (result != null) return result;
        }
        return null;
    }

    private static int[] pickUnresolved(EnumSet<Shape>[][] candidates) {
        int[] best = null;
        int bestSize = Integer.MAX_VALUE;
        for (int r = 0; r < candidates.length; r++) {
            for (int c = 0; c < candidates[r].length; c++) {
                int size = candidates[r][c].size();
                if (size > 1 && size < bestSize) {
                    best = new int[]{r, c};
                    bestSize = size;
                    if (size == 2) return best;   // can't do better
                }
            }
        }
        return best;
    }

    @SuppressWarnings("unchecked")
    private static EnumSet<Shape>[][] deepCopy(EnumSet<Shape>[][] src) {
        EnumSet<Shape>[][] copy = new EnumSet[src.length][];
        for (int r = 0; r < src.length; r++) {
            copy[r] = new EnumSet[src[r].length];
            for (int c = 0; c < src[r].length; c++) {
                copy[r][c] = src[r][c].clone();
            }
        }
        return copy;
    }

    private static boolean hasPrematureLoop(char[][] grid, EnumSet<Shape>[][] candidates) {
        int rows = grid.length, cols = grid[0].length;
        int totalTraces = 0;
        for (char[] row : grid) for (char ch : row) if (ch != '#') totalTraces++;

        boolean[][] visited = new boolean[rows][cols];
        for (int sr = 0; sr < rows; sr++) {
            for (int sc = 0; sc < cols; sc++) {
                if (visited[sr][sc] || candidates[sr][sc].size() != 1) continue;
                visited[sr][sc] = true;
                Direction d = candidates[sr][sc].iterator().next().connections.iterator().next();
                int r = sr, c = sc, length = 1;
                while (true) {
                    r += d.dr;
                    c += d.dc;
                    if (r < 0 || r >= rows || c < 0 || c >= cols) break;
                    if (candidates[r][c].size() != 1) break;          // chain is still open
                    if (r == sr && c == sc) {                         // back at the start: closed loop
                        if (length < totalTraces) return true;
                        break;
                    }
                    if (visited[r][c]) break;
                    visited[r][c] = true;
                    length++;
                    Shape s = candidates[r][c].iterator().next();
                    Direction from = d.opposite();
                    if (!s.connects(from)) break;                     // shouldn't happen after propagate
                    d = s.connections.stream().filter(x -> x != from).findFirst().orElseThrow();
                }
            }
        }
        return false;
    }
}
