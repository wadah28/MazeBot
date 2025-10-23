package de.soen.bot;

import java.text.ParseException;
import java.util.Scanner;

import de.soen.bot.input.*;
import de.soen.bot.maze.*;

public class MazeBot {
    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InitialInput.read(in);

            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
            var bot = new Bot(init.playerId(), init.initialPos());
            BotState state = new BotState.VisitingNeighbours();
            while (true) {
                var input = RoundInput.read(in);

                maze.set(bot.pos, input.currentCell());
                maze.set(bot.pos.addDirection(Direction.North), input.neighbourCells().north());
                maze.set(bot.pos.addDirection(Direction.East), input.neighbourCells().east());
                maze.set(bot.pos.addDirection(Direction.South), input.neighbourCells().south());
                maze.set(bot.pos.addDirection(Direction.West), input.neighbourCells().west());

                System.err.println(bot.pos);
                System.err.println(input);
                System.err.println(state);
                System.err.println(maze);
                state = state.step(maze, bot, input);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
