package de.soen.bot.maze;

import java.text.ParseException;

public record Finish(int playerId, int formCount) implements Cell ,CellParser {
    public Finish() {
        this(0, 0); // dummy Konstruktu für parser
    }

    @Override public boolean canTraverse() { return true; }

    @Override
    public String keyword() {
        return "FINISH";
    }

    @Override
    public Cell parse(String[] tokens) throws ParseException {
        if (tokens.length != 3) {
            throw new ParseException("FINISH <playerId> <formCount>", 0);
        }
        int playerId  = Integer.parseInt(tokens[1]);
        int formCount = Integer.parseInt(tokens[2]);
        return new Finish(playerId, formCount);
    }
}
