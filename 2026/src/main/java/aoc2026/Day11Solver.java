package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
    final long y;
    final Character comp;

    Instruction(Op op, long x, LongPredicate cond, long y, Character comp) {
        this.op = op;
        this.x = x;
        this.cond = cond;
        this.y = y;
        this.comp = comp;
    }

    static Instruction fromString(String line) {
        Matcher m = PATTERN.matcher(line.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Could not parse instructions: " + line);
        }
        Op op = m.group(1) != null ? Op.ADD : Op.SUBTRACT_FROM;
        long x = Long.parseLong(op == Op.ADD ? m.group(1) : m.group(2));
        
        long y = 0;  // not used when comp is null
        Character comp = null; // null means no condition
        if (m.group(3) != null) {
            y = Long.parseLong(m.group(4));
            comp = m.group(3).charAt(0);
        }
        
        LongPredicate cond;
        if (comp == null) {
            cond = acc -> true;
        } else {
            final long yy = y;  // effectively final copy for the lambda
            cond = comp == '<' ? acc -> acc < yy : acc -> acc > yy;
        }
        return new Instruction(op, x, cond, y, comp);
    }

    long apply(long acc) {
        if (!cond.test(acc)) return acc;
        return op == Op.ADD ? acc + x : x - acc;
    }

    List<Range> applyInverse(Range r) {
        long lowCond = Long.MIN_VALUE, highCond = Long.MAX_VALUE;
        if (comp != null) {
            if (comp == '<') highCond = y - 1; else lowCond = y + 1;
        }

        List<Range> out = new ArrayList<>();

        // case when the condition passed
        Range pre = op == Op.ADD
            ? new Range(r.low() - x, r.high() - x)
            : new Range(x - r.high(), x - r.low());
        Range ran = pre.intersect(lowCond, highCond);
        if (ran != null) out.add(ran);

        // skipped
        // part of r where condition is false
        if (comp != null) {
            Range skip = comp == '<'
                ? r.intersect(y, Long.MAX_VALUE)  // !(a < y) -> a >= y
                : r.intersect(Long.MIN_VALUE, y); // !(a > y) -> a <= y
            if (skip != null) out.add(skip);
        }
        return out;
    }
}

record Range(long low, long high) {
    Range intersect(long otherLow, long otherHigh) {
        long maxLow = Math.max(low, otherLow), minHigh = Math.min(high, otherHigh);
        return maxLow <= minHigh ? new Range(maxLow, minHigh) : null;
    }

    long size() {
        return high - low + 1;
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

    public static long solvePartTwo() {
        return solvePartTwo(Day11Input.fromResource(INPUT_FILE));
    }

    static long solvePartTwo(Day11Input input) {
        String[] logisticsSoftware = input.logisticsSoftware;
        List<Range> ranges = new ArrayList<>(List.of(new Range(2026L, 2026L)));
        for (int i = logisticsSoftware.length - 1; i >= 0; i--) {
            Instruction instruction = Instruction.fromString(logisticsSoftware[i]);
            List<Range> next = new ArrayList<>();
            for (Range r : ranges) {
                next.addAll(instruction.applyInverse(r));
            }
            ranges = merge(next);
        }
        return ranges.stream()
            .mapToLong(Range::size)
            .sum();
    }

    static List<Range> merge(List<Range> ranges) {
        if (ranges.isEmpty()) return ranges;
        List<Range> sorted = new ArrayList<>(ranges);
        sorted.sort(Comparator.comparingLong(Range::low));

        List<Range> merged = new ArrayList<>();
        Range cur = sorted.get(0);
        for (int i = 1; i < sorted.size(); i++) {
            Range r = sorted.get(i);
            if (r.low() <= cur.high() + 1) {          // overlapping or adjacent
                cur = new Range(cur.low(), Math.max(cur.high(), r.high()));
            } else {
                merged.add(cur);
                cur = r;
            }
        }
        merged.add(cur);
        return merged;
    }
}
