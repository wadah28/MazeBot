package de.soen.bot.maze;

public record Wall() implements Cell {
    public String toString() {
        return "Wall";
    }
}
