package de.soen.bot.maze;

public record Form(int playerId, int formId) implements Cell  {
    @Override public boolean canTraverse() { return true; }
}
