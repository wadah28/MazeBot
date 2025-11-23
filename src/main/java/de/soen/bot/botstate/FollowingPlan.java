package de.soen.bot.botstate;

import java.util.ArrayList;
import java.util.List;

import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Maze;
import de.soen.bot.BotController;
import de.soen.bot.Direction;
import de.soen.bot.Pos;

public class FollowingPlan implements BotState {
    private ArrayList<Pos> plan;
    private ArrayList<Pos> history = new ArrayList<Pos>();
    private BotState stateAfterPlan;

    public FollowingPlan(List<Pos> plan, BotState stateAfterPlan) {
        this.plan = new ArrayList<Pos>(plan);
        this.stateAfterPlan = stateAfterPlan;
    }

    private void redoLastStep() {
        if (history.isEmpty()) return;
        this.plan.addFirst(this.history.removeLast());
    }

    private Pos getNextStep() {
        var nextPos = plan.removeFirst();
        history.add(nextPos);
        return nextPos;
    }

    @Override
    public BotState step(Maze maze, BotController bot, InputModels.RoundInput input) {
        if (input.lastActionResult() == ActionResult.Talking) {
            redoLastStep();
        }

        if (plan.isEmpty())
            return stateAfterPlan.step(maze, bot, input);

        var nextPos = getNextStep();
        goToNeighbour(maze, bot, nextPos);
        
        if (plan.isEmpty()) {
            // The plan has been executed, switch to the next BotState.
            return stateAfterPlan;
        }

        return this;
    }

    private void goToNeighbour(Maze maze, BotController bot, Pos pos) {
        for (var direction : Direction.all) {
            if (maze.neighbourInDirection(bot.getCurrentPos(), direction).equals(pos)) {
                bot.go(direction);
                return;
            }
        }
        throw new IllegalArgumentException("pos is not a neighbour of bot.getCurrentPos()");
    }

    @Override
    public String toString() {
        return "FollowingPlan[" + this.plan + ", " + this.stateAfterPlan + "]";
    }
}
