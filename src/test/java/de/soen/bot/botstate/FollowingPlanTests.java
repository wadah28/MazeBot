package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.soen.bot.Pos;
import de.soen.bot.StdoutBotController;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Maze;

public class FollowingPlanTests {
    private Maze maze = new Maze(3, 3);;

    @Test
    void followingEmptyPlanTransitionsToNextState() {
        var byteArray = new ByteArrayOutputStream();
        var bot = new StdoutBotController(byteArray, maze, 0, new Pos(1, 1));

        var nextState = new FollowingPlan(List.of(new Pos(1, 2), new Pos(1, 3)), new FinishedState());
        var state = new FollowingPlan(List.of(), nextState);

        var roundInput = new RoundInput(ActionResult.Ok, new Floor(), new Floor(), new Floor(), new Floor(), new Floor());

        assertEquals(
            nextState,
            state.step(maze, bot, roundInput)
        );

        assertEquals("""
        go south
        """, byteArray.toString(StandardCharsets.UTF_8));
    }

    @Test
    void repeatsPreviousStepIfBlockedByTalking() {
        var byteArray = new ByteArrayOutputStream();
        var bot = new StdoutBotController(byteArray, maze, 0, new Pos(1, 1));

        var state = new FollowingPlan(List.of(new Pos(1, 2), new Pos(2, 2)), new FinishedState());

        var roundInput1 = new RoundInput(ActionResult.Ok, new Floor(), new Floor(), new Floor(), new Floor(), new Floor());
        assertEquals(state, state.step(maze, bot, roundInput1));
        assertEquals("""
        go south
        """, byteArray.toString(StandardCharsets.UTF_8));

        bot.goBack();
        var roundInput2 = new RoundInput(ActionResult.Talking, new Floor(), new Floor(), new Floor(), new Floor(), new Floor());
        assertEquals(state, state.step(maze, bot, roundInput2));
        assertEquals("""
        go south
        go south
        """, byteArray.toString(StandardCharsets.UTF_8));

        var roundInput3 = new RoundInput(ActionResult.Ok, new Floor(), new Floor(), new Floor(), new Floor(), new Floor());
        assertEquals(new FinishedState(), state.step(maze, bot, roundInput3));
        assertEquals("""
        go south
        go south
        go east
        """, byteArray.toString(StandardCharsets.UTF_8));
    }

    @Test
    void lastActionResultBeforePlanWasTalking() {
        var byteArray = new ByteArrayOutputStream();
        var bot = new StdoutBotController(byteArray, maze, 0, new Pos(1, 1));

        var state = new FollowingPlan(List.of(new Pos(1, 2), new Pos(2, 2)), new FinishedState());

        var roundInput1 = new RoundInput(ActionResult.Talking, new Floor(), new Floor(), new Floor(), new Floor(), new Floor());
        assertEquals(state, state.step(maze, bot, roundInput1));
        assertEquals("""
        go south
        """, byteArray.toString(StandardCharsets.UTF_8));
    }
}
