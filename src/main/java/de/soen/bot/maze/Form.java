package de.soen.bot.maze;

public record Form(int playerId, int formId, EnemyInfo enemyInfo) implements Cell  {
    public Form(int playerId, int formId) {
        this(playerId, formId, EnemyInfo.NoEnemy);
    }

    @Override public boolean canTraverse() { return true; }
}
