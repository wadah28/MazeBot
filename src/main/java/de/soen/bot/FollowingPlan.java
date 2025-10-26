package de.soen.bot;

import java.util.ArrayList;

import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;

public record FollowingPlan(ArrayList<Direction> plan) implements BotState {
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
