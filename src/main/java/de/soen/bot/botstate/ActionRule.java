package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Maze;

public interface ActionRule {

    /**
     * Versucht, in dieser Runde eine Aktion auszuführen.
     *
     * @param currentState der aktuelle BotState (meistens ein PlanningState)
     * @return
     *   - neuer BotState, wenn die Regel zuständig war
     *   - null, wenn sie hier nichts macht
     */
    BotState apply(Maze maze,
                   BotController bot,
                   CollectedForms forms,
                   RoundInput input,
                   BotState currentState);
}
