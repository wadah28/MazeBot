package de.soen.bot.input;

import java.util.Scanner;
import java.text.ParseException;

import de.soen.bot.Direction;
import de.soen.bot.maze.*;

public record RoundInput(
    String lastActionResult,
    CellStatus currentCell,
    CellStatus northCell,
    CellStatus eastCell,
    CellStatus southCell,
    CellStatus westCell
) {
    public static RoundInput read(Scanner in) throws ParseException {
        // TURN:
        //   <lastActionResult>
        //   <cell status (current)>
        //   <cell status (north)>
        //   <cell status (east)>
        //   <cell status (south)>
        //   <cell status (west)>

        var lastActionResult = in.nextLine();
        
        var cellStatusCurrent = CellStatus.read(in);
        var cellStatusNorth = CellStatus.read(in);
        var cellStatusEast = CellStatus.read(in);
        var cellStatusSouth = CellStatus.read(in);
        var cellStatusWest = CellStatus.read(in);

        return new RoundInput(lastActionResult, cellStatusCurrent,
                cellStatusNorth, cellStatusEast, cellStatusSouth, cellStatusWest);
    }

    public CellStatus neighbouringCell(Direction dir) {
        return switch (dir) {
            case Direction.North() -> northCell;
            case Direction.East() -> eastCell;
            case Direction.South() -> southCell;
            case Direction.West() -> westCell;
        };
    }
}
