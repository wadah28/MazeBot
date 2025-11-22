package de.soen.bot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import de.soen.bot.maze.Maze;

public class StdoutBotControllerTests {
    @Test
    void goPrintsGoAction() {
        var byteArray = new ByteArrayOutputStream();
        
        var bot = new StdoutBotController(byteArray, new Maze(2, 2), 0, new Pos(0, 0));
        bot.go(Direction.East);
        bot.go(Direction.West);
        bot.go(Direction.North);
        bot.go(Direction.South);

        var output = byteArray.toString(StandardCharsets.UTF_8);
        assertEquals("go east\ngo west\ngo north\ngo south\n", output);
    }

    @Test
    void takeFormPrintsTake() {
        var byteArray = new ByteArrayOutputStream();
        
        var bot = new StdoutBotController(byteArray, new Maze(2, 2), 0, new Pos(0, 0));
        bot.takeForm(12);
        bot.takeForm(42);

        var output = byteArray.toString(StandardCharsets.UTF_8);
        assertEquals("take\ntake\n", output);
    }

    @Test
    void finishPrintsFinish() {
        var byteArray = new ByteArrayOutputStream();
        
        var bot = new StdoutBotController(byteArray, new Maze(2, 2), 0, new Pos(0, 0));
        bot.finish();

        var output = byteArray.toString(StandardCharsets.UTF_8);
        assertEquals("finish\n", output);
    }

    @Test
    void goTracksPosition() {
        var maze = new Maze(3, 3);

        var bot = new StdoutBotController(PrintStream.nullOutputStream(), maze, 0, new Pos(0, 0));
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
        bot.go(Direction.East);
        assertEquals(new Pos(1, 0), bot.getCurrentPos());
        bot.go(Direction.West);
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
        bot.go(Direction.South);
        assertEquals(new Pos(0, 1), bot.getCurrentPos());
        bot.go(Direction.North);
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
    }

    @Test
    void goWrapsAroundMaze() {
        var maze = new Maze(2, 2);

        var bot = new StdoutBotController(PrintStream.nullOutputStream(), maze, 0, new Pos(0, 0));
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
        bot.go(Direction.East);
        assertEquals(new Pos(1, 0), bot.getCurrentPos());
        bot.go(Direction.East);
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
        bot.go(Direction.North);
        assertEquals(new Pos(0, 1), bot.getCurrentPos());
        bot.go(Direction.South);
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
    }

    @Test
    void goBackWorks() {
        var maze = new Maze(4, 2);

        var bot = new StdoutBotController(PrintStream.nullOutputStream(), maze, 0, new Pos(0, 0));
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
        bot.go(Direction.East);
        assertEquals(new Pos(1, 0), bot.getCurrentPos());
        bot.go(Direction.East);
        assertEquals(new Pos(2, 0), bot.getCurrentPos());
        bot.goBack();
        assertEquals(new Pos(1, 0), bot.getCurrentPos());
        bot.goBack();
        assertEquals(new Pos(0, 0), bot.getCurrentPos());
    }

    @Test
    void getPlayerIdWorks() {
        var bot = new StdoutBotController(PrintStream.nullOutputStream(), new Maze(1, 1), 42,  new Pos(0, 0));
        assertEquals(42, bot.getPlayerId());
    }
}
