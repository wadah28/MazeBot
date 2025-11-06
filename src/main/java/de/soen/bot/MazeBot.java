package de.soen.bot;

import java.text.ParseException;
import java.util.Scanner;

import de.soen.bot.input.InitialInput;
import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;
import de.soen.bot.botstate.*;

public class MazeBot {
    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            // Read the initial input lines:
            //   <sizeX> <sizeY> <level>
            //   <id> <startX> <startY>
            var init = InitialInput.read(in);

            // Initialize the Maze with all edges set to Wall and all inner cells set to Unknown.
            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());

            var bot = new BotController(init.playerId(), init.initialPos());

            // The bot starts by looking at the immediately neighbouring cells.
            BotState state = new VisitingNeighbours();

            while (true) {
                // Read the input of this round:
                //   <lastActionResult>
                //   <cell status (current)>
                //   <cell status (north)>
                //   <cell status (east)>
                //   <cell status (south)>
                //   <cell status (west)>
                var input = RoundInput.read(in);

                if (input.lastActionResult() == RoundInput.ActionResult.Blocked) {
                    bot.goBack();
                }

                var pos = bot.getCurrentPos();

                // Populate the Maze with the new sensor readings.
                maze.set(pos, input.currentCell());
                for (var dir : Direction.all) {
                    var neighbour = pos.addDirection(dir);
                    if (!maze.isWithinMaze(neighbour)) continue;
                    maze.set(neighbour, input.neighbouringCell(dir));
                }

                System.err.println(input);
                System.err.println(maze);
                
                // Take a step according to the current BotState.
                state = state.step(maze, bot, input);
                
                System.err.println(pos);
                System.err.println(state);

                // The Bot has reached its goal, exit the program.
                if (state instanceof FinishedState()) break;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
