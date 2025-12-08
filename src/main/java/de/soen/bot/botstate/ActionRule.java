package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels;
import de.soen.bot.maze.Maze;

public interface ActionRule {
    BotState apply(Maze maze,
                   BotController bot,
                   CollectedForms forms,
                   InputModels.RoundInput input,
                   BotState currentState);
}
