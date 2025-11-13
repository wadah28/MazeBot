package de.soen.bot.botstate;

import de.soen.bot.input.InputModels;
import de.soen.bot.maze.Maze;
import de.soen.bot.BotController;

public record FinishedState() implements BotState {
    @Override
    public BotState step(Maze maze, BotController bot, InputModels.RoundInput input) {
        // Do nothing!
        return this;
    }
}
