package de.soen.bot.maze;

public record Wall(EnemyInfo enemyInfo) implements Cell {
    public Wall() {
        this(EnemyInfo.NoEnemy);
    }

    @Override
    public String toString() {
        return "Wall";
    }

    @Override public boolean equals(Object other) {
        return other instanceof Wall;
    }
}
