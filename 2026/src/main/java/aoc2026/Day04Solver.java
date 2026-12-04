package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

class Day04Input {
    final List<String> barcodes;

    public Day04Input(String rawText) {
        this.barcodes = rawText
            .lines()
            .map(String::strip)
            .filter(line -> !line.isEmpty())
            .toList();
    }

    static Day04Input fromString(String rawText) {
        return new Day04Input(rawText);
    }

    static Day04Input fromResource(String fileName) {
        try (InputStream in = Day04Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day04Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day04Solver {

    private static final String INPUT_FILE = "Day04_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day04Input.fromResource(INPUT_FILE));
    }

    static Long solvePartOne(Day04Input input) {
        return input.barcodes.stream()
            .mapToLong(Day04Solver::minimumBarcodeInstructions)
            .reduce(0L, Long::sum);
    }

    public static Long solvePartTwo() {
        return solvePartTwo(Day04Input.fromResource(INPUT_FILE));
    }

    static Long solvePartTwo(Day04Input input) {
        return Long.valueOf(minimumBarcodeInstructions(String.join("", input.barcodes)));
    }

    public static Integer minimumBarcodeInstructions(String barcode) {
        for (int chunkSize = 1; chunkSize < barcode.length(); chunkSize++) {
           int nElements = (barcode.length() + chunkSize - 1) / chunkSize;
            List<String> chunks = new ArrayList<>(Collections.nCopies(nElements, ""));
            for (int i = 0; i < barcode.length(); i++) {
                int idx = i / chunkSize;
                chunks.set(idx, chunks.get(idx) + barcode.charAt(i));
            }
            String last = chunks.get(nElements - 1);
            chunks.set(nElements - 1, last + "?".repeat(chunkSize - last.length()));
            if (allBarcodesMatch(chunks)) {
                return chunkSize;
            }
        }
        return barcode.length();
    }

    private static boolean allBarcodesMatch(List<String> chunks) {
        for (int i = 0; i < chunks.get(0).length(); i++) {
            char fixed = '?';
            for (String s: chunks) {
                char c = s.charAt(i);
                if (c == '?') continue;
                if (fixed == '?') fixed = c; // c is not '?' so set fixed to c
                else if (fixed != c) return false; // c is not '?' and fixed is not '?' so check if they are equal
            }
        }
        return true;
    }
    
}
