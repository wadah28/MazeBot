package de.soen.bot.input;

import de.soen.bot.Direction;
import de.soen.bot.Direction.*;

public record Neighbours<T>(T north, T east, T south, T west) {
    public T get(Direction dir) {
        return switch (dir) {
            case North() -> north;
            case East() -> east;
            case South() -> south;
            case West() -> west;
        };
    }
}