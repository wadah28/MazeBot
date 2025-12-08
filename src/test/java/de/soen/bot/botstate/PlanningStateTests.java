package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Pos;
import de.soen.bot.StdoutBotController;
import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.MazeTests;
import de.soen.bot.maze.Wall;
import de.soen.bot.maze.EnemyInfo;

public class PlanningStateTests {
    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    List<ActionRule> actionRules;

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();

        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));

        actionRules = List.of(
                new KickRule(true),
                new CollectOwnFormRule(),
                new FinishRule(),
                new PathPlanningRule()
        );
    }

    @Test
    void stepOntoCollectableForm() {
        var state = new PlanningState(maze, bot, forms, actionRules);
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(0, 1),
                new Floor(), new Floor(), new Floor(), new Floor()
        );

        assertEquals(state, state.step(maze, bot, roundInput));

        forms.commitForms();
        roundInput = new InputModels.RoundInput(
                ActionResult.OkForm,
                new Floor(), new Floor(), new Floor(), new Floor(), new Floor()
        );
        state.step(maze, bot, roundInput);

        assertTrue(forms.formHasBeenCollected(1));
        assertEquals("take\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void stepOntoNonCollectableForm() {
        var state = new PlanningState(maze, bot, forms, actionRules);
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(0, 2),
                new Floor(), new Floor(), new Floor(), new Floor()
        );

        assertEquals(new FinishedState(), state.step(maze, bot, roundInput));
        assertFalse(forms.formHasBeenCollected(2));
    }

    @Test
    void stepOntoEnemiesForm() {
        var state = new PlanningState(maze, bot, forms, actionRules);
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(1, 1),
                new Floor(), new Floor(), new Floor(), new Floor()
        );

        assertEquals(new FinishedState(), state.step(maze, bot, roundInput));
        assertFalse(forms.formHasBeenCollected(1));
    }

    @Test
    void findPathToFormAndFollowIt() {
        maze = MazeTests.parseMaze("""
        #####
        # 0 #
        ##  #
        ##A##
        """);
        maze.set(new Pos(2, 1), new Finish(0, 1));

        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        forms.setTotalForms(1);

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Wall(), new Finish(0, 1), new Wall(), new Wall()
        );
        state = state.step(maze, bot, roundInput);
        assertInstanceOf(FollowingPlan.class, state);
        assertEquals("go east\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 1), new Wall(), new Floor(), new Floor(), new Floor()
        );
        state = state.step(maze, bot, roundInput);
        assertInstanceOf(FollowingPlan.class, state);
        assertEquals("go east\ngo south\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 1), new Wall(), new Floor(), new Floor(), new Floor()
        );
        state = state.step(maze, bot, roundInput);
        assertInstanceOf(PlanningState.class, state);
        assertEquals("go east\ngo south\ngo south\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void finishIfAllFormsWereCollected() {
        maze = MazeTests.parseMaze("""
        #####
        # 0 #
        #####
        """);
        forms.setTotalForms(0);
        bot = new StdoutBotController(output, maze, 0, new Pos(2, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 0),
                new Wall(), new Floor(), new Floor(), new Wall()
        );
        assertEquals(new FinishedState(), state.step(maze, bot, roundInput));

        assertEquals("finish\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void dontFinishIfNotAllFormsWereCollected() {
        maze = MazeTests.parseMaze("""
        ######
        # 0  ?
        ######
        """);
        forms.setTotalForms(1);
        bot = new StdoutBotController(output, maze, 0, new Pos(2, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 1),
                new Wall(), new Floor(), new Floor(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state.step(maze, bot, roundInput));

        assertEquals("go east\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void dontUseFinishOfStranger() {
        maze = MazeTests.parseMaze("""
        ######
        # 1  ?
        ######
        """);
        forms.setTotalForms(0);
        bot = new StdoutBotController(output, maze, 0, new Pos(2, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(1, 1),
                new Wall(), new Floor(), new Floor(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state.step(maze, bot, roundInput));

        assertEquals("go east\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void takeShortestPathBasedOnLength() {
        maze = MazeTests.parseMaze("""
        ######
           #? 
        # ## #
        # #  #
        #    #
        ######
        """);
        forms.setTotalForms(0);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Wall(), new Floor(), new Floor(), new Floor()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go west\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Wall(), new Floor(), new Wall(), new Floor()
        );
        assertInstanceOf(PlanningState.class, state = state.step(maze, bot, roundInput));
        assertEquals("go west\ngo west\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void takePathBasedOnEndCell() {
        maze = MazeTests.parseMaze("""
        ######
           #? 
        # ## #
        # #  #
        #  0 #
        ######
        """);
        forms.setTotalForms(0);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Wall(), new Floor(), new Floor(), new Floor()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Floor(), new Wall(), new Floor(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\ngo south\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Floor(), new Wall(), new Floor(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\ngo south\ngo south\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Floor(), new Floor(), new Wall(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\ngo south\ngo south\ngo east\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void takeLongerPathToAvoidEnemy() {
        maze = MazeTests.parseMaze("""
        ######
        #   0# 
        # ## #
        # #  #
        #    #
        ######
        """);
        forms.setTotalForms(0);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(),                  // currentCell
                new Wall(),                   // northCell
                new Floor(new EnemyInfo.EnemyAtDistance(2)), // eastCell
                new Floor(),                  // southCell
                new Wall()                    // westCell
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\n", output.toString(StandardCharsets.UTF_8));

        roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), new Wall(), new Wall(), new Floor(), new Wall()
        );
        assertInstanceOf(FollowingPlan.class, state = state.step(maze, bot, roundInput));
        assertEquals("go south\ngo south\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void takeLongerPathToAvoidEnemyEvenWhenNextToUnknown() {
        maze = MazeTests.parseMaze("""
        ????#?? #
        ??    ? #
        ??# ### #
        #########
        """);
        bot = new StdoutBotController(output, maze, 0, new Pos(3, 1));

        BotState state = new PlanningState(maze, bot, forms, actionRules);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(), // currentCell
                new Wall(),  // northCell
                new Floor(), // eastCell
                new Wall(),  // southCell
                new Floor(new EnemyInfo.EnemyAtDistance(1)) // westCell
        );
        state = state.step(maze, bot, roundInput);
        assertEquals("go east\n", output.toString(StandardCharsets.UTF_8));
    }
}
