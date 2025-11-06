package de.soen.bot.input;

import java.util.Scanner;
import java.text.ParseException;

import de.soen.bot.Direction;
import de.soen.bot.maze.*;

public record RoundInput(
    ActionResult lastActionResult,
    Cell currentCell,
    Cell northCell,
    Cell eastCell,
    Cell southCell,
    Cell westCell
) {
    public enum ActionResult {
        Ok,
        Blocked,
        WrongOrder,
        NotYours,
        Empty;

        public static ActionResult read(Scanner in) throws ParseException {
            String line = in.nextLine();
            return switch (line) {
                case "OK" -> Ok;
                case "OK FORM" -> Ok;
                case "NOK BLOCKED" -> Blocked;
                case "NOK WRONGORDER" -> WrongOrder;
                case "NOK NOTYOURS" -> NotYours;
                case "NOK EMPTY" -> Empty;
                default -> {
                    if (line.startsWith("OK ")) {
                        yield Ok;
                    }
                    throw new ParseException(line, 0);
                }
            };
        }
    }
    public static RoundInput read(Scanner in) throws ParseException {
        // TURN:
        //   <lastActionResult>
        //   <cell status (current)>
        //   <cell status (north)>
        //   <cell status (east)>
        //   <cell status (south)>
        //   <cell status (west)>

        var lastActionResult = ActionResult.read(in);
        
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
            case Direction.North -> northCell;
            case Direction.East -> eastCell;
            case Direction.South -> southCell;
            case Direction.West -> westCell;
        };
    }
}
