package de.soen.bot.maze;

public record Unknown(EnemyInfo enemyInfo) implements Cell {
    public Unknown() {
        this(EnemyInfo.NoEnemy);
    }

    @Override
    public String toString() {
        return "Unknown";
    }
    
    @Override public boolean equals(Object other) {
        return other instanceof Unknown;
    }
}
