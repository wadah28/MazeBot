package de.soen.bot.maze;

public record Finish(int playerId, int formCount) implements Cell {
    public boolean canTraverse() { return true; }
}

