package de.soen.bot.maze;

import java.text.ParseException;

public sealed interface EnemyInfo permits EnemyInfo.NoEnemy, EnemyInfo.EnemyAtDistance {
    public final static EnemyInfo NoEnemy = new NoEnemy();

    public record NoEnemy() implements EnemyInfo {
        @Override public String toString() { return "NoEnemy"; }
    }

    public record EnemyAtDistance(int distance) implements EnemyInfo {

    }

    public default boolean hasEnemy() {
        return this instanceof EnemyAtDistance;
    }

    static EnemyInfo parse(String enemyInfo) throws ParseException {
        if (!enemyInfo.startsWith("!"))
            throw new ParseException("expected `!`", 0);
        
        enemyInfo = enemyInfo.substring(1);

        if (enemyInfo.isBlank()) return new EnemyInfo.EnemyAtDistance(0);
        return new EnemyInfo.EnemyAtDistance(Integer.parseInt(enemyInfo));
    }
}
