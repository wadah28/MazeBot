package de.soen.bot;

import java.util.ArrayList;

import de.soen.bot.maze.Maze;

public class BotController {
    private Maze maze;
    private int playerId;
    private Pos pos;
    private ArrayList<Pos> path = new ArrayList<>();

    /**
     * Construct a new BotController.
     * @param playerId The id of the player this bot belongs to.
     * @param pos The starting position of the bot.
     */
    public BotController(Maze maze, int playerId, Pos pos) {
        this.maze = maze;
        this.playerId = playerId;
        this.pos = pos;
    }

    /**
     * Move the bot one step in a direction.
     * @param dir The direction to move in.
     */
    public void go(Direction dir) {
        var dirName = switch (dir) {
            case Direction.East -> "east";
            case Direction.North -> "north";
            case Direction.South -> "south";
            case Direction.West -> "west";
        };
        System.out.println("go " + dirName);
        this.path.add(this.pos);
        this.pos = this.maze.neighbourInDirection(this.pos, dir);
    }

    /**
     * @return The current position of the bot in the Maze.
     */
    public Pos getCurrentPos() {
        return this.pos;
    }

    /**
     * @return The id of the player this bot belongs to.
     */
    public int getPlayerId() {
        return this.playerId;
    }

    /**
     * Finish the game by printing `finish`.
     */
    public void finish() {
        System.out.println("finish");
    }

    public void goBack() {
        this.pos = this.path.removeLast();
    }
}