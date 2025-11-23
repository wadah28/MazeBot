package de.soen.bot.input;

import java.text.ParseException;

import de.soen.bot.maze.Cell;

public interface CellParser {
    String keyword();
    Cell parse(String[] tokens) throws ParseException;
}
