package de.soen.bot.maze;

import de.soen.bot.maze.Cell;

public record Unknown() implements Cell{
    @Override public String keyword() { return "UNKNOWN"; }

    @Override public Cell parse(String[] tokens) {
        return new Unknown();
    }
    @Override
    public String toString() {
        return "Unknown";
    }
}
