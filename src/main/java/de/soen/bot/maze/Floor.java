package de.soen.bot.maze;

public final class Floor extends WalkableCell implements Cell {
    public Floor() {
        super(EnemyInfo.NoEnemy);
    }

    public Floor(EnemyInfo enemyInfo) {
        super(enemyInfo);
    }

    @Override public boolean equals(Object other) {
        return other instanceof Floor;
    }

    @Override public String toString() {
        return "Floor[" + mightBeKickedForm() + ", " + enemyInfo + "]";
    }
}
