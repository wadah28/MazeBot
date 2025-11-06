package de.soen.bot.maze;

public record Finish(int playerId) implements Cell {
    public boolean canTraverse() { return true; }
}

