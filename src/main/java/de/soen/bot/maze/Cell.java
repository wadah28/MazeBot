package de.soen.bot.maze;

import java.text.ParseException;
import java.util.Scanner;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {

    default boolean canTraverse() {
        return false;
    }

    static Cell CellFactory(String line) throws ParseException {
        String trimmed = line.trim();
        String[] parts = trimmed.split("\\s+");
        String type = parts[0];

        return switch (type) {
            case "WALL"   -> new Wall();
            case "FLOOR"  -> new Floor();
            case "UNKNOWN"-> new Unknown();
            case "FINISH" -> {
                int playerId  = Integer.parseInt(parts[1]);
                int formCount = Integer.parseInt(parts[2]);
                yield new Finish(playerId, formCount);
            }

            case "FORM" -> {
                int playerId = Integer.parseInt(parts[1]);
                int formId   = Integer.parseInt(parts[2]);
                yield new Form(playerId, formId);
            }

            default -> throw new ParseException("Unknown cell type: " + line, 0);
        };
    }

    static Cell readStringToCellTyp(Scanner in) throws ParseException {
        String line = in.nextLine();
        return CellFactory(line);  // 👉 hier wird die Factory Method aufgerufen
    }
}
