package de.soen.bot.maze;

import java.text.ParseException;

public interface CellParser {
    String keyword();
    Cell parse(String[] tokens) throws ParseException;
}
