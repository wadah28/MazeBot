package de.soen.bot.maze;

public record Finish(int playerId) implements CellStatus, MazeCell {
}

