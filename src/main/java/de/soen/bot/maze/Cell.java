package de.soen.bot.maze;

import java.text.ParseException;
import java.util.Scanner;

public sealed interface Cell permits Wall, Floor, Finish, Unknown, Form {

    default boolean canTraverse() {
        return false;
    }




}
