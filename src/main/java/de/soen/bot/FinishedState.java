package de.soen.bot;

import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;

public record FinishedState() implements BotState {
    @Override
    public BotState step(Maze maze, BotController bot, RoundInput input) {
        // Do nothing!
        return this;
    }
}
