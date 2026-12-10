package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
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
        char[][] grid = input.grid;
        int maxRows = grid.length, maxCols = grid[0].length;

        // assign candidates for each cell in the grid
        List<List<EnumSet<Shape>>> candidates = new ArrayList<>();
        for (int r = 0; r < grid.length; r++) {
            List<EnumSet<Shape>> row = new ArrayList<>();
            for (int c = 0; c < grid[r].length; c++) {
                char ch = grid[r][c];
                row.add(switch (ch) {
                    case '#' -> EnumSet.noneOf(Shape.class);
                    case '.' -> EnumSet.allOf(Shape.class);
                    default -> EnumSet.of(Shape.fromChar(ch));
                });
            }
            candidates.add(row);
        }
        // assign traces to damaged traces until no more can be deduced
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < maxRows; r++) {
                for (int c = 0; c < maxCols; c++) {
                    if (grid[r][c] != '.') continue;
                    EnumSet<Shape> current = candidates.get(r).get(c);
                    for (Direction d : Direction.values()) {
                        int nr = r + d.dr, nc = c + d.dc; // checking all four neighbors
                        Set<Shape> incomingTraces = Set.of();
                        if (nr >= 0 && nr < maxRows && nc >= 0 && nc < maxCols) {
                            incomingTraces = candidates.get(nr).get(nc);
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
                }
            }
        }

        long total = 0;
        for (int r = 0; r < maxRows; r++) {
            for (int c = 0; c < maxCols; c++) {
                EnumSet<Shape> set = candidates.get(r).get(c);
                if (set.size() == 1) {
                    total += (long) set.iterator().next().cost * (1 + r + 1000L * c);
                }
            }
        }
        return total;
    }
}
