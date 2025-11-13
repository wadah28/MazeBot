package de.soen.bot.maze;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {
    /**
     * @return Whether a bot can walk over this cell.
     */
    default public boolean canTraverse() {
        return false;
    }
}
