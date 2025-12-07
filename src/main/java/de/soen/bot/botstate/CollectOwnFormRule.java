package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;

public class CollectOwnFormRule implements ActionRule {

    @Override
    public BotState apply(Maze maze,
                          BotController bot,
                          CollectedForms forms,
                          RoundInput input,
                          BotState currentState) {

        if (input.currentCell() instanceof Form form
                && form.playerId() == bot.getPlayerId()
                && forms.canCollectForm(form.formId())) {

            bot.takeForm(form.formId());
            forms.addCollectedForm(form.formId());

            return currentState;
        }

        return null;
    }
}
