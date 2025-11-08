package de.soen.bot.botstate;

import java.util.Collections;
import java.util.List;
import de.soen.bot.BotController;
import de.soen.bot.Direction;
import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Maze.Solution;
import de.soen.bot.maze.Unknown;

public record VisitingNeighbours() implements BotState {

    @Override
    public BotState step(Maze maze, BotController bot, RoundInput input) {

        if (input.currentCell() instanceof Form form
                && form.playerId() == bot.getPlayerId()
                && form.formId() == bot.getNextFormId()
                && !bot.hasCollectedForm(form.formId())) {

            bot.takeForm(form.formId());
            return this;
        }

        if (input.currentCell() instanceof Finish finish && finish.playerId() == bot.getPlayerId()) {
            bot.ensureRequiredFormsFromFinish(finish.formCount());
            if (bot.hasAllForms()) {
                bot.finish();
                return new FinishedState();
            }
        }


        List<Solution> allSolutions = maze.pathsToFinishOrUnknown(bot.getPlayerId(),
                bot.getCurrentPos());
        if (!allSolutions.isEmpty()) {
            Solution best = chooseBestSolution(maze, allSolutions, bot);

            if (best != null && !best.path().isEmpty()) {
                return new FollowingPlan(best.path()).step(maze, bot, input);
            }
        }

        for (var dir : Direction.all) {
            if (maze.get(bot.getCurrentPos().addDirection(dir)) instanceof Unknown) {
                bot.go(dir);
                return this;
            }
        }

        System.err.println("Failed to find the finish.");
        return new FinishedState();
    }

    /**
     * Wählt aus allen Lösungen das sinnvollste Ziel:
     * - Wenn noch nicht alle Formen da:
     *   - bevorzugt eigene, noch nicht gesammelte Formen
     *   - sonst Frontiers (Floor neben Unknown)
     *   - Finish wird ignoriert, solange noch Formen fehlen
     * - Wenn alle Formen da:
     *   - nimmt den kürzesten Pfad zum eigenen Finish
     */
    private Solution chooseBestSolution(Maze maze, List<Solution> solutions, BotController bot) {
        Solution best = null;

        boolean allFormsCollected = bot.hasAllForms();

        for (var sol : solutions) {
            var path = sol.path();
            if (path.isEmpty()) continue;

            var dest = path.get(path.size() - 1);
            var cell = maze.get(dest);

            boolean isOwnFinish = cell instanceof Finish f && f.playerId() == bot.getPlayerId();
            boolean isOwnForm = cell instanceof Form form
                                && form.playerId() == bot.getPlayerId()
                                && !bot.hasCollectedForm(form.formId());

            if (!allFormsCollected) {
                if (isOwnFinish) {
                    continue;
                }
                if (isOwnForm) {
                    if (best == null) {
                        best = sol;
                    } else if (best.path().size() > path.size()) {
                        best = sol;
                    }
                    continue;
                }

                if (best == null) {
                    best = sol;
                } else if (best.path().size() > path.size()) {
                    best = sol;
                }
            } else {
                if (!isOwnFinish) {
                    continue;
                }

                if (best == null || best.path().size() > path.size()) {
                    best = sol;
                }
            }
        }
        if (best == null && !solutions.isEmpty()) {
            if (allFormsCollected) {
                return null;
            } else {
                return Collections.min(solutions);
            }
        }

        return best;
    }
}
