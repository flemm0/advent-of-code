package aoc2026;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

class Day05Input {
    final List<String> buttons;

    public Day05Input(String rawText) {
        this.buttons = Arrays.asList(rawText.split("\\s+"));
    }

    static Day05Input fromString(String rawText) {
        return new Day05Input(rawText);
    }

    static Day05Input fromResource(String fileName) {
        try (InputStream in = Day05Input.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                throw new IllegalArgumentException("Resource not found: " + fileName);
            }
            return new Day05Input(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

public class Day05Solver {
    private static final String INPUT_FILE = "Day05_Input.txt";

    public static Long solvePartOne() {
        return solvePartOne(Day05Input.fromResource(INPUT_FILE));
    }
    
    static Long solvePartOne(Day05Input input) {
        List<String> buttons = input.buttons;
        List<List<String>> buttonCombos = new ArrayList<>();
        for (int i = 0; i < buttons.size(); i++) {
            buttonCombos.add(List.of(buttons.get(i)));
            for (int j = 0; j < buttons.size(); j++) {
                buttonCombos.add(List.of(buttons.get(i), buttons.get(j)));
                for (int k = 0; k < buttons.size(); k++) {
                    buttonCombos.add(List.of(buttons.get(i), buttons.get(j), buttons.get(k)));
                }
            }
        }
        Set<Long> resultingValues = new HashSet<>();
        for (List<String> buttonCombo: buttonCombos) {
            Long currentValue = 0L;
            for (String button: buttonCombo) {
                currentValue = transformWithButton(currentValue, button);
            }
            resultingValues.add(currentValue);
        }
        return resultingValues.stream().mapToLong(Long::longValue).sum();
    }

    public static Long solvePartTwo() {
        return solvePartTwo(Day05Input.fromResource(INPUT_FILE));
    }

    static Long solvePartTwo(Day05Input input) {
        List<String> buttons = input.buttons;
        Set<Long> resultingValues = new HashSet<>(Set.of(0L));
        Set<Long> frontier = Set.of(0L);
        while (!frontier.isEmpty()) {
            Set<Long> newlyFound = new HashSet<>();
            for (Long value: frontier) {
                for (String button: buttons) {
                    Long transformed = cappedTransformWithButton(value, button);
                    if (resultingValues.add(transformed)) {
                        newlyFound.add(transformed);
                    }
                }
            }
            frontier = newlyFound;
        }
        return resultingValues.stream().mapToLong(Long::longValue).sum();
    }

    private static Long cappedTransformWithButton(Long inputNum, String button) {
        Long result = transformWithButton(inputNum, button);
        return result > 9999 ? inputNum : result;
    }

    private static String stripBrackets(String button) {
        return button.replaceAll("[\\[\\]]", "");
    }

    private static Long transformWithButton(Long inputNum, String button) {
        if (inputNum == null) {
            inputNum = 0L;
        }
        return switch (button) {
            case String s when s.matches("\\[(\\d+)\\]") -> {
                String digits = stripBrackets(s);
                yield Long.valueOf(inputNum == 0 ? digits : inputNum + digits);
            }
            case String s when s.matches("\\[\\*(\\d+)\\]") -> {
                yield Long.valueOf(inputNum * Integer.valueOf(
                    stripBrackets(button).replace("*", "")));
            }
            case String s when s.matches("\\[/(\\d+)\\]") -> {
                yield Long.valueOf(inputNum / Integer.valueOf(
                   stripBrackets(button).replace("/", "")));
            }
            case String s when s.matches("\\[(\\d)->(\\d)\\]") -> {
                yield Long.valueOf(String.valueOf(inputNum).replace(
                    s.charAt(1), s.charAt(4)));
            }
            case String s when s.equals("[oct]") -> {
                yield Long.valueOf(Long.toOctalString(inputNum));
            }
            case String s when s.equals("[bksp]") -> {
                String str = String.valueOf(inputNum);
                yield str.length() == 1 ? 0L : Long.valueOf(str.substring(0, str.length() - 1));
            }
            default -> throw new IllegalArgumentException("Unknown button: " + button);
        };
    }
}
