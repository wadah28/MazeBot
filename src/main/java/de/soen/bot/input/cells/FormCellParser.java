package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.EnemyInfo;
import de.soen.bot.maze.Form;

public class FormCellParser implements CellParser {
    @Override
    public String keyword() {
        return "FORM";
    }

    @Override
    public Cell parse(String[] tokens) throws ParseException {
        // "FORM <playerId> <formId>"
        if (tokens.length != 3 && tokens.length != 4) {
            throw new ParseException("FORM <playerId> <formId> [<enemyInfo>]", 0);
        }

        int playerId = Integer.parseInt(tokens[1]);
        int formId   = Integer.parseInt(tokens[2]);
        var enemyInfo = tokens.length > 3 ? EnemyInfo.parse(tokens[3]) : EnemyInfo.NoEnemy;
        return new Form(playerId, formId, enemyInfo);
    }
}
