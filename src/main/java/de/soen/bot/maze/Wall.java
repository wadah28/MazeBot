package de.soen.bot.maze;

public record Wall() implements CellStatus, MazeCell {
    public String toString() {
        return "Wall";
    }
}
