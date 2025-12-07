package de.soen.bot.maze;

public final class Form extends WalkableCell implements Cell {
    public final int playerId;
    public final int formId;

    public Form(int playerId, int formId) {
        this(playerId, formId, EnemyInfo.NoEnemy);
    }

    public Form(int playerId, int formId, EnemyInfo enemyInfo) {
        super(enemyInfo);
        this.playerId = playerId;
        this.formId = formId;
    }

    @Override public boolean equals(Object other) {
        return other instanceof Form o && this.playerId == o.playerId && this.formId == o.formId;
    }

    public int playerId() {
        return playerId;
    }

    public int formId() {
        return formId;
    }
    @Override
    public String toString() {
        return "Form[playerId=" + playerId + ", formId=" + formId + "]";
    }

}
