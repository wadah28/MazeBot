package de.soen.bot;

import de.soen.bot.maze.Maze;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

public class StdoutBotController implements BotController {
    private final PrintStream out;
    private final Maze maze;
    private final int playerId;
    private Pos pos;
    private final ArrayList<Pos> path = new ArrayList<>();
    private boolean lastActionWasGo = false;

    public StdoutBotController(OutputStream stdout, Maze maze, int playerId, Pos pos) {
        this.out = new PrintStream(stdout);
        this.maze = maze;
        this.playerId = playerId;
        this.pos = pos;
    }

    public void go(Direction dir) {
        var dirName = switch (dir) {
            case East  -> "east";
            case North -> "north";
            case South -> "south";
            case West  -> "west";
        };
        out.println("go " + dirName);
        lastActionWasGo = true;
        this.path.add(this.pos);
        this.pos = this.maze.neighbourInDirection(this.pos, dir);
    }

    public void goBack() {
        if (!lastActionWasGo) return;
        this.pos = this.path.removeLast();
        lastActionWasGo = false;
    }

    public void finish() {
        out.println("finish");
        lastActionWasGo = false;
    }

    public void take() {
        out.println("take");
        lastActionWasGo = false;
    }

    public Pos getCurrentPos() {
        return this.pos;
    }

    public int getPlayerId() {
        return this.playerId;
    }

    @Override
    public void kick(Direction dir) {
        var dirName = switch (dir) {
            case East  -> "east";
            case North -> "north";
            case South -> "south";
            case West  -> "west";
        };
        out.println("kick " + dirName);
        lastActionWasGo = false;
    }

    public void stall() {
        out.println("position");
        lastActionWasGo = false;
    }
}
