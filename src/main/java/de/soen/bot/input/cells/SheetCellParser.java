package de.soen.bot.input.cells;

import java.text.ParseException;

import de.soen.bot.input.CellParser;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.EnemyInfo;
import de.soen.bot.maze.Sheet;

public class SheetCellParser implements CellParser {
    @Override
    public String keyword() {
        return "SHEET";
    }

    @Override
    public Cell parse(String[] tokens) throws ParseException {
        var enemyInfo = tokens.length > 1 ? EnemyInfo.parse(tokens[1]) : EnemyInfo.NoEnemy;
        return new Sheet(enemyInfo);
    }
}
