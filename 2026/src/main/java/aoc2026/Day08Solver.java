package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

class Day08Input {
    final String seed;
    final int startIdx;
    final int pwdLength;

    public Day08Input(String rawText) {
        String[] lines = rawText.split("\n");
        this.seed = lines[0].split(" ")[1];
        this.startIdx = Integer.parseInt(lines[1].split(" ")[2]);
        this.pwdLength = Integer.parseInt(lines[2].split(" ")[2]);
    }

    static Day08Input fromString(String rawText) {
        return new Day08Input(rawText);
    }

    static Day08Input fromResource(String fileName) {
        try (InputStream in = Day08Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day08Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day08Solver {
    private static final String INPUT_FILE = "Day08_Input.txt";

    public static String solvePartOne() {
        return solvePartOne(Day08Input.fromResource(INPUT_FILE));
    }

    static String solvePartOne(Day08Input input) {
        StringBuilder sb = new StringBuilder(input.seed);
        int currentIdx = 0;
        while (currentIdx < input.startIdx + input.pwdLength) {
            String substring = sb.substring(currentIdx, currentIdx + currentIdx + 1);
            String reversed = new StringBuilder(substring).reverse().toString();
            sb.append(reversed);
            currentIdx ++;
        }
        return sb.substring(input.startIdx - 1, input.startIdx + input.pwdLength - 1);
    }

    public static String solvePartTwo() {
        return solvePartTwo(Day08Input.fromResource(INPUT_FILE));
    }

    static String solvePartTwo(Day08Input input) {
        int seedLength = input.seed.length();
        StringBuilder sb = new StringBuilder();
        long trueStartIdx = input.startIdx + 100_000_000_000_000L - 1;
        while (sb.length() < input.pwdLength) {
            long position = trueStartIdx;
            while (position >= seedLength) {
                long chunk = findChunkForPosition(position, seedLength);
                position = mapNewPosition(position, chunk,
                                                        seedLength);
            }
            sb.append(input.seed.charAt((int) position));
            trueStartIdx ++;
        }
        return sb.toString();
    }

    private static long findChunkForPosition(long position, int seedLength) {
        long k = position - seedLength;
        long i = (long) (Math.sqrt(1 + (8.0 * k)) - 1) / 2;
        while (i * (i + 1) / 2 > k) i --;
        while ((i + 1) * (i + 2) / 2 <= k) i++;
        return i;
    }

    private static long mapNewPosition(long position, long chunk, int seedLength) {
        long start = seedLength + chunk * (chunk + 1) / 2;
        long offset = position - start;
        return 2 * chunk - offset;
    }
}
