package de.soen.bot.botstate;

import java.util.ArrayList;

import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;
import de.soen.bot.BotController;
import de.soen.bot.Direction;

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
