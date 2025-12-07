package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.EnemyInfo;
import de.soen.bot.maze.Floor;

public class FloorCellParser implements CellParser {
    @Override public String keyword() {
        return "FLOOR";
    }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if(!(tokens[0].equals("FLOOR"))){
            throw new ParseException("Kein FLOOR", 0);
        }

        if (tokens.length > 2)
            throw new ParseException("FLOOR maximal einen Parameter", 0);

        var enemyInfo = tokens.length > 1 ? EnemyInfo.parse(tokens[1]) : EnemyInfo.NoEnemy;
        return new Floor(enemyInfo);
    }
}
