package de.soen.bot.input;

import de.soen.bot.maze.Cell;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.ServiceLoader;

public final class CellParsers {

    private static final Map<String, Cell> REGISTRY = new HashMap<>();
    static {
        ServiceLoader<Cell> loader = ServiceLoader.load(Cell.class);
        for (Cell parser : loader) {
            String key = parser.toString();
            if (REGISTRY.containsKey(key)) {
                throw new IllegalStateException("Doppelter CellParser für Schlüsselwort: " + key);
            }
            REGISTRY.put(key, parser);
        }
    }

    public static Cell fromLine(String line) throws ParseException {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            throw new ParseException("Leere Zellzeile", 0);
        }

        String[] tokens = trimmed.split("\\s+");
        String keyword = tokens[0];

        Cell parser = REGISTRY.get(keyword);
        if (parser == null) {
            throw new ParseException("Unbekannter Cell-Typ: " + keyword, 0);
        }
        return parser.parse(tokens);
    }
}
