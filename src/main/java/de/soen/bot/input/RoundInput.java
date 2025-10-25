package de.soen.bot.input;

import java.util.Scanner;
import java.text.ParseException;

import de.soen.bot.Direction;
import de.soen.bot.maze.*;

public record RoundInput(
    String lastActionResult,
    Cell currentCell,
    Cell northCell,
    Cell eastCell,
    Cell southCell,
    Cell westCell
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
        
        var cellStatusCurrent = Cell.read(in);
        var cellStatusNorth = Cell.read(in);
        var cellStatusEast = Cell.read(in);
        var cellStatusSouth = Cell.read(in);
        var cellStatusWest = Cell.read(in);

        return new RoundInput(lastActionResult, cellStatusCurrent,
                cellStatusNorth, cellStatusEast, cellStatusSouth, cellStatusWest);
    }

    public Cell neighbouringCell(Direction dir) {
        return switch (dir) {
            case Direction.North() -> northCell;
            case Direction.East() -> eastCell;
            case Direction.South() -> southCell;
            case Direction.West() -> westCell;
        };
    }
}
