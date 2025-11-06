package de.soen.bot.maze;

import java.text.ParseException;
import java.util.Scanner;

public sealed interface Cell permits Wall, Floor, Finish, Unknown {
    public static Cell read(Scanner in) throws ParseException {
        // <cell status> = WALL | FLOOR | FINISH <playerId> 0

        String line = in.nextLine();
        
        if (line.equals("WALL"))
            return new Wall();

        if (line.equals("FLOOR"))
            return new Floor();
        
        if (line.startsWith("FINISH ")) {
            var splits = line.split(" ");
            var playerId = Integer.parseInt(splits[1]);
            return new Finish(playerId);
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