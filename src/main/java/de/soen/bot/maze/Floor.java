package de.soen.bot.maze;

public record Floor() implements Cell {
    public String toString() {
        return "Floor";
    }

    public boolean canTraverse() { return true; }
}
