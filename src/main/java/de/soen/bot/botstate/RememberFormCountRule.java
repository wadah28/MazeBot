package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Maze;

public class RememberFormCountRule implements ActionRule {
    public BotState apply(Maze maze,
        BotController bot,
        CollectedForms forms,
        InputModels.RoundInput input,
        BotState currentState) {

        for (Cell cell : new Cell[]{
            input.currentCell(),
            input.northCell(),
            input.southCell(),
            input.westCell(),
            input.eastCell()
        }) {
            if (cell instanceof Finish finish) {
                forms.setTotalForms(finish.formCount());
            }
        }

        return null;
    }
}
