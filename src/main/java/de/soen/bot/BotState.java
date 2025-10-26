package de.soen.bot;

import de.soen.bot.input.*;
import de.soen.bot.maze.*;

interface BotState {
    BotState step(Maze maze, BotController bot, RoundInput input);
}
