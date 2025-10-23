package de.soen.bot.maze;

public record Floor() implements CellStatus, MazeCell {
    public String toString() {
        return "Floor";
    }
}
