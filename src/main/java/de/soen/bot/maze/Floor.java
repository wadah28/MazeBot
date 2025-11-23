package de.soen.bot.maze;

import java.text.ParseException;

public record Floor() implements Cell, CellParser {

    @Override public boolean canTraverse() { return true; }

    @Override public String keyword() {
        return "FLOOR";
    }


    @Override public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 1)
            throw new ParseException("FLOOR erwartet keine Parameter", 0);
        return new Floor();
    }
    @Override
    public String toString() {
        return "Floor";
    }
}
