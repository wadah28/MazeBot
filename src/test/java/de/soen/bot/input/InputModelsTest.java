package de.soen.bot.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.text.ParseException;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import de.soen.bot.Direction;
import de.soen.bot.Pos;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.*;

public class InputModelsTest {
    @Test
    void readInitTest() {
        var input = "10 13 4\n0 2 8\n";

        var initialInput = InputModels.InitialInput.readInit(new Scanner(input));

        assertEquals(10, initialInput.mazeSizeX());
        assertEquals(13, initialInput.mazeSizeY());
        assertEquals(4, initialInput.level());

        assertEquals(0, initialInput.playerId());
        assertEquals(new Pos(2, 8), initialInput.initialPos());
    }

    @Test
    void readRoundInputTest() throws ParseException {
        var input = """
        OK
        FORM 3 1
        FLOOR
        FINISH 2 4 !3
        WALL
        FLOOR !
        """;

        var roundInput = InputModels.RoundInput.readRoundInput(new Scanner(input));

        assertEquals(new Form(3, 1), roundInput.currentCell());
        assertEquals(new Floor(), roundInput.northCell());
        assertEquals(new Finish(2, 4, new EnemyInfo.EnemyAtDistance(3)), roundInput.eastCell());
        assertEquals(new Wall(), roundInput.southCell());
        assertEquals(new Floor(new EnemyInfo.EnemyAtDistance(0)), roundInput.westCell());
    }

    @Test
    void readUnknownCellType() throws ParseException {
        var input = """
        OK
        FORM 3 1 !
        FLOOR
        HOLE
        WALL
        FLOOR
        """;

        assertThrows(ParseException.class, () -> InputModels.RoundInput.readRoundInput(new Scanner(input)));
    }

    @Test
    void readActionResultTest() throws ParseException {
        assertEquals(ActionResult.Ok, ActionResult.readActionResult(new Scanner("OK")));
        assertEquals(ActionResult.Ok, ActionResult.readActionResult(new Scanner("OK NORTH")));
        assertEquals(ActionResult.Ok, ActionResult.readActionResult(new Scanner("OK 10 20")));
        assertEquals(ActionResult.OkForm, ActionResult.readActionResult(new Scanner("OK FORM")));

        assertEquals(ActionResult.Blocked, ActionResult.readActionResult(new Scanner("NOK BLOCKED")));
        assertEquals(ActionResult.NotYours, ActionResult.readActionResult(new Scanner("NOK NOTYOURS")));
        assertEquals(ActionResult.Empty, ActionResult.readActionResult(new Scanner("NOK EMPTY")));
        assertEquals(ActionResult.WrongOrder, ActionResult.readActionResult(new Scanner("NOK WRONGORDER")));
        assertEquals(ActionResult.Talking, ActionResult.readActionResult(new Scanner("NOK TALKING")));

        assertThrows(ParseException.class, () -> ActionResult.readActionResult(new Scanner("NAK FOO")));
    }

    @Test
    void neighbouringCellTest() throws ParseException {
        var roundInput = new InputModels.RoundInput(ActionResult.Ok,
            new Form(1, 2),
            new Floor(),
            new Unknown(),
            new Finish(0, 1),
            new Wall());
        
        assertEquals(new Floor(), roundInput.neighbouringCell(Direction.North));
        assertEquals(new Unknown(), roundInput.neighbouringCell(Direction.East));
        assertEquals(new Finish(0, 1), roundInput.neighbouringCell(Direction.South));
        assertEquals(new Wall(), roundInput.neighbouringCell(Direction.West));
    }
}
