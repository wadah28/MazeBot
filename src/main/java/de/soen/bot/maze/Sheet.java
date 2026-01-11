package de.soen.bot.maze;

public final class Sheet extends WalkableCell implements Cell {
    public Sheet() {
        this(EnemyInfo.NoEnemy);
    }

    public Sheet(EnemyInfo enemyInfo) {
        super(enemyInfo);
    }

    @Override public boolean equals(Object other) {
        return other.getClass() == Sheet.class;
    }

    @Override
    public String toString() {
        return "Sheet";
    }
}
