package de.soen.bot;

import de.soen.bot.Direction.*;

public class BotController {
    private int playerId;
    private Pos pos;

    /**
     * Construct a new BotController.
     * @param playerId The id of the player this bot belongs to.
     * @param pos The starting position of the bot.
     */
    public BotController(int playerId, Pos pos) {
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
        this.pos = this.pos.addDirection(dir);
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
}