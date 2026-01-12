package com.papersoccer;

import java.util.Arrays;
import java.util.Optional;

public enum Direction {
    NORTH_WEST(1, -1, -1, "NW"),
    NORTH(2, -1, 0, "N"),
    NORTH_EAST(3, -1, 1, "NE"),
    WEST(4, 0, -1, "W"),
    EAST(5, 0, 1, "E"),
    SOUTH_WEST(6, 1, -1, "SW"),
    SOUTH(7, 1, 0, "S"),
    SOUTH_EAST(8, 1, 1, "SE");

    private final int code;
    private final int deltaRow;
    private final int deltaCol;
    private final String label;

    Direction(int code, int deltaRow, int deltaCol, String label) {
        this.code = code;
        this.deltaRow = deltaRow;
        this.deltaCol = deltaCol;
        this.label = label;
    }

    public int code() {
        return code;
    }

    public int deltaRow() {
        return deltaRow;
    }

    public int deltaCol() {
        return deltaCol;
    }

    public String label() {
        return label;
    }

    public Direction opposite() {
        return Arrays.stream(values())
                .filter(d -> d.deltaRow == -deltaRow && d.deltaCol == -deltaCol)
                .findFirst()
                .orElseThrow();
    }

    public static Optional<Direction> fromInput(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String trimmed = input.trim().toLowerCase();
        if (trimmed.length() == 1) {
            char c = trimmed.charAt(0);
            if (Character.isDigit(c)) {
                int numeric = Character.digit(c, 10);
                return fromCode(numeric);
            }
        }
        switch (trimmed) {
            case "1":
            case "nw":
                return Optional.of(NORTH_WEST);
            case "2":
            case "n":
                return Optional.of(NORTH);
            case "3":
            case "ne":
                return Optional.of(NORTH_EAST);
            case "4":
            case "w":
                return Optional.of(WEST);
            case "5":
            case "e":
                return Optional.of(EAST);
            case "6":
            case "sw":
                return Optional.of(SOUTH_WEST);
            case "7":
            case "s":
                return Optional.of(SOUTH);
            case "8":
            case "se":
                return Optional.of(SOUTH_EAST);
            default:
                return fromCode(parseIntSafe(trimmed));
        }
    }

    public static Optional<Direction> fromCode(int numeric) {
        return Arrays.stream(values())
                .filter(d -> d.code == numeric)
                .findFirst();
    }

    private static int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return Integer.MIN_VALUE;
        }
    }

    @Override
    public String toString() {
        return label + "(" + code + ")";
    }
}
