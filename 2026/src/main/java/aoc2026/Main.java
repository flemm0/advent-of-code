package aoc2026;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Usage: Main [day [part]]
 * No arguments runs every day; a day alone runs both of its parts.
 */
public class Main {
    private static final String SEPARATOR = "=".repeat(30);

    public static void main(String[] args) {
        Integer onlyDay = args.length > 0 ? parseArg(args[0], "day", 1, 25) : null;
        Integer onlyPart = args.length > 1 ? parseArg(args[1], "part", 1, 2) : null;

        System.out.println();
        System.out.println("Advent of Code 2026!");
        int first = onlyDay != null ? onlyDay : 1;
        int last = onlyDay != null ? onlyDay : 25;
        for (int day = first; day <= last; day++) {
            String className = String.format("aoc2026.Day%02dSolver", day);
            Class<?> solver;
            try {
                solver = Class.forName(className);
            } catch (ClassNotFoundException e) {
                if (onlyDay != null) {
                    System.out.println("Day " + day + " is not implemented yet.");
                }
                continue; // day is not implemented yet
            }
            System.out.println();
            System.out.println(SEPARATOR);
            System.out.println();
            System.out.println("Day " + day + ":");
            if (onlyPart == null || onlyPart == 1) {
                runPart(solver, "solvePartOne", "  Part 1: ", onlyPart != null);
            }
            if (onlyPart == null || onlyPart == 2) {
                runPart(solver, "solvePartTwo", "  Part 2: ", onlyPart != null);
            }
        }
    }

    private static int parseArg(String value, String name, int min, int max) {
        try {
            int n = Integer.parseInt(value);
            if (n >= min && n <= max) {
                return n;
            }
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new IllegalArgumentException(
            name + " must be a number from " + min + " to " + max + ", got: " + value);
    }

    private static void runPart(Class<?> solver, String methodName, String label, boolean requested) {
        try {
            Method m = solver.getMethod(methodName);
            System.out.println(label + m.invoke(null)); // invoke the static method
        } catch (NoSuchMethodException e) {
            if (requested) {
                System.out.println(label + "not implemented yet");
            }
        } catch (InvocationTargetException e) {
            System.out.println(label + "ERROR " + e.getCause());
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
