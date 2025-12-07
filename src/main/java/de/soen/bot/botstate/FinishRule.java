package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Maze;

public class FinishRule implements ActionRule {

    @Override
    public BotState apply(Maze maze,
                          BotController bot,
                          CollectedForms forms,
                          RoundInput input,
                          BotState currentState) {

        if (input.currentCell() instanceof Finish finish
                && finish.playerId() == bot.getPlayerId()
                && forms.allFormsHaveBeenCollected()) {

            bot.finish();
            return new FinishedState();
        }

        return null;
    }
}
