package de.soen.bot;

import de.soen.bot.Direction.*;

public record Pos(int x, int y) {
    public Pos addDirection(Direction dir) {
        return switch (dir) {
            case Direction.North -> new Pos(x, y - 1);
            case Direction.East -> new Pos(x + 1, y);
            case Direction.South -> new Pos(x, y + 1);
            case Direction.West -> new Pos(x - 1, y);
        };
    }
}
