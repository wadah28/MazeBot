package de.soen.bot.maze;

public record Unknown() implements Cell {
    @Override
    public String toString() {
        return "Unknown";
    }
}
