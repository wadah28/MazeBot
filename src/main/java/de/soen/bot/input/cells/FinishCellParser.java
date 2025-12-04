package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.EnemyInfo;
import de.soen.bot.maze.Finish;

public class FinishCellParser implements CellParser {
    @Override public String keyword() {
        return "FINISH";
    }

    @Override public Cell parse(String[] tokens) throws ParseException {
        if(!tokens[0].equals("FINISH")){
            throw new ParseException("Kein FINISH", 0);
        }
        if (tokens.length != 3 && tokens.length != 4) {
            throw new ParseException("FINISH <playerId> <formCount> [<enemyInfo>]", 0);
        }

        int playerId  = Integer.parseInt(tokens[1]);
        int formCount = Integer.parseInt(tokens[2]);
        var enemyInfo = tokens.length > 3 ? EnemyInfo.parse(tokens[3]) : EnemyInfo.NoEnemy;
        return new Finish(playerId, formCount, enemyInfo);
    }
}

