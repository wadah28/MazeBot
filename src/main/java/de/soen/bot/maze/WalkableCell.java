package de.soen.bot.maze;

public class WalkableCell {
    final EnemyInfo enemyInfo;
    private boolean mightBeKickedForm = false;

    public WalkableCell(EnemyInfo enemyInfo) {
        this.enemyInfo = enemyInfo;
    }

    public EnemyInfo enemyInfo() {
        return enemyInfo;
    }

    public boolean mightBeKickedForm() {
        return this.mightBeKickedForm;
    }

    public void setMightBeKickedForm() {
        this.mightBeKickedForm = true;
    }

    public boolean canTraverse() { return true; }
}
