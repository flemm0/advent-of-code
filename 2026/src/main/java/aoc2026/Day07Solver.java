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

record Rule(String kind, String a, String b, String c, int dx, int dy) { }

public class Day07Solver {
    private static final String INPUT_FILE = "Day07_Input.txt";
    private static final double EPS = 1e-9;

    public static String solvePartOne() {
        return solvePartOne(Day07Input.fromResource(INPUT_FILE));
    }

    static String solvePartOne(Day07Input input) {
        Map<String, Node> graph = buildGraph(input.instructions);
        return findCoordinatesDfs(graph, graph.get("SHOVEL")).toString();
    }

    public static String solvePartTwo() {
        return solvePartTwo(Day07Input.fromResource(INPUT_FILE));
    }

    static String solvePartTwo(Day07Input input) {
        List<Rule> rules = buildRules(input.instructions);
        // map each letter to a column number
        Map<String, Integer> idx = new HashMap<>();
        for (Rule r : rules) {
            for (String name : new String[] { r.a(), r.b(), r.c() }) {
                if (name != null) idx.putIfAbsent(name, idx.size());
            }
        }

        int n = idx.size();
        double[][] m = new double[rules.size()][n + 2]; // n + 2 for coefficients + rhs x, rhs y
        for (int i = 0; i < rules.size(); i++) {
            Rule rule = rules.get(i);
            double[] row = m[i];
            switch (rule.kind()) {
                case "at" -> {
                    row[idx.get(rule.a())] += 1;
                    row[n] = rule.dx();
                    row[n + 1] = rule.dy();
                }
                case "from" -> {
                    row[idx.get(rule.a())] += 1;
                    row[idx.get(rule.b())] -= 1;
                    row[n] = rule.dx();
                    row[n + 1] = rule.dy();
                }
                case "between" -> {
                    row[idx.get(rule.a())] += 2;
                    row[idx.get(rule.b())] -= 1;
                    row[idx.get(rule.c())] -= 1;
                }
            }
        }

        return solveForX(m, idx).toString();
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

    private static List<Rule> buildRules(List<String> instructions) {
        List<Rule> rules = new ArrayList<>();
        for (String instruction : instructions) {
            String[] parts = instruction.split(" ");
            switch (parts[2]) {
                case "at" -> {
                    int dx = Integer.parseInt(parts[3].split(",")[0]);
                    int dy = Integer.parseInt(parts[3].split(",")[1]);
                    rules.add(new Rule(
                        "at", parts[0], null,
                        null, dx, dy));
                }
                case "between" -> {
                    rules.add(new Rule(
                        "between", parts[0], parts[parts.length - 3],
                        parts[parts.length - 1], 0, 0));
                }
                default -> {
                    int dx = Integer.parseInt(parts[2].split(",")[0]);
                    int dy = Integer.parseInt(parts[2].split(",")[1]);
                    rules.add(new Rule(
                        "from", parts[0], parts[parts.length - 1],
                        null, dx, dy));
                }
            }
        }
        return rules;
    }

    private static Coordinate solveForX(double[][] matrix, Map<String, Integer> columnOf) {
        int unknowns = columnOf.size();
        int[] pivotRowOf = new int[unknowns];  // stores what row holds each unknown's "1" in the matrix
        Arrays.fill(pivotRowOf, -1);

        int nextPivotRow = 0;
        for (int col = 0; col < unknowns && nextPivotRow < matrix.length; col++) {
            int best = rowWithLargestValue(matrix, col, nextPivotRow);
            if (isZero(matrix[best][col])) continue;  // no row can pin down this unknown

            swapRows(matrix, best, nextPivotRow);
            double[] pivotRow = matrix[nextPivotRow];

            divideRow(pivotRow, pivotRow[col]);  // pivot becomes 1
            clearColumnExcept(matrix, col, pivotRow);  // every other row gets 0 here

            pivotRowOf[col] = nextPivotRow++;
        }

        return readSolution(matrix, pivotRowOf, columnOf.get("X"), unknowns);
    }

    private static int rowWithLargestValue(double[][] matrix, int col, int fromRow) {
        int best = fromRow;
        for (int i = fromRow + 1; i < matrix.length; i++) {
            if (Math.abs(matrix[i][col]) > Math.abs(matrix[best][col])) {
                best = i;
            }
        }
        return best;
    }

    private static boolean isZero(double v) {
        return Math.abs(v) < EPS;
    }

    private static void swapRows(double[][] matrix, int a, int b) {
        double[] tmp = matrix[a];
        matrix[a] = matrix[b];
        matrix[b] = tmp;
    }

    private static void divideRow(double[] row, double divisor) {
        for (int j = 0; j < row.length; j++) row[j] /= divisor;
    }

    /** Substitutes the pivot row into every other equation, so `col` disappears from them. */
    private static void clearColumnExcept(double[][] matrix, int col, double[] pivotRow) {
        for (double[] row : matrix) {
            if (row == pivotRow || isZero(row[col])) continue;
            double f = row[col];                         // how many copies of the pivot row cancel it
            subtractMultiple(row, pivotRow, f);
        }
    }

    /** row = row - f * other, across every column including both right-hand sides. */
    private static void subtractMultiple(double[] row, double[] other, double f) {
        for (int j = 0; j < row.length; j++) row[j] -= f * other[j];
    }

    /** After elimination, X's row should read "1·X = (x, y)". */
    private static Coordinate readSolution(double[][] matrix, int[] pivotRowOf, int col, int unknowns) {
        int rowIndex = pivotRowOf[col];
        if (rowIndex < 0) throw new IllegalStateException("X is not determined");

        double[] row = matrix[rowIndex];
        for (int j = 0; j < unknowns; j++) {
            if (j != col && !isZero(row[j])) throw new IllegalStateException("X depends on a free variable");
        }

        int xRhs = unknowns, yRhs = unknowns + 1;
        return new Coordinate((int) Math.round(row[xRhs]), (int) Math.round(row[yRhs]));
    }
}
