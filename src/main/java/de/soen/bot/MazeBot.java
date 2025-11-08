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
            var init = InitialInput.read(in);
            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
            var bot = new BotController(maze, init.playerId(), init.initialPos());
            BotState state = new VisitingNeighbours();

            while (true) {
                // 1 protokoll lesen
                var input = RoundInput.read(in);
                // falls blockiert
                if (input.lastActionResult() == RoundInput.ActionResult.Blocked) {
                    bot.goBack();
                }
                // 3 aktuelle pos holen
                var pos = bot.getCurrentPos();

                // 4. Maze mit neuen Sensoren updaten
                maze.set(pos, input.currentCell());
                for (var dir : Direction.all) {
                    var neighbour = maze.neighbourInDirection(pos, dir);
                    maze.set(neighbour, input.neighbouringCell(dir));
                }

                System.err.println(input);
                System.err.println(maze);

                // 5. BotState entscheidet und ruft evtl. bot.go(...) oder bot.finish()
                state = state.step(maze, bot, input);
                System.err.println(pos);
                System.err.println(state);

                //6 The Bot has reached its goal, exit the program.
                if (state instanceof FinishedState()) break;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
