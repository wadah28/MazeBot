package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;

import de.soen.bot.*;
import de.soen.bot.maze.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;

public class ReadingSensorRuleTests {

    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    BotState planningState;
    ReadingSensorRule rule;

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();
        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        rule = new ReadingSensorRule();

        // einfacher Dummy-PlanningState (ohne Rules – werden hier nicht gebraucht)
        planningState = new PlanningState(maze, bot, forms);
    }

    @Test
    void setsUnknownCells(){
        var input = new InputModels.RoundInput(ActionResult.Ok, new Floor(), new Wall(), new Wall(), new Finish(0, 0), new Floor());

        rule.apply(maze, bot, forms, input, planningState);
        
        assertInstanceOf(Floor.class, maze.get(1, 1)); // current
        assertInstanceOf(Wall.class, maze.get(1, 0)); // north
        assertInstanceOf(Wall.class, maze.get(2, 1)); // east
        assertInstanceOf(Finish.class, maze.get(1, 2)); // south
        assertInstanceOf(Floor.class, maze.get(0, 1)); // west
    }

    @Test
    void detectsMovedForm(){
        maze.set(new Pos(0, 0), new Floor());
        maze.set(new Pos(1, 0), new Wall());
        maze.set(new Pos(2, 0), new Floor());

        maze.set(new Pos(0, 1), new Form(0, 0));

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Floor(),
            new Wall(),
            new Wall(),
            new Floor(),
            new Floor() // west is no longer Form(0, 0)
        );

        rule.apply(maze, bot, forms, input, planningState);
        
        assertInstanceOf(UnknownWalkableCell.class, maze.get(0, 0));
        assertInstanceOf(Wall.class, maze.get(1, 0));
        assertInstanceOf(UnknownWalkableCell.class, maze.get(2, 0));

        assertInstanceOf(UnknownWalkableCell.class, maze.get(0, 1));
    }

    @Test
    void ignoresMovedFormOfOtherPlayer(){
        maze.set(new Pos(0, 0), new Floor());
        maze.set(new Pos(1, 0), new Wall());
        maze.set(new Pos(2, 0), new Floor());

        maze.set(new Pos(0, 1), new Form(3, 0));

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Floor(),
            new Wall(),
            new Wall(),
            new Floor(),
            new Floor() // west is no longer Form(3, 0)
        );

        rule.apply(maze, bot, forms, input, planningState);
        
        assertInstanceOf(Floor.class, maze.get(0, 0));
        assertInstanceOf(Wall.class, maze.get(1, 0));
        assertInstanceOf(Floor.class, maze.get(2, 0));

        assertInstanceOf(Floor.class, maze.get(0, 1));
    }

    @Test
    void ignoresFormOnCurrentPosDisappearing(){
        maze.set(new Pos(0, 0), new Floor());
        maze.set(new Pos(1, 0), new Wall());
        maze.set(new Pos(2, 0), new Floor());

        maze.set(new Pos(1, 1), new Form(0, 0));

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Floor(), // current is no longer Form(0, 0)
            new Wall(),
            new Wall(),
            new Floor(),
            new Floor()
        );

        rule.apply(maze, bot, forms, input, planningState);
        
        assertInstanceOf(Floor.class, maze.get(0, 0));
        assertInstanceOf(Wall.class, maze.get(1, 0));
        assertInstanceOf(Floor.class, maze.get(2, 0));

        assertInstanceOf(Floor.class, maze.get(1, 1));
    }
}
