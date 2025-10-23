package de.soen.bot.maze;

public sealed interface MazeCell permits MazeCell.Unknown, Floor, Wall, Finish {
    public record Unknown() implements MazeCell {
    }
}
