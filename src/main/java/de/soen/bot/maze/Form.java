package de.soen.bot.maze;

public record Form(int playerId, int formId, EnemyInfo enemyInfo) implements Cell  {
    public Form(int playerId, int formId) {
        this(playerId, formId, EnemyInfo.NoEnemy);
    }

    @Override public boolean canTraverse() { return true; }

    @Override public boolean equals(Object other) {
        return other instanceof Form o && this.playerId == o.playerId && this.formId == o.formId;
    }
}
