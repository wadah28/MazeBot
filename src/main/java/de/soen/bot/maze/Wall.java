package de.soen.bot.maze;

public record Wall() implements Cell {
    @Override
    public String toString() {
        return "Wall";
    }
}
