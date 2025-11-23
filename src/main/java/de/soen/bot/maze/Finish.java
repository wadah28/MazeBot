package de.soen.bot.maze;

public record Finish(int playerId, int formCount, EnemyInfo enemyInfo) implements Cell {
    public Finish(int playerId, int formCount) {
        this(playerId, formCount, EnemyInfo.NoEnemy);
    }

    @Override public boolean canTraverse() { return true; }
}
