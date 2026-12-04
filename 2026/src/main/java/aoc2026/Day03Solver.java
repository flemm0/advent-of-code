package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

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

record Coordinate(int x, int y) { }

record Diagonal(Coordinate p1, Coordinate p2) {
    // always order p1 and p2 by x then y coordinates
    private static final Comparator<Coordinate> ORDER =
        Comparator.comparing(Coordinate::x).thenComparing(Coordinate::y);
    
    public Diagonal {
        if (ORDER.compare(p1, p2) > 0) {
            Coordinate tmp = p1;
            p1 = p2;
            p2 = tmp;
        }
    }

    public Diagonal otherDiagonal() {
        int dx = p2.x() - p1.x();
        int dy = p2.y() - p1.y();
        int sx = p1.x() + p2.x();
        int sy = p1.y() + p2.y();
        return new Diagonal(
            new Coordinate((sx - dy) / 2, (sy + dx) / 2),
            new Coordinate((sx + dy) / 2, (sy - dx) / 2)
        );
    }

    public boolean isSquareDiagonal() {
        return Math.abs(p1.x() - p2.x()) == Math.abs(p1.y() - p2.y());
    }

    public boolean hasIntegerOtherDiagonal() {
        return (p2.x() - p1.x() + p2.y() - p1.y()) % 2 == 0;
    }
}

public class Day03Solver {

    private static final String INPUT_FILE = "Day03_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day03Input.fromResource(INPUT_FILE));
    }

    static Long solvePartOne(Day03Input input) {
        var treeCoordinates = getTreeCoordinates(input);
        Set<Coordinate> trees = new HashSet<>(treeCoordinates);
        long squareCount = 0;
        for (int i = 0; i < treeCoordinates.size(); i++) {
            for (int j = i + 1; j < treeCoordinates.size(); j++) {
                Diagonal diagonal = new Diagonal(treeCoordinates.get(i), treeCoordinates.get(j));
                if (diagonal.isSquareDiagonal()) {
                    Diagonal otherDiagonal = diagonal.otherDiagonal();
                    if (trees.contains(otherDiagonal.p1()) && trees.contains(otherDiagonal.p2())) {
                        squareCount++;
                    }
                }
            }
        }
        return squareCount / 2;
    }

    public static Long solvePartTwo() {
        return solvePartTwo(Day03Input.fromResource(INPUT_FILE));
    }

    static Long solvePartTwo(Day03Input input) {
        var treeCoordinates = getTreeCoordinates(input);
        Set<Coordinate> trees = new HashSet<>(treeCoordinates);
        long squareCount = 0;
        for (int i = 0; i < treeCoordinates.size(); i++) {
            for (int j = i + 1; j < treeCoordinates.size(); j++) {
                Diagonal diagonal = new Diagonal(treeCoordinates.get(i), treeCoordinates.get(j));
                if (diagonal.hasIntegerOtherDiagonal()) {
                    Diagonal otherDiagonal = diagonal.otherDiagonal();
                    if (trees.contains(otherDiagonal.p1()) && trees.contains(otherDiagonal.p2())) {
                        squareCount++;
                    }
                }
            }
        }
        return squareCount / 2;
    }

    private static List<Coordinate> getTreeCoordinates(Day03Input input) {
        var grid = input.grid;
        List<Coordinate> treeCoordinates = new ArrayList<>();
        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).size(); col++) {
                if (grid.get(row).get(col) == '#') {
                    treeCoordinates.add(new Coordinate(col, row));
                }
            }
        }
        return treeCoordinates;
    }
}
