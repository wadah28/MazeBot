package de.soen.bot;

import de.soen.bot.botstate.BotState;
import de.soen.bot.botstate.FinishedState;
import de.soen.bot.botstate.PlanningState;
import de.soen.bot.input.InitialInput;
import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Maze;
import java.text.ParseException;
import java.util.Scanner;
import java.util.ArrayList;

public class StdoutBotController implements BotController {
    private final Maze maze;
    private final int playerId;
    private Pos pos;
    private final ArrayList<Pos> path = new ArrayList<>();

    public StdoutBotController(Maze maze, int playerId, Pos pos) {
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
        System.out.println("go " + dirName);
        this.path.add(this.pos);
        this.pos = this.maze.neighbourInDirection(this.pos, dir);
    }

    public void goBack() {
        this.pos = this.path.removeLast();
    }

    public void finish() {
        System.out.println("finish");
    }

    public void takeForm(int formId) {
        System.out.println("take");
    }

    public Pos getCurrentPos() {
        return this.pos;
    }

    public int getPlayerId() {
        return this.playerId;
    }
}