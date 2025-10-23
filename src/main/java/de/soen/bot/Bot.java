package de.soen.bot;

import de.soen.bot.Direction.*;

class Bot {
    int playerId;
    Pos pos;

    public Bot(int playerId, Pos pos) {
        this.playerId = playerId;
        this.pos = pos;
    }

    void go(Direction dir) {
        var dirName = switch (dir) {
            case East() -> "east";
            case North() -> "north";
            case South() -> "south";
            case West() -> "west";
        };
        System.out.println("go " + dirName);
        this.pos = this.pos.addDirection(dir);
    }

    Pos getCurrentPos() {
        return this.pos;
    }

    void finished() {
        System.out.println("finished");
    }
}