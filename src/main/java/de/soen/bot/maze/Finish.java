package de.soen.bot.maze;

public record Finish(int playerId, int formCount) implements Cell {
    @Override public boolean canTraverse() { return true; }
}
