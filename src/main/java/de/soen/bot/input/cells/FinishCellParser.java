package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;

public class FinishCellParser implements CellParser {
    @Override public String keyword() {
        return "FINISH";
    }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 3) {
            throw new ParseException("FINISH <playerId> <formCount>", 0);
        }
        int playerId  = Integer.parseInt(tokens[1]);
        int formCount = Integer.parseInt(tokens[2]);
        return new Finish(playerId, formCount);
    }
}

