package de.soen.bot.maze;

public final class Floor implements Cell {
    private boolean mightBeForm = false;
    private final EnemyInfo enemyInfo;

    public Floor() {
        this.enemyInfo = EnemyInfo.NoEnemy;
    }

    public Floor(EnemyInfo enemyInfo) {
        this.enemyInfo = enemyInfo;
    }

    public boolean mightBeForm() {
        return this.mightBeForm;
    }

    public void setMightBeForm() {
        this.mightBeForm = true;
    }

    public EnemyInfo enemyInfo() {
        return this.enemyInfo;
    }

    @Override public boolean canTraverse() { return true; }
    
    @Override public String toString() {
        return "Floor[" + mightBeForm + ", " + enemyInfo + "]";
    }

    @Override public boolean equals(Object other) {
        return other instanceof Floor;
    }
}
