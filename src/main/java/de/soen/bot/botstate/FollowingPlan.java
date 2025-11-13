package de.soen.bot.botstate;

import java.util.List;

import de.soen.bot.input.InputModels;
import de.soen.bot.maze.Maze;
import de.soen.bot.BotController;
import de.soen.bot.Direction;
import de.soen.bot.Pos;

public record FollowingPlan(List<Pos> plan, BotState stateAfterPlan) implements BotState {
    @Override
    public BotState step(Maze maze, BotController bot, InputModels.RoundInput input) {
        var nextPos = plan.removeFirst();

        for (var direction : Direction.all) {
            if (maze.neighbourInDirection(bot.getCurrentPos(), direction).equals(nextPos)) {
                bot.go(direction);
            }
        }

        if (plan.isEmpty()) {
            // The plan has been executed, switch to the next BotState.
            return stateAfterPlan;
        }

        return this;
    }
}
