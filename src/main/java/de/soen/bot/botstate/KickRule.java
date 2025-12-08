package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Direction;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.*;

public class KickRule implements ActionRule {


    private final boolean enabeled ;

    public KickRule(boolean enabeled) {
        this.enabeled = enabeled;
    }

    @Override
    public BotState apply(Maze maze,
                          BotController bot,
                          CollectedForms forms,
                          RoundInput input,
                          BotState currentState) {
        if (!enabeled){
            return null ;
        }

        if (!(input.currentCell() instanceof Form form)) {
            return null;
        }

        if (form.playerId() == bot.getPlayerId()) {
            return null;
        }
        for (var dir : Direction.all) {
            var targetPos  = maze.neighbourInDirection(bot.getCurrentPos(), dir);
            var targetCell = maze.get(targetPos);

            if (targetCell instanceof Floor) {
                bot.kick(dir);
                // Bot bleibt im aktuellen State
                return currentState;
            }
        }
        return null;
    }

    public boolean isEnabeled() {
        return enabeled;
    }
}
