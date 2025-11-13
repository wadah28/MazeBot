package de.soen.bot.botstate;

import de.soen.bot.input.*;
import de.soen.bot.maze.*;
import de.soen.bot.BotController;

public interface BotState {

    BotState step(Maze maze, BotController bot, InputModels.RoundInput input);
}
