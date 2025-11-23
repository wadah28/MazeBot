package de.soen.bot.maze;

import java.text.ParseException;

public record Form(int playerId, int formId) implements Cell  , CellParser{

    public Form() {
        this(0, 0); // für parser
    }
    @Override public boolean canTraverse() { return true; }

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
