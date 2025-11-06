package de.soen.bot;

public enum Direction {
    North, East, South, West;

    public static Direction[] all = new Direction[] {
            East, North, West, South,
    };

    public String toString() {
        return switch (this) {
            case North -> "North";
            case East -> "East";
            case West -> "West";
            case South -> "South";
        };
    }
}
