package de.soen.bot.maze;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {
    default boolean canTraverse() {
        return false;
    }

    EnemyInfo enemyInfo();
}
