package de.soen.bot.input.cells;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Unknown;

public class UnknownCellParser implements CellParser {
    @Override public String keyword() {
        return "UNKNOWN";
    }

    @Override public Cell parse(String[] tokens) {
        return new Unknown();
    }
}
