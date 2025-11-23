package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Form;

public class FormCellParser implements CellParser {
    @Override
    public String keyword() {
        return "FORM";
    }

    @Override
    public Cell parse(String[] tokens) throws ParseException {
        // "FORM <playerId> <formId>"
        if (tokens.length != 3) {
            throw new ParseException("FORM <playerId> <formId>", 0);
        }

        int playerId = Integer.parseInt(tokens[1]);
        int formId   = Integer.parseInt(tokens[2]);
        return new Form(playerId, formId);
    }
}
