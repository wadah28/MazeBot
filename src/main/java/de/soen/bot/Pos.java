package de.soen.bot;

import de.soen.bot.Direction.*;

public record Pos(int x, int y) {
    public Pos addDirection(Direction dir) {
        return switch (dir) {
            case North() -> new Pos(x, y - 1);
            case East() -> new Pos(x + 1, y);
            case South() -> new Pos(x, y + 1);
            case West() -> new Pos(x - 1, y);
        };
    }
}
