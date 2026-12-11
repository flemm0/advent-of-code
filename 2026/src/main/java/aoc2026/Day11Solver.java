package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.function.LongPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Day11Input {
    final String[] logisticsSoftware;

    public Day11Input(String rawText) {
        this.logisticsSoftware = rawText.split("\n");
    }

    static Day11Input fromString(String rawText) {
        return new Day11Input(rawText);
    }

    static Day11Input fromResource(String fileName) {
        try (InputStream in = Day11Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day11Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

class Instruction {
    enum Op { ADD, SUBTRACT_FROM }

    private static final Pattern PATTERN = Pattern.compile(
        "acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");

    final Op op;
    final long x;
    final LongPredicate cond;

    Instruction(Op op, long x, LongPredicate cond) {
        this.op = op;
        this.x = x;
        this.cond = cond;
    }

    static Instruction fromString(String line) {
        Matcher m = PATTERN.matcher(line.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Could not parse instructions: " + line);
        }
        Op op = m.group(1) != null ? Op.ADD : Op.SUBTRACT_FROM;
        long x = Long.parseLong(op == Op.ADD ? m.group(1) : m.group(2));
        LongPredicate cond = acc -> true;  // no "if" in the instructions means no condition aka always run
        if (m.group(3) != null) {
            long y = Long.parseLong(m.group(4));
            cond = m.group(3).equals("<") ? acc -> acc < y : acc -> acc > y;
        }
        return new Instruction(op, x, cond);
    }

    long apply(long acc) {
        if (!cond.test(acc)) return acc;
        return op == Op.ADD ? acc + x : x - acc;
    }
}

public class Day11Solver {
    private static final String INPUT_FILE = "Day11_Input.txt";

    public static long solvePartOne() {
        return solvePartOne(Day11Input.fromResource(INPUT_FILE));
    }

    static long solvePartOne(Day11Input input) {
        String[] logisticsSoftware = input.logisticsSoftware;
        long acc = 2026L;
        for (String line : logisticsSoftware) {
            Instruction instruction = Instruction.fromString(line);
            acc = instruction.apply(acc);
        }
        return acc;
    }
}
