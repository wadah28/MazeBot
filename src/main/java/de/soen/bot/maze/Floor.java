package de.soen.bot.maze;

public record Floor(EnemyInfo enemyInfo) implements Cell {
    public Floor() {
        this(EnemyInfo.NoEnemy);
    }

    @Override public boolean canTraverse() { return true; }
    
    @Override public String toString() {
        return "Floor[" + enemyInfo + "]";
    }
}
