package de.soen.bot.maze;

import de.soen.bot.maze.Cell;
import de.soen.bot.maze.CellParser;

import java.text.ParseException;

public record Wall() implements Cell, CellParser {
    @Override public String keyword() { return "WALL"; }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 1) throw new ParseException("WALL ...", 0);
        return new Wall();
    }
    @Override
    public String toString() {
        return "Wall";
    }
}
