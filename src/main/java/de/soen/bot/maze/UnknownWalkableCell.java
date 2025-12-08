package de.soen.bot.maze;

public final class UnknownWalkableCell extends WalkableCell implements Cell {

    public UnknownWalkableCell() {
        super(EnemyInfo.NoEnemy);
    }

    public UnknownWalkableCell(EnemyInfo enemyInfo) {
        super(enemyInfo);
    }

    @Override public String toString() {
        return "UnknownWalkableCell";
    }
}