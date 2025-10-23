package de.soen.bot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import de.soen.bot.input.*;
import de.soen.bot.maze.*;

sealed interface BotState permits BotState.FollowingPlan, BotState.VisitingNeighbours, BotState.FinishedState {
    BotState step(Maze maze, Bot bot, RoundInput input);

    record FollowingPlan(ArrayList<Direction> plan) implements BotState {
        @Override
        public BotState step(Maze maze, Bot bot, RoundInput input) {
            if (plan.isEmpty())
                return new VisitingNeighbours().step(maze, bot, input);

            var direction = plan.removeFirst();
            bot.go(direction);
            return plan.isEmpty() ? new VisitingNeighbours() : new FollowingPlan(plan);
        }
    }

    record VisitingNeighbours() implements BotState {
        @Override
        public BotState step(Maze maze, Bot bot, RoundInput input) {
            switch (input.currentCell()) {
                case Finish(int id) -> {
                    if (id == bot.playerId) {
                        System.out.println("finish");
                        return new FinishedState();
                    }
                }
                default -> {
                }
            }
            var paths = maze.pathsToFinishOrUnknown(bot.playerId, bot.pos);
            if (!paths.isEmpty()) {
                var plan = new ArrayList<>(Arrays.asList(Collections.min(paths).path()));
                if (!plan.isEmpty())
                    return new FollowingPlan(plan).step(maze, bot, input);
            }

            for (var dir : Direction.all) {
                if (maze.get(bot.pos.addDirection(dir)).equals(new Finish(bot.playerId))) {
                    bot.go(dir);
                    return new VisitingNeighbours();
                }
            }
            for (var dir : Direction.all) {
                if (maze.get(bot.pos.addDirection(dir)) instanceof MazeCell.Unknown) {
                    bot.go(dir);
                    return new VisitingNeighbours();
                }
            }
            System.err.println("Failed to find the finish.");
            return new FinishedState();
        }
    }

    record FinishedState() implements BotState {
        @Override
        public BotState step(Maze maze, Bot bot, RoundInput input) {
            bot.finished();
            return this;
        }
    }
}
