package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Wall;

public class WallCellParser implements CellParser {
    @Override public String keyword() {
        return "WALL";
    }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 1) throw new ParseException("WALL ...", 0);
        if(!tokens[0].equals("WALL")){
            throw new ParseException("Kein WALL", 0);
        }
        return new Wall();
    }
}
