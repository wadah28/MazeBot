package de.soen.bot;

import de.soen.bot.botstate.BotState;
import de.soen.bot.botstate.FinishedState;
import de.soen.bot.botstate.VisitingNeighbours;
import de.soen.bot.input.InitialInput;
import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;
import java.text.ParseException;
import java.util.Scanner;

public class MazeBot {
    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InitialInput.read(in);
            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
            var bot = new BotController(maze, init.playerId(), init.initialPos());
            BotState state = new VisitingNeighbours();

            while (true) {
                var input = RoundInput.read(in);

                if (input.lastActionResult() == RoundInput.ActionResult.Blocked) {
                    bot.goBack();
                }

                var pos = bot.getCurrentPos();

                maze.set(pos, input.currentCell());
                for (var dir : Direction.all) {
                    var neighbour = maze.neighbourInDirection(pos, dir);
                    maze.set(neighbour, input.neighbouringCell(dir));
                }

                bot.updateAfterLastAction(input);

                System.err.println(input);
                System.err.println(maze);

                state = state.step(maze, bot, input);
                System.err.println(pos);
                System.err.println(state);

                if (state instanceof FinishedState) break;
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
