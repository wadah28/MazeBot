package de.soen.bot.maze;

import java.text.ParseException;
import java.util.Scanner;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {

    public static Cell readCell(Scanner in) throws ParseException {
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
    }

    /**
     * @return Whether a bot can walk over this cell.
     */
    default public boolean canTraverse() {
        return false;
    }
}
