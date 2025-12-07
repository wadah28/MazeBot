package de.soen.bot.botstate;

import java.util.List;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Maze;

public class PathPlanningRule implements ActionRule {

    @Override
    public BotState apply(Maze maze,
                          BotController bot,
                          CollectedForms forms,
                          RoundInput input,
                          BotState currentState) {

        if (!(currentState instanceof PlanningState planning)) {
            return null;
        }

        List<Maze.Path> allPaths = maze.findPaths(
                bot.getCurrentPos(),
                planning::isCellInteresting,
                pos -> planning.shouldAvoidCell(pos, input)
        );

        if (allPaths.isEmpty()) {
            return null;
        }

        var bestPath = planning.chooseBestPath(allPaths, input);
        if (bestPath.isEmpty()) {
            return null;
        }

        return new FollowingPlan(bestPath, currentState)
                .step(maze, bot, input);
    }
}
