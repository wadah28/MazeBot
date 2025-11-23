package de.soen.bot.maze;

import java.text.ParseException;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {
    default boolean canTraverse() {
        return false;
    }
    Cell parse(String[] tokens) throws ParseException;
    String toString();
}
