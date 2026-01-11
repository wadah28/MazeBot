package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Sheet;

public class TakeSheetRule implements ActionRule {

    @Override
    public BotState apply(Maze maze,
                          BotController bot,
                          CollectedForms forms,
                          RoundInput input,
                          BotState currentState) {

        if (input.currentCell() instanceof Sheet
                && !forms.allFormsHaveBeenCollected()) {

            bot.take();
            return currentState;
        }

        return null;
    }
}
