package de.soen.bot.botstate;

import java.util.List;

import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;
import de.soen.bot.BotController;
import de.soen.bot.Direction;
import de.soen.bot.Pos;

public record FollowingPlan(List<Pos> plan) implements BotState {
    @Override
    public BotState step(Maze maze, BotController bot, RoundInput input) {
        var nextPos = plan.removeFirst();

        for (var direction : Direction.all) {
            if (maze.neighbourInDirection(bot.getCurrentPos(), direction).equals(nextPos)) {
                bot.go(direction);
            }
        }

        if (plan.isEmpty()) {
            // The plan has been executed, switch back to directly looking at the neighbouring cells.
            return new VisitingNeighbours();
        }

        return this;
    }
}
