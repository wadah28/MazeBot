package de.soen.bot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import de.soen.bot.input.*;
import de.soen.bot.maze.*;

sealed interface BotState permits BotState.FollowingPlan, BotState.VisitingNeighbours, BotState.FinishedState {
    BotState step(Maze maze, BotController bot, RoundInput input);

    record FollowingPlan(ArrayList<Direction> plan) implements BotState {
        @Override
        public BotState step(Maze maze, BotController bot, RoundInput input) {
            var direction = plan.removeFirst();
            bot.go(direction);

            if (plan.isEmpty()) {
                // The plan has been executed, switch back to directly looking at the neighbouring cells.
                return new VisitingNeighbours();
            }

            return this;
        }
    }

    record VisitingNeighbours() implements BotState {
        @Override
        public BotState step(Maze maze, BotController bot, RoundInput input) {
            // If the bot is currently at its finish,
            if (input.currentCell() instanceof Finish(int id) && id == bot.getPlayerId()) {
                // then print "finish" and transition into the FinishedState.
                bot.finish();
                return new FinishedState();
            }

            // Search the entire maze for paths to the finish or undiscovered cells.
            var paths = maze.pathsToFinishOrUnknown(bot.getPlayerId(), bot.getCurrentPos());

            // If at least one path was found,
            if (!paths.isEmpty()) {
                // choose the shortest (best) path.
                var plan = new ArrayList<>(Arrays.asList(Collections.min(paths).path()));

                // If the plan is not empty, which means that the destination has not already been reached,
                if (!plan.isEmpty()) {
                    // follow the plan.
                    return new FollowingPlan(plan).step(maze, bot, input);
                }
            }

            // Check all neighbouring cells for whether they contain the finish.
            for (var dir : Direction.all) {
                if (maze.get(bot.getCurrentPos().addDirection(dir)).equals(new Finish(bot.getPlayerId()))) {
                    // The cell in this `dir` is the finish, go there!
                    bot.go(dir);
                    return this;
                }
            }

            // Check all neighbouring cells for whether they are still unknown.
            for (var dir : Direction.all) {
                if (maze.get(bot.getCurrentPos().addDirection(dir)) instanceof MazeCell.Unknown) {
                    // The cell in this `dir` is still unknown, go there!
                    bot.go(dir);
                    return this;
                }
            }

            // At this point, no path to an unkown cell or the finish cell could be found.

            System.err.println("Failed to find the finish.");
            return new FinishedState();
        }
    }

    record FinishedState() implements BotState {
        @Override
        public BotState step(Maze maze, BotController bot, RoundInput input) {
            // Do nothing!
            return this;
        }
    }
}
