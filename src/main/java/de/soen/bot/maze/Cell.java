package de.soen.bot.maze;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form, Sheet, UnknownWalkableCell {
    default boolean canTraverse() {
        return false;
    }

    EnemyInfo enemyInfo();
}
