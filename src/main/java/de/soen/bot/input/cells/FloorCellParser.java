package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Floor;

public class FloorCellParser implements CellParser {
    @Override public String keyword() {
        return "FLOOR";
    }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 1)
            throw new ParseException("FLOOR erwartet keine Parameter", 0);
        return new Floor();
    }
}
