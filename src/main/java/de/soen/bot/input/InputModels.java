package de.soen.bot.input;

import java.text.ParseException;
import java.util.Scanner;

import de.soen.bot.Direction;
import de.soen.bot.Pos;
import de.soen.bot.maze.Cell;

public final class InputModels {

    private InputModels() {}

    // 1) InitialInput
    public record InitialInput(
            int mazeSizeX,
            int mazeSizeY,
            int level,
            int playerId,
            Pos initialPos
    ) {
        public static InitialInput readInit(Scanner in) {
            // INIT:
            //   <sizeX> <sizeY> <level>
            //   <id> <startX> <startY>

            int sizeX = in.nextInt();
            int sizeY = in.nextInt();
            int level = in.nextInt();

            int playerId = in.nextInt();
            int x = in.nextInt();
            int y = in.nextInt();
            in.nextLine();

            return new InitialInput(sizeX, sizeY, level, playerId, new Pos(x, y));
        }
    }

    // 2) RoundInput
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

            public static ActionResult readActionResult(Scanner in) throws ParseException {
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

        public static RoundInput readRoundInput(Scanner in) throws ParseException {
            // TURN:
            //   <lastActionResult>
            //   <cell status (current)>
            //   <cell status (north)>
            //   <cell status (east)>
            //   <cell status (south)>
            //   <cell status (west)>

            var lastActionResult = ActionResult.readActionResult(in);

            var cellStatusCurrent = Cell.readStringToCellTyp(in);
            var cellStatusNorth   = Cell.readStringToCellTyp(in);
            var cellStatusEast    = Cell.readStringToCellTyp(in);
            var cellStatusSouth   = Cell.readStringToCellTyp(in);
            var cellStatusWest    = Cell.readStringToCellTyp(in);

            return new RoundInput(
                    lastActionResult,
                    cellStatusCurrent,
                    cellStatusNorth,
                    cellStatusEast,
                    cellStatusSouth,
                    cellStatusWest
            );
        }
        public Cell neighbouringCell(Direction dir) {
            return switch (dir) {
                case North -> northCell;
                case East  -> eastCell;
                case South -> southCell;
                case West  -> westCell;
            };
        }

       /* private static Cell readCell(Scanner in) throws ParseException {
            // <cell status> = WALL
            //                | FLOOR
            //                | FINISH <playerId> <formCount>
            //                | FORM   <playerId> <formId>

            String line = in.nextLine();

            if (line.equals("WALL"))
                return new Wall();

            if (line.equals("FLOOR"))
                return new Floor();

            if (line.startsWith("FINISH ")) {
                var splits    = line.split(" ");
                var playerId  = Integer.parseInt(splits[1]);
                var formCount = Integer.parseInt(splits[2]);   // ← HIER definierst du formCount

                return new Finish(playerId, formCount);
            }

            if (line.startsWith("FORM ")) {
                var splits   = line.split(" ");
                var playerId = Integer.parseInt(splits[1]);
                var formId   = Integer.parseInt(splits[2]);

                return new Form(playerId, formId);
            }

            throw new ParseException("Failed to parse a CellStatus: \"" + line + "\"", 0);
        }*/
    }
}
