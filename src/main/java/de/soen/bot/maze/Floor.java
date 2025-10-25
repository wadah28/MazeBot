package de.soen.bot.maze;

public record Floor() implements Cell, MazeCell {
    public String toString() {
        return "Floor";
    }
}
