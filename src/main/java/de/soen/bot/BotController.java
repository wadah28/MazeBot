package de.soen.bot;

import java.util.ArrayList;
import de.soen.bot.maze.Maze;

public interface BotController {
    public void go(Direction dir);

    public void goBack();

    public void finish();

    public void takeForm(int formId);

    public Pos getCurrentPos();

    public int getPlayerId();
}
