package de.soen.bot.maze;

public class WalkableCell {
    final EnemyInfo enemyInfo;

    public WalkableCell(EnemyInfo enemyInfo) {
        this.enemyInfo = enemyInfo;
    }

    public EnemyInfo enemyInfo() {
        return enemyInfo;
    }

    public boolean canTraverse() { return true; }
}
